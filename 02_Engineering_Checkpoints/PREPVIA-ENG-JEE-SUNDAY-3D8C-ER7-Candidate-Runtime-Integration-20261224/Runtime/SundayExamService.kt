package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentResultEntity
import com.example.data.model.AssessmentSelectionMode
import com.example.data.model.AssessmentSessionState
import com.example.data.model.AssessmentStatus
import com.example.data.model.AssessmentType
import com.example.data.model.QuestionAvailabilityCheck
import com.example.data.model.StudentExamState
import com.example.data.model.SundayExamChapterMetric
import com.example.data.model.SundayExamComparison
import com.example.data.model.SundayExamConceptMetric
import com.example.data.model.SundayExamDefinitionEntity
import com.example.data.model.SundayExamParticipationEntity
import com.example.data.model.SundayExamPublicationStatus
import com.example.data.model.SundayExamStudentResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

/**
 * Phase 3E — Sunday Common NEET Biology Exam Service
 *
 * Coordinates authoritative Sunday Exam lifecycle:
 * - Weekly recurring schedule at Sunday 11:00 AM IST (Asia/Kolkata)
 * - Strict timer, no question replacement, auto-submission at expiry
 * - +4 / -1 / 0 NEET scoring
 * - Result release exactly 10 minutes after official exam closure
 * - Competition ranking with standard tie-handling (1, 2, 2, 4)
 * - Chapter performance & concept weakness diagnosis
 * - Previous Sunday comparison
 * - Full integration with Mastery, Mistakes, Spaced Revision, and Progress intelligence
 */
class SundayExamService(
    private val db: AppDatabase,
    private val assessmentEngineService: AssessmentEngineService,
    private val assessmentScoringService: AssessmentScoringService,
    private val questionSelectionService: AssessmentQuestionSelectionService,
    private val masteryService: AdaptiveMasteryService,
    private val mistakeDiagnosisService: AdaptiveMistakeDiagnosisService,
    private val spacedRepetitionService: AdaptiveSpacedRepetitionService
) {

    companion object {
        val IST_ZONE: ZoneId = SundayExamSchedule.INDIA_ZONE
        const val DEFAULT_DURATION_SECONDS = 3000 // 50 minutes
        const val DEFAULT_QUESTION_COUNT = 50
        const val RESULT_RELEASE_DELAY_SECONDS = 600 // Exactly 10 minutes (600s)
    }

    // ============================================================
    // 1. Scheduling & Timezone Logic (Asia/Kolkata)
    // ============================================================

    /**
     * Calculates the exact epoch millis for Sunday at 11:00 AM IST for a given date.
     */
    fun calculateSundayStartTimeForDate(date: LocalDate): Long {
        return SundayExamSchedule.startOnOrAfter(date).toEpochMilli()
    }

    /**
     * Calculates the next upcoming Sunday 11:00 AM IST relative to currentTime.
     * If current time is on Sunday before 11:00 AM IST, returns today's 11:00 AM IST.
     * If current time is on Sunday during or after 11:00 AM IST, returns today's 11:00 AM IST (for active/recent exam)
     * or next Sunday depending on [forNewScheduling].
     */
    fun calculateSundayExamStartTime(currentTime: Long = System.currentTimeMillis(), forNewScheduling: Boolean = false): Long {
        val today = Instant.ofEpochMilli(currentTime).atZone(IST_ZONE).toLocalDate()
        val start = calculateSundayStartTimeForDate(today)
        val end = start + (DEFAULT_DURATION_SECONDS * 1000L)
        return if (forNewScheduling && currentTime > end) {
            calculateSundayStartTimeForDate(today.plusDays(7))
        } else {
            start
        }
    }

    /**
     * Calculates official result release timestamp: exactly 10 minutes after exam closure.
     */
    fun calculateResultReleaseTime(startTime: Long, durationSeconds: Int = DEFAULT_DURATION_SECONDS): Long {
        return SundayExamSchedule.fromStart(
            Instant.ofEpochMilli(startTime),
            Duration.ofSeconds(durationSeconds.toLong()),
            Duration.ofSeconds(RESULT_RELEASE_DELAY_SECONDS.toLong())
        ).resultsAt().toEpochMilli()
    }

    /**
     * Resolves the deterministic publication status of a Sunday Exam at a specific timestamp.
     */
    fun resolveExamPublicationStatus(
        exam: SundayExamDefinitionEntity,
        currentTime: Long = System.currentTimeMillis()
    ): SundayExamPublicationStatus {
        if (exam.status == SundayExamPublicationStatus.CANCELLED.name ||
            exam.status == SundayExamPublicationStatus.DRAFT.name
        ) {
            return SundayExamPublicationStatus.valueOf(exam.status)
        }

        val start = exam.scheduledStartTime
        val end = start + (exam.durationSeconds * 1000L)
        val release = exam.resultReleaseTime

        return when {
            currentTime < start -> SundayExamPublicationStatus.SCHEDULED
            currentTime in start..end -> SundayExamPublicationStatus.LIVE
            currentTime in (end + 1) until release -> SundayExamPublicationStatus.PROCESSING_RESULTS
            else -> SundayExamPublicationStatus.RESULTS_PUBLISHED
        }
    }

    /**
     * Resolves student's state relative to the exam at a specific timestamp.
     */
    fun resolveStudentExamState(
        exam: SundayExamDefinitionEntity,
        participation: SundayExamParticipationEntity?,
        currentTime: Long = System.currentTimeMillis()
    ): StudentExamState {
        if (participation == null) {
            val pubStatus = resolveExamPublicationStatus(exam, currentTime)
            return if (pubStatus == SundayExamPublicationStatus.LIVE) {
                StudentExamState.ELIGIBLE
            } else {
                StudentExamState.NOT_STARTED
            }
        }

        if (participation.status == StudentExamState.DISQUALIFIED.name) {
            return StudentExamState.DISQUALIFIED
        }

        if (participation.status == StudentExamState.SUBMITTED.name ||
            participation.status == StudentExamState.AUTO_SUBMITTED.name
        ) {
            return if (currentTime >= exam.resultReleaseTime) {
                StudentExamState.RESULT_PUBLISHED
            } else {
                StudentExamState.RESULT_PENDING
            }
        }

        if (participation.status == StudentExamState.STARTED.name) {
            val examEnd = exam.scheduledStartTime + (exam.durationSeconds * 1000L)
            if (currentTime > examEnd) {
                return if (currentTime >= exam.resultReleaseTime) {
                    StudentExamState.RESULT_PUBLISHED
                } else {
                    StudentExamState.RESULT_PENDING
                }
            }
            return StudentExamState.STARTED
        }

        return StudentExamState.valueOf(participation.status)
    }

    // ============================================================
    // 2. Question Availability & Validation
    // ============================================================

    // Explicit synthetic availability preview; does not create or change a Sunday exam.
    internal suspend fun previewSyllabusAvailability(scope: com.example.data.ace.AceExamScope, requested: Int, subject: String? = null) =
        questionSelectionService.previewSyllabusAssessment(scope, requested, subject)

    suspend fun validateQuestionAvailability(
        questionCount: Int = DEFAULT_QUESTION_COUNT
    ): QuestionAvailabilityCheck = withContext(Dispatchers.IO) {
        val allQuestions = db.questionDao().getEligiblePublishedQuestionsSync()
        val pyqMappings = db.pyqMappingDao().getAllMappingsSync()
        val pyqQIds = pyqMappings.map { it.questionId }.toSet()

        val pyqAvailable = allQuestions.count { pyqQIds.contains(it.id) }
        val coreNcertAvailable = allQuestions.size - pyqAvailable

        val isAvailable = allQuestions.size >= questionCount

        val message = if (isAvailable) {
            "Eligible published inventory: ${allQuestions.size} questions ($coreNcertAvailable other practice, $pyqAvailable exam-mapped; source authenticity not established). Count meets $questionCount; exam scope and allocation still require validation."
        } else {
            "Count insufficient: requested $questionCount, available ${allQuestions.size} ($coreNcertAvailable other practice, $pyqAvailable exam-mapped; source authenticity not established). exam scope and allocation still require validation."
        }

        QuestionAvailabilityCheck(
            isAvailable = isAvailable,
            requestedCount = questionCount,
            availableCount = allQuestions.size,
            coreNcertAvailable = coreNcertAvailable,
            pyqAvailable = pyqAvailable,
            validationMessage = message
        )
    }

    // ============================================================
    // 3. Exam Definition Management (Admin & Seed)
    // ============================================================

    /**
     * Creates or schedules a Sunday Exam Definition.
     */
    suspend fun createSundayExam(
        title: String = "SUNDAY COMMON NEET BIOLOGY TEST",
        description: String = "Authoritative recurring weekly competitive exam for NEET Biology aspirants.",
        scheduledStartTime: Long? = null,
        durationSeconds: Int = DEFAULT_DURATION_SECONDS,
        questionCount: Int = DEFAULT_QUESTION_COUNT,
        questionStrategy: String = "MIXED",
        currentTime: Long = System.currentTimeMillis()
    ): SundayExamDefinitionEntity = withContext(Dispatchers.IO) {
        val startTime = scheduledStartTime ?: calculateSundayExamStartTime(currentTime)
        val releaseTime = calculateResultReleaseTime(startTime, durationSeconds)

        // Validate question availability
        val check = validateQuestionAvailability(questionCount)
        val actualCount = if (check.isAvailable) questionCount else check.availableCount.coerceAtLeast(1)

        val examId = "sunday_exam_${UUID.randomUUID().toString().take(8)}"

        // Pre-create the underlying assessment definition using MIXED question strategy (60% core NCERT, 40% PYQs)
        val asmtDef = assessmentEngineService.createAssessment(
            title = title,
            description = description,
            subjectId = "BIOLOGY",
            examType = "NEET",
            assessmentType = AssessmentType.COMPETITIVE_EXAM.name,
            selectionMode = AssessmentSelectionMode.MIXED,
            durationSeconds = durationSeconds,
            questionCount = actualCount,
            marksPerQuestion = 4,
            negativeMarks = 1
        )

        val exam = SundayExamDefinitionEntity(
            id = examId,
            title = title,
            description = description,
            subjectId = "BIOLOGY",
            examType = "NEET",
            scheduledStartTime = startTime,
            durationSeconds = durationSeconds,
            questionCount = actualCount,
            marksPerQuestion = 4,
            negativeMarks = 1,
            resultReleaseTime = releaseTime,
            status = SundayExamPublicationStatus.SCHEDULED.name,
            eligibility = "ALL_REGISTERED_LEARNERS",
            questionSelectionStrategy = questionStrategy,
            assessmentDefinitionId = asmtDef.id,
            createdAt = currentTime,
            updatedAt = currentTime
        )

        db.sundayExamDao().insertExam(exam)
        exam
    }

    /**
     * Ensures an active or upcoming Sunday Exam exists.
     */
    suspend fun getOrCreateUpcomingSundayExam(
        currentTime: Long = System.currentTimeMillis()
    ): SundayExamDefinitionEntity = withContext(Dispatchers.IO) {
        val active = db.sundayExamDao().getActiveOrUpcomingExamSync()
        if (active != null) {
            active.assessmentDefinitionId?.let { RecoveryTargetPolicy.requireUnheld(it) }
            val resolvedStatus = resolveExamPublicationStatus(active, currentTime)
            if (active.status != resolvedStatus.name) {
                val updated = active.copy(status = resolvedStatus.name, updatedAt = currentTime)
                db.sundayExamDao().updateExam(updated)
                return@withContext updated
            }
            return@withContext active
        }

        // Check if there is a recent exam
        val recent = db.sundayExamDao().getMostRecentScheduledExam(currentTime)
        if (recent != null) {
            recent.assessmentDefinitionId?.let { RecoveryTargetPolicy.requireUnheld(it) }
            val resolved = resolveExamPublicationStatus(recent, currentTime)
            if (resolved != SundayExamPublicationStatus.RESULTS_PUBLISHED) {
                return@withContext recent
            }
        }

        // Create new upcoming Sunday exam
        createSundayExam(currentTime = currentTime)
    }

    // ============================================================
    // 4. Exam Runner & Session Lifecycle
    // ============================================================

    /**
     * Starts or resumes Sunday Exam for a student with strict security gates.
     */
    suspend fun startSundayExam(
        examId: String,
        studentId: String = "default_learner",
        currentTime: Long = System.currentTimeMillis()
    ): AssessmentSessionState = withContext(Dispatchers.IO) {
        val exam = db.sundayExamDao().getExamById(examId)
            ?: throw IllegalArgumentException("Sunday Exam with ID $examId not found.")

        exam.assessmentDefinitionId?.let { RecoveryTargetPolicy.requireUnheld(it) }
        if (exam.status == SundayExamPublicationStatus.CANCELLED.name) {
            throw IllegalStateException("This Sunday Exam has been cancelled.")
        }

        // 1. Start Window Gate
        if (currentTime < exam.scheduledStartTime) {
            val timeDiffSecs = (exam.scheduledStartTime - currentTime) / 1000
            val minutes = timeDiffSecs / 60
            throw IllegalStateException("Exam has not started yet. Sunday Common Exam starts strictly at 11:00 AM IST ($minutes minutes remaining).")
        }

        val examEndTime = exam.scheduledStartTime + (exam.durationSeconds * 1000L)
        if (currentTime >= examEndTime) {
            throw IllegalStateException("Sunday Common Exam window has closed. Submissions are no longer accepted.")
        }

        // 2. Double-Participation Protection
        val existingParticipation = db.sundayExamDao().getParticipation(examId, studentId)
        if (existingParticipation != null) {
            if (existingParticipation.status == StudentExamState.SUBMITTED.name ||
                existingParticipation.status == StudentExamState.AUTO_SUBMITTED.name ||
                existingParticipation.status == StudentExamState.RESULT_PUBLISHED.name
            ) {
                throw IllegalStateException("You have already submitted this Sunday exam. Retakes are strictly prohibited for competitive exams.")
            }
        }

        // 3. Obtain or link AssessmentDefinition
        val asmtDefId = exam.assessmentDefinitionId ?: run {
            val newAsmt = assessmentEngineService.createAssessment(
                title = exam.title,
                description = exam.description,
                subjectId = exam.subjectId,
                examType = exam.examType,
                assessmentType = AssessmentType.COMPETITIVE_EXAM.name,
                selectionMode = AssessmentSelectionMode.MIXED,
                durationSeconds = exam.durationSeconds,
                questionCount = exam.questionCount,
                marksPerQuestion = exam.marksPerQuestion,
                negativeMarks = exam.negativeMarks
            )
            val updatedExam = exam.copy(assessmentDefinitionId = newAsmt.id, updatedAt = currentTime)
            db.sundayExamDao().updateExam(updatedExam)
            newAsmt.id
        }

        // 4. Start or Resume session in AssessmentEngine
        val sessionState = assessmentEngineService.startOrResumeSession(
            asmtDefId, studentId, currentTime = currentTime.takeIf { exam.subjectId == "subj_combined" }
        )

        // 5. Update participation state in SundayExamDao
        val participation = existingParticipation?.copy(
            status = StudentExamState.STARTED.name,
            startedAt = existingParticipation.startedAt ?: currentTime
        ) ?: SundayExamParticipationEntity(
            examId = examId,
            studentId = studentId,
            sessionId = sessionState.session.id,
            status = StudentExamState.STARTED.name,
            startedAt = currentTime,
            maximumMarks = exam.questionCount * exam.marksPerQuestion
        )

        db.sundayExamDao().insertOrUpdateParticipation(participation)

        // Update exam status to LIVE if not already
        if (exam.status != SundayExamPublicationStatus.LIVE.name) {
            db.sundayExamDao().updateExam(exam.copy(status = SundayExamPublicationStatus.LIVE.name, updatedAt = currentTime))
        }

        sessionState
    }

    /** Reconcile persisted attempts on return to the app, even after the slot has changed. */
    suspend fun recoverExpiredAttempts(studentId: String, currentTime: Long = System.currentTimeMillis()) {
        for (part in db.sundayExamDao().getAllParticipationsForStudentSync(studentId)) {
            if (part.status != StudentExamState.STARTED.name) continue
            val exam = db.sundayExamDao().getExamById(part.examId) ?: continue
            if (exam.status == SundayExamPublicationStatus.CANCELLED.name) continue
            val session = db.assessmentDao().getSessionById(part.sessionId) ?: continue
            if (exam.assessmentDefinitionId?.let { RecoveryTargetPolicy.isHeld(it) } == true ||
                RecoveryTargetPolicy.isHeld(session.assessmentId)) continue
            val close = exam.scheduledStartTime + exam.durationSeconds * 1000L
            if (currentTime >= minOf(close, session.expiresAt) ||
                session.status in setOf(AssessmentStatus.SUBMITTED.name, AssessmentStatus.AUTO_SUBMITTED.name)) {
                submitSundayExam(part.sessionId, studentId, true, currentTime)
            }
        }
    }

    /**
     * Submits Sunday Exam, freezes answers, and triggers ranking calculation.
     */
    suspend fun submitSundayExam(
        sessionId: String,
        studentId: String = "default_learner",
        isAutoSubmit: Boolean = false,
        currentTime: Long = System.currentTimeMillis()
    ): SundayExamParticipationEntity = withContext(Dispatchers.IO) {
        val participation = db.sundayExamDao().getParticipationBySessionId(sessionId)
            ?: throw IllegalArgumentException("No Sunday Exam participation found for session $sessionId")

        require(participation.studentId == studentId) { "This Sunday attempt belongs to another learner." }
        db.sundayExamDao().getExamById(participation.examId)?.assessmentDefinitionId?.let { RecoveryTargetPolicy.requireUnheld(it) }
        db.assessmentDao().getSessionById(sessionId)?.assessmentId?.let { RecoveryTargetPolicy.requireUnheld(it) }
        if (participation.status in setOf(StudentExamState.SUBMITTED.name, StudentExamState.AUTO_SUBMITTED.name, StudentExamState.RESULT_PENDING.name, StudentExamState.RESULT_PUBLISHED.name)) {
            return@withContext participation
        }
        val exam = db.sundayExamDao().getExamById(participation.examId)
            ?: throw IllegalArgumentException("Sunday Exam ${participation.examId} not found.")

        // Submit via Assessment Engine (performs scoring, updates mastery, mistakes, and spaced retention)
        val effectiveAutoSubmit = isAutoSubmit || currentTime >= exam.scheduledStartTime + exam.durationSeconds * 1000L
        val evalResult = assessmentEngineService.submitAssessment(sessionId, effectiveAutoSubmit)

        val submissionStatus = if (evalResult.session.status == AssessmentStatus.AUTO_SUBMITTED.name) {
            StudentExamState.AUTO_SUBMITTED.name
        } else {
            StudentExamState.SUBMITTED.name
        }

        val updatedParticipation = participation.copy(
            status = submissionStatus,
            submittedAt = evalResult.session.submittedAt ?: currentTime,
            score = evalResult.session.score,
            maximumMarks = evalResult.session.maximumMarks,
            correctCount = evalResult.session.correctCount,
            incorrectCount = evalResult.session.incorrectCount,
            unattemptedCount = evalResult.session.unattemptedCount,
            accuracyPct = evalResult.session.accuracyPct,
            percentage = evalResult.session.percentage,
            evaluatedAt = currentTime,
            isSynced = true
        )

        db.sundayExamDao().insertOrUpdateParticipation(updatedParticipation)

        // Recompute aggregate rankings for this exam
        recalculateExamRanking(exam.id, currentTime)

        db.sundayExamDao().getParticipation(exam.id, studentId) ?: updatedParticipation
    }

    // ============================================================
    // 5. Ranking Engine & Aggregate Calculations
    // ============================================================

    /**
     * Authoritatively recalculates competition rankings (1, 2, 2, 4) and cohorts.
     */
    suspend fun recalculateExamRanking(
        examId: String,
        currentTime: Long = System.currentTimeMillis()
    ): List<SundayExamParticipationEntity> = withContext(Dispatchers.IO) {
        val exam = db.sundayExamDao().getExamById(examId) ?: return@withContext emptyList()
        exam.assessmentDefinitionId?.let { RecoveryTargetPolicy.requireUnheld(it) }
        val allParticipations = db.sundayExamDao().getParticipationsForExamSync(examId)

        val submittedList = allParticipations.filter {
            it.status in listOf(
                StudentExamState.SUBMITTED.name,
                StudentExamState.AUTO_SUBMITTED.name,
                StudentExamState.RESULT_PENDING.name,
                StudentExamState.RESULT_PUBLISHED.name
            )
        }.sortedWith(
            compareByDescending<SundayExamParticipationEntity> { it.score }
                .thenBy { it.submittedAt ?: Long.MAX_VALUE }
        )

        if (submittedList.isEmpty()) {
            return@withContext allParticipations
        }

        val totalParticipants = submittedList.size
        var currentRank = 1
        var previousScore: Int? = null
        var sameScoreCount = 0

        val updatedList = mutableListOf<SundayExamParticipationEntity>()

        for ((index, item) in submittedList.withIndex()) {
            if (previousScore != null && item.score == previousScore) {
                sameScoreCount++
            } else {
                currentRank = index + 1
                sameScoreCount = 0
                previousScore = item.score
            }

            // Percentile calculation
            val percentile = if (totalParticipants <= 1) {
                100.0
            } else {
                val belowCount = totalParticipants - currentRank
                ((belowCount.toDouble() / (totalParticipants - 1).toDouble()) * 100.0).coerceIn(0.0, 100.0)
            }

            val updatedItem = item.copy(
                rank = currentRank,
                totalParticipants = totalParticipants,
                percentile = Math.round(percentile * 10.0) / 10.0
            )
            db.sundayExamDao().insertOrUpdateParticipation(updatedItem)
            updatedList.add(updatedItem)
        }

        // Update exam aggregate metrics
        val topScore = submittedList.maxOfOrNull { it.score } ?: 0
        val avgScore = submittedList.map { it.score }.average()

        val updatedExam = exam.copy(
            totalParticipants = totalParticipants,
            topScore = topScore,
            averageScore = Math.round(avgScore * 10.0) / 10.0,
            updatedAt = currentTime
        )
        db.sundayExamDao().updateExam(updatedExam)

        updatedList
    }

    // ============================================================
    // 6. Student Result Screen & Intelligence Analysis
    // ============================================================

    /**
     * Prepares full student result bundle including Chapter breakdown, Concept weaknesses,
     * Previous Sunday comparison, and Next Best Action.
     */
    suspend fun getStudentExamResult(
        examId: String,
        studentId: String = "default_learner",
        currentTime: Long = System.currentTimeMillis()
    ): SundayExamStudentResult? = withContext(Dispatchers.IO) {
        val exam = db.sundayExamDao().getExamById(examId) ?: return@withContext null
        if (exam.assessmentDefinitionId?.let { RecoveryTargetPolicy.isHeld(it) } == true) return@withContext null
        val participation = db.sundayExamDao().getParticipation(examId, studentId) ?: return@withContext null
        if (db.assessmentDao().getSessionById(participation.sessionId)?.assessmentId?.let { RecoveryTargetPolicy.isHeld(it) } == true) return@withContext null

        if (currentTime < exam.resultReleaseTime) {
            val remainingMillis = exam.resultReleaseTime - currentTime
            val countdownSeconds = remainingMillis / 1000L + if (remainingMillis % 1000L == 0L) 0L else 1L
            return@withContext SundayExamStudentResult(
                exam = exam.copy(averageScore = 0.0, topScore = 0),
                participation = participation.copy(
                    score = 0,
                    correctCount = 0,
                    incorrectCount = 0,
                    unattemptedCount = 0,
                    accuracyPct = 0.0,
                    percentage = 0.0,
                    rank = 0,
                    percentile = 0.0
                ),
                assessmentResult = null,
                countdownSeconds = countdownSeconds
            )
        }

        // Retrieve underlying Assessment Result
        val asmtResult = db.assessmentDao().getResultForSessionSync(participation.sessionId)
        val attempts = db.assessmentDao().getAttemptsForSessionSync(participation.sessionId)
        val questions = db.questionDao().getAllQuestionsSync().associateBy { it.id }
        val concepts = db.conceptDao().getAllConceptsSync().associateBy { it.id }
        val chapters = db.chapterDao().getAllChaptersSync().associateBy { it.id }

        // 1. Chapter Performance Breakdown
        val chapterQuestionsMap = mutableMapOf<String, MutableList<Pair<String, Boolean>>>() // chapterId -> list of (qId, isCorrect)

        for (att in attempts) {
            val q = questions[att.questionId]
            val concept = concepts[att.conceptId] ?: (if (q != null) concepts[q.conceptId] else null)
            val chapterId = concept?.chapterId
            if (chapterId != null) {
                chapterQuestionsMap.getOrPut(chapterId) { mutableListOf() }.add(Pair(att.questionId, att.isCorrect))
            }
        }

        val allChapterMetrics = chapterQuestionsMap.map { (chId, items) ->
            val total = items.size
            val correct = items.count { it.second }
            val incorrect = total - correct
            val accuracy = if (total > 0) Math.round((correct.toDouble() / total) * 1000.0) / 10.0 else 0.0
            val chName = chapters[chId]?.name ?: "Chapter $chId"
            SundayExamChapterMetric(
                chapterId = chId,
                chapterName = chName,
                questionsTotal = total,
                attempted = total,
                correct = correct,
                incorrect = incorrect,
                accuracyPct = accuracy,
                isLimitedQuestions = total < 2
            )
        }.sortedByDescending { it.accuracyPct }

        val strongestChapters = allChapterMetrics.filter { !it.isLimitedQuestions && it.accuracyPct >= 70.0 }.take(3)
        val weakestChapters = allChapterMetrics.filter { it.accuracyPct < 70.0 }.reversed().take(3)

        // 2. Concept Performance Breakdown
        val conceptAttemptsMap = mutableMapOf<String, MutableList<Boolean>>()
        for (att in attempts) {
            val cId = att.conceptId.ifBlank { questions[att.questionId]?.conceptId ?: "" }
            if (cId.isNotBlank()) {
                conceptAttemptsMap.getOrPut(cId) { mutableListOf() }.add(att.isCorrect)
            }
        }

        val attentionConcepts = conceptAttemptsMap.mapNotNull { (cId, results) ->
            val total = results.size
            val correct = results.count { it }
            val incorrect = total - correct
            val accuracy = if (total > 0) Math.round((correct.toDouble() / total) * 1000.0) / 10.0 else 0.0
            val conceptTitle = concepts[cId]?.name ?: "Concept $cId"
            if (incorrect > 0 || accuracy < 60.0) {
                SundayExamConceptMetric(
                    conceptId = cId,
                    conceptTitle = conceptTitle,
                    attempted = total,
                    correct = correct,
                    incorrect = incorrect,
                    accuracyPct = accuracy,
                    needsRemediation = true
                )
            } else null
        }.sortedBy { it.accuracyPct }

        // 3. Previous Sunday Comparison
        val comparison = getPreviousSundayComparison(studentId, exam.id, currentTime)

        // 4. Next Best Action Recommendation
        val nextBestAction = if (attentionConcepts.isNotEmpty()) {
            val topWeak = attentionConcepts.first()
            Triple("RECOVER", topWeak.conceptId, "Recover ${topWeak.conceptTitle} (${topWeak.incorrect} mistake${if (topWeak.incorrect > 1) "s" else ""} in Sunday Exam)")
        } else if (weakestChapters.isNotEmpty()) {
            val topWeakCh = weakestChapters.first()
            Triple("PRACTICE", topWeakCh.chapterId, "Practice ${topWeakCh.chapterName} (Accuracy: ${topWeakCh.accuracyPct}%)")
        } else {
            Triple("REVISE", "", "Revise upcoming chapter topics before next Sunday")
        }

        SundayExamStudentResult(
            exam = exam,
            participation = participation,
            assessmentResult = asmtResult,
            strongestChapters = strongestChapters,
            weakestChapters = weakestChapters,
            allChapterMetrics = allChapterMetrics,
            attentionConcepts = attentionConcepts,
            nextBestActionType = nextBestAction.first,
            nextBestActionTargetId = nextBestAction.second,
            nextBestActionReason = nextBestAction.third,
            comparison = comparison,
            isResultReleased = true
        )
    }

    /**
     * Compares student performance with the immediately preceding Sunday Exam.
     */
    suspend fun getPreviousSundayComparison(
        studentId: String,
        currentExamId: String,
        currentTime: Long = System.currentTimeMillis()
    ): SundayExamComparison = withContext(Dispatchers.IO) {
        val currentExam = db.sundayExamDao().getExamById(currentExamId)
            ?: return@withContext SundayExamComparison()

        if (currentExam.assessmentDefinitionId?.let { RecoveryTargetPolicy.isHeld(it) } == true ||
            currentTime < currentExam.resultReleaseTime) return@withContext SundayExamComparison()

        val allParticipations = db.sundayExamDao().getSubmittedParticipationsForStudent(studentId, 10)
        val currentPart = allParticipations.firstOrNull { it.examId == currentExamId }
            ?: return@withContext SundayExamComparison()

        val allExams = db.sundayExamDao().getAllExamsSync().associateBy { it.id }
        val currentExamTime = currentExam.scheduledStartTime

        val previousPart = allParticipations
            .filter { it.examId != currentExamId && (allExams[it.examId]?.resultReleaseTime ?: Long.MAX_VALUE) <= currentTime &&
                allExams[it.examId]?.assessmentDefinitionId?.let { id -> RecoveryTargetPolicy.isHeld(id) } != true }
            .filter {
                val pExamTime = allExams[it.examId]?.scheduledStartTime ?: (it.submittedAt ?: it.createdAt)
                pExamTime < currentExamTime
            }
            .maxByOrNull { allExams[it.examId]?.scheduledStartTime ?: (it.submittedAt ?: it.createdAt) }

        if (previousPart == null) {
            return@withContext SundayExamComparison(
                hasPreviousExam = false,
                currentScore = currentPart.score,
                currentMaxMarks = currentPart.maximumMarks,
                currentPercentage = currentPart.percentage,
                currentRank = currentPart.rank,
                displayText = "This is your first Sunday test."
            )
        }

        val delta = Math.round((currentPart.percentage - previousPart.percentage) * 10.0) / 10.0
        val deltaSign = if (delta >= 0) "+$delta" else "$delta"
        val display = "Previous Sunday: ${previousPart.percentage.toInt()}%  •  Current Sunday: ${currentPart.percentage.toInt()}%  •  Change: $deltaSign% (${if (delta >= 0) "improvement" else "decline"})"

        SundayExamComparison(
            hasPreviousExam = true,
            previousScore = previousPart.score,
            previousMaxMarks = previousPart.maximumMarks,
            previousPercentage = previousPart.percentage,
            previousRank = previousPart.rank,
            currentScore = currentPart.score,
            currentMaxMarks = currentPart.maximumMarks,
            currentPercentage = currentPart.percentage,
            currentRank = currentPart.rank,
            deltaPercentage = delta,
            displayText = display
        )
    }
}
