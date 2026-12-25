package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.AdaptiveTeachingMode
import com.example.data.model.InstructionalState
import com.example.data.remote.GeminiClient
import com.example.data.repository.AITeacherAgent
import com.example.data.repository.AdaptiveMasteryService
import com.example.data.repository.AdaptiveMistakeDiagnosisService
import com.example.data.repository.AdaptivePrerequisiteService
import com.example.data.repository.AdaptiveQuestionSelectionService
import com.example.data.repository.AdaptiveReadinessService
import com.example.data.repository.AdaptiveSpacedRepetitionService
import com.example.data.repository.NextBestActionService
import com.example.data.repository.TeachingEngineRepository
import com.example.data.repository.TeachingStrategyService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LearnerDataIsolationRegressionTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: TeachingEngineRepository
    private lateinit var agent: AITeacherAgent

    @Before
    fun setUp() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        repository = TeachingEngineRepository(db)
        repository.initializeSeedDataIfNeeded()

        val prerequisiteService = AdaptivePrerequisiteService(db)
        val spacedRepetitionService = AdaptiveSpacedRepetitionService(db)
        val masteryService = AdaptiveMasteryService(db)
        val mistakeService = AdaptiveMistakeDiagnosisService(db, prerequisiteService)
        val questionSelectionService = AdaptiveQuestionSelectionService(db, spacedRepetitionService)
        val readinessService = AdaptiveReadinessService(db, spacedRepetitionService, prerequisiteService)
        val strategyService = TeachingStrategyService()
        val nextBestActionService = NextBestActionService(
            db,
            prerequisiteService,
            questionSelectionService,
            spacedRepetitionService
        )

        agent = AITeacherAgent(
            db = db,
            masteryService = masteryService,
            mistakeDiagnosisService = mistakeService,
            prerequisiteService = prerequisiteService,
            spacedRepetitionService = spacedRepetitionService,
            questionSelectionService = questionSelectionService,
            readinessService = readinessService,
            strategyService = strategyService,
            nextBestActionService = nextBestActionService,
            geminiClient = GeminiClient()
        )
    }

    @After
    fun tearDown() {
        db.close()
    }


    @Test
    fun repositorySessionFlowsAreScopedToRequestedLearner() = runBlocking {
        val learnerA = "flow_learner_A"
        val learnerB = "flow_learner_B"
        agent.startSession("concept_calvin_cycle", studentId = learnerA, durationMinutes = 10)
        agent.startSession("concept_calvin_cycle", studentId = learnerB, durationMinutes = 10)

        val sessionsA = repository.allTeachingSessions(learnerA).first()
        val sessionsB = repository.allTeachingSessions(learnerB).first()

        assertTrue(sessionsA.isNotEmpty())
        assertTrue(sessionsB.isNotEmpty())
        assertTrue(sessionsA.all { it.studentId == learnerA })
        assertTrue(sessionsB.all { it.studentId == learnerB })
    }

    @Test
    fun missingLearnerProfileCanBeCreatedWithoutReplacingExistingExamChoice() = runBlocking {
        val learnerId = "profile_lifecycle_learner"
        assertEquals(null, repository.getProfileSync(learnerId))

        repository.updateProfile(
            targetExam = "JEE_MAIN",
            fullName = "JEE Learner",
            learnerId = learnerId
        )
        val created = repository.getProfileSync(learnerId)
        assertEquals("JEE_MAIN", created?.targetExam)
        assertEquals("JEE Main Mathematics", created?.targetSubject)

        repository.updateProfile(
            targetExam = created?.targetExam ?: "NEET",
            fullName = created?.fullName ?: "NEET Aspirant",
            learnerId = learnerId
        )
        assertEquals("JEE_MAIN", repository.getProfileSync(learnerId)?.targetExam)
    }

    private suspend fun expectSecurityException(action: suspend () -> Unit) {
        var rejected = false
        try {
            action()
        } catch (_: SecurityException) {
            rejected = true
        }
        assertTrue("Cross-learner access must be rejected", rejected)
    }

    @Test
    fun anotherLearnerCannotReadOrMutateTeachingSession() = runBlocking {
        val learnerA = "isolation_learner_A"
        val learnerB = "isolation_learner_B"
        val conceptId = "concept_calvin_cycle"
        val session = agent.startSession(
            conceptId = conceptId,
            requestedMode = AdaptiveTeachingMode.STANDARD,
            studentId = learnerA,
            durationMinutes = 10
        ).session

        expectSecurityException {
            agent.answerLearnerQuery(session.id, "Explain the concept", learnerB)
        }
        expectSecurityException {
            agent.evaluateAnswer(
                sessionId = session.id,
                questionId = "q_calvin_rubisco",
                selectedOptionId = "opt_wrong_1",
                studentId = learnerB
            )
        }
        expectSecurityException {
            agent.transitionState(session.id, learnerB, InstructionalState.COMPLETED)
        }
        expectSecurityException {
            agent.executeSocraticStep(session.id, learnerB, 0, "student response")
        }
        expectSecurityException {
            agent.endSession(session.id, learnerB)
        }

        val unchangedSession = db.teachingSessionDao().getSessionById(session.id)
        assertEquals(learnerA, unchangedSession?.studentId)
        assertEquals(session.currentState, unchangedSession?.currentState)
        assertTrue(db.teachingInteractionDao().getInteractionsForSessionSync(session.id).isEmpty())
        assertTrue(db.teachingOutcomeDao().getOutcomesForStudentSync(learnerB).isEmpty())
        assertTrue(db.learnerDao().getLast10AttemptsForConcept(conceptId, learnerB).isEmpty())
    }
}
