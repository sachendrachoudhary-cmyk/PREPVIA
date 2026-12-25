package com.example.data.billing

import com.example.data.remote.security.TestHmacGrantSignature

import com.example.data.entitlement.AccessType
import com.example.data.entitlement.EntitlementSource
import com.example.data.entitlement.EntitlementStatus
import com.example.data.entitlement.UserEntitlement
import com.example.data.remote.security.EntitlementGrantSignature
import com.example.data.remote.security.VerificationBoundary
import java.util.UUID

/**
 * Local deterministic purchase verifier for testing and offline/local development.
 *
 * Validates purchase tokens, creates valid authoritative grants, signs them with HMAC-SHA256,
 * and maintains the Client Non-Authority invariant without requiring live Google Cloud API access.
 */
class LocalBackendPurchaseVerifier(
    private val serverSecretKey: ByteArray
) : BackendPurchaseVerifier {

    override val boundary: VerificationBoundary = VerificationBoundary.LOCALLY_VERIFIABLE

    override suspend fun verifyPurchase(request: PurchaseVerificationRequest): PurchaseVerificationResponse {
        // Validate basic request hygiene
        if (request.userId.isBlank()) {
            return PurchaseVerificationResponse(
                isVerified = false,
                entitlement = null,
                grantSignature = null,
                errorCode = "INVALID_USER_ID",
                errorMessage = "User ID must not be blank",
                boundary = boundary
            )
        }

        if (request.purchaseToken.isBlank()) {
            return PurchaseVerificationResponse(
                isVerified = false,
                entitlement = null,
                grantSignature = null,
                errorCode = "INVALID_PURCHASE_TOKEN",
                errorMessage = "Purchase token must not be blank",
                boundary = boundary
            )
        }

        // Test hook: tokens starting with "tok_invalid" simulate fraudulent / rejected receipts
        if (request.purchaseToken.startsWith("tok_invalid") || request.orderId.startsWith("ord_fraud")) {
            return PurchaseVerificationResponse(
                isVerified = false,
                entitlement = null,
                grantSignature = null,
                errorCode = "PURCHASE_VERIFICATION_REJECTED",
                errorMessage = "Receipt rejected by backend payment verification",
                boundary = boundary
            )
        }

        val now = System.currentTimeMillis()
        val durationDays = when (request.productId) {
            StandardNeetProducts.PRODUCT_ANNUAL_PRO -> 365L
            StandardNeetProducts.PRODUCT_MONTHLY_PRO -> 30L
            StandardNeetProducts.PRODUCT_CRASH_COURSE -> 180L
            else -> 30L
        }

        val entitlement = UserEntitlement(
            entitlementId = "ent_play_${UUID.randomUUID().toString().take(8)}",
            userId = request.userId,
            accessType = AccessType.PAID,
            planId = request.productId,
            status = EntitlementStatus.ACTIVE,
            startsAt = now,
            expiresAt = now + (durationDays * 24 * 60 * 60 * 1000L),
            source = EntitlementSource.GOOGLE_PLAY,
            createdAt = now,
            updatedAt = now
        )

        val grantSignature = TestHmacGrantSignature.signGrant(entitlement, serverSecretKey)

        return PurchaseVerificationResponse(
            isVerified = true,
            entitlement = entitlement,
            grantSignature = grantSignature,
            boundary = boundary
        )
    }
}

/**
 * PHASE 7E: Asymmetric Local Backend Purchase Verifier.
 *
 * Simulates authoritative backend purchase verification using Asymmetric Cryptography (RSA/ECDSA).
 * The server signs the grant with its Private Key.
 * The client verifies the grant using only the Public Key.
 * Eliminates any shared symmetric secret on the client.
 */
class AsymmetricBackendPurchaseVerifier(
    private val serverPrivateKey: java.security.PrivateKey,
    val serverPublicKey: java.security.PublicKey,
    val algorithm: com.example.data.remote.security.AsymmetricAlgorithm = com.example.data.remote.security.AsymmetricAlgorithm.RSA_SHA256,
    override val boundary: VerificationBoundary = VerificationBoundary.LOCALLY_VERIFIABLE
) : BackendPurchaseVerifier {

    override suspend fun verifyPurchase(request: PurchaseVerificationRequest): PurchaseVerificationResponse {
        // Enforce same checks as production Play Billing Developer API
        if (request.purchaseToken.isBlank() || request.purchaseToken.startsWith("tok_invalid")) {
            return PurchaseVerificationResponse(
                isVerified = false,
                entitlement = null,
                grantSignature = null,
                errorCode = "PURCHASE_VERIFICATION_REJECTED",
                errorMessage = "Receipt rejected by backend payment verification",
                boundary = boundary
            )
        }

        val now = System.currentTimeMillis()
        val durationDays = when (request.productId) {
            StandardNeetProducts.PRODUCT_ANNUAL_PRO -> 365L
            StandardNeetProducts.PRODUCT_MONTHLY_PRO -> 30L
            StandardNeetProducts.PRODUCT_CRASH_COURSE -> 180L
            else -> 30L
        }

        val entitlement = UserEntitlement(
            entitlementId = "ent_play_${UUID.randomUUID().toString().take(8)}",
            userId = request.userId,
            accessType = AccessType.PAID,
            planId = request.productId,
            status = EntitlementStatus.ACTIVE,
            startsAt = now,
            expiresAt = now + (durationDays * 24 * 60 * 60 * 1000L),
            source = EntitlementSource.GOOGLE_PLAY,
            createdAt = now,
            updatedAt = now
        )

        // Server signs exclusively with Private Key
        val grantSignature = com.example.data.remote.security.AsymmetricGrantSigner.signGrant(
            entitlement,
            serverPrivateKey,
            algorithm
        )

        return PurchaseVerificationResponse(
            isVerified = true,
            entitlement = entitlement,
            grantSignature = grantSignature,
            boundary = boundary
        )
    }
}

