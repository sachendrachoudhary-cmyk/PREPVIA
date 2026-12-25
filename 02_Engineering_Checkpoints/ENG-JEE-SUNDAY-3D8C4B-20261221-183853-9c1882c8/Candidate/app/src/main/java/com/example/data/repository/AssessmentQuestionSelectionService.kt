package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.AssessmentSelectionMode
import com.example.data.model.QuestionEntity
import com.example.data.model.SubjectType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Phase 3D.1 / 3D.2 / 5D â€” Authoritative Subject-Agnostic Question Selection Engine
 *
 * Supports deterministic, adaptive, PYQ, and mistake-recovery selection:
 * - Zero question duplication within any test.
 * - Strict grounding in verified question metadata, NCERT curriculum, and PYQ provenance.
 * - Honest question count handling when available verified questions are fewer than requested.
 * - Multi-criteria filtering: Subject, Chapter, Concept, Difficulty, Source, Exam Year, Attempt status.
 */
class AssessmentQuestionSelectionService(
    private val db: AppDatabase,
    private val adaptiveQuestionSelectionService: AdaptiveQuestionSelectionService? = null
) {

    // Explicit synthetic preview; existing student selection is unchanged.
    internal suspend fun previewSyllabusAssessment(scope: com.example.data.ace.AceExamScope, requested: Int, subject: String? = null) =
        com.example.data.ace.AceStagingAssessmentCoverage(db).preview(scope, requested, subject)

    /**
     * Accurately counts how many unique verified questions match the target configuration.
     */
    suspend fun getAvailableQuestionsCount(
        selectionMode: AssessmentSelectionMode,
        subjectId: String = "BIOLOGY",
        chapterId: String? = null,
        conceptId: String? = null,
        difficulty: String? = null,
        examYear: String? = null,
        questionSource: String? = null,
        attemptStatus: String? = null,
        studentId: String = "default_learner",
        chapterIds: Set<String>? = null,
        requireCompleteQuestions: Boolean = false
    ): Int = withContext(Dispatchers.IO) {
        if (chapterIds != null && chapterIds.isEmpty()) return@withContext 0
        val matchingQuestions = queryFilteredQuestions(
            selectionMode = selectionMode,
            subjectId = subjectId,
            chapterId = chapterId,
            conceptId = conceptId,
            difficulty = difficulty,
            examYear = examYear,
            questionSource = questionSource,
            attemptStatus = attemptStatus,
            studentId = studentId,
            chapterIds = chapterIds
        )
        if (requireCompleteQuestions) completeQuestions(matchingQuestions).size else matchingQuestions.size
    }

    /**
     * Selects unique questions matching criteria up to targetCount (without duplication).
     */
    suspend fun selectQuestions(
        selectionMode: AssessmentSelectionMode,
        subjectId: String = "BIOLOGY",
        chapterId: String? = null,
        chapterIds: Set<String>? = null,
        conceptId: String? = null,
        difficulty: String? = null,
        examYear: String? = null,
        questionSource: String? = null,
        attemptStatus: String? = null,
        targetCount: Int = 15,
        studentId: String = "default_learner",
        fixedQuestionIds: List<String> = emptyList(),
        rotateForLearner: Boolean = false
    ): List<QuestionEntity> = withContext(Dispatchers.IO) {
        if (targetCount <= 0) return@withContext emptyList()
        if (chapterIds != null && chapterIds.isEmpty()) return@withContext emptyList()
        if (selectionMode == AssessmentSelectionMode.FIXED && fixedQuestionIds.isEmpty()) {
            return@withContext emptyList()
        }

        val pool = queryFilteredQuestions(
            selectionMode = selectionMode,
            subjectId = subjectId,
            chapterId = chapterId,
            chapterIds = chapterIds,
            conceptId = conceptId,
            difficulty = difficulty,
            examYear = examYear,
            questionSource = questionSource,
            attemptStatus = attemptStatus,
            studentId = studentId
        )

        if (selectionMode == AssessmentSelectionMode.FIXED) {
            val eligibleById = pool.associateBy { it.id }
            return@withContext fixedQuestionIds.asSequence()
                .distinct()
                .mapNotNull(eligibleById::get)
                .take(targetCount)
                .toList()
        }

        if (rotateForLearner && pool.isNotEmpty()) {
            val conceptChapters = db.conceptDao().getAllConceptsSync().associate { it.id to it.chapterId }
            val exposure = db.assessmentDao().getCompletedQuestionExposure(studentId)
                .associate { it.questionId to it.lastShownAt }
            val byId = pool.associateBy { it.id }
            val eligible = completeQuestions(pool).mapNotNull { question ->
                val chapter = conceptChapters[question.conceptId] ?: return@mapNotNull null
                AssessmentRotationItem(question.id, chapter, question.conceptId)
            }
            return@withContext AssessmentCoverageRotation.select(eligible, exposure, targetCount)
                .mapNotNull(byId::get)
        }

        // Multi-chapter assessments take questions round-robin so the first chapter in
        // the database cannot consume the entire requested count.
        val selectedSet = mutableSetOf<String>()
        val result = mutableListOf<QuestionEntity>()
        if (chapterIds != null) {
            val conceptChapterIds = db.conceptDao().getAllConceptsSync().associate { it.id to it.chapterId }
            val byChapter = pool.groupBy { conceptChapterIds[it.conceptId] }
            val orderedChapterIds = chapterIds.toList()
            var round = 0
            while (result.size < targetCount) {
                var addedInRound = false
                for (chapter in orderedChapterIds) {
                    val question = byChapter[chapter]?.getOrNull(round) ?: continue
                    if (selectedSet.add(question.id)) {
                        result.add(question)
                        addedInRound = true
                        if (result.size >= targetCount) break
                    }
                }
                if (!addedInRound) break
                round++
            }
        } else {
            for (q in pool) {
                if (selectedSet.add(q.id)) {
                    result.add(q)
                    if (result.size >= targetCount) break
                }
            }
        }

        return@withContext result
    }

    private suspend fun completeQuestions(pool: List<QuestionEntity>): List<QuestionEntity> {
        if (pool.isEmpty()) return emptyList()
        val options = db.questionOptionDao().getAllOptionsSync().groupBy { it.questionId }
        return pool.filter { question ->
            val choices = options[question.id].orEmpty()
            AceStudentMcqPool.valid(question, choices)
        }
    }

    /**
     * Queries database to assemble candidate question pool strictly following selection mode & filters.
     */
    private suspend fun queryFilteredQuestions(
        selectionMode: AssessmentSelectionMode,
        subjectId: String = "BIOLOGY",
        chapterId: String?,
        chapterIds: Set<String>? = null,
        conceptId: String?,
        difficulty: String?,
        examYear: String?,
        questionSource: String?,
        attemptStatus: String?,
        studentId: String
    ): List<QuestionEntity> {
        val allQuestions = AceStudentMcqPool.eligible(db).filter { it.id != "q_phys_num_spec_01" }
        val allConcepts = db.conceptDao().getAllConceptsSync().associateBy { it.id }
        val allChapters = db.chapterDao().getAllChaptersSync().associateBy { it.id }
        val pyqMappings = db.pyqMappingDao().getAllMappingsSync().filter { it.isVerified }
        val pyqQuestionIds = pyqMappings.map { it.questionId }.toSet()
        val pyqByQuestionId = pyqMappings.associateBy { it.questionId }
        // Filter allQuestions by subjectId if not ALL or COMBINED
        val targetSubject = SubjectType.fromId(subjectId)
        val subjectQuestions = if (subjectId.equals("ALL", ignoreCase = true) || targetSubject == SubjectType.COMBINED) {
            allQuestions
        } else {
            allQuestions.filter { q ->
                val concept = allConcepts[q.conceptId]
                val chap = if (concept != null) allChapters[concept.chapterId] else null
                if (chap != null) {
                    SubjectType.fromId(chap.subjectId) == targetSubject
                } else {
                    val idToCheck = (q.conceptId + "_" + q.id).lowercase()
                    when (targetSubject) {
                        SubjectType.PHYSICS -> idToCheck.contains("phys")
                        SubjectType.CHEMISTRY -> idToCheck.contains("chem")
                        SubjectType.BIOLOGY -> !idToCheck.contains("phys") && !idToCheck.contains("chem")
                        else -> true
                    }
                }
            }
        }

        val scopedSubjectQuestions = if (chapterIds == null) {
            subjectQuestions
        } else if (chapterIds.isEmpty()) {
            emptyList()
        } else {
            subjectQuestions.filter { question ->
                allConcepts[question.conceptId]?.chapterId?.let { it in chapterIds } == true
            }
        }

        val candidateList = mutableListOf<QuestionEntity>()

        when (selectionMode) {
            AssessmentSelectionMode.CURRICULUM -> {
                val base = if (!conceptId.isNullOrBlank()) {
                    scopedSubjectQuestions.filter { it.conceptId == conceptId }
                } else if (!chapterId.isNullOrBlank()) {
                    val chapterConceptIds = allConcepts.values.filter { it.chapterId == chapterId }.map { it.id }.toSet()
                    scopedSubjectQuestions.filter { it.conceptId in chapterConceptIds }
                } else {
                    scopedSubjectQuestions
                }
                candidateList.addAll(base)
            }

            AssessmentSelectionMode.PYQ -> {
                val pyqCandidates = scopedSubjectQuestions.filter { it.id in pyqQuestionIds }
                val filtered = if (!conceptId.isNullOrBlank()) {
                    pyqCandidates.filter { it.conceptId == conceptId }
                } else if (!chapterId.isNullOrBlank()) {
                    val chapterConceptIds = allConcepts.values.filter { it.chapterId == chapterId }.map { it.id }.toSet()
                    pyqCandidates.filter { it.conceptId in chapterConceptIds }
                } else {
                    pyqCandidates
                }
                candidateList.addAll(filtered)
            }

            AssessmentSelectionMode.MISTAKE_BASED -> {
                val unresolvedMistakes = db.mistakeBookDao().getUnresolvedMistakesSync(studentId)
                val mistakeQIds = unresolvedMistakes.map { it.questionId }.toSet()
                val mistakeQuestions = scopedSubjectQuestions.filter { it.id in mistakeQIds }
                candidateList.addAll(mistakeQuestions)

                // If fewer questions in mistakes, add questions from weak concepts (<60% mastery)
                val conceptStates = db.learnerConceptStateDao().getAllConceptStatesSync(studentId)
                val weakConceptIds = conceptStates.filter { it.masteryScore < 60.0 }.map { it.conceptId }.toSet()
                val weakQuestions = scopedSubjectQuestions.filter { it.conceptId in weakConceptIds && it.id !in mistakeQIds }
                candidateList.addAll(weakQuestions)
            }

            AssessmentSelectionMode.ADAPTIVE -> {
                if (adaptiveQuestionSelectionService != null) {
                    val priorities = adaptiveQuestionSelectionService.calculateConceptPriorities(studentId)
                    for (p in priorities) {
                        val cQuestions = scopedSubjectQuestions.filter { it.conceptId == p.conceptId }
                        candidateList.addAll(cQuestions)
                    }
                }
                // Fallback to subject questions if adaptive returns few
                for (q in scopedSubjectQuestions) {
                    if (q !in candidateList) {
                        candidateList.add(q)
                    }
                }
            }

            AssessmentSelectionMode.MIXED -> {
                // Interleave PYQ (approx 40%) and general NCERT curriculum (approx 60%)
                val pyqs = scopedSubjectQuestions.filter { it.id in pyqQuestionIds }
                val nonPyqs = scopedSubjectQuestions.filter { it.id !in pyqQuestionIds }

                val filteredPyqs = if (!chapterId.isNullOrBlank()) {
                    val chapterConceptIds = allConcepts.values.filter { it.chapterId == chapterId }.map { it.id }.toSet()
                    pyqs.filter { it.conceptId in chapterConceptIds }
                } else pyqs

                val filteredNonPyqs = if (!chapterId.isNullOrBlank()) {
                    val chapterConceptIds = allConcepts.values.filter { it.chapterId == chapterId }.map { it.id }.toSet()
                    nonPyqs.filter { it.conceptId in chapterConceptIds }
                } else nonPyqs

                val maxLen = maxOf(filteredPyqs.size, filteredNonPyqs.size)
                for (i in 0 until maxLen) {
                    if (i < filteredPyqs.size) candidateList.add(filteredPyqs[i])
                    if (i < filteredNonPyqs.size) candidateList.add(filteredNonPyqs[i])
                }
            }

            AssessmentSelectionMode.FIXED -> {
                // FIXED mode controls ordering only. Every supplied ID must still satisfy
                // all requested chapter and concept scopes, including their intersection.
                candidateList.addAll(
                    scopedSubjectQuestions.filter { question ->
                        (conceptId.isNullOrBlank() || question.conceptId == conceptId) &&
                            (chapterId.isNullOrBlank() || allConcepts[question.conceptId]?.chapterId == chapterId)
                    }
                )
            }

            else -> {
                candidateList.addAll(scopedSubjectQuestions)
            }
        }

        // Apply Common Filters:
        var filteredStream = candidateList.distinctBy { it.id }

        // 1. Difficulty filter (Easy, Medium, Hard, or ALL)
        if (!difficulty.isNullOrBlank() && !difficulty.equals("ALL", ignoreCase = true)) {
            filteredStream = filteredStream.filter { it.difficulty.equals(difficulty, ignoreCase = true) }
        }

        // 2. Exam Year filter (for PYQ)
        if (!examYear.isNullOrBlank() && !examYear.equals("ALL", ignoreCase = true)) {
            filteredStream = filteredStream.filter { q ->
                val mapping = pyqByQuestionId[q.id]
                mapping != null && (mapping.examYear.toString() == examYear || mapping.examName.contains(examYear, ignoreCase = true))
            }
        }

        // 3. Question Source filter (CORE_NCERT, VERIFIED_PYQ, MIXED, ADAPTIVE)
        if (!questionSource.isNullOrBlank() && !questionSource.equals("ALL", ignoreCase = true)) {
            filteredStream = when (questionSource.uppercase()) {
                "VERIFIED_PYQ", "PYQ" -> filteredStream.filter { it.id in pyqQuestionIds }
                "CORE_NCERT", "NCERT" -> filteredStream.filter { it.id !in pyqQuestionIds }
                else -> filteredStream
            }
        }

        // 4. Attempt status filter (ATTEMPTED, UNATTEMPTED, ALL)
        if (!attemptStatus.isNullOrBlank() && !attemptStatus.equals("ALL", ignoreCase = true)) {
            val attemptedQuestionIds = db.assessmentDao().getAnsweredQuestionIds(studentId).toSet()
            filteredStream = when (attemptStatus.uppercase()) {
                "ATTEMPTED" -> filteredStream.filter { it.id in attemptedQuestionIds }
                "UNATTEMPTED" -> filteredStream.filter { it.id !in attemptedQuestionIds }
                else -> filteredStream
            }
        }

        return filteredStream
    }
}
