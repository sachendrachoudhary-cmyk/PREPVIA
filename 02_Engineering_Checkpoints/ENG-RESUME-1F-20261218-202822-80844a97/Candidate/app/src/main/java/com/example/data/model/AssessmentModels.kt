package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Phase 3D.1 — Subject-Agnostic Assessment Core Domain Models
 *
 * Designed to support:
 * - Current: BIOLOGY (NEET)
 * - Future: CHEMISTRY (NEET/JEE), PHYSICS (NEET/JEE), MATHEMATICS (JEE)
 * - Future: Sunday Competitive Exams (11:00 AM IST)
 */

enum class AssessmentType {
    PRACTICE,
    CHAPTER_TEST,
    TOPIC_TEST,
    SUBJECT_TEST,
    FULL_SYLLABUS_TEST,
    PYQ_TEST,
    MISTAKE_TEST,
    REVISION_TEST,
    COMPETITIVE_EXAM
}

enum class AssessmentStatus {
    NOT_STARTED,
    IN_PROGRESS,
    SUBMITTED,
    AUTO_SUBMITTED,
    EXPIRED,
    EVALUATED,
    RESULT_RELEASED
}

enum class QuestionNavStatus {
    UNANSWERED,
    ANSWERED,
    MARKED_FOR_REVIEW,
    ANSWERED_AND_MARKED
}

enum class AssessmentQuestionSource {
    NCERT,
    NEET_STYLE,
    JEE_STYLE,
    PYQ,
    RECOVERY,
    ADAPTIVE
}

enum class AssessmentSelectionMode {
    FIXED,
    CURRICULUM,
    ADAPTIVE,
    MISTAKE_BASED,
    PYQ,
    MIXED
}

/**
 * Subject-Agnostic Assessment Definition Entity
 */
@Entity(
    tableName = "assessment_definitions",
    indices = [
        Index("subjectId"),
        Index("examType"),
        Index("assessmentType"),
        Index("chapterId"),
        Index("isPublished")
    ]
)
data class AssessmentDefinitionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val subjectId: String = "BIOLOGY", // BIOLOGY, PHYSICS, CHEMISTRY, MATHEMATICS
    val examType: String = "NEET", // NEET, JEE_MAIN, JEE_ADVANCED
    val assessmentType: String = AssessmentType.CHAPTER_TEST.name,
    val selectionMode: String = AssessmentSelectionMode.CURRICULUM.name,
    val chapterId: String? = null,
    val topicId: String? = null,
    val conceptId: String? = null,
    val durationSeconds: Int = 1800, // Default 30 minutes
    val questionCount: Int = 15,
    val maximumMarks: Int = 60,
    val marksPerQuestion: Int = 4,
    val negativeMarks: Int = 1,
    val shuffleQuestions: Boolean = false,
    val shuffleOptions: Boolean = false,
    val allowNavigation: Boolean = true,
    val allowBackNavigation: Boolean = true,
    val autoSubmitOnTimeout: Boolean = true,
    val startTime: Long? = null, // Future Sunday Exam compatibility
    val endTime: Long? = null,
    val resultReleaseTime: Long? = null,
    val isPublished: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Maps Questions to Assessments with order index and custom weights
 */
@Entity(
    tableName = "assessment_questions",
    foreignKeys = [
        ForeignKey(
            entity = AssessmentDefinitionEntity::class,
            parentColumns = ["id"],
            childColumns = ["assessmentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["id"],
            childColumns = ["questionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("assessmentId"),
        Index("questionId"),
        Index("conceptId"),
        Index(value = ["assessmentId", "questionId"], unique = true)
    ]
)
data class AssessmentQuestionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val assessmentId: String,
    val questionId: String,
    val orderIndex: Int = 1,
    val marks: Int = 4,
    val negativeMarks: Int = 1,
    val conceptId: String = ""
)

/**
 * Persistent Assessment Session (survives process recreation, rotation, backgrounding)
 */
@Entity(
    tableName = "assessment_sessions",
    foreignKeys = [
        ForeignKey(
            entity = AssessmentDefinitionEntity::class,
            parentColumns = ["id"],
            childColumns = ["assessmentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("assessmentId"), Index("studentId"), Index("status")]
)
data class AssessmentSessionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val assessmentId: String,
    val studentId: String = "default_learner",
    val startedAt: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 1800,
    val expiresAt: Long = System.currentTimeMillis() + (1800 * 1000L),
    val submittedAt: Long? = null,
    val score: Int = 0,
    val maximumMarks: Int = 0,
    val correctCount: Int = 0,
    val incorrectCount: Int = 0,
    val unattemptedCount: Int = 0,
    val accuracyPct: Double = 0.0,
    val percentage: Double = 0.0,
    val timeSpentSeconds: Int = 0,
    val status: String = AssessmentStatus.IN_PROGRESS.name,
    val isEvaluated: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Persistent Answer / Attempt for each question in a session
 */
@Entity(
    tableName = "assessment_attempts",
    foreignKeys = [
        ForeignKey(
            entity = AssessmentSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("questionId"), Index("conceptId")]
)
data class AssessmentAttemptEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val sessionId: String,
    val questionId: String,
    val conceptId: String = "",
    val selectedOptionId: String? = null,
    val isCorrect: Boolean = false,
    val timeSpentSeconds: Int = 0,
    val isMarkedForReview: Boolean = false,
    val confidenceLevel: Int? = null, // 1 (Guessing) to 5 (Very High)
    val answeredAt: Long = System.currentTimeMillis()
)

/**
 * Persistent Assessment Result Record (Evaluated score & analytics)
 */
@Entity(
    tableName = "assessment_results",
    foreignKeys = [
        ForeignKey(
            entity = AssessmentSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("assessmentId"), Index("studentId"), Index("evaluatedAt")]
)
data class AssessmentResultEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val assessmentId: String,
    val sessionId: String,
    val studentId: String = "default_learner",
    val assessmentTitle: String,
    val subjectId: String = "BIOLOGY",
    val examType: String = "NEET",
    val assessmentType: String = AssessmentType.CHAPTER_TEST.name,
    val score: Int = 0,
    val maximumMarks: Int = 0,
    val percentage: Double = 0.0,
    val correctCount: Int = 0,
    val incorrectCount: Int = 0,
    val unattemptedCount: Int = 0,
    val accuracyPct: Double = 0.0,
    val timeSpentSeconds: Int = 0,
    val completionStatus: String = AssessmentStatus.SUBMITTED.name,
    val evaluatedAt: Long = System.currentTimeMillis(),
    val weakConcepts: List<String> = emptyList(), // Concepts needing remediation
    val conceptBreakdownJson: String = "[]" // Serialized concept-level performance
)

/**
 * Concept-level performance data for adaptive learning loop
 */
data class ConceptAssessmentMetric(
    val conceptId: String,
    val conceptTitle: String,
    val totalQuestions: Int,
    val attempted: Int,
    val correct: Int,
    val incorrect: Int,
    val accuracyPct: Double,
    val needsRemediation: Boolean
)

/**
 * Question Display Model in Assessment Runner
 */
data class AssessmentQuestionDisplay(
    val question: QuestionEntity,
    val options: List<QuestionOptionEntity>,
    val pyqMapping: PyqMappingEntity? = null,
    val conceptName: String = "",
    val orderIndex: Int = 1,
    val marks: Int = 4,
    val negativeMarks: Int = 1,
    val selectedOptionId: String? = null,
    val isMarkedForReview: Boolean = false,
    val status: QuestionNavStatus = QuestionNavStatus.UNANSWERED,
    val timeSpentSeconds: Int = 0,
    val confidenceLevel: Int? = null
)

/**
 * Comprehensive Post-Assessment Review Item
 */
data class AssessmentReviewItem(
    val questionDisplay: AssessmentQuestionDisplay,
    val correctOption: QuestionOptionEntity?,
    val selectedOption: QuestionOptionEntity?,
    val isCorrect: Boolean,
    val explanation: String,
    val ncertCitation: String,
    val pyqProvenance: String?
)

/**
 * In-Memory Active Session UI State
 */
data class AssessmentSessionState(
    val definition: AssessmentDefinitionEntity,
    val session: AssessmentSessionEntity,
    val questions: List<AssessmentQuestionDisplay>,
    val currentQuestionIndex: Int = 0,
    val remainingTimeSeconds: Long = 0L,
    val isSubmitting: Boolean = false,
    val isFinished: Boolean = false,
    val result: AssessmentResultEntity? = null,
    val reviewItems: List<AssessmentReviewItem> = emptyList()
)
