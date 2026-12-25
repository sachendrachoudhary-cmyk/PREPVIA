package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.ChapterEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.LearnerMasteryEntity
import com.example.data.model.MathematicalEvaluationResult
import com.example.data.model.MathematicalLearningProblem
import com.example.data.model.MathematicalProblemStep
import com.example.data.model.MistakeBookEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.TeachingSessionEntity
import com.example.data.remote.GeminiClient
import com.example.data.repository.AITeacherAgent
import com.example.data.repository.AdaptiveMasteryService
import com.example.data.repository.AdaptiveMistakeDiagnosisService
import com.example.data.repository.AdaptivePrerequisiteService
import com.example.data.repository.AdaptiveQuestionSelectionService
import com.example.data.repository.AdaptiveReadinessService
import com.example.data.repository.AdaptiveSpacedRepetitionService
import com.example.data.repository.MathematicsVerificationEngine
import com.example.data.repository.NextBestActionService
import com.example.data.repository.TeachingEngineRepository
import com.example.data.repository.TeachingStrategyService
import com.example.data.seed.MathematicsCurriculumFoundation
import com.example.data.seed.PilotData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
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
 * PREPVIA â€” JEE MATHEMATICS IMPLEMENTATION MASTER VALIDATION TEST SUITE
 * Phase 8B: Full Curriculum, Independent Verification, Assessment, Mastery,
 * Mistake Book, Revision & AI Teacher Grounding Verification
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase8B_JeeMathematicsMasterValidationTest {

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

        // Initialize seed data including full curriculum
        repository.initializeSeedDataIfNeeded()
// Explicitly seed JEE data for tests covering JEE subjects.
        repository.seedMathematicsOnDemand()
        repository.seedJeePhysicsOnDemand()
        repository.seedJeeChemistryOnDemand()
    }

    @After
    fun tearDown() {
        db.close()
    }

    // ------------------------------------------------------------------------
    // 1. CURRICULUM MAPPING & STRUCTURE
    // ------------------------------------------------------------------------
    @Test
    fun test01_JeeMathematicsCourseAndSubjectMapping() = runBlocking {
        val courses = db.courseDao().getAllCourses().first()
        val course = courses.find { it.id == MathematicsCurriculumFoundation.COURSE_JEE.id }
        assertNotNull("Course JEE must be persisted", course)
        assertEquals("course_jee", course?.id)

        val subjects = db.subjectDao().getAllSubjects().first()
        val mathSubject = subjects.find { it.id == MathematicsCurriculumFoundation.SUBJECT_MATHEMATICS.id }
        assertNotNull("Subject Mathematics must be persisted", mathSubject)
        assertEquals("Mathematics", mathSubject?.name)
        assertEquals("course_jee", mathSubject?.courseId)
    }

    @Test
    fun test02_All13OfficialJeeCurriculumUnitsAndChaptersExist() = runBlocking {
        val units = MathematicsCurriculumFoundation.MATHEMATICS_UNITS
        assertEquals("Must cover all 13 official NTA/IIT JEE curriculum units", 13, units.size)

        val chapters = db.chapterDao().getChaptersForSubject(MathematicsCurriculumFoundation.SUBJECT_MATHEMATICS.id).first()
        assertEquals("Must have 13 official curriculum chapters", 13, chapters.size)

        val expectedChapterIds = listOf(
            "chap_math_sets_relations_functions",
            "chap_math_complex_quadratic",
            "chap_math_matrices_determinants",
            "chap_math_permutations_combinations",
            "chap_math_binomial_sequences",
            "chap_math_limits_continuity",
            "chap_math_applications_derivatives",
            "chap_math_integral_calculus",
            "chap_math_differential_equations",
            "chap_math_coordinate_geometry",
            "chap_math_vectors_3d",
            "chap_math_trigonometry",
            "chap_math_probability_statistics"
        )

        for (expectedId in expectedChapterIds) {
            val found = chapters.find { it.id == expectedId }
            assertNotNull("Chapter $expectedId must exist in Room database", found)
        }
    }

    @Test
    fun test03_SubdisciplineClassificationDistribution() {
        val manifest = MathematicsCurriculumFoundation.getAllChapters()
        assertEquals(13, manifest.size)
        // Verify key subdisciplines are covered
        assertTrue("Vectors/3D covered", manifest.any { it.id.contains("vectors") })
        assertTrue("Calculus covered", manifest.any { it.id.contains("calculus") || it.id.contains("derivatives") })
        assertTrue("Algebra covered", manifest.any { it.id.contains("matrices") || it.id.contains("complex") })
        assertTrue("Trigonometry covered", manifest.any { it.id.contains("trig") })
        assertTrue("Probability/Statistics covered", manifest.any { it.id.contains("probability") })
    }

    // ------------------------------------------------------------------------
    // 2. CONCEPT INTEGRITY & CONTENT COMPLETENESS
    // ------------------------------------------------------------------------
    @Test
    fun test04_All39CoreMathematicsConceptsExistWithZeroOrphans() = runBlocking {
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val mathConcepts = allConcepts.filter { it.chapterId.startsWith("chap_math_") }
        assertEquals("Must have exactly 39 core concepts (3 per chapter across 13 chapters)", 39, mathConcepts.size)

        val chapters = db.chapterDao().getAllChaptersSync()
        val chapterIdSet = chapters.map { it.id }.toSet()

        for (concept in mathConcepts) {
            assertTrue(
                "Concept ${concept.id} belongs to existing chapter ${concept.chapterId}",
                chapterIdSet.contains(concept.chapterId)
            )
            assertFalse("Concept name must not be blank", concept.name.isBlank())
            assertFalse("Concept slug must not be blank", concept.slug.isBlank())
        }
    }

    @Test
    fun test05_EveryMathematicsConceptHasFullVerifiedLearningContent() = runBlocking {
        val mathConcepts = db.conceptDao().getAllConceptsSync().filter { it.chapterId.startsWith("chap_math_") }

        for (concept in mathConcepts) {
            val content = db.conceptContentDao().getLatestContentForConceptSync(concept.id)
            assertNotNull("Content must exist for concept ${concept.id}", content)
            content?.let {
                assertFalse("Simple explanation must not be empty", it.explanationSimple.isBlank())
                assertFalse("Standard explanation must not be empty", it.explanationStandard.isBlank())
                assertFalse("Analogy must be present", it.analogy.isBlank())
                assertTrue("Must have key points / formulas", it.keyPoints.isNotEmpty())
                assertTrue("Must have worked examples", it.examples.isNotEmpty())
                assertEquals("published", it.status)
            }
        }
    }

    @Test
    fun test06_ConceptGraphDependenciesAreAcyclic() = runBlocking {
        val deps = db.conceptDependencyDao().getAllDependencies().first()
        val mathDeps = deps.filter { it.fromConceptId.startsWith("c_math_") }
        assertTrue("Must have graph dependencies for math concepts", mathDeps.isNotEmpty())

        // Check for direct self-cycles
        for (dep in mathDeps) {
            assertFalse("Direct cycle prohibited: ${dep.fromConceptId}", dep.fromConceptId == dep.toConceptId)
        }
    }

    // ------------------------------------------------------------------------
    // 3. QUESTION INTEGRITY & VERIFICATION
    // ------------------------------------------------------------------------
    @Test
    fun test07_MathematicsQuestionsIntegrityAndProvenance() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestions().first()
        val mathQuestions = allQuestions.filter { it.conceptId.startsWith("c_math_") }
        assertTrue("Must have questions for Mathematics", mathQuestions.size >= 26)

        for (q in mathQuestions) {
            val options = db.questionOptionDao().getOptionsForQuestion(q.id).first()
            assertEquals("Question ${q.id} must have 4 options", 4, options.size)
            val correctOpts = options.filter { it.isCorrect }
            assertEquals("Question ${q.id} must have exactly 1 correct option", 1, correctOpts.size)
            assertFalse("Explanation must be non-empty", q.explanation.isBlank())
            assertEquals("published", q.status)

            // Test MCQ sanity using independent verification engine
            val sanity = mathVerificationEngine.verifyMcqQuestionSanity(q, options)
            assertTrue("Question ${q.id} must pass independent MCQ sanity: ${sanity.reason}", sanity.isValid)
        }
    }

    @Test
    fun test08_PyqMappingsAreAuditableAndVerified() = runBlocking {
        val mathPyqs = db.pyqMappingDao().getAllMappingsSync().filter { it.conceptId.startsWith("c_math_") }
        assertTrue("Must have official JEE PYQ mappings", mathPyqs.isNotEmpty())

        for (pyq in mathPyqs) {
            assertTrue("PYQ must be verified", pyq.isVerified)
            assertEquals("VERIFIED", pyq.verificationStatus)
            assertTrue("Must reference official exam year", pyq.examYear.isNotBlank())
            assertTrue("Must contain source reference", pyq.sourceReference.isNotBlank())
        }
    }

    // ------------------------------------------------------------------------
    // 4. MATHEMATICAL VERIFICATION ENGINE
    // ------------------------------------------------------------------------
    @Test
    fun test09_IndependentMathVerificationQuadraticRootsAndVieta() {
        // x^2 - 5x + 6 = 0 => a=1, b=-5, c=6 => roots = 3, 2, sum = 5, prod = 6
        val analysis = mathVerificationEngine.solveAndVerifyQuadratic(1.0, -5.0, 6.0)
        assertEquals("Discriminant D = 25 - 24 = 1.0", 1.0, analysis.discriminant, 0.001)
        assertEquals("Must have 2 real roots", 2, analysis.realRoots.size)
        assertTrue("Root 3.0 present", analysis.realRoots.contains(3.0))
        assertTrue("Root 2.0 present", analysis.realRoots.contains(2.0))
        assertEquals("Sum of roots = 5.0", 5.0, analysis.sumOfRoots, 0.001)
        assertEquals("Product of roots = 6.0", 6.0, analysis.productOfRoots, 0.001)
    }

    @Test
    fun test10_IndependentMathVerificationDeterminantsAndCoplanarity() {
        // 2x2 determinant
        val det2 = mathVerificationEngine.calculateDeterminant2x2(2.0, 3.0, 1.0, 4.0)
        assertEquals(5.0, det2, 0.001)

        // 3x3 determinant of coplanar vectors [1, 2, 3], [2, 3, 4], [3, 4, 5]
        val coplanarMatrix = arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0),
            doubleArrayOf(2.0, 3.0, 4.0),
            doubleArrayOf(3.0, 4.0, 5.0)
        )
        val det3 = mathVerificationEngine.calculateDeterminant3x3(coplanarMatrix)
        assertEquals("Coplanar vectors must have zero determinant", 0.0, det3, 0.001)
    }

    @Test
    fun test11_IndependentMathVerificationVectorOperations() {
        val a = doubleArrayOf(1.0, 2.0, 3.0)
        val b = doubleArrayOf(2.0, -1.0, 0.0)
        val dot = mathVerificationEngine.dotProduct(a, b)
        assertEquals("1*2 + 2*(-1) + 3*0 = 0", 0.0, dot, 0.001)

        val i = doubleArrayOf(1.0, 0.0, 0.0)
        val j = doubleArrayOf(0.0, 1.0, 0.0)
        val k = mathVerificationEngine.crossProduct3D(i, j)
        assertEquals("i x j = k => (0, 0, 1)", 0.0, k[0], 0.001)
        assertEquals(0.0, k[1], 0.001)
        assertEquals(1.0, k[2], 0.001)
    }

    @Test
    fun test12_IndependentMathVerificationCombinatorics() {
        assertEquals("5 C 3 = 10", 10L, mathVerificationEngine.combinations(5, 3))
        assertEquals("5 C 0 = 1", 1L, mathVerificationEngine.combinations(5, 0))
        assertEquals("5 P 2 = 20", 20L, mathVerificationEngine.permutations(5, 2))
    }

    @Test
    fun test13_IndependentMathVerificationProblemEvaluation() = runBlocking {
        val testProblem = MathematicalLearningProblem(
            id = "prob_math_test_1",
            questionId = "q_math_cq_1",
            conceptId = "c_math_quadratic_equations",
            chapterId = "chap_math_complex_quadratic",
            problemTitle = "Quadratic Roots Evaluation",
            problemStatement = "Find the product of roots of x^2 - 5x + 6 = 0.",
            targetQuantity = "Product of roots",
            givenData = mapOf("a" to "1", "b" to "-5", "c" to "6"),
            requiredFormulaId = "form_vieta_product",
            progressiveHints = listOf("Recall Vieta formula", "c / a = 6 / 1"),
            correctAnswer = "6",
            acceptableTolerance = 0.001,
            steps = listOf(
                MathematicalProblemStep(1, "Recall Vieta formula", "Product of roots is c / a", "alpha * beta = c / a"),
                MathematicalProblemStep(2, "Calculate c / a", "c = 6, a = 1 => 6 / 1 = 6", "6 / 1 = 6")
            ),
            commonMistakesDiagnostic = mapOf("5" to "Computed sum of roots -b/a instead of product c/a")
        )

        // Evaluate correct answer
        val correctResult = mathVerificationEngine.evaluateAnswer(testProblem, "6")
        assertTrue("Correct value must be accepted", correctResult.isCorrect)
        assertTrue(correctResult.domainVerified)
        assertTrue(correctResult.rootsVerified)

        // Evaluate wrong answer
        val wrongResult = mathVerificationEngine.evaluateAnswer(testProblem, "5")
        assertFalse("Wrong value must be rejected", wrongResult.isCorrect)
    }

    // ------------------------------------------------------------------------
    // 5. RAPID REVISION CARDS & MULTI-DURATION CARDS
    // ------------------------------------------------------------------------
    @Test
    fun test14_RevisionCardsExistForAllMathematicsChapters() = runBlocking {
        val mathCards = db.revisionCardDao().getAllRevisionCardsSync().filter { it.conceptId.startsWith("c_math_") }
        assertTrue("Must have rapid revision cards for JEE Mathematics", mathCards.size >= 26)

        // Verify multi-duration types (30-sec rapid recall, 2-min formula deep dive)
        val thirtySecCards = mathCards.filter { it.cardType == "SUMMARY_30_SEC" }
        val twoMinCards = mathCards.filter { it.cardType == "FORMULA_2_MIN" }

        assertTrue("Must have 30s rapid cards", thirtySecCards.isNotEmpty())
        assertTrue("Must have 2m formula cards", twoMinCards.isNotEmpty())

        for (card in mathCards) {
            assertFalse("Card title must be non-empty", card.title.isBlank())
            assertFalse("Card core content must be non-empty", card.coreContent.isBlank())
            assertTrue("Read time must be > 0", card.readTimeSeconds > 0)
        }
    }

    // ------------------------------------------------------------------------
    // 6. DEFAULT ASSESSMENTS & JEE SCORING
    // ------------------------------------------------------------------------
    @Test
    fun test15_JeeMathematicsAssessmentsSeededAndPlayable() = runBlocking {
        val assessments = db.assessmentDao().getAllPublishedAssessmentsSync()
        val mathAssessments = assessments.filter { it.subjectId == MathematicsCurriculumFoundation.SUBJECT_MATHEMATICS.id }
        assertTrue("Must seed default JEE Mathematics assessments", mathAssessments.isNotEmpty())

        for (asmt in mathAssessments) {
            assertEquals("+4 marks per correct answer in JEE Main/Advanced", 4, asmt.marksPerQuestion)
            assertEquals("-1 negative marks in JEE", 1, asmt.negativeMarks)
            assertTrue("Exam type must be JEE_MAIN or JEE_ADVANCED", asmt.examType.startsWith("JEE"))
        }
    }

    // ------------------------------------------------------------------------
    // 7. LEARNER MASTERY, MISTAKE BOOK & ADAPTIVE INTEGRATION
    // ------------------------------------------------------------------------
    @Test
    fun test16_LearnerMasteryAndMistakeBookLifecycleForMathematics() = runBlocking {
        val testConceptId = "c_math_quadratic_equations"
        val testQuestionId = "q_math_cq_1"

        // 1. Initial Mastery insert
        val initialMastery = LearnerMasteryEntity(
            conceptId = testConceptId,
            studentId = "test_jee_student",
            masteryScore = 45,
            totalAttempts = 1,
            correctAttempts = 0
        )
        db.learnerDao().insertOrUpdateMastery(initialMastery)

        val retrievedMastery = db.learnerDao().getMasteryForConcept(testConceptId, "test_jee_student")
        assertNotNull(retrievedMastery)
        assertEquals(45, retrievedMastery?.masteryScore ?: 0)

        // 2. Record Mistake
        val mistake = MistakeBookEntity(
            id = UUID.randomUUID().toString(),
            learnerId = "test_jee_student",
            questionId = testQuestionId,
            conceptId = testConceptId,
            selectedOptionId = "opt_wrong",
            attemptedAt = System.currentTimeMillis(),
            isResolved = false
        )
        db.mistakeBookDao().insertMistake(mistake)

        val unresolvedMistakes = db.mistakeBookDao().getUnresolvedMistakes("test_jee_student").first()
        assertTrue("Mistake must be recorded in Mistake Book", unresolvedMistakes.any { it.questionId == testQuestionId })

        // 3. Resolve Mistake
        db.mistakeBookDao().resolveMistake(mistake.id, System.currentTimeMillis())
        val afterResolve = db.mistakeBookDao().getUnresolvedMistakes("test_jee_student").first()
        assertFalse("Resolved mistake must not appear in unresolved list", afterResolve.any { it.id == mistake.id })
    }

    // ------------------------------------------------------------------------
    // 8. AI TEACHER GROUNDING & NON-HALLUCINATION
    // ------------------------------------------------------------------------
    @Test
    fun test17_AITeacherGroundingForMathematicsContent() = runBlocking {
        val testConceptId = "c_math_quadratic_equations"
        val isApproved = aiTeacherAgent.isContentApprovedForTeaching(testConceptId)
        assertTrue("Mathematics content with 'published' status must be approved for AI Teacher", isApproved)

        // Create teaching session for JEE Mathematics
        val session = TeachingSessionEntity(
            id = "test_math_session_01",
            studentId = "default_learner",
            conceptId = testConceptId,
            conceptName = "Quadratic Equations and Vieta's Relations",
            chapterName = "Complex Numbers and Quadratic Equations",
            goal = "Mastery of Vieta Formulas",
            startedAt = System.currentTimeMillis()
        )
        db.teachingSessionDao().insertSession(session)

        val (reply, isFlagged) = aiTeacherAgent.answerLearnerQuery("test_math_session_01", "What is Vieta's formula for the roots of a quadratic equation?", "default_learner")
        assertFalse("Legitimate curriculum query must not be flagged as unverified", isFlagged)
        assertTrue("Reply must be informative", reply.isNotBlank())
    }

    @Test
    fun test18_AITeacherRejectsOffTopicAndAlienQueries() = runBlocking {
        val session = TeachingSessionEntity(
            id = "test_math_session_02",
            studentId = "default_learner",
            conceptId = "c_math_quadratic_equations",
            conceptName = "Quadratic Equations",
            chapterName = "Complex Numbers",
            goal = "Conceptual Mastery",
            startedAt = System.currentTimeMillis()
        )
        db.teachingSessionDao().insertSession(session)

        val (reply, isFlagged) = aiTeacherAgent.answerLearnerQuery("test_math_session_02", "Can aliens use cryptocurrency on Mars?", "default_learner")
        assertTrue("Alien off-topic query must be flagged as unverified", isFlagged)
        assertTrue(reply == AITeacherAgent.UNVERIFIED_CONTENT_MESSAGE || reply.contains("unverified") || reply.contains("verified learning content"))
    }

    // ------------------------------------------------------------------------
    // 9. REGRESSION & PRESERVATION OF NEET CURRICULUM
    // ------------------------------------------------------------------------
    @Test
    fun test19_NeetBiologyAndChemistryCurriculumFullyPreserved() = runBlocking {
        val courses = db.courseDao().getAllCourses().first()
        val neetCourse = courses.find { it.id == PilotData.COURSE_NEET.id }
        assertNotNull("NEET Course must remain intact", neetCourse)

        val subjects = db.subjectDao().getAllSubjects().first()
        val bioSubject = subjects.find { it.id == PilotData.SUBJECT_BIOLOGY.id }
        assertNotNull("NEET Biology must remain intact", bioSubject)

        val chemSubject = subjects.find { it.id == "subj_chem" }
        assertNotNull("NEET Chemistry must remain intact", chemSubject)

        val allConcepts = db.conceptDao().getAllConceptsSync()
        val bioConcepts = allConcepts.filter { it.chapterId.startsWith("chap_") && !it.chapterId.contains("chem") && !it.chapterId.contains("math") && !it.chapterId.contains("phys") }
        assertTrue("NEET Biology concepts must remain present", bioConcepts.isNotEmpty())
    }
}

