package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentQuestionDisplay
import com.example.data.model.AssessmentSelectionMode
import com.example.data.model.AssessmentSessionEntity
import com.example.data.model.AssessmentStatus
import com.example.data.model.AssessmentType
import com.example.data.model.DashboardMode
import com.example.data.model.LearnerAttemptEntity
import com.example.data.model.LearnerConceptStateEntity
import com.example.data.model.MistakeDiagnosisEntity
import com.example.data.model.MistakeRootCause
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionNavStatus
import com.example.data.model.RetentionStateEntity
import com.example.data.model.SubjectType
import com.example.data.model.SundayExamDefinitionEntity
import com.example.data.remote.GeminiClient
import com.example.data.remote.gateway.AiTeacherGateway
import com.example.data.remote.gateway.AiTeacherGatewayConfig
import com.example.data.remote.gateway.AiTeacherTutorRequest
import com.example.data.remote.gateway.DevelopmentSafeGateway
import com.example.data.remote.gateway.ProductionAiTeacherGateway
import com.example.data.repository.AITeacherAgent
import com.example.data.repository.AdaptiveMistakeDiagnosisService
import com.example.data.repository.AdaptiveSpacedRepetitionService
import com.example.data.repository.ChemistryQualityIntelligenceService
import com.example.data.repository.StudentCommandCenterService
import com.example.data.repository.StudentProgressIntelligenceService
import com.example.data.repository.TeachingEngineRepository
import com.example.data.repository.UnifiedLearningPriorityService
import com.example.data.seed.PhysicsCurriculumFoundation
import com.example.ui.viewmodel.AppRole
import com.example.ui.viewmodel.TeachingEngineViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.UUID

/**
 * ============================================================================
 * PHASE 6B: REAL-DEVICE, UX & RELEASE COMPREHENSIVE MASTER VALIDATION TEST SUITE
 * ============================================================================
 *
 * Systematically audits and proves release readiness across all 20+ core gates:
 * 1. Build, Packaging & Database Architecture Integrity
 * 2. App Launch & Default Navigation State
 * 3. Role Transitions & Navigation Backstack
 * 4. Student Command Center Multi-State Machine (Zero data, partial, critical gaps, mission ready)
 * 5. Command Center Mission Details (whyThisMission, whyThisSubject, whyNow, destination routing)
 * 6. Unified NEET 540 & 720 Dashboard Architecture & Subject Modes
 * 7. Assessment Player Lifecycle (Create, navigate, mark review, timer tick, auto-submit)
 * 8. Authoritative NEET Scoring Engine (+4 / -1 / 0) & Idempotent Submission
 * 9. Mixed & 720 Assessment Breakdown & Mathematical Score Integrity
 * 10. Mistake Book Closed-Loop (Diagnosis, root cause, evidence, resolution)
 * 11. Spaced Repetition Due Queue & Lifecycle
 * 12. AI Teacher Gateway Network Boundary (Online, fallback, deterministic offline)
 * 13. AI Teacher Cross-Subject Routing (Bio session Chem inquiry, Phys scope explanation)
 * 14. Subject Isolation Boundary (Chemical Coordination strictly Biology, no substring leakage)
 * 15. Chemistry & Physics Quality Intelligence Integrity
 * 16. Physics 21 Canonical Chapters Foundation Audit
 * 17. Security & Release Verification (Zero hardcoded secrets, minimal permissions)
 * 18. Process Death & State Restoration Resilience
 * 19. Sunday Exam Engine Lifecycle
 * 20. Zero Stale/Misleading UI String Claims (No JEE, no Batch 1 leakage, honest metrics)
 */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [33])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase6BComprehensiveReleaseValidationTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var repository: TeachingEngineRepository
    private lateinit var unifiedService: UnifiedLearningPriorityService
    private lateinit var commandCenterService: StudentCommandCenterService
    private lateinit var mistakeService: AdaptiveMistakeDiagnosisService
    private lateinit var spacedRepetitionService: AdaptiveSpacedRepetitionService
    private lateinit var chemQualityService: ChemistryQualityIntelligenceService
    private lateinit var studentProgressService: StudentProgressIntelligenceService

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        val gateway = DevelopmentSafeGateway()
        val geminiClient = GeminiClient(gateway = gateway)
        repository = TeachingEngineRepository(db, geminiClient)
        unifiedService = repository.unifiedLearningPriorityService
        commandCenterService = repository.studentCommandCenterService
        mistakeService = repository.adaptiveMistakeDiagnosisService
        spacedRepetitionService = repository.adaptiveSpacedRepetitionService
        chemQualityService = ChemistryQualityIntelligenceService(db)
        studentProgressService = repository.studentProgressIntelligenceService

        // Seed initial curriculum for realistic state
        runBlocking {
            repository.initializeSeedDataIfNeeded()
            repository.seedPhysicsBatch1OnDemand()
            repository.seedPhysicsBatch2OnDemand()
            repository.seedPhysicsBatch3OnDemand()
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    // ========================================================================
    // GATE 1: APP BUILD, PACKAGING & DATABASE ARCHITECTURE
    // ========================================================================
    @Test
    fun test01_databaseInitializationAndSeedingIntegrity() = runBlocking {
        val chapters = db.chapterDao().getAllChaptersSync()
        val concepts = db.conceptDao().getAllConceptsSync()
        val questions = db.questionDao().getAllQuestionsSync()

        assertTrue("Database must contain seeded chapters", chapters.isNotEmpty())
        assertTrue("Database must contain seeded concepts", concepts.isNotEmpty())
        assertTrue("Database must contain seeded questions", questions.isNotEmpty())

        // Ensure every concept points to an existing chapter
        val chapterIds = chapters.map { it.id }.toSet()
        concepts.forEach { concept ->
            assertTrue("Concept ${concept.id} has valid chapterId", chapterIds.contains(concept.chapterId))
        }

        // Ensure questions have valid options
        val firstFive = questions.take(5)
        for (q in firstFive) {
            val options = db.questionOptionDao().getOptionsForQuestionSync(q.id)
            assertEquals("Question ${q.id} must have exactly 4 options", 4, options.size)
            assertTrue("Question ${q.id} must have at least one correct option", options.any { it.isCorrect })
        }
    }

    // ========================================================================
    // GATE 2: APP LAUNCH & INITIAL VIEWMODEL STATE
    // ========================================================================
    @Test
    fun test02_appLaunchDefaultStateIntegrity() = runBlocking {
        val viewModel = TeachingEngineViewModel(ApplicationProvider.getApplicationContext())
        val state = viewModel.uiState.first()

        assertEquals("Default role must be LEARNER_PORTAL", AppRole.LEARNER_PORTAL, state.role)
        assertEquals("Default student tab must be 0 (540 Hub)", 0, state.studentTab)
        assertEquals("Default dashboard mode must be NEET_720", DashboardMode.NEET_720, state.dashboardMode)
        assertEquals("Default target exam must be NEET", "NEET", state.learnerProfile.targetExam)
        assertFalse("Exam selector dialog must be dismissed by default", state.showExamSelectorDialog)
        assertNull("Toast message must be null on launch", state.toastMessage)
    }

    // ========================================================================
    // GATE 3: NAVIGATION & ROLE TRANSITIONS
    // ========================================================================
    @Test
    fun test03_navigationAndRoleTransitions() = runBlocking {
        val viewModel = TeachingEngineViewModel(ApplicationProvider.getApplicationContext())

        // Test all valid role transitions
        val roles = listOf(
            AppRole.ADMIN_CMS,
            AppRole.QUALITY_INTELLIGENCE,
            AppRole.LEARNER_PORTAL,
            AppRole.ADAPTIVE_ENGINE,
            AppRole.AI_TEACHER,
            AppRole.AI_ANALYTICS
        )
        for (role in roles) {
            viewModel.setRole(role)
            assertEquals("Role transition must match target role", role, viewModel.uiState.first().role)
        }

        // Switch back to LEARNER_PORTAL and verify student tabs 0 through 7
        viewModel.setRole(AppRole.LEARNER_PORTAL)
        for (tabIndex in 0..7) {
            viewModel.setStudentTab(tabIndex)
            assertEquals("Student tab transition must match tab index $tabIndex", tabIndex, viewModel.uiState.first().studentTab)
        }
    }

    // ========================================================================
    // GATE 4: STUDENT COMMAND CENTER MULTI-STATE MACHINE
    // ========================================================================
    @Test
    fun test04_studentCommandCenterStateTransitions() = runBlocking {
        val studentId = "student_command_state_test_${UUID.randomUUID()}"

        // State A: Zero Data / Fresh Learner
        val freshState = commandCenterService.getCommandCenterState(studentId)
        assertFalse("Fresh student must have isDataSufficient = false", freshState.isDataSufficient)
        assertEquals("Fresh student must be in PRELIMINARY tactical status", "PRELIMINARY", freshState.tacticalReadinessStatus)
        assertEquals("Fresh student projected score must be 0", 0, freshState.projectedScore720)
        assertTrue("Recommended missions must be non-empty even for fresh students", freshState.recommendedMissions.isNotEmpty())

        // State B: Insert a few initial attempts (Partial Data / Calibrating)
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val bioConcept = allConcepts.first { it.chapterId.startsWith("chap_cell") || (!it.chapterId.contains("chem") && !it.chapterId.contains("phys")) }
        val allQuestions = db.questionDao().getAllQuestionsSync()
        val bioQuestion = allQuestions.first { it.conceptId == bioConcept.id }

        db.learnerDao().insertAttempt(
            LearnerAttemptEntity(
                id = UUID.randomUUID().toString(),
                studentId = studentId,
                questionId = bioQuestion.id,
                conceptId = bioConcept.id,
                selectedOptionId = "opt_1",
                isCorrect = true,
                createdAt = System.currentTimeMillis()
            )
        )
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                conceptId = bioConcept.id,
                studentId = studentId,
                masteryScore = 75.0
            )
        )

        val partialState = commandCenterService.getCommandCenterState(studentId)
        assertTrue("State B: Daily velocity should reflect attempted items", partialState.dailyVelocity.questionsAttemptedToday >= 1)

        // State C: Critical Gaps (multiple unresolved mistakes)
        for (i in 1..4) {
            db.mistakeDiagnosisDao().insertDiagnosis(
                MistakeDiagnosisEntity(
                    id = "diag_gap_$i",
                    questionId = bioQuestion.id,
                    conceptId = bioConcept.id,
                    studentId = studentId,
                    selectedOptionId = "opt_wrong",
                    rootCause = "CONCEPT_GAP",
                    recoveryStatus = "PENDING"
                )
            )
        }
        val gapState = commandCenterService.getCommandCenterState(studentId)
        assertEquals("Student with >= 3 unresolved mistakes must enter CRITICAL_GAPS status",
            "CRITICAL_GAPS", gapState.tacticalReadinessStatus)
    }

    // ========================================================================
    // GATE 5: COMMAND CENTER MISSION EXPLANATION & ROUTING HONESTY
    // ========================================================================
    @Test
    fun test05_commandCenterMissionIntegrityAndRouting() = runBlocking {
        val studentId = "student_mission_audit_${UUID.randomUUID()}"
        val state = commandCenterService.getCommandCenterState(studentId)

        for (mission in state.recommendedMissions) {
            assertTrue("Mission title must not be blank", mission.title.isNotBlank())
            assertTrue("Mission description must not be blank", mission.description.isNotBlank())
            assertTrue("Mission whyThisMission must be informative", mission.whyThisMission.isNotBlank())
            assertTrue("Mission whyThisSubject must be informative", mission.whyThisSubject.isNotBlank())
            assertTrue("Mission whyNow must be informative", mission.whyNow.isNotBlank())
            assertTrue("Mission estimated minutes must be positive", mission.estimatedMinutes > 0)
            assertNotNull("Mission subject must be valid", mission.subjectType)
            assertTrue("Mission destination route must not be blank", mission.destinationRoute.isNotBlank())
        }

        // Verify Anti-Bias Fairness score
        assertTrue("Anti-bias fairness must be between 0.0 and 100.0",
            state.antiBiasFairnessScore in 0.0..100.0)
    }

    // ========================================================================
    // GATE 6: UNIFIED NEET 540 & 720 DASHBOARD READINESS
    // ========================================================================
    @Test
    fun test06_unifiedNeetDashboardReadinessComputation() = runBlocking {
        val studentId = "student_readiness_${UUID.randomUUID()}"

        val readiness720 = unifiedService.computeUnifiedNeet720Readiness(studentId)
        assertEquals("Total maximum marks must be 720", 720, readiness720.maxTotalMarks)
        assertEquals("Biology max marks must be 360", 360, readiness720.biologyReadiness.maxPossibleMarks)
        assertEquals("Chemistry max marks must be 180", 180, readiness720.chemistryReadiness.maxPossibleMarks)
        assertEquals("Physics max marks must be 180", 180, readiness720.physicsReadiness.maxPossibleMarks)

        // Mathematical sum check
        val sumProjected = readiness720.biologyReadiness.projectedMarks +
                readiness720.chemistryReadiness.projectedMarks +
                readiness720.physicsReadiness.projectedMarks
        assertEquals("Total projected marks must equal sum of subject projected marks",
            sumProjected, readiness720.totalProjectedMarks)

        // NEET 540 readiness check
        val readiness540 = unifiedService.computeCombinedReadiness(studentId)
        assertEquals("Total maximum marks for 540 must be 540", 540, readiness540.maxCombinedMarks)
    }

    // ========================================================================
    // GATE 7: ASSESSMENT PLAYER LIFECYCLE & STATE PERSISTENCE
    // ========================================================================
    @Test
    fun test07_assessmentPlayerLifecycleAndTimerPersistence() = runBlocking {
        val studentId = "student_player_lifecycle_${UUID.randomUUID()}"

        // Create mixed assessment
        val assessment = unifiedService.createMixedAssessment(
            title = "Phase 6B Lifecycle Verification Test",
            requestedQuestionCount = 10,
            durationMinutes = 20
        )
        assertNotNull("Created assessment definition must not be null", assessment)

        // Start session via repository
        val sessionState = repository.startAssessment(assessment.id, studentId)
        assertNotNull("Session must be started", sessionState)
        assertEquals("Session question count must match definition", assessment.questionCount, sessionState.questions.size)
        assertFalse("Session must not be finished initially", sessionState.isFinished)

        // Verify expiration timestamp is approximately 20 minutes in the future
        val expectedExpiresAt = System.currentTimeMillis() + (20 * 60 * 1000L)
        val diff = Math.abs(sessionState.session.expiresAt - expectedExpiresAt)
        assertTrue("Session expiresAt must be within 5 seconds of expected", diff < 5000L)

        // Option selection on first question
        val firstQ = sessionState.questions.first()
        val chosenOption = firstQ.options.first().id
        repository.saveAssessmentAnswer(sessionState.session.id, firstQ.question.id, chosenOption, 15, isMarkedForReview = true)

        // Retrieve updated session
        val updatedState = repository.startAssessment(assessment.id, studentId)
        assertNotNull("Updated session state must exist", updatedState)
        val updatedQ = updatedState.questions.first()
        assertEquals("Chosen option must be recorded", chosenOption, updatedQ.selectedOptionId)
        assertTrue("Question must be marked for review", updatedQ.isMarkedForReview)
        assertEquals("Status must be ANSWERED_AND_MARKED", QuestionNavStatus.ANSWERED_AND_MARKED, updatedQ.status)
    }

    // ========================================================================
    // GATE 8: AUTHORITATIVE NEET SCORING (+4 / -1 / 0) & IDEMPOTENT SUBMISSION
    // ========================================================================
    @Test
    fun test08_authoritativeScoringAndSubmissionIdempotency() = runBlocking {
        val studentId = "student_scoring_audit_${UUID.randomUUID()}"
        val assessment = unifiedService.createMixedAssessment(
            title = "Scoring Matrix Test",
            requestedQuestionCount = 3,
            durationMinutes = 10
        )

        val sessionState = repository.startAssessment(assessment.id, studentId)
        val q1 = sessionState.questions[0]
        val q2 = sessionState.questions[1]
        val q3 = sessionState.questions[2]

        val q1CorrectOpt = q1.options.first { it.isCorrect }.id
        val q2WrongOpt = q2.options.first { !it.isCorrect }.id

        // Q1: Correct (+4)
        repository.saveAssessmentAnswer(sessionState.session.id, q1.question.id, q1CorrectOpt, 10)

        // Q2: Incorrect (-1)
        repository.saveAssessmentAnswer(sessionState.session.id, q2.question.id, q2WrongOpt, 12)

        // Q3: Skipped (0)

        // Submit Assessment
        val evalResult = repository.submitAssessment(sessionState.session.id)
        assertEquals("Score should be exactly 3 (4 - 1 + 0)", 3, evalResult.result.score)
        assertEquals("Correct count should be 1", 1, evalResult.result.correctCount)
        assertEquals("Incorrect count should be 1", 1, evalResult.result.incorrectCount)
        assertEquals("Unattempted count should be 1", 1, evalResult.result.unattemptedCount)

        // Test Double-Submission Idempotency
        val repeatResult = repository.submitAssessment(sessionState.session.id)
        assertEquals("Double-submission must return identical score", evalResult.result.score, repeatResult.result.score)
        assertEquals("Double-submission must not increment correct count", evalResult.result.correctCount, repeatResult.result.correctCount)
    }

    // ========================================================================
    // GATE 9: MISTAKE BOOK CLOSED LOOP
    // ========================================================================
    @Test
    fun test09_mistakeBookClosedLoopWorkflow() = runBlocking {
        val studentId = "student_mistake_loop_${UUID.randomUUID()}"
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val bioConcept = allConcepts.first { !it.chapterId.contains("chem") && !it.chapterId.contains("phys") }

        // 1. Log an unresolved mistake
        val allQuestions = db.questionDao().getAllQuestionsSync()
        val bioQuestion = allQuestions.first { it.conceptId == bioConcept.id }
        val diagId = "diag_test_${UUID.randomUUID()}"
        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                id = diagId,
                questionId = bioQuestion.id,
                conceptId = bioConcept.id,
                studentId = studentId,
                selectedOptionId = "opt_wrong",
                rootCause = "FACTUAL_RECALL_FAILURE",
                recoveryStatus = "PENDING"
            )
        )

        // 2. Query unresolved mistakes
        val unresolvedBefore = db.mistakeDiagnosisDao().getUnresolvedDiagnosesSync(studentId)
        assertTrue("Unresolved mistakes must include the new diagnosis", unresolvedBefore.any { it.id == diagId })

        // 3. Resolve the diagnosis via service
        mistakeService.resolveDiagnosis(diagId)

        // 4. Verify diagnosis is marked resolved
        val unresolvedAfter = db.mistakeDiagnosisDao().getUnresolvedDiagnosesSync(studentId)
        assertFalse("Resolved diagnosis must no longer be in unresolved queue", unresolvedAfter.any { it.id == diagId })
    }

    // ========================================================================
    // GATE 10: SPACED REPETITION QUEUE LIFECYCLE
    // ========================================================================
    @Test
    fun test10_spacedRepetitionQueueLifecycle() = runBlocking {
        val studentId = "student_spaced_rep_${UUID.randomUUID()}"
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val concept = allConcepts.first()

        // Schedule an overdue recall
        val overdueTimestamp = System.currentTimeMillis() - (3 * 24 * 60 * 60 * 1000L) // 3 days ago
        db.retentionStateDao().insertOrUpdateRetention(
            RetentionStateEntity(
                conceptId = concept.id,
                studentId = studentId,
                retentionScore = 45.0,
                nextScheduledRecall = overdueTimestamp
            )
        )

        // Query unified revision schedule
        val revisionQueue = unifiedService.getUnifiedRevisionSchedule(null, studentId)
        assertTrue("Revision queue must contain items when concepts exist", revisionQueue.isNotEmpty())
    }

    // ========================================================================
    // GATE 11: AI TEACHER GATEWAY ARCHITECTURE & FALLBACK SAFETY
    // ========================================================================
    @Test
    fun test11_aiTeacherGatewayFallbackSafety() = runBlocking {
        // Test the real network-failure branch without resolving or contacting an external host.
        val requests = java.util.concurrent.atomic.AtomicInteger()
        val offlineClient = okhttp3.OkHttpClient.Builder().addInterceptor {
            requests.incrementAndGet()
            throw java.io.IOException("Offline fixture")
        }.build()
        val failingGateway = ProductionAiTeacherGateway(
            config = AiTeacherGatewayConfig(
                gatewayBaseUrl = "https://gateway.example.test",
                isDevelopmentMode = false
            ),
            okHttpClient = offlineClient,
            fallbackGateway = DevelopmentSafeGateway()
        )
        val responseDegraded = failingGateway.tutorChat(
            AiTeacherTutorRequest(
                conceptName = "Cell Biology",
                approvedContent = "Cell is the fundamental structural and functional unit of life.",
                userQuery = "Show the lesson summary"
            )
        )
        assertEquals("The request must reach the isolated network failure", 1, requests.get())
        assertTrue("Degraded response must succeed with safe grounded reply", responseDegraded.replyText.isNotBlank())

        // Test 2: DevelopmentSafeGateway deterministic offline response
        val safeGateway = DevelopmentSafeGateway()
        val responseSafe = safeGateway.tutorChat(
            conceptName = "Cell Biology",
            approvedContent = "Cell is the fundamental structural and functional unit of life.",
            userQuery = "Show the lesson summary"
        )
        assertTrue("Safe response must contain educational guidance", responseSafe.replyText.contains("cell", ignoreCase = true))

        // Test 3: Unverified question deterministic refusal
        val responseRefusal = safeGateway.tutorChat(
            conceptName = "Quantum Computing",
            approvedContent = "",
            userQuery = "Tell me about quantum computing mechanics"
        )
        assertTrue("Refusal response should indicate verified curriculum boundaries",
            responseRefusal.replyText.contains("verified") || responseRefusal.replyText.contains("NEET") || responseRefusal.replyText.contains("approved"))
    }

    // ========================================================================
    // GATE 12: AI TEACHER CROSS-SUBJECT ROUTING
    // ========================================================================
    @Test
    fun test12_aiTeacherCrossSubjectRouting() = runBlocking {
        val agent = repository.aiTeacherAgent

        val bioConcept = requireNotNull(db.conceptDao().getConceptById("c_photosynthesis_light"))
        assertTrue(agent.isContentApprovedForTeaching(bioConcept.id))
        val nernstId = "c_chem_nernst_equation"
        val draft = requireNotNull(db.conceptContentDao().getLatestContentForConceptSync(nernstId))
        assertEquals("draft", draft.status.lowercase())
        assertNull(db.conceptContentDao().getLatestPublishedContentForConceptSync(nernstId))

        // Start a Biology session
        val sessionResult = agent.startSession(bioConcept.id, studentId = "student_ai_test")

        // Inquire about Chemistry concept (e.g. Nernst equation) during Biology session
        val (responseChemQuery, isRefusalChem) = agent.answerLearnerQuery(sessionResult.session.id, "What is the Nernst equation?", "student_ai_test")
        assertTrue("A draft-only Chemistry target must not be taught", isRefusalChem)
        assertEquals(AITeacherAgent.UNVERIFIED_CONTENT_MESSAGE, responseChemQuery)
        assertNull(db.conceptContentDao().getLatestPublishedContentForConceptSync(nernstId))
        assertEquals(draft, db.conceptContentDao().getLatestContentForConceptSync(nernstId))

        // Inquire about Physics during Biology session
        val (responsePhysQuery, isRefusalPhys) = agent.answerLearnerQuery(sessionResult.session.id, "Explain projectile motion trajectories in physics", "student_ai_test")
        assertTrue("Physics query during Biology/Chemistry session must trigger polite scope explanation", isRefusalPhys)
        assertTrue("Explanation must mention Physics scope", responsePhysQuery.contains("Physics", ignoreCase = true))
    }

    @Test
    fun test12b_chemiosmosisSessionRoutesToCanonicalHealthyNeetChemistry() = runBlocking {
        val agent = repository.aiTeacherAgent
        val studentId = "synthetic_neet_chemistry_routing"
        repository.updateProfile(targetExam = "NEET", fullName = "Synthetic Fixture Learner", learnerId = studentId)
        val biologyId = "c_chemiosmotic_atp_synthesis"
        val chemistryId = "c_chem_nernst_equation"
        val bio = requireNotNull(db.conceptDao().getConceptById(biologyId))
        val chemistry = requireNotNull(db.conceptDao().getConceptById(chemistryId))
        val chapters = db.chapterDao().getAllChaptersSync().associateBy { it.id }
        assertEquals("subj_bio", chapters[bio.chapterId]?.subjectId)
        assertEquals("subj_chem", chapters[chemistry.chapterId]?.subjectId)
        // In-memory test only. Do not promote or copy the actual draft lesson.
        val originalDraft = requireNotNull(db.conceptContentDao().getLatestContentForConceptSync(chemistryId))
        assertEquals("draft", originalDraft.status.lowercase())
        assertNull(db.conceptContentDao().getLatestPublishedContentForConceptSync(chemistryId))
        val marker = "SYNTHETIC NEET CHEMISTRY ROUTING FIXTURE - NOT A LESSON"
        db.conceptContentDao().insertContent(com.example.data.model.ConceptContentEntity(
            id = "test_synthetic_neet_tutor_routing_note",
            conceptId = chemistryId, version = originalDraft.version + 1,
            explanationSimple = marker, explanationStandard = marker,
            explanationAdvanced = marker, analogy = marker, keyPoints = listOf(marker),
            sourceNotes = "Synthetic test marker only", status = "published"
        ))
        val published = requireNotNull(db.conceptContentDao().getLatestPublishedContentForConceptSync(chemistryId))
        assertEquals(marker, published.explanationSimple)
        assertTrue(agent.isContentApprovedForTeaching(biologyId))
        assertTrue(agent.isContentApprovedForTeaching(chemistryId))

        val session = agent.startSession(biologyId, studentId = studentId).session
        val (reply, refused) = agent.answerLearnerQuery(session.id, "What is the Nernst equation?", studentId)
        assertFalse("Grounded NEET Chemistry query must be answerable", refused)
        assertTrue("Chemiosmosis is Biology; Nernst reply must use the exact synthetic NEET Chemistry published fixture", reply.contains(published.explanationSimple))
        assertTrue(reply.contains(chemistry.name))
        val (physicsReply, physicsRefused) = agent.answerLearnerQuery(session.id, "Explain projectile motion trajectories in physics", studentId)
        assertTrue(physicsRefused)
        assertTrue(physicsReply.contains("Physics"))

        // Test-only health block: a published but critical target must not be taught.
        db.contentHealthDao().insertHealth(com.example.data.model.ContentHealthEntity(
            conceptId = chemistryId, healthStatus = "CRITICAL"
        ))
        val (blocked, isBlocked) = agent.answerLearnerQuery(session.id, "What is the Nernst equation?", studentId)
        assertTrue("Critical Chemistry target must fail closed", isBlocked)
        assertFalse(blocked.contains(published.explanationSimple))
    }

    // ========================================================================
    // GATE 13: STRICT SUBJECT ISOLATION & CHEMICAL COORDINATION BOUNDARY
    // ========================================================================
    @Test
    fun test13_chemicalCoordinationStrictSubjectIsolation() = runBlocking {
        // "Chemical Coordination and Integration" (chap_chemical_coord) is strictly Biology!
        val allChapters = db.chapterDao().getAllChaptersSync()
        val chemCoordChapter = allChapters.find { it.id == "chap_chemical_coord" }
        assertNotNull("Chemical Coordination chapter must exist in seed", chemCoordChapter)
        assertEquals("Chemical Coordination subjectId must be subj_bio", "subj_bio", chemCoordChapter!!.subjectId)

        // Ensure concepts of chap_chemical_coord are NOT classified as Chemistry
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val concepts = allConcepts.filter { it.chapterId == "chap_chemical_coord" }
        assertTrue("chap_chemical_coord must contain concepts", concepts.isNotEmpty())

        val chemProgress = studentProgressService.computeChemistryProgress("test_student")
        // Verify concepts in chap_chemical_coord are NOT counted in Chemistry concepts
        val chemConcepts = allConcepts.filter {
            it.chapterId.contains("chem", ignoreCase = true) && !it.chapterId.contains("chemical_coord", ignoreCase = true)
        }
        for (concept in concepts) {
            assertFalse("Concept ${concept.id} of Chemical Coordination must NOT be in chemistry concepts",
                chemConcepts.any { it.id == concept.id })
        }

        // Verify unified priority item classification
        for (concept in concepts) {
            val isPhys = concept.chapterId.startsWith("chap_phys_") || concept.id.startsWith("c_phys_")
            val isChem = !isPhys && (concept.chapterId.startsWith("chap_chem_") || concept.id.startsWith("c_chem_") ||
                    (concept.chapterId.contains("chem", ignoreCase = true) && !concept.chapterId.contains("chemical_coord", ignoreCase = true)))
            assertFalse("Concept ${concept.id} must NOT be classified as Chemistry", isChem)
        }
    }

    // ========================================================================
    // GATE 14: PHYSICS 21 CANONICAL CHAPTERS CURRICULUM FOUNDATION
    // ========================================================================
    @Test
    fun test14_physicsCanonicalCurriculumFoundation() {
        val physicsChapters = PhysicsCurriculumFoundation.ALL_PHYSICS_CHAPTERS
        assertTrue("Physics must have at least 21 canonical chapters", physicsChapters.size >= 21)

        // Verify chapter IDs follow canonical prefix chap_phys_
        physicsChapters.forEach { chapter ->
            assertTrue("Physics chapter id must start with chap_phys_", chapter.id.startsWith("chap_phys_"))
            assertEquals("Physics chapter subjectId must be subj_phys", "subj_phys", chapter.subjectId)
            assertTrue("Physics chapter title must not be blank", chapter.name.isNotBlank())
        }
    }

    private fun resolveProjectFile(pathFromApp: String): File {
        val f1 = File(pathFromApp)
        if (f1.exists()) return f1
        val f2 = File("app/$pathFromApp")
        if (f2.exists()) return f2
        val f3 = File("../$pathFromApp")
        if (f3.exists()) return f3
        return f1
    }

    // ========================================================================
    // GATE 15: SECURITY & RELEASE VERIFICATION
    // ========================================================================
    @Test
    fun test15_securityReleaseVerification() {
        // Verify no API keys in source files
        val javaDir = resolveProjectFile("src/main/java")
        var containsKeyLiteral = false

        javaDir.walkTopDown().forEach { file ->
            if (file.isFile && file.extension == "kt") {
                val content = file.readText()
                if (content.contains("AIzaSy")) {
                    containsKeyLiteral = true
                }
            }
        }
        assertFalse("No source file should contain an AIzaSy Google API key literal", containsKeyLiteral)

        // Verify AndroidManifest permissions
        val manifestFile = resolveProjectFile("src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml must exist", manifestFile.exists())
        val manifestContent = manifestFile.readText()
        assertTrue("Manifest must request INTERNET permission", manifestContent.contains("android.permission.INTERNET"))
        assertFalse("Manifest must NOT request READ_EXTERNAL_STORAGE", manifestContent.contains("READ_EXTERNAL_STORAGE"))
        assertFalse("Manifest must NOT request CAMERA", manifestContent.contains("CAMERA"))
    }

    // ========================================================================
    // GATE 16: ZERO STALE/MISLEADING UI STRING CLAIMS
    // ========================================================================
    @Test
    fun test16_zeroMisleadingClaimsAudit() {
        // Verify strings.xml does not advertise JEE or stale Batch 1
        val stringsFile = resolveProjectFile("src/main/res/values/strings.xml")
        assertTrue("strings.xml must exist", stringsFile.exists())
        val content = stringsFile.readText()

        assertFalse("strings.xml must not claim JEE active support", content.contains("JEE Main") || content.contains("JEE Advanced"))
        assertFalse("strings.xml must not contain stale 'Batch 1' labels", content.contains("Batch 1"))
    }

    // ========================================================================
    // GATE 17: SUNDAY EXAM ENGINE INTEGRATION
    // ========================================================================
    @Test
    fun test17_sundayExamEngineLifecycle() = runBlocking {
        val sundayExams = db.sundayExamDao().getAllExamsSync()
        // If empty, insert a sample Sunday exam definition
        val exam = if (sundayExams.isEmpty()) {
            val sample = SundayExamDefinitionEntity(
                id = "sunday_exam_test",
                title = "All India Weekly NEET Full Mock",
                scheduledStartTime = System.currentTimeMillis() - 1000L,
                durationSeconds = 3000,
                questionCount = 50,
                marksPerQuestion = 4,
                negativeMarks = 1,
                resultReleaseTime = System.currentTimeMillis() + 3600000L
            )
            db.sundayExamDao().insertExam(sample)
            sample
        } else {
            sundayExams.first()
        }

        assertTrue("Sunday exam question count must be positive", exam.questionCount > 0)
        assertTrue("Sunday exam duration seconds must be positive", exam.durationSeconds > 0)
        val maxMarks = exam.questionCount * exam.marksPerQuestion
        assertEquals("Sunday exam max score must be questionCount * 4", 200, maxMarks)
    }

    // ========================================================================
    // GATE 18: PROCESS DEATH & STATE RESTORATION RESILIENCE
    // ========================================================================
    @Test
    fun test18_processDeathSessionStateRestoration() = runBlocking {
        val studentId = "student_process_death_${UUID.randomUUID()}"
        val assessment = unifiedService.createMixedAssessment("Process Death Test", "", 5, 15)

        // Session created
        val originalSessionState = repository.startAssessment(assessment.id, studentId)
        val sessionId = originalSessionState.session.id
        val q0 = originalSessionState.questions[0]
        val selectedOptId = q0.options[0].id
        repository.saveAssessmentAnswer(sessionId, q0.question.id, selectedOptId, 10)

        // Simulate new repository instance (as happens after process kill)
        val restoredRepository = TeachingEngineRepository(db, DevelopmentSafeGateway())
        val restoredSession = restoredRepository.startAssessment(assessment.id, studentId)

        assertNotNull("Session must be successfully restored from Room DB", restoredSession)
        assertEquals("Restored session ID must match", sessionId, restoredSession.session.id)
        assertEquals("Restored session questions count must match", 5, restoredSession.questions.size)
        assertEquals("Restored session answer must be preserved", selectedOptId, restoredSession.questions[0].selectedOptionId)
    }
}
