package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.ace.AceAssessmentSnapshotStore
import com.example.data.ace.AceAssessmentSnapshotBundle
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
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
    private val snapshotStore = AceAssessmentSnapshotStore(db)
    private data class Paper(val links: List<AssessmentQuestionEntity>, val questions: Map<String, QuestionEntity>, val options: Map<String, List<QuestionOptionEntity>>, val frozen: Boolean)
    private suspend fun paper(id: String): Paper = db.withTransaction {
        val snapshot = snapshotStore.read(id)
        if (snapshot == null) {
            val links = db.assessmentDao().getQuestionsForAssessment(id)
            val questions = db.questionDao().getAllQuestionsSync().associateBy { it.id }
            Paper(links, questions, links.associate { it.questionId to db.questionOptionDao().getOptionsForQuestionSync(it.questionId) }, false)
        } else {
            val links = snapshot.questions.map { q -> AssessmentQuestionEntity(id = "snapshot:${q.questionId}", assessmentId = id, questionId = q.questionId, conceptId = q.conceptId, orderIndex = q.orderIndex, marks = q.marks, negativeMarks = q.negativeMarks) }
            val questions = snapshot.questions.associate { q -> q.questionId to QuestionEntity(id = q.questionId, conceptId = q.conceptId, questionType = q.questionType, prompt = q.prompt, explanation = q.explanation, status = "published", aiProvider = "Historical snapshot", generatedAt = snapshot.header.createdAt) }
            val options = snapshot.options.groupBy { it.questionId }.mapValues { (_, rows) -> rows.map { o -> QuestionOptionEntity(id = o.optionId, questionId = o.questionId, label = o.label, text = o.text, isCorrect = o.isCorrect) } }
            Paper(links, questions, options, true)
        }
    }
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
        fixedQuestionIds: List<String> = emptyList(),
        rotateForLearner: Boolean = false
    ): AssessmentDefinitionEntity = withContext(Dispatchers.IO) {
        val assessmentId = if (rotateForLearner) {
            learnerAssessmentPrefix(studentId) + assessmentIdGenerator()
        } else {
            assessmentIdGenerator()
        }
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
            fixedQuestionIds = fixedQuestionIds,
            rotateForLearner = rotateForLearner
        )

        val actualCount = selectedQuestions.size
        if (rotateForLearner && actualCount == 0) {
            throw IllegalStateException("No complete published questions match this test.")
        }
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
            isPublished = !rotateForLearner,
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
            if (questionEntities.isNotEmpty()) snapshotStore.capture(assessmentId, definition.createdAt)
        }

        return@withContext definition
    }

    private fun learnerAssessmentPrefix(studentId: String): String {
        val learnerKey = UUID.nameUUIDFromBytes(studentId.toByteArray(Charsets.UTF_8))
        return "learner_paper_${learnerKey}_"
    }

    /**
     * Starts a new session or resumes an ongoing session.
     * Prevents timer reset on screen rotation, backgrounding, or activity recreation.
     */
    suspend fun startOrResumeSession(
        assessmentId: String,
        studentId: String = "default_learner",
        currentTime: Long? = null
    ): AssessmentSessionState = withContext(Dispatchers.IO) {
        if (assessmentId.startsWith("learner_paper_") && !assessmentId.startsWith(learnerAssessmentPrefix(studentId))) {
            throw IllegalArgumentException("This practice paper belongs to a different learner.")
        }
        val definition = db.assessmentDao().getAssessmentById(assessmentId)
            ?: throw IllegalArgumentException("Assessment $assessmentId not found")

        val requestedAt = currentTime ?: System.currentTimeMillis()
        val opensAt = definition.startTime
        val closesAt = definition.endTime
        require(opensAt == null || requestedAt >= opensAt) { "This exam has not opened yet." }

        // Fail before creating a session or starting its timer if the assessment has no linked questions.
        val loadedPaper = paper(assessmentId)
        val linkedQuestions = loadedPaper.links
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
                val now = currentTime ?: System.currentTimeMillis()
                require(closesAt == null || now < closesAt) { "This exam has closed." }
                val newSession = AssessmentSessionEntity(
                    id = sessionIdGenerator(),
                    assessmentId = assessmentId,
                    studentId = studentId,
                    startedAt = now,
                    durationSeconds = definition.durationSeconds,
                    expiresAt = minOf(now + (definition.durationSeconds * 1000L), closesAt ?: Long.MAX_VALUE),
                    status = AssessmentStatus.IN_PROGRESS.name,
                    maximumMarks = definition.maximumMarks
                )
                db.assessmentDao().insertSession(newSession)
                newSession
            } else {
                latestSession
            }
        }
        val now = currentTime ?: System.currentTimeMillis()

        // A scheduled paper stays open until the official close, including its last second.
        val remainingMillis = (session.expiresAt - now).coerceAtLeast(0L)
        val remainingSeconds = if (closesAt == null) {
            remainingMillis / 1000L
        } else {
            remainingMillis / 1000L + if (remainingMillis % 1000L == 0L) 0L else 1L
        }
        if (session.status == AssessmentStatus.IN_PROGRESS.name && remainingSeconds <= 0L) {
            // Auto submit
            submitAssessment(session.id, isAutoSubmit = true)
            session = db.assessmentDao().getSessionById(session.id) ?: session
        }

        // Load question displays & existing answers
        val assessmentQuestions = linkedQuestions
        val attempts = db.assessmentDao().getAttemptsForSessionSync(session.id)
        val attemptsByQuestionId = attempts.associateBy { it.questionId }

        val allQuestions = loadedPaper.questions
        val allConcepts = db.conceptDao().getAllConceptsSync().associateBy { it.id }
        val pyqMappings = db.pyqMappingDao().getAllMappingsSync().associateBy { it.questionId }

        val questionDisplays = assessmentQuestions.mapIndexed { index, aq ->
            val question = allQuestions[aq.questionId] ?: throw IllegalStateException("Question not found: ${aq.questionId}")
            val options = loadedPaper.options[question.id].orEmpty()
            val concept = allConcepts[question.conceptId]
            val attempt = attemptsByQuestionId[question.id]
            val pyq = if (loadedPaper.frozen) null else pyqMappings[question.id]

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

        val scheduledClose = db.assessmentDao().getAssessmentById(session.assessmentId)?.endTime
        if (scheduledClose != null && System.currentTimeMillis() >= scheduledClose) {
            return@withContext db.assessmentDao().getAttempt(sessionId, questionId)
                ?: AssessmentAttemptEntity(sessionId = sessionId, questionId = questionId)
        }

        val loadedPaper = paper(session.assessmentId)
        val question = loadedPaper.questions[questionId]
        val conceptId = question?.conceptId ?: ""
        val options = loadedPaper.options[questionId].orEmpty()
        if (loadedPaper.frozen) {
            require(question != null && loadedPaper.links.any { it.questionId == questionId }) { "Question not in this paper" }
            require(selectedOptionId == null || options.any { it.id == selectedOptionId }) { "Invalid answer option" }
        }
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
                val loadedPaper = paper(session.assessmentId)
                val assessmentQuestions = loadedPaper.links
                val allQuestions = loadedPaper.questions
                val pyqMappings = db.pyqMappingDao().getAllMappingsSync().associateBy { it.questionId }
                val attempts = db.assessmentDao().getAttemptsForSessionSync(sessionId).associateBy { it.questionId }

                val questionDisplays = assessmentQuestions.mapIndexed { index, aq ->
                    val q = allQuestions[aq.questionId]!!
                    val opts = loadedPaper.options[q.id].orEmpty()
                    val attempt = attempts[q.id]
                    AssessmentQuestionDisplay(
                        question = q,
                        options = opts,
                        pyqMapping = if (loadedPaper.frozen) null else pyqMappings[q.id],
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

            val loadedPaper = paper(session.assessmentId)
            val assessmentQuestions = loadedPaper.links
            val attempts = db.assessmentDao().getAttemptsForSessionSync(sessionId)

            val allQuestions = loadedPaper.questions
            val allConcepts = db.conceptDao().getAllConceptsSync().associateBy { it.id }
            val conceptsNameMap = allConcepts.mapValues { it.value.name }

            val optionsMap = loadedPaper.options
            if (loadedPaper.frozen) {
                require(attempts.map { it.questionId }.distinct().size == attempts.size)
                require(attempts.all { at -> allQuestions.containsKey(at.questionId) && (at.selectedOptionId == null || optionsMap[at.questionId].orEmpty().any { it.id == at.selectedOptionId }) }) { "Invalid stored snapshot response" }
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
                numericalMetadataMap = if (loadedPaper.frozen) emptyMap() else numericalMetadataMap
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

        // Sunday scores must not feed learner-facing derived data before publication.
        // Deferred replay requires an idempotent publication job (not implemented here).
        if (db.sundayExamDao().getExamForAssessment(definition.id) == null) {
        // 5. Integrate with Adaptive Mastery, Mistake Book, and Spaced Repetition
        val conceptIdsAttempted = mutableSetOf<String>()

        for (attempt in scoringOutput.evaluatedAttempts) {
            val q = allQuestions[attempt.questionId] ?: continue
            val conceptId = q.conceptId
            if (loadedPaper.frozen) {
                val current = db.questionDao().getEligiblePublishedQuestionSync(q.id)
                if (current == null || current.conceptId != q.conceptId || current.prompt != q.prompt || current.explanation != q.explanation || current.questionType != q.questionType || db.questionOptionDao().getOptionsForQuestionSync(q.id).toSet() != optionsMap[q.id].orEmpty().toSet()) continue
            }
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
                pyqMapping = if (loadedPaper.frozen) null else pyqMappings[q.id],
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
            val ncertCitation = if (qd.question.aiProvider == "Historical snapshot") "Historical question snapshot; source verification not established" else evidence?.let { "${it.sourceTitle} — ${it.chapter} (${it.page}): \"${it.evidenceText}\"" }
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
