package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.RetentionRiskLevel
import com.example.data.model.RetentionStateEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.exp
import kotlin.math.roundToInt

/**
 * Phase 2B Spaced Repetition 2.0 & Retention Risk Engine (Steps 11 & 12)
 * Exponential forgetting curve simulation with dynamic recall interval staging.
 */
class AdaptiveSpacedRepetitionService(private val db: AppDatabase) {

    // Configurable revision intervals in days per recall stage
    private val stageIntervalDays = listOf(1, 3, 7, 14, 30)

    suspend fun recordRecallAttempt(
        conceptId: String,
        isSuccess: Boolean,
        studentId: String = "default_learner",
        confidenceRating: Int = 3
    ): RetentionStateEntity = withContext(Dispatchers.IO) {
        val existing = db.retentionStateDao().getRetentionState(conceptId, studentId)
        val now = System.currentTimeMillis()
        val oneDayMillis = 86400000L

        val currentStage = existing?.recallStage ?: 0
        val currentConsecutive = existing?.consecutiveCorrectRecalls ?: 0
        val halfLifeDays = existing?.memoryDecayHalfLifeDays ?: 3.0

        val (nextStage, nextConsecutive, newHalfLife) = if (isSuccess) {
            val nextS = (currentStage + 1).coerceAtMost(stageIntervalDays.size - 1)
            val nextC = currentConsecutive + 1
            val boost = if (confidenceRating >= 4) 1.5 else 1.2
            Triple(nextS, nextC, (halfLifeDays * boost).coerceAtMost(60.0))
        } else {
            val nextS = (currentStage - 1).coerceAtLeast(0)
            Triple(nextS, 0, (halfLifeDays * 0.6).coerceAtLeast(1.0))
        }

        val intervalDays = stageIntervalDays[nextStage]
        val nextScheduled = now + (intervalDays * oneDayMillis)

        // Calculate retention score: 100% on immediate recall, decaying over time
        val retentionScore = if (isSuccess) {
            if (confidenceRating >= 4) 100.0 else 90.0
        } else 40.0

        val riskLevel = when {
            retentionScore >= 80.0 -> RetentionRiskLevel.LOW
            retentionScore >= 60.0 -> RetentionRiskLevel.MEDIUM
            retentionScore >= 40.0 -> RetentionRiskLevel.HIGH
            else -> RetentionRiskLevel.CRITICAL
        }

        val updatedEntity = RetentionStateEntity(
            id = existing?.id ?: java.util.UUID.randomUUID().toString(),
            studentId = studentId,
            conceptId = conceptId,
            recallStage = nextStage,
            retentionScore = retentionScore,
            riskLevel = riskLevel.name,
            lastRecallTime = now,
            nextScheduledRecall = nextScheduled,
            consecutiveCorrectRecalls = nextConsecutive,
            memoryDecayHalfLifeDays = newHalfLife,
            updatedAt = now
        )

        db.retentionStateDao().insertOrUpdateRetention(updatedEntity)
        updatedEntity
    }

    suspend fun computeDynamicRetentionRisk(
        conceptId: String,
        studentId: String = "default_learner"
    ): Pair<Double, RetentionRiskLevel> = withContext(Dispatchers.IO) {
        val state = db.retentionStateDao().getRetentionState(conceptId, studentId)
        val conceptState = db.learnerConceptStateDao().getConceptState(conceptId, studentId)
        val now = System.currentTimeMillis()

        if (state == null) {
            return@withContext Pair(100.0, RetentionRiskLevel.LOW)
        }

        val elapsedMillis = (now - state.lastRecallTime).coerceAtLeast(0L)
        val elapsedDays = elapsedMillis.toDouble() / 86400000.0

        // Ebbinghaus Forgetting Curve: R = e^(-t / S)
        val halfLife = state.memoryDecayHalfLifeDays.coerceAtLeast(1.0)
        val decayConstant = halfLife / 0.693 // tau
        val decayRetention = (exp(-elapsedDays / decayConstant) * 100.0).coerceIn(0.0, 100.0)

        // Adjust by mastery and mistake penalty
        val mistakePenalty = (conceptState?.mistakeCount ?: 0) * 5.0
        val finalRetention = (decayRetention - mistakePenalty).coerceIn(0.0, 100.0)

        val riskLevel = when {
            finalRetention >= 75.0 -> RetentionRiskLevel.LOW
            finalRetention >= 55.0 -> RetentionRiskLevel.MEDIUM
            finalRetention >= 35.0 -> RetentionRiskLevel.HIGH
            else -> RetentionRiskLevel.CRITICAL
        }

        // Update database if risk has changed
        if (state.riskLevel != riskLevel.name || (state.retentionScore - finalRetention).let { kotlin.math.abs(it) > 5.0 }) {
            db.retentionStateDao().insertOrUpdateRetention(
                state.copy(
                    retentionScore = (finalRetention * 10.0).roundToInt() / 10.0,
                    riskLevel = riskLevel.name,
                    updatedAt = now
                )
            )
        }

        Pair((finalRetention * 10.0).roundToInt() / 10.0, riskLevel)
    }
}
