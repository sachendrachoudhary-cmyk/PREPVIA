package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.repository.*
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase3D1AssessmentValidationTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: TeachingEngineRepository
    private lateinit var scoringService: AssessmentScoringService
    private lateinit var selectionService: AssessmentQuestionSelectionService
    private lateinit var assessmentEngineService: AssessmentEngineService
    private lateinit var masteryService: AdaptiveMasteryService
    private lateinit var mistakeDiagnosisService: AdaptiveMistakeDiagnosisService
    private lateinit var spacedRepService: AdaptiveSpacedRepetitionService

    @Before
    fun setup() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        repository = TeachingEngineRepository(db)
        repository.initializeSeedDataIfNeeded()

        val prereqService = AdaptivePrerequisiteService(db)
        spacedRepService = AdaptiveSpacedRepetitionService(db)
        masteryService = AdaptiveMasteryService(db)
        mistakeDiagnosisService = AdaptiveMistakeDiagnosisService(db, prereqService)
        scoringService = AssessmentScoringService()
        selectionService = AssessmentQuestionSelectionService(db)
        assessmentEngineService = AssessmentEngineService(
            db = db,
            scoringService = scoringService,
            questionSelectionService = selectionService,
            masteryService = masteryService,
            mistakeDiagnosisService = mistakeDiagnosisService,
            spacedRepetitionService = spacedRepService
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun test1_AssessmentCreationAndCatalog() = runBlocking {
        val def = repository.createAssessment(
            title = "Plant Physiology Comprehensive Drill",
            description = "High-yield NEET Biology assessment",
            subjectId = "BIOLOGY",
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM,
            chapterId = "chap_photosynthesis",
            questionCount = 10
        )

        assertNotNull(def)
        assertEquals("Plant Physiology Comprehensive Drill", def.title)
        assertEquals("BIOLOGY", def.subjectId)
        assertEquals("NEET", def.examType)
        assertTrue(def.questionCount > 0)
        assertEquals(def.questionCount * 4, def.maximumMarks)

        val questions = db.assessmentDao().getQuestionsForAssessment(def.id)
        assertEquals(def.questionCount, questions.size)
        // Verify no duplicate questions
        val uniqueQIds = questions.map { it.questionId }.toSet()
        assertEquals(questions.size, uniqueQIds.size)
    }

    @Test
    fun test2_SubjectAgnosticArchitecture() = runBlocking {
        // Test that definitions and sessions can represent other subjects (Physics, Chemistry, Math)
        val physicsDef = AssessmentDefinitionEntity(
            title = "Mechanics & Kinematics",
            description = "Physics Section Test",
            subjectId = "PHYSICS",
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            durationSeconds = 3600,
            questionCount = 45,
            marksPerQuestion = 4,
            negativeMarks = 1,
            maximumMarks = 180
        )
        db.assessmentDao().insertAssessment(physicsDef)

        val retrieved = db.assessmentDao().getAssessmentById(physicsDef.id)
        assertNotNull(retrieved)
        assertEquals("PHYSICS", retrieved?.subjectId)
        assertEquals(180, retrieved?.maximumMarks)
    }

    @Test
    fun test3_QuestionSelectionStrategies() = runBlocking {
        // 1. CURRICULUM
        val currQuestions = selectionService.selectQuestions(
            selectionMode = AssessmentSelectionMode.CURRICULUM,
            targetCount = 5
        )
        assertTrue("Curriculum should return questions", currQuestions.isNotEmpty())
        assertEquals(currQuestions.map { it.id }.toSet().size, currQuestions.size)

        // 2. PYQ
        val pyqQuestions = selectionService.selectQuestions(
            selectionMode = AssessmentSelectionMode.PYQ,
            targetCount = 5
        )
        for (q in pyqQuestions) {
            val mapping = db.pyqMappingDao().getPyqForQuestion(q.id)
            assertNotNull("PYQ selection must have mapping", mapping)
            assertTrue("PYQ mapping must be verified", mapping?.isVerified == true)
        }

        // 3. MIXED
        val mixedQuestions = selectionService.selectQuestions(
            selectionMode = AssessmentSelectionMode.MIXED,
            targetCount = 10
        )
        assertTrue("Mixed questions should return target count or total available", mixedQuestions.isNotEmpty())
    }

    @Test
    fun test10_OnlyPublishedQuestionsAreEligibleForStudentAssessments() = runBlocking {
        val biologyConcept = db.conceptDao().getAllConceptsSync()
            .firstOrNull { concept ->
                concept.chapterId == "chap_photosynthesis"
            }

        assertNotNull("A seeded Biology concept must exist", biologyConcept)
        val conceptId = biologyConcept!!.id

        val auditQuestions = listOf(
            QuestionEntity(
                id = "q_status_audit_published",
                conceptId = conceptId,
                prompt = "Publication audit published question",
                explanation = "Published test record",
                status = "published"
            ),
            QuestionEntity(
                id = "q_status_audit_verified",
                conceptId = conceptId,
                prompt = "Publication audit verified question",
                explanation = "Verified test record",
                status = "VERIFIED"
            ),
            QuestionEntity(
                id = "q_status_audit_draft",
                conceptId = conceptId,
                prompt = "Publication audit draft question",
                explanation = "Draft test record",
                status = "draft"
            ),
            QuestionEntity(
                id = "q_status_audit_rejected",
                conceptId = conceptId,
                prompt = "Publication audit rejected question",
                explanation = "Rejected test record",
                status = "rejected"
            )
        )

        val countBefore = selectionService.getAvailableQuestionsCount(
            selectionMode = AssessmentSelectionMode.CURRICULUM,
            subjectId = "BIOLOGY",
            conceptId = conceptId
        )

        db.questionDao().insertQuestions(auditQuestions)
        // In-memory synthetic records: complete all four status cases so status
        // (not absent MCQ options) distinguishes the valid published question.
        db.questionOptionDao().insertOptions(auditQuestions.flatMap { q ->
            ('A'..'D').map { label ->
                QuestionOptionEntity(id = "${q.id}_$label", questionId = q.id,
                    label = label.toString(), text = "Synthetic option $label", isCorrect = label == 'A')
            }
        })
        val incomplete = auditQuestions.first().copy(id = "q_status_audit_incomplete", prompt = "Incomplete published audit probe")
        db.questionDao().insertQuestion(incomplete)

        val countAfter = selectionService.getAvailableQuestionsCount(
            selectionMode = AssessmentSelectionMode.CURRICULUM,
            subjectId = "BIOLOGY",
            conceptId = conceptId
        )

        assertEquals(
            "Only the complete published record should increase the available count",
            countBefore + 1,
            countAfter
        )

        val curriculumResults = selectionService.selectQuestions(
            selectionMode = AssessmentSelectionMode.CURRICULUM,
            subjectId = "BIOLOGY",
            conceptId = conceptId,
            targetCount = 1000
        )

        val auditIds = auditQuestions.map { it.id }.toSet() + incomplete.id
        val selectedAuditIds = curriculumResults
            .map { it.id }
            .filter { it in auditIds }
            .toSet()

        assertEquals(
            "General selection must include only the published audit question",
            setOf("q_status_audit_published"),
            selectedAuditIds
        )

        val fixedResults = selectionService.selectQuestions(
            selectionMode = AssessmentSelectionMode.FIXED,
            subjectId = "BIOLOGY",
            fixedQuestionIds = auditQuestions.map { it.id } + incomplete.id
        )

        assertEquals(
            "FIXED selection must include only the published audit question",
            listOf("q_status_audit_published"),
            fixedResults.map { it.id }
        )
    }

    @Test
    fun test4_NEETScoringMathAndNegativeMarking() = runBlocking {
        val def = AssessmentDefinitionEntity(
            title = "NEET 10-Q Test",
            durationSeconds = 1200,
            questionCount = 10,
            marksPerQuestion = 4,
            negativeMarks = 1,
            maximumMarks = 40
        )

        val questions = (1..10).map { i ->
            QuestionEntity(
                id = "q_$i",
                conceptId = "c_1",
                prompt = "Prompt $i",
                explanation = "Expl $i"
            )
        }
        val optionsMap = questions.associate { q ->
            q.id to listOf(
                QuestionOptionEntity(id = "${q.id}_opt_correct", questionId = q.id, text = "Correct", isCorrect = true, label = "A"),
                QuestionOptionEntity(id = "${q.id}_opt_wrong", questionId = q.id, text = "Wrong", isCorrect = false, label = "B")
            )
        }
        val aqList = questions.mapIndexed { idx, q ->
            AssessmentQuestionEntity(assessmentId = def.id, questionId = q.id, orderIndex = idx + 1, marks = 4, negativeMarks = 1)
        }

        // Case A: 10/10 Correct
        val allCorrectAttempts = questions.map { q ->
            AssessmentAttemptEntity(sessionId = "sess_1", questionId = q.id, selectedOptionId = "${q.id}_opt_correct", isCorrect = true)
        }
        val resultAllCorrect = scoringService.evaluateSession(
            definition = def,
            assessmentQuestions = aqList,
            attempts = allCorrectAttempts,
            questionsMap = questions.associateBy { it.id },
            optionsMap = optionsMap,
            conceptsNameMap = mapOf("c_1" to "Concept 1")
        )
        assertEquals(40, resultAllCorrect.rawScore)
        assertEquals(100.0, resultAllCorrect.percentage, 0.01)
        assertEquals(100.0, resultAllCorrect.accuracyPct, 0.01)
        assertEquals(10, resultAllCorrect.correctCount)
        assertEquals(0, resultAllCorrect.incorrectCount)
        assertEquals(0, resultAllCorrect.unattemptedCount)

        // Case B: 10/10 Incorrect
        val allWrongAttempts = questions.map { q ->
            AssessmentAttemptEntity(sessionId = "sess_2", questionId = q.id, selectedOptionId = "${q.id}_opt_wrong", isCorrect = false)
        }
        val resultAllWrong = scoringService.evaluateSession(
            definition = def,
            assessmentQuestions = aqList,
            attempts = allWrongAttempts,
            questionsMap = questions.associateBy { it.id },
            optionsMap = optionsMap,
            conceptsNameMap = mapOf("c_1" to "Concept 1")
        )
        assertEquals(-10, resultAllWrong.rawScore)
        assertEquals(-25.0, resultAllWrong.percentage, 0.01)
        assertEquals(0.0, resultAllWrong.accuracyPct, 0.01)
        assertEquals(0, resultAllWrong.correctCount)
        assertEquals(10, resultAllWrong.incorrectCount)
        assertEquals(0, resultAllWrong.unattemptedCount)

        // Case C: 10/10 Unattempted
        val resultUnattempted = scoringService.evaluateSession(
            definition = def,
            assessmentQuestions = aqList,
            attempts = emptyList(),
            questionsMap = questions.associateBy { it.id },
            optionsMap = optionsMap,
            conceptsNameMap = mapOf("c_1" to "Concept 1")
        )
        assertEquals(0, resultUnattempted.rawScore)
        assertEquals(0.0, resultUnattempted.percentage, 0.01)
        assertEquals(0.0, resultUnattempted.accuracyPct, 0.01)
        assertEquals(0, resultUnattempted.correctCount)
        assertEquals(0, resultUnattempted.incorrectCount)
        assertEquals(10, resultUnattempted.unattemptedCount)

        // Case D: Mixed (6 Correct, 2 Wrong, 2 Unattempted) -> (6*4) - (2*1) = 24 - 2 = 22 / 40 (55.0%)
        val mixedAttempts = listOf(
            AssessmentAttemptEntity(sessionId = "sess_3", questionId = "q_1", selectedOptionId = "q_1_opt_correct", isCorrect = true),
            AssessmentAttemptEntity(sessionId = "sess_3", questionId = "q_2", selectedOptionId = "q_2_opt_correct", isCorrect = true),
            AssessmentAttemptEntity(sessionId = "sess_3", questionId = "q_3", selectedOptionId = "q_3_opt_correct", isCorrect = true),
            AssessmentAttemptEntity(sessionId = "sess_3", questionId = "q_4", selectedOptionId = "q_4_opt_correct", isCorrect = true),
            AssessmentAttemptEntity(sessionId = "sess_3", questionId = "q_5", selectedOptionId = "q_5_opt_correct", isCorrect = true),
            AssessmentAttemptEntity(sessionId = "sess_3", questionId = "q_6", selectedOptionId = "q_6_opt_correct", isCorrect = true),
            AssessmentAttemptEntity(sessionId = "sess_3", questionId = "q_7", selectedOptionId = "q_7_opt_wrong", isCorrect = false),
            AssessmentAttemptEntity(sessionId = "sess_3", questionId = "q_8", selectedOptionId = "q_8_opt_wrong", isCorrect = false)
        )
        val resultMixed = scoringService.evaluateSession(
            definition = def,
            assessmentQuestions = aqList,
            attempts = mixedAttempts,
            questionsMap = questions.associateBy { it.id },
            optionsMap = optionsMap,
            conceptsNameMap = mapOf("c_1" to "Concept 1")
        )
        assertEquals(22, resultMixed.rawScore)
        assertEquals(55.0, resultMixed.percentage, 0.01)
        assertEquals(75.0, resultMixed.accuracyPct, 0.01) // 6 correct / 8 attempted = 75%
        assertEquals(6, resultMixed.correctCount)
        assertEquals(2, resultMixed.incorrectCount)
        assertEquals(2, resultMixed.unattemptedCount)
    }

    @Test
    fun test5_TimerPersistenceAndAutoSubmission() = runBlocking {
        val def = repository.createAssessment(
            title = "Speed Drill",
            questionCount = 3,
            durationSeconds = 10
        )

        val sessionState = assessmentEngineService.startOrResumeSession(def.id)
        assertFalse(sessionState.isFinished)
        assertTrue(sessionState.remainingTimeSeconds > 0)

        // Simulate time expiration
        val expiredSession = sessionState.session.copy(
            expiresAt = System.currentTimeMillis() - 5000L
        )
        db.assessmentDao().updateSession(expiredSession)

        // Resuming an expired session should automatically trigger auto-submission
        val resumedState = assessmentEngineService.startOrResumeSession(def.id)
        assertTrue(resumedState.isFinished)
        assertEquals(AssessmentStatus.AUTO_SUBMITTED.name, resumedState.session.status)
        assertNotNull(resumedState.result)
    }

    @Test
    fun test6_AnswerPersistenceAndImmutabilityAfterSubmit() = runBlocking {
        val def = repository.createAssessment(
            title = "Persistence Check",
            questionCount = 2,
            durationSeconds = 600
        )

        val state = assessmentEngineService.startOrResumeSession(def.id)
        val q1 = state.questions[0]
        val opt1 = q1.options[0]

        // Save answer
        val attempt = assessmentEngineService.saveAnswer(
            sessionId = state.session.id,
            questionId = q1.question.id,
            selectedOptionId = opt1.id,
            isMarkedForReview = true,
            confidenceLevel = 4
        )
        assertEquals(opt1.id, attempt.selectedOptionId)
        assertTrue(attempt.isMarkedForReview)
        assertEquals(4, attempt.confidenceLevel)

        // Reload session state from DB
        val reloadedState = assessmentEngineService.startOrResumeSession(def.id)
        val reloadedQ1 = reloadedState.questions.find { it.question.id == q1.question.id }
        assertEquals(opt1.id, reloadedQ1?.selectedOptionId)
        assertTrue(reloadedQ1?.isMarkedForReview == true)
        assertEquals(QuestionNavStatus.ANSWERED_AND_MARKED, reloadedQ1?.status)

        // Submit assessment
        val evalResult = assessmentEngineService.submitAssessment(state.session.id, isAutoSubmit = false)
        assertTrue(evalResult.session.isEvaluated)
        assertEquals(AssessmentStatus.SUBMITTED.name, evalResult.session.status)

        // Attempting to change answer after submission MUST be rejected
        val opt2 = q1.options.getOrNull(1)
        if (opt2 != null) {
            val rejectedAttempt = assessmentEngineService.saveAnswer(
                sessionId = state.session.id,
                questionId = q1.question.id,
                selectedOptionId = opt2.id
            )
            // Original answer remains
            assertEquals(opt1.id, rejectedAttempt.selectedOptionId)
        }
    }

    @Test
    fun test7_DoubleSubmissionIdempotency() = runBlocking {
        val def = repository.createAssessment(
            title = "Idempotency Test",
            questionCount = 3,
            durationSeconds = 600
        )
        val state = assessmentEngineService.startOrResumeSession(def.id)

        // Submit 1st time
        val eval1 = assessmentEngineService.submitAssessment(state.session.id, isAutoSubmit = false)
        val initialScore = eval1.result.score
        val initialResultId = eval1.result.id

        // Submit 2nd time (duplicate call)
        val eval2 = assessmentEngineService.submitAssessment(state.session.id, isAutoSubmit = false)

        assertEquals(initialScore, eval2.result.score)
        assertEquals(initialResultId, eval2.result.id)

        // Verify only 1 result record in database
        val results = db.assessmentDao().getAllResultsForStudentSync("default_learner")
        val sessionResults = results.filter { it.sessionId == state.session.id }
        assertEquals(1, sessionResults.size)
    }

    @Test
    fun test8_AdaptiveMasteryAndMistakeBookIntegration() = runBlocking {
        val def = repository.createAssessment(
            title = "Integration Validation Test",
            questionCount = 2,
            durationSeconds = 600
        )
        val state = assessmentEngineService.startOrResumeSession(def.id)
        val q1 = state.questions[0]
        val wrongOpt = q1.options.find { !it.isCorrect }

        if (wrongOpt != null) {
            assessmentEngineService.saveAnswer(
                sessionId = state.session.id,
                questionId = q1.question.id,
                selectedOptionId = wrongOpt.id,
                confidenceLevel = 5
            )

            // Submit
            assessmentEngineService.submitAssessment(state.session.id, isAutoSubmit = false)

            // Verify entry in Mistake Book
            val mistake = db.mistakeBookDao().getMistakeForQuestion(q1.question.id, "default_learner")
            assertNotNull("Wrong answer must create Mistake Book entry", mistake)
            assertEquals(wrongOpt.id, mistake?.selectedOptionId)
            assertFalse(mistake?.isResolved == true)
        }
    }

    @Test
    fun test9_SundayExamModelCompatibility() = runBlocking {
        val now = System.currentTimeMillis()
        val sundayMock = AssessmentDefinitionEntity(
            title = "All-India Sunday Mock Test #1",
            description = "Timed Sunday Exam (11:00 AM IST)",
            subjectId = "BIOLOGY",
            examType = "NEET",
            assessmentType = AssessmentType.FULL_SYLLABUS_TEST.name,
            selectionMode = AssessmentSelectionMode.MIXED.name,
            durationSeconds = 7200,
            questionCount = 50,
            marksPerQuestion = 4,
            negativeMarks = 1,
            maximumMarks = 200,
            startTime = now,
            endTime = now + 7200000L,
            resultReleaseTime = now + 7800000L // 10-minute delay
        )
        db.assessmentDao().insertAssessment(sundayMock)

        val retrieved = db.assessmentDao().getAssessmentById(sundayMock.id)
        assertNotNull(retrieved)
        assertEquals(sundayMock.resultReleaseTime, retrieved?.resultReleaseTime)
        assertEquals(200, retrieved?.maximumMarks)
    }
}

