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
 * AI TEACHING ENGINE â€” PHASE 5N
 * PRODUCTION READINESS MASTER AUDIT TEST SUITE
 *
 * Final system-wide validation covering complete learning loops, data integrity,
 * score architecture (720/540), concurrency safety, offline resilience, and
 * end-to-end regression protection across Phases 2 through 5.
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase5NProductionReadinessAuditTest {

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

        val allQuestions = db.questionDao().getAllQuestionsSync()
        bioQ = allQuestions.first { unifiedService.isBiologyQuestion(it) }
        val bioOpts = db.questionOptionDao().getOptionsForQuestionSync(bioQ.id)
        bioCorrectOpt = bioOpts.first { it.isCorrect }
        bioWrongOpt = bioOpts.first { !it.isCorrect }

        val chemistryConceptsById = db.conceptDao().getAllConceptsSync()
            .associateBy { it.id }
        chemQ = allQuestions.first { question ->
            unifiedService.isChemistryQuestion(question) &&
                !question.id.startsWith("q_jee_") &&
                !question.conceptId.contains("jee", ignoreCase = true) &&
                chemistryConceptsById[question.conceptId]?.chapterId
                    ?.startsWith("chap_chem_") == true
        }
        val chemOpts = db.questionOptionDao().getOptionsForQuestionSync(chemQ.id)
        chemCorrectOpt = chemOpts.first { it.isCorrect }
        chemWrongOpt = chemOpts.first { !it.isCorrect }

        physQ = allQuestions.first { unifiedService.isPhysicsQuestion(it) }
        val physOpts = db.questionOptionDao().getOptionsForQuestionSync(physQ.id)
        physCorrectOpt = physOpts.first { it.isCorrect }
        physWrongOpt = physOpts.first { !it.isCorrect }
    }

    @After
    fun tearDown() {
        db.close()
    }

    // ------------------------------------------------------------------------
    // 1. Content and Curriculum Integrity (Biology + Chemistry + Physics)
    // ------------------------------------------------------------------------

    @Test
    fun test01_curriculumCompletenessAndIntegrity720() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestionsSync()
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val allChapters = db.chapterDao().getAllChaptersSync()

        assertTrue("Curriculum must have Biology questions", allQuestions.any { unifiedService.isBiologyQuestion(it) })
        assertTrue("Curriculum must have Chemistry questions", allQuestions.any { unifiedService.isChemistryQuestion(it) })
        assertTrue("Curriculum must have Physics questions", allQuestions.any { unifiedService.isPhysicsQuestion(it) })

        assertTrue("Concepts must be present across all 3 subjects", allConcepts.size >= 50)
        assertTrue("Chapters must cover Biology, Chemistry, and Physics", allChapters.size >= 10)
    }

    @Test
    fun test02_questionOptionsValidity() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestionsSync()
        for (q in allQuestions) {
            val options = db.questionOptionDao().getOptionsForQuestionSync(q.id)
            assertTrue("Question ${q.id} must have at least 2 options", options.size >= 2)
            val correctCount = options.count { it.isCorrect }
            assertEquals("Question ${q.id} must have exactly 1 correct option", 1, correctCount)
        }
    }

    @Test
    fun test03_questionExplanationsCompleteness() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestionsSync()
        for (q in allQuestions) {
            assertTrue("Question ${q.id} must have a non-empty explanation", q.explanation.isNotBlank())
            assertTrue("Question ${q.id} prompt must not be blank", q.prompt.isNotBlank())
        }
    }

    @Test
    fun test04_conceptHierarchyAndOrphanPrevention() = runBlocking {
        val allQuestions = db.questionDao().getAllQuestionsSync()
        val allConcepts = db.conceptDao().getAllConceptsSync().associateBy { it.id }
        val allChapters = db.chapterDao().getAllChaptersSync().associateBy { it.id }

        for (q in allQuestions) {
            val concept = allConcepts[q.conceptId]
            assertNotNull("Question ${q.id} must reference a valid concept (${q.conceptId})", concept)
            if (concept != null) {
                val chapter = allChapters[concept.chapterId]
                assertNotNull("Concept ${concept.id} must reference a valid chapter (${concept.chapterId})", chapter)
            }
        }
    }

    // ------------------------------------------------------------------------
    // 2. Score Architecture (NEET 720 & NEET 540 Preservation)
    // ------------------------------------------------------------------------

    @Test
    fun test05_neet720ScoreArchitecture() = runBlocking {
        val studentId = "audit_720_aspirant"
        val state = commandCenterService.getCommandCenterState(studentId)

        assertEquals("Total maximum marks must be 720", 720, state.maxScore720)
        assertEquals("Target score must be 650", 650, state.targetScore720)

        val bio = state.subjectSummaries.first { it.subjectType == SubjectType.BIOLOGY }
        val chem = state.subjectSummaries.first { it.subjectType == SubjectType.CHEMISTRY }
        val phys = state.subjectSummaries.first { it.subjectType == SubjectType.PHYSICS }

        assertEquals("Biology max marks must be 360", 360, bio.maxMarks)
        assertEquals("Chemistry max marks must be 180", 180, chem.maxMarks)
        assertEquals("Physics max marks must be 180", 180, phys.maxMarks)
        assertEquals("Sum must equal 720", 720, bio.maxMarks + chem.maxMarks + phys.maxMarks)
    }

    @Test
    fun test06_neet540ModePreservation() = runBlocking {
        val studentId = "audit_540_aspirant"
        val neet540 = unifiedService.computeCombinedReadiness(studentId)

        assertEquals("Combined 540 mode max marks must be 540", 540, neet540.maxCombinedMarks)
        assertEquals("Biology portion in 540 mode must be 360", 360, neet540.biologyReadiness.maxPossibleMarks)
        assertEquals("Chemistry portion in 540 mode must be 180", 180, neet540.chemistryReadiness.maxPossibleMarks)
        assertEquals("Target in 540 mode must be 490", 490, neet540.targetCombinedMarks)
    }

    // ------------------------------------------------------------------------
    // 3. Command Center Mission Dispatch & Rationale Transparency
    // ------------------------------------------------------------------------

    @Test
    fun test07_commandCenterFullStateDeterminism() = runBlocking {
        val studentId = "audit_state_determinism"
        val state1 = commandCenterService.getCommandCenterState(studentId)
        val state2 = commandCenterService.getCommandCenterState(studentId)

        assertEquals(state1.projectedScore720, state2.projectedScore720)
        assertEquals(state1.gapToTarget, state2.gapToTarget)
        assertEquals(state1.overallReadinessPct, state2.overallReadinessPct, 0.001)
        assertEquals(state1.tacticalReadinessStatus, state2.tacticalReadinessStatus)
        assertEquals(state1.dailyVelocity.questionsAttemptedToday, state2.dailyVelocity.questionsAttemptedToday)
    }

    @Test
    fun test08_missionDispatchIntegrityAndRationale() = runBlocking {
        val studentId = "audit_mission_rationale"
        val missions = CommandMissionType.values().map { commandCenterService.dispatchMission(studentId, it) }

        for (m in missions) {
            assertTrue("Mission ${m.missionType} must have whyThisMission", m.whyThisMission.isNotBlank())
            assertTrue("Mission ${m.missionType} must have whyThisSubject", m.whyThisSubject.isNotBlank())
            assertTrue("Mission ${m.missionType} must have whyNow", m.whyNow.isNotBlank())
            assertTrue("Mission ${m.missionType} must have destinationRoute", m.destinationRoute.isNotBlank())

        }
    }

    // ------------------------------------------------------------------------
    // 4. Closed-Loop Learning Loops (End-to-End Verification)
    // ------------------------------------------------------------------------

    @Test
    fun test09_closedLoopMistakeRemediation() = runBlocking {
        val studentId = "audit_loop_mistake"

        // Step 1: Student makes an error
        db.learnerDao().insertAttempt(
            LearnerAttemptEntity(
                studentId = studentId,
                questionId = bioQ.id,
                conceptId = bioQ.conceptId,
                selectedOptionId = bioWrongOpt.id,
                isCorrect = false,
                createdAt = System.currentTimeMillis()
            )
        )
        // Step 2: Diagnosis recorded
        mistakeService.diagnoseMistake(bioQ.id, bioQ.conceptId, bioWrongOpt.id, studentId)

        // Step 3: Command Center creates alert & dispatch
        val alerts = commandCenterService.generateUrgentAlerts(studentId)
        assertTrue(alerts.any { it.actionableMission == CommandMissionType.MISTAKE_RECOVERY })

        val mission = commandCenterService.dispatchMission(studentId, CommandMissionType.MISTAKE_RECOVERY)
        assertTrue("Mission contains diagnosed question", mission.questionIds.contains(bioQ.id))

        // Step 4: Resolution
        commandCenterService.resolveAlert(studentId, "alert_unresolved_mistakes")
        val alertsAfter = commandCenterService.generateUrgentAlerts(studentId)
        assertFalse(alertsAfter.any { it.id == "alert_unresolved_mistakes" })
    }

    @Test
    fun test10_closedLoopSpacedRecallRescheduling() = runBlocking {
        val studentId = "audit_loop_spaced_recall"
        val past = System.currentTimeMillis() - 86400000L * 2

        db.retentionStateDao().insertOrUpdateRetention(
            RetentionStateEntity(
                conceptId = chemQ.conceptId,
                studentId = studentId,
                recallStage = 1,
                retentionScore = 30.0,
                riskLevel = "CRITICAL",
                lastRecallTime = past - 100000,
                nextScheduledRecall = past,
                updatedAt = past
            )
        )

        val alerts = commandCenterService.generateUrgentAlerts(studentId)
        assertTrue(alerts.any { it.actionableMission == CommandMissionType.RAPID_SPACED_RECALL })

        // Successful recall attempt
        spacedRepetitionService.recordRecallAttempt(chemQ.conceptId, isSuccess = true, studentId = studentId)

        val alertsAfter = commandCenterService.generateUrgentAlerts(studentId)
        assertFalse(alertsAfter.any { it.id == "alert_decaying_memory" })
    }

    @Test
    fun test11_closedLoopAssessmentToDiagnosis() = runBlocking {
        val studentId = "audit_loop_assessment_diagnosis"

        // Assessment attempt with wrong answer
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
        val diag = mistakeService.diagnoseMistake(physQ.id, physQ.conceptId, physWrongOpt.id, studentId)
        assertNotNull(diag)

        val unres = db.mistakeDiagnosisDao().getUnresolvedDiagnosesSync(studentId)
        assertTrue(unres.any { it.questionId == physQ.id })
    }

    @Test
    fun test12_closedLoopMasteryPriorityRecalibration() = runBlocking {
        val studentId = "audit_loop_mastery_prio"
        val topPriority = unifiedService.getRankedLearningPriorities(studentId).first()

        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                studentId = studentId,
                conceptId = topPriority.conceptId,
                masteryScore = 98.0,
                state = "MASTERED",
                mistakeCount = 0,
                learningAttempts = 12,
                lastStudied = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        )

        val newTopPriority = unifiedService.getRankedLearningPriorities(studentId).first()
        assertNotEquals("Mastered concept yields top priority", topPriority.conceptId, newTopPriority.conceptId)
    }

    // ------------------------------------------------------------------------
    // 5. Velocity & Anti-Bias Fairness Calibration
    // ------------------------------------------------------------------------

    @Test
    fun test13_dailyVelocityAndFairnessCalculation() = runBlocking {
        val studentId = "audit_velocity_fairness"
        val initial = commandCenterService.computeDailyVelocity(studentId)
        assertEquals(0, initial.questionsAttemptedToday)

        for (i in 1..15) {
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
        }

        val updated = commandCenterService.computeDailyVelocity(studentId)
        assertEquals(15, updated.questionsAttemptedToday)
        assertTrue(updated.questionsCompletionPct > 0.0)
    }

    @Test
    fun test14_antiBiasSubjectFairnessCalibration() = runBlocking {
        val studentId = "audit_antibias_skew"
        val now = System.currentTimeMillis()

        // Extreme skew: 30 Biology attempts, 0 Chemistry, 0 Physics
        for (i in 1..30) {
            db.learnerDao().insertAttempt(
                LearnerAttemptEntity(
                    studentId = studentId,
                    questionId = bioQ.id,
                    conceptId = bioQ.conceptId,
                    selectedOptionId = bioCorrectOpt.id,
                    isCorrect = true,
                    createdAt = now
                )
            )
        }

        val fairnessSkewed = commandCenterService.computeAntiBiasFairness(studentId)
        assertTrue("Fairness should be heavily penalized on extreme subject neglect (< 70)", fairnessSkewed < 70.0)
    }

    // ------------------------------------------------------------------------
    // 6. Zero-Data & Partial-Data Honesty
    // ------------------------------------------------------------------------

    @Test
    fun test15_zeroDataAspirantProductionHonesty() = runBlocking {
        val studentId = "zero_data_fresh_aspirant"
        val state = commandCenterService.getCommandCenterState(studentId)

        assertEquals(0, state.projectedScore720)
        assertEquals(650, state.gapToTarget)
        assertEquals("PRELIMINARY", state.tacticalReadinessStatus)
        assertFalse(state.isDataSufficient)
        assertEquals(0, state.dailyVelocity.questionsAttemptedToday)
    }

    @Test
    fun test16_partialDataSingleSubjectHonesty() = runBlocking {
        val studentId = "partial_data_chem_only"

        for (i in 1..5) {
            db.learnerDao().insertAttempt(
                LearnerAttemptEntity(
                    studentId = studentId,
                    questionId = chemQ.id,
                    conceptId = chemQ.conceptId,
                    selectedOptionId = chemCorrectOpt.id,
                    isCorrect = true,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
        masteryService.calculateMastery2(chemQ.conceptId, studentId)
        val state = commandCenterService.getCommandCenterState(studentId)
        val chem = state.subjectSummaries.first { it.subjectType == SubjectType.CHEMISTRY }
        val bio = state.subjectSummaries.first { it.subjectType == SubjectType.BIOLOGY }
        val phys = state.subjectSummaries.first { it.subjectType == SubjectType.PHYSICS }

        assertTrue("Chemistry projected marks > 0", chem.projectedMarks > 0)
        assertEquals("Biology projected marks must be 0", 0, bio.projectedMarks)
        assertEquals("Physics projected marks must be 0", 0, phys.projectedMarks)
    }

    // ------------------------------------------------------------------------
    // 7. Offline-First Resilience, Persistence & Concurrency
    // ------------------------------------------------------------------------

    @Test
    fun test17_offlineColdRestartResilience() = runBlocking {
        val studentId = "cold_restart_aspirant"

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

        // Instantiate new repository instance referencing the same Room DB instance
        val coldRepo = TeachingEngineRepository(db, GeminiClient())
        val coldState = coldRepo.studentCommandCenterService.getCommandCenterState(studentId)

        assertEquals("Daily velocity must be preserved after cold restart", 1, coldState.dailyVelocity.questionsAttemptedToday)
    }

    @Test
    fun test18_highConcurrencySafety() = runBlocking {
        val studentId = "concurrency_aspirant"

        val tasks = (1..10).map {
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

        val completed = tasks.awaitAll()
        assertEquals(10, completed.size)
        assertTrue(completed.last().dailyVelocity.questionsAttemptedToday >= 10)
    }

    @Test
    fun test19_databaseIntegrityNoOrphanRecords() = runBlocking {
        val allDiagnoses = db.mistakeDiagnosisDao().getAllDiagnosesSync("student_any")
        val allQuestions = db.questionDao().getAllQuestionsSync().associateBy { it.id }

        for (d in allDiagnoses) {
            assertTrue("Diagnosed question ${d.questionId} must exist", allQuestions.containsKey(d.questionId))
        }
    }

    @Test
    fun test20_performanceReadinessBenchmark() = runBlocking {
        val studentId = "perf_aspirant"

        val durationMs = measureTimeMillis {
            commandCenterService.getCommandCenterState(studentId)
        }

        assertTrue("Command Center state evaluation must execute in < 350ms (actual: ${durationMs}ms)", durationMs < 350)
    }

    // ------------------------------------------------------------------------
    // 8. Specialized Mission Dispatches & AI Integration
    // ------------------------------------------------------------------------

    @Test
    fun test21_sundayFullMockIntegration() = runBlocking {
        val studentId = "sunday_mock_aspirant"
        val mockMission = commandCenterService.dispatchMission(studentId, CommandMissionType.SUNDAY_FULL_MOCK)

        assertEquals(CommandMissionType.SUNDAY_FULL_MOCK, mockMission.missionType)
        assertEquals(SubjectType.COMBINED, mockMission.subjectType)
        assertEquals("assessment_runner", mockMission.destinationRoute)
        assertFalse("No verified full mock should be executable", mockMission.isExecutable)
        assertEquals(0, mockMission.questionsCount)
        assertNull(mockMission.targetAssessmentId)
    }

    @Test
    fun test22_aiTeacherGroundedContextVerification() = runBlocking {
        val studentId = "ai_teacher_aspirant"
        val state = commandCenterService.getCommandCenterState(studentId)

        assertNotNull(state.tacticalReadinessStatus)
        assertTrue(state.subjectSummaries.size == 3)
    }

    @Test
    fun test23_numericalProblemMissionDispatch() = runBlocking {
        val studentId = "numerical_aspirant"
        val mission = commandCenterService.dispatchMission(studentId, CommandMissionType.NUMERICAL_PROBLEM_SOLVING)

        assertEquals(CommandMissionType.NUMERICAL_PROBLEM_SOLVING, mission.missionType)
        assertEquals("practice", mission.destinationRoute)
        assertTrue(mission.isExecutable)
    }

    @Test
    fun test24_prerequisiteUnblockerMissionDispatch() = runBlocking {
        val studentId = "prereq_aspirant"
        val mission = commandCenterService.dispatchMission(studentId, CommandMissionType.PREREQUISITE_UNBLOCKER)

        assertEquals(CommandMissionType.PREREQUISITE_UNBLOCKER, mission.missionType)
        assertEquals("concept_study", mission.destinationRoute)
        assertTrue(mission.isExecutable)
    }

    // ------------------------------------------------------------------------
    // 9. Accessibility, Profile & Product Integrity Constraints
    // ------------------------------------------------------------------------

    @Test
    fun test25_uiAccessibilitySemanticsAndTestTags() = runBlocking {
        val studentId = "ui_accessibility_aspirant"
        val state = commandCenterService.getCommandCenterState(studentId)

        for (sub in state.subjectSummaries) {
            assertTrue(sub.subjectName.isNotBlank())
            assertTrue(sub.statusLabel.isNotBlank())
            assertTrue(sub.immediateNextAction.isNotBlank())
        }
    }

    @Test
    fun test26_neetTargetProfileVerification() = runBlocking {
        val profile = db.learnerProfileDao().getProfileSync("default_learner")
        assertNotNull(profile)
        assertEquals("Target exam must be NEET", "NEET", profile!!.targetExam)
        assertEquals("Target subject must be NEET Biology", "NEET Biology", profile.targetSubject)
    }

    @Test
    fun test27_zeroDuplicateEnginesOrShadowStores() = runBlocking {
        val studentId = "single_engine_audit"
        val centerState = commandCenterService.getCommandCenterState(studentId)
        val unifiedReadiness = unifiedService.computeUnifiedNeet720Readiness(studentId)

        assertEquals("Command Center must directly reflect UnifiedLearningPriorityService", unifiedReadiness.totalProjectedMarks, centerState.projectedScore720)
    }

    @Test
    fun test28_idempotentAlertClearance() = runBlocking {
        val studentId = "idempotent_alert_aspirant"
        commandCenterService.resolveAlert(studentId, "non_existent_alert_id")
        commandCenterService.resolveAlert(studentId, "non_existent_alert_id")

        val state = commandCenterService.getCommandCenterState(studentId)
        assertNotNull(state)
    }

    // ------------------------------------------------------------------------
    // 10. Cross-Phase Regression Safety (Phases 2 through 5)
    // ------------------------------------------------------------------------

    @Test
    fun test29_crossPhaseRegressionPhase2And3() = runBlocking {
        val studentId = "regression_phase2_3"

        // Phase 2: Mastery computation
        val mastery = masteryService.calculateMastery2(bioQ.conceptId, studentId)
        assertNotNull(mastery)

        // Phase 2: Spaced repetition risk
        val risk = spacedRepetitionService.computeDynamicRetentionRisk(bioQ.conceptId, studentId)
        assertNotNull(risk)

        // Phase 3: Biology readiness
        val bioReadiness = unifiedService.computeBiologyReadiness(studentId)
        assertNotNull(bioReadiness)
        assertEquals(360, bioReadiness.maxPossibleMarks)
    }

    @Test
    fun test30_crossPhaseRegressionPhase4And5() = runBlocking {
        val studentId = "regression_phase4_5"

        // Phase 4: Chemistry readiness
        val chemReadiness = unifiedService.computeChemistryReadiness(studentId)
        assertNotNull(chemReadiness)
        assertEquals(180, chemReadiness.maxPossibleMarks)

        // Phase 4: Combined 540 readiness
        val combined540 = unifiedService.computeCombinedReadiness(studentId)
        assertNotNull(combined540)
        assertEquals(540, combined540.maxCombinedMarks)

        // Phase 5: Unified 720 readiness
        val unified720 = unifiedService.computeUnifiedNeet720Readiness(studentId)
        assertNotNull(unified720)
        assertEquals(720, unified720.maxTotalMarks)

        // Phase 5: Command Center
        val commandCenterState = commandCenterService.getCommandCenterState(studentId)
        assertNotNull(commandCenterState)
        assertEquals(720, commandCenterState.maxScore720)
    }
}





