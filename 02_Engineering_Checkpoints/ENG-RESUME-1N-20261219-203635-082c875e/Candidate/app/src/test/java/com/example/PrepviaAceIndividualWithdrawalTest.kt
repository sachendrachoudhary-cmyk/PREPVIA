package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ace.*
import com.example.data.local.AppDatabase
import com.example.data.remote.GeminiClient
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.json.JSONObject
import java.security.MessageDigest

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class PrepviaAceIndividualWithdrawalTest {
    private suspend fun denied(block:suspend ()->Unit) { try { block(); fail("Expected rejection") } catch (_:IllegalArgumentException) {} }
    private fun sha(s:String)=MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8)).joinToString(""){ "%02x".format(it.toInt() and 255) }
    @Test fun exactRecordWithdrawalAndVisibility() = runBlocking {
        val db=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java).build()
        try {
            TeachingEngineRepository(db,GeminiClient()).initializeSeedDataIfNeeded()
            val legacy=db.questionDao().getEligiblePublishedQuestionsSync().associateBy { it.id }
            val legacyNotes=db.conceptContentDao().getAllPublishedContents().first().associateBy { it.id }
            val raw=requireNotNull(javaClass.getResourceAsStream("/ace/bulk-draft-v2.json")).bufferedReader().use { it.readText() }
            val id=JSONObject(raw).getString("packageId"); val digest=sha(raw)
            val c=AceStagingPublicationController(db); val g=db.aceGovernanceDao()
            g.insertReviewer(AceAcademicReviewerEntity("r","subj_chem","REVIEWER",true))
            g.insertReviewer(AceAcademicReviewerEntity("p","subj_chem","PUBLISHER",true))
            g.insertReviewer(AceAcademicReviewerEntity("wrong","subj_bio","PUBLISHER",true))
            val hash=c.intake(raw,digest,"author")
            val members=db.acePublicationDao().members(id)
            val qid=members.first { it.recordType=="question" }.recordId
            val nid=members.first { it.recordType=="note" }.recordId
            val q=requireNotNull(db.questionDao().getQuestionByIdSync(qid))
            val n=db.conceptContentDao().getAllContents().first().single { it.id==nid }
            val options=db.questionOptionDao().getOptionsForQuestionSync(qid)
            // A forged published status without a publication event must not expose records.
            db.questionDao().updateQuestionStatus(qid,"published",null)
            db.conceptContentDao().updateContent(n.copy(status="published"))
            assertNull(db.questionDao().getEligiblePublishedQuestionSync(qid))
            assertTrue(db.questionDao().getActiveQuestions().first().none { it.id==qid })
            assertNull(db.conceptContentDao().getLatestPublishedContentForConceptSync(n.conceptId))
            db.questionDao().updateQuestionStatus(qid,"draft",null)
            db.conceptContentDao().updateContent(n)
            denied { c.withdrawRecord(id,digest,"p","question",qid,"quarantined","Before publish") }
            c.review(id,digest,hash,"r","APPROVE","Synthetic evidence only"); c.publish(id,digest,"p")
            val published=db.questionDao().getEligiblePublishedQuestionsSync().associateBy { it.id }
            val notes=db.conceptContentDao().getAllPublishedContents().first().associateBy { it.id }
            assertEquals(legacy.keys+members.filter { it.recordType=="question" }.map { it.recordId },published.keys)
            assertEquals(legacyNotes.keys+members.filter { it.recordType=="note" }.map { it.recordId },notes.keys)
            denied { c.withdrawRecord(id,digest,"wrong","question",qid,"quarantined","Wrong subject") }
            denied { c.withdrawRecord(id,digest,"p","question",legacy.keys.first(),"quarantined","Not owned") }
            denied { c.withdrawRecord(id,digest,"p","question",qid,"quarantined","") }
            c.withdrawRecord(id,digest,"p","question",qid,"quarantined","Synthetic concern")
            c.withdrawRecord(id,digest,"p","note",nid,"quarantined","Synthetic note concern")
            assertEquals(published-qid,db.questionDao().getEligiblePublishedQuestionsSync().associateBy { it.id })
            assertEquals(notes-nid,db.conceptContentDao().getAllPublishedContents().first().associateBy { it.id })
            denied { c.withdrawRecord(id,digest,"p","question",qid,"quarantined","Repeat") }
            // Status reset does not override the withdrawal journal.
            db.questionDao().updateQuestionStatus(qid,"published",null)
            db.conceptContentDao().updateContent(n.copy(status="published"))
            assertNull(db.questionDao().getEligiblePublishedQuestionSync(qid))
            assertNull(db.conceptContentDao().getLatestPublishedContentForConceptSync(n.conceptId))
            db.questionDao().updateQuestionStatus(qid,"quarantined",null)
            db.conceptContentDao().updateContent(n.copy(status="quarantined"))
            c.withdrawRecord(id,digest,"p","question",qid,"retired","Synthetic retirement")
            assertEquals(q.copy(status="retired"),db.questionDao().getQuestionByIdSync(qid))
            assertEquals(options,db.questionOptionDao().getOptionsForQuestionSync(qid))
            c.withdraw(id,digest,"p","quarantined","Package concern")
            assertEquals("retired",db.questionDao().getQuestionByIdSync(qid)?.status)
            assertEquals(legacy,db.questionDao().getEligiblePublishedQuestionsSync().associateBy { it.id })
            assertEquals(legacyNotes,db.conceptContentDao().getAllPublishedContents().first().associateBy { it.id })
            c.withdraw(id,digest,"p","retired","Package retirement")
            assertEquals(members,db.acePublicationDao().members(id))
            assertEquals(7,db.acePublicationDao().events(id,1).size)
            denied { c.publish(id,digest,"p") }
        } finally { db.close() }
    }
}
