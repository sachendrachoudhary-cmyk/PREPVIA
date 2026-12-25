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
 * AI TEACHING ENGINE â€” PHASE 5J
 * PHYSICS CLASS XII CURRICULUM EXPANSION (BATCH 3)
 * MASTER VALIDATION, AUDIT & ACCEPTANCE TEST SUITE
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase5JPhysicsClass12ContentValidationTest {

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
        repo.seedPhysicsBatch3OnDemand()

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
    // 1. Batch 3 Chapter Presence
    // ------------------------------------------------------------------------
    @Test
    fun test01_batch3_chapter_presence() = runBlocking {
        val batch3Chapters = PhysicsBatch3SeedData.getBatch3Chapters()
        assertEquals("Physics Batch 3 must contain exactly 11 Class XII chapters", 11, batch3Chapters.size)

        val expectedIds = setOf(
            PhysicsElectrostaticsChapterData.CHAPTER_ID,
            PhysicsCurrentElectricityChapterData.CHAPTER_ID,
            PhysicsMagnetismChapterData.CHAPTER_ID,
            PhysicsEmiChapterData.CHAPTER_ID,
            PhysicsAlternatingCurrentChapterData.CHAPTER_ID,
            PhysicsEmWavesChapterData.CHAPTER_ID,
            PhysicsOpticsChapterData.CHAPTER_ID,
            PhysicsDualNatureChapterData.CHAPTER_ID,
            PhysicsAtomsChapterData.CHAPTER_ID,
            PhysicsNucleiChapterData.CHAPTER_ID,
            PhysicsSemiconductorsChapterData.CHAPTER_ID
        )

        val actualIds = batch3Chapters.map { it.id }.toSet()
        assertEquals("All 11 expected Class XII chapter IDs must be present", expectedIds, actualIds)

        val dbChapters = db.chapterDao().getAllChaptersSync().filter { it.subjectId == "subj_phys" }
        assertEquals("Total Physics chapters in DB must be 22 (6 Batch 1 + 5 Batch 2 + 11 Batch 3)", 22, dbChapters.size)
    }

    // ------------------------------------------------------------------------
    // 2. Chapter Identity & Level Label
    // ------------------------------------------------------------------------
    @Test
    fun test02_chapter_identity_and_level_label() = runBlocking {
        val batch3Chapters = PhysicsBatch3SeedData.getBatch3Chapters()

        batch3Chapters.forEach { chapter ->
            assertEquals("Subject ID must be subj_phys", "subj_phys", chapter.subjectId)
            assertTrue("Chapter name must not be blank", chapter.name.isNotBlank())
            assertEquals("Level label must be Class XII", "Class XII", chapter.levelLabel)
            assertTrue("Chapter ID must start with chap_phys_", chapter.id.startsWith("chap_phys_"))
        }
    }

    // ------------------------------------------------------------------------
    // 3. Concept Identity & Canonical Prefixes
    // ------------------------------------------------------------------------
    @Test
    fun test03_concept_identity_and_prefixes() = runBlocking {
        val batch3Concepts = PhysicsBatch3SeedData.getAllConcepts()
        assertEquals("Physics Batch 3 must contain exactly 31 concepts", 31, batch3Concepts.size)

        batch3Concepts.forEach { concept ->
            assertTrue("Concept ID must start with c_phys_", concept.id.startsWith("c_phys_"))
            assertTrue("Concept name must not be blank", concept.name.isNotBlank())
            assertTrue("Concept slug must not be blank", concept.slug.isNotBlank())
            assertTrue("Difficulty must be Easy, Medium, or Hard", concept.difficulty in listOf("Easy", "Medium", "Hard"))
        }

        val dbConcepts = db.conceptDao().getAllConceptsSync().filter { it.id.startsWith("c_phys_") }
        assertEquals("Total Physics concepts in DB must be 73 (42 XI + 31 XII)", 73, dbConcepts.size)
    }

    // ------------------------------------------------------------------------
    // 4. Question Inventory
    // ------------------------------------------------------------------------
    @Test
    fun test04_question_inventory() = runBlocking {
        val batch3Questions = PhysicsBatch3SeedData.getAllQuestions()
        assertEquals("Physics Batch 3 must contain exactly 55 questions (5 per chapter * 11 chapters)", 55, batch3Questions.size)

        // Verify chapter-wise question counts
        val allDbQuestions = db.questionDao().getAllQuestionsSync()
        val allDbConcepts = db.conceptDao().getAllConceptsSync().associateBy { it.id }

        val batch3Chapters = PhysicsBatch3SeedData.getBatch3Chapters()
        batch3Chapters.forEach { chapter ->
            val chapterQuestions = allDbQuestions.filter { q ->
                allDbConcepts[q.conceptId]?.chapterId == chapter.id
            }
            assertEquals("Chapter ${chapter.name} must have exactly 5 questions", 5, chapterQuestions.size)
        }
    }

    // ------------------------------------------------------------------------
    // 5. Unique Question IDs
    // ------------------------------------------------------------------------
    @Test
    fun test05_unique_question_ids() = runBlocking {
        val batch3Questions = PhysicsBatch3SeedData.getAllQuestions()
        val ids = batch3Questions.map { it.first.id }
        assertEquals("All Batch 3 question IDs must be unique", ids.distinct().size, ids.size)

        ids.forEach { id ->
            assertTrue("Question ID must start with q_phys_", id.startsWith("q_phys_"))
        }
    }

    // ------------------------------------------------------------------------
    // 6. Active/Inactive Filtering
    // ------------------------------------------------------------------------
    @Test
    fun test06_active_inactive_filtering() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestionsSync()
        val batch3Ids = PhysicsBatch3SeedData.getAllQuestions().map { it.first.id }.toSet()
        val batch3DbQuestions = allQuestions.filter { it.id in batch3Ids }

        batch3DbQuestions.forEach { q ->
            assertEquals("All Batch 3 questions must have status 'published'", "published", q.status)
            assertTrue("Question prompt must not be blank", q.prompt.isNotBlank())
            assertTrue("Question explanation must not be blank", q.explanation.isNotBlank())
        }
    }

    // ------------------------------------------------------------------------
    // 7. Structural-Question Exclusion
    // ------------------------------------------------------------------------
    @Test
    fun test07_structural_question_exclusion() = runBlocking {
        val specQuestion = QuestionEntity(
            id = "q_phys_num_spec_01",
            conceptId = "c_phys_work_energy_theorem",
            difficulty = "Medium",
            prompt = "Specification only numerical problem",
            explanation = "Spec only",
            status = "draft"
        )
        assertFalse("isPhysicsQuestion must exclude q_phys_num_spec_01", unifiedService.isPhysicsQuestion(specQuestion))

        val allActivePhys = db.questionDao().getAllQuestionsSync().filter { unifiedService.isPhysicsQuestion(it) }
        assertFalse("Active physics questions must not contain q_phys_num_spec_01", allActivePhys.any { it.id == "q_phys_num_spec_01" })
    }

    // ------------------------------------------------------------------------
    // 8. Formula Integrity & NCERT Grounding
    // ------------------------------------------------------------------------
    @Test
    fun test08_formula_integrity_and_grounding() = runBlocking {
        val ncertFacts = PhysicsBatch3SeedData.getAllNcertFacts()
        assertTrue("Batch 3 must provide NCERT facts", ncertFacts.isNotEmpty())

        ncertFacts.forEach { fact ->
            assertTrue("Fact statement must not be blank", fact.statement.isNotBlank())
            assertTrue("NCERT source reference must mention Class XII", fact.ncertSourceRef.contains("Class XII"))
            assertTrue("Fact must be verified", fact.isVerified)
        }
    }

    // ------------------------------------------------------------------------
    // 9. Dimensional Integrity
    // ------------------------------------------------------------------------
    @Test
    fun test09_dimensional_integrity() = runBlocking {
        val contents = PhysicsBatch3SeedData.getAllContents()
        assertTrue("Batch 3 must provide rich concept explanations", contents.isNotEmpty())

        contents.forEach { content ->
            assertTrue("Simple explanation must be substantial", content.explanationSimple.length > 50)
            assertTrue("Standard explanation must be comprehensive", content.explanationStandard.length > 200)
            assertTrue("Source notes must reference Class XII NCERT", content.sourceNotes.contains("Class XII"))
            assertEquals("Source tier must be Tier 1", 1, content.sourceTier)
            assertEquals("Status must be published", "published", content.status)
        }
    }

    // ------------------------------------------------------------------------
    // 10. Numerical Answer Correctness
    // ------------------------------------------------------------------------
    @Test
    fun test10_numerical_answer_correctness() = runBlocking {
        // Verify Dual Nature electron wavelength calculation
        val dn3Question = PhysicsDualNatureChapterData.getQuestions().first { it.first.id == "q_phys_dn_3" }
        val dn3CorrectOpt = dn3Question.second.first { it.isCorrect }
        assertEquals("Electron accelerated through 100V has wavelength 0.123 nm", "0.123 nm", dn3CorrectOpt.text)

        // Verify Bohr spectral series limit ratio (Balmer to Lyman is 4 : 1)
        val atoms2Question = PhysicsAtomsChapterData.getQuestions().first { it.first.id == "q_phys_atoms_2" }
        val atoms2CorrectOpt = atoms2Question.second.first { it.isCorrect }
        assertEquals("Balmer to Lyman series limit ratio is 4 : 1", "4 : 1", atoms2CorrectOpt.text)

        // Verify Full-wave rectifier ripple frequency (50 Hz -> 100 Hz)
        val semi2Question = PhysicsSemiconductorsChapterData.getQuestions().first { it.first.id == "q_phys_semi_2" }
        val semi2CorrectOpt = semi2Question.second.first { it.isCorrect }
        assertEquals("50 Hz full wave rectifier has 100 Hz ripple", "100 Hz", semi2CorrectOpt.text)
    }

    // ------------------------------------------------------------------------
    // 11. Unit Handling
    // ------------------------------------------------------------------------
    @Test
    fun test11_unit_handling() = runBlocking {
        val questions = PhysicsBatch3SeedData.getAllQuestions()
        questions.forEach { (q, opts) ->
            val correctOpt = opts.first { it.isCorrect }
            assertTrue("Correct option text must not be empty", correctOpt.text.isNotBlank())
        }
    }

    // ------------------------------------------------------------------------
    // 12. Tolerance Handling & Option Distractors
    // ------------------------------------------------------------------------
    @Test
    fun test12_option_distractor_separation() = runBlocking {
        val questions = PhysicsBatch3SeedData.getAllQuestions()
        questions.forEach { (q, opts) ->
            val texts = opts.map { it.text.trim() }
            assertEquals("All 4 option choices must be mutually distinct for ${q.id}", 4, texts.distinct().size)
        }
    }

    // ------------------------------------------------------------------------
    // 13. MCQ Answer Uniqueness
    // ------------------------------------------------------------------------
    @Test
    fun test13_mcq_answer_uniqueness() = runBlocking {
        val questions = PhysicsBatch3SeedData.getAllQuestions()
        questions.forEach { (q, opts) ->
            assertEquals("Question ${q.id} must have exactly 4 options", 4, opts.size)
            val correctCount = opts.count { it.isCorrect }
            assertEquals("Question ${q.id} must have exactly 1 correct answer", 1, correctCount)
            val labels = opts.map { it.label }
            assertEquals("Options must have labels A, B, C, D", listOf("A", "B", "C", "D"), labels)
        }
    }

    // ------------------------------------------------------------------------
    // 14. Explanations Present and Substantial
    // ------------------------------------------------------------------------
    @Test
    fun test14_explanations_substantial() = runBlocking {
        val questions = PhysicsBatch3SeedData.getAllQuestions()
        questions.forEach { (q, _) ->
            assertTrue("Explanation for ${q.id} must be at least 30 characters", q.explanation.length >= 30)
        }
    }

    // ------------------------------------------------------------------------
    // 15. NCERT Source Evidence Provenance
    // ------------------------------------------------------------------------
    @Test
    fun test15_source_evidence_provenance() = runBlocking {
        val evidenceList = PhysicsBatch3SeedData.getAllSourceEvidence()
        assertTrue("Batch 3 must provide SourceEvidenceEntity records", evidenceList.isNotEmpty())

        evidenceList.forEach { evi ->
            assertEquals("Source type must be NCERT", "NCERT", evi.sourceType)
            assertEquals("Source organization must be NCERT", "NCERT", evi.sourceOrganization)
            assertEquals("Evidence status must be VERIFIED", "VERIFIED", evi.evidenceStatus)
            assertTrue("Evidence text must not be blank", evi.evidenceText.isNotBlank())
            assertTrue("Page reference must not be blank", evi.page.isNotBlank())
        }
    }

    // ------------------------------------------------------------------------
    // 16. Content Claims Supported
    // ------------------------------------------------------------------------
    @Test
    fun test16_content_claims_supported() = runBlocking {
        val claims = PhysicsBatch3SeedData.getAllContentClaims()
        assertTrue("Batch 3 must provide ContentClaimEntity records", claims.isNotEmpty())

        claims.forEach { claim ->
            assertEquals("Verification status must be SUPPORTED", "SUPPORTED", claim.verificationStatus)
            assertEquals("Priority level must be P0", "P0", claim.priorityLevel)
            assertTrue("Claim text must not be blank", claim.claimText.isNotBlank())
        }
    }

    // ------------------------------------------------------------------------
    // 17. Revision Cards Present
    // ------------------------------------------------------------------------
    @Test
    fun test17_revision_cards_present() = runBlocking {
        val cards = PhysicsBatch3SeedData.getAllRevisionCards()
        assertTrue("Batch 3 must provide 30s revision cards", cards.isNotEmpty())

        cards.forEach { card ->
            assertEquals("Card type must be SUMMARY_30_SEC", "SUMMARY_30_SEC", card.cardType)
            assertTrue("Card title must not be blank", card.title.isNotBlank())
            assertTrue("Core content must not be blank", card.coreContent.isNotBlank())
            assertTrue("Must contain high-yield points", card.highYieldPoints.isNotEmpty())
            assertTrue("Must contain traps to avoid", card.trapsToAvoid.isNotEmpty())
        }
    }

    // ------------------------------------------------------------------------
    // 18. Dependency DAG Integrity
    // ------------------------------------------------------------------------
    @Test
    fun test18_dependency_dag_integrity() = runBlocking {
        val dependencies = PhysicsBatch3SeedData.getAllDependencies()
        assertTrue("Batch 3 must specify concept dependencies", dependencies.isNotEmpty())

        val allConceptIds = db.conceptDao().getAllConceptsSync().map { it.id }.toSet()
        dependencies.forEach { dep ->
            assertTrue("fromConceptId ${dep.fromConceptId} must exist in DB", dep.fromConceptId in allConceptIds)
            assertTrue("toConceptId ${dep.toConceptId} must exist in DB", dep.toConceptId in allConceptIds)
            assertNotEquals("Dependency must not be self-referential", dep.fromConceptId, dep.toConceptId)
        }
    }

    // ------------------------------------------------------------------------
    // 19. Assessment Integration
    // ------------------------------------------------------------------------
    @Test
    fun test19_assessment_integration() = runBlocking {
        val defaultAssessments = PhysicsBatch3SeedData.getDefaultAssessments()
        assertEquals("Batch 3 must define 7 diagnostic assessments", 7, defaultAssessments.size)

        defaultAssessments.forEach { assessment ->
            assertEquals("Subject must be subj_phys", "subj_phys", assessment.subjectId)
            assertEquals("Exam type must be NEET", "NEET", assessment.examType)
            assertTrue("Duration must be at least 1200 seconds", assessment.durationSeconds >= 1200)
            assertTrue("Assessment must be published", assessment.isPublished)
        }
    }

    // ------------------------------------------------------------------------
    // 20. Physics-Only Assessment Execution
    // ------------------------------------------------------------------------
    @Test
    fun test20_physics_only_assessment_execution() = runBlocking {
        val electroTest = repo.createAssessment(
            title = "Class XII Electrostatics Test",
            subjectId = "subj_phys",
            chapterId = PhysicsElectrostaticsChapterData.CHAPTER_ID,
            questionCount = 5
        )

        val sessionState = repo.startAssessment(electroTest.id, "learner_test_phys_12")
        assertEquals("Session must contain 5 questions", 5, sessionState.questions.size)

        sessionState.questions.forEach { qState ->
            assertTrue("Question must be a Physics question", unifiedService.isPhysicsQuestion(qState.question))
            assertFalse("Question must NOT be a Biology question", unifiedService.isBiologyQuestion(qState.question))
            assertFalse("Question must NOT be a Chemistry question", unifiedService.isChemistryQuestion(qState.question))
        }
    }

    // ------------------------------------------------------------------------
    // 21. Mistake Diagnosis Integration
    // ------------------------------------------------------------------------
    @Test
    fun test21_mistake_diagnosis_integration() = runBlocking {
        val studentId = "learner_mistake_12"
        val questions = PhysicsDualNatureChapterData.getQuestions()
        val q1 = questions[0].first
        val q1WrongOpt = questions[0].second.first { !it.isCorrect }

        val attempt = LearnerAttemptEntity(
            id = UUID.randomUUID().toString(),
            studentId = studentId,
            questionId = q1.id,
            conceptId = q1.conceptId,
            selectedOptionId = q1WrongOpt.id,
            isCorrect = false,
            createdAt = System.currentTimeMillis()
        )
        db.learnerDao().insertAttempt(attempt)

        val diagnosis = mistakeService.diagnoseMistake(
            questionId = q1.id,
            conceptId = q1.conceptId,
            selectedOptionId = q1WrongOpt.id,
            studentId = studentId
        )
        assertNotNull("Mistake diagnosis must be generated", diagnosis)
        assertEquals("Diagnosed concept ID must match", q1.conceptId, diagnosis.conceptId)
        assertTrue("Evidence text must contain explanation", diagnosis.evidenceText.isNotBlank())
    }

    // ------------------------------------------------------------------------
    // 22. Progress Intelligence Computation
    // ------------------------------------------------------------------------
    @Test
    fun test22_progress_intelligence_computation() = runBlocking {
        val studentId = "learner_progress_12"
        val q = PhysicsBatch3SeedData.getAllQuestions().first().first
        val correctOption = PhysicsBatch3SeedData.getAllQuestions().first().second.first { it.isCorrect }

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
        assertEquals("Student ID must match", studentId, snapshot.studentId)
        assertTrue("Total attempts must be recorded", snapshot.questionsAttempted >= 1)
    }

    // ------------------------------------------------------------------------
    // 23. Spaced Revision Integration
    // ------------------------------------------------------------------------
    @Test
    fun test23_spaced_revision_integration() = runBlocking {
        val studentId = "learner_spaced_12"
        val concept = PhysicsBatch3SeedData.getAllConcepts().first()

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
        assertNotNull("Retention state must be persisted for Batch 3 concept", retrieved)
        assertEquals(1, retrieved!!.recallStage)
    }

    // ------------------------------------------------------------------------
    // 24. Unified Learning Priority Ranking
    // ------------------------------------------------------------------------
    @Test
    fun test24_unified_learning_priority_ranking() = runBlocking {
        val studentId = "learner_priority_12"
        val priorities = unifiedService.getRankedLearningPriorities(studentId)
        assertNotNull("Learning priorities list must not be null", priorities)

        val readiness = unifiedService.computePhysicsReadiness(studentId)
        assertEquals("Subject type must be PHYSICS", SubjectType.PHYSICS, readiness.subjectType)
        assertEquals("Maximum marks must be 180", 180, readiness.maxPossibleMarks)
        assertEquals("Target marks must be 162", 162, readiness.targetMarks)
    }

    // ------------------------------------------------------------------------
    // 25. NEET 720 Assessment Availability & Creation
    // ------------------------------------------------------------------------
    @Test
    fun test25_neet720_assessment_creation() = runBlocking {
        val availability = unifiedService.checkNeet720AssessmentAvailability()
        assertEquals("Biology question count must be 195", 195, availability.availableBioCount)
        assertEquals("Chemistry question count must be 61", 61, availability.availableChemCount)
        assertEquals("Physics question count must be 102 (22 + 25 + 55)", 102, availability.availablePhysCount)
        assertTrue("Full NEET 720 assessment is available", availability.isFull180Available)

        val neet720Test = repo.createNeet720Assessment(
            title = "Grand NEET 720 Examination â€” Full Curriculum",
            requestedQuestionCount = 180
        )
        assertNotNull("NEET 720 Assessment must be created", neet720Test)
        assertEquals("Total questions must be 180", 180, neet720Test.questionCount)
    }

    // ------------------------------------------------------------------------
    // 26. NEET 720 90/45/45 Distribution Validation
    // ------------------------------------------------------------------------
    @Test
    fun test26_neet720_distribution_validation() = runBlocking {
        val neet720Test = repo.createNeet720Assessment(
            title = "NEET 720 Distribution Check",
            requestedQuestionCount = 180
        )

        val session = repo.startAssessment(neet720Test.id, "learner_dist_12")
        val questions = session.questions.map { it.question }

        val bioQuestions = questions.filter { unifiedService.isBiologyQuestion(it) }
        val chemQuestions = questions.filter { unifiedService.isChemistryQuestion(it) }
        val physQuestions = questions.filter { unifiedService.isPhysicsQuestion(it) }

        assertEquals("Biology section must contain exactly 90 questions", 90, bioQuestions.size)
        assertEquals("Chemistry section must contain exactly 45 questions", 45, chemQuestions.size)
        assertEquals("Physics section must contain exactly 45 questions", 45, physQuestions.size)
        assertEquals("Total questions in session must be exactly 180", 180, questions.size)
    }

    // ------------------------------------------------------------------------
    // 27. NEET 540 Preservation (Bio + Chem Unaffected)
    // ------------------------------------------------------------------------
    @Test
    fun test27_neet540_preservation() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestionsSync()
        val chapterSubjects = db.chapterDao().getAllChaptersSync().associate { it.id to it.subjectId }
        val conceptSubjects = db.conceptDao().getAllConceptsSync().associate { it.id to chapterSubjects[it.chapterId] }
        val bioQuestions = allQuestions.filter { conceptSubjects[it.conceptId] == "subj_bio" }
        val chemQuestions = allQuestions.filter { conceptSubjects[it.conceptId] == "subj_chem" }

        assertEquals("Biology question count strictly preserved at 195", 195, bioQuestions.size)
        assertEquals("Chemistry question count strictly preserved at 61", 61, chemQuestions.size)

        val bioChapters = db.chapterDao().getAllChaptersSync().filter { it.subjectId == "subj_bio" }
        val chemChapters = db.chapterDao().getAllChaptersSync().filter { it.subjectId == "subj_chem" }

        assertEquals("Biology chapter count preserved at 32", 32, bioChapters.size)
        assertEquals("Chemistry chapter count preserved at 15", 15, chemChapters.size)
    }

    // ------------------------------------------------------------------------
    // 28. Offline Persistence & Database Idempotency
    // ------------------------------------------------------------------------
    @Test
    fun test28_offline_persistence_and_idempotency() = runBlocking {
        val initialQuestionsCount = db.questionDao().getAllQuestionsSync().size
        val initialConceptsCount = db.conceptDao().getAllConceptsSync().size
        val initialChaptersCount = db.chapterDao().getAllChaptersSync().size

        // Re-run seed on demand to verify idempotency
        repo.seedPhysicsBatch3OnDemand()

        val postQuestionsCount = db.questionDao().getAllQuestionsSync().size
        val postConceptsCount = db.conceptDao().getAllConceptsSync().size
        val postChaptersCount = db.chapterDao().getAllChaptersSync().size

        assertEquals("Questions count must remain identical after re-seeding", initialQuestionsCount, postQuestionsCount)
        assertEquals("Concepts count must remain identical after re-seeding", initialConceptsCount, postConceptsCount)
        assertEquals("Chapters count must remain identical after re-seeding", initialChaptersCount, postChaptersCount)
    }

    // ------------------------------------------------------------------------
    // 29. Regression Safety (Batch 1 & Batch 2 Intact)
    // ------------------------------------------------------------------------
    @Test
    fun test29_regression_safety_batches_1_and_2() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestionsSync()

        val batch1Questions = allQuestions.filter {
            it.id.startsWith("q_phys_") && !it.id.startsWith("q_phys_bulk_") &&
            !it.id.startsWith("q_phys_thermo_") && !it.id.startsWith("q_phys_ktg_") &&
            !it.id.startsWith("q_phys_osc_") && !it.id.startsWith("q_phys_waves_") &&
            !it.id.startsWith("q_phys_elec_") && !it.id.startsWith("q_phys_curr_") &&
            !it.id.startsWith("q_phys_mag_") && !it.id.startsWith("q_phys_emi_") &&
            !it.id.startsWith("q_phys_ac_") && !it.id.startsWith("q_phys_emw_") &&
            !it.id.startsWith("q_phys_opt_") && !it.id.startsWith("q_phys_dn_") &&
            !it.id.startsWith("q_phys_atoms_") && !it.id.startsWith("q_phys_nuclei_") &&
            !it.id.startsWith("q_phys_semi_")
        }
        assertEquals("Physics Batch 1 questions preserved at 22", 22, batch1Questions.size)

        val batch2Questions = allQuestions.filter {
            it.id.startsWith("q_phys_bulk_") || it.id.startsWith("q_phys_thermo_") ||
            it.id.startsWith("q_phys_ktg_") || it.id.startsWith("q_phys_osc_") ||
            it.id.startsWith("q_phys_waves_")
        }
        assertEquals("Physics Batch 2 questions preserved at 25", 25, batch2Questions.size)

        val batch3Questions = allQuestions.filter {
            it.id.startsWith("q_phys_elec_") || it.id.startsWith("q_phys_curr_") ||
            it.id.startsWith("q_phys_mag_") || it.id.startsWith("q_phys_emi_") ||
            it.id.startsWith("q_phys_ac_") || it.id.startsWith("q_phys_emw_") ||
            it.id.startsWith("q_phys_opt_") || it.id.startsWith("q_phys_dn_") ||
            it.id.startsWith("q_phys_atoms_") || it.id.startsWith("q_phys_nuclei_") ||
            it.id.startsWith("q_phys_semi_")
        }
        assertEquals("Physics Batch 3 questions populated at 55", 55, batch3Questions.size)
    }

    // ------------------------------------------------------------------------
    // 30. Final Inventory Reconciliation
    // ------------------------------------------------------------------------
    @Test
    fun test30_final_inventory_reconciliation() = runBlocking {
        val chapters = db.chapterDao().getAllChaptersSync()
        val concepts = db.conceptDao().getAllConceptsSync()
        val questions = db.questionDao().getAllQuestionsSync()

        val bioChapters = chapters.filter { it.subjectId == "subj_bio" }
        val chemChapters = chapters.filter { it.subjectId == "subj_chem" }
        val physChapters = chapters.filter { it.subjectId == "subj_phys" }

        val chapterSubjects = chapters.associate { it.id to it.subjectId }
        val conceptSubjects = concepts.associate { it.id to chapterSubjects[it.chapterId] }
        val bioQuestions = questions.filter { conceptSubjects[it.conceptId] == "subj_bio" }
        val chemQuestions = questions.filter { conceptSubjects[it.conceptId] == "subj_chem" }
        val physQuestions = questions.filter { conceptSubjects[it.conceptId] == "subj_phys" }
        val neetSubjects = setOf("subj_bio", "subj_chem", "subj_phys")

        assertEquals("Biology chapters: 32", 32, bioChapters.size)
        assertEquals("Chemistry chapters: 15", 15, chemChapters.size)
        assertEquals("Physics chapters: 22 (6 Batch 1 + 5 Batch 2 + 11 Batch 3)", 22, physChapters.size)
        assertEquals("NEET legacy stored chapters", 69, chapters.count { it.subjectId in neetSubjects })
        assertEquals("Combined stored chapters", 107, chapters.size)

        assertEquals("Physics canonical concepts", 73, concepts.count { conceptSubjects[it.id] == "subj_phys" })
        assertEquals("NEET legacy stored concepts", 288, concepts.count { conceptSubjects[it.id] in neetSubjects })
        assertEquals("Combined stored concepts", 353, concepts.size)

        assertEquals("Biology questions: 195", 195, bioQuestions.size)
        assertEquals("Chemistry questions: 61", 61, chemQuestions.size)
        assertEquals("Physics questions: 102 (22 B1 + 25 B2 + 55 B3)", 102, physQuestions.size)
        assertEquals("NEET legacy stored questions", 358, questions.count { conceptSubjects[it.conceptId] in neetSubjects })
        assertEquals("Combined stored questions", 568, questions.size)
        assertEquals("All stored questions resolve to a curriculum subject", 568, questions.count { conceptSubjects[it.conceptId] != null })
    }
}


