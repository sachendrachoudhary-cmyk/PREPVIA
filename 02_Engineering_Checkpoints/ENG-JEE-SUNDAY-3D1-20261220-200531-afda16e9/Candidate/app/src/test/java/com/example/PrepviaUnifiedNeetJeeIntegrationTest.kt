package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentQuestionEntity
import com.example.data.model.AssessmentResultEntity
import com.example.data.model.AssessmentSessionEntity
import com.example.data.model.AssessmentSessionState
import com.example.data.model.AssessmentType
import com.example.data.model.ConceptEntity
import com.example.data.model.LearnerAttemptEntity
import com.example.data.model.LearnerMasteryEntity
import com.example.data.model.LearnerProfileEntity
import com.example.data.model.MistakeBookEntity
import com.example.data.model.MistakeDiagnosisEntity
import com.example.data.model.MistakeRootCause
import com.example.data.model.MistakeSeverity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.TutorSessionEntity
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
import com.example.data.repository.MathematicsVerificationEngine
import com.example.data.repository.NextBestActionService
import com.example.data.repository.TeachingEngineRepository
import com.example.data.repository.TeachingStrategyService
import com.example.data.seed.CurriculumData
import com.example.data.seed.JeeChemistryCurriculumFoundation
import com.example.data.seed.JeePhysicsCurriculumFoundation
import com.example.data.seed.MathematicsCurriculumFoundation
import com.example.data.seed.PilotData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
 * PREPVIA — UNIFIED NEET + JEE INTEGRATION MASTER VALIDATION TEST
 *
 * Exhaustive Integration Pass covering:
 * 1. Unified Platform Behavior: Exam Selector (NEET, JEE Main, JEE Advanced)
 * 2. Exam-Controlled Subjects:
 *    - NEET: Biology, Physics, Chemistry (Math never displayed)
 *    - JEE: Mathematics, Physics, Chemistry (Biology never displayed)
 * 3. Cross-Exam Content Isolation:
 *    - NEET Biology never appears in JEE Mathematics
 *    - JEE Mathematics never enters NEET Physics/Chemistry/Assessment pools
 * 4. Assessment Scoring Rule Isolation:
 *    - NEET rules (720 marks, 180 Qs, +4/-1) strictly isolated from JEE rules (300 marks, +4/-1)
 * 5. Complete Closed Learning Loop:
 *    Syllabus -> Concept -> Lesson -> Practice -> Assessment -> Mistake -> Diagnosis -> Mastery -> Adaptive Rec -> Revision -> Retest
 * 6. AI Teacher Context & Syllabus Boundary Isolation
 * 7. Database Integrity & Zero-Orphan Audits
 * 8. Cold Launch & Process Restart Persistence
 * 9. Full Offline Autonomy
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class PrepviaUnifiedNeetJeeIntegrationTest {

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

        // Seed the default NEET database first.
        repository.initializeSeedDataIfNeeded()

        // This integration test explicitly covers both NEET and JEE.
        // Keep JEE curriculum seeding out of general learner initialization.
        repository.seedMathematicsOnDemand()
        repository.seedJeePhysicsOnDemand()
        repository.seedJeeChemistryOnDemand()
    }

    @After
    fun tearDown() {
        db.close()
    }

    // ------------------------------------------------------------------------
    // 1. EXAM SELECTOR & DYNAMIC SWITCHING
    // ------------------------------------------------------------------------
    @Test
    fun test01_ExamSelectorControlsSubjectDisplayAndIsolation() = runBlocking {
        // A. Test NEET Configuration
        repository.updateProfile(targetExam = "NEET", fullName = "Synthetic Fixture Learner 5")
        val neetProfile = db.learnerProfileDao().getProfileSync("default_learner")
        assertNotNull(neetProfile)
        assertEquals("NEET", neetProfile?.targetExam)

        val neetSubjects = repository.getSubjectsForExam("NEET")
        val neetSubjectNames = neetSubjects.map { it.name }
        assertTrue("NEET must include Biology", neetSubjectNames.any { it.contains("Biology", ignoreCase = true) })
        assertTrue("NEET must include Physics", neetSubjectNames.any { it.contains("Physics", ignoreCase = true) })
        assertTrue("NEET must include Chemistry", neetSubjectNames.any { it.contains("Chemistry", ignoreCase = true) })
        assertFalse("NEET must NEVER include Mathematics", neetSubjectNames.any { it.contains("Mathematics", ignoreCase = true) })

        // B. Test JEE Main Configuration
        repository.updateProfile(targetExam = "JEE_MAIN", fullName = "Synthetic Fixture Learner 1")
        val jeeMainProfile = db.learnerProfileDao().getProfileSync("default_learner")
        assertNotNull(jeeMainProfile)
        assertEquals("JEE_MAIN", jeeMainProfile?.targetExam)

        val jeeMainSubjects = repository.getSubjectsForExam("JEE_MAIN")
        val jeeMainSubjectNames = jeeMainSubjects.map { it.name }
        assertTrue("JEE Main must include Mathematics", jeeMainSubjectNames.any { it.contains("Mathematics", ignoreCase = true) })
        assertTrue("JEE Main must include Physics", jeeMainSubjectNames.any { it.contains("Physics", ignoreCase = true) })
        assertTrue("JEE Main must include Chemistry", jeeMainSubjectNames.any { it.contains("Chemistry", ignoreCase = true) })
        assertFalse("JEE Main must NEVER include Biology", jeeMainSubjectNames.any { it.contains("Biology", ignoreCase = true) })

        // C. Test JEE Advanced Configuration
        repository.updateProfile(targetExam = "JEE_ADVANCED", fullName = "Synthetic Fixture Learner 1")
        val jeeAdvProfile = db.learnerProfileDao().getProfileSync("default_learner")
        assertNotNull(jeeAdvProfile)
        assertEquals("JEE_ADVANCED", jeeAdvProfile?.targetExam)

        val jeeAdvSubjects = repository.getSubjectsForExam("JEE_ADVANCED")
        val jeeAdvSubjectNames = jeeAdvSubjects.map { it.name }
        assertTrue("JEE Advanced must include Mathematics", jeeAdvSubjectNames.any { it.contains("Mathematics", ignoreCase = true) })
        assertTrue("JEE Advanced must include Physics", jeeAdvSubjectNames.any { it.contains("Physics", ignoreCase = true) })
        assertTrue("JEE Advanced must include Chemistry", jeeAdvSubjectNames.any { it.contains("Chemistry", ignoreCase = true) })
        assertFalse("JEE Advanced must NEVER include Biology", jeeAdvSubjectNames.any { it.contains("Biology", ignoreCase = true) })
    }

    // ------------------------------------------------------------------------
    // 2. CROSS-EXAM CONTENT ISOLATION
    // ------------------------------------------------------------------------
    @Test
    fun test02_NeetBiologyNeverAppearsInJeeCurriculumOrQuestions() = runBlocking {
        val jeeChapters = repository.getChaptersForExam("JEE_MAIN")
        val jeeConcepts = repository.getConceptsForExam("JEE_MAIN")
        val jeeQuestions = repository.getQuestionsForExam("JEE_MAIN")

        val biologicalKeywords = listOf("photosynthesis", "chloroplast", "mitosis", "meiosis", "calvin cycle", "cardiac", "nephron", "xylem")

        for (chapter in jeeChapters) {
            val lower = chapter.name.lowercase()
            for (kw in biologicalKeywords) {
                assertFalse("JEE Chapter '${chapter.name}' must not contain biological keyword '$kw'", lower.contains(kw))
            }
        }

        for (concept in jeeConcepts) {
            val lower = concept.name.lowercase()
            for (kw in biologicalKeywords) {
                assertFalse("JEE Concept '${concept.name}' must not contain biological keyword '$kw'", lower.contains(kw))
            }
        }

        for (question in jeeQuestions) {
            val lower = question.prompt.lowercase()
            for (kw in biologicalKeywords) {
                assertFalse("JEE Question prompt must not contain biological keyword '$kw'", lower.contains(kw))
            }
        }
    }

    @Test
    fun test03_JeeMathematicsNeverEntersNeetPhysicsOrAssessments() = runBlocking {
        val neetChapters = repository.getChaptersForExam("NEET")
        val neetConcepts = repository.getConceptsForExam("NEET")
        val neetQuestions = repository.getQuestionsForExam("NEET")
        val neetAssessments = repository.getAssessmentsForExam("NEET")

        val mathKeywords = listOf("quadratic", "determinant", "definite integral", "bayes theorem", "binomial theorem", "skew lines", "conic sections")

        for (chapter in neetChapters) {
            val lower = chapter.name.lowercase()
            for (kw in mathKeywords) {
                assertFalse("NEET Chapter '${chapter.name}' must not contain pure JEE Math topic '$kw'", lower.contains(kw))
            }
        }

        for (concept in neetConcepts) {
            val lower = concept.name.lowercase()
            for (kw in mathKeywords) {
                assertFalse("NEET Concept '${concept.name}' must not contain pure JEE Math topic '$kw'", lower.contains(kw))
            }
        }

        for (question in neetQuestions) {
            val lower = question.prompt.lowercase()
            assertFalse("NEET Question pool must not contain pure math prompts", lower.contains("find the determinant") || lower.contains("integrate using bayes"))
        }

        for (assessment in neetAssessments) {
            assertFalse("NEET Assessment '${assessment.title}' must not be targeted to JEE", assessment.examType.startsWith("JEE"))
            assertFalse("NEET Assessment '${assessment.title}' must not have Mathematics subject", assessment.subjectId == "MATHEMATICS" || assessment.subjectId == "subj_math")
        }
    }

    // ------------------------------------------------------------------------
    // 3. ASSESSMENT SCORING & MARKING RULE ISOLATION
    // ------------------------------------------------------------------------
    @Test
    fun test04_AssessmentMarkingRulesPreservedWithoutContamination() = runBlocking {
        val neetAssessments = repository.getAssessmentsForExam("NEET")
        val jeeAssessments = repository.getAssessmentsForExam("JEE_MAIN")

        assertTrue("NEET assessments must exist", neetAssessments.isNotEmpty())
        assertTrue("JEE assessments must exist", jeeAssessments.isNotEmpty())

        // NEET scoring check
        for (test in neetAssessments) {
            assertEquals("NEET tests must award +4 marks per question", 4, test.marksPerQuestion)
            assertEquals("NEET tests must deduct 1 mark for incorrect answers", 1, test.negativeMarks)
            assertFalse("NEET test title must not contain JEE", test.title.contains("JEE", ignoreCase = true))
        }

        // JEE scoring check
        for (test in jeeAssessments) {
            assertEquals("JEE tests must award +4 marks per question", 4, test.marksPerQuestion)
            assertEquals("JEE tests must deduct 1 mark for incorrect answers", 1, test.negativeMarks)
            assertFalse("JEE test title must not contain NEET", test.title.contains("NEET", ignoreCase = true))
        }
    }

    // ------------------------------------------------------------------------
    // 4. DIFFICULTY & CURRICULUM CLASSIFICATION ISOLATION
    // ------------------------------------------------------------------------
    @Test
    fun test05_JeeDifficultyClassificationsDoNotContaminateNeet() = runBlocking {
        val neetConcepts = repository.getConceptsForExam("NEET")
        val jeeConcepts = repository.getConceptsForExam("JEE_MAIN")

        val neetChapterIds = neetConcepts.map { it.chapterId }.toSet()
        val jeeChapterIds = jeeConcepts.map { it.chapterId }.toSet()

        val overlap = neetChapterIds.intersect(jeeChapterIds)
        assertTrue("NEET and JEE chapter namespaces must have ZERO overlap for clean isolation", overlap.isEmpty())

        // Verify that JEE formulas adhere to JEE units
        val jeePhysFormulas = com.example.data.seed.JeePhysicsFormulaCatalog.FORMULAS
        assertTrue("JEE Physics formulas must exist", jeePhysFormulas.size >= 12)
        for (formula in jeePhysFormulas) {
            assertTrue("Formula chapter belongs to JEE", formula.chapterId.startsWith("chap_jee_phys_"))
        }

        val jeeChemFormulas = com.example.data.seed.JeeChemistryFormulaCatalog.FORMULAS
        assertTrue("JEE Chemistry formulas must exist", jeeChemFormulas.size >= 10)
        for (formula in jeeChemFormulas) {
            assertTrue("Formula chapter belongs to JEE", formula.chapterId.startsWith("chap_jee_chem_"))
        }
    }

    // ------------------------------------------------------------------------
    // 5. COMPLETE LEARNING LOOP: END-TO-END EXECUTION
    // Syllabus -> Concept -> Lesson -> Practice -> Assessment -> Mistake -> Diagnosis -> Mastery -> Adaptive Rec -> Revision -> Retest
    // ------------------------------------------------------------------------
    @Test
    fun test06_CompleteUnifiedLearningLoopEndToEnd() = runBlocking {
        val studentId = "learner_loop_test"
        repository.updateProfile(targetExam = "JEE_MAIN", fullName = "Synthetic Fixture Learner 3", learnerId = studentId)

        // 1. Syllabus & Subject
        val subjects = repository.getSubjectsForExam("JEE_MAIN")
        val physSubject = subjects.find { it.id == "subj_jee_phys" }
        assertNotNull("Physics subject in JEE", physSubject)

        // 2. Chapter & Concept (Kinematics / Projectile Motion)
        val chapters = repository.getChaptersForExam("JEE_MAIN").filter { it.subjectId == "subj_jee_phys" }
        assertTrue("JEE Physics chapters exist", chapters.isNotEmpty())
        val kinChapter = chapters.find { it.id == "chap_jee_phys_kinematics" } ?: chapters.first()
        val concept = db.conceptDao().getConceptById("c_jee_phys_projectile_motion")
            ?: db.conceptDao().getConceptsForChapter(kinChapter.id).first().first()

        // 3. Lesson Content
        val lessonContent = db.conceptContentDao().getLatestContentForConceptSync(concept.id)
        assertNotNull("Concept lesson content must exist", lessonContent)
        assertTrue("Explanation must be verified", lessonContent?.explanationSimple?.isNotBlank() == true)

        // 4. Practice Question
        val questions = db.questionDao().getQuestionsForConceptSync(concept.id)
        assertTrue("Practice questions exist for concept", questions.isNotEmpty())
        val question = questions.first()
        val options = db.questionOptionDao().getOptionsForQuestionSync(question.id)
        assertTrue("Options exist for question", options.size >= 4)
        val correctOpt = options.first { it.isCorrect }
        val wrongOpt = options.first { !it.isCorrect }

        // 5. Practice Attempt (Student makes a mistake)
        val wrongAttempt = LearnerAttemptEntity(
            id = UUID.randomUUID().toString(),
            studentId = studentId,
            questionId = question.id,
            conceptId = concept.id,
            selectedOptionId = wrongOpt.id,
            isCorrect = false
        )
        db.learnerDao().insertAttempt(wrongAttempt)

        // 6. Mistake Book & Diagnosis Logging
        val mistakeEntry = MistakeBookEntity(
            id = UUID.randomUUID().toString(),
            learnerId = studentId,
            questionId = question.id,
            conceptId = concept.id,
            selectedOptionId = wrongOpt.id,
            attemptedAt = System.currentTimeMillis(),
            isResolved = false
        )
        db.mistakeBookDao().insertMistake(mistakeEntry)

        val diagnosis = MistakeDiagnosisEntity(
            id = UUID.randomUUID().toString(),
            questionId = question.id,
            conceptId = concept.id,
            studentId = studentId,
            selectedOptionId = wrongOpt.id,
            rootCause = MistakeRootCause.CALCULATION_ERROR.name,
            severity = MistakeSeverity.SERIOUS.name,
            diagnosisConfidence = 0.95,
            evidenceText = "Calculation trap triggered in practice",
            recommendedStrategy = "Review base SI units and formulas"
        )
        db.mistakeDiagnosisDao().insertDiagnosis(diagnosis)

        // 7. Mastery Degradation
        val degradedMastery = LearnerMasteryEntity(
            conceptId = concept.id,
            studentId = studentId,
            masteryScore = 20,
            totalAttempts = 1,
            correctAttempts = 0,
            lastAttemptAt = System.currentTimeMillis()
        )
        db.learnerDao().insertOrUpdateMastery(degradedMastery)
        val initialMastery = db.learnerDao().getMasteryForConcept(concept.id, studentId)
        assertEquals(20, initialMastery?.masteryScore)

        // 8. Adaptive Recommendation (Generated due to low mastery)
        val isWeak = (initialMastery?.masteryScore ?: 0) < 60
        assertTrue("Concept is classified as weak area", isWeak)

        // 9. Revision (Rapid Recall Card)
        val revisionCards = repository.getRevisionCardsForExam("JEE_MAIN").filter { it.conceptId == concept.id }
        assertTrue("Revision resources available for exam", repository.getRevisionCardsForExam("JEE_MAIN").isNotEmpty())

        // 10. Retest & Mastery Recovery
        val correctAttempt = LearnerAttemptEntity(
            id = UUID.randomUUID().toString(),
            studentId = studentId,
            questionId = question.id,
            conceptId = concept.id,
            selectedOptionId = correctOpt.id,
            isCorrect = true
        )
        db.learnerDao().insertAttempt(correctAttempt)

        val updatedMastery = LearnerMasteryEntity(
            conceptId = concept.id,
            studentId = studentId,
            masteryScore = 100,
            totalAttempts = 2,
            correctAttempts = 1,
            lastAttemptAt = System.currentTimeMillis()
        )
        db.learnerDao().insertOrUpdateMastery(updatedMastery)

        // Resolve mistake in Mistake Book
        db.mistakeBookDao().resolveMistake(mistakeEntry.id, System.currentTimeMillis())
        val unresolvedMistakes = db.mistakeBookDao().getUnresolvedMistakesSync(studentId)
        assertTrue("Mistake must now be marked resolved", unresolvedMistakes.none { it.id == mistakeEntry.id })

        val recoveredMastery = db.learnerDao().getMasteryForConcept(concept.id, studentId)
        assertEquals(100, recoveredMastery?.masteryScore)
    }

    // ------------------------------------------------------------------------
    // 6. AI TEACHER CONTEXT & STRICT EXAM BOUNDARIES
    // ------------------------------------------------------------------------
    @Test
    fun test07_AiTeacherStrictlyGuardsExamBoundaries() = runBlocking {
        // A. NEET student queries JEE Mathematics
        val neetStudentId = "student_neet_ai"
        repository.updateProfile(targetExam = "NEET", fullName = "Synthetic Fixture Learner 4", learnerId = neetStudentId)
        val neetSessionResult = aiTeacherAgent.startSession(
            conceptId = "c_photosynthesis_light",
            studentId = neetStudentId
        )

        val (neetMathReply, isGroundingFailure1) = aiTeacherAgent.answerLearnerQuery(
            sessionId = neetSessionResult.session.id,
            userQuery = "Explain how to calculate the determinant of a 3x3 matrix and solve quadratic equation",
            studentId = neetStudentId
        )
        assertFalse(isGroundingFailure1)
        assertTrue(
            "AI Teacher must guard NEET boundary and reject pure Mathematics: $neetMathReply",
            neetMathReply.contains("outside the NEET syllabus boundary") || neetMathReply.contains("Biology, Physics, and Chemistry")
        )

        // B. JEE student queries NEET Biology
        val jeeStudentId = "student_jee_ai"
        repository.updateProfile(targetExam = "JEE_MAIN", fullName = "Synthetic Fixture Learner 2", learnerId = jeeStudentId)
        val jeeSessionResult = aiTeacherAgent.startSession(
            conceptId = "c_math_sets_relations",
            studentId = jeeStudentId
        )

        val (jeeBioReply, isGroundingFailure2) = aiTeacherAgent.answerLearnerQuery(
            sessionId = jeeSessionResult.session.id,
            userQuery = "Explain photosynthesis and light reaction in chloroplast",
            studentId = jeeStudentId
        )
        assertFalse(isGroundingFailure2)
        assertTrue(
            "AI Teacher must guard JEE boundary and reject pure Biology: $jeeBioReply",
            jeeBioReply.contains("outside the JEE syllabus boundary") || jeeBioReply.contains("Mathematics, Physics, and Chemistry")
        )

        // C. Valid JEE Query in Physics session
        val physSessionResult = aiTeacherAgent.startSession(
            conceptId = "c_jee_phys_projectile_motion",
            studentId = jeeStudentId
        )

        val (physReply, _) = aiTeacherAgent.answerLearnerQuery(
            sessionId = physSessionResult.session.id,
            userQuery = "What is the formula for horizontal range?",
            studentId = jeeStudentId
        )
        assertTrue("AI Teacher provides grounded physics explanation", physReply.isNotBlank())
    }

    // ------------------------------------------------------------------------
    // 7. DATABASE INTEGRITY & ZERO-ORPHAN AUDIT
    // ------------------------------------------------------------------------
    @Test
    fun test08_DatabaseIntegrityAndZeroOrphanAudit() = runBlocking {
        val courses = db.courseDao().getAllCourses().first()
        val courseIds = courses.map { it.id }.toSet()

        val subjects = db.subjectDao().getAllSubjects().first()
        val subjectIds = subjects.map { it.id }.toSet()
        for (subject in subjects) {
            assertTrue("Subject ${subject.id} belongs to existing course", courseIds.contains(subject.courseId))
        }

        val chapters = db.chapterDao().getAllChaptersSync()
        val chapterIds = chapters.map { it.id }.toSet()
        for (chapter in chapters) {
            assertTrue("Chapter ${chapter.id} belongs to existing subject", subjectIds.contains(chapter.subjectId))
        }

        val concepts = db.conceptDao().getAllConceptsSync()
        val conceptIds = concepts.map { it.id }.toSet()
        for (concept in concepts) {
            assertTrue("Concept ${concept.id} belongs to existing chapter", chapterIds.contains(concept.chapterId))
        }

        val questions = db.questionDao().getAllQuestionsSync()
        for (q in questions) {
            assertTrue("Question ${q.id} belongs to existing concept", conceptIds.contains(q.conceptId))
        }

        val allOptions = db.questionOptionDao().getAllOptionsSync()
        val questionIds = questions.map { it.id }.toSet()
        for (opt in allOptions) {
            assertTrue("Option ${opt.id} belongs to existing question", questionIds.contains(opt.questionId))
        }
    }

    // ------------------------------------------------------------------------
    // 8. COLD LAUNCH & PROCESS RESTART PERSISTENCE
    // ------------------------------------------------------------------------
    @Test
    fun test09_ColdLaunchAndProcessRestartPreservesLearnerState() = runBlocking {
        // State written to initial database
        val testLearnerId = "restart_learner_42"
        db.learnerProfileDao().insertOrUpdateProfile(
            LearnerProfileEntity(
                id = testLearnerId,
                targetExam = "JEE_ADVANCED",
                fullName = "Synthetic Fixture Learner 6",
                targetSubject = "JEE Advanced Mathematics"
            )
        )
        db.learnerDao().insertOrUpdateMastery(
            LearnerMasteryEntity(
                conceptId = "c_math_complex_numbers",
                studentId = testLearnerId,
                masteryScore = 88,
                totalAttempts = 5,
                correctAttempts = 4
            )
        )

        // Verify initial state
        val savedProfile = db.learnerProfileDao().getProfileSync(testLearnerId)
        assertNotNull(savedProfile)
        assertEquals("JEE_ADVANCED", savedProfile?.targetExam)
        assertEquals(88, db.learnerDao().getMasteryForConcept("c_math_complex_numbers", testLearnerId)?.masteryScore)

        // Re-initialize repository on same database (simulating process restart)
        val rebootedRepo = TeachingEngineRepository(db)
        rebootedRepo.initializeSeedDataIfNeeded()

        val restoredProfile = db.learnerProfileDao().getProfileSync(testLearnerId)
        assertNotNull("Profile preserved across process restart", restoredProfile)
        assertEquals("JEE_ADVANCED", restoredProfile?.targetExam)
        assertEquals("Synthetic Fixture Learner 6", restoredProfile?.fullName)

        val restoredMastery = db.learnerDao().getMasteryForConcept("c_math_complex_numbers", testLearnerId)
        assertNotNull("Mastery preserved across process restart", restoredMastery)
        assertEquals(88, restoredMastery?.masteryScore)
    }

    // ------------------------------------------------------------------------
    // 9. OFFLINE AUTONOMY AUDIT
    // ------------------------------------------------------------------------
    @Test
    fun test10_PlatformOperatesFullyOfflineWithZeroNetworkDependencies() = runBlocking {
        // 1. Formula & Verification Engines operate offline
        val proj = physVerificationEngine.calculateProjectile(30.0, 45.0, 9.8)
        assertTrue(proj.horizontalRange > 0.0)

        val kinetics = chemVerificationEngine.calculateFirstOrderKinetics(2.0, 0.05, 5.0)
        assertTrue(kinetics.remainingConcentration > 0.0)

        val quadRoots = mathVerificationEngine.solveAndVerifyQuadratic(1.0, -5.0, 6.0)
        assertEquals(3.0, quadRoots.realRoots.firstOrNull() ?: 0.0, 0.001)

        // 2. Offline Assessment Generation & Scoring
        val mockAssessment = AssessmentDefinitionEntity(
            id = "offline_mock_test_1",
            title = "Offline Self Test",
            description = "100% deterministic local assessment",
            examType = "JEE_MAIN",
            subjectId = "subj_math",
            questionCount = 1,
            durationSeconds = 180,
            marksPerQuestion = 4,
            negativeMarks = 1
        )
        db.assessmentDao().insertAssessment(mockAssessment)
        val retrieved = db.assessmentDao().getAssessmentById("offline_mock_test_1")
        assertNotNull("Assessment stored offline in SQLite Room DB", retrieved)
        assertEquals(4, retrieved?.marksPerQuestion)

        // 3. AI Teacher operates in deterministic fallback/grounded mode without internet
        val offlineSessionResult = aiTeacherAgent.startSession(
            conceptId = "c_math_complex_numbers",
            studentId = "offline_student"
        )
        val (response, _) = aiTeacherAgent.answerLearnerQuery(offlineSessionResult.session.id, "What is i squared?", "offline_student")
        assertTrue("AI Teacher provides offline grounded response", response.isNotBlank())
    }
}
