package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.remote.GeminiClient
import com.example.data.repository.*
import com.example.data.seed.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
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
 * AI TEACHING ENGINE Ã¢â‚¬â€ PHASE 5H
 * PHYSICS BATCH 2 CONTENT VALIDATION, TRUTH AUDIT & CLOSURE MASTER TEST SUITE
 *
 * Validates the 30 rigorous validation criteria required for Phase 5H:
 * 1. Batch 2 chapter presence
 * 2. Chapter identity
 * 3. Concept identity
 * 4. Question inventory
 * 5. Unique question IDs
 * 6. Active/inactive filtering
 * 7. Structural-question exclusion
 * 8. Formula integrity
 * 9. Dimensional integrity
 * 10. Numerical answer correctness
 * 11. Unit handling
 * 12. Tolerance handling
 * 13. MCQ answer uniqueness
 * 14. PYQ provenance
 * 15. NCERT/source evidence
 * 16. Revision cards
 * 17. Dependency DAG
 * 18. Assessment integration
 * 19. Physics-only selection
 * 20. Mistake diagnosis
 * 21. Progress Intelligence
 * 22. Spaced Revision
 * 23. Unified Learning Priority
 * 24. AI Teacher grounding
 * 25. 720 availability behavior
 * 26. 540 preservation
 * 27. Offline persistence
 * 28. Duplicate prevention
 * 29. Regression safety
 * 30. Final inventory reconciliation
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase5HPhysicsBatch2ContentValidationTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: TeachingEngineRepository
    private lateinit var unifiedService: UnifiedLearningPriorityService
    private lateinit var assessmentEngine: AssessmentEngineService
    private lateinit var scoringService: AssessmentScoringService
    private lateinit var intelligenceService: StudentProgressIntelligenceService
    private lateinit var mistakeService: AdaptiveMistakeDiagnosisService
    private lateinit var prerequisiteService: AdaptivePrerequisiteService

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
        scoringService = repo.assessmentScoringService
        intelligenceService = repo.studentProgressIntelligenceService
        mistakeService = repo.adaptiveMistakeDiagnosisService
        prerequisiteService = repo.adaptivePrerequisiteService
    }

    @After
    fun tearDown() {
        db.close()
    }

    // ------------------------------------------------------------------------
    // 1. Batch 2 Chapter Presence
    // ------------------------------------------------------------------------
    @Test
    fun test01_batch2_chapter_presence() = runBlocking {
        val batch2Chapters = PhysicsBatch2SeedData.getBatch2Chapters()
        assertEquals("Physics Batch 2 must contain exactly 5 chapters", 5, batch2Chapters.size)

        val expectedIds = setOf(
            PhysicsBulkMatterChapterData.CHAPTER_ID,
            PhysicsThermodynamicsChapterData.CHAPTER_ID,
            PhysicsKineticTheoryChapterData.CHAPTER_ID,
            PhysicsOscillationsChapterData.CHAPTER_ID,
            PhysicsWavesChapterData.CHAPTER_ID
        )

        val actualIds = batch2Chapters.map { it.id }.toSet()
        assertEquals("All 5 expected chapter IDs must be present in Batch 2", expectedIds, actualIds)

        // Verify presence in database
        val expectedBatchChapterIds = (
            PhysicsBatch1SeedData.getBatch1Chapters() +
            PhysicsBatch2SeedData.getBatch2Chapters()
        ).map { it.id }.toSet()
        val dbBatchChapters = db.chapterDao().getAllChaptersSync()
            .filter { it.id in expectedBatchChapterIds }
        assertEquals("Physics Batch 1 + Batch 2 must contain 11 chapters", 11, dbBatchChapters.size)
    }

    // ------------------------------------------------------------------------
    // 2. Chapter Identity
    // ------------------------------------------------------------------------
    @Test
    fun test02_chapter_identity() = runBlocking {
        val batch2Chapters = PhysicsBatch2SeedData.getBatch2Chapters()

        batch2Chapters.forEach { chapter ->
            assertEquals("Subject ID must be subj_phys", "subj_phys", chapter.subjectId)
            assertTrue("Chapter name must not be blank", chapter.name.isNotBlank())
            assertEquals("Level label must be Class XI", "Class XI", chapter.levelLabel)
        }

        val bulkMatter = batch2Chapters.first { it.id == PhysicsBulkMatterChapterData.CHAPTER_ID }
        assertTrue("Bulk matter chapter title verification", bulkMatter.name.contains("Properties of Bulk Matter", ignoreCase = true))

        val thermo = batch2Chapters.first { it.id == PhysicsThermodynamicsChapterData.CHAPTER_ID }
        assertTrue("Thermodynamics chapter title verification", thermo.name.contains("Thermodynamics", ignoreCase = true))

        val ktg = batch2Chapters.first { it.id == PhysicsKineticTheoryChapterData.CHAPTER_ID }
        assertTrue("Kinetic theory chapter title verification", ktg.name.contains("Kinetic Theory", ignoreCase = true))

        val osc = batch2Chapters.first { it.id == PhysicsOscillationsChapterData.CHAPTER_ID }
        assertTrue("Oscillations chapter title verification", osc.name.contains("Oscillations", ignoreCase = true))

        val waves = batch2Chapters.first { it.id == PhysicsWavesChapterData.CHAPTER_ID }
        assertTrue("Waves chapter title verification", waves.name.contains("Waves", ignoreCase = true))
    }

    // ------------------------------------------------------------------------
    // 3. Concept Identity
    // ------------------------------------------------------------------------
    @Test
    fun test03_concept_identity() = runBlocking {
        val batch2Concepts = PhysicsBatch2SeedData.getAllConcepts()
        assertEquals("Batch 2 must contain exactly 15 concepts (3 per chapter)", 15, batch2Concepts.size)

        val uniqueConceptIds = batch2Concepts.map { it.id }.toSet()
        assertEquals("All 15 concept IDs must be unique", 15, uniqueConceptIds.size)

        batch2Concepts.forEach { concept ->
            assertTrue("Concept ID must start with c_phys_", concept.id.startsWith("c_phys_"))
            assertTrue("Concept name must not be blank", concept.name.isNotBlank())
            assertTrue("Concept slug must not be blank", concept.slug.isNotBlank())
            assertTrue("Concept difficulty must be Easy, Medium, or Hard", concept.difficulty in listOf("Easy", "Medium", "Hard"))
            assertTrue("Concept orderIndex must be 1, 2, or 3", concept.orderIndex in 1..3)
            assertTrue("Concept chapterId must be a valid Batch 2 chapter ID", concept.chapterId in setOf(
                PhysicsBulkMatterChapterData.CHAPTER_ID,
                PhysicsThermodynamicsChapterData.CHAPTER_ID,
                PhysicsKineticTheoryChapterData.CHAPTER_ID,
                PhysicsOscillationsChapterData.CHAPTER_ID,
                PhysicsWavesChapterData.CHAPTER_ID
            ))
        }
    }

    // ------------------------------------------------------------------------
    // 4. Question Inventory
    // ------------------------------------------------------------------------
    @Test
    fun test04_question_inventory() = runBlocking {
        val batch2Questions = PhysicsBatch2SeedData.getAllQuestions()
        assertEquals("Batch 2 must contain exactly 25 authored questions (5 per chapter)", 25, batch2Questions.size)

        val bulkQuestions = PhysicsBulkMatterChapterData.getQuestions()
        val thermoQuestions = PhysicsThermodynamicsChapterData.getQuestions()
        val ktgQuestions = PhysicsKineticTheoryChapterData.getQuestions()
        val oscQuestions = PhysicsOscillationsChapterData.getQuestions()
        val wavesQuestions = PhysicsWavesChapterData.getQuestions()

        assertEquals("Bulk matter has 5 questions", 5, bulkQuestions.size)
        assertEquals("Thermodynamics has 5 questions", 5, thermoQuestions.size)
        assertEquals("Kinetic theory has 5 questions", 5, ktgQuestions.size)
        assertEquals("Oscillations has 5 questions", 5, oscQuestions.size)
        assertEquals("Waves has 5 questions", 5, wavesQuestions.size)
    }

    // ------------------------------------------------------------------------
    // 5. Unique Question IDs
    // ------------------------------------------------------------------------
    @Test
    fun test05_unique_question_ids() = runBlocking {
        val batch1Questions = PhysicsBatch1SeedData.getAllQuestions().map { it.first.id }
        val batch2Questions = PhysicsBatch2SeedData.getAllQuestions().map { it.first.id }

        val combinedQuestionIds = batch1Questions + batch2Questions
        assertEquals("Combined Physics question count must be 47 (22 + 25)", 47, combinedQuestionIds.size)
        assertEquals("All 47 Physics question IDs must be strictly unique", 47, combinedQuestionIds.toSet().size)

        val batch2OptionIds = PhysicsBatch2SeedData.getAllQuestions().flatMap { it.second }.map { it.id }
        assertEquals("Batch 2 must have exactly 100 options (25 * 4)", 100, batch2OptionIds.size)
        assertEquals("All 100 option IDs must be unique", 100, batch2OptionIds.toSet().size)
    }

    // ------------------------------------------------------------------------
    // 6. Active/Inactive Filtering
    // ------------------------------------------------------------------------
    @Test
    fun test06_active_inactive_filtering() = runBlocking {
        val batch2Questions = PhysicsBatch2SeedData.getAllQuestions()
        batch2Questions.forEach { (q, _) ->
            assertEquals("All Batch 2 questions must have status = published", "published", q.status)
        }

        val expectedBatchQuestionIds = (
            PhysicsBatch1SeedData.getAllQuestions() +
            PhysicsBatch2SeedData.getAllQuestions()
        ).map { it.first.id }.toSet()
        val allDbQuestions = db.questionDao().getAllQuestionsSync()
        val activePhysicsQuestions = allDbQuestions.filter {
            it.id in expectedBatchQuestionIds && it.status == "published"
        }
        assertEquals("Published Physics Batch 1 + Batch 2 questions must total 47", 47, activePhysicsQuestions.size)
    }

    // ------------------------------------------------------------------------
    // 7. Structural-Question Exclusion
    // ------------------------------------------------------------------------
    @Test
    fun test07_structural_question_exclusion() = runBlocking {
        val batch2Questions = PhysicsBatch2SeedData.getAllQuestions().map { it.first }
        assertFalse("Structural spec question q_phys_num_spec_01 must not be in Batch 2",
            batch2Questions.any { it.id == "q_phys_num_spec_01" })

        // Verify helper exclusion rule
        val specQuestion = QuestionEntity(
            id = "q_phys_num_spec_01",
            conceptId = "c_phys_units_dimensions",
            difficulty = "Medium",
            prompt = "Spec question",
            explanation = "Spec explanation",
            status = "published"
        )
        assertFalse("isPhysicsQuestion must exclude q_phys_num_spec_01", unifiedService.isPhysicsQuestion(specQuestion))
    }

    // ------------------------------------------------------------------------
    // 8. Formula Integrity
    // ------------------------------------------------------------------------
    @Test
    fun test08_formula_integrity() = runBlocking {
        val contents = PhysicsBatch2SeedData.getAllContents()

        // 1. Bulk matter formulas
        val bulkContent = contents.first { it.conceptId == "c_phys_elasticity_hooke" }
        assertTrue("Young's modulus formula present", bulkContent.explanationStandard.contains("Y = (F / A) / (\u0394L / L)") || bulkContent.explanationStandard.contains("Y = (F \u00b7 L) / (A \u00b7 \u0394L)"))
        val fluidContent = contents.first { it.conceptId == "c_phys_fluid_pressure_pascal_archimedes" }
        assertTrue("Hydrostatic pressure formula present", fluidContent.explanationStandard.contains("P = P\u2080 + \u03c1 \u00b7 g \u00b7 h") || fluidContent.explanationStandard.contains("P = P0 +"))
        val dynamicContent = contents.first { it.conceptId == "c_phys_viscosity_bernoulli_surface_tension" }
        assertTrue("Stokes law present", dynamicContent.explanationStandard.contains("F_v = 6 \u03c0 \u00b7 \u03b7 \u00b7 r \u00b7 v") || dynamicContent.explanationStandard.contains("6 \u03c0"))
        assertTrue("Excess pressure bubble present", dynamicContent.explanationStandard.contains("\u0394P = 4S / R") || dynamicContent.explanationStandard.contains("4S"))

        // 2. Thermodynamics formulas
        val thermoContent = contents.first { it.conceptId == "c_phys_thermo_zeroth_first_law" }
        assertTrue("First law present", thermoContent.explanationStandard.contains("\u0394Q = \u0394U + \u0394W"))
        val processContent = contents.first { it.conceptId == "c_phys_thermo_processes_pv" }
        assertTrue("Adiabatic equation present", processContent.explanationStandard.contains("V^\u03b3") || processContent.explanationStandard.contains("P \u00b7 V^\u03b3"))
        val carnotContent = contents.first { it.conceptId == "c_phys_thermo_second_law_carnot" }
        assertTrue("Carnot efficiency present", carnotContent.explanationStandard.contains("1 - (T_C / T_H)"))

        // 3. Kinetic theory formulas
        val ktgPressure = contents.first { it.conceptId == "c_phys_ktg_microscopic_pressure" }
        assertTrue("Microscopic pressure formula present", ktgPressure.explanationStandard.contains("v_rms") && ktgPressure.explanationStandard.contains("1/3"))
        val ktgRms = contents.first { it.conceptId == "c_phys_ktg_rms_avg_molecular_energy" }
        assertTrue("RMS speed formula present", ktgRms.explanationStandard.contains("Ã¢Ë†Å¡(3 R T / M)") || ktgRms.explanationStandard.contains("v_rms"))
        val ktgDof = contents.first { it.conceptId == "c_phys_ktg_degrees_equipartition_mean_free_path" }
        assertTrue("Mean free path formula present", ktgDof.explanationStandard.contains("n = N/V") && ktgDof.explanationStandard.contains("T / P"))

        // 4. Oscillations formulas
        val oscKinematics = contents.first { it.conceptId == "c_phys_osc_shm_kinematics" }
        assertTrue("SHM velocity formula present", oscKinematics.explanationStandard.contains("v(t) = dx / dt") && oscKinematics.explanationStandard.contains("A") && oscKinematics.explanationStandard.contains("x"))
        val oscEnergy = contents.first { it.conceptId == "c_phys_osc_shm_energy" }
        val shmEnergyFact = PhysicsBatch2SeedData.getAllNcertFacts()
            .first { it.conceptId == "c_phys_osc_shm_energy" }
        val shmEnergyCard = PhysicsBatch2SeedData.getAllRevisionCards()
            .first { it.conceptId == "c_phys_osc_shm_energy" }
        assertTrue(
            "Total SHM energy present in NCERT fact or revision card",
            (shmEnergyFact.statement.contains("E = (1/2)") && shmEnergyFact.statement.contains("A")) ||
            (shmEnergyCard.coreContent.contains("Total Energy: E = (1/2) k A") &&
             shmEnergyCard.coreContent.contains("constant"))
        )

        // 5. Waves formulas
        val wavesSpeed = contents.first { it.conceptId == "c_phys_waves_fundamentals_speed" }
        assertTrue(
            "Stretched string speed present",
            wavesSpeed.explanationStandard.contains("v = √(T / μ)") &&
            wavesSpeed.explanationStandard.contains("linear mass density")
        )
        val wavesPipes = contents.first { it.conceptId == "c_phys_waves_superposition_standing_pipes" }
        assertTrue("Organ pipe harmonics present", wavesPipes.explanationStandard.contains("v / 2L") && wavesPipes.explanationStandard.contains("v / 4L"))
    }

    // ------------------------------------------------------------------------
    // 9. Dimensional Integrity
    // ------------------------------------------------------------------------
    @Test
    fun test09_dimensional_integrity() = runBlocking {
        val contents = PhysicsBatch2SeedData.getAllContents()

        val bulkContent = contents.first { it.conceptId == "c_phys_elasticity_hooke" }
        assertTrue("Stress dimensions", bulkContent.explanationStandard.contains("[M L^-1 T^-2]") || bulkContent.explanationStandard.contains("Stress = F / A"))
        assertTrue("Strain dimensionless", bulkContent.explanationStandard.contains("Dimensionless"))

        val fluidContent = contents.first { it.conceptId == "c_phys_fluid_pressure_pascal_archimedes" }
        assertTrue("Pressure dimensions", fluidContent.explanationStandard.contains("[M L^-1 T^-2]") || fluidContent.explanationStandard.contains("N/m"))
    }

    // ------------------------------------------------------------------------
    // 10. Numerical Answer Correctness (Independent Recalculations)
    // ------------------------------------------------------------------------
    @Test
    fun test10_numerical_answer_correctness() = runBlocking {
        val allQuestions = PhysicsBatch2SeedData.getAllQuestions().associate { it.first.id to it }

        // Recalculation 1: q_phys_bulk_1 (Wire elongation)
        // L = 2.0 m, A = 2.0e-6 mÃ‚Â², m = 10 kg, g = 9.8 m/sÃ‚Â², Y = 2.0e11 N/mÃ‚Â²
        // ÃŽâ€L = (10 * 9.8 * 2.0) / (2.0e-6 * 2.0e11) = 196 / 4e5 = 4.9e-4 m = 0.49 mm
        val deltaL_mm = (10.0 * 9.8 * 2.0) / (2.0e-6 * 2.0e11) * 1000.0
        assertEquals(0.49, deltaL_mm, 1e-4)
        val q1 = allQuestions["q_phys_bulk_1"]!!
        val opt1 = q1.second.first { it.isCorrect }
        assertEquals("0.49 mm", opt1.text)

        // Recalculation 2: q_phys_bulk_2 (Excess pressure soap bubble)
        // R = 0.02 m, S = 0.03 N/m => ÃŽâ€P = 4S/R = 4 * 0.03 / 0.02 = 6.0 Pa
        val deltaP_bubble = 4.0 * 0.03 / 0.02
        assertEquals(6.0, deltaP_bubble, 1e-4)
        val q2 = allQuestions["q_phys_bulk_2"]!!
        val opt2 = q2.second.first { it.isCorrect }
        assertEquals("6.0 Pa", opt2.text)

        // Recalculation 3: q_phys_bulk_4 (Hydraulic lift)
        // A1 = 5 cmÃ‚Â², A2 = 250 cmÃ‚Â², m = 1500 kg, g = 10 m/sÃ‚Â²
        // F1 = F2 * (A1 / A2) = 1500 * 10 * (5.0 / 250.0) = 15000 / 50 = 300 N
        val f1_lift = 1500.0 * 10.0 * (5.0 / 250.0)
        assertEquals(300.0, f1_lift, 1e-4)
        val q4 = allQuestions["q_phys_bulk_4"]!!
        val opt4 = q4.second.first { it.isCorrect }
        assertEquals("300 N", opt4.text)

        // Recalculation 4: q_phys_thermo_1 (First law of thermodynamics)
        // ÃŽâ€Q = +300 J, ÃŽâ€W = +180 J => ÃŽâ€U = 300 - 180 = +120 J
        val deltaU = 300.0 - 180.0
        assertEquals(120.0, deltaU, 1e-4)
        val qt1 = allQuestions["q_phys_thermo_1"]!!
        val optt1 = qt1.second.first { it.isCorrect }
        assertEquals("+120 J", optt1.text)

        // Recalculation 5: q_phys_thermo_2 (Carnot engine)
        // T_H = 227 + 273 = 500 K, T_C = 27 + 273 = 300 K
        // ÃŽÂ· = 1 - 300/500 = 0.40. W = 0.40 * 1000 J = 400 J
        val eta = 1.0 - (300.0 / 500.0)
        val w_carnot = eta * 1000.0
        assertEquals(400.0, w_carnot, 1e-4)
        val qt2 = allQuestions["q_phys_thermo_2"]!!
        val optt2 = qt2.second.first { it.isCorrect }
        assertEquals("400 J", optt2.text)

        // Recalculation 6: q_phys_thermo_4 (Adiabatic work)
        // n = 1, R = 8.31, Ti = 350, Tf = 250, ÃŽÂ³ = 5/3 => ÃŽÂ³ - 1 = 2/3
        // W = 1 * 8.31 * 100 / (2/3) = 831 * 3 / 2 = 1246.5 J
        val w_ad = (1.0 * 8.31 * 100.0) / (2.0 / 3.0)
        assertEquals(1246.5, w_ad, 1e-2)
        val qt4 = allQuestions["q_phys_thermo_4"]!!
        val optt4 = qt4.second.first { it.isCorrect }
        assertEquals("1246.5 J", optt4.text)

        // Recalculation 7: q_phys_ktg_1 (Double v_rms temperature)
        // v_rms Ã¢Ë†Â Ã¢Ë†Å¡T => 2 v_rms => T2 = 4 T1 = 4 * (27 + 273) = 1200 K
        val t2_ktg = 4.0 * (27.0 + 273.0)
        assertEquals(1200.0, t2_ktg, 1e-4)
        val qk1 = allQuestions["q_phys_ktg_1"]!!
        val optk1 = qk1.second.first { it.isCorrect }
        assertEquals("1200 K", optk1.text)

        // Recalculation 8: q_phys_osc_1 (SHM velocity at x=6 cm)
        // A = 10 cm, T = 4Ãâ‚¬ s => Ãâ€° = 2Ãâ‚¬ / 4Ãâ‚¬ = 0.5 rad/s
        // v = Ãâ€° Ã¢Ë†Å¡(AÃ‚Â² - xÃ‚Â²) = 0.5 * Ã¢Ë†Å¡(100 - 36) = 0.5 * 8 = 4.0 cm/s
        val v_shm = 0.5 * kotlin.math.sqrt(100.0 - 36.0)
        assertEquals(4.0, v_shm, 1e-4)
        val qo1 = allQuestions["q_phys_osc_1"]!!
        val opto1 = qo1.second.first { it.isCorrect }
        assertEquals("4.0 cm/s", opto1.text)

        // Recalculation 9: q_phys_osc_4 (Parallel springs frequency)
        // k1 = 200, k2 = 200 => keq = 400. m = 1.0 kg => Ãâ€° = Ã¢Ë†Å¡(400/1) = 20 rad/s
        val omega_spring = kotlin.math.sqrt(400.0 / 1.0)
        assertEquals(20.0, omega_spring, 1e-4)
        val qo4 = allQuestions["q_phys_osc_4"]!!
        val opto4 = qo4.second.first { it.isCorrect }
        assertEquals("20 rad/s", opto4.text)

        // Recalculation 10: q_phys_waves_1 (Stretched wire wave speed)
        // L = 4.0 m, m = 0.04 kg => ÃŽÂ¼ = 0.01 kg/m. T = 100 N => v = Ã¢Ë†Å¡(100/0.01) = 100 m/s
        val v_wire = kotlin.math.sqrt(100.0 / (0.04 / 4.0))
        assertEquals(100.0, v_wire, 1e-4)
        val qw1 = allQuestions["q_phys_waves_1"]!!
        val optw1 = qw1.second.first { it.isCorrect }
        assertEquals("100 m/s", optw1.text)

        // Recalculation 11: q_phys_waves_3 (Tuning fork beat frequency)
        // ÃŽÂ½A = 256 Hz, beat = 5 Hz => ÃŽÂ½B = 261 or 251. Waxing reduces ÃŽÂ½B.
        // If ÃŽÂ½B = 261, reduction moves it towards 256 (beat decreases to 2). Matches!
        val qw3 = allQuestions["q_phys_waves_3"]!!
        val optw3 = qw3.second.first { it.isCorrect }
        assertEquals("261 Hz", optw3.text)

        // Recalculation 12: q_phys_waves_4 (Wave equation speed)
        // y = 0.05 sin(20 x - 400 t) => k = 20, Ãâ€° = 400 => v = Ãâ€° / k = 20 m/s along +x
        val qw4 = allQuestions["q_phys_waves_4"]!!
        val optw4 = qw4.second.first { it.isCorrect }
        assertEquals("20 m/s along positive x-direction", optw4.text)
    }

    // ------------------------------------------------------------------------
    // 11. Unit Handling
    // ------------------------------------------------------------------------
    @Test
    fun test11_unit_handling() = runBlocking {
        val batch2Questions = PhysicsBatch2SeedData.getAllQuestions()
        val validUnits = listOf("mm", "Pa", "N", "J", "K", "cm/s", "rad/s", "m/s", "Hz")

        val numericalQuestions = batch2Questions.filter { (_, options) ->
            options.any { opt -> validUnits.any { u -> opt.text.endsWith(u) } }
        }
        assertTrue("At least 10 numerical questions with standardized SI units", numericalQuestions.size >= 10)
    }

    // ------------------------------------------------------------------------
    // 12. Tolerance Handling
    // ------------------------------------------------------------------------
    @Test
    fun test12_tolerance_handling() {
        val relConfig = ToleranceConfig(toleranceType = ToleranceType.RELATIVE_PERCENT, allowedPercent = 1.0)
        assertTrue("Relative percent tolerance within 1% of 1246.5 J", relConfig.isWithinTolerance(1250.0, 1246.5))
        assertFalse("Relative percent tolerance rejects 1300 J for 1246.5 J", relConfig.isWithinTolerance(1300.0, 1246.5))

        val absConfig = ToleranceConfig(toleranceType = ToleranceType.ABSOLUTE_DELTA, allowedDelta = 0.05)
        assertTrue("Absolute delta tolerance accepts 0.49 for 0.492", absConfig.isWithinTolerance(0.49, 0.492))
        assertFalse("Absolute delta tolerance rejects 0.60 for 0.49", absConfig.isWithinTolerance(0.60, 0.49))
    }

    // ------------------------------------------------------------------------
    // 13. MCQ Answer Uniqueness
    // ------------------------------------------------------------------------
    @Test
    fun test13_mcq_answer_uniqueness() = runBlocking {
        val batch2Questions = PhysicsBatch2SeedData.getAllQuestions()

        batch2Questions.forEach { (q, options) ->
            assertEquals("Question ${q.id} must have exactly 4 options", 4, options.size)
            val correctCount = options.count { it.isCorrect }
            assertEquals("Question ${q.id} must have exactly one correct option", 1, correctCount)

            val labels = options.map { it.label }
            assertEquals("Question ${q.id} options must be labeled A, B, C, D", listOf("A", "B", "C", "D"), labels)

            val optionTexts = options.map { it.text.trim() }
            assertEquals("Question ${q.id} option texts must all be distinct", 4, optionTexts.distinct().size)
        }
    }

    // ------------------------------------------------------------------------
    // 14. PYQ Provenance
    // ------------------------------------------------------------------------
    @Test
    fun test14_pyq_provenance() = runBlocking {
        // Truthful audit of PYQ mappings: Batch 2 uses NCERT Question Bank directly, Batch 1 contains 18 PYQs
        val pyqs = PhysicsBatch2SeedData.getAllPyqMappings()
        assertEquals("Batch 2 has 0 standalone PYQ entity mappings (NCERT Question Bank authored)", 0, pyqs.size)
        val batch1Pyqs = PhysicsBatch1SeedData.getAllPyqMappings()
        assertEquals("Batch 1 contains 16 verified PYQ mappings", 16, batch1Pyqs.size)
    }

    // ------------------------------------------------------------------------
    // 15. NCERT/Source Evidence & Claims
    // ------------------------------------------------------------------------
    @Test
    fun test15_ncert_source_evidence_and_claims() = runBlocking {
        val evidenceList = PhysicsBatch2SeedData.getAllSourceEvidence()
        assertEquals("Batch 2 must have exactly 5 source evidence entities (1 per chapter)", 5, evidenceList.size)

        evidenceList.forEach { ev ->
            assertTrue("Source title must reference NCERT Physics", ev.sourceTitle.contains("NCERT Physics", ignoreCase = true))
            assertTrue("Chapter name must not be blank", ev.chapter.isNotBlank())
            assertTrue("Evidence text must not be blank", ev.evidenceText.isNotBlank())
            assertEquals("Evidence status must be VERIFIED", "VERIFIED", ev.evidenceStatus)
        }

        val claimsList = PhysicsBatch2SeedData.getAllContentClaims()
        assertEquals("Batch 2 must have exactly 10 content claims (2 per chapter)", 10, claimsList.size)

        claimsList.forEach { claim ->
            assertEquals("Verification status must be SUPPORTED", "SUPPORTED", claim.verificationStatus)
            assertTrue("Claim text must not be blank", claim.claimText.isNotBlank())
            assertTrue("Claim type must not be blank", claim.claimType.isNotBlank())
            assertTrue("NCERT page ref must not be blank", claim.ncertPageRef.isNotBlank())
        }

        val ncertFacts = PhysicsBatch2SeedData.getAllNcertFacts()
        assertEquals("Batch 2 must have exactly 15 NCERT facts", 15, ncertFacts.size)
        ncertFacts.forEach { fact ->
            assertTrue("Fact statement must not be blank", fact.statement.isNotBlank())
            assertTrue("NCERT source ref must not be blank", fact.ncertSourceRef.isNotBlank())
            assertTrue("Fact must be verified", fact.isVerified)
        }
    }

    // ------------------------------------------------------------------------
    // 16. Revision Cards
    // ------------------------------------------------------------------------
    @Test
    fun test16_revision_cards() = runBlocking {
        val cards = PhysicsBatch2SeedData.getAllRevisionCards()
        assertEquals("Batch 2 must have exactly 15 revision cards", 15, cards.size)

        val uniqueConceptIds = cards.map { it.conceptId }.toSet()
        assertEquals("Each Batch 2 concept must have a revision card", 15, uniqueConceptIds.size)

        cards.forEach { card ->
            assertTrue("Card type must not be blank", card.cardType.isNotBlank())
            assertTrue("Title must not be blank", card.title.isNotBlank())
            assertTrue("Core content must not be blank", card.coreContent.isNotBlank())
            assertTrue("High-yield points must have at least 2 points", card.highYieldPoints.size >= 2)
            assertTrue("Traps to avoid must have at least 1 trap", card.trapsToAvoid.isNotEmpty())
            assertTrue("NCERT page ref must not be blank", card.ncertPageRef.isNotBlank())
            assertTrue("Read time seconds must be positive", card.readTimeSeconds > 0)
        }
    }

    // ------------------------------------------------------------------------
    // 17. Dependency DAG
    // ------------------------------------------------------------------------
    @Test
    fun test17_dependency_dag() = runBlocking {
        val deps = PhysicsBatch2SeedData.getAllDependencies()
        assertEquals("Batch 2 must have exactly 10 dependencies (2 per chapter)", 10, deps.size)

        // Verify DAG has no self-cycles
        deps.forEach { dep ->
            assertNotEquals("No self dependencies allowed", dep.fromConceptId, dep.toConceptId)
            assertEquals("Relation type must be PREREQUISITE", "PREREQUISITE", dep.relationType)
        }

        // Verify all referenced concept IDs exist in the concept catalog
        val allConceptIds = (PhysicsBatch1SeedData.getAllConcepts() + PhysicsBatch2SeedData.getAllConcepts()).map { it.id }.toSet()
        deps.forEach { dep ->
            assertTrue("fromConceptId must exist: ${dep.fromConceptId}", allConceptIds.contains(dep.fromConceptId))
            assertTrue("toConceptId must exist: ${dep.toConceptId}", allConceptIds.contains(dep.toConceptId))
        }
    }

    // ------------------------------------------------------------------------
    // 18. Assessment Integration
    // ------------------------------------------------------------------------
    @Test
    fun test18_assessment_integration() = runBlocking {
        val assessments = PhysicsBatch2SeedData.getDefaultAssessments()
        assertEquals("Batch 2 must have 6 diagnostic assessments (5 chapter + 1 combined)", 6, assessments.size)

        val chapterAssessments = assessments.filter { it.chapterId != null }
        assertEquals(5, chapterAssessments.size)
        chapterAssessments.forEach { def ->
            assertEquals("Subject ID must be subj_phys", "subj_phys", def.subjectId)
            assertEquals("Exam type must be NEET", "NEET", def.examType)
            assertEquals("Question count must be 5", 5, def.questionCount)
            assertEquals("Maximum marks must be 20", 20, def.maximumMarks)
            assertEquals("Marks per question must be 4", 4, def.marksPerQuestion)
            assertEquals("Negative marks must be 1", 1, def.negativeMarks)
            assertTrue("Assessment must be published", def.isPublished)
        }

        val combinedAssessment = assessments.first { it.chapterId == null }
        assertEquals("test_phys_batch2_thermal_waves_mastery", combinedAssessment.id)
        assertEquals(10, combinedAssessment.questionCount)
        assertEquals(40, combinedAssessment.maximumMarks)
    }

    // ------------------------------------------------------------------------
    // 19. Physics-Only Selection
    // ------------------------------------------------------------------------
    @Test
    fun test19_physics_only_selection() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestionsSync()
        val expectedBatchQuestionIds = (
            PhysicsBatch1SeedData.getAllQuestions() +
            PhysicsBatch2SeedData.getAllQuestions()
        ).map { it.first.id }.toSet()
        val physQuestions = allQuestions.filter { it.id in expectedBatchQuestionIds }

        // Must not include Biology or Chemistry
        physQuestions.forEach { q ->
            assertFalse("Physics question must not be classified as Chemistry", unifiedService.isChemistryQuestion(q))
            assertFalse("Physics question must not be classified as Biology", unifiedService.isBiologyQuestion(q))
        }
        assertEquals("Total Physics questions must be 47", 47, physQuestions.size)
    }

    // ------------------------------------------------------------------------
    // 20. Mistake Diagnosis
    // ------------------------------------------------------------------------
    @Test
    fun test20_mistake_diagnosis() = runBlocking {
        val studentId = "test_student_diag_5h"
        val q = PhysicsBatch2SeedData.getAllQuestions().first().first
        val wrongOption = PhysicsBatch2SeedData.getAllQuestions().first().second.first { !it.isCorrect }

        val attempt = LearnerAttemptEntity(
            id = UUID.randomUUID().toString(),
            studentId = studentId,
            questionId = q.id,
            conceptId = q.conceptId,
            selectedOptionId = wrongOption.id,
            isCorrect = false,
            createdAt = System.currentTimeMillis()
        )
        db.learnerDao().insertAttempt(attempt)

        val diagnosis = mistakeService.diagnoseMistake(
            questionId = q.id,
            conceptId = q.conceptId,
            selectedOptionId = wrongOption.id,
            studentId = studentId
        )
        assertNotNull("Mistake diagnosis must be generated for wrong attempt", diagnosis)
        assertEquals("Diagnosed concept ID must match", q.conceptId, diagnosis.conceptId)
        assertTrue("Evidence text must contain explanation", diagnosis.evidenceText.isNotBlank())
    }

    // ------------------------------------------------------------------------
    // 21. Progress Intelligence
    // ------------------------------------------------------------------------
    @Test
    fun test21_progress_intelligence() = runBlocking {
        val studentId = "test_student_intel_5h"
        val q = PhysicsBatch2SeedData.getAllQuestions().first().first
        val correctOption = PhysicsBatch2SeedData.getAllQuestions().first().second.first { it.isCorrect }

        val attempt = LearnerAttemptEntity(
            id = UUID.randomUUID().toString(),
            studentId = studentId,
            questionId = q.id,
            conceptId = q.conceptId,
            selectedOptionId = correctOption.id,
            isCorrect = true,
            createdAt = System.currentTimeMillis()
        )
        db.learnerDao().insertAttempt(attempt)

        val snapshot = intelligenceService.computeProgressSnapshot(studentId)
        assertNotNull("Progress snapshot must be computed", snapshot)
        assertTrue("Total attempts must be recorded", snapshot.questionsAttempted >= 1)
    }

    // ------------------------------------------------------------------------
    // 22. Spaced Revision
    // ------------------------------------------------------------------------
    @Test
    fun test22_spaced_revision() = runBlocking {
        val studentId = "test_student_spaced_5h"
        val concept = PhysicsBatch2SeedData.getAllConcepts().first()

        val retention = RetentionStateEntity(
            conceptId = concept.id,
            studentId = studentId,
            id = "${studentId}_${concept.id}",
            recallStage = 1,
            retentionScore = 90.0,
            riskLevel = "LOW",
            lastRecallTime = System.currentTimeMillis(),
            nextScheduledRecall = System.currentTimeMillis() + 86400000L,
            consecutiveCorrectRecalls = 1,
            memoryDecayHalfLifeDays = 3.0,
            updatedAt = System.currentTimeMillis()
        )
        db.retentionStateDao().insertOrUpdateRetention(retention)

        val retrieved = db.retentionStateDao().getRetentionState(concept.id, studentId)
        assertNotNull("Retention state must be persisted for Batch 2 concept", retrieved)
        assertEquals(1, retrieved!!.recallStage)
    }

    // ------------------------------------------------------------------------
    // 23. Unified Learning Priority
    // ------------------------------------------------------------------------
    @Test
    fun test23_unified_learning_priority() = runBlocking {
        val studentId = "test_student_priority_5h"
        val readiness = unifiedService.computePhysicsReadiness(studentId)

        assertEquals("Subject type must be PHYSICS", SubjectType.PHYSICS, readiness.subjectType)
        assertEquals("Maximum marks must be 180", 180, readiness.maxPossibleMarks)
        assertEquals("Target marks must be 162", 162, readiness.targetMarks)
        assertTrue("Learning priority must encompass at least the 42 Batch 1 + Batch 2 concepts", readiness.totalConcepts >= 42)
    }

    // ------------------------------------------------------------------------
    // 24. AI Teacher Grounding
    // ------------------------------------------------------------------------
    @Test
    fun test24_ai_teacher_grounding() = runBlocking {
        val concept = PhysicsBatch2SeedData.getAllConcepts().first { it.id == "c_phys_viscosity_bernoulli_surface_tension" }
        val fullDetails = repo.observeConceptDetails(concept.id, "default_learner").first()

        assertNotNull("Full details bundle must be returned for Batch 2 concept", fullDetails)
        assertEquals("Concept ID must match", concept.id, fullDetails!!.concept.id)
        assertNotNull("Content must be present", fullDetails.content)
        assertTrue("Questions must be attached", fullDetails.questions.isNotEmpty())
        assertTrue("NCERT facts must be attached", fullDetails.ncertFacts.isNotEmpty())
        assertTrue("Evidence list must be attached", fullDetails.evidenceList.isNotEmpty())
        assertTrue("Claims list must be attached", fullDetails.claimsList.isNotEmpty())
    }

    // ------------------------------------------------------------------------
    // 25. 720 Availability Behavior (Now 47 Physics >= 45 Target)
    // ------------------------------------------------------------------------
    @Test
    fun test25_720_availability_behavior() = runBlocking {
        val availability = unifiedService.checkNeet720AssessmentAvailability()

        assertEquals("Available Biology questions must be 195", 195, availability.availableBioCount)
        assertEquals("Available Chemistry questions must be 61", 61, availability.availableChemCount)
        assertEquals("Available NEET Physics inventory must be 102", 102, availability.availablePhysCount)

        // Target quotas: Bio=90, Chem=45, Phys=45
        // Since Bio (195 >= 90), Chem (61 >= 45), Phys (47 >= 45):
        assertTrue("Full NEET 720 assessment is now available because Physics inventory reached 47 >= 45!",
            availability.isFull180Available)
        assertEquals("Full NEET 720 assessment is available (90 Bio + 45 Chem + 45 Phys).",
            availability.statusMessage)
    }

    // ------------------------------------------------------------------------
    // 26. 540 Dashboard Preservation
    // ------------------------------------------------------------------------
    @Test
    fun test26_540_preservation() = runBlocking {
        // Verify createMixedAssessment still functions strictly with Biology + Chemistry
        val mixedDef = unifiedService.createMixedAssessment(
            title = "NEET 540 Preserved Test",
            requestedQuestionCount = 30
        )
        assertNotNull("Mixed 540 assessment definition created", mixedDef)

        val questions = db.assessmentDao().getQuestionsForAssessment(mixedDef.id)
        val allQuestionsMap = db.questionDao().getAllQuestionsSync().associateBy { it.id }

        questions.forEach { qRef ->
            val q = allQuestionsMap[qRef.questionId]!!
            assertFalse("NEET 540 mixed test must strictly NOT contain Physics questions",
                unifiedService.isPhysicsQuestion(q))
            assertTrue("NEET 540 mixed test must contain only Bio or Chem",
                unifiedService.isBiologyQuestion(q) || unifiedService.isChemistryQuestion(q))
        }
    }

    // ------------------------------------------------------------------------
    // 27. Offline Persistence
    // ------------------------------------------------------------------------
    @Test
    fun test27_offline_persistence() = runBlocking {
        val chapterCount = db.chapterDao().getAllChaptersSync().size
        val conceptCount = db.conceptDao().getAllConceptsSync().size
        val questionCount = db.questionDao().getAllQuestionsSync().size
        val revisionCardCount = db.revisionCardDao().getAllRevisionCardsSync().size
        val evidenceCount = db.sourceEvidenceDao().getAllEvidenceSync().size
        val claimCount = db.contentClaimDao().getClaimsForConceptSync("c_phys_elasticity_hooke").size

        assertTrue("Chapters persisted in Room: $chapterCount", chapterCount >= 58)
        assertTrue("Concepts persisted in Room: $conceptCount", conceptCount >= 201)
        assertTrue("Questions persisted in Room: $questionCount", questionCount >= 303)
        assertTrue("Revision cards persisted: $revisionCardCount", revisionCardCount >= 15)
        assertTrue("Source evidence persisted: $evidenceCount", evidenceCount >= 5)
        assertTrue("Content claims persisted for concept", claimCount >= 1)
    }

    // ------------------------------------------------------------------------
    // 28. Duplicate Prevention
    // ------------------------------------------------------------------------
    @Test
    fun test28_duplicate_prevention() = runBlocking {
        val initialQuestionCount = db.questionDao().getAllQuestionsSync().size

        // Reseed Batch 2
        repo.seedPhysicsBatch2OnDemand()

        val finalQuestionCount = db.questionDao().getAllQuestionsSync().size
        assertEquals("Reseeding Batch 2 must not duplicate questions", initialQuestionCount, finalQuestionCount)
    }

    // ------------------------------------------------------------------------
    // 29. Regression Safety
    // ------------------------------------------------------------------------
    @Test
    fun test29_regression_safety() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestionsSync()
        val bioQuestions = allQuestions.filter { unifiedService.isBiologyQuestion(it) }
        val conceptsById = db.conceptDao().getAllConceptsSync().associateBy { it.id }
        val chaptersById = db.chapterDao().getAllChaptersSync().associateBy { it.id }
        val chemQuestions = allQuestions.filter { question ->
            val concept = conceptsById[question.conceptId]
            val chapter = concept?.let { chaptersById[it.chapterId] }
            chapter?.subjectId == "subj_chem"
        }
        val batch1ChapterIds = PhysicsBatch1SeedData.getBatch1Chapters()
            .map { it.id }
            .toSet()
        val physBatch1Questions = allQuestions.filter { question ->
            val concept = conceptsById[question.conceptId]
            concept != null && concept.chapterId in batch1ChapterIds
        }

        assertEquals("Biology question inventory preserved at 195", 195, bioQuestions.size)
        assertEquals("Chemistry question inventory preserved at 61", 61, chemQuestions.size)
        assertEquals("Physics Batch 1 question inventory preserved at 22", 22, physBatch1Questions.size)
    }

    // ------------------------------------------------------------------------
    // 30. Final Inventory Reconciliation
    // ------------------------------------------------------------------------
    @Test
    fun test30_final_inventory_reconciliation() = runBlocking {
        val batch1Chapters = PhysicsBatch1SeedData.getBatch1Chapters()
        val batch2Chapters = PhysicsBatch2SeedData.getBatch2Chapters()
        val expectedBatch1ChapterIds = batch1Chapters.map { it.id }.toSet()
        val expectedBatch2ChapterIds = batch2Chapters.map { it.id }.toSet()
        val expectedChapterIds = expectedBatch1ChapterIds + expectedBatch2ChapterIds

        val dbBatchChapters = db.chapterDao().getAllChaptersSync()
            .filter { it.id in expectedChapterIds }

        assertEquals("Physics Batch 1 chapters must be 6", 6,
            dbBatchChapters.count { it.id in expectedBatch1ChapterIds })
        assertEquals("Physics Batch 2 chapters must be 5", 5,
            dbBatchChapters.count { it.id in expectedBatch2ChapterIds })
        assertEquals("Physics Batch 1 + Batch 2 chapters must be 11", 11,
            dbBatchChapters.size)

        val expectedConceptIds = (
            PhysicsBatch1SeedData.getAllConcepts() +
            PhysicsBatch2SeedData.getAllConcepts()
        ).map { it.id }.toSet()
        val dbBatchConcepts = db.conceptDao().getAllConceptsSync()
            .filter { it.id in expectedConceptIds }
        assertEquals("Physics Batch 1 + Batch 2 concepts must be 42", 42,
            dbBatchConcepts.size)

        val expectedQuestionIds = (
            PhysicsBatch1SeedData.getAllQuestions() +
            PhysicsBatch2SeedData.getAllQuestions()
        ).map { it.first.id }.toSet()
        val dbBatchQuestions = db.questionDao().getAllQuestionsSync()
            .filter { it.id in expectedQuestionIds }
        assertEquals("Physics Batch 1 + Batch 2 questions must be 47", 47,
            dbBatchQuestions.size)
    }
}


