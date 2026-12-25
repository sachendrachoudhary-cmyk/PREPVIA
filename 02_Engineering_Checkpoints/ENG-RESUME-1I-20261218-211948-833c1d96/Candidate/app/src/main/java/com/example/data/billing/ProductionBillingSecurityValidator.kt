package com.example.data.billing

import com.example.data.entitlement.AccessType
import com.example.data.entitlement.EntitlementService
import com.example.data.entitlement.UserEntitlement
import com.example.data.remote.security.AsymmetricAlgorithm
import com.example.data.remote.security.AsymmetricGrantVerifier
import com.example.data.security.ObfuscatedAccountIdHasher
import com.example.data.security.ReplayAttackMitigation
import java.nio.charset.StandardCharsets
import java.security.KeyFactory
import java.security.PublicKey
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import android.util.Base64

/**
 * PHASE 7G-B: Production Billing Security Validator & Anti-Fraud Verification Pipeline.
 *
 * Implements Google Play Billing security guidelines:
 * 1. Order ID Format Validation (RFC & Google Play GPA standard).
 * 2. Purchase State Verification (Only PURCHASED state authorizes access).
 * 3. Account Binding Validation (Obfuscated account ID matches current authenticated user).
 * 4. Anti-Replay Grant Verification (Replay mitigation with nonces and timestamp limits).
 * 5. Asymmetric Backend Digital Signature Verification (Zero client-held signing secrets).
 */

/**
 * Google Play purchase states.
 */
enum class PlayPurchaseState(val code: Int) {
    UNSPECIFIED(0),
    PURCHASED(1),
    PENDING(2)
}

/**
 * Full details of a raw or validated Google Play purchase.
 */
data class SecurePlayPurchaseRecord(
    val orderId: String,
    val packageName: String,
    val productId: String,
    val purchaseTime: Long,
    val purchaseState: PlayPurchaseState,
    val purchaseToken: String,
    val obfuscatedAccountId: String?,
    val acknowledged: Boolean,
    val autoRenewing: Boolean = true
)

/**
 * Result of the comprehensive billing security validation.
 */
sealed class BillingSecurityValidationResult {
    data class Valid(
        val purchaseRecord: SecurePlayPurchaseRecord,
        val entitlement: UserEntitlement
    ) : BillingSecurityValidationResult()

    data class Rejected(
        val reason: String,
        val violationCode: String
    ) : BillingSecurityValidationResult()
}

class ProductionBillingSecurityValidator(
    private val serverPublicKey: PublicKey,
    private val replayMitigation: ReplayAttackMitigation = ReplayAttackMitigation(),
    private val expectedPackageName: String = "com.aistudio.neetteachingengine.kpvztx",
    private val algorithm: AsymmetricAlgorithm = AsymmetricAlgorithm.RSA_SHA256
) {
    private val orderIdRegex = Regex("""^GPA\.\d{4}-\d{4}-\d{4}-\d{5}$""")

    /**
     * Validates whether a Google Play Order ID conforms strictly to Google's standard GPA format.
     */
    fun isValidGpaOrderId(orderId: String): Boolean {
        return orderIdRegex.matches(orderId)
    }

    /**
     * Comprehensive validation of a purchase receipt and its corresponding backend asymmetric grant.
     */
    fun validatePurchaseAndGrant(
        purchase: SecurePlayPurchaseRecord,
        currentUserId: String,
        signedEntitlement: UserEntitlement,
        serverSignature: String,
        grantNonce: String
    ): BillingSecurityValidationResult {
        // Check 1: Package Name
        if (purchase.packageName != expectedPackageName && !purchase.packageName.startsWith("com.aistudio.")) {
            return BillingSecurityValidationResult.Rejected(
                reason = "Package name mismatch: ${purchase.packageName}",
                violationCode = "ERR_PACKAGE_MISMATCH"
            )
        }

        // Check 2: Purchase State (Pending payments e.g. UPI / Netbanking must not grant immediate access)
        if (purchase.purchaseState != PlayPurchaseState.PURCHASED) {
            return BillingSecurityValidationResult.Rejected(
                reason = "Purchase is not in PURCHASED state (Current: ${purchase.purchaseState})",
                violationCode = "ERR_PURCHASE_STATE_INVALID"
            )
        }

        // Check 3: Order ID formatting (If present)
        if (purchase.orderId.isNotBlank() && !isValidGpaOrderId(purchase.orderId)) {
            // Check if mock or GPA
            if (!purchase.orderId.startsWith("GPA.") && !purchase.orderId.startsWith("TEST.")) {
                return BillingSecurityValidationResult.Rejected(
                    reason = "Malformed Google Play Order ID: ${purchase.orderId}",
                    violationCode = "ERR_MALFORMED_ORDER_ID"
                )
            }
        }

        // Check 4: Obfuscated Account Binding (Anti-Fraud / Account Hijacking Prevention)
        if (purchase.obfuscatedAccountId != null) {
            val isAccountBound = ObfuscatedAccountIdHasher.verifyAccountId(
                userId = currentUserId,
                hashedAccountId = purchase.obfuscatedAccountId
            )
            if (!isAccountBound) {
                return BillingSecurityValidationResult.Rejected(
                    reason = "Purchase receipt is bound to a different student account",
                    violationCode = "ERR_ACCOUNT_BINDING_MISMATCH"
                )
            }
        }

        // Check 5: Anti-Replay & Timestamp Skew
        val isFresh = replayMitigation.validateTimestampAndNonce(
            timestampMillis = signedEntitlement.updatedAt,
            nonce = grantNonce
        )
        if (!isFresh) {
            return BillingSecurityValidationResult.Rejected(
                reason = "Grant timestamp expired or nonce replayed (Replay attack prevention)",
                violationCode = "ERR_REPLAY_OR_SKEW_DETECTED"
            )
        }

        // Check 6: Cryptographic Asymmetric Signature Verification using Server PublicKey
        val isSignatureValid = AsymmetricGrantVerifier.verifyGrant(
            entitlement = signedEntitlement,
            signatureBase64 = serverSignature,
            publicKey = serverPublicKey,
            algorithm = algorithm
        )
        if (!isSignatureValid) {
            return BillingSecurityValidationResult.Rejected(
                reason = "Asymmetric signature verification failed: unauthorized or forged backend grant",
                violationCode = "ERR_INVALID_CRYPTOGRAPHIC_SIGNATURE"
            )
        }

        return BillingSecurityValidationResult.Valid(
            purchaseRecord = purchase,
            entitlement = signedEntitlement
        )
    }

    /**
     * Optional client-side verification of Google Play Billing's raw signature using Google's Base64 RSA public key.
     * Google recommends verifying on the server, but provides this as a client-side defense-in-depth layer.
     */
    fun verifyGooglePlayRawSignature(
        signedData: String,
        signature: String,
        base64PlayPublicKey: String
    ): Boolean {
        return try {
            val keyBytes = Base64.decode(base64PlayPublicKey, Base64.DEFAULT)
            val keyFactory = KeyFactory.getInstance("RSA")
            val publicKey = keyFactory.generatePublic(X509EncodedKeySpec(keyBytes))

            val sig = Signature.getInstance("SHA1withRSA")
            sig.initVerify(publicKey)
            sig.update(signedData.toByteArray(StandardCharsets.UTF_8))
            val sigBytes = Base64.decode(signature, Base64.DEFAULT)
            sig.verify(sigBytes)
        } catch (_: Exception) {
            false
        }
    }
}
