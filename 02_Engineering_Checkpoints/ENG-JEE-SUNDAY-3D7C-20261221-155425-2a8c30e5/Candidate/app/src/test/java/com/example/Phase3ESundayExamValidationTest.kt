package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.repository.*
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase3ESundayExamValidationTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: TeachingEngineRepository
    private lateinit var sundayExamService: SundayExamService

    @Before
    fun setup() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        repository = TeachingEngineRepository(db)
        repository.initializeSeedDataIfNeeded()
        sundayExamService = repository.sundayExamService
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun test1_sundayExamCreation_andSchedulingRules() = runBlocking {
        val upcomingExam = sundayExamService.getOrCreateUpcomingSundayExam()

        assertNotNull("Upcoming Sunday Exam must be generated", upcomingExam)
        assertEquals("Title must match standard format", "SUNDAY COMMON NEET BIOLOGY TEST", upcomingExam.title)
        assertEquals("Duration must be 50 minutes (3000 seconds)", 3000, upcomingExam.durationSeconds)
        assertEquals("Marks per correct question must be 4", 4, upcomingExam.marksPerQuestion)
        assertEquals("Negative mark per incorrect must be 1", 1, upcomingExam.negativeMarks)
        assertEquals("Question count must be 50", 50, upcomingExam.questionCount)

        // Result release time must be exactly close time + 10 mins (600_000 ms)
        val expectedCloseTime = upcomingExam.scheduledStartTime + (upcomingExam.durationSeconds * 1000L)
        val expectedResultTime = expectedCloseTime + 600_000L
        assertEquals("Result release time must be strictly 10 minutes after close time", expectedResultTime, upcomingExam.resultReleaseTime)
    }

    @Test
    fun test2_statusResolution_scheduledLiveProcessingPublished() = runBlocking {
        val now = System.currentTimeMillis()

        // 1. Future Exam -> SCHEDULED
        val futureExam = SundayExamDefinitionEntity(
            id = "future_exam",
            title = "Sunday Test Future",
            scheduledStartTime = now + 100_000L,
            durationSeconds = 3000,
            resultReleaseTime = now + 100_000L + 3000_000L + 600_000L,
            status = SundayExamPublicationStatus.SCHEDULED.name
        )
        assertEquals(SundayExamPublicationStatus.SCHEDULED, sundayExamService.resolveExamPublicationStatus(futureExam, now))

        // 2. Currently Live Exam -> LIVE
        val liveExam = SundayExamDefinitionEntity(
            id = "live_exam",
            title = "Sunday Test Live",
            scheduledStartTime = now - 500_000L,
            durationSeconds = 3000,
            resultReleaseTime = now - 500_000L + 3000_000L + 600_000L,
            status = SundayExamPublicationStatus.SCHEDULED.name
        )
        assertEquals(SundayExamPublicationStatus.LIVE, sundayExamService.resolveExamPublicationStatus(liveExam, now))

        // 3. Exam Window Closed, Results Processing -> PROCESSING_RESULTS
        val processingExam = SundayExamDefinitionEntity(
            id = "proc_exam",
            title = "Sunday Test Processing",
            scheduledStartTime = now - 3200_000L,
            durationSeconds = 3000,
            resultReleaseTime = now + 400_000L,
            status = SundayExamPublicationStatus.SCHEDULED.name
        )
        assertEquals(SundayExamPublicationStatus.PROCESSING_RESULTS, sundayExamService.resolveExamPublicationStatus(processingExam, now))

        // 4. Past Result Release -> RESULTS_PUBLISHED
        val publishedExam = SundayExamDefinitionEntity(
            id = "pub_exam",
            title = "Sunday Test Published",
            scheduledStartTime = now - 4000_000L,
            durationSeconds = 3000,
            resultReleaseTime = now - 100_000L,
            status = SundayExamPublicationStatus.SCHEDULED.name
        )
        assertEquals(SundayExamPublicationStatus.RESULTS_PUBLISHED, sundayExamService.resolveExamPublicationStatus(publishedExam, now))
    }

    @Test
    fun test3_examSessionFlow_andSubmitFreezing() = runBlocking {
        // Create an active exam for testing
        val now = System.currentTimeMillis()
        val exam = SundayExamDefinitionEntity(
            id = "active_test_exam",
            title = "ACTIVE SUNDAY TEST",
            scheduledStartTime = now - 10_000L, // Started 10 seconds ago
            durationSeconds = 3000,
            resultReleaseTime = now - 10_000L + 3000_000L + 600_000L,
            status = SundayExamPublicationStatus.LIVE.name
        )
        db.sundayExamDao().insertExam(exam)

        // Start exam
        val sessionState = sundayExamService.startSundayExam("active_test_exam", "student_1")
        assertNotNull("Session state must not be null", sessionState)
        assertTrue("Questions must be loaded in the exam session", sessionState.questions.isNotEmpty())

        // Participation must be recorded as STARTED
        val part = db.sundayExamDao().getParticipation("active_test_exam", "student_1")
        assertNotNull("Participation record must exist", part)
        assertEquals(StudentExamState.STARTED.name, part!!.status)

        // Submit exam
        val submittedPart = sundayExamService.submitSundayExam(sessionState.session.id, "student_1", false)
        assertEquals(StudentExamState.SUBMITTED.name, submittedPart.status)
        val submittedAt = submittedPart.submittedAt
        assertNotNull("Submit time must be recorded", submittedAt)
        assertTrue("Submit time must be greater than zero", submittedAt != null && submittedAt > 0)
    }

    @Test
    fun test4_competitionRanking_andTieHandling() = runBlocking {
        val examId = "ranking_test_exam"
        val now = System.currentTimeMillis()
        val exam = SundayExamDefinitionEntity(
            id = examId,
            title = "RANKING TEST EXAM",
            scheduledStartTime = now - 4000_000L,
            durationSeconds = 3000,
            resultReleaseTime = now - 1000L, // Released
            status = SundayExamPublicationStatus.RESULTS_PUBLISHED.name
        )
        db.sundayExamDao().insertExam(exam)

        // Insert 4 participations with scores: 180, 180, 160, 120
        db.sundayExamDao().insertOrUpdateParticipation(
            SundayExamParticipationEntity(
                examId = examId,
                studentId = "s1",
                sessionId = "sess_1",
                score = 180,
                correctCount = 45,
                incorrectCount = 0,
                unattemptedCount = 5,
                percentage = 90.0,
                status = StudentExamState.SUBMITTED.name
            )
        )
        db.sundayExamDao().insertOrUpdateParticipation(
            SundayExamParticipationEntity(
                examId = examId,
                studentId = "s2",
                sessionId = "sess_2",
                score = 180,
                correctCount = 45,
                incorrectCount = 0,
                unattemptedCount = 5,
                percentage = 90.0,
                status = StudentExamState.SUBMITTED.name
            )
        )
        db.sundayExamDao().insertOrUpdateParticipation(
            SundayExamParticipationEntity(
                examId = examId,
                studentId = "s3",
                sessionId = "sess_3",
                score = 160,
                correctCount = 40,
                incorrectCount = 0,
                unattemptedCount = 10,
                percentage = 80.0,
                status = StudentExamState.SUBMITTED.name
            )
        )
        db.sundayExamDao().insertOrUpdateParticipation(
            SundayExamParticipationEntity(
                examId = examId,
                studentId = "s4",
                sessionId = "sess_4",
                score = 120,
                correctCount = 30,
                incorrectCount = 0,
                unattemptedCount = 20,
                percentage = 60.0,
                status = StudentExamState.SUBMITTED.name
            )
        )

        // Calculate rankings
        sundayExamService.recalculateExamRanking(examId)

        val p1 = db.sundayExamDao().getParticipation(examId, "s1")!!
        val p2 = db.sundayExamDao().getParticipation(examId, "s2")!!
        val p3 = db.sundayExamDao().getParticipation(examId, "s3")!!
        val p4 = db.sundayExamDao().getParticipation(examId, "s4")!!

        // s1 and s2 both tied for rank 1
        assertEquals("s1 must have rank 1", 1, p1.rank)
        assertEquals("s2 must have rank 1", 1, p2.rank)
        // s3 must have rank 3 (due to standard competition 1, 1, 3, 4 ranking)
        assertEquals("s3 must have rank 3", 3, p3.rank)
        // s4 must have rank 4
        assertEquals("s4 must have rank 4", 4, p4.rank)

        // Verify updated exam summary
        val updatedExam = db.sundayExamDao().getExamById(examId)!!
        assertEquals("Top score must be 180", 180, updatedExam.topScore)
        assertEquals("Total participants must be 4", 4, updatedExam.totalParticipants)
        assertEquals("Average score must be (180+180+160+120)/4 = 160", 160.0, updatedExam.averageScore, 0.1)
    }

    @Test
    fun test5_previousSundayComparison_andAnalytics() = runBlocking {
        val exam1Id = "prev_sunday"
        val exam2Id = "curr_sunday"
        val now = System.currentTimeMillis()

        val exam1 = SundayExamDefinitionEntity(
            id = exam1Id,
            title = "SUNDAY EXAM 1",
            scheduledStartTime = now - 14 * 86400000L,
            durationSeconds = 3000,
            resultReleaseTime = now - 14 * 86400000L + 3600000L,
            status = SundayExamPublicationStatus.RESULTS_PUBLISHED.name
        )
        val exam2 = SundayExamDefinitionEntity(
            id = exam2Id,
            title = "SUNDAY EXAM 2",
            scheduledStartTime = now - 7 * 86400000L,
            durationSeconds = 3000,
            resultReleaseTime = now - 7 * 86400000L + 3600000L,
            status = SundayExamPublicationStatus.RESULTS_PUBLISHED.name
        )
        db.sundayExamDao().insertExam(exam1)
        db.sundayExamDao().insertExam(exam2)

        // Student got 60% in exam1 and 80% in exam2
        db.sundayExamDao().insertOrUpdateParticipation(
            SundayExamParticipationEntity(
                examId = exam1Id,
                studentId = "test_student",
                sessionId = "sess_p1",
                score = 120,
                percentage = 60.0,
                status = StudentExamState.RESULT_PUBLISHED.name,
                createdAt = now - 14 * 86400000L + 3000000L
            )
        )
        db.sundayExamDao().insertOrUpdateParticipation(
            SundayExamParticipationEntity(
                examId = exam2Id,
                studentId = "test_student",
                sessionId = "sess_p2",
                score = 160,
                percentage = 80.0,
                status = StudentExamState.RESULT_PUBLISHED.name,
                createdAt = now - 7 * 86400000L + 3000000L
            )
        )

        val result = sundayExamService.getStudentExamResult(exam2Id, "test_student")
        assertNotNull("Result bundle must exist", result)
        assertTrue("Must have previous exam comparison", result!!.comparison.hasPreviousExam)
        assertEquals("Delta must be +20.0%", 20.0, result.comparison.deltaPercentage, 0.1)
        assertTrue("Display text must indicate increase", result.comparison.displayText.contains("+20.0%"))
    }

    @Test
    fun pendingSundayResultDoesNotExposeScoresBeforeRelease() = runBlocking {
        val releaseTime = 1_800_000_000_000L
        val exam = SundayExamDefinitionEntity(
            scheduledStartTime = releaseTime - 3_600_000L,
            resultReleaseTime = releaseTime,
            averageScore = 128.0,
            topScore = 160
        )
        db.sundayExamDao().insertExam(exam)
        db.sundayExamDao().insertOrUpdateParticipation(
            SundayExamParticipationEntity(
                examId = exam.id,
                studentId = "Sunday-timing-test",
                sessionId = "Sunday-timing-session",
                status = StudentExamState.SUBMITTED.name,
                score = 160,
                correctCount = 40,
                percentage = 80.0,
                rank = 1,
                submittedAt = releaseTime - 1_200_000L
            )
        )

        val pending = requireNotNull(sundayExamService.getStudentExamResult(
            exam.id, "Sunday-timing-test", currentTime = releaseTime - 1L
        ))
        assertFalse(pending.isResultReleased)
        assertEquals(1L, pending.countdownSeconds)
        assertEquals(0, pending.participation.score)
        assertEquals(0, pending.participation.correctCount)
        assertEquals(0, pending.participation.rank)
        assertEquals(0, pending.exam.topScore)
        assertNull(pending.assessmentResult)
        assertTrue(pending.allChapterMetrics.isEmpty())
        assertTrue(pending.attentionConcepts.isEmpty())

        val published = requireNotNull(sundayExamService.getStudentExamResult(
            exam.id, "Sunday-timing-test", currentTime = releaseTime
        ))
        assertTrue(published.isResultReleased)
        assertEquals(0L, published.countdownSeconds)
        assertEquals(160, published.participation.score)
        assertEquals(40, published.participation.correctCount)
        assertEquals(1, published.participation.rank)
        assertEquals(160, published.exam.topScore)
    }

    @Test
    fun preparesOneFullNeetPaperAndCapsLateStartsAtOfficialClose() = runBlocking {
        val date = java.time.LocalDate.parse("2026-12-13")
        val opensAt = java.time.Instant.parse("2026-12-13T05:30:00Z").toEpochMilli()
        val closesAt = opensAt + 10_800_000L
        val releaseAt = closesAt + 1_800_000L
        repository.seedPhysicsBatch1OnDemand()

        val exam = repository.prepareFullNeetSundayExam(date, currentTime = opensAt - 1L)
        val repeated = repository.prepareFullNeetSundayExam(date, currentTime = opensAt - 1L)
        assertEquals(exam, repeated)
        assertEquals("NEET", exam.examType)
        assertEquals(180, exam.questionCount)
        assertEquals(releaseAt, exam.resultReleaseTime)

        val paperId = requireNotNull(exam.assessmentDefinitionId)
        val paper = requireNotNull(db.assessmentDao().getAssessmentById(paperId))
        assertEquals(720, paper.maximumMarks)
        assertEquals(closesAt, requireNotNull(paper.endTime))
        assertFalse(paper.isPublished)
        val links = db.assessmentDao().getQuestionsForAssessment(paperId)
        assertEquals(180, links.map { it.questionId }.distinct().size)
        assertFalse(runCatching {
            repository.startSundayExam(exam.id, "early", currentTime = opensAt - 1L)
        }.isSuccess)

        val late = repository.startSundayExam(exam.id, "late", currentTime = closesAt - 60_000L)
        assertEquals(closesAt, late.session.expiresAt)
        assertEquals(60L, late.remainingTimeSeconds)
        assertFalse(runCatching {
            repository.startSundayExam(exam.id, "closed", currentTime = closesAt)
        }.isSuccess)
    }

    @Test
    fun recoversExpiredSundayAttemptWithoutResubmittingOrChangingOtherLearner() = runBlocking {
        val date = java.time.LocalDate.parse("2026-12-13")
        val opensAt = java.time.Instant.parse("2026-12-13T05:30:00Z").toEpochMilli()
        val closesAt = opensAt + 10_800_000L
        repository.seedPhysicsBatch1OnDemand()
        val exam = repository.prepareFullNeetSundayExam(date, currentTime = opensAt - 1L)
        val first = repository.startSundayExam(exam.id, "recover_a", currentTime = opensAt)
        val resumed = repository.startSundayExam(exam.id, "recover_a", currentTime = opensAt + 60_000L)
        assertEquals(first.session.id, resumed.session.id)
        assertEquals(first.session.expiresAt, resumed.session.expiresAt)
        val other = repository.startSundayExam(exam.id, "recover_b", currentTime = opensAt)
        sundayExamService.recoverExpiredAttempts("recover_a", closesAt - 1L)
        assertEquals(StudentExamState.STARTED.name, db.sundayExamDao().getParticipation(exam.id, "recover_a")?.status)
        sundayExamService.recoverExpiredAttempts("recover_a", closesAt)
        val recovered = requireNotNull(db.sundayExamDao().getParticipation(exam.id, "recover_a"))
        assertEquals(StudentExamState.AUTO_SUBMITTED.name, recovered.status)
        val result = requireNotNull(db.assessmentDao().getResultForSessionSync(first.session.id))
        sundayExamService.recoverExpiredAttempts("recover_a", closesAt + 60_000L)
        assertEquals(recovered, db.sundayExamDao().getParticipation(exam.id, "recover_a"))
        assertEquals(result.id, db.assessmentDao().getResultForSessionSync(first.session.id)?.id)
        assertEquals(AssessmentStatus.IN_PROGRESS.name, db.assessmentDao().getSessionById(other.session.id)?.status)
    }

}
