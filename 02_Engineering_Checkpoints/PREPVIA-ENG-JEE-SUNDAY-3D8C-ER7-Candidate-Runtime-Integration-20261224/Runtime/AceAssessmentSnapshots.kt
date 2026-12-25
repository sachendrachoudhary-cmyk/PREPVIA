package com.example.data.ace

import androidx.room.*
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.local.AppDatabase
import androidx.room.withTransaction
import com.example.data.repository.RecoveryTargetPolicy
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.security.MessageDigest

@Entity(tableName="ace_assessment_snapshots", foreignKeys=[ForeignKey(entity=AssessmentDefinitionEntity::class,parentColumns=["id"],childColumns=["assessmentId"],onDelete=ForeignKey.CASCADE)])
data class AceAssessmentSnapshot(@PrimaryKey val assessmentId:String, val version:Int, val createdAt:Long, val questionCount:Int, val maximumMarks:Int, val sha256:String)
@Entity(tableName="ace_assessment_question_snapshots", primaryKeys=["assessmentId","questionId"], foreignKeys=[ForeignKey(entity=AceAssessmentSnapshot::class,parentColumns=["assessmentId"],childColumns=["assessmentId"],onDelete=ForeignKey.CASCADE)])
data class AceAssessmentQuestionSnapshot(val assessmentId:String,val questionId:String,val conceptId:String,val questionType:String,val prompt:String,val explanation:String,val orderIndex:Int,val marks:Int,val negativeMarks:Int)
@Entity(tableName="ace_assessment_option_snapshots", primaryKeys=["assessmentId","questionId","optionId"], foreignKeys=[ForeignKey(entity=AceAssessmentQuestionSnapshot::class,parentColumns=["assessmentId","questionId"],childColumns=["assessmentId","questionId"],onDelete=ForeignKey.CASCADE)])
data class AceAssessmentOptionSnapshot(val assessmentId:String,val questionId:String,val optionId:String,val label:String,val text:String,val isCorrect:Boolean)

@Dao
interface AceAssessmentSnapshotDao {
    @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insertHeader(row:AceAssessmentSnapshot)
    @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insertQuestions(rows:List<AceAssessmentQuestionSnapshot>)
    @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insertOptions(rows:List<AceAssessmentOptionSnapshot>)
    @Query("SELECT * FROM ace_assessment_snapshots WHERE assessmentId=:id") suspend fun header(id:String):AceAssessmentSnapshot?
    @Query("SELECT * FROM ace_assessment_question_snapshots WHERE assessmentId=:id ORDER BY orderIndex,questionId") suspend fun questions(id:String):List<AceAssessmentQuestionSnapshot>
    @Query("SELECT * FROM ace_assessment_option_snapshots WHERE assessmentId=:id ORDER BY questionId,label,optionId") suspend fun options(id:String):List<AceAssessmentOptionSnapshot>
}

data class AceAssessmentSnapshotBundle(val header:AceAssessmentSnapshot,val questions:List<AceAssessmentQuestionSnapshot>,val options:List<AceAssessmentOptionSnapshot>)

/** Persistence foundation only. Not called by live assessment creation or scoring. */
class AceAssessmentSnapshotStore(private val db:AppDatabase) {
    private val dao=db.aceAssessmentSnapshotDao()
    private fun digest(h:AceAssessmentSnapshot, qs:List<AceAssessmentQuestionSnapshot>, os:List<AceAssessmentOptionSnapshot>):String {
        val bytes=ByteArrayOutputStream()
        DataOutputStream(bytes).use { out ->
            fun field(s:String) { val b=s.toByteArray(Charsets.UTF_8); out.writeInt(b.size); out.write(b) }
            field("ACE-ASSESSMENT-SNAPSHOT-V1"); field(h.assessmentId); out.writeInt(h.version); out.writeLong(h.createdAt); out.writeInt(h.questionCount); out.writeInt(h.maximumMarks)
            out.writeInt(qs.size)
            qs.sortedWith(compareBy({it.orderIndex},{it.questionId})).forEach { q ->
                field(q.assessmentId); field(q.questionId); field(q.conceptId); field(q.questionType); field(q.prompt); field(q.explanation); out.writeInt(q.orderIndex); out.writeInt(q.marks); out.writeInt(q.negativeMarks)
            }
            out.writeInt(os.size)
            os.sortedWith(compareBy({it.questionId},{it.label},{it.optionId})).forEach { o ->
                field(o.assessmentId); field(o.questionId); field(o.optionId); field(o.label); field(o.text); out.writeBoolean(o.isCorrect)
            }
        }
        return MessageDigest.getInstance("SHA-256").digest(bytes.toByteArray()).joinToString("") { "%02x".format(it.toInt() and 255) }
    }
    private fun validate(h:AceAssessmentSnapshot, qs:List<AceAssessmentQuestionSnapshot>, os:List<AceAssessmentOptionSnapshot>) {
        require(h.assessmentId.isNotBlank() && h.version==1 && h.createdAt>=0 && qs.isNotEmpty() && qs.size==h.questionCount)
        require(qs.map { it.questionId }.distinct().size==qs.size && qs.map { it.orderIndex }.distinct().size==qs.size)
        require(qs.sumOf { it.marks.toLong() }==h.maximumMarks.toLong())
        require(qs.all { it.assessmentId==h.assessmentId && it.questionId.isNotBlank() && it.conceptId.isNotBlank() && it.prompt.isNotBlank() && it.explanation.isNotBlank() && it.orderIndex>=0 && it.marks>0 && it.negativeMarks>=0 && it.questionType.uppercase() in setOf("MCQ","PYQ") })
        require(os.all { it.assessmentId==h.assessmentId && qs.any { q -> q.questionId==it.questionId } && it.optionId.isNotBlank() && it.text.isNotBlank() })
        require(os.map { it.optionId }.distinct().size==os.size)
        for(q in qs) { val opts=os.filter { it.questionId==q.questionId }; require(opts.size==4 && opts.map { it.label }.toSet()==setOf("A","B","C","D") && opts.map { it.text.trim() }.distinct().size==4 && opts.count { it.isCorrect }==1) }
    }
    private suspend fun requireLegacyFormat(id:String) {
        RecoveryTargetPolicy.requireUnheld(id)
        check(db.assessmentDao().getAssessmentById(id)?.assessmentType != AceJeeTypedStore.ASSESSMENT_TYPE &&
            db.aceJeeTypedDao().paperCount(id)==0) {"Dedicated JEE V2 paper cannot enter legacy snapshot engine"}
    }
    suspend fun capture(id:String, createdAt:Long):AceAssessmentSnapshotBundle = db.withTransaction {
        requireLegacyFormat(id)
        check(dao.header(id)==null) { "Snapshot already exists" }
        val definition=requireNotNull(db.assessmentDao().getAssessmentById(id))
        // Never assert that an existing attempted paper is an original snapshot.
        val cursor=db.openHelper.writableDatabase.query("SELECT COUNT(*) FROM assessment_sessions WHERE assessmentId = ?", arrayOf(id))
        cursor.use { check(it.moveToFirst() && it.getInt(0)==0) { "Existing sessions cannot be retroactively certified" } }
        val eligible=db.questionDao().getEligiblePublishedQuestionsSync().associateBy { it.id }
        val links=db.assessmentDao().getQuestionsForAssessment(id)
        val questions=links.map { l -> val q=requireNotNull(eligible[l.questionId]); AceAssessmentQuestionSnapshot(id,q.id,q.conceptId,q.questionType,q.prompt,q.explanation,l.orderIndex,l.marks,l.negativeMarks) }
        val options=questions.flatMap { q -> db.questionOptionDao().getOptionsForQuestionSync(q.questionId).map { o -> AceAssessmentOptionSnapshot(id,q.questionId,o.id,o.label,o.text,o.isCorrect) } }
        val h=AceAssessmentSnapshot(id,1,createdAt,definition.questionCount,definition.maximumMarks,"")
        validate(h,questions,options)
        val sealed=h.copy(sha256=digest(h,questions,options))
        dao.insertHeader(sealed); dao.insertQuestions(questions); dao.insertOptions(options)
        AceAssessmentSnapshotBundle(sealed,questions,options)
    }
    suspend fun read(id:String):AceAssessmentSnapshotBundle? = db.withTransaction {
        requireLegacyFormat(id)
        val h=dao.header(id) ?: return@withTransaction null
        val qs=dao.questions(id); val os=dao.options(id)
        validate(h,qs,os); check(h.sha256==digest(h,qs,os)) { "Snapshot fingerprint mismatch" }
        AceAssessmentSnapshotBundle(h,qs,os)
    }
}
