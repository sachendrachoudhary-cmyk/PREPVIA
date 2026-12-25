package com.example.data.ace

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.repository.JeeFrozenPaperV2
import com.example.data.repository.JeeSundayPaperContract
import com.example.data.repository.JeeSundayScoring
import java.time.Instant

/** Read-only synthetic staging adapter. No app callers, no result insertion, no release or admission authority.
 * Caller must provide independently trusted paper digest, identity, resolved slot and clock. */
internal class AceJeeScoringPreview(private val db:AppDatabase) {
    data class Request(val assessmentId:String,val slot:JeeSundayPaperContract.Slot,val expectedSha:String,val sessionId:String)
    private val dao=db.aceJeeTypedDao()
    private suspend fun load(request:Request,student:String,targetExam:String,now:Instant):Pair<JeeFrozenPaperV2,JeeSundayScoring.Result> {
        require(student.isNotBlank() && request.slot.acceptsProfile(targetExam))
        val time=now.toEpochMilli()
        require(time>=0 && now==Instant.ofEpochMilli(time))
        val id=request.assessmentId
        com.example.data.repository.RecoveryTargetPolicy.requireUnheld(id)
        check(db.aceAssessmentSnapshotDao().header(id)==null && dao.legacySessionCount(id)==0)
        val row=checkNotNull(dao.paper(id))
        check(row.formatVersion==JeeFrozenPaperV2.VERSION && row.sha256==request.expectedSha && row.slotId==request.slot.id())
        val p=JeeFrozenPaperV2.restore(row.canonicalPayload,request.expectedSha,id,request.slot)
        check(row.createdAt==p.createdAt.toEpochMilli())
        // Mirror the accepted stage/restore definition checks; never use mutable definitions to score.
        val d=checkNotNull(db.assessmentDao().getAssessmentById(id))
        check(d.id==p.assessmentId && d.examType==p.exam.name && d.assessmentType==AceJeeTypedStore.ASSESSMENT_TYPE &&
            !d.isPublished && d.startTime==p.opens.toEpochMilli() && d.endTime==p.closes.toEpochMilli() &&
            d.resultReleaseTime==p.results.toEpochMilli() && d.questionCount==p.questionCount &&
            d.maximumMarks==p.maximumMarks && d.durationSeconds==10800 && !d.shuffleQuestions && !d.shuffleOptions)
        val s=checkNotNull(dao.session(request.sessionId))
        check(s.sessionId==request.sessionId)
        val submission=JeeSundayScoring.Submission(s.sessionId,s.studentId,s.assessmentId,s.paperSha256,s.status,
            s.startedAt,s.expiresAt,s.lastActionAt,checkNotNull(s.submittedAt))
        val responses=dao.responses(s.sessionId).map { a ->
            JeeSundayScoring.Response(a.sessionId,a.questionId,a.responseType,a.responseValue,a.updatedAt)
        }
        return p to JeeSundayScoring.score(p,request.expectedSha,student,submission,responses,time)
    }
    suspend fun paper(request:Request,student:String,targetExam:String,now:Instant):JeeSundayScoring.Result =
        db.withTransaction { load(request,student,targetExam,now).second }

    suspend fun advancedPair(first:Request,second:Request,student:String,targetExam:String,now:Instant):JeeSundayScoring.Combined =
        db.withTransaction {
            val a=load(first,student,targetExam,now)
            val b=load(second,student,targetExam,now)
            JeeSundayScoring.combine(a.first,a.second,b.first,b.second)
        }
}
