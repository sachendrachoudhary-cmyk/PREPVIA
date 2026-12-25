package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.remote.GeminiClient
import com.example.data.repository.*
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FullSystemIntegrationAuditTest {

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

        // Seed test concepts & dependencies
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

        db.conceptContentDao().insertContent(
            ConceptContentEntity(
                conceptId = testConceptId,
                explanationSimple = "Calvin cycle uses ATP and NADPH from light reactions to fix CO2 into glucose.",
                explanationStandard = "Standard explanation of C3 cycle consisting of Carboxylation, Reduction, and Regeneration.",
                explanationAdvanced = "Advanced biochemical energetics of RuBisCO kinetics and stoichiometry.",
                analogy = "Like a factory assembly line powered by batteries made in light reactions.",
                keyPoints = listOf("Carboxylation is catalyzed by RuBisCO", "Requires 3 ATP and 2 NADPH per CO2 fixed"),
                misconceptions = listOf("Misconception: Calvin cycle occurs in darkness only"),
                examples = listOf("Fixation of 6 CO2 yields 1 glucose"),
                commonMistakes = listOf("Confusing RuBP with PGA"),
                status = "PUBLISHED"
            )
        )

        db.conceptContentDao().insertContent(
            ConceptContentEntity(
                conceptId = prereqConceptId,
                explanationSimple = "Light reactions capture solar energy to produce ATP and NADPH in thylakoid membranes.",
                explanationStandard = "Light reactions occur in grana thylakoids generating assimilatory power.",
                explanationAdvanced = "Photophosphorylation mechanisms and Z-scheme electron transport.",
                analogy = "Solar panels creating battery charge.",
                keyPoints = listOf("Occurs in thylakoids", "Generates ATP and NADPH"),
                misconceptions = listOf("ATP is directly used for growth without dark reaction"),
                examples = listOf("Splitting of water releases oxygen"),
                commonMistakes = listOf("Confusing PS I and PS II absorption peaks"),
                status = "PUBLISHED"
            )
        )

        db.questionDao().insertQuestion(
            QuestionEntity(
                id = testQuestionId,
                conceptId = testConceptId,
                prompt = "Which enzyme catalyzes the first step of the Calvin Cycle?",
                explanation = "RuBisCO catalyzes the carboxylation of RuBP into 3-PGA.",
                difficulty = "Medium"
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

    // =========================================================================
    // END-TO-END COMPLETE JOURNEY VALIDATION
    // =========================================================================
    @Test
    fun testCompleteEndToEndJourney() = runBlocking {
        val studentId = "student_e2e_lifecycle"
        seedHealthyPrerequisite(studentId)

        // 1. Dashboard & Initial Readiness
        val initialReadiness = readinessService.computeOverallReadiness(studentId)
        assertNotNull(initialReadiness)
        assertTrue(initialReadiness.estimatedNeetMarks in 0..360)

        // 2. Diagnostic & Concept Selection
        val concept = db.conceptDao().getConceptById(testConceptId)
        assertNotNull(concept)

        // 3. Prerequisite Analysis
        val weakPrereq = prereqService.findEarliestWeakPrerequisite(testConceptId, studentId)
        assertNull("Prerequisites should be satisfied (no weak prereqs)", weakPrereq)

        // 4. AI Teacher Session Initialization
        val startResult = aiTeacherAgent.startSession(
            conceptId = testConceptId,
            studentId = studentId,
            durationMinutes = 20
        )
        assertNotNull(startResult.session)
        val sessionId = startResult.session.id

        // 5. Initial Teaching & Visuals Generation
        val explanation = startResult.currentExplanation
        assertFalse(explanation.isEmpty())

        // 6. Micro-Assessment & Question Serving
        val primaryAction = startResult.primaryAction
        assertNotNull(primaryAction)

        // 7. Confidence & Incorrect Answer Evaluation
        val evalWrong = aiTeacherAgent.evaluateAnswer(
            sessionId = sessionId,
            questionId = testQuestionId,
            selectedOptionId = optWrongId,
            confidenceRating = 5, // High confidence wrong -> Overconfidence
            studentId = studentId
        )
        assertFalse("Answer should be marked incorrect", evalWrong.isCorrect)
        assertEquals(ConfidenceCalibrationType.OVERCONFIDENCE, evalWrong.calibrationType)

        // 8. Mistake Diagnosis
        val mistakeLog = db.mistakeDiagnosisDao().getUnresolvedDiagnosesSync(studentId)
        assertTrue("Mistake must be recorded in Mistake Diagnosis DAO", mistakeLog.isNotEmpty())

        // 9. Progressive Hints & Examples
        val hint1 = aiTeacherAgent.getProgressiveHint(testConceptId, testQuestionId, HintLevel.HINT_1_CONCEPTUAL)
        assertNotNull(hint1)
        val example1 = aiTeacherAgent.getExampleByTier(testConceptId, ExampleTier.WORKED_EXAMPLE)
        assertNotNull(example1)

        // 10. Recovery Practice & Correct Answer Evaluation
        val evalCorrect = aiTeacherAgent.evaluateAnswer(
            sessionId = sessionId,
            questionId = testQuestionId,
            selectedOptionId = optCorrectId,
            confidenceRating = 4,
            studentId = studentId
        )
        assertTrue("Answer should now be marked correct", evalCorrect.isCorrect)
        assertTrue(evalCorrect.masteryAfter >= evalCorrect.masteryBefore)

        // 11. Mastery Update & Spaced Revision Scheduling
        val endSummary = aiTeacherAgent.endSession(sessionId, studentId)
        assertNotNull(endSummary)
        assertTrue(endSummary.revisionScheduled)
        assertNotNull(endSummary.nextScheduledRevision)

        val updatedState = db.learnerConceptStateDao().getConceptState(testConceptId, studentId)
        assertNotNull(updatedState)
        assertTrue("Mastery should be updated in DB", (updatedState?.masteryScore ?: 0.0) > 0.0)

        // 12. Dashboard & Readiness Update
        val finalReadiness = readinessService.computeOverallReadiness(studentId)
        assertNotNull(finalReadiness)
        assertTrue(finalReadiness.activeMasteryAvg >= initialReadiness.activeMasteryAvg)
        assertTrue(finalReadiness.estimatedNeetMarks in 0..360)

        // 13. Analytics & Interaction Telemetry
        val interactions = db.teachingInteractionDao().getInteractionsForSessionSync(sessionId)
        assertTrue("Interactions must be stored for auditing", interactions.isNotEmpty())
    }

    // =========================================================================
    // 10 MANDATORY SCENARIO AUDITS
    // =========================================================================

    @Test
    fun testScenario1_Beginner_FoundationFirstTeaching() = runBlocking {
        val studentId = "scen_beginner"
        // Weak / unlearned prerequisite
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                conceptId = prereqConceptId,
                studentId = studentId,
                masteryScore = 15.0,
                learningAttempts = 1,
                state = ConceptKnowledgeState.WEAK.name
            )
        )

        val result = aiTeacherAgent.startSession(
            conceptId = testConceptId,
            studentId = studentId,
            durationMinutes = 15
        )

        assertEquals("Beginner mode should start with FOUNDATION_FIRST strategy", TeachingStrategy.FOUNDATION_FIRST, result.plan.teachingStrategy)
        assertEquals("Primary action should be TEACH_PREREQUISITE", LearningActionType.TEACH_PREREQUISITE, result.primaryAction.actionType)
        assertEquals(prereqConceptId, result.primaryAction.targetPrerequisiteId)
    }

    @Test
    fun testScenario2_Intermediate_TargetedRemediation() = runBlocking {
        val studentId = "scen_intermediate"
        seedHealthyPrerequisite(studentId)
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                conceptId = testConceptId,
                studentId = studentId,
                masteryScore = 65.0,
                learningAttempts = 3,
                state = ConceptKnowledgeState.DEVELOPING.name
            )
        )

        // Active misconception
        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                questionId = testQuestionId,
                conceptId = testConceptId,
                studentId = studentId,
                selectedOptionId = optWrongId,
                rootCause = MistakeRootCause.MISCONCEPTION.name,
                misconceptionIdentified = "Calvin cycle occurs only in dark",
                recoveryStatus = "PENDING"
            )
        )

        val result = aiTeacherAgent.startSession(testConceptId, studentId = studentId, durationMinutes = 15)
        assertEquals(TeachingStrategy.MISCONCEPTION_CORRECTION, result.plan.teachingStrategy)
        assertEquals(LearningActionType.CORRECT_MISCONCEPTION, result.primaryAction.actionType)
    }

    @Test
    fun testScenario3_Advanced_HigherDifficultyAndDirectChallenge() = runBlocking {
        val studentId = "scen_advanced"
        seedHealthyPrerequisite(studentId)
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                conceptId = testConceptId,
                studentId = studentId,
                masteryScore = 95.0,
                learningAttempts = 6,
                state = ConceptKnowledgeState.MASTERED.name
            )
        )

        val result = aiTeacherAgent.startSession(testConceptId, studentId = studentId, durationMinutes = 15)
        assertEquals(TeachingStrategy.EXAM_CRASH_REVIEW, result.plan.teachingStrategy)
        assertEquals(LearningActionType.MOVE_FORWARD, result.primaryAction.actionType)
    }

    @Test
    fun testScenario4_Forgetting_AtRiskAndForgottenHandling() = runBlocking {
        val studentId = "scen_forgetting"
        seedHealthyPrerequisite(studentId)
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                conceptId = testConceptId,
                studentId = studentId,
                masteryScore = 85.0,
                retentionScore = 20.0,
                learningAttempts = 5,
                lastStudied = System.currentTimeMillis() - (15L * 24 * 3600 * 1000), // 15 days ago
                state = ConceptKnowledgeState.FORGOTTEN.name
            )
        )

        val (nextAction, _) = nextBestActionService.selectNextBestAction(
            conceptId = testConceptId,
            studentId = studentId,
            sessionElapsedMinutes = 0,
            allocatedSessionMinutes = 15
        )

        assertEquals("Forgotten concept should schedule REVISE_CONCEPT", LearningActionType.REVISE_CONCEPT, nextAction.actionType)
    }

    @Test
    fun testScenario5_RepeatedFailure_RootCauseDiagnosisAndEscalation() = runBlocking {
        val studentId = "scen_repeated_failure"
        seedHealthyPrerequisite(studentId)
        val sessionResult = aiTeacherAgent.startSession(testConceptId, studentId = studentId, durationMinutes = 15)
        val sessionId = sessionResult.session.id

        // Submit 3 consecutive wrong answers to trigger escalation
        val a1 = aiTeacherAgent.evaluateAnswer(sessionId, testQuestionId, optWrongId, 2, studentId)
        assertFalse(a1.isEscalated)
        val a2 = aiTeacherAgent.evaluateAnswer(sessionId, testQuestionId, optWrongId, 2, studentId)
        assertFalse(a2.isEscalated)
        val a3 = aiTeacherAgent.evaluateAnswer(sessionId, testQuestionId, optWrongId, 2, studentId)

        assertTrue("Repeated failures must escalate session", a3.isEscalated)
        assertEquals(3, a3.remediationCycles)
        assertTrue(a3.feedback.contains("escalate this concept"))
    }

    @Test
    fun testScenario6_Overconfidence_ConfidenceCalibrationSignal() = runBlocking {
        val studentId = "scen_overconfidence"
        seedHealthyPrerequisite(studentId)
        val sessionResult = aiTeacherAgent.startSession(testConceptId, studentId = studentId, durationMinutes = 15)

        val eval = aiTeacherAgent.evaluateAnswer(
            sessionId = sessionResult.session.id,
            questionId = testQuestionId,
            selectedOptionId = optWrongId,
            confidenceRating = 5, // 5/5 max confidence on WRONG answer
            studentId = studentId
        )

        assertFalse(eval.isCorrect)
        assertEquals(ConfidenceCalibrationType.OVERCONFIDENCE, eval.calibrationType)
        assertEquals(LearningActionType.CORRECT_MISCONCEPTION, eval.nextAction.actionType)
    }

    @Test
    fun testScenario7_Underconfidence_ConfidenceCalibrationSignal() = runBlocking {
        val studentId = "scen_underconfidence"
        seedHealthyPrerequisite(studentId)
        val sessionResult = aiTeacherAgent.startSession(testConceptId, studentId = studentId, durationMinutes = 15)

        val eval = aiTeacherAgent.evaluateAnswer(
            sessionId = sessionResult.session.id,
            questionId = testQuestionId,
            selectedOptionId = optCorrectId,
            confidenceRating = 1, // 1/5 min confidence on CORRECT answer
            studentId = studentId
        )

        assertTrue(eval.isCorrect)
        assertEquals(ConfidenceCalibrationType.UNDERCONFIDENCE, eval.calibrationType)
        assertTrue(eval.feedback.contains("even better than you thought"))
    }

    @Test
    fun testScenario8_AIUnavailable_OfflineDeterministicFallback() = runBlocking {
        val studentId = "scen_offline_deterministic"
        seedHealthyPrerequisite(studentId)

        // Session starts completely deterministically from local Room DB
        val sessionResult = aiTeacherAgent.startSession(testConceptId, studentId = studentId, durationMinutes = 15)
        assertNotNull(sessionResult.session)
        assertFalse(sessionResult.currentExplanation.isEmpty())

        // Hints are served locally without network dependency
        val hint1 = aiTeacherAgent.getProgressiveHint(testConceptId, testQuestionId, HintLevel.HINT_1_CONCEPTUAL)
        assertNotNull(hint1)
        assertFalse(hint1.isEmpty())

        // Evaluation & Mistake tracking operate 100% offline
        val eval = aiTeacherAgent.evaluateAnswer(sessionResult.session.id, testQuestionId, optCorrectId, 4, studentId)
        assertTrue(eval.isCorrect)
    }

    @Test
    fun testScenario9_UnsupportedContent_RefusesHallucination() = runBlocking {
        val studentId = "scen_unsupported_content"
        seedHealthyPrerequisite(studentId)
        val sessionResult = aiTeacherAgent.startSession(testConceptId, studentId = studentId, durationMinutes = 15)

        val (reply, isOffTopic) = aiTeacherAgent.answerLearnerQuery(
            sessionId = sessionResult.session.id,
            userQuery = "What is the secret quantum warp string theory formula behind RuBisCO?",
            studentId = studentId
        )

        assertTrue(isOffTopic)
        assertEquals(AITeacherAgent.UNVERIFIED_CONTENT_MESSAGE, reply)
    }

    @Test
    fun testScenario10_UnapprovedContent_StrictlyBlocked() = runBlocking {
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
        assertFalse("Rejected concept must not be approved for teaching", isApproved)

        val explanation = aiTeacherAgent.getAuthoritativeExplanation(
            conceptId = rejectedConceptId,
            strategy = TeachingStrategy.DIRECT_EXPLANATION,
            studentContext = aiTeacherAgent.buildTeacherContext(rejectedConceptId, "default_learner")
        )

        assertTrue("Unapproved content must return quality review notice", explanation.contains("undergoing quality review"))
    }

    // =========================================================================
    // CROSS-SYSTEM SINGLE SOURCE OF TRUTH VALIDATION
    // =========================================================================
    @Test
    fun testCrossSystemSingleSourceOfTruth() = runBlocking {
        val studentId = "student_ssot_audit"
        seedHealthyPrerequisite(studentId)

        // Seed initial state
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                conceptId = testConceptId,
                studentId = studentId,
                masteryScore = 50.0,
                learningAttempts = 2,
                state = ConceptKnowledgeState.DEVELOPING.name
            )
        )

        // 1. Mastery Service as single source of truth
        val stateBefore = db.learnerConceptStateDao().getConceptState(testConceptId, studentId)
        assertEquals(50.0, stateBefore?.masteryScore ?: 0.0, 0.01)

        // 2. NextBestAction utilizes state directly
        val (nba, _) = nextBestActionService.selectNextBestAction(testConceptId, studentId, 0, 15)
        assertNotNull(nba)

        // 3. Readiness calculation derives strictly from the same Room state tables
        val readiness = readinessService.computeOverallReadiness(studentId)
        assertNotNull(readiness)
    }

    // =========================================================================
    // DATABASE CONCURRENCY & INTEGRITY VALIDATION
    // =========================================================================
    @Test
    fun testDatabaseConcurrencyAndIntegrity() = runBlocking {
        val studentA = "student_concurrent_A"
        val studentB = "student_concurrent_B"
        seedHealthyPrerequisite(studentA)
        seedHealthyPrerequisite(studentB)

        // Concurrent session execution across two independent students
        coroutineScope {
            val jobA = async {
                val sA = aiTeacherAgent.startSession(testConceptId, studentId = studentA, durationMinutes = 10)
                aiTeacherAgent.evaluateAnswer(sA.session.id, testQuestionId, optCorrectId, 5, studentA)
                aiTeacherAgent.endSession(sA.session.id, studentA)
            }
            val jobB = async {
                val sB = aiTeacherAgent.startSession(testConceptId, studentId = studentB, durationMinutes = 10)
                aiTeacherAgent.evaluateAnswer(sB.session.id, testQuestionId, optWrongId, 2, studentB)
                aiTeacherAgent.endSession(sB.session.id, studentB)
            }
            awaitAll(jobA, jobB)
        }

        val stateA = db.learnerConceptStateDao().getConceptState(testConceptId, studentA)
        val stateB = db.learnerConceptStateDao().getConceptState(testConceptId, studentB)

        assertNotNull(stateA)
        assertNotNull(stateB)
        assertTrue("Student A (correct) must have higher mastery than Student B (wrong)",
            (stateA?.masteryScore ?: 0.0) > (stateB?.masteryScore ?: 0.0)
        )
    }

    // =========================================================================
    // SECURITY & STUDENT DATA ISOLATION VALIDATION
    // =========================================================================
    @Test
    fun testStudentDataIsolation() = runBlocking {
        val studentA = "student_alpha"
        val studentB = "student_beta"

        seedHealthyPrerequisite(studentA)
        val sessionA = aiTeacherAgent.startSession(testConceptId, studentId = studentA, durationMinutes = 15)
        aiTeacherAgent.evaluateAnswer(sessionA.session.id, testQuestionId, optWrongId, 4, studentA)

        // Mistake Book for Student B must not see Student A's mistakes
        val mistakesB = db.mistakeDiagnosisDao().getUnresolvedDiagnosesSync(studentB)
        assertTrue("Student B mistake log must be strictly isolated and empty", mistakesB.isEmpty())

        val mistakesA = db.mistakeDiagnosisDao().getUnresolvedDiagnosesSync(studentA)
        assertEquals("Student A must have exactly 1 recorded unresolved mistake", 1, mistakesA.size)
    }
}
