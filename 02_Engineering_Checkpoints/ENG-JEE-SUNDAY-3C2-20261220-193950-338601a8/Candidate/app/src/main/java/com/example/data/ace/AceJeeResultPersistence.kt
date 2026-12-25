package com.example.data.ace

import androidx.room.*
import com.example.data.local.AppDatabase
import com.example.data.repository.JeeSundayAdmission
import com.example.data.repository.JeeSundayPaperContract
import com.example.data.repository.JeeSundayResultEvidence
import com.example.data.repository.JeeSundayResultRelease
import com.example.data.repository.JeeSundayScoring
import java.time.Instant

@Entity(tableName="ace_jee_sealed_results",
    foreignKeys=[ForeignKey(entity=AceJeeTypedSession::class,parentColumns=["sessionId"],childColumns=["sessionId"],onDelete=ForeignKey.RESTRICT)])
data class AceJeeSealedResult(@PrimaryKey val sessionId:String,val formatVersion:Int,val submissionSha256:String,
    val resultSha256:String,val canonicalEvidence:ByteArray)

@Entity(tableName="ace_jee_advanced_results",
    foreignKeys=[
        ForeignKey(entity=AceJeeSealedResult::class,parentColumns=["sessionId"],childColumns=["firstSessionId"],onDelete=ForeignKey.RESTRICT),
        ForeignKey(entity=AceJeeSealedResult::class,parentColumns=["sessionId"],childColumns=["secondSessionId"],onDelete=ForeignKey.RESTRICT)],
    indices=[Index(value=["secondSessionId"],unique=true)])
data class AceJeeAdvancedResult(@PrimaryKey val firstSessionId:String,val secondSessionId:String,val formatVersion:Int,
    val combinedSha256:String,val canonicalEvidence:ByteArray)

@Dao
interface AceJeeResultDao {
    @Query("SELECT * FROM ace_jee_sealed_results WHERE sessionId=:id")
    suspend fun paper(id:String):AceJeeSealedResult?
    @Query("SELECT * FROM ace_jee_advanced_results WHERE firstSessionId=:id")
    suspend fun pair(id:String):AceJeeAdvancedResult?
    @Query("SELECT * FROM ace_jee_advanced_results WHERE secondSessionId=:id")
    suspend fun pairForSecond(id:String):AceJeeAdvancedResult?
    @Insert(onConflict=OnConflictStrategy.ABORT)
    suspend fun insertPaper(row:AceJeeSealedResult)
    @Insert(onConflict=OnConflictStrategy.ABORT)
    suspend fun insertPair(row:AceJeeAdvancedResult)
}

/** Staging only. No app callers; no legacy result writes; no live result disclosure.
 * Every store or verification operation recomputes from frozen typed evidence in one transaction.
 * No UPDATE/DELETE API. An exact retry is a no-op; any conflicting row fails closed. */
internal class AceJeeResultStore(private val db:AppDatabase) {
    private val dao=db.aceJeeResultDao()
    private val preview=AceJeeScoringPreview(db)
    private fun row(r:JeeSundayScoring.Result)=AceJeeSealedResult(r.submission.sessionId,JeeSundayResultEvidence.VERSION,
        r.submissionSha256,r.sha256,JeeSundayResultEvidence.paper(r))
    private fun row(a:JeeSundayScoring.Result,b:JeeSundayScoring.Result,c:JeeSundayScoring.Combined)=
        AceJeeAdvancedResult(a.submission.sessionId,b.submission.sessionId,JeeSundayResultEvidence.VERSION,
            c.sha256,JeeSundayResultEvidence.combined(c))
    private fun same(a:AceJeeSealedResult,b:AceJeeSealedResult)=a.sessionId==b.sessionId&&a.formatVersion==b.formatVersion&&
        a.submissionSha256==b.submissionSha256&&a.resultSha256==b.resultSha256&&a.canonicalEvidence.contentEquals(b.canonicalEvidence)
    private fun same(a:AceJeeAdvancedResult,b:AceJeeAdvancedResult)=a.firstSessionId==b.firstSessionId&&
        a.secondSessionId==b.secondSessionId&&a.formatVersion==b.formatVersion&&a.combinedSha256==b.combinedSha256&&
        a.canonicalEvidence.contentEquals(b.canonicalEvidence)
    private suspend fun main(r:AceJeeScoringPreview.Request,student:String,now:Instant):JeeSundayScoring.Result {
        require(r.slot.exam==JeeSundayPaperContract.Exam.JEE_MAIN)
        return preview.paper(r,student,"JEE_MAIN",now)
    }
    private data class PairEvidence(val a:JeeSundayScoring.Result,val b:JeeSundayScoring.Result,val c:JeeSundayScoring.Combined)
    private suspend fun advanced(a:AceJeeScoringPreview.Request,b:AceJeeScoringPreview.Request,student:String,now:Instant):PairEvidence {
        require(a.slot.exam==JeeSundayPaperContract.Exam.JEE_ADVANCED&&b.slot.exam==JeeSundayPaperContract.Exam.JEE_ADVANCED)
        // Nested read transactions reuse caller's transaction. Accepted pair scorer enforces full exact pair.
        val c=preview.advancedPair(a,b,student,"JEE_ADVANCED",now)
        return PairEvidence(preview.paper(a,student,"JEE_ADVANCED",now),preview.paper(b,student,"JEE_ADVANCED",now),c)
    }
    suspend fun sealMain(r:AceJeeScoringPreview.Request,student:String,now:Instant):String=db.withTransaction {
        val wanted=row(main(r,student,now))
        check(dao.pair(wanted.sessionId)==null&&dao.pairForSecond(wanted.sessionId)==null){"Unexpected Advanced association"}
        val current=dao.paper(wanted.sessionId)
        if(current==null)dao.insertPaper(wanted) else check(same(wanted,current)){"Result evidence conflict"}
        wanted.resultSha256
    }
    suspend fun sealAdvanced(a:AceJeeScoringPreview.Request,b:AceJeeScoringPreview.Request,student:String,now:Instant):String=db.withTransaction {
        val evidence=advanced(a,b,student,now)
        val first=row(evidence.a);val second=row(evidence.b);val combined=row(evidence.a,evidence.b,evidence.c)
        check(dao.pair(second.sessionId)==null&&dao.pairForSecond(first.sessionId)==null){"Reversed or reused Advanced session"}
        val oldA=dao.paper(first.sessionId);val oldB=dao.paper(second.sessionId);val oldC=dao.pair(combined.firstSessionId)
        val oldSecond=dao.pairForSecond(combined.secondSessionId)
        if(oldA==null&&oldB==null&&oldC==null&&oldSecond==null){
            dao.insertPaper(first);dao.insertPaper(second);dao.insertPair(combined)
        }else {
            check(oldA!=null&&oldB!=null&&oldC!=null&&oldSecond!=null&&same(first,oldA)&&same(second,oldB)&&
                same(combined,oldC)&&same(combined,oldSecond)){"Advanced evidence conflict or incomplete persisted pair"}
        }
        combined.combinedSha256
    }
    /** Status only. Does not expose payload or scores. Default policy has no authority keys. */
    suspend fun releaseMainStatus(r:AceJeeScoringPreview.Request,principal:JeeSundayAdmission.Principal,now:Instant,
        policy:JeeSundayResultRelease=JeeSundayResultRelease(),grant:JeeSundayResultRelease.Grant?=null,signature:ByteArray?=null):
        JeeSundayResultRelease.Decision=db.withTransaction {
        require(principal.auth==JeeSundayAdmission.Auth.ONLINE_ACTIVE&&principal.targetExam=="JEE_MAIN")
        val result=main(r,principal.profileId,now);val wanted=row(result)
        check(dao.pair(wanted.sessionId)==null&&dao.pairForSecond(wanted.sessionId)==null){"Unexpected Advanced association"}
        check(same(wanted,checkNotNull(dao.paper(wanted.sessionId)))){"Result evidence conflict"}
        policy.evaluate(JeeSundayResultRelease.main(result,r.slot),principal,now.toEpochMilli(),grant,signature)
    }
    suspend fun releaseAdvancedStatus(a:AceJeeScoringPreview.Request,b:AceJeeScoringPreview.Request,principal:JeeSundayAdmission.Principal,
        now:Instant,policy:JeeSundayResultRelease=JeeSundayResultRelease(),grant:JeeSundayResultRelease.Grant?=null,signature:ByteArray?=null):
        JeeSundayResultRelease.Decision=db.withTransaction {
        require(principal.auth==JeeSundayAdmission.Auth.ONLINE_ACTIVE&&principal.targetExam=="JEE_ADVANCED")
        val evidence=advanced(a,b,principal.profileId,now);val first=row(evidence.a);val second=row(evidence.b)
        val combined=row(evidence.a,evidence.b,evidence.c)
        check(dao.pair(second.sessionId)==null&&dao.pairForSecond(first.sessionId)==null){"Reversed or reused Advanced session"}
        check(same(first,checkNotNull(dao.paper(first.sessionId)))&&same(second,checkNotNull(dao.paper(second.sessionId)))&&
            same(combined,checkNotNull(dao.pair(combined.firstSessionId)))&&same(combined,checkNotNull(dao.pairForSecond(combined.secondSessionId)))){"Advanced evidence conflict"}
        policy.evaluate(JeeSundayResultRelease.advanced(evidence.a,a.slot,evidence.b,b.slot,evidence.c),principal,now.toEpochMilli(),grant,signature)
    }
}
