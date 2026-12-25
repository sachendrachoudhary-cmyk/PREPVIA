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
class PrepviaAceStudentVisibilityTest {
    private fun sha(s:String)=MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8)).joinToString(""){ "%02x".format(it.toInt() and 255) }
    @Test fun sharedInventoryAndExamRetrievalUsePublicationEvidence() = runBlocking {
        val db=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java).build()
        try {
            val repo=TeachingEngineRepository(db,GeminiClient()); repo.initializeSeedDataIfNeeded()
            val legacy=repo.allQuestions.first().map { it.id }.toSet()
            assertTrue(legacy.isNotEmpty())
            val examLegacy=repo.getQuestionsForExam("NEET").map { it.id }.toSet()
            assertTrue(examLegacy.isNotEmpty())
            val raw=requireNotNull(javaClass.getResourceAsStream("/ace/bulk-draft-v2.json")).bufferedReader().use { it.readText() }
            val id=JSONObject(raw).getString("packageId"); val digest=sha(raw)
            val c=AceStagingPublicationController(db); val g=db.aceGovernanceDao()
            g.insertReviewer(AceAcademicReviewerEntity("r","subj_chem","REVIEWER",true))
            g.insertReviewer(AceAcademicReviewerEntity("p","subj_chem","PUBLISHER",true))
            val hash=c.intake(raw,digest,"author")
            val ids=db.acePublicationDao().members(id).filter { it.recordType=="question" }.map { it.recordId }.toSet()
            assertTrue(ids.isNotEmpty())
            assertTrue(repo.observeInternalQuestionInventory().first().map { it.id }.containsAll(ids))
            assertEquals(legacy,repo.allQuestions.first().map { it.id }.toSet())
            assertEquals(examLegacy,repo.getQuestionsForExam("NEET").map { it.id }.toSet())
            val qid=ids.first()
            db.questionDao().updateQuestionStatus(qid,"published",null)
            assertFalse(repo.allQuestions.first().any { it.id==qid })
            assertFalse(repo.getQuestionsForExam("NEET").any { it.id==qid })
            db.questionDao().updateQuestionStatus(qid,"draft",null)
            c.review(id,digest,hash,"r","APPROVE","Synthetic evidence only"); c.publish(id,digest,"p")
            assertEquals(legacy+ids,repo.allQuestions.first().map { it.id }.toSet())
            assertTrue(repo.getQuestionsForExam("NEET").map { it.id }.containsAll(ids))
            c.withdrawRecord(id,digest,"p","question",qid,"quarantined","Synthetic concern")
            db.questionDao().updateQuestionStatus(qid,"published",null)
            assertEquals(legacy+ids-qid,repo.allQuestions.first().map { it.id }.toSet())
            assertFalse(repo.getQuestionsForExam("NEET").any { it.id==qid })
            assertTrue(repo.observeInternalQuestionInventory().first().any { it.id==qid })
        } finally { db.close() }
    }
    @Test fun conceptDetailsDefaultToGuardedVisibility() = runBlocking {
        val db=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java).build()
        try {
            val repo=TeachingEngineRepository(db,GeminiClient()); repo.initializeSeedDataIfNeeded()
            val raw=requireNotNull(javaClass.getResourceAsStream("/ace/bulk-draft-v2.json")).bufferedReader().use { it.readText() }
            val id=JSONObject(raw).getString("packageId"); val digest=sha(raw)
            val c=AceStagingPublicationController(db); val g=db.aceGovernanceDao()
            g.insertReviewer(AceAcademicReviewerEntity("r","subj_chem","REVIEWER",true))
            g.insertReviewer(AceAcademicReviewerEntity("p","subj_chem","PUBLISHER",true))
            val hash=c.intake(raw,digest,"author")
            val nid=db.acePublicationDao().members(id).first { it.recordType=="note" }.recordId
            val n=db.conceptContentDao().getAllContents().first().single { it.id==nid }
            val cid=n.conceptId
            suspend fun student()=requireNotNull(repo.observeConceptDetails(cid,"synthetic-learner").first())
            assertNull(student().content); assertTrue(student().questions.isEmpty())
            assertEquals(nid,repo.observeConceptDetails(cid,"synthetic-learner",publishedOnly=false).first()?.content?.id)
            db.conceptContentDao().updateContent(n.copy(status="published"))
            assertNull(student().content)
            db.conceptContentDao().updateContent(n)
            c.review(id,digest,hash,"r","APPROVE","Synthetic evidence only"); c.publish(id,digest,"p")
            assertEquals(nid,student().content?.id)
            assertTrue(student().questions.isNotEmpty())
            c.withdrawRecord(id,digest,"p","note",nid,"quarantined","Synthetic concern")
            db.conceptContentDao().updateContent(n.copy(status="published"))
            assertNull(student().content)
            assertEquals(nid,repo.observeConceptDetails(cid,"synthetic-learner",publishedOnly=false).first()?.content?.id)
        } finally { db.close() }
    }
}
