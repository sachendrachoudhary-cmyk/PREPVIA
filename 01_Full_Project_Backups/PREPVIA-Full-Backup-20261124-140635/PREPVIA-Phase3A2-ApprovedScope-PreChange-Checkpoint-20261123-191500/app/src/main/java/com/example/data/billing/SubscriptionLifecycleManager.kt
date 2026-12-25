package com.example.data.billing

import com.example.data.entitlement.EntitlementService
import com.example.data.remote.security.AsymmetricAlgorithm
import com.example.data.remote.security.AsymmetricGrantSigner
import com.example.data.remote.security.AsymmetricGrantVerifier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.PrivateKey
import java.security.PublicKey
import java.util.concurrent.ConcurrentHashMap

/**
 * PHASE 7F: Subscription Lifecycle & Reconciliation Manager.
 *
 * Coordinates:
 * 1. RTDN event handling and subscription state machine transitions.
 * 2. Grace period and account hold enforcement.
 * 3. Server-side asymmetric grant generation upon lifecycle events.
 * 4. Client-side verification using only PublicKey (zero client-held secrets).
 * 5. Deep links to Google Play Subscriptions management center.
 */
class SubscriptionLifecycleManager {

    // In-memory subscription store: purchaseToken -> SubscriptionAccountState
    private val subscriptionStore = ConcurrentHashMap<String, SubscriptionAccountState>()

    private val _activeSubscriptionState = MutableStateFlow<SubscriptionAccountState?>(null)
    val activeSubscriptionState: StateFlow<SubscriptionAccountState?> = _activeSubscriptionState.asStateFlow()

    /**
     * Registers or updates an active subscription.
     */
    fun registerSubscription(state: SubscriptionAccountState) {
        subscriptionStore[state.purchaseToken] = state
        _activeSubscriptionState.value = state
    }

    fun getSubscription(purchaseToken: String): SubscriptionAccountState? {
        return subscriptionStore[purchaseToken]
    }

    /**
     * Processes an incoming Google Play Real-Time Developer Notification (RTDN).
     * Server-side operation in production (Cloud Run webhook receiver).
     *
     * Returns the updated subscription state after transition.
     */
    fun processRtdnEvent(payload: RtdnPayload): SubscriptionAccountState {
        val existing = subscriptionStore[payload.purchaseToken] ?: SubscriptionAccountState(
            userId = "usr_unknown",
            subscriptionId = payload.subscriptionId,
            purchaseToken = payload.purchaseToken,
            status = SubscriptionStatus.ACTIVE,
            autoRenewing = true,
            expiresAt = payload.eventTimeMillis + 30L * 86400000L
        )

        val now = payload.eventTimeMillis
        val updated = when (payload.notificationType) {
            RtdnNotificationType.SUBSCRIPTION_PURCHASED -> {
                val cycleDays = if (payload.subscriptionId == StandardNeetProducts.PRODUCT_ANNUAL_PRO) 365L else 30L
                existing.copy(
                    status = SubscriptionStatus.ACTIVE,
                    autoRenewing = true,
                    expiresAt = now + cycleDays * 86400000L,
                    gracePeriodEndsAt = null,
                    accountHoldEndsAt = null,
                    updatedAt = now
                )
            }
            RtdnNotificationType.SUBSCRIPTION_RENEWED,
            RtdnNotificationType.SUBSCRIPTION_RECOVERED,
            RtdnNotificationType.SUBSCRIPTION_RESTARTED -> {
                val cycleDays = if (payload.subscriptionId == StandardNeetProducts.PRODUCT_ANNUAL_PRO) 365L else 30L
                val baseTime = maxOf(now, existing.expiresAt)
                existing.copy(
                    status = SubscriptionStatus.ACTIVE,
                    autoRenewing = true,
                    expiresAt = baseTime + cycleDays * 86400000L,
                    gracePeriodEndsAt = null,
                    accountHoldEndsAt = null,
                    pausedResumeAt = null,
                    updatedAt = now
                )
            }
            RtdnNotificationType.SUBSCRIPTION_IN_GRACE_PERIOD -> {
                // Play Console standard grace period is 3 to 16 days (default 14 days)
                existing.copy(
                    status = SubscriptionStatus.IN_GRACE_PERIOD,
                    gracePeriodEndsAt = now + 14L * 86400000L,
                    updatedAt = now
                )
            }
            RtdnNotificationType.SUBSCRIPTION_ON_HOLD -> {
                // Account hold lasts up to 30 days while Google retries payment
                existing.copy(
                    status = SubscriptionStatus.ON_HOLD,
                    accountHoldEndsAt = now + 30L * 86400000L,
                    updatedAt = now
                )
            }
            RtdnNotificationType.SUBSCRIPTION_PAUSED -> {
                existing.copy(
                    status = SubscriptionStatus.PAUSED,
                    pausedResumeAt = now + 60L * 86400000L,
                    updatedAt = now
                )
            }
            RtdnNotificationType.SUBSCRIPTION_CANCELED -> {
                // Canceled auto-renew; user keeps access until current period expires
                existing.copy(
                    status = SubscriptionStatus.CANCELED,
                    autoRenewing = false,
                    updatedAt = now
                )
            }
            RtdnNotificationType.SUBSCRIPTION_REVOKED,
            RtdnNotificationType.SUBSCRIPTION_EXPIRED -> {
                existing.copy(
                    status = SubscriptionStatus.EXPIRED,
                    autoRenewing = false,
                    expiresAt = now,
                    updatedAt = now
                )
            }
            RtdnNotificationType.SUBSCRIPTION_PRICE_CHANGE_CONFIRMED,
            RtdnNotificationType.SUBSCRIPTION_DEFERRED,
            RtdnNotificationType.SUBSCRIPTION_PAUSE_SCHEDULE_CHANGED -> {
                existing.copy(updatedAt = now)
            }
        }

        subscriptionStore[payload.purchaseToken] = updated
        _activeSubscriptionState.value = updated
        return updated
    }

    /**
     * Server-side helper: Generates an asymmetrically signed grant for an updated subscription state.
     * Uses server PrivateKey. Client receives this via sync/push and verifies with PublicKey.
     */
    fun createAuthoritativeSignedGrant(
        state: SubscriptionAccountState,
        serverPrivateKey: PrivateKey,
        algorithm: AsymmetricAlgorithm = AsymmetricAlgorithm.RSA_SHA256
    ): Pair<com.example.data.entitlement.UserEntitlement, String> {
        val entitlement = state.toUserEntitlement()
        val signature = AsymmetricGrantSigner.signGrant(entitlement, serverPrivateKey, algorithm)
        return Pair(entitlement, signature)
    }

    /**
     * Client-side helper: Applies server grant after asymmetric signature verification with PublicKey.
     * Guaranteed ZERO client-held signing secrets.
     */
    suspend fun applyAuthoritativeServerGrant(
        entitlement: com.example.data.entitlement.UserEntitlement,
        signature: String,
        serverPublicKey: PublicKey,
        entitlementService: EntitlementService,
        algorithm: AsymmetricAlgorithm = AsymmetricAlgorithm.RSA_SHA256
    ): Boolean {
        val isValid = AsymmetricGrantVerifier.verifyGrant(entitlement, signature, serverPublicKey, algorithm)
        if (!isValid) return false

        entitlementService.applyAuthoritativeServerGrantForTesting(entitlement)
        return true
    }

    /**
     * Produces contextual user warnings based on subscription state.
     */
    fun getSubscriptionBannerMessage(state: SubscriptionAccountState): String? {
        return when (state.status) {
            SubscriptionStatus.IN_GRACE_PERIOD -> {
                "Payment Issue: Your renewal payment failed. Please update your payment method in Google Play to prevent access interruption."
            }
            SubscriptionStatus.ON_HOLD -> {
                "Account On Hold: Access to premium NEET resources is paused. Please update your payment method in Google Play to resume access."
            }
            SubscriptionStatus.CANCELED -> {
                "Subscription Canceled: Your access remains active until ${formatEpochDate(state.expiresAt)}. Renew anytime to keep your pro benefits."
            }
            SubscriptionStatus.PAUSED -> {
                "Subscription Paused: Pro access is paused. Resume in Google Play Store anytime."
            }
            SubscriptionStatus.ACTIVE, SubscriptionStatus.EXPIRED -> null
        }
    }

    /**
     * Google Play Subscriptions management deep-link generator.
     */
    fun getPlayStoreSubscriptionManageUrl(
        subscriptionId: String,
        packageName: String = "com.aistudio.neetteachingengine"
    ): String {
        return "https://play.google.com/store/account/subscriptions?sku=$subscriptionId&package=$packageName"
    }

    private fun formatEpochDate(epochMs: Long): String {
        val date = java.util.Date(epochMs)
        val format = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.US)
        return format.format(date)
    }
}
