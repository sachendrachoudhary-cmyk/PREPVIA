package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.AdaptiveDifficulty
import com.example.data.model.AdaptiveTeachingMode
import com.example.data.model.ChemistryDifficultyTier
import com.example.data.model.ChemistrySubDiscipline
import com.example.data.model.ExamPathway
import com.example.data.model.HintLevel
import com.example.data.model.MistakeRootCause
import com.example.data.model.MistakeSeverity
import com.example.data.model.NumericalProblemStep
import com.example.data.remote.GeminiClient
import com.example.data.repository.AITeacherAgent
import com.example.data.repository.AdaptiveMasteryService
import com.example.data.repository.AdaptiveMistakeDiagnosisService
import com.example.data.repository.AdaptivePrerequisiteService
import com.example.data.repository.AdaptiveQuestionSelectionService
import com.example.data.repository.AdaptiveReadinessService
import com.example.data.repository.AdaptiveSpacedRepetitionService
import com.example.data.repository.AssessmentEngineService
import com.example.data.repository.AssessmentScoringService
import com.example.data.repository.ChemistryNumericalLearningEngine
import com.example.data.repository.ChemistryQualityIntelligenceService
import com.example.data.repository.NextBestActionService
import com.example.data.repository.StudentProgressIntelligenceService
import com.example.data.repository.TeachingEngineRepository
import com.example.data.repository.TeachingStrategyService
import com.example.data.seed.ChemistryAtomicStructureChapterData
import com.example.data.seed.ChemistryBasicConceptsChapterData
import com.example.data.seed.ChemistryBatch1SeedData
import com.example.data.seed.ChemistryBatch2SeedData
import com.example.data.seed.ChemistryBatch3SeedData
import com.example.data.seed.ChemistryChemicalBondingChapterData
import com.example.data.seed.ChemistryChemicalKineticsChapterData
import com.example.data.seed.ChemistryCoordinationCompoundsChapterData
import com.example.data.seed.ChemistryDfBlockChapterData
import com.example.data.seed.ChemistryElectrochemistryChapterData
import com.example.data.seed.ChemistryEquilibriumChapterData
import com.example.data.seed.ChemistryFormulaCatalog
import com.example.data.seed.ChemistryHydrocarbonsChapterData
import com.example.data.seed.ChemistryOrganicBasicPrinciplesChapterData
import com.example.data.seed.ChemistryPeriodicTableChapterData
import com.example.data.seed.ChemistryRedoxReactionsChapterData
import com.example.data.seed.ChemistrySolutionsChapterData
import com.example.data.seed.ChemistryStatesOfMatterChapterData
import com.example.data.seed.ChemistryThermodynamicsChapterData
import com.example.data.seed.ChemistryVisualKnowledge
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

/**
 * ============================================================================
 * AI TEACHING ENGINE — PHASE 4D
 * CHEMISTRY STUDENT LEARNING INTELLIGENCE & CONTENT DEPTH MASTER VALIDATION SUITE
 *
 * Comprehensive Multi-Dimensional Quality Gate Test Suite:
 * 1. Curriculum Master & 15-Chapter Multi-Discipline Classification
 * 2. Formula Intelligence & Structured Metadata Catalog
 * 3. Numerical Learning Engine 8-Step Problem Solving & Progressive Hint Scaffold
 * 4. Numerical Evaluation, Rounding Tolerances & Dimensional Consistency
 * 5. Chemistry-Specific Mistake Diagnosis & Recovery Pathway
 * 6. Sub-Discipline Progress Intelligence (Physical, Inorganic, Organic)
 * 7. Multi-Subject Combined NEET Readiness (Biology 360 + Chemistry 180 = 540)
 * 8. Adaptive Question Selection & Sub-Discipline Weighting
 * 9. Visual Learning Specifications (Cells, Kinetics, CFSE, Raoult's)
 * 10. Multi-Tier Spaced Rapid Revision Snippets (30s, 2m, 5m)
 * 11. AI Teacher Agent Grounded Instruction & Non-Hallucinatory Bounds
 * 12. Chemistry Content Quality Intelligence End-to-End Audit
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase4D_ChemistryLearningIntelligenceValidationTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: TeachingEngineRepository
    private lateinit var numericalEngine: ChemistryNumericalLearningEngine
    private lateinit var mistakeDiagnosisService: AdaptiveMistakeDiagnosisService
    private lateinit var progressIntelligenceService: StudentProgressIntelligenceService
    private lateinit var questionSelectionService: AdaptiveQuestionSelectionService
    private lateinit var qualityIntelligenceService: ChemistryQualityIntelligenceService
    private lateinit var aiTeacherAgent: AITeacherAgent

    @Before
    fun setUp() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        repository = TeachingEngineRepository(db)
        repository.initializeSeedDataIfNeeded()

        val prereqService = AdaptivePrerequisiteService(db)
        val spacedRepetitionService = AdaptiveSpacedRepetitionService(db)
        val masteryService = AdaptiveMasteryService(db)
        val readinessService = AdaptiveReadinessService(db, spacedRepetitionService, prereqService)
        mistakeDiagnosisService = AdaptiveMistakeDiagnosisService(db, prereqService)
        questionSelectionService = AdaptiveQuestionSelectionService(db, spacedRepetitionService)

        val assessmentScoringService = AssessmentScoringService()
        val assessmentQuestionSelection = com.example.data.repository.AssessmentQuestionSelectionService(db, questionSelectionService)
        val assessmentEngineService = AssessmentEngineService(
            db = db,
            scoringService = assessmentScoringService,
            questionSelectionService = assessmentQuestionSelection,
            masteryService = masteryService,
            mistakeDiagnosisService = mistakeDiagnosisService,
            spacedRepetitionService = spacedRepetitionService
        )
        val strategyService = TeachingStrategyService()
        val nextBestActionService = NextBestActionService(db, prereqService, questionSelectionService, spacedRepetitionService)
        val geminiClient = GeminiClient()

        numericalEngine = ChemistryNumericalLearningEngine(db)
        qualityIntelligenceService = ChemistryQualityIntelligenceService(db)

        progressIntelligenceService = StudentProgressIntelligenceService(
            db = db,
            masteryService = masteryService,
            readinessService = readinessService,
            mistakeDiagnosisService = mistakeDiagnosisService,
            spacedRepetitionService = spacedRepetitionService,
            questionSelectionService = questionSelectionService,
            prerequisiteService = prereqService,
            assessmentEngineService = assessmentEngineService,
            assessmentScoringService = assessmentScoringService
        )

        aiTeacherAgent = AITeacherAgent(
            db = db,
            masteryService = masteryService,
            mistakeDiagnosisService = mistakeDiagnosisService,
            prerequisiteService = prereqService,
            spacedRepetitionService = spacedRepetitionService,
            questionSelectionService = questionSelectionService,
            readinessService = readinessService,
            strategyService = strategyService,
            nextBestActionService = nextBestActionService,
            geminiClient = geminiClient
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    /**
     * TEST 1: Curriculum Master & 15-Chapter Multi-Discipline Classification
     */
    @Test
    fun test01_chemistry_curriculum_master_and_subdiscipline_classification() = runBlocking {
        val chapters = db.chapterDao().getAllChaptersSync().filter { it.subjectId == "subj_chem" || it.id.startsWith("chap_chem_") }
        assertEquals("Must contain 15 fully seeded Chemistry chapters", 15, chapters.size)

        // Verify sub-discipline mapping
        val physicalCount = chapters.count { ChemistrySubDiscipline.fromChapterId(it.id) == ChemistrySubDiscipline.PHYSICAL }
        val inorganicCount = chapters.count { ChemistrySubDiscipline.fromChapterId(it.id) == ChemistrySubDiscipline.INORGANIC }
        val organicCount = chapters.count { ChemistrySubDiscipline.fromChapterId(it.id) == ChemistrySubDiscipline.ORGANIC }

        assertTrue("Physical Chemistry chapters count must be >= 8", physicalCount >= 8)
        assertTrue("Inorganic Chemistry chapters count must be >= 4", inorganicCount >= 4)
        assertTrue("Organic Chemistry chapters count must be >= 2", organicCount >= 2)
        assertEquals("Total sub-disciplines must equal 15 chapters", 15, physicalCount + inorganicCount + organicCount)
    }

    /**
     * TEST 2: Structured Formula Intelligence & Metadata Catalog
     */
    @Test
    fun test02_structured_formula_intelligence_catalog() {
        val formulas = ChemistryFormulaCatalog.FORMULAS
        assertTrue("Formula catalog must contain high-yield formulas", formulas.size >= 15)

        // Test specific formula metadata integrity
        val nernst = ChemistryFormulaCatalog.getFormulaById("form_nernst_equation")
        assertNotNull("Nernst equation formula must exist", nernst)
        assertEquals(ChemistrySubDiscipline.PHYSICAL, nernst?.subDiscipline)
        assertTrue("Must have variable definitions", nernst!!.variableDefinitions.containsKey("E_cell"))
        assertTrue("Must have standard units", nernst.standardUnits.containsKey("E_cell"))
        assertTrue("Must include applicable conditions", nernst.applicableConditions.isNotEmpty())
        assertTrue("Must include common traps", nernst.commonTraps.isNotEmpty())
        assertEquals("CRITICAL", nernst.neetRelevance)

        // Test Arrhenius & First Order kinetics
        val arrhenius = ChemistryFormulaCatalog.getFormulaById("form_arrhenius_equation")
        assertNotNull("Arrhenius formula must exist", arrhenius)
        assertTrue(arrhenius!!.latexOrFormatted.contains("E_a"))

        val firstOrder = ChemistryFormulaCatalog.getFormulaById("form_first_order_kinetics")
        assertNotNull("First order kinetics must exist", firstOrder)
        assertTrue(firstOrder!!.formulaExpression.contains("0.693"))

        // Test Coordination magnetic moment
        val magnetic = ChemistryFormulaCatalog.getFormulaById("form_magnetic_moment")
        assertNotNull("Spin-only magnetic moment must exist", magnetic)
        assertEquals(ChemistrySubDiscipline.INORGANIC, magnetic?.subDiscipline)
    }

    /**
     * TEST 3: Physical Chemistry Numerical Learning Engine 8-Step Problem Solving
     */
    @Test
    fun test03_numerical_learning_engine_problem_structure() {
        val problems = numericalEngine.getAllNumericalProblems()
        assertTrue("Must contain curated benchmark numerical problems", problems.size >= 4)

        val molarityProb = problems.find { it.id == "num_prob_molarity_1" }
        assertNotNull("Molarity problem must exist", molarityProb)
        assertEquals("0.40", molarityProb?.correctAnswer)
        assertEquals("M", molarityProb?.correctUnit)
        assertTrue("Must contain multi-step problem solving pathway", molarityProb!!.steps.size >= 5)

        // Verify progressive hints
        assertEquals(5, molarityProb.progressiveHints.size)
        val hint1 = numericalEngine.getProgressiveHint(molarityProb, 1)
        val hint2 = numericalEngine.getProgressiveHint(molarityProb, 2)
        val hint3 = numericalEngine.getProgressiveHint(molarityProb, 3)
        val hint4 = numericalEngine.getProgressiveHint(molarityProb, 4)
        val hint5 = numericalEngine.getProgressiveHint(molarityProb, 5)

        assertTrue("Hint 1 must identify target quantity", hint1.contains("Target Quantity", ignoreCase = true) || hint1.contains("molarity"))
        assertTrue("Hint 2 must provide formula", hint2.contains("Formula Selection", ignoreCase = true) || hint2.contains("M ="))
        assertTrue("Hint 3 must guide substitution", hint3.contains("Substitution", ignoreCase = true) || hint3.contains("0.10"))
        assertTrue("Hint 4 must guide calculation", hint4.contains("Calculation", ignoreCase = true) || hint4.contains("0.40"))
        assertTrue("Hint 5 must provide full solution", hint5.contains("Complete Solution", ignoreCase = true))
    }

    /**
     * TEST 4: Numerical Evaluation & Diagnostic Feedback for Common Traps
     */
    @Test
    fun test04_numerical_evaluation_and_common_trap_diagnosis() = runBlocking {
        val molarityProb = numericalEngine.getAllNumericalProblems().first { it.id == "num_prob_molarity_1" }

        // Case A: Correct response
        val correctResult = numericalEngine.evaluateNumericalAnswer(molarityProb, "0.40", "M", "student_test_1")
        assertTrue("Correct answer must evaluate to true", correctResult.isCorrect)
        assertEquals(null, correctResult.detectedMistakeType)

        // Case B: Correct with small rounding variance (within 3% tolerance)
        val roundingResult = numericalEngine.evaluateNumericalAnswer(molarityProb, "0.398", "M", "student_test_1")
        assertTrue("Slight rounding must evaluate to true within tolerance", roundingResult.isCorrect)

        // Case C: Unit mismatch error
        val unitMismatchResult = numericalEngine.evaluateNumericalAnswer(molarityProb, "0.40", "g/L", "student_test_1")
        assertFalse("Unit mismatch must evaluate to false", unitMismatchResult.isCorrect)
        assertEquals("UNIT_CONVERSION_FAILURE", unitMismatchResult.detectedMistakeType)

        // Case D: Common calculation distractor trap (0.04)
        val decimalSlipResult = numericalEngine.evaluateNumericalAnswer(molarityProb, "0.04", "M", "student_test_1")
        assertFalse("Decimal slip must evaluate to false", decimalSlipResult.isCorrect)
        assertEquals("CALCULATION_ERROR", decimalSlipResult.detectedMistakeType)
        assertTrue("Feedback must explain decimal error", decimalSlipResult.diagnosticFeedback.contains("Decimal slip", ignoreCase = true) || decimalSlipResult.diagnosticFeedback.contains("conversion", ignoreCase = true))
    }

    /**
     * TEST 5: Thermodynamic & Sign Error Diagnostics in Numerical Engine
     */
    @Test
    fun test05_thermodynamic_sign_and_unit_error_diagnostics() = runBlocking {
        val gibbsProb = numericalEngine.getAllNumericalProblems().first { it.id == "num_prob_delta_g_1" }

        // Correct answer: -55.4 kJ/mol
        val correctRes = numericalEngine.evaluateNumericalAnswer(gibbsProb, "-55.4", "kJ/mol")
        assertTrue("Correct Delta G0 must evaluate to true", correctRes.isCorrect)

        // Sign error: +55.4 or -174.6
        val signErrorRes = numericalEngine.evaluateNumericalAnswer(gibbsProb, "-174.6", "kJ/mol")
        assertFalse("Sign error must evaluate to false", signErrorRes.isCorrect)
        assertEquals("SIGN_ERROR", signErrorRes.detectedMistakeType)
        assertTrue("Diagnostic feedback must mention Sign Error", signErrorRes.diagnosticFeedback.contains("Sign Error", ignoreCase = true))
    }

    /**
     * TEST 6: Chemistry-Specific Mistake Diagnosis in AdaptiveMistakeDiagnosisService
     */
    @Test
    fun test06_adaptive_mistake_diagnosis_for_chemistry() = runBlocking {
        val questions = db.questionDao().getAllQuestionsSync()
        val chemQuestion = questions.firstOrNull { it.conceptId.contains("chem", ignoreCase = true) }
        assertNotNull("Chemistry question must exist in database", chemQuestion)

        val options = db.questionOptionDao().getOptionsForQuestionSync(chemQuestion!!.id)
        val incorrectOption = options.firstOrNull { !it.isCorrect }
        assertNotNull("Incorrect option must exist for diagnosis", incorrectOption)

        val diagnosis = mistakeDiagnosisService.diagnoseMistake(
            questionId = chemQuestion.id,
            conceptId = chemQuestion.conceptId,
            selectedOptionId = incorrectOption!!.id,
            studentId = "student_chem_1",
            confidenceRating = 3
        )

        assertNotNull("Diagnosis entity must be created", diagnosis)
        assertNotNull("Root cause must be assigned", diagnosis.rootCause)
        assertTrue("Confidence must be >= 0.70", diagnosis.diagnosisConfidence >= 0.70)
        assertNotNull("Recommended strategy must be provided", diagnosis.recommendedStrategy)
    }

    /**
     * TEST 7: Sub-Discipline Progress Intelligence (Physical, Inorganic, Organic)
     */
    @Test
    fun test07_chemistry_subdiscipline_progress_intelligence() = runBlocking {
        val progress = progressIntelligenceService.computeChemistryProgress("student_chem_test")
        assertNotNull("Chemistry overall readiness must be computed", progress)

        assertNotNull("Physical progress must exist", progress.physicalProgress)
        assertNotNull("Inorganic progress must exist", progress.inorganicProgress)
        assertNotNull("Organic progress must exist", progress.organicProgress)

        assertEquals(ChemistrySubDiscipline.PHYSICAL, progress.physicalProgress.subDiscipline)
        assertEquals(ChemistrySubDiscipline.INORGANIC, progress.inorganicProgress.subDiscipline)
        assertEquals(ChemistrySubDiscipline.ORGANIC, progress.organicProgress.subDiscipline)

        assertTrue("Total physical concepts must be >= 20", progress.physicalProgress.totalConcepts >= 20)
        assertTrue("Total inorganic concepts must be >= 10", progress.inorganicProgress.totalConcepts >= 10)
        assertTrue("Total organic concepts must be >= 6", progress.organicProgress.totalConcepts >= 6)

        assertTrue("Projected Chemistry marks must be <= 180", progress.projectedChemistryNeetMarks <= 180)
        assertTrue("Available formulas must be >= 15", progress.totalAvailableFormulas >= 15)
    }

    /**
     * TEST 8: Multi-Subject Combined NEET Readiness (Biology 360 + Chemistry 180 = 540 marks)
     */
    @Test
    fun test08_multi_subject_combined_neet_readiness() = runBlocking {
        val (bioSnapshot, chemProgress) = progressIntelligenceService.computeCombinedNeetReadiness("student_combined_1")
        assertNotNull("Biology snapshot must exist", bioSnapshot)
        assertNotNull("Chemistry progress must exist", chemProgress)

        val combinedScore = chemProgress.combinedNeetProjectedScore
        assertTrue("Combined NEET score must be non-negative", combinedScore >= 0)
        assertTrue("Combined score must equal Bio + Chem", combinedScore == bioSnapshot.projectedBiologyScore + chemProgress.projectedChemistryNeetMarks)
    }

    /**
     * TEST 9: Adaptive Question Selection with Chemistry Weightings
     */
    @Test
    fun test09_adaptive_question_selection_chemistry_weighting() = runBlocking {
        val priorities = questionSelectionService.calculateConceptPriorities("student_adaptive_chem")
        assertTrue("Priorities must not be empty", priorities.isNotEmpty())

        val chemPriorities = priorities.filter { it.conceptId.contains("chem", ignoreCase = true) }
        assertTrue("Chemistry concept priorities must exist", chemPriorities.isNotEmpty())

        // Verify that high-yield chemistry chapters have high NEET importance weight
        val kineticsOrElectro = chemPriorities.find { it.conceptId.contains("kinetics") || it.conceptId.contains("electro") || it.conceptId.contains("solutions") }
        if (kineticsOrElectro != null) {
            assertTrue("Kinetics/Electro/Solutions importance weight must be >= 90", kineticsOrElectro.neetImportanceWeight >= 90.0)
        }

        // Test optimal question selection
        val optimalQ = questionSelectionService.selectOptimalQuestion("c_chem_nernst_equation", "student_adaptive_chem")
        assertNotNull("Optimal question must be selected for Nernst equation", optimalQ)
        assertEquals("c_chem_nernst_equation", optimalQ?.question?.conceptId)
        assertTrue("Options must be populated", optimalQ!!.options.isNotEmpty())
    }

    /**
     * TEST 10: Visual Learning Specifications (Cells, Kinetics, CFSE, Raoult's)
     */
    @Test
    fun test10_visual_learning_specifications() {
        val specs = ChemistryVisualKnowledge.VISUAL_SPECS
        assertTrue("Must contain curated visual specifications", specs.size >= 5)

        // 1. Galvanic Cell
        val cellSpec = ChemistryVisualKnowledge.getVisualSpecForConcept("c_chem_nernst_equation")
        assertNotNull("Electrochemical cell visual spec must exist", cellSpec)
        assertEquals("ELECTROCHEMICAL_CELL", cellSpec?.visualType)
        assertTrue("Must have diagram nodes", cellSpec!!.diagramNodes.isNotEmpty())
        assertTrue("Must have diagram steps", cellSpec.diagramSteps.isNotEmpty())
        assertTrue("Must have exam callouts", cellSpec.examCallouts.isNotEmpty())

        // 2. Arrhenius Energy Diagram
        val arrheniusSpec = ChemistryVisualKnowledge.getVisualSpecForConcept("c_chem_arrhenius_equation")
        assertNotNull("Arrhenius energy profile must exist", arrheniusSpec)
        assertEquals("ENERGY_DIAGRAM", arrheniusSpec?.visualType)

        // 3. Crystal Field Theory
        val cftSpec = ChemistryVisualKnowledge.getVisualSpecForConcept("c_chem_crystal_field_theory")
        assertNotNull("CFSE splitting diagram must exist", cftSpec)
        assertEquals("COORDINATION_GEOMETRY", cftSpec?.visualType)

        // 4. Raoult's Law & Azeotropes
        val raoultSpec = ChemistryVisualKnowledge.getVisualSpecForConcept("c_chem_raoults_law")
        assertNotNull("Raoult's phase diagram must exist", raoultSpec)
        assertEquals("SOLUTION_PROPERTY", raoultSpec?.visualType)
    }

    /**
     * TEST 11: Multi-Tier Rapid Spaced Revision Snippets (30s, 2m, 5m)
     */
    @Test
    fun test11_multi_tier_rapid_spaced_revision_snippets() {
        val snippets = ChemistryVisualKnowledge.REVISION_SNIPPETS
        assertTrue("Must contain multi-tier revision snippets", snippets.size >= 5)

        val kineticsSnippet = ChemistryVisualKnowledge.getRevisionSnippetForConcept("c_chem_integrated_rate_laws")
        assertNotNull("Kinetics snippet must exist", kineticsSnippet)
        assertEquals(ChemistrySubDiscipline.PHYSICAL, kineticsSnippet?.subDiscipline)
        assertTrue("Must have 30-second rapid recall items", kineticsSnippet!!.rapidRecall30s.isNotEmpty())
        assertTrue("Must have 2-minute summary items", kineticsSnippet.summary2m.isNotEmpty())
        assertTrue("Must have 5-minute deep review items", kineticsSnippet.deepReview5m.isNotEmpty())

        // Verify content quality in 30s recall
        val hasFormulaOrTrap = kineticsSnippet.rapidRecall30s.any { it.contains("0.693") || it.contains("First Order") }
        assertTrue("30-second recall must contain key formulas", hasFormulaOrTrap)
    }

    /**
     * TEST 12: AI Teacher Agent Grounded Instruction & Quantum Numbers Off-Topic Guard Fix
     */
    @Test
    fun test12_ai_teacher_agent_grounded_instruction_and_guard() = runBlocking {
        val sessionResult = aiTeacherAgent.startSession(
            conceptId = "c_chem_bohr_model_hydrogen",
            learningGoal = "Master Bohr atomic model and Rydberg formula",
            requestedMode = AdaptiveTeachingMode.STANDARD,
            studentId = "student_teacher_chem"
        )
        assertNotNull("Teaching session must be initialized", sessionResult)

        // Query about quantum numbers should NOT be blocked as off-topic
        val (response, isUnverified) = aiTeacherAgent.answerLearnerQuery(
            sessionId = sessionResult.session.id,
            userQuery = "Explain the principal and azimuthal quantum numbers for hydrogen atom.",
            studentId = "student_teacher_chem"
        )
        assertFalse("Chemistry quantum query must not be flagged as unverified alien topic", isUnverified)
        assertTrue("Tutor response must be populated", response.isNotBlank())
    }

    /**
     * TEST 13: Chemistry Content Quality Intelligence End-to-End Audit
     */
    @Test
    fun test13_chemistry_content_quality_intelligence_audit() = runBlocking {
        val auditReport = qualityIntelligenceService.auditChemistryContentQuality()
        assertNotNull("Audit report must be generated", auditReport)
        assertEquals(15, auditReport.totalChemistryChapters)
        assertTrue("Total chemistry concepts audited must be >= 45", auditReport.conceptsAudited >= 45)
        assertTrue("Total formulas cataloged must be >= 15", auditReport.totalFormulasCataloged >= 15)
        assertTrue("Total visual specs must be >= 5", auditReport.totalVisualSpecs >= 5)
        assertEquals(100.0, auditReport.ncertGroundingPct, 0.01)
        assertEquals("PRODUCTION_READY", auditReport.readinessStatus)
        assertTrue("Quality gate must pass", auditReport.qualityGatePassed)
    }
}
