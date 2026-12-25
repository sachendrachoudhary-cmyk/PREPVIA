package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.auth.AuthenticationService
import com.example.data.auth.DevelopmentSafeAuthProvider
import com.example.data.auth.EncryptedAuthSessionStorage
import com.example.data.billing.BackendPurchaseVerifier
import com.example.data.billing.BillingConnectionState
import com.example.data.billing.BillingDeploymentStatus
import com.example.data.billing.BillingErrorCode
import com.example.data.billing.BillingPlanType
import com.example.data.billing.BillingProductTier
import com.example.data.billing.BillingPurchaseRecord
import com.example.data.billing.BillingPurchaseResult
import com.example.data.billing.LocalBackendPurchaseVerifier
import com.example.data.billing.AsymmetricBackendPurchaseVerifier
import com.example.data.billing.MockBillingManager
import com.example.data.billing.ProductionGooglePlayBillingAdapter
import com.example.data.billing.PurchaseFlowOutcome
import com.example.data.billing.PurchaseState
import com.example.data.billing.PurchaseVerificationRequest
import com.example.data.billing.RemoteBackendPurchaseVerifier
import com.example.data.billing.StandardNeetProducts
import com.example.data.entitlement.AccessDecision
import com.example.data.entitlement.AccessType
import com.example.data.entitlement.EntitlementService
import com.example.data.entitlement.EntitlementStatus
import com.example.data.entitlement.FeatureKey
import com.example.data.entitlement.InMemoryEntitlementStorage
import com.example.data.entitlement.UserEntitlement
import com.example.data.local.AppDatabase
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentSessionEntity
import com.example.data.remote.security.EntitlementGrantSignature
import com.example.data.remote.security.LocalContractVerificationProvider
import com.example.data.remote.security.TestHmacGrantSignature
import com.example.data.remote.security.TokenVerificationRequest
import com.example.data.remote.security.fixtureTokenRequest
import com.example.data.remote.security.FIXTURE_FIREBASE_PROJECT_ID
import com.example.data.remote.security.FIXTURE_FIREBASE_ISSUER
import com.example.data.remote.security.TokenVerificationResult
import com.example.data.remote.security.VerificationBoundary
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.nio.charset.StandardCharsets
import java.security.KeyPair
import java.security.KeyPairGenerator

/**
 * PHASE 7D: Google Play Billing Integration & Commercial Architecture Validation Suite.
 *
 * Validates all core invariants of Phase 7D:
 * 1. Operational readiness status is YELLOW: locally prepared, external deployment pending.
 * 2. Complete NEET product catalog definitions (Monthly Pro, Annual Pro, Crash Course).
 * 3. Connection state machine transitions (DISCONNECTED -> CONNECTING -> CONNECTED -> DISCONNECTED).
 * 4. Simulated connection failure sets UNAVAILABLE state cleanly.
 * 5. Product catalog query returns complete or filtered items.
 * 6. Successful purchase flow generates valid unacknowledged purchase record.
 * 7. Purchasing while disconnected is rejected with SERVICE_DISCONNECTED.
 * 8. User cancellation in purchase flow is handled cleanly without side effects.
 * 9. Already-owned item detection prevents duplicate purchase flows.
 * 10. Purchase acknowledgement requirement is tracked and updated.
 * 11. Client Non-Authority Rule: Local purchase alone does NOT elevate client entitlement.
 * 12. Backend purchase verifier validates legitimate token and issues HMAC-SHA256 signed grant.
 * 13. Backend purchase verifier rejects fraudulent / spoofed purchase tokens.
 * 14. Full end-to-end purchaseAndVerify flow successfully upgrades user to PAID with verified grant.
 * 15. User cancellation in purchaseAndVerify leaves existing FREE entitlement intact.
 * 16. Verification rejection in purchaseAndVerify leaves user on FREE tier.
 * 17. Tampered grant signature is rejected by client verifier.
 * 18. Production Google Play billing adapter safely handles missing Play Services (YELLOW).
 * 19. 100% preservation of Room database learning records across purchase/upgrade events.
 * 20. Seamless regression compatibility with Phase 7A auth, 7B entitlement, and 7C security contracts.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class Phase7DGooglePlayBillingValidationTest {

    private var testDatabase: AppDatabase? = null
    private lateinit var context: Context
    private lateinit var authService: AuthenticationService
    private lateinit var entitlementStorage: InMemoryEntitlementStorage
    private lateinit var entitlementService: EntitlementService
    private lateinit var billingManager: MockBillingManager
    private lateinit var backendPurchaseVerifier: LocalBackendPurchaseVerifier
    private lateinit var asymmetricPurchaseVerifier: AsymmetricBackendPurchaseVerifier
    private lateinit var serverKeyPair: KeyPair
    private val testServerSecretKey = "test_phase_7d_backend_secret_key_98765".toByteArray(StandardCharsets.UTF_8)

    @Before
    fun setUp() = runTest {
        context = ApplicationProvider.getApplicationContext()
        val authStorage = EncryptedAuthSessionStorage(context, "test_p7d_auth_session.bin")
        val devProvider = DevelopmentSafeAuthProvider()
        authService = AuthenticationService.createForTesting(authStorage, devProvider)
        entitlementStorage = InMemoryEntitlementStorage()


        billingManager = MockBillingManager()
        backendPurchaseVerifier = LocalBackendPurchaseVerifier(testServerSecretKey)
        serverKeyPair = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()
        entitlementService = EntitlementService(authService, entitlementStorage, trustedGrantKeys = listOf(serverKeyPair.public))
        entitlementService.initialize()
        asymmetricPurchaseVerifier = AsymmetricBackendPurchaseVerifier(serverKeyPair.private, serverKeyPair.public)
    }

    @After
    fun tearDown() {
        testDatabase?.close()
        testDatabase = null
    }
    // INVARIANT 1: Deployment status is YELLOW: locally prepared, external deployment pending.
    @Test
    fun test01_deploymentStatus_isYellowLocallyPrepared() {
        val status = billingManager.deploymentStatus
        assertEquals(
            "Phase 7D expected status must be YELLOW_LOCALLY_PREPARED",
            BillingDeploymentStatus.YELLOW_LOCALLY_PREPARED,
            status
        )
        assertTrue(
            "Status description must explain local preparation and pending external deployment",
            status.description.contains("Locally prepared") && status.description.contains("external")
        )
    }

    // INVARIANT 2: Complete NEET product catalog definitions.
    @Test
    fun test02_productCatalog_containsAllNeetOfferings() {
        val allProducts = StandardNeetProducts.ALL_PRODUCTS
        assertEquals(3, allProducts.size)

        val monthly = StandardNeetProducts.findById(StandardNeetProducts.PRODUCT_MONTHLY_PRO)
        assertNotNull(monthly)
        assertEquals("INR", monthly?.currencyCode)
        assertEquals(BillingPlanType.SUBSCRIPTION, monthly?.planType)
        assertEquals(BillingProductTier.MONTHLY_PRO, monthly?.tier)
        assertEquals("P1M", monthly?.billingPeriod)
        assertEquals(499_000_000L, monthly?.priceMicros)

        val annual = StandardNeetProducts.findById(StandardNeetProducts.PRODUCT_ANNUAL_PRO)
        assertNotNull(annual)
        assertEquals("INR", annual?.currencyCode)
        assertEquals(BillingPlanType.SUBSCRIPTION, annual?.planType)
        assertEquals(BillingProductTier.ANNUAL_PRO, annual?.tier)
        assertEquals("P1Y", annual?.billingPeriod)
        assertEquals(3999_000_000L, annual?.priceMicros)

        val crashCourse = StandardNeetProducts.findById(StandardNeetProducts.PRODUCT_CRASH_COURSE)
        assertNotNull(crashCourse)
        assertEquals("INR", crashCourse?.currencyCode)
        assertEquals(BillingPlanType.ONE_TIME_PURCHASE, crashCourse?.planType)
        assertEquals(BillingProductTier.CRASH_COURSE, crashCourse?.tier)
        assertNull(crashCourse?.billingPeriod)
        assertEquals(1499_000_000L, crashCourse?.priceMicros)
    }

    // INVARIANT 3: Connection state machine transitions correctly.
    @Test
    fun test03_billingConnectionStateMachine_transitionsCorrectly() = runTest {
        assertEquals(BillingConnectionState.DISCONNECTED, billingManager.connectionState.value)

        val connected = billingManager.startConnection()
        assertTrue("startConnection must return true on success", connected)
        assertEquals(BillingConnectionState.CONNECTED, billingManager.connectionState.value)

        billingManager.disconnect()
        assertEquals(BillingConnectionState.DISCONNECTED, billingManager.connectionState.value)
    }

    // INVARIANT 4: Connection failure sets UNAVAILABLE state cleanly.
    @Test
    fun test04_connectionFailureSimulation_setsUnavailable() = runTest {
        billingManager.simulateConnectionFailure = true

        val connected = billingManager.startConnection()
        assertFalse("startConnection must return false when failure simulated", connected)
        assertEquals(BillingConnectionState.UNAVAILABLE, billingManager.connectionState.value)
    }

    // INVARIANT 5: Product catalog query returns complete or filtered items.
    @Test
    fun test05_queryProductDetails_returnsFilteredOrCompleteCatalog() = runTest {
        // Disconnected query returns empty
        val disconnectedResult = billingManager.queryProductDetails()
        assertTrue("Disconnected query must return empty list", disconnectedResult.isEmpty())

        billingManager.startConnection()

        // Complete query
        val allResult = billingManager.queryProductDetails()
        assertEquals(3, allResult.size)

        // Filtered query
        val filteredResult = billingManager.queryProductDetails(listOf(StandardNeetProducts.PRODUCT_MONTHLY_PRO))
        assertEquals(1, filteredResult.size)
        assertEquals(StandardNeetProducts.PRODUCT_MONTHLY_PRO, filteredResult.first().productId)
    }

    // INVARIANT 6: Successful purchase flow generates valid unacknowledged purchase record.
    @Test
    fun test06_launchPurchaseFlow_successfulPurchaseGeneratesValidRecord() = runTest {
        billingManager.startConnection()

        val result = billingManager.launchPurchaseFlow(StandardNeetProducts.PRODUCT_MONTHLY_PRO)
        assertTrue("Purchase result must be Success", result is BillingPurchaseResult.Success)

        val success = result as BillingPurchaseResult.Success
        val record = success.purchaseRecord

        assertEquals(StandardNeetProducts.PRODUCT_MONTHLY_PRO, record.productId)
        assertTrue("Purchase token must be non-empty", record.purchaseToken.isNotBlank())
        assertTrue("Order ID must be non-empty", record.orderId.startsWith("GPA."))
        assertEquals(PurchaseState.PURCHASED, record.purchaseState)
        assertFalse("New purchase must initially be unacknowledged", record.isAcknowledged)
    }

    // INVARIANT 7: Purchasing while disconnected is rejected with SERVICE_DISCONNECTED.
    @Test
    fun test07_launchPurchaseFlow_whenDisconnectedFailsWithServiceDisconnected() = runTest {
        val result = billingManager.launchPurchaseFlow(StandardNeetProducts.PRODUCT_MONTHLY_PRO)
        assertTrue("Disconnected purchase must fail", result is BillingPurchaseResult.Error)

        val error = result as BillingPurchaseResult.Error
        assertEquals(BillingErrorCode.SERVICE_DISCONNECTED, error.code)
    }

    // INVARIANT 8: User cancellation in purchase flow is handled cleanly without side effects.
    @Test
    fun test08_launchPurchaseFlow_simulatedUserCancel_returnsUserCanceled() = runTest {
        billingManager.startConnection()
        billingManager.simulateUserCancel = true

        val result = billingManager.launchPurchaseFlow(StandardNeetProducts.PRODUCT_MONTHLY_PRO)
        assertTrue("Result must be UserCanceled", result is BillingPurchaseResult.UserCanceled)

        val purchases = billingManager.queryPurchases()
        assertTrue("No purchases should be recorded when user cancels", purchases.isEmpty())
    }

    // INVARIANT 9: Already-owned item detection prevents duplicate purchase flows.
    @Test
    fun test09_launchPurchaseFlow_alreadyOwnedItem_returnsItemAlreadyOwned() = runTest {
        billingManager.startConnection()

        // First purchase succeeds
        val res1 = billingManager.launchPurchaseFlow(StandardNeetProducts.PRODUCT_MONTHLY_PRO)
        assertTrue(res1 is BillingPurchaseResult.Success)

        // Second purchase for same item triggers ItemAlreadyOwned
        val res2 = billingManager.launchPurchaseFlow(StandardNeetProducts.PRODUCT_MONTHLY_PRO)
        assertTrue("Duplicate purchase must return ItemAlreadyOwned", res2 is BillingPurchaseResult.ItemAlreadyOwned)
        assertEquals(StandardNeetProducts.PRODUCT_MONTHLY_PRO, (res2 as BillingPurchaseResult.ItemAlreadyOwned).productId)
    }

    // INVARIANT 10: Purchase acknowledgement requirement is tracked and updated.
    @Test
    fun test10_acknowledgePurchase_acknowledgesTokenSuccessfully() = runTest {
        billingManager.startConnection()
        val res = billingManager.launchPurchaseFlow(StandardNeetProducts.PRODUCT_MONTHLY_PRO) as BillingPurchaseResult.Success
        val token = res.purchaseRecord.purchaseToken

        val acknowledged = billingManager.acknowledgePurchase(token)
        assertTrue("Acknowledge must return true", acknowledged)

        val purchases = billingManager.queryPurchases()
        val updatedRecord = purchases.find { it.purchaseToken == token }
        assertNotNull(updatedRecord)
        assertTrue("isAcknowledged must now be true", updatedRecord?.isAcknowledged == true)
    }

    // INVARIANT 11: Client Non-Authority Rule: Local purchase alone does NOT elevate client entitlement.
    @Test
    fun test11_clientNonAuthorityRule_directPurchaseDoesNotAuthorizeEntitlementWithoutBackend() = runTest {
        authService.signInDevelopment(userId = "usr_student_001", displayName = "Student")
        assertEquals(AccessType.FREE, entitlementService.currentEntitlement.value.accessType)

        billingManager.startConnection()
        val result = billingManager.launchPurchaseFlow(StandardNeetProducts.PRODUCT_MONTHLY_PRO)
        assertTrue(result is BillingPurchaseResult.Success)

        // Crucial invariant: client entitlement is STILL FREE because backend verification hasn't occurred!
        assertEquals(
            "Client must NOT authorize PAID access on raw purchase token receipt",
            AccessType.FREE,
            entitlementService.currentEntitlement.value.accessType
        )
    }

    // INVARIANT 12: Backend purchase verifier validates legitimate token and issues HMAC-SHA256 signed grant.
    @Test
    fun test12_backendPurchaseVerifier_validatesValidReceiptAndGeneratesSignedGrant() = runTest {
        val request = PurchaseVerificationRequest(
            userId = "usr_subscriber_001",
            productId = StandardNeetProducts.PRODUCT_ANNUAL_PRO,
            purchaseToken = "tok_play_valid_receipt_12345",
            orderId = "GPA.1234-5678-9012"
        )

        val response = backendPurchaseVerifier.verifyPurchase(request)
        assertTrue("Valid purchase must be verified by backend", response.isVerified)
        assertNotNull(response.entitlement)
        assertNotNull(response.grantSignature)

        val entitlement = response.entitlement!!
        assertEquals("usr_subscriber_001", entitlement.userId)
        assertEquals(AccessType.PAID, entitlement.accessType)
        assertEquals(StandardNeetProducts.PRODUCT_ANNUAL_PRO, entitlement.planId)
        assertEquals(EntitlementStatus.ACTIVE, entitlement.status)

        // Verify cryptographic signature matches server secret key
        val isSigValid = TestHmacGrantSignature.verifyGrant(
            entitlement,
            response.grantSignature!!,
            testServerSecretKey
        )
        assertTrue("Backend grant signature must be cryptographically valid", isSigValid)
    }

    // INVARIANT 13: Backend purchase verifier rejects fraudulent / spoofed purchase tokens.
    @Test
    fun test13_backendPurchaseVerifier_rejectsFraudulentPurchaseToken() = runTest {
        val fraudRequest = PurchaseVerificationRequest(
            userId = "usr_attacker_001",
            productId = StandardNeetProducts.PRODUCT_MONTHLY_PRO,
            purchaseToken = "tok_invalid_spoofed_receipt",
            orderId = "ord_fraud_9999"
        )

        val response = backendPurchaseVerifier.verifyPurchase(fraudRequest)
        assertFalse("Fraudulent purchase token must be rejected", response.isVerified)
        assertNull(response.entitlement)
        assertNull(response.grantSignature)
        assertEquals("PURCHASE_VERIFICATION_REJECTED", response.errorCode)
    }

    // INVARIANT 14: Full end-to-end purchaseAndVerify flow successfully upgrades user to PAID.
    @Test
    fun test14_purchaseAndVerify_endToEndSuccessFlow() = runTest {
        val userId = "usr_happy_learner"
        authService.signInDevelopment(userId = userId, displayName = "Happy Learner")

        // Pre-condition: Free tier, premium content denied
        assertEquals(AccessType.FREE, entitlementService.currentEntitlement.value.accessType)
        val initialDecision = entitlementService.evaluateAccess(FeatureKey.PREMIUM_CONTENT)
        assertTrue("Initially premium content must be denied", initialDecision is AccessDecision.Denied)

        // Execute full flow
        val outcome = billingManager.purchaseAndVerify(
            userId = userId,
            productId = StandardNeetProducts.PRODUCT_MONTHLY_PRO,
            verifier = asymmetricPurchaseVerifier,
            entitlementService = entitlementService,
            publicKey = serverKeyPair.public
        )

        assertTrue("Outcome must be Success", outcome is PurchaseFlowOutcome.Success)
        val success = outcome as PurchaseFlowOutcome.Success
        assertEquals(AccessType.PAID, success.entitlement.accessType)
        assertTrue("Purchase record must be marked acknowledged", success.purchaseRecord.isAcknowledged)

        // Post-condition: Entitlement upgraded to PAID, premium content granted
        val currentEntitlement = entitlementService.currentEntitlement.value
        assertEquals(AccessType.PAID, currentEntitlement.accessType)
        val postDecision = entitlementService.evaluateAccess(FeatureKey.PREMIUM_CONTENT)
        assertTrue("Premium content must now be Granted", postDecision is AccessDecision.Granted)
    }

    // INVARIANT 15: User cancellation in purchaseAndVerify leaves existing FREE entitlement intact.
    @Test
    fun test15_purchaseAndVerify_userCancellation_preservesExistingFreeEntitlement() = runTest {
        val userId = "usr_cancel_learner"
        authService.signInDevelopment(userId = userId, displayName = "Cancel Learner")
        billingManager.simulateUserCancel = true

        val outcome = billingManager.purchaseAndVerify(
            userId = userId,
            productId = StandardNeetProducts.PRODUCT_MONTHLY_PRO,
            verifier = asymmetricPurchaseVerifier,
            entitlementService = entitlementService,
            publicKey = serverKeyPair.public
        )

        assertTrue("Outcome must be UserCanceled", outcome is PurchaseFlowOutcome.UserCanceled)
        assertEquals(AccessType.FREE, entitlementService.currentEntitlement.value.accessType)
    }

    // INVARIANT 16: Verification rejection in purchaseAndVerify leaves user on FREE tier.
    @Test
    fun test16_purchaseAndVerify_verificationRejection_doesNotGrantPaidAccess() = runTest {
        val userId = "usr_fraud_learner"
        authService.signInDevelopment(userId = userId, displayName = "Fraud Learner")
        billingManager.simulateFraudulentToken = true

        val outcome = billingManager.purchaseAndVerify(
            userId = userId,
            productId = StandardNeetProducts.PRODUCT_MONTHLY_PRO,
            verifier = asymmetricPurchaseVerifier,
            entitlementService = entitlementService,
            publicKey = serverKeyPair.public
        )

        assertTrue("Outcome must be Failure", outcome is PurchaseFlowOutcome.Failure)
        assertEquals(AccessType.FREE, entitlementService.currentEntitlement.value.accessType)
    }

    // INVARIANT 17: Tampered grant signature is rejected by client verifier.
    @Test
    fun test17_purchaseAndVerify_tamperedSignature_failsClientVerification() = runTest {
        val userId = "usr_tamper_learner"
        authService.signInDevelopment(userId = userId, displayName = "Tamper Learner")

        // Verifier that produces an invalid signature
        val wrongPair = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()
        val badKeyVerifier = AsymmetricBackendPurchaseVerifier(wrongPair.private, wrongPair.public)

        val outcome = billingManager.purchaseAndVerify(
            userId = userId,
            productId = StandardNeetProducts.PRODUCT_MONTHLY_PRO,
            verifier = badKeyVerifier,
            entitlementService = entitlementService,
            publicKey = serverKeyPair.public
        )

        assertTrue("Outcome must be Failure due to bad signature", outcome is PurchaseFlowOutcome.Failure)
        val failure = outcome as PurchaseFlowOutcome.Failure
        assertEquals("INVALID_GRANT_SIGNATURE", failure.errorCode)
        assertEquals(AccessType.FREE, entitlementService.currentEntitlement.value.accessType)
    }

    // INVARIANT 18: Production Google Play billing adapter safely handles missing Play Services (YELLOW).
    @Test
    fun test18_productionBillingAdapter_declaresYellowStatusAndHandlesMissingPlayServices() = runTest {
        val remoteVerifier = RemoteBackendPurchaseVerifier("https://unconfigured.domain")
        val prodAdapter = ProductionGooglePlayBillingAdapter(context, remoteVerifier)

        // Declares expected YELLOW status
        assertEquals(
            BillingDeploymentStatus.YELLOW_LOCALLY_PREPARED,
            prodAdapter.deploymentStatus
        )

        // Safe failure without crash in environment lacking Play Services
        val connected = prodAdapter.startConnection()
        assertFalse(connected)
        assertEquals(BillingConnectionState.UNAVAILABLE, prodAdapter.connectionState.value)

        val purchaseResult = prodAdapter.launchPurchaseFlow(StandardNeetProducts.PRODUCT_MONTHLY_PRO)
        assertTrue(purchaseResult is BillingPurchaseResult.Error)
        assertEquals(BillingErrorCode.BILLING_UNAVAILABLE, (purchaseResult as BillingPurchaseResult.Error).code)
    }

    // INVARIANT 19: 100% preservation of Room database learning records across purchase/upgrade events.
    @Test
    fun test19_learningDataInRoom_preserved100PercentAcrossPurchaseAndUpgrade() = runTest {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        testDatabase = db
        val repository = TeachingEngineRepository(db)
        repository.initializeSeedDataIfNeeded()

        val testDefId = "asmt_test_billing_preservation"
        db.assessmentDao().insertAssessment(
            AssessmentDefinitionEntity(
                id = testDefId,
                title = "Thermodynamics Billing Retention Exam",
                subjectId = "PHYSICS"
            )
        )

        val testSessionId = "session_billing_test_001"
        db.assessmentDao().insertSession(
            AssessmentSessionEntity(
                id = testSessionId,
                assessmentId = testDefId,
                studentId = "default_learner",
                score = 42,
                maximumMarks = 45
            )
        )

        val userId = "usr_retention_learner"
        authService.signInDevelopment(userId = userId, displayName = "Retention Learner")

        // Execute billing upgrade
        val outcome = billingManager.purchaseAndVerify(
            userId = userId,
            productId = StandardNeetProducts.PRODUCT_ANNUAL_PRO,
            verifier = asymmetricPurchaseVerifier,
            entitlementService = entitlementService,
            publicKey = serverKeyPair.public
        )
        assertTrue(outcome is PurchaseFlowOutcome.Success)

        // Verify Room data is untouched
        val retrievedSession = db.assessmentDao().getSessionById(testSessionId)
        assertNotNull("Learning session record must be 100% preserved after purchase", retrievedSession)
        assertEquals(42, retrievedSession?.score)
        assertEquals(45, retrievedSession?.maximumMarks)
    }

    // INVARIANT 20: Regression compatibility with Phase 7A auth, 7B entitlement, and 7C security contracts.
    @Test
    fun test20_regression_phase7APhase7BPhase7CInvariantsRemainIntact() = runTest {
        // Phase 7A auth check
        val authResult = authService.signInDevelopment(displayName = "Dr. Shweta", email = "student001@example.com")
        assertTrue("Auth must succeed", authResult is com.example.data.auth.AuthResult.Success)

        // Phase 7B entitlement check
        val coreDecision = entitlementService.evaluateAccess(FeatureKey.CORE_LEARNING)
        assertTrue("Core learning must be accessible", coreDecision.isGranted)

        // Phase 7C backend security check
        val localSecurityProvider = LocalContractVerificationProvider(
            serverSecretKey = testServerSecretKey,
            serverAudience = FIXTURE_FIREBASE_PROJECT_ID,
            serverIssuer = FIXTURE_FIREBASE_ISSUER
        )
        val tokenRes = localSecurityProvider.verifyToken(fixtureTokenRequest("tok_valid_doc_STUDENT"))
        assertTrue("Phase 7C token verification must succeed", tokenRes is TokenVerificationResult.Verified)

        // Phase 7D billing readiness check
        assertEquals(BillingDeploymentStatus.YELLOW_LOCALLY_PREPARED, billingManager.deploymentStatus)
    }
}

