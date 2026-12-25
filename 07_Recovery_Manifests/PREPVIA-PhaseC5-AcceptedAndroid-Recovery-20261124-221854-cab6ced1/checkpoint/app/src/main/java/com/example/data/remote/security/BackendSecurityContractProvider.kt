package com.example.data.remote.security

import com.example.data.entitlement.AccessType
import com.example.data.entitlement.EntitlementSource
import com.example.data.entitlement.EntitlementStatus
import com.example.data.entitlement.UserEntitlement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.util.concurrent.ConcurrentHashMap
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
    val okHttpClient: OkHttpClient? = null
) : BackendSecurityContractProvider {

    override val boundary: VerificationBoundary = VerificationBoundary.REQUIRES_EXTERNAL_VERIFICATION

    override val isConfigured: Boolean
        get() = backendBaseUrl.isNotBlank() && !backendBaseUrl.contains("internal")

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private val client: OkHttpClient by lazy {
        okHttpClient ?: OkHttpClient.Builder()
            .connectTimeout(15L, TimeUnit.SECONDS)
            .readTimeout(30L, TimeUnit.SECONDS)
            .build()
    }

    override suspend fun verifyToken(request: TokenVerificationRequest): TokenVerificationResult = withContext(Dispatchers.IO) {
        if (!isConfigured) {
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
                put("expectedAudience", request.expectedAudience)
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
                email = claimsJson.optString("email", null),
                emailVerified = claimsJson.optBoolean("emailVerified", false),
                issuer = claimsJson.getString("issuer"),
                audience = claimsJson.getString("audience"),
                issuedAt = claimsJson.getLong("issuedAt"),
                expiresAt = claimsJson.getLong("expiresAt"),
                roles = listOf("STUDENT")
            )

            TokenVerificationResult.Verified(
                claims = claims,
                serverTimestamp = serverTimestamp,
                isLocallySimulated = false
            )
        } catch (e: Exception) {
            TokenVerificationResult.Rejected(
                error = TokenSecurityError.NETWORK_ERROR,
                message = "Network error during token verification: ${e.message}",
                serverTimestamp = System.currentTimeMillis()
            )
        }
    }

    override suspend fun syncEntitlement(request: EntitlementSyncRequest): EntitlementSyncResponse = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext EntitlementSyncResponse(
                status = EntitlementSyncStatus.SERVER_ERROR,
                serverTimestamp = System.currentTimeMillis(),
                isLocallySimulated = false,
                message = "Backend security gateway not deployed."
            )
        }

        try {
            val url = "$backendBaseUrl/entitlements/sync"
            val bodyJson = JSONObject().apply {
                put("userId", request.userId)
                put("cachedEntitlementId", request.cachedEntitlementId)
                put("cachedUpdatedAt", request.cachedUpdatedAt)
                put("clientTimestamp", request.clientTimestamp)
                put("nonce", request.nonce)
            }

            val httpRequest = Request.Builder()
                .url(url)
                .post(bodyJson.toString().toRequestBody(jsonMediaType))
                .build()

            val response = client.newCall(httpRequest).execute()
            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                return@withContext EntitlementSyncResponse(
                    status = EntitlementSyncStatus.SERVER_ERROR,
                    serverTimestamp = System.currentTimeMillis(),
                    message = "HTTP ${response.code}"
                )
            }

            val json = JSONObject(responseBody)
            val statusStr = json.optString("status", "SERVER_ERROR")
            val status = try {
                EntitlementSyncStatus.valueOf(statusStr)
            } catch (_: Exception) {
                EntitlementSyncStatus.SERVER_ERROR
            }

            val grantSignature = json.optString("grantSignature", null)
            val serverTimestamp = json.optLong("serverTimestamp", System.currentTimeMillis())

            EntitlementSyncResponse(
                status = status,
                grantSignature = grantSignature,
                serverTimestamp = serverTimestamp,
                isLocallySimulated = false
            )
        } catch (e: Exception) {
            EntitlementSyncResponse(
                status = EntitlementSyncStatus.SERVER_ERROR,
                serverTimestamp = System.currentTimeMillis(),
                message = "Network failure: ${e.message}"
            )
        }
    }

    companion object {
        const val DEFAULT_SECURITY_ENDPOINT = "https://gateway.aiteachingengine.internal/api/v1"
    }
}

