package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.remote.GeminiClient
import com.example.data.repository.TeachingEngineRepository
import com.example.data.repository.ChemistryNumericalLearningEngine
import com.example.data.model.QuestionWithOptions
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class PrepviaAcePracticeSafetyTest {
    @Test fun practiceSnapshotAndOptionValidation() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java).build()
        try {
            val repo = TeachingEngineRepository(db, GeminiClient()); repo.initializeSeedDataIfNeeded()
            val q = db.questionDao().getEligiblePublishedQuestionsSync().first { repo.isValidPracticeQuestion(it, db.questionOptionDao().getOptionsForQuestionSync(it.id)) }
            val opts = db.questionOptionDao().getOptionsForQuestionSync(q.id)
            val snapshot = listOf(QuestionWithOptions(q, opts))
            val correct = opts.single { it.isCorrect }
            assertTrue(repo.validatePracticeSnapshot(q.conceptId, snapshot, mapOf(q.id to correct.id)))
            assertFalse(repo.validatePracticeSnapshot(q.conceptId, snapshot, mapOf(q.id to "unknown-option")))
            assertFalse(repo.validatePracticeSnapshot(q.conceptId, snapshot + snapshot, emptyMap()))
            assertFalse(repo.isValidPracticeQuestion(q, opts.dropLast(1)))
            assertFalse(repo.isValidPracticeQuestion(q, opts.map { it.copy(text="same") }))
            val learner = "synthetic-practice"
            assertTrue(runCatching { repo.recordAdaptiveQuestionAttempt(learner,q.id,q.conceptId,"unknown-option",false) }.isFailure)
            assertTrue(runCatching { repo.recordAdaptiveQuestionAttempt(learner,q.id,q.conceptId,correct.id,false) }.isFailure)
            db.questionDao().updateQuestionStatus(q.id,"quarantined",null)
            assertFalse(repo.validatePracticeSnapshot(q.conceptId,snapshot,mapOf(q.id to correct.id)))
            assertTrue(runCatching { repo.recordAdaptiveQuestionAttempt(learner,q.id,q.conceptId,correct.id,true) }.isFailure)
            assertTrue(db.learnerDao().getAllAttemptsSync(learner).isEmpty())
        } finally { db.close() }
    }
    @Test fun numericalInputAndUnestablishedKeys() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java).build()
        try {
            val engine = ChemistryNumericalLearningEngine(db)
            val p = engine.getAllNumericalProblems().first()
            val learner = "synthetic-numerical"
            assertTrue(engine.evaluateNumericalAnswer(p,"4E-1","M",learner).isCorrect)
            for (bad in listOf("", "abc", "0,40", "NaN", "1/2")) {
                val result = engine.evaluateNumericalAnswer(p,bad,"M",learner)
                assertFalse(result.isCorrect); assertNull(result.detectedMistakeType)
            }
            assertFalse(engine.evaluateNumericalAnswer(p.copy(correctAnswer="1.00"),"1.00","M",learner).isCorrect)
            assertNull(engine.getNumericalProblemForConcept("unknown-concept"))
            assertTrue(db.mistakeDiagnosisDao().getAllDiagnosesSync(learner).isEmpty())
        } finally { db.close() }
    }
}
