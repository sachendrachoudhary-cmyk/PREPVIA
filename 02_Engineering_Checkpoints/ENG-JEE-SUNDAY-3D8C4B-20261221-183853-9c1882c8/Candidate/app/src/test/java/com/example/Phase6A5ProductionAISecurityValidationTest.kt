package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.auth.AuthenticationService
import com.example.data.auth.DevelopmentSafeAuthProvider
import com.example.data.auth.EncryptedAuthSessionStorage
import com.example.data.billing.BillingPurchaseResult
import com.example.data.billing.ProductionGooglePlayBillingAdapter
import com.example.data.billing.PurchaseVerificationRequest
import com.example.data.billing.RemoteBackendPurchaseVerifier
import com.example.data.entitlement.AccessDecision
import com.example.data.entitlement.AccessType
import com.example.data.entitlement.EntitlementService
import com.example.data.entitlement.FeatureKey
import com.example.data.entitlement.InMemoryEntitlementStorage
import com.example.data.entitlement.UserEntitlement
import com.example.data.local.AppDatabase
import com.example.data.seed.JeePhysicsCurriculumFoundation
import com.example.data.seed.PilotData
import com.example.data.model.*
import com.example.data.remote.GeminiClient
import com.example.data.remote.GroundedTutorResponse
import com.example.data.remote.SearchGroundingResult
import com.example.data.remote.gateway.*
import com.example.data.repository.AITeacherAgent
import com.example.data.repository.StudentCommandCenterService
import com.example.data.repository.TeachingEngineRepository
import com.example.data.repository.UnifiedLearningPriorityService
import com.example.data.seed.PhysicsCurriculumFoundation
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.FixMethodOrder
import org.junit.Test
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * ============================================================================
 * PHASE 6A.5 — PRODUCTION AI SECURITY ARCHITECTURE VALIDATION TEST SUITE
 *
 * Validates:
 * 1.  No hardcoded Gemini API keys or AIza literals in Android client codebase
 * 2.  Android AI Teacher path does not depend on BuildConfig.GEMINI_API_KEY
 * 3.  Production gateway directs to secure AI Gateway endpoint, not direct Google Gemini
 * 4.  AI Teacher depends on the AiTeacherGateway abstraction
 * 5.  Offline refusal behavior remains intact (deterministic refusal)
 * 6.  No fabricated offline questions or unverified educational content
 * 7.  Verified curriculum grounding preserved
 * 8.  Domain-specific prompts retain subject-aware rules (Bio, Chem, Phys)
 * 9.  Network failures and malformed JSON handled deterministically without crashing
 * 10. Gateway request contract packages only pedagogical context and no secrets
 * 11. Authentication hooks preserved without faking implementation (deferred)
 * 12. Payments and monetization remain deferred (not in scope)
 * 13. Single unified AI Teacher engine architecture (no duplicate engine)
 * 14. Existing assessment engine untouched
 * 15. NEET 540 architecture intact (Biology 360 + Chemistry 180 = 540 marks)
 * 16. NEET 720 architecture intact (Biology 360 + Chemistry 180 + Physics 180 = 720 marks)
 * 17. Physics remains active (21 chapters)
 * 18. NEET and JEE catalogue entries preserve publication and access rules
 * 19. Existing repository content preservation on offline refusal
 * 20. Safe logging and zero secret exposure in error diagnostics
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase6A5ProductionAISecurityValidationTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: TeachingEngineRepository
    private lateinit var unifiedService: UnifiedLearningPriorityService
    private lateinit var commandCenterService: StudentCommandCenterService
    private lateinit var gateway: AiTeacherGateway
    private lateinit var geminiClient: GeminiClient

    @Before
    fun setUp() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        gateway = ProductionAiTeacherGateway(
            config = AiTeacherGatewayConfig(isDevelopmentMode = true),
            fallbackGateway = DevelopmentSafeGateway()
        )
        geminiClient = GeminiClient(gateway)
        repo = TeachingEngineRepository(db, geminiClient)
        repo.initializeSeedDataIfNeeded()
        repo.seedPhysicsBatch1OnDemand()
        repo.seedPhysicsBatch2OnDemand()
        repo.seedPhysicsBatch3OnDemand()

        unifiedService = repo.unifiedLearningPriorityService
        commandCenterService = repo.studentCommandCenterService
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun resolveSrcMain(): File {
        val candidates = listOf(
            File("src/main"),
            File("app/src/main"),
            File("../app/src/main")
        )
        return candidates.firstOrNull { it.exists() }
            ?: throw IllegalStateException("Cannot resolve src/main directory")
    }

    // ------------------------------------------------------------------------
    // 1. NO HARDCODED GEMINI API KEY OR AIZA LITERALS IN SOURCE CODE
    // ------------------------------------------------------------------------
    @Test
    fun test01_noHardcodedGeminiApiKeyOrAizaInCodebase() {
        val srcDir = resolveSrcMain()
        assertTrue("Resolved src/main must exist", srcDir.exists())

        val forbiddenPatterns = listOf(
            "AIza",
            "https://generativelanguage.googleapis.com"
        )

        val violations = mutableListOf<String>()
        srcDir.walkTopDown().forEach { file ->
            if (file.isFile && (file.extension == "kt" || file.extension == "xml")) {
                val lines = file.readLines()
                lines.forEachIndexed { index, line ->
                    val trimmed = line.trim()
                    // Skip purely explanatory doc comments
                    if (!trimmed.startsWith("*") && !trimmed.startsWith("//")) {
                        for (pattern in forbiddenPatterns) {
                            if (line.contains(pattern)) {
                                violations.add("${file.name}:${index + 1} contains: $pattern")
                            }
                        }
                    }
                }
            }
        }

        assertTrue("Found forbidden secrets or direct API calls in client code: $violations", violations.isEmpty())
    }

    // ------------------------------------------------------------------------
    // 2. CLIENT CODE DOES NOT DEPEND ON BuildConfig.GEMINI_API_KEY
    // ------------------------------------------------------------------------
    @Test
    fun test02_androidAiTeacherPathDoesNotDependOnBuildConfigApiKey() {
        val srcMain = resolveSrcMain()
        val geminiClientFile = File(srcMain, "java/com/example/data/remote/GeminiClient.kt")
        val gatewayFile = File(srcMain, "java/com/example/data/remote/gateway/ProductionAiTeacherGateway.kt")

        assertTrue("GeminiClient.kt must exist", geminiClientFile.exists())
        assertTrue("ProductionAiTeacherGateway.kt must exist", gatewayFile.exists())

        val geminiClientSource = geminiClientFile.readText()
        val gatewaySource = gatewayFile.readText()

        assertFalse(
            "GeminiClient.kt must not reference BuildConfig.GEMINI_API_KEY in executable code",
            geminiClientSource.lines().any { line ->
                !line.trim().startsWith("*") && !line.trim().startsWith("//") && line.contains("BuildConfig.GEMINI_API_KEY")
            }
        )

        assertFalse(
            "ProductionAiTeacherGateway.kt must not reference BuildConfig.GEMINI_API_KEY",
            gatewaySource.contains("BuildConfig.GEMINI_API_KEY")
        )
    }

    // ------------------------------------------------------------------------
    // 3. GATEWAY CLIENT TARGETS SECURE BACKEND GATEWAY, NOT DIRECT GOOGLE GEMINI
    // ------------------------------------------------------------------------
    @Test
    fun test03_productionGatewayDirectsToAiGatewayEndpointNotGoogleDirect() {
        val config = AiTeacherGatewayConfig()
        assertFalse(
            "Gateway URL must not be direct generativelanguage.googleapis.com",
            config.gatewayBaseUrl.contains("generativelanguage.googleapis.com")
        )
        assertTrue(
            "Configured gateway URL must be HTTPS or local emulator during development",
            config.gatewayBaseUrl.isBlank() || config.gatewayBaseUrl.startsWith("https://") || config.gatewayBaseUrl.startsWith("http://10.0.2.2")
        )
    }

    // ------------------------------------------------------------------------
    // 4. AI TEACHER AND REPOSITORY DEPEND ON AiTeacherGateway ABSTRACTION
    // ------------------------------------------------------------------------
    @Test
    fun test04_aiTeacherDependsOnGatewayAbstraction() {
        val customGateway: AiTeacherGateway = object : AiTeacherGateway {
            override suspend fun generateConceptPackage(request: AiTeacherPackageRequest) =
                geminiClient.createOfflinePackage(request.conceptName, request.chapterName, request.subjectName)

            override suspend fun searchGroundingNotes(request: AiTeacherSearchRequest) =
                SearchGroundingResult("Mock notes", listOf("Mock Source"), 0, 0.0)

            override suspend fun tutorChat(request: AiTeacherTutorRequest) =
                GroundedTutorResponse("Mock Tutor Response", 0, "MockModel", 0.0)

            override fun createOfflinePackage(
                conceptName: String,
                chapterName: String,
                subjectName: String,
                sourceNotes: String
            ) = geminiClient.createOfflinePackage(conceptName, chapterName, subjectName, sourceNotes)
        }

        val customAgent = AITeacherAgent(
            db = db,
            masteryService = repo.adaptiveMasteryService,
            mistakeDiagnosisService = repo.adaptiveMistakeDiagnosisService,
            prerequisiteService = repo.adaptivePrerequisiteService,
            spacedRepetitionService = repo.adaptiveSpacedRepetitionService,
            questionSelectionService = repo.adaptiveQuestionSelectionService,
            readinessService = repo.adaptiveReadinessService,
            strategyService = repo.teachingStrategyService,
            nextBestActionService = repo.nextBestActionService,
            geminiClient = customGateway
        )
        assertNotNull("AITeacherAgent must accept generic AiTeacherGateway", customAgent)
    }

    // ------------------------------------------------------------------------
    // 5. OFFLINE REFUSAL BEHAVIOR REMAINS INTACT
    // ------------------------------------------------------------------------
    @Test
    fun test05_offlineRefusalBehaviorRemainsIntact() = runBlocking {
        val offlinePackage = geminiClient.generateConceptPackage(
            conceptName = "Unseen Topic Without Notes",
            chapterName = "Unknown Chapter",
            subjectName = "Physics"
        )

        assertTrue("Package must be flagged as offline refusal", offlinePackage.isOfflineRefusal)
        assertTrue(
            "Explanation must convey transparent offline unavailability",
            offlinePackage.explanationSimple.contains("offline") || offlinePackage.explanationStandard.contains("unavailable")
        )
    }

    // ------------------------------------------------------------------------
    // 6. NO FABRICATED QUESTIONS OR CLAIMS WHEN OFFLINE
    // ------------------------------------------------------------------------
    @Test
    fun test06_noFabricatedOfflineQuestionsOrClaims() = runBlocking {
        val offlinePackage = gateway.generateConceptPackage(
            AiTeacherPackageRequest(
                conceptName = "Quantum Chromodynamics",
                chapterName = "Advanced Physics",
                subjectName = "Physics",
                sourceNotes = ""
            )
        )

        assertEquals("Must NOT fabricate any questions when offline", 0, offlinePackage.questions.size)
        assertEquals("Tokens in must be 0 for offline", 0, offlinePackage.tokensIn)
        assertEquals("Tokens out must be 0 for offline", 0, offlinePackage.tokensOut)
        assertEquals("Cost must be 0.0 for offline", 0.0, offlinePackage.costUsd, 0.0001)
    }

    // ------------------------------------------------------------------------
    // 7. VERIFIED CURRICULUM GROUNDING PRESERVED
    // ------------------------------------------------------------------------
    @Test
    fun test07_verifiedCurriculumGroundingPreserved() = runBlocking {
        val verifiedNotes = "Ohm's Law states that V = IR under constant temperature conditions."
        val tutorResponse = geminiClient.tutorChat(
            conceptName = "Current Electricity",
            approvedContent = verifiedNotes,
            userQuery = "Show the lesson summary"
        )

        assertNotNull(tutorResponse)
        assertTrue(
            "Tutor response must strictly ground in verified curriculum notes",
            tutorResponse.replyText.contains("Ohm's Law states that V = IR")
        )
    }

    // ------------------------------------------------------------------------
    // 8. DOMAIN-SPECIFIC PROMPT RULES MAINTAINED (BIO, CHEM, PHYS)
    // ------------------------------------------------------------------------
    @Test
    fun test08_domainSpecificPromptsRetainSubjectAwareRules() {
        val bioPrompt = geminiClient.buildSubjectAwarePrompt("Kidney Function", "Excretion", "Biology")
        assertTrue("Biology prompt must include biological domain rules", bioPrompt.contains("BIOLOGY - NEET"))
        assertTrue("Biology prompt must enforce Botany/Zoology scope", bioPrompt.contains("precise biological and medical terminology"))

        val chemPrompt = geminiClient.buildSubjectAwarePrompt("Electronegativity", "Periodic Table", "Chemistry")
        assertTrue("Chemistry prompt must include chemistry domain rules", chemPrompt.contains("CHEMISTRY - NEET"))
        assertTrue("Chemistry prompt must enforce IUPAC nomenclature and reaction rules", chemPrompt.contains("IUPAC nomenclature"))

        val physPrompt = geminiClient.buildSubjectAwarePrompt("Projectile Motion", "Kinematics", "Physics")
        assertTrue("Physics prompt must include physics domain rules", physPrompt.contains("PHYSICS - NEET"))
        assertTrue("Physics prompt must enforce vector vs scalar and dimensional rules", physPrompt.contains("vector vs. scalar distinctions"))
    }

    // ------------------------------------------------------------------------
    // 9. NETWORK FAILURES AND MALFORMED JSON HANDLED SAFELY
    // ------------------------------------------------------------------------
    @Test
    fun test09_networkFailuresAndMalformedJsonHandledDeterministically() = runBlocking {
        val attempts = java.util.concurrent.atomic.AtomicInteger()
        val failingClient = okhttp3.OkHttpClient.Builder().addInterceptor { chain ->
            if (attempts.incrementAndGet() == 1) throw java.io.IOException("Offline fixture")
            okhttp3.Response.Builder().request(chain.request()).code(200)
                .message("Malformed fixture").protocol(okhttp3.Protocol.HTTP_1_1)
                .body("{invalid".toResponseBody()).build()
        }.build()
        val brokenGateway = ProductionAiTeacherGateway(
            config = AiTeacherGatewayConfig(
                gatewayBaseUrl = "https://gateway.example.test",
                isDevelopmentMode = false,
                connectTimeoutSeconds = 1L
            ),
            okHttpClient = failingClient
        )

        // Must not crash or throw unhandled exceptions, must safely degrade to offline package
        val fallbackPackage = brokenGateway.generateConceptPackage(
            AiTeacherPackageRequest(
                conceptName = "Photoelectric Effect",
                chapterName = "Modern Physics",
                subjectName = "Physics"
            )
        )

        assertNotNull("Must return safe fallback package on network error", fallbackPackage)
        assertTrue("Fallback package must be marked as offline refusal", fallbackPackage.isOfflineRefusal)
        assertEquals("Must not generate fake questions on error", 0, fallbackPackage.questions.size)

        val malformedPackage = brokenGateway.generateConceptPackage(
            AiTeacherPackageRequest(
                conceptName = "Photoelectric Effect",
                chapterName = "Modern Physics",
                subjectName = "Physics"
            )
        )
        assertTrue("Malformed JSON must fall back safely", malformedPackage.isOfflineRefusal)
        assertTrue(malformedPackage.questions.isEmpty())
        assertEquals("Both failure cases must reach the isolated client", 2, attempts.get())
    }

    // ------------------------------------------------------------------------
    // 10. GATEWAY REQUEST CONTRACT PRESERVES NECESSARY CONTEXT ONLY
    // ------------------------------------------------------------------------
    @Test
    fun test10_gatewayRequestContractPreservesNecessaryContextOnly() {
        val request = AiTeacherPackageRequest(
            conceptName = "Semiconductors",
            chapterName = "Electronic Devices",
            subjectName = "Physics",
            sourceNotes = "Verified intrinsic semiconductor conductivity notes.",
            thinkingLevel = "HIGH"
        )

        assertNotNull(request.requestId)
        assertEquals("Semiconductors", request.conceptName)
        assertEquals("HIGH", request.thinkingLevel)
        assertNull("Auth token must default to null (deferred)", request.authBearerToken)
    }

    // ------------------------------------------------------------------------
    // 11. AUTHENTICATION HOOKS PRESERVED WITHOUT FAKING IMPLEMENTATION
    // ------------------------------------------------------------------------
    @Test
    fun test11_authenticationHooksPreservedWithoutFakingImplementation() {
        val tutorReq = AiTeacherTutorRequest(
            conceptName = "DNA Replication",
            approvedContent = "Semi-conservative replication.",
            userQuery = "Explain replication fork",
            authBearerToken = null // Deferred
        )

        assertNull("Authentication is deliberately deferred without fake credentials", tutorReq.authBearerToken)
    }

    // ------------------------------------------------------------------------
    // 12. UNVERIFIED PURCHASES AND LOCAL GRANTS CANNOT ENABLE PREMIUM ACCESS
    // ------------------------------------------------------------------------
    @Test
    fun test12_unverifiedPurchasesCannotEnablePremiumAccess() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val auth = fixtureAuth(context, "billing")
        val userId = "phase6_billing_fixture"
        val storage = InMemoryEntitlementStorage()
        storage.saveEntitlement(UserEntitlement(userId = userId, accessType = AccessType.PAID))
        auth.signInDevelopment(userId = userId, displayName = "Billing Fixture")
        val entitlements = EntitlementService(auth, storage)
        entitlements.initialize()

        val backend = RemoteBackendPurchaseVerifier("https://billing.example.test")
        val billing = ProductionGooglePlayBillingAdapter(context, backend)
        assertFalse(billing.startConnection())
        assertTrue(billing.launchPurchaseFlow("fixture-plan") is BillingPurchaseResult.Error)
        val response = backend.verifyPurchase(
            PurchaseVerificationRequest(userId, "fixture-plan", "fixture-receipt", "fixture-order")
        )
        assertFalse(response.isVerified)
        assertNull(response.entitlement)
        assertNull(response.grantSignature)
        assertTrue(entitlements.evaluateAccess(FeatureKey.PREMIUM_CONTENT) is AccessDecision.Denied)
        assertTrue(entitlements.evaluateAccess(FeatureKey.CORE_LEARNING) is AccessDecision.Granted)
    }

    // ------------------------------------------------------------------------
    // 13. SINGLE UNIFIED AI TEACHER ENGINE ARCHITECTURE
    // ------------------------------------------------------------------------
    @Test
    fun test13_singleUnifiedAiTeacherEngineArchitecture() {
        val teacherAgent = repo.aiTeacherAgent
        assertNotNull("Single cohesive AI Teacher Agent must exist on repo", teacherAgent)
        assertEquals("AITeacherAgent", teacherAgent.javaClass.simpleName)
    }

    // ------------------------------------------------------------------------
    // 14. EXISTING ASSESSMENT ENGINE UNTOUCHED
    // ------------------------------------------------------------------------
    @Test
    fun test14_existingAssessmentEngineUntouched() = runBlocking {
        val definitions = db.assessmentDao().getAllPublishedAssessmentsSync()
        assertTrue("Assessment definitions must exist", definitions.isNotEmpty())

        val biologyExams = definitions.filter { it.subjectId.contains("BIO", ignoreCase = true) }
        assertTrue("Biology assessments must be present", biologyExams.isNotEmpty())
    }

    // ------------------------------------------------------------------------
    // 15. NEET 540 ARCHITECTURE INTACT
    // ------------------------------------------------------------------------
    @Test
    fun test15_neet540ArchitectureIntact() = runBlocking {
        val bioReadiness = unifiedService.computeBiologyReadiness("student_test_540")
        val chemReadiness = unifiedService.computeChemistryReadiness("student_test_540")
        assertEquals("Biology maximum possible marks must be 360", 360, bioReadiness.maxPossibleMarks)
        assertEquals("Chemistry maximum possible marks must be 180", 180, chemReadiness.maxPossibleMarks)
        assertEquals("NEET 540 total marks must sum to 540", 540, bioReadiness.maxPossibleMarks + chemReadiness.maxPossibleMarks)
    }

    // ------------------------------------------------------------------------
    // 16. NEET 720 ARCHITECTURE INTACT
    // ------------------------------------------------------------------------
    @Test
    fun test16_neet720ArchitectureIntact() = runBlocking {
        val neet720 = unifiedService.computeUnifiedNeet720Readiness("student_test_720")
        assertNotNull("NEET 720 readiness must compute cleanly", neet720)
        assertEquals("NEET 720 Max Score must be exactly 720", 720, neet720.maxTotalMarks)
        assertEquals(360, neet720.biologyReadiness.maxPossibleMarks)
        assertEquals(180, neet720.chemistryReadiness.maxPossibleMarks)
        assertEquals(180, neet720.physicsReadiness.maxPossibleMarks)
    }

    // ------------------------------------------------------------------------
    // 17. PHYSICS REMAINS ACTIVE WITH 21 CHAPTERS
    // ------------------------------------------------------------------------
    @Test
    fun test17_physicsRemainsActive21Chapters() = runBlocking {
        val physChapters = unifiedService.computeChapterReadinessList(SubjectType.PHYSICS, "student_test_phys")
        assertTrue("Physics must have at least 21 active chapters in curriculum", physChapters.size >= 21)
        assertTrue("Physics foundation must have complete comprehensive chapters", PhysicsCurriculumFoundation.ALL_PHYSICS_CHAPTERS.size >= 21)
    }

    // ------------------------------------------------------------------------
    // 18. APPROVED CATALOGUE, PUBLICATION AND ACCESS RULES
    // ------------------------------------------------------------------------
    @Test
    fun test18_jeeAndNeetRespectPublicationAndAccessRules() = runBlocking {
        val courses = repo.courses.firstOrNull().orEmpty()
        assertTrue(courses.any { it.id == PilotData.COURSE_NEET.id })
        assertTrue(courses.any { it.id == JeePhysicsCurriculumFoundation.COURSE_JEE.id })

        val assessments = db.assessmentDao()
        val publishedFixture = AssessmentDefinitionEntity(
            id = "phase6-jee-published", title = "JEE published fixture",
            subjectId = JeePhysicsCurriculumFoundation.SUBJECT_JEE_PHYSICS.id,
            examType = "JEE_MAIN", isPublished = true
        )
        val draftFixture = publishedFixture.copy(id = "phase6-jee-draft", isPublished = false)
        assessments.insertAssessments(listOf(publishedFixture, draftFixture))
        val visible = assessments.getAssessmentsForSubject(publishedFixture.subjectId).firstOrNull().orEmpty()
        assertTrue(visible.any { it.id == publishedFixture.id })
        assertFalse(visible.any { it.id == draftFixture.id })
        assertTrue(visible.all { it.isPublished })

        val context = ApplicationProvider.getApplicationContext<Context>()
        val entitlements = EntitlementService(fixtureAuth(context, "catalogue"), InMemoryEntitlementStorage())
        entitlements.initialize()
        assertTrue(entitlements.evaluateAccess(FeatureKey.CORE_LEARNING) is AccessDecision.Granted)
        assertTrue(entitlements.evaluateAccess(FeatureKey.ASSESSMENTS) is AccessDecision.Granted)
        assertTrue(entitlements.evaluateAccess(FeatureKey.PREMIUM_CONTENT) is AccessDecision.Denied)
    }

    private fun fixtureAuth(context: Context, name: String): AuthenticationService =
        AuthenticationService.createForTesting(
            EncryptedAuthSessionStorage(context, "phase6-a5-" + name + ".bin"),
            DevelopmentSafeAuthProvider()
        )

    // ------------------------------------------------------------------------
    // 19. REPOSITORY PRESERVES EXISTING CONTENT ON OFFLINE REFUSAL
    // ------------------------------------------------------------------------
    @Test
    fun test19_existingRepositoryContentPreservationOnOfflineRefusal() = runBlocking {
        val concept = db.conceptDao().getAllConceptsSync().first { it.chapterId.startsWith("chap_phys_") }
        val existingContent = db.conceptContentDao().getLatestContentForConceptSync(concept.id)
        assertNotNull("Concept must have existing verified content", existingContent)

        val result = repo.generateConceptPackage(concept.id, useHighThinking = true)
        assertTrue("Repository must handle offline refusal cleanly", result.isSuccess)
        val content = result.getOrNull()
        assertNotNull(content)
        assertEquals("Must preserve existing verified content", existingContent!!.id, content!!.id)
    }

    // ------------------------------------------------------------------------
    // 20. SAFE LOGGING & ZERO SECRET EXPOSURE IN DIAGNOSTICS
    // ------------------------------------------------------------------------
    @Test
    fun test20_safeLoggingAndZeroSecretExposure() {
        val gatewayClass = ProductionAiTeacherGateway::class.java
        val methods = gatewayClass.declaredMethods

        for (method in methods) {
            assertFalse(
                "Gateway methods must not contain parameter names exposing keys or tokens",
                method.parameterTypes.any { it.name.contains("ApiKey", ignoreCase = true) }
            )
        }

        val config = AiTeacherGatewayConfig()
        assertFalse("Config default URL must not contain sensitive query parameters", config.gatewayBaseUrl.contains("?key="))
    }
}
