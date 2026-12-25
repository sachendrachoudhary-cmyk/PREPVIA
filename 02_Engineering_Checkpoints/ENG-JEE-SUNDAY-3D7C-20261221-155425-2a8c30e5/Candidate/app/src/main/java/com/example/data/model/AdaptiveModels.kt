package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Phase 2B Adaptive AI Teaching & Personalized Learning Engine Models
 */

enum class ConceptKnowledgeState {
    UNKNOWN,
    LEARNING,
    WEAK,
    DEVELOPING,
    PROFICIENT,
    STRONG,
    MASTERED,
    AT_RISK,
    FORGOTTEN
}

enum class MistakeRootCause {
    CONCEPT_GAP,
    PREREQUISITE_GAP,
    MISCONCEPTION,
    MEMORY_FAILURE,
    APPLICATION_FAILURE,
    QUESTION_INTERPRETATION,
    CARELESS_ERROR,
    CALCULATION_ERROR,
    CONCEPT_CONFUSION,
    INSUFFICIENT_RECALL,
    UNIT_ERROR,
    DIMENSION_ERROR,
    SIGN_ERROR,
    FORMULA_RECALL_ERROR,
    FORMULA_APPLICATION_ERROR,
    CONCEPT_CONFLATION,
    GRAPH_INTERPRETATION_ERROR,
    DIAGRAM_INTERPRETATION_ERROR,
    MULTI_STEP_ERROR,
    UNKNOWN
}

enum class MistakeSeverity {
    MINOR,
    MODERATE,
    SERIOUS,
    CRITICAL
}

enum class AdaptiveTeachingMode {
    SIMPLE,
    STANDARD,
    DETAILED,
    SOCRATIC,
    EXAM,
    RAPID_REVISION,
    MISTAKE_RECOVERY,
    TEACH_FROM_ZERO
}

enum class AdaptiveDifficulty {
    EASY,
    MEDIUM,
    HARD,
    VERY_HARD
}

enum class RetentionRiskLevel {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}

enum class ConfidenceCalibrationType {
    OVERCONFIDENCE,
    UNDERCONFIDENCE,
    CALIBRATED
}

enum class RecommendationAction {
    STUDY_NOW,
    REVISE_NOW,
    PRACTICE_NOW,
    RECOVER_MISTAKE,
    LEARN_PREREQUISITE,
    TAKE_TEST,
    NO_ACTION_REQUIRED
}

enum class LearningSessionType {
    QUICK_STUDY,
    FOCUS_SESSION,
    DEEP_STUDY,
    REVISION,
    MISTAKE_RECOVERY,
    EXAM_PRACTICE
}

enum class LearningSessionStep {
    GOAL,
    DIAGNOSTIC,
    TEACH,
    VISUAL,
    PRACTICE,
    RECOVERY,
    RETEST,
    MASTERY,
    REVISION,
    COMPLETED
}

@Entity(
    tableName = "learner_concept_states",
    foreignKeys = [
        ForeignKey(
            entity = ConceptEntity::class,
            parentColumns = ["id"],
            childColumns = ["conceptId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("conceptId"), Index("studentId"), Index("state")]
)
data class LearnerConceptStateEntity(
    val conceptId: String,
    val studentId: String = "default_learner",
    @PrimaryKey val id: String = "${studentId}_${conceptId}",
    val masteryScore: Double = 0.0, // 0.0 - 100.0
    val confidenceScore: Double = 50.0, // 0.0 - 100.0
    val retentionScore: Double = 100.0, // 0.0 - 100.0
    val accuracy: Double = 0.0, // 0.0 - 1.0
    val recentAccuracy: Double = 0.0, // Last 5 attempts (0.0 - 1.0)
    val historicalAccuracy: Double = 0.0, // Lifetime (0.0 - 1.0)
    val mistakeCount: Int = 0,
    val recoveryCount: Int = 0,
    val learningAttempts: Int = 0,
    val lastStudied: Long = 0L,
    val lastTested: Long = 0L,
    val nextRevision: Long = 0L,
    val difficultyLevel: String = "MEDIUM", // EASY, MEDIUM, HARD, VERY_HARD
    val learningVelocity: Double = 1.0, // Mastery gain per minute of study
    val state: String = "UNKNOWN", // ConceptKnowledgeState string
    val algorithmVersion: String = "v2.0",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "mistake_diagnoses",
    foreignKeys = [
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["id"],
            childColumns = ["questionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ConceptEntity::class,
            parentColumns = ["id"],
            childColumns = ["conceptId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("questionId"), Index("conceptId"), Index("studentId"), Index("rootCause")]
)
data class MistakeDiagnosisEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val questionId: String,
    val conceptId: String,
    val studentId: String = "default_learner",
    val selectedOptionId: String,
    val rootCause: String = "CONCEPT_GAP", // MistakeRootCause string
    val severity: String = "MODERATE", // MistakeSeverity string
    val diagnosisConfidence: Double = 0.85, // 0.0 - 1.0
    val evidenceText: String = "",
    val missingPrerequisiteId: String? = null,
    val misconceptionIdentified: String? = null,
    val recommendedStrategy: String = "fundamental_explanation",
    val recoveryStatus: String = "PENDING", // PENDING, IN_RECOVERY, RESOLVED, ESCALATED
    val escalationLevel: Int = 0, // 0: None, 1: Deep Remediation, 2: Prerequisite Gate
    val targetedQuestionIds: List<String> = emptyList(),
    val diagnosedAt: Long = System.currentTimeMillis(),
    val resolvedAt: Long? = null
)

@Entity(
    tableName = "adaptive_recommendations",
    foreignKeys = [
        ForeignKey(
            entity = ConceptEntity::class,
            parentColumns = ["id"],
            childColumns = ["conceptId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("conceptId"), Index("studentId"), Index("action")]
)
data class AdaptiveRecommendationEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val studentId: String = "default_learner",
    val conceptId: String,
    val action: String = "STUDY_NOW", // RecommendationAction
    val priorityScore: Double = 50.0, // 0.0 - 100.0
    val recommendedDurationMinutes: Int = 15,
    val reason: String = "",
    val prerequisiteConceptId: String? = null,
    val targetDifficulty: String = "MEDIUM",
    val isPrimaryDailyFocus: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "learning_sessions",
    indices = [Index("studentId"), Index("conceptId"), Index("sessionType")]
)
data class LearningSessionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val studentId: String = "default_learner",
    val conceptId: String,
    val sessionType: String = "FOCUS_SESSION", // LearningSessionType
    val currentStep: String = "GOAL", // LearningSessionStep
    val targetDurationMinutes: Int = 15,
    val timeSpentSeconds: Int = 0,
    val initialMastery: Double = 0.0,
    val finalMastery: Double = 0.0,
    val questionsAttempted: Int = 0,
    val questionsCorrect: Int = 0,
    val mistakeRecoverySuccess: Boolean = false,
    val startedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)

@Entity(
    tableName = "confidence_calibrations",
    foreignKeys = [
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["id"],
            childColumns = ["questionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("questionId"), Index("studentId")]
)
data class ConfidenceCalibrationEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val studentId: String = "default_learner",
    val questionId: String,
    val conceptId: String,
    val confidenceRating: Int = 3, // 1 to 5
    val isCorrect: Boolean = false,
    val calibrationType: String = "CALIBRATED", // ConfidenceCalibrationType
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "retention_states",
    foreignKeys = [
        ForeignKey(
            entity = ConceptEntity::class,
            parentColumns = ["id"],
            childColumns = ["conceptId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("conceptId"), Index("studentId")]
)
data class RetentionStateEntity(
    val conceptId: String,
    val studentId: String = "default_learner",
    @PrimaryKey val id: String = "${studentId}_${conceptId}",
    val recallStage: Int = 0, // 0: Learning, 1: 1st Recall, 2: 2nd Recall, 3: 3rd Recall, 4: Mastered
    val retentionScore: Double = 100.0, // 0.0 - 100.0
    val riskLevel: String = "LOW", // RetentionRiskLevel
    val lastRecallTime: Long = System.currentTimeMillis(),
    val nextScheduledRecall: Long = System.currentTimeMillis() + 86400000L,
    val consecutiveCorrectRecalls: Int = 0,
    val memoryDecayHalfLifeDays: Double = 3.0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "learning_plans",
    indices = [Index("studentId"), Index("allocatedMinutes")]
)
data class LearningPlanEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val studentId: String = "default_learner",
    val allocatedMinutes: Int = 30, // 5, 15, 30, 60
    val plannedActivitiesJson: String = "[]", // List of PlannedActivity items as JSON
    val primaryFocusConceptId: String = "",
    val generatedAt: Long = System.currentTimeMillis(),
    val completedActivitiesCount: Int = 0,
    val totalActivitiesCount: Int = 0
)

@Entity(
    tableName = "readiness_snapshots",
    indices = [Index("studentId"), Index("calculatedAt")]
)
data class ReadinessSnapshotEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val studentId: String = "default_learner",
    val overallBiologyReadiness: Double = 0.0, // 0.0 - 100.0
    val syllabusCoveragePct: Double = 0.0,
    val activeMasteryAvg: Double = 0.0,
    val retentionIndex: Double = 0.0,
    val pyqMasteryScore: Double = 0.0,
    val confidenceCalibrationScore: Double = 0.0,
    val consistencyScore: Double = 0.0,
    val estimatedNeetMarks: Int = 0, // e.g. 280 / 360
    val calculatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "admin_adaptive_configs"
)
data class AdminAdaptiveConfigEntity(
    @PrimaryKey val id: String = "default_config",
    val recentPerformanceWeight: Double = 0.30,
    val historicalPerformanceWeight: Double = 0.20,
    val questionDifficultyWeight: Double = 0.20,
    val retentionScoreWeight: Double = 0.15,
    val mistakeRecoveryWeight: Double = 0.10,
    val prerequisiteMasteryWeight: Double = 0.05,
    val confidenceCalibrationWeight: Double = 0.00,
    val weakMasteryThreshold: Double = 60.0,
    val masteredThreshold: Double = 85.0,
    val dailyPlanDefaultMinutes: Int = 30,
    val preferredAiModel: String = "gemini-2.5-flash",
    val aiTutorTokenLimit: Int = 400,
    val algorithmVersion: String = "2.0.0",
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Compact AI Context Object for Adaptive Tutoring (Step 8)
 */
data class AdaptiveTutorContext(
    val currentConcept: String,
    val chapter: String,
    val masteryScore: Int,
    val knowledgeState: String,
    val confidenceRating: Int, // 1 - 5
    val rootCauseDiagnosis: String?,
    val weakPrerequisites: List<String>,
    val recentMistakesSummary: List<String>,
    val learningMode: String,
    val currentQuestionContext: String?,
    val targetDifficulty: String,
    val availableTimeMinutes: Int,
    val revisionStatus: String
) {
    fun toCompactPromptContext(): String {
        return buildString {
            appendLine("=== ADAPTIVE LEARNER CONTEXT ===")
            appendLine("Target Concept: $currentConcept ($chapter)")
            appendLine("Current Mastery: $masteryScore/100 | State: $knowledgeState")
            appendLine("Confidence Rating: $confidenceRating/5 | Mode: $learningMode | Target Difficulty: $targetDifficulty")
            if (!rootCauseDiagnosis.isNullOrBlank()) {
                appendLine("Identified Mistake Root Cause: $rootCauseDiagnosis")
            }
            if (weakPrerequisites.isNotEmpty()) {
                appendLine("Unresolved Prerequisites: ${weakPrerequisites.joinToString(", ")}")
            }
            if (recentMistakesSummary.isNotEmpty()) {
                appendLine("Recent Confusion Points: ${recentMistakesSummary.take(2).joinToString("; ")}")
            }
            if (!currentQuestionContext.isNullOrBlank()) {
                appendLine("Active Question Context: $currentQuestionContext")
            }
            appendLine("Revision Urgency: $revisionStatus | Available Session Time: ${availableTimeMinutes}m")
        }
    }
}

/**
 * UI & Aggregated Composite Models for Phase 2B
 */
data class PlannedActivity(
    val id: String = UUID.randomUUID().toString(),
    val activityType: String, // STUDY, REVISE, PRACTICE, RECOVER, TEST
    val conceptId: String,
    val conceptName: String,
    val chapterName: String,
    val allocatedMinutes: Int,
    val reason: String,
    val isCompleted: Boolean = false
)

data class ConceptPriority(
    val conceptId: String,
    val conceptName: String,
    val chapterName: String,
    val weaknessScore: Double, // 0 - 100
    val neetImportanceWeight: Double, // 0 - 100
    val mistakeFrequency: Int,
    val retentionRisk: RetentionRiskLevel,
    val dependencyImpactScore: Double, // Downstream blockage
    val totalPriorityScore: Double
)

data class QuestionPriority(
    val questionWithOptions: QuestionWithOptions,
    val conceptPriority: Double,
    val difficultySuitability: Double,
    val misconceptionAlignment: Double,
    val noveltyScore: Double,
    val revisionNeedScore: Double,
    val compositePriorityScore: Double
)

data class ChapterReadiness(
    val chapterId: String,
    val chapterName: String,
    val readinessScore: Double,
    val coveragePct: Double,
    val retentionPct: Double,
    val pyqAccuracyPct: Double,
    val weakConcepts: List<String>,
    val highRiskRetentionConcepts: List<String>
)

data class WeakAreaAnalysis(
    val conceptId: String,
    val conceptName: String,
    val chapterName: String,
    val masteryScore: Double,
    val weaknessImpactScore: Double,
    val rootCause: MistakeRootCause,
    val missingPrerequisite: String?,
    val recommendedAction: RecommendationAction,
    val actionReason: String
)
