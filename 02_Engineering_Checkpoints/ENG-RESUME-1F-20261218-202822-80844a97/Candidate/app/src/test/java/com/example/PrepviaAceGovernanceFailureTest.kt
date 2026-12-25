package com.example

import android.content.Context
import androidx.room.Room
import androidx.room.withTransaction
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
class PrepviaAceGovernanceFailureTest {
    private suspend fun denied(block:suspend ()->Unit) {
        try { block(); fail("Expected rejection") } catch (_:IllegalArgumentException) {}
    }
    private suspend fun injectedFailure(block:suspend ()->Unit) {
        try { block(); fail("Expected injected SQL failure") }
        catch(e:Exception) {
            assertTrue("Unexpected exception: $e", generateSequence<Throwable>(e) { it.cause }.any { it.message?.contains("ACE_JK_INJECTED")==true })
        }
    }
    private suspend fun sql(db:AppDatabase, statement:String) = db.withTransaction {
        db.openHelper.writableDatabase.execSQL(statement)
    }
    private suspend fun scenario(block:suspend (AppDatabase,AceStagingPublicationController,String,String,String)->Unit) {
        val db=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java).build()
        try {
            TeachingEngineRepository(db,GeminiClient()).initializeSeedDataIfNeeded()
            val raw=requireNotNull(javaClass.getResourceAsStream("/ace/bulk-draft-v2.json")).bufferedReader().use { it.readText() }
            val id=JSONObject(raw).getString("packageId")
            val digest=MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8)).joinToString(""){ "%02x".format(it.toInt() and 255) }
            val g=db.aceGovernanceDao()
            g.insertReviewer(AceAcademicReviewerEntity("r","subj_chem","REVIEWER",true))
            g.insertReviewer(AceAcademicReviewerEntity("p","subj_chem","PUBLISHER",true))
            val c=AceStagingPublicationController(db)
            val snapshot=c.intake(raw,digest,"author")
            block(db,c,id,digest,snapshot)
        } finally { db.close() }
    }
    @Test fun rejectedAndCorrectionDecisionsNeverPublish() = runBlocking {
        for (decision in listOf("REJECT","REQUEST_CORRECTION")) scenario { db,c,id,digest,snapshot ->
            val before=db.questionDao().getEligiblePublishedQuestionsSync().associateBy { it.id }
            val notes=db.conceptContentDao().getAllPublishedContents().first().associateBy { it.id }
            c.review(id,digest,snapshot,"r",decision,"Synthetic negative decision")
            denied { c.publish(id,digest,"p") }
            denied { c.review(id,digest,snapshot,"r","APPROVE","Attempt to replace decision") }
            assertEquals(decision,db.acePublicationDao().approval(id,1)?.decision)
            assertNull(db.acePublicationDao().event(id,1,"PUBLISH"))
            assertEquals(before,db.questionDao().getEligiblePublishedQuestionsSync().associateBy { it.id })
            assertEquals(notes,db.conceptContentDao().getAllPublishedContents().first().associateBy { it.id })
        }
    }
    @Test fun revokedReviewerAndMissingMembershipBlockPublication() = runBlocking {
        scenario { db,c,id,digest,snapshot ->
            c.review(id,digest,snapshot,"r","APPROVE","Synthetic evidence")
            sql(db,"UPDATE ace_reviewers SET enabled=0 WHERE reviewerId='r'")
            assertNull(db.aceGovernanceDao().activeReviewer("r","subj_chem","REVIEWER"))
            denied { c.publish(id,digest,"p") }
            sql(db,"UPDATE ace_reviewers SET enabled=1 WHERE reviewerId='r'")
            val member=db.acePublicationDao().members(id).first { it.recordType=="question" }
            sql(db,"DELETE FROM ace_package_membership WHERE recordType='question' AND recordId='${member.recordId}'")
            denied { c.publish(id,digest,"p") }
            assertNull(db.acePublicationDao().event(id,1,"PUBLISH"))
            db.aceGovernanceDao().insertMembership(member)
            c.publish(id,digest,"p")
            assertNotNull(db.acePublicationDao().event(id,1,"PUBLISH"))
        }
    }
    @Test fun changedNoteInvalidatesApproval() = runBlocking {
        scenario { db,c,id,digest,snapshot ->
            c.review(id,digest,snapshot,"r","APPROVE","Synthetic evidence")
            val member=db.acePublicationDao().members(id).first { it.recordType=="note" }
            val note=db.conceptContentDao().getAllContents().first().single { it.id==member.recordId }
            db.conceptContentDao().updateContent(note.copy(explanationStandard=note.explanationStandard+" changed"))
            denied { c.publish(id,digest,"p") }
            assertNull(db.acePublicationDao().event(id,1,"PUBLISH"))
            assertNull(db.conceptContentDao().getLatestPublishedContentForConceptSync(note.conceptId))
            db.conceptContentDao().updateContent(note)
            c.publish(id,digest,"p")
            assertEquals(note.copy(status="published"),db.conceptContentDao().getLatestPublishedContentForConceptSync(note.conceptId))
        }
    }
    @Test fun lateJournalFailureRollsBackPublicationAndWithdrawal() = runBlocking {
        scenario { db,c,id,digest,snapshot ->
            c.review(id,digest,snapshot,"r","APPROVE","Synthetic evidence")
            val members=db.acePublicationDao().members(id)
            val qids=members.filter { it.recordType=="question" }.map { it.recordId }
            suspend fun questions()=qids.map { requireNotNull(db.questionDao().getQuestionByIdSync(it)) }
            suspend fun options()=qids.map { db.questionOptionDao().getOptionsForQuestionSync(it) }
            suspend fun notes()=db.conceptContentDao().getAllContents().first().associateBy { it.id }
            suspend fun active()=db.questionDao().getEligiblePublishedQuestionsSync().associateBy { it.id }
            val originalQ=questions(); val originalN=notes(); val originalO=options(); val originalActive=active()
            val originalEvents=db.acePublicationDao().events(id,1)
            sql(db,"CREATE TRIGGER ace_jk_fail BEFORE INSERT ON ace_publication_events WHEN NEW.kind='PUBLISH' BEGIN SELECT RAISE(ABORT,'ACE_JK_INJECTED'); END")
            injectedFailure { c.publish(id,digest,"p") }
            assertEquals(originalQ,questions()); assertEquals(originalN,notes()); assertEquals(originalO,options())
            assertEquals(originalActive,active()); assertEquals(originalEvents,db.acePublicationDao().events(id,1))
            sql(db,"DROP TRIGGER ace_jk_fail")
            c.publish(id,digest,"p")
            val publishedQ=questions(); val publishedN=notes(); val publishedActive=active(); val publishedEvents=db.acePublicationDao().events(id,1)
            sql(db,"CREATE TRIGGER ace_jk_fail BEFORE INSERT ON ace_publication_events WHEN NEW.kind LIKE 'QUARANTINED:%' BEGIN SELECT RAISE(ABORT,'ACE_JK_INJECTED'); END")
            injectedFailure { c.withdraw(id,digest,"p","quarantined","Synthetic failure test") }
            assertEquals(publishedQ,questions()); assertEquals(publishedN,notes()); assertEquals(originalO,options())
            assertEquals(publishedActive,active()); assertEquals(publishedEvents,db.acePublicationDao().events(id,1))
            injectedFailure { c.withdrawRecord(id,digest,"p","question",qids.first(),"quarantined","Synthetic failure test") }
            assertEquals(publishedQ,questions()); assertEquals(publishedN,notes()); assertEquals(originalO,options())
            assertEquals(publishedActive,active()); assertEquals(publishedEvents,db.acePublicationDao().events(id,1))
            sql(db,"DROP TRIGGER ace_jk_fail")
            c.withdraw(id,digest,"p","quarantined","Synthetic successful retry")
            assertEquals(originalActive,active()); assertEquals(originalO,options())
            assertEquals(members,db.acePublicationDao().members(id))
        }
    }
}
