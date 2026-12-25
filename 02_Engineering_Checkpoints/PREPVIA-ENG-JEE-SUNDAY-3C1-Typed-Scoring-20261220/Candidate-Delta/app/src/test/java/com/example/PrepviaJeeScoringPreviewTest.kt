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

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class PrepviaJeeScoringPreviewTest {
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
    @Test fun submittedPreviewDeterministicAndReadOnly()=runBlocking {
        val db=db();try {
            val p=paper();val store=AceJeeTypedStore(db);store.stage(listOf(stage(p)),p.opens.minusSeconds(60))
            val s=store.openStagedSession(p.assessmentId,slot,hash,"synthetic_a","JEE_MAIN",p.opens).session
            val q=p.questions().first();val chosen=listOf(q.options[1].id)
            val answer=JeeTypedResponse.choices(q,chosen)
            store.save(p.assessmentId,slot,hash,s.sessionId,"synthetic_a",q.id,answer.type.name,answer.value,p.opens.plusSeconds(1))
            val done=store.submit(p.assessmentId,slot,hash,s.sessionId,"synthetic_a",p.opens.plusSeconds(2))
            val before=db.aceJeeTypedDao().responses(s.sessionId)
            val preview=AceJeeScoringPreview(db)
            val a=preview.paper(request(p,s),"synthetic_a","JEE_MAIN",p.opens.plusSeconds(2))
            val b=preview.paper(request(p,s),"synthetic_a","JEE_MAIN",p.opens.plusSeconds(3))
            assertEquals(a.sha256,b.sha256);assertEquals(p.scoreChoiceIds(q.id,chosen),a.total.marks)
            assertEquals(300,a.total.maximum);assertEquals(74,a.total.unanswered)
            assertEquals(done,db.aceJeeTypedDao().session(s.sessionId))
            assertEquals(before,db.aceJeeTypedDao().responses(s.sessionId))
            assertNull(db.assessmentDao().getResultForSessionSync(s.sessionId))
            assertEquals(0,db.aceJeeTypedDao().legacySessionCount(p.assessmentId))
            assertEquals(16,db.openHelper.writableDatabase.version)
        }finally{db.close()}
    }
    @Test fun unsubmittedNeverScoredOrAutoClosedByPreview()=runBlocking {
        val db=db();try {
            val p=paper();val store=AceJeeTypedStore(db);store.stage(listOf(stage(p)),p.opens.minusSeconds(60))
            val s=store.openStagedSession(p.assessmentId,slot,hash,"synthetic_a","JEE_MAIN",p.opens).session
            val preview=AceJeeScoringPreview(db)
            denied{preview.paper(request(p,s),"synthetic_a","JEE_MAIN",p.closes.plusSeconds(1))}
            assertEquals(s,db.aceJeeTypedDao().session(s.sessionId))
            val done=store.submit(p.assessmentId,slot,hash,s.sessionId,"synthetic_a",p.closes)
            assertEquals("AUTO_SUBMITTED",done.status)
            assertEquals(0,preview.paper(request(p,s),"synthetic_a","JEE_MAIN",p.closes).total.marks)
        }finally{db.close()}
    }
    @Test fun wrongRequestOwnerClockAndRouteDenied()=runBlocking {
        val db=db();try {
            val p=paper();val store=AceJeeTypedStore(db);store.stage(listOf(stage(p)),p.opens.minusSeconds(60))
            val s=store.openStagedSession(p.assessmentId,slot,hash,"synthetic_a","JEE_MAIN",p.opens).session
            store.submit(p.assessmentId,slot,hash,s.sessionId,"synthetic_a",p.opens.plusSeconds(2))
            val preview=AceJeeScoringPreview(db);val r=request(p,s)
            denied{preview.paper(r,"synthetic_b","JEE_MAIN",p.opens.plusSeconds(2))}
            denied{preview.paper(r,"synthetic_a","NEET",p.opens.plusSeconds(2))}
            denied{preview.paper(r,"synthetic_a","JEE_MAIN",p.opens.plusSeconds(1))}
            denied{preview.paper(r.copy(expectedSha="0".repeat(64)),"synthetic_a","JEE_MAIN",p.opens.plusSeconds(2))}
            denied{preview.paper(r.copy(sessionId="absent"),"synthetic_a","JEE_MAIN",p.opens.plusSeconds(2))}
        }finally{db.close()}
    }
    @Test fun tamperedResponseAndPaperDenied()=runBlocking {
        val db=db();try {
            val p=paper();val store=AceJeeTypedStore(db);store.stage(listOf(stage(p)),p.opens.minusSeconds(60))
            val s=store.openStagedSession(p.assessmentId,slot,hash,"synthetic_a","JEE_MAIN",p.opens).session
            store.submit(p.assessmentId,slot,hash,s.sessionId,"synthetic_a",p.opens.plusSeconds(2))
            val preview=AceJeeScoringPreview(db);val r=request(p,s)
            // Simulate corrupt stored data through DAO, not a supported post-submission write.
            db.aceJeeTypedDao().insertResponse(AceJeeTypedResponse(s.sessionId,"unknown","BLANK","",p.opens.toEpochMilli()))
            denied{preview.paper(r,"synthetic_a","JEE_MAIN",p.opens.plusSeconds(2))}
            db.openHelper.writableDatabase.execSQL("DELETE FROM ace_jee_typed_responses WHERE sessionId=?",arrayOf(s.sessionId))
            val bytes=p.canonicalBytes();bytes[0]=(bytes[0].toInt() xor 1).toByte()
            db.openHelper.writableDatabase.execSQL("UPDATE ace_jee_paper_snapshots_v2 SET canonicalPayload=? WHERE assessmentId=?",arrayOf(bytes,p.assessmentId))
            denied{preview.paper(r,"synthetic_a","JEE_MAIN",p.opens.plusSeconds(2))}
            assertNull(db.assessmentDao().getResultForSessionSync(s.sessionId))
        }finally{db.close()}
    }
    @Test fun publishedOrMutatedDefinitionIsRejected()=runBlocking {
        val db=db();try {
            val p=paper();val store=AceJeeTypedStore(db);store.stage(listOf(stage(p)),p.opens.minusSeconds(60))
            val s=store.openStagedSession(p.assessmentId,slot,hash,"synthetic_a","JEE_MAIN",p.opens).session
            store.submit(p.assessmentId,slot,hash,s.sessionId,"synthetic_a",p.opens.plusSeconds(2))
            val preview=AceJeeScoringPreview(db);val r=request(p,s);val now=p.opens.plusSeconds(2)
            db.openHelper.writableDatabase.execSQL("UPDATE assessment_definitions SET isPublished=1 WHERE id=?",arrayOf(p.assessmentId))
            denied{preview.paper(r,"synthetic_a","JEE_MAIN",now)}
            db.openHelper.writableDatabase.execSQL("UPDATE assessment_definitions SET isPublished=0, maximumMarks=299 WHERE id=?",arrayOf(p.assessmentId))
            denied{preview.paper(r,"synthetic_a","JEE_MAIN",now)}
            assertNull(db.assessmentDao().getResultForSessionSync(s.sessionId))
        }finally{db.close()}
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
    @Test fun advancedAggregateRequiresBothFinalized()=runBlocking {
        val db=db();try {
            val slots=JeeSundayPaperContract.advancedSlots(date,Duration.ofMinutes(270))
            val a=adv(slots[0],100);val b=adv(slots[1],200)
            val store=AceJeeTypedStore(db);store.stage(listOf(stage(a,slots[0]),stage(b,slots[1])),a.opens.minusSeconds(60))
            val first=store.openStagedSession(a.assessmentId,slots[0],a.sha256,"synthetic_a","JEE_ADVANCED",a.opens).session
            store.submit(a.assessmentId,slots[0],a.sha256,first.sessionId,"synthetic_a",a.opens.plusSeconds(1))
            val second=store.openStagedSession(b.assessmentId,slots[1],b.sha256,"synthetic_a","JEE_ADVANCED",b.opens).session
            val ra=request(a,first,slots[0]);val rb=request(b,second,slots[1]);val preview=AceJeeScoringPreview(db)
            denied{preview.advancedPair(ra,rb,"synthetic_a","JEE_ADVANCED",b.opens)}
            val q=b.questions().first();val resp=JeeTypedResponse.choices(q,listOf(q.options[0].id))
            store.save(b.assessmentId,slots[1],b.sha256,second.sessionId,"synthetic_a",q.id,resp.type.name,resp.value,b.opens.plusSeconds(1))
            store.submit(b.assessmentId,slots[1],b.sha256,second.sessionId,"synthetic_a",b.opens.plusSeconds(2))
            val combined=preview.advancedPair(ra,rb,"synthetic_a","JEE_ADVANCED",b.opens.plusSeconds(2))
            assertEquals(24,combined.total.maximum);assertEquals(1,combined.total.marks)
            assertEquals(1,combined.total.partial);assertEquals(5,combined.total.unanswered)
            assertNull(db.assessmentDao().getResultForSessionSync(first.sessionId))
            assertNull(db.assessmentDao().getResultForSessionSync(second.sessionId))
            denied{preview.advancedPair(rb,ra,"synthetic_a","JEE_ADVANCED",b.opens.plusSeconds(2))}
        }finally{db.close()}
    }
}
