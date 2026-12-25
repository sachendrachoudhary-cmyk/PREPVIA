package com.example.data.ace

import androidx.room.*
import com.example.data.local.AppDatabase
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.repository.JeeFrozenPaperV2
import com.example.data.repository.JeeSundayPaperContract
import com.example.data.repository.JeeTypedResponse
import java.time.Instant
import java.util.UUID

@Entity(tableName="ace_jee_paper_snapshots_v2",
    foreignKeys=[ForeignKey(entity=AssessmentDefinitionEntity::class,parentColumns=["id"],childColumns=["assessmentId"],onDelete=ForeignKey.RESTRICT)],
    indices=[Index(value=["slotId"],unique=true)])
data class AceJeePaperSnapshotV2(@PrimaryKey val assessmentId:String,val slotId:String,val formatVersion:Int,
    val createdAt:Long,val sha256:String,val canonicalPayload:ByteArray)

@Entity(tableName="ace_jee_typed_sessions",
    foreignKeys=[ForeignKey(entity=AceJeePaperSnapshotV2::class,parentColumns=["assessmentId"],childColumns=["assessmentId"],onDelete=ForeignKey.RESTRICT)],
    indices=[Index(value=["assessmentId","studentId"],unique=true)])
data class AceJeeTypedSession(@PrimaryKey val sessionId:String,val assessmentId:String,val studentId:String,
    val paperSha256:String,val startedAt:Long,val expiresAt:Long,val lastActionAt:Long,val submittedAt:Long?,val status:String)

@Entity(tableName="ace_jee_typed_responses",primaryKeys=["sessionId","questionId"],
    foreignKeys=[ForeignKey(entity=AceJeeTypedSession::class,parentColumns=["sessionId"],childColumns=["sessionId"],onDelete=ForeignKey.RESTRICT)])
data class AceJeeTypedResponse(val sessionId:String,val questionId:String,val responseType:String,val responseValue:String,
    val updatedAt:Long)

@Dao
interface AceJeeTypedDao {
    @Query("SELECT * FROM ace_jee_paper_snapshots_v2 WHERE assessmentId=:id")
    suspend fun paper(id:String):AceJeePaperSnapshotV2?
    @Query("SELECT COUNT(*) FROM ace_jee_paper_snapshots_v2 WHERE assessmentId=:id")
    suspend fun paperCount(id:String):Int
    @Query("SELECT COUNT(*) FROM assessment_sessions WHERE assessmentId=:id")
    suspend fun legacySessionCount(id:String):Int
    @Insert(onConflict=OnConflictStrategy.ABORT)
    suspend fun insertPaper(row:AceJeePaperSnapshotV2)
    @Query("SELECT * FROM ace_jee_typed_sessions WHERE sessionId=:id")
    suspend fun session(id:String):AceJeeTypedSession?
    @Query("SELECT * FROM ace_jee_typed_sessions WHERE assessmentId=:id AND studentId=:student")
    suspend fun sessionFor(id:String,student:String):AceJeeTypedSession?
    @Insert(onConflict=OnConflictStrategy.ABORT)
    suspend fun insertSession(row:AceJeeTypedSession)
    @Query("UPDATE ace_jee_typed_sessions SET lastActionAt=:now WHERE sessionId=:id AND studentId=:student AND paperSha256=:hash AND status='IN_PROGRESS' AND lastActionAt<=:now AND expiresAt>:now")
    suspend fun touch(id:String,student:String,hash:String,now:Long):Int
    @Query("UPDATE ace_jee_typed_sessions SET lastActionAt=:now, submittedAt=:now, status=:status WHERE sessionId=:id AND studentId=:student AND paperSha256=:hash AND status='IN_PROGRESS' AND lastActionAt<=:now AND submittedAt IS NULL")
    suspend fun finalizeSession(id:String,student:String,hash:String,now:Long,status:String):Int
    @Query("SELECT * FROM ace_jee_typed_responses WHERE sessionId=:id ORDER BY questionId")
    suspend fun responses(id:String):List<AceJeeTypedResponse>
    @Query("SELECT * FROM ace_jee_typed_responses WHERE sessionId=:id AND questionId=:question")
    suspend fun response(id:String,question:String):AceJeeTypedResponse?
    @Insert(onConflict=OnConflictStrategy.ABORT)
    suspend fun insertResponse(row:AceJeeTypedResponse)
    @Query("UPDATE ace_jee_typed_responses SET responseType=:type,responseValue=:value,updatedAt=:now WHERE sessionId=:id AND questionId=:question AND updatedAt<=:now AND EXISTS (SELECT 1 FROM ace_jee_typed_sessions s WHERE s.sessionId=:id AND s.status='IN_PROGRESS' AND s.lastActionAt=:now AND s.expiresAt>:now)")
    suspend fun updateResponse(id:String,question:String,type:String,value:String,now:Long):Int
}

/** Candidate staging only. No caller in app, no published assessment or result.
 *  Caller must resolve authenticated learner, exact slot, clock and independently trusted digest.
 *  Synthetic tests are the only callers at this checkpoint. */
internal class AceJeeTypedStore(private val db:AppDatabase) {
    companion object { const val ASSESSMENT_TYPE="JEE_SUNDAY_V2" }
    private val dao=db.aceJeeTypedDao()
    private val legacy=db.aceAssessmentSnapshotDao()
    data class Stage(val definition:AssessmentDefinitionEntity,val paper:JeeFrozenPaperV2,
        val expectedSlot:JeeSundayPaperContract.Slot,val expectedSha:String)
    data class SessionView(val session:AceJeeTypedSession,val questions:List<JeeFrozenPaperV2.QuestionView>,
        val answers:List<AceJeeTypedResponse>)
    private fun millis(now:Instant):Long {
        val value=now.toEpochMilli();require(value>=0 && now==Instant.ofEpochMilli(value));return value
    }
    private fun checkDefinition(d:AssessmentDefinitionEntity,p:JeeFrozenPaperV2) {
        require(d.id==p.assessmentId && d.examType==p.exam.name && d.assessmentType==ASSESSMENT_TYPE &&
            !d.isPublished && d.startTime==p.opens.toEpochMilli() && d.endTime==p.closes.toEpochMilli() &&
            d.resultReleaseTime==p.results.toEpochMilli() && d.questionCount==p.questionCount &&
            d.maximumMarks==p.maximumMarks && d.durationSeconds==10800 && !d.shuffleQuestions && !d.shuffleOptions)
    }
    private suspend fun available(id:String) {
        com.example.data.repository.RecoveryTargetPolicy.requireUnheld(id)
        check(legacy.header(id)==null && dao.legacySessionCount(id)==0) {"Legacy and V2 papers cannot coexist"}
    }
    suspend fun stage(papers:List<Stage>,now:Instant) = db.withTransaction {
        val staged=papers.toList()
        require(staged.size in 1..2)
        val verified=staged.map { s ->
            val p=JeeFrozenPaperV2.restore(s.paper.canonicalBytes(),s.expectedSha,s.definition.id,s.expectedSlot)
            checkDefinition(s.definition,p);require(millis(now)>=p.createdAt.toEpochMilli() && now.isBefore(p.opens))
            p
        }
        if(verified[0].exam==JeeSundayPaperContract.Exam.JEE_MAIN) require(verified.size==1)
        else {require(verified.size==2);JeeFrozenPaperV2.requireAdvancedPair(verified[0],verified[1])}
        for((i,s) in staged.withIndex()) {
            val p=verified[i]
            available(p.assessmentId)
            check(dao.paperCount(p.assessmentId)==0 && db.assessmentDao().getAssessmentById(p.assessmentId)==null) {"Paper already exists"}
            db.assessmentDao().insertAssessment(s.definition)
            dao.insertPaper(AceJeePaperSnapshotV2(p.assessmentId,p.slotId,JeeFrozenPaperV2.VERSION,
                p.createdAt.toEpochMilli(),p.sha256,p.canonicalBytes()))
        }
    }
    private suspend fun restored(id:String,slot:JeeSundayPaperContract.Slot,expectedSha:String):JeeFrozenPaperV2 {
        available(id)
        val row=checkNotNull(dao.paper(id)) {"Frozen V2 paper missing"}
        check(row.formatVersion==JeeFrozenPaperV2.VERSION && row.sha256==expectedSha && row.slotId==slot.id())
        val p=JeeFrozenPaperV2.restore(row.canonicalPayload,expectedSha,id,slot)
        check(row.createdAt==p.createdAt.toEpochMilli())
        checkDefinition(checkNotNull(db.assessmentDao().getAssessmentById(id)),p)
        return p
    }
    private fun owner(session:AceJeeTypedSession,student:String,p:JeeFrozenPaperV2,now:Long) {
        require(student.isNotBlank() && session.studentId==student && session.assessmentId==p.assessmentId &&
            session.paperSha256==p.sha256 && session.expiresAt==p.closes.toEpochMilli())
        check(session.startedAt>=p.opens.toEpochMilli() && session.startedAt<session.expiresAt &&
            session.lastActionAt>=session.startedAt)
        when(session.status) {
            "IN_PROGRESS" -> check(session.submittedAt==null && session.lastActionAt<session.expiresAt)
            "SUBMITTED" -> check(session.submittedAt==session.lastActionAt && session.lastActionAt<session.expiresAt)
            "AUTO_SUBMITTED" -> check(session.submittedAt==session.lastActionAt && session.lastActionAt>=session.expiresAt)
            else -> error("Invalid typed session status")
        }
        JeeTypedResponse.requireMonotonic(session.lastActionAt,now)
    }
    private fun question(p:JeeFrozenPaperV2,id:String)=requireNotNull(p.questions().firstOrNull{it.id==id}){"Question not in frozen paper"}
    private suspend fun view(p:JeeFrozenPaperV2,s:AceJeeTypedSession):SessionView {
        val answers=dao.responses(s.sessionId)
        for(a in answers) {
            check(a.sessionId==s.sessionId && a.updatedAt>=s.startedAt && a.updatedAt<s.expiresAt && a.updatedAt<=s.lastActionAt)
            JeeTypedResponse.restore(question(p,a.questionId),a.responseType,a.responseValue)
        }
        return SessionView(s,p.questions(),answers)
    }
    /** Closed/resolved sessions never create a second attempt. Time must come from trusted caller. */
    suspend fun openStagedSession(id:String,slot:JeeSundayPaperContract.Slot,expectedSha:String,student:String,
        targetExam:String,now:Instant):SessionView = db.withTransaction {
        require(student.isNotBlank() && slot.acceptsProfile(targetExam))
        val p=restored(id,slot,expectedSha)
        val time=millis(now)
        val existing=dao.sessionFor(id,student)
        if(existing!=null) {
            owner(existing,student,p,time)
            if(existing.status=="IN_PROGRESS" && time>=existing.expiresAt) {
                view(p,existing) // validate stored responses before closure
                check(dao.finalizeSession(existing.sessionId,student,p.sha256,time,"AUTO_SUBMITTED")==1)
                return@withTransaction view(p,checkNotNull(dao.session(existing.sessionId)))
            }
            if(existing.status=="IN_PROGRESS") {
                JeeTypedResponse.requireOpen(p.opens,p.closes,now)
                check(dao.touch(existing.sessionId,student,p.sha256,time)==1)
                return@withTransaction view(p,checkNotNull(dao.session(existing.sessionId)))
            }
            check(existing.status in setOf("SUBMITTED","AUTO_SUBMITTED") && existing.submittedAt!=null)
            return@withTransaction view(p,existing)
        }
        JeeTypedResponse.requireOpen(p.opens,p.closes,now)
        val session=AceJeeTypedSession("jee_v2_"+UUID.randomUUID(),id,student,p.sha256,time,p.closes.toEpochMilli(),time,null,"IN_PROGRESS")
        dao.insertSession(session)
        view(p,session)
    }
    suspend fun save(id:String,slot:JeeSundayPaperContract.Slot,expectedSha:String,sessionId:String,student:String,
        questionId:String,responseType:String,responseValue:String,now:Instant):AceJeeTypedResponse=db.withTransaction {
        val p=restored(id,slot,expectedSha);val s=checkNotNull(dao.session(sessionId));val time=millis(now)
        owner(s,student,p,time);check(s.status=="IN_PROGRESS" && s.submittedAt==null)
        JeeTypedResponse.requireOpen(p.opens,p.closes,now)
        val response=JeeTypedResponse.restore(question(p,questionId),responseType,responseValue)
        check(dao.touch(sessionId,student,p.sha256,time)==1)
        val row=AceJeeTypedResponse(sessionId,questionId,response.type.name,response.value,time)
        if(dao.response(sessionId,questionId)==null)dao.insertResponse(row)
        else check(dao.updateResponse(sessionId,questionId,row.responseType,row.responseValue,time)==1)
        row
    }
    /** Finalize answer storage once, without evaluation or learner-facing score. */
    suspend fun submit(id:String,slot:JeeSundayPaperContract.Slot,expectedSha:String,sessionId:String,student:String,
        now:Instant):AceJeeTypedSession=db.withTransaction {
        val p=restored(id,slot,expectedSha);val s=checkNotNull(dao.session(sessionId));val time=millis(now)
        owner(s,student,p,time)
        view(p,s)
        if(s.status in setOf("SUBMITTED","AUTO_SUBMITTED")) {check(s.submittedAt!=null);return@withTransaction s}
        check(s.status=="IN_PROGRESS" && s.submittedAt==null)
        check(dao.finalizeSession(sessionId,student,p.sha256,time,if(JeeTypedResponse.autoSubmission(p.closes,now))"AUTO_SUBMITTED" else "SUBMITTED")==1)
        checkNotNull(dao.session(sessionId))
    }
}
