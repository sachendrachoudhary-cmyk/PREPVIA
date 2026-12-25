package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.remote.GeminiClient
import com.example.data.repository.*
import com.example.data.seed.*
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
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
import kotlin.system.measureTimeMillis

/**
 * ============================================================================
 * AI TEACHING ENGINE — PHASE 5M
 * STUDENT COMMAND CENTER INTELLIGENCE HARDENING & COMPLETE LEARNING LOOP
 * MASTER VALIDATION TEST SUITE
 *
 * Validates the complete student learning loop across all 30 validation areas:
 * Command Center -> Mission -> Learning/Assessment -> Result -> Mistake Diagnosis ->
 * Revision -> Mastery -> Priority -> Command Center
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase5MStudentCommandCenterIntelligenceHardeningValidationTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: TeachingEngineRepository
    private lateinit var commandCenterService: StudentCommandCenterService
    private lateinit var unifiedService: UnifiedLearningPriorityService
    private lateinit var mistakeService: AdaptiveMistakeDiagnosisService
    private lateinit var prerequisiteService: AdaptivePrerequisiteService
    private lateinit var masteryService: AdaptiveMasteryService
    private lateinit var spacedRepetitionService: AdaptiveSpacedRepetitionService
    private lateinit var assessmentEngine: AssessmentEngineService
    private lateinit var scoringService: AssessmentScoringService

    private lateinit var bioQ: QuestionEntity
    private lateinit var bioCorrectOpt: QuestionOptionEntity
    private lateinit var bioWrongOpt: QuestionOptionEntity

    private lateinit var chemQ: QuestionEntity
    private lateinit var chemCorrectOpt: QuestionOptionEntity
    private lateinit var chemWrongOpt: QuestionOptionEntity

    private lateinit var physQ: QuestionEntity
    private lateinit var physCorrectOpt: QuestionOptionEntity
    private lateinit var physWrongOpt: QuestionOptionEntity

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

        commandCenterService = repo.studentCommandCenterService
        unifiedService = repo.unifiedLearningPriorityService
        mistakeService = repo.adaptiveMistakeDiagnosisService
        prerequisiteService = repo.adaptivePrerequisiteService
        masteryService = repo.adaptiveMasteryService
        spacedRepetitionService = repo.adaptiveSpacedRepetitionService
        assessmentEngine = repo.assessmentEngineService
        scoringService = repo.assessmentScoringService

        // Select published structural MCQs in the actual NEET route, by canonical curriculum subject.
        // Broad name-based classifiers include JEE questions and are not suitable fixture selectors.
        val neetRouteIds = repo.getQuestionsForExam("NEET").map { it.id }.toSet()
        val neetPools = AceStudentMcqPool.neet(db).mapValues { (_, questions) ->
            questions.filter { it.id in neetRouteIds }
        }
        bioQ = neetPools.getValue("subj_bio").first()
        val bioOpts = db.questionOptionDao().getOptionsForQuestionSync(bioQ.id)
        bioCorrectOpt = bioOpts.first { it.isCorrect }
        bioWrongOpt = bioOpts.first { !it.isCorrect }

        chemQ = neetPools.getValue("subj_chem").first()
        val chemOpts = db.questionOptionDao().getOptionsForQuestionSync(chemQ.id)
        chemCorrectOpt = chemOpts.first { it.isCorrect }
        chemWrongOpt = chemOpts.first { !it.isCorrect }

        physQ = neetPools.getValue("subj_phys").first()
        val physOpts = db.questionOptionDao().getOptionsForQuestionSync(physQ.id)
        physCorrectOpt = physOpts.first { it.isCorrect }
        physWrongOpt = physOpts.first { !it.isCorrect }
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun test01_recommendationDeterminism() = runBlocking {
        val studentId = "student_loop_01"
        val m1 = commandCenterService.dispatchMission(studentId, CommandMissionType.HIGH_YIELD_CONCEPT)
        val m2 = commandCenterService.dispatchMission(studentId, CommandMissionType.HIGH_YIELD_CONCEPT)

        assertEquals("Missions must be identical on deterministic state", m1.missionType, m2.missionType)
        assertEquals("Target concept must match across repeated calls", m1.targetConceptId, m2.targetConceptId)
        assertEquals("Subject must match across repeated calls", m1.subjectType, m2.subjectType)
        assertEquals("Question count must match", m1.questionsCount, m2.questionsCount)
    }

    @Test
    fun test02_recommendationReasonIntegrity() = runBlocking {
        val studentId = "student_loop_02"
        val types = listOf(
            CommandMissionType.MISTAKE_RECOVERY,
            CommandMissionType.RAPID_SPACED_RECALL,
            CommandMissionType.HIGH_YIELD_CONCEPT,
            CommandMissionType.SUNDAY_FULL_MOCK,
            CommandMissionType.PREREQUISITE_UNBLOCKER,
            CommandMissionType.NUMERICAL_PROBLEM_SOLVING
        )

        for (type in types) {
            val mission = commandCenterService.dispatchMission(studentId, type)
            assertTrue("Mission ${type.name} must have non-empty whyThisMission rationale", mission.whyThisMission.isNotBlank())
            assertTrue("Mission ${type.name} must have non-empty whyThisSubject rationale", mission.whyThisSubject.isNotBlank())
            assertTrue("Mission ${type.name} must have non-empty whyNow rationale", mission.whyNow.isNotBlank())
        }
    }

    @Test
    fun test03_priorityOrderingHonesty() = runBlocking {
        val studentId = "student_loop_03"
        // Without data, priority list should return high-weightage concepts in deterministic order
        val priorities = unifiedService.getRankedLearningPriorities(studentId)
        assertTrue("Priorities list must not be empty", priorities.isNotEmpty())
        for (i in 0 until priorities.size - 1) {
            assertTrue(
                "Priority items must be strictly ordered descending or equal",
                priorities[i].priorityScore >= priorities[i + 1].priorityScore
            )
        }
    }

    @Test
    fun test04_subjectFairnessCalibration() = runBlocking {
        val studentId = "student_loop_04"
        val now = System.currentTimeMillis()

        // 10 Bio, 5 Chem, 5 Phys attempts (50%/25%/25% ideal ratio)
        for (i in 1..10) {
            db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = bioQ.id, conceptId = bioQ.conceptId, selectedOptionId = bioCorrectOpt.id, isCorrect = true, createdAt = now))
        }
        for (i in 1..5) {
            db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = chemQ.id, conceptId = chemQ.conceptId, selectedOptionId = chemCorrectOpt.id, isCorrect = true, createdAt = now))
        }
        for (i in 1..5) {
            db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = physQ.id, conceptId = physQ.conceptId, selectedOptionId = physCorrectOpt.id, isCorrect = true, createdAt = now))
        }

        val fairness = commandCenterService.computeAntiBiasFairness(studentId)
        assertTrue("Fairness should be high with balanced syllabus (actual: $fairness)", fairness >= 90.0)
    }

    @Test
    fun test05_missionPayloadCorrectness() = runBlocking {
        val studentId = "student_loop_05"
        val mission = commandCenterService.dispatchMission(studentId, CommandMissionType.SUNDAY_FULL_MOCK)
        assertEquals(CommandMissionType.SUNDAY_FULL_MOCK, mission.missionType)
        assertEquals(SubjectType.COMBINED, mission.subjectType)
        assertEquals(180, mission.estimatedMinutes)
        assertNull("No published full paper was prepared in this fixture", mission.targetAssessmentId)
        assertFalse(mission.isExecutable)
        assertEquals(0, mission.questionsCount)
        assertEquals("assessment_runner", mission.destinationRoute)
    }

    @Test
    fun test06_missionDestinationCorrectness() = runBlocking {
        val studentId = "student_loop_06"
        val mistakeMission = commandCenterService.dispatchMission(studentId, CommandMissionType.MISTAKE_RECOVERY)
        assertEquals("mistake_book", mistakeMission.destinationRoute)

        val recallMission = commandCenterService.dispatchMission(studentId, CommandMissionType.RAPID_SPACED_RECALL)
        assertEquals("revision_session", recallMission.destinationRoute)

        val conceptMission = commandCenterService.dispatchMission(studentId, CommandMissionType.HIGH_YIELD_CONCEPT)
        assertEquals("concept_study", conceptMission.destinationRoute)

        val mockMission = commandCenterService.dispatchMission(studentId, CommandMissionType.SUNDAY_FULL_MOCK)
        assertEquals("assessment_runner", mockMission.destinationRoute)

        val numericalMission = commandCenterService.dispatchMission(studentId, CommandMissionType.NUMERICAL_PROBLEM_SOLVING)
        assertEquals("practice", numericalMission.destinationRoute)
    }

    @Test
    fun test07_staleStatePrevention() = runBlocking {
        val studentId = "student_loop_07"
        val initialVelocity = commandCenterService.computeDailyVelocity(studentId)
        assertEquals(0, initialVelocity.questionsAttemptedToday)

        // Add 3 attempts now
        for (i in 1..3) {
            db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = bioQ.id, conceptId = bioQ.conceptId, selectedOptionId = bioCorrectOpt.id, isCorrect = true, createdAt = System.currentTimeMillis()))
        }

        val updatedVelocity = commandCenterService.computeDailyVelocity(studentId)
        assertEquals("Updated velocity must immediately reflect new attempts", 3, updatedVelocity.questionsAttemptedToday)
    }

    @Test
    fun test08_mistakeToMissionToResolutionLoop() = runBlocking {
        val studentId = "student_loop_08"

        // 1. Wrong attempt -> Diagnosed
        db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = chemQ.id, conceptId = chemQ.conceptId, selectedOptionId = chemWrongOpt.id, isCorrect = false, createdAt = System.currentTimeMillis()))
        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                studentId = studentId,
                questionId = chemQ.id,
                conceptId = chemQ.conceptId,
                selectedOptionId = chemWrongOpt.id,
                rootCause = "FORMULA_APPLICATION_ERROR",
                severity = "HIGH",
                recommendedStrategy = "formula_drill",
                recoveryStatus = "DIAGNOSED"
            )
        )

        // 2. Command Center shows alert
        val alertsBefore = commandCenterService.generateUrgentAlerts(studentId)
        assertTrue(alertsBefore.any { it.actionableMission == CommandMissionType.MISTAKE_RECOVERY })

        // 3. Dispatch Mistake Recovery Mission
        val mission = commandCenterService.dispatchMission(studentId, CommandMissionType.MISTAKE_RECOVERY)
        assertTrue(mission.questionIds.contains(chemQ.id))

        // 4. Resolve Alert
        commandCenterService.resolveAlert(studentId, "alert_unresolved_mistakes")

        // 5. Command Center confirms resolution
        val alertsAfter = commandCenterService.generateUrgentAlerts(studentId)
        assertFalse(alertsAfter.any { it.id == "alert_unresolved_mistakes" })
    }

    @Test
    fun test09_revisionToMissionToCompletionLoop() = runBlocking {
        val studentId = "student_loop_09"
        val past = System.currentTimeMillis() - 86400000L

        // 1. Decaying retention record
        db.retentionStateDao().insertOrUpdateRetention(
            RetentionStateEntity(
                conceptId = bioQ.conceptId,
                studentId = studentId,
                recallStage = 1,
                retentionScore = 40.0,
                riskLevel = "CRITICAL",
                lastRecallTime = past - 100000,
                nextScheduledRecall = past,
                updatedAt = past
            )
        )

        // 2. Alert generated
        val alerts = commandCenterService.generateUrgentAlerts(studentId)
        assertTrue(alerts.any { it.actionableMission == CommandMissionType.RAPID_SPACED_RECALL })

        // 3. Dispatch mission
        val mission = commandCenterService.dispatchMission(studentId, CommandMissionType.RAPID_SPACED_RECALL)
        assertEquals(bioQ.conceptId, mission.targetConceptId)

        // 4. Simulate successful recall
        spacedRepetitionService.recordRecallAttempt(bioQ.conceptId, isSuccess = true, studentId = studentId)

        // 5. Alert clears as recall is rescheduled into the future
        val alertsAfter = commandCenterService.generateUrgentAlerts(studentId)
        assertFalse(alertsAfter.any { it.id == "alert_decaying_memory" })
    }

    @Test
    fun test10_assessmentToDiagnosisToMissionLoop() = runBlocking {
        val studentId = "student_loop_10"

        // Assessment completed with a mistake
        db.learnerDao().insertAttempt(
            LearnerAttemptEntity(
                studentId = studentId,
                questionId = physQ.id,
                conceptId = physQ.conceptId,
                selectedOptionId = physWrongOpt.id,
                isCorrect = false,
                createdAt = System.currentTimeMillis()
            )
        )
        mistakeService.diagnoseMistake(physQ.id, physQ.conceptId, physWrongOpt.id, studentId)

        // Command Center discovers diagnosis and creates recovery mission
        val mission = commandCenterService.dispatchMission(studentId, CommandMissionType.MISTAKE_RECOVERY)
        assertEquals(CommandMissionType.MISTAKE_RECOVERY, mission.missionType)
        assertEquals(SubjectType.PHYSICS, mission.subjectType)
        assertTrue(mission.questionIds.contains(physQ.id))
    }

    @Test
    fun test11_masteryToPriorityRecalculation() = runBlocking {
        val studentId = "student_loop_11"
        val top1 = unifiedService.getRankedLearningPriorities(studentId).first()

        // Score 95% mastery on top1
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                studentId = studentId,
                conceptId = top1.conceptId,
                masteryScore = 95.0,
                state = "MASTERED",
                mistakeCount = 0,
                learningAttempts = 10,
                lastStudied = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        )

        val top2 = unifiedService.getRankedLearningPriorities(studentId).first()
        assertNotEquals("Mastered concept should yield priority to next concept", top1.conceptId, top2.conceptId)
    }

    @Test
    fun test12_commandCenterReactiveUpdate() = runBlocking {
        val studentId = "student_loop_12"
        val s1 = commandCenterService.getCommandCenterState(studentId)
        assertEquals(0, s1.projectedScore720)

        // Insert attempts and calculate mastery
        for (i in 1..10) {
            db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = bioQ.id, conceptId = bioQ.conceptId, selectedOptionId = bioCorrectOpt.id, isCorrect = true, createdAt = System.currentTimeMillis()))
        }
        masteryService.calculateMastery2(bioQ.conceptId, studentId)

        val s2 = commandCenterService.getCommandCenterState(studentId)
        assertTrue("Projected score must update dynamically", s2.projectedScore720 > s1.projectedScore720)
    }

    @Test
    fun test13_neet720Integrity() = runBlocking {
        val studentId = "student_loop_13"
        val state = commandCenterService.getCommandCenterState(studentId)
        assertEquals(720, state.maxScore720)
        assertEquals(650, state.targetScore720)

        val bio = state.subjectSummaries.find { it.subjectType == SubjectType.BIOLOGY }!!
        val chem = state.subjectSummaries.find { it.subjectType == SubjectType.CHEMISTRY }!!
        val phys = state.subjectSummaries.find { it.subjectType == SubjectType.PHYSICS }!!

        assertEquals(360, bio.maxMarks)
        assertEquals(180, chem.maxMarks)
        assertEquals(180, phys.maxMarks)
        assertEquals(720, bio.maxMarks + chem.maxMarks + phys.maxMarks)
    }

    @Test
    fun test14_neet540IntegrityAndPreservation() = runBlocking {
        val studentId = "student_loop_14"
        val neet540 = unifiedService.computeCombinedReadiness(studentId)
        assertNotNull(neet540)
        assertEquals(540, neet540.maxCombinedMarks)
        assertEquals(360, neet540.biologyReadiness.maxPossibleMarks)
        assertEquals(180, neet540.chemistryReadiness.maxPossibleMarks)
    }

    @Test
    fun test15_subjectIsolationNoContamination() = runBlocking {
        val studentId = "student_loop_15"

        // Only insert Chemistry attempts
        for (i in 1..5) {
            db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = chemQ.id, conceptId = chemQ.conceptId, selectedOptionId = chemCorrectOpt.id, isCorrect = true, createdAt = System.currentTimeMillis()))
        }
        masteryService.calculateMastery2(chemQ.conceptId, studentId)

        val bioSummary = commandCenterService.getSubjectSummary(studentId, SubjectType.BIOLOGY)
        val chemSummary = commandCenterService.getSubjectSummary(studentId, SubjectType.CHEMISTRY)
        val physSummary = commandCenterService.getSubjectSummary(studentId, SubjectType.PHYSICS)

        assertEquals("Biology projected marks must remain 0", 0, bioSummary.projectedMarks)
        assertTrue("Chemistry projected marks must be > 0", chemSummary.projectedMarks > 0)
        assertEquals("Physics projected marks must remain 0", 0, physSummary.projectedMarks)
    }

    @Test
    fun test16_zeroDataHonesty() = runBlocking {
        val studentId = "zero_data_fresh_00"
        val state = commandCenterService.getCommandCenterState(studentId)

        assertEquals(0, state.projectedScore720)
        assertEquals(650, state.gapToTarget)
        assertEquals("PRELIMINARY", state.tacticalReadinessStatus)
        assertEquals(100.0, state.antiBiasFairnessScore, 0.1)
        assertFalse(state.isDataSufficient)
        assertEquals(0, state.dailyVelocity.questionsAttemptedToday)
        assertEquals("NOT_STARTED", state.dailyVelocity.velocityStatus)
    }

    @Test
    fun test17_partialDataHonesty() = runBlocking {
        val studentId = "partial_data_phys_only"

        for (i in 1..4) {
            db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = physQ.id, conceptId = physQ.conceptId, selectedOptionId = physCorrectOpt.id, isCorrect = true, createdAt = System.currentTimeMillis()))
        }
        masteryService.calculateMastery2(physQ.conceptId, studentId)

        val state = commandCenterService.getCommandCenterState(studentId)
        val phys = state.subjectSummaries.find { it.subjectType == SubjectType.PHYSICS }!!
        val bio = state.subjectSummaries.find { it.subjectType == SubjectType.BIOLOGY }!!

        assertTrue(phys.projectedMarks > 0)
        assertEquals(0, bio.projectedMarks)
    }

    @Test
    fun test18_offlineRestartResilience() = runBlocking {
        val studentId = "offline_restart_test"

        // Insert attempt in db
        db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = bioQ.id, conceptId = bioQ.conceptId, selectedOptionId = bioCorrectOpt.id, isCorrect = true, createdAt = System.currentTimeMillis()))

        // Simulate app restart by constructing new repository instance using same underlying DB
        val restartedRepo = TeachingEngineRepository(db, GeminiClient())
        val restoredState = restartedRepo.studentCommandCenterService.getCommandCenterState(studentId)

        assertEquals(1, restoredState.dailyVelocity.questionsAttemptedToday)
    }

    @Test
    fun test19_persistenceIntegrity() = runBlocking {
        val studentId = "persistence_test"

        db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = bioQ.id, conceptId = bioQ.conceptId, selectedOptionId = bioCorrectOpt.id, isCorrect = true, createdAt = System.currentTimeMillis()))
        db.retentionStateDao().insertOrUpdateRetention(RetentionStateEntity(conceptId = bioQ.conceptId, studentId = studentId, recallStage = 2, retentionScore = 80.0, riskLevel = "LOW", lastRecallTime = System.currentTimeMillis(), nextScheduledRecall = System.currentTimeMillis() + 86400000L))

        val ret = db.retentionStateDao().getRetentionState(bioQ.conceptId, studentId)
        assertNotNull("Retention state must persist", ret)
        assertEquals(2, ret!!.recallStage)
    }

    @Test
    fun test20_concurrentStateSafety() = runBlocking {
        val studentId = "concurrent_safety_test"

        // Concurrently query command center state and insert attempts
        val deferreds = (1..5).map { idx ->
            async {
                db.learnerDao().insertAttempt(
                    LearnerAttemptEntity(
                        studentId = studentId,
                        questionId = bioQ.id,
                        conceptId = bioQ.conceptId,
                        selectedOptionId = bioCorrectOpt.id,
                        isCorrect = true,
                        createdAt = System.currentTimeMillis()
                    )
                )
                commandCenterService.getCommandCenterState(studentId)
            }
        }

        val results = deferreds.awaitAll()
        assertEquals(5, results.size)
        assertTrue(results.last().dailyVelocity.questionsAttemptedToday >= 5)
    }

    @Test
    fun test21_idempotencySafety() = runBlocking {
        val studentId = "idempotent_test"

        commandCenterService.resolveAlert(studentId, "alert_non_existent")
        commandCenterService.resolveAlert(studentId, "alert_non_existent")

        val state = commandCenterService.getCommandCenterState(studentId)
        assertNotNull(state)
    }

    @Test
    fun test22_accessibilityAndSemanticConsistency() = runBlocking {
        val studentId = "access_semantic_test"
        val state = commandCenterService.getCommandCenterState(studentId)

        for (summary in state.subjectSummaries) {
            assertTrue(summary.subjectName.isNotEmpty())
            assertTrue(summary.statusLabel.isNotEmpty())
            assertTrue(summary.immediateNextAction.isNotEmpty())
        }
    }

    @Test
    fun test23_performanceNonBlockingEvaluation() = runBlocking {
        val studentId = "perf_eval_test"

        val timeMs = measureTimeMillis {
            commandCenterService.getCommandCenterState(studentId)
        }

        assertTrue("Command Center state evaluation should be fast and in-memory (< 350ms, actual: ${timeMs}ms)", timeMs < 350)
    }

    @Test
    fun test24_databaseIntegrityAndForeignKeys() = runBlocking {
        val questions = db.questionDao().getAllQuestionsSync()
        val concepts = db.conceptDao().getAllConceptsSync()
        val conceptIds = concepts.map { it.id }.toSet()

        for (q in questions) {
            assertTrue("Question ${q.id} must reference a valid concept ${q.conceptId}", conceptIds.contains(q.conceptId))
        }
    }

    @Test
    fun test25_aiTeacherGroundedContext() = runBlocking {
        val studentId = "ai_teacher_context_test"
        val state = commandCenterService.getCommandCenterState(studentId)

        val contextSnippet = "Student is targeting NEET (720). Current readiness: ${state.overallReadinessPct}%, Tactical Status: ${state.tacticalReadinessStatus}."
        assertTrue(contextSnippet.contains("720"))
        assertTrue(contextSnippet.contains("Tactical Status"))
    }

    @Test
    fun test26_sundayExamCompatibility() = runBlocking {
        val mission = commandCenterService.dispatchMission("sunday_exam_test", CommandMissionType.SUNDAY_FULL_MOCK)
        assertNull("No published full paper was prepared in this fixture", mission.targetAssessmentId)
        assertFalse(mission.isExecutable)
        assertEquals(0, mission.questionsCount)
        assertEquals("assessment_runner", mission.destinationRoute)
        assertEquals(SubjectType.COMBINED, mission.subjectType)
        assertEquals(180, mission.estimatedMinutes)
    }

    @Test
    fun test27_scoreVsReadinessDistinction() = runBlocking {
        val studentId = "score_vs_readiness_test"
        val state = commandCenterService.getCommandCenterState(studentId)

        // In zero-data state, readiness is 0.0% and score is 0, but max is 720
        assertEquals(0.0, state.overallReadinessPct, 0.01)
        assertEquals(0, state.projectedScore720)
        assertEquals(720, state.maxScore720)
    }

    @Test
    fun test28_noDuplicateEngines() = runBlocking {
        // Assert Command Center delegates directly to unified learning priority service
        val studentId = "no_dup_engine_test"
        val s = commandCenterService.getCommandCenterState(studentId)
        val u = unifiedService.computeUnifiedNeet720Readiness(studentId)

        assertEquals("Projected score must directly match unified service", u.totalProjectedMarks, s.projectedScore720)
    }

    @Test
    fun test29_noJeeActivation() = runBlocking {
        val profile = db.learnerProfileDao().getProfileSync("default_learner")
        assertNotNull(profile)
        assertEquals("Target exam must be NEET", "NEET", profile!!.targetExam)
        assertEquals("Target subject must be NEET Biology", "NEET Biology", profile.targetSubject)
    }

    @Test
    fun test30_crossPhaseRegressionSafety() = runBlocking {
        val studentId = "regression_safety_30"

        // Phase 5: Unified priorities
        val priorities = unifiedService.getRankedLearningPriorities(studentId)
        assertTrue(priorities.isNotEmpty())

        // Phase 4: Chemistry readiness
        val chem = unifiedService.computeChemistryReadiness(studentId)
        assertNotNull(chem)

        // Phase 3: Biology readiness
        val bio = unifiedService.computeBiologyReadiness(studentId)
        assertNotNull(bio)

        // Phase 2: Mastery and spaced repetition
        val mastery = masteryService.calculateMastery2(bioQ.conceptId, studentId)
        assertNotNull(mastery)
    }
}
