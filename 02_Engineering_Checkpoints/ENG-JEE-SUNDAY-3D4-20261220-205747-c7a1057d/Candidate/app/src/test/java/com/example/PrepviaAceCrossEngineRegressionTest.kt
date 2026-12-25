package com.example
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ace.AceAssessmentSnapshotStore
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.remote.GeminiClient
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class PrepviaAceCrossEngineRegressionTest {
 @Test fun withdrawalPreservesFrozenScoreButBlocksNewPractice() = runBlocking {
  val db=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java).build()
  try {
   val repo=TeachingEngineRepository(db,GeminiClient()); repo.initializeSeedDataIfNeeded()
   val item=db.questionDao().getEligiblePublishedQuestionsSync().map { QuestionWithOptions(it,db.questionOptionDao().getOptionsForQuestionSync(it.id)) }.first { repo.isValidPracticeQuestion(it.question,it.options) && it.question.explanation.isNotBlank() }
   val q=item.question; val correct=item.options.single { it.isCorrect }
   val a=db.assessmentDao(); a.insertAssessment(AssessmentDefinitionEntity(id="cross_engine",title="Synthetic cross-engine test",questionCount=1,maximumMarks=4))
   a.insertAssessmentQuestions(listOf(AssessmentQuestionEntity(assessmentId="cross_engine",questionId=q.id,conceptId=q.conceptId)))
   AceAssessmentSnapshotStore(db).capture("cross_engine",123L)
   val engine=repo.assessmentEngineService
   val session=engine.startOrResumeSession("cross_engine","cross-exam").session
   engine.saveAnswer(session.id,q.id,correct.id)
   db.questionDao().updateQuestion(q.copy(status="quarantined"))
   assertFalse(repo.allQuestions.first().any { it.id==q.id })
   assertTrue(runCatching { repo.submitPracticeBatch("cross-practice",q.conceptId,listOf(item),mapOf(q.id to correct.id)) }.isFailure)
   assertTrue(db.learnerDao().getAllAttemptsSync("cross-practice").isEmpty())
   assertEquals(4,engine.submitAssessment(session.id).result.score)
   assertEquals(4,engine.submitAssessment(session.id).result.score)
   assertTrue(db.learnerDao().getAllAttemptsSync("cross-exam").isEmpty())
  } finally { db.close() }
 }
 @Test fun mistakeVisibilityFollowsEligibilityWithoutDeletingHistory() = runBlocking {
  val db=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java).build()
  try {
   val repo=TeachingEngineRepository(db,GeminiClient()); repo.initializeSeedDataIfNeeded()
   val item=db.questionDao().getEligiblePublishedQuestionsSync().map { QuestionWithOptions(it,db.questionOptionDao().getOptionsForQuestionSync(it.id)) }.first { repo.isValidPracticeQuestion(it.question,it.options) }
   val q=item.question; val wrong=item.options.first { !it.isCorrect }; val learner="cross-mistakes"
   assertEquals(0,repo.submitPracticeBatch(learner,q.conceptId,listOf(item),mapOf(q.id to wrong.id)))
   assertEquals(1,repo.observeMistakesWithDetails(learner).first().size)
   assertTrue(repo.observeMistakesWithDetails("other-cross-learner").first().isEmpty())
   db.openHelper.writableDatabase.execSQL("UPDATE question_options SET isCorrect=CASE WHEN id=? THEN 1 ELSE 0 END WHERE questionId=?",arrayOf(wrong.id,q.id))
   assertTrue(repo.observeMistakesWithDetails(learner).first().isEmpty())
   assertEquals(1,db.mistakeBookDao().getUnresolvedMistakesSync(learner).size)
   assertTrue(runCatching { repo.submitPracticeBatch(learner,q.conceptId,listOf(item),mapOf(q.id to wrong.id)) }.isFailure)
   assertEquals(1,db.learnerDao().getAllAttemptsSync(learner).size)
  } finally { db.close() }
 }
}
