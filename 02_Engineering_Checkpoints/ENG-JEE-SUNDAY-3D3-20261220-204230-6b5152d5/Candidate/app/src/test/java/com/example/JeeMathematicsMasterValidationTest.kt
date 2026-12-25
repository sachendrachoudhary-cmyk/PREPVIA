package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.remote.GeminiClient
import com.example.data.repository.*
import com.example.data.seed.MathematicsCurriculumFoundation
import com.example.data.seed.MathematicsFormulaCatalog
import com.example.data.seed.PilotData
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
 * PREPVIA â€” JEE MATHEMATICS MASTER VALIDATION TEST SUITE
 * Complete Implementation & Evidence Validation
 * Validates:
 * 1. JEE Main Mathematics curriculum exists
 * 2. JEE Advanced Mathematics curriculum exists
 * 3. Expected chapters exist
 * 4. Topics exist
 * 5. Concepts exist
 * 6. Formulas exist
 * 7. Questions exist
 * 8. JEE Main question types
 * 9. JEE Advanced question types
 * 10. Answer validation
 * 11. Deterministic mathematical verification
 * 12. PYQ/reference mapping integrity
 * 13. Prerequisite integrity
 * 14. Mastery integration
 * 15. Mistake-book integration
 * 16. Adaptive-learning integration
 * 17. Revision integration
 * 18. AI Teacher grounding
 * 19. Offline operation
 * 20. NEET/JEE isolation
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class JeeMathematicsMasterValidationTest {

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

        // Seed comprehensive curriculum
        repository.initializeSeedDataIfNeeded()

        // These tests validate JEE curriculum explicitly.
        // Keep JEE seeding separate from general initialization.
        repository.seedMathematicsOnDemand()
        repository.seedJeePhysicsOnDemand()
        repository.seedJeeChemistryOnDemand()
    }

    @After
    fun tearDown() {
        db.close()
    }

    // ------------------------------------------------------------------------
    // 1. JEE Main Mathematics curriculum exists
    // ------------------------------------------------------------------------
    @Test
    fun test01_jeeMainMathematicsCurriculumExists() = runBlocking {
        val course = db.courseDao().getAllCourses().first().find { it.id == "course_jee" }
        assertNotNull("JEE Course must exist", course)

        val subject = db.subjectDao().getAllSubjects().first().find { it.id == "subj_math" }
        assertNotNull("Subject Mathematics must exist with ID subj_math", subject)
        assertEquals("Mathematics", subject?.name)
        assertEquals("course_jee", subject?.courseId)

        val assessments = db.assessmentDao().getAllPublishedAssessmentsSync()
        val jeeMainMathAssessments = assessments.filter {
            it.subjectId == "subj_math" && it.examType == "JEE_MAIN"
        }
        assertTrue("Must have published JEE Main Mathematics assessments", jeeMainMathAssessments.isNotEmpty())
    }

    // ------------------------------------------------------------------------
    // 2. JEE Advanced Mathematics curriculum exists
    // ------------------------------------------------------------------------
    @Test
    fun test02_jeeAdvancedMathematicsCurriculumExists() = runBlocking {
        val assessments = db.assessmentDao().getAllPublishedAssessmentsSync()
        val jeeAdvMathAssessments = assessments.filter {
            it.subjectId == "subj_math" && it.examType == "JEE_ADVANCED"
        }
        assertTrue("Must have published JEE Advanced Mathematics assessments", jeeAdvMathAssessments.isNotEmpty())

        val mathContents = db.conceptContentDao().getAllContents().first()
        val advancedContentCount = mathContents.count {
            it.conceptId.startsWith("c_math_") && it.explanationAdvanced.isNotBlank()
        }
        assertTrue("Must have dedicated JEE Advanced depth content for concepts", advancedContentCount >= 13)
    }

    // ------------------------------------------------------------------------
    // 3. Expected chapters exist
    // ------------------------------------------------------------------------
    @Test
    fun test03_expectedChaptersExist() = runBlocking {
        val chapters = db.chapterDao().getChaptersForSubject("subj_math").first()
        assertEquals("Must have exactly 13 official curriculum chapters", 13, chapters.size)

        val expectedIds = listOf(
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
        for (id in expectedIds) {
            val chapter = chapters.find { it.id == id }
            assertNotNull("Chapter $id must be present in database", chapter)
            assertFalse("Chapter name must not be blank", chapter!!.name.isBlank())
        }
    }

    // ------------------------------------------------------------------------
    // 4. Topics exist
    // ------------------------------------------------------------------------
    @Test
    fun test04_topicsExist() {
        val units = MathematicsCurriculumFoundation.MATHEMATICS_UNITS
        assertEquals("Must cover 13 official NTA curriculum units", 13, units.size)
        assertTrue("Class XI units present", units.any { it.classLevel == "Class XI" })
        assertTrue("Class XII units present", units.any { it.classLevel == "Class XII" })
        for (unit in units) {
            assertFalse("Unit number must not be blank", unit.unitNumber.isBlank())
            assertFalse("Unit title must not be blank", unit.unitTitle.isBlank())
        }
    }

    // ------------------------------------------------------------------------
    // 5. Concepts exist
    // ------------------------------------------------------------------------
    @Test
    fun test05_conceptsExist() = runBlocking {
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val mathConcepts = allConcepts.filter { it.chapterId.startsWith("chap_math_") }
        assertEquals("Must have exactly 39 concepts (3 per chapter across 13 chapters)", 39, mathConcepts.size)

        val chapters = db.chapterDao().getAllChaptersSync().map { it.id }.toSet()
        for (c in mathConcepts) {
            assertTrue("Concept ID must start with c_math_: ${c.id}", c.id.startsWith("c_math_"))
            assertTrue("Concept must reference existing chapter: ${c.chapterId}", chapters.contains(c.chapterId))
            assertFalse("Concept slug must not be blank", c.slug.isBlank())
        }
    }

    // ------------------------------------------------------------------------
    // 6. Formulas exist
    // ------------------------------------------------------------------------
    @Test
    fun test06_formulasExist() {
        val formulas = MathematicsFormulaCatalog.FORMULAS
        assertTrue("Formula catalog must have at least 20 formulas", formulas.size >= 20)

        for (f in formulas) {
            assertTrue("Formula ID must start with form_math_: ${f.id}", f.id.startsWith("form_math_"))
            assertFalse("Formula name must not be blank", f.formulaName.isBlank())
            assertFalse("Formula expression must not be blank", f.formulaExpression.isBlank())
            assertFalse("LaTeX expression must not be blank", f.latexOrFormatted.isBlank())
            assertTrue("Variable definitions must be populated", f.variableDefinitions.isNotEmpty())
            assertTrue("Domain restrictions must be specified", f.domainRestrictions.isNotEmpty())
        }
    }

    // ------------------------------------------------------------------------
    // 7. Questions exist
    // ------------------------------------------------------------------------
    @Test
    fun test07_questionsExist() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestionsSync()
        val mathQuestions = allQuestions.filter { it.conceptId.startsWith("c_math_") }
        assertTrue("Must have at least 39 verified mathematics questions", mathQuestions.size >= 39)

        for (q in mathQuestions) {
            val options = db.questionOptionDao().getOptionsForQuestionSync(q.id)
            assertEquals("Question ${q.id} must have 4 options", 4, options.size)
            val correctCount = options.count { it.isCorrect }
            assertEquals("Question ${q.id} must have exactly 1 correct option", 1, correctCount)
            assertFalse("Question prompt must not be blank", q.prompt.isBlank())
            assertFalse("Question explanation must not be blank", q.explanation.isBlank())
            assertEquals("published", q.status)
        }
    }

    // ------------------------------------------------------------------------
    // 8. JEE Main question types
    // ------------------------------------------------------------------------
    @Test
    fun test08_jeeMainQuestionTypes() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestionsSync().filter { it.conceptId.startsWith("c_math_") }
        val mainQuestions = allQuestions.filter { it.aiProvider.contains("JEE Main", ignoreCase = true) }
        assertTrue("Must have dedicated JEE Main questions", mainQuestions.isNotEmpty())

        val mock = db.assessmentDao().getAssessmentById("asmt_jee_math_full_mock")
        assertNotNull("JEE Main full mock must exist", mock)
        assertEquals(4, mock!!.marksPerQuestion)
        assertEquals(1, mock.negativeMarks)
        assertEquals("JEE_MAIN", mock.examType)
    }

    // ------------------------------------------------------------------------
    // 9. JEE Advanced question types
    // ------------------------------------------------------------------------
    @Test
    fun test09_jeeAdvancedQuestionTypes() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestionsSync().filter { it.conceptId.startsWith("c_math_") }
        val advQuestions = allQuestions.filter { it.aiProvider.contains("JEE Advanced", ignoreCase = true) }
        assertTrue("Must have dedicated JEE Advanced questions requiring multi-step reasoning", advQuestions.isNotEmpty())

        val advSprint = db.assessmentDao().getAssessmentById("asmt_jee_math_calculus_adv")
        assertNotNull("JEE Advanced sprint assessment must exist", advSprint)
        assertEquals("JEE_ADVANCED", advSprint!!.examType)
    }

    // ------------------------------------------------------------------------
    // 10. Answer validation
    // ------------------------------------------------------------------------
    @Test
    fun test10_answerValidation() = runBlocking {
        val testProblem = MathematicalLearningProblem(
            id = "prob_math_val_test",
            questionId = "q_math_cq_1",
            conceptId = "c_math_quadratic_equations",
            chapterId = "chap_math_complex_quadratic",
            problemTitle = "Quadratic Roots Product Evaluation",
            problemStatement = "Find the product of roots of x^2 - 5x + 6 = 0.",
            targetQuantity = "Product of roots",
            givenData = mapOf("a" to "1", "b" to "-5", "c" to "6"),
            requiredFormulaId = "form_math_newtons_sum",
            progressiveHints = listOf("Use c/a", "c=6, a=1 => 6"),
            correctAnswer = "6",
            acceptableTolerance = 0.001,
            steps = listOf(
                MathematicalProblemStep(1, "Apply Vieta", "Product is c / a", "6 / 1 = 6")
            ),
            commonMistakesDiagnostic = mapOf("5" to "Computed sum of roots instead of product")
        )

        // Exact match
        val resCorrect = mathVerificationEngine.evaluateAnswer(testProblem, "6")
        assertTrue(resCorrect.isCorrect)
        assertTrue(resCorrect.domainVerified)
        assertTrue(resCorrect.rootsVerified)

        // Tolerant numeric match
        val resTolerant = mathVerificationEngine.evaluateAnswer(testProblem, "6.0001")
        assertTrue(resTolerant.isCorrect)

        // Wrong answer diagnosis
        val resWrong = mathVerificationEngine.evaluateAnswer(testProblem, "5")
        assertFalse(resWrong.isCorrect)
        assertTrue(resWrong.diagnosticFeedback.contains("sum") || resWrong.diagnosticFeedback.contains("Vieta") || resWrong.diagnosticFeedback.isNotBlank())
    }

    // ------------------------------------------------------------------------
    // 11. Deterministic mathematical verification
    // ------------------------------------------------------------------------
    @Test
    fun test11_deterministicMathematicalVerification() {
        // Vieta quadratic roots
        val quad = mathVerificationEngine.solveAndVerifyQuadratic(1.0, -7.0, 12.0)
        assertEquals(1.0, quad.discriminant, 0.001)
        assertEquals(2, quad.realRoots.size)
        assertTrue(quad.realRoots.contains(4.0))
        assertTrue(quad.realRoots.contains(3.0))
        assertEquals(7.0, quad.sumOfRoots, 0.001)
        assertEquals(12.0, quad.productOfRoots, 0.001)

        // 2x2 determinant: |[3, 2], [1, 4]| = 12 - 2 = 10
        val det2 = mathVerificationEngine.calculateDeterminant2x2(3.0, 2.0, 1.0, 4.0)
        assertEquals(10.0, det2, 0.001)

        // 3x3 determinant
        val matrix = arrayOf(
            doubleArrayOf(1.0, 0.0, 0.0),
            doubleArrayOf(0.0, 2.0, 0.0),
            doubleArrayOf(0.0, 0.0, 3.0)
        )
        val det3 = mathVerificationEngine.calculateDeterminant3x3(matrix)
        assertEquals(6.0, det3, 0.001)

        // Vectors
        val dot = mathVerificationEngine.dotProduct(doubleArrayOf(1.0, 2.0), doubleArrayOf(3.0, 4.0))
        assertEquals(11.0, dot, 0.001)

        val cross = mathVerificationEngine.crossProduct3D(doubleArrayOf(1.0, 0.0, 0.0), doubleArrayOf(0.0, 1.0, 0.0))
        assertEquals(0.0, cross[0], 0.001)
        assertEquals(0.0, cross[1], 0.001)
        assertEquals(1.0, cross[2], 0.001)

        // Combinatorics
        assertEquals(10L, mathVerificationEngine.combinations(5, 3))
        assertEquals(20L, mathVerificationEngine.permutations(5, 2))
    }

    // ------------------------------------------------------------------------
    // 12. PYQ / reference mapping integrity
    // ------------------------------------------------------------------------
    @Test
    fun test12_pyqReferenceMappingIntegrity() = runBlocking {
        val pyqs = db.pyqMappingDao().getAllMappingsSync().filter { it.conceptId.startsWith("c_math_") }
        assertTrue("Must have authentic JEE PYQ mappings", pyqs.isNotEmpty())

        val questions = db.questionDao().getAllQuestionsSync().map { it.id }.toSet()
        for (pyq in pyqs) {
            assertTrue("PYQ question ID must exist in database: ${pyq.questionId}", questions.contains(pyq.questionId))
            assertTrue("PYQ must be verified", pyq.isVerified)
            assertEquals("VERIFIED", pyq.verificationStatus)
            assertFalse("Exam year must not be blank", pyq.examYear.isBlank())
            assertFalse("Source reference must not be blank", pyq.sourceReference.isBlank())
        }
    }

    // ------------------------------------------------------------------------
    // 13. Prerequisite integrity
    // ------------------------------------------------------------------------
    @Test
    fun test13_prerequisiteIntegrity() = runBlocking {
        val deps = db.conceptDependencyDao().getAllDependencies().first()
        val mathDeps = deps.filter { it.fromConceptId.startsWith("c_math_") }
        assertTrue("Must have DAG graph dependencies for mathematics", mathDeps.isNotEmpty())

        val concepts = db.conceptDao().getAllConceptsSync().map { it.id }.toSet()
        for (dep in mathDeps) {
            assertTrue("From-concept must exist: ${dep.fromConceptId}", concepts.contains(dep.fromConceptId))
            assertTrue("To-concept must exist: ${dep.toConceptId}", concepts.contains(dep.toConceptId))
            assertNotEquals("Self-loops are forbidden", dep.fromConceptId, dep.toConceptId)
        }
    }

    // ------------------------------------------------------------------------
    // 14. Mastery integration
    // ------------------------------------------------------------------------
    @Test
    fun test14_masteryIntegration() = runBlocking {
        val conceptId = "c_math_quadratic_equations"
        val studentId = "student_jee_mastery"

        val initial = LearnerMasteryEntity(
            conceptId = conceptId,
            studentId = studentId,
            masteryScore = 50,
            totalAttempts = 2,
            correctAttempts = 1
        )
        db.learnerDao().insertOrUpdateMastery(initial)

        val retrieved = db.learnerDao().getMasteryForConcept(conceptId, studentId)
        assertNotNull(retrieved)
        assertEquals(50, retrieved?.masteryScore)

        // Update score
        val updated = initial.copy(masteryScore = 85, correctAttempts = 3, totalAttempts = 4)
        db.learnerDao().insertOrUpdateMastery(updated)

        val retrievedUpdated = db.learnerDao().getMasteryForConcept(conceptId, studentId)
        assertEquals(85, retrievedUpdated?.masteryScore)
    }

    // ------------------------------------------------------------------------
    // 15. Mistake-book integration
    // ------------------------------------------------------------------------
    @Test
    fun test15_mistakeBookIntegration() = runBlocking {
        val studentId = "student_jee_mistake"
        val qId = "q_math_cq_1"
        val cId = "c_math_quadratic_equations"

        val mistake = MistakeBookEntity(
            id = UUID.randomUUID().toString(),
            learnerId = studentId,
            questionId = qId,
            conceptId = cId,
            selectedOptionId = "opt_wrong",
            attemptedAt = System.currentTimeMillis(),
            isResolved = false
        )
        db.mistakeBookDao().insertMistake(mistake)

        val unresolved = db.mistakeBookDao().getUnresolvedMistakes(studentId).first()
        assertTrue("Mistake must be recorded in Mistake Book", unresolved.any { it.id == mistake.id })

        db.mistakeBookDao().resolveMistake(mistake.id, System.currentTimeMillis())
        val afterResolve = db.mistakeBookDao().getUnresolvedMistakes(studentId).first()
        assertFalse("Resolved mistake must be cleared from unresolved list", afterResolve.any { it.id == mistake.id })
    }

    // ------------------------------------------------------------------------
    // 16. Adaptive-learning integration
    // ------------------------------------------------------------------------
    @Test
    fun test16_adaptiveLearningIntegration() = runBlocking {
        val studentId = "student_jee_adaptive"
        val cId = "c_math_integral_calculus"

        // Mark concept with low mastery
        db.learnerDao().insertOrUpdateMastery(
            LearnerMasteryEntity(
                conceptId = "c_math_indefinite_integration",
                studentId = studentId,
                masteryScore = 20,
                totalAttempts = 3,
                correctAttempts = 0
            )
        )

        val weak = readinessService.computeOverallReadiness(studentId)
        assertNotNull(weak)
        assertTrue("Readiness metric must be calculated", weak.overallBiologyReadiness >= 0.0)
    }

    // ------------------------------------------------------------------------
    // 17. Revision integration
    // ------------------------------------------------------------------------
    @Test
    fun test17_revisionIntegration() = runBlocking {
        val mathCards = db.revisionCardDao().getAllRevisionCardsSync().filter { it.conceptId.startsWith("c_math_") }
        assertTrue("Must have rapid revision cards for JEE Mathematics", mathCards.size >= 26)

        val thirtySec = mathCards.filter { it.cardType == "SUMMARY_30_SEC" }
        val twoMin = mathCards.filter { it.cardType == "FORMULA_2_MIN" }

        assertTrue("Must have 30s rapid recall cards", thirtySec.isNotEmpty())
        assertTrue("Must have 2m formula cards", twoMin.isNotEmpty())
        for (c in mathCards) {
            assertFalse("Title must not be empty", c.title.isBlank())
            assertFalse("Core content must not be empty", c.coreContent.isBlank())
        }
    }

    // ------------------------------------------------------------------------
    // 18. AI Teacher grounding
    // ------------------------------------------------------------------------
    @Test
    fun test18_aiTeacherGrounding() = runBlocking {
        val conceptId = "c_math_quadratic_equations"
        val isApproved = aiTeacherAgent.isContentApprovedForTeaching(conceptId)
        assertTrue("Published JEE Math content must be approved for AI Teacher", isApproved)

        val session = TeachingSessionEntity(
            id = "test_math_grounding_sess",
            studentId = "student_test_grounding",
            conceptId = conceptId,
            conceptName = "Quadratic Equations",
            chapterName = "Complex Numbers and Quadratic Equations",
            goal = "Mastery",
            startedAt = System.currentTimeMillis()
        )
        db.teachingSessionDao().insertSession(session)

        val (validReply, flagged) = aiTeacherAgent.answerLearnerQuery("test_math_grounding_sess", "Explain Vieta's formula for product of roots.", "student_test_grounding")
        assertFalse("Legitimate curriculum query must not be flagged", flagged)
        assertTrue("Reply must be informative", validReply.isNotBlank())

        val (alienReply, alienFlagged) = aiTeacherAgent.answerLearnerQuery("test_math_grounding_sess", "How do I bake sourdough pizza on Jupiter?", "student_test_grounding")
        assertTrue("Off-topic alien query must be flagged", alienFlagged)
    }

    // ------------------------------------------------------------------------
    // 19. Offline operation
    // ------------------------------------------------------------------------
    @Test
    fun test19_offlineOperation() = runBlocking {
        // Full local-first execution without network calls:
        // 1. Query chapter and concept
        val chapter = db.chapterDao().getAllChaptersSync().find { it.id == "chap_math_complex_quadratic" }
        assertNotNull(chapter)

        val concept = db.conceptDao().getConceptById("c_math_quadratic_equations")
        assertNotNull(concept)

        // 2. Fetch questions and options
        val questions = db.questionDao().getQuestionsForConceptSync(concept!!.id)
        assertTrue(questions.isNotEmpty())
        val q = questions.first()
        val options = db.questionOptionDao().getOptionsForQuestionSync(q.id)
        assertEquals(4, options.size)

        // 3. Evaluate deterministic verification offline
        val mathCheck = mathVerificationEngine.calculateDeterminant2x2(1.0, 2.0, 3.0, 4.0)
        assertEquals(-2.0, mathCheck, 0.001)

        // 4. Update mastery offline
        db.learnerDao().insertOrUpdateMastery(
            LearnerMasteryEntity(
                conceptId = concept.id,
                studentId = "offline_learner",
                masteryScore = 90,
                totalAttempts = 5,
                correctAttempts = 4
            )
        )
        val m = db.learnerDao().getMasteryForConcept(concept.id, "offline_learner")
        assertEquals(90, m?.masteryScore)
    }

    // ------------------------------------------------------------------------
    // 20. NEET / JEE isolation
    // ------------------------------------------------------------------------
    @Test
    fun test20_neetJeeIsolation() = runBlocking {
        // Course Isolation
        val neetCourse = db.courseDao().getAllCourses().first().find { it.id == "course_neet" }
        val jeeCourse = db.courseDao().getAllCourses().first().find { it.id == "course_jee" }
        assertNotNull("NEET Course exists", neetCourse)
        assertNotNull("JEE Course exists", jeeCourse)
        assertNotEquals("NEET and JEE must have distinct course IDs", neetCourse?.id, jeeCourse?.id)

        // Subject Isolation: Mathematics belongs exclusively to course_jee
        val mathSubject = db.subjectDao().getAllSubjects().first().find { it.id == "subj_math" }
        assertNotNull(mathSubject)
        assertEquals("course_jee", mathSubject?.courseId)

        // NEET Subject tests must have zero Mathematics
        val neetAssessments = db.assessmentDao().getAllPublishedAssessmentsSync().filter {
            it.examType.contains("NEET", ignoreCase = true)
        }
        for (na in neetAssessments) {
            assertNotEquals("Mathematics must never be in a NEET assessment", "subj_math", na.subjectId)
        }

        // Questions Isolation: NEET questions have zero c_math_ concept IDs
        val allQuestions = db.questionDao().getAllQuestionsSync()
        val bioQuestions = allQuestions.filter { repository.unifiedLearningPriorityService.isBiologyQuestion(it) }
        assertTrue("Biology questions must never reference math concepts", bioQuestions.all { !it.conceptId.startsWith("c_math_") })

        val chemQuestions = allQuestions.filter { repository.unifiedLearningPriorityService.isChemistryQuestion(it) }
        assertTrue("Chemistry questions must never reference math concepts", chemQuestions.all { !it.conceptId.startsWith("c_math_") })
    }
}

