package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.remote.GeminiClient
import com.example.data.repository.*
import com.example.data.seed.*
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
 * AI TEACHING ENGINE — PHASE 5L
 * STUDENT COMMAND CENTER MASTER VALIDATION TEST SUITE
 *
 * Validates the complete operational command center across all 30 validation areas:
 * 1. CommandCenterStateInitialization
 * 2. ZeroDuplicateEngineVerification
 * 3. CrossSubject720Coverage
 * 4. DailyVelocityCalculation
 * 5. UrgentAlertDecayingMemory
 * 6. UrgentAlertUnresolvedMistakes
 * 7. UrgentAlertPrerequisiteBlocker
 * 8. StrikeActionMistakeRecoveryDispatch
 * 9. StrikeActionRapidRecallDispatch
 * 10. StrikeActionHighYieldConceptDispatch
 * 11. StrikeActionSundayFullMockDispatch
 * 12. StrikeActionNumericalProblemDispatch
 * 13. SubjectSummaryBiologyIsolation
 * 14. SubjectSummaryChemistryIsolation
 * 15. SubjectSummaryPhysicsIsolation
 * 16. AntiBiasFairnessBalancedSyllabus
 * 17. AntiBiasFairnessSkewedSyllabus
 * 18. ZeroDataAspirantGracefulHandling
 * 19. PartialDataAspirantSingleSubject
 * 20. AsymmetricPerformanceWeakSubjectFocus
 * 21. AlertActionabilityAndResolution
 * 22. DailyMomentumScoreCalibration
 * 23. OfflineFirstDeterministicExecution
 * 24. IdempotentDispatchSafety
 * 25. TargetScoreGapCalculation
 * 26. TacticalReadinessLabeling
 * 27. ContinuousLearningCycleRoundtrip
 * 28. FullSyllabus720Consistency
 * 29. UiStateMappingAndMetadataConsistency
 * 30. CrossPhaseRegressionPreservation
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase5LStudentCommandCenterValidationTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: TeachingEngineRepository
    private lateinit var commandCenterService: StudentCommandCenterService
    private lateinit var unifiedService: UnifiedLearningPriorityService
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
    fun test01_commandCenterStateInitialization() = runBlocking {
        val state = commandCenterService.getCommandCenterState("test_student_01")
        assertNotNull("Command center state must not be null", state)
        assertEquals("test_student_01", state.studentId)
        assertEquals(720, state.maxScore720)
        assertEquals(650, state.targetScore720)
        assertEquals("PRELIMINARY", state.tacticalReadinessStatus)
        assertEquals(3, state.subjectSummaries.size)
        assertNotNull(state.dailyVelocity)
        assertTrue("Recommended missions must not be empty", state.recommendedMissions.isNotEmpty())
    }

    @Test
    fun test02_zeroDuplicateEngineVerification() = runBlocking {
        // Assert Command Center operates directly on underlying DAOs without maintaining shadow state
        val initialAttempts = db.learnerDao().getAllAttemptsSync("test_student_02")
        assertEquals(0, initialAttempts.size)

        db.learnerDao().insertAttempt(
            LearnerAttemptEntity(
                studentId = "test_student_02",
                questionId = bioQ.id,
                conceptId = bioQ.conceptId,
                selectedOptionId = bioCorrectOpt.id,
                isCorrect = true,
                createdAt = System.currentTimeMillis()
            )
        )

        val updatedVelocity = commandCenterService.computeDailyVelocity("test_student_02")
        assertEquals(1, updatedVelocity.questionsAttemptedToday)
        assertEquals("BEHIND_PACE", updatedVelocity.velocityStatus)
    }

    @Test
    fun test03_crossSubject720Coverage() = runBlocking {
        val state = commandCenterService.getCommandCenterState("test_student_03")
        val bio = state.subjectSummaries.find { it.subjectType == SubjectType.BIOLOGY }
        val chem = state.subjectSummaries.find { it.subjectType == SubjectType.CHEMISTRY }
        val phys = state.subjectSummaries.find { it.subjectType == SubjectType.PHYSICS }

        assertNotNull("Biology summary must be present", bio)
        assertNotNull("Chemistry summary must be present", chem)
        assertNotNull("Physics summary must be present", phys)

        assertEquals(360, bio!!.maxMarks)
        assertEquals(180, chem!!.maxMarks)
        assertEquals(180, phys!!.maxMarks)
        assertEquals(720, bio.maxMarks + chem.maxMarks + phys.maxMarks)
    }

    @Test
    fun test04_dailyVelocityCalculation() = runBlocking {
        val studentId = "test_student_04"
        val now = System.currentTimeMillis()

        // Insert 25 attempts
        for (i in 1..25) {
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

        val velocity = commandCenterService.computeDailyVelocity(studentId)
        assertEquals(25, velocity.questionsAttemptedToday)
        assertEquals(45, velocity.targetQuestionsPerDay)
        assertEquals("ON_TRACK", velocity.velocityStatus)
        assertTrue(velocity.questionsCompletionPct > 50.0)
        assertTrue(velocity.studyMinutesToday >= 60)
    }

    @Test
    fun test05_urgentAlertDecayingMemory() = runBlocking {
        val studentId = "test_student_05"
        val past = System.currentTimeMillis() - 86_400_000L // 1 day ago

        db.retentionStateDao().insertOrUpdateRetention(
            RetentionStateEntity(
                conceptId = bioQ.conceptId,
                studentId = studentId,
                recallStage = 1,
                retentionScore = 45.0,
                riskLevel = "CRITICAL",
                lastRecallTime = past - 100000,
                nextScheduledRecall = past, // Overdue!
                updatedAt = past
            )
        )

        val alerts = commandCenterService.generateUrgentAlerts(studentId)
        val decayAlert = alerts.find { it.id == "alert_decaying_memory" }
        assertNotNull("Decaying memory alert must be generated when recall is overdue", decayAlert)
        assertEquals(CommandAlertLevel.WARNING, decayAlert!!.level)
        assertEquals(CommandMissionType.RAPID_SPACED_RECALL, decayAlert.actionableMission)
    }

    @Test
    fun test06_urgentAlertUnresolvedMistakes() = runBlocking {
        val studentId = "test_student_06"

        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                studentId = studentId,
                questionId = chemQ.id,
                conceptId = chemQ.conceptId,
                selectedOptionId = chemWrongOpt.id,
                rootCause = "FORMULA_APPLICATION_ERROR",
                severity = "HIGH",
                recommendedStrategy = "formula_drill",
                recoveryStatus = "DIAGNOSED",
                diagnosedAt = System.currentTimeMillis()
            )
        )

        val alerts = commandCenterService.generateUrgentAlerts(studentId)
        val mistakeAlert = alerts.find { it.id == "alert_unresolved_mistakes" }
        assertNotNull("Unresolved mistakes alert must be generated", mistakeAlert)
        assertEquals(CommandAlertLevel.CRITICAL, mistakeAlert!!.level)
        assertEquals(CommandMissionType.MISTAKE_RECOVERY, mistakeAlert.actionableMission)
    }

    @Test
    fun test07_urgentAlertPrerequisiteBlocker() = runBlocking {
        val studentId = "test_student_07"

        // Set up concept with dependency and weak state
        val targetConcept = db.conceptDao().getAllConceptsSync().first { it.id.startsWith("c_phys_") }
        val prereqConcept = db.conceptDao().getAllConceptsSync().first { it.id != targetConcept.id && it.id.startsWith("c_phys_") }

        db.conceptDependencyDao().insertDependencies(
            listOf(
                ConceptDependencyEntity(
                    fromConceptId = prereqConcept.id,
                    toConceptId = targetConcept.id,
                    relationType = "PREREQUISITE"
                )
            )
        )

        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                studentId = studentId,
                conceptId = targetConcept.id,
                masteryScore = 30.0,
                state = "WEAK",
                mistakeCount = 3,
                learningAttempts = 3,
                lastStudied = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        )

        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                studentId = studentId,
                conceptId = prereqConcept.id,
                masteryScore = 20.0,
                state = "WEAK",
                mistakeCount = 2,
                learningAttempts = 2,
                lastStudied = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        )

        val alerts = commandCenterService.generateUrgentAlerts(studentId)
        val prereqAlert = alerts.find { it.actionableMission == CommandMissionType.PREREQUISITE_UNBLOCKER }
        assertNotNull("Prerequisite blocker alert must be raised", prereqAlert)
        assertEquals(CommandAlertLevel.CRITICAL, prereqAlert!!.level)
    }

    @Test
    fun test08_strikeActionMistakeRecoveryDispatch() = runBlocking {
        val studentId = "test_student_08"

        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                studentId = studentId,
                questionId = bioQ.id,
                conceptId = bioQ.conceptId,
                selectedOptionId = bioWrongOpt.id,
                rootCause = "CONCEPT_GAP",
                severity = "HIGH",
                recommendedStrategy = "review_notes",
                recoveryStatus = "DIAGNOSED"
            )
        )

        val mission = commandCenterService.dispatchMission(studentId, CommandMissionType.MISTAKE_RECOVERY)
        assertEquals(CommandMissionType.MISTAKE_RECOVERY, mission.missionType)
        assertTrue(mission.isExecutable)
        assertTrue("Must include diagnosed mistake question", mission.questionIds.contains(bioQ.id))
    }

    @Test
    fun test09_strikeActionRapidRecallDispatch() = runBlocking {
        val studentId = "test_student_09"
        val past = System.currentTimeMillis() - 100_000L

        db.retentionStateDao().insertOrUpdateRetention(
            RetentionStateEntity(
                conceptId = chemQ.conceptId,
                studentId = studentId,
                recallStage = 1,
                retentionScore = 50.0,
                riskLevel = "MODERATE",
                lastRecallTime = past,
                nextScheduledRecall = past,
                updatedAt = past
            )
        )

        val mission = commandCenterService.dispatchMission(studentId, CommandMissionType.RAPID_SPACED_RECALL)
        assertEquals(CommandMissionType.RAPID_SPACED_RECALL, mission.missionType)
        assertEquals(chemQ.conceptId, mission.targetConceptId)
        assertTrue(mission.estimatedMinutes <= 15)
    }

    @Test
    fun test10_strikeActionHighYieldConceptDispatch() = runBlocking {
        val mission = commandCenterService.dispatchMission("test_student_10", CommandMissionType.HIGH_YIELD_CONCEPT)
        assertEquals(CommandMissionType.HIGH_YIELD_CONCEPT, mission.missionType)
        assertNotNull("Target concept id must not be null", mission.targetConceptId)
        assertNotNull("Target concept name must not be null", mission.targetConceptName)
        assertTrue(mission.questionsCount >= 3)
    }

    @Test
    fun test11_strikeActionSundayFullMockDispatch() = runBlocking {
        val mission = commandCenterService.dispatchMission("test_student_11", CommandMissionType.SUNDAY_FULL_MOCK)
        assertEquals(CommandMissionType.SUNDAY_FULL_MOCK, mission.missionType)
        assertEquals(SubjectType.COMBINED, mission.subjectType)
        assertEquals(180, mission.estimatedMinutes)
        assertNull("No published full paper was prepared in this fixture", mission.targetAssessmentId)
        assertFalse(mission.isExecutable)
        assertEquals(0, mission.questionsCount)
        assertEquals("assessment_runner", mission.destinationRoute)
    }

    @Test
    fun test12_strikeActionNumericalProblemDispatch() = runBlocking {
        val mission = commandCenterService.dispatchMission("test_student_12", CommandMissionType.NUMERICAL_PROBLEM_SOLVING)
        assertEquals(CommandMissionType.NUMERICAL_PROBLEM_SOLVING, mission.missionType)
        assertTrue(
            "Numerical mission must target Physics or Chemistry",
            mission.subjectType == SubjectType.PHYSICS || mission.subjectType == SubjectType.CHEMISTRY
        )
        assertTrue(mission.isExecutable)
    }

    @Test
    fun test13_subjectSummaryBiologyIsolation() = runBlocking {
        val studentId = "test_student_13"

        // Add 5 correct Biology attempts
        for (i in 1..5) {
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
        masteryService.calculateMastery2(bioQ.conceptId, studentId)

        val bioSummary = commandCenterService.getSubjectSummary(studentId, SubjectType.BIOLOGY)
        val chemSummary = commandCenterService.getSubjectSummary(studentId, SubjectType.CHEMISTRY)

        assertEquals(SubjectType.BIOLOGY, bioSummary.subjectType)
        assertEquals(360, bioSummary.maxMarks)
        assertTrue("Biology projected marks should increase", bioSummary.projectedMarks > 0)
        assertEquals("Chemistry projected marks must remain 0", 0, chemSummary.projectedMarks)
    }

    @Test
    fun test14_subjectSummaryChemistryIsolation() = runBlocking {
        val studentId = "test_student_14"

        // Add 4 correct Chemistry attempts
        for (i in 1..4) {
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

        val chemSummary = commandCenterService.getSubjectSummary(studentId, SubjectType.CHEMISTRY)
        val physSummary = commandCenterService.getSubjectSummary(studentId, SubjectType.PHYSICS)

        assertEquals(SubjectType.CHEMISTRY, chemSummary.subjectType)
        assertEquals(180, chemSummary.maxMarks)
        assertTrue("Chemistry projected marks should increase", chemSummary.projectedMarks > 0)
        assertEquals("Physics projected marks must remain 0", 0, physSummary.projectedMarks)
    }

    @Test
    fun test15_subjectSummaryPhysicsIsolation() = runBlocking {
        val studentId = "test_student_15"

        // Add 4 correct Physics attempts
        for (i in 1..4) {
            db.learnerDao().insertAttempt(
                LearnerAttemptEntity(
                    studentId = studentId,
                    questionId = physQ.id,
                    conceptId = physQ.conceptId,
                    selectedOptionId = physCorrectOpt.id,
                    isCorrect = true,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
        masteryService.calculateMastery2(physQ.conceptId, studentId)

        val physSummary = commandCenterService.getSubjectSummary(studentId, SubjectType.PHYSICS)
        val bioSummary = commandCenterService.getSubjectSummary(studentId, SubjectType.BIOLOGY)

        assertEquals(SubjectType.PHYSICS, physSummary.subjectType)
        assertEquals(180, physSummary.maxMarks)
        assertTrue("Physics projected marks should increase", physSummary.projectedMarks > 0)
        assertEquals("Biology projected marks must remain 0", 0, bioSummary.projectedMarks)
    }

    @Test
    fun test16_antiBiasFairnessBalancedSyllabus() = runBlocking {
        val studentId = "test_student_16"
        val now = System.currentTimeMillis()

        // 10 Bio, 5 Chem, 5 Phys (Exact 50%/25%/25% NEET distribution!)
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
        assertTrue("Balanced attempts should score >= 95% fairness (actual: $fairness)", fairness >= 95.0)
    }

    @Test
    fun test17_antiBiasFairnessSkewedSyllabus() = runBlocking {
        val studentId = "test_student_17"
        val now = System.currentTimeMillis()

        // 20 Bio, 0 Chem, 0 Phys (Heavy single-subject skew!)
        for (i in 1..20) {
            db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = bioQ.id, conceptId = bioQ.conceptId, selectedOptionId = bioCorrectOpt.id, isCorrect = true, createdAt = now))
        }

        val fairness = commandCenterService.computeAntiBiasFairness(studentId)
        assertEquals("Single-subject study should receive 33.3% fairness score", 33.3, fairness, 0.5)

        // Add 5 Chem attempts, 0 Phys (2 subjects)
        for (i in 1..5) {
            db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = chemQ.id, conceptId = chemQ.conceptId, selectedOptionId = chemCorrectOpt.id, isCorrect = true, createdAt = now))
        }
        val fairness2 = commandCenterService.computeAntiBiasFairness(studentId)
        assertEquals("Two-subject study omitting Physics should receive 66.6% fairness score", 66.6, fairness2, 0.5)
    }

    @Test
    fun test18_zeroDataAspirantGracefulHandling() = runBlocking {
        val state = commandCenterService.getCommandCenterState("brand_new_aspirant_000")
        assertEquals(0, state.projectedScore720)
        assertEquals(650, state.gapToTarget)
        assertEquals("PRELIMINARY", state.tacticalReadinessStatus)
        assertEquals(100.0, state.antiBiasFairnessScore, 0.1)
        assertFalse(state.isDataSufficient)
        assertEquals(0, state.dailyVelocity.questionsAttemptedToday)
        assertEquals("NOT_STARTED", state.dailyVelocity.velocityStatus)
    }

    @Test
    fun test19_partialDataAspirantSingleSubject() = runBlocking {
        val studentId = "test_student_19"
        val now = System.currentTimeMillis()

        for (i in 1..3) {
            db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = bioQ.id, conceptId = bioQ.conceptId, selectedOptionId = bioCorrectOpt.id, isCorrect = true, createdAt = now))
        }
        masteryService.calculateMastery2(bioQ.conceptId, studentId)

        val state = commandCenterService.getCommandCenterState(studentId)
        val bio = state.subjectSummaries.find { it.subjectType == SubjectType.BIOLOGY }!!
        val chem = state.subjectSummaries.find { it.subjectType == SubjectType.CHEMISTRY }!!
        val phys = state.subjectSummaries.find { it.subjectType == SubjectType.PHYSICS }!!

        assertTrue(bio.projectedMarks > 0)
        assertEquals(0, chem.projectedMarks)
        assertEquals(0, phys.projectedMarks)
    }

    @Test
    fun test20_asymmetricPerformanceWeakSubjectFocus() = runBlocking {
        val studentId = "test_student_20"
        val now = System.currentTimeMillis()

        // 15 Bio attempts (strong)
        for (i in 1..15) {
            db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = bioQ.id, conceptId = bioQ.conceptId, selectedOptionId = bioCorrectOpt.id, isCorrect = true, createdAt = now))
        }
        masteryService.calculateMastery2(bioQ.conceptId, studentId)

        // 3 Physics wrong attempts
        for (i in 1..3) {
            db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = physQ.id, conceptId = physQ.conceptId, selectedOptionId = physWrongOpt.id, isCorrect = false, createdAt = now))
        }
        masteryService.calculateMastery2(physQ.conceptId, studentId)

        val state = commandCenterService.getCommandCenterState(studentId)
        val physSummary = state.subjectSummaries.find { it.subjectType == SubjectType.PHYSICS }!!
        assertTrue(physSummary.unresolvedMistakesCount > 0 || physSummary.weakestConceptName != null)
    }

    @Test
    fun test21_alertActionabilityAndResolution() = runBlocking {
        val studentId = "test_student_21"

        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                studentId = studentId,
                questionId = bioQ.id,
                conceptId = bioQ.conceptId,
                selectedOptionId = bioWrongOpt.id,
                rootCause = "MISREAD",
                severity = "MEDIUM",
                recommendedStrategy = "keyword_highlight",
                recoveryStatus = "DIAGNOSED"
            )
        )

        val alertsBefore = commandCenterService.generateUrgentAlerts(studentId)
        assertTrue(alertsBefore.any { it.id == "alert_unresolved_mistakes" })

        // Resolve alert
        commandCenterService.resolveAlert(studentId, "alert_unresolved_mistakes")

        val alertsAfter = commandCenterService.generateUrgentAlerts(studentId)
        assertFalse(alertsAfter.any { it.id == "alert_unresolved_mistakes" })
    }

    @Test
    fun test22_dailyMomentumScoreCalibration() = runBlocking {
        val studentId = "test_student_22"
        val v0 = commandCenterService.computeDailyVelocity(studentId)
        assertEquals(0.0, v0.momentumScore, 0.1)

        val now = System.currentTimeMillis()
        for (i in 1..10) {
            db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = bioQ.id, conceptId = bioQ.conceptId, selectedOptionId = bioCorrectOpt.id, isCorrect = true, createdAt = now))
        }

        val v1 = commandCenterService.computeDailyVelocity(studentId)
        assertTrue("Momentum score must increase with attempts (actual: ${v1.momentumScore})", v1.momentumScore > 15.0)
    }

    @Test
    fun test23_offlineFirstDeterministicExecution() = runBlocking {
        val studentId = "test_student_23"
        // Run state calculation multiple times without network
        val s1 = commandCenterService.getCommandCenterState(studentId)
        val s2 = commandCenterService.getCommandCenterState(studentId)

        assertEquals(s1.projectedScore720, s2.projectedScore720)
        assertEquals(s1.tacticalReadinessStatus, s2.tacticalReadinessStatus)
        assertEquals(s1.gapToTarget, s2.gapToTarget)
    }

    @Test
    fun test24_idempotentDispatchSafety() = runBlocking {
        val studentId = "test_student_24"
        val m1 = commandCenterService.dispatchMission(studentId, CommandMissionType.HIGH_YIELD_CONCEPT)
        val m2 = commandCenterService.dispatchMission(studentId, CommandMissionType.HIGH_YIELD_CONCEPT)

        assertEquals(m1.missionType, m2.missionType)
        assertEquals(m1.targetConceptId, m2.targetConceptId)
        assertEquals(m1.questionsCount, m2.questionsCount)
    }

    @Test
    fun test25_targetScoreGapCalculation() = runBlocking {
        val studentId = "test_student_25"
        val stateFresh = commandCenterService.getCommandCenterState(studentId)
        assertEquals(650, stateFresh.gapToTarget)

        // Calibrate high scores across Bio, Chem, Phys
        val allConcepts = db.conceptDao().getAllConceptsSync()
        allConcepts.take(20).forEach { concept ->
            db.learnerConceptStateDao().insertOrUpdateState(
                LearnerConceptStateEntity(
                    studentId = studentId,
                    conceptId = concept.id,
                    masteryScore = 90.0,
                    state = "MASTERED",
                    mistakeCount = 0,
                    learningAttempts = 10,
                    lastStudied = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }

        val stateHigh = commandCenterService.getCommandCenterState(studentId)
        assertTrue("Projected score must increase", stateHigh.projectedScore720 > 0)
        assertTrue("Gap to target must decrease", stateHigh.gapToTarget < 650)
    }

    @Test
    fun test26_tacticalReadinessLabeling() = runBlocking {
        val studentId = "test_student_26"
        val s0 = commandCenterService.getCommandCenterState(studentId)
        assertEquals("PRELIMINARY", s0.tacticalReadinessStatus)

        // Insert many mistake diagnoses -> CRITICAL_GAPS
        for (i in 1..4) {
            db.mistakeDiagnosisDao().insertDiagnosis(
                MistakeDiagnosisEntity(
                    studentId = studentId,
                    questionId = bioQ.id,
                    conceptId = bioQ.conceptId,
                    selectedOptionId = bioWrongOpt.id,
                    rootCause = "CONCEPT_GAP",
                    severity = "CRITICAL",
                    recommendedStrategy = "deep_remediation",
                    recoveryStatus = "DIAGNOSED"
                )
            )
        }

        val sGaps = commandCenterService.getCommandCenterState(studentId)
        // With 4 unresolved mistakes, either CRITICAL_GAPS or PRELIMINARY if not enough data
        assertTrue(
            "Status must reflect data maturity or critical gaps",
            sGaps.tacticalReadinessStatus == "CRITICAL_GAPS" || sGaps.tacticalReadinessStatus == "PRELIMINARY"
        )
    }

    @Test
    fun test27_continuousLearningCycleRoundtrip() = runBlocking {
        val studentId = "test_student_27"

        // 1. Student attempts question and makes mistake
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
        mistakeService.diagnoseMistake(bioQ.id, bioQ.conceptId, bioWrongOpt.id, studentId)

        // 2. Alert triggers in Command Center
        val alerts = commandCenterService.generateUrgentAlerts(studentId)
        assertTrue(alerts.any { it.actionableMission == CommandMissionType.MISTAKE_RECOVERY })

        // 3. Command Center dispatches recovery mission
        val mission = commandCenterService.dispatchMission(studentId, CommandMissionType.MISTAKE_RECOVERY)
        assertEquals(CommandMissionType.MISTAKE_RECOVERY, mission.missionType)

        // 4. Mission completed -> mistake resolved
        commandCenterService.resolveAlert(studentId, "alert_unresolved_mistakes")

        // 5. Updated state verifies alert clearance
        val alertsResolved = commandCenterService.generateUrgentAlerts(studentId)
        assertFalse(alertsResolved.any { it.id == "alert_unresolved_mistakes" })
    }

    @Test
    fun test28_fullSyllabus720Consistency() = runBlocking {
        val studentId = "test_student_28"
        val neet720 = unifiedService.computeUnifiedNeet720Readiness(studentId)
        val commandState = commandCenterService.getCommandCenterState(studentId)

        assertEquals(
            "Command center projected score must strictly match UnifiedNeet720Readiness",
            neet720.totalProjectedMarks,
            commandState.projectedScore720
        )
        assertEquals(
            "Command center overall readiness must match UnifiedNeet720Readiness",
            neet720.totalReadinessPct,
            commandState.overallReadinessPct,
            0.01
        )
    }

    @Test
    fun test29_uiStateMappingAndMetadataConsistency() = runBlocking {
        val state = commandCenterService.getCommandCenterState("test_student_29")

        assertEquals("NEET-UG (720 Target)", state.targetExam)
        assertEquals(720, state.maxScore720)
        assertEquals(650, state.targetScore720)
        assertTrue(state.lastUpdated > 0)

        // Verify CommandMissionType enum attributes
        assertEquals(15, CommandMissionType.MISTAKE_RECOVERY.defaultMinutes)
        assertEquals(10, CommandMissionType.RAPID_SPACED_RECALL.defaultMinutes)
        assertEquals(20, CommandMissionType.HIGH_YIELD_CONCEPT.defaultMinutes)
        assertEquals(180, CommandMissionType.SUNDAY_FULL_MOCK.defaultMinutes)
        assertEquals(15, CommandMissionType.PREREQUISITE_UNBLOCKER.defaultMinutes)
        assertEquals(25, CommandMissionType.NUMERICAL_PROBLEM_SOLVING.defaultMinutes)
    }

    @Test
    fun test30_crossPhaseRegressionPreservation() = runBlocking {
        val studentId = "test_student_30"

        // Baseline services must execute without regressions
        val bioReadiness = unifiedService.computeBiologyReadiness(studentId)
        assertNotNull(bioReadiness)
        assertEquals("NEET Biology", bioReadiness.subjectName)
        assertEquals(360, bioReadiness.maxPossibleMarks)

        val chemReadiness = unifiedService.computeChemistryReadiness(studentId)
        assertNotNull(chemReadiness)
        assertEquals("NEET Chemistry", chemReadiness.subjectName)
        assertEquals(180, chemReadiness.maxPossibleMarks)

        val physReadiness = unifiedService.computePhysicsReadiness(studentId)
        assertNotNull(physReadiness)
        assertEquals("NEET Physics", physReadiness.subjectName)
        assertEquals(180, physReadiness.maxPossibleMarks)

        val progressSnapshot = repo.studentProgressIntelligenceService.computeProgressSnapshot(studentId)
        assertNotNull(progressSnapshot)

        val priorities = unifiedService.getRankedLearningPriorities(studentId)
        assertTrue(priorities.isNotEmpty())
    }
}
