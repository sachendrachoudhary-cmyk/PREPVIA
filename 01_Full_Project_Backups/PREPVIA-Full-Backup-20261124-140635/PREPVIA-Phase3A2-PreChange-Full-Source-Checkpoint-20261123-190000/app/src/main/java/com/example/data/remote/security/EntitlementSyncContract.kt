package com.example.data.remote.security

import com.example.data.entitlement.AccessType
import com.example.data.entitlement.EntitlementSource
import com.example.data.entitlement.EntitlementStatus
import com.example.data.entitlement.UserEntitlement
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.UUID

/**
 * PHASE 7C: Entitlement Synchronization Contract.
 *
 * Defines the contract for synchronizing user entitlements with the authoritative backend.
 *
 * Core Principles:
 * 1. The client NEVER self-authorizes paid access.
 * 2. Entitlement grants from the server are cryptographically verifiable.
 * 3. Client state cannot forge a PAID or ADMIN grant.
 * 4. Revocations from the server take immediate effect.
 * 5. Offline sync failures preserve existing cached access honestly (isCached = true, verifiedOnline = false).
 */

enum class EntitlementSyncStatus {
    /** Client's cached entitlement matches authoritative server record. */
    UP_TO_DATE,

    /** Server provided a fresh or updated entitlement grant. */
    UPDATED,

    /** Server has explicitly revoked the user's commercial grant. */
    REVOKED,

    /** Client session is missing, expired, or unauthenticated. */
    UNAUTHENTICATED,

    /** Backend service is unreachable or returned an error. */
    SERVER_ERROR
}

/**
 * Request payload to synchronize user entitlement with backend authority.
 */
data class EntitlementSyncRequest(
    val userId: String,
    val cachedEntitlementId: String? = null,
    val cachedUpdatedAt: Long = 0L,
    val clientTimestamp: Long = System.currentTimeMillis(),
    val nonce: String = UUID.randomUUID().toString()
)

/**
 * Server response for entitlement synchronization.
 */
data class EntitlementSyncResponse(
    val status: EntitlementSyncStatus,
    val entitlement: UserEntitlement? = null,
    val grantSignature: String? = null,
    val serverTimestamp: Long = System.currentTimeMillis(),
    val isLocallySimulated: Boolean = false,
    val message: String = ""
)

/**
 * Cryptographic grant signature validator for backend-issued entitlements.
 * Prevents client-side tampering of cached entitlement files or memory.
 */
object EntitlementGrantSignature {

    /**
     * Constructs the canonical string representation of an entitlement to be signed.
     */
    fun canonicalGrantString(entitlement: UserEntitlement): String {
        return listOf(
            entitlement.userId,
            entitlement.accessType.name,
            entitlement.status.name,
            entitlement.expiresAt?.toString() ?: "never",
            entitlement.source.name,
            entitlement.updatedAt.toString()
        ).joinToString(separator = "|")
    }

    /**
     * Signs an entitlement grant using server HMAC secret.
     */
    fun signGrant(entitlement: UserEntitlement, secretKey: ByteArray): String {
        val canonical = canonicalGrantString(entitlement)
        return PayloadIntegrityManager.computeHmacSha256(canonical, secretKey)
    }

    /**
     * Verifies that the entitlement grant signature matches the canonical representation using legacy symmetric HMAC.
     */
    @Deprecated("Legacy symmetric verification. In production use verifyGrantAsymmetric to avoid client-held secrets.")
    fun verifyGrant(
        entitlement: UserEntitlement,
        signature: String?,
        secretKey: ByteArray
    ): Boolean {
        if (signature.isNullOrBlank()) return false
        val expected = signGrant(entitlement, secretKey)
        return MessageDigest.isEqual(
            expected.toByteArray(StandardCharsets.UTF_8),
            signature.toByteArray(StandardCharsets.UTF_8)
        )
    }

    /**
     * Signs an entitlement grant using server PrivateKey (asymmetric).
     * SERVER-SIDE ONLY: Never invoked by client code in production.
     */
    fun signGrantAsymmetric(
        entitlement: UserEntitlement,
        privateKey: java.security.PrivateKey,
        algorithm: AsymmetricAlgorithm = AsymmetricAlgorithm.RSA_SHA256
    ): String {
        return AsymmetricGrantSigner.signGrant(entitlement, privateKey, algorithm)
    }

    /**
     * Verifies an entitlement grant using server PublicKey (asymmetric).
     * CLIENT-SIDE PRODUCTION STANDARD: Client holds ONLY the PublicKey. Zero private keys or
     * symmetric shared secrets are stored on or known to the client device.
     */
    fun verifyGrantAsymmetric(
        entitlement: UserEntitlement,
        signature: String?,
        publicKey: java.security.PublicKey,
        algorithm: AsymmetricAlgorithm = AsymmetricAlgorithm.RSA_SHA256
    ): Boolean {
        return AsymmetricGrantVerifier.verifyGrant(entitlement, signature, publicKey, algorithm)
    }
}
