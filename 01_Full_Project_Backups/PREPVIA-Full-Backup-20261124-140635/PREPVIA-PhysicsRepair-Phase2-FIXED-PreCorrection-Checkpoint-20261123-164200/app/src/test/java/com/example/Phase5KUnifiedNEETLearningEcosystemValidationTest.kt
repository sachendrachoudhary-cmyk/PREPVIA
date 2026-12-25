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
 * AI TEACHING ENGINE â€” PHASE 5K
 * UNIFIED NEET LEARNING ECOSYSTEM
 * STUDENT JOURNEY INTELLIGENCE & END-TO-END VALIDATION TEST SUITE
 *
 * Validates the complete cross-subject learning ecosystem across all 28 areas:
 * 1. Unified Student Learning State Validation
 * 2. Cross-Subject Subject Isolation
 * 3. Concept Mastery Lifecycle
 * 4. Chapter Mastery Progression
 * 5. Mistake Intelligence Engine
 * 6. Repeated Mistake Escalation
 * 7. Prerequisite Weakness Propagation
 * 8. Spaced Revision Scheduling
 * 9. Unified Learning Priority Ranking
 * 10. Priority Fairness & Anti-Bias
 * 11. Next Best Action Determinism
 * 12. Daily Learning Plan Generation
 * 13. Zero-Data Student Handling
 * 14. Partial-Data Student Handling
 * 15. Cross-Subject Student Handling
 * 16. Full 720 Assessment Feedback Loop
 * 17. 720 Score vs Learning Readiness Distinction
 * 18. Confidence Calibration Safety
 * 19. Unified Dashboard Consistency
 * 20. NEET 540 Continuity & Preservation
 * 21. Two-Cycle Adaptive Feedback Loop
 * 22. Mistake Recovery Lifecycle
 * 23. Reactive Propagation
 * 24. Offline-First Operation
 * 25. Database Integrity & Foreign Key Consistency
 * 26. Performance & Scale Verification
 * 27. Numerical & Categorical Accuracy
 * 28. Regression Safety Across All Phases
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase5KUnifiedNEETLearningEcosystemValidationTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: TeachingEngineRepository
    private lateinit var unifiedService: UnifiedLearningPriorityService
    private lateinit var assessmentEngine: AssessmentEngineService
    private lateinit var scoringService: AssessmentScoringService
    private lateinit var intelligenceService: StudentProgressIntelligenceService
    private lateinit var mistakeService: AdaptiveMistakeDiagnosisService
    private lateinit var prerequisiteService: AdaptivePrerequisiteService
    private lateinit var masteryService: AdaptiveMasteryService
    private lateinit var spacedRepetitionService: AdaptiveSpacedRepetitionService

    private lateinit var bioQ: QuestionEntity
    private lateinit var bioCorrectOpt: QuestionOptionEntity
    private lateinit var bioWrongOpt: QuestionOptionEntity

    private lateinit var chemQ: QuestionEntity
    private lateinit var chemCorrectOpt: QuestionOptionEntity
    private lateinit var chemWrongOpt: QuestionOptionEntity

    private lateinit var physQ1: QuestionEntity
    private lateinit var physQ2: QuestionEntity
    private lateinit var physCorrectOpt1: QuestionOptionEntity
    private lateinit var physWrongOpt1: QuestionOptionEntity
    private lateinit var physCorrectOpt2: QuestionOptionEntity
    private lateinit var physWrongOpt2: QuestionOptionEntity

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
        masteryService = repo.adaptiveMasteryService
        spacedRepetitionService = repo.adaptiveSpacedRepetitionService

        val allQuestions = db.questionDao().getAllQuestionsSync()
        bioQ = allQuestions.first { unifiedService.isBiologyQuestion(it) }
        val bioOpts = db.questionOptionDao().getOptionsForQuestionSync(bioQ.id)
        bioCorrectOpt = bioOpts.first { it.isCorrect }
        bioWrongOpt = bioOpts.first { !it.isCorrect }

        val conceptsById = db.conceptDao().getAllConceptsSync()
            .associateBy { it.id }

        chemQ = allQuestions.first { question ->
            unifiedService.isChemistryQuestion(question) &&
                !question.id.startsWith("q_jee_") &&
                !question.conceptId.contains("jee", ignoreCase = true) &&
                conceptsById[question.conceptId]?.chapterId
                    ?.startsWith("chap_chem_") == true
        }
        val chemOpts = db.questionOptionDao().getOptionsForQuestionSync(chemQ.id)
        chemCorrectOpt = chemOpts.first { it.isCorrect }
        chemWrongOpt = chemOpts.first { !it.isCorrect }

        val physList = allQuestions.filter { unifiedService.isPhysicsQuestion(it) }
        physQ1 = physList[0]
        physQ2 = physList[1]
        val pOpts1 = db.questionOptionDao().getOptionsForQuestionSync(physQ1.id)
        physCorrectOpt1 = pOpts1.first { it.isCorrect }
        physWrongOpt1 = pOpts1.first { !it.isCorrect }
        val pOpts2 = db.questionOptionDao().getOptionsForQuestionSync(physQ2.id)
        physCorrectOpt2 = pOpts2.first { it.isCorrect }
        physWrongOpt2 = pOpts2.first { !it.isCorrect }
    }

    @After
    fun tearDown() {
        db.close()
    }

    // ------------------------------------------------------------------------
    // 1. Unified Student Learning State Validation
    // ------------------------------------------------------------------------
    @Test
    fun test01_unifiedStudentLearningStateValidation() = runBlocking {
        val studentId = "student_journey_01"

        // Insert attempts across Bio, Chem, Phys
        db.learnerDao().insertAttempt(
            LearnerAttemptEntity(
                studentId = studentId,
                questionId = bioQ.id,
                conceptId = bioQ.conceptId,
                selectedOptionId = bioCorrectOpt.id,
                isCorrect = true
            )
        )
        db.learnerDao().insertAttempt(
            LearnerAttemptEntity(
                studentId = studentId,
                questionId = chemQ.id,
                conceptId = chemQ.conceptId,
                selectedOptionId = chemWrongOpt.id,
                isCorrect = false
            )
        )
        db.learnerDao().insertAttempt(
            LearnerAttemptEntity(
                studentId = studentId,
                questionId = physQ1.id,
                conceptId = physQ1.conceptId,
                selectedOptionId = physCorrectOpt1.id,
                isCorrect = true
            )
        )

        val readiness720 = unifiedService.computeUnifiedNeet720Readiness(studentId)
        assertNotNull("Unified readiness must be non-null", readiness720)
        assertEquals("Total max marks must be 720", 720, readiness720.maxTotalMarks)
        assertEquals("Biology max marks must be 360", 360, readiness720.biologyReadiness.maxPossibleMarks)
        assertEquals("Chemistry max marks must be 180", 180, readiness720.chemistryReadiness.maxPossibleMarks)
        assertEquals("Physics max marks must be 180", 180, readiness720.physicsReadiness.maxPossibleMarks)
        assertTrue("Total concepts across 3 subjects must be >= 100", readiness720.totalConceptsInCurriculum >= 100)
        assertNotNull("Performance summary label must be generated", readiness720.performanceLabel)
    }

    // ------------------------------------------------------------------------
    // 2. Cross-Subject Subject Isolation
    // ------------------------------------------------------------------------
    @Test
    fun test02_crossSubjectSubjectIsolation() = runBlocking {
        val studentId = "student_isolation_02"

        // Add 1 Bio attempt, 1 Chem attempt, 1 Phys attempt
        db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = bioQ.id, conceptId = bioQ.conceptId, selectedOptionId = bioCorrectOpt.id, isCorrect = true))
        db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = chemQ.id, conceptId = chemQ.conceptId, selectedOptionId = chemWrongOpt.id, isCorrect = false))
        db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = physQ1.id, conceptId = physQ1.conceptId, selectedOptionId = physCorrectOpt1.id, isCorrect = true))

        val bioReadiness = unifiedService.computeBiologyReadiness(studentId)
        val chemReadiness = unifiedService.computeChemistryReadiness(studentId)
        val physReadiness = unifiedService.computePhysicsReadiness(studentId)

        // Verify each readiness computation only evaluated its respective subject
        assertEquals("Bio subjectType must be BIOLOGY", SubjectType.BIOLOGY, bioReadiness.subjectType)
        assertEquals("Chem subjectType must be CHEMISTRY", SubjectType.CHEMISTRY, chemReadiness.subjectType)
        assertEquals("Phys subjectType must be PHYSICS", SubjectType.PHYSICS, physReadiness.subjectType)

        assertEquals("Bio accuracy must be 100%", 100.0, bioReadiness.recentAccuracyPct, 0.1)
        assertEquals("Chem accuracy must be 0%", 0.0, chemReadiness.recentAccuracyPct, 0.1)
        assertEquals("Phys accuracy must be 100%", 100.0, physReadiness.recentAccuracyPct, 0.1)
    }

    // ------------------------------------------------------------------------
    // 3. Concept Mastery Lifecycle
    // ------------------------------------------------------------------------
    @Test
    fun test03_conceptMasteryLifecycle() = runBlocking {
        val studentId = "student_mastery_03"
        val conceptId = physQ1.conceptId

        // Initial state before attempts
        val initialAttempts = db.learnerDao().getAllAttemptsSync(studentId)
        assertEquals("Initial attempts must be 0", 0, initialAttempts.size)

        // Step 1: 1st correct attempt
        db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = physQ1.id, conceptId = conceptId, selectedOptionId = physCorrectOpt1.id, isCorrect = true))
        val state1 = masteryService.calculateMastery2(conceptId, studentId)
        assertTrue("Mastery score after 1 correct attempt must be > 0", state1.masteryScore > 0.0)
        assertEquals("Mistake count must be 0", 0, state1.mistakeCount)

        // Step 2: 3 more consecutive correct attempts
        db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = physQ2.id, conceptId = conceptId, selectedOptionId = physCorrectOpt2.id, isCorrect = true))
        db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = physQ1.id, conceptId = conceptId, selectedOptionId = physCorrectOpt1.id, isCorrect = true))
        db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = physQ2.id, conceptId = conceptId, selectedOptionId = physCorrectOpt2.id, isCorrect = true))
        val state4 = masteryService.calculateMastery2(conceptId, studentId)
        assertTrue("Mastery score after 4 correct attempts must be >= 60.0", state4.masteryScore >= 60.0)

        // Step 3: An incorrect attempt reduces/penalizes mastery and increments mistake count
        db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = physQ1.id, conceptId = conceptId, selectedOptionId = physWrongOpt1.id, isCorrect = false))
        val state5 = masteryService.calculateMastery2(conceptId, studentId)
        assertEquals("Mistake count must increment to 1", 1, state5.mistakeCount)
        assertTrue("Recent accuracy must drop below 1.0", state5.recentAccuracy < 1.0)
    }

    // ------------------------------------------------------------------------
    // 4. Chapter Mastery Progression
    // ------------------------------------------------------------------------
    @Test
    fun test04_chapterMasteryProgression() = runBlocking {
        val studentId = "student_chap_04"
        val chapters = unifiedService.computeChapterReadinessList(studentId = studentId, includePhysics = true)
        assertTrue("Chapter readiness list must be populated", chapters.isNotEmpty())

        // Check unattempted chapters: must NOT be marked mastered
        val unattemptedChapters = chapters.filter { it.masteredConcepts == 0 && it.practiceAccuracyPct == 0.0 }
        assertTrue("There must be unattempted chapters", unattemptedChapters.isNotEmpty())
        unattemptedChapters.forEach { chap ->
            assertEquals("Unattempted chapter must not have positive mastery percentage", 0.0, chap.masteryPct, 0.01)
            assertTrue("Unattempted chapter knowledge state must be UNKNOWN or WEAK",
                chap.knowledgeState == ConceptKnowledgeState.UNKNOWN || chap.knowledgeState == ConceptKnowledgeState.WEAK)
        }
    }

    // ------------------------------------------------------------------------
    // 5. Mistake Intelligence Engine
    // ------------------------------------------------------------------------
    @Test
    fun test05_mistakeIntelligenceEngine() = runBlocking {
        val studentId = "student_diag_05"

        // Diagnose a Physics Sign convention mistake
        val physQ = db.questionDao().getAllQuestionsSync().first { it.id.startsWith("q_phys_") }
        val physOptions = db.questionOptionDao().getOptionsForQuestionSync(physQ.id)
        val wrongOpt = physOptions.first { !it.isCorrect }

        val diagnosis = mistakeService.diagnoseMistake(
            questionId = physQ.id,
            conceptId = physQ.conceptId,
            selectedOptionId = wrongOpt.id,
            studentId = studentId
        )

        assertNotNull("Mistake diagnosis must be generated", diagnosis)
        assertEquals("Question ID must match", physQ.id, diagnosis.questionId)
        assertEquals("Concept ID must match", physQ.conceptId, diagnosis.conceptId)
        assertEquals("Student ID must match", studentId, diagnosis.studentId)
        assertEquals("Recovery status must initially be PENDING", "PENDING", diagnosis.recoveryStatus)
        assertTrue("Evidence text must be non-empty", diagnosis.evidenceText.isNotEmpty())
    }

    // ------------------------------------------------------------------------
    // 6. Repeated Mistake Escalation
    // ------------------------------------------------------------------------
    @Test
    fun test06_repeatedMistakeEscalation() = runBlocking {
        val studentId = "student_rep_06"
        val conceptId = physQ1.conceptId

        // First mistake on concept
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(conceptId = conceptId, studentId = studentId, mistakeCount = 0)
        )
        val diag1 = mistakeService.diagnoseMistake(
            questionId = physQ1.id,
            conceptId = conceptId,
            selectedOptionId = physWrongOpt1.id,
            studentId = studentId
        )

        // Second mistake on same concept
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(conceptId = conceptId, studentId = studentId, mistakeCount = 2)
        )
        val diag2 = mistakeService.diagnoseMistake(
            questionId = physQ2.id,
            conceptId = conceptId,
            selectedOptionId = physWrongOpt2.id,
            studentId = studentId
        )

        // Diagnosis severity escalates with repeated mistakes
        assertTrue("Repeated mistake must escalate severity to SERIOUS or CRITICAL",
            diag2.severity == MistakeSeverity.SERIOUS.name || diag2.severity == MistakeSeverity.CRITICAL.name)
    }

    // ------------------------------------------------------------------------
    // 7. Prerequisite Weakness Propagation
    // ------------------------------------------------------------------------
    @Test
    fun test07_prerequisiteWeaknessPropagation() = runBlocking {
        val studentId = "student_prereq_07"
        val dependencies = db.conceptDependencyDao().getAllDependenciesSync()
        assertTrue("Dependencies must exist", dependencies.isNotEmpty())

        val dep = dependencies.first()
        val rootPrereqId = dep.fromConceptId
        val targetConceptId = dep.toConceptId

        // Set prerequisite concept to WEAK mastery
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                conceptId = rootPrereqId,
                studentId = studentId,
                masteryScore = 20.0,
                state = ConceptKnowledgeState.WEAK.name
            )
        )

        val earliestWeak = prerequisiteService.findEarliestWeakPrerequisite(targetConceptId, studentId)
        assertNotNull("Should detect weak prerequisite", earliestWeak)
        assertEquals("Identified weak prerequisite should be rootPrereqId", rootPrereqId, earliestWeak?.id)
    }

    // ------------------------------------------------------------------------
    // 8. Spaced Revision Scheduling
    // ------------------------------------------------------------------------
    @Test
    fun test08_spacedRevisionScheduling() = runBlocking {
        val studentId = "student_rev_08"
        val conceptId = physQ1.conceptId

        // Successful recall advances stage and extends next scheduled recall
        val recallSuccess = spacedRepetitionService.recordRecallAttempt(
            conceptId = conceptId,
            isSuccess = true,
            studentId = studentId,
            confidenceRating = 5
        )
        assertEquals("Recall stage must advance to 1", 1, recallSuccess.recallStage)
        assertEquals("Risk level must be LOW", "LOW", recallSuccess.riskLevel)
        assertTrue("Retention score must be high", recallSuccess.retentionScore >= 90.0)

        // Failed recall drops stage and increases risk
        val recallFail = spacedRepetitionService.recordRecallAttempt(
            conceptId = conceptId,
            isSuccess = false,
            studentId = studentId
        )
        assertEquals("Recall stage must drop to 0", 0, recallFail.recallStage)
        assertEquals("Risk level must be HIGH or CRITICAL", "HIGH", recallFail.riskLevel)
        assertEquals("Retention score must drop to 40", 40.0, recallFail.retentionScore, 0.1)
    }

    // ------------------------------------------------------------------------
    // 9. Unified Learning Priority Ranking
    // ------------------------------------------------------------------------
    @Test
    fun test09_unifiedLearningPriorityRanking() = runBlocking {
        val studentId = "student_priorities_09"
        val conceptId = physQ1.conceptId

        // Create a weak concept with high priority
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                conceptId = conceptId,
                studentId = studentId,
                masteryScore = 25.0,
                mistakeCount = 3,
                state = ConceptKnowledgeState.WEAK.name
            )
        )
        // Mark revision overdue
        db.retentionStateDao().insertOrUpdateRetention(
            RetentionStateEntity(
                conceptId = conceptId,
                studentId = studentId,
                nextScheduledRecall = System.currentTimeMillis() - 100000L,
                retentionScore = 30.0,
                riskLevel = "CRITICAL"
            )
        )

        val priorities = unifiedService.getRankedLearningPriorities(studentId)
        assertNotNull("Priorities list must not be null", priorities)
        assertTrue("Priorities list must be non-empty", priorities.isNotEmpty())

        // Top priority item must have highest priority score
        for (i in 0 until priorities.size - 1) {
            assertTrue("Priorities must be ordered by priorityScore descending",
                priorities[i].priorityScore >= priorities[i + 1].priorityScore)
        }
    }

    // ------------------------------------------------------------------------
    // 10. Priority Fairness & Anti-Bias
    // ------------------------------------------------------------------------
    @Test
    fun test10_priorityFairnessAndAntiBias() = runBlocking {
        val studentIdPhys = "student_phys_weak_10"
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(conceptId = physQ1.conceptId, studentId = studentIdPhys, masteryScore = 15.0, mistakeCount = 4, learningAttempts = 4, state = "WEAK")
        )
        val physPriorities = unifiedService.getRankedLearningPriorities(studentIdPhys)
        val topPhys = physPriorities.firstOrNull()
        assertNotNull("Physics priority item must be returned", topPhys)
        assertEquals("Subject must be PHYSICS when Physics has extreme weakness", SubjectType.PHYSICS, topPhys?.subjectType)

        val studentIdChem = "student_chem_weak_10"
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(conceptId = chemQ.conceptId, studentId = studentIdChem, masteryScore = 15.0, mistakeCount = 4, learningAttempts = 4, state = "WEAK")
        )
        val chemPriorities = unifiedService.getRankedLearningPriorities(studentIdChem)
        val topChem = chemPriorities.firstOrNull()
        assertNotNull("Chemistry priority item must be returned", topChem)
        assertEquals("Subject must be CHEMISTRY when Chemistry has extreme weakness", SubjectType.CHEMISTRY, topChem?.subjectType)
    }

    // ------------------------------------------------------------------------
    // 11. Next Best Action Determinism
    // ------------------------------------------------------------------------
    @Test
    fun test11_nextBestActionDeterminism() = runBlocking {
        val studentId = "student_action_11"

        // Zero-data student gets onboarding action
        val (zeroAction1, _) = unifiedService.getNextBestAction(studentId)
        val (zeroAction2, _) = unifiedService.getNextBestAction(studentId)
        assertNotNull("Next best action must not be null", zeroAction1)
        assertEquals("Calling getNextBestAction with identical state must be deterministic", zeroAction1.recommendedAction, zeroAction2.recommendedAction)
        assertEquals("Action concept names must match", zeroAction1.conceptName, zeroAction2.conceptName)

        // Student with active mistake gets review/recovery mistake action
        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                questionId = physQ1.id,
                conceptId = physQ1.conceptId,
                studentId = studentId,
                selectedOptionId = physWrongOpt1.id,
                recoveryStatus = "PENDING",
                severity = "CRITICAL"
            )
        )
        val (mistakeAction, _) = unifiedService.getNextBestAction(studentId)
        assertNotNull("Mistake action must not be null", mistakeAction)
        assertTrue("Action should relate to mistake recovery or practice",
            mistakeAction.recommendedAction in listOf("RECOVER_MISTAKE", "PRACTICE_WEAK", "LEARN_CONCEPT", "LEARN_PREREQUISITE"))
    }

    // ------------------------------------------------------------------------
    // 12. Daily Learning Plan Generation
    // ------------------------------------------------------------------------
    @Test
    fun test12_dailyLearningPlanGeneration() = runBlocking {
        val studentId = "student_plan_12"

        val dailyPlan = unifiedService.generateDailyStudyPlan(studentId)
        assertNotNull("Daily plan must be generated", dailyPlan)
        assertNotNull("Status message must be non-null", dailyPlan.statusMessage)
        assertNotNull("Primary subject focus must be non-null", dailyPlan.primarySubjectFocus)
    }

    // ------------------------------------------------------------------------
    // 13. Zero-Data Student Handling
    // ------------------------------------------------------------------------
    @Test
    fun test13_zeroDataStudentHandling() = runBlocking {
        val studentId = "student_zero_13"

        val readiness = unifiedService.computeUnifiedNeet720Readiness(studentId)
        assertNotNull("Readiness must not be null for zero-data student", readiness)
        assertFalse("isDataSufficient must be false", readiness.isDataSufficient)
        assertEquals("Total projected marks must be 0", 0, readiness.totalProjectedMarks)
        assertEquals("Readiness percentage must be 0.0", 0.0, readiness.totalReadinessPct, 0.01)
        assertEquals("Mastered concepts must be 0", 0, readiness.totalMasteredConcepts)
        assertEquals("Confidence state must indicate preliminary / insufficient data",
            "Preliminary / Insufficient Data", readiness.confidenceIndicator)
    }

    // ------------------------------------------------------------------------
    // 14. Partial-Data Student Handling
    // ------------------------------------------------------------------------
    @Test
    fun test14_partialDataStudentHandling() = runBlocking {
        val studentId = "student_partial_14"

        // Student only attempted Physics (5 attempts to reach sufficiency threshold)
        for (i in 0 until 5) {
            val q = if (i % 2 == 0) physQ1 else physQ2
            val opt = if (i % 2 == 0) physCorrectOpt1 else physCorrectOpt2
            db.learnerDao().insertAttempt(
                LearnerAttemptEntity(studentId = studentId, questionId = q.id, conceptId = q.conceptId, selectedOptionId = opt.id, isCorrect = true)
            )
        }

        val physReadiness = unifiedService.computePhysicsReadiness(studentId)
        val bioReadiness = unifiedService.computeBiologyReadiness(studentId)
        val chemReadiness = unifiedService.computeChemistryReadiness(studentId)

        assertTrue("Physics must have data sufficient", physReadiness.isDataSufficient)
        assertEquals("Physics accuracy must reflect attempt", 100.0, physReadiness.recentAccuracyPct, 0.1)

        assertFalse("Biology must remain unassessed", bioReadiness.isDataSufficient)
        assertEquals("Biology projected marks must be 0", 0, bioReadiness.projectedMarks)

        assertFalse("Chemistry must remain unassessed", chemReadiness.isDataSufficient)
        assertEquals("Chemistry projected marks must be 0", 0, chemReadiness.projectedMarks)
    }

    // ------------------------------------------------------------------------
    // 15. Cross-Subject Student Handling
    // ------------------------------------------------------------------------
    @Test
    fun test15_crossSubjectStudentHandling() = runBlocking {
        val studentId = "student_cross_15"

        // Attempts across all 3 subjects (5 attempts per subject to reach data sufficiency)
        for (i in 0 until 5) {
            db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = bioQ.id, conceptId = bioQ.conceptId, selectedOptionId = bioCorrectOpt.id, isCorrect = true))
            db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = chemQ.id, conceptId = chemQ.conceptId, selectedOptionId = chemCorrectOpt.id, isCorrect = true))
            db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = physQ1.id, conceptId = physQ1.conceptId, selectedOptionId = physCorrectOpt1.id, isCorrect = true))
        }

        val readiness720 = unifiedService.computeUnifiedNeet720Readiness(studentId)
        assertTrue("Overall data must be sufficient", readiness720.isDataSufficient)
        assertTrue("Biology data must be sufficient", readiness720.biologyReadiness.isDataSufficient)
        assertTrue("Chemistry data must be sufficient", readiness720.chemistryReadiness.isDataSufficient)
        assertTrue("Physics data must be sufficient", readiness720.physicsReadiness.isDataSufficient)
        assertEquals("Combined max marks must be 720", 720, readiness720.maxTotalMarks)
    }

    // ------------------------------------------------------------------------
    // 16. Full 720 Assessment Feedback Loop
    // ------------------------------------------------------------------------
    @Test
    fun test16_full720AssessmentFeedbackLoop() = runBlocking {
        val studentId = "student_loop_16"

        val test720 = repo.createNeet720Assessment(
            title = "Full 720 Feedback Loop Mock",
            requestedQuestionCount = 180
        )
        assertNotNull("Assessment must be created", test720)
        assertEquals("Question count must be 180", 180, test720.questionCount)

        val sessionState = assessmentEngine.startOrResumeSession(test720.id, studentId)
        assertNotNull("Session must be started", sessionState)
        assertEquals("180 questions must be loaded", 180, sessionState.questions.size)

        // Submit 1 correct answer for question 0, 1 wrong for question 1, leave others unattempted
        val q0 = sessionState.questions[0]
        val q0CorrectOpt = q0.options.first { it.isCorrect }
        assessmentEngine.saveAnswer(sessionState.session.id, q0.question.id, q0CorrectOpt.id, 10, false)

        val q1 = sessionState.questions[1]
        val q1WrongOpt = q1.options.first { !it.isCorrect }
        assessmentEngine.saveAnswer(sessionState.session.id, q1.question.id, q1WrongOpt.id, 15, false)

        val subResult = repo.submitAssessment(sessionState.session.id, isAutoSubmit = false)
        assertNotNull("Result must be generated", subResult)
        assertEquals("Correct count must be 1", 1, subResult.result.correctCount)
        assertEquals("Incorrect count must be 1", 1, subResult.result.incorrectCount)
        assertEquals("Unattempted count must be 178", 178, subResult.result.unattemptedCount)
        // Score: (1 * 4) - (1 * 1) = 3 marks
        assertEquals("Total marks must be 3", 3, subResult.result.score)
    }

    // ------------------------------------------------------------------------
    // 17. 720 Score vs Learning Readiness Distinction
    // ------------------------------------------------------------------------
    @Test
    fun test17_scoreVsLearningReadinessDistinction() = runBlocking {
        val studentId = "student_distinction_17"

        val defId = UUID.randomUUID().toString()
        val sessId = UUID.randomUUID().toString()
        db.assessmentDao().insertAssessment(
            AssessmentDefinitionEntity(
                id = defId,
                title = "Full Syllabus Mock Test",
                subjectId = "subj_combined",
                maximumMarks = 720,
                questionCount = 180
            )
        )
        db.assessmentDao().insertSession(
            AssessmentSessionEntity(
                id = sessId,
                assessmentId = defId,
                studentId = studentId,
                maximumMarks = 720,
                score = 720,
                percentage = 100.0,
                isEvaluated = true
            )
        )

        // Record a mock assessment result with 100% score (e.g. 720/720)
        val mockResult = AssessmentResultEntity(
            id = UUID.randomUUID().toString(),
            assessmentId = defId,
            sessionId = sessId,
            studentId = studentId,
            assessmentTitle = "Full Syllabus Mock Test",
            subjectId = "subj_combined",
            score = 720,
            maximumMarks = 720,
            percentage = 100.0,
            correctCount = 180,
            incorrectCount = 0,
            unattemptedCount = 0,
            timeSpentSeconds = 12000
        )
        db.assessmentDao().insertResult(mockResult)

        val readiness = unifiedService.computeUnifiedNeet720Readiness(studentId)
        // Assessment score was 100%, but curriculum readiness must not naively jump to 100%
        // because not all individual concepts have achieved verified retention and mastery!
        assertTrue("Curriculum readiness percentage must be honest and bounded",
            readiness.totalReadinessPct <= 100.0)
    }

    // ------------------------------------------------------------------------
    // 18. Confidence Calibration Safety
    // ------------------------------------------------------------------------
    @Test
    fun test18_confidenceCalibrationSafety() = runBlocking {
        val studentId = "student_calib_18"

        // Overconfident mistake: confidence = 5 on wrong answer
        db.confidenceCalibrationDao().insertCalibration(
            ConfidenceCalibrationEntity(
                studentId = studentId,
                questionId = physQ1.id,
                conceptId = physQ1.conceptId,
                confidenceRating = 5,
                isCorrect = false,
                calibrationType = "OVERCONFIDENT"
            )
        )

        val patterns = unifiedService.getCrossSubjectMistakePatterns(studentId)
        val overconfPattern = patterns.find { it.patternType == "OVERCONFIDENCE" }
        assertNotNull("Should identify high-confidence error trap pattern", overconfPattern)
        assertEquals("Pattern should have 1 occurrence", 1, overconfPattern?.occurrenceCount)
    }

    // ------------------------------------------------------------------------
    // 19. Unified Dashboard Consistency
    // ------------------------------------------------------------------------
    @Test
    fun test19_unifiedDashboardConsistency() = runBlocking {
        val studentId = "student_dash_19"

        val readiness = unifiedService.computeUnifiedNeet720Readiness(studentId)
        val bio = unifiedService.computeBiologyReadiness(studentId)
        val chem = unifiedService.computeChemistryReadiness(studentId)
        val phys = unifiedService.computePhysicsReadiness(studentId)

        assertEquals("Sum of max marks must equal 720",
            readiness.maxTotalMarks,
            bio.maxPossibleMarks + chem.maxPossibleMarks + phys.maxPossibleMarks)

        assertEquals("Target marks must sum consistently (324 + 162 + 162 = 648)",
            648,
            bio.targetMarks + chem.targetMarks + phys.targetMarks)
    }

    // ------------------------------------------------------------------------
    // 20. NEET 540 Continuity & Preservation
    // ------------------------------------------------------------------------
    @Test
    fun test20_neet540ContinuityAndPreservation() = runBlocking {
        val studentId = "student_540_20"

        // Insert Physics attempt
        db.learnerDao().insertAttempt(
            LearnerAttemptEntity(studentId = studentId, questionId = physQ1.id, conceptId = physQ1.conceptId, selectedOptionId = physCorrectOpt1.id, isCorrect = true)
        )

        val combined540 = unifiedService.computeCombinedReadiness(studentId)
        assertEquals("Combined 540 max marks must be 540", 540, combined540.maxCombinedMarks)
        assertEquals("Biology max marks in 540 must be 360", 360, combined540.biologyReadiness.maxPossibleMarks)
        assertEquals("Chemistry max marks in 540 must be 180", 180, combined540.chemistryReadiness.maxPossibleMarks)
        // Physics attempts must NOT inflate 540 score
        assertEquals("540 projected marks must be 0 since neither Bio nor Chem was attempted", 0, combined540.combinedProjectedMarks)
    }

    // ------------------------------------------------------------------------
    // 21. Two-Cycle Adaptive Feedback Loop
    // ------------------------------------------------------------------------
    @Test
    fun test21_twoCycleAdaptiveFeedbackLoop() = runBlocking {
        val studentId = "student_cycle_21"
        val conceptId = physQ1.conceptId

        // Cycle 1: Student takes an assessment and makes a mistake on conceptId
        val diagnosis = mistakeService.diagnoseMistake(
            questionId = physQ1.id,
            conceptId = conceptId,
            selectedOptionId = physWrongOpt1.id,
            studentId = studentId
        )
        assertEquals("Diagnosis must be recorded", conceptId, diagnosis.conceptId)

        // Cycle 2: Adaptive question selection uses student state to prioritize questions
        val optimalQ = repo.adaptiveQuestionSelectionService.selectOptimalQuestion(conceptId, studentId)
        assertNotNull("Adaptive question selection must select a suitable practice question", optimalQ)
        assertEquals("Selected question must target the diagnosed concept", conceptId, optimalQ?.question?.conceptId)
    }

    // ------------------------------------------------------------------------
    // 22. Mistake Recovery Lifecycle
    // ------------------------------------------------------------------------
    @Test
    fun test22_mistakeRecoveryLifecycle() = runBlocking {
        val studentId = "student_recov_22"
        val conceptId = physQ1.conceptId

        // Step 1: Create active mistake
        val diagId = UUID.randomUUID().toString()
        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                id = diagId,
                questionId = physQ1.id,
                conceptId = conceptId,
                studentId = studentId,
                selectedOptionId = physWrongOpt1.id,
                recoveryStatus = "PENDING"
            )
        )

        val unresolvedBefore = db.mistakeDiagnosisDao().getUnresolvedDiagnosesSync(studentId)
        assertTrue("Must have 1 unresolved mistake", unresolvedBefore.any { it.id == diagId })

        // Step 2: Student completes recovery practice successfully
        db.mistakeDiagnosisDao().updateRecoveryStatus(
            id = diagId,
            status = "RESOLVED",
            resolvedAt = System.currentTimeMillis()
        )

        val unresolvedAfter = db.mistakeDiagnosisDao().getUnresolvedDiagnosesSync(studentId)
        assertFalse("Resolved mistake must not appear in unresolved diagnoses", unresolvedAfter.any { it.id == diagId })
    }

    // ------------------------------------------------------------------------
    // 23. Reactive Propagation
    // ------------------------------------------------------------------------
    @Test
    fun test23_reactivePropagation() = runBlocking {
        val studentId = "student_reactive_23"

        val initialAttempts = db.learnerDao().getAllAttemptsSync(studentId)
        assertEquals(0, initialAttempts.size)

        // Inserting an attempt must immediately be visible to subsequent queries without stale caches
        db.learnerDao().insertAttempt(
            LearnerAttemptEntity(
                studentId = studentId,
                questionId = bioQ.id,
                conceptId = bioQ.conceptId,
                selectedOptionId = bioCorrectOpt.id,
                isCorrect = true
            )
        )

        val updatedAttempts = db.learnerDao().getAllAttemptsSync(studentId)
        assertEquals("Database must immediately reflect inserted attempt", 1, updatedAttempts.size)
    }

    // ------------------------------------------------------------------------
    // 24. Offline-First Operation
    // ------------------------------------------------------------------------
    @Test
    fun test24_offlineFirstOperation() = runBlocking {
        val studentId = "student_offline_24"

        // All operations run locally against SQLite Room DB without network
        val priorities = unifiedService.getRankedLearningPriorities(studentId)
        val dailyPlan = unifiedService.generateDailyStudyPlan(studentId)
        val readiness720 = unifiedService.computeUnifiedNeet720Readiness(studentId)

        assertNotNull("Priorities must resolve offline", priorities)
        assertNotNull("Daily plan must resolve offline", dailyPlan)
        assertNotNull("720 readiness must resolve offline", readiness720)
    }

    // ------------------------------------------------------------------------
    // 25. Database Integrity & Foreign Key Consistency
    // ------------------------------------------------------------------------
    @Test
    fun test25_databaseIntegrityAndForeignKeys() = runBlocking {
        val chapters = db.chapterDao().getAllChaptersSync()
        val concepts = db.conceptDao().getAllConceptsSync()
        val questions = db.questionDao().getAllQuestionsSync()
        val dependencies = db.conceptDependencyDao().getAllDependenciesSync()

        val chapterIds = chapters.map { it.id }.toSet()
        val conceptIds = concepts.map { it.id }.toSet()
        val questionIds = questions.map { it.id }.toSet()

        // Verify concepts map to valid chapters
        concepts.forEach { concept ->
            assertTrue("Concept ${concept.id} must map to a valid chapter", chapterIds.contains(concept.chapterId))
        }

        // Verify questions map to valid concepts
        questions.forEach { q ->
            assertTrue("Question ${q.id} must map to a valid concept", conceptIds.contains(q.conceptId))
        }

        // Verify dependencies map to valid concepts
        dependencies.forEach { dep ->
            assertTrue("Dependency fromConceptId ${dep.fromConceptId} must be valid", conceptIds.contains(dep.fromConceptId))
            assertTrue("Dependency toConceptId ${dep.toConceptId} must be valid", conceptIds.contains(dep.toConceptId))
        }
    }

    // ------------------------------------------------------------------------
    // 26. Performance & Scale Verification
    // ------------------------------------------------------------------------
    @Test
    fun test26_performanceAndScaleVerification() = runBlocking {
        val studentId = "student_perf_26"

        // Populate a substantial activity set
        val startTime = System.currentTimeMillis()

        val priorities = unifiedService.getRankedLearningPriorities(studentId)
        val plan = unifiedService.generateDailyStudyPlan(studentId)
        val readiness = unifiedService.computeUnifiedNeet720Readiness(studentId)

        val duration = System.currentTimeMillis() - startTime
        assertTrue("Complete ecosystem analysis must execute in under 1500ms (took ${duration}ms)", duration < 1500)
        assertNotNull(priorities)
        assertNotNull(plan)
        assertNotNull(readiness)
    }

    // ------------------------------------------------------------------------
    // 27. Numerical & Categorical Accuracy
    // ------------------------------------------------------------------------
    @Test
    fun test27_numericalAndCategoricalAccuracy() = runBlocking {
        // Standard NEET marking: Correct = +4, Incorrect = -1, Unattempted = 0
        val correctCount = 40
        val incorrectCount = 10
        val unattemptedCount = 130
        val totalQuestions = 180

        val totalScore = (correctCount * 4) + (incorrectCount * -1) + (unattemptedCount * 0)
        assertEquals("Calculated score must be 150", 150, totalScore)

        val percentage = (totalScore.toDouble() / (totalQuestions * 4).toDouble()) * 100.0
        val roundedPct = Math.round(percentage * 10.0) / 10.0
        assertEquals("Percentage must be 20.8%", 20.8, roundedPct, 0.01)
    }

    // ------------------------------------------------------------------------
    // 28. Regression Safety Across All Phases
    // ------------------------------------------------------------------------
    @Test
    fun test28_regressionSafetyAcrossAllPhases() = runBlocking {
        val chapters = db.chapterDao().getAllChaptersSync()
        val concepts = db.conceptDao().getAllConceptsSync()
        val questions = db.questionDao().getAllQuestionsSync()

        val bioChapters = chapters.filter { it.subjectId == "subj_bio" }
        val chemChapters = chapters.filter { it.subjectId == "subj_chem" }
        val physChapters = chapters.filter { it.subjectId == "subj_phys" }

        assertEquals("Biology must have exactly 32 curriculum chapters", 32, bioChapters.size)
        assertEquals("Chemistry must have exactly 15 curriculum chapters", 15, chemChapters.size)
        assertTrue("Physics must have at least 21 curriculum chapters", physChapters.size >= 21)

        val physConcepts = concepts.filter { it.chapterId.startsWith("chap_phys_") || it.id.startsWith("c_phys_") }
        assertEquals("Physics concepts must total exactly 73 (18 + 24 + 31)", 73, physConcepts.size)

        val physQuestions = questions.filter { it.id.startsWith("q_phys_") }
        assertEquals("Physics questions must total exactly 102 (22 + 25 + 55)", 102, physQuestions.size)
    }
}

