package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ace.*
import com.example.data.local.AppDatabase
import com.example.data.local.DatabaseMigrations
import com.example.data.model.*
import com.example.data.remote.GeminiClient
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.runBlocking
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
class PrepviaAceSyllabusTest {
    private fun version(exam:String="NEET",year:Int=2027,revision:Int=1,status:String="SYNTHETIC_ACTIVE")=AceSyllabusVersionEntity(exam,year,revision,"Synthetic test only","https://example.invalid/synthetic", "a".repeat(64),status)
    private fun topic(exam:String="NEET",year:Int=2027,revision:Int=1,subject:String="CHEMISTRY")=AceSyllabusTopicEntity(exam,year,revision,"t1",subject,"Synthetic source section")
    private fun mapping(exam:String="NEET",year:Int=2027,revision:Int=1,status:String="SYNTHETIC_ELIGIBLE")=AceSyllabusMappingEntity(exam,year,revision,"u1","t1",status,"Synthetic mapping only")
    private suspend fun denied(block:suspend ()->Unit) { try { block(); fail("Expected rejection") } catch (_:IllegalArgumentException) {} }
    private fun openMemory()=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java).build()
    @Test fun independentExamVersionAndSharedUnit() = runBlocking {
        val db=openMemory()
        try {
            TeachingEngineRepository(db,GeminiClient()).initializeSeedDataIfNeeded()
            val c=AceStagingSyllabusController(db)
            val chapters=db.chapterDao().getAllChaptersSync()
            val neetChapter=chapters.first { it.subjectId=="subj_chem" }
            val jeeChapter=chapters.first { it.subjectId=="subj_jee_chem" }
            val bioChapter=chapters.first { it.subjectId=="subj_bio" }
            // Synthetic equivalent concepts; not factual syllabus assertions.
            val concepts=listOf(ConceptEntity(id="syl_neet",chapterId=neetChapter.id,name="Synthetic unit",slug="syl_neet"),ConceptEntity(id="syl_jee",chapterId=jeeChapter.id,name="Synthetic unit",slug="syl_jee"),ConceptEntity(id="syl_bio",chapterId=bioChapter.id,name="Synthetic biology",slug="syl_bio"))
            db.conceptDao().insertConcepts(concepts)
            denied { c.register(version(revision=2)) }
            denied { c.register(version().copy(sourceSha="invalid")) }
            denied { c.register(version().copy(sourceUrl="http://example.invalid")) }
            denied { c.register(version().copy(exam="UNKNOWN")) }
            denied { c.register(version(status="ACTIVE")) }
            c.register(version()); denied { c.register(version()) }
            c.register(version("JEE_MAIN")); c.register(version("JEE_ADVANCED",status="PROVISIONAL"))
            c.register(version(year=2026,status="PROVISIONAL"))
            c.addUnit(AceLearningUnitEntity("u1","CHEMISTRY","Synthetic common unit"))
            denied { c.link(AceConceptLearningUnitEntity("missing","u1")) }
            denied { c.link(AceConceptLearningUnitEntity("syl_bio","u1")) }
            c.link(AceConceptLearningUnitEntity("syl_neet","u1")); c.link(AceConceptLearningUnitEntity("syl_jee","u1"))
            assertFalse(c.conceptEligible("syl_neet","NEET",2027,1))
            denied { c.addTopic(topic(subject="MATHEMATICS")) }
            denied { c.addTopic(topic("JEE_MAIN",subject="BIOLOGY")) }
            denied { c.addTopic(topic(revision=2)) }
            c.addTopic(topic()); c.addTopic(topic("JEE_MAIN")); c.addTopic(topic("JEE_ADVANCED")); c.addTopic(topic(year=2026))
            denied { c.map(mapping().copy(topicId="missing")) }
            denied { c.map(mapping().copy(evidenceRef="")) }
            denied { c.map(mapping("JEE_ADVANCED")) }
            c.map(mapping()); c.map(mapping("JEE_MAIN",status="NOT_ELIGIBLE")); c.map(mapping("JEE_ADVANCED",status="PROVISIONAL")); c.map(mapping(year=2026,status="PROVISIONAL"))
            assertTrue(c.conceptEligible("syl_neet","NEET",2027,1)); assertTrue(c.conceptEligible("syl_jee","NEET",2027,1))
            assertFalse(c.conceptEligible("syl_jee","JEE_MAIN",2027,1)); assertFalse(c.conceptEligible("syl_neet","JEE_ADVANCED",2027,1)); assertFalse(c.conceptEligible("syl_neet","NEET",2026,1))
            assertFalse(c.conceptEligible("missing","NEET",2027,1))
            c.register(version(revision=2,status="PROVISIONAL"))
            assertFalse(c.conceptEligible("syl_neet","NEET",2027,1)); assertFalse(c.conceptEligible("syl_neet","NEET",2027,2))
            assertEquals(version(),db.aceSyllabusDao().version("NEET",2027,1)); assertEquals(mapping(),db.aceSyllabusDao().mapping("NEET",2027,1,"u1"))
            c.register(version(revision=3)); c.addTopic(topic(revision=3)); c.map(mapping(revision=3,status="REVIEW_PENDING"))
            assertFalse(c.conceptEligible("syl_neet","NEET",2027,3))
            c.register(version(revision=4)); c.addTopic(topic(revision=4)); c.map(mapping(revision=4))
            assertTrue(c.conceptEligible("syl_neet","NEET",2027,4)); assertFalse(c.conceptEligible("syl_neet","NEET",2027,3))
        } finally { db.close() }
    }
    @Test fun publicationAndSyllabusBothRequired() = runBlocking {
        val db=openMemory()
        try {
            TeachingEngineRepository(db,GeminiClient()).initializeSeedDataIfNeeded()
            val raw=requireNotNull(javaClass.getResourceAsStream("/ace/bulk-draft-v2.json")).bufferedReader().use { it.readText() }
            val id=JSONObject(raw).getString("packageId")
            val digest=MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8)).joinToString(""){ "%02x".format(it.toInt() and 255) }
            val p=AceStagingPublicationController(db); val c=AceStagingSyllabusController(db)
            db.aceGovernanceDao().insertReviewer(AceAcademicReviewerEntity("reviewer","subj_chem","REVIEWER",true))
            db.aceGovernanceDao().insertReviewer(AceAcademicReviewerEntity("publisher","subj_chem","PUBLISHER",true))
            val snapshot=p.intake(raw,digest,"author")
            val q=requireNotNull(db.questionDao().getQuestionByIdSync("ace_halo_q01"))
            c.register(version()); c.addTopic(topic()); c.addUnit(AceLearningUnitEntity("u1","CHEMISTRY","Synthetic unit")); c.link(AceConceptLearningUnitEntity(q.conceptId,"u1")); c.map(mapping())
            assertTrue(c.conceptEligible(q.conceptId,"NEET",2027,1)); assertFalse(c.questionEligible(q.id,"NEET",2027,1))
            db.questionDao().updateQuestionStatus(q.id,"published",null)
            assertFalse(c.questionEligible(q.id,"NEET",2027,1))
            db.questionDao().updateQuestionStatus(q.id,"draft",null)
            p.review(id,digest,snapshot,"reviewer","APPROVE","Synthetic test evidence")
            assertFalse(c.questionEligible(q.id,"NEET",2027,1)); p.publish(id,digest,"publisher")
            assertTrue(c.questionEligible(q.id,"NEET",2027,1)); assertFalse(c.questionEligible(q.id,"JEE_MAIN",2027,1)); assertFalse(c.questionEligible("ace_bulk_alcohol_q1","NEET",2027,1))
            p.withdrawRecord(id,digest,"publisher","question",q.id,"quarantined","Synthetic issue")
            assertFalse(c.questionEligible(q.id,"NEET",2027,1))
            db.questionDao().updateQuestionStatus(q.id,"published",null)
            assertFalse(c.questionEligible(q.id,"NEET",2027,1))
        } finally { db.close() }
    }
    @Test fun actualV13MigrationAndReopen() = runBlocking {
        val fixture=File(requireNotNull(System.getenv("ACE_V13_FIXTURE")))
        val copy=File.createTempFile("ace_v14_",".db"); fixture.copyTo(copy,overwrite=true)
        try {
            val old=SQLiteDatabase.openDatabase(copy.absolutePath,null,SQLiteDatabase.OPEN_READONLY)
            val count=try { assertEquals(13,old.version); old.rawQuery("SELECT COUNT(*) FROM questions",null).use { it.moveToFirst(); it.getInt(0) } } finally { old.close() }
            fun open()=Room.databaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java,copy.absolutePath).addMigrations(*DatabaseMigrations.ALL_MIGRATIONS).build()
            val approval=AceApprovalEvidenceEntity("ace_v13_probe",1,"a".repeat(64),"b".repeat(64),"synthetic_v13","REJECT","Synthetic migration probe",123L)
            val event=AcePublicationEventEntity("ace_v13_probe",1,"INTAKE","a".repeat(64),"b".repeat(64),"synthetic_author",123L)
            val row=version(status="PROVISIONAL")
            val db=open()
            try {
                assertEquals(16, db.openHelper.writableDatabase.version)
                assertEquals(count,db.questionDao().getAllQuestionsSync().size)
                assertEquals(LearnerProfileEntity(id="ace_v13_fixture",createdAt=123L),db.learnerProfileDao().getProfileSync("ace_v13_fixture"))
                assertEquals(approval,db.acePublicationDao().approval(approval.packageId,1)); assertEquals(event,db.acePublicationDao().event(event.packageId,1,"INTAKE"))
                assertNotNull(db.aceGovernanceDao().activeReviewer("synthetic_v13","subj_chem","REVIEWER"))
                assertEquals("ace_v13_probe",db.aceGovernanceDao().membership("question","ace_v13_probe_q")?.packageId)
                assertEquals("fixture",db.acePackageRevisionDao().latest("ace_v13_probe")?.changeSummary)
                denied { AceStagingSyllabusController(db) }
                assertNull(db.aceSyllabusDao().latest("NEET",2027)); db.aceSyllabusDao().insertVersion(row)
                db.aceSyllabusDao().insertTopic(topic()); db.aceSyllabusDao().insertUnit(AceLearningUnitEntity("u1","CHEMISTRY","Synthetic unit"))
                val concept=db.conceptDao().getAllConceptsSync().minBy { it.id }
                db.aceSyllabusDao().insertLink(AceConceptLearningUnitEntity(concept.id,"u1")); db.aceSyllabusDao().insertMapping(mapping(status="PROVISIONAL"))
            } finally { db.close() }
            val reopened=open()
            try { assertEquals(row,reopened.aceSyllabusDao().latest("NEET",2027)); assertEquals(topic(),reopened.aceSyllabusDao().topic("NEET",2027,1,"t1")); assertEquals(AceLearningUnitEntity("u1","CHEMISTRY","Synthetic unit"),reopened.aceSyllabusDao().unit("u1")); assertEquals("u1",reopened.aceSyllabusDao().link(reopened.conceptDao().getAllConceptsSync().minBy { it.id }.id)?.unitId); assertEquals(mapping(status="PROVISIONAL"),reopened.aceSyllabusDao().mapping("NEET",2027,1,"u1")); assertEquals(approval,reopened.acePublicationDao().approval(approval.packageId,1)) } finally { reopened.close() }
        } finally { SQLiteDatabase.deleteDatabase(copy) }
    }
}
