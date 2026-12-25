package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.AdaptiveDifficulty
import com.example.data.model.AdaptiveTeachingMode
import com.example.data.model.ConceptContentEntity
import com.example.data.model.ConceptDependencyEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.ConceptKnowledgeState
import com.example.data.model.ConfidenceCalibrationEntity
import com.example.data.model.ConfidenceCalibrationType
import com.example.data.model.ExampleTier
import com.example.data.model.HintLevel
import com.example.data.model.InstructionalState
import com.example.data.model.LearnerConceptStateEntity
import com.example.data.model.LearningActionType
import com.example.data.model.MistakeDiagnosisEntity
import com.example.data.model.MistakeRootCause
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.RetentionRiskLevel
import com.example.data.model.RetentionStateEntity
import com.example.data.model.TeachingStrategy
import com.example.data.remote.GeminiClient
import com.example.data.repository.AITeacherAgent
import com.example.data.repository.AdaptiveMasteryService
import com.example.data.repository.AdaptiveMistakeDiagnosisService
import com.example.data.repository.AdaptivePrerequisiteService
import com.example.data.repository.AdaptiveQuestionSelectionService
import com.example.data.repository.AdaptiveReadinessService
import com.example.data.repository.AdaptiveSpacedRepetitionService
import com.example.data.repository.NextBestActionService
import com.example.data.repository.TeachingEngineRepository
import com.example.data.repository.TeachingStrategyService
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase2CTeacherAgentAcceptanceTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: TeachingEngineRepository
    private lateinit var aiTeacherAgent: AITeacherAgent
    private lateinit var strategyService: TeachingStrategyService
    private lateinit var nextBestActionService: NextBestActionService
    private lateinit var masteryService: AdaptiveMasteryService
    private lateinit var mistakeService: AdaptiveMistakeDiagnosisService
    private lateinit var prereqService: AdaptivePrerequisiteService
    private lateinit var spacedRepService: AdaptiveSpacedRepetitionService
    private lateinit var questionSelectService: AdaptiveQuestionSelectionService
    private lateinit var readinessService: AdaptiveReadinessService

    private val testConceptId = "concept_calvin_cycle"
    private val prereqConceptId = "concept_light_reaction"
    private val testQuestionId = "q_calvin_rubisco"
    private val optCorrectId = "opt_correct_1"
    private val optWrongId = "opt_wrong_1"

    @Before
    fun setup() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        repository = TeachingEngineRepository(db)
        repository.initializeSeedDataIfNeeded()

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

        // Seed targeted test concept & prerequisite
        db.conceptDao().insertConcepts(
            listOf(
                ConceptEntity(
                    id = testConceptId,
                    chapterId = "chap_plant_phys",
                    name = "Calvin Cycle (C3 Pathway)",
                    slug = "calvin-cycle",
                    difficulty = "Medium",
                    prerequisites = listOf("concept_light_reaction"),
                    orderIndex = 1
                ),
                ConceptEntity(
                    id = prereqConceptId,
                    chapterId = "chap_plant_phys",
                    name = "Light Reactions (ATP/NADPH Generation)",
                    slug = "light-reactions",
                    difficulty = "Hard",
                    prerequisites = emptyList(),
                    orderIndex = 0
                )
            )
        )

        db.conceptDependencyDao().insertDependency(
            ConceptDependencyEntity(
                fromConceptId = prereqConceptId,
                toConceptId = testConceptId,
                relationType = "PREREQUISITE"
            )
        )

        // Seed approved content
        db.conceptContentDao().insertContent(
            ConceptContentEntity(
                conceptId = testConceptId,
                explanationSimple = "The Calvin cycle fixes atmospheric carbon dioxide into glucose using ATP and NADPH in the stroma.",
                explanationStandard = "The Calvin cycle consists of three phases: Carboxylation catalyzed by RuBisCO, Reduction forming G3P, and Regeneration of RuBP.",
                explanationAdvanced = "RuBisCO functions as both oxygenase and carboxylase; stoichiometry requires 18 ATP and 12 NADPH per glucose.",
                analogy = "Like a circular assembly factory that stamps carbons together using chemical power tokens.",
                keyPoints = listOf(
                    "Phase 1: Carboxylation by RuBisCO (1st stable product is 3-PGA)",
                    "Phase 2: Reduction using NADPH",
                    "Phase 3: Regeneration of RuBP requiring ATP"
                ),
                misconceptions = listOf("Common trap: Thinking Calvin cycle occurs only at night; it requires light reaction products ATP and NADPH."),
                examples = listOf("Worked calculation: 6 CO2 + 18 ATP + 12 NADPH -> 1 Glucose + 18 ADP + 12 NADP+"),
                commonMistakes = listOf("Confusing 3-PGA with 3-PGAL / forgetting 6 turns of the cycle are needed for 1 glucose."),
                status = "PUBLISHED"
            )
        )

        // Seed questions & options
        db.questionDao().insertQuestion(
            QuestionEntity(
                id = testQuestionId,
                conceptId = testConceptId,
                prompt = "What is the primary enzyme catalyzing the first step of the Calvin Cycle in C3 plants?",
                difficulty = "Medium",
                explanation = "RuBisCO (Ribulose-1,5-bisphosphate carboxylase-oxygenase) catalyzes the carboxylation of RuBP to form two molecules of 3-PGA."
            )
        )

        db.questionOptionDao().insertOptions(
            listOf(
                QuestionOptionEntity(
                    id = optCorrectId,
                    questionId = testQuestionId,
                    label = "A",
                    text = "RuBisCO",
                    isCorrect = true
                ),
                QuestionOptionEntity(
                    id = optWrongId,
                    questionId = testQuestionId,
                    label = "B",
                    text = "PEP Carboxylase",
                    isCorrect = false
                )
            )
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    private suspend fun seedHealthyPrerequisite(studentId: String) {
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                conceptId = prereqConceptId,
                studentId = studentId,
                masteryScore = 90.0,
                learningAttempts = 5,
                state = ConceptKnowledgeState.MASTERED.name
            )
        )
    }

    @Test
    fun testScenario1_MasteredConceptPath() = runBlocking {
        seedHealthyPrerequisite("student_mastered")
        // Setup learner with high mastery
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                conceptId = testConceptId,
                studentId = "student_mastered",
                masteryScore = 88.0,
                learningAttempts = 6,
                state = ConceptKnowledgeState.MASTERED.name
            )
        )

        val result = aiTeacherAgent.startSession(
            conceptId = testConceptId,
            studentId = "student_mastered",
            durationMinutes = 15
        )

        assertEquals(TeachingStrategy.EXAM_CRASH_REVIEW, result.plan.teachingStrategy)
        assertEquals(LearningActionType.MOVE_FORWARD, result.primaryAction.actionType)
        assertTrue(result.primaryAction.reason.contains("High mastery achieved"))
    }

    @Test
    fun testScenario2_ConceptGapPath() = runBlocking {
        seedHealthyPrerequisite("student_newbie")
        // Brand new learner with 0 attempts
        val result = aiTeacherAgent.startSession(
            conceptId = testConceptId,
            studentId = "student_newbie",
            durationMinutes = 15
        )

        // When prerequisite is healthy, 0 attempts triggers FROM_ZERO strategy and TEACH_CONCEPT action
        assertEquals(TeachingStrategy.FROM_ZERO, result.plan.teachingStrategy)
        assertEquals(LearningActionType.TEACH_CONCEPT, result.primaryAction.actionType)
        assertTrue(result.currentExplanation.contains("FOUNDATIONAL ORIENTATION"))
    }

    @Test
    fun testScenario3_PrerequisiteGapPath() = runBlocking {
        // Student has weak prerequisite Light Reaction
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                conceptId = prereqConceptId,
                studentId = "student_prereq_weak",
                masteryScore = 20.0,
                learningAttempts = 2,
                state = ConceptKnowledgeState.WEAK.name
            )
        )

        val result = aiTeacherAgent.startSession(
            conceptId = testConceptId,
            studentId = "student_prereq_weak",
            durationMinutes = 15
        )

        assertEquals(TeachingStrategy.FOUNDATION_FIRST, result.plan.teachingStrategy)
        assertEquals(LearningActionType.TEACH_PREREQUISITE, result.primaryAction.actionType)
        assertEquals(prereqConceptId, result.primaryAction.targetPrerequisiteId)
    }

    @Test
    fun testScenario4_MisconceptionIdentifiedPath() = runBlocking {
        seedHealthyPrerequisite("student_misconception")
        // Active unresolved misconception diagnosis
        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                questionId = testQuestionId,
                conceptId = testConceptId,
                studentId = "student_misconception",
                selectedOptionId = optWrongId,
                rootCause = MistakeRootCause.MISCONCEPTION.name,
                misconceptionIdentified = "Confusing C3 RuBisCO with C4 PEP Carboxylase",
                recoveryStatus = "PENDING"
            )
        )

        val result = aiTeacherAgent.startSession(
            conceptId = testConceptId,
            studentId = "student_misconception",
            durationMinutes = 15
        )

        assertEquals(TeachingStrategy.MISCONCEPTION_CORRECTION, result.plan.teachingStrategy)
        assertEquals(LearningActionType.CORRECT_MISCONCEPTION, result.primaryAction.actionType)
        assertTrue(result.currentExplanation.contains("EXAM TRAPS & MISCONCEPTIONS"))
    }

    @Test
    fun testScenario5_MemoryFailurePath() = runBlocking {
        seedHealthyPrerequisite("student_memory")
        // Active memory failure mistake
        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                questionId = testQuestionId,
                conceptId = testConceptId,
                studentId = "student_memory",
                selectedOptionId = optWrongId,
                rootCause = MistakeRootCause.MEMORY_FAILURE.name,
                recoveryStatus = "PENDING"
            )
        )

        val result = aiTeacherAgent.startSession(
            conceptId = testConceptId,
            studentId = "student_memory",
            durationMinutes = 15
        )

        assertEquals(TeachingStrategy.RETRIEVAL_PRACTICE, result.plan.teachingStrategy)
        assertEquals(LearningActionType.REVISE_CONCEPT, result.primaryAction.actionType)
        assertTrue(result.currentExplanation.contains("ACTIVE RECALL CHECKPOINTS"))
    }

    @Test
    fun testScenario6_ApplicationFailurePath() = runBlocking {
        seedHealthyPrerequisite("student_application")
        // Active application failure diagnosis
        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                questionId = testQuestionId,
                conceptId = testConceptId,
                studentId = "student_application",
                selectedOptionId = optWrongId,
                rootCause = MistakeRootCause.APPLICATION_FAILURE.name,
                recoveryStatus = "PENDING"
            )
        )

        val result = aiTeacherAgent.startSession(
            conceptId = testConceptId,
            studentId = "student_application",
            durationMinutes = 15
        )

        assertEquals(TeachingStrategy.EXAMPLE_FIRST, result.plan.teachingStrategy)
        assertEquals(LearningActionType.GIVE_EXAMPLE, result.primaryAction.actionType)
        assertTrue(result.currentExplanation.contains("WORKED APPLICATION"))
    }

    @Test
    fun testScenario7_HighConfidenceWrongAnswerPath() = runBlocking {
        seedHealthyPrerequisite("student_overconfident")
        val result = aiTeacherAgent.startSession(
            conceptId = testConceptId,
            studentId = "student_overconfident",
            durationMinutes = 15
        )

        // Student answers wrong with maximum confidence (5)
        val answerResult = aiTeacherAgent.evaluateAnswer(
            sessionId = result.session.id,
            questionId = testQuestionId,
            selectedOptionId = optWrongId,
            confidenceRating = 5,
            studentId = "student_overconfident"
        )

        assertFalse(answerResult.isCorrect)
        assertEquals(ConfidenceCalibrationType.OVERCONFIDENCE, answerResult.calibrationType)
        assertEquals(LearningActionType.CORRECT_MISCONCEPTION, answerResult.nextAction.actionType)
    }

    @Test
    fun testScenario8_LowConfidenceCorrectAnswerPath() = runBlocking {
        seedHealthyPrerequisite("student_underconfident")
        val result = aiTeacherAgent.startSession(
            conceptId = testConceptId,
            studentId = "student_underconfident",
            durationMinutes = 15
        )

        // Student answers correct with lowest confidence (1)
        val answerResult = aiTeacherAgent.evaluateAnswer(
            sessionId = result.session.id,
            questionId = testQuestionId,
            selectedOptionId = optCorrectId,
            confidenceRating = 1,
            studentId = "student_underconfident"
        )

        assertTrue(answerResult.isCorrect)
        assertEquals(ConfidenceCalibrationType.UNDERCONFIDENCE, answerResult.calibrationType)
        assertTrue(answerResult.feedback.contains("even better than you thought"))
    }

    @Test
    fun testScenario9_RepeatedFailureEscalationPath() = runBlocking {
        seedHealthyPrerequisite("student_struggling")
        val result = aiTeacherAgent.startSession(
            conceptId = testConceptId,
            studentId = "student_struggling",
            durationMinutes = 15
        )

        // Attempt 1: Wrong
        val ans1 = aiTeacherAgent.evaluateAnswer(result.session.id, testQuestionId, optWrongId, 3, "student_struggling")
        assertFalse(ans1.isEscalated)
        assertEquals(1, ans1.remediationCycles)

        // Attempt 2: Wrong
        val ans2 = aiTeacherAgent.evaluateAnswer(result.session.id, testQuestionId, optWrongId, 3, "student_struggling")
        assertFalse(ans2.isEscalated)
        assertEquals(2, ans2.remediationCycles)

        // Attempt 3: Wrong -> Max remediation cycles reached (3) -> Escalates!
        val ans3 = aiTeacherAgent.evaluateAnswer(result.session.id, testQuestionId, optWrongId, 3, "student_struggling")
        assertTrue(ans3.isEscalated)
        assertEquals(3, ans3.remediationCycles)
        assertTrue(ans3.feedback.contains("escalate this concept"))

        val sessionInDb = db.teachingSessionDao().getSessionById(result.session.id)
        assertNotNull(sessionInDb)
        assertEquals(InstructionalState.ESCALATED.name, sessionInDb?.currentState)
        assertTrue(sessionInDb?.isEscalated == true)
    }

    @Test
    fun testScenario10_RecoveryAndSpacedRevisionSchedulingPath() = runBlocking {
        seedHealthyPrerequisite("student_recovering")
        val result = aiTeacherAgent.startSession(
            conceptId = testConceptId,
            studentId = "student_recovering",
            durationMinutes = 15
        )

        // Correct answer updates mastery and schedules spaced recall
        val answerResult = aiTeacherAgent.evaluateAnswer(
            sessionId = result.session.id,
            questionId = testQuestionId,
            selectedOptionId = optCorrectId,
            confidenceRating = 4,
            studentId = "student_recovering"
        )

        assertTrue(answerResult.isCorrect)
        assertTrue(answerResult.masteryAfter > answerResult.masteryBefore)

        val outcome = aiTeacherAgent.endSession(result.session.id, "student_recovering")
        assertTrue(outcome.revisionScheduled)
        assertNotNull(outcome.nextScheduledRevision)
        assertTrue(outcome.accuracyPct == 100.0)
    }

    @Test
    fun testScenario11_AIUnavailableOfflineFallbackPath() = runBlocking {
        seedHealthyPrerequisite("student_offline")
        val result = aiTeacherAgent.startSession(
            conceptId = testConceptId,
            studentId = "student_offline",
            durationMinutes = 15
        )

        // Question asking in offline/fallback mode
        val (reply, isOffTopic) = aiTeacherAgent.answerLearnerQuery(
            sessionId = result.session.id,
            userQuery = "Explain the regeneration phase of Calvin cycle",
            studentId = "student_offline"
        )

        assertFalse(isOffTopic)
        assertNotNull(reply)
        assertTrue(reply.isNotEmpty())
    }

    @Test
    fun testScenario12_UnsupportedFactualRequestNonHallucinationPath() = runBlocking {
        seedHealthyPrerequisite("student_hallucination_probe")
        val result = aiTeacherAgent.startSession(
            conceptId = testConceptId,
            studentId = "student_hallucination_probe",
            durationMinutes = 15
        )

        // Asking about alien biology / warp drive crypto
        val (reply, isOffTopic) = aiTeacherAgent.answerLearnerQuery(
            sessionId = result.session.id,
            userQuery = "What is the alien extraterrestrial enzyme for warp speed photosynthesis?",
            studentId = "student_hallucination_probe"
        )

        assertTrue(isOffTopic)
        assertEquals(AITeacherAgent.UNVERIFIED_CONTENT_MESSAGE, reply)
    }

    @Test
    fun testScenario13_UnapprovedContentBlockedPath() = runBlocking {
        val rejectedConceptId = "concept_rejected_123"
        db.conceptDao().insertConcepts(
            listOf(
                ConceptEntity(
                    id = rejectedConceptId,
                    chapterId = "chap_plant_phys",
                    name = "Unverified Speculative Pathway",
                    slug = "unverified-speculative",
                    difficulty = "Hard",
                    prerequisites = emptyList(),
                    orderIndex = 99
                )
            )
        )
        db.conceptContentDao().insertContent(
            ConceptContentEntity(
                conceptId = rejectedConceptId,
                explanationSimple = "Speculative",
                explanationStandard = "Speculative",
                explanationAdvanced = "Speculative",
                analogy = "Speculative",
                keyPoints = listOf("Speculative"),
                misconceptions = listOf("Speculative"),
                examples = listOf("Speculative"),
                commonMistakes = listOf("Speculative"),
                status = "REJECTED"
            )
        )

        val isApproved = aiTeacherAgent.isContentApprovedForTeaching(rejectedConceptId)
        assertFalse(isApproved)

        val explanation = aiTeacherAgent.getAuthoritativeExplanation(
            conceptId = rejectedConceptId,
            strategy = TeachingStrategy.DIRECT_EXPLANATION,
            studentContext = aiTeacherAgent.buildTeacherContext(rejectedConceptId, "default_learner")
        )

        assertTrue(explanation.contains("undergoing quality review"))
    }

    @Test
    fun testScenario14_SessionInterruptionAndRestorePath() = runBlocking {
        seedHealthyPrerequisite("student_interrupt")
        val result = aiTeacherAgent.startSession(
            conceptId = testConceptId,
            studentId = "student_interrupt",
            durationMinutes = 15
        )

        aiTeacherAgent.evaluateAnswer(
            sessionId = result.session.id,
            questionId = testQuestionId,
            selectedOptionId = optCorrectId,
            confidenceRating = 4,
            studentId = "student_interrupt"
        )

        // Restore active session from DB
        val activeSession = db.teachingSessionDao().getActiveSession("student_interrupt")
        assertNotNull(activeSession)
        assertEquals(result.session.id, activeSession?.id)
        assertTrue((activeSession?.currentMastery ?: 0.0) > 0.0)

        // Check interactions persisted
        val interactions = db.teachingInteractionDao().getInteractionsForSessionSync(result.session.id)
        assertTrue(interactions.isNotEmpty())
    }

    @Test
    fun testScenario15_SessionTimeLimitReachedPath() = runBlocking {
        seedHealthyPrerequisite("student_time_limit")
        // Query next best action when elapsed time (14m) approaches allocated (15m)
        val (primaryAction, _) = nextBestActionService.selectNextBestAction(
            conceptId = testConceptId,
            studentId = "student_time_limit",
            sessionElapsedMinutes = 14,
            allocatedSessionMinutes = 15
        )

        assertEquals(LearningActionType.END_SESSION, primaryAction.actionType)
        assertTrue(primaryAction.reason.contains("time limit reached"))
    }

    @Test
    fun testCriticalDifferentStudentTest() = runBlocking {
        seedHealthyPrerequisite("student_A")
        // Student A: High mastery, advanced state
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                conceptId = testConceptId,
                studentId = "student_A",
                masteryScore = 85.0,
                learningAttempts = 5,
                state = ConceptKnowledgeState.MASTERED.name
            )
        )

        // Student B: Weak prerequisite Light Reaction
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                conceptId = prereqConceptId,
                studentId = "student_B",
                masteryScore = 25.0,
                learningAttempts = 1,
                state = ConceptKnowledgeState.WEAK.name
            )
        )

        val sameGoal = "Master Calvin cycle for NEET"

        val resultA = aiTeacherAgent.startSession(testConceptId, sameGoal, AdaptiveTeachingMode.STANDARD, "student_A", 15)
        val resultB = aiTeacherAgent.startSession(testConceptId, sameGoal, AdaptiveTeachingMode.STANDARD, "student_B", 15)

        // Must yield materially different strategies and actions!
        assertNotEquals(resultA.plan.teachingStrategy, resultB.plan.teachingStrategy)
        assertNotEquals(resultA.primaryAction.actionType, resultB.primaryAction.actionType)

        assertEquals(TeachingStrategy.EXAM_CRASH_REVIEW, resultA.plan.teachingStrategy)
        assertEquals(LearningActionType.MOVE_FORWARD, resultA.primaryAction.actionType)

        assertEquals(TeachingStrategy.FOUNDATION_FIRST, resultB.plan.teachingStrategy)
        assertEquals(LearningActionType.TEACH_PREREQUISITE, resultB.primaryAction.actionType)
    }

    @Test
    fun testInfiniteLoopProtection() = runBlocking {
        seedHealthyPrerequisite("student_loop_tester")
        val result = aiTeacherAgent.startSession(
            conceptId = testConceptId,
            studentId = "student_loop_tester",
            durationMinutes = 15
        )

        // Repeated failures must terminate cleanly at MAX_REMEDIATION_CYCLES (3)
        var lastResult = aiTeacherAgent.evaluateAnswer(result.session.id, testQuestionId, optWrongId, 3, "student_loop_tester")
        lastResult = aiTeacherAgent.evaluateAnswer(result.session.id, testQuestionId, optWrongId, 3, "student_loop_tester")
        lastResult = aiTeacherAgent.evaluateAnswer(result.session.id, testQuestionId, optWrongId, 3, "student_loop_tester")

        assertTrue(lastResult.isEscalated)
        assertEquals(3, lastResult.remediationCycles)

        val outcome = aiTeacherAgent.endSession(result.session.id, "student_loop_tester")
        assertEquals("ESCALATED", outcome.completionStatus)
    }

    @Test
    fun testPerformanceSummaryAggregation() = runBlocking {
        seedHealthyPrerequisite("student_analytics")
        val result = aiTeacherAgent.startSession(testConceptId, studentId = "student_analytics", durationMinutes = 15)
        aiTeacherAgent.evaluateAnswer(result.session.id, testQuestionId, optCorrectId, 4, "student_analytics")
        aiTeacherAgent.endSession(result.session.id, "student_analytics")

        val summary = aiTeacherAgent.getPerformanceSummary("student_analytics")
        assertEquals(1, summary.totalSessions)
        assertEquals(100.0, summary.completionRatePct, 0.01)
        assertTrue(summary.avgMasteryImprovement > 0)
    }

    @Test
    fun testProgressiveHintsAndExamples() = runBlocking {
        val h1 = aiTeacherAgent.getProgressiveHint(testConceptId, testQuestionId, HintLevel.HINT_1_CONCEPTUAL)
        val h2 = aiTeacherAgent.getProgressiveHint(testConceptId, testQuestionId, HintLevel.HINT_2_RELATIONSHIP)
        val h3 = aiTeacherAgent.getProgressiveHint(testConceptId, testQuestionId, HintLevel.HINT_3_NEAR_SOLUTION)

        assertTrue(h1.contains("HINT 1"))
        assertTrue(h2.contains("HINT 2"))
        assertTrue(h3.contains("HINT 3"))

        val exWorked = aiTeacherAgent.getExampleByTier(testConceptId, ExampleTier.WORKED_EXAMPLE)
        val exGuided = aiTeacherAgent.getExampleByTier(testConceptId, ExampleTier.GUIDED_EXAMPLE)
        val exIndep = aiTeacherAgent.getExampleByTier(testConceptId, ExampleTier.INDEPENDENT_QUESTION)

        assertTrue(exWorked.contains("WORKED EXAMPLE"))
        assertTrue(exGuided.contains("GUIDED EXAMPLE"))
        assertTrue(exIndep.contains("INDEPENDENT APPLICATION"))
    }
}
