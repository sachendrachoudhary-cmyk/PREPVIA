package com.example.data.billing

import com.example.data.entitlement.AccessType
import com.example.data.entitlement.EntitlementSource
import com.example.data.entitlement.EntitlementStatus
import com.example.data.entitlement.UserEntitlement
import com.example.data.remote.security.EntitlementGrantSignature
import com.example.data.remote.security.VerificationBoundary
import java.util.UUID

/**
 * PHASE 7D: Backend Purchase Verification Contract.
 *
 * Enforces the Client Non-Authority Rule:
 * The Android client must NEVER elevate its own entitlement upon receiving a purchase token.
 * It must submit the purchase token to the backend, which validates the receipt, creates an
 * authoritative entitlement grant, cryptographically signs it, and returns it to the client.
 */

/**
 * Payload sent to the backend server to verify a Google Play purchase.
 */
data class PurchaseVerificationRequest(
    val userId: String,
    val productId: String,
    val purchaseToken: String,
    val orderId: String,
    val signature: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val nonce: String = UUID.randomUUID().toString()
)

/**
 * Response from the backend server after verifying the purchase with Google Play.
 */
data class PurchaseVerificationResponse(
    val isVerified: Boolean,
    val entitlement: UserEntitlement?,
    val grantSignature: String?,
    val errorCode: String? = null,
    val errorMessage: String? = null,
    val boundary: VerificationBoundary = VerificationBoundary.LOCALLY_VERIFIABLE
)

/**
 * Interface for verifying purchase receipts with the backend.
 */
interface BackendPurchaseVerifier {
    val boundary: VerificationBoundary

    suspend fun verifyPurchase(request: PurchaseVerificationRequest): PurchaseVerificationResponse
}

/**
 * Production remote purchase verifier delegating to Google Cloud Run / AI Gateway.
 * Requires live Google Play Developer API (androidpublisher v3) setup in GCP.
 */
class RemoteBackendPurchaseVerifier(
    private val backendBaseUrl: String
) : BackendPurchaseVerifier {

    override val boundary: VerificationBoundary = VerificationBoundary.REQUIRES_EXTERNAL_VERIFICATION

    val isConfigured: Boolean get() = backendBaseUrl.isNotBlank() && backendBaseUrl.startsWith("https://")

    override suspend fun verifyPurchase(request: PurchaseVerificationRequest): PurchaseVerificationResponse {
        if (!isConfigured) {
            return PurchaseVerificationResponse(
                isVerified = false,
                entitlement = null,
                grantSignature = null,
                errorCode = "REMOTE_BACKEND_UNCONFIGURED",
                errorMessage = "Remote backend URL not configured; external deployment pending (YELLOW)",
                boundary = boundary
            )
        }

        // Live production call would execute POST to /api/v1/billing/verify-purchase
        // Handled gracefully as external verification pending
        return PurchaseVerificationResponse(
            isVerified = false,
            entitlement = null,
            grantSignature = null,
            errorCode = "EXTERNAL_DEPLOYMENT_PENDING",
            errorMessage = "Live Google Play Developer API verification pending external setup (YELLOW)",
            boundary = boundary
        )
    }
}
