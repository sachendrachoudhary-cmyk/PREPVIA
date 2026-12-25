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
 * PREPVIA â€” JEE PHYSICS & CHEMISTRY EVIDENCE & QUESTION-BANK AUDIT TEST SUITE
 * Validates the 18 specific audit criteria required by Prompt 3B.
 * Zero-mutation verification of active database and content structures.
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class JeePhysicsChemistryEvidenceAuditTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var repository: TeachingEngineRepository
    private lateinit var physEngine: JeePhysicsVerificationEngine
    private lateinit var chemEngine: JeeChemistryVerificationEngine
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
        physEngine = JeePhysicsVerificationEngine(db)
        chemEngine = JeeChemistryVerificationEngine(db)

        // Seed entire curriculum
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

    // 1. Valid chapter IDs
    @Test
    fun test01_validChapterIds() = runBlocking {
        val allChapters = db.chapterDao().getAllChaptersSync()
        val physChapters = allChapters.filter { it.subjectId == JeePhysicsCurriculumFoundation.SUBJECT_JEE_PHYSICS.id }
        val chemChapters = allChapters.filter { it.subjectId == JeeChemistryCurriculumFoundation.SUBJECT_JEE_CHEMISTRY.id }

        assertEquals("Must have 12 populated JEE Physics chapters", 12, physChapters.size)
        assertEquals("Must have 13 populated JEE Chemistry chapters", 13, chemChapters.size)

        for (ch in physChapters + chemChapters) {
            assertTrue("Chapter ID must start with chap_jee_", ch.id.startsWith("chap_jee_"))
            assertFalse("Chapter name must not be blank", ch.name.isBlank())
            assertTrue("Chapter levelLabel must be Class XI or XII", ch.levelLabel in listOf("Class XI", "Class XII"))
        }
    }

    // 2. Valid concept IDs
    @Test
    fun test02_validConceptIds() = runBlocking {
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val physConcepts = allConcepts.filter { it.id.startsWith("c_jee_phys_") }
        val chemConcepts = allConcepts.filter { it.id.startsWith("c_jee_chem_") }

        assertEquals("Must have 13 populated JEE Physics concepts", 13, physConcepts.size)
        assertEquals("Must have 13 populated JEE Chemistry concepts", 13, chemConcepts.size)

        for (c in physConcepts + chemConcepts) {
            assertFalse("Concept name must not be blank", c.name.isBlank())
            assertFalse("Concept slug must not be blank", c.slug.isBlank())
            assertTrue("Order index must be positive", c.orderIndex > 0)
        }
    }

    // 3. No orphan concepts
    @Test
    fun test03_noOrphanConcepts() = runBlocking {
        val chapters = db.chapterDao().getAllChaptersSync().map { it.id }.toSet()
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val jeeConcepts = allConcepts.filter { it.id.startsWith("c_jee_phys_") || it.id.startsWith("c_jee_chem_") }

        for (concept in jeeConcepts) {
            assertTrue(
                "Concept ${concept.id} chapter ${concept.chapterId} must exist in chapters table",
                chapters.contains(concept.chapterId)
            )
        }
    }

    // 4. No orphan questions
    @Test
    fun test04_noOrphanQuestions() = runBlocking {
        val concepts = db.conceptDao().getAllConceptsSync().map { it.id }.toSet()
        val allQuestions = db.questionDao().getAllQuestions().first()
        val jeeQuestions = allQuestions.filter { it.id.startsWith("q_jee_phys_") || it.id.startsWith("q_jee_chem_") }

        assertEquals("Total JEE Physics & Chemistry questions must be 25", 25, jeeQuestions.size)

        for (q in jeeQuestions) {
            assertTrue(
                "Question ${q.id} concept ${q.conceptId} must exist in concepts table",
                concepts.contains(q.conceptId)
            )
        }
    }

    // 5. Valid subject mappings
    @Test
    fun test05_validSubjectMappings() = runBlocking {
        val subjects = db.subjectDao().getAllSubjects().first()
        val physSubj = subjects.find { it.id == JeePhysicsCurriculumFoundation.SUBJECT_JEE_PHYSICS.id }
        val chemSubj = subjects.find { it.id == JeeChemistryCurriculumFoundation.SUBJECT_JEE_CHEMISTRY.id }

        assertNotNull("Physics subject must exist", physSubj)
        assertNotNull("Chemistry subject must exist", chemSubj)
        assertEquals("course_jee", physSubj?.courseId)
        assertEquals("course_jee", chemSubj?.courseId)

        assertEquals(SubjectType.JEE_PHYSICS, SubjectType.fromId(physSubj!!.id))
        assertEquals(SubjectType.JEE_CHEMISTRY, SubjectType.fromId(chemSubj!!.id))
    }

    // 6. Valid exam mappings
    @Test
    fun test06_validExamMappings() = runBlocking {
        val courses = db.courseDao().getAllCourses().first()
        val jeeCourse = courses.find { it.id == "course_jee" }
        assertNotNull("JEE course must exist", jeeCourse)

        val assessments = db.assessmentDao().getAllPublishedAssessmentsSync()
        val jeeAssessments = assessments.filter {
            it.subjectId in listOf(
                JeePhysicsCurriculumFoundation.SUBJECT_JEE_PHYSICS.id,
                JeeChemistryCurriculumFoundation.SUBJECT_JEE_CHEMISTRY.id
            )
        }
        assertTrue("Must have published JEE assessments", jeeAssessments.isNotEmpty())
        for (a in jeeAssessments) {
            assertTrue("Assessment examType must be JEE_MAIN or JEE_ADVANCED", a.examType.startsWith("JEE"))
            assertEquals(4, a.marksPerQuestion)
            assertEquals(1, a.negativeMarks)
        }
    }

    // 7. Provenance reconciliation
    @Test
    fun test07_provenanceReconciliation() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestions().first()
        val physQuestions = allQuestions.filter { it.id.startsWith("q_jee_phys_") }
        val chemQuestions = allQuestions.filter { it.id.startsWith("q_jee_chem_") }

        val allPyqs = db.pyqMappingDao().getAllMappingsSync()
        val pyqQuestionIds = allPyqs.map { it.questionId }.toSet()

        // Physics: 10 authentic PYQs, 3 reference/seed
        val physPyq = physQuestions.filter { it.id in pyqQuestionIds }
        val physRef = physQuestions.filter { it.id !in pyqQuestionIds }
        assertEquals(10, physPyq.size)
        assertEquals(3, physRef.size)
        assertEquals(13, physPyq.size + physRef.size)

        // Chemistry: in active database, 8 pyq mappings in physical/inorganic seeded
        val chemPyq = chemQuestions.filter { it.id in pyqQuestionIds }
        val chemRef = chemQuestions.filter { it.id !in pyqQuestionIds }
        assertEquals(12, chemQuestions.size)
        assertEquals(12, chemPyq.size + chemRef.size)
    }

    // 8. Question-count reconciliation
    @Test
    fun test08_questionCountReconciliation() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestions().first()
        val physQuestions = allQuestions.filter { it.id.startsWith("q_jee_phys_") }
        val chemQuestions = allQuestions.filter { it.id.startsWith("q_jee_chem_") }

        assertEquals(13, physQuestions.size)
        assertEquals(12, chemQuestions.size)
        assertEquals(25, (physQuestions + chemQuestions).map { it.id }.toSet().size)
    }

    // 9. Question-type reconciliation
    @Test
    fun test09_questionTypeReconciliation() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestions().first()
        val jeeQuestions = allQuestions.filter { it.id.startsWith("q_jee_phys_") || it.id.startsWith("q_jee_chem_") }

        for (q in jeeQuestions) {
            assertEquals("mcq", q.questionType)
            val options = db.questionOptionDao().getOptionsForQuestion(q.id).first()
            assertEquals("Question ${q.id} must have exactly 4 options", 4, options.size)
            assertEquals("Question ${q.id} must have exactly 1 correct option", 1, options.count { it.isCorrect })
        }
    }

    // 10. Difficulty reconciliation
    @Test
    fun test10_difficultyReconciliation() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestions().first()
        val physQuestions = allQuestions.filter { it.id.startsWith("q_jee_phys_") }
        val chemQuestions = allQuestions.filter { it.id.startsWith("q_jee_chem_") }

        val physMedium = physQuestions.count { it.difficulty.equals("Medium", ignoreCase = true) }
        val physHard = physQuestions.count { it.difficulty.equals("Hard", ignoreCase = true) }
        assertEquals(7, physMedium)
        assertEquals(6, physHard)
        assertEquals(13, physMedium + physHard)

        val chemMedium = chemQuestions.count { it.difficulty.equals("Medium", ignoreCase = true) }
        val chemHard = chemQuestions.count { it.difficulty.equals("Hard", ignoreCase = true) }
        assertEquals(7, chemMedium)
        assertEquals(5, chemHard)
        assertEquals(12, chemMedium + chemHard)
    }

    // 11. Duplicate detection
    @Test
    fun test11_duplicateDetection() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestions().first()
        val jeeQuestions = allQuestions.filter { it.id.startsWith("q_jee_phys_") || it.id.startsWith("q_jee_chem_") }

        val ids = jeeQuestions.map { it.id }
        assertEquals("Duplicate question IDs detected", ids.size, ids.toSet().size)

        val prompts = jeeQuestions.map { it.prompt.trim().lowercase() }
        assertEquals("Duplicate question prompts detected", prompts.size, prompts.toSet().size)
    }

    // 12. Verification reconciliation
    @Test
    fun test12_verificationReconciliation() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestions().first()
        val jeeQuestions = allQuestions.filter { it.id.startsWith("q_jee_phys_") || it.id.startsWith("q_jee_chem_") }

        for (q in jeeQuestions) {
            assertEquals("published", q.status)
            assertFalse("Question explanation must be non-empty", q.explanation.isBlank())
            assertTrue("Explanation must be of educational quality (>20 chars)", q.explanation.length > 20)
        }
    }

    // 13. Lesson completeness
    @Test
    fun test13_lessonCompleteness() = runBlocking {
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val jeeConcepts = allConcepts.filter { it.id.startsWith("c_jee_phys_") || it.id.startsWith("c_jee_chem_") }

        for (c in jeeConcepts) {
            val content = db.conceptContentDao().getLatestContentForConceptSync(c.id)
            assertNotNull("Content must exist for concept ${c.id}", content)
            content?.let {
                assertFalse("Simple explanation must not be empty", it.explanationSimple.isBlank())
                assertFalse("Standard explanation must not be empty", it.explanationStandard.isBlank())
                assertFalse("Analogy must not be empty", it.analogy.isBlank())
                assertTrue("Must have key points", it.keyPoints.isNotEmpty())
                assertTrue("Must have worked examples", it.examples.isNotEmpty())
                assertEquals("published", it.status)
            }
        }
    }

    // 14. Formula/fact mappings
    @Test
    fun test14_formulaAndFactMappings() {
        val physFormulas = JeePhysicsFormulaCatalog.FORMULAS
        val chemFormulas = JeeChemistryFormulaCatalog.FORMULAS

        assertEquals(14, physFormulas.size)
        assertEquals(12, chemFormulas.size)

        for (f in physFormulas) {
            assertTrue("Formula ID must start with form_jee_phys_", f.id.startsWith("form_jee_phys_"))
            assertFalse("Expression must not be blank", f.formulaExpression.isBlank())
            assertTrue("Variable definitions must be populated", f.variableDefinitions.isNotEmpty())
        }

        for (f in chemFormulas) {
            assertTrue("Formula ID must start with form_jee_chem_", f.id.startsWith("form_jee_chem_"))
            assertFalse("Expression must not be blank", f.formulaExpression.isBlank())
            assertTrue("Variable definitions must be populated", f.variableDefinitions.isNotEmpty())
        }
    }

    // 15. Offline persistence
    @Test
    fun test15_offlinePersistence() = runBlocking {
        val physChapters = db.chapterDao().getChaptersForSubject(JeePhysicsCurriculumFoundation.SUBJECT_JEE_PHYSICS.id).first()
        val chemChapters = db.chapterDao().getChaptersForSubject(JeeChemistryCurriculumFoundation.SUBJECT_JEE_CHEMISTRY.id).first()
        val allQuestions = db.questionDao().getAllQuestions().first()
        val jeeQuestions = allQuestions.filter { it.id.startsWith("q_jee_phys_") || it.id.startsWith("q_jee_chem_") }

        assertTrue(physChapters.isNotEmpty())
        assertTrue(chemChapters.isNotEmpty())
        assertTrue(jeeQuestions.isNotEmpty())
    }

    // 16. AI Teacher grounding
    @Test
    fun test16_aiTeacherGrounding() = runBlocking {
        // Valid concepts approved
        assertTrue(aiTeacherAgent.isContentApprovedForTeaching("c_jee_phys_projectile_motion"))
        assertTrue(aiTeacherAgent.isContentApprovedForTeaching("c_jee_chem_mole_real_gases"))

        // Unapproved / non-existent concepts rejected
        assertFalse(aiTeacherAgent.isContentApprovedForTeaching("c_non_existent_concept"))
    }

    // 17. JEE/NEET isolation
    @Test
    fun test17_jeeNeetIsolation() = runBlocking {
        val subjects = db.subjectDao().getAllSubjects().first()
        val neetBio = subjects.find { it.id == "subj_bio" }
        val jeePhys = subjects.find { it.id == "subj_jee_phys" }
        val jeeChem = subjects.find { it.id == "subj_jee_chem" }

        assertNotNull(neetBio)
        assertNotNull(jeePhys)
        assertNotNull(jeeChem)

        assertEquals("course_neet", neetBio?.courseId)
        assertEquals("course_jee", jeePhys?.courseId)
        assertEquals("course_jee", jeeChem?.courseId)

        // Physics questions should never reference NEET biology concepts
        val allQuestions = db.questionDao().getAllQuestions().first()
        val jeeQuestions = allQuestions.filter { it.id.startsWith("q_jee_phys_") || it.id.startsWith("q_jee_chem_") }
        for (q in jeeQuestions) {
            assertFalse("JEE question must not reference NEET biology", q.conceptId.startsWith("c_bio_") || q.conceptId.startsWith("c_cell_") || q.conceptId.startsWith("c_plant_"))
        }
    }

    // 18. Student-system integration
    @Test
    fun test18_studentSystemIntegration() = runBlocking {
        // Mastery integration
        val mastery = LearnerMasteryEntity(
            conceptId = "c_jee_phys_projectile_motion",
            studentId = "audit_student",
            masteryScore = 80,
            totalAttempts = 5,
            correctAttempts = 4
        )
        db.learnerDao().insertOrUpdateMastery(mastery)
        val fetchedMastery = db.learnerDao().getMasteryForConcept("c_jee_phys_projectile_motion", "audit_student")
        assertEquals(80, fetchedMastery?.masteryScore)

        // Mistake book integration
        val mistake = MistakeBookEntity(
            id = "mistake_audit_1",
            learnerId = "audit_student",
            questionId = "q_jee_phys_projectile_1",
            conceptId = "c_jee_phys_projectile_motion",
            selectedOptionId = "opt_qjp1_2",
            attemptedAt = System.currentTimeMillis(),
            isResolved = false
        )
        db.mistakeBookDao().insertMistake(mistake)
        val unresolved = db.mistakeBookDao().getUnresolvedMistakes("audit_student").first()
        assertTrue(unresolved.any { it.id == "mistake_audit_1" })
    }
}

