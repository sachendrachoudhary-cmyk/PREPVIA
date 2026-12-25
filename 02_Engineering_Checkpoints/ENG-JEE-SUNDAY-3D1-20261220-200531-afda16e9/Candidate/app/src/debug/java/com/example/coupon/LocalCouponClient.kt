package com.example.coupon

import android.content.Context
import android.util.Base64
import com.example.BuildConfig
import com.example.data.auth.AuthenticationService
import com.example.data.auth.AuthenticationState
import com.example.data.entitlement.EntitlementService
import com.example.data.remote.security.EntitlementSyncStatus
import com.example.data.remote.security.parseEntitlementSyncResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.security.KeyFactory
import java.security.MessageDigest
import java.security.PublicKey
import java.security.spec.X509EncodedKeySpec
import java.util.UUID
import java.util.concurrent.TimeUnit

internal fun localCouponGrantKeys(): List<PublicKey> = listOfNotNull(testGrantKey)

private val testGrantKey: PublicKey? by lazy {
    BuildConfig.PREPVIA_COUPON_TEST_PUBLIC_KEY.takeIf { it.isNotEmpty() }?.let { encoded ->
        try {
            KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(Base64.decode(encoded, Base64.DEFAULT)))
        } catch (_: Exception) {
            null
        }
    }
}

internal sealed interface CouponResult {
    data class Preview(val label: String, val days: Int) : CouponResult
    data class Activated(val expiresAt: Long) : CouponResult
    data class Message(val text: String) : CouponResult
    data object Retry : CouponResult
}

internal class LocalCouponClient(private val context: Context) {
    private val auth = AuthenticationService.getInstance(context)
    private val entitlement = EntitlementService.getInstance(context)
    private val prefs = context.getSharedPreferences("local_coupon_requests", Context.MODE_PRIVATE)

    suspend fun submit(userId: String, code: String, redeem: Boolean): CouponResult = withContext(Dispatchers.IO) {
        val key = testGrantKey ?: return@withContext CouponResult.Message("Local coupon verification is not configured.")
        val session = auth.authState.value as? AuthenticationState.Authenticated
        val identity = auth.getFirebaseEntitlementIdentity()
        if (session?.identity?.userId != userId || identity?.userId != userId ||
            auth.authState.value != session
        ) return@withContext CouponResult.Message("Sign in online with the test account to continue.")

        val requestKey = Base64.encodeToString(
            MessageDigest.getInstance("SHA-256").digest((userId + "\u0000" + code).toByteArray(Charsets.UTF_8)),
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        )
        if (!redeem && prefs.contains(requestKey)) return@withContext CouponResult.Retry
        val json = JSONObject().put("action", if (redeem) "redeem" else "preview").put("code", code)
        if (redeem) {
            val requestId = prefs.getString(requestKey, null) ?: UUID.randomUUID().toString()
            if (!prefs.edit().putString(requestKey, requestId).commit()) {
                return@withContext CouponResult.Message("Could not save the retry reference. Try again.")
            }
            json.put("requestId", requestId)
        }

        val request = Request.Builder()
            .url("http://127.0.0.1:54321/functions/v1/coupon")
            .header("Authorization", "Bearer ${identity.idToken}")
            .post(json.toString().toRequestBody("application/json".toMediaType()))
            .build()

        val response = try {
            http.newCall(request).execute().use {
                if (!it.isSuccessful) return@withContext CouponResult.Message(
                    if (it.code == 401) "Your test sign-in expired. Sign in again."
                    else "The local coupon service is unavailable. Try again."
                )
                JSONObject(it.peekBody(32_769).string().also { body ->
                    if (body.toByteArray().size > 32_768) throw IOException("Coupon response too large")
                })
            }
        } catch (_: IOException) {
            return@withContext CouponResult.Message("Could not reach the local coupon service. Try again.")
        } catch (_: org.json.JSONException) {
            return@withContext CouponResult.Message("The coupon service returned an invalid response.")
        }

        if (auth.authState.value != session) {
            return@withContext CouponResult.Message("The signed-in account changed. Open the coupon screen again.")
        }
        val status = response.optString("status")
        if (!redeem && status == "ELIGIBLE") {
            val label = response.optString("label")
            val days = response.optInt("durationDays")
            if (label.isNotBlank() && days in 1..365) return@withContext CouponResult.Preview(label, days)
        }
        if (redeem && status == "REDEMPTION_RECORDED") {
            val signed = try {
                response.optJSONObject("entitlementSync")?.let(::parseEntitlementSyncResponse)
            } catch (_: org.json.JSONException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            } catch (_: IllegalStateException) {
                null
            }
            val grant = signed?.entitlement
            val expiry = grant?.expiresAt
            if (signed?.status == EntitlementSyncStatus.UPDATED && grant != null && expiry != null &&
                grant.entitlementId == response.optString("redemptionId") &&
                entitlement.applyVerifiedPromotionalGrant(grant, signed.grantSignature, key, session)
            ) {
                prefs.edit().remove(requestKey).apply()
                return@withContext CouponResult.Activated(expiry)
            }
            return@withContext CouponResult.Message(
                "Redemption is recorded, but access could not be verified. Retry with the same code."
            )
        }
        if (redeem && status in terminalStatuses) prefs.edit().remove(requestKey).apply()
        CouponResult.Message(when (status) {
            "INVALID_CODE" -> "This coupon code is invalid."
            "EXPIRED" -> "This coupon has expired."
            "ACTIVE_PAID_ACCESS" -> "Your paid access is active. The coupon was not used."
            "ACTIVE_PROMOTIONAL_ACCESS" -> "You already have active promotional access."
            "ALREADY_REDEEMED" -> "This coupon was already redeemed."
            "LIMIT_REACHED" -> "This coupon has reached its use limit."
            "INELIGIBLE" -> "This account is not eligible for the offer."
            "ELIGIBILITY_UNAVAILABLE" -> "The local test account is not ready for redemption."
            else -> "This coupon is unavailable. Try again."
        })
    }

    private companion object {
        val terminalStatuses = setOf(
            "INVALID_CODE", "EXPIRED", "ACTIVE_PAID_ACCESS", "ACTIVE_PROMOTIONAL_ACCESS",
            "ALREADY_REDEEMED", "LIMIT_REACHED", "INELIGIBLE", "UNAVAILABLE", "REQUEST_CONFLICT"
        )
        val http = OkHttpClient.Builder()
            .followRedirects(false)
            .followSslRedirects(false)
            .callTimeout(15, TimeUnit.SECONDS)
            .build()
    }
}
