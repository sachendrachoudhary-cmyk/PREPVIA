package com.example.data.entitlement

import android.content.Context
import com.example.data.auth.AccountStatus
import com.example.data.auth.AuthenticationService
import com.example.data.auth.AuthenticationState
import com.example.data.remote.security.BackendSecurityContractProvider
import com.example.data.remote.security.AsymmetricAlgorithm
import com.example.data.remote.security.AsymmetricGrantVerifier
import kotlinx.coroutines.CancellationException
import java.security.PublicKey
import com.example.data.remote.security.EntitlementSyncRequest
import com.example.data.remote.security.EntitlementSyncStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * PHASE 7B: Centralized Access Control & Entitlement Service.
 *
 * Implements the authoritative access decision boundary for Prepvia.
 *
 * Core Architectural Invariants:
 * 1. Strict separation of Identity, Entitlement, Payment, and Usage.
 * 2. Client is NOT the ultimate authority for paid access. The Android client never unilaterally
 *    declares a user as PAID without server verification.
 * 3. Client state NEVER trusts an unverified client-side toggle for ADMIN access.
 * 4. Free tier is fully functional and unlocked for core learning, assessments, AI teacher,
 *    and diagnostics without artificial barriers.
 * 5. Expired or revoked access is NEVER evaluated as active.
 * 6. Offline decisions honestly declare isCached = true and verifiedOnline = false.
 * 7. When access expires or changes, existing Room database learning records are 100% preserved.
 * 8. Every grant entering the cache is verified with a key trusted by this service.
 */
class EntitlementService internal constructor(
    private val authService: AuthenticationService,
    private val storage: EntitlementStorage,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
    trustedGrantKeys: List<PublicKey> = emptyList()
) {
    private val mutex = Mutex()
    private val trustedKeys = trustedGrantKeys.toList()

    private val _currentEntitlement = MutableStateFlow<UserEntitlement>(
        UserEntitlement.defaultFree("guest")
    )
    val currentEntitlement: StateFlow<UserEntitlement> = _currentEntitlement.asStateFlow()

    private val _isOnlineVerified = MutableStateFlow(false)
    val isOnlineVerified: StateFlow<Boolean> = _isOnlineVerified.asStateFlow()

    private val _lastVerifiedAt = MutableStateFlow(0L)
    val lastVerifiedAt: StateFlow<Long> = _lastVerifiedAt.asStateFlow()

    init {
        scope.launch {
            authService.authState.collectLatest {
                handleAuthStateChange()
            }
        }
    }

    /**
     * Initializes entitlement state during cold start.
     */
    suspend fun initialize(): Unit = mutex.withLock {
        loadCachedState(authService.currentIdentity?.userId ?: "guest")
    }

    private suspend fun handleAuthStateChange() = mutex.withLock {
        val state = authService.authState.value
        val userId = authService.currentIdentity?.userId ?: "guest"
        if (_currentEntitlement.value.userId != userId) {
            loadCachedState(userId)
        } else if (state !is AuthenticationState.Authenticated) {
            _isOnlineVerified.value = false
        }
    }

    private suspend fun loadCachedState(userId: String) {
        val cached = storage.loadEntitlement(userId)
        val signed = cached?.takeIf { hasTrustedSignature(it, it.grantSignature, userId) }
        _currentEntitlement.value = signed ?: UserEntitlement.defaultFree(userId)
        _isOnlineVerified.value = false
        _lastVerifiedAt.value = signed?.updatedAt ?: 0L
    }


    /**
     * Evaluates access to a specific feature key against the current identity and entitlement.
     */
    fun evaluateAccess(feature: FeatureKey): AccessDecision {
        val identity = authService.currentIdentity

        // 1. Identity Account Status Check
        if (identity != null && identity.accountStatus == AccountStatus.SUSPENDED) {
            return AccessDecision.Denied(
                reason = AccessDenialReason.IDENTITY_SUSPENDED,
                upgradeRequired = false,
                userMessage = "Account is currently suspended. Please contact support."
            )
        }

        val userId = identity?.userId ?: "guest"
        val entitlement = _currentEntitlement.value.takeIf { it.userId == userId }
            ?: UserEntitlement.defaultFree(userId)


        // 2. Explicit Revocation Check
        if (entitlement.status == EntitlementStatus.REVOKED) {
            return AccessDecision.Denied(
                reason = AccessDenialReason.REVOKED,
                upgradeRequired = true,
                userMessage = "Access entitlement has been revoked."
            )
        }

        // 3. Explicit Suspension Check
        if (entitlement.status == EntitlementStatus.SUSPENDED) {
            return AccessDecision.Denied(
                reason = AccessDenialReason.SUSPENDED,
                upgradeRequired = false,
                userMessage = "Access entitlement is temporarily suspended."
            )
        }

        // 4. Expiry Check
        if (entitlement.isExpired || entitlement.status == EntitlementStatus.EXPIRED) {
            return AccessDecision.Denied(
                reason = AccessDenialReason.EXPIRED,
                upgradeRequired = true,
                userMessage = "Access entitlement has expired. Please renew your plan."
            )
        }

        // 5. Feature Tier Matching
        val verifiedOnline = _isOnlineVerified.value && entitlement === _currentEntitlement.value
        val isCached = !verifiedOnline
        val lastVerified = if (entitlement === _currentEntitlement.value) _lastVerifiedAt.value else 0L

        when (feature) {
            FeatureKey.CORE_LEARNING,
            FeatureKey.ASSESSMENTS,
            FeatureKey.AI_TEACHER,
            FeatureKey.ADVANCED_ANALYTICS -> {
                // Free, Paid, and Admin all have full access to core NEET preparation engine
                return AccessDecision.Granted(
                    accessType = entitlement.accessType,
                    expiresAt = entitlement.expiresAt,
                    isCached = isCached,
                    verifiedOnline = verifiedOnline,
                    lastVerifiedAt = lastVerified,
                    reason = "Core feature unlocked under ${entitlement.accessType} tier"
                )
            }
            FeatureKey.PREMIUM_CONTENT -> {
                // Premium Content requires PAID or ADMIN access
                return if (
                    identity?.accountStatus == AccountStatus.ACTIVE && entitlement.grantSignature != null &&
                    entitlement.isEffectiveActive &&
                    (entitlement.accessType == AccessType.PAID || entitlement.accessType == AccessType.ADMIN)
                ) {
                    AccessDecision.Granted(
                        accessType = entitlement.accessType,
                        expiresAt = entitlement.expiresAt,
                        isCached = isCached,
                        verifiedOnline = verifiedOnline,
                        lastVerifiedAt = lastVerified,
                        reason = "Premium content unlocked under ${entitlement.accessType} tier"
                    )
                } else {
                    AccessDecision.Denied(
                        reason = AccessDenialReason.UPGRADE_REQUIRED,
                        upgradeRequired = true,
                        userMessage = "Premium content requires an active Paid or Institutional tier."
                    )
                }
            }
        }
    }

    /** Returns local state without promoting it to an online verification. */
    suspend fun refreshEntitlement(forceOnline: Boolean = false): EntitlementResult = mutex.withLock {
        val userId = authService.currentIdentity?.userId ?: "guest"
        if (_currentEntitlement.value.userId != userId) loadCachedState(userId)
        val current = _currentEntitlement.value
        if (forceOnline && !_isOnlineVerified.value) {
            return EntitlementResult.Failure("Online entitlement verification is unavailable.", current)
        }
        EntitlementResult.Success(current, _isOnlineVerified.value)
    }

    suspend fun syncWithBackendAsymmetric(
        provider: BackendSecurityContractProvider,
        publicKey: PublicKey,
        algorithm: AsymmetricAlgorithm = AsymmetricAlgorithm.RSA_SHA256
    ): EntitlementResult = mutex.withLock {
        val auth = authService.authState.value as? AuthenticationState.Authenticated
        val userId = auth?.identity?.userId ?: authService.currentIdentity?.userId ?: "guest"
        if (_currentEntitlement.value.userId != userId) loadCachedState(userId)

        fun fail(message: String): EntitlementResult.Failure {
            _isOnlineVerified.value = false
            return EntitlementResult.Failure(message, _currentEntitlement.value)
        }

        if (auth == null || auth.identity.accountStatus != AccountStatus.ACTIVE ||
            auth.session.userId != userId || auth.session.isExpired || publicKey !in trustedKeys
        ) return fail("Entitlement verification requires an authenticated account and a trusted signing key.")

        val current = _currentEntitlement.value
        val request = EntitlementSyncRequest(
            userId = userId,
            cachedEntitlementId = current.entitlementId,
            cachedUpdatedAt = current.updatedAt,
            firebaseIdentity = authService.getFirebaseEntitlementIdentity()
        )

        val response = try {
            provider.syncEntitlement(request)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            return fail("Backend entitlement synchronization failed.")
        }

        if (authService.authState.value != auth || auth.session.isExpired) {
            return fail("The authenticated session changed during synchronization.")
        }

        when (response.status) {
            EntitlementSyncStatus.UPDATED, EntitlementSyncStatus.REVOKED -> {
                val grant = response.entitlement ?: return fail("Backend omitted the signed entitlement.")
                val requiredStatus = if (response.status == EntitlementSyncStatus.REVOKED) {
                    EntitlementStatus.REVOKED
                } else {
                    EntitlementStatus.ACTIVE
                }
                if (grant.status != requiredStatus ||
                    !verifyAndStoreGrant(grant, response.grantSignature, publicKey, algorithm, auth)
                ) return fail("Backend returned an invalid entitlement grant.")
            }
            EntitlementSyncStatus.UP_TO_DATE -> {
                // Status alone cannot authenticate a cached entitlement or make it newly verified.
            }
            EntitlementSyncStatus.UNAUTHENTICATED, EntitlementSyncStatus.SERVER_ERROR ->
                return fail("Backend entitlement verification is unavailable.")
        }
        EntitlementResult.Success(_currentEntitlement.value, _isOnlineVerified.value)
    }

    /** Applies a purchase or subscription grant only after verifying the current account and trust policy. */
    internal suspend fun applyVerifiedGrant(
        grant: UserEntitlement,
        signature: String?,
        publicKey: PublicKey,
        algorithm: AsymmetricAlgorithm
    ): Boolean = mutex.withLock {
        val auth = authService.authState.value as? AuthenticationState.Authenticated ?: return false
        if (grant.status != EntitlementStatus.ACTIVE) return false
        verifyAndStoreGrant(grant, signature, publicKey, algorithm, auth)
    }

    /** Applies a complimentary grant without replacing an active paid or admin entitlement. */
    internal suspend fun applyVerifiedPromotionalGrant(
        grant: UserEntitlement,
        signature: String?,
        publicKey: PublicKey,
        expectedAuth: AuthenticationState.Authenticated
    ): Boolean = mutex.withLock {
        if (authService.authState.value != expectedAuth ||
            grant.source != EntitlementSource.PROMOTIONAL_GRANT ||
            grant.accessType != AccessType.PAID || grant.status != EntitlementStatus.ACTIVE ||
            grant.expiresAt == null
        ) return false
        val userId = expectedAuth.identity.userId
        val previous = _currentEntitlement.value.takeIf {
            it.userId == userId && hasTrustedSignature(it, it.grantSignature, userId)
        } ?: storage.loadEntitlement(userId)?.takeIf {
            hasTrustedSignature(it, it.grantSignature, userId)
        }
        if (previous?.isEffectiveActive == true &&
            (previous.accessType == AccessType.ADMIN ||
                (previous.accessType == AccessType.PAID && previous.source != EntitlementSource.PROMOTIONAL_GRANT))
        ) return false
        verifyAndStoreGrant(grant, signature, publicKey, AsymmetricAlgorithm.RSA_SHA256, expectedAuth)
    }

    private suspend fun verifyAndStoreGrant(
        grant: UserEntitlement,
        signature: String?,
        key: PublicKey,
        algorithm: AsymmetricAlgorithm,
        auth: AuthenticationState.Authenticated
    ): Boolean {
        val userId = auth.identity.userId
        if (auth.session.userId != userId || auth.session.isExpired ||
            auth.identity.accountStatus != AccountStatus.ACTIVE ||
            !validGrantClaims(grant, userId) || key !in trustedKeys ||
            !AsymmetricGrantVerifier.verifyGrant(grant, signature, key, algorithm) ||
            (grant.status == EntitlementStatus.ACTIVE && !grant.isEffectiveActive)
        ) return false

        val signedGrant = grant.copy(grantSignature = signature)
        val previous = _currentEntitlement.value.takeIf {
            it.userId == userId && it.grantSignature != null
        } ?: storage.loadEntitlement(userId)?.takeIf { hasTrustedSignature(it, it.grantSignature, userId) }

        if (previous != null && (grant.updatedAt < previous.updatedAt ||
                (grant.updatedAt == previous.updatedAt &&
                    grant.copy(grantSignature = null) != previous.copy(grantSignature = null)))
        ) return false
        if (authService.authState.value != auth || auth.session.isExpired) return false

        try {
            storage.saveEntitlement(signedGrant)
        } catch (e: CancellationException) {
            throw e
        } catch (_: java.io.IOException) {
            if (grant.status == EntitlementStatus.REVOKED && authService.authState.value == auth) {
                _currentEntitlement.value = signedGrant
                _isOnlineVerified.value = false
            }
            return false
        }
        if (authService.authState.value != auth || auth.session.isExpired) return false
        _currentEntitlement.value = signedGrant
        _lastVerifiedAt.value = System.currentTimeMillis()
        _isOnlineVerified.value = true
        return true
    }

    private fun hasTrustedSignature(grant: UserEntitlement, signature: String?, userId: String): Boolean =
        validGrantClaims(grant, userId) && trustedKeys.any { key ->
            val algorithm = AsymmetricAlgorithm.entries.firstOrNull { it.keyAlgorithm == key.algorithm }
            algorithm != null && AsymmetricGrantVerifier.verifyGrant(grant, signature, key, algorithm)
        }

    private fun validGrantClaims(grant: UserEntitlement, userId: String): Boolean {
        val now = System.currentTimeMillis()
        return userId.isNotBlank() && userId != "guest" && grant.userId == userId &&
            grant.issuer == "prepvia-entitlements" && grant.audience == com.example.BuildConfig.APPLICATION_ID &&
            grant.entitlementId.isNotBlank() && grant.createdAt > 0 &&
            grant.updatedAt >= grant.createdAt && grant.updatedAt <= now &&
            grant.startsAt > 0 && grant.startsAt <= now &&
            (grant.expiresAt?.let { it > grant.startsAt } ?: true) &&
            (grant.accessType == AccessType.FREE || grant.source != EntitlementSource.FREE_TIER)
    }


    companion object {
        @Volatile
        private var instance: EntitlementService? = null

        fun getInstance(context: Context): EntitlementService {
            return instance ?: synchronized(this) {
                instance ?: run {
                    val authService = AuthenticationService.getInstance(context.applicationContext)
                    val storage = EncryptedEntitlementStorage(context.applicationContext)
                    EntitlementService(
                        authService,
                        storage,
                        trustedGrantKeys = com.example.coupon.localCouponGrantKeys()
                    ).also { instance = it }
                }
            }
        }

    }
}
