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

/**
 * Phase 3D.3 Validation Test Suite
 * Validates the Student Progress Intelligence Dashboard calculations,
 * data honesty, zero-state logic, Next Best Action recommendation prioritization,
 * PYQ accuracy, spaced repetition aggregation, and chapter-level progress.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Phase3D3ProgressIntelligenceValidationTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: TeachingEngineRepository
    private lateinit var progressService: StudentProgressIntelligenceService
    private lateinit var prereqService: AdaptivePrerequisiteService
    private lateinit var spacedRepService: AdaptiveSpacedRepetitionService
    private lateinit var masteryService: AdaptiveMasteryService
    private lateinit var mistakeDiagnosisService: AdaptiveMistakeDiagnosisService
    private lateinit var questionSelectionService: AdaptiveQuestionSelectionService
    private lateinit var readinessService: AdaptiveReadinessService
    private lateinit var assessmentScoringService: AssessmentScoringService
    private lateinit var assessmentEngineService: AssessmentEngineService

    @Before
    fun setup() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        repository = TeachingEngineRepository(db)
        repository.initializeSeedDataIfNeeded()

        prereqService = AdaptivePrerequisiteService(db)
        spacedRepService = AdaptiveSpacedRepetitionService(db)
        masteryService = AdaptiveMasteryService(db)
        mistakeDiagnosisService = AdaptiveMistakeDiagnosisService(db, prereqService)
        questionSelectionService = AdaptiveQuestionSelectionService(db, spacedRepService)
        readinessService = AdaptiveReadinessService(db, spacedRepService, prereqService)
        assessmentScoringService = AssessmentScoringService()
        val assessmentQuestionSelection = AssessmentQuestionSelectionService(db, questionSelectionService)
        assessmentEngineService = AssessmentEngineService(
            db = db,
            scoringService = assessmentScoringService,
            questionSelectionService = assessmentQuestionSelection,
            masteryService = masteryService,
            mistakeDiagnosisService = mistakeDiagnosisService,
            spacedRepetitionService = spacedRepService
        )

        progressService = StudentProgressIntelligenceService(
            db = db,
            masteryService = masteryService,
            readinessService = readinessService,
            mistakeDiagnosisService = mistakeDiagnosisService,
            spacedRepetitionService = spacedRepService,
            questionSelectionService = questionSelectionService,
            prerequisiteService = prereqService,
            assessmentEngineService = assessmentEngineService,
            assessmentScoringService = assessmentScoringService
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun test01_firstTimeStudentZeroStateHonesty() = runBlocking {
        // Given a brand new student with 0 attempts and 0 tests
        val snapshot = progressService.computeProgressSnapshot("new_student_1")

        assertTrue("First time student flag should be true", snapshot.isFirstTimeStudent)
        assertEquals("Readiness should be exactly 0.0%", 0.0, snapshot.readinessPercent, 0.01)
        assertEquals("Projected score should be 0", 0, snapshot.projectedBiologyScore)
        assertEquals("Questions attempted should be 0", 0, snapshot.questionsAttempted)
        assertEquals("Question accuracy should be 0.0", 0.0, snapshot.questionAccuracy, 0.01)
        assertEquals("PYQs attempted should be 0", 0, snapshot.pyqsAttempted)
        assertEquals("Tests completed should be 0", 0, snapshot.testsCompleted)
        val totalExpectedConcepts = db.conceptDao().getAllConceptsSync().size
        assertEquals("Total concepts should match seeded count", totalExpectedConcepts, snapshot.totalConcepts)
        assertEquals("All concepts should be in unknown/not started state", totalExpectedConcepts, snapshot.unknownConcepts)
        assertEquals("Next Best Action should be START_LEARNING", "START_LEARNING", snapshot.nextBestActionType)
        assertTrue("Next best action target ID should not be blank", snapshot.nextBestActionTargetId.isNotBlank())
    }

    @Test
    fun test02_conceptMasteryDistributionAggregation() = runBlocking {
        val studentId = "learner_dist_test"
        val concepts = db.conceptDao().getAllConceptsSync()
        val questions = db.questionDao().getAllQuestionsSync()
        assertTrue("Should have active concepts seeded", concepts.size >= 10)
        assertTrue("Should have questions seeded", questions.isNotEmpty())

        // Insert various mastery states
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(conceptId = concepts[0].id, studentId = studentId, masteryScore = 92.0, state = "MASTERED", learningAttempts = 5)
        )
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(conceptId = concepts[1].id, studentId = studentId, masteryScore = 88.0, state = "MASTERED", learningAttempts = 4)
        )
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(conceptId = concepts[2].id, studentId = studentId, masteryScore = 78.0, state = "STRONG", learningAttempts = 3)
        )
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(conceptId = concepts[3].id, studentId = studentId, masteryScore = 65.0, state = "PROFICIENT", learningAttempts = 2)
        )
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(conceptId = concepts[4].id, studentId = studentId, masteryScore = 35.0, state = "WEAK", learningAttempts = 3)
        )

        // Insert at least 1 attempt with valid seeded question so not treated as first time student
        db.learnerDao().insertAttempt(
            LearnerAttemptEntity(studentId = studentId, questionId = questions[0].id, conceptId = concepts[0].id, selectedOptionId = "opt1", isCorrect = true)
        )

        val snapshot = progressService.computeProgressSnapshot(studentId)

        assertEquals("Mastered concepts count should be 2", 2, snapshot.masteredConcepts)
        assertEquals("Strong concepts count should be 1", 1, snapshot.strongConcepts)
        assertEquals("Proficient concepts count should be 1", 1, snapshot.proficientConcepts)
        assertEquals("Weak concepts count should be 1", 1, snapshot.weakConcepts)
        assertEquals("Unknown concepts count should match remainder", concepts.size - 5, snapshot.unknownConcepts)
    }

    @Test
    fun test03_questionsAndPyqAccuracyCalculations() = runBlocking {
        val studentId = "learner_pyq_test"
        val concepts = db.conceptDao().getAllConceptsSync()
        val questions = db.questionDao().getAllQuestionsSync()
        val pyqMappings = db.pyqMappingDao().getAllMappingsSync()

        assertTrue("Questions must exist", questions.size >= 10)
        assertTrue("PYQ mappings must exist", pyqMappings.isNotEmpty())

        val pyqQuestionIds = pyqMappings.map { it.questionId }.toSet()
        val pyqQ1 = pyqMappings[0].questionId
        val pyqQ2 = if (pyqMappings.size > 1) pyqMappings[1].questionId else pyqMappings[0].questionId

        // Ensure we have a distinct non-PYQ question
        var nonPyqQuestionId = questions.firstOrNull { !pyqQuestionIds.contains(it.id) }?.id
        if (nonPyqQuestionId == null) {
            nonPyqQuestionId = "custom_test_non_pyq_q"
            db.questionDao().insertQuestion(
                QuestionEntity(id = nonPyqQuestionId, conceptId = concepts[0].id, prompt = "Test non pyq prompt", explanation = "Expl")
            )
        }

        // Attempt 2 PYQ questions: 1 correct, 1 incorrect (50% PYQ accuracy)
        db.learnerDao().insertAttempt(
            LearnerAttemptEntity(studentId = studentId, questionId = pyqQ1, conceptId = concepts[0].id, selectedOptionId = "opt1", isCorrect = true)
        )
        db.learnerDao().insertAttempt(
            LearnerAttemptEntity(studentId = studentId, questionId = pyqQ2, conceptId = concepts[0].id, selectedOptionId = "opt2", isCorrect = false)
        )

        // Attempt 1 non-PYQ question: correct (Total questions: 3 attempted, 2 correct = 66.7% accuracy)
        db.learnerDao().insertAttempt(
            LearnerAttemptEntity(studentId = studentId, questionId = nonPyqQuestionId, conceptId = concepts[0].id, selectedOptionId = "opt1", isCorrect = true)
        )

        val snapshot = progressService.computeProgressSnapshot(studentId)

        assertEquals("Total questions attempted should be 3", 3, snapshot.questionsAttempted)
        assertEquals("Total accuracy should be 66.7%", 66.7, snapshot.questionAccuracy, 0.1)
        assertEquals("PYQs attempted should be 2", 2, snapshot.pyqsAttempted)
        assertEquals("PYQs correct should be 1", 1, snapshot.pyqsCorrect)
        assertEquals("PYQ accuracy should be 50.0%", 50.0, snapshot.pyqAccuracy, 0.1)
        assertTrue("Total available questions count should be > 0", snapshot.totalAvailableQuestions > 0)
        assertTrue("Total available PYQs count should be > 0", snapshot.totalAvailablePyqs > 0)
    }

    @Test
    fun test04_spacedRevisionDueClassification() = runBlocking {
        val studentId = "learner_revision_test"
        val concepts = db.conceptDao().getAllConceptsSync()
        val questions = db.questionDao().getAllQuestionsSync()
        val now = System.currentTimeMillis()
        val oneDayMs = 24 * 60 * 60 * 1000L

        // Overdue (2 days ago)
        db.retentionStateDao().insertOrUpdateRetention(
            RetentionStateEntity(conceptId = concepts[0].id, studentId = studentId, nextScheduledRecall = now - (2 * oneDayMs))
        )
        // Overdue (1 hour ago)
        db.retentionStateDao().insertOrUpdateRetention(
            RetentionStateEntity(conceptId = concepts[1].id, studentId = studentId, nextScheduledRecall = now - 3600000L)
        )
        // Due Today (in 6 hours)
        db.retentionStateDao().insertOrUpdateRetention(
            RetentionStateEntity(conceptId = concepts[2].id, studentId = studentId, nextScheduledRecall = now + (6 * 3600000L))
        )
        // Due Soon (in 2 days)
        db.retentionStateDao().insertOrUpdateRetention(
            RetentionStateEntity(conceptId = concepts[3].id, studentId = studentId, nextScheduledRecall = now + (2 * oneDayMs))
        )

        // Seed attempt with valid question
        db.learnerDao().insertAttempt(
            LearnerAttemptEntity(studentId = studentId, questionId = questions[0].id, conceptId = concepts[0].id, selectedOptionId = "opt1", isCorrect = true)
        )

        val snapshot = progressService.computeProgressSnapshot(studentId)

        assertEquals("Overdue revisions count should be 2", 2, snapshot.revisionOverdue)
        assertEquals("Due today revisions count should be 1", 1, snapshot.revisionDueToday)
        assertEquals("Due soon revisions count should be 1", 1, snapshot.revisionDueSoon)
    }

    @Test
    fun test05_mistakeDiagnosisBreakdownAndRecoveryPriority() = runBlocking {
        val studentId = "learner_mistake_test"
        val concepts = db.conceptDao().getAllConceptsSync()
        val questions = db.questionDao().getAllQuestionsSync()

        // Insert Critical, Serious, and Moderate diagnoses using valid question IDs
        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                studentId = studentId,
                questionId = questions[0].id,
                conceptId = concepts[0].id,
                selectedOptionId = "opt1",
                severity = "CRITICAL",
                misconceptionIdentified = "Confused rubisco carboxylation with oxygenation",
                recoveryStatus = "PENDING"
            )
        )
        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                studentId = studentId,
                questionId = questions[1].id,
                conceptId = concepts[1].id,
                selectedOptionId = "opt2",
                severity = "SERIOUS",
                misconceptionIdentified = "Misidentified ATP yield in glycolysis",
                recoveryStatus = "PENDING"
            )
        )
        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                studentId = studentId,
                questionId = questions[2].id,
                conceptId = concepts[2].id,
                selectedOptionId = "opt3",
                severity = "MODERATE",
                misconceptionIdentified = "Calculation error in Hardy Weinberg",
                recoveryStatus = "PENDING"
            )
        )

        // Seed attempt
        db.learnerDao().insertAttempt(
            LearnerAttemptEntity(studentId = studentId, questionId = questions[0].id, conceptId = concepts[0].id, selectedOptionId = "opt1", isCorrect = false)
        )

        val snapshot = progressService.computeProgressSnapshot(studentId)

        assertEquals("Unresolved mistakes should be 3", 3, snapshot.unresolvedMistakes)
        assertEquals("Critical mistakes should be 1", 1, snapshot.criticalMistakes)
        assertEquals("Serious mistakes should be 1", 1, snapshot.seriousMistakes)
        assertEquals("Moderate mistakes should be 1", 1, snapshot.moderateMistakes)

        // Next Best Action must prioritize Critical Mistake Recovery
        assertEquals("Next best action must be RECOVER", "RECOVER", snapshot.nextBestActionType)
        assertEquals("Next best action target must match critical concept", concepts[0].id, snapshot.nextBestActionTargetId)
        assertTrue("Reason must mention critical mistakes", snapshot.nextBestActionReason.contains("critical", ignoreCase = true))
    }

    @Test
    fun test06_assessmentTestHistoryAndAverages() = runBlocking {
        val studentId = "learner_test_eval"

        // Insert Assessment Definitions and Sessions to satisfy foreign keys
        val def1 = AssessmentDefinitionEntity(id = "a1", title = "Chapter 1 Test")
        val def2 = AssessmentDefinitionEntity(id = "a2", title = "Chapter 2 Test")
        db.assessmentDao().insertAssessment(def1)
        db.assessmentDao().insertAssessment(def2)

        val sess1 = AssessmentSessionEntity(id = "s1", assessmentId = "a1", studentId = studentId)
        val sess2 = AssessmentSessionEntity(id = "s2", assessmentId = "a2", studentId = studentId)
        db.assessmentDao().insertSession(sess1)
        db.assessmentDao().insertSession(sess2)

        // Create Assessment Result 1: 75% score
        db.assessmentDao().insertResult(
            AssessmentResultEntity(
                sessionId = "s1",
                studentId = studentId,
                assessmentId = "a1",
                assessmentTitle = "Chapter 1 Test",
                correctCount = 8,
                incorrectCount = 2,
                unattemptedCount = 0,
                score = 30,
                maximumMarks = 40,
                percentage = 75.0,
                accuracyPct = 80.0,
                evaluatedAt = System.currentTimeMillis() - 100000L
            )
        )

        // Create Assessment Result 2: 87.5% score
        db.assessmentDao().insertResult(
            AssessmentResultEntity(
                sessionId = "s2",
                studentId = studentId,
                assessmentId = "a2",
                assessmentTitle = "Chapter 2 Test",
                correctCount = 9,
                incorrectCount = 1,
                unattemptedCount = 0,
                score = 35,
                maximumMarks = 40,
                percentage = 87.5,
                accuracyPct = 90.0,
                evaluatedAt = System.currentTimeMillis()
            )
        )

        val snapshot = progressService.computeProgressSnapshot(studentId)

        assertEquals("Tests completed should be 2", 2, snapshot.testsCompleted)
        assertEquals("Average test score should be 81.3%", 81.3, snapshot.averageTestScore, 0.1)
        assertEquals("Average test accuracy should be 85.0%", 85.0, snapshot.averageTestAccuracy, 0.1)
        assertEquals("Best test score should be 87.5%", 87.5, snapshot.bestTestScore, 0.1)
        assertNotNull("Recent test summary should not be null", snapshot.recentTestSummary)
        assertTrue("Recent test score should match latest result", snapshot.recentTestSummary!!.contains("35/40"))
    }

    @Test
    fun test07_chapterProgressListGeneration() = runBlocking {
        val studentId = "learner_chapter_test"
        val chapters = db.chapterDao().getAllChaptersSync()
        assertTrue("Chapters must exist", chapters.isNotEmpty())

        val snapshot = progressService.computeProgressSnapshot(studentId)

        assertEquals("Chapter progress list size must match total chapters", chapters.size, snapshot.chapterProgressList.size)
        snapshot.chapterProgressList.forEach { ch ->
            assertTrue("Chapter total concepts should be >= 0", ch.totalConcepts >= 0)
            assertTrue("Chapter mastery percent should be within 0..100", ch.masteryPercent in 0.0..100.0)
            assertNotNull("Revision status must be valid", ch.revisionStatus)
        }
    }

    @Test
    fun test08_weaknessIntelligenceTopFocusItems() = runBlocking {
        val studentId = "learner_weak_test"
        val concepts = db.conceptDao().getAllConceptsSync()
        val questions = db.questionDao().getAllQuestionsSync()

        // Insert low mastery concept states (< 60%)
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(conceptId = concepts[0].id, studentId = studentId, masteryScore = 30.0, state = "WEAK", learningAttempts = 4)
        )
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(conceptId = concepts[1].id, studentId = studentId, masteryScore = 45.0, state = "WEAK", learningAttempts = 3)
        )
        // Seed attempt with valid question ID
        db.learnerDao().insertAttempt(
            LearnerAttemptEntity(studentId = studentId, questionId = questions[0].id, conceptId = concepts[0].id, selectedOptionId = "opt1", isCorrect = false)
        )

        val snapshot = progressService.computeProgressSnapshot(studentId)

        assertTrue("Top weak concepts should not be empty", snapshot.topWeakConcepts.isNotEmpty())
        assertTrue("Top weak concepts count <= 5", snapshot.topWeakConcepts.size <= 5)
        assertEquals("Lowest mastery concept should be in top weak items", concepts[0].id, snapshot.topWeakConcepts[0].conceptId)
        assertEquals("Action type for weak concept should be PRACTICE", "PRACTICE", snapshot.topWeakConcepts[0].actionType)
    }
}
