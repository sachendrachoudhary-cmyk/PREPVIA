package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.ChapterProgressItem
import com.example.data.model.ChemistryOverallReadiness
import com.example.data.model.ChemistrySubDiscipline
import com.example.data.model.ChemistrySubDisciplineProgress
import com.example.data.model.ConceptKnowledgeState
import com.example.data.model.KnowledgeStateDistribution
import com.example.data.model.StudentProgressSnapshot
import com.example.data.model.WeakConceptProgressItem
import com.example.data.model.PhysicsMistakePatternAnalysis
import com.example.data.model.PhysicsOverallReadiness
import com.example.data.model.PhysicsRecommendedAction
import com.example.data.model.PhysicsSubDiscipline
import com.example.data.model.PhysicsSubDisciplineProgress
import com.example.data.model.PhysicsWeaknessType
import com.example.data.model.SampleSizeConfidence
import com.example.data.model.UnifiedCombinedReadinessPreview720
import com.example.data.seed.ChemistryFormulaCatalog
import com.example.data.seed.PhysicsBatch1SeedData
import com.example.data.seed.PhysicsBatch2SeedData
import com.example.data.seed.PhysicsBatch3SeedData
import com.example.data.seed.PhysicsCurriculumFoundation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * Phase 3D.3 Student Progress Intelligence Service
 * Single source of truth orchestrator for the single-frame student progress experience.
 * Aggregates persisted learner states, mastery distributions, PYQ performance,
 * assessments, mistakes, and deterministic next best action without duplicate engines.
 */
class StudentProgressIntelligenceService(
    private val db: AppDatabase,
    private val masteryService: AdaptiveMasteryService,
    private val readinessService: AdaptiveReadinessService,
    private val mistakeDiagnosisService: AdaptiveMistakeDiagnosisService,
    private val spacedRepetitionService: AdaptiveSpacedRepetitionService,
    private val questionSelectionService: AdaptiveQuestionSelectionService,
    private val prerequisiteService: AdaptivePrerequisiteService,
    private val assessmentEngineService: AssessmentEngineService,
    private val assessmentScoringService: AssessmentScoringService
) {

    suspend fun computeProgressSnapshot(
        studentId: String = "default_learner"
    ): StudentProgressSnapshot = withContext(Dispatchers.IO) {
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val allQuestions = db.questionDao().getAllQuestionsSync()
        val pyqMappings = db.pyqMappingDao().getAllMappingsSync()
        val chapters = db.chapterDao().getAllChaptersSync()

        val allAttempts = db.learnerDao().getAllAttemptsSync(studentId)
        val conceptStates = db.learnerConceptStateDao().getAllConceptStatesSync(studentId)
        val retentionStates = db.retentionStateDao().getAllRetentionStatesSync(studentId)
        val diagnoses = db.mistakeDiagnosisDao().getAllDiagnosesSync(studentId)
        val unresolvedMistakes = db.mistakeBookDao().getUnresolvedMistakesSync(studentId)
        val pastResults = db.assessmentDao().getAllResultsForStudentSync(studentId)

        val totalConcepts = allConcepts.size.coerceAtLeast(1)
        val totalQuestions = allQuestions.size
        val totalPyqs = pyqMappings.size

        // First-Time Learner Check
        val hasAnyActivity = allAttempts.isNotEmpty() || pastResults.isNotEmpty() || conceptStates.any { it.learningAttempts > 0 }
        val isFirstTimeStudent = !hasAnyActivity

        // 1. Attempts & Accuracy
        val totalAttemptsCount = allAttempts.size
        val correctAttemptsCount = allAttempts.count { it.isCorrect }
        val questionAccuracy = if (totalAttemptsCount > 0) {
            ((correctAttemptsCount.toDouble() / totalAttemptsCount.toDouble()) * 1000.0).roundToInt() / 10.0
        } else 0.0

        // 2. PYQ Performance
        val pyqQuestionIds = pyqMappings.map { it.questionId }.toSet()
        val pyqAttempts = allAttempts.filter { pyqQuestionIds.contains(it.questionId) }
        val pyqsAttemptedCount = pyqAttempts.size
        val pyqsCorrectCount = pyqAttempts.count { it.isCorrect }
        val pyqAccuracy = if (pyqsAttemptedCount > 0) {
            ((pyqsCorrectCount.toDouble() / pyqsAttemptedCount.toDouble()) * 1000.0).roundToInt() / 10.0
        } else 0.0

        // 3. Knowledge State Distribution
        val statesMap = conceptStates.associateBy { it.conceptId }
        var masteredCount = 0
        var strongCount = 0
        var proficientCount = 0
        var developingCount = 0
        var learningCount = 0
        var weakCount = 0
        var unknownCount = 0
        var atRiskCount = 0
        var forgottenCount = 0

        allConcepts.forEach { concept ->
            val state = statesMap[concept.id]
            if (state == null || state.learningAttempts == 0) {
                unknownCount++
            } else {
                when (state.state.uppercase()) {
                    "MASTERED" -> masteredCount++
                    "STRONG" -> strongCount++
                    "PROFICIENT" -> proficientCount++
                    "DEVELOPING" -> developingCount++
                    "LEARNING" -> learningCount++
                    "WEAK" -> weakCount++
                    "AT_RISK" -> atRiskCount++
                    "FORGOTTEN" -> forgottenCount++
                    else -> {
                        // Fallback mapping based on score
                        when {
                            state.masteryScore >= 85.0 -> masteredCount++
                            state.masteryScore >= 75.0 -> strongCount++
                            state.masteryScore >= 60.0 -> proficientCount++
                            state.masteryScore >= 40.0 -> developingCount++
                            else -> weakCount++
                        }
                    }
                }
            }
        }

        // 4. Readiness & Projected Biology Score
        val (readinessPct, projectedScore) = if (isFirstTimeStudent) {
            Pair(0.0, 0)
        } else {
            val readinessSnapshot = readinessService.computeOverallReadiness(studentId)
            Pair(readinessSnapshot.overallBiologyReadiness, readinessSnapshot.estimatedNeetMarks)
        }

        // 5. Mistakes Breakdown
        val activeDiagnoses = diagnoses.filter { it.recoveryStatus != "RESOLVED" }
        val unresolvedMistakesTotal = if (activeDiagnoses.isNotEmpty()) {
            activeDiagnoses.size
        } else {
            unresolvedMistakes.size
        }
        val criticalCount = activeDiagnoses.count { it.severity == "CRITICAL" }
        val seriousCount = activeDiagnoses.count { it.severity == "SERIOUS" }
        val moderateCount = activeDiagnoses.count { it.severity == "MODERATE" }
        val minorCount = activeDiagnoses.count { it.severity == "MINOR" }

        // 6. Revision Status
        val now = System.currentTimeMillis()
        val oneDayMs = 24 * 60 * 60 * 1000L
        val revisionOverdue = retentionStates.count { it.nextScheduledRecall < now }
        val revisionDueToday = retentionStates.count { it.nextScheduledRecall in now..(now + oneDayMs) }
        val revisionDueSoon = retentionStates.count { it.nextScheduledRecall in (now + oneDayMs)..(now + 3 * oneDayMs) }

        // 7. Assessment Test Performance
        val testsCompleted = pastResults.size
        val avgTestScore = if (testsCompleted > 0) {
            ((pastResults.map { it.percentage }.average()) * 10.0).roundToInt() / 10.0
        } else 0.0
        val avgTestAccuracy = if (testsCompleted > 0) {
            ((pastResults.map { it.accuracyPct }.average()) * 10.0).roundToInt() / 10.0
        } else 0.0
        val bestTestScore = if (testsCompleted > 0) {
            ((pastResults.maxOf { it.percentage }) * 10.0).roundToInt() / 10.0
        } else 0.0
        val recentResult = pastResults.maxByOrNull { it.evaluatedAt }
        val recentSummary = recentResult?.let {
            "${it.score}/${it.maximumMarks} (${it.percentage.roundToInt()}%)"
        }

        // 8. PYQ Chapter Analysis
        var strongestPyqChapter: String? = null
        var weakestPyqChapter: String? = null
        if (pyqAttempts.isNotEmpty()) {
            val conceptChapterMap = allConcepts.associate { it.id to it.chapterId }
            val pyqsByChapter = pyqAttempts.groupBy { attempt ->
                conceptChapterMap[attempt.conceptId] ?: ""
            }.filterKeys { it.isNotBlank() }

            val chapterStats = pyqsByChapter.mapNotNull { (chapterId, attempts) ->
                val ch = chapters.find { it.id == chapterId }
                if (ch != null && attempts.isNotEmpty()) {
                    val acc = (attempts.count { it.isCorrect }.toDouble() / attempts.size.toDouble()) * 100.0
                    Triple(ch.name, acc, attempts.size)
                } else null
            }

            if (chapterStats.isNotEmpty()) {
                strongestPyqChapter = chapterStats.maxByOrNull { it.second }?.let { "${it.first} (${it.second.roundToInt()}%)" }
                weakestPyqChapter = chapterStats.minByOrNull { it.second }?.let { "${it.first} (${it.second.roundToInt()}%)" }
            }
        }

        // 9. Chapter Progress List
        val questionsByConcept = allQuestions.groupBy { it.conceptId }
        val chapterProgressList = chapters.map { chapter ->
            val chConcepts = allConcepts.filter { it.chapterId == chapter.id }
            val chConceptIds = chConcepts.map { it.id }.toSet()
            val chStates = chConcepts.mapNotNull { statesMap[it.id] }
            val chMastered = chStates.count { it.state.equals("MASTERED", ignoreCase = true) || it.masteryScore >= 85.0 }
            val chAvgMastery = if (chConcepts.isNotEmpty()) {
                ((chConcepts.sumOf { statesMap[it.id]?.masteryScore ?: 0.0 } / chConcepts.size.toDouble()) * 10.0).roundToInt() / 10.0
            } else 0.0

            val chAttempts = allAttempts.filter { chConceptIds.contains(it.conceptId) }
            val chAttemptCount = chAttempts.size
            val chCorrect = chAttempts.count { it.isCorrect }
            val chAccuracy = if (chAttemptCount > 0) {
                ((chCorrect.toDouble() / chAttemptCount.toDouble()) * 1000.0).roundToInt() / 10.0
            } else 0.0

            val chRetentions = retentionStates.filter { chConceptIds.contains(it.conceptId) }
            val revisionStatus = when {
                chRetentions.any { it.nextScheduledRecall < now } -> "Overdue"
                chRetentions.any { it.nextScheduledRecall in now..(now + oneDayMs) } -> "Due Today"
                chRetentions.any { it.nextScheduledRecall in (now + oneDayMs)..(now + 3 * oneDayMs) } -> "Due Soon"
                chStates.isNotEmpty() -> "Up to Date"
                else -> "Not Started"
            }

            val chWeakCount = chStates.count { it.masteryScore < 60.0 || it.state.equals("WEAK", ignoreCase = true) || it.state.equals("AT_RISK", ignoreCase = true) }
            val isPriority = chWeakCount > 0 || revisionStatus == "Overdue" || revisionStatus == "Due Today" || (chAttemptCount > 0 && chAvgMastery < 70.0)

            ChapterProgressItem(
                chapterId = chapter.id,
                chapterName = chapter.name,
                totalConcepts = chConcepts.size,
                masteredConcepts = chMastered,
                masteryPercent = chAvgMastery,
                questionsAttempted = chAttemptCount,
                accuracyPercent = chAccuracy,
                revisionStatus = revisionStatus,
                weakConceptsCount = chWeakCount,
                isPriority = isPriority
            )
        }.sortedWith(
            compareByDescending<ChapterProgressItem> { it.isPriority }
                .thenBy { if (it.questionsAttempted > 0) it.masteryPercent else 999.0 }
                .thenBy { it.chapterName }
        )

        // 10. Weakness Intelligence (Top 3–5 Priority Concepts)
        val weakConceptItems = mutableListOf<WeakConceptProgressItem>()
        val conceptsMap = allConcepts.associateBy { it.id }
        val chaptersMap = chapters.associateBy { it.id }

        // A. Priority from Unresolved Critical/Serious Mistakes
        activeDiagnoses.filter { it.severity == "CRITICAL" || it.severity == "SERIOUS" }
            .take(3).forEach { diag ->
                val concept = conceptsMap[diag.conceptId]
                if (concept != null && weakConceptItems.none { it.conceptId == concept.id }) {
                    val state = statesMap[concept.id]
                    val chapter = chaptersMap[concept.chapterId]
                    val patternDescription = diag.misconceptionIdentified ?: diag.rootCause
                    weakConceptItems.add(
                        WeakConceptProgressItem(
                            conceptId = concept.id,
                            conceptName = concept.name,
                            chapterName = chapter?.name ?: "NEET Biology",
                            knowledgeState = ConceptKnowledgeState.WEAK,
                            masteryScore = state?.masteryScore ?: 0.0,
                            reason = "${diag.severity.lowercase().replaceFirstChar { it.uppercase() }} mistake: ${patternDescription.take(40)}",
                            actionType = "RECOVER",
                            actionLabel = "Recover"
                        )
                    )
                }
            }

        // B. Priority from Overdue Revisions
        retentionStates.filter { it.nextScheduledRecall < now }
            .sortedBy { it.nextScheduledRecall }
            .take(3).forEach { ret ->
                val concept = conceptsMap[ret.conceptId]
                if (concept != null && weakConceptItems.none { it.conceptId == concept.id }) {
                    val state = statesMap[concept.id]
                    val chapter = chaptersMap[concept.chapterId]
                    val daysOverdue = ((now - ret.nextScheduledRecall) / (86400000L)).coerceAtLeast(1)
                    weakConceptItems.add(
                        WeakConceptProgressItem(
                            conceptId = concept.id,
                            conceptName = concept.name,
                            chapterName = chapter?.name ?: "NEET Biology",
                            knowledgeState = ConceptKnowledgeState.AT_RISK,
                            masteryScore = state?.masteryScore ?: 0.0,
                            reason = "Revision overdue by $daysOverdue day${if (daysOverdue > 1) "s" else ""}",
                            actionType = "REVISE",
                            actionLabel = "Revise"
                        )
                    )
                }
            }

        // C. Priority from Weak Mastery / Low Accuracy
        conceptStates.filter { it.learningAttempts > 0 && it.masteryScore < 60.0 }
            .sortedBy { it.masteryScore }
            .take(3).forEach { st ->
                val concept = conceptsMap[st.conceptId]
                if (concept != null && weakConceptItems.none { it.conceptId == concept.id }) {
                    val chapter = chaptersMap[concept.chapterId]
                    weakConceptItems.add(
                        WeakConceptProgressItem(
                            conceptId = concept.id,
                            conceptName = concept.name,
                            chapterName = chapter?.name ?: "NEET Biology",
                            knowledgeState = ConceptKnowledgeState.WEAK,
                            masteryScore = st.masteryScore,
                            reason = "Mastery is low (${st.masteryScore.roundToInt()}%) across ${st.learningAttempts} attempts",
                            actionType = "PRACTICE",
                            actionLabel = "Practice"
                        )
                    )
                }
            }

        // 11. Deterministic Single "Next Best Action"
        val (nextActionType, nextActionTitle, nextActionTargetId, nextActionReason, nextActionOutcome) = when {
            // Priority 0: First-time student
            isFirstTimeStudent -> {
                val firstConcept = allConcepts.minByOrNull { it.orderIndex } ?: allConcepts.firstOrNull()
                Tuple5(
                    "START_LEARNING",
                    firstConcept?.name ?: "Photosynthesis & Cellular Energy",
                    firstConcept?.id ?: "",
                    "Start your NEET Biology preparation with this high-yield core concept.",
                    "Build foundational conceptual clarity grounded in NCERT."
                )
            }

            // Priority 1: Unresolved Critical Mistake
            criticalCount > 0 -> {
                val critDiag = activeDiagnoses.first { it.severity == "CRITICAL" }
                val concept = conceptsMap[critDiag.conceptId]
                Tuple5(
                    "RECOVER",
                    concept?.name ?: "Critical Mistake Concept",
                    critDiag.conceptId,
                    "You have $criticalCount critical unresolved mistake${if (criticalCount > 1) "s" else ""}. Remediate the root cause before moving forward.",
                    "Eliminate conceptual confusion and avoid negative marks in NEET."
                )
            }

            // Priority 2: Serious Mistake
            seriousCount > 0 -> {
                val serDiag = activeDiagnoses.first { it.severity == "SERIOUS" }
                val concept = conceptsMap[serDiag.conceptId]
                Tuple5(
                    "RECOVER",
                    concept?.name ?: "Mistake Recovery",
                    serDiag.conceptId,
                    "You have $seriousCount serious misconception${if (seriousCount > 1) "s" else ""}. Practice recovery questions now.",
                    "Solidify NCERT fact precision and question interpretation."
                )
            }

            // Priority 3: Overdue Spaced Revision
            revisionOverdue > 0 -> {
                val overdueRet = retentionStates.filter { it.nextScheduledRecall < now }.minByOrNull { it.nextScheduledRecall }
                val concept = overdueRet?.let { conceptsMap[it.conceptId] }
                Tuple5(
                    "REVISE",
                    concept?.name ?: "Spaced Revision",
                    overdueRet?.conceptId ?: "",
                    "Spaced revision is overdue for $revisionOverdue concept${if (revisionOverdue > 1) "s" else ""}. Retain facts in long-term memory.",
                    "Prevent memory decay and strengthen recall under exam pressure."
                )
            }

            // Priority 4: Weak Concept Practice (< 60% mastery)
            weakCount > 0 -> {
                val weakState = conceptStates.filter { it.learningAttempts > 0 && it.masteryScore < 60.0 }.minByOrNull { it.masteryScore }
                val concept = weakState?.let { conceptsMap[it.conceptId] }
                Tuple5(
                    "PRACTICE",
                    concept?.name ?: "Weak Concept Practice",
                    weakState?.conceptId ?: "",
                    "Mastery in this concept is currently at ${weakState?.masteryScore?.roundToInt() ?: 0}%. Targeted practice is recommended.",
                    "Improve accuracy and raise mastery score above 75%."
                )
            }

            // Priority 5: Revision Due Today
            revisionDueToday > 0 -> {
                val dueTodayRet = retentionStates.firstOrNull { it.nextScheduledRecall in now..(now + oneDayMs) }
                val concept = dueTodayRet?.let { conceptsMap[it.conceptId] }
                Tuple5(
                    "REVISE",
                    concept?.name ?: "Daily Revision",
                    dueTodayRet?.conceptId ?: "",
                    "Concept revision is scheduled for today. Complete it to stay on track.",
                    "Ensure continuous retention as per FSRS spaced review schedule."
                )
            }

            // Priority 6: Take a Chapter Test
            chapterProgressList.any { it.masteryPercent >= 70.0 && it.questionsAttempted >= 10 } -> {
                val readyChapter = chapterProgressList.first { it.masteryPercent >= 70.0 && it.questionsAttempted >= 10 }
                Tuple5(
                    "TEST",
                    "${readyChapter.chapterName} Chapter Test",
                    readyChapter.chapterId,
                    "You have achieved ${readyChapter.masteryPercent.roundToInt()}% mastery in ${readyChapter.chapterName}. Benchmark under NEET conditions.",
                    "Validate speed, stamina, and accuracy on a timed test."
                )
            }

            // Priority 7: Continue Learning Next Concept
            else -> {
                val nextConcept = allConcepts.find { statesMap[it.id] == null || statesMap[it.id]?.learningAttempts == 0 }
                    ?: allConcepts.firstOrNull()
                Tuple5(
                    "START_LEARNING",
                    nextConcept?.name ?: "Next Concept",
                    nextConcept?.id ?: "",
                    "Continue expanding syllabus coverage with this NCERT grounded topic.",
                    "Increase overall NEET Biology syllabus coverage."
                )
            }
        }

        StudentProgressSnapshot(
            studentId = studentId,
            readinessPercent = readinessPct,
            projectedBiologyScore = projectedScore,
            totalConcepts = totalConcepts,
            masteredConcepts = masteredCount,
            strongConcepts = strongCount,
            proficientConcepts = proficientCount,
            developingConcepts = developingCount,
            learningConcepts = learningCount,
            weakConcepts = weakCount,
            unknownConcepts = unknownCount,
            atRiskConcepts = atRiskCount,
            forgottenConcepts = forgottenCount,
            questionsAttempted = totalAttemptsCount,
            questionAccuracy = questionAccuracy,
            pyqsAttempted = pyqsAttemptedCount,
            pyqsCorrect = pyqsCorrectCount,
            pyqAccuracy = pyqAccuracy,
            testsCompleted = testsCompleted,
            averageTestScore = avgTestScore,
            averageTestAccuracy = avgTestAccuracy,
            bestTestScore = bestTestScore,
            recentTestSummary = recentSummary,
            recentTestScore = recentResult?.score,
            recentTestTotal = recentResult?.maximumMarks,
            unresolvedMistakes = unresolvedMistakesTotal,
            criticalMistakes = criticalCount,
            seriousMistakes = seriousCount,
            moderateMistakes = moderateCount,
            minorMistakes = minorCount,
            revisionDueToday = revisionDueToday,
            revisionDueSoon = revisionDueSoon,
            revisionOverdue = revisionOverdue,
            topWeakConcepts = weakConceptItems.take(5),
            chapterProgressList = chapterProgressList,
            strongestPyqChapter = strongestPyqChapter,
            weakestPyqChapter = weakestPyqChapter,
            nextBestActionType = nextActionType,
            nextBestActionTitle = nextActionTitle,
            nextBestActionTargetId = nextActionTargetId,
            nextBestActionReason = nextActionReason,
            nextBestActionExpectedOutcome = nextActionOutcome,
            isFirstTimeStudent = isFirstTimeStudent,
            totalAvailableQuestions = totalQuestions,
            totalAvailablePyqs = totalPyqs,
            generatedAt = System.currentTimeMillis()
        )
    }

    /**
     * Phase 4D: Computes Chemistry Student Learning Intelligence with Physical, Inorganic, and Organic sub-disciplines.
     */
    suspend fun computeChemistryProgress(
        studentId: String = "default_learner"
    ): ChemistryOverallReadiness = withContext(Dispatchers.IO) {
        val allConcepts = db.conceptDao().getAllConceptsSync().filter { it.chapterId.contains("chem", ignoreCase = true) && !it.chapterId.contains("chemical_coord", ignoreCase = true) }
        val conceptStates = db.learnerConceptStateDao().getAllConceptStatesSync(studentId).associateBy { it.conceptId }
        val activeDiagnoses = db.mistakeDiagnosisDao().getUnresolvedDiagnosesSync(studentId).filter { it.conceptId.contains("chem", ignoreCase = true) && !it.conceptId.contains("chemical_coord", ignoreCase = true) }
        val allAttempts = db.learnerDao().getAllAttemptsSync(studentId).filter { it.conceptId.contains("chem", ignoreCase = true) && !it.conceptId.contains("chemical_coord", ignoreCase = true) }

        fun evaluateSubDiscipline(subDiscipline: ChemistrySubDiscipline): ChemistrySubDisciplineProgress {
            val subConcepts = allConcepts.filter { ChemistrySubDiscipline.fromChapterId(it.chapterId) == subDiscipline }
            val total = subConcepts.size
            if (total == 0) return ChemistrySubDisciplineProgress(subDiscipline = subDiscipline)

            val states = subConcepts.mapNotNull { conceptStates[it.id] }
            val studied = states.count { it.learningAttempts > 0 }
            val mastered = states.count { it.masteryScore >= 80.0 || it.state.equals("MASTERED", ignoreCase = true) }
            val avgMastery = if (subConcepts.isNotEmpty()) {
                subConcepts.sumOf { conceptStates[it.id]?.masteryScore ?: 0.0 } / subConcepts.size.toDouble()
            } else 0.0

            val subConceptIds = subConcepts.map { it.id }.toSet()
            val subAttempts = allAttempts.filter { subConceptIds.contains(it.conceptId) }
            val accuracy = if (subAttempts.isNotEmpty()) {
                (subAttempts.count { it.isCorrect }.toDouble() / subAttempts.size.toDouble()) * 100.0
            } else 0.0

            val subDiags = activeDiagnoses.filter { subConceptIds.contains(it.conceptId) }
            val topCauses = subDiags.groupBy { it.rootCause }.entries.sortedByDescending { it.value.size }.map { it.key }.take(3)

            return ChemistrySubDisciplineProgress(
                subDiscipline = subDiscipline,
                totalConcepts = total,
                studiedConcepts = studied,
                masteredConcepts = mastered,
                accuracyPct = (accuracy * 10.0).roundToInt() / 10.0,
                avgMasteryScore = (avgMastery * 10.0).roundToInt() / 10.0,
                activeMistakesCount = subDiags.size,
                topMistakeRootCauses = topCauses,
                prerequisiteReadinessPct = 100.0,
                revisionStatus = if (subDiags.isNotEmpty()) "Mistakes Pending" else if (mastered > 0) "Up to Date" else "Not Started"
            )
        }

        val physicalProgress = evaluateSubDiscipline(ChemistrySubDiscipline.PHYSICAL)
        val inorganicProgress = evaluateSubDiscipline(ChemistrySubDiscipline.INORGANIC)
        val organicProgress = evaluateSubDiscipline(ChemistrySubDiscipline.ORGANIC)

        val totalChemConcepts = allConcepts.size.coerceAtLeast(1)
        val totalMastered = physicalProgress.masteredConcepts + inorganicProgress.masteredConcepts + organicProgress.masteredConcepts
        val overallReadiness = ((physicalProgress.avgMasteryScore * 0.45 + inorganicProgress.avgMasteryScore * 0.25 + organicProgress.avgMasteryScore * 0.30) * 10.0).roundToInt() / 10.0
        
        // Chemistry is 180 marks in NEET (45 questions * 4 marks)
        val projectedMarks = ((overallReadiness / 100.0) * 180.0).roundToInt()
        val projectedJeePercentile = (((overallReadiness / 100.0) * 99.0 + 1.0) * 10.0).roundToInt() / 10.0

        ChemistryOverallReadiness(
            overallReadinessPct = overallReadiness,
            projectedChemistryNeetMarks = projectedMarks,
            projectedJeeMainPercentile = projectedJeePercentile,
            physicalProgress = physicalProgress,
            inorganicProgress = inorganicProgress,
            organicProgress = organicProgress,
            combinedNeetProjectedScore = 360 + projectedMarks, // Default baseline combined
            neetPathwayReadiness = overallReadiness,
            jeeMainPathwayReadiness = (overallReadiness * 0.95 * 10.0).roundToInt() / 10.0,
            jeeAdvancedInsightExposureCount = 15,
            unresolvedMistakesCount = activeDiagnoses.size,
            confidenceCalibrationPct = 85.0,
            totalAvailableFormulas = ChemistryFormulaCatalog.FORMULAS.size,
            calculatedAt = System.currentTimeMillis()
        )
    }

    /**
     * Phase 5E: Computes Physics Student Learning Intelligence across all Physics sub-disciplines,
     * mistake patterns, sample-size confidence, and deterministic next best action.
     */
    suspend fun computePhysicsProgress(
        studentId: String = "default_learner"
    ): PhysicsOverallReadiness = withContext(Dispatchers.IO) {
        val authoredConcepts = PhysicsBatch1SeedData.getAllConcepts() + PhysicsBatch2SeedData.getAllConcepts() + PhysicsBatch3SeedData.getAllConcepts()
        val dbConcepts = db.conceptDao().getAllConceptsSync().filter { it.chapterId.contains("phys", ignoreCase = true) || it.id.startsWith("c_phys_") }
        val allConcepts = (dbConcepts + authoredConcepts).distinctBy { it.id }
        val conceptIds = allConcepts.map { it.id }.toSet()

        val conceptStates = db.learnerConceptStateDao().getAllConceptStatesSync(studentId)
            .filter { conceptIds.contains(it.conceptId) }
            .associateBy { it.conceptId }
        val allDiagnoses = db.mistakeDiagnosisDao().getAllDiagnosesSync(studentId)
            .filter { conceptIds.contains(it.conceptId) }
        val activeDiagnoses = allDiagnoses.filter { it.recoveryStatus != "RESOLVED" }
        val allAttempts = db.learnerDao().getAllAttemptsSync(studentId)
            .filter { conceptIds.contains(it.conceptId) }
        val retentionStates = db.retentionStateDao().getAllRetentionStatesSync(studentId)
            .filter { conceptIds.contains(it.conceptId) }
        val pastResults = db.assessmentDao().getAllResultsForStudentSync(studentId)
            .filter { it.subjectId.contains("phys", ignoreCase = true) || it.subjectId == "PHYSICS" }

        val totalConcepts = allConcepts.size.coerceAtLeast(1)
        val now = System.currentTimeMillis()
        val overdueRevisions = retentionStates.count { it.nextScheduledRecall < now }

        // Evaluate each Physics Sub-Discipline
        fun evaluateSubDiscipline(subDiscipline: PhysicsSubDiscipline): PhysicsSubDisciplineProgress {
            val subConcepts = allConcepts.filter { PhysicsSubDiscipline.fromChapterId(it.chapterId) == subDiscipline }
            val total = subConcepts.size
            if (total == 0) return PhysicsSubDisciplineProgress(subDiscipline = subDiscipline)

            val states = subConcepts.mapNotNull { conceptStates[it.id] }
            val studied = states.count { it.learningAttempts > 0 }
            val mastered = states.count { it.masteryScore >= 80.0 || it.state.equals("MASTERED", ignoreCase = true) }
            val avgMastery = if (subConcepts.isNotEmpty()) {
                subConcepts.sumOf { conceptStates[it.id]?.masteryScore ?: 0.0 } / subConcepts.size.toDouble()
            } else 0.0

            val subConceptIds = subConcepts.map { it.id }.toSet()
            val subAttempts = allAttempts.filter { subConceptIds.contains(it.conceptId) }
            val accuracy = if (subAttempts.isNotEmpty()) {
                (subAttempts.count { it.isCorrect }.toDouble() / subAttempts.size.toDouble()) * 100.0
            } else 0.0

            val subDiags = activeDiagnoses.filter { subConceptIds.contains(it.conceptId) }
            val topCauses = subDiags.groupBy { it.rootCause }
                .entries.sortedByDescending { it.value.size }
                .map { it.key }.take(3)

            return PhysicsSubDisciplineProgress(
                subDiscipline = subDiscipline,
                totalConcepts = total,
                studiedConcepts = studied,
                masteredConcepts = mastered,
                accuracyPct = (accuracy * 10.0).roundToInt() / 10.0,
                avgMasteryScore = (avgMastery * 10.0).roundToInt() / 10.0,
                activeMistakesCount = subDiags.size,
                topMistakeRootCauses = topCauses,
                prerequisiteReadinessPct = 100.0,
                revisionStatus = if (subDiags.isNotEmpty()) "Mistakes Pending" else if (mastered > 0) "Up to Date" else "Not Started"
            )
        }

        val subDisciplineProgresses = PhysicsSubDiscipline.values().map { evaluateSubDiscipline(it) }

        // Mistake Pattern Analysis
        val calcSlips = allDiagnoses.count { it.rootCause.contains("CALCULATION", ignoreCase = true) }
        val signErrors = allDiagnoses.count { it.rootCause.contains("SIGN", ignoreCase = true) || it.rootCause.contains("DIRECTION", ignoreCase = true) }
        val unitErrors = allDiagnoses.count { it.rootCause.contains("UNIT", ignoreCase = true) || it.rootCause.contains("DIMENSION", ignoreCase = true) }
        val formulaErrors = allDiagnoses.count { it.rootCause.contains("FORMULA", ignoreCase = true) }
        val graphErrors = allDiagnoses.count { it.rootCause.contains("GRAPH", ignoreCase = true) || it.rootCause.contains("DIAGRAM", ignoreCase = true) }
        val conceptualGaps = allDiagnoses.count { it.rootCause.contains("CONCEPT", ignoreCase = true) || it.rootCause.contains("FACT", ignoreCase = true) }
        val resolvedCount = allDiagnoses.count { it.recoveryStatus == "RESOLVED" }
        val recoverySuccessRatePct = if (allDiagnoses.isNotEmpty()) {
            ((resolvedCount.toDouble() / allDiagnoses.size.toDouble()) * 1000.0).roundToInt() / 10.0
        } else 0.0

        val topWeaknesses = activeDiagnoses
            .map { PhysicsWeaknessType.fromRootCause(it.rootCause) }
            .groupBy { it }
            .entries.sortedByDescending { it.value.size }
            .map { it.key }

        val mistakePattern = PhysicsMistakePatternAnalysis(
            totalMistakes = allDiagnoses.size,
            unresolvedMistakes = activeDiagnoses.size,
            calculationSlipsCount = calcSlips,
            signDirectionErrorsCount = signErrors,
            unitConversionErrorsCount = unitErrors,
            formulaErrorsCount = formulaErrors,
            graphDiagramErrorsCount = graphErrors,
            conceptualGapsCount = conceptualGaps,
            hasSystemicSignErrorPattern = signErrors >= 2,
            hasSystemicUnitErrorPattern = unitErrors >= 2,
            hasSystemicCalculationErrorPattern = calcSlips >= 3,
            recoverySuccessRatePct = recoverySuccessRatePct,
            topDetectedWeaknesses = topWeaknesses
        )

        val studiedConcepts = conceptStates.values.count { it.learningAttempts > 0 }
        val masteredConcepts = conceptStates.values.count { it.masteryScore >= 80.0 || it.state.equals("MASTERED", ignoreCase = true) }
        val weakConcepts = conceptStates.values.count { it.learningAttempts >= 3 && (it.masteryScore < 50.0 || it.state.equals("WEAK", ignoreCase = true)) }
        val learningConcepts = (studiedConcepts - masteredConcepts - weakConcepts).coerceAtLeast(0)

        val questionsAttempted = allAttempts.size
        val accuracyPct = if (questionsAttempted > 0) {
            ((allAttempts.count { it.isCorrect }.toDouble() / questionsAttempted.toDouble()) * 1000.0).roundToInt() / 10.0
        } else 0.0

        val avgAssessmentPct = if (pastResults.isNotEmpty()) {
            ((pastResults.map { it.percentage }.average()) * 10.0).roundToInt() / 10.0
        } else 0.0

        val sampleConfidence = SampleSizeConfidence.fromAttemptCount(questionsAttempted)
        val isDataSufficient = questionsAttempted >= 5 || pastResults.isNotEmpty() || studiedConcepts >= 3

        val hasActivity = questionsAttempted > 0 || pastResults.isNotEmpty() || studiedConcepts > 0 || allDiagnoses.isNotEmpty()

        if (!hasActivity) {
            return@withContext PhysicsOverallReadiness(
                overallReadinessPct = 0.0,
                projectedPhysicsNeetMarks = 0,
                totalConcepts = totalConcepts,
                studiedConcepts = 0,
                masteredConcepts = 0,
                learningConcepts = 0,
                weakConcepts = 0,
                questionsAttempted = 0,
                accuracyPct = 0.0,
                testsCompleted = 0,
                avgAssessmentPct = 0.0,
                activeMistakesCount = 0,
                overdueRevisionsCount = 0,
                topMistakeRootCauses = emptyList(),
                topWeaknessTypes = emptyList(),
                recommendedNextAction = PhysicsRecommendedAction.TAKE_DIAGNOSTIC,
                recommendedActionReason = "Physics not yet assessed. Start diagnostic test to calibrate baseline.",
                recommendedActionTargetId = "test_phys_units_measurements_mastery",
                sampleSizeConfidence = SampleSizeConfidence.NO_DATA,
                isDataSufficient = false,
                performanceLabel = "Physics not yet assessed.",
                mistakePatternAnalysis = mistakePattern,
                subDisciplineProgresses = subDisciplineProgresses,
                calculatedAt = now
            )
        }

        // Weighted readiness across sub-disciplines, scaling by sample size
        val mechanicsProgress = subDisciplineProgresses.firstOrNull { it.subDiscipline == PhysicsSubDiscipline.MECHANICS }
        val mechanicsAvgMastery = mechanicsProgress?.avgMasteryScore ?: 0.0
        val syllabusCoveragePct = (studiedConcepts.toDouble() / totalConcepts.toDouble()) * 100.0

        val sampleScale = when (sampleConfidence) {
            SampleSizeConfidence.NO_DATA -> 0.0
            SampleSizeConfidence.LOW_SAMPLE -> 0.40
            SampleSizeConfidence.DEVELOPING -> 0.70
            SampleSizeConfidence.ESTABLISHED -> 1.00
        }

        val rawReadiness = (syllabusCoveragePct * 0.30 + mechanicsAvgMastery * 0.45 + accuracyPct * 0.25)
        val overallReadinessPct = (((rawReadiness * sampleScale).coerceIn(0.0, 100.0)) * 10.0).roundToInt() / 10.0
        val projectedPhysicsNeetMarks = ((overallReadinessPct / 100.0) * 180.0).roundToInt()

        // Deterministic Next Best Action selection
        val topRootCauses = activeDiagnoses.groupBy { it.rootCause }
            .entries.sortedByDescending { it.value.size }
            .map { it.key }

        val (nextAction, nextActionReason, nextActionTargetId) = when {
            activeDiagnoses.size >= 2 -> {
                val formulaWeakness = topWeaknesses.firstOrNull {
                    it == PhysicsWeaknessType.FORMULA_RECALL_WEAKNESS || it == PhysicsWeaknessType.FORMULA_APPLICATION_WEAKNESS
                }
                val primaryWeakness = if (formulaWeakness != null && (calcSlips == 0 && signErrors == 0 && unitErrors == 0 && graphErrors == 0)) {
                    formulaWeakness
                } else {
                    topWeaknesses.firstOrNull() ?: PhysicsWeaknessType.CONCEPTUAL_WEAKNESS
                }
                when (primaryWeakness) {
                    PhysicsWeaknessType.FORMULA_RECALL_WEAKNESS,
                    PhysicsWeaknessType.FORMULA_APPLICATION_WEAKNESS -> Triple(
                        PhysicsRecommendedAction.REVISE_FORMULA,
                        "Multiple formula recall or application deficits detected in mistake book. Review formula definitions and boundary conditions.",
                        activeDiagnoses.first().conceptId
                    )
                    PhysicsWeaknessType.CALCULATION_WEAKNESS -> Triple(
                        PhysicsRecommendedAction.PRACTICE_NUMERICALS,
                        "Arithmetic or calculation slips detected in mistake book. Drill numerical problems step-by-step.",
                        activeDiagnoses.first().conceptId
                    )
                    PhysicsWeaknessType.UNIT_WEAKNESS, PhysicsWeaknessType.DIMENSION_WEAKNESS -> Triple(
                        PhysicsRecommendedAction.PRACTICE_UNITS,
                        "Unit conversion or dimensional mismatch detected in mistake book. Drill dimensional consistency.",
                        activeDiagnoses.first().conceptId
                    )
                    PhysicsWeaknessType.GRAPH_INTERPRETATION_WEAKNESS -> Triple(
                        PhysicsRecommendedAction.PRACTICE_GRAPHS,
                        "Graph slope or area misinterpretation detected in mistake book. Drill motion and energy curves.",
                        activeDiagnoses.first().conceptId
                    )
                    PhysicsWeaknessType.DIAGRAM_INTERPRETATION_WEAKNESS,
                    PhysicsWeaknessType.SIGN_DIRECTION_WEAKNESS -> Triple(
                        PhysicsRecommendedAction.PRACTICE_DIAGRAMS,
                        "Free-body, vector orientation, or sign convention slips detected in mistake book. Practice free-body diagrams and coordinate conventions.",
                        activeDiagnoses.first().conceptId
                    )
                    else -> Triple(
                        PhysicsRecommendedAction.REVIEW_MISTAKES,
                        "You have ${activeDiagnoses.size} active Physics mistake(s). Resolve diagnosed errors to prevent recurring slips.",
                        activeDiagnoses.first().conceptId
                    )
                }
            }
            weakConcepts > 0 -> {
                val weakConcept = conceptStates.values.firstOrNull { it.learningAttempts >= 3 && (it.masteryScore < 50.0 || it.state.equals("WEAK", ignoreCase = true)) }
                val weakConceptId = weakConcept?.conceptId ?: allConcepts.first().id
                val weakPrereq = prerequisiteService.findEarliestWeakPrerequisite(weakConceptId, studentId)
                if (weakPrereq != null) {
                    Triple(
                        PhysicsRecommendedAction.REVIEW_PREREQUISITE,
                        "Foundational prerequisite '${weakPrereq.name}' is unmastered. Repair prerequisite before proceeding.",
                        weakPrereq.id
                    )
                } else {
                    Triple(
                        PhysicsRecommendedAction.STUDY_CONCEPT,
                        "Weak concept identified. Study NCERT foundation note and worked examples.",
                        weakConceptId
                    )
                }
            }
            overdueRevisions > 0 -> {
                val overdue = retentionStates.first { it.nextScheduledRecall < now }
                Triple(
                    PhysicsRecommendedAction.SPACED_REVISION,
                    "Memory decay alert: $overdueRevisions concept(s) due for scheduled spaced retrieval practice.",
                    overdue.conceptId
                )
            }
            questionsAttempted >= 10 && pastResults.isEmpty() -> {
                Triple(
                    PhysicsRecommendedAction.TAKE_DIAGNOSTIC,
                    "Sufficient practice completed. Benchmark current proficiency with Grand Mechanics Assessment.",
                    "test_phys_batch1_grand_mechanics_assessment"
                )
            }
            else -> {
                val nextConcept = allConcepts.find { conceptStates[it.id] == null || conceptStates[it.id]?.learningAttempts == 0 }
                    ?: allConcepts.first()
                Triple(
                    PhysicsRecommendedAction.PRACTICE_CONCEPT,
                    "Reinforce concept understanding with targeted questions.",
                    nextConcept.id
                )
            }
        }

        val performanceLabel = if (isDataSufficient) {
            "Estimated Physics performance ($projectedPhysicsNeetMarks / 180)"
        } else {
            "Calibrating Physics performance (${questionsAttempted} attempts)"
        }

        PhysicsOverallReadiness(
            overallReadinessPct = overallReadinessPct,
            projectedPhysicsNeetMarks = projectedPhysicsNeetMarks,
            totalConcepts = totalConcepts,
            studiedConcepts = studiedConcepts,
            masteredConcepts = masteredConcepts,
            learningConcepts = learningConcepts,
            weakConcepts = weakConcepts,
            questionsAttempted = questionsAttempted,
            accuracyPct = accuracyPct,
            testsCompleted = pastResults.size,
            avgAssessmentPct = avgAssessmentPct,
            activeMistakesCount = activeDiagnoses.size,
            overdueRevisionsCount = overdueRevisions,
            topMistakeRootCauses = topRootCauses.take(3),
            topWeaknessTypes = topWeaknesses.take(3),
            recommendedNextAction = nextAction,
            recommendedActionReason = nextActionReason,
            recommendedActionTargetId = nextActionTargetId,
            sampleSizeConfidence = sampleConfidence,
            isDataSufficient = isDataSufficient,
            performanceLabel = performanceLabel,
            mistakePatternAnalysis = mistakePattern,
            subDisciplineProgresses = subDisciplineProgresses,
            calculatedAt = now
        )
    }

    /**
     * Phase 5E Future Blueprint: Computes preview for full NEET 720 score
     * (Biology 360 + Chemistry 180 + Physics 180 = 720 marks) without affecting production 540 ceiling.
     */
    suspend fun computeArchitecturalNeet720Readiness(
        studentId: String = "default_learner"
    ): UnifiedCombinedReadinessPreview720 = withContext(Dispatchers.IO) {
        val bioSnapshot = computeProgressSnapshot(studentId)
        val chemProgress = computeChemistryProgress(studentId)
        val physProgress = computePhysicsProgress(studentId)

        val bioMarks = bioSnapshot.projectedBiologyScore.coerceIn(0, 360)
        val chemMarks = chemProgress.projectedChemistryNeetMarks.coerceIn(0, 180)
        val physMarks = physProgress.projectedPhysicsNeetMarks.coerceIn(0, 180)
        val totalScore = bioMarks + chemMarks + physMarks
        val readinessPct = (((totalScore.toDouble() / 720.0) * 100.0 * 10.0).roundToInt()) / 10.0

        UnifiedCombinedReadinessPreview720(
            biologyMarks = bioMarks,
            chemistryMarks = chemMarks,
            physicsMarks = physMarks,
            totalProjectedScore = totalScore,
            maxPossibleMarks = 720,
            readinessPct = readinessPct
        )
    }

    /**
     * Phase 4D: Computes Combined Multi-Subject NEET Progress (Biology 360 + Chemistry 180 = 540 marks).
     */
    suspend fun computeCombinedNeetReadiness(
        studentId: String = "default_learner"
    ): Pair<StudentProgressSnapshot, ChemistryOverallReadiness> = withContext(Dispatchers.IO) {
        val bioSnapshot = computeProgressSnapshot(studentId)
        val chemProgress = computeChemistryProgress(studentId)
        val combinedScore = bioSnapshot.projectedBiologyScore + chemProgress.projectedChemistryNeetMarks
        val updatedChem = chemProgress.copy(combinedNeetProjectedScore = combinedScore)
        Pair(bioSnapshot, updatedChem)
    }

    private data class Tuple5<A, B, C, D, E>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D,
        val fifth: E
    )
}
