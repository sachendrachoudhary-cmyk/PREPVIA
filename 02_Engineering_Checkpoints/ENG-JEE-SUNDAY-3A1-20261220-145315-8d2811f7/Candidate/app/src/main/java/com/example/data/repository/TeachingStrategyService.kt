package com.example.data.repository

import com.example.data.model.AdaptiveTeachingMode
import com.example.data.model.ConceptKnowledgeState
import com.example.data.model.ConfidenceCalibrationType
import com.example.data.model.LearnerConceptStateEntity
import com.example.data.model.MistakeDiagnosisEntity
import com.example.data.model.MistakeRootCause
import com.example.data.model.RetentionRiskLevel
import com.example.data.model.TeachingPlan
import com.example.data.model.TeachingStrategy
import java.util.UUID

/**
 * Phase 2C Teaching Strategy Selector (Section 8 & 9)
 * Selects pedagogical strategies based on learner state, mistake root cause,
 * prerequisite health, confidence calibration, and retention risks.
 */
class TeachingStrategyService {

    fun determineTeachingStrategy(
        conceptState: LearnerConceptStateEntity?,
        activeMistakeDiagnosis: MistakeDiagnosisEntity?,
        hasWeakPrerequisites: Boolean,
        calibrationType: ConfidenceCalibrationType,
        isSpacedRevisionDue: Boolean,
        requestedMode: AdaptiveTeachingMode = AdaptiveTeachingMode.STANDARD
    ): TeachingStrategy {
        // Explicit mode overrides where appropriate
        if (requestedMode == AdaptiveTeachingMode.SOCRATIC) {
            return TeachingStrategy.SOCRATIC
        }
        if (requestedMode == AdaptiveTeachingMode.RAPID_REVISION) {
            return TeachingStrategy.EXAM_CRASH_REVIEW
        }
        if (requestedMode == AdaptiveTeachingMode.TEACH_FROM_ZERO) {
            return TeachingStrategy.FROM_ZERO
        }

        // Rule 1: Prerequisite Gap -> Foundation First / Prerequisite Instruction
        if (hasWeakPrerequisites) {
            return TeachingStrategy.FOUNDATION_FIRST
        }

        // Rule 2: Active Unresolved Mistake Analysis
        if (activeMistakeDiagnosis != null && activeMistakeDiagnosis.recoveryStatus != "RESOLVED") {
            val rootCause = try {
                MistakeRootCause.valueOf(activeMistakeDiagnosis.rootCause)
            } catch (e: Exception) {
                MistakeRootCause.CONCEPT_GAP
            }

            return when (rootCause) {
                MistakeRootCause.MISCONCEPTION -> TeachingStrategy.MISCONCEPTION_CORRECTION
                MistakeRootCause.APPLICATION_FAILURE -> TeachingStrategy.EXAMPLE_FIRST
                MistakeRootCause.MEMORY_FAILURE, MistakeRootCause.INSUFFICIENT_RECALL -> TeachingStrategy.RETRIEVAL_PRACTICE
                MistakeRootCause.CONCEPT_GAP, MistakeRootCause.PREREQUISITE_GAP -> TeachingStrategy.FOUNDATION_FIRST
                else -> TeachingStrategy.MISTAKE_RECOVERY
            }
        }

        // Rule 3: High Confidence + Wrong Answer -> Misconception / Calibration Review
        if (calibrationType == ConfidenceCalibrationType.OVERCONFIDENCE) {
            return TeachingStrategy.MISCONCEPTION_CORRECTION
        }

        // Rule 4: Memory Failure / Due Revision / AT_RISK or FORGOTTEN state
        val knowledgeState = conceptState?.state?.let {
            try { ConceptKnowledgeState.valueOf(it) } catch (e: Exception) { ConceptKnowledgeState.UNKNOWN }
        } ?: ConceptKnowledgeState.UNKNOWN

        if (isSpacedRevisionDue || knowledgeState == ConceptKnowledgeState.FORGOTTEN || knowledgeState == ConceptKnowledgeState.AT_RISK) {
            return TeachingStrategy.RETRIEVAL_PRACTICE
        }

        // Rule 5: State & Mastery Level Rules
        val mastery = conceptState?.masteryScore ?: 0.0
        val attempts = conceptState?.learningAttempts ?: 0

        return when {
            attempts == 0 || knowledgeState == ConceptKnowledgeState.UNKNOWN -> TeachingStrategy.FROM_ZERO
            mastery < 45.0 || knowledgeState == ConceptKnowledgeState.WEAK -> TeachingStrategy.FOUNDATION_FIRST
            mastery >= 80.0 || knowledgeState == ConceptKnowledgeState.MASTERED -> TeachingStrategy.EXAM_CRASH_REVIEW
            mastery >= 65.0 -> TeachingStrategy.SOCRATIC
            requestedMode == AdaptiveTeachingMode.SIMPLE -> TeachingStrategy.ANALOGY
            else -> TeachingStrategy.DIRECT_EXPLANATION
        }
    }

    fun generateTeachingPlan(
        conceptId: String,
        conceptName: String,
        chapterName: String,
        goal: String,
        strategy: TeachingStrategy,
        mode: AdaptiveTeachingMode,
        prerequisiteId: String? = null,
        prerequisiteName: String? = null,
        estimatedDurationMinutes: Int = 15
    ): TeachingPlan {
        val visualRequired = strategy in listOf(
            TeachingStrategy.VISUAL_FIRST,
            TeachingStrategy.FROM_ZERO,
            TeachingStrategy.FOUNDATION_FIRST,
            TeachingStrategy.DIRECT_EXPLANATION
        )

        val exampleRequired = strategy in listOf(
            TeachingStrategy.EXAMPLE_FIRST,
            TeachingStrategy.MISCONCEPTION_CORRECTION,
            TeachingStrategy.FROM_ZERO,
            TeachingStrategy.MISTAKE_RECOVERY
        )

        val questionCount = when (strategy) {
            TeachingStrategy.EXAM_CRASH_REVIEW -> 4
            TeachingStrategy.RETRIEVAL_PRACTICE -> 3
            TeachingStrategy.SOCRATIC -> 3
            TeachingStrategy.FROM_ZERO -> 2
            else -> 2
        }

        val successCriteria = when (strategy) {
            TeachingStrategy.EXAM_CRASH_REVIEW -> "≥90% on hard/timed questions"
            TeachingStrategy.RETRIEVAL_PRACTICE -> "100% on key recall checkpoints"
            TeachingStrategy.MISCONCEPTION_CORRECTION -> "Correct identification of distinction trap"
            TeachingStrategy.FOUNDATION_FIRST -> "≥75% on prerequisite and fundamental checks"
            else -> "≥80% on targeted concept questions & zero blocker errors"
        }

        return TeachingPlan(
            planId = UUID.randomUUID().toString(),
            goal = goal,
            conceptId = conceptId,
            conceptName = conceptName,
            prerequisiteId = prerequisiteId,
            prerequisiteName = prerequisiteName,
            learningObjective = "Master core mechanisms and high-yield NEET exam distinctions for $conceptName ($chapterName)",
            teachingMode = mode,
            teachingStrategy = strategy,
            estimatedDurationMinutes = estimatedDurationMinutes,
            visualRequired = visualRequired,
            exampleRequired = exampleRequired,
            questionCount = questionCount,
            successCriteria = successCriteria
        )
    }
}
