package com.example.data.billing

import java.util.UUID

/**
 * PHASE 7D: Google Play Billing Integration Models & Deployment Readiness.
 *
 * Core Principle:
 * - Local architecture, state machine, product catalog, receipt verification contracts,
 *   and mock test harnesses are fully implemented and verified locally.
 * - Live Google Play Console merchant linking, SKU publishing, and Cloud Pub/Sub RTDN
 *   webhooks require external verification, resulting in YELLOW deployment status.
 */

/**
 * Formal operational readiness status for Phase 7D.
 */
enum class BillingDeploymentStatus(val description: String) {
    /**
     * Live in production on Google Play with verified merchant link and active RTDN webhooks.
     */
    GREEN_ACTIVE("Live production deployment verified on Google Play"),

    /**
     * Locally prepared and verified in automated test harness.
     * External Google Play Console SKU publishing, closed testing track release,
     * and Cloud Pub/Sub RTDN webhooks deployment pending.
     * Standard acceptable pre-production state for Phase 7D.
     */
    YELLOW_LOCALLY_PREPARED("Locally prepared and verified; external Play Console deployment pending"),

    /**
     * Unresolved build failure, schema mismatch, or broken security invariant.
     */
    RED_BLOCKED("Blocked by fatal errors or failed security invariants")
}

/**
 * Billing product plan type.
 */
enum class BillingPlanType {
    /** Auto-renewing subscription (e.g., Monthly Pro, Annual Pro). */
    SUBSCRIPTION,

    /** Non-consumable or consumable one-time purchase (e.g., Exam Crash Course). */
    ONE_TIME_PURCHASE
}

/**
 * Application feature tiers corresponding to catalog offerings.
 */
enum class BillingProductTier {
    FREE,
    MONTHLY_PRO,
    ANNUAL_PRO,
    CRASH_COURSE
}

/**
 * Standardized in-app product or subscription details.
 */
data class BillingProductDetails(
    val productId: String,
    val title: String,
    val description: String,
    val priceFormatted: String,
    val priceMicros: Long,
    val currencyCode: String = "INR",
    val billingPeriod: String? = null, // ISO 8601 (e.g., "P1M", "P1Y")
    val planType: BillingPlanType = BillingPlanType.SUBSCRIPTION,
    val tier: BillingProductTier = BillingProductTier.MONTHLY_PRO
)

/**
 * State of a purchase transaction.
 */
enum class PurchaseState {
    PENDING,
    PURCHASED,
    UNSPECIFIED,
    FAILED
}

/**
 * Immutable record of a completed or pending purchase transaction from Google Play.
 */
data class BillingPurchaseRecord(
    val purchaseToken: String,
    val orderId: String,
    val productId: String,
    val purchaseTime: Long = System.currentTimeMillis(),
    val purchaseState: PurchaseState = PurchaseState.PURCHASED,
    val isAcknowledged: Boolean = false,
    val signature: String = "",
    val originalJson: String = ""
)

/**
 * Lifecycle connection state between the application and the billing service.
 */
enum class BillingConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    CLOSED,
    UNAVAILABLE
}

/**
 * Standard error codes for billing interactions.
 */
enum class BillingErrorCode {
    SERVICE_DISCONNECTED,
    SERVICE_UNAVAILABLE,
    BILLING_UNAVAILABLE,
    ITEM_UNAVAILABLE,
    DEVELOPER_ERROR,
    NETWORK_ERROR,
    PURCHASE_VERIFICATION_FAILED,
    ALREADY_OWNED,
    USER_CANCELED,
    UNKNOWN
}

/**
 * Result of initiating a purchase flow.
 */
sealed class BillingPurchaseResult {
    data class Success(val purchaseRecord: BillingPurchaseRecord) : BillingPurchaseResult()
    data class Pending(val purchaseRecord: BillingPurchaseRecord) : BillingPurchaseResult()
    data class UserCanceled(val message: String = "Purchase canceled by user") : BillingPurchaseResult()
    data class ItemAlreadyOwned(val productId: String) : BillingPurchaseResult()
    data class Error(val code: BillingErrorCode, val message: String) : BillingPurchaseResult()
}

/**
 * Canonical product catalog definitions for the Prepvia platform.
 */
object StandardNeetProducts {
    const val PRODUCT_MONTHLY_PRO = "neet_ai_monthly_pro"
    const val PRODUCT_ANNUAL_PRO = "neet_ai_annual_pro"
    const val PRODUCT_CRASH_COURSE = "neet_crash_course_2026"

    val ALL_PRODUCTS: List<BillingProductDetails> = listOf(
        BillingProductDetails(
            productId = PRODUCT_MONTHLY_PRO,
            title = "NEET AI Teacher Pro (Monthly)",
            description = "Unlimited Socratic AI tutoring, full question bank & analytics",
            priceFormatted = "₹499/month",
            priceMicros = 499_000_000L,
            currencyCode = "INR",
            billingPeriod = "P1M",
            planType = BillingPlanType.SUBSCRIPTION,
            tier = BillingProductTier.MONTHLY_PRO
        ),
        BillingProductDetails(
            productId = PRODUCT_ANNUAL_PRO,
            title = "NEET AI Teacher Pro (Annual)",
            description = "Full 12-month complete preparation pass with Sunday Mock Exams",
            priceFormatted = "₹3,999/year",
            priceMicros = 3999_000_000L,
            currencyCode = "INR",
            billingPeriod = "P1Y",
            planType = BillingPlanType.SUBSCRIPTION,
            tier = BillingProductTier.ANNUAL_PRO
        ),
        BillingProductDetails(
            productId = PRODUCT_CRASH_COURSE,
            title = "NEET 2026 Rapid Revision Crash Course",
            description = "One-time payment • Valid for 6 Months (180 days access through NEET 2026 Exam)",
            priceFormatted = "₹1,499",
            priceMicros = 1499_000_000L,
            currencyCode = "INR",
            billingPeriod = null, // One-time in-app products have no recurring billing period; duration (180 days) is governed by the grant
            planType = BillingPlanType.ONE_TIME_PURCHASE,
            tier = BillingProductTier.CRASH_COURSE
        )
    )

    fun findById(productId: String): BillingProductDetails? =
        ALL_PRODUCTS.find { it.productId == productId }
}
