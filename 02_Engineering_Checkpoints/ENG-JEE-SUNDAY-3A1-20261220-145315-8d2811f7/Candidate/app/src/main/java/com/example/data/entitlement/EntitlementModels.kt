package com.example.data.entitlement

import java.util.UUID

/**
 * PHASE 7B: Entitlement & Access Control Architecture
 *
 * Core Principle: STRICT SEPARATION OF CONCEPTS
 * - IDENTITY: Who is the user? (Handled in Phase 7A: UserIdentity, UserSession)
 * - ENTITLEMENT: What access has been granted to the user? (Handled here: UserEntitlement)
 * - PAYMENT: How was access purchased? (Strictly deferred, no payment processing or billing SDKs)
 * - USAGE: How much of a service has been consumed? (Future AI/assessment quota counters)
 *
 * Invariants:
 * 1. Under no circumstances do identity models contain payment or entitlement fields.
 * 2. The Android client does NOT independently declare or authorize a user as PAID.
 * 3. The backend is the ultimate authority for commercial access.
 * 4. Client-side state never grants ADMIN access through untrusted client fields.
 * 5. Free access is fully functional without commercial barriers in this phase.
 */

/**
 * Commercial access tiers.
 */
enum class AccessType {
    /** Baseline free access available to all users (guests and registered). */
    FREE,

    /** Commercial paid access (future subscription or prepaid duration). */
    PAID,

    /** Administrative access (strictly requires authoritative server verification). */
    ADMIN
}

/**
 * Lifecycle state of an entitlement.
 * Distinct from account suspension (which is an identity lifecycle state).
 */
enum class EntitlementStatus {
    /** Access is currently valid and unexpired. */
    ACTIVE,

    /** Access duration has elapsed past expiresAt. */
    EXPIRED,

    /** Access was explicitly invalidated or revoked by the system/admin. */
    REVOKED,

    /** Access is pending verification or confirmation from the backend. */
    PENDING,

    /** Access temporarily suspended (e.g., pending dispute or fraud check). */
    SUSPENDED
}

/**
 * Provider-independent source of an entitlement grant.
 */
enum class EntitlementSource {
    /** Baseline free tier provided to all users. */
    FREE_TIER,

    /** Authoritative administrative grant from server. */
    ADMIN_GRANT,

    /** Future Google Play Billing in-app purchase or subscription. */
    GOOGLE_PLAY,

    /** Institutional or promotional grant voucher. */
    PROMOTIONAL_GRANT,

    /** Manual support override by customer service. */
    MANUAL_SUPPORT
}

/**
 * Granular feature categories for future policy-based access control.
 */
enum class FeatureKey {
    /** Core NCERT syllabus, concept cards, notes, formulas. */
    CORE_LEARNING,

    /** Chapter quizzes, 3-question diagnostics, practice tests, Sunday mock exams. */
    ASSESSMENTS,

    /** Socratic AI Tutor, mistake diagnosis, step-by-step guidance. */
    AI_TEACHER,

    /** Readiness scores, retention decay tracking, mastery heatmaps. */
    ADVANCED_ANALYTICS,

    /** Specialized national mock tests and live AI masterclasses (future). */
    PREMIUM_CONTENT
}

/**
 * Supported plan durations for future subscription/prepaid offerings.
 */
object PlanDuration {
    const val ONE_MONTH_MS: Long = 30L * 24 * 60 * 60 * 1000L
    const val THREE_MONTHS_MS: Long = 90L * 24 * 60 * 60 * 1000L
    const val SIX_MONTHS_MS: Long = 180L * 24 * 60 * 60 * 1000L
    const val TWELVE_MONTHS_MS: Long = 365L * 24 * 60 * 60 * 1000L

    fun calculateExpiry(startsAt: Long, durationMs: Long): Long = startsAt + durationMs
}

/**
 * Canonical user entitlement representation.
 * Provider-independent and decoupled from both UserIdentity and Payment models.
 */
data class UserEntitlement(
    val entitlementId: String = UUID.randomUUID().toString(),
    /** Canonical user ID matching UserIdentity.userId (NEVER email or phone number). */
    val userId: String,
    val accessType: AccessType = AccessType.FREE,
    val planId: String? = "free_tier",
    val status: EntitlementStatus = EntitlementStatus.ACTIVE,
    val startsAt: Long = System.currentTimeMillis(),
    /** Expiry timestamp in UTC epoch milliseconds. Null indicates indefinite or lifetime access. */
    val expiresAt: Long? = null,
    val source: EntitlementSource = EntitlementSource.FREE_TIER,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val issuer: String = "prepvia-entitlements",
    val audience: String = com.example.BuildConfig.APPLICATION_ID,
    val grantSignature: String? = null
) {
    /** True if the entitlement has a set expiry timestamp that has passed. */
    val isExpired: Boolean
        get() = expiresAt != null && System.currentTimeMillis() >= expiresAt

    /** True if active and not expired. */
    val isEffectiveActive: Boolean
        get() = status == EntitlementStatus.ACTIVE && startsAt <= System.currentTimeMillis() && !isExpired

    companion object {
        /** Creates a canonical, unrestricted default FREE entitlement for a learner. */
        fun defaultFree(userId: String): UserEntitlement {
            val now = System.currentTimeMillis()
            return UserEntitlement(
                entitlementId = "ent_free_${userId}",
                userId = userId,
                accessType = AccessType.FREE,
                planId = "free_tier",
                status = EntitlementStatus.ACTIVE,
                startsAt = now,
                expiresAt = null, // Free tier does not expire
                source = EntitlementSource.FREE_TIER,
                createdAt = now,
                updatedAt = now
            )
        }
    }
}

/**
 * Reasons why access to a feature may be denied.
 */
enum class AccessDenialReason {
    /** Entitlement period has expired. */
    EXPIRED,

    /** Entitlement was explicitly revoked by platform. */
    REVOKED,

    /** Entitlement is temporarily suspended. */
    SUSPENDED,

    /** Feature requires a higher tier (e.g., PREMIUM_CONTENT on free tier). */
    UPGRADE_REQUIRED,

    /** User account is suspended in identity service. */
    IDENTITY_SUSPENDED,

    /** Authentication required for this operation. */
    UNAUTHENTICATED,

    /** Access denied due to administrative restriction. */
    ADMIN_RESTRICTED
}

/**
 * Result of evaluating access to a specific feature.
 */
sealed class AccessDecision {
    data class Granted(
        val accessType: AccessType,
        val expiresAt: Long?,
        val isCached: Boolean,
        val verifiedOnline: Boolean,
        val lastVerifiedAt: Long,
        val reason: String = "Access granted"
    ) : AccessDecision()

    data class Denied(
        val reason: AccessDenialReason,
        val upgradeRequired: Boolean,
        val userMessage: String
    ) : AccessDecision()

    val isGranted: Boolean
        get() = this is Granted
}

/**
 * Result of refreshing or synchronizing entitlement with backend.
 */
sealed class EntitlementResult {
    data class Success(val entitlement: UserEntitlement, val isOnlineVerified: Boolean) : EntitlementResult()
    data class Failure(val error: String, val cachedEntitlement: UserEntitlement?) : EntitlementResult()
}
