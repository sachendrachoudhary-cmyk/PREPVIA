package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.AdaptiveDifficulty
import com.example.data.model.ConfidenceCalibrationType
import com.example.data.model.LearningAction
import com.example.data.model.LearningActionType
import com.example.data.model.MistakeRootCause
import com.example.data.model.MistakeSeverity
import com.example.data.model.RetentionRiskLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Phase 2C Next Best Action Engine (Section 5 & 6)
 * Deterministically ranks and selects the single best instructional action
 * (plus secondary alternatives) based on comprehensive learner intelligence.
 */
class NextBestActionService(
    private val db: AppDatabase,
    private val prerequisiteService: AdaptivePrerequisiteService,
    private val questionSelectionService: AdaptiveQuestionSelectionService,
    private val spacedRepetitionService: AdaptiveSpacedRepetitionService
) {

    suspend fun selectNextBestAction(
        conceptId: String,
        studentId: String = "default_learner",
        sessionElapsedMinutes: Int = 0,
        allocatedSessionMinutes: Int = 15
    ): Pair<LearningAction, List<LearningAction>> = withContext(Dispatchers.IO) {
        val concept = db.conceptDao().getConceptById(conceptId)
        val conceptName = concept?.name ?: "NEET Biology Concept"
        val state = db.learnerConceptStateDao().getConceptState(conceptId, studentId)
        val retention = db.retentionStateDao().getRetentionState(conceptId, studentId)
        val diagnoses = db.mistakeDiagnosisDao().getDiagnosesForConcept(conceptId, studentId)
        val activeMistake = diagnoses.firstOrNull { it.recoveryStatus != "RESOLVED" }
        val weakPrereq = prerequisiteService.findEarliestWeakPrerequisite(conceptId, studentId)
        val calibrations = db.confidenceCalibrationDao().getAllCalibrationsSync(studentId)
        val latestCalibration = calibrations.filter { it.conceptId == conceptId }.maxByOrNull { it.timestamp }

        val isTimeExpiring = (allocatedSessionMinutes - sessionElapsedMinutes) <= 2
        val mastery = state?.masteryScore ?: 0.0
        val attempts = state?.learningAttempts ?: 0

        val secondaryActions = mutableListOf<LearningAction>()

        // 1. Boundary / Escalation / Time Check
        if (isTimeExpiring && sessionElapsedMinutes > 0) {
            val primary = LearningAction(
                studentId = studentId,
                conceptId = conceptId,
                conceptName = conceptName,
                actionType = LearningActionType.END_SESSION,
                reason = "Session allocated time limit reached (${allocatedSessionMinutes}m). Reviewing progress summary.",
                priority = 99.0,
                estimatedTimeMinutes = 1,
                expectedOutcome = "Consolidate learning and schedule future review."
            )
            return@withContext Pair(primary, emptyList())
        }

        // 2. Priority 1: Blocking Prerequisite Gap
        if (weakPrereq != null && mastery < 70.0) {
            val primary = LearningAction(
                studentId = studentId,
                conceptId = conceptId,
                conceptName = conceptName,
                actionType = LearningActionType.TEACH_PREREQUISITE,
                reason = "Prerequisite '${weakPrereq.name}' is currently weak and blocking full comprehension of '$conceptName'.",
                priority = 95.0,
                estimatedTimeMinutes = 5,
                targetPrerequisiteId = weakPrereq.id,
                expectedOutcome = "Establish foundational grounding in ${weakPrereq.name} before resuming $conceptName."
            )

            secondaryActions.add(
                LearningAction(
                    studentId = studentId,
                    conceptId = conceptId,
                    conceptName = conceptName,
                    actionType = LearningActionType.SHOW_VISUAL,
                    reason = "Inspect structural diagram to bridge prerequisite gap intuitively.",
                    priority = 75.0,
                    estimatedTimeMinutes = 3,
                    expectedOutcome = "Visual orientation of prerequisite relationship."
                )
            )

            return@withContext Pair(primary, secondaryActions)
        }

        // 3. Priority 2: Unresolved Critical/Serious Mistake or Overconfidence Misconception
        if (activeMistake != null) {
            val rootCause = try {
                MistakeRootCause.valueOf(activeMistake.rootCause)
            } catch (e: Exception) {
                MistakeRootCause.CONCEPT_GAP
            }

            val (actionType, reason) = when (rootCause) {
                MistakeRootCause.MISCONCEPTION -> Pair(
                    LearningActionType.CORRECT_MISCONCEPTION,
                    "Resolve misconception: ${activeMistake.misconceptionIdentified ?: activeMistake.evidenceText.take(60)}"
                )
                MistakeRootCause.APPLICATION_FAILURE -> Pair(
                    LearningActionType.GIVE_EXAMPLE,
                    "Provide a step-by-step worked example to resolve application failure."
                )
                MistakeRootCause.MEMORY_FAILURE, MistakeRootCause.INSUFFICIENT_RECALL -> Pair(
                    LearningActionType.REVISE_CONCEPT,
                    "Targeted active recall to fix memory decay."
                )
                else -> Pair(
                    LearningActionType.TARGETED_PRACTICE,
                    "Remediate identified mistake (${activeMistake.rootCause}) with targeted MCQ."
                )
            }

            val primary = LearningAction(
                studentId = studentId,
                conceptId = conceptId,
                conceptName = conceptName,
                actionType = actionType,
                reason = reason,
                priority = 90.0,
                estimatedTimeMinutes = 4,
                expectedOutcome = "Clear misconception and verify with recovery question."
            )

            secondaryActions.add(
                LearningAction(
                    studentId = studentId,
                    conceptId = conceptId,
                    conceptName = conceptName,
                    actionType = LearningActionType.GIVE_HINT,
                    reason = "Progressive hint scaffolding for active problem solving.",
                    priority = 70.0,
                    estimatedTimeMinutes = 2
                )
            )

            return@withContext Pair(primary, secondaryActions)
        }

        // 4. Priority 3: Overconfidence Misconception (High Confidence + Wrong Answer)
        if (latestCalibration != null && !latestCalibration.isCorrect && latestCalibration.confidenceRating >= 4) {
            val primary = LearningAction(
                studentId = studentId,
                conceptId = conceptId,
                conceptName = conceptName,
                actionType = LearningActionType.CORRECT_MISCONCEPTION,
                reason = "High confidence incorrect answer detected. Recalibrating conceptual boundary.",
                priority = 88.0,
                estimatedTimeMinutes = 3,
                expectedOutcome = "Clarify subtle exam traps and establish true calibration."
            )
            return@withContext Pair(primary, secondaryActions)
        }

        // 5. Priority 4: Spaced Repetition Due (AT_RISK or FORGOTTEN)
        val isDue = (retention?.let { it.nextScheduledRecall <= System.currentTimeMillis() || it.riskLevel == "HIGH" || it.riskLevel == "CRITICAL" } ?: false) ||
                state?.state == "FORGOTTEN" ||
                state?.state == "AT_RISK" ||
                (state?.retentionScore != null && state.retentionScore < 40.0)
        if (isDue && attempts > 0) {
            val primary = LearningAction(
                studentId = studentId,
                conceptId = conceptId,
                conceptName = conceptName,
                actionType = LearningActionType.REVISE_CONCEPT,
                reason = "Spaced repetition window is open. Memory decay risk is elevated.",
                priority = 85.0,
                estimatedTimeMinutes = 5,
                expectedOutcome = "Reinforce long-term synaptic retention."
            )

            secondaryActions.add(
                LearningAction(
                    studentId = studentId,
                    conceptId = conceptId,
                    conceptName = conceptName,
                    actionType = LearningActionType.ASK_QUESTION,
                    reason = "Directly test retrieval strength with a rapid recall question.",
                    priority = 72.0,
                    estimatedTimeMinutes = 2
                )
            )

            return@withContext Pair(primary, secondaryActions)
        }

        // 6. Priority 5: Concept Gap / First Time Study
        if (attempts == 0 || mastery < 40.0) {
            val primary = LearningAction(
                studentId = studentId,
                conceptId = conceptId,
                conceptName = conceptName,
                actionType = LearningActionType.TEACH_CONCEPT,
                reason = "Initial foundational instruction required for high-yield NEET concept.",
                priority = 80.0,
                estimatedTimeMinutes = 6,
                expectedOutcome = "Understand sequential biological mechanism and key scientific terms."
            )

            secondaryActions.add(
                LearningAction(
                    studentId = studentId,
                    conceptId = conceptId,
                    conceptName = conceptName,
                    actionType = LearningActionType.SHOW_VISUAL,
                    reason = "Explore visual pathway diagram.",
                    priority = 70.0,
                    estimatedTimeMinutes = 3
                )
            )
            secondaryActions.add(
                LearningAction(
                    studentId = studentId,
                    conceptId = conceptId,
                    conceptName = conceptName,
                    actionType = LearningActionType.ASK_QUESTION,
                    reason = "Take quick check diagnostic question.",
                    priority = 65.0,
                    estimatedTimeMinutes = 2
                )
            )

            return@withContext Pair(primary, secondaryActions)
        }

        // 7. Priority 6: Developing / Proficient Practice
        if (mastery < 80.0) {
            val primary = LearningAction(
                studentId = studentId,
                conceptId = conceptId,
                conceptName = conceptName,
                actionType = LearningActionType.TARGETED_PRACTICE,
                reason = "Targeted MCQs to bridge current mastery (${mastery.toInt()}%) to exam excellence (≥85%).",
                priority = 75.0,
                estimatedTimeMinutes = 5,
                expectedOutcome = "Strengthen problem solving and speed on NEET-style questions."
            )

            secondaryActions.add(
                LearningAction(
                    studentId = studentId,
                    conceptId = conceptId,
                    conceptName = conceptName,
                    actionType = LearningActionType.GIVE_EXAMPLE,
                    reason = "Review guided application example.",
                    priority = 60.0,
                    estimatedTimeMinutes = 3
                )
            )

            return@withContext Pair(primary, secondaryActions)
        }

        // 8. Priority 7: Mastered Concept -> Advance or Harder Challenge
        val primary = LearningAction(
            studentId = studentId,
            conceptId = conceptId,
            conceptName = conceptName,
            actionType = LearningActionType.MOVE_FORWARD,
            reason = "High mastery achieved (${mastery.toInt()}%). Ready to advance to downstream concepts or chapter assessment.",
            priority = 70.0,
            estimatedTimeMinutes = 2,
            expectedOutcome = "Progress curriculum to next downstream node in concept DAG."
        )

        secondaryActions.add(
            LearningAction(
                studentId = studentId,
                conceptId = conceptId,
                conceptName = conceptName,
                actionType = LearningActionType.CHAPTER_ASSESSMENT,
                reason = "Test comprehensive unit integration with mixed-concept challenge.",
                priority = 65.0,
                estimatedTimeMinutes = 10
            )
        )

        Pair(primary, secondaryActions)
    }
}
