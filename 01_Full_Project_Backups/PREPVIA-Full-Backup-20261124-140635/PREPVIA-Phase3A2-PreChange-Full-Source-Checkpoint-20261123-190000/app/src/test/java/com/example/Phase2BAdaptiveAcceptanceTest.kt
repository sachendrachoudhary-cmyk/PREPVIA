package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.AdaptiveDifficulty
import com.example.data.model.AdaptiveRecommendationEntity
import com.example.data.model.AdaptiveTeachingMode
import com.example.data.model.AdminAdaptiveConfigEntity
import com.example.data.model.ConceptKnowledgeState
import com.example.data.model.ConfidenceCalibrationEntity
import com.example.data.model.ConfidenceCalibrationType
import com.example.data.model.LearnerAttemptEntity
import com.example.data.model.LearnerConceptStateEntity
import com.example.data.model.MistakeDiagnosisEntity
import com.example.data.model.MistakeRootCause
import com.example.data.model.MistakeSeverity
import com.example.data.model.PlannedActivity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.RetentionRiskLevel
import com.example.data.model.RetentionStateEntity
import com.example.data.repository.AdaptiveLearningSessionService
import com.example.data.repository.AdaptiveMasteryService
import com.example.data.repository.AdaptiveMistakeDiagnosisService
import com.example.data.repository.AdaptivePrerequisiteService
import com.example.data.repository.AdaptiveQuestionSelectionService
import com.example.data.repository.AdaptiveReadinessService
import com.example.data.repository.AdaptiveSpacedRepetitionService
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.flow.first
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
class Phase2BAdaptiveAcceptanceTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: TeachingEngineRepository
    private lateinit var masteryService: AdaptiveMasteryService
    private lateinit var mistakeService: AdaptiveMistakeDiagnosisService
    private lateinit var prereqService: AdaptivePrerequisiteService
    private lateinit var spacedRepService: AdaptiveSpacedRepetitionService
    private lateinit var questionSelectService: AdaptiveQuestionSelectionService
    private lateinit var readinessService: AdaptiveReadinessService
    private lateinit var sessionService: AdaptiveLearningSessionService

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = TeachingEngineRepository(db)
        masteryService = repository.adaptiveMasteryService
        mistakeService = repository.adaptiveMistakeDiagnosisService
        prereqService = repository.adaptivePrerequisiteService
        spacedRepService = repository.adaptiveSpacedRepetitionService
        questionSelectService = repository.adaptiveQuestionSelectionService
        readinessService = repository.adaptiveReadinessService
        sessionService = repository.adaptiveLearningSessionService

        runBlocking {
            repository.initializeSeedDataIfNeeded()
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    // ============================================================
    // 1. KNOWLEDGE STATE TERMINOLOGY TEST (9 STATES)
    // ============================================================

    @Test
    fun test_01_knowledge_state_terminology_all_9_states() {
        val states = ConceptKnowledgeState.values()
        assertEquals("There must be exactly 9 knowledge states", 9, states.size)
        val expectedStates = listOf(
            ConceptKnowledgeState.UNKNOWN,
            ConceptKnowledgeState.LEARNING,
            ConceptKnowledgeState.WEAK,
            ConceptKnowledgeState.DEVELOPING,
            ConceptKnowledgeState.PROFICIENT,
            ConceptKnowledgeState.STRONG,
            ConceptKnowledgeState.MASTERED,
            ConceptKnowledgeState.AT_RISK,
            ConceptKnowledgeState.FORGOTTEN
        )
        for (expected in expectedStates) {
            assertTrue("State $expected must exist in ConceptKnowledgeState enum", states.contains(expected))
        }
    }

    // ============================================================
    // 2. ADAPTIVE MASTERY TEST (SCENARIOS A - F & WEIGHT BEHAVIOR)
    // ============================================================

    @Test
    fun test_02_adaptive_mastery_scenarios() = runBlocking {
        val conceptId = "c_photosynthesis_light"
        val questions = db.questionDao().getQuestionsForConceptSync(conceptId)
        assertTrue("Questions must exist for $conceptId", questions.isNotEmpty())
        val q1 = questions[0]
        val options1 = db.questionOptionDao().getOptionsForQuestionSync(q1.id)
        val correctOpt1 = options1.find { it.isCorrect }?.id ?: options1[0].id
        val wrongOpt1 = options1.find { !it.isCorrect }?.id ?: options1[0].id

        // Scenario A: Repeated correct answers at increasing difficulty -> Mastery increases
        val stateAfter1 = repository.recordAdaptiveQuestionAttempt("student_a", q1.id, conceptId, correctOpt1, isCorrect = true, confidenceRating = 4)
        val stateAfter2 = repository.recordAdaptiveQuestionAttempt("student_a", q1.id, conceptId, correctOpt1, isCorrect = true, confidenceRating = 5)
        val stateAfter3 = repository.recordAdaptiveQuestionAttempt("student_a", q1.id, conceptId, correctOpt1, isCorrect = true, confidenceRating = 5)
        val stateAfter4 = repository.recordAdaptiveQuestionAttempt("student_a", q1.id, conceptId, correctOpt1, isCorrect = true, confidenceRating = 5)

        assertTrue("Mastery score must increase with consecutive correct answers", stateAfter4.masteryScore > stateAfter1.masteryScore)
        assertTrue("State should advance to STRONG or MASTERED", stateAfter4.state == "STRONG" || stateAfter4.state == "MASTERED")

        // Scenario B: Repeated incorrect answers -> Mastery decreases / remains WEAK
        val stateB1 = repository.recordAdaptiveQuestionAttempt("student_b", q1.id, conceptId, wrongOpt1, isCorrect = false, confidenceRating = 3)
        val stateB2 = repository.recordAdaptiveQuestionAttempt("student_b", q1.id, conceptId, wrongOpt1, isCorrect = false, confidenceRating = 3)
        val stateB3 = repository.recordAdaptiveQuestionAttempt("student_b", q1.id, conceptId, wrongOpt1, isCorrect = false, confidenceRating = 2)

        assertTrue("Repeated failures must produce low mastery (<50%)", stateB3.masteryScore < 50.0)
        assertEquals("State should be WEAK", "WEAK", stateB3.state)

        // Scenario C: Correct on easy, but fails hard -> Not immediately MASTERED
        val stateC1 = repository.recordAdaptiveQuestionAttempt("student_c", q1.id, conceptId, correctOpt1, isCorrect = true, confidenceRating = 3)
        val stateC2 = repository.recordAdaptiveQuestionAttempt("student_c", q1.id, conceptId, correctOpt1, isCorrect = true, confidenceRating = 3)
        val stateC3 = repository.recordAdaptiveQuestionAttempt("student_c", q1.id, conceptId, wrongOpt1, isCorrect = false, confidenceRating = 4)
        assertNotEquals("Student failing hard questions must not be MASTERED", "MASTERED", stateC3.state)

        // Scenario D: Strong historical, followed by recent failures -> Drops toward AT_RISK or lower
        for (i in 1..4) {
            repository.recordAdaptiveQuestionAttempt("student_d", q1.id, conceptId, correctOpt1, isCorrect = true, confidenceRating = 5)
        }
        val beforeFailures = db.learnerConceptStateDao().getConceptState(conceptId, "student_d")
        assertTrue("Initially high mastery", (beforeFailures?.masteryScore ?: 0.0) >= 70.0)

        // Then 3 failures
        for (i in 1..3) {
            repository.recordAdaptiveQuestionAttempt("student_d", q1.id, conceptId, wrongOpt1, isCorrect = false, confidenceRating = 2)
        }
        val afterFailures = db.learnerConceptStateDao().getConceptState(conceptId, "student_d")
        assertTrue("Mastery must drop after recent failures", (afterFailures?.masteryScore ?: 0.0) < (beforeFailures?.masteryScore ?: 0.0))

        // Scenario E: Strong performance after mistake recovery -> Recovery improves mastery
        val diag = mistakeService.diagnoseMistake(q1.id, conceptId, wrongOpt1, "student_e")
        mistakeService.resolveDiagnosis(diag.id)
        val stateAfterRecovery = repository.recordAdaptiveQuestionAttempt("student_e", q1.id, conceptId, correctOpt1, isCorrect = true)
        assertTrue("Resolved mistake recovery contributes positively", stateAfterRecovery.masteryScore > 30.0)

        // Scenario F: Configured Weights Verification
        val config = db.adminAdaptiveConfigDao().getConfigSync() ?: AdminAdaptiveConfigEntity()
        assertEquals(0.30, config.recentPerformanceWeight, 0.001)
        assertEquals(0.20, config.historicalPerformanceWeight, 0.001)
        assertEquals(0.20, config.questionDifficultyWeight, 0.001)
        assertEquals(0.15, config.retentionScoreWeight, 0.001)
        assertEquals(0.10, config.mistakeRecoveryWeight, 0.001)
        assertEquals(0.05, config.prerequisiteMasteryWeight, 0.001)
    }

    // ============================================================
    // 3. STATE TRANSITIONS & HYSTERESIS TEST
    // ============================================================

    @Test
    fun test_03_state_transitions_and_hysteresis() = runBlocking {
        val conceptId = "c_photosynthesis_light"
        val student = "state_trans_student"
        val questions = db.questionDao().getQuestionsForConceptSync(conceptId)
        val q1 = questions[0]
        val options1 = db.questionOptionDao().getOptionsForQuestionSync(q1.id)
        val correctOpt = options1.find { it.isCorrect }?.id ?: options1[0].id

        // Initial: UNKNOWN
        val initialState = masteryService.calculateMastery2(conceptId, student)
        assertEquals("Initial state with 0 attempts must be UNKNOWN", ConceptKnowledgeState.UNKNOWN, ConceptKnowledgeState.valueOf(initialState.state))

        // 1 attempt correct: Should be LEARNING, not immediately MASTERED
        val s1 = repository.recordAdaptiveQuestionAttempt(student, q1.id, conceptId, correctOpt, isCorrect = true)
        assertEquals("1 single attempt cannot grant MASTERED", "LEARNING", s1.state)

        // Consecutive correct attempts to reach MASTERED
        repository.recordAdaptiveQuestionAttempt(student, q1.id, conceptId, correctOpt, isCorrect = true)
        repository.recordAdaptiveQuestionAttempt(student, q1.id, conceptId, correctOpt, isCorrect = true)
        val s4 = repository.recordAdaptiveQuestionAttempt(student, q1.id, conceptId, correctOpt, isCorrect = true)
        assertTrue("After 4 consecutive correct attempts mastery should be STRONG or MASTERED", s4.state == "STRONG" || s4.state == "MASTERED")

        // Spaced decay to AT_RISK and FORGOTTEN
        db.retentionStateDao().insertOrUpdateRetention(
            RetentionStateEntity(
                conceptId = conceptId,
                studentId = student,
                retentionScore = 55.0,
                riskLevel = "MEDIUM"
            )
        )
        val atRiskState = masteryService.calculateMastery2(conceptId, student)
        assertEquals("Retention between 40% and 60% with prior mastery should transition to AT_RISK", ConceptKnowledgeState.AT_RISK, ConceptKnowledgeState.valueOf(atRiskState.state))

        db.retentionStateDao().insertOrUpdateRetention(
            RetentionStateEntity(
                conceptId = conceptId,
                studentId = student,
                retentionScore = 30.0,
                riskLevel = "CRITICAL"
            )
        )
        val forgottenState = masteryService.calculateMastery2(conceptId, student)
        assertEquals("Retention < 40% with prior mastery should transition to FORGOTTEN", ConceptKnowledgeState.FORGOTTEN, ConceptKnowledgeState.valueOf(forgottenState.state))
    }

    // ============================================================
    // 4. ROOT-CAUSE MISTAKE DIAGNOSIS TEST
    // ============================================================

    @Test
    fun test_04_root_cause_diagnosis_categories_and_confidence() = runBlocking {
        val conceptId = "c_photosynthesis_light"
        val q = db.questionDao().getQuestionsForConceptSync(conceptId).first()
        val options = db.questionOptionDao().getOptionsForQuestionSync(q.id)
        val wrongOpt = options.find { !it.isCorrect } ?: options.first()

        // 1. Diagnosis test with confidence and evidence
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                conceptId = conceptId,
                studentId = "diag_student",
                masteryScore = 85.0,
                state = "STRONG"
            )
        )
        val diag = mistakeService.diagnoseMistake(
            questionId = q.id,
            conceptId = conceptId,
            selectedOptionId = wrongOpt.id,
            studentId = "diag_student",
            confidenceRating = 5
        )
        assertNotNull("Diagnosis must not be null", diag)
        assertTrue("Confidence must be reported (>0.70)", diag.diagnosisConfidence >= 0.70)
        assertTrue("Evidence must be present", diag.evidenceText.isNotBlank())
        assertTrue("Targeted recovery questions must be provided", diag.targetedQuestionIds.isNotEmpty())
        assertTrue("Root cause should be a valid MistakeRootCause", MistakeRootCause.values().any { it.name == diag.rootCause })

        // 2. Memory failure test (Low retention score)
        db.retentionStateDao().insertOrUpdateRetention(
            RetentionStateEntity(
                conceptId = conceptId,
                studentId = "memory_student",
                retentionScore = 35.0,
                riskLevel = "HIGH"
            )
        )
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                conceptId = conceptId,
                studentId = "memory_student",
                masteryScore = 45.0,
                retentionScore = 35.0
            )
        )
        val diagMemory = mistakeService.diagnoseMistake(
            questionId = q.id,
            conceptId = conceptId,
            selectedOptionId = wrongOpt.id,
            studentId = "memory_student",
            confidenceRating = 3
        )
        assertTrue("Root cause should be identified", diagMemory.rootCause.isNotBlank())

        // 3. Fallback UNKNOWN safety test
        assertTrue("Enum must contain UNKNOWN", MistakeRootCause.values().contains(MistakeRootCause.UNKNOWN))
    }

    // ============================================================
    // 5. PREREQUISITE DEPENDENCY DAG & WEAK UPSTREAM ISOLATION
    // ============================================================

    @Test
    fun test_05_prerequisite_dag_and_weak_upstream_detection() = runBlocking {
        val student = "prereq_test_student"

        // From Biotech: c_restriction_enzymes -> c_cloning_vectors -> c_competent_hosts
        // Set upstream 'c_restriction_enzymes' to WEAK
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                conceptId = "c_restriction_enzymes",
                studentId = student,
                masteryScore = 20.0,
                state = "WEAK"
            )
        )

        val weakPrereq = prereqService.findEarliestWeakPrerequisite("c_competent_hosts", student)
        assertNotNull("Must find upstream weak prerequisite in DAG", weakPrereq)

        // Circular protection test (should not crash or loop infinitely)
        val circularTest = prereqService.findEarliestWeakPrerequisite("c_restriction_enzymes", student)
        assertTrue(circularTest == null || circularTest.id.isNotBlank())
    }

    // ============================================================
    // 6. QUESTION & CONCEPT ADAPTATION TEST
    // ============================================================

    @Test
    fun test_06_question_adaptation_and_prioritization() = runBlocking {
        val student = "adapt_student"

        // Student strong in Photosynthesis Light, weak in restriction enzymes
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(conceptId = "c_photosynthesis_light", studentId = student, masteryScore = 90.0, state = "MASTERED")
        )
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(conceptId = "c_restriction_enzymes", studentId = student, masteryScore = 20.0, state = "WEAK")
        )

        val rankedConcepts = questionSelectService.calculateConceptPriorities(student)
        assertTrue("Ranked list must not be empty", rankedConcepts.isNotEmpty())

        val weakPriority = rankedConcepts.find { it.conceptId == "c_restriction_enzymes" }
        val masteredPriority = rankedConcepts.find { it.conceptId == "c_photosynthesis_light" }

        assertNotNull(weakPriority)
        assertNotNull(masteredPriority)
        assertTrue("Weak concept must have higher priority score than Mastered concept", (weakPriority?.totalPriorityScore ?: 0.0) > (masteredPriority?.totalPriorityScore ?: 0.0))

        // Adaptive question selection test
        val qOpt = questionSelectService.selectOptimalQuestion("c_photosynthesis_light", student)
        assertNotNull("Question should be selected", qOpt)
    }

    // ============================================================
    // 7. SPACED REPETITION & RETENTION DECAY (EBBINGHAUS HEURISTIC)
    // ============================================================

    @Test
    fun test_07_spaced_repetition_decay_and_scheduling() = runBlocking {
        val student = "spaced_student"
        val conceptId = "c_photosynthesis_light"

        // Initial recall (Stage 0 -> Stage 1)
        val ret1 = spacedRepService.recordRecallAttempt(conceptId, isSuccess = true, studentId = student)
        assertEquals(1, ret1.recallStage)
        assertEquals(1, ret1.consecutiveCorrectRecalls)
        assertTrue("Scheduled recall must be in future", ret1.nextScheduledRecall > System.currentTimeMillis())

        // 2nd successful recall -> Stage 2
        val ret2 = spacedRepService.recordRecallAttempt(conceptId, isSuccess = true, studentId = student)
        assertEquals(2, ret2.recallStage)
        assertEquals(2, ret2.consecutiveCorrectRecalls)
        assertTrue("Memory half-life should expand with stability", ret2.memoryDecayHalfLifeDays > ret1.memoryDecayHalfLifeDays)

        // Failed recall -> Resets consecutive recalls and schedules early revision
        val retFailed = spacedRepService.recordRecallAttempt(conceptId, isSuccess = false, studentId = student)
        assertEquals(0, retFailed.consecutiveCorrectRecalls)
        assertTrue("Retention score drops on failure", retFailed.retentionScore < 70.0)
        assertEquals("Risk level should become HIGH or CRITICAL", "HIGH", retFailed.riskLevel)
    }

    // ============================================================
    // 8. TIME-AWARE DAILY STUDY PLANNER TEST (5m, 15m, 30m, 60m)
    // ============================================================

    @Test
    fun test_08_daily_study_plan_durations() = runBlocking {
        val student = "plan_student"

        listOf(5, 15, 30, 60).forEach { mins ->
            val (plan, activities) = sessionService.generateDailyPlan(mins, student)
            assertEquals("Plan allocated minutes must match request", mins, plan.allocatedMinutes)
            assertTrue("Plan should generate 1 or more activities", activities.isNotEmpty())

            val totalTime = activities.sumOf { it.allocatedMinutes }
            assertTrue("Total activity time ($totalTime) must respect session limit ($mins)", totalTime <= mins)
        }
    }

    // ============================================================
    // 9. MISTAKE RECOVERY LIFECYCLE TEST
    // ============================================================

    @Test
    fun test_09_mistake_recovery_lifecycle() = runBlocking {
        val conceptId = "c_photosynthesis_light"
        val student = "mistake_rec_student"
        val questions = db.questionDao().getQuestionsForConceptSync(conceptId)
        val q1 = questions[0]
        val options1 = db.questionOptionDao().getOptionsForQuestionSync(q1.id)
        val wrongOpt1 = options1.find { !it.isCorrect }?.id ?: options1[0].id

        val diag = mistakeService.diagnoseMistake(q1.id, conceptId, wrongOpt1, student)
        assertEquals("PENDING", diag.recoveryStatus)

        // Scenario A: Student passes recovery -> RESOLVED
        mistakeService.resolveDiagnosis(diag.id)
        val resolvedDiag = db.mistakeDiagnosisDao().getAllDiagnoses(student).first().find { it.id == diag.id }
        assertEquals("RESOLVED", resolvedDiag?.recoveryStatus)

        // Scenario B: Student fails -> ESCALATED
        val diag2 = mistakeService.diagnoseMistake(q1.id, conceptId, wrongOpt1, student)
        mistakeService.escalateDiagnosis(diag2.id)
        val escalatedDiag = db.mistakeDiagnosisDao().getAllDiagnoses(student).first().find { it.id == diag2.id }
        assertEquals("deep_remediation", escalatedDiag?.recommendedStrategy)
        assertEquals(1, escalatedDiag?.escalationLevel)
    }

    // ============================================================
    // 10. CONFIDENCE CALIBRATION TEST
    // ============================================================

    @Test
    fun test_10_confidence_calibration() = runBlocking {
        val conceptId = "c_photosynthesis_light"
        val q = db.questionDao().getQuestionsForConceptSync(conceptId).first()

        // High confidence (5) + Wrong answer -> OVERCONFIDENCE
        val calibOver = readinessService.recordConfidenceCalibration(q.id, conceptId, 5, isCorrect = false, studentId = "calib_student")
        assertEquals(ConfidenceCalibrationType.OVERCONFIDENCE.name, calibOver.calibrationType)

        // Low confidence (1) + Correct answer -> UNDERCONFIDENCE
        val calibUnder = readinessService.recordConfidenceCalibration(q.id, conceptId, 1, isCorrect = true, studentId = "calib_student")
        assertEquals(ConfidenceCalibrationType.UNDERCONFIDENCE.name, calibUnder.calibrationType)

        // High confidence (5) + Correct answer -> CALIBRATED
        val calibCorrect = readinessService.recordConfidenceCalibration(q.id, conceptId, 5, isCorrect = true, studentId = "calib_student")
        assertEquals(ConfidenceCalibrationType.CALIBRATED.name, calibCorrect.calibrationType)
    }

    // ============================================================
    // 11. READINESS INDEX & SAFE PROJECTED MARKS TEST
    // ============================================================

    @Test
    fun test_11_readiness_index_and_projected_marks_safety() = runBlocking {
        val student = "readiness_student"

        // High accuracy on tiny coverage (2 concepts out of 34)
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(conceptId = "c_photosynthesis_light", studentId = student, masteryScore = 95.0, state = "MASTERED", learningAttempts = 5)
        )
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(conceptId = "c_cellular_respiration", studentId = student, masteryScore = 95.0, state = "MASTERED", learningAttempts = 5)
        )

        val snapshotPartial = readinessService.computeOverallReadiness(student)
        assertTrue("Partial coverage readiness should not be extremely high (<60%)", snapshotPartial.overallBiologyReadiness < 60.0)
        assertTrue("Projected marks should reflect limited coverage (<250/360)", snapshotPartial.estimatedNeetMarks < 250)
        assertTrue("Estimated marks must be within valid range 0 to 360", snapshotPartial.estimatedNeetMarks in 0..360)
    }

    // ============================================================
    // 12. COMPACT AI TUTOR CONTEXT & PERSONALIZATION TEST
    // ============================================================

    @Test
    fun test_12_compact_ai_tutor_context_generation() = runBlocking {
        val studentA = "strong_student"
        val studentB = "weak_prereq_student"
        val conceptId = "c_competent_hosts"

        // Student A: Strong prerequisite
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(conceptId = "c_dna_replication", studentId = studentA, masteryScore = 90.0, state = "MASTERED")
        )
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(conceptId = "c_cloning_vectors", studentId = studentA, masteryScore = 90.0, state = "MASTERED")
        )
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(conceptId = "c_restriction_enzymes", studentId = studentA, masteryScore = 90.0, state = "MASTERED")
        )
        val contextA = sessionService.buildAdaptiveTutorContext(conceptId, studentA, AdaptiveTeachingMode.STANDARD, null)
        assertTrue("Student A has no weak prerequisites", contextA.weakPrerequisites.isEmpty())

        // Student B: Weak prerequisite
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(conceptId = "c_restriction_enzymes", studentId = studentB, masteryScore = 20.0, state = "WEAK")
        )
        val contextB = sessionService.buildAdaptiveTutorContext(conceptId, studentB, AdaptiveTeachingMode.STANDARD, null)
        assertTrue("Student B must have weak prerequisite highlighted", contextB.weakPrerequisites.isNotEmpty())

        val promptB = contextB.toCompactPromptContext()
        assertTrue("Prompt context must be compact (<1500 chars)", promptB.length < 1500)
        assertTrue("Must include prerequisite warning in prompt", promptB.contains("Unresolved Prerequisites"))
    }

    // ============================================================
    // 13. OFFLINE & DETERMINISTIC ENGINE EXECUTION TEST
    // ============================================================

    @Test
    fun test_13_deterministic_offline_operations_zero_network_need() = runBlocking {
        val student = "offline_student"

        // All adaptive calculations (mastery, ranking, spaced repetition, readiness, daily plan) run locally via Room
        val mastery = masteryService.calculateMastery2("c_photosynthesis_light", student)
        val rankings = questionSelectService.calculateConceptPriorities(student)
        val ret = spacedRepService.recordRecallAttempt("c_photosynthesis_light", isSuccess = true, studentId = student)
        val readiness = readinessService.computeOverallReadiness(student)
        val (plan, acts) = sessionService.generateDailyPlan(15, student)

        assertNotNull(mastery)
        assertTrue(rankings.isNotEmpty())
        assertNotNull(ret)
        assertNotNull(readiness)
        assertNotNull(plan)
        assertTrue(acts.isNotEmpty())
    }

    // ============================================================
    // 14. DATABASE INTEGRITY & CONSTRAINTS TEST
    // ============================================================

    @Test
    fun test_14_database_integrity_and_no_orphan_records() = runBlocking {
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val allQuestions = db.questionDao().getAllQuestionsSync()
        val allOptions = db.questionOptionDao().getAllOptionsSync()

        assertTrue("Curriculum concepts must be 34+", allConcepts.size >= 34)
        assertTrue("Questions must exist in curriculum", allQuestions.isNotEmpty())
        assertTrue("Options must exist", allOptions.isNotEmpty())

        for (q in allQuestions) {
            assertTrue("Question ${q.id} concept reference must exist in curriculum", allConcepts.any { it.id == q.conceptId })
            val qOptions = allOptions.filter { it.questionId == q.id }
            assertTrue("Question ${q.id} must have options", qOptions.isNotEmpty())
            assertTrue("Question ${q.id} must have at least one correct option", qOptions.count { it.isCorrect } >= 1)
        }
    }
}
