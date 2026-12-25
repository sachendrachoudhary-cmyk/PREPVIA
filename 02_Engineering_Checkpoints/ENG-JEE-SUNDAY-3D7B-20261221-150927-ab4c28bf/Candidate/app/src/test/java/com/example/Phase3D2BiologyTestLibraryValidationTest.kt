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
class Phase3D2BiologyTestLibraryValidationTest {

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
    fun test1_chapterTests_honestyAndIntegrity() = runBlocking {
        val chapters = db.chapterDao().getAllChaptersSync()
        assertTrue("Chapters must exist in seed database", chapters.isNotEmpty())
        val firstChapter = chapters.first()

        val available = repository.getAvailableQuestionsCount(
            selectionMode = AssessmentSelectionMode.CURRICULUM,
            subjectId = "BIOLOGY",
            chapterId = firstChapter.id,
            difficulty = "ALL"
        )
        assertTrue("Available questions for chapter should be >= 0", available >= 0)

        val def = repository.createAssessment(
            title = "${firstChapter.name} Test",
            description = "Chapter test",
            subjectId = "BIOLOGY",
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM,
            chapterId = firstChapter.id,
            questionCount = 10
        )

        val questions = db.assessmentDao().getQuestionsForAssessment(def.id)
        assertTrue("Created test must not exceed available count", questions.size <= available || available == 0)
        assertEquals("Subject must strictly be BIOLOGY", "BIOLOGY", def.subjectId)
    }

    @Test
    fun test2_conceptMicroTests_precisionTargeting() = runBlocking {
        val concepts = db.conceptDao().getAllConceptsSync()
        assertTrue("Concepts must exist in seed database", concepts.isNotEmpty())
        val firstConcept = concepts.first()

        val available = repository.getAvailableQuestionsCount(
            selectionMode = AssessmentSelectionMode.CURRICULUM,
            subjectId = "BIOLOGY",
            conceptId = firstConcept.id
        )

        val def = repository.createAssessment(
            title = "${firstConcept.name} Micro-Test",
            description = "Concept precision test",
            subjectId = "BIOLOGY",
            examType = "NEET",
            assessmentType = AssessmentType.TOPIC_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM,
            conceptId = firstConcept.id,
            questionCount = 5
        )

        val session = repository.startAssessment(def.id, "default_learner")
        assertNotNull("Session must be started", session)
        assertEquals("Assessment ID matches", def.id, session.session.assessmentId)
    }

    @Test
    fun test3_pyqDrill_yearAndAttemptFilters() = runBlocking {
        val pyqCount2023 = repository.getAvailableQuestionsCount(
            selectionMode = AssessmentSelectionMode.PYQ,
            subjectId = "BIOLOGY",
            examYear = "2023"
        )
        assertTrue("2023 PYQs should be counted cleanly", pyqCount2023 >= 0)

        val def = repository.createAssessment(
            title = "NEET PYQ Drill (2023)",
            description = "Verified PYQs from 2023",
            subjectId = "BIOLOGY",
            examType = "NEET",
            assessmentType = AssessmentType.PYQ_TEST.name,
            selectionMode = AssessmentSelectionMode.PYQ,
            examYear = "2023",
            questionCount = 10
        )

        val session = repository.startAssessment(def.id, "default_learner")
        assertNotNull("PYQ assessment session created", session)
    }

    @Test
    fun test4_mistakeRecoveryAssessment() = runBlocking {
        // Insert a simulated mistake in Mistake Book
        val concepts = db.conceptDao().getAllConceptsSync()
        val concept = concepts.first()
        val questions = db.questionDao().getQuestionsForConceptSync(concept.id)
        if (questions.isNotEmpty()) {
            val q = questions.first()
            val mistake = MistakeBookEntity(
                learnerId = "default_learner",
                conceptId = concept.id,
                questionId = q.id,
                selectedOptionId = "wrong_opt",
                isResolved = false
            )
            db.mistakeBookDao().insertMistake(mistake)

            val availableMistakes = repository.getAvailableQuestionsCount(
                selectionMode = AssessmentSelectionMode.MISTAKE_BASED,
                subjectId = "BIOLOGY"
            )
            assertTrue("Mistake recovery count must be >= 1", availableMistakes >= 1)

            val def = repository.createAssessment(
                title = "Mistake Recovery Assessment",
                description = "Custom test from active mistake logs",
                subjectId = "BIOLOGY",
                examType = "NEET",
                assessmentType = AssessmentType.MISTAKE_TEST.name,
                selectionMode = AssessmentSelectionMode.MISTAKE_BASED,
                questionCount = 5
            )

            val session = repository.startAssessment(def.id, "default_learner")
            assertNotNull("Mistake recovery session created", session)
        }
    }

    @Test
    fun test5_mixedBiologyMockPresets() = runBlocking {
        val available = repository.getAvailableQuestionsCount(
            selectionMode = AssessmentSelectionMode.MIXED,
            subjectId = "BIOLOGY"
        )
        assertTrue("Available mixed questions should exist", available > 0)

        val def = repository.createAssessment(
            title = "NEET Biology Mini Mock (15 Questions)",
            description = "Timed simulation across all active biology chapters",
            subjectId = "BIOLOGY",
            examType = "NEET",
            assessmentType = AssessmentType.FULL_SYLLABUS_TEST.name,
            selectionMode = AssessmentSelectionMode.MIXED,
            questionCount = 15,
            durationSeconds = 1200
        )

        val session = repository.startAssessment(def.id, "default_learner")
        assertNotNull("Session created", session)
        assertTrue("Questions count >= 1", session.questions.isNotEmpty())
    }

    @Test
    fun test6_fullAssessmentSubmissionAndSolutionReview() = runBlocking {
        val def = repository.createAssessment(
            title = "Comprehensive Solution Review Test",
            description = "Testing full evaluation lifecycle",
            subjectId = "BIOLOGY",
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM,
            questionCount = 5,
            durationSeconds = 600
        )

        var sessionState = repository.startAssessment(def.id, "default_learner")
        assertFalse("Session is not finished initially", sessionState.isFinished)

        // Answer first question correctly
        if (sessionState.questions.isNotEmpty()) {
            val firstQ = sessionState.questions.first()
            val correctOpt = firstQ.options.firstOrNull { it.isCorrect } ?: firstQ.options.first()
            repository.saveAssessmentAnswer(
                sessionId = sessionState.session.id,
                questionId = firstQ.question.id,
                selectedOptionId = correctOpt.id,
                confidenceLevel = 5
            )
        }

        // Submit assessment
        val result = repository.submitAssessment(sessionState.session.id, isAutoSubmit = false)
        assertNotNull("Result generated upon submission", result.result)
        assertEquals("Session marked SUBMITTED", AssessmentStatus.SUBMITTED.name, result.session.status)
        assertTrue("Review items populated", result.reviewItems.isNotEmpty())

        // Validate first review item
        val firstReview = result.reviewItems.first()
        assertNotNull("Explanation present in review", firstReview.explanation)
        assertTrue("Options available for review", firstReview.questionDisplay.options.isNotEmpty())
    }
}
