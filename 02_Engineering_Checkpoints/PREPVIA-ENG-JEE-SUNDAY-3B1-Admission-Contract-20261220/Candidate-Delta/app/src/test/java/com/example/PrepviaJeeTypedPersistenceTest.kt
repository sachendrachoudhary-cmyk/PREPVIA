package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import com.example.data.ace.*
import com.example.data.local.AppDatabase
import com.example.data.local.DatabaseMigrations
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
import java.security.MessageDigest
import java.time.LocalDate
import java.time.Duration
import java.time.Instant
import java.math.BigDecimal

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class PrepviaJeeTypedPersistenceTest {
    private val ctx get()=ApplicationProvider.getApplicationContext<Context>()
    private val date=LocalDate.of(2026,12,27)
    private val slot=JeeSundayPaperContract.mainSlot(date)
    private val hash="995deaecaab9340cf0fa5268821dd8b4d2518f4f019dce5f27ff97488282ef95"
    private fun paper():JeeFrozenPaperV2 {
        val bytes=File(requireNotNull(System.getenv("PREPVIA_SYNTHETIC_JEE_PAPER"))).readBytes()
        return JeeFrozenPaperV2.restore(bytes,hash,"synthetic_main",slot)
    }
    private fun definition(p:JeeFrozenPaperV2)=AssessmentDefinitionEntity(id=p.assessmentId,title="Synthetic typed test",
        examType=p.exam.name,assessmentType=AceJeeTypedStore.ASSESSMENT_TYPE,isPublished=false,
        startTime=p.opens.toEpochMilli(),endTime=p.closes.toEpochMilli(),resultReleaseTime=p.results.toEpochMilli(),
        durationSeconds=10800,questionCount=p.questionCount,maximumMarks=p.maximumMarks)
    private fun stage(p:JeeFrozenPaperV2,s:JeeSundayPaperContract.Slot=slot)=AceJeeTypedStore.Stage(definition(p),p,s,p.sha256)
    private suspend fun denied(block:suspend ()->Unit) {
        var rejected=false
        try {block()} catch(e:IllegalArgumentException){rejected=true} catch(e:IllegalStateException){rejected=true}
        assertTrue("Expected rejection",rejected)
    }
    private fun openInMemory()=Room.inMemoryDatabaseBuilder(ctx,AppDatabase::class.java).build()
    private fun now(p:JeeFrozenPaperV2)=p.opens.minusSeconds(60)

    @Test fun freshRoomSchemaAndStagedSnapshotNoLegacyWrites()=runBlocking {
        val db=openInMemory();try{
            assertEquals(16,db.openHelper.writableDatabase.version)
            val p=paper();val store=AceJeeTypedStore(db)
            store.stage(listOf(stage(p)),now(p))
            assertArrayEquals(p.canonicalBytes(),db.aceJeeTypedDao().paper(p.assessmentId)?.canonicalPayload)
            assertFalse(db.assessmentDao().getAssessmentById(p.assessmentId)!!.isPublished)
            assertNull(db.sundayExamDao().getExamForAssessment(p.assessmentId))
            assertEquals(0,db.aceJeeTypedDao().legacySessionCount(p.assessmentId))
            denied {AceAssessmentSnapshotStore(db).read(p.assessmentId)}
            denied {AceAssessmentSnapshotStore(db).capture(p.assessmentId,1)}
            denied {store.stage(listOf(stage(p)),now(p))}
        } finally {db.close()}
    }
    @Test fun reopenAndDeadlineSubmitOnce()=runBlocking {
        val f=File.createTempFile("jee_typed_",".db");check(f.delete())
        fun open()=Room.databaseBuilder(ctx,AppDatabase::class.java,f.absolutePath).build()
        val p=paper();val q=p.questions().first();val typed=JeeTypedResponse.choices(q,listOf(q.options[1].id))
        try {
            val id= open().let{db ->
                try{
                    val store=AceJeeTypedStore(db);store.stage(listOf(stage(p)),now(p))
                    val started=store.openStagedSession(p.assessmentId,slot,hash,"synthetic_a","JEE_MAIN",p.opens.plusSeconds(1))
                    assertEquals(p.closes.toEpochMilli(),started.session.expiresAt)
                    store.save(p.assessmentId,slot,hash,started.session.sessionId,"synthetic_a",q.id,typed.type.name,typed.value,p.opens.plusSeconds(2))
                    started.session.sessionId
                }finally{db.close()}
            }
            open().let{db->try{
                val store=AceJeeTypedStore(db)
                val resumed=store.openStagedSession(p.assessmentId,slot,hash,"synthetic_a","JEE_MAIN",p.opens.plusSeconds(3))
                assertEquals(id,resumed.session.sessionId);assertEquals(typed.value,resumed.answers.single().responseValue)
                assertEquals(p.closes.toEpochMilli(),resumed.session.expiresAt)
                val closed=store.openStagedSession(p.assessmentId,slot,hash,"synthetic_a","JEE_MAIN",p.closes)
                assertEquals("AUTO_SUBMITTED",closed.session.status)
                val again=store.submit(p.assessmentId,slot,hash,id,"synthetic_a",p.closes.plusSeconds(1))
                assertEquals(closed.session,again)
                denied{store.save(p.assessmentId,slot,hash,id,"synthetic_a",q.id,typed.type.name,typed.value,p.closes)}
                assertEquals(0,db.aceJeeTypedDao().legacySessionCount(p.assessmentId))
                assertNull(db.assessmentDao().getResultForSessionSync(id))
            }finally{db.close()}}
        }finally{android.database.sqlite.SQLiteDatabase.deleteDatabase(f)}
    }
    @Test fun ownershipClockAndTypedInputFailClosed()=runBlocking {
        val db=openInMemory();try{
            val p=paper();val store=AceJeeTypedStore(db);store.stage(listOf(stage(p)),now(p))
            denied{store.openStagedSession(p.assessmentId,slot,hash,"synthetic_a","NEET",p.opens)}
            denied{store.openStagedSession(p.assessmentId,slot,hash,"synthetic_a","JEE_MAIN",p.opens.minusMillis(1))}
            val s=store.openStagedSession(p.assessmentId,slot,hash,"synthetic_a","JEE_MAIN",p.opens.plusSeconds(3)).session
            val q=p.questions()[20];val response=JeeTypedResponse.number(q,"12")
            denied{store.save(p.assessmentId,slot,hash,s.sessionId,"synthetic_b",q.id,response.type.name,response.value,p.opens.plusSeconds(4))}
            denied{store.save(p.assessmentId,slot,hash,s.sessionId,"synthetic_a",q.id,response.type.name,response.value,p.opens.plusSeconds(2))}
            denied{store.save(p.assessmentId,slot,hash,s.sessionId,"synthetic_a",q.id,"NUMBER","12.5",p.opens.plusSeconds(4))}
            assertTrue(db.aceJeeTypedDao().responses(s.sessionId).isEmpty())
            store.save(p.assessmentId,slot,hash,s.sessionId,"synthetic_a",q.id,response.type.name,response.value,p.opens.plusSeconds(4))
            store.save(p.assessmentId,slot,hash,s.sessionId,"synthetic_a",q.id,"BLANK","",p.opens.plusSeconds(5))
            val done=store.submit(p.assessmentId,slot,hash,s.sessionId,"synthetic_a",p.opens.plusSeconds(6))
            assertEquals("SUBMITTED",done.status)
            val repeated=store.openStagedSession(p.assessmentId,slot,hash,"synthetic_a","JEE_MAIN",p.opens.plusSeconds(7))
            assertEquals(s.sessionId,repeated.session.sessionId);assertEquals("BLANK",repeated.answers.single().responseType)
        }finally{db.close()}
    }
    @Test fun tamperedOrMissingV2CannotUseLegacyPath()=runBlocking {
        val db=openInMemory();try{
            val p=paper();val store=AceJeeTypedStore(db);store.stage(listOf(stage(p)),now(p))
            val bytes=p.canonicalBytes();bytes[0]=(bytes[0].toInt() xor 1).toByte()
            db.openHelper.writableDatabase.execSQL("UPDATE ace_jee_paper_snapshots_v2 SET canonicalPayload=? WHERE assessmentId=?",arrayOf(bytes,p.assessmentId))
            denied{store.openStagedSession(p.assessmentId,slot,hash,"synthetic_a","JEE_MAIN",p.opens)}
            assertNull(db.aceJeeTypedDao().sessionFor(p.assessmentId,"synthetic_a"))
            db.assessmentDao().insertAssessment(definition(p).copy(id="missing_v2"))
            denied{AceAssessmentSnapshotStore(db).read("missing_v2")}
        }finally{db.close()}
    }
    private fun advanced(s:JeeSundayPaperContract.Slot,offset:Int):JeeFrozenPaperV2 {
        val sections=JeeSundayPaperContract.Subject.values().map{
            JeeSundayPaperContract.Section(it,JeeSundayPaperContract.Kind.MULTIPLE_CHOICE,1,4,1,true)}
        val syllabus="a".repeat(64)
        val selections=sections.mapIndexed { index,section ->
            val id="synthetic_$offset-$index"
            val options=(0..3).map {JeeFrozenPaperV2.Option("$id-option$it",('A'+it).toString(),"Choice $it")}
            val content=JeeFrozenPaperV2.Content(id,"synthetic_concept",section.subject,section.kind,"Synthetic prompt","Synthetic explanation",options,3,null,null)
            val item=JeeSundayPaperContract.Item(id,(offset+index).toString(16).padStart(64,'0'),s.exam,section.subject,section.kind,index)
            JeeFrozenPaperV2.Selection(item,content)
        }
        val bindings=selections.associate { sel ->
            sel.item.id to JeeFrozenPaperV2.Binding(sel.item.id,sel.item.revisionSha256,sel.content.payloadSha256(),"synthetic",s.exam,2027,1,syllabus)
        }
        return JeeFrozenPaperV2.capture("synthetic_adv_$offset",s,2027,1,syllabus,"synthetic_policy",s.opens.minusSeconds(36000),sections,selections,bindings)
    }
    @Test fun advancedAtomicPairAndMultipleChoice()=runBlocking {
        val db=openInMemory();try{
            val slots=JeeSundayPaperContract.advancedSlots(date,Duration.ofMinutes(270))
            val a=advanced(slots[0],100);val b=advanced(slots[1],200)
            val store=AceJeeTypedStore(db)
            // Second-ID conflict must roll back first paper and definition.
            db.assessmentDao().insertAssessment(definition(b))
            denied{store.stage(listOf(stage(a,slots[0]),stage(b,slots[1])),a.opens.minusSeconds(60))}
            assertNull(db.assessmentDao().getAssessmentById(a.assessmentId));assertNull(db.aceJeeTypedDao().paper(a.assessmentId))
            val c=advanced(slots[1],300)
            store.stage(listOf(stage(a,slots[0]),stage(c,slots[1])),a.opens.minusSeconds(60))
            val s=store.openStagedSession(a.assessmentId,slots[0],a.sha256,"synthetic_a","JEE_ADVANCED",a.opens)
            val q=s.questions.first();val resp=JeeTypedResponse.choices(q,listOf(q.options[2].id,q.options[0].id))
            val saved=store.save(a.assessmentId,slots[0],a.sha256,s.session.sessionId,"synthetic_a",q.id,resp.type.name,resp.value,a.opens)
            assertEquals(listOf(q.options[0].id,q.options[2].id),JeeTypedResponse.choiceIds(saved.responseValue))
            assertNull(db.aceJeeTypedDao().sessionFor(c.assessmentId,"synthetic_a"))
        }finally{db.close()}
    }
    @Test fun migrateV15StageBuiltFromVerifiedV14Fixture()=runBlocking {
        // Native Room target validation; this intermediate v15 uses actual 14->15 SQL, not an old generated Room v15 class.
        val source=File(requireNotNull(System.getenv("ACE_V14_FIXTURE")))
        val expected="632e7a8907b933e91d9a5ea2d8c377651ca446df454ec09a746105aa5a36038f"
        val digest=MessageDigest.getInstance("SHA-256").digest(source.readBytes()).joinToString(""){"%02x".format(it.toInt() and 255)}
        assertEquals(expected,digest)
        val f=File.createTempFile("jee_v15_",".db");source.copyTo(f,overwrite=true)
        try{
            val helper=FrameworkSQLiteOpenHelperFactory().create(SupportSQLiteOpenHelper.Configuration.builder(ctx)
                .name(f.absolutePath).callback(object:SupportSQLiteOpenHelper.Callback(15){
                    override fun onCreate(db:androidx.sqlite.db.SupportSQLiteDatabase)=error("Existing v14 fixture required")
                    override fun onUpgrade(db:androidx.sqlite.db.SupportSQLiteDatabase,oldVersion:Int,newVersion:Int){
                        check(oldVersion==14 && newVersion==15);DatabaseMigrations.MIGRATION_14_15.migrate(db)
                    }
                }).build())
            try{assertEquals(15,helper.writableDatabase.version)}finally{helper.close()}
            fun open()=Room.databaseBuilder(ctx,AppDatabase::class.java,f.absolutePath).addMigrations(*DatabaseMigrations.ALL_MIGRATIONS).build()
            repeat(2){
                val db=open();try{
                    assertEquals(16,db.openHelper.writableDatabase.version)
                    val dao=db.assessmentDao()
                    assertEquals("Synthetic historical fixture",dao.getAssessmentById("ace_v14_paper")?.title)
                    assertEquals("ace_v14_link",dao.getQuestionsForAssessment("ace_v14_paper").single().id)
                    assertEquals("ace_v14_fixture",dao.getSessionById("ace_v14_session")?.studentId)
                    assertEquals("synthetic_choice",dao.getAttemptsForSessionSync("ace_v14_session").single().selectedOptionId)
                    assertEquals(4,dao.getResultForSessionSync("ace_v14_session")?.score)
                    assertNull(AceAssessmentSnapshotStore(db).read("ace_v14_paper"))
                    assertNull(db.aceJeeTypedDao().paper("ace_v14_paper"))
                    db.openHelper.writableDatabase.query("PRAGMA foreign_key_check").use{assertFalse(it.moveToFirst())}
                }finally{db.close()}
            }
        }finally{android.database.sqlite.SQLiteDatabase.deleteDatabase(f)}
    }
}
