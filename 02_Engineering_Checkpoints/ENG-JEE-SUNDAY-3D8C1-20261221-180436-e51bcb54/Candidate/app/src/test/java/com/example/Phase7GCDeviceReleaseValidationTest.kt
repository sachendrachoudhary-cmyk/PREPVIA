package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.auth.AuthenticationService
import com.example.data.auth.DevelopmentSafeAuthProvider
import com.example.data.auth.EncryptedAuthSessionStorage
import com.example.data.billing.BillingSecurityValidationResult
import com.example.data.billing.PlayPurchaseState
import com.example.data.billing.ProductionBillingSecurityValidator
import com.example.data.billing.SecurePlayPurchaseRecord
import com.example.data.billing.StandardNeetProducts
import com.example.data.entitlement.AccessType
import com.example.data.entitlement.EntitlementService
import com.example.data.entitlement.InMemoryEntitlementStorage
import com.example.data.entitlement.UserEntitlement
import com.example.data.local.AppDatabase
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentSessionEntity
import com.example.data.remote.security.AsymmetricGrantSigner
import com.example.data.remote.security.AsymmetricKeyUtils
import com.example.data.repository.TeachingEngineRepository
import com.example.data.security.ObfuscatedAccountIdHasher
import com.example.data.security.ReplayAttackMitigation
import com.example.data.validation.DeviceReleaseValidator
import com.example.data.validation.TierStatus
import com.example.data.validation.ValidationTier
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.security.KeyPair

/**
 * PHASE 7G-C: Device, Release & Local Validation Test Suite.
 *
 * Verifies that readiness claims are partitioned rigorously across:
 * - Tier 1: Local Automated Validation (GREEN)
 * - Tier 2: Physical Device Testing (PENDING HARDWARE)
 * - Tier 3: External Production Verification (YELLOW EXTERNAL PENDING)
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class Phase7GCDeviceReleaseValidationTest {

    private lateinit var context: Context
    private lateinit var keyPair: KeyPair

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        keyPair = AsymmetricKeyUtils.generateRsaKeyPair(2048)
    }

    // TEST 1: The 3 tiers are distinct and structured
    @Test
    fun test01_tierDistinction_separatesAutomatedPhysicalAndExternalTiers() {
        val audit = DeviceReleaseValidator.performComprehensiveAudit()
        assertNotNull(audit.tier1Automated)
        assertNotNull(audit.tier2PhysicalDevice)
        assertNotNull(audit.tier3ExternalProduction)

        assertEquals(ValidationTier.TIER_1_LOCAL_AUTOMATED, audit.tier1Automated.tier)
        assertEquals(ValidationTier.TIER_2_PHYSICAL_DEVICE, audit.tier2PhysicalDevice.tier)
        assertEquals(ValidationTier.TIER_3_EXTERNAL_PRODUCTION, audit.tier3ExternalProduction.tier)
    }

    // TEST 2: Tier 1 (Automated JVM/Robolectric) is GREEN
    @Test
    fun test02_tier1Automated_reportsGreenPassed() {
        val tier1 = DeviceReleaseValidator.evaluateTier1LocalAutomated()
        assertEquals(TierStatus.GREEN_PASSED, tier1.status)
        assertEquals(tier1.totalChecks, tier1.passedChecks)
        assertTrue(tier1.notes.isNotEmpty())
    }

    // TEST 3: Tier 2 (Physical Device) explicitly reports PENDING_HARDWARE_REQUIRED
    @Test
    fun test03_tier2PhysicalDevice_reportsPendingHardwareRequired() {
        val tier2 = DeviceReleaseValidator.evaluateTier2PhysicalDevice()
        assertEquals(TierStatus.PENDING_HARDWARE_REQUIRED, tier2.status)
        assertEquals(0, tier2.passedChecks)
        assertTrue(tier2.notes.all { it.contains("PENDING HARDWARE") })
    }

    // TEST 4: Tier 3 (External Production) explicitly reports YELLOW_LOCALLY_READY_EXTERNAL_PENDING
    @Test
    fun test04_tier3ExternalProduction_reportsYellowExternalPending() {
        val tier3 = DeviceReleaseValidator.evaluateTier3ExternalProduction()
        assertEquals(TierStatus.YELLOW_LOCALLY_READY_EXTERNAL_PENDING, tier3.status)
        assertEquals(0, tier3.passedChecks)
        assertTrue(tier3.notes.all { it.contains("EXTERNAL PENDING") })
    }

    // TEST 5: Overall readiness is strictly YELLOW, not falsely GREEN
    @Test
    fun test05_overallReadiness_isYellowNotGreen() {
        val audit = DeviceReleaseValidator.performComprehensiveAudit()
        assertEquals(TierStatus.YELLOW_LOCALLY_READY_EXTERNAL_PENDING, audit.overallStatus)
    }

    // TEST 6: Manifest audit confirms Target SDK is compliant (targetSdk >= 34, current 36)
    @Test
    fun test06_manifestAudit_targetSdkCompliant() {
        val manifest = DeviceReleaseValidator.auditManifestAndReleaseConfig(minSdk = 24, targetSdk = 36)
        assertTrue("Target SDK 36 must be compliant with Google Play requirement (>= 34)", manifest.isTargetSdkCompliant)
        assertEquals(24, manifest.minSdk)
        assertEquals(36, manifest.targetSdk)
    }

    // TEST 7: Manifest audit enforces least-privilege permissions (no restricted storage or camera)
    @Test
    fun test07_manifestAudit_leastPrivilegePermissions() {
        val safePermissions = listOf(
            "android.permission.INTERNET",
            "android.permission.ACCESS_NETWORK_STATE",
            "com.android.vending.BILLING"
        )
        val manifest = DeviceReleaseValidator.auditManifestAndReleaseConfig(permissions = safePermissions)
        assertFalse("App must not request restricted storage or location permissions", manifest.hasRestrictedPermissions)
    }

    // TEST 8: Rejects restricted storage permission when detected in audit
    @Test
    fun test08_manifestAudit_flagsRestrictedPermissionsIfPresent() {
        val badPermissions = listOf(
            "android.permission.INTERNET",
            "android.permission.READ_EXTERNAL_STORAGE"
        )
        val manifest = DeviceReleaseValidator.auditManifestAndReleaseConfig(permissions = badPermissions)
        assertTrue("Manifest audit must flag restricted storage permissions", manifest.hasRestrictedPermissions)
    }

    // TEST 9: Room database student learning records are 100% preserved
    @Test
    fun test09_roomDatabase_persistsStudentDataUnderReleaseAudits() = runTest {
        val db = AppDatabase.getDatabase(context)
        val repository = TeachingEngineRepository(db)
        repository.initializeSeedDataIfNeeded()

        val assessmentId = "asmt_p7gc_audit"
        db.assessmentDao().insertAssessment(
            AssessmentDefinitionEntity(
                id = assessmentId,
                title = "Phase 7G-C Release Persistence Test",
                subjectId = "BOTANY"
            )
        )

        val sessionId = "session_p7gc_001"
        db.assessmentDao().insertSession(
            AssessmentSessionEntity(
                id = sessionId,
                assessmentId = assessmentId,
                studentId = "default_learner",
                score = 92,
                maximumMarks = 100
            )
        )

        // Perform comprehensive release audit
        val audit = DeviceReleaseValidator.performComprehensiveAudit()
        assertNotNull(audit)

        // Verify data intact
        val session = db.assessmentDao().getSessionById(sessionId)
        assertNotNull(session)
        assertEquals(92, session?.score)
    }

    // TEST 10: End-to-end billing security verification operational in Tier 1
    @Test
    fun test10_billingValidatorAndAsymmetricCrypto_functionalInTier1() {
        val replay = ReplayAttackMitigation()
        val validator = ProductionBillingSecurityValidator(
            serverPublicKey = keyPair.public,
            replayMitigation = replay,
            expectedPackageName = "com.aistudio.neetteachingengine"
        )

        val userId = "student_p7gc_verify"
        val hash = ObfuscatedAccountIdHasher.hashAccountId(userId)
        val now = System.currentTimeMillis()

        val purchase = SecurePlayPurchaseRecord(
            orderId = "GPA.9876-5432-1098-76543",
            packageName = "com.aistudio.neetteachingengine",
            productId = StandardNeetProducts.PRODUCT_ANNUAL_PRO,
            purchaseTime = now,
            purchaseState = PlayPurchaseState.PURCHASED,
            purchaseToken = "tok_p7gc_001",
            obfuscatedAccountId = hash,
            acknowledged = true
        )

        val grant = UserEntitlement(
            entitlementId = "ent_p7gc_001",
            userId = userId,
            accessType = AccessType.PAID,
            planId = StandardNeetProducts.PRODUCT_ANNUAL_PRO,
            status = com.example.data.entitlement.EntitlementStatus.ACTIVE,
            startsAt = now,
            expiresAt = now + 365L * 86400000L,
            source = com.example.data.entitlement.EntitlementSource.GOOGLE_PLAY,
            createdAt = now,
            updatedAt = now
        )

        val signature = AsymmetricGrantSigner.signGrant(grant, keyPair.private)

        val result = validator.validatePurchaseAndGrant(
            purchase = purchase,
            currentUserId = userId,
            signedEntitlement = grant,
            serverSignature = signature,
            grantNonce = "nonce_p7gc_001"
        )

        assertTrue(result is BillingSecurityValidationResult.Valid)
    }
}
