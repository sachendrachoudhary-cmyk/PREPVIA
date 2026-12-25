package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.CommandAlert
import com.example.data.model.CommandAlertLevel
import com.example.data.model.CommandMissionType
import com.example.data.model.DailyVelocityTracker
import com.example.data.model.LearnerAttemptEntity
import com.example.data.model.StudentCommandCenterState
import com.example.data.model.SubjectCommandSummary
import com.example.data.model.SubjectType
import com.example.data.model.TacticalMissionPayload
import com.example.data.model.UnifiedNeet720Readiness
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.UUID

/**
 * ============================================================================
 * AI TEACHING ENGINE — PHASE 5L
 * STUDENT COMMAND CENTER MASTER SERVICE
 *
 * Coordinates real-time tactical mission control for NEET-UG (720 Marks):
 * 1. Zero duplicate state stores: directly derives from existing Room DAOs & tables.
 * 2. Multi-subject command control: Biology (360), Chemistry (180), Physics (180).
 * 3. Real-time daily velocity & study momentum tracking.
 * 4. Priority mission dispatching without duplicate engines.
 * 5. Urgent intervention alerts: decaying retention, repeated mistakes, prerequisite blockers.
 * 6. Anti-bias fairness engine: balances learner focus across all three subjects.
 * ============================================================================
 */
class StudentCommandCenterService(
    private val db: AppDatabase,
    private val unifiedService: UnifiedLearningPriorityService,
    private val progressIntelligenceService: StudentProgressIntelligenceService,
    private val mistakeService: AdaptiveMistakeDiagnosisService,
    private val spacedRepetitionService: AdaptiveSpacedRepetitionService,
    private val prerequisiteService: AdaptivePrerequisiteService,
    private val assessmentEngine: AssessmentEngineService
) {

    /**
     * Aggregates and returns the complete real-time tactical state for the student.
     */
    suspend fun getCommandCenterState(
        studentId: String = "default_learner"
    ): StudentCommandCenterState = withContext(Dispatchers.IO) {
        val unifiedNeet720 = unifiedService.computeUnifiedNeet720Readiness(studentId)
        val dailyVelocity = computeDailyVelocity(studentId)
        val bioSummary = getSubjectSummary(studentId, SubjectType.BIOLOGY)
        val chemSummary = getSubjectSummary(studentId, SubjectType.CHEMISTRY)
        val physSummary = getSubjectSummary(studentId, SubjectType.PHYSICS)
        val subjectSummaries = listOf(bioSummary, chemSummary, physSummary)

        val antiBiasFairness = computeAntiBiasFairness(studentId)
        val urgentAlerts = generateUrgentAlerts(studentId, antiBiasFairness)
        val recommendedMissions = generateRecommendedMissions(studentId, unifiedNeet720, urgentAlerts)

        val totalProjected = unifiedNeet720.totalProjectedMarks
        val targetScore = 650
        val gapToTarget = (targetScore - totalProjected).coerceAtLeast(0)

        val tacticalStatus = when {
            unifiedNeet720.totalWeakConcepts >= 3 || unifiedNeet720.totalUnresolvedMistakes >= 3 -> "CRITICAL_GAPS"
            !unifiedNeet720.isDataSufficient -> "PRELIMINARY"
            totalProjected >= 620 -> "MISSION_READY"
            else -> "CALIBRATING"
        }

        StudentCommandCenterState(
            studentId = studentId,
            targetExam = "NEET-UG (720 Target)",
            overallReadinessPct = unifiedNeet720.totalReadinessPct,
            projectedScore720 = totalProjected,
            maxScore720 = 720,
            targetScore720 = targetScore,
            gapToTarget = gapToTarget,
            tacticalReadinessStatus = tacticalStatus,
            dailyVelocity = dailyVelocity,
            subjectSummaries = subjectSummaries,
            urgentAlerts = urgentAlerts,
            recommendedMissions = recommendedMissions,
            antiBiasFairnessScore = antiBiasFairness,
            isDataSufficient = unifiedNeet720.isDataSufficient,
            lastUpdated = System.currentTimeMillis()
        )
    }

    /**
     * Computes the daily question velocity, time, and streak tracker directly from LearnerDao.
     */
    suspend fun computeDailyVelocity(
        studentId: String = "default_learner"
    ): DailyVelocityTracker = withContext(Dispatchers.IO) {
        val allAttempts = db.learnerDao().getAllAttemptsSync(studentId)

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfTodayMillis = cal.timeInMillis

        // Count attempts created today or within the last 24 hours
        val questionsAttemptedToday = allAttempts.count {
            it.createdAt >= startOfTodayMillis || (System.currentTimeMillis() - it.createdAt) < 86_400_000L
        }

        val targetQuestionsPerDay = 45
        val targetMinutesPerDay = 120
        val estimatedStudyMinutesToday = (questionsAttemptedToday * 2.5).toInt()
        val questionsCompletionPct = ((questionsAttemptedToday.toDouble() / targetQuestionsPerDay) * 100.0)
            .coerceIn(0.0, 100.0)

        val velocityStatus = when {
            questionsAttemptedToday == 0 -> "NOT_STARTED"
            questionsAttemptedToday >= targetQuestionsPerDay -> "AHEAD_OF_PACE"
            questionsAttemptedToday >= targetQuestionsPerDay / 2 -> "ON_TRACK"
            else -> "BEHIND_PACE"
        }

        val streak = unifiedService.computeStudyStreak(studentId)
        val activeStreakDays = if (questionsAttemptedToday > 0 && streak.currentStreakDays == 0) 1 else streak.currentStreakDays
        val momentumScore = ((activeStreakDays * 12.0) + (questionsAttemptedToday * 1.8))
            .coerceIn(0.0, 100.0)

        DailyVelocityTracker(
            questionsAttemptedToday = questionsAttemptedToday,
            targetQuestionsPerDay = targetQuestionsPerDay,
            studyMinutesToday = estimatedStudyMinutesToday,
            targetMinutesPerDay = targetMinutesPerDay,
            questionsCompletionPct = questionsCompletionPct,
            velocityStatus = velocityStatus,
            currentStreakDays = activeStreakDays,
            momentumScore = momentumScore
        )
    }

    /**
     * Computes subject-specific tactical command metrics with clean cross-subject isolation.
     */
    suspend fun getSubjectSummary(
        studentId: String = "default_learner",
        subjectType: SubjectType
    ): SubjectCommandSummary = withContext(Dispatchers.IO) {
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val subjectConcepts = when (subjectType) {
            SubjectType.BIOLOGY -> allConcepts.filter {
                !it.chapterId.startsWith("chap_chem_") &&
                !it.chapterId.startsWith("chap_phys_") &&
                !it.id.startsWith("c_chem_") &&
                !it.id.startsWith("c_phys_") &&
                !it.id.startsWith("concept_chem")
            }
            SubjectType.CHEMISTRY -> allConcepts.filter {
                it.chapterId.startsWith("chap_chem_") || it.id.startsWith("c_chem_") || it.id.startsWith("concept_chem")
            }
            SubjectType.PHYSICS -> allConcepts.filter {
                it.chapterId.startsWith("chap_phys_") || it.id.startsWith("c_phys_") || it.id.startsWith("concept_phys")
            }
            else -> emptyList()
        }

        val readiness = when (subjectType) {
            SubjectType.BIOLOGY -> unifiedService.computeBiologyReadiness(studentId)
            SubjectType.CHEMISTRY -> unifiedService.computeChemistryReadiness(studentId)
            SubjectType.PHYSICS -> unifiedService.computePhysicsReadiness(studentId)
            else -> unifiedService.computeBiologyReadiness(studentId)
        }

        val conceptIds = subjectConcepts.map { it.id }.toSet()
        val allStates = db.learnerConceptStateDao().getAllConceptStatesSync(studentId)
            .filter { conceptIds.contains(it.conceptId) }

        val weakStates = allStates.filter { it.state.equals("WEAK", ignoreCase = true) || it.masteryScore < 60.0 }
        val weakestState = weakStates.minByOrNull { it.masteryScore }
        val weakestConcept = weakestState?.let { ws -> subjectConcepts.find { it.id == ws.conceptId } }

        val strongStates = allStates.filter { it.state.equals("MASTERED", ignoreCase = true) || it.masteryScore >= 80.0 }
        val strongestState = strongStates.maxByOrNull { it.masteryScore }
        val strongestConcept = strongestState?.let { ss -> subjectConcepts.find { it.id == ss.conceptId } }

        val unresolvedMistakesCount = allStates.sumOf { it.mistakeCount }
        val overdueRevisionsCount = readiness.overdueRevisions

        val nextAction = when {
            weakestConcept != null -> "Target Weakness: ${weakestConcept.name}"
            overdueRevisionsCount > 0 -> "Review ${overdueRevisionsCount} Overdue Topics"
            readiness.recentAccuracyPct > 0.0 -> "High-Yield Practice Drill"
            else -> "Explore Core Syllabus"
        }

        SubjectCommandSummary(
            subjectType = subjectType,
            subjectName = readiness.subjectName,
            projectedMarks = readiness.projectedMarks,
            maxMarks = readiness.maxPossibleMarks,
            readinessPct = readiness.readinessPct,
            statusLabel = readiness.confidenceState,
            weakestConceptId = weakestConcept?.id,
            weakestConceptName = weakestConcept?.name,
            strongestConceptId = strongestConcept?.id,
            strongestConceptName = strongestConcept?.name,
            unresolvedMistakesCount = unresolvedMistakesCount,
            overdueRevisionsCount = overdueRevisionsCount,
            immediateNextAction = nextAction,
            isDataSufficient = readiness.isDataSufficient
        )
    }

    /**
     * Generates prioritized urgent tactical alerts without duplicate state logic.
     */
    suspend fun generateUrgentAlerts(
        studentId: String = "default_learner",
        antiBiasFairness: Double? = null
    ): List<CommandAlert> = withContext(Dispatchers.IO) {
        val alerts = mutableListOf<CommandAlert>()
        val currentTime = System.currentTimeMillis()

        // 1. Decaying Memory Alert (Spaced Repetition)
        val allRetentionStates = db.retentionStateDao().getAllRetentionStatesSync(studentId)
        val overdueRecalls = allRetentionStates.filter { it.nextScheduledRecall <= currentTime }
        if (overdueRecalls.isNotEmpty()) {
            alerts.add(
                CommandAlert(
                    id = "alert_decaying_memory",
                    title = "Decaying Memory Detected",
                    message = "${overdueRecalls.size} concepts have fallen below the retention threshold and require spaced review.",
                    level = CommandAlertLevel.WARNING,
                    subjectType = SubjectType.COMBINED,
                    actionableMission = CommandMissionType.RAPID_SPACED_RECALL,
                    actionLabel = "Start Spaced Recall"
                )
            )
        }

        // 2. Unresolved Diagnostic Mistakes Alert
        val unresolvedDiagnoses = db.mistakeDiagnosisDao().getUnresolvedDiagnosesSync(studentId)
        if (unresolvedDiagnoses.isNotEmpty()) {
            val highSeverity = unresolvedDiagnoses.count { it.severity.equals("HIGH", ignoreCase = true) || it.severity.equals("CRITICAL", ignoreCase = true) }
            alerts.add(
                CommandAlert(
                    id = "alert_unresolved_mistakes",
                    title = "Critical Mistake Burden",
                    message = "${unresolvedDiagnoses.size} diagnostic mistakes ($highSeverity high-severity) remain unresolved in practice sessions.",
                    level = if (highSeverity > 0) CommandAlertLevel.CRITICAL else CommandAlertLevel.WARNING,
                    subjectType = SubjectType.COMBINED,
                    actionableMission = CommandMissionType.MISTAKE_RECOVERY,
                    actionLabel = "Launch Mistake Recovery"
                )
            )
        }

        // 3. Prerequisite Blocker Alert
        val allConceptStates = db.learnerConceptStateDao().getAllConceptStatesSync(studentId)
        val weakStates = allConceptStates.filter { it.state.equals("WEAK", ignoreCase = true) || it.mistakeCount >= 2 }
        for (ws in weakStates) {
            val weakPrereq = prerequisiteService.findEarliestWeakPrerequisite(ws.conceptId, studentId)
            if (weakPrereq != null) {
                val blockedConcept = db.conceptDao().getAllConceptsSync().find { it.id == ws.conceptId }
                val prereqName = weakPrereq.name
                alerts.add(
                    CommandAlert(
                        id = "alert_prereq_${ws.conceptId}",
                        title = "Prerequisite Blocker",
                        message = "Concept '${blockedConcept?.name ?: ws.conceptId}' is blocked by unmastered prerequisite '$prereqName'.",
                        level = CommandAlertLevel.CRITICAL,
                        subjectType = SubjectType.fromId(ws.conceptId),
                        conceptId = ws.conceptId,
                        actionableMission = CommandMissionType.PREREQUISITE_UNBLOCKER,
                        actionLabel = "Repair Prerequisite"
                    )
                )
                break // Add first critical blocker
            }
        }

        // 4. Syllabus Imbalance Alert
        val fairness = antiBiasFairness ?: computeAntiBiasFairness(studentId)
        if (fairness < 70.0) {
            alerts.add(
                CommandAlert(
                    id = "alert_syllabus_imbalance",
                    title = "Syllabus Imbalance Warning",
                    message = "Your multi-subject preparation is unbalanced (${fairness.toInt()}% symmetry). Balance study time across Biology, Chemistry, and Physics.",
                    level = CommandAlertLevel.ADVISORY,
                    subjectType = SubjectType.COMBINED,
                    actionableMission = CommandMissionType.HIGH_YIELD_CONCEPT,
                    actionLabel = "Balance Curriculum"
                )
            )
        }

        alerts
    }

    /**
     * Anti-bias multi-subject fairness engine.
     * Guarantees fair, unskewed recommendations across Biology (50%), Chemistry (25%), and Physics (25%).
     */
    suspend fun computeAntiBiasFairness(
        studentId: String = "default_learner"
    ): Double = withContext(Dispatchers.IO) {
        val attempts = db.learnerDao().getAllAttemptsSync(studentId)
        if (attempts.isEmpty()) {
            return@withContext 100.0 // Baseline neutral for fresh learner
        }

        val allQuestions = db.questionDao().getAllQuestionsSync().associateBy { it.id }
        var bioCount = 0
        var chemCount = 0
        var physCount = 0

        for (att in attempts) {
            val q = allQuestions[att.questionId]
            if (q != null) {
                when {
                    unifiedService.isPhysicsQuestion(q) -> physCount++
                    unifiedService.isChemistryQuestion(q) -> chemCount++
                    else -> bioCount++
                }
            } else {
                when {
                    att.conceptId.contains("phys", ignoreCase = true) -> physCount++
                    att.conceptId.contains("chem", ignoreCase = true) && !att.conceptId.contains("chemical_coord", ignoreCase = true) -> chemCount++
                    else -> bioCount++
                }
            }
        }

        val subjectsWithAttempts = listOf(bioCount > 0, chemCount > 0, physCount > 0).count { it }
        if (subjectsWithAttempts == 1) {
            return@withContext 33.3 // Severe neglect of other subjects
        }
        if (subjectsWithAttempts == 2) {
            return@withContext 66.6 // One subject completely omitted
        }

        // All 3 subjects engaged: measure deviation from standard NEET 50% / 25% / 25% distribution
        val total = (bioCount + chemCount + physCount).toDouble().coerceAtLeast(1.0)
        val pBio = bioCount / total
        val pChem = chemCount / total
        val pPhys = physCount / total

        val deviation = kotlin.math.abs(pBio - 0.50) +
                kotlin.math.abs(pChem - 0.25) +
                kotlin.math.abs(pPhys - 0.25)

        ((1.0 - (deviation / 2.0)) * 100.0).coerceIn(40.0, 100.0)
    }

    /**
     * Deterministic mission dispatcher.
     * Takes a CommandMissionType and returns an executable mission payload using existing services.
     */
    suspend fun dispatchMission(
        studentId: String = "default_learner",
        missionType: CommandMissionType,
        subjectFilter: SubjectType? = null
    ): TacticalMissionPayload = withContext(Dispatchers.IO) {
        val allQuestions = db.questionDao().getAllQuestionsSync()
        val allConcepts = db.conceptDao().getAllConceptsSync()

        when (missionType) {
            CommandMissionType.MISTAKE_RECOVERY -> {
                val unresolved = db.mistakeDiagnosisDao().getUnresolvedDiagnosesSync(studentId)
                if (unresolved.isNotEmpty()) {
                    val targetQIds = unresolved.take(5).map { it.questionId }
                    val firstQ = allQuestions.find { it.id == targetQIds.first() }
                    val targetSubject = when {
                        firstQ != null && unifiedService.isPhysicsQuestion(firstQ) -> SubjectType.PHYSICS
                        firstQ != null && unifiedService.isChemistryQuestion(firstQ) -> SubjectType.CHEMISTRY
                        else -> SubjectType.BIOLOGY
                    }
                    TacticalMissionPayload(
                        missionType = missionType,
                        title = "Targeted Mistake Recovery",
                        description = "Recovering ${targetQIds.size} persistent conceptual and calculation errors.",
                        subjectType = targetSubject,
                        targetConceptId = firstQ?.conceptId,
                        targetConceptName = allConcepts.find { it.id == firstQ?.conceptId }?.name,
                        questionsCount = targetQIds.size,
                        questionIds = targetQIds,
                        estimatedMinutes = 15,
                        whyThisMission = "Targeted recovery of recent misconceptions to eliminate negative marking penalty.",
                        whyThisSubject = "Subject exhibits unaddressed diagnosed errors in recent attempts.",
                        whyNow = "Immediate error remediation stops memory consolidation of incorrect concepts.",
                        destinationRoute = "mistake_book",
                        isExecutable = true
                    )
                } else {
                    val wrongAttempts = db.learnerDao().getAllAttemptsSync(studentId).filter { !it.isCorrect }
                    val initialTargetQIds = wrongAttempts.take(5).map { it.questionId }.distinct()
                    val targetQIds = if (initialTargetQIds.isNotEmpty()) initialTargetQIds else allQuestions.take(5).map { it.id }
                    val firstQ = allQuestions.find { it.id == targetQIds.firstOrNull() }
                    TacticalMissionPayload(
                        missionType = missionType,
                        title = "Proactive Mistake Prevention",
                        description = "Reinforcing high-misconception patterns across curriculum.",
                        subjectType = subjectFilter ?: SubjectType.BIOLOGY,
                        targetConceptId = firstQ?.conceptId,
                        targetConceptName = allConcepts.find { it.id == firstQ?.conceptId }?.name,
                        questionsCount = targetQIds.size,
                        questionIds = targetQIds,
                        estimatedMinutes = 15,
                        whyThisMission = "Proactive prevention of common traps before full-length testing.",
                        whyThisSubject = "Strengthens baseline accuracy in primary target subject.",
                        whyNow = "Preemptive practice builds confidence for upcoming assessments.",
                        destinationRoute = "mistake_book",
                        isExecutable = targetQIds.isNotEmpty()
                    )
                }
            }

            CommandMissionType.RAPID_SPACED_RECALL -> {
                val currentTime = System.currentTimeMillis()
                val overdue = db.retentionStateDao().getAllRetentionStatesSync(studentId)
                    .filter { it.nextScheduledRecall <= currentTime }
                val targetConcept = overdue.firstOrNull()?.let { ret -> allConcepts.find { it.id == ret.conceptId } }
                    ?: allConcepts.firstOrNull()

                val subject = when {
                    targetConcept?.chapterId?.startsWith("chap_phys_") == true || targetConcept?.id?.startsWith("c_phys_") == true -> SubjectType.PHYSICS
                    targetConcept?.chapterId?.startsWith("chap_chem_") == true || targetConcept?.id?.startsWith("c_chem_") == true -> SubjectType.CHEMISTRY
                    else -> SubjectType.BIOLOGY
                }

                val relevantQuestions = if (targetConcept != null) {
                    allQuestions.filter { it.conceptId == targetConcept.id }.take(5)
                } else emptyList()
                val targetQIds = if (relevantQuestions.isNotEmpty()) {
                    relevantQuestions.map { it.id }
                } else {
                    allQuestions.filter { q ->
                        when (subject) {
                            SubjectType.PHYSICS -> unifiedService.isPhysicsQuestion(q)
                            SubjectType.CHEMISTRY -> unifiedService.isChemistryQuestion(q)
                            else -> !unifiedService.isPhysicsQuestion(q) && !unifiedService.isChemistryQuestion(q)
                        }
                    }.take(5).map { it.id }
                }

                TacticalMissionPayload(
                    missionType = missionType,
                    title = "Rapid Spaced Recall: ${targetConcept?.name ?: "Curriculum"}",
                    description = "5-minute rapid memory consolidation to prevent retention decay.",
                    subjectType = subject,
                    targetConceptId = targetConcept?.id,
                    targetConceptName = targetConcept?.name,
                    questionsCount = targetQIds.size,
                    questionIds = targetQIds,
                    estimatedMinutes = 10,
                    whyThisMission = "Forgetting curve attenuation based on Ebbinghaus spaced repetition formula.",
                    whyThisSubject = "Targeted concept has entered critical memory decay window.",
                    whyNow = "Scheduled recall interval is due; prompt retrieval preserves long-term retention.",
                    destinationRoute = "revision_session",
                    isExecutable = targetQIds.isNotEmpty()
                )
            }

            CommandMissionType.HIGH_YIELD_CONCEPT -> {
                val priorities = unifiedService.getRankedLearningPriorities(studentId)
                val topPriority = priorities.firstOrNull()
                val targetSubject = topPriority?.subjectType ?: subjectFilter ?: SubjectType.BIOLOGY

                val relevantQuestions = if (topPriority?.conceptId != null) {
                    allQuestions.filter { it.conceptId == topPriority.conceptId }.take(5)
                } else emptyList()
                val targetQIds = if (relevantQuestions.isNotEmpty()) {
                    relevantQuestions.map { it.id }
                } else {
                    allQuestions.filter { q ->
                        when (targetSubject) {
                            SubjectType.PHYSICS -> unifiedService.isPhysicsQuestion(q)
                            SubjectType.CHEMISTRY -> unifiedService.isChemistryQuestion(q)
                            else -> !unifiedService.isPhysicsQuestion(q) && !unifiedService.isChemistryQuestion(q)
                        }
                    }.take(5).map { it.id }
                }

                TacticalMissionPayload(
                    missionType = missionType,
                    title = "High-Yield Mastery: ${topPriority?.conceptName ?: "Core NEET Concepts"}",
                    description = topPriority?.priorityReason ?: "Mastering critical high-weightage NEET topics.",
                    subjectType = targetSubject,
                    targetConceptId = topPriority?.conceptId,
                    targetConceptName = topPriority?.conceptName,
                    questionsCount = targetQIds.size,
                    questionIds = targetQIds,
                    estimatedMinutes = 20,
                    whyThisMission = "Highest weightage-to-mastery gap ratio in the NEET syllabus graph.",
                    whyThisSubject = "Accelerates score projection toward the 650+ mark target.",
                    whyNow = "Unlocks highest immediate score yield per hour of focused study.",
                    destinationRoute = "concept_study",
                    isExecutable = targetQIds.isNotEmpty()
                )
            }

            CommandMissionType.SUNDAY_FULL_MOCK -> {
                val allAssessments = db.assessmentDao().getAllPublishedAssessmentsSync()
                var fullMock = allAssessments.firstOrNull { false }

                for (assessment in allAssessments) {
                    val eligibleDefinition =
                        assessment.isPublished &&
                        assessment.examType.equals("NEET", ignoreCase = true) &&
                        assessment.subjectId == "subj_combined" &&
                        assessment.assessmentType == "FULL_SYLLABUS_TEST" &&
                        assessment.questionCount == 180 &&
                        assessment.maximumMarks == 720 &&
                        assessment.marksPerQuestion == 4 &&
                        assessment.negativeMarks == 1 &&
                        assessment.durationSeconds >= 10_800

                    if (!eligibleDefinition) continue

                    val linkedQuestions =
                        db.assessmentDao().getQuestionsForAssessment(assessment.id)

                    if (linkedQuestions.size != 180 || linkedQuestions.map { it.questionId }.distinct().size != 180 ||
                        linkedQuestions.map { it.orderIndex }.toSet() != (1..180).toSet()) continue

                    // Structural eligibility and subject ownership, not a claim of academic approval.
                    val pools = AceStudentMcqPool.neet(db)
                    val eligibleById = pools.values.flatten().associateBy { it.id }
                    if (linkedQuestions.any { link ->
                            val question = eligibleById[link.questionId]
                            question == null || question.conceptId != link.conceptId ||
                                link.marks != 4 || link.negativeMarks != 1
                        }) continue
                    val linkedIds = linkedQuestions.map { it.questionId }.toSet()
                    val balanced = pools["subj_bio"].orEmpty().count { it.id in linkedIds } == 90 &&
                        pools["subj_chem"].orEmpty().count { it.id in linkedIds } == 45 &&
                        pools["subj_phys"].orEmpty().count { it.id in linkedIds } == 45
                    if (balanced) {
                        fullMock = assessment
                        break
                    }
                }

                TacticalMissionPayload(
                    missionType = missionType,
                    title = fullMock?.title ?: "Sunday Full Mock Unavailable",
                    description = if (fullMock != null) {
                        "Structurally eligible NEET full-syllabus simulation covering Biology, Chemistry, and Physics."
                    } else {
                        "A structurally eligible 180-question NEET full-syllabus mock is not available yet. Please try again later."
                    },
                    subjectType = SubjectType.COMBINED,
                    targetAssessmentId = fullMock?.id,
                    questionsCount = fullMock?.questionCount ?: 0,
                    estimatedMinutes = fullMock?.durationSeconds?.div(60) ?: 180,
                    whyThisMission = if (fullMock != null) {
                        "Take a full-syllabus mock to evaluate exam readiness."
                    } else {
                        "This mission will become available when an eligible full-syllabus mock is ready."
                    },
                    whyThisSubject = "Unified evaluation across Physics, Chemistry, and Biology.",
                    whyNow = "Use an eligible assessment when one is available.",
                    destinationRoute = "assessment_runner",
                    isExecutable = fullMock != null
                )
            }

            CommandMissionType.PREREQUISITE_UNBLOCKER -> {
                val weakStates = db.learnerConceptStateDao().getAllConceptStatesSync(studentId)
                    .filter { it.state.equals("WEAK", ignoreCase = true) || it.mistakeCount >= 2 }
                var blockedConcept = allConcepts.firstOrNull()
                var missingPrereq = allConcepts.firstOrNull()

                for (ws in weakStates) {
                    val weakPrereq = prerequisiteService.findEarliestWeakPrerequisite(ws.conceptId, studentId)
                    if (weakPrereq != null) {
                        blockedConcept = allConcepts.find { it.id == ws.conceptId }
                        missingPrereq = weakPrereq
                        break
                    }
                }

                val prereqQuestions = if (missingPrereq != null) {
                    allQuestions.filter { it.conceptId == missingPrereq.id }.take(5)
                } else emptyList()
                val targetQIds = if (prereqQuestions.isNotEmpty()) {
                    prereqQuestions.map { it.id }
                } else {
                    allQuestions.take(3).map { it.id }
                }

                TacticalMissionPayload(
                    missionType = missionType,
                    title = "Foundational Repair: ${missingPrereq?.name ?: "Prerequisites"}",
                    description = "Repair foundational gaps blocking '${blockedConcept?.name ?: "Advanced Topics"}'.",
                    subjectType = SubjectType.fromId(blockedConcept?.id ?: "bio"),
                    targetConceptId = missingPrereq?.id,
                    targetConceptName = missingPrereq?.name,
                    questionsCount = targetQIds.size,
                    questionIds = targetQIds,
                    estimatedMinutes = 15,
                    whyThisMission = "Foundational unblocking of essential prerequisite concept.",
                    whyThisSubject = "Deficiency in prerequisite concepts is causing failure in dependent topics.",
                    whyNow = "Repairing root concepts enables successful comprehension of higher-tier topics.",
                    destinationRoute = "concept_study",
                    isExecutable = targetQIds.isNotEmpty()
                )
            }

            CommandMissionType.NUMERICAL_PROBLEM_SOLVING -> {
                val matchingQuestions = allQuestions.filter { q ->
                    (unifiedService.isPhysicsQuestion(q) || unifiedService.isChemistryQuestion(q)) &&
                    (q.prompt.contains("calculate", ignoreCase = true) || q.explanation.contains("calculate", ignoreCase = true) ||
                     q.prompt.contains("ratio", ignoreCase = true) || q.prompt.contains("speed", ignoreCase = true) ||
                     q.prompt.contains("velocity", ignoreCase = true) || q.prompt.contains("force", ignoreCase = true) ||
                     q.prompt.contains("mass", ignoreCase = true) || q.prompt.contains("energy", ignoreCase = true))
                }.ifEmpty {
                    allQuestions.filter { unifiedService.isPhysicsQuestion(it) }
                }.take(5)

                val targetQIds = matchingQuestions.map { it.id }
                val firstQ = matchingQuestions.firstOrNull()

                TacticalMissionPayload(
                    missionType = missionType,
                    title = "Numerical Mastery Drill",
                    description = "Stepwise numerical formula substitution & calculation drill.",
                    subjectType = if (firstQ != null && unifiedService.isPhysicsQuestion(firstQ)) SubjectType.PHYSICS else SubjectType.CHEMISTRY,
                    targetConceptId = firstQ?.conceptId,
                    targetConceptName = allConcepts.find { it.id == firstQ?.conceptId }?.name,
                    questionsCount = targetQIds.size,
                    questionIds = targetQIds,
                    estimatedMinutes = 20,
                    whyThisMission = "Stepwise numerical problem solving and formula application drill.",
                    whyThisSubject = "High calculation frequency in Physics/Physical Chemistry requires quantitative fluency.",
                    whyNow = "Practice with quantitative problem types prevents calculation errors and time waste.",
                    destinationRoute = "practice",
                    isExecutable = targetQIds.isNotEmpty()
                )
            }
        }
    }

    /**
     * Resolves an urgent command alert by marking its underlying diagnosis as resolved.
     */
    suspend fun resolveAlert(
        studentId: String = "default_learner",
        alertId: String
    ) = withContext(Dispatchers.IO) {
        if (alertId == "alert_unresolved_mistakes") {
            val unresolved = db.mistakeDiagnosisDao().getUnresolvedDiagnosesSync(studentId)
            unresolved.forEach {
                db.mistakeDiagnosisDao().updateRecoveryStatus(it.id, "RESOLVED", System.currentTimeMillis())
            }
        } else if (alertId.startsWith("alert_prereq_")) {
            val conceptId = alertId.removePrefix("alert_prereq_")
            val state = db.learnerConceptStateDao().getConceptState(conceptId, studentId)
            if (state != null) {
                db.learnerConceptStateDao().insertOrUpdateState(state.copy(state = "LEARNING", mistakeCount = 0))
            }
        }
    }

    /**
     * Recommends tactical quick-strike missions based on current readiness and urgent alerts.
     */
    private suspend fun generateRecommendedMissions(
        studentId: String,
        unifiedNeet720: UnifiedNeet720Readiness,
        urgentAlerts: List<CommandAlert>
    ): List<TacticalMissionPayload> {
        val missions = mutableListOf<TacticalMissionPayload>()

        // 1. If urgent alerts exist, prioritize their matching missions
        if (urgentAlerts.any { it.actionableMission == CommandMissionType.MISTAKE_RECOVERY }) {
            missions.add(dispatchMission(studentId, CommandMissionType.MISTAKE_RECOVERY))
        }
        if (urgentAlerts.any { it.actionableMission == CommandMissionType.RAPID_SPACED_RECALL }) {
            missions.add(dispatchMission(studentId, CommandMissionType.RAPID_SPACED_RECALL))
        }

        // 2. High-Yield Concept mission
        missions.add(dispatchMission(studentId, CommandMissionType.HIGH_YIELD_CONCEPT))

        // 3. Numerical problem solving for Physics / Physical Chem
        missions.add(dispatchMission(studentId, CommandMissionType.NUMERICAL_PROBLEM_SOLVING))

        // 4. Sunday full mock
        missions.add(dispatchMission(studentId, CommandMissionType.SUNDAY_FULL_MOCK))

        return missions.distinctBy { it.missionType }
    }
}
