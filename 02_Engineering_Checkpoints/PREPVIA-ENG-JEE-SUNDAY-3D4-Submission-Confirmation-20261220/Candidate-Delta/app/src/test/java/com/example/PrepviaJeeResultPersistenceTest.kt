package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ace.*
import com.example.data.local.AppDatabase
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.repository.JeeFrozenPaperV2
import com.example.data.repository.JeeSundayPaperContract
import com.example.data.repository.JeeTypedResponse
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration
import java.time.LocalDate
import java.time.Instant
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.MessageDigest
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import com.example.data.local.DatabaseMigrations
import com.example.data.repository.JeeSundayAdmission
import com.example.data.repository.JeeSundayResultRelease

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class PrepviaJeeResultPersistenceTest {
    private val ctx get()=ApplicationProvider.getApplicationContext<Context>()
    private val date=LocalDate.of(2026,12,27)
    private val slot=JeeSundayPaperContract.mainSlot(date)
    private val hash="995deaecaab9340cf0fa5268821dd8b4d2518f4f019dce5f27ff97488282ef95"
    private fun paper()=JeeFrozenPaperV2.restore(
        File(requireNotNull(System.getenv("PREPVIA_SYNTHETIC_JEE_PAPER"))).readBytes(),hash,"synthetic_main",slot)
    private fun def(p:JeeFrozenPaperV2)=AssessmentDefinitionEntity(id=p.assessmentId,title="Synthetic scoring test",
        examType=p.exam.name,assessmentType=AceJeeTypedStore.ASSESSMENT_TYPE,isPublished=false,
        startTime=p.opens.toEpochMilli(),endTime=p.closes.toEpochMilli(),resultReleaseTime=p.results.toEpochMilli(),
        durationSeconds=10800,questionCount=p.questionCount,maximumMarks=p.maximumMarks)
    private fun stage(p:JeeFrozenPaperV2,s:JeeSundayPaperContract.Slot=slot)=AceJeeTypedStore.Stage(def(p),p,s,p.sha256)
    private fun request(p:JeeFrozenPaperV2,s:AceJeeTypedSession,sl:JeeSundayPaperContract.Slot=slot)=
        AceJeeScoringPreview.Request(p.assessmentId,sl,p.sha256,s.sessionId)
    private fun db()=Room.inMemoryDatabaseBuilder(ctx,AppDatabase::class.java).build()
    private suspend fun denied(block:suspend ()->Unit) {
        var rejected=false
        try{block()}catch(e:IllegalArgumentException){rejected=true}catch(e:IllegalStateException){rejected=true}
        assertTrue("Expected rejection",rejected)
    }
    private fun adv(s:JeeSundayPaperContract.Slot,offset:Int):JeeFrozenPaperV2 {
        val sections=JeeSundayPaperContract.Subject.values().map{
            JeeSundayPaperContract.Section(it,JeeSundayPaperContract.Kind.MULTIPLE_CHOICE,1,4,1,true)}
        val syllabus="a".repeat(64)
        val selections=sections.mapIndexed{idx,section->
            val id="synthetic_score_$offset-$idx"
            val options=(0..3).map{JeeFrozenPaperV2.Option("$id-option$it",('A'+it).toString(),"Synthetic choice $it")}
            val content=JeeFrozenPaperV2.Content(id,"synthetic_concept",section.subject,section.kind,
                "Synthetic prompt","Synthetic explanation",options,3,null,null)
            JeeFrozenPaperV2.Selection(JeeSundayPaperContract.Item(id,(offset+idx).toString(16).padStart(64,'0'),
                s.exam,section.subject,section.kind,idx),content)
        }
        val bindings=selections.associate{sel->sel.item.id to JeeFrozenPaperV2.Binding(sel.item.id,
            sel.item.revisionSha256,sel.content.payloadSha256(),"synthetic",s.exam,2027,1,syllabus)}
        return JeeFrozenPaperV2.capture("synthetic_score_adv_$offset",s,2027,1,syllabus,"synthetic_policy",
            s.opens.minusSeconds(36000),sections,selections,bindings)
    }
    private val student="synthetic_a"
    private fun principal(exam:String)=JeeSundayAdmission.Principal("synthetic_uid","synthetic_auth",student,exam,JeeSundayAdmission.Auth.ONLINE_ACTIVE)
    private suspend fun done(db:AppDatabase,p:JeeFrozenPaperV2):AceJeeTypedSession {
        val store=AceJeeTypedStore(db);store.stage(listOf(stage(p)),p.opens.minusSeconds(60))
        val s=store.openStagedSession(p.assessmentId,slot,hash,student,"JEE_MAIN",p.opens).session
        val q=p.questions().first();val choice=JeeTypedResponse.choices(q,listOf(q.options[1].id))
        store.save(p.assessmentId,slot,hash,s.sessionId,student,q.id,choice.type.name,choice.value,p.opens.plusSeconds(1))
        return store.submit(p.assessmentId,slot,hash,s.sessionId,student,p.opens.plusSeconds(2))
    }
    @Test fun mainWriteOnceAndReopen()=runBlocking {
        val f=File.createTempFile("jee_result_",".db")
        fun open()=Room.databaseBuilder(ctx,AppDatabase::class.java,f.absolutePath).addMigrations(*DatabaseMigrations.ALL_MIGRATIONS).build()
        try {
            val p=paper();val time=p.opens.plusSeconds(2)
            val (r,seal,payload)=open().let{db->try{
                val s=done(db,p);val r=request(p,s);val store=AceJeeResultStore(db)
                val seal=store.sealMain(r,student,time)
                assertEquals(seal,store.sealMain(r,student,time.plusSeconds(1)))
                val row=checkNotNull(db.aceJeeResultDao().paper(s.sessionId))
                assertEquals(seal,row.resultSha256)
                assertNull(db.assessmentDao().getResultForSessionSync(s.sessionId))
                Triple(r,seal,row.canonicalEvidence.clone())
            }finally{db.close()}}
            open().let{db->try{
                val store=AceJeeResultStore(db)
                assertEquals(seal,store.sealMain(r,student,p.results))
                assertArrayEquals(payload,db.aceJeeResultDao().paper(r.sessionId)?.canonicalEvidence)
                assertEquals(JeeSundayResultRelease.Decision.BEFORE_RELEASE,store.releaseMainStatus(r,principal("JEE_MAIN"),p.results.minusMillis(1)))
                assertEquals(JeeSundayResultRelease.Decision.AUTHORITY_UNAVAILABLE,store.releaseMainStatus(r,principal("JEE_MAIN"),p.results))
                assertNull(db.assessmentDao().getResultForSessionSync(r.sessionId))
                assertEquals(17,db.openHelper.writableDatabase.version)
            }finally{db.close()}}
        }finally{android.database.sqlite.SQLiteDatabase.deleteDatabase(f)}
    }
    @Test fun releaseRequiresStoredExactProofAndSignedAuthority()=runBlocking {
        val db=db();try {
            val p=paper();val s=done(db,p);val r=request(p,s);val store=AceJeeResultStore(db);val principal=principal("JEE_MAIN")
            denied{store.releaseMainStatus(r,principal,p.results)}
            val sha=store.sealMain(r,student,p.results)
            val keys=KeyPairGenerator.getInstance("RSA").apply{initialize(2048)}.generateKeyPair()
            val gate=JeeSundayResultRelease(mapOf("synthetic_key" to keys.public))
            val time=p.results.toEpochMilli()
            val grant=JeeSundayResultRelease.Grant("synthetic_key",principal.uid,principal.sessionId,principal.profileId,"JEE_MAIN",
                slot.id(),"",sha,time,time,time+30000)
            val signature=Signature.getInstance("SHA256withRSA").apply{initSign(keys.private);update(grant.canonical())}.sign()
            assertEquals(JeeSundayResultRelease.Decision.ELIGIBLE_PREVIEW_ONLY,store.releaseMainStatus(r,principal,p.results,gate,grant,signature))
            assertEquals(JeeSundayResultRelease.Decision.DENIED,store.releaseMainStatus(r,principal,p.results.plusSeconds(30),gate,grant,signature))
            denied{store.releaseMainStatus(r,JeeSundayAdmission.Principal(principal.uid,principal.sessionId,"other","JEE_MAIN",JeeSundayAdmission.Auth.ONLINE_ACTIVE),p.results,gate,grant,signature)}
            assertNull(db.assessmentDao().getResultForSessionSync(s.sessionId))
        }finally{db.close()}
    }
    @Test fun unsubmittedAndForeignSessionCannotCreateResult()=runBlocking {
        val db=db();try {
            val p=paper();val typed=AceJeeTypedStore(db);typed.stage(listOf(stage(p)),p.opens.minusSeconds(60))
            val s=typed.openStagedSession(p.assessmentId,slot,hash,student,"JEE_MAIN",p.opens).session
            val r=request(p,s);val store=AceJeeResultStore(db)
            denied{store.sealMain(r,student,p.results)}
            assertEquals(s,db.aceJeeTypedDao().session(s.sessionId))
            typed.submit(p.assessmentId,slot,hash,s.sessionId,student,p.opens.plusSeconds(1))
            denied{store.sealMain(r,"other",p.results)}
            assertNull(db.aceJeeResultDao().paper(s.sessionId))
        }finally{db.close()}
    }
    @Test fun corruptedSealAndChangedSubmissionNeverOverwritten()=runBlocking {
        val db=db();try{
            val p=paper();val s=done(db,p);val r=request(p,s);val store=AceJeeResultStore(db)
            val sha=store.sealMain(r,student,p.results)
            val row=checkNotNull(db.aceJeeResultDao().paper(s.sessionId))
            val bytes=row.canonicalEvidence.clone();bytes[0]=(bytes[0].toInt() xor 1).toByte()
            db.openHelper.writableDatabase.execSQL("UPDATE ace_jee_sealed_results SET canonicalEvidence=? WHERE sessionId=?",arrayOf(bytes,s.sessionId))
            denied{store.sealMain(r,student,p.results)}
            denied{store.releaseMainStatus(r,principal("JEE_MAIN"),p.results)}
            assertArrayEquals(bytes,db.aceJeeResultDao().paper(s.sessionId)?.canonicalEvidence)
            db.openHelper.writableDatabase.execSQL("UPDATE ace_jee_sealed_results SET canonicalEvidence=? WHERE sessionId=?",arrayOf(row.canonicalEvidence,s.sessionId))
            // Insertion of an explicit blank after submission changes digest without changing marks.
            db.aceJeeTypedDao().insertResponse(AceJeeTypedResponse(s.sessionId,p.questions()[1].id,"BLANK","",p.opens.toEpochMilli()))
            denied{store.sealMain(r,student,p.results)}
            denied{store.releaseMainStatus(r,principal("JEE_MAIN"),p.results)}
            assertEquals(sha,db.aceJeeResultDao().paper(s.sessionId)?.resultSha256)
        }finally{db.close()}
    }
    @Test fun advancedAtomicBothFinalizedAndRetry()=runBlocking {
        val db=db();try {
            val slots=JeeSundayPaperContract.advancedSlots(date,Duration.ofMinutes(270))
            val a=adv(slots[0],100);val b=adv(slots[1],200)
            val typed=AceJeeTypedStore(db);typed.stage(listOf(stage(a,slots[0]),stage(b,slots[1])),a.opens.minusSeconds(60))
            val sa=typed.openStagedSession(a.assessmentId,slots[0],a.sha256,student,"JEE_ADVANCED",a.opens).session
            typed.submit(a.assessmentId,slots[0],a.sha256,sa.sessionId,student,a.opens.plusSeconds(1))
            val sb=typed.openStagedSession(b.assessmentId,slots[1],b.sha256,student,"JEE_ADVANCED",b.opens).session
            val ra=request(a,sa,slots[0]);val rb=request(b,sb,slots[1]);val store=AceJeeResultStore(db)
            denied{store.sealAdvanced(ra,rb,student,b.opens)}
            assertNull(db.aceJeeResultDao().paper(sa.sessionId));assertNull(db.aceJeeResultDao().paper(sb.sessionId))
            typed.submit(b.assessmentId,slots[1],b.sha256,sb.sessionId,student,b.opens.plusSeconds(1))
            val seal=store.sealAdvanced(ra,rb,student,b.results)
            assertEquals(seal,store.sealAdvanced(ra,rb,student,b.results.plusSeconds(1)))
            assertNotNull(db.aceJeeResultDao().paper(sa.sessionId));assertNotNull(db.aceJeeResultDao().paper(sb.sessionId))
            assertEquals(seal,db.aceJeeResultDao().pair(sa.sessionId)?.combinedSha256)
            assertEquals(sa.sessionId,db.aceJeeResultDao().pairForSecond(sb.sessionId)?.firstSessionId)
            denied{store.sealAdvanced(rb,ra,student,b.results)}
            denied{store.sealMain(ra,student,b.results)}
            assertEquals(JeeSundayResultRelease.Decision.BEFORE_RELEASE,store.releaseAdvancedStatus(ra,rb,principal("JEE_ADVANCED"),b.results.minusMillis(1)))
            assertEquals(JeeSundayResultRelease.Decision.AUTHORITY_UNAVAILABLE,store.releaseAdvancedStatus(ra,rb,principal("JEE_ADVANCED"),b.results))
            assertNull(db.assessmentDao().getResultForSessionSync(sa.sessionId));assertNull(db.assessmentDao().getResultForSessionSync(sb.sessionId))
        }finally{db.close()}
    }
    @Test fun incompleteAdvancedRecordFailsClosed()=runBlocking {
        val db=db();try {
            val slots=JeeSundayPaperContract.advancedSlots(date,Duration.ofMinutes(270))
            val a=adv(slots[0],100);val b=adv(slots[1],200)
            val typed=AceJeeTypedStore(db);typed.stage(listOf(stage(a,slots[0]),stage(b,slots[1])),a.opens.minusSeconds(60))
            val sa=typed.openStagedSession(a.assessmentId,slots[0],a.sha256,student,"JEE_ADVANCED",a.opens).session
            typed.submit(a.assessmentId,slots[0],a.sha256,sa.sessionId,student,a.opens.plusSeconds(1))
            val sb=typed.openStagedSession(b.assessmentId,slots[1],b.sha256,student,"JEE_ADVANCED",b.opens).session
            typed.submit(b.assessmentId,slots[1],b.sha256,sb.sessionId,student,b.opens.plusSeconds(1))
            val ra=request(a,sa,slots[0]);val rb=request(b,sb,slots[1])
            db.aceJeeResultDao().insertPaper(AceJeeSealedResult(sa.sessionId,1,"synthetic_conflict","synthetic_conflict",byteArrayOf(1)))
            denied{AceJeeResultStore(db).sealAdvanced(ra,rb,student,b.results)}
            assertEquals("synthetic_conflict",db.aceJeeResultDao().paper(sa.sessionId)?.resultSha256)
            assertNull(db.aceJeeResultDao().paper(sb.sessionId));assertNull(db.aceJeeResultDao().pair(sa.sessionId))
        }finally{db.close()}
    }
    @Test fun migrateV16PreservesTypedAndLegacyRows()=runBlocking {
        val source=File(requireNotNull(System.getenv("ACE_V14_FIXTURE")))
        val expected="632e7a8907b933e91d9a5ea2d8c377651ca446df454ec09a746105aa5a36038f"
        val digest=MessageDigest.getInstance("SHA-256").digest(source.readBytes()).joinToString(""){"%02x".format(it.toInt() and 255)}
        assertEquals(expected,digest)
        val f=File.createTempFile("jee_result_v16_",".db");source.copyTo(f,overwrite=true)
        val p=paper();val sid="synthetic_migration_jee_session"
        try{
            val helper=FrameworkSQLiteOpenHelperFactory().create(SupportSQLiteOpenHelper.Configuration.builder(ctx)
                .name(f.absolutePath).callback(object:SupportSQLiteOpenHelper.Callback(16){
                    override fun onCreate(db:androidx.sqlite.db.SupportSQLiteDatabase)=error("Existing v14 fixture required")
                    override fun onUpgrade(db:androidx.sqlite.db.SupportSQLiteDatabase,oldVersion:Int,newVersion:Int){
                        check(oldVersion==14&&newVersion==16)
                        DatabaseMigrations.MIGRATION_14_15.migrate(db);DatabaseMigrations.MIGRATION_15_16.migrate(db)
                    }
                }).build())
            try{
                val raw=helper.writableDatabase;assertEquals(16,raw.version)
                raw.execSQL("""INSERT INTO assessment_definitions
                    (id,title,description,subjectId,examType,assessmentType,selectionMode,chapterId,topicId,conceptId,durationSeconds,questionCount,maximumMarks,marksPerQuestion,negativeMarks,shuffleQuestions,shuffleOptions,allowNavigation,allowBackNavigation,autoSubmitOnTimeout,startTime,endTime,resultReleaseTime,isPublished,createdAt)
                    VALUES (?,?,'','PHYSICS','JEE_MAIN','JEE_SUNDAY_V2','CURRICULUM',NULL,NULL,NULL,10800,75,300,4,1,0,0,1,1,1,?,?,?,0,?)""".trimIndent(),
                    arrayOf(p.assessmentId,"Synthetic typed migration",p.opens.toEpochMilli(),p.closes.toEpochMilli(),p.results.toEpochMilli(),p.createdAt.toEpochMilli()))
                raw.execSQL("INSERT INTO ace_jee_paper_snapshots_v2 VALUES (?,?,?,?,?,?)",
                    arrayOf(p.assessmentId,p.slotId,2,p.createdAt.toEpochMilli(),p.sha256,p.canonicalBytes()))
                val start=p.opens.toEpochMilli();val submit=start+2000
                raw.execSQL("INSERT INTO ace_jee_typed_sessions VALUES (?,?,?,?,?,?,?,?,?)",
                    arrayOf(sid,p.assessmentId,student,p.sha256,start,p.closes.toEpochMilli(),submit,submit,"SUBMITTED"))
                raw.execSQL("INSERT INTO ace_jee_typed_responses VALUES (?,?,?,?,?)",arrayOf(sid,p.questions().first().id,"BLANK","",start+1000))
            }finally{helper.close()}
            fun open()=Room.databaseBuilder(ctx,AppDatabase::class.java,f.absolutePath).addMigrations(*DatabaseMigrations.ALL_MIGRATIONS).build()
            val db=open()
            try{
                assertEquals(17,db.openHelper.writableDatabase.version)
                assertEquals(4,db.assessmentDao().getResultForSessionSync("ace_v14_session")?.score)
                assertEquals("synthetic_choice",db.assessmentDao().getAttemptsForSessionSync("ace_v14_session").single().selectedOptionId)
                val s=checkNotNull(db.aceJeeTypedDao().session(sid));assertEquals("SUBMITTED",s.status)
                assertEquals("BLANK",db.aceJeeTypedDao().responses(sid).single().responseType)
                assertArrayEquals(p.canonicalBytes(),db.aceJeeTypedDao().paper(p.assessmentId)?.canonicalPayload)
                assertNull(db.aceJeeResultDao().paper(sid))
                val seal=AceJeeResultStore(db).sealMain(request(p,s),student,p.results)
                assertEquals(seal,db.aceJeeResultDao().paper(sid)?.resultSha256)
                db.openHelper.writableDatabase.query("PRAGMA foreign_key_check").use{assertFalse(it.moveToFirst())}
            }finally{db.close()}
        }finally{android.database.sqlite.SQLiteDatabase.deleteDatabase(f)}
    }
}
