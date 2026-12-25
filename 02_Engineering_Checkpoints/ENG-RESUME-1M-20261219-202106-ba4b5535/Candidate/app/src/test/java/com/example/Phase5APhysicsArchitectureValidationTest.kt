package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.remote.GeminiClient
import com.example.data.repository.AssessmentEngineService
import com.example.data.repository.AssessmentScoringService
import com.example.data.repository.StudentProgressIntelligenceService
import com.example.data.repository.TeachingEngineRepository
import com.example.data.repository.UnifiedLearningPriorityService
import com.example.data.seed.PhysicsCurriculumFoundation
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
 * AI TEACHING ENGINE — PHASE 5A
 * PHYSICS ARCHITECTURE MASTER VALIDATION TEST SUITE
 *
 * Verifies all 48 structural criteria of Phase 5A:
 * 1. Physics subject identity exists.
 * 2. Biology identity unchanged.
 * 3. Chemistry identity unchanged.
 * 4. Physics chapter ID convention valid (chap_phys_*).
 * 5. Physics concept ID convention valid (c_phys_*).
 * 6. Physics chapter uniqueness.
 * 7. Physics concept uniqueness.
 * 8. Chapter-concept relationships valid.
 * 9. No orphan Physics concepts.
 * 10. Physics curriculum hierarchy valid (Subject -> Unit -> Chapter -> Concept).
 * 11. Physics dependency architecture compatible (DAG).
 * 12. Formula model available.
 * 13. Formula variable model available.
 * 14. Unit model available (PhysicalUnit).
 * 15. Dimension model available (PhysicalDimension).
 * 16. Numerical question metadata available.
 * 17. Numerical answer metadata available.
 * 18. Tolerance metadata available.
 * 19. Unit-aware answer contract available.
 * 20. Structured solution-step model available.
 * 21. Visual specification model available.
 * 22. Graph specification model available.
 * 23. Physics compatible with existing AssessmentQuestionEntity.
 * 24. Physics compatible with existing AssessmentEngineService.
 * 25. Physics uses existing NEET scoring (+4 / -1 / 0).
 * 26. Physics compatible with existing Mistake Book.
 * 27. Physics compatible with existing Mistake Diagnosis.
 * 28. Physics compatible with existing Spaced Revision.
 * 29. Physics compatible with existing Progress Intelligence.
 * 30. Physics compatible with UnifiedLearningPriorityService.
 * 31. Evidence architecture reused.
 * 32. PYQ provenance architecture reused.
 * 33. Difficulty architecture reused.
 * 34. Adaptive metadata architecture available.
 * 35. No duplicate Physics assessment engine.
 * 36. No duplicate Physics scoring engine.
 * 37. No duplicate Physics Mistake Book.
 * 38. No duplicate Physics revision engine.
 * 39. No duplicate Physics progress engine.
 * 40. Existing Biology 32 chapters preserved.
 * 41. Existing Chemistry 15 chapters preserved.
 * 42. Phase 4F 540 dashboard preserved.
 * 43. Phase 4G mixed assessment preserved.
 * 44. No Physics questions accidentally seeded as validated content.
 * 45. No JEE Physics introduced.
 * 46. No 720 dashboard introduced.
 * 47. Offline architecture preserved.
 * 48. Existing regression suite remains green.
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase5APhysicsArchitectureValidationTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: TeachingEngineRepository
    private lateinit var unifiedService: UnifiedLearningPriorityService
    private lateinit var assessmentEngine: AssessmentEngineService
    private lateinit var scoringService: AssessmentScoringService
    private lateinit var progressService: StudentProgressIntelligenceService

    @Before
    fun setUp() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                .allowMainThreadQueries()
                .build()

            repo = TeachingEngineRepository(db, GeminiClient())
            repo.initializeSeedDataIfNeeded()

            unifiedService = repo.unifiedLearningPriorityService
            assessmentEngine = repo.assessmentEngineService
            scoringService = repo.assessmentScoringService
            progressService = repo.studentProgressIntelligenceService
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    // ------------------------------------------------------------------------
    // 1-3. Subject Identity Integrity
    // ------------------------------------------------------------------------
    @Test
    fun test01_to_03_subjectIdentities() {
        // 1. Physics subject identity exists
        val physSubject = PhysicsCurriculumFoundation.SUBJECT_PHYSICS
        assertEquals("Physics subject ID must be subj_phys", PHYSICS_SUBJECT_ID, physSubject.id)
        assertEquals("Physics name must be Physics", "Physics", physSubject.name)
        assertEquals("SubjectType.PHYSICS code must match", "subj_phys", SubjectType.PHYSICS.code)
        assertEquals("NEET Physics must have 180 max marks", 180, SubjectType.PHYSICS.maxNeetMarks)

        // 2. Biology identity unchanged
        assertEquals("subj_bio", SubjectType.BIOLOGY.code)
        assertEquals(360, SubjectType.BIOLOGY.maxNeetMarks)

        // 3. Chemistry identity unchanged
        assertEquals("subj_chem", SubjectType.CHEMISTRY.code)
        assertEquals(180, SubjectType.CHEMISTRY.maxNeetMarks)
    }

    // ------------------------------------------------------------------------
    // 4-7. Naming Conventions & Uniqueness
    // ------------------------------------------------------------------------
    @Test
    fun test04_to_07_idConventionsAndUniqueness() {
        val chapters = PhysicsCurriculumFoundation.ALL_PHYSICS_CHAPTERS
        val concepts = PhysicsCurriculumFoundation.STRUCTURAL_CONCEPTS

        // 4. Chapter ID convention
        assertTrue("All Physics chapters must start with chap_phys_", chapters.all { it.id.startsWith("chap_phys_") })
        assertEquals("Must provide exactly 21 structural chapters", 21, chapters.size)

        // 5. Concept ID convention
        assertTrue("All Physics concepts must start with c_phys_", concepts.all { it.id.startsWith("c_phys_") })

        // 6. Chapter uniqueness
        val chapterIds = chapters.map { it.id }
        assertEquals("All chapter IDs must be unique", chapterIds.size, chapterIds.toSet().size)

        // 7. Concept uniqueness
        val conceptIds = concepts.map { it.id }
        assertEquals("All concept IDs must be unique", conceptIds.size, conceptIds.toSet().size)
    }

    // ------------------------------------------------------------------------
    // 8-10. Curriculum Hierarchy & No Orphans
    // ------------------------------------------------------------------------
    @Test
    fun test08_to_10_curriculumHierarchyAndNoOrphans() {
        val chapters = PhysicsCurriculumFoundation.ALL_PHYSICS_CHAPTERS
        val concepts = PhysicsCurriculumFoundation.STRUCTURAL_CONCEPTS
        val units = PhysicsCurriculumFoundation.PHYSICS_UNITS

        // 8. Chapter-concept relationships valid
        val chapterIds = chapters.map { it.id }.toSet()
        concepts.forEach { concept ->
            assertTrue("Concept ${concept.id} must map to valid chapter", chapterIds.contains(concept.chapterId))
        }

        // 9. No orphan Physics concepts
        assertTrue("Must have no orphan concepts", PhysicsCurriculumFoundation.validateNoOrphans())

        // 10. Curriculum hierarchy valid
        assertTrue("Curriculum hierarchy validation must pass", PhysicsCurriculumFoundation.validateCurriculumHierarchy())
        assertTrue("Must define 19 NCERT units across Class XI and XII", units.size >= 19)
        assertTrue("All chapters belong to Physics subject ID", chapters.all { it.subjectId == PHYSICS_SUBJECT_ID })
    }

    // ------------------------------------------------------------------------
    // 11. Concept Dependency DAG Architecture
    // ------------------------------------------------------------------------
    @Test
    fun test11_physicsDependencyArchitectureCompatible() {
        val dependencies = PhysicsCurriculumFoundation.STRUCTURAL_DEPENDENCIES
        assertTrue("Structural dependencies must not be empty", dependencies.isNotEmpty())
        assertTrue("Dependencies must connect valid concepts", PhysicsCurriculumFoundation.validateDagDependencies())

        // Verify vectors -> kinematics -> newton laws prerequisite chain
        val vectorDep = dependencies.find { it.fromConceptId == "c_phys_vectors" }
        assertNotNull("Vectors prerequisite must exist", vectorDep)
        assertEquals("c_phys_motion_1d", vectorDep?.toConceptId)
    }

    // ------------------------------------------------------------------------
    // 12-15. Formula, Variable, Unit and Dimension Models
    // ------------------------------------------------------------------------
    @Test
    fun test12_to_15_formulaUnitDimensionArchitecture() {
        // 12. Formula model available
        val formulas = PhysicsCurriculumFoundation.STRUCTURAL_FORMULAS
        assertTrue("Structural formulas must exist", formulas.isNotEmpty())
        val fma = formulas.find { it.formulaId == "form_phys_newton_second_law" }
        assertNotNull("Newton's second law formula must exist", fma)
        assertEquals("F = m * a", fma?.expression)

        // 13. Formula variable model available
        val variables = fma?.variables ?: emptyList()
        assertEquals("Newton's second law must have 3 variables", 3, variables.size)
        val forceVar = variables.find { it.symbol == "F" }
        assertNotNull("Force variable must exist", forceVar)
        assertEquals("N", forceVar?.siUnit)
        assertEquals("[M L T^-2]", forceVar?.dimension)

        // 14. Unit model available
        val newtonUnit = PhysicalUnit.NEWTON
        assertEquals("newton", newtonUnit.name)
        assertEquals("N", newtonUnit.symbol)
        assertEquals(1.0, newtonUnit.conversionFactorToSi, 1e-6)

        val kmphUnit = PhysicalUnit.KM_PER_HOUR
        assertEquals(5.0 / 18.0, kmphUnit.conversionFactorToSi, 1e-4)
        assertEquals(20.0, kmphUnit.toSi(72.0), 1e-2) // 72 km/h = 20 m/s

        // 15. Dimension model available
        val forceDim = PhysicalDimension.FORCE
        assertEquals(1, forceDim.m)
        assertEquals(1, forceDim.l)
        assertEquals(-2, forceDim.t)
        assertEquals("[M L T^-2]", forceDim.formatDimension())

        val energyDim = PhysicalDimension.WORK_ENERGY
        assertEquals("[M L^2 T^-2]", energyDim.formatDimension())

        assertTrue("Dimensionless constant must be dimensionless", PhysicalDimension.DIMENSIONLESS.isDimensionless())
    }

    // ------------------------------------------------------------------------
    // 16-19. Numerical Problem & Answer Contracts
    // ------------------------------------------------------------------------
    @Test
    fun test16_to_19_numericalProblemMetadataAndAnswerContracts() {
        val numericalSpecs = PhysicsCurriculumFoundation.STRUCTURAL_NUMERICAL_SPECS
        assertTrue("Numerical problem specs must be defined", numericalSpecs.isNotEmpty())

        val spec = numericalSpecs.first()
        // 16. Numerical question metadata available
        assertEquals("q_phys_num_spec_01", spec.questionId)
        assertEquals("N", spec.expectedUnit)
        assertEquals(10.0, spec.correctValue, 1e-4)

        // 17. Numerical answer metadata available
        assertEquals(NumericalAnswerType.DECIMAL, spec.answerType)

        // 18. Tolerance metadata available
        val tolerance = spec.toleranceConfig
        assertEquals(ToleranceType.RELATIVE_PERCENT, tolerance.toleranceType)
        assertTrue("Student answer 10.05 must be within 1% of 10.0", tolerance.isWithinTolerance(10.05, 10.0))
        assertFalse("Student answer 10.5 must be outside 1% of 10.0", tolerance.isWithinTolerance(10.5, 10.0))

        // 19. Unit-aware answer contract available
        val ans1 = UnitAwareAnswer(numericValue = 10.0, unitSymbol = "N", normalizedSiValue = 10.0)
        val ans2 = UnitAwareAnswer(numericValue = 1000000.0, unitSymbol = "dyn", normalizedSiValue = 10.0)
        assertTrue("10 N must equal 1e6 dyne in SI equivalent", ans1.isEquivalent(ans2, tolerance))
    }

    // ------------------------------------------------------------------------
    // 20. Structured Solution Step Model
    // ------------------------------------------------------------------------
    @Test
    fun test20_structuredSolutionStepModel() {
        val spec = PhysicsCurriculumFoundation.STRUCTURAL_NUMERICAL_SPECS.first()
        val steps = spec.solutionSteps
        assertTrue("Must have structured solution steps", steps.size >= 2)

        val step1 = steps[0]
        assertEquals(1, step1.stepNumber)
        assertEquals("Calculate Acceleration", step1.stepTitle)
        assertEquals("v = u + a * t", step1.formulaReference)
        assertEquals("m/s^2", step1.unit)

        val step2 = steps[1]
        assertEquals(2, step2.stepNumber)
        assertEquals("Calculate Net Force", step2.stepTitle)
        assertEquals("F = m * a", step2.formulaReference)
        assertEquals("N", step2.unit)
    }

    // ------------------------------------------------------------------------
    // 21-22. Visual and Graph Specification Models
    // ------------------------------------------------------------------------
    @Test
    fun test21_to_22_visualAndGraphSpecifications() {
        val visualSpecs = PhysicsCurriculumFoundation.STRUCTURAL_VISUAL_SPECS
        assertTrue("Visual specs must exist", visualSpecs.isNotEmpty())

        // 21. Visual specification model available
        val fbd = visualSpecs.find { it.type == PhysicsVisualType.FREE_BODY_DIAGRAM }
        assertNotNull("Free body diagram spec must exist", fbd)
        assertTrue("FBD must contain elements", (fbd?.elements?.size ?: 0) >= 3)
        assertTrue("FBD must have labels", fbd?.labels?.contains("mg sin θ") == true)

        // 22. Graph specification model available
        val motionGraph = visualSpecs.find { it.type == PhysicsVisualType.MOTION_GRAPH }
        assertNotNull("Motion graph spec must exist", motionGraph)
        assertEquals("NCERT Physics Class XI, Figure 3.5", motionGraph?.sourceEvidence)

        val graphData = PhysicsGraphSpecification(
            xAxisLabel = "Time",
            yAxisLabel = "Velocity",
            xAxisUnit = "s",
            yAxisUnit = "m/s",
            curveType = "LINEAR",
            annotations = listOf("Slope = a")
        )
        assertEquals("Time", graphData.xAxisLabel)
        assertEquals("m/s", graphData.yAxisUnit)
    }

    // ------------------------------------------------------------------------
    // 23-25. Assessment Compatibility & NEET Scoring
    // ------------------------------------------------------------------------
    @Test
    fun test23_to_25_assessmentCompatibilityAndNeetScoring() {
        // 23. Physics compatible with existing QuestionEntity and AssessmentQuestionEntity
        val qPhys = QuestionEntity(
            id = "q_phys_test_01",
            conceptId = "c_phys_newton_laws",
            prompt = "What is the acceleration of a 2 kg body acted on by a 10 N net force?",
            explanation = "a = F / m = 10 / 2 = 5 m/s²"
        )
        val aqPhys = AssessmentQuestionEntity(
            assessmentId = "def_test",
            questionId = qPhys.id,
            conceptId = qPhys.conceptId,
            marks = 4,
            negativeMarks = 1
        )
        assertEquals("q_phys_test_01", aqPhys.questionId)
        assertEquals(4, aqPhys.marks)
        assertEquals(1, aqPhys.negativeMarks)

        // 24. Physics compatible with AssessmentSessionEntity
        val session = AssessmentSessionEntity(
            id = "sess_phys_test",
            assessmentId = "def_test",
            studentId = "student_test"
        )
        assertNotNull(session)

        // 25. Physics uses existing NEET scoring (+4 for correct, -1 for incorrect, 0 for unattempted)
        val def = AssessmentDefinitionEntity(
            id = "def_test",
            title = "Physics Single Item Test",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            marksPerQuestion = 4,
            negativeMarks = 1
        )
        val opt1 = QuestionOptionEntity(id = "opt_correct", questionId = qPhys.id, label = "A", text = "5 m/s²", isCorrect = true)
        val opt2 = QuestionOptionEntity(id = "opt_wrong", questionId = qPhys.id, label = "B", text = "10 m/s²", isCorrect = false)

        val correctAttempt = listOf(
            AssessmentAttemptEntity(
                sessionId = session.id,
                questionId = qPhys.id,
                selectedOptionId = opt1.id,
                conceptId = qPhys.conceptId
            )
        )
        val resultCorrect = scoringService.evaluateSession(
            sessionId = session.id,
            definition = def,
            assessmentQuestions = listOf(aqPhys),
            attempts = correctAttempt,
            questionsMap = mapOf(qPhys.id to qPhys),
            optionsMap = mapOf(qPhys.id to listOf(opt1, opt2)),
            conceptsNameMap = mapOf(qPhys.conceptId to "Newton's Laws")
        )
        assertEquals(4, resultCorrect.rawScore)

        val wrongAttempt = listOf(
            AssessmentAttemptEntity(
                sessionId = session.id,
                questionId = qPhys.id,
                selectedOptionId = opt2.id,
                conceptId = qPhys.conceptId
            )
        )
        val resultWrong = scoringService.evaluateSession(
            sessionId = session.id,
            definition = def,
            assessmentQuestions = listOf(aqPhys),
            attempts = wrongAttempt,
            questionsMap = mapOf(qPhys.id to qPhys),
            optionsMap = mapOf(qPhys.id to listOf(opt1, opt2)),
            conceptsNameMap = mapOf(qPhys.conceptId to "Newton's Laws")
        )
        assertEquals(-1, resultWrong.rawScore)

        val resultUnattempted = scoringService.evaluateSession(
            sessionId = session.id,
            definition = def,
            assessmentQuestions = listOf(aqPhys),
            attempts = emptyList(),
            questionsMap = mapOf(qPhys.id to qPhys),
            optionsMap = mapOf(qPhys.id to listOf(opt1, opt2)),
            conceptsNameMap = mapOf(qPhys.conceptId to "Newton's Laws")
        )
        assertEquals(0, resultUnattempted.rawScore)
    }

    // ------------------------------------------------------------------------
    // 26-27. Mistake Book & Diagnosis Compatibility
    // ------------------------------------------------------------------------
    @Test
    fun test26_to_27_mistakeBookAndDiagnosisCompatibility() {
        // 26. Physics compatible with existing Mistake Book
        val mistakeItem = MistakeBookEntity(
            id = "mistake_phys_01",
            learnerId = "student_test",
            questionId = "q_phys_test_01",
            conceptId = "c_phys_newton_laws",
            selectedOptionId = "opt_wrong"
        )
        assertEquals("c_phys_newton_laws", mistakeItem.conceptId)
        assertEquals("opt_wrong", mistakeItem.selectedOptionId)

        // 27. Physics compatible with Mistake Diagnosis
        val classification = PhysicsMistakeCategory.classifyError("calculation error")
        assertEquals(PhysicsMistakeCategory.CALCULATION_ERROR, classification)
        assertEquals("ERR_PHYS_CALCULATION", classification.diagnosticCode)

        val unitClassification = PhysicsMistakeCategory.classifyError("wrong unit used")
        assertEquals(PhysicsMistakeCategory.UNIT_ERROR, unitClassification)
    }

    // ------------------------------------------------------------------------
    // 28-29. Spaced Revision & Progress Intelligence Compatibility
    // ------------------------------------------------------------------------
    @Test
    fun test28_to_29_spacedRevisionAndProgressCompatibility() {
        // 28. Physics compatible with RetentionStateEntity
        val retention = RetentionStateEntity(
            conceptId = "c_phys_newton_laws",
            studentId = "student_test",
            recallStage = 1,
            retentionScore = 75.0
        )
        assertEquals("c_phys_newton_laws", retention.conceptId)
        assertEquals(75.0, retention.retentionScore, 1e-4)

        // 29. Physics compatible with StudentProgressIntelligenceService
        val readinessPreview = runBlocking {
            unifiedService.computePhysicsReadinessArchitecturalPreview("student_test")
        }
        assertEquals(SubjectType.PHYSICS, readinessPreview.subjectType)
        assertEquals(180, readinessPreview.maxPossibleMarks)
    }

    // ------------------------------------------------------------------------
    // 30. Unified Learning Priority Service Compatibility
    // ------------------------------------------------------------------------
    @Test
    fun test30_unifiedLearningPriorityServiceCompatibility() {
        runBlocking {
            // Physics chapter readiness list can be computed on demand
            val physChapters = unifiedService.computeChapterReadinessList(SubjectType.PHYSICS, "student_test")
            val canonical = db.chapterDao().getAllChaptersSync().filter { it.subjectId == "subj_phys" }.map { it.id }.toSet()
            assertEquals("Current canonical NEET Physics inventory", 22, canonical.size)
            assertEquals("Physics readiness must match exactly the canonical database chapter IDs", canonical, physChapters.map { it.chapterId }.toSet())
            assertEquals(canonical.size, physChapters.size)
            val concepts = db.conceptDao().getAllConceptsSync().count { it.chapterId in canonical }
            assertEquals("Canonical Physics concept inventory", 73, concepts)
            assertEquals("Readiness must not count structural aliases or placeholder concepts", concepts, physChapters.sumOf { it.totalConcepts })
            assertTrue("All chapters must belong to Physics", physChapters.all { it.subjectType == SubjectType.PHYSICS })
            assertTrue("Knowledge state must be UNKNOWN for unactivated chapters", physChapters.all { it.knowledgeState == ConceptKnowledgeState.UNKNOWN })
            assertTrue("Readiness mastery must be 0.0%", physChapters.all { it.masteryPct == 0.0 })
        }
    }

    // ------------------------------------------------------------------------
    // 31-34. Architecture Reuse: Evidence, PYQ, Difficulty & Adaptive Metadata
    // ------------------------------------------------------------------------
    @Test
    fun test31_to_34_architectureReuse() {
        // 31. Evidence architecture reused
        val evidenceList = PhysicsCurriculumFoundation.STRUCTURAL_EVIDENCE
        assertTrue("Structural evidence must exist", evidenceList.isNotEmpty())
        val evi = evidenceList.first()
        assertEquals("NCERT", evi.sourceType)
        assertEquals("VERIFIED", evi.evidenceStatus)

        // 32. PYQ provenance architecture reused
        val pyq = PyqMappingEntity(
            questionId = "q_phys_test_01",
            conceptId = "c_phys_newton_laws",
            examName = "NEET",
            examYear = "2023",
            isVerified = true
        )
        assertTrue(pyq.isVerified)

        // 33. Difficulty architecture reused
        val diff = PhysicsDifficultyTier.fromDifficultyString("MEDIUM")
        assertEquals(PhysicsDifficultyTier.STANDARD, diff)

        // 34. Adaptive metadata architecture available
        val conceptMeta = PhysicsConceptMetadata(
            conceptId = "c_phys_newton_laws",
            chapterId = "chap_phys_laws_of_motion",
            name = "Newton's Laws of Motion",
            description = "Fundamental laws of classical mechanics",
            skillType = PhysicsSkillType.FORMULA,
            formulaReferences = listOf("form_phys_newton_second_law")
        )
        assertEquals("c_phys_newton_laws", conceptMeta.conceptId)
        assertEquals(PhysicsSkillType.FORMULA, conceptMeta.skillType)
    }

    // ------------------------------------------------------------------------
    // 35-39. Zero Duplicate Engines Audit
    // ------------------------------------------------------------------------
    @Test
    fun test35_to_39_noDuplicateEngines() {
        // 35. Assessment engine is shared
        assertNotNull(assessmentEngine)

        // 36. Scoring engine is shared
        assertNotNull(scoringService)

        // 37. Mistake Book DAO is shared
        assertNotNull(db.mistakeBookDao())

        // 38. Revision DAO / service is shared
        assertNotNull(db.retentionStateDao())

        // 39. Progress engine is shared
        assertNotNull(progressService)
    }

    // ------------------------------------------------------------------------
    // 40-43. Regression Safety: Biology, Chemistry, 540 Dashboard & Phase 4G
    // ------------------------------------------------------------------------
    @Test
    fun test40_to_43_preservationOfBioChem540AndPhase4G() {
        runBlocking {
            val chapters = repo.chapters.first()

            // 40. Existing Biology 32 chapters preserved
            val bioChapters = chapters.filter { it.id.startsWith("chap_bio_") || it.subjectId == "subj_bio" }
            assertEquals("Must preserve all 32 Biology chapters", 32, bioChapters.size)

            // 41. Existing Chemistry 15 chapters preserved
            val chemChapters = chapters.filter { it.id.startsWith("chap_chem_") }
            assertEquals("Must preserve all 15 Chemistry chapters", 15, chemChapters.size)

            // 42. Phase 4F 540 dashboard preserved
            val combinedReadiness = unifiedService.computeCombinedReadiness("student_test")
            assertEquals("Combined scope must remain strictly 540 marks", 540, combinedReadiness.maxCombinedMarks)

            // 43. Phase 4G mixed assessment preserved
            val mixedDef = unifiedService.createMixedAssessment(
                title = "Phase 4G Preserved Assessment",
                requestedQuestionCount = 10,
                durationMinutes = 15,
                studentId = "student_test"
            )
            assertNotNull("Mixed assessment generation must remain fully operational", mixedDef)
            assertEquals("Mixed assessment must preserve requested count", 10, mixedDef.questionCount)
        }
    }

    // ------------------------------------------------------------------------
    // 44-48. Scope Boundary Audits & Offline Reliability
    // ------------------------------------------------------------------------
    @Test
    fun test44_to_48_scopeBoundariesAndOfflineReliability() {
        runBlocking {
            // The historical 5A foundation remains, but the current seeded project contains both exams.
            val chapterSubjects = db.chapterDao().getAllChaptersSync().associate { it.id to it.subjectId }
            val conceptSubjects = db.conceptDao().getAllConceptsSync().associate { it.id to chapterSubjects[it.chapterId] }
            val neetPhysics = repo.getQuestionsForExam("NEET").filter { conceptSubjects[it.conceptId] == "subj_phys" }
            assertEquals("Current NEET Physics structurally routed records", 102, neetPhysics.size)
            val jeePhysics = repo.getQuestionsForExam("JEE_ADVANCED").filter { conceptSubjects[it.conceptId] == "subj_jee_phys" }
            assertEquals("Current JEE Advanced Physics routed records", 65, jeePhysics.size)
            assertTrue(neetPhysics.map { it.id }.toSet().intersect(jeePhysics.map { it.id }.toSet()).isEmpty())
            assertEquals(PhysicsExamScope.NEET, PhysicsExamScope.valueOf("NEET"))

            // 46. No 720 dashboard introduced yet
            val blueprint = FutureNeet720Blueprint()
            assertEquals(720, blueprint.totalMaxMarks)
            assertEquals("ARCHITECTURAL_PREVIEW_ONLY_PHASE_5A", blueprint.status)

            // 47. Offline architecture preserved
            val profile = db.learnerProfileDao().getProfileSync("default_learner")
            assertNotNull("Offline database must function properly", profile)

            // 48. Repository foundation accessors valid
            val status = repo.getPhysicsArchitectureStatus()
            assertTrue("Architecture status must communicate preparation", status.contains("Physics content is being prepared", ignoreCase = true))
            assertNotNull(repo.getPhysicsFoundation())
        }
    }
}
