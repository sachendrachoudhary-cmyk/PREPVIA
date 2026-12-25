package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.AdminAdaptiveConfigEntity
import com.example.data.model.ConceptKnowledgeState
import com.example.data.model.LearnerAttemptEntity
import com.example.data.model.LearnerConceptStateEntity
import com.example.data.model.LearnerMasteryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * Phase 2B Mastery Engine 2.0 (Step 3 & Step 2)
 * Multi-factor algorithmic mastery calculation without destroying historical records.
 */
class AdaptiveMasteryService(private val db: AppDatabase) {

    suspend fun calculateMastery2(
        conceptId: String,
        studentId: String = "default_learner",
        confidenceRating: Int = 3
    ): LearnerConceptStateEntity = withContext(Dispatchers.IO) {
        val config = db.adminAdaptiveConfigDao().getConfigSync() ?: AdminAdaptiveConfigEntity()
        val existingState = db.learnerConceptStateDao().getConceptState(conceptId, studentId)
        val allAttempts = db.learnerDao().getLast10AttemptsForConcept(conceptId, studentId)
        val allConceptStates = db.learnerConceptStateDao().getAllConceptStatesSync(studentId)
        val prerequisites = db.conceptDependencyDao().getPrerequisitesForConceptSync(conceptId)
        val retentionState = db.retentionStateDao().getRetentionState(conceptId, studentId)
        val diagnoses = db.mistakeDiagnosisDao().getDiagnosesForConcept(conceptId, studentId)

        val totalAttempts = allAttempts.size
        val correctAttempts = allAttempts.count { it.isCorrect }

        // Factor 1: Recent Performance (Last 5 attempts, or total if < 5)
        val recent5 = allAttempts.take(5)
        val recentAccuracy = if (recent5.isNotEmpty()) {
            recent5.count { it.isCorrect }.toDouble() / recent5.size.toDouble()
        } else 0.0

        // Factor 2: Historical Performance (Last 10 attempts)
        val historicalAccuracy = if (totalAttempts > 0) {
            correctAttempts.toDouble() / totalAttempts.toDouble()
        } else 0.0

        // Factor 3: Question Difficulty Weighting
        val difficultyMultiplier = when (existingState?.difficultyLevel ?: "MEDIUM") {
            "EASY" -> 0.85
            "MEDIUM" -> 1.00
            "HARD" -> 1.15
            "VERY_HARD" -> 1.25
            else -> 1.00
        }

        // Factor 4: Retention Score Factor
        val retentionScore = retentionState?.retentionScore ?: 100.0
        val retentionFactor = (retentionScore / 100.0).coerceIn(0.0, 1.0)

        // Factor 5: Mistake Recovery Factor
        val resolvedMistakes = diagnoses.count { it.recoveryStatus == "RESOLVED" }
        val totalMistakes = diagnoses.size
        val mistakeRecoveryFactor = if (totalMistakes > 0) {
            resolvedMistakes.toDouble() / totalMistakes.toDouble()
        } else 1.0

        // Factor 6: Prerequisite Mastery Factor
        val prereqMasteryAvg = if (prerequisites.isNotEmpty()) {
            val prereqScores = prerequisites.mapNotNull { dep ->
                allConceptStates.find { it.conceptId == dep.fromConceptId }?.masteryScore
            }
            if (prereqScores.isNotEmpty()) prereqScores.average() / 100.0 else 0.70
        } else 1.0

        // Factor 7: Confidence Calibration Factor
        // If high confidence (4 or 5) and correct -> + bonus. If high confidence and wrong -> penalty.
        val lastAttempt = allAttempts.firstOrNull()
        val confidenceFactor = if (lastAttempt != null) {
            if (lastAttempt.isCorrect) {
                if (confidenceRating >= 4) 1.0 else 0.85
            } else {
                if (confidenceRating >= 4) 0.50 else 0.80 // Penalize overconfidence on mistakes
            }
        } else 0.75

        // Weighted Composite Mastery Score Formula (v2.0) with Attempt Scaling
        val attemptScale = when (totalAttempts) {
            0 -> 0.0
            1 -> 0.35
            2 -> 0.60
            3 -> 0.80
            else -> 1.00
        }

        val rawMastery = ((
            (recentAccuracy * 100.0 * config.recentPerformanceWeight) +
            (historicalAccuracy * 100.0 * config.historicalPerformanceWeight) +
            (recentAccuracy * 100.0 * difficultyMultiplier * config.questionDifficultyWeight) +
            (retentionScore * config.retentionScoreWeight) +
            (mistakeRecoveryFactor * 100.0 * config.mistakeRecoveryWeight) +
            (prereqMasteryAvg * 100.0 * config.prerequisiteMasteryWeight) +
            (confidenceFactor * 100.0 * config.confidenceCalibrationWeight)
        ) * attemptScale).coerceIn(0.0, 100.0)

        // Determine Knowledge State
        val state = when {
            totalAttempts == 0 -> ConceptKnowledgeState.UNKNOWN
            retentionScore < 40.0 && rawMastery >= 35.0 -> ConceptKnowledgeState.FORGOTTEN
            retentionScore < 60.0 && rawMastery >= 35.0 -> ConceptKnowledgeState.AT_RISK
            rawMastery >= config.masteredThreshold && totalAttempts >= 4 -> ConceptKnowledgeState.MASTERED
            rawMastery >= 75.0 -> ConceptKnowledgeState.STRONG
            rawMastery >= 60.0 -> ConceptKnowledgeState.PROFICIENT
            rawMastery >= 40.0 -> ConceptKnowledgeState.DEVELOPING
            totalAttempts >= 3 && rawMastery < 50.0 -> ConceptKnowledgeState.WEAK
            else -> ConceptKnowledgeState.LEARNING
        }

        // Adaptive Difficulty Adjustment (Step 10)
        val currentDiff = existingState?.difficultyLevel ?: "MEDIUM"
        val nextDifficulty = when {
            recentAccuracy >= 0.80 && recent5.size >= 3 -> when (currentDiff) {
                "EASY" -> "MEDIUM"
                "MEDIUM" -> "HARD"
                "HARD" -> "VERY_HARD"
                else -> "VERY_HARD"
            }
            recentAccuracy <= 0.40 && recent5.size >= 2 -> when (currentDiff) {
                "VERY_HARD" -> "HARD"
                "HARD" -> "MEDIUM"
                "MEDIUM" -> "EASY"
                else -> "EASY"
            }
            else -> currentDiff
        }

        // Learning Velocity (Mastery gain per minute or attempt)
        val prevMastery = existingState?.masteryScore ?: 0.0
        val velocity = if (existingState != null && totalAttempts > 0) {
            val delta = rawMastery - prevMastery
            (delta / totalAttempts.toDouble()).coerceIn(-10.0, 20.0)
        } else 1.0

        val now = System.currentTimeMillis()
        val oneDayMillis = 86400000L
        val revisionDays = when (state) {
            ConceptKnowledgeState.MASTERED -> 14
            ConceptKnowledgeState.STRONG -> 7
            ConceptKnowledgeState.PROFICIENT -> 5
            ConceptKnowledgeState.DEVELOPING -> 3
            ConceptKnowledgeState.WEAK, ConceptKnowledgeState.AT_RISK, ConceptKnowledgeState.FORGOTTEN -> 1
            else -> 2
        }

        val updatedStateEntity = LearnerConceptStateEntity(
            id = existingState?.id ?: java.util.UUID.randomUUID().toString(),
            conceptId = conceptId,
            studentId = studentId,
            masteryScore = (rawMastery * 10.0).roundToInt() / 10.0,
            confidenceScore = (confidenceRating * 20.0).coerceIn(0.0, 100.0),
            retentionScore = retentionScore,
            accuracy = historicalAccuracy,
            recentAccuracy = recentAccuracy,
            historicalAccuracy = historicalAccuracy,
            mistakeCount = existingState?.mistakeCount?.let { if (lastAttempt?.isCorrect == false) it + 1 else it } ?: if (lastAttempt?.isCorrect == false) 1 else 0,
            recoveryCount = resolvedMistakes,
            learningAttempts = totalAttempts,
            lastStudied = now,
            lastTested = now,
            nextRevision = now + (revisionDays * oneDayMillis),
            difficultyLevel = nextDifficulty,
            learningVelocity = velocity,
            state = state.name,
            algorithmVersion = "v2.0",
            updatedAt = now
        )

        db.learnerConceptStateDao().insertOrUpdateState(updatedStateEntity)

        // Keep existing legacy LearnerMasteryEntity synced for backwards compatibility
        val legacyEntity = LearnerMasteryEntity(
            conceptId = conceptId,
            studentId = studentId,
            masteryScore = rawMastery.toInt(),
            totalAttempts = totalAttempts,
            correctAttempts = correctAttempts,
            lastAttemptAt = now,
            revisionDueAt = updatedStateEntity.nextRevision
        )
        db.learnerDao().insertOrUpdateMastery(legacyEntity)

        updatedStateEntity
    }
}
