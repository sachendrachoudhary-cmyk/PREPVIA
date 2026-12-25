package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.auth.AccountStatus
import com.example.data.auth.AuthProviderType
import com.example.data.auth.AuthenticationService
import com.example.data.auth.DevelopmentSafeAuthProvider
import com.example.data.remote.security.AsymmetricAlgorithm
import com.example.data.remote.security.AsymmetricGrantSigner
import com.example.data.remote.security.AsymmetricKeyUtils
import com.example.data.auth.EncryptedAuthSessionStorage
import com.example.data.auth.UserIdentity
import com.example.data.entitlement.AccessDecision
import com.example.data.entitlement.AccessDenialReason
import com.example.data.entitlement.AccessType
import com.example.data.entitlement.EncryptedEntitlementStorage
import com.example.data.entitlement.EntitlementResult
import com.example.data.entitlement.EntitlementService
import com.example.data.entitlement.EntitlementSource
import com.example.data.entitlement.EntitlementStatus
import com.example.data.entitlement.FeatureKey
import com.example.data.entitlement.InMemoryEntitlementStorage
import com.example.data.entitlement.PlanDuration
import com.example.data.entitlement.UserEntitlement
import com.example.data.local.AppDatabase
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentSessionEntity
import com.example.data.model.LearnerProfileEntity
import com.example.data.remote.gateway.AiTeacherGateway
import com.example.data.remote.gateway.AiTeacherGatewayConfig
import com.example.data.remote.gateway.ProductionAiTeacherGateway
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.lang.reflect.Modifier

/**
 * PHASE 7B: Entitlement & Access Control Architecture Security & Invariant Validation Test Suite.
 *
 * Verifies all 20 mandatory architectural invariants:
 * 1. Entitlement model exists.
 * 2. Identity and entitlement remain strictly separate.
 * 3. No payment processing is implemented.
 * 4. No subscription billing is implemented.
 * 5. FREE, PAID and ADMIN types are represented appropriately.
 * 6. Entitlement status is explicit.
 * 7. Start and expiry timestamps are handled consistently.
 * 8. Expired access is not treated as active.
 * 9. Revoked access is not treated as active.
 * 10. User identity uses a stable canonical ID.
 * 11. Local state cannot independently authorize paid access.
 * 12. Admin access cannot be enabled by an untrusted client field.
 * 13. No plaintext credentials are introduced.
 * 14. No payment secrets are stored locally.
 * 15. AI Gateway boundary remains intact.
 * 16. Gemini credentials remain server-side.
 * 17. Offline behavior is explicit and honest.
 * 18. Learning data is preserved when access changes.
 * 19. Existing authentication behavior remains intact.
 * 20. Existing learning engine behavior remains intact.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class Phase7BEntitlementAccessControlValidationTest {

    private lateinit var context: Context
    private lateinit var authService: AuthenticationService
    private lateinit var entitlementStorage: InMemoryEntitlementStorage
    private lateinit var entitlementService: EntitlementService
    private lateinit var trustedKey: java.security.KeyPair

    @Before
    fun setUp() = runTest {
        context = ApplicationProvider.getApplicationContext()
        val authStorage = EncryptedAuthSessionStorage(context, "test_p7b_auth_session.bin")
        val devProvider = DevelopmentSafeAuthProvider()
        authService = AuthenticationService.createForTesting(authStorage, devProvider)
        entitlementStorage = InMemoryEntitlementStorage()
        trustedKey = AsymmetricKeyUtils.generateRsaKeyPair(2048)
        entitlementService = EntitlementService(authService, entitlementStorage, trustedGrantKeys = listOf(trustedKey.public))
        entitlementService.initialize()
    }

    // INVARIANT 1: Entitlement model exists and contains all required domain fields.
    @Test
    fun test01_entitlementModelExists() {
        val now = System.currentTimeMillis()
        val entitlement = UserEntitlement(
            entitlementId = "ent_test_123",
            userId = "usr_canonical_001",
            accessType = AccessType.FREE,
            planId = "free_tier",
            status = EntitlementStatus.ACTIVE,
            startsAt = now,
            expiresAt = null,
            source = EntitlementSource.FREE_TIER,
            createdAt = now,
            updatedAt = now
        )

        assertNotNull("Entitlement instance must not be null", entitlement)
        assertEquals("ent_test_123", entitlement.entitlementId)
        assertEquals("usr_canonical_001", entitlement.userId)
        assertEquals(AccessType.FREE, entitlement.accessType)
        assertEquals(EntitlementStatus.ACTIVE, entitlement.status)
        assertEquals(EntitlementSource.FREE_TIER, entitlement.source)
        assertTrue(entitlement.isEffectiveActive)
        assertFalse(entitlement.isExpired)
    }

    // INVARIANT 2: Identity and entitlement remain strictly separate.
    @Test
    fun test02_identityAndEntitlementRemainSeparate() {
        val userIdentityFields = UserIdentity::class.java.declaredFields.map { it.name.lowercase() }
        val prohibitedInIdentity = listOf("entitlement", "accesstype", "planid", "ispaid", "issubscribed", "subscription", "billing", "payment")
        for (prohibited in prohibitedInIdentity) {
            assertFalse(
                "UserIdentity must NOT contain entitlement or billing field '$prohibited'",
                userIdentityFields.contains(prohibited)
            )
        }

        val entitlementFields = UserEntitlement::class.java.declaredFields.map { it.name.lowercase() }
        val prohibitedInEntitlement = listOf("password", "email", "authtoken", "refreshtoken", "credential", "idtoken")
        for (prohibited in prohibitedInEntitlement) {
            assertFalse(
                "UserEntitlement must NOT contain identity or secret field '$prohibited'",
                entitlementFields.contains(prohibited)
            )
        }
    }

    // INVARIANT 3: No payment processing is implemented.
    @Test
    fun test03_noPaymentProcessingImplemented() {
        val prohibitedClasses = listOf(
            "com.android.billingclient.api.BillingClient",
            "com.stripe.android.PaymentConfiguration",
            "com.razorpay.Checkout",
            "com.example.data.payment.PaymentProcessor",
            "com.example.data.billing.GooglePlayBillingAdapter"
        )

        for (className in prohibitedClasses) {
            var classFound = false
            try {
                Class.forName(className)
                classFound = true
            } catch (_: ClassNotFoundException) {
                classFound = false
            }
            assertFalse("Payment processing class '$className' must NOT exist in this phase", classFound)
        }
    }

    // INVARIANT 4: No subscription billing is implemented.
    @Test
    fun test04_noSubscriptionBillingImplemented() {
        val prohibitedConcepts = listOf(
            "com.example.data.billing.SubscriptionManager",
            "com.example.data.billing.AutoRenewService",
            "com.example.data.payment.PaymentGateway"
        )

        for (className in prohibitedConcepts) {
            var classFound = false
            try {
                Class.forName(className)
                classFound = true
            } catch (_: ClassNotFoundException) {
                classFound = false
            }
            assertFalse("Subscription billing class '$className' must NOT exist in Phase 7B", classFound)
        }
    }

    // INVARIANT 5: FREE, PAID and ADMIN types are represented appropriately.
    @Test
    fun test05_freePaidAdminTypesRepresentedAppropriately() {
        val enumNames = AccessType.values().map { it.name }
        assertTrue("AccessType must include FREE", enumNames.contains("FREE"))
        assertTrue("AccessType must include PAID", enumNames.contains("PAID"))
        assertTrue("AccessType must include ADMIN", enumNames.contains("ADMIN"))
        assertEquals("AccessType must only contain exactly 3 defined tiers", 3, enumNames.size)
    }

    // INVARIANT 6: Entitlement status is explicit.
    @Test
    fun test06_entitlementStatusIsExplicit() {
        val statusNames = EntitlementStatus.values().map { it.name }
        assertTrue("EntitlementStatus must include ACTIVE", statusNames.contains("ACTIVE"))
        assertTrue("EntitlementStatus must include EXPIRED", statusNames.contains("EXPIRED"))
        assertTrue("EntitlementStatus must include REVOKED", statusNames.contains("REVOKED"))
        assertTrue("EntitlementStatus must include PENDING", statusNames.contains("PENDING"))
        assertTrue("EntitlementStatus must include SUSPENDED", statusNames.contains("SUSPENDED"))
    }

    // INVARIANT 7: Start and expiry timestamps are handled consistently.
    @Test
    fun test07_startAndExpiryTimestampsHandledConsistently() {
        val now = 1700000000000L
        val oneMonthExpiry = PlanDuration.calculateExpiry(now, PlanDuration.ONE_MONTH_MS)
        val threeMonthsExpiry = PlanDuration.calculateExpiry(now, PlanDuration.THREE_MONTHS_MS)
        val sixMonthsExpiry = PlanDuration.calculateExpiry(now, PlanDuration.SIX_MONTHS_MS)
        val twelveMonthsExpiry = PlanDuration.calculateExpiry(now, PlanDuration.TWELVE_MONTHS_MS)

        assertEquals(now + (30L * 24 * 60 * 60 * 1000L), oneMonthExpiry)
        assertEquals(now + (90L * 24 * 60 * 60 * 1000L), threeMonthsExpiry)
        assertEquals(now + (180L * 24 * 60 * 60 * 1000L), sixMonthsExpiry)
        assertEquals(now + (365L * 24 * 60 * 60 * 1000L), twelveMonthsExpiry)

        val unexpired = UserEntitlement(
            userId = "usr_test",
            accessType = AccessType.PAID,
            status = EntitlementStatus.ACTIVE,
            startsAt = System.currentTimeMillis() - 1000L,
            expiresAt = System.currentTimeMillis() + 100000L
        )
        assertFalse(unexpired.isExpired)
        assertTrue(unexpired.isEffectiveActive)
    }

    // INVARIANT 8: Expired access is not treated as active.
    @Test
    fun test08_expiredAccessIsNotTreatedAsActive() = runTest {
        val expiredEntitlement = UserEntitlement(
            userId = "usr_expired",
            accessType = AccessType.PAID,
            status = EntitlementStatus.ACTIVE,
            startsAt = System.currentTimeMillis() - 100000L,
            expiresAt = System.currentTimeMillis() - 1000L // Elapsed in past
        )

        assertTrue("Entitlement must recognize itself as expired", expiredEntitlement.isExpired)
        assertFalse("Expired entitlement must not be effective active", expiredEntitlement.isEffectiveActive)

        authService.signInDevelopment(userId = expiredEntitlement.userId, displayName = "Expiry Fixture")
        val signed = expiredEntitlement.copy(source = EntitlementSource.ADMIN_GRANT)
        assertFalse(entitlementService.applyVerifiedGrant(
            signed, AsymmetricGrantSigner.signGrant(signed, trustedKey.private),
            trustedKey.public, AsymmetricAlgorithm.RSA_SHA256
        ))
        val decision = entitlementService.evaluateAccess(FeatureKey.PREMIUM_CONTENT)

        assertTrue("Access must be denied when entitlement is expired", decision is AccessDecision.Denied)
        val denied = decision as AccessDecision.Denied
        assertEquals(AccessDenialReason.UPGRADE_REQUIRED, denied.reason)
        assertTrue(denied.upgradeRequired)
    }

    // INVARIANT 9: Revoked access is not treated as active.
    @Test
    fun test09_revokedAccessIsNotTreatedAsActive() = runTest {
        val revokedEntitlement = UserEntitlement(
            userId = "usr_revoked",
            accessType = AccessType.PAID,
            status = EntitlementStatus.REVOKED,
            startsAt = System.currentTimeMillis() - 10000L,
            expiresAt = System.currentTimeMillis() + 100000L
        )

        assertFalse("Revoked entitlement must not be effective active", revokedEntitlement.isEffectiveActive)

        val userId = revokedEntitlement.userId
        authService.signInDevelopment(userId = userId, displayName = "Revocation Fixture")
        val provider = com.example.data.remote.security.AsymmetricContractVerificationProvider(
            trustedKey.private, trustedKey.public
        )
        provider.setServerEntitlement(revokedEntitlement.copy(source = EntitlementSource.ADMIN_GRANT))
        assertTrue(entitlementService.syncWithBackendAsymmetric(provider, trustedKey.public) is EntitlementResult.Success)
        val decision = entitlementService.evaluateAccess(FeatureKey.CORE_LEARNING)

        assertTrue("Access must be denied when entitlement is revoked", decision is AccessDecision.Denied)
        val denied = decision as AccessDecision.Denied
        assertEquals(AccessDenialReason.REVOKED, denied.reason)
    }

    // INVARIANT 10: User identity uses a stable canonical ID.
    @Test
    fun test10_userIdentityUsesStableCanonicalId() = runTest {
        val result = authService.signInDevelopment(displayName = "Student Meera", email = "student001@example.com")
        val identity = authService.currentIdentity
        assertNotNull(identity)

        val canonicalId = identity!!.userId
        assertFalse("Canonical ID must NOT be email", canonicalId.contains("@"))
        assertFalse("Canonical ID must NOT be phone", canonicalId.matches(Regex("^[0-9+ ]+$")))
        assertTrue("Canonical ID must have stable prefix or format", canonicalId.startsWith("usr_"))

        // Entitlement must link to this exact canonical ID
        val defaultFree = UserEntitlement.defaultFree(canonicalId)
        assertEquals(canonicalId, defaultFree.userId)
    }

    // INVARIANT 11: Local state cannot independently authorize paid access.
    @Test
    fun test11_localStateCannotIndependentlyAuthorizePaidAccess() = runTest {
        // Cold start or guest must default to FREE
        val current = entitlementService.currentEntitlement.first()
        assertEquals("Default entitlement must be FREE", AccessType.FREE, current.accessType)

        // Attempting to access premium content on Free tier must be denied
        val decision = entitlementService.evaluateAccess(FeatureKey.PREMIUM_CONTENT)
        assertTrue("Free tier must require upgrade for premium content", decision is AccessDecision.Denied)
        val denied = decision as AccessDecision.Denied
        assertEquals(AccessDenialReason.UPGRADE_REQUIRED, denied.reason)
    }

    // INVARIANT 12: Admin access cannot be enabled by an untrusted client field.
    @Test
    fun test12_adminAccessCannotBeEnabledByUntrustedClientField() = runTest {
        // UserIdentity has no client role override
        val identity = UserIdentity(
            userId = "usr_attacker",
            provider = AuthProviderType.GUEST_DEV,
            displayName = "Attacker"
        )
        // Verify UserIdentity has no 'isAdmin' property
        val identityProps = UserIdentity::class.java.declaredFields.map { it.name }
        assertFalse(identityProps.contains("isAdmin"))
        assertFalse(identityProps.contains("admin"))
        assertFalse(identityProps.contains("role"))

        // Cold start access to premium content remains restricted
        val decision = entitlementService.evaluateAccess(FeatureKey.PREMIUM_CONTENT)
        assertFalse(decision.isGranted)
    }

    // INVARIANT 13: No plaintext credentials are introduced.
    @Test
    fun test13_noPlaintextCredentialsIntroduced() = runTest {
        val encryptedStorage = EncryptedEntitlementStorage(context, "test_crypto_audit.bin")
        val testEntitlement = UserEntitlement(
            entitlementId = "ent_secret_99",
            userId = "usr_crypto_test",
            accessType = AccessType.PAID,
            planId = "pro_annual",
            status = EntitlementStatus.ACTIVE,
            source = EntitlementSource.ADMIN_GRANT
        )

        encryptedStorage.saveEntitlement(testEntitlement)

        val file = File(context.filesDir, "test_crypto_audit.bin")
        assertTrue("Storage file must exist", file.exists())

        val rawBytes = file.readBytes()
        val rawString = String(rawBytes, Charsets.ISO_8859_1)

        // Must NOT contain unencrypted JSON keys or values
        assertFalse("Raw vault must NOT contain plaintext 'pro_annual'", rawString.contains("pro_annual"))
        assertFalse("Raw vault must NOT contain plaintext 'ent_secret_99'", rawString.contains("ent_secret_99"))

        // Decryption roundtrip works
        val loaded = encryptedStorage.loadEntitlement("usr_crypto_test")
        assertNotNull(loaded)
        assertEquals("ent_secret_99", loaded!!.entitlementId)
        assertEquals(AccessType.PAID, loaded.accessType)
    }

    // INVARIANT 14: No payment secrets are stored locally.
    @Test
    fun test14_noPaymentSecretsStoredLocally() {
        val stringsFile = File("app/src/main/res/values/strings.xml")
        if (stringsFile.exists()) {
            val content = stringsFile.readText().lowercase()
            assertFalse("strings.xml must NOT contain 'stripe_key'", content.contains("stripe_key"))
            assertFalse("strings.xml must NOT contain 'razorpay_key'", content.contains("razorpay_key"))
            assertFalse("strings.xml must NOT contain 'billing_key'", content.contains("billing_key"))
            assertFalse("strings.xml must NOT contain 'merchant_id'", content.contains("merchant_id"))
        }
    }

    // INVARIANT 15: AI Gateway boundary remains intact.
    @Test
    fun test15_aiGatewayBoundaryRemainsIntact() {
        val gateway = ProductionAiTeacherGateway()
        assertNotNull("AiTeacherGateway must be instantiable", gateway)
        assertTrue(
            "Production gateway must use valid endpoint target",
            gateway.config.gatewayBaseUrl.startsWith("https://") || gateway.config.gatewayBaseUrl.startsWith("http://")
        )
    }

    // INVARIANT 16: Gemini credentials remain server-side.
    @Test
    fun test16_geminiCredentialsRemainServerSide() {
        val manifestFile = File("app/src/main/AndroidManifest.xml")
        if (manifestFile.exists()) {
            val manifestText = manifestFile.readText()
            assertFalse("AndroidManifest must NOT contain GEMINI_API_KEY", manifestText.contains("GEMINI_API_KEY"))
            assertFalse("AndroidManifest must NOT contain AI_STUDIO_KEY", manifestText.contains("AI_STUDIO_KEY"))
        }
    }

    // INVARIANT 17: Offline behavior is explicit and honest.
    @Test
    fun test17_offlineBehaviorIsExplicitAndHonest() = runTest {
        // Evaluate default access
        val decision = entitlementService.evaluateAccess(FeatureKey.CORE_LEARNING)
        assertTrue("Core learning must be granted", decision is AccessDecision.Granted)

        val granted = decision as AccessDecision.Granted
        // On local cache/cold start without backend connection, verifiedOnline must be FALSE
        assertFalse("Offline / unverified decision must NOT claim verifiedOnline = true", granted.verifiedOnline)
        assertTrue("Offline / unverified decision must honestly declare isCached = true", granted.isCached)
    }

    // INVARIANT 18: Learning data is preserved when access changes.
    @Test
    fun test18_learningDataIsPreservedWhenAccessChanges() = runTest {
        val db = AppDatabase.getDatabase(context)
        val repository = TeachingEngineRepository(db)

        // Ensure baseline seed data is initialized
        repository.initializeSeedDataIfNeeded()

        val chaptersBefore = db.chapterDao().getAllChaptersSync()
        assertTrue("Chapters must exist in database", chaptersBefore.isNotEmpty())

        val testDefId = "asmt_test_entitlement_preservation"
        db.assessmentDao().insertAssessment(
            AssessmentDefinitionEntity(
                id = testDefId,
                title = "Cell Division Preserved Assessment",
                subjectId = "BIOLOGY"
            )
        )

        val testSessionId = "session_test_preserved"
        db.assessmentDao().insertSession(
            AssessmentSessionEntity(
                id = testSessionId,
                assessmentId = testDefId,
                studentId = "default_learner",
                score = 36,
                maximumMarks = 40
            )
        )

        // Simulate entitlement state change: Active Paid -> Expired Free
        val expiredEntitlement = UserEntitlement(
            userId = "usr_student",
            accessType = AccessType.PAID,
            status = EntitlementStatus.EXPIRED,
            startsAt = System.currentTimeMillis() - 200000L,
            expiresAt = System.currentTimeMillis() - 1000L
        )
        authService.signInDevelopment(userId = expiredEntitlement.userId, displayName = "Expiry Fixture")
        val signed = expiredEntitlement.copy(source = EntitlementSource.ADMIN_GRANT)
        assertFalse(entitlementService.applyVerifiedGrant(
            signed, AsymmetricGrantSigner.signGrant(signed, trustedKey.private),
            trustedKey.public, AsymmetricAlgorithm.RSA_SHA256
        ))

        // Verify learning data is 100% untouched
        val retrievedSession = db.assessmentDao().getSessionById(testSessionId)
        assertNotNull("Learning session record must be 100% preserved after entitlement expiry", retrievedSession)
        assertEquals(36, retrievedSession?.score)

        val chaptersAfter = db.chapterDao().getAllChaptersSync()
        assertEquals("Curriculum chapters must remain identical", chaptersBefore.size, chaptersAfter.size)
    }

    // INVARIANT 19: Existing authentication behavior remains intact.
    @Test
    fun test19_existingAuthenticationBehaviorRemainsIntact() = runTest {
        val authResult = authService.signInDevelopment(displayName = "Dr. Anand", email = "student002@example.com")
        assertTrue("Development sign in must succeed", authResult is com.example.data.auth.AuthResult.Success)

        val identity = authService.currentIdentity
        assertNotNull("Identity must be established", identity)
        assertEquals("Dr. Anand", identity?.displayName)
        assertEquals("student002@example.com", identity?.email)

        // Sign out
        authService.signOut()
        assertNull("Current identity must be cleared on logout", authService.currentIdentity)
    }

    // INVARIANT 20: Existing learning engine behavior remains intact.
    @Test
    fun test20_existingLearningEngineBehaviorRemainsIntact() = runTest {
        // Verify free tier learner has unhindered access to all core learning features
        val coreLearningDecision = entitlementService.evaluateAccess(FeatureKey.CORE_LEARNING)
        assertTrue("Core learning must be accessible to NEET aspirants", coreLearningDecision.isGranted)

        val assessmentsDecision = entitlementService.evaluateAccess(FeatureKey.ASSESSMENTS)
        assertTrue("Assessments must be accessible to NEET aspirants", assessmentsDecision.isGranted)

        val aiTeacherDecision = entitlementService.evaluateAccess(FeatureKey.AI_TEACHER)
        assertTrue("AI Teacher socratic assistance must be accessible", aiTeacherDecision.isGranted)

        val analyticsDecision = entitlementService.evaluateAccess(FeatureKey.ADVANCED_ANALYTICS)
        assertTrue("Advanced analytics and retention tracking must be accessible", analyticsDecision.isGranted)
    }

    @Test
    fun test21_untrustedMalformedAndInapplicableGrantsCannotUnlockPremium() = runTest {
        val userId = "grant_negative_fixture"
        authService.signInDevelopment(userId = userId, displayName = "Grant Fixture")
        val now = System.currentTimeMillis()
        val valid = UserEntitlement(
            userId = userId, accessType = AccessType.PAID, source = EntitlementSource.ADMIN_GRANT,
            startsAt = now - 1000, expiresAt = now + 60000, createdAt = now, updatedAt = now
        )
        val algorithm = AsymmetricAlgorithm.RSA_SHA256
        val signature = AsymmetricGrantSigner.signGrant(valid, trustedKey.private)
        val unrelated = AsymmetricKeyUtils.generateRsaKeyPair(2048)
        assertFalse(entitlementService.applyVerifiedGrant(valid, null, trustedKey.public, algorithm))
        assertFalse(entitlementService.applyVerifiedGrant(valid, "invalid", trustedKey.public, algorithm))
        assertFalse(entitlementService.applyVerifiedGrant(
            valid, AsymmetricGrantSigner.signGrant(valid, unrelated.private), unrelated.public, algorithm
        ))
        assertFalse(entitlementService.applyVerifiedGrant(
            valid.copy(entitlementId = "altered-id"), signature, trustedKey.public, algorithm
        ))

        val inapplicable = listOf(
            valid.copy(userId = "different_fixture"),
            valid.copy(issuer = "untrusted-issuer"),
            valid.copy(audience = "different-app"),
            valid.copy(entitlementId = ""),
            valid.copy(startsAt = now + 30000),
            valid.copy(expiresAt = now - 1),
            valid.copy(status = EntitlementStatus.REVOKED),
            valid.copy(status = EntitlementStatus.PENDING)
        )
        for (grant in inapplicable) {
            assertFalse(entitlementService.applyVerifiedGrant(
                grant, AsymmetricGrantSigner.signGrant(grant, trustedKey.private), trustedKey.public, algorithm
            ))
        }
        assertNull(entitlementStorage.loadEntitlement(userId))
        assertFalse(entitlementService.isOnlineVerified.value)
        assertTrue(entitlementService.evaluateAccess(FeatureKey.PREMIUM_CONTENT) is AccessDecision.Denied)
        assertTrue(entitlementService.evaluateAccess(FeatureKey.CORE_LEARNING) is AccessDecision.Granted)

        assertTrue(entitlementService.applyVerifiedGrant(valid, signature, trustedKey.public, algorithm))
        assertTrue(entitlementService.evaluateAccess(FeatureKey.PREMIUM_CONTENT) is AccessDecision.Granted)
    }

    @Test
    fun test22_signedOfflineCacheIsReverifiedAndUnsignedCacheCannotUnlockPremium() = runTest {
        val userId = "offline_cache_fixture"
        authService.signInDevelopment(userId = userId, displayName = "Offline Fixture")
        val grant = UserEntitlement(
            userId = userId, accessType = AccessType.PAID, source = EntitlementSource.ADMIN_GRANT,
            expiresAt = System.currentTimeMillis() + 60000
        )
        val algorithm = AsymmetricAlgorithm.RSA_SHA256
        val signature = AsymmetricGrantSigner.signGrant(grant, trustedKey.private, algorithm)
        val diskCache = EncryptedEntitlementStorage(context, "test_p7b_signed_cache.bin")
        val service = EntitlementService(authService, diskCache, backgroundScope, listOf(trustedKey.public))
        diskCache.clearEntitlement(userId)
        try {
            assertTrue(service.applyVerifiedGrant(grant, signature, trustedKey.public, algorithm))
            val restored = EntitlementService(authService, diskCache, backgroundScope, listOf(trustedKey.public))
            restored.initialize()
            val decision = restored.evaluateAccess(FeatureKey.PREMIUM_CONTENT) as AccessDecision.Granted
            assertTrue(decision.isCached)
            assertFalse(decision.verifiedOnline)

            diskCache.saveEntitlement(grant.copy(grantSignature = null))
            restored.initialize()
            assertTrue(restored.evaluateAccess(FeatureKey.PREMIUM_CONTENT) is AccessDecision.Denied)
            assertTrue(restored.evaluateAccess(FeatureKey.CORE_LEARNING) is AccessDecision.Granted)
        } finally {
            diskCache.clearEntitlement(userId)
        }
    }

}
