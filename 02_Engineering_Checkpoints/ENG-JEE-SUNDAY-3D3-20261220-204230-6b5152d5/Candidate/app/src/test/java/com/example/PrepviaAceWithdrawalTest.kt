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
class PrepviaAceWithdrawalTest {
    private suspend fun denied(block:suspend ()->Unit) { try { block(); fail("Expected rejection") } catch (_:IllegalArgumentException) {} }
    private fun sha(s:String)=MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8)).joinToString(""){ "%02x".format(it.toInt() and 255) }
    @Test fun quarantineAndRetirePreservesRecords() = runBlocking {
        val db=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java).build()
        try {
            TeachingEngineRepository(db,GeminiClient()).initializeSeedDataIfNeeded()
            val raw=requireNotNull(javaClass.getResourceAsStream("/ace/bulk-draft-v2.json")).bufferedReader().use { it.readText() }
            val id=JSONObject(raw).getString("packageId"); val digest=sha(raw)
            val legacy=db.questionDao().getActiveQuestions().first().associateBy { it.id }
            val legacyNotes=db.conceptContentDao().getAllPublishedContents().first().associateBy { it.id }
            val c=AceStagingPublicationController(db); val g=db.aceGovernanceDao()
            g.insertReviewer(AceAcademicReviewerEntity("r","subj_chem","REVIEWER",true))
            g.insertReviewer(AceAcademicReviewerEntity("p","subj_chem","PUBLISHER",true))
            g.insertReviewer(AceAcademicReviewerEntity("wrong","subj_bio","PUBLISHER",true))
            g.insertReviewer(AceAcademicReviewerEntity("disabled","subj_chem","PUBLISHER",false))
            val hash=c.intake(raw,digest,"author")
            denied { c.withdraw(id,digest,"p","quarantined","Not published") }
            c.review(id,digest,hash,"r","APPROVE","Synthetic evidence only")
            c.publish(id,digest,"p")
            val members=db.acePublicationDao().members(id)
            val questions=members.filter { it.recordType=="question" }.associate { it.recordId to requireNotNull(db.questionDao().getQuestionByIdSync(it.recordId)) }
            val options=questions.keys.associateWith { db.questionOptionDao().getOptionsForQuestionSync(it) }
            val notes=db.conceptContentDao().getAllPublishedContents().first().filter { n -> members.any { it.recordType=="note" && it.recordId==n.id } }.associateBy { it.id }
            for(actor in listOf("r","wrong","disabled","unknown")) denied { c.withdraw(id,digest,actor,"quarantined","Synthetic concern") }
            denied { c.withdraw(id,digest,"p","quarantined","") }
            denied { c.withdraw(id,"0".repeat(64),"p","quarantined","Wrong digest") }
            assertEquals(legacy.keys+questions.keys,db.questionDao().getActiveQuestions().first().map { it.id }.toSet())
            c.withdraw(id,digest,"p","quarantined","Synthetic concern")
            assertEquals(legacy,db.questionDao().getActiveQuestions().first().associateBy { it.id })
            assertEquals(legacyNotes,db.conceptContentDao().getAllPublishedContents().first().associateBy { it.id })
            denied { c.withdraw(id,digest,"p","quarantined","Repeat") }
            denied { c.publish(id,digest,"p") }
            c.withdraw(id,digest,"p","retired","Synthetic retirement")
            for((qid,q) in questions) {
                assertEquals(q.copy(status="retired"),db.questionDao().getQuestionByIdSync(qid))
                assertEquals(options[qid],db.questionOptionDao().getOptionsForQuestionSync(qid))
            }
            val allNotes=db.conceptContentDao().getAllContents().first().associateBy { it.id }
            for((nid,n) in notes) assertEquals(n.copy(status="retired"),allNotes[nid])
            assertEquals(members,db.acePublicationDao().members(id))
            val events=db.acePublicationDao().events(id,1)
            assertEquals(4,events.size)
            assertEquals("Synthetic concern",JSONObject(events.single { it.kind.startsWith("QUARANTINED:") }.kind.substringAfter(':')).getString("reason"))
            assertEquals("Synthetic retirement",JSONObject(events.single { it.kind.startsWith("RETIRED:") }.kind.substringAfter(':')).getString("reason"))
            assertEquals(legacy,db.questionDao().getActiveQuestions().first().associateBy { it.id })
            assertEquals(legacyNotes,db.conceptContentDao().getAllPublishedContents().first().associateBy { it.id })
            denied { c.publish(id,digest,"p") }
        } finally { db.close() }
    }
    @Test fun directRepositoryPublicationDeniedAndCustomDraftHidden() = runBlocking {
        val db=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java).build()
        try {
            val repo=TeachingEngineRepository(db,GeminiClient()); repo.initializeSeedDataIfNeeded()
            val legacy=db.questionDao().getActiveQuestions().first().associateBy { it.id }
            val note=db.conceptContentDao().getAllPublishedContents().first().first()
            denied { repo.approveContent(note.id,"Fake reviewer") }
            denied { repo.publishContent(note.id) }
            denied { repo.saveContentEdits(note.copy(explanationStandard="Unreviewed edit")) }
            denied { repo.updateQuestionStatus(legacy.keys.first(),"verified") }
            val concept=legacy.values.first().conceptId
            val before=db.questionDao().getAllQuestionsSync().map { it.id }.toSet()
            denied { repo.addCustomQuestion(concept,"Synthetic question","Medium","Explanation",listOf("A" to true)) }
            assertEquals(before,db.questionDao().getAllQuestionsSync().map { it.id }.toSet())
            repo.addCustomQuestion(concept,"Synthetic question","Medium","Explanation",listOf("A" to true,"B" to false,"C" to false,"D" to false))
            val q=db.questionDao().getAllQuestionsSync().single { it.id !in before }
            assertEquals("draft",q.status); assertEquals("Manual draft",q.aiProvider)
            assertEquals(4,db.questionOptionDao().getOptionsForQuestionSync(q.id).size)
            denied { repo.updateQuestionStatus(q.id,"published") }
            val raw=requireNotNull(javaClass.getResourceAsStream("/ace/bulk-draft-v2.json")).bufferedReader().use { it.readText() }
            AceStagingPublicationController(db).intake(raw,sha(raw),"author")
            db.questionDao().updateQuestionStatus("ace_halo_q01","verified",null)
            assertEquals(legacy,db.questionDao().getActiveQuestions().first().associateBy { it.id })
        } finally { db.close() }
    }
}
