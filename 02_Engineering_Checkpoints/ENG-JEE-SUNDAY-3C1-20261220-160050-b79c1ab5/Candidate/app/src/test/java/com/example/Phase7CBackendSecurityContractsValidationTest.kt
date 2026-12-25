package com.example

import okhttp3.ResponseBody.Companion.toResponseBody
import com.example.data.remote.security.AsymmetricGrantSigner
import com.example.data.remote.security.FirebaseEntitlementIdentity
import com.example.data.remote.security.EntitlementSyncResponse
import com.example.data.remote.security.BackendSecurityContractProvider
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.auth.AccountStatus
import com.example.data.auth.AuthenticationService
import com.example.data.auth.DevelopmentSafeAuthProvider
import com.example.data.auth.EncryptedAuthSessionStorage
import com.example.data.entitlement.AccessDecision
import com.example.data.entitlement.AccessDenialReason
import com.example.data.entitlement.AccessType
import com.example.data.entitlement.EntitlementService
import com.example.data.entitlement.EntitlementSource
import com.example.data.entitlement.EntitlementStatus
import com.example.data.entitlement.FeatureKey
import com.example.data.entitlement.InMemoryEntitlementStorage
import com.example.data.entitlement.UserEntitlement
import com.example.data.local.AppDatabase
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentSessionEntity
import com.example.data.model.LearnerProfileEntity
import com.example.data.repository.TeachingEngineRepository
import com.example.data.remote.gateway.AiTeacherGatewayConfig
import com.example.data.remote.gateway.AiTeacherPackageRequest
import com.example.data.remote.gateway.DevelopmentSafeGateway
import com.example.data.remote.gateway.ProductionAiTeacherGateway
import com.example.data.remote.security.BackendSecurityHeaders
import com.example.data.remote.security.EntitlementGrantSignature
import com.example.data.remote.security.EntitlementSyncRequest
import com.example.data.remote.security.EntitlementSyncStatus
import com.example.data.remote.security.LocalContractVerificationProvider
import com.example.data.remote.security.AsymmetricContractVerificationProvider
import com.example.data.remote.security.PayloadIntegrityManager
import com.example.data.remote.security.TestHmacGrantSignature
import com.example.data.remote.security.RemoteBackendSecurityProvider
import com.example.data.remote.security.ReplayProtectionContract
import com.example.data.remote.security.SecurityCapability
import com.example.data.remote.security.TokenSecurityError
import com.example.data.remote.security.TokenVerificationRequest
import com.example.data.remote.security.fixtureTokenRequest
import com.example.data.remote.security.FIXTURE_FIREBASE_PROJECT_ID
import com.example.data.remote.security.FIXTURE_FIREBASE_ISSUER
import com.example.data.remote.security.TokenVerificationResult
import com.example.data.remote.security.VerificationBoundary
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
 * PHASE 7C: Backend Security Contracts & Verification Boundary Validation Test Suite.
 *
 * Validates all core invariants of Phase 7C:
 * 1. Verification boundary classification (LOCALLY_VERIFIABLE vs REQUIRES_EXTERNAL_VERIFICATION).
 * 2. Token verification request & response schema completeness.
 * 3. Valid token verification produces verified claims.
 * 4. Expired token rejection.
 * 5. Invalid signature rejection.
 * 6. Issuer mismatch rejection.
 * 7. Audience mismatch rejection.
 * 8. Malformed or blank token rejection.
 * 9. Excessive clock skew in past (expired) rejection.
 * 10. Excessive clock skew in future (future token) rejection.
 * 11. Bounded valid clock skew acceptance (within Â±5 min).
 * 12. Replay attack rejection via nonce de-duplication.
 * 13. HMAC-SHA256 payload integrity calculation and verification.
 * 14. Tampered payload rejection by HMAC verifier.
 * 15. Standard backend security headers construction.
 * 16. Authoritative entitlement grant cryptographic signing and validation.
 * 17. Tampered entitlement grant rejection by client.
 * 18. Authoritative entitlement synchronization updates local entitlement.
 * 19. Immediate enforcement of server revocation.
 * 20. Honest offline degradation during backend sync failure (isCached = true, isOnlineVerified = false).
 * 21. 100% preservation of Room learning database across token and entitlement sync events.
 * 22. Remote backend security provider correctly identifies REQUIRES_EXTERNAL_VERIFICATION boundary.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class Phase7CBackendSecurityContractsValidationTest {

    private lateinit var context: Context
    private lateinit var authService: AuthenticationService
    private lateinit var entitlementStorage: InMemoryEntitlementStorage
    private lateinit var entitlementService: EntitlementService
    private lateinit var localSecurityProvider: LocalContractVerificationProvider
    private lateinit var asymmetricSecurityProvider: AsymmetricContractVerificationProvider
    private lateinit var serverKeyPair: KeyPair
    private val testSecretKey = "test_backend_hmac_secret_key_12345".toByteArray(StandardCharsets.UTF_8)

    @Before
    fun setUp() = runTest {
        context = ApplicationProvider.getApplicationContext()
        val authStorage = EncryptedAuthSessionStorage(context, "test_p7c_auth_session.bin")
        val devProvider = DevelopmentSafeAuthProvider()
        authService = AuthenticationService.createForTesting(authStorage, devProvider)
        entitlementStorage = InMemoryEntitlementStorage()


        localSecurityProvider = LocalContractVerificationProvider(
            serverSecretKey = testSecretKey,
            serverAudience = FIXTURE_FIREBASE_PROJECT_ID,
            serverIssuer = FIXTURE_FIREBASE_ISSUER
        )
        serverKeyPair = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()
        entitlementService = EntitlementService(authService, entitlementStorage, trustedGrantKeys = listOf(serverKeyPair.public))
        entitlementService.initialize()
        asymmetricSecurityProvider = AsymmetricContractVerificationProvider(
            serverPrivateKey = serverKeyPair.private,
            serverPublicKey = serverKeyPair.public
        )
        ReplayProtectionContract.resetForTesting()
    }

    // INVARIANT 1: Verification boundary classification correctly separates local vs cloud requirements
    @Test
    fun test01_verificationBoundaryCatalog_correctlyClassifiesAllCapabilities() {
        val locallyVerifiable = SecurityCapability.values().filter { it.boundary == VerificationBoundary.LOCALLY_VERIFIABLE }
        val externalVerifiable = SecurityCapability.values().filter { it.boundary == VerificationBoundary.REQUIRES_EXTERNAL_VERIFICATION }

        assertTrue("Must have locally verifiable capabilities", locallyVerifiable.isNotEmpty())
        assertTrue("Must have externally verifiable capabilities", externalVerifiable.isNotEmpty())

        assertTrue("Token schema validation must be locally verifiable",
            locallyVerifiable.contains(SecurityCapability.TOKEN_SCHEMA_VALIDATION))
        assertTrue("Replay protection must be locally verifiable",
            locallyVerifiable.contains(SecurityCapability.REPLAY_ATTACK_PREVENTION))
        assertTrue("Asymmetric grant verification must be locally verifiable",
            locallyVerifiable.contains(SecurityCapability.ENTITLEMENT_GRANT_VERIFICATION))
        assertTrue("Entitlement sync schema must be locally verifiable",
            locallyVerifiable.contains(SecurityCapability.ENTITLEMENT_SYNC_SCHEMA))
        assertTrue("Learning data preservation must be locally verifiable",
            locallyVerifiable.contains(SecurityCapability.OFFLINE_DATA_PRESERVATION))

        assertTrue("Firebase project provisioning requires external verification",
            externalVerifiable.contains(SecurityCapability.FIREBASE_PROJECT_PROVISIONING))
        assertTrue("Cloud Run backend deployment requires external verification",
            externalVerifiable.contains(SecurityCapability.BACKEND_CLOUD_RUN_DEPLOYMENT))
        assertTrue("Live OAuth token exchange requires external verification",
            externalVerifiable.contains(SecurityCapability.LIVE_OAUTH_TOKEN_EXCHANGE))
    }

    // INVARIANT 2: Valid token verification succeeds and extracts claims
    @Test
    fun test02_validTokenVerification_returnsVerifiedClaims() = runTest {
        val request = fixtureTokenRequest(
            idToken = "tok_valid_student123_STUDENT",
            clientTimestamp = System.currentTimeMillis()
        )

        val result = localSecurityProvider.verifyToken(request)
        assertTrue("Valid token must be verified", result is TokenVerificationResult.Verified)

        val verified = result as TokenVerificationResult.Verified
        assertEquals("usr_student123", verified.claims.uid)
        assertTrue("Must have STUDENT role", verified.claims.hasRole("STUDENT"))
        assertFalse("Token must not be expired", verified.claims.isExpired)
        assertTrue("Is locally simulated provider", verified.isLocallySimulated)
    }

    // INVARIANT 3: Expired token is rejected with EXPIRED_TOKEN error
    @Test
    fun test03_expiredToken_isRejectedWithExpiredTokenError() = runTest {
        val request = fixtureTokenRequest(
            idToken = "tok_expired_user1",
            clientTimestamp = System.currentTimeMillis()
        )

        val result = localSecurityProvider.verifyToken(request)
        assertTrue("Expired token must be rejected", result is TokenVerificationResult.Rejected)

        val rejected = result as TokenVerificationResult.Rejected
        assertEquals(TokenSecurityError.EXPIRED_TOKEN, rejected.error)
    }

    // INVARIANT 4: Invalid signature is rejected with INVALID_SIGNATURE error
    @Test
    fun test04_invalidSignature_isRejectedWithInvalidSignatureError() = runTest {
        val request = fixtureTokenRequest(
            idToken = "tok_invalid_sig_user1",
            clientTimestamp = System.currentTimeMillis()
        )

        val result = localSecurityProvider.verifyToken(request)
        assertTrue("Invalid signature must be rejected", result is TokenVerificationResult.Rejected)

        val rejected = result as TokenVerificationResult.Rejected
        assertEquals(TokenSecurityError.INVALID_SIGNATURE, rejected.error)
    }

    // INVARIANT 5: Issuer mismatch is rejected with ISSUER_MISMATCH error
    @Test
    fun test05_issuerMismatch_isRejectedWithIssuerMismatchError() = runTest {
        val request = fixtureTokenRequest(
            idToken = "tok_issuer_mismatch_user1",
            clientTimestamp = System.currentTimeMillis(),
            expectedIssuer = "https://securetoken.google.com/untrusted-issuer"
        )

        val result = localSecurityProvider.verifyToken(request)
        assertTrue("Issuer mismatch must be rejected", result is TokenVerificationResult.Rejected)

        val rejected = result as TokenVerificationResult.Rejected
        assertEquals(TokenSecurityError.ISSUER_MISMATCH, rejected.error)
    }

    // INVARIANT 6: Audience mismatch is rejected with AUDIENCE_MISMATCH error
    @Test
    fun test06_audienceMismatch_isRejectedWithAudienceMismatchError() = runTest {
        val request = fixtureTokenRequest(
            idToken = "tok_audience_mismatch_user1",
            clientTimestamp = System.currentTimeMillis(),
            expectedAudience = "different-app-id"
        )

        val result = localSecurityProvider.verifyToken(request)
        assertTrue("Audience mismatch must be rejected", result is TokenVerificationResult.Rejected)

        val rejected = result as TokenVerificationResult.Rejected
        assertEquals(TokenSecurityError.AUDIENCE_MISMATCH, rejected.error)
    }

    // INVARIANT 7: Blank or malformed token is rejected with MALFORMED_TOKEN error
    @Test
    fun test07_blankOrMalformedToken_isRejectedWithMalformedTokenError() = runTest {
        val blankRequest = fixtureTokenRequest(
            idToken = "   ",
            clientTimestamp = System.currentTimeMillis()
        )
        val blankResult = localSecurityProvider.verifyToken(blankRequest)
        assertTrue("Blank token must be rejected", blankResult is TokenVerificationResult.Rejected)
        assertEquals(TokenSecurityError.MALFORMED_TOKEN, (blankResult as TokenVerificationResult.Rejected).error)

        val garbageRequest = fixtureTokenRequest(
            idToken = "some_random_garbage_string_with_no_structure",
            clientTimestamp = System.currentTimeMillis()
        )
        val garbageResult = localSecurityProvider.verifyToken(garbageRequest)
        assertTrue("Garbage token must be rejected", garbageResult is TokenVerificationResult.Rejected)
        assertEquals(TokenSecurityError.MALFORMED_TOKEN, (garbageResult as TokenVerificationResult.Rejected).error)
    }

    // INVARIANT 8: Excessive past clock skew (> 5 minutes) is rejected
    @Test
    fun test08_excessiveClockSkewInPast_isRejected() = runTest {
        val tenMinutesAgo = System.currentTimeMillis() - (10 * 60 * 1000L)
        val request = fixtureTokenRequest(
            idToken = "tok_valid_student1_STUDENT",
            clientTimestamp = tenMinutesAgo
        )

        val result = localSecurityProvider.verifyToken(request)
        assertTrue("Excessive past clock skew must be rejected", result is TokenVerificationResult.Rejected)
        assertEquals(TokenSecurityError.EXPIRED_TOKEN, (result as TokenVerificationResult.Rejected).error)
    }

    // INVARIANT 9: Excessive future clock skew (> 5 minutes) is rejected
    @Test
    fun test09_excessiveClockSkewInFuture_isRejected() = runTest {
        val tenMinutesInFuture = System.currentTimeMillis() + (10 * 60 * 1000L)
        val request = fixtureTokenRequest(
            idToken = "tok_valid_student1_STUDENT",
            clientTimestamp = tenMinutesInFuture
        )

        val result = localSecurityProvider.verifyToken(request)
        assertTrue("Excessive future clock skew must be rejected", result is TokenVerificationResult.Rejected)
        assertEquals(TokenSecurityError.FUTURE_TOKEN, (result as TokenVerificationResult.Rejected).error)
    }

    // INVARIANT 10: Clock skew within allowable window (<= 5 minutes) is accepted
    @Test
    fun test10_validClockSkewWindow_isAccepted() = runTest {
        val twoMinutesAgo = System.currentTimeMillis() - (2 * 60 * 1000L)
        val request = fixtureTokenRequest(
            idToken = "tok_valid_student1_STUDENT",
            clientTimestamp = twoMinutesAgo
        )

        val result = localSecurityProvider.verifyToken(request)
        assertTrue("Clock skew within 5 min window must be accepted", result is TokenVerificationResult.Verified)
    }

    // INVARIANT 11: Replay attack is detected and rejected when nonce is reused
    @Test
    fun test11_replayAttack_rejectedWhenNonceReused() = runTest {
        val fixedNonce = "replay_nonce_abc_123"
        val now = System.currentTimeMillis()

        val req1 = fixtureTokenRequest(
            idToken = "tok_valid_user1_STUDENT",
            clientTimestamp = now,
            nonce = fixedNonce
        )
        val res1 = localSecurityProvider.verifyToken(req1)
        assertTrue("First request with nonce must succeed", res1 is TokenVerificationResult.Verified)

        val req2 = fixtureTokenRequest(
            idToken = "tok_valid_user1_STUDENT",
            clientTimestamp = now,
            nonce = fixedNonce
        )
        val res2 = localSecurityProvider.verifyToken(req2)
        assertTrue("Reused nonce must be rejected", res2 is TokenVerificationResult.Rejected)
        assertEquals(TokenSecurityError.REPLAY_DETECTED, (res2 as TokenVerificationResult.Rejected).error)
    }

    // INVARIANT 12: Payload HMAC-SHA256 integrity computes accurately
    @Test
    fun test12_payloadIntegrity_hmacSha256MatchesExpected() {
        val payload = """{"conceptName":"Physics NEET","chapterName":"Optics"}"""
        val hmac = PayloadIntegrityManager.computeHmacSha256(payload, testSecretKey)

        assertNotNull(hmac)
        assertTrue("HMAC hex length must be 64 characters (256 bits)", hmac.length == 64)

        val isValid = PayloadIntegrityManager.verifyHmacSha256(payload, hmac, testSecretKey)
        assertTrue("HMAC signature must verify successfully", isValid)
    }

    // INVARIANT 13: Tampered payload is rejected by HMAC-SHA256 verifier
    @Test
    fun test13_tamperedPayload_failsHmacVerification() {
        val originalPayload = """{"conceptName":"Physics NEET","chapterName":"Optics"}"""
        val hmac = PayloadIntegrityManager.computeHmacSha256(originalPayload, testSecretKey)

        val tamperedPayload = """{"conceptName":"Physics NEET","chapterName":"Optics!"}"""
        val isValid = PayloadIntegrityManager.verifyHmacSha256(tamperedPayload, hmac, testSecretKey)
        assertFalse("Tampered payload must fail HMAC verification", isValid)
    }

    // INVARIANT 14: Standard backend security headers are constructed completely
    @Test
    fun test14_backendSecurityHeaders_buildsCompleteHeaderMap() {
        val headers = BackendSecurityHeaders.buildHeaders(
            token = "sample_test_token_xyz",
            userId = "usr_canonical_99",
            requestId = "req_12345",
            clientVersion = "1.0.0",
            payload = "payload_content",
            hmacKey = testSecretKey
        )

        assertEquals("Bearer sample_test_token_xyz", headers[BackendSecurityHeaders.AUTHORIZATION])
        assertEquals("req_12345", headers[BackendSecurityHeaders.HEADER_REQUEST_ID])
        assertEquals("usr_canonical_99", headers[BackendSecurityHeaders.HEADER_USER_ID])
        assertEquals("1.0.0", headers[BackendSecurityHeaders.HEADER_CLIENT_VERSION])
        assertNotNull(headers[BackendSecurityHeaders.HEADER_TIMESTAMP])
        assertNotNull(headers[BackendSecurityHeaders.HEADER_NONCE])
        assertNotNull(headers[BackendSecurityHeaders.HEADER_PAYLOAD_SIGNATURE])
    }

    // INVARIANT 15: Authoritative entitlement grant cryptographic signing and validation
    @Test
    fun test15_entitlementGrantSignature_signsAndVerifiesAuthoritativeGrant() {
        val now = System.currentTimeMillis()
        val paidGrant = UserEntitlement(
            entitlementId = "ent_paid_server_1",
            userId = "usr_subscriber_01",
            accessType = AccessType.PAID,
            planId = "neet_prep_monthly",
            status = EntitlementStatus.ACTIVE,
            startsAt = now,
            expiresAt = now + (30L * 24 * 60 * 60 * 1000L),
            source = EntitlementSource.ADMIN_GRANT,
            createdAt = now,
            updatedAt = now
        )

        val signature = TestHmacGrantSignature.signGrant(paidGrant, testSecretKey)
        assertNotNull("Signature must be generated", signature)
        assertTrue("Signature length must be 64 hex characters", signature.length == 64)

        val isValid = TestHmacGrantSignature.verifyGrant(paidGrant, signature, testSecretKey)
        assertTrue("Valid grant signature must verify", isValid)
    }

    // INVARIANT 16: Tampered entitlement grant is rejected by grant signature verifier
    @Test
    fun test16_tamperedEntitlementGrant_isRejectedByGrantVerifier() {
        val now = System.currentTimeMillis()
        val freeGrant = UserEntitlement(
            entitlementId = "ent_free_01",
            userId = "usr_free_user",
            accessType = AccessType.FREE,
            planId = "free_tier",
            status = EntitlementStatus.ACTIVE,
            startsAt = now,
            expiresAt = null,
            source = EntitlementSource.FREE_TIER,
            createdAt = now,
            updatedAt = now
        )

        val signature = TestHmacGrantSignature.signGrant(freeGrant, testSecretKey)

        // Untrusted client attempts to modify accessType to PAID without server signing key
        val tamperedGrant = freeGrant.copy(accessType = AccessType.PAID)
        val isValid = TestHmacGrantSignature.verifyGrant(tamperedGrant, signature, testSecretKey)
        assertFalse("Tampered grant (client changed FREE to PAID) must be rejected", isValid)
    }

    // INVARIANT 17: Authoritative entitlement sync returns UP_TO_DATE when matching
    @Test
    fun test17_entitlementSync_upToDateWhenClientMatchesServer() = runTest {
        val userId = "usr_sync_test_01"
        val serverGrant = UserEntitlement.defaultFree(userId)
        localSecurityProvider.setServerEntitlement(serverGrant)

        val request = EntitlementSyncRequest(
            userId = userId,
            cachedEntitlementId = serverGrant.entitlementId,
            cachedUpdatedAt = serverGrant.updatedAt
        )

        val response = localSecurityProvider.syncEntitlement(request)
        assertEquals(EntitlementSyncStatus.UP_TO_DATE, response.status)
        assertNotNull(response.grantSignature)
    }

    // INVARIANT 18: Authoritative entitlement sync updates local entitlement when server has newer grant
    @Test
    fun test18_entitlementSync_updatesLocalCacheWhenServerHasNewerGrant() = runTest {
        val userId = "usr_sync_update_01"
        val now = System.currentTimeMillis()

        // Local state is free
        val localFree = UserEntitlement.defaultFree(userId)
        entitlementStorage.saveEntitlement(localFree)

        // Sign in user so authService has current identity
        authService.signInDevelopment(userId = userId, displayName = "Learner")

        // Server has an active PAID grant
        val serverPaidGrant = UserEntitlement(
            entitlementId = "ent_server_paid_123",
            userId = userId,
            accessType = AccessType.PAID,
            planId = "pro_annual",
            status = EntitlementStatus.ACTIVE,
            startsAt = now,
            expiresAt = now + (365L * 24 * 60 * 60 * 1000L),
            source = EntitlementSource.ADMIN_GRANT,
            createdAt = now,
            updatedAt = now
        )
        asymmetricSecurityProvider.setServerEntitlement(serverPaidGrant)

        val syncResult = entitlementService.syncWithBackendAsymmetric(asymmetricSecurityProvider, serverKeyPair.public)
        assertTrue("Sync must succeed", syncResult is com.example.data.entitlement.EntitlementResult.Success)

        val currentEntitlement = entitlementService.currentEntitlement.value
        assertEquals(AccessType.PAID, currentEntitlement.accessType)
        assertEquals("ent_server_paid_123", currentEntitlement.entitlementId)
        assertTrue("Must be marked online verified", entitlementService.isOnlineVerified.value)

        // Access evaluation for premium content should now be Granted
        val decision = entitlementService.evaluateAccess(FeatureKey.PREMIUM_CONTENT)
        assertTrue("Access to premium content must now be Granted", decision is AccessDecision.Granted)
    }

    // INVARIANT 19: Authoritative entitlement sync immediately applies server revocation
    @Test
    fun test19_entitlementSync_immediatelyAppliesServerRevocation() = runTest {
        val userId = "usr_revocation_test"
        val now = System.currentTimeMillis()

        // User currently has active paid access locally
        val activePaid = UserEntitlement(
            entitlementId = "ent_revoked_test",
            userId = userId,
            accessType = AccessType.PAID,
            planId = "pro_monthly",
            status = EntitlementStatus.ACTIVE,
            startsAt = now - 10000L,
            expiresAt = now + 100000L,
            source = EntitlementSource.ADMIN_GRANT,
            createdAt = now - 10000L,
            updatedAt = now - 10000L
        )
        authService.signInDevelopment(userId = userId, displayName = "Revoked User")
        asymmetricSecurityProvider.setServerEntitlement(activePaid)
        assertTrue(entitlementService.syncWithBackendAsymmetric(asymmetricSecurityProvider, serverKeyPair.public)
            is com.example.data.entitlement.EntitlementResult.Success)
        assertTrue(entitlementService.evaluateAccess(FeatureKey.PREMIUM_CONTENT) is AccessDecision.Granted)

        // Server marks status as REVOKED
        val serverRevoked = activePaid.copy(
            status = EntitlementStatus.REVOKED,
            updatedAt = now
        )
        asymmetricSecurityProvider.setServerEntitlement(serverRevoked)

        val syncResult = entitlementService.syncWithBackendAsymmetric(asymmetricSecurityProvider, serverKeyPair.public)
        assertTrue("Sync must complete", syncResult is com.example.data.entitlement.EntitlementResult.Success)

        val currentEntitlement = entitlementService.currentEntitlement.value
        assertEquals(EntitlementStatus.REVOKED, currentEntitlement.status)

        // Access check must be Denied(REVOKED)
        val decision = entitlementService.evaluateAccess(FeatureKey.PREMIUM_CONTENT)
        assertTrue("Must be Denied when revoked", decision is AccessDecision.Denied)
        assertEquals(AccessDenialReason.REVOKED, (decision as AccessDecision.Denied).reason)
    }

    // INVARIANT 20: Offline degradation during backend sync failure preserves cached state honestly
    @Test
    fun test20_entitlementSyncFailure_preservesLocalCachedStateHonestly() = runTest {
        val userId = "usr_offline_fail"
        val cached = UserEntitlement.defaultFree(userId)
        entitlementStorage.saveEntitlement(cached)
        authService.signInDevelopment(userId = userId, displayName = "Offline User")

        // Create failing provider
        val failingProvider = object : com.example.data.remote.security.BackendSecurityContractProvider {
            override val boundary = VerificationBoundary.REQUIRES_EXTERNAL_VERIFICATION
            override val isConfigured = false
            override suspend fun verifyToken(request: TokenVerificationRequest) =
                TokenVerificationResult.Rejected(TokenSecurityError.NETWORK_ERROR, "Unreachable", System.currentTimeMillis())
            override suspend fun syncEntitlement(request: EntitlementSyncRequest) =
                throw java.io.IOException("Network unreachable")
        }

        val result = entitlementService.syncWithBackendAsymmetric(failingProvider, serverKeyPair.public)
        assertTrue("Result must be Failure", result is com.example.data.entitlement.EntitlementResult.Failure)

        // Cached entitlement must remain identical
        assertEquals(cached.entitlementId, entitlementService.currentEntitlement.value.entitlementId)
        // isOnlineVerified must honestly be false
        assertFalse("Must not claim to be verified online when backend sync failed", entitlementService.isOnlineVerified.value)
    }

    // INVARIANT 21: Room database learning data remains 100% intact across token and entitlement sync events
    @Test
    fun test21_learningDataInRoom_preserved100PercentAcrossTokenAndEntitlementEvents() = runTest {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repository = TeachingEngineRepository(db)
        try {

        // Ensure baseline seed data is initialized
        repository.initializeSeedDataIfNeeded()

        val chaptersBefore = db.chapterDao().getAllChaptersSync()
        assertTrue("Chapters must exist in database", chaptersBefore.isNotEmpty())

        val testDefId = "asmt_test_sec_preservation"
        db.assessmentDao().insertAssessment(
            AssessmentDefinitionEntity(
                id = testDefId,
                title = "Security Invariants Physics Exam",
                subjectId = "PHYSICS"
            )
        )

        val testSessionId = "session_sec_test_001"
        db.assessmentDao().insertSession(
            AssessmentSessionEntity(
                id = testSessionId,
                assessmentId = testDefId,
                studentId = "default_learner",
                score = 45,
                maximumMarks = 50
            )
        )

        // 2. Execute full cycle of Phase 7C security operations
        val tokenReq = fixtureTokenRequest("tok_valid_learner_STUDENT")
        val tokenResult = localSecurityProvider.verifyToken(tokenReq)
        assertTrue(tokenResult is TokenVerificationResult.Verified)

        authService.signInDevelopment(userId = "usr_learner", displayName = "Learner")
        entitlementService.syncWithBackendAsymmetric(asymmetricSecurityProvider, serverKeyPair.public)

        // 3. Verify Room database state
        val loadedSession = db.assessmentDao().getSessionById(testSessionId)
        assertNotNull("Assessment session must remain intact", loadedSession)
        assertEquals(45, loadedSession?.score)
        assertEquals(50, loadedSession?.maximumMarks)

        val chaptersAfter = db.chapterDao().getAllChaptersSync()
        assertEquals("Curriculum chapters must remain identical", chaptersBefore.size, chaptersAfter.size)
        } finally {
            db.close()
        }
    }

    // INVARIANT 22: RemoteBackendSecurityProvider correctly declares external verification boundary
    @Test
    fun test22_remoteBackendProvider_declaresExternalVerificationBoundary() = runTest {
        val remoteProvider = RemoteBackendSecurityProvider(backendBaseUrl = "https://unconfigured.example.test/api/v1", firebaseProjectId = FIXTURE_FIREBASE_PROJECT_ID)
        assertEquals(
            VerificationBoundary.REQUIRES_EXTERNAL_VERIFICATION,
            remoteProvider.boundary
        )

        val unconfiguredProvider = RemoteBackendSecurityProvider(backendBaseUrl = "")
        assertFalse("Unconfigured provider must report isConfigured = false", unconfiguredProvider.isConfigured)

        val result = unconfiguredProvider.verifyToken(fixtureTokenRequest("any_token"))
        assertTrue("Unconfigured provider returns Rejected with PROVIDER_UNAVAILABLE", result is TokenVerificationResult.Rejected)
        assertEquals(TokenSecurityError.PROVIDER_UNAVAILABLE, (result as TokenVerificationResult.Rejected).error)
    }

    @Test
    fun test23_upToDateResponseDoesNotPromoteAnUnsignedPaidCache() = runTest {
        val userId = "unsigned_cache_fixture"
        authService.signInDevelopment(userId = userId, displayName = "Cache Fixture")
        val forged = UserEntitlement(
            userId = userId, accessType = AccessType.PAID, source = EntitlementSource.ADMIN_GRANT
        )
        entitlementStorage.saveEntitlement(forged)
        entitlementService.initialize()
        val provider = object : BackendSecurityContractProvider by asymmetricSecurityProvider {
            override suspend fun syncEntitlement(request: EntitlementSyncRequest) =
                EntitlementSyncResponse(status = EntitlementSyncStatus.UP_TO_DATE)
        }
        val result = entitlementService.syncWithBackendAsymmetric(provider, serverKeyPair.public)
        assertTrue(result is com.example.data.entitlement.EntitlementResult.Success)
        assertFalse(entitlementService.isOnlineVerified.value)
        assertEquals(AccessType.FREE, entitlementService.currentEntitlement.value.accessType)
        assertTrue(entitlementService.evaluateAccess(FeatureKey.PREMIUM_CONTENT) is AccessDecision.Denied)
        assertTrue(entitlementService.evaluateAccess(FeatureKey.CORE_LEARNING) is AccessDecision.Granted)
    }

    @Test
    fun test24_remoteSyncRequiresIdentityAndRejectsMalformedGrantResponses() = runTest {
        val userId = "remote_contract_fixture"
        val token = "synthetic-firebase-test-evidence"
        var calls = 0
        var body = """{"status":"UPDATED","serverTimestamp":42}"""
        val client = okhttp3.OkHttpClient.Builder().addInterceptor { chain ->
            val request = chain.request()
            calls++
            assertEquals("Bearer " + token, request.header("Authorization"))
            assertEquals("/api/v1/entitlements/sync", request.url.encodedPath)
            okhttp3.Response.Builder().request(request).code(200)
                .message("Fixture response").protocol(okhttp3.Protocol.HTTP_1_1)
                .body(body.toResponseBody()).build()
        }.build()
        val remote = RemoteBackendSecurityProvider("https://gateway.example.test/api/v1", client, FIXTURE_FIREBASE_PROJECT_ID)
        val request = EntitlementSyncRequest(userId)
        assertEquals(EntitlementSyncStatus.UNAUTHENTICATED, remote.syncEntitlement(request).status)
        assertEquals(0, calls)
        val authenticated = request.copy(firebaseIdentity = FirebaseEntitlementIdentity(userId, token))
        assertEquals(EntitlementSyncStatus.SERVER_ERROR, remote.syncEntitlement(authenticated).status)
        assertEquals(1, calls)

        val grant = UserEntitlement(userId = userId, accessType = AccessType.PAID, source = EntitlementSource.ADMIN_GRANT)
        val grantJson = org.json.JSONObject().apply {
            put("entitlementId", grant.entitlementId)
            put("userId", grant.userId)
            put("accessType", grant.accessType.name)
            put("planId", grant.planId)
            put("status", grant.status.name)
            put("startsAt", grant.startsAt)
            put("expiresAt", org.json.JSONObject.NULL)
            put("source", grant.source.name)
            put("createdAt", grant.createdAt)
            put("updatedAt", grant.updatedAt)
            put("issuer", grant.issuer)
            put("audience", grant.audience)
        }
        val envelope = org.json.JSONObject().apply {
            put("status", "UPDATED")
            put("serverTimestamp", 42)
            put("entitlement", grantJson)
            put("grantSignature", AsymmetricGrantSigner.signGrant(grant, serverKeyPair.private))
        }
        body = envelope.toString()
        val response = remote.syncEntitlement(authenticated)
        assertEquals(EntitlementSyncStatus.UPDATED, response.status)
        assertEquals(grant, response.entitlement)
        grantJson.put("startsAt", "42")
        body = envelope.toString()
        assertEquals(EntitlementSyncStatus.SERVER_ERROR, remote.syncEntitlement(authenticated).status)
    }


    @Test
    fun test25_remoteTokenVerificationRequiresConfiguredFirebaseIdentity() = runTest {
        var attempts = 0
        var replyAudience = FIXTURE_FIREBASE_PROJECT_ID
        var replyIssuer = FIXTURE_FIREBASE_ISSUER
        val client = okhttp3.OkHttpClient.Builder().addInterceptor { chain ->
            attempts++
            val request = chain.request()
            val payload = okio.Buffer().also { request.body!!.writeTo(it) }.readUtf8()
            val submitted = org.json.JSONObject(payload)
            assertEquals(FIXTURE_FIREBASE_PROJECT_ID, submitted.getString("expectedAudience"))
            assertEquals(FIXTURE_FIREBASE_ISSUER, submitted.getString("expectedIssuer"))
            val now = System.currentTimeMillis()
            val claims = org.json.JSONObject().apply {
                put("uid", "synthetic-firebase-account")
                put("issuer", replyIssuer)
                put("audience", replyAudience)
                put("issuedAt", now - 1000)
                put("expiresAt", now + 60000)
            }
            val response = org.json.JSONObject().put("verified", true).put("claims", claims)
            okhttp3.Response.Builder().request(request).code(200)
                .message("Fixture response").protocol(okhttp3.Protocol.HTTP_1_1)
                .body(response.toString().toResponseBody()).build()
        }.build()
        val endpoint = "https://gateway.example.test/api/v1"
        val request = fixtureTokenRequest(
            "synthetic-token-fixture", expectedAudience = "untrusted-fixture",
            expectedIssuer = "https://untrusted.example.test"
        )
        for (project in listOf("", "invalid/project")) {
            val unavailable = RemoteBackendSecurityProvider(endpoint, client, project).verifyToken(request)
            assertEquals(TokenSecurityError.PROVIDER_UNAVAILABLE, (unavailable as TokenVerificationResult.Rejected).error)
        }
        assertEquals(0, attempts)

        val configured = RemoteBackendSecurityProvider(endpoint, client, FIXTURE_FIREBASE_PROJECT_ID)
        assertTrue(configured.verifyToken(request) is TokenVerificationResult.Verified)
        replyAudience = "wrong-fixture-project"
        assertEquals(
            TokenSecurityError.AUDIENCE_MISMATCH,
            (configured.verifyToken(request) as TokenVerificationResult.Rejected).error
        )
        replyAudience = FIXTURE_FIREBASE_PROJECT_ID
        replyIssuer = "https://wrong-issuer.example.test"
        assertEquals(
            TokenSecurityError.ISSUER_MISMATCH,
            (configured.verifyToken(request) as TokenVerificationResult.Rejected).error
        )
        assertEquals(3, attempts)
    }

}



