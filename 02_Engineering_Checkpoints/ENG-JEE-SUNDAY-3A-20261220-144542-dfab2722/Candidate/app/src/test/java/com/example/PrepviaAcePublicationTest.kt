package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ace.*
import com.example.data.local.AppDatabase
import com.example.data.local.DatabaseMigrations
import com.example.data.remote.GeminiClient
import com.example.data.repository.TeachingEngineRepository
import com.example.data.model.LearnerProfileEntity
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class PrepviaAcePublicationTest {
    private fun sha(s:String)=MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8)).joinToString(""){ "%02x".format(it.toInt() and 255) }
    private suspend fun denied(block:suspend ()->Unit) { try { block(); fail("Expected rejection") } catch (_:IllegalArgumentException) {} }
    @Test fun syntheticApprovalPublicationAndTamper() = runBlocking {
        val db=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java).build()
        try {
            TeachingEngineRepository(db,GeminiClient()).initializeSeedDataIfNeeded()
            val raw=requireNotNull(javaClass.getResourceAsStream("/ace/bulk-draft-v2.json")).bufferedReader().use { it.readText() }
            val id=JSONObject(raw).getString("packageId"); val digest=sha(raw)
            val initial=db.questionDao().getActiveQuestions().first().associateBy { it.id }
            val initialNotes=db.conceptContentDao().getAllPublishedContents().first().associateBy { it.id }
            val expectedNotes=mutableSetOf<String>(); val expectedQuestions=mutableSetOf<String>()
            val units=JSONObject(raw).getJSONArray("units")
            for (i in 0 until units.length()) {
                val unit=units.getJSONObject(i)
                assertTrue(expectedNotes.add(unit.getString("conceptId")+"_v1"))
                val qs=unit.getJSONArray("questions")
                for (j in 0 until qs.length()) assertTrue(expectedQuestions.add(qs.getJSONObject(j).getString("id")))
            }
            assertEquals(setOf("ace_neet_halo_classification_v1","ace_neet_halo_bond_v1","ace_neet_alcohol_groups_v1"),expectedNotes)
            assertEquals(setOf("ace_halo_q01","ace_halo_q02","ace_halo_q03","ace_bulk_bond_q1","ace_bulk_alcohol_q1"),expectedQuestions)
            val expectedMembers=expectedNotes.map { AcePackageMembershipEntity("note",it,id) }.toSet()+expectedQuestions.map { AcePackageMembershipEntity("question",it,id) }.toSet()
            val profile=LearnerProfileEntity(id="ace_publication_test_learner",createdAt=0L)
            db.learnerProfileDao().insertOrUpdateProfile(profile)
            suspend fun assertMembership() {
                val rows=db.acePublicationDao().members(id)
                assertEquals(expectedMembers.size,rows.size)
                assertEquals(expectedMembers,rows.toSet())
            }
            val c=AceStagingPublicationController(db); val dao=db.aceGovernanceDao()
            dao.insertReviewer(AceAcademicReviewerEntity("reviewer","subj_chem","REVIEWER",true))
            dao.insertReviewer(AceAcademicReviewerEntity("publisher","subj_chem","PUBLISHER",true))
            dao.insertReviewer(AceAcademicReviewerEntity("wrong","subj_bio","REVIEWER",true))
            dao.insertReviewer(AceAcademicReviewerEntity("author","subj_chem","REVIEWER",true))
            dao.insertReviewer(AceAcademicReviewerEntity("disabled","subj_chem","REVIEWER",false))
            denied { c.intake(raw,"0".repeat(64),"author") }
            assertNull(db.acePackageRevisionDao().latest(id))
            val snapshot=c.intake(raw,digest,"author")
            assertMembership()
            assertEquals(initial,db.questionDao().getActiveQuestions().first().associateBy { it.id })
            assertEquals(initialNotes,db.conceptContentDao().getAllPublishedContents().first().associateBy { it.id })
            denied { c.intake(raw,digest,"author") }
            denied { c.publish(id,digest,"publisher") }
            for (reviewer in listOf("wrong","author","disabled","publisher")) denied { c.review(id,digest,snapshot,reviewer,"APPROVE","Synthetic test evidence") }
            denied { c.review(id,digest,"0".repeat(64),"reviewer","APPROVE","Synthetic test evidence") }
            denied { c.review(id,digest,snapshot,"reviewer","APPROVE","") }
            c.review(id,digest,snapshot,"reviewer","APPROVE","Synthetic test evidence; not human review")
            denied { c.review(id,digest,snapshot,"reviewer","APPROVE","Duplicate") }
            denied { c.publish(id,digest,"reviewer") }
            val opt=db.questionOptionDao().getOptionsForQuestionSync("ace_halo_q01").first()
            db.questionOptionDao().insertOption(opt.copy(text=opt.text+" changed"))
            denied { c.publish(id,digest,"publisher") }
            assertNull(db.acePublicationDao().event(id,1,"PUBLISH"))
            assertEquals(initial,db.questionDao().getActiveQuestions().first().associateBy { it.id })
            db.questionOptionDao().insertOption(opt)
            c.publish(id,digest,"publisher")
            assertNotNull(db.acePublicationDao().event(id,1,"PUBLISH"))
            assertEquals("APPROVE",db.acePublicationDao().approval(id,1)?.decision)
            assertMembership()
            val active=db.questionDao().getActiveQuestions().first().associateBy { it.id }
            assertEquals(initial,active.filterKeys { it in initial })
            assertEquals(expectedQuestions,active.keys-initial.keys)
            assertTrue(expectedQuestions.all { active[it]?.status=="published" })
            val publishedNotes=db.conceptContentDao().getAllPublishedContents().first().associateBy { it.id }
            assertEquals(initialNotes,publishedNotes.filterKeys { it in initialNotes })
            assertEquals(expectedNotes,publishedNotes.keys-initialNotes.keys)
            assertTrue(expectedNotes.all { publishedNotes[it]?.status=="published" })
            assertEquals(profile,db.learnerProfileDao().getProfileSync(profile.id))
            denied { c.publish(id,digest,"publisher") }
            println("ACE_PUBLICATION_MEMBERSHIP_PASS: 3 exact notes, 5 exact questions; baseline preserved")
        } finally { db.close() }
    }
    @Test fun actualV12MigrationAndReopen() = runBlocking {
        val fixture=File(requireNotNull(System.getenv("ACE_V12_FIXTURE")))
        val copy=File.createTempFile("ace_v13_",".db"); fixture.copyTo(copy,overwrite=true)
        try {
            val old=SQLiteDatabase.openDatabase(copy.absolutePath,null,SQLiteDatabase.OPEN_READONLY)
            val count=try { assertEquals(12,old.version); old.rawQuery("SELECT COUNT(*) FROM questions",null).use { it.moveToFirst(); it.getInt(0) } } finally { old.close() }
            fun open()=Room.databaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java,copy.absolutePath).addMigrations(*DatabaseMigrations.ALL_MIGRATIONS).build()
            val row=AceApprovalEvidenceEntity("ace_v12_probe",1,"a".repeat(64),"b".repeat(64),"synthetic_v12","REJECT","Synthetic migration probe",123L)
            val event=AcePublicationEventEntity("ace_v12_probe",1,"INTAKE","a".repeat(64),"b".repeat(64),"synthetic_author",123L)
            val db=open()
            try {
                assertEquals(16, db.openHelper.writableDatabase.version)
                assertEquals(count,db.questionDao().getAllQuestionsSync().size)
                assertEquals(LearnerProfileEntity(id="ace_v12_fixture",createdAt=123L),db.learnerProfileDao().getProfileSync("ace_v12_fixture"))
                assertNotNull(db.aceGovernanceDao().activeReviewer("synthetic_v12","subj_chem","REVIEWER"))
                assertEquals("ace_v12_probe",db.aceGovernanceDao().membership("question","ace_v12_probe_q")?.packageId)
                assertEquals("fixture",db.acePackageRevisionDao().latest("ace_v12_probe")?.changeSummary)
                denied { AceStagingPublicationController(db) }
                assertNull(db.acePublicationDao().approval(row.packageId,1))
                db.acePublicationDao().insertApproval(row); db.acePublicationDao().insertEvent(event)
            } finally { db.close() }
            val reopened=open()
            try { assertEquals(row,reopened.acePublicationDao().approval(row.packageId,1)); assertEquals(event,reopened.acePublicationDao().event(row.packageId,1,"INTAKE")) } finally { reopened.close() }
        } finally { SQLiteDatabase.deleteDatabase(copy) }
    }
}
