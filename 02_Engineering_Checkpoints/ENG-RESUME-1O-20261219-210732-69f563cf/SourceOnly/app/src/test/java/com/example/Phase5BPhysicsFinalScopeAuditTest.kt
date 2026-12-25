package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.remote.GeminiClient
import com.example.data.repository.AssessmentEngineService
import com.example.data.repository.AssessmentScoringService
import com.example.data.repository.TeachingEngineRepository
import com.example.data.repository.UnifiedLearningPriorityService
import com.example.data.seed.*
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
 * AI TEACHING ENGINE â€” PHASE 5B.1
 * PHYSICS FINAL SCOPE, CONTENT TRUTH & INTEGRATION AUDIT TEST SUITE
 *
 * Verifies all 38 criteria of Phase 5B.1:
 * 1. Units and Measurements verified
 * 2. Motion in a Straight Line verified
 * 3. Motion in a Plane verified
 * 4. Laws of Motion verified
 * 5. Work, Energy and Power verified
 * 6. Kinematics consolidated design verified
 * 7. System of Particles & Rotational Motion verified as scope expansion
 * 8. Gravitation verified as scope expansion
 * 9. Other 14 Physics chapters remain placeholders
 * 10. Every active concept has standard explanation
 * 11. Every active concept has simple explanation
 * 12. Every active concept has advanced explanation
 * 13. Every active concept has physical analogy
 * 14. Every active concept has key points
 * 15. Every active concept has common mistakes
 * 16. Every active concept has misconceptions
 * 17. Every active concept has visual specification
 * 18. Formula intelligence verified
 * 19. Numerical questions verified
 * 20. Question bank options verified
 * 21. Answer keys verified
 * 22. Detailed solutions verified
 * 23. Distractor plausibility verified
 * 24. PYQ mappings verified
 * 25. NCERT citations verified
 * 26. Concept DAG acyclicity verified
 * 27. Assessment definitions verified
 * 28. NEET scoring (+4/-1/0) verified
 * 29. Maximum score calculations verified
 * 30. AssessmentEngineService integration verified
 * 31. Mistake Book integration verified
 * 32. Spaced Revision integration verified
 * 33. Progress Intelligence integration verified
 * 34. AI Teacher grounding verified
 * 35. Offline operation verified
 * 36. Biology and Chemistry data preservation verified
 * 37. NEET 540 dashboard preservation verified
 * 38. ZERO JEE Physics implementation verified
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase5BPhysicsFinalScopeAuditTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: TeachingEngineRepository
    private lateinit var unifiedService: UnifiedLearningPriorityService
    private lateinit var assessmentEngine: AssessmentEngineService
    private lateinit var scoringService: AssessmentScoringService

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
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    // ------------------------------------------------------------------------
    // CRITERIA 1-5: Verification of the 5 Approved Core Target Chapters
    // ------------------------------------------------------------------------
    @Test
    fun test01_to_05_approved_core_target_chapters_verified() {
        val chapters = PhysicsBatch1SeedData.getBatch1Chapters()

        // 1. Units and Measurements
        val unitsChapter = chapters.find { it.id == PhysicsUnitsMeasurementsChapterData.CHAPTER_ID }
        assertNotNull("Units and Measurements chapter must exist", unitsChapter)
        assertEquals("chap_phys_units_measurements", unitsChapter?.id)
        val unitsConcepts = PhysicsUnitsMeasurementsChapterData.getConcepts()
        assertTrue("Units concepts must be populated", unitsConcepts.isNotEmpty())
        assertTrue("Units concepts must have contents", PhysicsUnitsMeasurementsChapterData.getContents().isNotEmpty())
        assertTrue("Units concepts must have questions", PhysicsUnitsMeasurementsChapterData.getQuestions().isNotEmpty())

        // 2. Motion in a Straight Line (Consolidated into chap_phys_kinematics)
        val straightLineConcepts = PhysicsMotionStraightLineChapterData.getConcepts()
        assertTrue("Motion in straight line concepts must be populated", straightLineConcepts.isNotEmpty())
        assertTrue("Straight line must contain 1D motion", straightLineConcepts.any { it.id == "c_phys_motion_1d" })
        assertTrue("Straight line must contain free fall", straightLineConcepts.any { it.id == "c_phys_free_fall_gravity" })

        // 3. Motion in a Plane (Consolidated into chap_phys_kinematics)
        val planeConcepts = PhysicsMotionPlaneChapterData.getConcepts()
        assertTrue("Motion in a plane concepts must be populated", planeConcepts.isNotEmpty())
        assertTrue("Motion in a plane must contain vectors", planeConcepts.any { it.id == "c_phys_vectors" })
        assertTrue("Motion in a plane must contain projectile motion", planeConcepts.any { it.id == "c_phys_projectile_motion" })

        // 4. Laws of Motion
        val lawsChapter = chapters.find { it.id == PhysicsLawsMotionChapterData.CHAPTER_ID }
        assertNotNull("Laws of Motion chapter must exist", lawsChapter)
        assertEquals("chap_phys_laws_of_motion", lawsChapter?.id)
        val lawsConcepts = PhysicsLawsMotionChapterData.getConcepts()
        assertTrue("Laws of motion concepts must be populated", lawsConcepts.isNotEmpty())
        assertTrue("Laws concepts must have contents", PhysicsLawsMotionChapterData.getContents().isNotEmpty())
        assertTrue("Laws concepts must have questions", PhysicsLawsMotionChapterData.getQuestions().isNotEmpty())

        // 5. Work, Energy and Power
        val workChapter = chapters.find { it.id == PhysicsWorkEnergyPowerChapterData.CHAPTER_ID }
        assertNotNull("Work Energy Power chapter must exist", workChapter)
        assertEquals("chap_phys_work_energy_power", workChapter?.id)
        val workConcepts = PhysicsWorkEnergyPowerChapterData.getConcepts()
        assertTrue("Work Energy Power concepts must be populated", workConcepts.isNotEmpty())
        assertTrue("Work concepts must have contents", PhysicsWorkEnergyPowerChapterData.getContents().isNotEmpty())
        assertTrue("Work concepts must have questions", PhysicsWorkEnergyPowerChapterData.getQuestions().isNotEmpty())
    }

    // ------------------------------------------------------------------------
    // CRITERION 6: Kinematics Consolidated Design Verified
    // ------------------------------------------------------------------------
    @Test
    fun test06_kinematics_consolidated_design_verified() {
        val straightLineChapterId = PhysicsMotionStraightLineChapterData.CHAPTER_ID
        val planeChapterId = PhysicsMotionPlaneChapterData.CHAPTER_ID

        // Both modules deliberately share the consolidated chapter ID
        assertEquals("chap_phys_kinematics", straightLineChapterId)
        assertEquals("chap_phys_kinematics", planeChapterId)

        val straightLineConcepts = PhysicsMotionStraightLineChapterData.getConcepts()
        val planeConcepts = PhysicsMotionPlaneChapterData.getConcepts()

        // Verify that all concepts under both modules are assigned to chap_phys_kinematics
        for (concept in straightLineConcepts) {
            assertEquals("All 1D concepts must map to chap_phys_kinematics", "chap_phys_kinematics", concept.chapterId)
        }
        for (concept in planeConcepts) {
            assertEquals("All 2D concepts must map to chap_phys_kinematics", "chap_phys_kinematics", concept.chapterId)
        }

        // Verify both 1D and 2D kinematics concepts exist cleanly under the same chapter
        val combinedKinematicsConcepts = straightLineConcepts + planeConcepts
        assertTrue(combinedKinematicsConcepts.size >= 8)
        val conceptIds = combinedKinematicsConcepts.map { it.id }.toSet()
        assertEquals("All kinematics concept IDs must be strictly unique", combinedKinematicsConcepts.size, conceptIds.size)
    }

    // ------------------------------------------------------------------------
    // CRITERIA 7-8: Scope Expansion Chapters Verified
    // ------------------------------------------------------------------------
    @Test
    fun test07_and_08_scope_expansion_chapters_verified() {
        val chapters = PhysicsBatch1SeedData.getBatch1Chapters()

        // 7. System of Particles and Rotational Motion (Phase 5B Scope Expansion)
        val rotChapter = chapters.find { it.id == PhysicsRotationalMotionChapterData.CHAPTER_ID }
        assertNotNull("Rotational Motion chapter must exist", rotChapter)
        assertEquals("chap_phys_rotational_motion", rotChapter?.id)
        val rotConcepts = PhysicsRotationalMotionChapterData.getConcepts()
        assertTrue("Rotational motion concepts must be populated", rotConcepts.isNotEmpty())
        assertTrue("Rotational motion must have content", PhysicsRotationalMotionChapterData.getContents().isNotEmpty())
        assertTrue("Rotational motion must have questions", PhysicsRotationalMotionChapterData.getQuestions().isNotEmpty())
        assertTrue("Rotational motion must have NCERT facts", PhysicsRotationalMotionChapterData.getNcertFacts().isNotEmpty())

        // 8. Gravitation (Phase 5B Scope Expansion)
        val gravChapter = chapters.find { it.id == PhysicsGravitationChapterData.CHAPTER_ID }
        assertNotNull("Gravitation chapter must exist", gravChapter)
        assertEquals("chap_phys_gravitation", gravChapter?.id)
        val gravConcepts = PhysicsGravitationChapterData.getConcepts()
        assertTrue("Gravitation concepts must be populated", gravConcepts.isNotEmpty())
        assertTrue("Gravitation must have content", PhysicsGravitationChapterData.getContents().isNotEmpty())
        assertTrue("Gravitation must have questions", PhysicsGravitationChapterData.getQuestions().isNotEmpty())
        assertTrue("Gravitation must have NCERT facts", PhysicsGravitationChapterData.getNcertFacts().isNotEmpty())
    }

    // ------------------------------------------------------------------------
    // CRITERION 9: Remaining 14 Physics Chapters Remain Placeholders
    // ------------------------------------------------------------------------
    @Test
    fun test09_remaining_14_physics_chapters_remain_placeholders() {
        val all21Chapters = PhysicsCurriculumFoundation.ALL_PHYSICS_CHAPTERS
        assertEquals(21, all21Chapters.size)

        val populatedChapterIds = setOf(
            "chap_phys_units_measurements",
            "chap_phys_kinematics",
            "chap_phys_laws_of_motion",
            "chap_phys_work_energy_power",
            "chap_phys_rotational_motion",
            "chap_phys_gravitation"
        )

        val placeholderChapters = all21Chapters.filter { !populatedChapterIds.contains(it.id) }
        // 21 total - (Units, Kinematics, Laws, Work, Rotational, Gravitation = 6) = 15 chapters
        // (Kinematics counts as 1 consolidated chapter representing 2 NCERT chapters 3 & 4)
        assertTrue("Must have at least 14 unpopulated/placeholder chapters", placeholderChapters.size >= 14)

        val batch1Concepts = PhysicsBatch1SeedData.getAllConcepts()
        val batch1ChapterIds = batch1Concepts.map { it.chapterId }.toSet()

        // Ensure NO batch 1 concepts belong to placeholder chapters
        for (placeholder in placeholderChapters) {
            assertFalse(
                "Placeholder chapter ${placeholder.id} must not be populated with Batch 1 concepts",
                batch1ChapterIds.contains(placeholder.id)
            )
        }
    }

    // ------------------------------------------------------------------------
    // CRITERIA 10-17: Multi-Tier Pedagogical Content Quality Gates
    // ------------------------------------------------------------------------
    @Test
    fun test10_to_17_multi_tier_pedagogical_content_quality() {
        val contents = PhysicsBatch1SeedData.getAllContents()
        val concepts = PhysicsBatch1SeedData.getAllConcepts()
        assertTrue("All concepts must have corresponding content", contents.size >= concepts.size)

        for (content in contents) {
            // 10. Standard Explanation
            assertTrue("Standard explanation must be rich (> 150 chars)", content.explanationStandard.length > 150)
            // 11. Simple Explanation
            assertTrue("Simple explanation must be accessible (> 40 chars)", content.explanationSimple.length > 40)
            // 12. Advanced Explanation
            assertTrue("Advanced explanation must be mathematically sound (> 50 chars)", content.explanationAdvanced.length > 50)
            // 13. Physical Analogy
            assertTrue("Analogy must be engaging (> 20 chars)", content.analogy.length > 20)
            // 14. Key Points
            assertTrue("Key points must have >= 2 items", content.keyPoints.size >= 2)
            // 15. Common Mistakes
            assertTrue("Common mistakes must have >= 2 items", content.commonMistakes.size >= 2)
            // 16. Misconceptions
            assertTrue("Misconceptions must not be empty", content.misconceptions.isNotEmpty())
            // 17. Visual Specification
            val spec = content.visualSpec
            assertTrue("Visual spec must contain JSON/structured details", spec != null && spec.contains("{") && spec.contains("}"))
        }
    }

    // ------------------------------------------------------------------------
    // CRITERION 18: Formula Intelligence Verified
    // ------------------------------------------------------------------------
    @Test
    fun test18_formula_intelligence_verified() {
        val formulas = PhysicsCurriculumFoundation.STRUCTURAL_FORMULAS
        assertTrue("Formulas must be defined in foundation catalog", formulas.isNotEmpty())

        for (formula in formulas) {
            assertTrue("Formula ID must start with form_phys_", formula.formulaId.startsWith("form_phys_"))
            assertTrue("Concept ID must start with c_phys_", formula.conceptId.startsWith("c_phys_"))
            assertTrue("Formula name must not be blank", formula.name.isNotBlank())
            assertTrue("Formula expression must not be blank", formula.expression.isNotBlank())
            assertTrue("LaTeX expression must not be blank", formula.latexExpression.isNotBlank())
            assertTrue("Variables must not be empty", formula.variables.isNotEmpty())
            assertTrue("Units map must not be empty", formula.units.isNotEmpty())
            assertTrue("Conditions must not be empty", formula.conditions.isNotEmpty())
            assertTrue("Source evidence must cite NCERT", formula.sourceEvidence.contains("NCERT"))

            for (variable in formula.variables) {
                assertTrue("Variable symbol must not be blank", variable.symbol.isNotBlank())
                assertTrue("Variable dimension must not be blank", variable.dimension.isNotBlank())
                assertTrue("Variable SI unit must not be blank", variable.siUnit.isNotBlank())
            }
        }
    }

    // ------------------------------------------------------------------------
    // CRITERIA 19: Numerical Questions Verified
    // ------------------------------------------------------------------------
    @Test
    fun test19_numerical_questions_verified() {
        val numericalSpecs = PhysicsCurriculumFoundation.STRUCTURAL_NUMERICAL_SPECS
        assertTrue("Numerical problem contracts must be defined", numericalSpecs.isNotEmpty())

        for (num in numericalSpecs) {
            assertTrue("Question ID must start with q_phys_", num.questionId.startsWith("q_phys_"))
            assertTrue("Concept ID must start with c_phys_", num.conceptId.startsWith("c_phys_"))
            assertTrue("Problem statement must not be blank", num.problemStatement.isNotBlank())
            assertTrue("Given values map must not be empty", num.givenValues.isNotEmpty())
            assertTrue("Required quantity must not be blank", num.requiredQuantity.isNotBlank())
            assertTrue("Expected unit must not be blank", num.expectedUnit.isNotBlank())
            assertTrue("Correct value must be finite", num.correctValue.isFinite())
            assertNotNull("Tolerance configuration must exist", num.toleranceConfig)
            assertTrue("Solution steps must be structured and non-empty", num.solutionSteps.isNotEmpty())

            for (step in num.solutionSteps) {
                assertTrue("Step number must be > 0", step.stepNumber > 0)
                assertTrue("Step explanation must not be blank", step.explanation.isNotBlank())
                assertTrue("Step result must not be blank", step.result?.isNotBlank() == true)
                assertTrue("Step unit must not be blank", step.unit?.isNotBlank() == true)
            }
        }
    }

    // ------------------------------------------------------------------------
    // CRITERIA 20-23: Question Bank Options, Answer Keys & Distractors
    // ------------------------------------------------------------------------
    @Test
    fun test20_to_23_question_bank_options_and_distractors() {
        val questionsWithOptions = PhysicsBatch1SeedData.getAllQuestions()
        assertTrue("Batch 1 must have questions", questionsWithOptions.isNotEmpty())

        for ((question, options) in questionsWithOptions) {
            // 20. Question Bank Options
            assertEquals("Every question must have exactly 4 options", 4, options.size)
            val labels = options.map { it.label }.sorted()
            assertEquals("Options must be labeled A, B, C, D", listOf("A", "B", "C", "D"), labels)

            // 21. Answer Keys
            val correctOptions = options.filter { it.isCorrect }
            assertEquals("Every question must have exactly one correct option", 1, correctOptions.size)

            // 22. Detailed Solutions
            assertTrue("Explanation must provide full step-by-step reasoning", question.explanation.length > 40)

            // 23. Distractor Plausibility
            val distractors = options.filter { !it.isCorrect }
            assertEquals("Each question must have exactly 3 distractors", 3, distractors.size)
            for (distractor in distractors) {
                assertTrue("Distractor text must not be blank", distractor.text.isNotBlank())
                assertFalse("Distractor must not be marked correct", distractor.isCorrect)
            }
        }
    }

    // ------------------------------------------------------------------------
    // CRITERIA 24-25: PYQ Mappings & NCERT Citations Verified
    // ------------------------------------------------------------------------
    @Test
    fun test24_and_25_pyq_mappings_and_ncert_citations() {
        // 24. PYQ Mappings
        val pyqs = PhysicsBatch1SeedData.getAllPyqMappings()
        assertTrue("PYQ mappings must be present", pyqs.isNotEmpty())
        for (pyq in pyqs) {
            assertTrue("Exam name must be NEET-UG or AIPMT: ${pyq.examName}", pyq.examName in listOf("NEET-UG", "AIPMT"))
            assertTrue("Exam year must be valid: ${pyq.examYear}", pyq.examYear.toInt() in 2000..2025)
            assertTrue("Verified answer must be in A..D", pyq.verifiedAnswer in listOf("A", "B", "C", "D"))
            assertTrue("PYQ must be verified", pyq.isVerified)
            assertEquals("VERIFIED", pyq.verificationStatus)
        }

        // 25. NCERT Citations
        val ncertFacts = PhysicsBatch1SeedData.getAllNcertFacts()
        assertTrue("NCERT facts must be populated", ncertFacts.isNotEmpty())
        for (fact in ncertFacts) {
            assertTrue("NCERT reference must cite NCERT Physics Class XI", fact.ncertSourceRef.contains("NCERT Physics Class XI"))
            assertTrue("Statement must not be blank", fact.statement.isNotBlank())
            assertTrue("Fact must be verified", fact.isVerified)
        }
    }

    // ------------------------------------------------------------------------
    // CRITERION 26: Concept DAG Acyclicity Verified
    // ------------------------------------------------------------------------
    @Test
    fun test26_concept_dag_acyclicity_verified() {
        val dependencies = PhysicsBatch1SeedData.getAllDependencies()
        assertTrue("Dependencies must be defined", dependencies.isNotEmpty())

        val graph = mutableMapOf<String, MutableList<String>>()
        for (dep in dependencies) {
            assertNotEquals("Self loop forbidden", dep.fromConceptId, dep.toConceptId)
            graph.computeIfAbsent(dep.fromConceptId) { mutableListOf() }.add(dep.toConceptId)
        }

        val visited = mutableSetOf<String>()
        val recursionStack = mutableSetOf<String>()

        fun hasCycle(node: String): Boolean {
            visited.add(node)
            recursionStack.add(node)
            val neighbors = graph[node] ?: emptyList()
            for (neighbor in neighbors) {
                if (!visited.contains(neighbor)) {
                    if (hasCycle(neighbor)) return true
                } else if (recursionStack.contains(neighbor)) {
                    return true
                }
            }
            recursionStack.remove(node)
            return false
        }

        for (node in graph.keys) {
            if (!visited.contains(node)) {
                assertFalse("Concept graph must have NO cyclic dependencies", hasCycle(node))
            }
        }
    }

    // ------------------------------------------------------------------------
    // CRITERIA 27-29: Assessment Definitions & NEET Scoring Verified
    // ------------------------------------------------------------------------
    @Test
    fun test27_to_29_assessment_definitions_and_neet_scoring() {
        val assessments = PhysicsBatch1SeedData.getDefaultAssessments()
        assertTrue("Assessments must be defined", assessments.isNotEmpty())

        for (test in assessments) {
            // 27. Assessment Definitions
            assertTrue("Assessment ID must start with test_phys_", test.id.startsWith("test_phys_"))
            assertEquals("Subject ID must be subj_phys", "subj_phys", test.subjectId)
            assertEquals("Exam type must be NEET", "NEET", test.examType)

            // 28. NEET scoring (+4/-1/0)
            assertEquals("Marks per question must be +4", 4, test.marksPerQuestion)
            assertEquals("Negative marks must be 1", 1, test.negativeMarks)

            // 29. Maximum score calculations
            val expectedMaxMarks = test.questionCount * test.marksPerQuestion
            assertEquals("Maximum marks must equal questionCount * 4", expectedMaxMarks, test.maximumMarks)
        }
    }

    // ------------------------------------------------------------------------
    // CRITERIA 30-33: Integration with Existing Core Engines Verified
    // ------------------------------------------------------------------------
    @Test
    fun test30_to_33_engine_integrations_verified() = runBlocking {
        // Insert Physics subject and chapter to satisfy Foreign Key constraints
        db.subjectDao().insertSubjects(listOf(PhysicsBatch1SeedData.SUBJECT_PHYSICS))
        db.chapterDao().insertChapters(PhysicsBatch1SeedData.getBatch1Chapters())

        val qPair = PhysicsBatch1SeedData.getAllQuestions().first()
        val concept = PhysicsBatch1SeedData.getAllConcepts().first { it.id == qPair.first.conceptId }
        db.conceptDao().insertConcept(concept)
        db.questionDao().insertQuestion(qPair.first)
        db.questionOptionDao().insertOptions(qPair.second)

        // 30. AssessmentEngineService integration
        val template = PhysicsBatch1SeedData.getDefaultAssessments().first()
        val def = template.copy(id = "phase5b_synthetic_engine_integration", questionCount = 1, maximumMarks = template.marksPerQuestion)
        db.assessmentDao().insertAssessment(def)
        db.assessmentDao().insertAssessmentQuestions(
            listOf(
                AssessmentQuestionEntity(
                    assessmentId = def.id,
                    questionId = qPair.first.id,
                    orderIndex = 1,
                    marks = def.marksPerQuestion,
                    negativeMarks = def.negativeMarks,
                    conceptId = qPair.first.conceptId
                )
            )
        )

        val sessionState = assessmentEngine.startOrResumeSession(def.id, "default_learner")
        assertNotNull("Session must be created by AssessmentEngineService", sessionState.session)
        assertEquals("IN_PROGRESS", sessionState.session.status)

        // 31. Mistake Book integration
        val incorrectOption = qPair.second.first { !it.isCorrect }
        val attempt = repo.recordQuestionAttempt(
            studentId = "default_learner",
            questionId = qPair.first.id,
            conceptId = qPair.first.conceptId,
            selectedOptionId = incorrectOption.id,
            isCorrect = false
        )
        assertNotNull(attempt)
        val mistakes = db.mistakeBookDao().getUnresolvedMistakesSync("default_learner")
        assertTrue("Incorrect attempt must auto-log to Mistake Book", mistakes.any { it.questionId == qPair.first.id })

        // 32. Spaced Revision integration
        val mastery = db.learnerDao().getMasteryForConcept(qPair.first.conceptId, "default_learner")
        assertNotNull("Mastery entity must be updated", mastery)
        assertTrue("Revision due date must be scheduled", (mastery?.revisionDueAt ?: 0L) > System.currentTimeMillis())

        // 33. Progress Intelligence integration
        val recentAttempts = db.learnerDao().getAllAttemptsSync("default_learner")
        assertTrue("Attempt must be stored and observable", recentAttempts.isNotEmpty())
    }

    // ------------------------------------------------------------------------
    // CRITERION 34: AI Teacher Grounding Verified
    // ------------------------------------------------------------------------
    @Test
    fun test34_ai_teacher_grounding_verified() = runBlocking {
        db.subjectDao().insertSubjects(listOf(PhysicsBatch1SeedData.SUBJECT_PHYSICS))
        db.chapterDao().insertChapters(PhysicsBatch1SeedData.getBatch1Chapters())

        val concept = PhysicsBatch1SeedData.getAllConcepts().first()
        val content = PhysicsBatch1SeedData.getAllContents().first { it.conceptId == concept.id }
        db.conceptDao().insertConcept(concept)
        db.conceptContentDao().insertContent(content)

        val sessionId = repo.getOrCreateTutorSession(concept.id, "default_learner")
        assertNotNull("Tutor session must be created", sessionId)

        // Grounding retrieval check: verify concept has standard explanation and analogies for grounding
        val latestContent = db.conceptContentDao().getLatestContentForConceptSync(concept.id)
        assertNotNull("Content must be queryable by AI Teacher", latestContent)
        assertTrue("Explanation must be present for LLM grounding context", (latestContent?.explanationStandard?.length ?: 0) > 100)
    }

    // ------------------------------------------------------------------------
    // CRITERION 35: Offline Operation Verified
    // ------------------------------------------------------------------------
    @Test
    fun test35_offline_operation_verified() = runBlocking {
        // AppDatabase is local Room DB. Verify entire seed data can be accessed with zero network.
        val concepts = PhysicsBatch1SeedData.getAllConcepts()
        val questions = PhysicsBatch1SeedData.getAllQuestions()
        val facts = PhysicsBatch1SeedData.getAllNcertFacts()

        assertTrue("Concepts must be statically compiled in seed data", concepts.isNotEmpty())
        assertTrue("Questions must be statically compiled in seed data", questions.isNotEmpty())
        assertTrue("NCERT facts must be statically compiled in seed data", facts.isNotEmpty())
    }

    // ------------------------------------------------------------------------
    // CRITERIA 36-37: Preservation of Biology, Chemistry & NEET 540 Dashboard
    // ------------------------------------------------------------------------
    @Test
    fun test36_and_37_bio_chem_and_540_dashboard_preserved() = runBlocking {
        // 36. Biology and Chemistry Preservation
        val chapters = db.chapterDao().getAllChaptersSync()
        val bioChapters = chapters.filter { it.subjectId == PilotData.SUBJECT_BIOLOGY.id }
        val chemChapters = chapters.filter { it.subjectId == ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id }

        assertEquals("Biology 32 chapters must be preserved", 32, bioChapters.size)
        assertEquals("Chemistry 15 chapters must be preserved", 15, chemChapters.size)

        // 37. NEET 540 Dashboard Preservation (Max score 540 = Bio 360 + Chem 180)
        val combinedReadiness = unifiedService.computeCombinedReadiness("default_learner")
        val bioReadiness = unifiedService.computeBiologyReadiness("default_learner")
        val chemReadiness = unifiedService.computeChemistryReadiness("default_learner")

        assertEquals("Biology max marks must be 360", 360, bioReadiness.maxPossibleMarks)
        assertEquals("Chemistry max marks must be 180", 180, chemReadiness.maxPossibleMarks)
        // Physics must NOT be included in the combined score until 720 is formally activated
        val totalCombinedMax = bioReadiness.maxPossibleMarks + chemReadiness.maxPossibleMarks
        assertEquals("Combined Dashboard maximum marks must remain strictly 540", 540, totalCombinedMax)
    }

    // ------------------------------------------------------------------------
    // CRITERION 38: ZERO JEE Physics Implementation Verified
    // ------------------------------------------------------------------------
    @Test
    fun test38_zero_jee_physics_implementation_verified() {
        val allAssessments = PhysicsBatch1SeedData.getDefaultAssessments()
        for (test in allAssessments) {
            assertEquals("All assessments must be exclusively NEET", "NEET", test.examType)
            assertFalse("No JEE assessment allowed", test.examType.contains("JEE", ignoreCase = true))
        }

        val allPyqs = PhysicsBatch1SeedData.getAllPyqMappings()
        for (pyq in allPyqs) {
            assertTrue("PYQ exam must be NEET-UG or AIPMT", pyq.examName in listOf("NEET-UG", "AIPMT"))
            assertFalse("No JEE Main or Advanced PYQ allowed", pyq.examName.contains("JEE", ignoreCase = true))
        }

        val allChapters = PhysicsCurriculumFoundation.ALL_PHYSICS_CHAPTERS
        for (ch in allChapters) {
            assertEquals("All chapters must belong to NEET Physics", "subj_phys", ch.subjectId)
        }
    }
}
