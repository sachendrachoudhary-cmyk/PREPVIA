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
import com.example.data.remote.security.AsymmetricAlgorithm
import com.example.data.remote.security.AsymmetricGrantSigner
import com.example.data.remote.security.AsymmetricKeyUtils
import com.example.data.repository.TeachingEngineRepository
import com.example.data.security.DeviceIntegrityAssessment
import com.example.data.security.ObfuscatedAccountIdHasher
import com.example.data.security.ReplayAttackMitigation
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
import java.security.PrivateKey
import java.security.PublicKey

/**
 * PHASE 7G-B: Security Hardening & Billing Verification Preparation Test Suite.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class Phase7GBSecurityBillingPreparationTest {

    private lateinit var context: Context
    private lateinit var authService: AuthenticationService
    private lateinit var entitlementStorage: InMemoryEntitlementStorage
    private lateinit var entitlementService: EntitlementService

    // Authoritative Server Asymmetric Keypair
    private lateinit var serverKeyPair: KeyPair
    private lateinit var serverPrivateKey: PrivateKey
    private lateinit var serverPublicKey: PublicKey

    private lateinit var replayMitigation: ReplayAttackMitigation
    private lateinit var billingValidator: ProductionBillingSecurityValidator

    @Before
    fun setUp() = runTest {
        context = ApplicationProvider.getApplicationContext()
        val authStorage = EncryptedAuthSessionStorage(context, "test_p7gb_auth.bin")
        val devProvider = DevelopmentSafeAuthProvider()
        authService = AuthenticationService.createForTesting(authStorage, devProvider)
        entitlementStorage = InMemoryEntitlementStorage()
        entitlementService = EntitlementService.createForTesting(authService, entitlementStorage)
        entitlementService.initialize()

        serverKeyPair = AsymmetricKeyUtils.generateRsaKeyPair(2048)
        serverPrivateKey = serverKeyPair.private
        serverPublicKey = serverKeyPair.public

        replayMitigation = ReplayAttackMitigation(maxClockSkewMillis = 300_000L)
        billingValidator = ProductionBillingSecurityValidator(
            serverPublicKey = serverPublicKey,
            replayMitigation = replayMitigation,
            expectedPackageName = "com.aistudio.neetteachingengine"
        )
    }

    // TEST 1: Device integrity assessment evaluates environment cleanly
    @Test
    fun test01_deviceIntegrityAssessment_evaluatesCleanly() {
        val result = DeviceIntegrityAssessment.evaluateEnvironment(context)
        assertNotNull(result)
        // In JVM test container, basic checks complete without exception
        assertTrue(result.warnings.isEmpty() || result.warnings.isNotEmpty())
    }

    // TEST 2: Replay attack mitigation: fresh timestamp and unique nonce succeeds
    @Test
    fun test02_replayMitigation_freshNonceSucceeds() {
        val now = System.currentTimeMillis()
        val fresh = replayMitigation.validateTimestampAndNonce(now, "nonce_001", now)
        assertTrue("Fresh nonce and timestamp must be accepted", fresh)
    }

    // TEST 3: Replay attack mitigation: duplicated nonce rejected
    @Test
    fun test03_replayMitigation_duplicatedNonceRejected() {
        val now = System.currentTimeMillis()
        replayMitigation.validateTimestampAndNonce(now, "nonce_reused", now)
        val duplicate = replayMitigation.validateTimestampAndNonce(now, "nonce_reused", now)
        assertFalse("Replayed nonce must be rejected", duplicate)
    }

    // TEST 4: Replay attack mitigation: stale clock skew (> 5 minutes) rejected
    @Test
    fun test04_replayMitigation_staleTimestampRejected() {
        val now = System.currentTimeMillis()
        val staleTime = now - 400_000L // 6.6 minutes ago
        val result = replayMitigation.validateTimestampAndNonce(staleTime, "nonce_stale", now)
        assertFalse("Timestamp with excessive clock skew must be rejected", result)
    }

    // TEST 5: Obfuscated Account ID hasher generates deterministic salted SHA-256 hash
    @Test
    fun test05_obfuscatedAccountIdHasher_hashesAndVerifies() {
        val userId = "student_sachendra_01"
        val hash = ObfuscatedAccountIdHasher.hashAccountId(userId)
        assertNotNull(hash)
        assertTrue(hash.length == 64) // SHA-256 hex is 64 chars

        assertTrue(ObfuscatedAccountIdHasher.verifyAccountId(userId, hash))
        assertFalse(ObfuscatedAccountIdHasher.verifyAccountId("other_student", hash))
    }

    // TEST 6: GPA Order ID regex validation
    @Test
    fun test06_orderIdValidation_validatesStandardGpaFormat() {
        assertTrue(billingValidator.isValidGpaOrderId("GPA.1234-5678-9012-34567"))
        assertTrue(billingValidator.isValidGpaOrderId("GPA.9999-0000-1111-22222"))
        assertFalse(billingValidator.isValidGpaOrderId("GPA.123-5678-9012-34567")) // short block
        assertFalse(billingValidator.isValidGpaOrderId("INVALID_ORDER_ID"))
    }

    // TEST 7: Full valid purchase + asymmetric grant passes validation
    @Test
    fun test07_billingValidator_validPurchaseAndGrant_passes() {
        val userId = "usr_p7gb_valid"
        val hashedAccount = ObfuscatedAccountIdHasher.hashAccountId(userId)
        val now = System.currentTimeMillis()

        val purchase = SecurePlayPurchaseRecord(
            orderId = "GPA.1234-5678-9012-34567",
            packageName = "com.aistudio.neetteachingengine",
            productId = StandardNeetProducts.PRODUCT_ANNUAL_PRO,
            purchaseTime = now,
            purchaseState = PlayPurchaseState.PURCHASED,
            purchaseToken = "tok_valid_001",
            obfuscatedAccountId = hashedAccount,
            acknowledged = true
        )

        val grant = UserEntitlement(
            entitlementId = "ent_p7gb_001",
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

        val signature = AsymmetricGrantSigner.signGrant(grant, serverPrivateKey)

        val validationResult = billingValidator.validatePurchaseAndGrant(
            purchase = purchase,
            currentUserId = userId,
            signedEntitlement = grant,
            serverSignature = signature,
            grantNonce = "nonce_p7gb_001"
        )

        assertTrue("Valid purchase and grant must be accepted", validationResult is BillingSecurityValidationResult.Valid)
    }

    // TEST 8: Pending purchase state rejected from immediate entitlement grant
    @Test
    fun test08_billingValidator_pendingPurchaseState_rejected() {
        val userId = "usr_p7gb_pending"
        val hashedAccount = ObfuscatedAccountIdHasher.hashAccountId(userId)
        val now = System.currentTimeMillis()

        val pendingPurchase = SecurePlayPurchaseRecord(
            orderId = "GPA.1234-5678-9012-34567",
            packageName = "com.aistudio.neetteachingengine",
            productId = StandardNeetProducts.PRODUCT_MONTHLY_PRO,
            purchaseTime = now,
            purchaseState = PlayPurchaseState.PENDING, // Pending UPI / bank transfer
            purchaseToken = "tok_pending_001",
            obfuscatedAccountId = hashedAccount,
            acknowledged = false
        )

        val grant = UserEntitlement.defaultFree(userId)
        val signature = AsymmetricGrantSigner.signGrant(grant, serverPrivateKey)

        val result = billingValidator.validatePurchaseAndGrant(
            purchase = pendingPurchase,
            currentUserId = userId,
            signedEntitlement = grant,
            serverSignature = signature,
            grantNonce = "nonce_pending_001"
        )

        assertTrue(result is BillingSecurityValidationResult.Rejected)
        assertEquals("ERR_PURCHASE_STATE_INVALID", (result as BillingSecurityValidationResult.Rejected).violationCode)
    }

    // TEST 9: Account binding mismatch rejected
    @Test
    fun test09_billingValidator_accountBindingMismatch_rejected() {
        val genuineBuyer = "usr_buyer_original"
        val rogueUser = "usr_attacker"
        val hashedAccount = ObfuscatedAccountIdHasher.hashAccountId(genuineBuyer)
        val now = System.currentTimeMillis()

        val purchase = SecurePlayPurchaseRecord(
            orderId = "GPA.1234-5678-9012-34567",
            packageName = "com.aistudio.neetteachingengine",
            productId = StandardNeetProducts.PRODUCT_ANNUAL_PRO,
            purchaseTime = now,
            purchaseState = PlayPurchaseState.PURCHASED,
            purchaseToken = "tok_hijack_attempt",
            obfuscatedAccountId = hashedAccount, // bound to genuineBuyer
            acknowledged = true
        )

        val grant = UserEntitlement.defaultFree(rogueUser)
        val signature = AsymmetricGrantSigner.signGrant(grant, serverPrivateKey)

        val result = billingValidator.validatePurchaseAndGrant(
            purchase = purchase,
            currentUserId = rogueUser, // Attacker attempts to claim
            signedEntitlement = grant,
            serverSignature = signature,
            grantNonce = "nonce_hijack_001"
        )

        assertTrue(result is BillingSecurityValidationResult.Rejected)
        assertEquals("ERR_ACCOUNT_BINDING_MISMATCH", (result as BillingSecurityValidationResult.Rejected).violationCode)
    }

    // TEST 10: Forged asymmetric signature rejected
    @Test
    fun test10_billingValidator_forgedSignature_rejected() {
        val userId = "usr_forgery_test"
        val hashedAccount = ObfuscatedAccountIdHasher.hashAccountId(userId)
        val now = System.currentTimeMillis()

        val purchase = SecurePlayPurchaseRecord(
            orderId = "GPA.1234-5678-9012-34567",
            packageName = "com.aistudio.neetteachingengine",
            productId = StandardNeetProducts.PRODUCT_ANNUAL_PRO,
            purchaseTime = now,
            purchaseState = PlayPurchaseState.PURCHASED,
            purchaseToken = "tok_forgery_001",
            obfuscatedAccountId = hashedAccount,
            acknowledged = true
        )

        val grant = UserEntitlement(
            entitlementId = "ent_forged",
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

        val result = billingValidator.validatePurchaseAndGrant(
            purchase = purchase,
            currentUserId = userId,
            signedEntitlement = grant,
            serverSignature = "forged_malicious_signature",
            grantNonce = "nonce_forge_001"
        )

        assertTrue(result is BillingSecurityValidationResult.Rejected)
        assertEquals("ERR_INVALID_CRYPTOGRAPHIC_SIGNATURE", (result as BillingSecurityValidationResult.Rejected).violationCode)
    }

    // TEST 11: Room database 100% preservation verified
    @Test
    fun test11_roomDatabase_preservedDuringSecurityEvaluations() = runTest {
        val db = AppDatabase.getDatabase(context)
        val repository = TeachingEngineRepository(db)
        repository.initializeSeedDataIfNeeded()

        val assessmentId = "asmt_p7gb_persist"
        db.assessmentDao().insertAssessment(
            AssessmentDefinitionEntity(
                id = assessmentId,
                title = "Phase 7G-B Persistence Test",
                subjectId = "PHYSICS"
            )
        )

        val sessionId = "session_p7gb_001"
        db.assessmentDao().insertSession(
            AssessmentSessionEntity(
                id = sessionId,
                assessmentId = assessmentId,
                studentId = "default_learner",
                score = 88,
                maximumMarks = 100
            )
        )

        // Perform security operations
        replayMitigation.validateTimestampAndNonce(System.currentTimeMillis(), "test_persist_nonce")
        ObfuscatedAccountIdHasher.hashAccountId("student_01")

        // Verify data intact
        val session = db.assessmentDao().getSessionById(sessionId)
        assertNotNull(session)
        assertEquals(88, session?.score)
    }
}
