package com.example.data.billing

import com.example.data.entitlement.EntitlementService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Deterministic Mock Billing Manager for local development, CI/CD, and Robolectric testing.
 * Implements full state machine and receipt simulation without external network or Google Play dependencies.
 */
class MockBillingManager : BillingManager {

    private val _connectionState = MutableStateFlow(BillingConnectionState.DISCONNECTED)
    override val connectionState: StateFlow<BillingConnectionState> = _connectionState.asStateFlow()

    // Formal declaration of Phase 7D readiness status
    override val deploymentStatus: BillingDeploymentStatus = BillingDeploymentStatus.YELLOW_LOCALLY_PREPARED

    private val ownedPurchases = ConcurrentHashMap<String, BillingPurchaseRecord>()
    private val acknowledgedTokens = ConcurrentHashMap.newKeySet<String>()

    // Testing hooks to simulate specific failure conditions
    var simulateUserCancel: Boolean = false
    var simulateConnectionFailure: Boolean = false
    var simulateFraudulentToken: Boolean = false
    var simulateAlreadyOwned: Boolean = false

    override suspend fun startConnection(): Boolean {
        if (simulateConnectionFailure) {
            _connectionState.value = BillingConnectionState.UNAVAILABLE
            return false
        }
        _connectionState.value = BillingConnectionState.CONNECTING
        _connectionState.value = BillingConnectionState.CONNECTED
        return true
    }

    override suspend fun disconnect() {
        _connectionState.value = BillingConnectionState.DISCONNECTED
    }

    override suspend fun queryProductDetails(productIds: List<String>): List<BillingProductDetails> {
        if (_connectionState.value != BillingConnectionState.CONNECTED) {
            return emptyList()
        }
        return if (productIds.isEmpty()) {
            StandardNeetProducts.ALL_PRODUCTS
        } else {
            StandardNeetProducts.ALL_PRODUCTS.filter { productIds.contains(it.productId) }
        }
    }

    override suspend fun launchPurchaseFlow(productId: String): BillingPurchaseResult {
        if (_connectionState.value != BillingConnectionState.CONNECTED) {
            return BillingPurchaseResult.Error(
                BillingErrorCode.SERVICE_DISCONNECTED,
                "Billing client is not connected"
            )
        }

        if (simulateUserCancel) {
            return BillingPurchaseResult.UserCanceled("Purchase canceled by user")
        }

        if (simulateAlreadyOwned || ownedPurchases.containsKey(productId)) {
            return BillingPurchaseResult.ItemAlreadyOwned(productId)
        }

        val product = StandardNeetProducts.findById(productId)
            ?: return BillingPurchaseResult.Error(
                BillingErrorCode.ITEM_UNAVAILABLE,
                "Product $productId not found in catalog"
            )

        val tokenPrefix = if (simulateFraudulentToken) "tok_invalid" else "tok_play"
        val purchaseToken = "${tokenPrefix}_${UUID.randomUUID()}"
        val orderId = "GPA.${System.currentTimeMillis()}-${(1000..9999).random()}"

        val record = BillingPurchaseRecord(
            purchaseToken = purchaseToken,
            orderId = orderId,
            productId = productId,
            purchaseTime = System.currentTimeMillis(),
            purchaseState = PurchaseState.PURCHASED,
            isAcknowledged = false,
            signature = "sig_${UUID.randomUUID().toString().take(16)}"
        )

        ownedPurchases[productId] = record
        return BillingPurchaseResult.Success(record)
    }

    override suspend fun queryPurchases(): List<BillingPurchaseRecord> {
        if (_connectionState.value != BillingConnectionState.CONNECTED) return emptyList()
        return ownedPurchases.values.toList()
    }

    override suspend fun acknowledgePurchase(purchaseToken: String): Boolean {
        if (_connectionState.value != BillingConnectionState.CONNECTED) return false
        val found = ownedPurchases.values.find { it.purchaseToken == purchaseToken } ?: return false
        val acknowledged = found.copy(isAcknowledged = true)
        ownedPurchases[found.productId] = acknowledged
        acknowledgedTokens.add(purchaseToken)
        return true
    }

    override suspend fun purchaseAndVerify(
        userId: String,
        productId: String,
        verifier: BackendPurchaseVerifier,
        entitlementService: EntitlementService,
        publicKey: java.security.PublicKey,
        algorithm: com.example.data.remote.security.AsymmetricAlgorithm
    ): PurchaseFlowOutcome {
        // Step 1: Ensure connection
        if (_connectionState.value != BillingConnectionState.CONNECTED) {
            val connected = startConnection()
            if (!connected) {
                return PurchaseFlowOutcome.Failure(
                    BillingErrorCode.SERVICE_DISCONNECTED.name,
                    "Unable to connect to billing service"
                )
            }
        }

        // Step 2: Launch purchase flow
        val purchaseResult = launchPurchaseFlow(productId)
        val purchaseRecord = when (purchaseResult) {
            is BillingPurchaseResult.Success -> purchaseResult.purchaseRecord
            is BillingPurchaseResult.UserCanceled -> return PurchaseFlowOutcome.UserCanceled(purchaseResult.message)
            is BillingPurchaseResult.ItemAlreadyOwned -> return PurchaseFlowOutcome.Failure(
                BillingErrorCode.ALREADY_OWNED.name,
                "Product $productId is already owned"
            )
            is BillingPurchaseResult.Error -> return PurchaseFlowOutcome.Failure(
                purchaseResult.code.name,
                purchaseResult.message
            )
            is BillingPurchaseResult.Pending -> return PurchaseFlowOutcome.Failure(
                "PURCHASE_PENDING",
                "Purchase is pending payment completion"
            )
        }

        // Step 3: Backend receipt verification (Enforces Client Non-Authority)
        val verificationReq = PurchaseVerificationRequest(
            userId = userId,
            productId = productId,
            purchaseToken = purchaseRecord.purchaseToken,
            orderId = purchaseRecord.orderId,
            signature = purchaseRecord.signature
        )

        val verificationRes = verifier.verifyPurchase(verificationReq)
        if (!verificationRes.isVerified || verificationRes.entitlement == null || verificationRes.grantSignature == null) {
            return PurchaseFlowOutcome.Failure(
                verificationRes.errorCode ?: "VERIFICATION_FAILED",
                verificationRes.errorMessage ?: "Receipt verification failed"
            )
        }

        if (!entitlementService.applyVerifiedGrant(
                verificationRes.entitlement, verificationRes.grantSignature, publicKey, algorithm
            )
        ) {
            return PurchaseFlowOutcome.Failure(
                "INVALID_GRANT_SIGNATURE",
                "Entitlement grant failed signature or account validation"
            )
        }

        acknowledgePurchase(purchaseRecord.purchaseToken)

        return PurchaseFlowOutcome.Success(
            entitlement = verificationRes.entitlement,
            purchaseRecord = purchaseRecord.copy(isAcknowledged = true)
        )
    }

    /**
     * PHASE 7E: Asymmetric Purchase and Verify Flow.
     *
     * ELIMINATES CLIENT-HELD SHARED SIGNING SECRETS.
     * Verifies authoritative server grants using ONLY the server's PublicKey.
     * The client holds zero private keys or symmetric HMAC secrets.
     */
    suspend fun purchaseAndVerifyAsymmetric(
        userId: String,
        productId: String,
        verifier: BackendPurchaseVerifier,
        entitlementService: EntitlementService,
        publicKey: java.security.PublicKey,
        algorithm: com.example.data.remote.security.AsymmetricAlgorithm = com.example.data.remote.security.AsymmetricAlgorithm.RSA_SHA256
    ): PurchaseFlowOutcome {
        return purchaseAndVerify(userId, productId, verifier, entitlementService, publicKey, algorithm)
    }

    fun isProductOwned(productId: String): Boolean = ownedPurchases.containsKey(productId)

    fun resetForTesting() {
        ownedPurchases.clear()
        acknowledgedTokens.clear()
        _connectionState.value = BillingConnectionState.DISCONNECTED
        simulateUserCancel = false
        simulateConnectionFailure = false
        simulateFraudulentToken = false
        simulateAlreadyOwned = false
    }
}
