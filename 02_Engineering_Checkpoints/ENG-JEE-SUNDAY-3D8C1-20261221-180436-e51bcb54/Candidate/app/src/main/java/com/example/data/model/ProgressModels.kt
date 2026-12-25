package com.example.data.model

/**
 * Phase 3D.3 Single-Frame Progress Intelligence Models
 * Immutable aggregated models representing comprehensive student preparation status,
 * knowledge distribution, weakness intelligence, and deterministic next best action.
 */

data class WeakConceptProgressItem(
    val conceptId: String,
    val conceptName: String,
    val chapterName: String,
    val knowledgeState: ConceptKnowledgeState,
    val masteryScore: Double,
    val reason: String,
    val actionType: String, // RECOVER, REVISE, PREREQUISITE, PRACTICE
    val actionLabel: String // "Recover", "Revise", "Learn Prereq", "Practice"
)

data class ChapterProgressItem(
    val chapterId: String,
    val chapterName: String,
    val totalConcepts: Int,
    val masteredConcepts: Int,
    val masteryPercent: Double,
    val questionsAttempted: Int,
    val accuracyPercent: Double,
    val revisionStatus: String, // "Due Today", "Due Soon", "Overdue", "Up to Date", "Not Started"
    val weakConceptsCount: Int,
    val isPriority: Boolean
)

data class KnowledgeStateDistribution(
    val mastered: Int = 0,
    val strong: Int = 0,
    val proficient: Int = 0,
    val developing: Int = 0,
    val weak: Int = 0,
    val learning: Int = 0,
    val unknown: Int = 0,
    val atRisk: Int = 0,
    val forgotten: Int = 0
)

data class StudentProgressSnapshot(
    val studentId: String = "default_learner",
    val readinessPercent: Double = 0.0,
    val projectedBiologyScore: Int = 0, // out of 360
    val totalConcepts: Int = 107,
    val masteredConcepts: Int = 0,
    val strongConcepts: Int = 0,
    val proficientConcepts: Int = 0,
    val developingConcepts: Int = 0,
    val learningConcepts: Int = 0,
    val weakConcepts: Int = 0,
    val unknownConcepts: Int = 107,
    val atRiskConcepts: Int = 0,
    val forgottenConcepts: Int = 0,
    val questionsAttempted: Int = 0,
    val questionAccuracy: Double = 0.0,
    val pyqsAttempted: Int = 0,
    val pyqsCorrect: Int = 0,
    val pyqAccuracy: Double = 0.0,
    val testsCompleted: Int = 0,
    val averageTestScore: Double = 0.0,
    val averageTestAccuracy: Double = 0.0,
    val bestTestScore: Double = 0.0,
    val recentTestSummary: String? = null,
    val recentTestScore: Int? = null,
    val recentTestTotal: Int? = null,
    val unresolvedMistakes: Int = 0,
    val criticalMistakes: Int = 0,
    val seriousMistakes: Int = 0,
    val moderateMistakes: Int = 0,
    val minorMistakes: Int = 0,
    val revisionDueToday: Int = 0,
    val revisionDueSoon: Int = 0,
    val revisionOverdue: Int = 0,
    val topWeakConcepts: List<WeakConceptProgressItem> = emptyList(),
    val chapterProgressList: List<ChapterProgressItem> = emptyList(),
    val strongestPyqChapter: String? = null,
    val weakestPyqChapter: String? = null,
    val nextBestActionType: String = "START_LEARNING", // RECOVER, REVISE, PREREQUISITE, PRACTICE, TEST, START_LEARNING
    val nextBestActionTitle: String = "Biology Fundamentals",
    val nextBestActionTargetId: String = "",
    val nextBestActionReason: String = "Start your NEET Biology preparation with this core concept.",
    val nextBestActionExpectedOutcome: String = "Build foundational knowledge grounded in NCERT.",
    val isFirstTimeStudent: Boolean = true,
    val totalAvailableQuestions: Int = 0,
    val totalAvailablePyqs: Int = 0,
    val generatedAt: Long = System.currentTimeMillis()
)
