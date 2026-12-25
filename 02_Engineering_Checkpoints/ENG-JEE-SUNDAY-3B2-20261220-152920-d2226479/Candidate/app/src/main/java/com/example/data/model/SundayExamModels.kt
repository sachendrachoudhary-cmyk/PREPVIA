package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Phase 3E — Sunday Common NEET Biology Exam Domain Models & Entities
 *
 * Recurring competitive examination conducted every Sunday at 11:00 AM IST (Asia/Kolkata).
 * Fixed questions, strict timer, automatic submission, +4/-1/0 marking,
 * result release exactly 10 minutes after exam closure, competition ranking,
 * chapter & concept intelligence, and seamless integration into progress and mastery loops.
 */

enum class SundayExamPublicationStatus {
    DRAFT,
    SCHEDULED,
    LIVE,
    CLOSED,
    PROCESSING_RESULTS,
    RESULTS_PUBLISHED,
    CANCELLED
}

enum class StudentExamState {
    NOT_STARTED,
    ELIGIBLE,
    STARTED,
    SUBMITTED,
    AUTO_SUBMITTED,
    RESULT_PENDING,
    RESULT_PUBLISHED,
    DISQUALIFIED
}

/**
 * Authoritative Sunday Exam Definition
 */
@Entity(
    tableName = "sunday_exam_definitions",
    indices = [
        Index("scheduledStartTime"),
        Index("status"),
        Index("subjectId"),
        Index("examType")
    ]
)
data class SundayExamDefinitionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String = "SUNDAY COMMON NEET BIOLOGY TEST",
    val description: String = "Authoritative recurring weekly competitive exam for NEET Biology aspirants.",
    val subjectId: String = "BIOLOGY",
    val examType: String = "NEET",
    val scheduledStartTime: Long, // Epoch millis: Sunday 11:00 AM IST
    val durationSeconds: Int = 3000, // Default 50 minutes (3000s)
    val questionCount: Int = 50,
    val marksPerQuestion: Int = 4,
    val negativeMarks: Int = 1,
    val resultReleaseTime: Long, // scheduledStartTime + (durationSeconds * 1000L) + (10 * 60 * 1000L)
    val status: String = SundayExamPublicationStatus.SCHEDULED.name,
    val eligibility: String = "ALL_REGISTERED_LEARNERS",
    val questionSelectionStrategy: String = "MIXED", // 60% Core NCERT, 40% Verified PYQs
    val assessmentDefinitionId: String? = null,
    val totalParticipants: Int = 0,
    val averageScore: Double = 0.0,
    val topScore: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Authoritative Student Participation Record
 * Enforces one official submission per student per Sunday exam.
 */
@Entity(
    tableName = "sunday_exam_participations",
    foreignKeys = [
        ForeignKey(
            entity = SundayExamDefinitionEntity::class,
            parentColumns = ["id"],
            childColumns = ["examId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["examId", "studentId"], unique = true),
        Index("examId"),
        Index("studentId"),
        Index("status"),
        Index("sessionId")
    ]
)
data class SundayExamParticipationEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val examId: String,
    val studentId: String = "default_learner",
    val sessionId: String,
    val status: String = StudentExamState.NOT_STARTED.name,
    val startedAt: Long? = null,
    val submittedAt: Long? = null,
    val score: Int = 0,
    val maximumMarks: Int = 200,
    val correctCount: Int = 0,
    val incorrectCount: Int = 0,
    val unattemptedCount: Int = 0,
    val accuracyPct: Double = 0.0,
    val percentage: Double = 0.0,
    val rank: Int = 0,
    val totalParticipants: Int = 0,
    val percentile: Double = 0.0,
    val isSynced: Boolean = true, // Offline sync status (RESULT_SYNC_PENDING vs SYNCED)
    val evaluatedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Chapter performance metric in Sunday Exam
 */
data class SundayExamChapterMetric(
    val chapterId: String,
    val chapterName: String,
    val questionsTotal: Int,
    val attempted: Int,
    val correct: Int,
    val incorrect: Int,
    val accuracyPct: Double,
    val isLimitedQuestions: Boolean
)

/**
 * Concept performance metric in Sunday Exam
 */
data class SundayExamConceptMetric(
    val conceptId: String,
    val conceptTitle: String,
    val attempted: Int,
    val correct: Int,
    val incorrect: Int,
    val accuracyPct: Double,
    val needsRemediation: Boolean
)

/**
 * Previous Sunday vs Current Sunday Exam comparison
 */
data class SundayExamComparison(
    val hasPreviousExam: Boolean = false,
    val previousScore: Int = 0,
    val previousMaxMarks: Int = 0,
    val previousPercentage: Double = 0.0,
    val previousRank: Int = 0,
    val currentScore: Int = 0,
    val currentMaxMarks: Int = 0,
    val currentPercentage: Double = 0.0,
    val currentRank: Int = 0,
    val deltaPercentage: Double = 0.0,
    val displayText: String = "This is your first Sunday test."
)

/**
 * Aggregate student result bundle for UI & Analysis
 */
data class SundayExamStudentResult(
    val exam: SundayExamDefinitionEntity,
    val participation: SundayExamParticipationEntity,
    val assessmentResult: AssessmentResultEntity?,
    val strongestChapters: List<SundayExamChapterMetric> = emptyList(),
    val weakestChapters: List<SundayExamChapterMetric> = emptyList(),
    val allChapterMetrics: List<SundayExamChapterMetric> = emptyList(),
    val attentionConcepts: List<SundayExamConceptMetric> = emptyList(),
    val nextBestActionType: String = "PRACTICE",
    val nextBestActionTargetId: String = "",
    val nextBestActionReason: String = "",
    val comparison: SundayExamComparison = SundayExamComparison(),
    val isResultReleased: Boolean = false,
    val countdownSeconds: Long = 0L
)

/**
 * Question availability check report
 */
data class QuestionAvailabilityCheck(
    val isAvailable: Boolean,
    val requestedCount: Int,
    val availableCount: Int,
    val coreNcertAvailable: Int,
    val pyqAvailable: Int,
    val validationMessage: String
)
