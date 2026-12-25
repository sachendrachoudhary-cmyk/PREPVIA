package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.AssessmentType
import com.example.data.model.LearnerMasteryEntity
import com.example.data.model.MistakeBookEntity
import com.example.data.model.PhysicalLearningProblem
import com.example.data.model.PhysicalProblemStep
import com.example.data.model.ChemicalLearningProblem
import com.example.data.model.ChemicalProblemStep
import com.example.data.model.SubjectType
import com.example.data.model.TeachingSessionEntity
import com.example.data.remote.GeminiClient
import com.example.data.repository.AITeacherAgent
import com.example.data.repository.AdaptiveMasteryService
import com.example.data.repository.AdaptiveMistakeDiagnosisService
import com.example.data.repository.AdaptivePrerequisiteService
import com.example.data.repository.AdaptiveQuestionSelectionService
import com.example.data.repository.AdaptiveReadinessService
import com.example.data.repository.AdaptiveSpacedRepetitionService
import com.example.data.repository.JeeChemistryVerificationEngine
import com.example.data.repository.JeePhysicsVerificationEngine
import com.example.data.repository.NextBestActionService
import com.example.data.repository.TeachingEngineRepository
import com.example.data.repository.TeachingStrategyService
import com.example.data.seed.CurriculumData
import com.example.data.seed.JeeChemistryCurriculumFoundation
import com.example.data.seed.JeeChemistryFormulaCatalog
import com.example.data.seed.JeePhysicsCurriculumFoundation
import com.example.data.seed.JeePhysicsFormulaCatalog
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
 * PREPVIA â€” JEE PHYSICS & CHEMISTRY IMPLEMENTATION MASTER VALIDATION TEST SUITE
 * Phase 8C: Full Curriculum (Mechanics, Electrodynamics, Modern, Physical,
 * Inorganic, Organic), Independent Deterministic Verification Engines,
 * Assessments, Mastery, Mistake Book, Multi-Duration Cards & AI Grounding.
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase8C_JeePhysicsAndChemistryMasterValidationTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var repository: TeachingEngineRepository
    private lateinit var physVerificationEngine: JeePhysicsVerificationEngine
    private lateinit var chemVerificationEngine: JeeChemistryVerificationEngine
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
        physVerificationEngine = JeePhysicsVerificationEngine(db)
        chemVerificationEngine = JeeChemistryVerificationEngine(db)

        // Initialize seed data including full curriculum (Mathematics, JEE Physics, JEE Chemistry)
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
    // 1. JEE PHYSICS & CHEMISTRY CURRICULUM MAPPING & SUBJECT INTEGRATION
    // ------------------------------------------------------------------------
    @Test
    fun test01_JeePhysicsAndChemistrySubjectsAndCourseMapping() = runBlocking {
        val courses = db.courseDao().getAllCourses().first()
        val jeeCourse = courses.find { it.id == "course_jee" }
        assertNotNull("Course JEE must be persisted", jeeCourse)

        val subjects = db.subjectDao().getAllSubjects().first()

        val physSubject = subjects.find { it.id == JeePhysicsCurriculumFoundation.SUBJECT_JEE_PHYSICS.id }
        assertNotNull("Subject JEE Physics must be persisted", physSubject)
        assertEquals("JEE Physics", physSubject?.name)
        assertEquals("course_jee", physSubject?.courseId)

        val chemSubject = subjects.find { it.id == JeeChemistryCurriculumFoundation.SUBJECT_JEE_CHEMISTRY.id }
        assertNotNull("Subject JEE Chemistry must be persisted", chemSubject)
        assertEquals("JEE Chemistry", chemSubject?.name)
        assertEquals("course_jee", chemSubject?.courseId)
    }

    @Test
    fun test02_JeePhysicsCurriculumUnitsAndChapters() = runBlocking {
        val units = JeePhysicsCurriculumFoundation.JEE_PHYSICS_UNITS
        assertTrue("Must cover core JEE Physics units", units.isNotEmpty())

        val chapters = db.chapterDao().getChaptersForSubject(JeePhysicsCurriculumFoundation.SUBJECT_JEE_PHYSICS.id).first()
        assertTrue("Must have official JEE Physics chapters", chapters.size >= 12)

        val expectedChapterIds = listOf(
            "chap_jee_phys_kinematics",
            "chap_jee_phys_laws_motion",
            "chap_jee_phys_work_energy",
            "chap_jee_phys_rotational_motion",
            "chap_jee_phys_gravitation",
            "chap_jee_phys_electrostatics",
            "chap_jee_phys_current_electricity",
            "chap_jee_phys_magnetism_emi",
            "chap_jee_phys_thermodynamics",
            "chap_jee_phys_oscillations_waves",
            "chap_jee_phys_optics",
            "chap_jee_phys_modern_physics"
        )

        for (expectedId in expectedChapterIds) {
            val found = chapters.find { it.id == expectedId }
            assertNotNull("Chapter $expectedId must exist in Room database", found)
        }
    }

    @Test
    fun test03_JeeChemistryCurriculumUnitsAndChapters() = runBlocking {
        val units = JeeChemistryCurriculumFoundation.JEE_CHEMISTRY_UNITS
        assertTrue("Must cover core JEE Chemistry units", units.isNotEmpty())

        val chapters = db.chapterDao().getChaptersForSubject(JeeChemistryCurriculumFoundation.SUBJECT_JEE_CHEMISTRY.id).first()
        assertTrue("Must have official JEE Chemistry chapters", chapters.size >= 12)

        val expectedChapterIds = listOf(
            "chap_jee_chem_stoichiometry_gases",
            "chap_jee_chem_thermodynamics",
            "chap_jee_chem_equilibrium",
            "chap_jee_chem_chemical_kinetics",
            "chap_jee_chem_electrochemistry",
            "chap_jee_chem_solutions",
            "chap_jee_chem_bonding_periodicity",
            "chap_jee_chem_coordination_compounds",
            "chap_jee_chem_d_f_block",
            "chap_jee_chem_goc_intermediates",
            "chap_jee_chem_hydrocarbons_aromatic",
            "chap_jee_chem_organic_mechanisms",
            "chap_jee_chem_oxygen_nitrogen"
        )

        for (expectedId in expectedChapterIds) {
            val found = chapters.find { it.id == expectedId }
            assertNotNull("Chapter $expectedId must exist in Room database", found)
        }
    }

    @Test
    fun test04_CurriculumDataRouterSupportsAllSubjects() {
        val jeePhysUnits = CurriculumData.getUnitsForSubject("subj_jee_phys")
        assertTrue("CurriculumData must route JEE Physics units", jeePhysUnits.isNotEmpty())

        val jeeChemUnits = CurriculumData.getUnitsForSubject("subj_jee_chem")
        assertTrue("CurriculumData must route JEE Chemistry units", jeeChemUnits.isNotEmpty())

        val jeePhysChapters = CurriculumData.getAllCurriculumChapters("subj_jee_phys")
        assertTrue("CurriculumData must route JEE Physics chapters", jeePhysChapters.isNotEmpty())

        val jeeChemChapters = CurriculumData.getAllCurriculumChapters("subj_jee_chem")
        assertTrue("CurriculumData must route JEE Chemistry chapters", jeeChemChapters.isNotEmpty())
    }

    // ------------------------------------------------------------------------
    // 2. CONCEPT INTEGRITY & FULL VERIFIED CONTENT
    // ------------------------------------------------------------------------
    @Test
    fun test05_JeePhysicsConceptsExistWithFullContentAndZeroOrphans() = runBlocking {
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val physConcepts = allConcepts.filter { it.chapterId.startsWith("chap_jee_phys_") }
        assertTrue("Must have core JEE Physics concepts", physConcepts.size >= 12)

        val chapters = db.chapterDao().getAllChaptersSync()
        val chapterIdSet = chapters.map { it.id }.toSet()

        for (concept in physConcepts) {
            assertTrue("Concept ${concept.id} belongs to chapter ${concept.chapterId}", chapterIdSet.contains(concept.chapterId))
            assertFalse("Concept name must not be blank", concept.name.isBlank())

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
    fun test06_JeeChemistryConceptsExistWithFullContentAndZeroOrphans() = runBlocking {
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val chemConcepts = allConcepts.filter { it.chapterId.startsWith("chap_jee_chem_") }
        assertTrue("Must have core JEE Chemistry concepts", chemConcepts.size >= 12)

        val chapters = db.chapterDao().getAllChaptersSync()
        val chapterIdSet = chapters.map { it.id }.toSet()

        for (concept in chemConcepts) {
            assertTrue("Concept ${concept.id} belongs to chapter ${concept.chapterId}", chapterIdSet.contains(concept.chapterId))
            assertFalse("Concept name must not be blank", concept.name.isBlank())

            val content = db.conceptContentDao().getLatestContentForConceptSync(concept.id)
            assertNotNull("Content must exist for concept ${concept.id}", content)
            content?.let {
                assertFalse("Simple explanation must not be empty", it.explanationSimple.isBlank())
                assertFalse("Standard explanation must not be empty", it.explanationStandard.isBlank())
                assertFalse("Analogy must be present", it.analogy.isBlank())
                assertTrue("Must have key points / equations", it.keyPoints.isNotEmpty())
                assertTrue("Must have worked examples", it.examples.isNotEmpty())
                assertEquals("published", it.status)
            }
        }
    }

    // ------------------------------------------------------------------------
    // 3. QUESTIONS, PYQ MAPPINGS & JEE FORMAT INTEGRITY
    // ------------------------------------------------------------------------
    @Test
    fun test07_JeePhysicsQuestionsIntegrityAndPyqs() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestions().first()
        val physQuestions = allQuestions.filter { it.conceptId.startsWith("c_jee_phys_") }
        assertTrue("Must have questions for JEE Physics", physQuestions.size >= 12)

        for (q in physQuestions) {
            val options = db.questionOptionDao().getOptionsForQuestion(q.id).first()
            assertEquals("Question ${q.id} must have 4 options", 4, options.size)
            val correctOpts = options.filter { it.isCorrect }
            assertEquals("Question ${q.id} must have exactly 1 correct option", 1, correctOpts.size)
            assertFalse("Explanation must be non-empty", q.explanation.isBlank())
            assertEquals("published", q.status)
        }

        val pyqs = db.pyqMappingDao().getAllMappingsSync().filter { it.conceptId.startsWith("c_jee_phys_") }
        assertTrue("Must have official JEE PYQ mappings for Physics", pyqs.isNotEmpty())
        for (pyq in pyqs) {
            assertTrue("PYQ must be verified", pyq.isVerified)
            assertEquals("VERIFIED", pyq.verificationStatus)
        }
    }

    @Test
    fun test08_JeeChemistryQuestionsIntegrityAndPyqs() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestions().first()
        val chemQuestions = allQuestions.filter { it.conceptId.startsWith("c_jee_chem_") }
        assertTrue("Must have questions for JEE Chemistry", chemQuestions.size >= 12)

        for (q in chemQuestions) {
            val options = db.questionOptionDao().getOptionsForQuestion(q.id).first()
            assertEquals("Question ${q.id} must have 4 options", 4, options.size)
            val correctOpts = options.filter { it.isCorrect }
            assertEquals("Question ${q.id} must have exactly 1 correct option", 1, correctOpts.size)
            assertFalse("Explanation must be non-empty", q.explanation.isBlank())
            assertEquals("published", q.status)
        }

        val pyqs = db.pyqMappingDao().getAllMappingsSync().filter { it.conceptId.startsWith("c_jee_chem_") }
        assertTrue("Must have official JEE PYQ mappings for Chemistry", pyqs.isNotEmpty())
        for (pyq in pyqs) {
            assertTrue("PYQ must be verified", pyq.isVerified)
            assertEquals("VERIFIED", pyq.verificationStatus)
        }
    }

    // ------------------------------------------------------------------------
    // 4. INDEPENDENT DETERMINISTIC VERIFICATION ENGINE: PHYSICS
    // ------------------------------------------------------------------------
    @Test
    fun test09_IndependentPhysicsVerificationMechanicsCalculations() {
        // Projectile Motion: u = 20 m/s, theta = 30 deg, g = 9.8
        // R = u^2 sin(2*theta) / g = 400 * sin(60 deg) / 9.8 = 400 * 0.866025 / 9.8 = 35.348 m
        val proj = physVerificationEngine.calculateProjectile(20.0, 30.0, 9.8)
        assertEquals(35.348, proj.horizontalRange, 0.05)
        assertEquals(5.102, proj.maxHeight, 0.05)

        // Escape Velocity: M = 5.972e24 kg, R = 6.4e6 m => v_esc = sqrt(2 * G * M / R) approx 11180 m/s
        val grav = physVerificationEngine.calculateGravitationSpeeds(5.972e24, 6.4e6)
        assertEquals(11180.0, grav.escapeSpeed, 100.0)

        // Moment of Inertia: Disc of mass 2kg, radius 0.5m => 0.5 * 2 * 0.25 = 0.25 kg m^2
        val moi = physVerificationEngine.calculateMomentOfInertia("DISC", 2.0, 0.5)
        assertEquals(0.25, moi, 0.001)

        // Carnot Efficiency: T_cold = 300 K, T_hot = 500 K => eta = 1 - 300/500 = 0.40 (40%)
        val carnotEta = physVerificationEngine.calculateCarnotEfficiency(300.0, 500.0)
        assertEquals(0.40, carnotEta, 0.001)

        // LCR Resonance: L = 0.1 H, C = 10e-6 F, R = 10 Ohm => omega0 = 1/sqrt(1e-6) = 1000 rad/s
        val lcr = physVerificationEngine.calculateLcrResonance(0.1, 10e-6, 10.0)
        assertEquals(1000.0, lcr.angularResonantFreq, 1.0)

        // Doppler Frequency: f_source = 1000 Hz, v_sound = 340 m/s, v_obs = 0, v_source = 20 m/s (approaching)
        // f_app = 1000 * 340 / (340 - 20) = 1000 * 340 / 320 = 1062.5 Hz
        val dopplerApp = physVerificationEngine.calculateDopplerFrequency(1000.0, 340.0, 0.0, 20.0, approaching = true)
        assertEquals(1062.5, dopplerApp, 0.1)
    }

    @Test
    fun test10_IndependentPhysicsProblemStepEvaluation() = runBlocking {
        val testProblem = PhysicalLearningProblem(
            id = "prob_phys_test_1",
            questionId = "q_jee_phys_kin_1",
            conceptId = "c_jee_phys_kinematics_1d_2d",
            chapterId = "chap_jee_phys_kinematics",
            problemTitle = "Projectile Range Verification",
            problemStatement = "A ball is launched at 20 m/s at 45 degrees. Find its range (g = 10 m/s^2).",
            targetQuantity = "Horizontal Range",
            givenData = mapOf("u" to "20", "theta" to "45", "g" to "10"),
            requiredFormulaId = "form_phys_projectile_range",
            progressiveHints = listOf("Use R = u^2 sin(2*theta) / g", "sin(90) = 1"),
            correctAnswer = "40",
            acceptableTolerance = 0.5,
            steps = listOf(
                PhysicalProblemStep(1, "Formula", "R = u^2 sin(2*theta) / g", "R = (400 * 1) / 10"),
                PhysicalProblemStep(2, "Calculate", "400 / 10 = 40 meters", "40 m")
            ),
            commonMistakesDiagnostic = mapOf("20" to "Forgot that speed is squared in projectile range")
        )

        // Evaluate correct answer
        val correctResult = physVerificationEngine.evaluateAnswer(testProblem, "40")
        assertTrue("Correct value 40 must be accepted", correctResult.isCorrect)
        assertTrue(correctResult.numericalMatchVerified)
        assertTrue(correctResult.dimensionalConsistencyVerified)

        // Evaluate wrong answer
        val wrongResult = physVerificationEngine.evaluateAnswer(testProblem, "20")
        assertFalse("Wrong value 20 must be rejected", wrongResult.isCorrect)
    }

    // ------------------------------------------------------------------------
    // 5. INDEPENDENT DETERMINISTIC VERIFICATION ENGINE: CHEMISTRY
    // ------------------------------------------------------------------------
    @Test
    fun test11_IndependentChemistryVerificationDeterministicCalculations() {
        // Ideal Gas: n = 1 mol, T = 273.15 K, V = 22.414 L => P = nRT/V approx 1.0 atm
        val pressure = chemVerificationEngine.calculateIdealGasPressure(1.0, 273.15, 22.414)
        assertEquals(1.0, pressure, 0.05)

        // Kinetics First-Order: a0 = 1.0 M, k = 0.0693 min^-1, t = 10 min => t_1/2 = 10 min, conc = 0.5 M
        val kinetics = chemVerificationEngine.calculateFirstOrderKinetics(1.0, 0.0693, 10.0)
        assertEquals(10.0, kinetics.halfLifeSeconds, 0.05)
        assertEquals(0.5, kinetics.remainingConcentration, 0.01)

        // Nernst Equation: E0 = 1.10 V, n = 2, Q = 1.0 => E = 1.10 V
        val nernstStandard = chemVerificationEngine.calculateNernstPotential(1.10, 2, 1.0)
        assertEquals(1.10, nernstStandard.cellPotentialVolts, 0.001)

        // Nernst Non-standard: Q = 100.0 => deltaE = (0.0591/2)*log10(100) = 0.0591 => E = 1.10 - 0.0591 = 1.0409 V
        val nernstNonStd = chemVerificationEngine.calculateNernstPotential(1.10, 2, 100.0)
        assertEquals(1.0409, nernstNonStd.cellPotentialVolts, 0.005)

        // Gibbs Free Energy from Nernst result: deltaG0 = -n*F*E0 = -2 * 96485 * 1.10 = -212267 J
        assertEquals(-212267.0, nernstStandard.deltaG0Joules, 50.0)

        // Buffer pH (Henderson-Hasselbalch): pKa = 4.76, [salt] = 0.1, [acid] = 0.1 => pH = 4.76
        val bufferPh = chemVerificationEngine.calculateBufferPh(4.76, 0.1, 0.1)
        assertEquals(4.76, bufferPh, 0.001)

        // CFSE for Octahedral complex: t2g = 4, eg = 2 => (-0.4 * 4) + (0.6 * 2) = -0.4 delta_o
        val cfse = chemVerificationEngine.calculateOctahedralCfse(4, 2)
        assertEquals(-0.4, cfse, 0.001)
    }

    @Test
    fun test12_IndependentChemistryProblemStepEvaluation() = runBlocking {
        val testProblem = ChemicalLearningProblem(
            id = "prob_chem_test_1",
            questionId = "q_jee_chem_kin_1",
            conceptId = "c_jee_chem_kinetics_rate_laws",
            chapterId = "chap_jee_chem_kinetics",
            problemTitle = "First-Order Half-Life Evaluation",
            problemStatement = "A first-order reaction has k = 0.0693 min^-1. Calculate its half-life in minutes.",
            targetQuantity = "Half-life t_1/2",
            givenData = mapOf("k" to "0.0693"),
            requiredFormulaId = "form_chem_kinetics_half_life",
            progressiveHints = listOf("Use t_1/2 = ln(2) / k", "ln(2) approx 0.693"),
            correctAnswer = "10",
            acceptableTolerance = 0.1,
            steps = listOf(
                ChemicalProblemStep(1, "Formula", "t_1/2 = 0.693 / k", "t_1/2 = 0.693 / 0.0693"),
                ChemicalProblemStep(2, "Calculate", "0.693 / 0.0693 = 10 minutes", "10 min")
            ),
            commonMistakesDiagnostic = mapOf("0.1" to "Inverted the formula k / 0.693 instead of 0.693 / k")
        )

        // Evaluate correct answer
        val correctResult = chemVerificationEngine.evaluateAnswer(testProblem, "10")
        assertTrue("Correct value 10 must be accepted", correctResult.isCorrect)
        assertTrue(correctResult.numericalMatchVerified)
        assertTrue(correctResult.chemicalPrincipleVerified)

        // Evaluate wrong answer
        val wrongResult = chemVerificationEngine.evaluateAnswer(testProblem, "0.1")
        assertFalse("Wrong value 0.1 must be rejected", wrongResult.isCorrect)
    }

    // ------------------------------------------------------------------------
    // 6. FORMULA CATALOGS
    // ------------------------------------------------------------------------
    @Test
    fun test13_JeePhysicsFormulaCatalogCompleteness() {
        val formulas = JeePhysicsFormulaCatalog.FORMULAS
        assertTrue("Must have exhaustive JEE Physics formulas", formulas.size >= 14)
        for (f in formulas) {
            assertFalse("Formula expression must not be blank", f.formulaExpression.isBlank())
            assertFalse("Formula name must not be blank", f.formulaName.isBlank())
            assertTrue("Variables map must not be empty", f.variableDefinitions.isNotEmpty())
        }
    }

    @Test
    fun test14_JeeChemistryFormulaCatalogCompleteness() {
        val formulas = JeeChemistryFormulaCatalog.FORMULAS
        assertTrue("Must have exhaustive JEE Chemistry formulas", formulas.size >= 12)
        for (f in formulas) {
            assertFalse("Formula expression must not be blank", f.formulaExpression.isBlank())
            assertFalse("Formula name must not be blank", f.formulaName.isBlank())
            assertTrue("Variables map must not be empty", f.variableDefinitions.isNotEmpty())
        }
    }

    // ------------------------------------------------------------------------
    // 7. RAPID REVISION CARDS & MULTI-DURATION CARDS
    // ------------------------------------------------------------------------
    @Test
    fun test15_JeePhysicsAndChemistryRevisionCards() = runBlocking {
        val allCards = db.revisionCardDao().getAllRevisionCardsSync()

        val physCards = allCards.filter { it.conceptId.startsWith("c_jee_phys_") }
        assertTrue("Must have rapid revision cards for JEE Physics", physCards.isNotEmpty())

        val chemCards = allCards.filter { it.conceptId.startsWith("c_jee_chem_") }
        assertTrue("Must have rapid revision cards for JEE Chemistry", chemCards.isNotEmpty())

        for (card in physCards + chemCards) {
            assertFalse("Card title must be non-empty", card.title.isBlank())
            assertFalse("Card core content must be non-empty", card.coreContent.isBlank())
            assertTrue("Read time must be > 0", card.readTimeSeconds > 0)
        }
    }

    // ------------------------------------------------------------------------
    // 8. DEFAULT ASSESSMENTS & JEE SCORING RULES
    // ------------------------------------------------------------------------
    @Test
    fun test16_JeePhysicsAndChemistryAssessments() = runBlocking {
        val assessments = db.assessmentDao().getAllPublishedAssessmentsSync()

        val physAssessments = assessments.filter { it.subjectId == JeePhysicsCurriculumFoundation.SUBJECT_JEE_PHYSICS.id }
        assertTrue("Must have JEE Physics assessments", physAssessments.isNotEmpty())

        val chemAssessments = assessments.filter { it.subjectId == JeeChemistryCurriculumFoundation.SUBJECT_JEE_CHEMISTRY.id }
        assertTrue("Must have JEE Chemistry assessments", chemAssessments.isNotEmpty())

        for (asmt in physAssessments + chemAssessments) {
            assertEquals("+4 marks per correct answer in JEE", 4, asmt.marksPerQuestion)
            assertEquals("-1 negative marks in JEE", 1, asmt.negativeMarks)
            assertTrue("Exam type must be JEE_MAIN or JEE_ADVANCED", asmt.examType.startsWith("JEE"))
        }
    }

    // ------------------------------------------------------------------------
    // 9. LEARNER MASTERY, MISTAKE BOOK & AI TEACHER GROUNDING
    // ------------------------------------------------------------------------
    @Test
    fun test17_LearnerMasteryAndMistakeBookLifecycleForJee() = runBlocking {
        val testConceptId = "c_jee_phys_projectile_motion"
        val testQuestionId = "q_jee_phys_projectile_1"

        // 1. Mastery
        val mastery = LearnerMasteryEntity(
            conceptId = testConceptId,
            studentId = "test_jee_student",
            masteryScore = 75,
            totalAttempts = 2,
            correctAttempts = 1
        )
        db.learnerDao().insertOrUpdateMastery(mastery)
        val retrieved = db.learnerDao().getMasteryForConcept(testConceptId, "test_jee_student")
        assertNotNull(retrieved)
        assertEquals(75, retrieved?.masteryScore ?: 0)

        // 2. Mistake Book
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
        val unresolved = db.mistakeBookDao().getUnresolvedMistakes("test_jee_student").first()
        assertTrue(unresolved.any { it.questionId == testQuestionId })

        // 3. Resolve
        db.mistakeBookDao().resolveMistake(mistake.id, System.currentTimeMillis())
        val afterResolve = db.mistakeBookDao().getUnresolvedMistakes("test_jee_student").first()
        assertFalse(afterResolve.any { it.id == mistake.id })
    }

    @Test
    fun test18_AITeacherGroundingForJeePhysicsAndChemistry() = runBlocking {
        // Physics teaching grounding
        val physConceptId = "c_jee_phys_projectile_motion"
        assertTrue("JEE Physics concept must be approved for teaching", aiTeacherAgent.isContentApprovedForTeaching(physConceptId))

        val physSession = TeachingSessionEntity(
            id = "session_jee_phys_1",
            studentId = "default_learner",
            conceptId = physConceptId,
            conceptName = "2D Projectile Motion & Trajectory Equation",
            chapterName = "Kinematics & Projectile Motion",
            goal = "Understand Projectile Range",
            startedAt = System.currentTimeMillis()
        )
        db.teachingSessionDao().insertSession(physSession)

        val (physReply, physFlagged) = aiTeacherAgent.answerLearnerQuery("session_jee_phys_1", "What is the formula for projectile range?", "default_learner")
        assertFalse("Legitimate physics query must not be flagged", physFlagged)
        assertTrue("Physics reply must be non-empty", physReply.isNotBlank())

        // Chemistry teaching grounding
        val chemConceptId = "c_jee_chem_mole_real_gases"
        assertTrue("JEE Chemistry concept must be approved for teaching", aiTeacherAgent.isContentApprovedForTeaching(chemConceptId))

        val chemSession = TeachingSessionEntity(
            id = "session_jee_chem_1",
            studentId = "default_learner",
            conceptId = chemConceptId,
            conceptName = "Mole Concept and Real Gases",
            chapterName = "Stoichiometry & Real Gases",
            goal = "Understand Van der Waals equation",
            startedAt = System.currentTimeMillis()
        )
        db.teachingSessionDao().insertSession(chemSession)

        val (chemReply, chemFlagged) = aiTeacherAgent.answerLearnerQuery("session_jee_chem_1", "What does constant 'a' represent in the Van der Waals equation?", "default_learner")
        assertFalse("Legitimate chemistry query must not be flagged", chemFlagged)
        assertTrue("Chemistry reply must be non-empty", chemReply.isNotBlank())
    }

    // ------------------------------------------------------------------------
    // 10. PRESERVATION OF NEET CURRICULUM & ISOLATION
    // ------------------------------------------------------------------------
    @Test
    fun test19_NeetBiologyChemistryPhysicsIsolationAndPreservation() = runBlocking {
        val courses = db.courseDao().getAllCourses().first()
        val neetCourse = courses.find { it.id == PilotData.COURSE_NEET.id }
        assertNotNull("NEET Course must remain intact", neetCourse)

        val subjects = db.subjectDao().getAllSubjects().first()
        assertNotNull("NEET Biology subject must exist", subjects.find { it.id == PilotData.SUBJECT_BIOLOGY.id })
        assertNotNull("NEET Chemistry subject must exist", subjects.find { it.id == "subj_chem" })

        // SubjectType enum isolation
        val physNeetType = SubjectType.fromId("subj_phys")
        val physJeeType = SubjectType.fromId("subj_jee_phys")
        assertEquals(SubjectType.PHYSICS, physNeetType)
        assertEquals(SubjectType.JEE_PHYSICS, physJeeType)
        assertEquals(180, physNeetType.maxNeetMarks)
        assertEquals(100, physJeeType.maxNeetMarks)

        val chemNeetType = SubjectType.fromId("subj_chem")
        val chemJeeType = SubjectType.fromId("subj_jee_chem")
        assertEquals(SubjectType.CHEMISTRY, chemNeetType)
        assertEquals(SubjectType.JEE_CHEMISTRY, chemJeeType)
        assertEquals(180, chemNeetType.maxNeetMarks)
        assertEquals(100, chemJeeType.maxNeetMarks)
    }
}

