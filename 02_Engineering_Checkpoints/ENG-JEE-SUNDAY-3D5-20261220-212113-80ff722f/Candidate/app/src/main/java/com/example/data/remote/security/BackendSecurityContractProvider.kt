package com.example.data.remote.security

import com.example.BuildConfig
import com.example.data.entitlement.AccessType
import com.example.data.entitlement.EntitlementSource
import com.example.data.entitlement.EntitlementStatus
import com.example.data.entitlement.UserEntitlement
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * PHASE 7C: Backend Security Contract Provider Interface.
 *
 * Defines the contract boundary between the Android client and backend identity/entitlement authorities.
 */
interface BackendSecurityContractProvider {
    val boundary: VerificationBoundary
    val isConfigured: Boolean

    suspend fun verifyToken(request: TokenVerificationRequest): TokenVerificationResult
    suspend fun syncEntitlement(request: EntitlementSyncRequest): EntitlementSyncResponse
}

/**
 * Remote HTTP implementation connecting to production / staging AI Gateway backend.
 *
 * Strictly classified as REQUIRES_EXTERNAL_VERIFICATION.
 */
class RemoteBackendSecurityProvider(
    val backendBaseUrl: String = DEFAULT_SECURITY_ENDPOINT,
    val okHttpClient: OkHttpClient? = null,
    firebaseProjectId: String = BuildConfig.PREPVIA_FIREBASE_PROJECT_ID
) : BackendSecurityContractProvider {

    override val boundary: VerificationBoundary = VerificationBoundary.REQUIRES_EXTERNAL_VERIFICATION

    private val firebaseTrust = FirebaseTokenTrust.fromProjectId(firebaseProjectId)

    override val isConfigured: Boolean
        get() = firebaseTrust != null && backendBaseUrl.toHttpUrlOrNull()?.let { url ->
            url.isHttps && url.username.isEmpty() && url.password.isEmpty() &&
                url.query == null && url.fragment == null
        } == true

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private val client: OkHttpClient by lazy {
        (okHttpClient?.newBuilder() ?: OkHttpClient.Builder())
            .followRedirects(false)
            .followSslRedirects(false)
            .connectTimeout(15L, TimeUnit.SECONDS)
            .readTimeout(30L, TimeUnit.SECONDS)
            .build()
    }

    override suspend fun verifyToken(request: TokenVerificationRequest): TokenVerificationResult = withContext(Dispatchers.IO) {
        val trust = firebaseTrust
        if (!isConfigured || trust == null) {
            return@withContext TokenVerificationResult.Rejected(
                error = TokenSecurityError.PROVIDER_UNAVAILABLE,
                message = "Live backend security service is not deployed. Configuration requires external verification.",
                serverTimestamp = System.currentTimeMillis()
            )
        }

        try {
            val url = "$backendBaseUrl/auth/verify-token"
            val bodyJson = JSONObject().apply {
                put("idToken", request.idToken)
                put("clientTimestamp", request.clientTimestamp)
                put("nonce", request.nonce)
                put("clientVersion", request.clientVersion)
                put("expectedAudience", trust.projectId)
                put("expectedIssuer", trust.issuer)
            }

            val httpRequest = Request.Builder()
                .url(url)
                .post(bodyJson.toString().toRequestBody(jsonMediaType))
                .build()

            val response = client.newCall(httpRequest).execute()
            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                return@withContext TokenVerificationResult.Rejected(
                    error = TokenSecurityError.PROVIDER_UNAVAILABLE,
                    message = "Server returned HTTP ${response.code}",
                    serverTimestamp = System.currentTimeMillis()
                )
            }

            val json = JSONObject(responseBody)
            val verified = json.optBoolean("verified", false)
            val serverTimestamp = json.optLong("serverTimestamp", System.currentTimeMillis())

            if (!verified) {
                val errorCode = json.optString("error", "UNKNOWN")
                val errorEnum = try {
                    TokenSecurityError.valueOf(errorCode)
                } catch (_: Exception) {
                    TokenSecurityError.UNKNOWN
                }
                return@withContext TokenVerificationResult.Rejected(
                    error = errorEnum,
                    message = json.optString("message", "Token verification failed on server"),
                    serverTimestamp = serverTimestamp
                )
            }

            val claimsJson = json.getJSONObject("claims")
            val claims = TokenClaims(
                uid = claimsJson.getString("uid"),
                email = (claimsJson.opt("email") as? String),
                emailVerified = claimsJson.optBoolean("emailVerified", false),
                issuer = claimsJson.getString("issuer"),
                audience = claimsJson.getString("audience"),
                issuedAt = claimsJson.getLong("issuedAt"),
                expiresAt = claimsJson.getLong("expiresAt"),
                roles = listOf("STUDENT")
            )

            val claimError = when {
                claims.uid.isBlank() -> TokenSecurityError.MALFORMED_TOKEN
                claims.issuer != trust.issuer -> TokenSecurityError.ISSUER_MISMATCH
                claims.audience != trust.projectId -> TokenSecurityError.AUDIENCE_MISMATCH
                claims.isExpired -> TokenSecurityError.EXPIRED_TOKEN
                else -> null
            }
            if (claimError != null) {
                return@withContext TokenVerificationResult.Rejected(
                    claimError, "Backend returned claims outside the configured Firebase identity boundary.",
                    serverTimestamp
                )
            }

            TokenVerificationResult.Verified(
                claims = claims,
                serverTimestamp = serverTimestamp,
                isLocallySimulated = false
            )
        } catch (e: Exception) {
            TokenVerificationResult.Rejected(
                error = TokenSecurityError.NETWORK_ERROR,
                message = "Token verification service was unavailable.",
                serverTimestamp = System.currentTimeMillis()
            )
        }
    }

    override suspend fun syncEntitlement(request: EntitlementSyncRequest): EntitlementSyncResponse =
        withContext(Dispatchers.IO) {
            val identity = request.firebaseIdentity
            if (identity == null || identity.userId != request.userId || identity.idToken.isBlank()) {
                return@withContext EntitlementSyncResponse(
                    status = EntitlementSyncStatus.UNAUTHENTICATED,
                    message = "Firebase authentication is required for entitlement synchronization."
                )
            }
            if (!isConfigured) return@withContext syncError("Entitlement backend is unavailable.")

            try {
                val body = JSONObject().apply {
                    put("userId", identity.userId)
                    put("cachedEntitlementId", request.cachedEntitlementId)
                    put("cachedUpdatedAt", request.cachedUpdatedAt)
                    put("clientTimestamp", request.clientTimestamp)
                    put("nonce", request.nonce)
                }
                val httpRequest = Request.Builder()
                    .url(backendBaseUrl.trimEnd('/') + "/entitlements/sync")
                    .header("Authorization", "Bearer " + identity.idToken)
                    .post(body.toString().toRequestBody(jsonMediaType))
                    .build()

                client.newCall(httpRequest).execute().use { response ->
                    when {
                        response.code == 401 || response.code == 403 ->
                            EntitlementSyncResponse(status = EntitlementSyncStatus.UNAUTHENTICATED)
                        !response.isSuccessful -> syncError("Entitlement server returned HTTP " + response.code)
                        else -> parseEntitlementSyncResponse(JSONObject(response.body?.string().orEmpty()))
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                syncError("Entitlement response was unavailable or malformed.")
            }
        }

    private fun syncError(message: String) =
        EntitlementSyncResponse(status = EntitlementSyncStatus.SERVER_ERROR, message = message)


    companion object {
        const val DEFAULT_SECURITY_ENDPOINT = ""
    }
}

internal fun parseEntitlementSyncResponse(json: JSONObject): EntitlementSyncResponse {
    val status = EntitlementSyncStatus.valueOf(json.requiredString("status"))
    val serverTimestamp = json.requiredLong("serverTimestamp")
    require(serverTimestamp > 0)
    if (status != EntitlementSyncStatus.UPDATED && status != EntitlementSyncStatus.REVOKED) {
        return EntitlementSyncResponse(status = status, serverTimestamp = serverTimestamp)
    }

    val grant = json.getJSONObject("entitlement")
    val entitlement = UserEntitlement(
        entitlementId = grant.requiredString("entitlementId"),
        userId = grant.requiredString("userId"),
        accessType = AccessType.valueOf(grant.requiredString("accessType")),
        planId = grant.nullableString("planId"),
        status = EntitlementStatus.valueOf(grant.requiredString("status")),
        startsAt = grant.requiredLong("startsAt"),
        expiresAt = if (grant.has("expiresAt") && grant.isNull("expiresAt")) null else grant.requiredLong("expiresAt"),
        source = EntitlementSource.valueOf(grant.requiredString("source")),
        createdAt = grant.requiredLong("createdAt"),
        updatedAt = grant.requiredLong("updatedAt"),
        issuer = grant.requiredString("issuer"),
        audience = grant.requiredString("audience")
    )
    return EntitlementSyncResponse(
        status = status,
        entitlement = entitlement,
        grantSignature = json.requiredString("grantSignature"),
        serverTimestamp = serverTimestamp
    )
}

private fun JSONObject.requiredString(name: String): String =
    (get(name) as? String)?.takeIf { it.isNotBlank() } ?: error("Invalid string field")

private fun JSONObject.nullableString(name: String): String? =
    if (has(name) && isNull(name)) null else requiredString(name)

private fun JSONObject.requiredLong(name: String): Long = when (val value = get(name)) {
    is Long -> value
    is Int -> value.toLong()
    else -> error("Invalid integer field")
}
