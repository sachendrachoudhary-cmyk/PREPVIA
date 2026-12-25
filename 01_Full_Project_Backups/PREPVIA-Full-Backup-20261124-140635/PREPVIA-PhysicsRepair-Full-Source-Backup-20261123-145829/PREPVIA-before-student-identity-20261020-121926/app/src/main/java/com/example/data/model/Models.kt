package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = ""
)

@Entity(
    tableName = "subjects",
    foreignKeys = [
        ForeignKey(
            entity = CourseEntity::class,
            parentColumns = ["id"],
            childColumns = ["courseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("courseId")]
)
data class SubjectEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val courseId: String,
    val name: String
)

@Entity(
    tableName = "chapters",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("subjectId")]
)
data class ChapterEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val subjectId: String,
    val name: String,
    val levelLabel: String = "Class XI" // e.g. 'Class XI', 'Class XII'
)

@Entity(
    tableName = "concepts",
    foreignKeys = [
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("chapterId")]
)
data class ConceptEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val chapterId: String,
    val name: String,
    val slug: String,
    val difficulty: String = "Medium", // Easy, Medium, Hard
    val prerequisites: List<String> = emptyList(), // self-referencing concept IDs
    val orderIndex: Int = 1
)

@Entity(
    tableName = "concept_content",
    foreignKeys = [
        ForeignKey(
            entity = ConceptEntity::class,
            parentColumns = ["id"],
            childColumns = ["conceptId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("conceptId")]
)
data class ConceptContentEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val conceptId: String,
    val version: Int = 1,
    val explanationSimple: String,
    val explanationStandard: String,
    val explanationAdvanced: String,
    val analogy: String,
    val examples: List<String> = emptyList(),
    val keyPoints: List<String> = emptyList(),
    val commonMistakes: List<String> = emptyList(),
    val misconceptions: List<String> = emptyList(),
    val formulaJson: String? = null, // Reserved schema field
    val visualSpec: String? = null, // AI's structured diagram spec in JSON
    val diagramAssetUrl: String? = null,
    val sourceNotes: String = "",
    val sourceTier: Int = 3, // 1=official, 2=expert, 3=AI-pending
    val status: String = "draft", // 'draft', 'ai_reviewed', 'approved', 'published'
    val aiProvider: String = "Gemini 3.1 Pro Preview",
    val generatedAt: Long = System.currentTimeMillis(),
    val approvedBy: String? = null,
    val approvedAt: Long? = null
)

@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = ConceptEntity::class,
            parentColumns = ["id"],
            childColumns = ["conceptId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("conceptId")]
)
data class QuestionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val conceptId: String,
    val difficulty: String = "Medium",
    val questionType: String = "mcq",
    val prompt: String,
    val explanation: String,
    val status: String = "draft", // 'draft', 'verified', 'rejected', 'published'
    val aiProvider: String = "Gemini 3.1 Pro Preview",
    val generatedAt: Long = System.currentTimeMillis(),
    val verifiedAt: Long? = null
)

@Entity(
    tableName = "question_options",
    foreignKeys = [
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["id"],
            childColumns = ["questionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("questionId")]
)
data class QuestionOptionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val questionId: String,
    val label: String, // A, B, C, D
    val text: String,
    val isCorrect: Boolean = false
)

@Entity(
    tableName = "tutor_sessions",
    foreignKeys = [
        ForeignKey(
            entity = ConceptEntity::class,
            parentColumns = ["id"],
            childColumns = ["conceptId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("conceptId")]
)
data class TutorSessionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val studentId: String = "default_learner",
    val conceptId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "tutor_messages",
    foreignKeys = [
        ForeignKey(
            entity = TutorSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId")]
)
data class TutorMessageEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val sessionId: String,
    val role: String, // 'user', 'assistant', 'system'
    val content: String,
    val tokensUsed: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "learner_attempts",
    foreignKeys = [
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["id"],
            childColumns = ["questionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("questionId"), Index("conceptId")]
)
data class LearnerAttemptEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val studentId: String = "default_learner",
    val questionId: String,
    val conceptId: String,
    val selectedOptionId: String,
    val isCorrect: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_requests")
data class AiRequestEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val taskType: String, // 'concept_generation', 'compare_review', 'tutor_chat', 'search_grounding'
    val provider: String = "Google Gemini",
    val model: String,
    val tokensIn: Int,
    val tokensOut: Int,
    val costUsd: Double,
    val conceptId: String? = null,
    val promptSnippet: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "learner_mastery", primaryKeys = ["conceptId", "studentId"])
data class LearnerMasteryEntity(
    val conceptId: String,
    val studentId: String = "default_learner",
    val masteryScore: Int = 0, // 0 - 100
    val totalAttempts: Int = 0,
    val correctAttempts: Int = 0,
    val lastAttemptAt: Long = 0L,
    val revisionDueAt: Long = 0L
)

// Stage 2 MVP Entities (PRD §7)
@Entity(tableName = "learner_profile")
data class LearnerProfileEntity(
    @PrimaryKey val id: String = "default_learner",
    val targetExam: String = "NEET", // NEET (Active), JEE (Reserved)
    val fullName: String = "NEET Aspirant",
    val targetSubject: String = "NEET Biology",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "diagnostics",
    foreignKeys = [
        ForeignKey(
            entity = ConceptEntity::class,
            parentColumns = ["id"],
            childColumns = ["conceptId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("conceptId"), Index("learnerId")]
)
data class DiagnosticEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val learnerId: String = "default_learner",
    val conceptId: String,
    val scorePct: Int, // 0 - 100
    val level: String, // 'Beginner', 'Intermediate', 'Advanced'
    val flagTutorFollowUp: Boolean = false, // score < 33% flag for tutor follow-up
    val takenAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "mistake_book",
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
    indices = [Index("questionId"), Index("conceptId"), Index("learnerId")]
)
data class MistakeBookEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val learnerId: String = "default_learner",
    val questionId: String,
    val conceptId: String,
    val selectedOptionId: String,
    val attemptedAt: Long = System.currentTimeMillis(),
    val isResolved: Boolean = false,
    val resolvedAt: Long? = null
)

// Phase 2A Extended Entities & Content Factory Models
@Entity(
    tableName = "concept_dependencies",
    foreignKeys = [
        ForeignKey(
            entity = ConceptEntity::class,
            parentColumns = ["id"],
            childColumns = ["fromConceptId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ConceptEntity::class,
            parentColumns = ["id"],
            childColumns = ["toConceptId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("fromConceptId"), Index("toConceptId")]
)
data class ConceptDependencyEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val fromConceptId: String,
    val toConceptId: String,
    val relationType: String = "PREREQUISITE", // PREREQUISITE, DEPENDENT, RELATED, COMMONLY_CONFUSED
    val note: String = ""
)

@Entity(
    tableName = "ncert_facts",
    foreignKeys = [
        ForeignKey(
            entity = ConceptEntity::class,
            parentColumns = ["id"],
            childColumns = ["conceptId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("conceptId"), Index("category")]
)
data class NcertFactEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val conceptId: String,
    val category: String, // DEFINITION, FACT, PROCESS, STRUCTURE, FUNCTION, EXCEPTION, COMPARISON, SEQUENCE, EXAM_IMPORTANT, COMMONLY_CONFUSED
    val statement: String,
    val ncertSourceRef: String = "NCERT Biology Class XII Chapter 11",
    val isVerified: Boolean = true
)

@Entity(tableName = "content_generation_queue")
data class ContentQueueItemEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val conceptId: String,
    val conceptName: String,
    val chapterName: String,
    val unitName: String = "",
    val status: String = "APPROVED", // QUEUED, PROCESSING, GENERATED, VALIDATING, FAILED, REVIEW_REQUIRED, APPROVED, PUBLISHED
    val qualityScore: Double = 96.0,
    val tokensUsed: Int = 0,
    val costUsd: Double = 0.0,
    val errorMsg: String? = null,
    val queuedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = System.currentTimeMillis()
)

@Entity(
    tableName = "pyq_mappings",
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
    indices = [Index("questionId"), Index("conceptId")]
)
data class PyqMappingEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val questionId: String,
    val conceptId: String,
    val examName: String = "NEET-UG",
    val examYear: String = "2023",
    val verifiedAnswer: String = "",
    val isVerified: Boolean = true,
    val sourceReference: String = "NEET-UG Official Question Paper & NTA Key",
    val verificationStatus: String = "VERIFIED", // VERIFIED, AI_VERIFIED_ONLY, HUMAN_VERIFIED, SOURCE_UNAVAILABLE, REQUIRES_REVIEW, REJECTED
    val humanVerifiedBy: String? = "NTA National Evaluation Committee",
    val humanVerifiedAt: Long? = System.currentTimeMillis()
)

// Combined UI models
data class ConceptWithFullDetails(
    val concept: ConceptEntity,
    val chapterName: String = "",
    val subjectName: String = "",
    val courseName: String = "",
    val content: ConceptContentEntity? = null,
    val questions: List<QuestionWithOptions> = emptyList(),
    val mastery: LearnerMasteryEntity? = null,
    val prerequisites: List<ConceptEntity> = emptyList(),
    val dependentConcepts: List<ConceptEntity> = emptyList(),
    val ncertFacts: List<NcertFactEntity> = emptyList(),
    val evidenceList: List<SourceEvidenceEntity> = emptyList(),
    val claimsList: List<ContentClaimEntity> = emptyList(),
    val health: ContentHealthEntity? = null,
    val audit: HumanAuditEntity? = null
)

data class QuestionWithOptions(
    val question: QuestionEntity,
    val options: List<QuestionOptionEntity> = emptyList(),
    val pyqMapping: PyqMappingEntity? = null
)

data class MistakeWithDetails(
    val mistake: MistakeBookEntity,
    val question: QuestionEntity,
    val options: List<QuestionOptionEntity>,
    val conceptName: String,
    val selectedOptionText: String,
    val correctOptionText: String,
    val explanation: String
)

data class ConceptWithStage2Metrics(
    val concept: ConceptEntity,
    val chapterName: String = "",
    val content: ConceptContentEntity? = null,
    val mastery: LearnerMasteryEntity? = null,
    val diagnostic: DiagnosticEntity? = null,
    val unresolvedMistakesCount: Int = 0,
    val questionsCount: Int = 0
)

data class StudentDashboardMetrics(
    val overallAccuracyPct: Int = 0,
    val totalAttempts: Int = 0,
    val conceptsMasteredCount: Int = 0,
    val weakestConcept: ConceptWithStage2Metrics? = null,
    val revisionsDueList: List<ConceptWithStage2Metrics> = emptyList(),
    val allConceptsRanked: List<ConceptWithStage2Metrics> = emptyList(),
    val unresolvedMistakesTotal: Int = 0
)

data class CurriculumUnit(
    val unitNumber: String,
    val unitTitle: String,
    val classLevel: String,
    val chaptersCount: Int,
    val rationalisedStatus: String = "Active (Rationalised 2024-2026)"
)

data class FullContentPackage(
    val conceptId: String,
    val title: String,
    val learningObjectives: List<String>,
    val prerequisites: List<String>,
    val whyItMattersNeet: String,
    val simpleExplanation: String,
    val standardExplanation: String,
    val detailedExplanation: String,
    val keyNcertFacts: List<String>,
    val terminology: List<String>,
    val processExplanation: String,
    val examples: List<String>,
    val commonMisconceptions: List<String>,
    val commonNeetTraps: List<String>,
    val memoryAids: List<String>,
    val quickRevision: String,
    val examFocusedSummary: String,
    val relatedConcepts: List<String>,
    val visualSpecification: String?,
    val practiceQuestions: List<QuestionWithOptions>,
    val assessmentQuestions: List<QuestionWithOptions>
)

