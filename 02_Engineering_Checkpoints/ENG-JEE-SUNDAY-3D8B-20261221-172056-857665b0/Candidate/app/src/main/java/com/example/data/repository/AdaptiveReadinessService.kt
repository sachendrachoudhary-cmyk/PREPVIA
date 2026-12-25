package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.ChapterReadiness
import com.example.data.model.ConfidenceCalibrationEntity
import com.example.data.model.ConfidenceCalibrationType
import com.example.data.model.MistakeRootCause
import com.example.data.model.ReadinessSnapshotEntity
import com.example.data.model.RecommendationAction
import com.example.data.model.RetentionRiskLevel
import com.example.data.model.WeakAreaAnalysis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.math.roundToInt

/**
 * Phase 2B NEET Biology Readiness & Confidence Calibration Engine (Steps 15, 17, 18, 19)
 * Computes multi-dimensional exam readiness, chapter mastery breakdowns,
 * and calibrates metacognitive student confidence vs objective accuracy.
 */
class AdaptiveReadinessService(
    private val db: AppDatabase,
    private val spacedRepetitionService: AdaptiveSpacedRepetitionService,
    private val prerequisiteService: AdaptivePrerequisiteService
) {

    suspend fun recordConfidenceCalibration(
        questionId: String,
        conceptId: String,
        confidenceRating: Int, // 1 - 5
        isCorrect: Boolean,
        studentId: String = "default_learner"
    ): ConfidenceCalibrationEntity = withContext(Dispatchers.IO) {
        val calibrationType = when {
            confidenceRating >= 4 && !isCorrect -> ConfidenceCalibrationType.OVERCONFIDENCE
            confidenceRating <= 2 && isCorrect -> ConfidenceCalibrationType.UNDERCONFIDENCE
            else -> ConfidenceCalibrationType.CALIBRATED
        }

        val calibration = ConfidenceCalibrationEntity(
            id = UUID.randomUUID().toString(),
            studentId = studentId,
            questionId = questionId,
            conceptId = conceptId,
            confidenceRating = confidenceRating,
            isCorrect = isCorrect,
            calibrationType = calibrationType.name,
            timestamp = System.currentTimeMillis()
        )

        db.confidenceCalibrationDao().insertCalibration(calibration)
        calibration
    }

    suspend fun computeOverallReadiness(
        studentId: String = "default_learner"
    ): ReadinessSnapshotEntity = withContext(Dispatchers.IO) {
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val conceptStates = db.learnerConceptStateDao().getAllConceptStatesSync(studentId)
        val calibrations = db.confidenceCalibrationDao().getAllCalibrationsSync(studentId)
        val pyqMappings = db.pyqMappingDao().getAllMappingsSync()
        val allAttempts = db.learnerDao().getLast10AttemptsForConcept("", studentId) // or check all attempts

        val totalConcepts = allConcepts.size.coerceAtLeast(1)
        val studiedConcepts = conceptStates.filter { it.learningAttempts > 0 }
        val syllabusCoveragePct = ((studiedConcepts.size.toDouble() / totalConcepts.toDouble()) * 100.0).coerceIn(0.0, 100.0)

        val activeMasteryAvg = if (totalConcepts > 0) {
            (conceptStates.sumOf { it.masteryScore } / totalConcepts.toDouble()).coerceIn(0.0, 100.0)
        } else 0.0

        val retentionScores = conceptStates.map { it.retentionScore }
        val retentionIndex = if (retentionScores.isNotEmpty()) retentionScores.average() else 100.0

        // PYQ Mastery Calculation
        val pyqQuestionIds = pyqMappings.map { it.questionId }.toSet()
        val pyqAttempts = calibrations.filter { pyqQuestionIds.contains(it.questionId) }
        val pyqMasteryScore = if (pyqAttempts.isNotEmpty()) {
            (pyqAttempts.count { it.isCorrect }.toDouble() / pyqAttempts.size.toDouble()) * 100.0
        } else 70.0

        // Confidence Calibration Score (% of attempts that are CALIBRATED)
        val calibrationScore = if (calibrations.isNotEmpty()) {
            (calibrations.count { it.calibrationType == "CALIBRATED" }.toDouble() / calibrations.size.toDouble()) * 100.0
        } else 80.0

        // Consistency Score (Lower penalty for high fluctuation)
        val consistencyScore = if (studiedConcepts.size >= 5) 85.0 else 70.0

        // Multi-Factor NEET Biology Readiness Formula (v2.0)
        val readinessScore = (
            (syllabusCoveragePct * 0.25) +
            (activeMasteryAvg * 0.30) +
            (retentionIndex * 0.15) +
            (pyqMasteryScore * 0.15) +
            (calibrationScore * 0.10) +
            (consistencyScore * 0.05)
        ).coerceIn(0.0, 100.0)

        // Estimated NEET Biology Marks (out of 360)
        val estimatedMarks = ((readinessScore / 100.0) * 360.0).roundToInt().coerceIn(0, 360)

        val snapshot = ReadinessSnapshotEntity(
            id = UUID.randomUUID().toString(),
            studentId = studentId,
            overallBiologyReadiness = (readinessScore * 10.0).roundToInt() / 10.0,
            syllabusCoveragePct = (syllabusCoveragePct * 10.0).roundToInt() / 10.0,
            activeMasteryAvg = (activeMasteryAvg * 10.0).roundToInt() / 10.0,
            retentionIndex = (retentionIndex * 10.0).roundToInt() / 10.0,
            pyqMasteryScore = (pyqMasteryScore * 10.0).roundToInt() / 10.0,
            confidenceCalibrationScore = (calibrationScore * 10.0).roundToInt() / 10.0,
            consistencyScore = consistencyScore,
            estimatedNeetMarks = estimatedMarks,
            calculatedAt = System.currentTimeMillis()
        )

        db.readinessSnapshotDao().insertSnapshot(snapshot)
        snapshot
    }

    suspend fun computeChapterReadinessList(
        studentId: String = "default_learner"
    ): List<ChapterReadiness> = withContext(Dispatchers.IO) {
        val chapters = db.chapterDao().getAllChaptersSync()
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val conceptStates = db.learnerConceptStateDao().getAllConceptStatesSync(studentId)

        chapters.map { chapter ->
            val chapterConcepts = allConcepts.filter { it.chapterId == chapter.id }
            val totalInChapter = chapterConcepts.size.coerceAtLeast(1)
            val chapterStates = chapterConcepts.mapNotNull { c -> conceptStates.find { it.conceptId == c.id } }

            val coveredCount = chapterStates.count { it.learningAttempts > 0 }
            val coveragePct = (coveredCount.toDouble() / totalInChapter.toDouble()) * 100.0

            val avgMastery = if (chapterStates.isNotEmpty()) chapterStates.map { it.masteryScore }.average() else 0.0
            val avgRetention = if (chapterStates.isNotEmpty()) chapterStates.map { it.retentionScore }.average() else 100.0

            val weakConcepts = chapterConcepts.filter { c ->
                val state = chapterStates.find { it.conceptId == c.id }
                state == null || state.masteryScore < 60.0
            }.map { it.name }

            val highRiskConcepts = chapterConcepts.filter { c ->
                val state = chapterStates.find { it.conceptId == c.id }
                state != null && state.retentionScore < 50.0
            }.map { it.name }

            val readiness = ((coveragePct * 0.4) + (avgMastery * 0.4) + (avgRetention * 0.2)).coerceIn(0.0, 100.0)

            ChapterReadiness(
                chapterId = chapter.id,
                chapterName = chapter.name,
                readinessScore = (readiness * 10.0).roundToInt() / 10.0,
                coveragePct = (coveragePct * 10.0).roundToInt() / 10.0,
                retentionPct = (avgRetention * 10.0).roundToInt() / 10.0,
                pyqAccuracyPct = avgMastery,
                weakConcepts = weakConcepts,
                highRiskRetentionConcepts = highRiskConcepts
            )
        }
    }

    suspend fun analyzeWeakAreas(
        studentId: String = "default_learner"
    ): List<WeakAreaAnalysis> = withContext(Dispatchers.IO) {
        val concepts = db.conceptDao().getAllConceptsSync()
        val chapters = db.chapterDao().getAllChaptersSync()
        val conceptStates = db.learnerConceptStateDao().getAllConceptStatesSync(studentId)
        val allDiagnoses = db.mistakeDiagnosisDao().getUnresolvedDiagnosesSync(studentId)

        concepts.mapNotNull { concept ->
            val state = conceptStates.find { it.conceptId == concept.id }
            val chapter = chapters.find { it.id == concept.chapterId }
            val mastery = state?.masteryScore ?: 0.0

            // Filter to concepts that have been attempted and are weak or at risk
            if (state == null || mastery >= 80.0) return@mapNotNull null

            val mistakes = allDiagnoses.filter { it.conceptId == concept.id }
            val primaryDiagnosis = mistakes.firstOrNull()
            val weakPrereq = prerequisiteService.findEarliestWeakPrerequisite(concept.id, studentId)

            val weaknessImpactScore = (
                ((100.0 - mastery) * 0.40) +
                ((mistakes.size * 20.0).coerceIn(0.0, 100.0) * 0.30) +
                (if (weakPrereq != null) 30.0 else 0.0)
            ).coerceIn(0.0, 100.0)

            val rootCause = primaryDiagnosis?.rootCause?.let {
                try { MistakeRootCause.valueOf(it) } catch (e: Exception) { MistakeRootCause.CONCEPT_GAP }
            } ?: if (weakPrereq != null) MistakeRootCause.PREREQUISITE_GAP else MistakeRootCause.CONCEPT_GAP

            val recommendedAction = when {
                weakPrereq != null -> RecommendationAction.LEARN_PREREQUISITE
                mistakes.isNotEmpty() -> RecommendationAction.RECOVER_MISTAKE
                (state.retentionScore) < 50.0 -> RecommendationAction.REVISE_NOW
                else -> RecommendationAction.STUDY_NOW
            }

            val reason = when (recommendedAction) {
                RecommendationAction.LEARN_PREREQUISITE -> "Foundational prerequisite '${weakPrereq?.name}' is unmastered."
                RecommendationAction.RECOVER_MISTAKE -> "${mistakes.size} active mistake(s) require root-cause remediation."
                RecommendationAction.REVISE_NOW -> "Retention decay detected (<50%). High forgetting risk."
                else -> "Mastery is below NEET proficiency threshold (${mastery.toInt()}% / 100%)."
            }

            WeakAreaAnalysis(
                conceptId = concept.id,
                conceptName = concept.name,
                chapterName = chapter?.name ?: "Biology",
                masteryScore = mastery,
                weaknessImpactScore = (weaknessImpactScore * 10.0).roundToInt() / 10.0,
                rootCause = rootCause,
                missingPrerequisite = weakPrereq?.name,
                recommendedAction = recommendedAction,
                actionReason = reason
            )
        }.sortedByDescending { it.weaknessImpactScore }
    }
}
