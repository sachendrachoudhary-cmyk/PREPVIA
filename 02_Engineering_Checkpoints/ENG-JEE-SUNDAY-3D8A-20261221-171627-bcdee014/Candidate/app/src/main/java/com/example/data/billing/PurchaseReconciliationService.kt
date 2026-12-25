package com.example.data.billing

import com.example.data.entitlement.EntitlementService
import com.example.data.entitlement.UserEntitlement
import com.example.data.remote.security.AsymmetricAlgorithm
import java.security.PublicKey

/**
 * Result of the restore / reconciliation operation.
 */
sealed class ReconciliationResult {
    data class Restored(
        val entitlement: UserEntitlement,
        val restoredProductIds: List<String>,
        val message: String
    ) : ReconciliationResult()

    data class NoPurchasesFound(
        val message: String = "No active Google Play purchases found for this Google account."
    ) : ReconciliationResult()

    data class Failure(
        val errorCode: String,
        val errorMessage: String
    ) : ReconciliationResult()
}

/**
 * PHASE 7F: Purchase Reconciliation & Restore Service.
 *
 * Implements the mandatory Google Play "Restore Purchases" CUJ:
 * 1. Checks local or cached Play Billing tokens.
 * 2. Sends active tokens to authoritative backend verifier.
 * 3. Verifies server grant signature using asymmetric PublicKey (zero client-held secrets).
 * 4. Authoritatively restores access in EntitlementService without altering Room learning history.
 */
class PurchaseReconciliationService(
    private val billingManager: BillingManager,
    private val verifier: BackendPurchaseVerifier,
    private val entitlementService: EntitlementService,
    private val serverPublicKey: PublicKey,
    private val algorithm: AsymmetricAlgorithm = AsymmetricAlgorithm.RSA_SHA256
) {

    /**
     * Executes purchase restoration and synchronization.
     */
    suspend fun restorePurchases(userId: String): ReconciliationResult {
        // Step 1: Ensure connected to Play Billing
        if (billingManager.connectionState.value != BillingConnectionState.CONNECTED) {
            val connected = billingManager.startConnection()
            if (!connected) {
                return ReconciliationResult.Failure(
                    errorCode = "BILLING_UNAVAILABLE",
                    errorMessage = "Unable to connect to Google Play Billing"
                )
            }
        }

        val activePurchases = billingManager.queryPurchases().filter {
            it.purchaseState == PurchaseState.PURCHASED && it.purchaseToken.isNotBlank()
        }
        val primaryPurchase = activePurchases.firstOrNull() ?: return ReconciliationResult.NoPurchasesFound()
        val request = PurchaseVerificationRequest(
            userId = userId,
            productId = primaryPurchase.productId,
            purchaseToken = primaryPurchase.purchaseToken,
            orderId = primaryPurchase.orderId,
            signature = primaryPurchase.signature
        )

        val verificationResponse = verifier.verifyPurchase(request)
        if (!verificationResponse.isVerified || verificationResponse.entitlement == null || verificationResponse.grantSignature == null) {
            return ReconciliationResult.Failure(
                errorCode = verificationResponse.errorCode ?: "RESTORATION_VERIFICATION_FAILED",
                errorMessage = verificationResponse.errorMessage ?: "Backend rejected restoration token"
            )
        }

        if (!entitlementService.applyVerifiedGrant(
                verificationResponse.entitlement, verificationResponse.grantSignature, serverPublicKey, algorithm
            )
        ) {
            return ReconciliationResult.Failure(
                errorCode = "INVALID_SERVER_SIGNATURE",
                errorMessage = "Restored grant failed signature or account validation"
            )
        }

        return ReconciliationResult.Restored(
            entitlement = verificationResponse.entitlement,
            restoredProductIds = listOf(primaryPurchase.productId),
            message = "Successfully restored ${primaryPurchase.productId} access."
        )
    }
}
