package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.AdaptiveRecommendationEntity
import com.example.data.model.AdaptiveTeachingMode
import com.example.data.model.AdaptiveTutorContext
import com.example.data.model.LearnerConceptStateEntity
import com.example.data.model.LearningPlanEntity
import com.example.data.model.LearningSessionEntity
import com.example.data.model.LearningSessionStep
import com.example.data.model.LearningSessionType
import com.example.data.model.PlannedActivity
import com.example.data.model.RecommendationAction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Phase 2B Learning Session, Daily Plan & Recommendation Engine (Steps 6, 7, 8, 13, 23, 26, 27)
 * Generates personalized daily study plans, manages structured multi-step sessions,
 * builds compact AI tutor contexts, and enforces deterministic cost controls.
 */
class AdaptiveLearningSessionService(
    private val db: AppDatabase,
    private val questionSelectionService: AdaptiveQuestionSelectionService,
    private val prerequisiteService: AdaptivePrerequisiteService,
    private val spacedRepetitionService: AdaptiveSpacedRepetitionService
) {

    suspend fun generateDailyPlan(
        allocatedMinutes: Int = 30, // 5, 15, 30, 60
        studentId: String = "default_learner"
    ): Pair<LearningPlanEntity, List<PlannedActivity>> = withContext(Dispatchers.IO) {
        val priorities = questionSelectionService.calculateConceptPriorities(studentId)
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val allChapters = db.chapterDao().getAllChaptersSync()
        val conceptStates = db.learnerConceptStateDao().getAllConceptStatesSync(studentId)
        val unresolvedDiagnoses = db.mistakeDiagnosisDao().getUnresolvedDiagnosesSync(studentId)

        val plannedActivities = mutableListOf<PlannedActivity>()
        var remainingMinutes = allocatedMinutes

        // 1. Priority 1: Mistake Recovery if any serious/critical unresolved mistake exists
        val topMistake = unresolvedDiagnoses.firstOrNull()
        if (topMistake != null && remainingMinutes >= 5) {
            val concept = allConcepts.find { it.id == topMistake.conceptId }
            val chapter = allChapters.find { it.id == concept?.chapterId }
            val timeToAllocate = if (remainingMinutes >= 15) 10 else 5

            plannedActivities.add(
                PlannedActivity(
                    activityType = "RECOVER",
                    conceptId = topMistake.conceptId,
                    conceptName = concept?.name ?: "NEET Biology Concept",
                    chapterName = chapter?.name ?: "Biology",
                    allocatedMinutes = timeToAllocate,
                    reason = "Resolve identified root-cause mistake (${topMistake.rootCause}) to stop score leakage."
                )
            )
            remainingMinutes -= timeToAllocate
        }

        // 2. Priority 2: High-risk Spaced Revision due
        val dueConcepts = conceptStates.filter { it.nextRevision > 0 && it.nextRevision <= System.currentTimeMillis() + 86400000L }
        for (due in dueConcepts) {
            if (remainingMinutes < 5) break
            val concept = allConcepts.find { it.id == due.conceptId } ?: continue
            val chapter = allChapters.find { it.id == concept.chapterId }
            val timeToAllocate = if (remainingMinutes >= 10) 8 else 5

            plannedActivities.add(
                PlannedActivity(
                    activityType = "REVISE",
                    conceptId = due.conceptId,
                    conceptName = concept.name,
                    chapterName = chapter?.name ?: "Biology",
                    allocatedMinutes = timeToAllocate,
                    reason = "Scheduled spaced recall to reinforce long-term memory."
                )
            )
            remainingMinutes -= timeToAllocate
        }

        // 3. Priority 3: Core Study / Practice based on Concept Priorities
        for (cp in priorities) {
            if (remainingMinutes < 5) break
            if (plannedActivities.any { it.conceptId == cp.conceptId }) continue

            val timeToAllocate = when {
                remainingMinutes >= 20 -> 15
                remainingMinutes >= 10 -> 10
                else -> remainingMinutes
            }

            val actionType = if (cp.weaknessScore >= 40.0) "STUDY" else "PRACTICE"
            val reason = if (actionType == "STUDY") {
                "High NEET weightage (${cp.neetImportanceWeight.toInt()}%) and high weakness gap."
            } else {
                "Reinforce high-yield practice MCQs and speed calibration."
            }

            plannedActivities.add(
                PlannedActivity(
                    activityType = actionType,
                    conceptId = cp.conceptId,
                    conceptName = cp.conceptName,
                    chapterName = cp.chapterName,
                    allocatedMinutes = timeToAllocate,
                    reason = reason
                )
            )
            remainingMinutes -= timeToAllocate
        }

        // Convert planned activities to JSON array
        val jsonArray = JSONArray()
        for (act in plannedActivities) {
            val obj = JSONObject().apply {
                put("id", act.id)
                put("activityType", act.activityType)
                put("conceptId", act.conceptId)
                put("conceptName", act.conceptName)
                put("chapterName", act.chapterName)
                put("allocatedMinutes", act.allocatedMinutes)
                put("reason", act.reason)
                put("isCompleted", act.isCompleted)
            }
            jsonArray.put(obj)
        }

        val primaryFocus = plannedActivities.firstOrNull()?.conceptId ?: ""

        val planEntity = LearningPlanEntity(
            id = UUID.randomUUID().toString(),
            studentId = studentId,
            allocatedMinutes = allocatedMinutes,
            plannedActivitiesJson = jsonArray.toString(),
            primaryFocusConceptId = primaryFocus,
            generatedAt = System.currentTimeMillis(),
            completedActivitiesCount = 0,
            totalActivitiesCount = plannedActivities.size
        )

        db.learningPlanDao().insertPlan(planEntity)
        Pair(planEntity, plannedActivities)
    }

    suspend fun generateRecommendations(
        studentId: String = "default_learner"
    ): List<AdaptiveRecommendationEntity> = withContext(Dispatchers.IO) {
        val priorities = questionSelectionService.calculateConceptPriorities(studentId)
        val conceptStates = db.learnerConceptStateDao().getAllConceptStatesSync(studentId)
        val unresolvedDiagnoses = db.mistakeDiagnosisDao().getUnresolvedDiagnosesSync(studentId)

        val recommendations = mutableListOf<AdaptiveRecommendationEntity>()

        for ((index, cp) in priorities.take(6).withIndex()) {
            val state = conceptStates.find { it.conceptId == cp.conceptId }
            val mistakes = unresolvedDiagnoses.filter { it.conceptId == cp.conceptId }
            val weakPrereq = prerequisiteService.findEarliestWeakPrerequisite(cp.conceptId, studentId)

            val (action, reason, targetPrereq) = when {
                weakPrereq != null -> Triple(
                    RecommendationAction.LEARN_PREREQUISITE,
                    "Concept '${cp.conceptName}' is blocked by weak prerequisite '${weakPrereq.name}'.",
                    weakPrereq.id
                )
                mistakes.isNotEmpty() -> Triple(
                    RecommendationAction.RECOVER_MISTAKE,
                    "${mistakes.size} unresolved mistake(s) require active remediation.",
                    null
                )
                state != null && state.nextRevision <= System.currentTimeMillis() -> Triple(
                    RecommendationAction.REVISE_NOW,
                    "Spaced repetition window is open to prevent memory decay.",
                    null
                )
                state == null || state.masteryScore < 60.0 -> Triple(
                    RecommendationAction.STUDY_NOW,
                    "Core foundation study recommended for high NEET weightage.",
                    null
                )
                state.masteryScore in 60.0..80.0 -> Triple(
                    RecommendationAction.PRACTICE_NOW,
                    "Solve targeted MCQs to bridge gap to mastery.",
                    null
                )
                else -> Triple(
                    RecommendationAction.TAKE_TEST,
                    "Validate exam readiness under timed assessment conditions.",
                    null
                )
            }

            recommendations.add(
                AdaptiveRecommendationEntity(
                    id = UUID.randomUUID().toString(),
                    studentId = studentId,
                    conceptId = cp.conceptId,
                    action = action.name,
                    priorityScore = cp.totalPriorityScore,
                    recommendedDurationMinutes = if (action == RecommendationAction.RECOVER_MISTAKE) 10 else 15,
                    reason = reason,
                    prerequisiteConceptId = targetPrereq,
                    targetDifficulty = state?.difficultyLevel ?: "MEDIUM",
                    isPrimaryDailyFocus = index == 0,
                    createdAt = System.currentTimeMillis()
                )
            )
        }

        db.adaptiveRecommendationDao().clearRecommendations(studentId)
        db.adaptiveRecommendationDao().insertRecommendations(recommendations)
        recommendations
    }

    suspend fun startLearningSession(
        conceptId: String,
        sessionType: LearningSessionType = LearningSessionType.FOCUS_SESSION,
        studentId: String = "default_learner"
    ): LearningSessionEntity = withContext(Dispatchers.IO) {
        val state = db.learnerConceptStateDao().getConceptState(conceptId, studentId)
        val initialMastery = state?.masteryScore ?: 0.0

        val targetDuration = when (sessionType) {
            LearningSessionType.QUICK_STUDY -> 5
            LearningSessionType.FOCUS_SESSION -> 15
            LearningSessionType.DEEP_STUDY -> 30
            LearningSessionType.REVISION -> 10
            LearningSessionType.MISTAKE_RECOVERY -> 10
            LearningSessionType.EXAM_PRACTICE -> 25
        }

        val session = LearningSessionEntity(
            id = UUID.randomUUID().toString(),
            studentId = studentId,
            conceptId = conceptId,
            sessionType = sessionType.name,
            currentStep = LearningSessionStep.GOAL.name,
            targetDurationMinutes = targetDuration,
            timeSpentSeconds = 0,
            initialMastery = initialMastery,
            finalMastery = initialMastery,
            questionsAttempted = 0,
            questionsCorrect = 0,
            mistakeRecoverySuccess = false,
            startedAt = System.currentTimeMillis(),
            completedAt = null
        )

        db.learningSessionDao().insertSession(session)
        session
    }

    suspend fun buildAdaptiveTutorContext(
        conceptId: String,
        studentId: String = "default_learner",
        mode: AdaptiveTeachingMode = AdaptiveTeachingMode.STANDARD,
        currentQuestionId: String? = null
    ): AdaptiveTutorContext = withContext(Dispatchers.IO) {
        val concept = db.conceptDao().getConceptById(conceptId)
        val chapters = db.chapterDao().getAllChaptersSync()
        val chapter = chapters.find { it.id == concept?.chapterId }
        val state = db.learnerConceptStateDao().getConceptState(conceptId, studentId)
        val diagnoses = db.mistakeDiagnosisDao().getDiagnosesForConcept(conceptId, studentId)
        val weakPrereq = prerequisiteService.findEarliestWeakPrerequisite(conceptId, studentId)
        val calibrations = db.confidenceCalibrationDao().getAllCalibrationsSync(studentId)

        val latestCalibration = calibrations.find { it.conceptId == conceptId }
        val confidenceRating = latestCalibration?.confidenceRating ?: 3

        val question = if (!currentQuestionId.isNullOrBlank()) {
            db.questionDao().getAllQuestionsSync().find { it.id == currentQuestionId }
        } else null

        val recentMistakeDiagnosis = diagnoses.firstOrNull { it.recoveryStatus != "RESOLVED" }
        val mistakesSummary = diagnoses.mapNotNull { it.misconceptionIdentified ?: it.evidenceText }

        val revisionDue = state?.nextRevision?.let { it <= System.currentTimeMillis() } ?: false
        val revisionStatus = if (revisionDue) "DUE_NOW" else "OPTIMAL"

        AdaptiveTutorContext(
            currentConcept = concept?.name ?: "Biology Concept",
            chapter = chapter?.name ?: "NEET Biology",
            masteryScore = state?.masteryScore?.toInt() ?: 0,
            knowledgeState = state?.state ?: "UNKNOWN",
            confidenceRating = confidenceRating,
            rootCauseDiagnosis = recentMistakeDiagnosis?.rootCause,
            weakPrerequisites = listOfNotNull(weakPrereq?.name),
            recentMistakesSummary = mistakesSummary,
            learningMode = mode.name,
            currentQuestionContext = question?.let { "Q: ${it.prompt}" },
            targetDifficulty = state?.difficultyLevel ?: "MEDIUM",
            availableTimeMinutes = 15,
            revisionStatus = revisionStatus
        )
    }
}
