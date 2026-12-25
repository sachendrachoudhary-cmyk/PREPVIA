package com.example.data.remote.security

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.UUID
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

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
