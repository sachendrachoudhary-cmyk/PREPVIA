package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Phase 2C AI Teacher Agent & Instructional Orchestration Models
 */

enum class InstructionalState {
    IDLE,
    ASSESSING,
    DIAGNOSING,
    PLANNING,
    TEACHING,
    VISUALIZING,
    QUESTIONING,
    EVALUATING,
    REMEDIATING,
    RETESTING,
    REVISING,
    MASTERED,
    ESCALATED,
    COMPLETED
}

enum class LearningActionType {
    ASSESS_CONCEPT,
    TEACH_CONCEPT,
    TEACH_PREREQUISITE,
    SHOW_VISUAL,
    ASK_QUESTION,
    GIVE_HINT,
    GIVE_EXAMPLE,
    CORRECT_MISCONCEPTION,
    REVISE_CONCEPT,
    TARGETED_PRACTICE,
    RECOVERY_TEST,
    CHAPTER_ASSESSMENT,
    MOVE_FORWARD,
    END_SESSION
}

enum class TeachingStrategy {
    FROM_ZERO,
    FOUNDATION_FIRST,
    DIRECT_EXPLANATION,
    ANALOGY,
    VISUAL_FIRST,
    EXAMPLE_FIRST,
    SOCRATIC,
    MISCONCEPTION_CORRECTION,
    RETRIEVAL_PRACTICE,
    EXAM_CRASH_REVIEW,
    MISTAKE_RECOVERY
}

enum class HintLevel {
    HINT_1_CONCEPTUAL,
    HINT_2_RELATIONSHIP,
    HINT_3_NEAR_SOLUTION
}

enum class ExampleTier {
    WORKED_EXAMPLE,
    GUIDED_EXAMPLE,
    INDEPENDENT_QUESTION
}

data class LearningAction(
    val actionId: String = UUID.randomUUID().toString(),
    val studentId: String = "default_learner",
    val conceptId: String,
    val conceptName: String = "",
    val actionType: LearningActionType,
    val reason: String,
    val priority: Double = 50.0, // 0.0 - 100.0
    val estimatedTimeMinutes: Int = 5,
    val difficulty: String = "MEDIUM",
    val expectedOutcome: String = "",
    val targetPrerequisiteId: String? = null,
    val visualAssetRef: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

data class TeachingPlan(
    val planId: String = UUID.randomUUID().toString(),
    val goal: String,
    val conceptId: String,
    val conceptName: String,
    val prerequisiteId: String? = null,
    val prerequisiteName: String? = null,
    val learningObjective: String,
    val teachingMode: AdaptiveTeachingMode = AdaptiveTeachingMode.STANDARD,
    val teachingStrategy: TeachingStrategy = TeachingStrategy.DIRECT_EXPLANATION,
    val estimatedDurationMinutes: Int = 15,
    val visualRequired: Boolean = false,
    val exampleRequired: Boolean = false,
    val questionCount: Int = 3,
    val difficulty: AdaptiveDifficulty = AdaptiveDifficulty.MEDIUM,
    val successCriteria: String = "≥80% on targeted questions & no unresolved blockers",
    val currentStepIndex: Int = 0,
    val isCompleted: Boolean = false
)

data class TeacherContext(
    val studentId: String = "default_learner",
    val currentConceptId: String,
    val currentConceptName: String,
    val currentChapterName: String,
    val masteryScore: Double,
    val knowledgeState: ConceptKnowledgeState,
    val weakPrerequisites: List<String> = emptyList(),
    val recentMistakes: List<String> = emptyList(),
    val mistakeDiagnosis: String? = null,
    val retentionRisk: RetentionRiskLevel = RetentionRiskLevel.LOW,
    val confidenceState: String = "CALIBRATED", // 1 to 5 or label
    val learningGoal: String,
    val sessionDurationMinutes: Int = 15,
    val currentDifficulty: String = "MEDIUM",
    val previousActions: List<String> = emptyList(),
    val approvedContentReference: String = ""
) {
    fun toPromptContext(): String {
        return buildString {
            appendLine("=== AI TEACHER COMPACT CONTEXT ===")
            appendLine("Student: $studentId | Target Concept: $currentConceptName ($currentChapterName)")
            appendLine("Mastery: ${masteryScore.toInt()}% ($knowledgeState) | Difficulty: $currentDifficulty | Goal: $learningGoal")
            if (weakPrerequisites.isNotEmpty()) {
                appendLine("Prerequisite Blockers: ${weakPrerequisites.joinToString(", ")}")
            }
            if (!mistakeDiagnosis.isNullOrBlank()) {
                appendLine("Active Diagnosis: $mistakeDiagnosis")
            }
            if (recentMistakes.isNotEmpty()) {
                appendLine("Mistake Evidence: ${recentMistakes.take(2).joinToString("; ")}")
            }
            appendLine("Retention Risk: $retentionRisk | Confidence: $confidenceState")
            if (previousActions.isNotEmpty()) {
                appendLine("Recent Actions: ${previousActions.takeLast(3).joinToString(" -> ")}")
            }
            if (approvedContentReference.isNotBlank()) {
                appendLine("Verified Curriculum Anchor: ${approvedContentReference.take(300)}")
            }
        }
    }
}

data class SocraticTurn(
    val turnIndex: Int,
    val questionPrompt: String,
    val expectedKeyConcepts: List<String>,
    val studentResponse: String? = null,
    val isUnderstood: Boolean = false,
    val feedback: String = "",
    val hintProvided: String? = null
)

@Entity(
    tableName = "teaching_sessions",
    indices = [Index("studentId"), Index("conceptId"), Index("currentState")]
)
data class TeachingSessionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val studentId: String = "default_learner",
    val conceptId: String,
    val conceptName: String,
    val chapterName: String = "NEET Biology",
    val goal: String,
    val currentState: String = InstructionalState.IDLE.name,
    val teachingStrategy: String = TeachingStrategy.DIRECT_EXPLANATION.name,
    val teachingMode: String = AdaptiveTeachingMode.STANDARD.name,
    val initialMastery: Double = 0.0,
    val currentMastery: Double = 0.0,
    val targetMastery: Double = 80.0,
    val plannedDurationMinutes: Int = 15,
    val elapsedSeconds: Int = 0,
    val remediationCycles: Int = 0,
    val maxRemediationCycles: Int = 3,
    val isEscalated: Boolean = false,
    val escalationReason: String? = null,
    val isCompleted: Boolean = false,
    val activeQuestionId: String? = null,
    val currentHintLevel: Int = 0, // 0 = None, 1 = H1, 2 = H2, 3 = H3
    val socraticStep: Int = 0,
    val whyThisActionReason: String = "",
    val tokensUsed: Int = 0,
    val aiCostUsd: Double = 0.0,
    val startedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val lastActiveAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "teaching_actions",
    foreignKeys = [
        ForeignKey(
            entity = TeachingSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("studentId"), Index("actionType")]
)
data class TeachingActionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val sessionId: String,
    val studentId: String = "default_learner",
    val conceptId: String,
    val actionType: String, // LearningActionType
    val reason: String,
    val priority: Double,
    val sequenceOrder: Int,
    val stateBefore: String,
    val stateAfter: String,
    val status: String = "COMPLETED", // PENDING, IN_PROGRESS, COMPLETED, SKIPPED
    val durationSeconds: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "teaching_interactions",
    foreignKeys = [
        ForeignKey(
            entity = TeachingSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("conceptId"), Index("studentId")]
)
data class TeachingInteractionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val sessionId: String,
    val studentId: String = "default_learner",
    val conceptId: String,
    val interactionType: String, // EXPLANATION, QUESTION, HINT, EXAMPLE, SOCRATIC_TURN, REMEDIATION
    val teacherPrompt: String,
    val studentResponse: String? = null,
    val isCorrect: Boolean? = null,
    val confidenceRating: Int? = null,
    val hintLevelUsed: Int = 0,
    val aiModelUsed: String? = null,
    val tokensIn: Int = 0,
    val tokensOut: Int = 0,
    val costUsd: Double = 0.0,
    val isFallback: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "teaching_outcomes",
    foreignKeys = [
        ForeignKey(
            entity = TeachingSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("studentId"), Index("conceptId")]
)
data class TeachingOutcomeEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val sessionId: String,
    val studentId: String = "default_learner",
    val conceptId: String,
    val initialMastery: Double,
    val finalMastery: Double,
    val masteryImprovement: Double,
    val questionsAttempted: Int,
    val questionsCorrect: Int,
    val accuracyPct: Double,
    val hintsUsed: Int,
    val remediationCycles: Int,
    val mistakeRecovered: Boolean,
    val revisionScheduled: Boolean,
    val nextScheduledRevision: Long?,
    val recommendedNextAction: String,
    val sessionDurationSeconds: Int,
    val completionStatus: String = "COMPLETED", // COMPLETED, TIMEOUT, ESCALATED, EXITED
    val evaluatedAt: Long = System.currentTimeMillis()
)

data class TeacherAgentPerformanceSummary(
    val totalSessions: Int = 0,
    val completionRatePct: Double = 0.0,
    val avgMasteryImprovement: Double = 0.0,
    val avgRemediationCount: Double = 0.0,
    val avgSessionTimeMinutes: Double = 0.0,
    val mostUsedStrategy: String = "DIRECT_EXPLANATION",
    val mostEffectiveStrategy: String = "FOUNDATION_FIRST",
    val totalAiCostUsd: Double = 0.0,
    val avgAiCostPerSessionUsd: Double = 0.0,
    val avgAiLatencyMs: Long = 250L,
    val fallbackRatePct: Double = 0.0
)
