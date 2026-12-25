package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Phase 3A: Rapid Recall & Multi-Duration Revision Cards (30s, 2m, 5m, Fact, Mechanism, Sequence)
 */
@Entity(
    tableName = "revision_cards",
    foreignKeys = [
        ForeignKey(
            entity = ConceptEntity::class,
            parentColumns = ["id"],
            childColumns = ["conceptId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("conceptId"), Index("cardType")]
)
data class RevisionCardEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val conceptId: String,
    val cardType: String = "SUMMARY_30_SEC", // SUMMARY_30_SEC, SUMMARY_2_MIN, SUMMARY_5_MIN, FACT_CARD, FORMULA_CARD, SEQUENCE_CARD, COMPARISON_CARD, MECHANISM_CARD
    val title: String,
    val coreContent: String,
    val highYieldPoints: List<String> = emptyList(),
    val trapsToAvoid: List<String> = emptyList(),
    val ncertPageRef: String = "",
    val readTimeSeconds: Int = 30,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Phase 3A: Student Bookmark System (Concepts, Facts, Questions, Revision Cards)
 */
@Entity(
    tableName = "student_bookmarks",
    indices = [Index("studentId"), Index("itemType"), Index("itemId")]
)
data class BookmarkEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val studentId: String = "default_learner",
    val itemType: String, // "CONCEPT", "FACT", "QUESTION", "REVISION_CARD"
    val itemId: String,
    val title: String,
    val subtitle: String = "",
    val conceptId: String = "",
    val bookmarkedAt: Long = System.currentTimeMillis()
)

/**
 * Phase 3A: Future Weekly Competitive Test (NEET Sunday Challenge at 11:00 AM IST) Architecture Models
 */
@Entity(tableName = "exam_definitions")
data class ExamDefinitionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String = "Sunday NEET Biology Grand Challenge",
    val description: String = "Weekly full-syllabus timed NEET Biology simulation scheduled every Sunday at 11:00 AM IST",
    val scheduledStartTime: Long,
    val durationMinutes: Int = 45,
    val totalMarks: Int = 180,
    val markingSchemeCorrect: Int = 4,
    val markingSchemeIncorrect: Int = -1,
    val isPublished: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "exam_questions",
    foreignKeys = [
        ForeignKey(
            entity = ExamDefinitionEntity::class,
            parentColumns = ["id"],
            childColumns = ["examId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["id"],
            childColumns = ["questionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("examId"), Index("questionId")]
)
data class ExamQuestionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val examId: String,
    val questionId: String,
    val orderIndex: Int = 1,
    val marks: Int = 4,
    val negativeMarks: Int = 1
)

@Entity(
    tableName = "exam_sessions",
    foreignKeys = [
        ForeignKey(
            entity = ExamDefinitionEntity::class,
            parentColumns = ["id"],
            childColumns = ["examId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("examId"), Index("studentId"), Index("status")]
)
data class ExamSessionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val examId: String,
    val studentId: String = "default_learner",
    val startedAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + (45 * 60 * 1000L),
    val submittedAt: Long? = null,
    val score: Int = 0,
    val correctCount: Int = 0,
    val incorrectCount: Int = 0,
    val unattemptedCount: Int = 0,
    val accuracyPct: Double = 0.0,
    val rank: Int? = null,
    val percentile: Double? = null,
    val status: String = "IN_PROGRESS" // IN_PROGRESS, SUBMITTED, AUTO_SUBMITTED, EVALUATED
)

@Entity(
    tableName = "exam_attempts",
    foreignKeys = [
        ForeignKey(
            entity = ExamSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("questionId")]
)
data class ExamAttemptEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val sessionId: String,
    val questionId: String,
    val selectedOptionId: String? = null,
    val isCorrect: Boolean = false,
    val timeSpentSeconds: Int = 0,
    val isMarkedForReview: Boolean = false,
    val answeredAt: Long = System.currentTimeMillis()
)

/**
 * Atomic 26-Component Concept Package Structure (Part 11 & Part 39)
 */
data class ConceptPackage(
    val conceptId: String,
    val title: String,
    val learningObjectives: List<String>,
    val prerequisites: List<String>,
    val whyItMattersNeet: String,
    val simpleExplanation: String,
    val standardExplanation: String,
    val advancedExplanation: String,
    val conceptualAnalogy: String,
    val ncertFacts: List<String>,
    val definitions: List<String>,
    val importantTerms: List<String>,
    val stepByStepProcess: List<String>,
    val mechanism: String,
    val sequence: List<String>,
    val comparisonTables: Map<String, List<String>>,
    val importantExceptions: List<String>,
    val commonMisconceptions: List<String>,
    val neetTraps: List<String>,
    val highYieldPoints: List<String>,
    val realWorldContext: String,
    val quickRevision30s: String,
    val quickRevision2m: String,
    val quickRevision5m: String,
    val examSummary: String,
    val visualSpecification: String?,
    val practiceQuestions: List<QuestionWithOptions>,
    val pyqQuestions: List<QuestionWithOptions>,
    val ncertEvidence: List<SourceEvidenceEntity>
)

/**
 * Compact Single-Frame Progress Metric (Part 42)
 */
data class CompactLearnerProgress(
    val studentId: String = "default_learner",
    val readinessPercentage: Int = 68,
    val totalConceptsCoverage: Int = 34,
    val targetTotalConcepts: Int = 120,
    val masteredConceptsCount: Int = 21,
    val overallAccuracyPct: Int = 78,
    val pyqAccuracyPct: Int = 71,
    val revisionsDueCount: Int = 6,
    val highPriorityConceptName: String = "Photosynthesis in Higher Plants",
    val highPriorityConceptId: String = "c_photosynthesis_light",
    val estimatedNeetMarks: Int = 265
)

/**
 * Unified Search Result Item
 */
data class UnifiedSearchResult(
    val id: String,
    val title: String,
    val subtitle: String,
    val type: String, // "CONCEPT", "NCERT_FACT", "PYQ", "QUESTION", "REVISION"
    val conceptId: String,
    val chapterName: String = "",
    val ncertReference: String = ""
)
