package com.example
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ace.*
import com.example.data.local.*
import com.example.data.model.*
import com.example.data.remote.GeminiClient
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class PrepviaAceAssessmentSnapshotTest {
 private suspend fun denied(block:suspend ()->Unit) { var rejected=false; try { block() } catch(e:IllegalArgumentException){ rejected=true } catch(e:IllegalStateException){ rejected=true }; assertTrue(rejected) }
 @Test fun actualV14MigrationAndReopen() = runBlocking {
  val src=File(requireNotNull(System.getenv("ACE_V14_FIXTURE"))); val f=File.createTempFile("ace_v15_",".db"); src.copyTo(f,overwrite=true)
  try {
   val old=SQLiteDatabase.openDatabase(f.absolutePath,null,SQLiteDatabase.OPEN_READONLY); try { assertEquals(14,old.version) } finally { old.close() }
   fun open()=Room.databaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java,f.absolutePath).addMigrations(*DatabaseMigrations.ALL_MIGRATIONS).build()
   repeat(2) {
    val db=open(); try {
     assertEquals(15,db.openHelper.writableDatabase.version)
     val a=db.assessmentDao(); assertEquals("Synthetic historical fixture",a.getAssessmentById("ace_v14_paper")?.title)
     assertEquals("ace_v14_link",a.getQuestionsForAssessment("ace_v14_paper").single().id)
     assertEquals("ace_v14_fixture",a.getSessionById("ace_v14_session")?.studentId)
     assertEquals("synthetic_choice",a.getAttemptsForSessionSync("ace_v14_session").single().selectedOptionId)
     assertEquals(4,a.getResultForSessionSync("ace_v14_session")?.score)
     assertNotNull(db.learnerProfileDao().getProfileSync("ace_v14_fixture"))
     val store=AceAssessmentSnapshotStore(db); assertNull(store.read("ace_v14_paper")); denied { store.capture("ace_v14_paper",123L) }
    } finally { db.close() }
   }
  } finally { SQLiteDatabase.deleteDatabase(f) }
 }
 @Test fun captureIntegrityAndReopen() = runBlocking {
  val f=File.createTempFile("ace_snapshot_",".db"); f.delete()
  fun open()=Room.databaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java,f.absolutePath).build()
  try {
   val db=open(); val captured=try {
    TeachingEngineRepository(db,GeminiClient()).initializeSeedDataIfNeeded()
    val q=db.questionDao().getEligiblePublishedQuestionsSync().first { q -> q.questionType.uppercase() in setOf("MCQ","PYQ") && q.explanation.isNotBlank() && db.questionOptionDao().getOptionsForQuestionSync(q.id).let { o -> o.size==4 && o.map { it.label }.toSet()==setOf("A","B","C","D") && o.count { it.isCorrect }==1 && o.map { it.text.trim() }.distinct().size==4 && o.none { it.text.isBlank() } } }
    val a=db.assessmentDao(); a.insertAssessment(AssessmentDefinitionEntity(id="snap",title="Synthetic",questionCount=1,maximumMarks=4))
    a.insertAssessmentQuestions(listOf(AssessmentQuestionEntity(id="snap_link",assessmentId="snap",questionId=q.id,conceptId=q.conceptId)))
    val store=AceAssessmentSnapshotStore(db); val snapshot=store.capture("snap",123L); denied { store.capture("snap",124L) }
    db.questionDao().updateQuestionStatus(q.id,"quarantined",null)
    assertEquals(snapshot.header,store.read("snap")?.header)
    assertEquals(snapshot.questions,store.read("snap")?.questions)
    snapshot
   } finally { db.close() }
   val reopened=open(); try {
    val store=AceAssessmentSnapshotStore(reopened); assertEquals(captured.header,store.read("snap")?.header); assertEquals(captured.options.toSet(),store.read("snap")?.options?.toSet())
    reopened.openHelper.writableDatabase.execSQL("UPDATE ace_assessment_question_snapshots SET prompt='tampered' WHERE assessmentId='snap'")
    denied { store.read("snap") }
   } finally { reopened.close() }
  } finally { SQLiteDatabase.deleteDatabase(f) }
 }
}
