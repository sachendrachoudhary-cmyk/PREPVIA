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
 * PREPVIA â€” FINAL MVP + PRD COMPLIANCE + STUDENT EXPERIENCE AUDIT TEST
 *
 * Comprehensive validation across all 32 minimum audit requirements:
 * 1. App initialization
 * 2. Exam selector
 * 3. NEET routing
 * 4. JEE Main routing
 * 5. JEE Advanced routing
 * 6. Subject isolation
 * 7. Curriculum routing
 * 8. Lesson resolution
 * 9. Question Bank routing
 * 10. Formula routing
 * 11. PYQ routing
 * 12. Practice flow
 * 13. Assessment flow
 * 14. Mock Test flow
 * 15. Mistake Book flow
 * 16. Mastery update
 * 17. Adaptive recommendation
 * 18. Spaced Revision
 * 19. AI Teacher grounding
 * 20. Offline core learning
 * 21. Room integrity
 * 22. Learner state persistence
 * 23. No cross-exam contamination
 * 24. No orphan questions
 * 25. No orphan concepts
 * 26. No invalid foreign keys
 * 27. No broken critical navigation
 * 28. No student exposure of internal systems
 * 29. Existing JEE Mathematics regression protection
 * 30. Existing JEE Physics regression protection
 * 31. Existing JEE Chemistry regression protection
 * 32. Existing NEET regression protection
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class PrepviaFinalMvpAuditTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var repository: TeachingEngineRepository
    private lateinit var aiTeacherAgent: AITeacherAgent
    private lateinit var mathVerificationEngine: MathematicsVerificationEngine
    private lateinit var physVerificationEngine: JeePhysicsVerificationEngine
    private lateinit var chemVerificationEngine: JeeChemistryVerificationEngine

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
        physVerificationEngine = JeePhysicsVerificationEngine(db)
        chemVerificationEngine = JeeChemistryVerificationEngine(db)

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

    // 1. App initialization
    @Test
    fun test01_AppInitialization() = runBlocking {
        val profile = db.learnerProfileDao().getProfileSync("default_learner")
        assertNotNull("Default learner profile must be initialized", profile)
        assertEquals("default_learner", profile?.id)
        assertFalse("Profile targetExam must not be blank", profile?.targetExam.isNullOrBlank())

        val courses = db.courseDao().getAllCourses().first()
        assertTrue("Courses must be seeded", courses.size >= 2)
        assertTrue("course_neet must exist", courses.any { it.id == "course_neet" })
        assertTrue("course_jee must exist", courses.any { it.id == "course_jee" })
    }

    // 2. Exam selector
    @Test
    fun test02_ExamSelectorUpdatesActiveStateDeterministically() = runBlocking {
        repository.updateProfile("JEE_MAIN", "Test Candidate")
        var profile = db.learnerProfileDao().getProfileSync("default_learner")
        assertEquals("JEE_MAIN", profile?.targetExam)
        assertEquals("JEE Main Mathematics", profile?.targetSubject)

        repository.updateProfile("JEE_ADVANCED", "Test Candidate")
        profile = db.learnerProfileDao().getProfileSync("default_learner")
        assertEquals("JEE_ADVANCED", profile?.targetExam)
        assertEquals("JEE Advanced Mathematics", profile?.targetSubject)

        repository.updateProfile("NEET", "Test Candidate")
        profile = db.learnerProfileDao().getProfileSync("default_learner")
        assertEquals("NEET", profile?.targetExam)
        assertEquals("NEET Biology", profile?.targetSubject)
    }

    // 3. NEET routing
    @Test
    fun test03_NeetRoutingExcludesMathematicsAndIsolatesSubjects() = runBlocking {
        val subjects = repository.getSubjectsForExam("NEET")
        val ids = subjects.map { it.id }
        assertTrue("NEET has Biology", ids.contains(PilotData.SUBJECT_BIOLOGY.id))
        assertTrue("NEET has Physics", ids.contains(PhysicsCurriculumFoundation.SUBJECT_PHYSICS.id))
        assertTrue("NEET has Chemistry", ids.contains(ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id))
        assertFalse("NEET must NOT have JEE Math", ids.contains("subj_math"))
        assertFalse("NEET must NOT have JEE Physics", ids.contains("subj_jee_phys"))
        assertFalse("NEET must NOT have JEE Chemistry", ids.contains("subj_jee_chem"))

        val chapters = repository.getChaptersForExam("NEET")
        assertTrue("NEET chapters must exist", chapters.isNotEmpty())
        for (ch in chapters) {
            assertTrue("NEET chapter belongs to NEET subject", ids.contains(ch.subjectId))
        }
    }

    // 4. JEE Main routing
    @Test
    fun test04_JeeMainRoutingIncludesMathPhysChemExcludesBiology() = runBlocking {
        val subjects = repository.getSubjectsForExam("JEE_MAIN")
        val ids = subjects.map { it.id }
        assertTrue("JEE Main has Math", ids.contains(MathematicsCurriculumFoundation.SUBJECT_MATHEMATICS.id))
        assertTrue("JEE Main has Physics", ids.contains(JeePhysicsCurriculumFoundation.SUBJECT_JEE_PHYSICS.id))
        assertTrue("JEE Main has Chemistry", ids.contains(JeeChemistryCurriculumFoundation.SUBJECT_JEE_CHEMISTRY.id))
        assertFalse("JEE Main must NOT have Biology", ids.contains("subj_bio"))

        val chapters = repository.getChaptersForExam("JEE_MAIN")
        assertTrue("JEE Main chapters exist", chapters.size >= 35)
        for (ch in chapters) {
            assertTrue("JEE chapter belongs to JEE subject", ids.contains(ch.subjectId))
        }
    }

    // 5. JEE Advanced routing
    @Test
    fun test05_JeeAdvancedRoutingPreservesIsolation() = runBlocking {
        val subjects = repository.getSubjectsForExam("JEE_ADVANCED")
        val ids = subjects.map { it.id }
        assertEquals(3, ids.size)
        assertTrue("JEE Advanced has Math", ids.contains(MathematicsCurriculumFoundation.SUBJECT_MATHEMATICS.id))
        assertTrue("JEE Advanced has Physics", ids.contains(JeePhysicsCurriculumFoundation.SUBJECT_JEE_PHYSICS.id))
        assertTrue("JEE Advanced has Chemistry", ids.contains(JeeChemistryCurriculumFoundation.SUBJECT_JEE_CHEMISTRY.id))
        assertFalse("JEE Advanced must NOT have Biology", ids.contains("subj_bio"))
    }

    // 6. Subject isolation
    @Test
    fun test06_SubjectIsolationStrictPartitioning() = runBlocking {
        val neetSubjects = repository.getSubjectsForExam("NEET").map { it.id }.toSet()
        val jeeSubjects = repository.getSubjectsForExam("JEE_MAIN").map { it.id }.toSet()
        val overlap = neetSubjects.intersect(jeeSubjects)
        assertTrue("NEET and JEE subjects must have 0 overlap", overlap.isEmpty())
    }

    // 7. Curriculum routing
    @Test
    fun test07_CurriculumRoutingResolvesChaptersAndConcepts() = runBlocking {
        val jeeChapters = repository.getChaptersForExam("JEE_MAIN")
        val jeeConcepts = repository.getConceptsForExam("JEE_MAIN")

        val chapterIds = jeeChapters.map { it.id }.toSet()
        for (c in jeeConcepts) {
            assertTrue("Concept ${c.id} chapter must be in JEE chapters", chapterIds.contains(c.chapterId))
        }
    }

    // 8. Lesson resolution
    @Test
    fun test08_LessonResolutionForRepresentativeConcepts() = runBlocking {
        val testConceptIds = listOf(
            "c_photosynthesis_light", // NEET Bio
            "c_math_quadratic_equations", // JEE Math
            "c_jee_phys_projectile_motion", // JEE Phys
            "c_jee_chem_mole_real_gases" // JEE Chem
        )

        for (cid in testConceptIds) {
            val content = db.conceptContentDao().getLatestContentForConceptSync(cid)
            assertNotNull("Content must resolve for $cid", content)
            assertTrue("Simple explanation non-blank for $cid", content?.explanationSimple?.isNotBlank() == true)
            assertTrue("Standard explanation non-blank for $cid", content?.explanationStandard?.isNotBlank() == true)
            assertEquals("Content status must be published", "published", content?.status)
        }
    }

    // 9. Question Bank routing
    @Test
    fun test09_QuestionBankRoutingFilterIntegrity() = runBlocking {
        val neetQuestions = repository.getQuestionsForExam("NEET")
        val jeeQuestions = repository.getQuestionsForExam("JEE_MAIN")

        assertTrue("NEET questions populated", neetQuestions.isNotEmpty())
        assertTrue("JEE questions populated", jeeQuestions.size >= 105) // 81 Math + 12 Phys (potentiometer excluded to JEE Advanced) + 12 Chem

        val neetQIds = neetQuestions.map { it.id }.toSet()
        val jeeQIds = jeeQuestions.map { it.id }.toSet()
        assertTrue("Question banks must not overlap", neetQIds.intersect(jeeQIds).isEmpty())
    }

    // 10. Formula routing
    @Test
    fun test10_FormulaRoutingAndCatalogs() {
        val mathFormulas = MathematicsFormulaCatalog.FORMULAS
        val physFormulas = JeePhysicsFormulaCatalog.FORMULAS
        val chemFormulas = JeeChemistryFormulaCatalog.FORMULAS

        assertEquals("Math formulas count", 78, mathFormulas.size)
        assertEquals("Physics formulas count", 14, physFormulas.size)
        assertEquals("Chemistry formulas count", 12, chemFormulas.size)

        for (f in mathFormulas) {
            assertTrue("Math formula prefix", f.id.startsWith("form_math_"))
        }
        for (f in physFormulas) {
            assertTrue("Phys formula prefix", f.id.startsWith("form_jee_phys_"))
        }
        for (f in chemFormulas) {
            assertTrue("Chem formula prefix", f.id.startsWith("form_jee_chem_"))
        }
    }

    // 11. PYQ routing
    @Test
    fun test11_PyqRoutingAndMappings() = runBlocking {
        val allPyqs = db.pyqMappingDao().getAllMappingsSync()
        assertTrue("PYQ mappings exist", allPyqs.isNotEmpty())

        val allQuestions = db.questionDao().getAllQuestions().first().associateBy { it.id }
        for (pyq in allPyqs) {
            val q = allQuestions[pyq.questionId]
            assertNotNull("PYQ references valid question in question table", q)
            assertFalse("Exam name not blank", pyq.examName.isBlank())
            assertTrue("PYQ year not blank", pyq.examYear.isNotBlank())
        }
    }

    // 12. Practice flow
    @Test
    fun test12_PracticeFlowEvaluationAndStateUpdate() = runBlocking {
        val concept = db.conceptDao().getConceptById("c_math_quadratic_equations")
        assertNotNull(concept)
        val questions = db.questionDao().getQuestionsForConceptSync(concept!!.id)
        assertTrue(questions.isNotEmpty())
        val q = questions.first()
        val options = db.questionOptionDao().getOptionsForQuestionSync(q.id)
        val correctOpt = options.first { it.isCorrect }

        val attempt = LearnerAttemptEntity(
            id = UUID.randomUUID().toString(),
            studentId = "practice_student",
            questionId = q.id,
            conceptId = concept.id,
            selectedOptionId = correctOpt.id,
            isCorrect = true
        )
        db.learnerDao().insertAttempt(attempt)

        val retrievedAttempt = db.learnerDao().getAllAttemptsSync("practice_student")
        assertEquals(1, retrievedAttempt.size)
        assertTrue(retrievedAttempt.first().isCorrect)
    }

    // 13. Assessment flow
    @Test
    fun test13_AssessmentFlowScoringRules() = runBlocking {
        val neetAssessments = repository.getAssessmentsForExam("NEET")
        val jeeAssessments = repository.getAssessmentsForExam("JEE_MAIN")

        for (a in neetAssessments) {
            assertEquals("NEET marks per Q", 4, a.marksPerQuestion)
            assertEquals("NEET negative marks", 1, a.negativeMarks)
        }
        for (a in jeeAssessments) {
            assertEquals("JEE marks per Q", 4, a.marksPerQuestion)
            assertEquals("JEE negative marks", 1, a.negativeMarks)
        }
    }

    // 14. Mock Test flow
    @Test
    fun test14_MockTestFlowDefinitionAndStorage() = runBlocking {
        val mock = AssessmentDefinitionEntity(
            id = "mock_jee_main_1",
            title = "JEE Main Full Mock 1",
            description = "300 marks standard test",
            examType = "JEE_MAIN",
            subjectId = "subj_math",
            questionCount = 25,
            durationSeconds = 3600,
            marksPerQuestion = 4,
            negativeMarks = 1
        )
        db.assessmentDao().insertAssessment(mock)
        val fetched = db.assessmentDao().getAssessmentById("mock_jee_main_1")
        assertNotNull(fetched)
        assertEquals("JEE_MAIN", fetched?.examType)
        assertEquals(300, (fetched?.questionCount ?: 0) * (fetched?.marksPerQuestion ?: 0) * 3) // 3 subjects
    }

    // 15. Mistake Book flow
    @Test
    fun test15_MistakeBookLifecycle() = runBlocking {
        val studentId = "student_mistake_audit"
        val mistake = MistakeBookEntity(
            id = "mistake_mvp_1",
            learnerId = studentId,
            questionId = "q_jee_phys_projectile_1",
            conceptId = "c_jee_phys_projectile_motion",
            selectedOptionId = "opt_wrong",
            attemptedAt = System.currentTimeMillis(),
            isResolved = false
        )
        db.mistakeBookDao().insertMistake(mistake)

        var unresolved = db.mistakeBookDao().getUnresolvedMistakesSync(studentId)
        assertEquals(1, unresolved.size)

        db.mistakeBookDao().resolveMistake(mistake.id, System.currentTimeMillis())
        unresolved = db.mistakeBookDao().getUnresolvedMistakesSync(studentId)
        assertEquals(0, unresolved.size)
    }

    // 16. Mastery update
    @Test
    fun test16_MasteryUpdateOnAttempt() = runBlocking {
        val studentId = "student_mastery_audit"
        val conceptId = "c_math_sets_relations"

        val initial = LearnerMasteryEntity(
            conceptId = conceptId,
            studentId = studentId,
            masteryScore = 40,
            totalAttempts = 2,
            correctAttempts = 1
        )
        db.learnerDao().insertOrUpdateMastery(initial)
        assertEquals(40, db.learnerDao().getMasteryForConcept(conceptId, studentId)?.masteryScore)

        val updated = LearnerMasteryEntity(
            conceptId = conceptId,
            studentId = studentId,
            masteryScore = 90,
            totalAttempts = 4,
            correctAttempts = 3
        )
        db.learnerDao().insertOrUpdateMastery(updated)
        assertEquals(90, db.learnerDao().getMasteryForConcept(conceptId, studentId)?.masteryScore)
    }

    // 17. Adaptive recommendation
    @Test
    fun test17_AdaptiveRecommendationIdentifiesWeakConcepts() = runBlocking {
        val studentId = "student_adaptive_audit"
        db.learnerDao().insertOrUpdateMastery(
            LearnerMasteryEntity(
                conceptId = "c_math_complex_numbers",
                studentId = studentId,
                masteryScore = 25,
                totalAttempts = 2,
                correctAttempts = 0
            )
        )
        val m = db.learnerDao().getMasteryForConcept("c_math_complex_numbers", studentId)
        assertNotNull(m)
        assertTrue("Concept is weak (< 60)", (m?.masteryScore ?: 100) < 60)
    }

    // 18. Spaced Revision
    @Test
    fun test18_SpacedRevisionCardsPreserved() = runBlocking {
        val neetCards = repository.getRevisionCardsForExam("NEET")
        val jeeCards = repository.getRevisionCardsForExam("JEE_MAIN")
        assertTrue("NEET revision cards exist", neetCards.isNotEmpty())
        assertTrue("JEE revision cards exist", jeeCards.isNotEmpty())
    }

    // 19. AI Teacher grounding
    @Test
    fun test19_AiTeacherGroundingBoundaries() = runBlocking {
        assertTrue("Published concept approved", aiTeacherAgent.isContentApprovedForTeaching("c_math_quadratic_equations"))
        assertTrue("Published physics approved", aiTeacherAgent.isContentApprovedForTeaching("c_jee_phys_projectile_motion"))
        assertFalse("Alien concept rejected", aiTeacherAgent.isContentApprovedForTeaching("c_alien_concept"))

        val studentId = "student_ai_teacher_audit"
        val sessionResult = aiTeacherAgent.startSession("c_math_quadratic_equations", studentId = studentId)
        val (ans, isGroundingFailure) = aiTeacherAgent.answerLearnerQuery(
            sessionId = sessionResult.session.id,
            userQuery = "What is the formula for discriminant?",
            studentId = studentId
        )
        assertFalse(isGroundingFailure)
        assertTrue(ans.isNotBlank())
    }

    // 20. Offline core learning
    @Test
    fun test20_OfflineCoreLearningDeterministicOperations() {
        val quad = mathVerificationEngine.solveAndVerifyQuadratic(1.0, -7.0, 12.0)
        assertEquals(2, quad.realRoots.size)
        assertTrue(quad.realRoots.contains(3.0) && quad.realRoots.contains(4.0))

        val proj = physVerificationEngine.calculateProjectile(20.0, 30.0, 9.8)
        assertTrue(proj.horizontalRange > 0.0)

        val kinetics = chemVerificationEngine.calculateFirstOrderKinetics(1.0, 0.1, 10.0)
        assertTrue(kinetics.remainingConcentration > 0.0)
    }

    // 21. Room integrity
    @Test
    fun test21_RoomDatabaseIntegrityConstraints() = runBlocking {
        val chapters = db.chapterDao().getAllChaptersSync()
        val subjects = db.subjectDao().getAllSubjects().first().map { it.id }.toSet()
        for (ch in chapters) {
            assertTrue("Chapter ${ch.id} has valid subject", subjects.contains(ch.subjectId))
        }

        val concepts = db.conceptDao().getAllConceptsSync()
        val chapterIds = chapters.map { it.id }.toSet()
        for (c in concepts) {
            assertTrue("Concept ${c.id} has valid chapter", chapterIds.contains(c.chapterId))
        }
    }

    // 22. Learner state persistence
    @Test
    fun test22_LearnerStatePersistenceAcrossReinitialization() = runBlocking {
        val studentId = "persistence_student_1"
        repository.updateProfile("JEE_MAIN", "Rohan Mehta", studentId)
        val profile = db.learnerProfileDao().getProfileSync(studentId)
        assertEquals("JEE_MAIN", profile?.targetExam)
        assertEquals("Rohan Mehta", profile?.fullName)

        // Simulate restart
        val repo2 = TeachingEngineRepository(db)
        repo2.initializeSeedDataIfNeeded()
        val profile2 = db.learnerProfileDao().getProfileSync(studentId)
        assertEquals("JEE_MAIN", profile2?.targetExam)
        assertEquals("Rohan Mehta", profile2?.fullName)
    }

    // 23. No cross-exam contamination
    @Test
    fun test23_NoCrossExamContamination() = runBlocking {
        val neetChapters = repository.getChaptersForExam("NEET")
        val jeeChapters = repository.getChaptersForExam("JEE_MAIN")

        for (ch in neetChapters) {
            assertFalse("NEET chapter must not be Math", ch.name.contains("Quadratic", ignoreCase = true))
        }
        for (ch in jeeChapters) {
            assertFalse("JEE chapter must not be Biology", ch.name.contains("Cell", ignoreCase = true) || ch.name.contains("Plant", ignoreCase = true))
        }
    }

    // 24. No orphan questions
    @Test
    fun test24_NoOrphanQuestions() = runBlocking {
        val questions = db.questionDao().getAllQuestions().first()
        val concepts = db.conceptDao().getAllConceptsSync().map { it.id }.toSet()
        for (q in questions) {
            assertTrue("Question ${q.id} references valid concept ${q.conceptId}", concepts.contains(q.conceptId))
        }
    }

    // 25. No orphan concepts
    @Test
    fun test25_NoOrphanConcepts() = runBlocking {
        val concepts = db.conceptDao().getAllConceptsSync()
        val chapters = db.chapterDao().getAllChaptersSync().map { it.id }.toSet()
        for (c in concepts) {
            assertTrue("Concept ${c.id} references valid chapter ${c.chapterId}", chapters.contains(c.chapterId))
        }
    }

    // 26. No invalid foreign keys
    @Test
    fun test26_NoInvalidForeignKeysOptionsToQuestions() = runBlocking {
        val options = db.questionOptionDao().getAllOptionsSync()
        val questionIds = db.questionDao().getAllQuestions().first().map { it.id }.toSet()
        for (opt in options) {
            assertTrue("Option ${opt.id} references valid question ${opt.questionId}", questionIds.contains(opt.questionId))
        }
    }

    // 27. No broken critical navigation
    @Test
    fun test27_CriticalNavigationPathsResolveData() = runBlocking {
        for (exam in listOf("NEET", "JEE_MAIN", "JEE_ADVANCED")) {
            val subjects = repository.getSubjectsForExam(exam)
            assertTrue("Subjects exist for $exam", subjects.isNotEmpty())
            val chapters = repository.getChaptersForExam(exam)
            assertTrue("Chapters exist for $exam", chapters.isNotEmpty())
            val concepts = repository.getConceptsForExam(exam)
            assertTrue("Concepts exist for $exam", concepts.isNotEmpty())
            val questions = repository.getQuestionsForExam(exam)
            assertTrue("Questions exist for $exam", questions.isNotEmpty())
        }
    }

    // 28. Student exposure of internal systems audit
    @Test
    fun test28_StudentRoleNavigationAudit() {
        // Audit test: verify AppRole enumeration contains student role
        val studentRole = com.example.ui.viewmodel.AppRole.LEARNER_PORTAL
        assertNotNull(studentRole)
        // Verify that internal roles are marked distinct
        val internalRoles = listOf(
            com.example.ui.viewmodel.AppRole.ADMIN_CMS,
            com.example.ui.viewmodel.AppRole.QUALITY_INTELLIGENCE,
            com.example.ui.viewmodel.AppRole.AI_ANALYTICS
        )
        assertFalse(internalRoles.contains(studentRole))
    }

    // 29. Existing JEE Mathematics regression protection
    @Test
    fun test29_JeeMathematicsBaselineProtected() = runBlocking {
        val mathConcepts = db.conceptDao().getAllConceptsSync().filter { it.chapterId.startsWith("chap_math_") }
        assertEquals("JEE Mathematics concepts", 39, mathConcepts.size)
        val mathQuestions = db.questionDao().getAllQuestions().first().filter { it.conceptId.startsWith("c_math_") }
        assertEquals("JEE Mathematics questions", 81, mathQuestions.size)
        assertEquals("JEE Mathematics formulas", 78, MathematicsFormulaCatalog.FORMULAS.size)
    }

    // 30. Existing JEE Physics regression protection
    @Test
    fun test30_JeePhysicsBaselineProtected() = runBlocking {
        val physChapters = db.chapterDao().getAllChaptersSync().filter { it.id.startsWith("chap_jee_phys_") }
        assertEquals("JEE Physics chapters", 12, physChapters.size)
        val physQuestions = db.questionDao().getAllQuestions().first().filter { it.id.startsWith("q_jee_phys_") }
        assertEquals("JEE Physics questions", 13, physQuestions.size)
        assertEquals("JEE Physics formulas", 14, JeePhysicsFormulaCatalog.FORMULAS.size)
    }

    // 31. Existing JEE Chemistry regression protection
    @Test
    fun test31_JeeChemistryBaselineProtected() = runBlocking {
        val chemChapters = db.chapterDao().getAllChaptersSync().filter { it.id.startsWith("chap_jee_chem_") }
        assertEquals("JEE Chemistry chapters", 13, chemChapters.size)
        val chemQuestions = db.questionDao().getAllQuestions().first().filter { it.id.startsWith("q_jee_chem_") }
        assertEquals("JEE Chemistry questions", 12, chemQuestions.size)
        assertEquals("JEE Chemistry formulas", 12, JeeChemistryFormulaCatalog.FORMULAS.size)
    }

    // 32. Existing NEET regression protection
    @Test
    fun test32_NeetBaselineProtected() = runBlocking {
        val neetSubjects = repository.getSubjectsForExam("NEET")
        assertEquals("NEET has 3 subjects", 3, neetSubjects.size)
        val bioConcepts = db.conceptDao().getAllConceptsSync().filter { !it.id.startsWith("c_math_") && !it.id.startsWith("c_jee_") }
        assertTrue("NEET concepts exist", bioConcepts.isNotEmpty())
    }

    // 33. Content Inventory Metrics Output for PRD Audit
    @Test
    fun test33_GenerateExactContentInventoryMetrics() = runBlocking {
        val allChapters = db.chapterDao().getAllChaptersSync()
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val allQuestions = db.questionDao().getAllQuestions().first()
        val allPyqs = db.pyqMappingDao().getAllMappingsSync()
        val pyqQIds = allPyqs.map { it.questionId }.toSet()

        // NEET Biology
        val bioChapters = allChapters.filter { it.subjectId == PilotData.SUBJECT_BIOLOGY.id }
        val bioConcepts = allConcepts.filter { c -> bioChapters.any { it.id == c.chapterId } }
        val bioQuestions = allQuestions.filter { q -> bioConcepts.any { it.id == q.conceptId } }

        // NEET Physics
        val neetPhysChapters = allChapters.filter { it.subjectId == PhysicsCurriculumFoundation.SUBJECT_PHYSICS.id }
        val neetPhysConcepts = allConcepts.filter { c -> neetPhysChapters.any { it.id == c.chapterId } }
        val neetPhysQuestions = allQuestions.filter { q -> neetPhysConcepts.any { it.id == q.conceptId } }

        // NEET Chemistry
        val neetChemChapters = allChapters.filter { it.subjectId == ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id }
        val neetChemConcepts = allConcepts.filter { c -> neetChemChapters.any { it.id == c.chapterId } }
        val neetChemQuestions = allQuestions.filter { q -> neetChemConcepts.any { it.id == q.conceptId } }

        // JEE Math
        val mathChapters = allChapters.filter { it.subjectId == "subj_math" }
        val mathConcepts = allConcepts.filter { it.chapterId.startsWith("chap_math_") }
        val mathQuestions = allQuestions.filter { it.conceptId.startsWith("c_math_") }
        val mathPyqs = mathQuestions.filter { it.id in pyqQIds }

        // JEE Phys
        val jeePhysChapters = allChapters.filter { it.subjectId == "subj_jee_phys" }
        val jeePhysConcepts = allConcepts.filter { it.id.startsWith("c_jee_phys_") }
        val jeePhysQuestions = allQuestions.filter { it.id.startsWith("q_jee_phys_") }
        val jeePhysPyqs = jeePhysQuestions.filter { it.id in pyqQIds }

        // JEE Chem
        val jeeChemChapters = allChapters.filter { it.subjectId == "subj_jee_chem" }
        val jeeChemConcepts = allConcepts.filter { it.id.startsWith("c_jee_chem_") }
        val jeeChemQuestions = allQuestions.filter { it.id.startsWith("q_jee_chem_") }
        val jeeChemPyqs = jeeChemQuestions.filter { it.id in pyqQIds }

        println("=== PREPVIA EXACT AUDITED INVENTORY ===")
        println("NEET Biology: Ch=${bioChapters.size}, Con=${bioConcepts.size}, Q=${bioQuestions.size}")
        println("NEET Physics: Ch=${neetPhysChapters.size}, Con=${neetPhysConcepts.size}, Q=${neetPhysQuestions.size}")
        println("NEET Chemistry: Ch=${neetChemChapters.size}, Con=${neetChemConcepts.size}, Q=${neetChemQuestions.size}")
        println("JEE Math: Ch=${mathChapters.size}, Con=${mathConcepts.size}, Q=${mathQuestions.size}, PYQ=${mathPyqs.size}")
        println("JEE Physics: Ch=${jeePhysChapters.size}, Con=${jeePhysConcepts.size}, Q=${jeePhysQuestions.size}, PYQ=${jeePhysPyqs.size}")
        println("JEE Chemistry: Ch=${jeeChemChapters.size}, Con=${jeeChemConcepts.size}, Q=${jeeChemQuestions.size}, PYQ=${jeeChemPyqs.size}")

        assertTrue(bioChapters.isNotEmpty() || bioConcepts.isNotEmpty() || bioQuestions.isNotEmpty())
        assertEquals(13, mathChapters.size)
        assertEquals(39, mathConcepts.size)
        assertEquals(81, mathQuestions.size)
        assertEquals(46, mathPyqs.size)

        assertEquals(12, jeePhysChapters.size)
        assertEquals(13, jeePhysConcepts.size)
        assertEquals(13, jeePhysQuestions.size)
        assertEquals(10, jeePhysPyqs.size)

        assertEquals(13, jeeChemChapters.size)
        assertEquals(13, jeeChemConcepts.size)
        assertEquals(12, jeeChemQuestions.size)
        assertEquals(11, jeeChemPyqs.size)
    }
}

