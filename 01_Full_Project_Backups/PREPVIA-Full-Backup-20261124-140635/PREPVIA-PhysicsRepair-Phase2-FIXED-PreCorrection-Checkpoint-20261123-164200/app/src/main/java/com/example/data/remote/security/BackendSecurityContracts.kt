package com.example.data.remote.security

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * PHASE 7C: Backend Security Contracts Architecture.
 *
 * This file defines the formal security contracts between the Android client,
 * the backend AI Gateway, and identity/entitlement verification services.
 *
 * Core Principle:
 * - Backend security contracts can be fully specified, implemented, and tested locally.
 * - Live cloud operations (Firebase configuration, production backend deployment,
 *   and external token verification against identitytoolkit.googleapis.com)
 *   strictly require external verification.
 */

/**
 * Explicit classification of verification boundaries.
 */
enum class VerificationBoundary {
    /**
     * Fully verifiable in local execution, JVM unit tests, and Robolectric test harnesses.
     * Requires zero external cloud connections or live credentials.
     */
    LOCALLY_VERIFIABLE,

    /**
     * Strictly requires external cloud infrastructure, live DNS, signed google-services.json,
     * Google Cloud IAM, or deployed backend endpoints to verify end-to-end.
     */
    REQUIRES_EXTERNAL_VERIFICATION
}

/**
 * Catalog of capabilities and their verification boundary classification.
 */
enum class SecurityCapability(
    val boundary: VerificationBoundary,
    val description: String
) {
    TOKEN_SCHEMA_VALIDATION(
        VerificationBoundary.LOCALLY_VERIFIABLE,
        "Validates structural schema, required headers, and base64 formatting of tokens"
    ),
    TOKEN_EXPIRATION_CHECK(
        VerificationBoundary.LOCALLY_VERIFIABLE,
        "Determines token expiry and enforces strict rejection of expired sessions"
    ),
    ISSUER_AUDIENCE_ENFORCEMENT(
        VerificationBoundary.LOCALLY_VERIFIABLE,
        "Enforces cryptographic token audience and expected issuer domain boundaries"
    ),
    PAYLOAD_HMAC_INTEGRITY(
        VerificationBoundary.LOCALLY_VERIFIABLE,
        "Calculates and validates HMAC-SHA256 digests on request payloads to prevent tampering"
    ),
    REPLAY_ATTACK_PREVENTION(
        VerificationBoundary.LOCALLY_VERIFIABLE,
        "Enforces strict timestamp freshness windows and tracks nonces to reject replay attempts"
    ),
    CLOCK_SKEW_TOLERANCE(
        VerificationBoundary.LOCALLY_VERIFIABLE,
        "Enforces bounded maximum clock skew (±5 minutes) between client and server"
    ),
    ENTITLEMENT_SYNC_SCHEMA(
        VerificationBoundary.LOCALLY_VERIFIABLE,
        "Validates serializable request/response schemas for entitlement synchronizations"
    ),
    ENTITLEMENT_GRANT_VERIFICATION(
        VerificationBoundary.LOCALLY_VERIFIABLE,
        "Verifies cryptographic signatures on backend entitlement grants before applying upgrades"
    ),
    OFFLINE_DATA_PRESERVATION(
        VerificationBoundary.LOCALLY_VERIFIABLE,
        "Guarantees 100% preservation of local Room database across auth/entitlement changes"
    ),
    FIREBASE_PROJECT_PROVISIONING(
        VerificationBoundary.REQUIRES_EXTERNAL_VERIFICATION,
        "Provisioning of live Firebase Project and google-services.json in Firebase Console"
    ),
    GOOGLE_SERVICES_JSON_REGISTRATION(
        VerificationBoundary.REQUIRES_EXTERNAL_VERIFICATION,
        "Placement of production google-services.json matching APK SHA-256 certificate"
    ),
    LIVE_OAUTH_TOKEN_EXCHANGE(
        VerificationBoundary.REQUIRES_EXTERNAL_VERIFICATION,
        "Live token exchange against Google Identity / Firebase identitytoolkit endpoints"
    ),
    BACKEND_CLOUD_RUN_DEPLOYMENT(
        VerificationBoundary.REQUIRES_EXTERNAL_VERIFICATION,
        "Deployment of production AI Gateway container on Cloud Run / GKE with managed TLS"
    ),
    LIVE_BILLING_WEBHOOKS(
        VerificationBoundary.REQUIRES_EXTERNAL_VERIFICATION,
        "External webhook notifications from Google Play Real-Time Developer Notifications (RTDN)"
    )
}

/**
 * Request payload for backend token verification.
 */
data class TokenVerificationRequest(
    val idToken: String,
    val clientTimestamp: Long = System.currentTimeMillis(),
    val nonce: String = UUID.randomUUID().toString(),
    val clientVersion: String = "1.0",
    val expectedAudience: String = DEFAULT_AUDIENCE,
    val expectedIssuer: String = DEFAULT_ISSUER
) {
    companion object {
        const val DEFAULT_AUDIENCE = "neet-ai-teaching-engine"
        const val DEFAULT_ISSUER = "https://securetoken.google.com/neet-ai-teaching-engine"
    }
}

/**
 * Standardized claims extracted from a verified token.
 */
data class TokenClaims(
    val uid: String,
    val email: String? = null,
    val emailVerified: Boolean = false,
    val issuer: String,
    val audience: String,
    val issuedAt: Long,
    val expiresAt: Long,
    val authTime: Long = issuedAt,
    val roles: List<String> = listOf("STUDENT"),
    val customClaims: Map<String, String> = emptyMap()
) {
    val isExpired: Boolean
        get() = System.currentTimeMillis() >= expiresAt

    fun hasRole(role: String): Boolean = roles.contains(role)
}

/**
 * Standardized token verification errors.
 */
enum class TokenSecurityError {
    EXPIRED_TOKEN,
    INVALID_SIGNATURE,
    ISSUER_MISMATCH,
    AUDIENCE_MISMATCH,
    MALFORMED_TOKEN,
    REVOKED_TOKEN,
    FUTURE_TOKEN,
    REPLAY_DETECTED,
    PROVIDER_UNAVAILABLE,
    NETWORK_ERROR,
    UNKNOWN
}

/**
 * Result of backend token verification.
 */
sealed class TokenVerificationResult {
    data class Verified(
        val claims: TokenClaims,
        val serverTimestamp: Long = System.currentTimeMillis(),
        val isLocallySimulated: Boolean = false
    ) : TokenVerificationResult()

    data class Rejected(
        val error: TokenSecurityError,
        val message: String,
        val serverTimestamp: Long = System.currentTimeMillis()
    ) : TokenVerificationResult()
}

/**
 * Standard security headers used across all backend interactions.
 */
object BackendSecurityHeaders {
    const val AUTHORIZATION = "Authorization"
    const val HEADER_REQUEST_ID = "X-Request-Id"
    const val HEADER_TIMESTAMP = "X-Timestamp"
    const val HEADER_CLIENT_TIMESTAMP = "X-Client-Timestamp"
    const val HEADER_CLIENT_VERSION = "X-Client-Version"
    const val HEADER_APP_VERSION = "X-App-Version"
    const val HEADER_USER_ID = "X-User-Id"
    const val HEADER_NONCE = "X-Nonce"
    const val HEADER_PAYLOAD_SIGNATURE = "X-Payload-Signature"

    /**
     * Builds standardized backend security headers.
     */
    fun buildHeaders(
        token: String? = null,
        userId: String? = null,
        requestId: String = UUID.randomUUID().toString(),
        clientVersion: String = "1.0",
        timestamp: Long = System.currentTimeMillis(),
        nonce: String = UUID.randomUUID().toString(),
        payload: String? = null,
        hmacKey: ByteArray? = null
    ): Map<String, String> {
        val headers = mutableMapOf<String, String>()
        headers[HEADER_REQUEST_ID] = requestId
        headers[HEADER_CLIENT_VERSION] = clientVersion
        headers[HEADER_TIMESTAMP] = timestamp.toString()
        headers[HEADER_NONCE] = nonce

        if (!token.isNullOrBlank()) {
            headers[AUTHORIZATION] = "Bearer $token"
        }
        if (!userId.isNullOrBlank()) {
            headers[HEADER_USER_ID] = userId
        }
        if (payload != null && hmacKey != null) {
            headers[HEADER_PAYLOAD_SIGNATURE] = PayloadIntegrityManager.computeHmacSha256(payload, hmacKey)
        }

        return headers
    }
}

/**
 * Cryptographic utility for payload integrity verification.
 */
object PayloadIntegrityManager {
    private const val HMAC_ALGORITHM = "HmacSHA256"
    private const val SHA256_ALGORITHM = "SHA-256"

    /**
     * Computes HMAC-SHA256 digest formatted as a hex string.
     */
    fun computeHmacSha256(payload: String, secretKey: ByteArray): String {
        val secretKeySpec = SecretKeySpec(secretKey, HMAC_ALGORITHM)
        val mac = Mac.getInstance(HMAC_ALGORITHM)
        mac.init(secretKeySpec)
        val bytes = mac.doFinal(payload.toByteArray(StandardCharsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    /**
     * Validates that payload matches expected HMAC signature in constant time.
     */
    fun verifyHmacSha256(payload: String, signature: String, secretKey: ByteArray): Boolean {
        val expected = computeHmacSha256(payload, secretKey)
        return MessageDigest.isEqual(
            expected.toByteArray(StandardCharsets.UTF_8),
            signature.toByteArray(StandardCharsets.UTF_8)
        )
    }

    /**
     * Computes raw SHA-256 hash of payload formatted as hex string.
     */
    fun computeSha256(payload: String): String {
        val md = MessageDigest.getInstance(SHA256_ALGORITHM)
        val bytes = md.digest(payload.toByteArray(StandardCharsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

/**
 * Replay protection contract enforcing timestamp freshness and nonce uniqueness.
 */
object ReplayProtectionContract {
    /** Maximum clock skew permitted: 5 minutes (300,000 ms). */
    const val MAX_CLOCK_SKEW_MS: Long = 5 * 60 * 1000L

    private val seenNonces = ConcurrentHashMap<String, Long>()

    /**
     * Verifies if client timestamp is within acceptable server window.
     */
    fun isTimestampValid(
        clientTimestamp: Long,
        serverTimestamp: Long = System.currentTimeMillis(),
        maxSkewMs: Long = MAX_CLOCK_SKEW_MS
    ): Boolean {
        val delta = Math.abs(serverTimestamp - clientTimestamp)
        return delta <= maxSkewMs
    }

    /**
     * Validates and records nonce. Returns false if nonce was previously recorded within active window.
     */
    fun validateAndRecordNonce(nonce: String, timestamp: Long = System.currentTimeMillis()): Boolean {
        pruneExpiredNonces(timestamp)
        if (seenNonces.containsKey(nonce)) {
            return false // Replay detected
        }
        seenNonces[nonce] = timestamp
        return true
    }

    /**
     * Clears recorded nonces older than MAX_CLOCK_SKEW_MS.
     */
    fun pruneExpiredNonces(currentTime: Long = System.currentTimeMillis()) {
        val threshold = currentTime - (MAX_CLOCK_SKEW_MS * 2)
        val iterator = seenNonces.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (entry.value < threshold) {
                iterator.remove()
            }
        }
    }

    /**
     * Resets the replay cache (useful for testing).
     */
    fun resetForTesting() {
        seenNonces.clear()
    }
}
