package com.example
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.remote.GeminiClient
import com.example.data.repository.TeachingEngineRepository
import com.example.data.model.QuestionWithOptions
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class PrepviaAceAtomicPracticeTest {
 @Test fun batchRollbackOnLateInsertFailure() = runBlocking {
  val db=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java).build()
  try {
   val repo=TeachingEngineRepository(db,GeminiClient()); repo.initializeSeedDataIfNeeded()
   val pool=db.questionDao().getEligiblePublishedQuestionsSync().map { QuestionWithOptions(it,db.questionOptionDao().getOptionsForQuestionSync(it.id)) }.filter { repo.isValidPracticeQuestion(it.question,it.options) }.groupBy { it.question.conceptId }.values.first { it.size>=2 }.take(2)
   val learner="atomic-test"; val concept=pool.first().question.conceptId
   val answers=pool.associate { it.question.id to it.options.first { o -> !o.isCorrect }.id }
   assertTrue(runCatching { repo.submitPracticeBatch(learner,concept,pool,answers + (pool.last().question.id to "invalid")) }.isFailure)
   assertTrue(db.learnerDao().getAllAttemptsSync(learner).isEmpty())
   val escaped=pool.last().question.id.replace("'","''")
   db.openHelper.writableDatabase.execSQL("CREATE TRIGGER ace_test_fail_second BEFORE INSERT ON learner_attempts WHEN NEW.questionId='$escaped' BEGIN SELECT RAISE(ABORT,'synthetic late failure'); END")
   assertTrue(runCatching { repo.submitPracticeBatch(learner,concept,pool,answers) }.isFailure)
   assertTrue(db.learnerDao().getAllAttemptsSync(learner).isEmpty())
   assertTrue(db.mistakeBookDao().getUnresolvedMistakesSync(learner).isEmpty())
   assertTrue(db.mistakeDiagnosisDao().getAllDiagnosesSync(learner).isEmpty())
   db.openHelper.writableDatabase.execSQL("DROP TRIGGER ace_test_fail_second")
   assertEquals(0,repo.submitPracticeBatch(learner,concept,pool,answers))
   assertEquals(2,db.learnerDao().getAllAttemptsSync(learner).size)
   assertEquals(2,db.mistakeBookDao().getUnresolvedMistakesSync(learner).size)
   assertTrue(db.learnerDao().getAllAttemptsSync("other-learner").isEmpty())
  } finally { db.close() }
 }
}
