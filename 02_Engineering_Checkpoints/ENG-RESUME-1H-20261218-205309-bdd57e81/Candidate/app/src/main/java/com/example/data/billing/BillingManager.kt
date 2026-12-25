package com.example.data.billing

import android.content.Context
import com.example.data.entitlement.EntitlementService
import com.example.data.entitlement.UserEntitlement
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * PHASE 7D: Google Play Billing Gateway Interface & Implementations.
 *
 * Provides a clean boundary separating the presentation layer from Google Play Billing
 * client internals, with deterministic local test harnesses and deployment status tracking.
 */

/**
 * High-level unified outcome of a full purchase-and-verification operation.
 */
sealed class PurchaseFlowOutcome {
    data class Success(
        val entitlement: UserEntitlement,
        val purchaseRecord: BillingPurchaseRecord
    ) : PurchaseFlowOutcome()

    data class UserCanceled(val message: String) : PurchaseFlowOutcome()

    data class Failure(
        val errorCode: String,
        val errorMessage: String
    ) : PurchaseFlowOutcome()
}

/**
 * Common billing gateway interface.
 */
interface BillingManager {
    val connectionState: StateFlow<BillingConnectionState>
    val deploymentStatus: BillingDeploymentStatus

    suspend fun startConnection(): Boolean
    suspend fun disconnect()
    suspend fun queryProductDetails(productIds: List<String> = emptyList()): List<BillingProductDetails>
    suspend fun launchPurchaseFlow(productId: String): BillingPurchaseResult
    suspend fun queryPurchases(): List<BillingPurchaseRecord>
    suspend fun acknowledgePurchase(purchaseToken: String): Boolean

    /**
     * Executes the end-to-end purchase and backend verification flow:
     * 1. Launches purchase flow
     * 2. Submits receipt to backend verifier (enforcing Client Non-Authority)
     * 3. Verifies server signature on grant
     * 4. Acknowledges purchase with Google Play
     * 5. Updates EntitlementService with verified grant
     */
    suspend fun purchaseAndVerify(
        userId: String,
        productId: String,
        verifier: BackendPurchaseVerifier,
        entitlementService: EntitlementService,
        publicKey: java.security.PublicKey,
        algorithm: com.example.data.remote.security.AsymmetricAlgorithm = com.example.data.remote.security.AsymmetricAlgorithm.RSA_SHA256
    ): PurchaseFlowOutcome
}

/**
 * Production adapter designed for Google Play Billing Library.
 * Reports YELLOW_LOCALLY_PREPARED deployment status pending external Play Console linking.
 */
class ProductionGooglePlayBillingAdapter(
    private val context: Context,
    private val backendVerifier: BackendPurchaseVerifier
) : BillingManager {

    private val _connectionState = MutableStateFlow(BillingConnectionState.DISCONNECTED)
    override val connectionState: StateFlow<BillingConnectionState> = _connectionState.asStateFlow()

    override val deploymentStatus: BillingDeploymentStatus = BillingDeploymentStatus.YELLOW_LOCALLY_PREPARED

    override suspend fun startConnection(): Boolean {
        // Safe check for Google Play Services presence in environment
        _connectionState.value = BillingConnectionState.UNAVAILABLE
        return false
    }

    override suspend fun disconnect() {
        _connectionState.value = BillingConnectionState.DISCONNECTED
    }

    override suspend fun queryProductDetails(productIds: List<String>): List<BillingProductDetails> {
        return StandardNeetProducts.ALL_PRODUCTS
    }

    override suspend fun launchPurchaseFlow(productId: String): BillingPurchaseResult {
        return BillingPurchaseResult.Error(
            BillingErrorCode.BILLING_UNAVAILABLE,
            "External Google Play Console deployment pending (YELLOW). Use test harness in development."
        )
    }

    override suspend fun queryPurchases(): List<BillingPurchaseRecord> = emptyList()

    override suspend fun acknowledgePurchase(purchaseToken: String): Boolean = false

    override suspend fun purchaseAndVerify(
        userId: String,
        productId: String,
        verifier: BackendPurchaseVerifier,
        entitlementService: EntitlementService,
        publicKey: java.security.PublicKey,
        algorithm: com.example.data.remote.security.AsymmetricAlgorithm
    ): PurchaseFlowOutcome {
        return PurchaseFlowOutcome.Failure(
            "EXTERNAL_DEPLOYMENT_PENDING",
            "Google Play Billing requires external Play Console merchant setup (YELLOW status)"
        )
    }
}
