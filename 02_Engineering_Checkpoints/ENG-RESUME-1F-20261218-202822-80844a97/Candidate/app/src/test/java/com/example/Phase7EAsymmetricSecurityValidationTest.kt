package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.auth.AuthenticationService
import com.example.data.auth.DevelopmentSafeAuthProvider
import com.example.data.auth.EncryptedAuthSessionStorage
import com.example.data.billing.AsymmetricBackendPurchaseVerifier
import com.example.data.billing.BillingConnectionState
import com.example.data.billing.BillingDeploymentStatus
import com.example.data.billing.MockBillingManager
import com.example.data.billing.PurchaseFlowOutcome
import com.example.data.billing.PurchaseVerificationRequest
import com.example.data.billing.StandardNeetProducts
import com.example.data.entitlement.AccessDecision
import com.example.data.entitlement.AccessType
import com.example.data.entitlement.EntitlementResult
import com.example.data.entitlement.EntitlementService
import com.example.data.entitlement.EntitlementSource
import com.example.data.entitlement.EntitlementStatus
import com.example.data.entitlement.FeatureKey
import com.example.data.entitlement.InMemoryEntitlementStorage
import com.example.data.entitlement.UserEntitlement
import com.example.data.local.AppDatabase
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentSessionEntity
import com.example.data.remote.security.AsymmetricAlgorithm
import com.example.data.remote.security.AsymmetricContractVerificationProvider
import com.example.data.remote.security.AsymmetricGrantSigner
import com.example.data.remote.security.AsymmetricGrantVerifier
import com.example.data.remote.security.AsymmetricKeyUtils
import com.example.data.remote.security.EmbeddedPublicKeyProvider
import com.example.data.remote.security.EntitlementGrantSignature
import com.example.data.remote.security.RotatedPublicKeyProvider
import com.example.data.remote.security.TokenVerificationRequest
import com.example.data.remote.security.fixtureTokenRequest
import com.example.data.remote.security.TokenVerificationResult
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.security.KeyPair
import java.security.PrivateKey
import java.security.PublicKey

/**
 * PHASE 7E: Asymmetric Security Architecture & Elimination of Client-Held Signing Secrets.
 *
 * Validates the core objectives of Phase 7E:
 * 1. Operational readiness status remains YELLOW: locally prepared, external integration testing pending.
 * 2. Asymmetric key utilities generate valid RSA-2048 and ECDSA P-256 keypairs with Base64 conversion.
 * 3. AsymmetricGrantSigner (server PrivateKey) and AsymmetricGrantVerifier (client PublicKey) succeed for RSA.
 * 4. AsymmetricGrantSigner and AsymmetricGrantVerifier succeed for ECDSA.
 * 5. Tampered entitlement grant fields (e.g. accessType elevated to PAID) fail public key verification.
 * 6. Corrupted signature fails verification gracefully without throwing uncaught exceptions.
 * 7. Attacker possessing a different private key CANNOT forge signatures that verify against legitimate PublicKey.
 * 8. Zero client-held secret: Client requires and stores ONLY the PublicKey (EmbeddedPublicKeyProvider).
 * 9. Key rotation support: RotatedPublicKeyProvider allows graceful verification across active and legacy keys.
 * 10. EntitlementService.syncWithBackendAsymmetric verifies authoritative server upgrade to PAID.
 * 11. EntitlementService.syncWithBackendAsymmetric rejects rogue server grants signed with untrusted keys.
 * 12. EntitlementService.syncWithBackendAsymmetric enforces immediate revocation.
 * 13. End-to-end purchaseAndVerifyAsymmetric verifies Play Billing purchase and upgrades to PAID using PublicKey.
 * 14. purchaseAndVerifyAsymmetric rejects fraudulent purchase tokens.
 * 15. purchaseAndVerifyAsymmetric handles user cancellations cleanly without state alteration.
 * 16. purchaseAndVerifyAsymmetric rejects grants signed by an unauthorized server key.
 * 17. 100% preservation of Room database learning records across asymmetric sync and billing upgrades.
 * 18. Regression: Phase 7A authentication remains intact.
 * 19. Regression: Phase 7B entitlement access evaluation remains intact.
 * 20. Regression: Phase 7C backend security contract validation remains intact.
 * 21. Regression: Phase 7D NEET product catalog and billing state transitions remain intact.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class Phase7EAsymmetricSecurityValidationTest {

    private var testDatabase: AppDatabase? = null

    private lateinit var context: Context
    private lateinit var authService: AuthenticationService
    private lateinit var entitlementStorage: InMemoryEntitlementStorage
    private lateinit var entitlementService: EntitlementService
    private lateinit var billingManager: MockBillingManager

    // Authoritative Server Asymmetric Keypair (simulates Cloud KMS in tests)
    private lateinit var serverKeyPair: KeyPair
    private lateinit var serverPrivateKey: PrivateKey
    private lateinit var serverPublicKey: PublicKey

    @Before
    fun setUp() = runTest {
        context = ApplicationProvider.getApplicationContext()
        val authStorage = EncryptedAuthSessionStorage(context, "test_p7e_auth_session.bin")
        val devProvider = DevelopmentSafeAuthProvider()
        authService = AuthenticationService.createForTesting(authStorage, devProvider)
        entitlementStorage = InMemoryEntitlementStorage()


        billingManager = MockBillingManager()

        // Generate authoritative server RSA keypair
        serverKeyPair = AsymmetricKeyUtils.generateRsaKeyPair(2048)
        serverPrivateKey = serverKeyPair.private
        serverPublicKey = serverKeyPair.public
        entitlementService = EntitlementService(authService, entitlementStorage, trustedGrantKeys = listOf(serverPublicKey))
        entitlementService.initialize()
    }

    @After

    fun tearDown() {

        testDatabase?.close()

        testDatabase = null

    }


    // INVARIANT 1: Deployment status remains YELLOW until external integration testing is completed.
    @Test
    fun test01_deploymentStatus_remainsYellowUntilExternalIntegrationComplete() {
        val status = billingManager.deploymentStatus
        assertEquals(
            "Phase 7E status must remain YELLOW_LOCALLY_PREPARED until live Google Play & backend integration testing completes",
            BillingDeploymentStatus.YELLOW_LOCALLY_PREPARED,
            status
        )
        assertTrue(status.description.contains("Locally prepared"))
    }

    // INVARIANT 2: Asymmetric key utilities generate valid RSA and EC keypairs with Base64 roundtripping.
    @Test
    fun test02_asymmetricKeyUtils_generatesValidRsaAndEcKeyPairs() {
        // RSA Keypair & Base64 roundtrip
        val rsaPair = AsymmetricKeyUtils.generateRsaKeyPair(2048)
        val rsaPubBase64 = AsymmetricKeyUtils.publicKeyToBase64(rsaPair.public)
        val reconstructedRsaPub = AsymmetricKeyUtils.base64ToRsaPublicKey(rsaPubBase64)
        assertEquals("RSA", reconstructedRsaPub.algorithm)
        assertEquals(rsaPair.public, reconstructedRsaPub)

        // EC Keypair & Base64 roundtrip
        val ecPair = AsymmetricKeyUtils.generateEcKeyPair()
        val ecPubBase64 = AsymmetricKeyUtils.publicKeyToBase64(ecPair.public)
        val reconstructedEcPub = AsymmetricKeyUtils.base64ToEcPublicKey(ecPubBase64)
        assertEquals("EC", reconstructedEcPub.algorithm)
        assertEquals(ecPair.public, reconstructedEcPub)
    }

    // INVARIANT 3: Server PrivateKey signs, client PublicKey verifies for RSA.
    @Test
    fun test03_asymmetricGrantSignerAndVerifier_rsaSuccessFlow() {
        val entitlement = UserEntitlement(
            entitlementId = "ent_rsa_001",
            userId = "usr_student_01",
            accessType = AccessType.PAID,
            planId = StandardNeetProducts.PRODUCT_ANNUAL_PRO,
            status = EntitlementStatus.ACTIVE,
            startsAt = 1000L,
            expiresAt = 50000L,
            source = EntitlementSource.GOOGLE_PLAY,
            createdAt = 1000L,
            updatedAt = 1000L
        )

        val signature = AsymmetricGrantSigner.signGrant(entitlement, serverPrivateKey, AsymmetricAlgorithm.RSA_SHA256)
        assertFalse(signature.isBlank())

        val isValid = AsymmetricGrantVerifier.verifyGrant(entitlement, signature, serverPublicKey, AsymmetricAlgorithm.RSA_SHA256)
        assertTrue("Client must verify legitimate server RSA signature using only PublicKey", isValid)
    }

    // INVARIANT 4: Server PrivateKey signs, client PublicKey verifies for ECDSA.
    @Test
    fun test04_asymmetricGrantSignerAndVerifier_ecSuccessFlow() {
        val ecPair = AsymmetricKeyUtils.generateEcKeyPair()
        val entitlement = UserEntitlement(
            entitlementId = "ent_ec_001",
            userId = "usr_student_02",
            accessType = AccessType.PAID,
            planId = StandardNeetProducts.PRODUCT_MONTHLY_PRO,
            status = EntitlementStatus.ACTIVE,
            startsAt = 2000L,
            expiresAt = 60000L,
            source = EntitlementSource.GOOGLE_PLAY,
            createdAt = 2000L,
            updatedAt = 2000L
        )

        val signature = AsymmetricGrantSigner.signGrant(entitlement, ecPair.private, AsymmetricAlgorithm.ECDSA_SHA256)
        assertFalse(signature.isBlank())

        val isValid = AsymmetricGrantVerifier.verifyGrant(entitlement, signature, ecPair.public, AsymmetricAlgorithm.ECDSA_SHA256)
        assertTrue("Client must verify legitimate server ECDSA signature using only PublicKey", isValid)
    }

    // INVARIANT 5: Tampered entitlement grant fields fail asymmetric verification.
    @Test
    fun test05_tamperedEntitlement_failsAsymmetricVerification() {
        val legitimateEntitlement = UserEntitlement(
            entitlementId = "ent_legit_001",
            userId = "usr_student_03",
            accessType = AccessType.FREE,
            planId = null,
            status = EntitlementStatus.ACTIVE,
            startsAt = 1000L,
            expiresAt = null,
            source = EntitlementSource.FREE_TIER,
            createdAt = 1000L,
            updatedAt = 1000L
        )

        val signature = AsymmetricGrantSigner.signGrant(legitimateEntitlement, serverPrivateKey)

        // Attacker attempts to modify accessType from FREE to PAID
        val tamperedEntitlement = legitimateEntitlement.copy(accessType = AccessType.PAID)
        val isTamperedValid = AsymmetricGrantVerifier.verifyGrant(tamperedEntitlement, signature, serverPublicKey)
        assertFalse("Tampered entitlement grant must fail signature verification", isTamperedValid)

        // Attacker attempts to change userId
        val spoofedUserEntitlement = legitimateEntitlement.copy(userId = "usr_other_student")
        val isSpoofedValid = AsymmetricGrantVerifier.verifyGrant(spoofedUserEntitlement, signature, serverPublicKey)
        assertFalse("Spoofed userId must fail signature verification", isSpoofedValid)
    }

    // INVARIANT 6: Corrupted signature fails verification gracefully without throwing uncaught exceptions.
    @Test
    fun test06_corruptedSignature_failsAsymmetricVerification() {
        val entitlement = UserEntitlement.defaultFree("usr_student_04")

        assertFalse(AsymmetricGrantVerifier.verifyGrant(entitlement, null, serverPublicKey))
        assertFalse(AsymmetricGrantVerifier.verifyGrant(entitlement, "", serverPublicKey))
        assertFalse(AsymmetricGrantVerifier.verifyGrant(entitlement, "not_valid_base64!#$", serverPublicKey))
        assertFalse(AsymmetricGrantVerifier.verifyGrant(entitlement, "YWJjZGVmZ2hpamtsbW5vcA==", serverPublicKey))
    }

    // INVARIANT 7: Rogue private key cannot forge signatures that verify against legitimate PublicKey.
    @Test
    fun test07_unauthorizedPrivateKey_failsVerificationAgainstLegitimatePublicKey() {
        // Attacker creates their own keypair
        val attackerKeyPair = AsymmetricKeyUtils.generateRsaKeyPair(2048)
        val fraudulentPaidGrant = UserEntitlement(
            entitlementId = "ent_forged_001",
            userId = "usr_attacker",
            accessType = AccessType.PAID,
            planId = StandardNeetProducts.PRODUCT_ANNUAL_PRO,
            status = EntitlementStatus.ACTIVE,
            startsAt = 1000L,
            expiresAt = 99999999L,
            source = EntitlementSource.GOOGLE_PLAY,
            createdAt = 1000L,
            updatedAt = 1000L
        )

        // Attacker signs with their own private key
        val forgedSignature = AsymmetricGrantSigner.signGrant(fraudulentPaidGrant, attackerKeyPair.private)

        // Client verifies with genuine server public key
        val isValid = AsymmetricGrantVerifier.verifyGrant(fraudulentPaidGrant, forgedSignature, serverPublicKey)
        assertFalse("Signature signed by rogue private key must be rejected by genuine public key", isValid)
    }

    // INVARIANT 8: Zero client-held secret: Client requires and stores ONLY the PublicKey.
    @Test
    fun test08_zeroClientHeldSecret_clientVerifierRequiresOnlyPublicKey() {
        val provider = EmbeddedPublicKeyProvider(serverPublicKey, "k_neet_primary_2026")
        assertEquals("k_neet_primary_2026", provider.currentKeyId)
        assertEquals(serverPublicKey, provider.getActivePublicKey())

        val grant = UserEntitlement.defaultFree("usr_student_05")
        val signature = AsymmetricGrantSigner.signGrant(grant, serverPrivateKey)

        val verified = AsymmetricGrantVerifier.verifyGrant(grant, signature, provider.getActivePublicKey())
        assertTrue("Client verifies with embedded public key with zero shared secrets", verified)
    }

    // INVARIANT 9: Key rotation support: RotatedPublicKeyProvider allows verification across active and legacy keys.
    @Test
    fun test09_rotatedPublicKeyProvider_supportsKeyRotationFallback() {
        val legacyKeyPair = AsymmetricKeyUtils.generateRsaKeyPair(2048)
        val activeKeyPair = AsymmetricKeyUtils.generateRsaKeyPair(2048)
        val unknownKeyPair = AsymmetricKeyUtils.generateRsaKeyPair(2048)

        val rotationProvider = RotatedPublicKeyProvider(
            activeKey = activeKeyPair.public,
            fallbackKeys = listOf(legacyKeyPair.public),
            currentKeyId = "k_active_2026"
        )

        val entitlement = UserEntitlement.defaultFree("usr_student_06")

        // 1. Signature from active key is accepted
        val activeSig = AsymmetricGrantSigner.signGrant(entitlement, activeKeyPair.private)
        assertTrue(
            AsymmetricGrantVerifier.verifyGrantWithKeyList(
                entitlement,
                activeSig,
                rotationProvider.getAllValidPublicKeys()
            )
        )

        // 2. Signature from legacy key is accepted during rotation window
        val legacySig = AsymmetricGrantSigner.signGrant(entitlement, legacyKeyPair.private)
        assertTrue(
            AsymmetricGrantVerifier.verifyGrantWithKeyList(
                entitlement,
                legacySig,
                rotationProvider.getAllValidPublicKeys()
            )
        )

        // 3. Signature from unknown/attacker key is rejected
        val unknownSig = AsymmetricGrantSigner.signGrant(entitlement, unknownKeyPair.private)
        assertFalse(
            AsymmetricGrantVerifier.verifyGrantWithKeyList(
                entitlement,
                unknownSig,
                rotationProvider.getAllValidPublicKeys()
            )
        )
    }

    // INVARIANT 10: EntitlementService.syncWithBackendAsymmetric verifies authoritative server upgrade to PAID.
    @Test
    fun test10_entitlementService_syncWithBackendAsymmetric_upgradesUserToPaidAuthoritatively() = runTest {
        val userId = "usr_student_sync_01"
        authService.signInDevelopment(userId = userId, displayName = "Sync Student")
        assertEquals(AccessType.FREE, entitlementService.currentEntitlement.value.accessType)

        // Server authoritative grant
        val serverProvider = AsymmetricContractVerificationProvider(
            serverPrivateKey = serverPrivateKey,
            serverPublicKey = serverPublicKey
        )
        val paidGrant = UserEntitlement(
            entitlementId = "ent_server_paid_001",
            userId = userId,
            accessType = AccessType.PAID,
            planId = StandardNeetProducts.PRODUCT_ANNUAL_PRO,
            status = EntitlementStatus.ACTIVE,
            startsAt = System.currentTimeMillis(),
            expiresAt = System.currentTimeMillis() + 365L * 86400000L,
            source = EntitlementSource.GOOGLE_PLAY,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        serverProvider.setServerEntitlement(paidGrant)

        // Client syncs using ONLY the server's PublicKey
        val result = entitlementService.syncWithBackendAsymmetric(serverProvider, serverPublicKey)
        assertTrue("Sync must succeed", result is EntitlementResult.Success)

        // User is now upgraded to PAID and premium content is unlocked
        assertEquals(AccessType.PAID, entitlementService.currentEntitlement.value.accessType)
        val decision = entitlementService.evaluateAccess(FeatureKey.PREMIUM_CONTENT)
        assertTrue("Premium content must now be Granted", decision is AccessDecision.Granted)
    }

    // INVARIANT 11: EntitlementService.syncWithBackendAsymmetric rejects rogue server grants.
    @Test
    fun test11_entitlementService_syncWithBackendAsymmetric_rejectsForgedGrantFromRogueServer() = runTest {
        val userId = "usr_student_sync_02"
        authService.signInDevelopment(userId = userId, displayName = "Honest Student")
        assertEquals(AccessType.FREE, entitlementService.currentEntitlement.value.accessType)

        // Rogue server with unauthorized keypair
        val rogueKeyPair = AsymmetricKeyUtils.generateRsaKeyPair(2048)
        val rogueProvider = AsymmetricContractVerificationProvider(
            serverPrivateKey = rogueKeyPair.private,
            serverPublicKey = rogueKeyPair.public
        )
        val roguePaidGrant = UserEntitlement(
            entitlementId = "ent_rogue_001",
            userId = userId,
            accessType = AccessType.PAID,
            planId = StandardNeetProducts.PRODUCT_ANNUAL_PRO,
            status = EntitlementStatus.ACTIVE,
            startsAt = System.currentTimeMillis(),
            expiresAt = System.currentTimeMillis() + 365L * 86400000L,
            source = EntitlementSource.GOOGLE_PLAY,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        rogueProvider.setServerEntitlement(roguePaidGrant)

        // Client syncs expecting genuine serverPublicKey
        val result = entitlementService.syncWithBackendAsymmetric(rogueProvider, serverPublicKey)
        assertTrue("Sync must fail due to untrusted signature", result is EntitlementResult.Failure)
        assertEquals(AccessType.FREE, entitlementService.currentEntitlement.value.accessType)
    }

    // INVARIANT 12: EntitlementService.syncWithBackendAsymmetric enforces immediate revocation.
    @Test
    fun test12_entitlementService_syncWithBackendAsymmetric_enforcesImmediateRevocation() = runTest {
        val userId = "usr_student_sync_03"
        authService.signInDevelopment(userId = userId, displayName = "Revoked Student")

        val serverProvider = AsymmetricContractVerificationProvider(
            serverPrivateKey = serverPrivateKey,
            serverPublicKey = serverPublicKey
        )
        val revokedGrant = UserEntitlement(
            entitlementId = "ent_revoked_001",
            userId = userId,
            accessType = AccessType.PAID,
            planId = StandardNeetProducts.PRODUCT_MONTHLY_PRO,
            status = EntitlementStatus.REVOKED,
            startsAt = 1000L,
            expiresAt = 90000L,
            source = EntitlementSource.GOOGLE_PLAY,
            createdAt = 1000L,
            updatedAt = System.currentTimeMillis()
        )
        serverProvider.setServerEntitlement(revokedGrant)

        val result = entitlementService.syncWithBackendAsymmetric(serverProvider, serverPublicKey)
        assertTrue(result is EntitlementResult.Success)
        assertEquals(EntitlementStatus.REVOKED, entitlementService.currentEntitlement.value.status)

        val decision = entitlementService.evaluateAccess(FeatureKey.PREMIUM_CONTENT)
        assertTrue("Revoked user must be denied premium access", decision is AccessDecision.Denied)
    }

    // INVARIANT 13: End-to-end purchaseAndVerifyAsymmetric verifies purchase and upgrades to PAID using PublicKey.
    @Test
    fun test13_billingManager_purchaseAndVerifyAsymmetric_endToEndSuccess() = runTest {
        val userId = "usr_asym_buyer"
        authService.signInDevelopment(userId = userId, displayName = "Asym Buyer")
        assertEquals(AccessType.FREE, entitlementService.currentEntitlement.value.accessType)

        val verifier = AsymmetricBackendPurchaseVerifier(
            serverPrivateKey = serverPrivateKey,
            serverPublicKey = serverPublicKey
        )

        val outcome = billingManager.purchaseAndVerifyAsymmetric(
            userId = userId,
            productId = StandardNeetProducts.PRODUCT_MONTHLY_PRO,
            verifier = verifier,
            entitlementService = entitlementService,
            publicKey = serverPublicKey
        )

        assertTrue("Outcome must be Success", outcome is PurchaseFlowOutcome.Success)
        val success = outcome as PurchaseFlowOutcome.Success
        assertEquals(AccessType.PAID, success.entitlement.accessType)
        assertTrue("Purchase record must be marked acknowledged", success.purchaseRecord.isAcknowledged)

        assertEquals(AccessType.PAID, entitlementService.currentEntitlement.value.accessType)
        val decision = entitlementService.evaluateAccess(FeatureKey.PREMIUM_CONTENT)
        assertTrue(decision is AccessDecision.Granted)
    }

    // INVARIANT 14: purchaseAndVerifyAsymmetric rejects fraudulent purchase tokens.
    @Test
    fun test14_billingManager_purchaseAndVerifyAsymmetric_fraudulentTokenRejected() = runTest {
        val userId = "usr_fraud_buyer"
        authService.signInDevelopment(userId = userId, displayName = "Fraud Buyer")
        billingManager.simulateFraudulentToken = true

        val verifier = AsymmetricBackendPurchaseVerifier(
            serverPrivateKey = serverPrivateKey,
            serverPublicKey = serverPublicKey
        )

        val outcome = billingManager.purchaseAndVerifyAsymmetric(
            userId = userId,
            productId = StandardNeetProducts.PRODUCT_MONTHLY_PRO,
            verifier = verifier,
            entitlementService = entitlementService,
            publicKey = serverPublicKey
        )

        assertTrue("Outcome must be Failure", outcome is PurchaseFlowOutcome.Failure)
        assertEquals(AccessType.FREE, entitlementService.currentEntitlement.value.accessType)
    }

    // INVARIANT 15: purchaseAndVerifyAsymmetric handles user cancellations cleanly.
    @Test
    fun test15_billingManager_purchaseAndVerifyAsymmetric_userCancel_preservesExistingState() = runTest {
        val userId = "usr_cancel_buyer"
        authService.signInDevelopment(userId = userId, displayName = "Cancel Buyer")
        billingManager.simulateUserCancel = true

        val verifier = AsymmetricBackendPurchaseVerifier(
            serverPrivateKey = serverPrivateKey,
            serverPublicKey = serverPublicKey
        )

        val outcome = billingManager.purchaseAndVerifyAsymmetric(
            userId = userId,
            productId = StandardNeetProducts.PRODUCT_MONTHLY_PRO,
            verifier = verifier,
            entitlementService = entitlementService,
            publicKey = serverPublicKey
        )

        assertTrue("Outcome must be UserCanceled", outcome is PurchaseFlowOutcome.UserCanceled)
        assertEquals(AccessType.FREE, entitlementService.currentEntitlement.value.accessType)
    }

    // INVARIANT 16: purchaseAndVerifyAsymmetric rejects grants signed by unauthorized server key.
    @Test
    fun test16_billingManager_purchaseAndVerifyAsymmetric_unauthorizedServerSignatureRejected() = runTest {
        val userId = "usr_tamper_buyer"
        authService.signInDevelopment(userId = userId, displayName = "Tamper Buyer")

        val rogueKeyPair = AsymmetricKeyUtils.generateRsaKeyPair(2048)
        val rogueVerifier = AsymmetricBackendPurchaseVerifier(
            serverPrivateKey = rogueKeyPair.private,
            serverPublicKey = rogueKeyPair.public
        )

        val outcome = billingManager.purchaseAndVerifyAsymmetric(
            userId = userId,
            productId = StandardNeetProducts.PRODUCT_MONTHLY_PRO,
            verifier = rogueVerifier,
            entitlementService = entitlementService,
            publicKey = serverPublicKey // Client expects genuine server key!
        )

        assertTrue("Outcome must be Failure", outcome is PurchaseFlowOutcome.Failure)
        val failure = outcome as PurchaseFlowOutcome.Failure
        assertEquals("INVALID_GRANT_SIGNATURE", failure.errorCode)
        assertEquals(AccessType.FREE, entitlementService.currentEntitlement.value.accessType)
    }

    // INVARIANT 17: 100% preservation of Room database learning records across asymmetric sync and billing upgrades.
    @Test
    fun test17_roomLearningDatabase_preserved100PercentAcrossAsymmetricSyncAndPurchase() = runTest {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        testDatabase = db
        val repository = TeachingEngineRepository(db)
        repository.initializeSeedDataIfNeeded()

        val assessmentId = "asmt_p7e_retention"
        db.assessmentDao().insertAssessment(
            AssessmentDefinitionEntity(
                id = assessmentId,
                title = "Phase 7E Cryptographic Integrity Exam",
                subjectId = "BOTANY"
            )
        )

        val sessionId = "session_p7e_retention_001"
        db.assessmentDao().insertSession(
            AssessmentSessionEntity(
                id = sessionId,
                assessmentId = assessmentId,
                studentId = "default_learner",
                score = 88,
                maximumMarks = 100
            )
        )

        val userId = "usr_retention_p7e"
        authService.signInDevelopment(userId = userId, displayName = "P7E Learner")

        val verifier = AsymmetricBackendPurchaseVerifier(
            serverPrivateKey = serverPrivateKey,
            serverPublicKey = serverPublicKey
        )

        val outcome = billingManager.purchaseAndVerifyAsymmetric(
            userId = userId,
            productId = StandardNeetProducts.PRODUCT_ANNUAL_PRO,
            verifier = verifier,
            entitlementService = entitlementService,
            publicKey = serverPublicKey
        )
        assertTrue(outcome is PurchaseFlowOutcome.Success)

        // Verify Room data is untouched
        val session = db.assessmentDao().getSessionById(sessionId)
        assertNotNull("Session in Room must be 100% preserved", session)
        assertEquals(88, session?.score)
        assertEquals(100, session?.maximumMarks)
    }

    // INVARIANT 18: Regression: Phase 7A authentication remains intact.
    @Test
    fun test18_regression_phase7A_authentication_remainsIntact() = runTest {
        val res = authService.signInDevelopment("usr_doctor_01", "Dr. Ayesha", "student001@example.com")
        assertTrue(res is com.example.data.auth.AuthResult.Success)
        assertEquals("usr_doctor_01", authService.currentIdentity?.userId)
    }

    // INVARIANT 19: Regression: Phase 7B entitlement access evaluation remains intact.
    @Test
    fun test19_regression_phase7B_entitlement_accessDecisionsRemainIntact() = runTest {
        val coreDecision = entitlementService.evaluateAccess(FeatureKey.CORE_LEARNING)
        assertTrue(coreDecision.isGranted)
        val aiTeacherDecision = entitlementService.evaluateAccess(FeatureKey.AI_TEACHER)
        assertTrue(aiTeacherDecision.isGranted)
    }

    // INVARIANT 20: Regression: Phase 7C backend security contract validation remains intact.
    @Test
    fun test20_regression_phase7C_backendSecurityContractsRemainIntact() = runTest {
        val provider = AsymmetricContractVerificationProvider(
            serverPrivateKey = serverPrivateKey,
            serverPublicKey = serverPublicKey
        )
        val tokenRes = provider.verifyToken(fixtureTokenRequest("tok_valid_doc_STUDENT"))
        assertTrue(tokenRes is TokenVerificationResult.Verified)
    }

    // INVARIANT 21: Regression: Phase 7D NEET product catalog and billing state remain intact.
    @Test
    fun test21_regression_phase7D_productCatalogAndBillingStateRemainIntact() = runTest {
        assertEquals(3, StandardNeetProducts.ALL_PRODUCTS.size)
        billingManager.startConnection()
        assertEquals(BillingConnectionState.CONNECTED, billingManager.connectionState.value)
        val products = billingManager.queryProductDetails()
        assertEquals(3, products.size)
    }
}


