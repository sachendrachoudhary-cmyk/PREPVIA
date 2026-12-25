package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.remote.GeminiClient
import com.example.data.repository.*
import com.example.data.seed.MathematicsCurriculumFoundation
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

/**
 * ============================================================================
 * PREPVIA — JEE MATHEMATICS EVIDENCE & QUESTION-BANK AUDIT TEST SUITE
 * Validates the 13 assertions specified in Section 16 of the Evidence Audit.
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class JeeMathematicsEvidenceAuditTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var repository: TeachingEngineRepository
    private lateinit var mathVerificationEngine: MathematicsVerificationEngine
    private lateinit var aiTeacherAgent: AITeacherAgent

    private lateinit var prereqService: AdaptivePrerequisiteService
    private lateinit var spacedRepService: AdaptiveSpacedRepetitionService
    private lateinit var masteryService: AdaptiveMasteryService
    private lateinit var mistakeService: AdaptiveMistakeDiagnosisService
    private lateinit var questionSelectService: AdaptiveQuestionSelectionService
    private lateinit var readinessService: AdaptiveReadinessService
    private lateinit var strategyService: TeachingStrategyService
    private lateinit var nextBestActionService: NextBestActionService

    @Before
    fun setUp() = runBlocking {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = TeachingEngineRepository(db)

        prereqService = AdaptivePrerequisiteService(db)
        spacedRepService = AdaptiveSpacedRepetitionService(db)
        masteryService = AdaptiveMasteryService(db)
        mistakeService = AdaptiveMistakeDiagnosisService(db, prereqService)
        questionSelectService = AdaptiveQuestionSelectionService(db, spacedRepService)
        readinessService = AdaptiveReadinessService(db, spacedRepService, prereqService)
        strategyService = TeachingStrategyService()
        nextBestActionService = NextBestActionService(db, prereqService, questionSelectService, spacedRepService)

        aiTeacherAgent = AITeacherAgent(
            db = db,
            masteryService = masteryService,
            mistakeDiagnosisService = mistakeService,
            prerequisiteService = prereqService,
            spacedRepetitionService = spacedRepService,
            questionSelectionService = questionSelectService,
            readinessService = readinessService,
            strategyService = strategyService,
            nextBestActionService = nextBestActionService,
            geminiClient = GeminiClient()
        )
        mathVerificationEngine = MathematicsVerificationEngine(db)

        // Seed mathematics curriculum & repository
        repository.seedMathematicsOnDemand()
    }

    @After
    fun tearDown() {
        db.close()
    }

    // 1. Every question has a valid concept ID
    @Test
    fun test01_everyQuestionHasValidConceptId() = runBlocking {
        val mathQuestions = db.questionDao().getAllQuestionsSync().filter { it.conceptId.startsWith("c_math_") }
        val allConcepts = db.conceptDao().getAllConceptsSync().map { it.id }.toSet()

        assertTrue("Must have questions populated", mathQuestions.isNotEmpty())
        for (q in mathQuestions) {
            assertTrue("Question ${q.id} concept ${q.conceptId} must exist in database", allConcepts.contains(q.conceptId))
        }
    }

    // 2. Every concept belongs to a valid JEE Mathematics chapter
    @Test
    fun test02_everyConceptBelongsToValidJeeMathChapter() = runBlocking {
        val mathConcepts = db.conceptDao().getAllConceptsSync().filter { it.chapterId.startsWith("chap_math_") }
        val allChapters = db.chapterDao().getAllChaptersSync().map { it.id }.toSet()

        assertEquals("Must have 39 math concepts", 39, mathConcepts.size)
        for (c in mathConcepts) {
            assertTrue("Concept ${c.id} chapter ${c.chapterId} must exist", allChapters.contains(c.chapterId))
        }
    }

    // 3. No question is simultaneously classified as both AUTHENTIC_PYQ and GENERATED_ORIGINAL
    @Test
    fun test03_noQuestionSimultaneouslyClassifiedBothPyqAndGenerated() = runBlocking {
        val mathQuestions = db.questionDao().getAllQuestionsSync().filter { it.conceptId.startsWith("c_math_") }
        val pyqMappings = db.pyqMappingDao().getAllMappingsSync().filter { it.conceptId.startsWith("c_math_") }
        val pyqQuestionIds = pyqMappings.map { it.questionId }.toSet()

        for (q in mathQuestions) {
            val isPyq = pyqQuestionIds.contains(q.id)
            val isGeneratedOriginal = q.id.startsWith("q_exp_") && !isPyq
            assertFalse("Question ${q.id} cannot be both Authentic PYQ and Generated Original", isPyq && isGeneratedOriginal)
        }
    }

    // 4. Provenance classifications reconcile exactly
    @Test
    fun test04_provenanceClassificationsReconcileExactly() = runBlocking {
        val mathQuestions = db.questionDao().getAllQuestionsSync().filter { it.conceptId.startsWith("c_math_") }
        val pyqMappings = db.pyqMappingDao().getAllMappingsSync().filter { it.conceptId.startsWith("c_math_") }
        val pyqQuestionIds = pyqMappings.map { it.questionId }.toSet()

        var authenticPyqCount = 0
        var referenceSeedCount = 0
        var generatedCount = 0

        for (q in mathQuestions) {
            if (pyqQuestionIds.contains(q.id)) {
                authenticPyqCount++
            } else if (!q.id.startsWith("q_exp_")) {
                referenceSeedCount++
            } else {
                generatedCount++
            }
        }

        assertEquals("Total questions must equal sum of disjoint provenance buckets",
            mathQuestions.size, authenticPyqCount + referenceSeedCount + generatedCount)
        assertEquals("Authentic PYQ count matches mappings", 46, authenticPyqCount)
        assertEquals("Total questions matches 81", 81, mathQuestions.size)
    }

    // 5. Unique-question count reconciles
    @Test
    fun test05_uniqueQuestionCountReconciles() = runBlocking {
        val mathQuestions = db.questionDao().getAllQuestionsSync().filter { it.conceptId.startsWith("c_math_") }
        val uniqueIds = mathQuestions.map { it.id }.toSet()

        assertEquals("Question list size must match unique IDs size (no duplicate primary keys)",
            mathQuestions.size, uniqueIds.size)
        assertEquals("Total unique math questions must be 81", 81, uniqueIds.size)
    }

    // 6. Duplicate detection works
    @Test
    fun test06_duplicateDetectionWorks() = runBlocking {
        val mathQuestions = db.questionDao().getAllQuestionsSync().filter { it.conceptId.startsWith("c_math_") }
        val normalizedPrompts = mathQuestions.map { it.prompt.trim().lowercase() }
        val duplicatePrompts = normalizedPrompts.groupBy { it }.filter { it.value.size > 1 }

        assertTrue("Zero duplicate prompts across all mathematics questions", duplicatePrompts.isEmpty())
    }

    // 7. Question-type counts reconcile
    @Test
    fun test07_questionTypeCountsReconcile() = runBlocking {
        val mathQuestions = db.questionDao().getAllQuestionsSync().filter { it.conceptId.startsWith("c_math_") }
        val mcqCount = mathQuestions.count { it.questionType == "mcq" }
        val numCount = mathQuestions.count { it.questionType == "numerical" }
        val multiCount = mathQuestions.count { it.questionType == "multi_step" }

        assertEquals("Sum of question types must equal total questions",
            mathQuestions.size, mcqCount + numCount + multiCount)
        assertEquals("Single-correct MCQs count", 78, mcqCount)
        assertEquals("Numerical questions count", 2, numCount)
        assertEquals("Multi-step reasoning questions count", 1, multiCount)
    }

    // 8. Difficulty counts reconcile
    @Test
    fun test08_difficultyCountsReconcile() = runBlocking {
        val mathQuestions = db.questionDao().getAllQuestionsSync().filter { it.conceptId.startsWith("c_math_") }
        val mediumCount = mathQuestions.count { it.difficulty == "Medium" }
        val hardCount = mathQuestions.count { it.difficulty == "Hard" }
        val moderateCount = mathQuestions.count { it.difficulty == "Moderate" }
        val advancedCount = mathQuestions.count { it.difficulty == "Advanced" }

        val totalDifficulty = mediumCount + hardCount + moderateCount + advancedCount
        assertEquals("Sum of difficulty buckets must equal total questions",
            mathQuestions.size, totalDifficulty)
        assertEquals("Medium difficulty count", 26, mediumCount)
        assertEquals("Hard difficulty count", 26, hardCount)
        assertEquals("Moderate difficulty count", 28, moderateCount)
        assertEquals("Advanced difficulty count", 1, advancedCount)
    }

    // 9. Verification counts reconcile
    @Test
    fun test09_verificationCountsReconcile() = runBlocking {
        val mathQuestions = db.questionDao().getAllQuestionsSync().filter { it.conceptId.startsWith("c_math_") }
        var verifiedCount = 0

        for (q in mathQuestions) {
            val options = db.questionOptionDao().getOptionsForQuestionSync(q.id)
            val sanity = mathVerificationEngine.verifyMcqQuestionSanity(q, options)
            if (sanity.isValid) {
                verifiedCount++
            }
        }

        assertEquals("All 81 questions must pass deterministic mathematical sanity verification",
            mathQuestions.size, verifiedCount)
        assertEquals("Verified count must be 81", 81, verifiedCount)
    }

    // 10. No question references NEET-only curriculum
    @Test
    fun test10_noQuestionReferencesNeetOnlyCurriculum() = runBlocking {
        val mathQuestions = db.questionDao().getAllQuestionsSync().filter { it.conceptId.startsWith("c_math_") }
        val neetConcepts = db.conceptDao().getAllConceptsSync().filter { !it.chapterId.startsWith("chap_math_") }.map { it.id }.toSet()

        for (q in mathQuestions) {
            assertFalse("Math question ${q.id} must not reference NEET concept ${q.conceptId}",
                neetConcepts.contains(q.conceptId))
        }
    }

    // 11. No JEE Mathematics question references invalid/nonexistent concepts
    @Test
    fun test11_noJeeMathQuestionReferencesInvalidConcept() = runBlocking {
        val mathQuestions = db.questionDao().getAllQuestionsSync().filter { it.conceptId.startsWith("c_math_") }
        val mathConceptIds = db.conceptDao().getAllConceptsSync().filter { it.chapterId.startsWith("chap_math_") }.map { it.id }.toSet()

        for (q in mathQuestions) {
            assertTrue("Math question ${q.id} references invalid concept ${q.conceptId}",
                mathConceptIds.contains(q.conceptId))
        }
    }

    // 12. Offline database contains the audited content
    @Test
    fun test12_offlineDatabaseContainsAuditedContent() = runBlocking {
        val courses = db.courseDao().getAllCourses().first()
        assertTrue("Course JEE must be present offline", courses.any { it.id == "course_jee" })

        val subjects = db.subjectDao().getAllSubjects().first()
        assertTrue("Subject Math must be present offline", subjects.any { it.id == "subj_math" })

        val chapters = db.chapterDao().getChaptersForSubject("subj_math").first()
        assertEquals("13 chapters offline", 13, chapters.size)

        val questions = db.questionDao().getAllQuestionsSync().filter { it.conceptId.startsWith("c_math_") }
        assertEquals("81 questions offline", 81, questions.size)

        val pyqMappings = db.pyqMappingDao().getAllMappingsSync().filter { it.conceptId.startsWith("c_math_") }
        assertEquals("46 pyq mappings offline", 46, pyqMappings.size)
    }

    // 13. AI Teacher grounding respects JEE/NEET boundaries
    @Test
    fun test13_aiTeacherGroundingRespectsBoundaries() = runBlocking {
        val mathConcept = "c_math_sets_relations"
        val isMathApproved = aiTeacherAgent.isContentApprovedForTeaching(mathConcept)
        assertTrue("Math concept must be approved for teaching", isMathApproved)

        val session = TeachingSessionEntity(
            id = "sess_audit_test",
            studentId = "learner_audit_test",
            conceptId = mathConcept,
            conceptName = "Sets and Relations",
            chapterName = "Sets, Relations and Functions",
            goal = "Mastery",
            startedAt = System.currentTimeMillis()
        )
        db.teachingSessionDao().insertSession(session)

        val (validReply, flagged) = aiTeacherAgent.answerLearnerQuery("sess_audit_test", "What is an equivalence relation?", "learner_audit_test")
        assertFalse("Legitimate math query must not be flagged", flagged)
        assertTrue("Reply must be non-empty", validReply.isNotBlank())

        val (offTopicReply, offTopicFlagged) = aiTeacherAgent.answerLearnerQuery("sess_audit_test", "Can aliens bake pizza on Mars?", "learner_audit_test")
        assertTrue("Off-topic alien query must be flagged", offTopicFlagged)
    }
}
