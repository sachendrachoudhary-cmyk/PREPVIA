package com.example.data.model

/**
 * ============================================================================
 * AI TEACHING ENGINE — PHASE 4E
 * UNIFIED NEET BIOLOGY + CHEMISTRY LEARNING INTELLIGENCE & STUDENT EXPERIENCE
 *
 * Provides typed domain models for:
 * 1. Unified Subject & Sub-discipline Model (Biology, Chemistry, Future Physics/Math)
 * 2. Unified Multi-Subject Readiness & Projected NEET Scores
 * 3. Unified Learning Priority Engine & Deterministic Priority Ranking
 * 4. Subject Balancing & Cross-Subject Daily Study Plan
 * 5. Unified Chapter Readiness & Mastery Classification
 * 6. Cross-Subject Behavioral Mistake Patterns & Diagnostic Intelligence
 * 7. Unified Spaced Revision & Multi-Duration Rapid Recall (30s, 2m, 5m)
 * 8. Mixed Biology + Chemistry Assessment Breakdown
 * 9. Truthful Learning Trends & Study Streaks
 * ============================================================================
 */

enum class SubjectType(val code: String, val displayName: String, val maxNeetMarks: Int) {
    BIOLOGY("subj_bio", "NEET Biology", 360),
    CHEMISTRY("subj_chem", "NEET Chemistry", 180),
    COMBINED("subj_combined", "Biology + Chemistry", 540),
    PHYSICS("subj_phys", "NEET Physics", 180),
    MATHEMATICS("subj_math", "JEE Mathematics", 100),
    JEE_PHYSICS("subj_jee_phys", "JEE Physics", 100),
    JEE_CHEMISTRY("subj_jee_chem", "JEE Chemistry", 100);

    companion object {
        fun fromId(id: String): SubjectType {
            val lower = id.lowercase()
            return when {
                lower == "subj_jee_phys" || lower.contains("jee_phys") -> JEE_PHYSICS
                lower == "subj_jee_chem" || lower.contains("jee_chem") -> JEE_CHEMISTRY
                lower == "subj_bio" || lower == "biology" || lower.contains("bio") -> BIOLOGY
                lower == "subj_chem" || lower == "chemistry" || lower.contains("chem") -> CHEMISTRY
                lower == "subj_phys" || lower == "physics" || lower.contains("phys") -> PHYSICS
                lower == "subj_math" || lower == "mathematics" || lower.contains("math") -> MATHEMATICS
                lower == "subj_combined" || lower == "mixed" || lower.contains("combined") -> COMBINED
                else -> BIOLOGY
            }
        }
    }
}

/**
 * Subject-Aware Overall Readiness Model (Section A, J, K, L & M)
 */
data class UnifiedSubjectReadiness(
    val subjectType: SubjectType,
    val subjectName: String,
    val readinessPct: Double,
    val projectedMarks: Int,
    val maxPossibleMarks: Int,
    val targetMarks: Int = (maxPossibleMarks * 0.90).toInt(),
    val gapToTarget: Int = ((maxPossibleMarks * 0.90).toInt() - projectedMarks).coerceAtLeast(0),
    val totalConcepts: Int = 0,
    val masteredConcepts: Int = 0,
    val learningConcepts: Int = 0,
    val weakConcepts: Int = 0,
    val overdueRevisions: Int = 0,
    val recentAccuracyPct: Double = 0.0,
    val testsCompleted: Int = 0,
    val avgAssessmentPct: Double = 0.0,
    val confidenceState: String = "INSUFFICIENT_DATA", // HIGH_CONFIDENCE, CALIBRATING, INSUFFICIENT_DATA
    val isDataSufficient: Boolean = false,
    val performanceLabel: String = "Not enough performance data yet.",
    val chemistrySubDisciplines: List<ChemistrySubDisciplineProgress> = emptyList(),
    val calculatedAt: Long = System.currentTimeMillis()
)

/**
 * Combined NEET Biology + Chemistry Readiness (Section A & L)
 */
data class UnifiedCombinedReadiness(
    val biologyReadiness: UnifiedSubjectReadiness,
    val chemistryReadiness: UnifiedSubjectReadiness,
    val combinedReadinessPct: Double,
    val combinedProjectedMarks: Int, // Out of 540
    val maxCombinedMarks: Int = 540,
    val targetCombinedMarks: Int = 490,
    val gapToTarget: Int = (490 - combinedProjectedMarks).coerceAtLeast(0),
    val totalConceptsInCurriculum: Int,
    val totalMasteredConcepts: Int,
    val totalWeakConcepts: Int,
    val totalOverdueRevisions: Int,
    val totalUnresolvedMistakes: Int,
    val isDataSufficient: Boolean,
    val performanceLabel: String,
    val confidenceIndicator: String, // "High Confidence Calibration", "Calibrating", "Preliminary"
    val subjectBalanceScore: Double, // 100 = balanced, <70 = unbalanced
    val prioritizedSubject: SubjectType? = null
)

/**
 * Dashboard Display Mode: Unified NEET 720 (Phase 5F) vs NEET 540 (Phase 4F).
 */
enum class DashboardMode(val displayName: String, val maxMarks: Int) {
    NEET_720("NEET 720 Preparation", 720),
    NEET_540("NEET 540 (Bio + Chem)", 540)
}

/**
 * Combined NEET 720 Readiness (Biology 360 + Chemistry 180 + Physics 180 = 720 marks)
 * Phase 5F Master Readiness Integration
 */
data class UnifiedNeet720Readiness(
    val biologyReadiness: UnifiedSubjectReadiness,
    val chemistryReadiness: UnifiedSubjectReadiness,
    val physicsReadiness: UnifiedSubjectReadiness,
    val totalReadinessPct: Double,
    val totalProjectedMarks: Int, // Out of 720 (coerced 0..720)
    val maxTotalMarks: Int = 720,
    val targetTotalMarks: Int = 650,
    val gapToTarget: Int = (650 - totalProjectedMarks).coerceAtLeast(0),
    val totalConceptsInCurriculum: Int,
    val totalMasteredConcepts: Int,
    val totalWeakConcepts: Int,
    val totalOverdueRevisions: Int,
    val totalUnresolvedMistakes: Int,
    val isDataSufficient: Boolean,
    val performanceLabel: String,
    val confidenceIndicator: String, // "High Confidence Calibration", "Calibrating", "Preliminary / Insufficient Data"
    val subjectBalanceScore: Double, // 100 = balanced, <70 = unbalanced
    val prioritizedSubject: SubjectType? = null,
    val physicsScopeLabel: String = "NEET Physics: Populated Curriculum Scope",
    val isPhysicsCompleteSyllabus: Boolean = false,
    val calculatedAt: Long = System.currentTimeMillis()
)

/**
 * Deterministic Learning Priority Item (Section Part 3 & 4)
 */
data class LearningPriorityItem(
    val id: String,
    val subjectId: String,
    val subjectType: SubjectType,
    val chapterId: String,
    val chapterName: String,
    val conceptId: String,
    val conceptName: String,
    val priorityScore: Double, // 0.0 to 100.0
    val priorityReason: String,
    val recommendedAction: String, // RECOVER_MISTAKE, LEARN_PREREQUISITE, REVISE_OVERDUE, PRACTICE_WEAK, RECALIBRATE_CONFIDENCE, CHAPTER_TEST, LEARN_CONCEPT, GENERAL_REVISION
    val urgency: String, // CRITICAL, HIGH, MEDIUM, LOW
    val evidence: String,
    val subDiscipline: String? = null,
    val estimatedMinutes: Int = 15
)

/**
 * Cross-Subject Today's Study Plan (Section Part 5)
 */
data class UnifiedDailyStudyPlan(
    val studentId: String = "default_learner",
    val planDate: Long = System.currentTimeMillis(),
    val isPersonalized: Boolean = false,
    val statusMessage: String = "Build your study history to unlock a personalized plan.",
    val priorityRecovery: LearningPriorityItem? = null,
    val conceptLearning: LearningPriorityItem? = null,
    val targetedPractice: LearningPriorityItem? = null,
    val spacedRevision: LearningPriorityItem? = null,
    val assessmentTask: LearningPriorityItem? = null,
    val totalEstimatedMinutes: Int = 0,
    val primarySubjectFocus: SubjectType = SubjectType.BIOLOGY
)

/**
 * Unified Chapter Readiness Model (Section Part 6)
 */
data class UnifiedChapterReadiness(
    val chapterId: String,
    val chapterName: String,
    val subjectType: SubjectType,
    val subDiscipline: String? = null,
    val totalConcepts: Int,
    val masteredConcepts: Int,
    val learningConcepts: Int,
    val masteryPct: Double,
    val practiceAccuracyPct: Double,
    val pyqAccuracyPct: Double,
    val mistakeBurdenCount: Int,
    val revisionDebtCount: Int,
    val prerequisiteCompletionPct: Double,
    val assessmentPerformancePct: Double,
    val knowledgeState: ConceptKnowledgeState, // NOT STARTED -> UNKNOWN, LEARNING, DEVELOPING, STRONG, MASTERED
    val isPriority: Boolean
)

/**
 * Cross-Subject Behavioral Mistake Pattern (Section Part 11 & 12)
 */
data class CrossSubjectMistakePattern(
    val patternType: String, // CARELESS_ERROR, OVERCONFIDENCE, UNSTABLE_KNOWLEDGE, CALCULATION_ERROR, TERMINOLOGY_CONFUSION, REPEATED_MISTAKE
    val patternTitle: String,
    val description: String,
    val occurrenceCount: Int,
    val affectedSubjects: List<SubjectType>,
    val sampleConcepts: List<String>,
    val recommendedIntervention: String,
    val severity: String = "MODERATE"
)

/**
 * Unified Spaced Revision Item (Section Part 13 & 14)
 */
data class UnifiedRevisionItem(
    val conceptId: String,
    val conceptName: String,
    val chapterId: String,
    val chapterName: String,
    val subjectType: SubjectType,
    val subDiscipline: String? = null,
    val category: String, // TODAY, OVERDUE, UPCOMING
    val dueDate: Long,
    val daysOverdue: Int = 0,
    val reason: String,
    val estimatedDurationMinutes: Int = 5,
    val actionLabel: String = "Revise"
)

/**
 * Truthful Learning Trend Snapshot (Section Part 19)
 */
data class LearningTrendSnapshot(
    val accuracyLast7Days: Double? = null,
    val accuracyLast30Days: Double? = null,
    val masteryChangePct: Double? = null,
    val revisionsCompletedCount: Int = 0,
    val mistakesRecoveredCount: Int = 0,
    val assessmentsCompletedCount: Int = 0,
    val isDataSufficient: Boolean = false,
    val trendSummary: String = "Not enough data for a trend."
)

/**
 * Study Streak Record (Section Part 20)
 */
data class StudyStreakRecord(
    val currentStreakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val lastActivityTimestamp: Long = 0L,
    val totalActivitiesCompleted: Int = 0,
    val isActiveToday: Boolean = false,
    val streakStatusMessage: String = "Start your study streak by completing a lesson, revision, or test."
)

/**
 * Mixed Assessment Result Breakdown (Section Part 18)
 */
data class MixedAssessmentResultBreakdown(
    val assessmentId: String,
    val assessmentTitle: String,
    val totalScore: Int,
    val maxMarks: Int,
    val overallAccuracyPct: Double,
    val biologyQuestionsCount: Int = 0,
    val biologyCorrectCount: Int = 0,
    val biologyAccuracyPct: Double = 0.0,
    val chemistryQuestionsCount: Int = 0,
    val chemistryCorrectCount: Int = 0,
    val chemistryAccuracyPct: Double = 0.0,
    val physicsQuestionsCount: Int = 0,
    val physicsCorrectCount: Int = 0,
    val physicsAccuracyPct: Double = 0.0,
    val weakConceptsIdentified: List<String> = emptyList(),
    val mistakePatternsDetected: List<String> = emptyList(),
    val nextBestActionTitle: String = "Review Weak Concepts",
    val nextBestActionReason: String = "Target weakest question areas discovered during this test."
)

/**
 * Phase 5G: NEET 720 Assessment Availability Model
 */
data class Neet720AssessmentAvailability(
    val isFull180Available: Boolean,
    val availableBioCount: Int,
    val availableChemCount: Int,
    val availablePhysCount: Int,
    val targetBioQuota: Int = 90,
    val targetChemQuota: Int = 45,
    val targetPhysQuota: Int = 45,
    val statusMessage: String,
    val supportedDiagnosticTiers: List<Int> = listOf(12, 20, 24, 40, 80)
)

/**
 * Phase 5G: Per-Subject Score Breakdown
 */
data class SubjectScoreBreakdown(
    val subjectType: SubjectType,
    val subjectName: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val skippedCount: Int,
    val score: Int,
    val maximumMarks: Int,
    val percentage: Double,
    val accuracyPct: Double
)

/**
 * Phase 5G: Master Unified NEET 720 Assessment Result Breakdown
 */
data class UnifiedNeet720AssessmentBreakdown(
    val assessmentId: String,
    val assessmentTitle: String,
    val totalScore: Int,
    val maximumMarks: Int,
    val overallPercentage: Double,
    val overallAccuracyPct: Double,
    val totalQuestions: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val skippedCount: Int,
    val biology: SubjectScoreBreakdown,
    val chemistry: SubjectScoreBreakdown,
    val physics: SubjectScoreBreakdown,
    val primaryWeaknessSubject: SubjectType? = null,
    val weakConceptsIdentified: List<String> = emptyList(),
    val mistakePatternsDetected: List<String> = emptyList(),
    val nextBestActionTitle: String = "Review Weak Concepts",
    val nextBestActionReason: String = "Target weaknesses uncovered during this assessment session."
)

