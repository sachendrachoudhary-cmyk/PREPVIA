package com.example
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ace.AceAssessmentSnapshotStore
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.remote.GeminiClient
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class PrepviaAceSnapshotScoringTest {
 @Test fun frozenPaperScoresOriginalKey() = runBlocking {
  val db=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java).build()
  try {
   val repo=TeachingEngineRepository(db,GeminiClient()); repo.initializeSeedDataIfNeeded()
   val q=db.questionDao().getEligiblePublishedQuestionsSync().first { q -> q.questionType.lowercase() in setOf("mcq","pyq") && q.prompt.isNotBlank() && q.explanation.isNotBlank() && db.questionOptionDao().getOptionsForQuestionSync(q.id).let { o -> o.size==4 && o.map { it.label }.toSet()==setOf("A","B","C","D") && o.count { it.isCorrect }==1 && o.map { it.text.trim() }.distinct().size==4 && o.none { it.text.isBlank() } } }
   val a=db.assessmentDao(); a.insertAssessment(AssessmentDefinitionEntity(id="frozen_test",title="Synthetic snapshot test",questionCount=1,maximumMarks=4))
   a.insertAssessmentQuestions(listOf(AssessmentQuestionEntity(assessmentId="frozen_test",questionId=q.id,conceptId=q.conceptId)))
   val snap=AceAssessmentSnapshotStore(db).capture("frozen_test",123L)
   val correct=snap.options.single { it.isCorrect }
   val engine=repo.assessmentEngineService
   val session=engine.startOrResumeSession("frozen_test","synthetic_learner").session
   var rejected=false; try { engine.saveAnswer(session.id,q.id,"not-an-option") } catch(e:IllegalArgumentException){ rejected=true }; assertTrue(rejected)
   engine.saveAnswer(session.id,q.id,correct.optionId)
   db.openHelper.writableDatabase.execSQL("UPDATE question_options SET isCorrect=CASE WHEN id=? THEN 1 ELSE 0 END WHERE questionId=?",arrayOf(snap.options.first { !it.isCorrect }.optionId,q.id))
   db.questionDao().updateQuestion(q.copy(prompt="Changed question",explanation="Changed explanation"))
   val resumed=engine.startOrResumeSession("frozen_test","synthetic_learner")
   assertEquals(q.prompt,resumed.questions.single().question.prompt)
   val result=engine.submitAssessment(session.id); assertEquals(4,result.result.score); assertEquals(correct.optionId,result.reviewItems.single().correctOption?.id)
   assertEquals(q.explanation,result.reviewItems.single().explanation)
   assertEquals(4,engine.submitAssessment(session.id).result.score)
  } finally { db.close() }
 }
 @Test fun corruptedSnapshotCannotStart() = runBlocking {
  val db=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java).build()
  try {
   val repo=TeachingEngineRepository(db,GeminiClient()); repo.initializeSeedDataIfNeeded()
   val q=db.questionDao().getEligiblePublishedQuestionsSync().first { q -> q.questionType.lowercase() in setOf("mcq","pyq") && q.prompt.isNotBlank() && q.explanation.isNotBlank() && db.questionOptionDao().getOptionsForQuestionSync(q.id).let { o -> o.size==4 && o.map { it.label }.toSet()==setOf("A","B","C","D") && o.count { it.isCorrect }==1 && o.map { it.text.trim() }.distinct().size==4 && o.none { it.text.isBlank() } } }
   val a=db.assessmentDao(); a.insertAssessment(AssessmentDefinitionEntity(id="bad_snapshot",title="Synthetic",questionCount=1,maximumMarks=4))
   a.insertAssessmentQuestions(listOf(AssessmentQuestionEntity(assessmentId="bad_snapshot",questionId=q.id,conceptId=q.conceptId)))
   AceAssessmentSnapshotStore(db).capture("bad_snapshot",123L)
   db.openHelper.writableDatabase.execSQL("UPDATE ace_assessment_question_snapshots SET prompt='tampered' WHERE assessmentId='bad_snapshot'")
   var rejected=false; try { repo.assessmentEngineService.startOrResumeSession("bad_snapshot","synthetic_learner") } catch(e:IllegalStateException){ rejected=true }; assertTrue(rejected)
   assertNull(a.getLatestSessionForAssessment("bad_snapshot","synthetic_learner"))
  } finally { db.close() }
 }
}
