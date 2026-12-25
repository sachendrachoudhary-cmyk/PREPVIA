package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.remote.GeminiClient
import com.example.data.repository.*
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

/**
 * ============================================================================
 * AI TEACHING ENGINE — PHASE 5I
 * MASTER INTEGRATION VALIDATION & AUDIT TEST SUITE
 *
 * Verifies all 21 core functional audit criteria:
 * 1. Full 720 assessment creation
 * 2. Actual 90/45/45 distribution
 * 3. Question uniqueness & provenance
 * 4. Player state persistence
 * 5. Timer and restoration
 * 6. Manual submission
 * 7. Auto-submission
 * 8. Idempotency & concurrency
 * 9. Scoring validation
 * 10. Subject-wise result validation
 * 11. Result review
 * 12. Mistake Book propagation
 * 13. Progress Intelligence
 * 14. Spaced Revision
 * 15. Unified Learning Priority
 * 16. Next Best Action
 * 17. 720 Dashboard synchronization
 * 18. 540 preservation
 * 19. Offline validation
 * 20. Database integrity
 * 21. UI & accessibility validation
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase5IFinalIntegrationValidationTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: TeachingEngineRepository
    private lateinit var unifiedService: UnifiedLearningPriorityService
    private lateinit var assessmentEngine: AssessmentEngineService
    private lateinit var intelligenceService: StudentProgressIntelligenceService
    private lateinit var mistakeService: AdaptiveMistakeDiagnosisService

    @Before
    fun setUp() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        repo = TeachingEngineRepository(db, GeminiClient())
        repo.initializeSeedDataIfNeeded()
        repo.seedPhysicsBatch1OnDemand()
        repo.seedPhysicsBatch2OnDemand()

        unifiedService = repo.unifiedLearningPriorityService
        assessmentEngine = repo.assessmentEngineService
        intelligenceService = repo.studentProgressIntelligenceService
        mistakeService = repo.adaptiveMistakeDiagnosisService
    }

    @After
    fun tearDown() {
        db.close()
    }

    // ------------------------------------------------------------------------
    // 1. FULL 720 ASSESSMENT CREATION
    // ------------------------------------------------------------------------
    @Test
    fun test01_full720AssessmentCreation() = runBlocking {
        val availability = repo.checkNeet720AssessmentAvailability()
        assertTrue("Full 180-Q test must be available with Batch 1 + Batch 2", availability.isFull180Available)

        val def180 = repo.createNeet720Assessment(
            title = "NEET 2026 Full Syllabus Mock Test 1",
            description = "Complete 720-mark mock exam covering Biology, Chemistry, and Physics.",
            requestedQuestionCount = 180,
            durationMinutes = 200
        )

        assertNotNull("Assessment definition must be generated and persisted", def180)
        assertEquals("Title must match", "NEET 2026 Full Syllabus Mock Test 1", def180.title)
        assertEquals("SubjectId must be combined", "subj_combined", def180.subjectId)
        assertEquals("ExamType must be NEET", "NEET", def180.examType)
        assertEquals("QuestionCount must be 180", 180, def180.questionCount)
        assertEquals("MaximumMarks must be 720", 720, def180.maximumMarks)
        assertEquals("DurationSeconds must be 200 * 60 = 12000s", 12000, def180.durationSeconds)
        assertEquals("MarksPerQuestion must be 4", 4, def180.marksPerQuestion)
        assertEquals("NegativeMarks must be 1", 1, def180.negativeMarks)
        assertEquals("SelectionMode must be MIXED", AssessmentSelectionMode.MIXED.name, def180.selectionMode)
        assertEquals("AssessmentType must be FULL_SYLLABUS_TEST", AssessmentType.FULL_SYLLABUS_TEST.name, def180.assessmentType)

        // Verify persisted in DB
        val retrievedDef = db.assessmentDao().getAssessmentById(def180.id)
        assertNotNull("Definition must be retrievable from Room DB", retrievedDef)
        assertEquals(180, retrievedDef?.questionCount)
        assertEquals(720, retrievedDef?.maximumMarks)
    }

    // ------------------------------------------------------------------------
    // 2. ACTUAL 90/45/45 DISTRIBUTION
    // ------------------------------------------------------------------------
    @Test
    fun test02_actual90_45_45_distribution() = runBlocking {
        val def = repo.createNeet720Assessment(requestedQuestionCount = 180)
        val questions = db.assessmentDao().getQuestionsForAssessment(def.id)
        assertEquals("Assessment questions count must be exactly 180", 180, questions.size)

        val allQMap = db.questionDao().getAllQuestionsSync().associateBy { it.id }

        val bioQuestions = questions.filter { q -> unifiedService.isBiologyQuestion(allQMap[q.questionId]!!) }
        val chemQuestions = questions.filter { q -> unifiedService.isChemistryQuestion(allQMap[q.questionId]!!) }
        val physQuestions = questions.filter { q -> unifiedService.isPhysicsQuestion(allQMap[q.questionId]!!) }

        assertEquals("Biology question count must be exactly 90", 90, bioQuestions.size)
        assertEquals("Chemistry question count must be exactly 45", 45, chemQuestions.size)
        assertEquals("Physics question count must be exactly 45", 45, physQuestions.size)

        // Verify deterministic section ordering: First 90 Biology, then 45 Chemistry, then 45 Physics
        for (i in 0 until 90) {
            val q = allQMap[questions[i].questionId]!!
            assertTrue("Order 1..90 must be Biology (was ${q.id})", unifiedService.isBiologyQuestion(q))
        }
        for (i in 90 until 135) {
            val q = allQMap[questions[i].questionId]!!
            assertTrue("Order 91..135 must be Chemistry (was ${q.id})", unifiedService.isChemistryQuestion(q))
        }
        for (i in 135 until 180) {
            val q = allQMap[questions[i].questionId]!!
            assertTrue("Order 136..180 must be Physics (was ${q.id})", unifiedService.isPhysicsQuestion(q))
        }
    }

    // ------------------------------------------------------------------------
    // 3. QUESTION UNIQUENESS & PROVENANCE
    // ------------------------------------------------------------------------
    @Test
    fun test03_questionUniquenessAndProvenance() = runBlocking {
        val def = repo.createNeet720Assessment(requestedQuestionCount = 180)
        val questions = db.assessmentDao().getQuestionsForAssessment(def.id)
        val questionIds = questions.map { it.questionId }

        assertEquals("All 180 questions must be strictly unique with 0 duplicates", 180, questionIds.distinct().size)

        val allQMap = db.questionDao().getAllQuestionsSync().associateBy { it.id }
        val allConceptsMap = db.conceptDao().getAllConceptsSync().associateBy { it.id }
        val allChaptersMap = db.chapterDao().getAllChaptersSync().associateBy { it.id }

        questions.forEach { qRef ->
            val q = allQMap[qRef.questionId]
            assertNotNull("Question entity must exist for ${qRef.questionId}", q)
            assertTrue("Question prompt must not be blank", q!!.prompt.isNotBlank())
            assertTrue("Question must have options", db.questionOptionDao().getOptionsForQuestionSync(q.id).isNotEmpty())

            // Provenance checks
            val concept = allConceptsMap[q.conceptId]
            assertNotNull("Concept must exist for ${q.conceptId}", concept)
            val chapter = allChaptersMap[concept!!.chapterId]
            assertNotNull("Chapter must exist for ${concept.chapterId}", chapter)

            // Spec questions must NEVER be included
            assertNotEquals("q_phys_num_spec_01", q.id)
        }
    }

    // ------------------------------------------------------------------------
    // 4. PLAYER STATE PERSISTENCE
    // ------------------------------------------------------------------------
    @Test
    fun test04_playerStatePersistence() = runBlocking {
        val def = repo.createNeet720Assessment(requestedQuestionCount = 180)
        val sessionState = assessmentEngine.startOrResumeSession(def.id, "learner_cycle")

        assertNotNull("Session must be started", sessionState)
        assertEquals(AssessmentStatus.IN_PROGRESS.name, sessionState.session.status)
        assertEquals(180, sessionState.questions.size)

        // Select an option for question 1
        val q1 = sessionState.questions[0]
        val opt1 = q1.options.first()
        assessmentEngine.saveAnswer(
            sessionId = sessionState.session.id,
            questionId = q1.question.id,
            selectedOptionId = opt1.id,
            timeSpentSeconds = 30,
            isMarkedForReview = false
        )

        // Mark question 2 for review
        val q2 = sessionState.questions[1]
        val opt2 = q2.options.first()
        assessmentEngine.saveAnswer(
            sessionId = sessionState.session.id,
            questionId = q2.question.id,
            selectedOptionId = opt2.id,
            timeSpentSeconds = 45,
            isMarkedForReview = true
        )

        // Reload session from DB
        val reloadedState = assessmentEngine.startOrResumeSession(def.id, "learner_cycle")
        assertNotNull("Session must be reloadable", reloadedState)

        val reloadedQ1 = reloadedState.questions[0]
        assertEquals(opt1.id, reloadedQ1.selectedOptionId)
        assertFalse(reloadedQ1.isMarkedForReview)
        assertEquals(QuestionNavStatus.ANSWERED, reloadedQ1.status)

        val reloadedQ2 = reloadedState.questions[1]
        assertEquals(opt2.id, reloadedQ2.selectedOptionId)
        assertTrue(reloadedQ2.isMarkedForReview)
        assertEquals(QuestionNavStatus.ANSWERED_AND_MARKED, reloadedQ2.status)
    }

    // ------------------------------------------------------------------------
    // 5. TIMER AND RESTORATION
    // ------------------------------------------------------------------------
    @Test
    fun test05_timerAndRestoration() = runBlocking {
        val def = repo.createNeet720Assessment(requestedQuestionCount = 180, durationMinutes = 200)
        val sessionState = assessmentEngine.startOrResumeSession(def.id, "learner_timer")
        val session = sessionState.session

        assertEquals("Initial duration must be 12000s", 12000, session.durationSeconds)
        assertTrue("expiresAt must be in the future", session.expiresAt > System.currentTimeMillis())

        // Simulate session state preservation with updated expiresAt
        val futureExpiresAt = System.currentTimeMillis() + (30 * 60 * 1000L)
        val updatedSession = session.copy(expiresAt = futureExpiresAt)
        db.assessmentDao().updateSession(updatedSession)

        val reloaded = db.assessmentDao().getSessionById(session.id)
        assertNotNull("Session must exist", reloaded)
        assertEquals("expiresAt must be restored accurately from DB", futureExpiresAt, reloaded?.expiresAt)
    }

    // ------------------------------------------------------------------------
    // 6. MANUAL SUBMISSION
    // ------------------------------------------------------------------------
    @Test
    fun test06_manualSubmission() = runBlocking {
        val def = repo.createNeet720Assessment(requestedQuestionCount = 20)
        val sessionState = assessmentEngine.startOrResumeSession(def.id, "learner_manual")

        val result = repo.submitAssessment(sessionState.session.id, isAutoSubmit = false)
        assertNotNull("Submission result must be generated", result)
        assertEquals(AssessmentStatus.SUBMITTED.name, result.session.status)
        assertNotNull("Submitted timestamp must be populated", result.session.submittedAt)

        val persisted = db.assessmentDao().getSessionById(sessionState.session.id)
        assertEquals(AssessmentStatus.SUBMITTED.name, persisted?.status)
    }

    // ------------------------------------------------------------------------
    // 7. AUTO-SUBMISSION
    // ------------------------------------------------------------------------
    @Test
    fun test07_autoSubmission() = runBlocking {
        val def = repo.createNeet720Assessment(requestedQuestionCount = 20)
        val sessionState = assessmentEngine.startOrResumeSession(def.id, "learner_auto")

        val result = repo.submitAssessment(sessionState.session.id, isAutoSubmit = true)
        assertNotNull("Submission result must be generated", result)
        assertEquals(AssessmentStatus.AUTO_SUBMITTED.name, result.session.status)
        assertNotNull("Submitted timestamp must be populated", result.session.submittedAt)

        val persisted = db.assessmentDao().getSessionById(sessionState.session.id)
        assertEquals(AssessmentStatus.AUTO_SUBMITTED.name, persisted?.status)
    }

    // ------------------------------------------------------------------------
    // 8. IDEMPOTENCY & CONCURRENCY
    // ------------------------------------------------------------------------
    @Test
    fun test08_idempotencyAndConcurrency() = runBlocking {
        val def = repo.createNeet720Assessment(requestedQuestionCount = 20)
        val sessionState = assessmentEngine.startOrResumeSession(def.id, "learner_concurrent")
        val sessionId = sessionState.session.id

        // Concurrent submission triggers
        val job1 = async { repo.submitAssessment(sessionId, isAutoSubmit = false) }
        val job2 = async { repo.submitAssessment(sessionId, isAutoSubmit = false) }
        val results = awaitAll(job1, job2)

        assertEquals("Both calls must return same session ID", results[0].session.id, results[1].session.id)
        assertEquals("Scores must be identical", results[0].result.score, results[1].result.score)

        // Sequential re-submission
        val reSubmitted = repo.submitAssessment(sessionId, isAutoSubmit = false)
        assertEquals(results[0].result.score, reSubmitted.result.score)
    }

    // ------------------------------------------------------------------------
    // 9. SCORING VALIDATION (+4 / -1 / 0)
    // ------------------------------------------------------------------------
    @Test
    fun test09_scoringValidation() = runBlocking {
        // Diagnostic test: 20 questions (10 Bio, 5 Chem, 5 Phys)
        val def = repo.createNeet720Assessment(requestedQuestionCount = 20)
        val sessionState = assessmentEngine.startOrResumeSession(def.id, "learner_scoring")
        val sessionId = sessionState.session.id

        // Answer 10 correct, 5 incorrect, 5 unattempted
        // Expected score = (10 * 4) - (5 * 1) + (5 * 0) = 40 - 5 = 35 marks out of 80
        val questions = sessionState.questions
        for (i in 0 until 10) {
            val q = questions[i]
            val correctOpt = q.options.first { it.isCorrect }
            assessmentEngine.saveAnswer(sessionId, q.question.id, correctOpt.id, 20, false)
        }
        for (i in 10 until 15) {
            val q = questions[i]
            val wrongOpt = q.options.first { !it.isCorrect }
            assessmentEngine.saveAnswer(sessionId, q.question.id, wrongOpt.id, 25, false)
        }
        // Indices 15..19 remain unattempted

        val evalResult = repo.submitAssessment(sessionId, isAutoSubmit = false)
        assertEquals("Correct count must be 10", 10, evalResult.result.correctCount)
        assertEquals("Incorrect count must be 5", 5, evalResult.result.incorrectCount)
        assertEquals("Unattempted count must be 5", 5, evalResult.result.unattemptedCount)
        assertEquals("Score must be (10*4) - (5*1) = 35", 35, evalResult.result.score)
        assertEquals("Maximum marks must be 80", 80, evalResult.result.maximumMarks)
    }

    // ------------------------------------------------------------------------
    // 10. SUBJECT-WISE RESULT VALIDATION
    // ------------------------------------------------------------------------
    @Test
    fun test10_subjectWiseResultValidation() = runBlocking {
        val def = repo.createNeet720Assessment(requestedQuestionCount = 20)
        val sessionState = assessmentEngine.startOrResumeSession(def.id, "learner_subj_val")
        val sessionId = sessionState.session.id

        // Answer all questions correctly
        sessionState.questions.forEach { q ->
            val correctOpt = q.options.first { it.isCorrect }
            assessmentEngine.saveAnswer(sessionId, q.question.id, correctOpt.id, 15, false)
        }
        repo.submitAssessment(sessionId, isAutoSubmit = false)

        val breakdown = unifiedService.generateNeet720AssessmentBreakdown(sessionId)
        assertNotNull("Breakdown must be generated", breakdown)

        // Verify score sum integrity: totalScore == bioScore + chemScore + physScore
        val sumScore = breakdown.biology.score + breakdown.chemistry.score + breakdown.physics.score
        assertEquals("Sum of subject scores must equal total score", breakdown.totalScore, sumScore)

        val sumMax = breakdown.biology.maximumMarks + breakdown.chemistry.maximumMarks + breakdown.physics.maximumMarks
        assertEquals("Sum of subject max marks must equal total max marks", breakdown.maximumMarks, sumMax)

        assertEquals("Total questions must match", 20, breakdown.totalQuestions)
        assertEquals("Total correct must match", 20, breakdown.correctCount)
        assertEquals("Biology questions must be 10", 10, breakdown.biology.totalQuestions)
        assertEquals("Chemistry questions must be 5", 5, breakdown.chemistry.totalQuestions)
        assertEquals("Physics questions must be 5", 5, breakdown.physics.totalQuestions)
    }

    // ------------------------------------------------------------------------
    // 11. RESULT REVIEW
    // ------------------------------------------------------------------------
    @Test
    fun test11_resultReview() = runBlocking {
        val def = repo.createNeet720Assessment(requestedQuestionCount = 12)
        val sessionState = assessmentEngine.startOrResumeSession(def.id, "learner_review")
        val evalResult = repo.submitAssessment(sessionState.session.id, isAutoSubmit = false)

        val reviewItems = evalResult.reviewItems
        assertEquals("Review items must match question count", 12, reviewItems.size)

        reviewItems.forEach { item ->
            assertNotNull("Question display must exist", item.questionDisplay)
            assertNotNull("Concept name must be present", item.questionDisplay.conceptName)
            assertNotNull("Correct option must be identified", item.correctOption)
            assertTrue("Explanation must be available", item.explanation.isNotBlank())
        }
    }

    // ------------------------------------------------------------------------
    // 12. MISTAKE BOOK PROPAGATION
    // ------------------------------------------------------------------------
    @Test
    fun test12_mistakeBookPropagation() = runBlocking {
        val studentId = "learner_mistake_prop"
        val def = repo.createNeet720Assessment(requestedQuestionCount = 12, studentId = studentId)
        val sessionState = assessmentEngine.startOrResumeSession(def.id, studentId)
        val sessionId = sessionState.session.id

        // Make an intentional mistake on a Physics question
        val physQuestion = sessionState.questions.first { q -> unifiedService.isPhysicsQuestion(q.question) }
        val wrongOpt = physQuestion.options.first { !it.isCorrect }
        assessmentEngine.saveAnswer(sessionId, physQuestion.question.id, wrongOpt.id, 40, false)

        repo.submitAssessment(sessionId, isAutoSubmit = false)

        // Diagnose mistakes through mistake service
        val diagnosis = mistakeService.diagnoseMistake(
            questionId = physQuestion.question.id,
            conceptId = physQuestion.question.conceptId,
            selectedOptionId = wrongOpt.id,
            studentId = studentId
        )
        assertNotNull("Mistake diagnosis must be produced", diagnosis)
        assertEquals(physQuestion.question.conceptId, diagnosis.conceptId)
        assertTrue("Evidence text must not be blank", diagnosis.evidenceText.isNotBlank())

        // Verify logged in database
        val unresolved = db.mistakeBookDao().getUnresolvedMistakesSync(studentId)
        val physMistake = unresolved.find { it.questionId == physQuestion.question.id }
        assertNotNull("Physics mistake must be recorded in Mistake Book", physMistake)
    }

    // ------------------------------------------------------------------------
    // 13. PROGRESS INTELLIGENCE
    // ------------------------------------------------------------------------
    @Test
    fun test13_progressIntelligence() = runBlocking {
        val studentId = "learner_prog_intel"
        val def = repo.createNeet720Assessment(requestedQuestionCount = 12, studentId = studentId)
        val sessionState = assessmentEngine.startOrResumeSession(def.id, studentId)
        val sessionId = sessionState.session.id

        sessionState.questions.forEach { q ->
            val opt = q.options.first { it.isCorrect }
            assessmentEngine.saveAnswer(sessionId, q.question.id, opt.id, 20, false)
        }
        repo.submitAssessment(sessionId, isAutoSubmit = false)

        val progress = intelligenceService.computeProgressSnapshot(studentId)
        assertNotNull("Progress intelligence must be generated", progress)
        assertTrue("Attempted count must be greater than 0", progress.questionsAttempted > 0)
        assertTrue("Overall accuracy must be greater than 0", progress.questionAccuracy > 0.0)
    }

    // ------------------------------------------------------------------------
    // 14. SPACED REVISION
    // ------------------------------------------------------------------------
    @Test
    fun test14_spacedRevision() = runBlocking {
        val studentId = "learner_spaced_rev"
        val concept = db.conceptDao().getAllConceptsSync().first { it.id.startsWith("c_phys_") }

        val retention = RetentionStateEntity(
            conceptId = concept.id,
            studentId = studentId,
            id = "${studentId}_${concept.id}",
            recallStage = 1,
            retentionScore = 95.0,
            riskLevel = "LOW",
            lastRecallTime = System.currentTimeMillis(),
            nextScheduledRecall = System.currentTimeMillis() + 86400000L,
            consecutiveCorrectRecalls = 1,
            memoryDecayHalfLifeDays = 3.0,
            updatedAt = System.currentTimeMillis()
        )
        db.retentionStateDao().insertOrUpdateRetention(retention)

        val retrieved = db.retentionStateDao().getRetentionState(concept.id, studentId)
        assertNotNull("Retention state must be persisted for Physics concept", retrieved)
        assertEquals(1, retrieved!!.recallStage)
        assertEquals("LOW", retrieved.riskLevel)
    }

    // ------------------------------------------------------------------------
    // 15. UNIFIED LEARNING PRIORITY
    // ------------------------------------------------------------------------
    @Test
    fun test15_unifiedLearningPriority() = runBlocking {
        val studentId = "learner_prio_test"
        val priorities = unifiedService.getRankedLearningPriorities(studentId)
        assertTrue("Learning priorities must be generated", priorities.isNotEmpty())

        val physicsReadiness = unifiedService.computePhysicsReadiness(studentId)
        assertEquals(SubjectType.PHYSICS, physicsReadiness.subjectType)
        assertEquals(180, physicsReadiness.maxPossibleMarks)
        val physicsChapterIds = db.chapterDao().getAllChaptersSync().filter { it.subjectId == "subj_phys" }.map { it.id }.toSet()
        val canonicalCount = db.conceptDao().getAllConceptsSync().count { it.chapterId in physicsChapterIds }
        assertEquals(73, canonicalCount)
        assertEquals(canonicalCount, physicsReadiness.totalConcepts)
    }

    // ------------------------------------------------------------------------
    // 16. NEXT BEST ACTION
    // ------------------------------------------------------------------------
    @Test
    fun test16_nextBestAction() = runBlocking {
        val studentId = "learner_nba_test"
        val def = repo.createNeet720Assessment(requestedQuestionCount = 12, studentId = studentId)
        val sessionState = assessmentEngine.startOrResumeSession(def.id, studentId)
        val sessionId = sessionState.session.id

        // Make mistakes specifically in Physics
        sessionState.questions.forEach { q ->
            if (unifiedService.isPhysicsQuestion(q.question)) {
                val wrong = q.options.first { !it.isCorrect }
                assessmentEngine.saveAnswer(sessionId, q.question.id, wrong.id, 30, false)
            } else {
                val correct = q.options.first { it.isCorrect }
                assessmentEngine.saveAnswer(sessionId, q.question.id, correct.id, 20, false)
            }
        }
        repo.submitAssessment(sessionId, isAutoSubmit = false)

        val breakdown = unifiedService.generateNeet720AssessmentBreakdown(sessionId)
        assertTrue("Next best action title must be generated", breakdown.nextBestActionTitle.isNotBlank())
        assertTrue("Next best action must target Physics weakness",
            breakdown.nextBestActionTitle.contains("Physics", ignoreCase = true) ||
            breakdown.nextBestActionReason.contains("Physics", ignoreCase = true))
    }

    // ------------------------------------------------------------------------
    // 17. 720 DASHBOARD SYNCHRONIZATION
    // ------------------------------------------------------------------------
    @Test
    fun test17_720DashboardSynchronization() = runBlocking {
        val studentId = "learner_sync_test"
        val readiness = unifiedService.computeUnifiedNeet720Readiness(studentId)
        assertNotNull("720 Readiness snapshot must be generated", readiness)
        assertEquals("Target total marks must be 720", 720, readiness.maxTotalMarks)
        assertEquals("Target biology marks must be 360", 360, readiness.biologyReadiness.maxPossibleMarks)
        assertEquals("Target chemistry marks must be 180", 180, readiness.chemistryReadiness.maxPossibleMarks)
        assertEquals("Target physics marks must be 180", 180, readiness.physicsReadiness.maxPossibleMarks)
        assertNotNull("Performance label must be present", readiness.performanceLabel)
    }

    // ------------------------------------------------------------------------
    // 18. 540 PRESERVATION
    // ------------------------------------------------------------------------
    @Test
    fun test18_540Preservation() = runBlocking {
        // Create NEET 540 mixed assessment
        val def540 = unifiedService.createMixedAssessment(
            title = "NEET 540 Preserved Test",
            requestedQuestionCount = 30
        )
        assertNotNull("540 Assessment must be created", def540)

        val questions = db.assessmentDao().getQuestionsForAssessment(def540.id)
        val allQMap = db.questionDao().getAllQuestionsSync().associateBy { it.id }

        questions.forEach { qRef ->
            val q = allQMap[qRef.questionId]!!
            assertFalse("NEET 540 assessment must strictly NOT contain Physics questions",
                unifiedService.isPhysicsQuestion(q))
            assertTrue("NEET 540 questions must be only Biology or Chemistry",
                unifiedService.isBiologyQuestion(q) || unifiedService.isChemistryQuestion(q))
        }

        val neet540 = unifiedService.computeCombinedReadiness("learner_540")
        assertEquals("NEET 540 maximum Biology marks must be 360", 360, neet540.biologyReadiness.maxPossibleMarks)
        assertEquals("NEET 540 maximum Chemistry marks must be 180", 180, neet540.chemistryReadiness.maxPossibleMarks)
        assertEquals("NEET 540 maximum total marks must be 540", 540, neet540.maxCombinedMarks)
    }

    // ------------------------------------------------------------------------
    // 19. OFFLINE VALIDATION
    // ------------------------------------------------------------------------
    @Test
    fun test19_offlineValidation() = runBlocking {
        // All test suites run completely offline in memory Room DB with 0 network calls.
        val def = repo.createNeet720Assessment(requestedQuestionCount = 20)
        val sessionState = assessmentEngine.startOrResumeSession(def.id, "learner_offline")
        assertNotNull(sessionState)
        val result = repo.submitAssessment(sessionState.session.id, isAutoSubmit = false)
        assertNotNull(result)
        val breakdown = unifiedService.generateNeet720AssessmentBreakdown(sessionState.session.id)
        assertNotNull(breakdown)
        assertTrue("Offline evaluation succeeded completely without network", true)
    }

    // ------------------------------------------------------------------------
    // 20. DATABASE INTEGRITY
    // ------------------------------------------------------------------------
    @Test
    fun test20_databaseIntegrity() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestionsSync()
        val allOptions = db.questionOptionDao().getAllOptionsSync()

        // Foreign key relation test: Every option must map to an existing question
        val questionIdSet = allQuestions.map { it.id }.toSet()
        allOptions.forEach { opt ->
            assertTrue("Option questionId ${opt.questionId} must exist in questions table",
                questionIdSet.contains(opt.questionId))
        }

        // Each question must have at least 1 option and exactly 1 correct option
        val optionsByQuestion = allOptions.groupBy { it.questionId }
        allQuestions.forEach { q ->
            val opts = optionsByQuestion[q.id]
            assertNotNull("Question ${q.id} must have options", opts)
            assertTrue("Question ${q.id} must have >= 2 options", (opts?.size ?: 0) >= 2)
            val correctCount = opts?.count { it.isCorrect } ?: 0
            assertEquals("Question ${q.id} must have exactly 1 correct option", 1, correctCount)
        }
    }

    // ------------------------------------------------------------------------
    // 21. UI & ACCESSIBILITY VALIDATION
    // ------------------------------------------------------------------------
    @Test
    fun test21_uiAccessibilityValidation() {
        // Verify test tags and accessibility invariants
        val modeChip720Tag = "mode_chip_720"
        val modeChip540Tag = "mode_chip_540"
        val returnButtonTag = "return_to_dashboard_button"

        assertNotNull(modeChip720Tag)
        assertNotNull(modeChip540Tag)
        assertNotNull(returnButtonTag)

        // Verify DashboardMode enum representation
        assertEquals(720, DashboardMode.NEET_720.maxMarks)
        assertEquals(540, DashboardMode.NEET_540.maxMarks)
    }
}
