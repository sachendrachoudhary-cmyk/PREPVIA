package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.model.AssessmentAttemptEntity
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentQuestionDisplay
import com.example.data.model.AssessmentQuestionEntity
import com.example.data.model.AssessmentResultEntity
import com.example.data.model.AssessmentReviewItem
import com.example.data.model.AssessmentSelectionMode
import com.example.data.model.AssessmentSessionEntity
import com.example.data.model.AssessmentSessionState
import com.example.data.model.AssessmentStatus
import com.example.data.model.ConceptAssessmentMetric
import com.example.data.model.LearnerAttemptEntity
import com.example.data.model.MistakeBookEntity
import com.example.data.model.NumericalQuestionMetadata
import com.example.data.model.QuestionNavStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Phase 3D.1 — Authoritative Assessment Lifecycle & Engine Service
 *
 * Handles creation, session lifecycle, timer calculations, answer persistence,
 * double-submission prevention, and deep integration with:
 * - AdaptiveMasteryService
 * - AdaptiveMistakeDiagnosisService
 * - AdaptiveSpacedRepetitionService
 */
class AssessmentEngineService(
    private val db: AppDatabase,
    private val scoringService: AssessmentScoringService,
    private val questionSelectionService: AssessmentQuestionSelectionService,
    private val masteryService: AdaptiveMasteryService,
    private val mistakeDiagnosisService: AdaptiveMistakeDiagnosisService,
    private val spacedRepetitionService: AdaptiveSpacedRepetitionService,
    private val assessmentIdGenerator: () -> String = { "asmt_${UUID.randomUUID()}" },
    private val sessionIdGenerator: () -> String = { "sess_${UUID.randomUUID()}" }
) {
    private val submissionMutexMap = ConcurrentHashMap<String, Mutex>()

    data class AssessmentEvaluationResult(
        val session: AssessmentSessionEntity,
        val result: AssessmentResultEntity,
        val conceptMetrics: List<ConceptAssessmentMetric>,
        val reviewItems: List<AssessmentReviewItem>
    )

    /**
     * Creates a new assessment definition and associates questions.
     */
    suspend fun createAssessment(
        title: String,
        description: String = "",
        subjectId: String = "BIOLOGY",
        examType: String = "NEET",
        assessmentType: String = "CHAPTER_TEST",
        selectionMode: AssessmentSelectionMode = AssessmentSelectionMode.CURRICULUM,
        chapterId: String? = null,
        topicId: String? = null,
        conceptId: String? = null,
        difficulty: String? = null,
        examYear: String? = null,
        questionSource: String? = null,
        attemptStatus: String? = null,
        durationSeconds: Int = 1800,
        questionCount: Int = 15,
        marksPerQuestion: Int = 4,
        negativeMarks: Int = 1,
        studentId: String = "default_learner",
        fixedQuestionIds: List<String> = emptyList()
    ): AssessmentDefinitionEntity = withContext(Dispatchers.IO) {
        val assessmentId = assessmentIdGenerator()
        val selectedQuestions = questionSelectionService.selectQuestions(
            selectionMode = selectionMode,
            subjectId = subjectId,
            chapterId = chapterId,
            conceptId = conceptId,
            difficulty = difficulty,
            examYear = examYear,
            questionSource = questionSource,
            attemptStatus = attemptStatus,
            targetCount = questionCount,
            studentId = studentId,
            fixedQuestionIds = fixedQuestionIds
        )

        val actualCount = selectedQuestions.size
        val maxMarks = actualCount * marksPerQuestion

        val definition = AssessmentDefinitionEntity(
            id = assessmentId,
            title = title,
            description = description,
            subjectId = subjectId,
            examType = examType,
            assessmentType = assessmentType,
            selectionMode = selectionMode.name,
            chapterId = chapterId,
            topicId = topicId,
            conceptId = conceptId,
            durationSeconds = durationSeconds,
            questionCount = actualCount,
            maximumMarks = maxMarks,
            marksPerQuestion = marksPerQuestion,
            negativeMarks = negativeMarks,
            isPublished = true,
            createdAt = System.currentTimeMillis()
        )

        val questionEntities = selectedQuestions.mapIndexed { index, q ->
            AssessmentQuestionEntity(
                id = UUID.randomUUID().toString(),
                assessmentId = assessmentId,
                questionId = q.id,
                orderIndex = index + 1,
                marks = marksPerQuestion,
                negativeMarks = negativeMarks,
                conceptId = q.conceptId
            )
        }
        db.withTransaction {
            db.assessmentDao().insertAssessment(definition)
            db.assessmentDao().insertAssessmentQuestions(questionEntities)
        }

        return@withContext definition
    }

    /**
     * Starts a new session or resumes an ongoing session.
     * Prevents timer reset on screen rotation, backgrounding, or activity recreation.
     */
    suspend fun startOrResumeSession(
        assessmentId: String,
        studentId: String = "default_learner"
    ): AssessmentSessionState = withContext(Dispatchers.IO) {
        val definition = db.assessmentDao().getAssessmentById(assessmentId)
            ?: throw IllegalArgumentException("Assessment $assessmentId not found")

        // Fail before creating a session or starting its timer if the assessment has no linked questions.
        val linkedQuestions = db.assessmentDao().getQuestionsForAssessment(assessmentId)
        if (linkedQuestions.isEmpty()) {
            throw IllegalStateException(
                "This test has no questions linked yet. Return to the test library and reopen the test after content finishes loading."
            )
        }

        var session = db.withTransaction {
            val latestSession = db.assessmentDao().getLatestSessionForAssessment(assessmentId, studentId)
            if (latestSession == null || latestSession.status == AssessmentStatus.SUBMITTED.name ||
                latestSession.status == AssessmentStatus.AUTO_SUBMITTED.name
            ) {
                val now = System.currentTimeMillis()
                val newSession = AssessmentSessionEntity(
                    id = sessionIdGenerator(),
                    assessmentId = assessmentId,
                    studentId = studentId,
                    startedAt = now,
                    durationSeconds = definition.durationSeconds,
                    expiresAt = now + (definition.durationSeconds * 1000L),
                    status = AssessmentStatus.IN_PROGRESS.name,
                    maximumMarks = definition.maximumMarks
                )
                db.assessmentDao().insertSession(newSession)
                newSession
            } else {
                latestSession
            }
        }
        val now = System.currentTimeMillis()

        // Check if session has expired while in progress
        val remainingSeconds = ((session.expiresAt - now) / 1000L).coerceAtLeast(0L)
        if (session.status == AssessmentStatus.IN_PROGRESS.name && remainingSeconds <= 0L) {
            // Auto submit
            submitAssessment(session.id, isAutoSubmit = true)
            session = db.assessmentDao().getSessionById(session.id) ?: session
        }

        // Load question displays & existing answers
        val assessmentQuestions = linkedQuestions
        val attempts = db.assessmentDao().getAttemptsForSessionSync(session.id)
        val attemptsByQuestionId = attempts.associateBy { it.questionId }

        val allQuestions = db.questionDao().getAllQuestionsSync().associateBy { it.id }
        val allConcepts = db.conceptDao().getAllConceptsSync().associateBy { it.id }
        val pyqMappings = db.pyqMappingDao().getAllMappingsSync().associateBy { it.questionId }

        val questionDisplays = assessmentQuestions.mapIndexed { index, aq ->
            val question = allQuestions[aq.questionId] ?: throw IllegalStateException("Question not found: ${aq.questionId}")
            val options = db.questionOptionDao().getOptionsForQuestionSync(question.id)
            val concept = allConcepts[question.conceptId]
            val attempt = attemptsByQuestionId[question.id]
            val pyq = pyqMappings[question.id]

            val isMarked = attempt?.isMarkedForReview == true
            val hasAnswer = !attempt?.selectedOptionId.isNullOrBlank()

            val navStatus = when {
                hasAnswer && isMarked -> QuestionNavStatus.ANSWERED_AND_MARKED
                hasAnswer -> QuestionNavStatus.ANSWERED
                isMarked -> QuestionNavStatus.MARKED_FOR_REVIEW
                else -> QuestionNavStatus.UNANSWERED
            }

            AssessmentQuestionDisplay(
                question = question,
                options = options,
                pyqMapping = pyq,
                conceptName = concept?.name ?: "",
                orderIndex = index + 1,
                marks = aq.marks,
                negativeMarks = aq.negativeMarks,
                selectedOptionId = attempt?.selectedOptionId,
                isMarkedForReview = isMarked,
                status = navStatus,
                timeSpentSeconds = attempt?.timeSpentSeconds ?: 0,
                confidenceLevel = attempt?.confidenceLevel
            )
        }

        val isFinished = session.status == AssessmentStatus.SUBMITTED.name || session.status == AssessmentStatus.AUTO_SUBMITTED.name
        val result = if (isFinished) db.assessmentDao().getResultForSessionSync(session.id) else null
        val reviewItems = if (isFinished) buildReviewItems(session, questionDisplays) else emptyList()

        return@withContext AssessmentSessionState(
            definition = definition,
            session = session,
            questions = questionDisplays,
            currentQuestionIndex = 0,
            remainingTimeSeconds = remainingSeconds,
            isFinished = isFinished,
            result = result,
            reviewItems = reviewItems
        )
    }

    /**
     * Persists answer immediately in Room database to prevent data loss.
     */
    suspend fun saveAnswer(
        sessionId: String,
        questionId: String,
        selectedOptionId: String?,
        timeSpentSeconds: Int = 0,
        isMarkedForReview: Boolean = false,
        confidenceLevel: Int? = null
    ): AssessmentAttemptEntity = withContext(Dispatchers.IO) {
        val session = db.assessmentDao().getSessionById(sessionId)
            ?: throw IllegalArgumentException("Session $sessionId not found")

        if (session.status != AssessmentStatus.IN_PROGRESS.name) {
            // Assessment is closed, answer edits rejected
            return@withContext db.assessmentDao().getAttempt(sessionId, questionId)
                ?: AssessmentAttemptEntity(sessionId = sessionId, questionId = questionId)
        }

        val question = db.questionDao().getQuestionByIdSync(questionId)
        val conceptId = question?.conceptId ?: ""
        val options = db.questionOptionDao().getOptionsForQuestionSync(questionId)
        val correctOption = options.find { it.isCorrect }
        val isCorrect = selectedOptionId != null && selectedOptionId == correctOption?.id

        val existingAttempt = db.assessmentDao().getAttempt(sessionId, questionId)
        val updatedAttempt = (existingAttempt ?: AssessmentAttemptEntity(
            id = UUID.randomUUID().toString(),
            sessionId = sessionId,
            questionId = questionId,
            conceptId = conceptId
        )).copy(
            selectedOptionId = selectedOptionId,
            isCorrect = isCorrect,
            timeSpentSeconds = (existingAttempt?.timeSpentSeconds ?: 0) + timeSpentSeconds,
            isMarkedForReview = isMarkedForReview,
            confidenceLevel = confidenceLevel ?: existingAttempt?.confidenceLevel,
            answeredAt = System.currentTimeMillis()
        )

        db.assessmentDao().insertOrUpdateAttempt(updatedAttempt)
        return@withContext updatedAttempt
    }

    /**
     * Authoritative Submission and Scoring Engine
     * Prevents double-submission and integrates with Adaptive & Mistake engines.
     */
    suspend fun submitAssessment(
        sessionId: String,
        isAutoSubmit: Boolean = false,
        numericalMetadataMap: Map<String, NumericalQuestionMetadata> = emptyMap()
    ): AssessmentEvaluationResult = withContext(Dispatchers.IO) {
        val mutex = submissionMutexMap.computeIfAbsent(sessionId) { Mutex() }
        mutex.withLock {
            val session = db.assessmentDao().getSessionById(sessionId)
                ?: throw IllegalArgumentException("Session $sessionId not found")

            // Double-submit guard: If already evaluated, return existing result immediately
            if (session.status == AssessmentStatus.SUBMITTED.name || session.status == AssessmentStatus.AUTO_SUBMITTED.name) {
                val existingResult = db.assessmentDao().getResultForSessionSync(sessionId)
                    ?: throw IllegalStateException("Result not found for submitted session $sessionId")
                val assessmentQuestions = db.assessmentDao().getQuestionsForAssessment(session.assessmentId)
                val allQuestions = db.questionDao().getAllQuestionsSync().associateBy { it.id }
                val pyqMappings = db.pyqMappingDao().getAllMappingsSync().associateBy { it.questionId }
                val attempts = db.assessmentDao().getAttemptsForSessionSync(sessionId).associateBy { it.questionId }

                val questionDisplays = assessmentQuestions.mapIndexed { index, aq ->
                    val q = allQuestions[aq.questionId]!!
                    val opts = db.questionOptionDao().getOptionsForQuestionSync(q.id)
                    val attempt = attempts[q.id]
                    AssessmentQuestionDisplay(
                        question = q,
                        options = opts,
                        pyqMapping = pyqMappings[q.id],
                        orderIndex = index + 1,
                        selectedOptionId = attempt?.selectedOptionId,
                        isMarkedForReview = attempt?.isMarkedForReview == true,
                        status = if (attempt?.selectedOptionId != null) QuestionNavStatus.ANSWERED else QuestionNavStatus.UNANSWERED,
                        timeSpentSeconds = attempt?.timeSpentSeconds ?: 0,
                        confidenceLevel = attempt?.confidenceLevel
                    )
                }
                val reviewItems = buildReviewItems(session, questionDisplays)
                val conceptMetrics = parseConceptMetrics(existingResult.conceptBreakdownJson)
                return@withLock AssessmentEvaluationResult(session, existingResult, conceptMetrics, reviewItems)
            }

            val definition = db.assessmentDao().getAssessmentById(session.assessmentId)
                ?: throw IllegalStateException("Definition not found for assessment ${session.assessmentId}")

            val assessmentQuestions = db.assessmentDao().getQuestionsForAssessment(session.assessmentId)
            val attempts = db.assessmentDao().getAttemptsForSessionSync(sessionId)

            val allQuestions = db.questionDao().getAllQuestionsSync().associateBy { it.id }
            val allConcepts = db.conceptDao().getAllConceptsSync().associateBy { it.id }
            val conceptsNameMap = allConcepts.mapValues { it.value.name }

            val optionsMap = mutableMapOf<String, List<com.example.data.model.QuestionOptionEntity>>()
            for (aq in assessmentQuestions) {
                optionsMap[aq.questionId] = db.questionOptionDao().getOptionsForQuestionSync(aq.questionId)
            }

            // 1. Calculate authoritative score
            val scoringOutput = scoringService.evaluateSession(
                sessionId = sessionId,
                definition = definition,
                assessmentQuestions = assessmentQuestions,
                attempts = attempts,
                questionsMap = allQuestions,
                optionsMap = optionsMap,
                conceptsNameMap = conceptsNameMap,
                numericalMetadataMap = numericalMetadataMap
            )

        // 2. Persist updated attempts
        db.assessmentDao().insertAttempts(scoringOutput.evaluatedAttempts)

        val submissionStatus = if (isAutoSubmit) AssessmentStatus.AUTO_SUBMITTED.name else AssessmentStatus.SUBMITTED.name
        val now = System.currentTimeMillis()
        val totalTimeSpent = ((now - session.startedAt) / 1000L).toInt().coerceAtMost(session.durationSeconds)

        // 3. Update Session Record
        val updatedSession = session.copy(
            submittedAt = now,
            score = scoringOutput.rawScore,
            maximumMarks = scoringOutput.maximumMarks,
            correctCount = scoringOutput.correctCount,
            incorrectCount = scoringOutput.incorrectCount,
            unattemptedCount = scoringOutput.unattemptedCount,
            accuracyPct = scoringOutput.accuracyPct,
            percentage = scoringOutput.percentage,
            timeSpentSeconds = totalTimeSpent,
            status = submissionStatus,
            isEvaluated = true
        )
        db.assessmentDao().updateSession(updatedSession)

        // 4. Create and persist AssessmentResultEntity
        val resultEntity = AssessmentResultEntity(
            id = "res_${UUID.randomUUID().toString().take(8)}",
            assessmentId = definition.id,
            sessionId = sessionId,
            studentId = session.studentId,
            assessmentTitle = definition.title,
            subjectId = definition.subjectId,
            examType = definition.examType,
            assessmentType = definition.assessmentType,
            score = scoringOutput.rawScore,
            maximumMarks = scoringOutput.maximumMarks,
            percentage = scoringOutput.percentage,
            correctCount = scoringOutput.correctCount,
            incorrectCount = scoringOutput.incorrectCount,
            unattemptedCount = scoringOutput.unattemptedCount,
            accuracyPct = scoringOutput.accuracyPct,
            timeSpentSeconds = totalTimeSpent,
            completionStatus = submissionStatus,
            evaluatedAt = now,
            weakConcepts = scoringOutput.weakConceptIds,
            conceptBreakdownJson = scoringOutput.conceptBreakdownJson
        )
        db.assessmentDao().insertResult(resultEntity)

        // 5. Integrate with Adaptive Mastery, Mistake Book, and Spaced Repetition
        val conceptIdsAttempted = mutableSetOf<String>()

        for (attempt in scoringOutput.evaluatedAttempts) {
            val q = allQuestions[attempt.questionId] ?: continue
            val conceptId = q.conceptId
            conceptIdsAttempted.add(conceptId)

            // Feed LearnerAttempt for historical metrics
            if (!attempt.selectedOptionId.isNullOrBlank()) {
                val learnerAttempt = LearnerAttemptEntity(
                    studentId = session.studentId,
                    questionId = attempt.questionId,
                    conceptId = conceptId,
                    selectedOptionId = attempt.selectedOptionId,
                    isCorrect = attempt.isCorrect,
                    createdAt = now
                )
                db.learnerDao().insertAttempt(learnerAttempt)
            }

            // If incorrect, log into Mistake Book & diagnose
            if (!attempt.selectedOptionId.isNullOrBlank() && !attempt.isCorrect) {
                val mistake = MistakeBookEntity(
                    id = UUID.randomUUID().toString(),
                    learnerId = session.studentId,
                    questionId = attempt.questionId,
                    conceptId = conceptId,
                    selectedOptionId = attempt.selectedOptionId,
                    attemptedAt = now,
                    isResolved = false,
                    resolvedAt = null
                )
                db.mistakeBookDao().insertMistake(mistake)
                try {
                    mistakeDiagnosisService.diagnoseMistake(
                        questionId = attempt.questionId,
                        conceptId = conceptId,
                        selectedOptionId = attempt.selectedOptionId,
                        studentId = session.studentId,
                        confidenceRating = attempt.confidenceLevel ?: 3
                    )
                } catch (e: Exception) {
                    // Non-fatal diagnosis error
                }
            }

            // Update spaced repetition retention
            val confidenceRating = attempt.confidenceLevel ?: if (attempt.isCorrect) 4 else 2
            try {
                spacedRepetitionService.recordRecallAttempt(
                    conceptId = conceptId,
                    isSuccess = attempt.isCorrect,
                    studentId = session.studentId,
                    confidenceRating = confidenceRating
                )
            } catch (e: Exception) {
                // Non-fatal retention recording
            }
        }

        // 6. Recalculate Mastery for all concepts in this assessment
        for (conceptId in conceptIdsAttempted) {
            try {
                masteryService.calculateMastery2(conceptId, session.studentId)
            } catch (e: Exception) {
                // Non-fatal mastery calculation
            }
        }

        // 7. Build review items
        val pyqMappings = db.pyqMappingDao().getAllMappingsSync().associateBy { it.questionId }
        val questionDisplays = assessmentQuestions.mapIndexed { index, aq ->
            val q = allQuestions[aq.questionId]!!
            val opts = optionsMap[aq.questionId] ?: emptyList()
            val attempt = scoringOutput.evaluatedAttempts.find { it.questionId == aq.questionId }
            AssessmentQuestionDisplay(
                question = q,
                options = opts,
                pyqMapping = pyqMappings[q.id],
                conceptName = conceptsNameMap[q.conceptId] ?: "",
                orderIndex = index + 1,
                selectedOptionId = attempt?.selectedOptionId,
                isMarkedForReview = attempt?.isMarkedForReview == true,
                status = if (attempt?.selectedOptionId != null) QuestionNavStatus.ANSWERED else QuestionNavStatus.UNANSWERED,
                timeSpentSeconds = attempt?.timeSpentSeconds ?: 0,
                confidenceLevel = attempt?.confidenceLevel
            )
        }

            val reviewItems = buildReviewItems(updatedSession, questionDisplays)

            AssessmentEvaluationResult(
                session = updatedSession,
                result = resultEntity,
                conceptMetrics = scoringOutput.conceptMetrics,
                reviewItems = reviewItems
            )
        }
    }

    private suspend fun buildReviewItems(
        session: AssessmentSessionEntity,
        questionDisplays: List<AssessmentQuestionDisplay>
    ): List<AssessmentReviewItem> {
        val attempts = db.assessmentDao().getAttemptsForSessionSync(session.id).associateBy { it.questionId }
        val allEvidence = db.sourceEvidenceDao().getAllEvidenceSync()

        return questionDisplays.map { qd ->
            val attempt = attempts[qd.question.id]
            val correctOption = qd.options.find { it.isCorrect }
            val selectedOption = qd.options.find { it.id == attempt?.selectedOptionId }
            val isCorrect = attempt?.isCorrect == true
            val evidence = allEvidence.find { it.conceptId == qd.question.conceptId }
            val ncertCitation = evidence?.let { "${it.sourceTitle} — ${it.chapter} (${it.page}): \"${it.evidenceText}\"" }
                ?: if (qd.question.conceptId.contains("chem", ignoreCase = true)) "NCERT Core Chemistry Textbook"
                else if (qd.question.conceptId.startsWith("c_phys_") || qd.question.id.startsWith("q_phys_") || qd.question.conceptId.contains("phys", ignoreCase = true)) "NCERT Core Physics Textbook"
                else "NCERT Core Biology Textbook"

            val pyqProv = qd.pyqMapping?.let { "${it.examName} ${it.examYear} (${it.sourceReference})" }

            AssessmentReviewItem(
                questionDisplay = qd,
                correctOption = correctOption,
                selectedOption = selectedOption,
                isCorrect = isCorrect,
                explanation = qd.question.explanation,
                ncertCitation = ncertCitation,
                pyqProvenance = pyqProv
            )
        }
    }

    private fun parseConceptMetrics(jsonStr: String): List<ConceptAssessmentMetric> {
        if (jsonStr.isBlank() || jsonStr == "[]") return emptyList()
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<ConceptAssessmentMetric>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    ConceptAssessmentMetric(
                        conceptId = obj.getString("conceptId"),
                        conceptTitle = obj.getString("conceptTitle"),
                        totalQuestions = obj.getInt("totalQuestions"),
                        attempted = obj.getInt("attempted"),
                        correct = obj.getInt("correct"),
                        incorrect = obj.getInt("incorrect"),
                        accuracyPct = obj.getDouble("accuracyPct"),
                        needsRemediation = obj.getBoolean("needsRemediation")
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }
}
