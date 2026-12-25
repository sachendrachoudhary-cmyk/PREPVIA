package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.AdaptiveDifficulty
import com.example.data.model.ConceptPriority
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionPriority
import com.example.data.model.QuestionWithOptions
import com.example.data.model.RetentionRiskLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Phase 2B Question Selection & Adaptive Difficulty Engine (Steps 9 & 10)
 * Multi-criteria ranking for selecting the optimal concept and targeted question.
 */
class AdaptiveQuestionSelectionService(
    private val db: AppDatabase,
    private val spacedRepetitionService: AdaptiveSpacedRepetitionService
) {

    suspend fun calculateConceptPriorities(
        studentId: String = "default_learner"
    ): List<ConceptPriority> = withContext(Dispatchers.IO) {
        val concepts = db.conceptDao().getAllConceptsSync()
        val chapters = db.chapterDao().getAllChaptersSync()
        val conceptStates = db.learnerConceptStateDao().getAllConceptStatesSync(studentId)
        val allDependencies = db.conceptDependencyDao().getAllDependenciesSync()
        val allDiagnoses = db.mistakeDiagnosisDao().getUnresolvedDiagnosesSync(studentId)

        concepts.map { concept ->
            val state = conceptStates.find { it.conceptId == concept.id }
            val chapter = chapters.find { it.id == concept.chapterId }
            val (_, retentionRisk) = spacedRepetitionService.computeDynamicRetentionRisk(concept.id, studentId)

            val masteryScore = state?.masteryScore ?: 0.0
            val weaknessScore = (100.0 - masteryScore).coerceIn(0.0, 100.0)

            // NEET chapter importance weight (High weight for Genetics, Biotech, Human/Plant Phys, Ecology, Solutions, Electrochemistry, Kinetics, Coordination, Thermodynamics, GOC)
            val neetWeight = when {
                concept.chapterId.contains("genetics") || concept.chapterId.contains("molecular") -> 95.0
                concept.chapterId.contains("electrochem") || concept.chapterId.contains("kinetics") || concept.chapterId.contains("solutions") -> 95.0
                concept.chapterId.contains("thermo") || concept.chapterId.contains("equilibrium") || concept.chapterId.contains("coordination") -> 92.0
                concept.chapterId.contains("goc") || concept.chapterId.contains("hydrocarbon") || concept.chapterId.contains("bonding") -> 90.0
                concept.chapterId.contains("biotech") || concept.chapterId.contains("plant_phys") -> 90.0
                concept.chapterId.contains("cell") || concept.chapterId.contains("ecology") || concept.chapterId.contains("atomic") -> 85.0
                concept.chapterId.contains("human") || concept.chapterId.contains("evolution") || concept.chapterId.contains("periodic") -> 80.0
                else -> 70.0
            }

            val mistakesCount = allDiagnoses.count { it.conceptId == concept.id }
            val downstreamDependentsCount = allDependencies.count { it.fromConceptId == concept.id }
            val dependencyImpactScore = (downstreamDependentsCount * 20.0).coerceIn(0.0, 100.0)

            val retentionRiskMultiplier = when (retentionRisk) {
                RetentionRiskLevel.CRITICAL -> 1.4
                RetentionRiskLevel.HIGH -> 1.2
                RetentionRiskLevel.MEDIUM -> 1.0
                RetentionRiskLevel.LOW -> 0.8
            }

            // Priority Formula
            val totalPriority = (
                (weaknessScore * 0.35) +
                (neetWeight * 0.25) +
                ((mistakesCount * 25.0).coerceIn(0.0, 100.0) * 0.15) +
                (dependencyImpactScore * 0.15) +
                (if (state == null) 50.0 else 0.0)
            ) * retentionRiskMultiplier

            ConceptPriority(
                conceptId = concept.id,
                conceptName = concept.name,
                chapterName = chapter?.name ?: "Biology",
                weaknessScore = weaknessScore,
                neetImportanceWeight = neetWeight,
                mistakeFrequency = mistakesCount,
                retentionRisk = retentionRisk,
                dependencyImpactScore = dependencyImpactScore,
                totalPriorityScore = totalPriority
            )
        }.sortedByDescending { it.totalPriorityScore }
    }

    suspend fun selectOptimalQuestion(
        conceptId: String,
        studentId: String = "default_learner",
        targetDifficulty: AdaptiveDifficulty? = null
    ): QuestionWithOptions? = withContext(Dispatchers.IO) {
        val questions = AceStudentMcqPool.eligible(db).filter { it.conceptId == conceptId }
        if (questions.isEmpty()) return@withContext null

        val allOptions = db.questionOptionDao().getAllOptionsSync()
        val conceptState = db.learnerConceptStateDao().getConceptState(conceptId, studentId)
        val pyqMappings = db.pyqMappingDao().getAllMappingsSync()
        val diagnoses = db.mistakeDiagnosisDao().getDiagnosesForConcept(conceptId, studentId)

        val desiredDiff = targetDifficulty?.name ?: (conceptState?.difficultyLevel ?: "MEDIUM")

        val prioritizedQuestions = questions.mapNotNull { q ->
            val options = allOptions.filter { it.questionId == q.id }
            if (!AceStudentMcqPool.valid(q, options)) return@mapNotNull null
            val pyq = pyqMappings.find { it.questionId == q.id }
            val qWithOptions = QuestionWithOptions(q, options, pyq)

            // Difficulty suitability (exact match = 100, 1 step off = 60, 2 steps off = 30)
            val difficultySuitability = if (q.difficulty.equals(desiredDiff, ignoreCase = true)) 100.0 else 60.0

            // Misconception match (if question addresses a diagnosed misconception)
            val misconceptionBonus = if (diagnoses.any { d -> d.questionId == q.id && d.recoveryStatus != "RESOLVED" }) 40.0 else 0.0

            // PYQ exam relevance boost
            val pyqBonus = if (pyq != null) 30.0 else 0.0

            val compositeScore = difficultySuitability + misconceptionBonus + pyqBonus

            QuestionPriority(
                questionWithOptions = qWithOptions,
                conceptPriority = 50.0,
                difficultySuitability = difficultySuitability,
                misconceptionAlignment = misconceptionBonus,
                noveltyScore = 50.0,
                revisionNeedScore = 50.0,
                compositePriorityScore = compositeScore
            )
        }.sortedByDescending { it.compositePriorityScore }

        prioritizedQuestions.firstOrNull()?.questionWithOptions?.let { selected ->
            val current = db.questionDao().getEligiblePublishedQuestionSync(selected.question.id)
            val options = db.questionOptionDao().getOptionsForQuestionSync(selected.question.id)
            if (current != null && current == selected.question && options.toSet() == selected.options.toSet() && AceStudentMcqPool.valid(current, options)) selected else null
        }
    }
}
