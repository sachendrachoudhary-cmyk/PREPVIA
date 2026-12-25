package com.example.data.remote.security


import com.example.data.entitlement.UserEntitlement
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

/** Authenticated session evidence supplied by the Android authentication service. */
class FirebaseEntitlementIdentity internal constructor(val userId: String, internal val idToken: String)

/**
 * Request to synchronize user entitlement with the backend authority.
 * Firebase authorization is transported separately in the request header.
 */
data class EntitlementSyncRequest(
    val userId: String,
    val cachedEntitlementId: String? = null,
    val cachedUpdatedAt: Long = 0L,
    val clientTimestamp: Long = System.currentTimeMillis(),
    val nonce: String = UUID.randomUUID().toString(),
    val firebaseIdentity: FirebaseEntitlementIdentity? = null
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
            "prepvia-entitlement-v2",
            entitlement.issuer,
            entitlement.audience,
            entitlement.entitlementId,
            entitlement.userId,
            entitlement.accessType.name,
            entitlement.planId,
            entitlement.status.name,
            entitlement.startsAt.toString(),
            entitlement.expiresAt?.toString(),
            entitlement.source.name,
            entitlement.createdAt.toString(),
            entitlement.updatedAt.toString()
        ).joinToString(separator = "") { field ->
            if (field == null) "-1:" else field.toByteArray(Charsets.UTF_8).size.toString() + ":" + field
        }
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
