package com.example.data.billing

import com.example.data.entitlement.AccessType
import com.example.data.entitlement.EntitlementSource
import com.example.data.entitlement.EntitlementStatus
import com.example.data.entitlement.UserEntitlement

/**
 * PHASE 7F: Subscription Lifecycle & Real-Time Developer Notifications (RTDN) Models.
 *
 * Implements the full lifecycle states mandated by the Google Play Developer API and Play Billing:
 * - ACTIVE: Valid, auto-renewing subscription.
 * - IN_GRACE_PERIOD: Billing retry window (3-16 days). Access granted + user warning banner.
 * - ON_HOLD: Grace period expired with payment unrecovered (up to 30 days). Access suspended.
 * - PAUSED: Voluntary pause by user. Access suspended until resume date.
 * - CANCELED: Auto-renew disabled. Access granted until the current billing cycle expires.
 * - EXPIRED: Final state; downgraded to FREE tier.
 */

/**
 * Authoritative Google Play subscription lifecycle status.
 */
enum class SubscriptionStatus(val displayName: String, val allowsAccess: Boolean) {
    ACTIVE("Active", true),
    IN_GRACE_PERIOD("Payment Issue (Grace Period)", true),
    ON_HOLD("Account On Hold", false),
    PAUSED("Subscription Paused", false),
    CANCELED("Cancels at End of Period", true),
    EXPIRED("Expired", false)
}

/**
 * Google Play RTDN (Real-Time Developer Notifications) notification types.
 * Aligned with Google Play Developer API specifications.
 */
enum class RtdnNotificationType(val typeCode: Int, val description: String) {
    SUBSCRIPTION_RECOVERED(1, "A subscription was recovered from account hold."),
    SUBSCRIPTION_RENEWED(2, "An active subscription was renewed."),
    SUBSCRIPTION_CANCELED(3, "A subscription was either voluntarily or involuntarily canceled."),
    SUBSCRIPTION_PURCHASED(4, "A new subscription was purchased."),
    SUBSCRIPTION_ON_HOLD(5, "A subscription has entered account hold (payment failed)."),
    SUBSCRIPTION_IN_GRACE_PERIOD(6, "A subscription has entered grace period."),
    SUBSCRIPTION_RESTARTED(7, "User has reactivated their subscription from Play Store."),
    SUBSCRIPTION_PRICE_CHANGE_CONFIRMED(8, "A subscription price change was confirmed."),
    SUBSCRIPTION_DEFERRED(9, "A subscription's renewal time has been extended."),
    SUBSCRIPTION_PAUSED(10, "A subscription was paused by the user."),
    SUBSCRIPTION_PAUSE_SCHEDULE_CHANGED(11, "A subscription pause schedule was changed."),
    SUBSCRIPTION_REVOKED(12, "A subscription was revoked by Google or developer refund."),
    SUBSCRIPTION_EXPIRED(13, "A subscription has expired.")
}

/**
 * Simulated or parsed Google Cloud Pub/Sub RTDN payload from Google Play.
 */
data class RtdnPayload(
    val version: String = "1.0",
    val packageName: String = "com.aistudio.neetteachingengine",
    val eventTimeMillis: Long = System.currentTimeMillis(),
    val notificationType: RtdnNotificationType,
    val purchaseToken: String,
    val subscriptionId: String
)

/**
 * Comprehensive subscription account state tracking both billing and entitlement standing.
 */
data class SubscriptionAccountState(
    val userId: String,
    val subscriptionId: String,
    val purchaseToken: String,
    val status: SubscriptionStatus,
    val autoRenewing: Boolean,
    val expiresAt: Long,
    val gracePeriodEndsAt: Long? = null,
    val accountHoldEndsAt: Long? = null,
    val pausedResumeAt: Long? = null,
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * Determines whether user is entitled to PAID access based on Play Store lifecycle rules.
     */
    val isEntitledToPaidAccess: Boolean
        get() {
            val now = System.currentTimeMillis()
            return when (status) {
                SubscriptionStatus.ACTIVE -> now < expiresAt
                SubscriptionStatus.IN_GRACE_PERIOD -> {
                    val graceLimit = gracePeriodEndsAt ?: (expiresAt + 14 * 86400000L)
                    now < graceLimit
                }
                SubscriptionStatus.CANCELED -> now < expiresAt
                SubscriptionStatus.ON_HOLD -> false
                SubscriptionStatus.PAUSED -> false
                SubscriptionStatus.EXPIRED -> false
            }
        }

    /**
     * Maps subscription state to a canonical UserEntitlement entity.
     */
    fun toUserEntitlement(): UserEntitlement {
        val now = System.currentTimeMillis()
        val accessType = if (isEntitledToPaidAccess) AccessType.PAID else AccessType.FREE
        val entitlementStatus = when (status) {
            SubscriptionStatus.ACTIVE, SubscriptionStatus.CANCELED -> {
                if (now >= expiresAt) EntitlementStatus.EXPIRED else EntitlementStatus.ACTIVE
            }
            SubscriptionStatus.IN_GRACE_PERIOD -> EntitlementStatus.ACTIVE
            SubscriptionStatus.ON_HOLD, SubscriptionStatus.PAUSED -> EntitlementStatus.SUSPENDED
            SubscriptionStatus.EXPIRED -> EntitlementStatus.EXPIRED
        }

        return UserEntitlement(
            entitlementId = "ent_sub_${subscriptionId.take(12)}",
            userId = userId,
            accessType = accessType,
            planId = subscriptionId,
            status = entitlementStatus,
            startsAt = updatedAt - 86400000L,
            expiresAt = expiresAt,
            source = EntitlementSource.GOOGLE_PLAY,
            createdAt = updatedAt,
            updatedAt = updatedAt
        )
    }
}
