package com.example.data.ace

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.model.*
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

/** Isolated v1 package pilot. No production identity, startup or publication integration. */
internal class AceStagingPublicationController(private val db:AppDatabase) {
    init { require(db.openHelper.databaseName == null) }
    private val dao = db.acePublicationDao()
    private val policy = AceGovernancePolicy(db)
    private fun sha(s:String) = MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it.toInt() and 255) }
    private fun arr(vararg fields:Any?):JSONArray = JSONArray().also { a -> fields.forEach { a.put(it ?: JSONObject.NULL) } }
    private fun list(values:List<String>) = JSONArray(values)
    private data class Snapshot(val hash:String, val subjects:Set<String>, val notes:List<ConceptContentEntity>, val questions:List<QuestionEntity>)
    private suspend fun snapshot(id:String):Snapshot {
        val members = dao.members(id)
        require(members.isNotEmpty())
        val notes = mutableListOf<ConceptContentEntity>(); val questions = mutableListOf<QuestionEntity>()
        val subjects = mutableSetOf<String>(); val data = JSONArray()
        val contents = db.conceptContentDao().getAllContents().first().associateBy { it.id }
        val chapters = db.chapterDao().getAllChaptersSync().associateBy { it.id }
        for (m in members) {
            val row = when(m.recordType) {
                "note" -> {
                    val n = requireNotNull(contents[m.recordId]); require(n.status == "draft" && n.approvedBy == null && n.approvedAt == null)
                    require(db.conceptContentDao().getLatestContentForConceptSync(n.conceptId) == n)
                    require(n.explanationSimple.isNotBlank() && n.explanationStandard.isNotBlank() && n.sourceNotes.matches(Regex(".+; SHA256=[0-9a-f]{64}")))
                    notes.add(n)
                    arr(n.id,n.conceptId,n.version,n.explanationSimple,n.explanationStandard,n.explanationAdvanced,n.analogy,list(n.examples),list(n.keyPoints),list(n.commonMistakes),list(n.misconceptions),n.formulaJson,n.visualSpec,n.diagramAssetUrl,n.sourceNotes,n.sourceTier,n.aiProvider,n.generatedAt)
                }
                "question" -> {
                    val q = requireNotNull(db.questionDao().getQuestionByIdSync(m.recordId)); require(q.status == "draft" && q.verifiedAt == null && q.questionType == "mcq" && q.prompt.isNotBlank() && q.explanation.isNotBlank())
                    val opts = db.questionOptionDao().getOptionsForQuestionSync(q.id)
                    require(opts.map { it.label } == listOf("A","B","C","D") && opts.count { it.isCorrect } == 1 && opts.all { it.text.isNotBlank() } && opts.map { it.text.trim().lowercase() }.toSet().size == 4)
                    questions.add(q)
                    val options = JSONArray(); opts.forEach { options.put(arr(it.id,it.questionId,it.label,it.text,it.isCorrect)) }
                    arr(q.id,q.conceptId,q.difficulty,q.questionType,q.prompt,q.explanation,q.aiProvider,q.generatedAt,options)
                }
                else -> throw IllegalArgumentException("Unknown membership type")
            }
            val concept = requireNotNull(db.conceptDao().getConceptById(row.getString(1)))
            val chapter = requireNotNull(chapters[concept.chapterId]); subjects.add(chapter.subjectId)
            data.put(arr(m.recordType,row,arr(concept.id,concept.chapterId,concept.name,concept.slug,concept.difficulty,list(concept.prerequisites),concept.orderIndex),arr(chapter.id,chapter.subjectId,chapter.name,chapter.levelLabel)))
        }
        require(notes.isNotEmpty() && questions.isNotEmpty())
        require(questions.map { it.conceptId }.toSet() == notes.map { it.conceptId }.toSet())
        require(notes.map { it.conceptId }.toSet().size == notes.size)
        return Snapshot(sha(data.toString()),subjects,notes,questions)
    }
    /** Only newly imported v1 packages; ownership and intake snapshot recorded atomically. */
    suspend fun intake(raw:String, digest:String, author:String):String = db.withTransaction {
        require(author.isNotBlank() && raw.length <= 4_000_000)
        val p=JSONObject(raw); val id=p.getString("packageId"); require(p.getInt("contentVersion")==1)
        require(db.acePackageRevisionDao().latest(id)==null && dao.members(id).isEmpty())
        val units=p.getJSONArray("units")
        val members=mutableListOf<AcePackageMembershipEntity>()
        for (i in 0 until units.length()) {
            val u=units.getJSONObject(i); val c=u.getString("conceptId")
            require(db.conceptDao().getConceptById(c)==null)
            members.add(AcePackageMembershipEntity("note", "${c}_v1", id))
            val qs=u.getJSONArray("questions")
            for(j in 0 until qs.length()) {
                val q=qs.getJSONObject(j).getString("id"); require(db.questionDao().getQuestionByIdSync(q)==null)
                members.add(AcePackageMembershipEntity("question",q,id))
            }
        }
        for (m in members) require(daoMemberAbsent(m))
        val result=AceVersionedDraftImporter(db).importDraft(raw,digest); require(!result.skipped)
        require(members.toSet().size == members.size) { "Duplicate package membership" }
        members.forEach { db.aceGovernanceDao().insertMembership(it) }
        val stored = dao.members(id)
        require(stored.size == members.size && stored.toSet() == members.toSet()) { "Incomplete package membership" }
        val s=snapshot(id)
        dao.insertEvent(AcePublicationEventEntity(id,1,"INTAKE",result.revision.sha256,s.hash,author,System.currentTimeMillis()))
        s.hash
    }
    private suspend fun daoMemberAbsent(m:AcePackageMembershipEntity)=db.aceGovernanceDao().membership(m.recordType,m.recordId)==null
    private suspend fun intakeEvent(id:String,digest:String):AcePublicationEventEntity {
        val r=requireNotNull(db.acePackageRevisionDao().latest(id)); require(r.contentVersion==1 && r.sha256==digest && r.status=="draft")
        val e=requireNotNull(dao.event(id,1,"INTAKE")); require(e.packageSha==digest); return e
    }
    suspend fun review(id:String,digest:String,expectedSnapshot:String,reviewer:String,decision:String,evidenceRef:String) = db.withTransaction {
        val e=intakeEvent(id,digest); val s=snapshot(id)
        require(s.hash==e.snapshotSha && s.hash==expectedSnapshot && reviewer!=e.actorId && evidenceRef.isNotBlank())
        require(decision in setOf("APPROVE","REJECT","REQUEST_CORRECTION"))
        require(s.subjects.all { policy.hasLocalAssignment(reviewer,it,AceGovernancePolicy.Role.REVIEWER) })
        require(dao.approval(id,1)==null)
        dao.insertApproval(AceApprovalEvidenceEntity(id,1,digest,s.hash,reviewer,decision,evidenceRef,System.currentTimeMillis()))
    }
    suspend fun publish(id:String,digest:String,publisher:String) = db.withTransaction {
        val e=intakeEvent(id,digest); val s=snapshot(id); val a=requireNotNull(dao.approval(id,1))
        require(dao.event(id,1,"PUBLISH")==null && a.decision=="APPROVE" && a.packageSha==digest && a.snapshotSha==s.hash && e.snapshotSha==s.hash)
        require(publisher!=a.reviewerId && publisher!=e.actorId)
        require(s.subjects.all { policy.hasLocalAssignment(publisher,it,AceGovernancePolicy.Role.PUBLISHER) && policy.hasLocalAssignment(a.reviewerId,it,AceGovernancePolicy.Role.REVIEWER) })
        s.notes.forEach { db.conceptContentDao().updateContent(it.copy(status="published")) }
        s.questions.forEach { db.questionDao().updateQuestionStatus(it.id,"published",null) }
        dao.insertEvent(AcePublicationEventEntity(id,1,"PUBLISH",digest,s.hash,publisher,System.currentTimeMillis()))
    }
    /** Emergency package-wide withdrawal. Never deletes questions/options or rewrites scores.
     * Event kind contains a bounded JSON reason because v13 has no reason column.
     * The event's snapshotSha identifies the last approved snapshot, not a fresh review.
     */
    suspend fun withdraw(id:String, digest:String, actor:String, target:String, reason:String) = db.withTransaction {
        require(target in setOf("quarantined", "retired"))
        require(reason.isNotBlank() && reason.length <= 500)
        val e=intakeEvent(id,digest)
        val published=requireNotNull(dao.event(id,1,"PUBLISH"))
        require(published.packageSha==digest && published.snapshotSha==e.snapshotSha)
        val members=dao.members(id); require(members.isNotEmpty())
        val contents=db.conceptContentDao().getAllContents().first().associateBy { it.id }
        val chapters=db.chapterDao().getAllChaptersSync().associateBy { it.id }
        val allowed=if(target=="quarantined") setOf("published") else setOf("published","quarantined")
        val notes=mutableListOf<ConceptContentEntity>(); val questions=mutableListOf<QuestionEntity>()
        val subjects=mutableSetOf<String>()
        for(m in members) {
            val conceptId=when(m.recordType) {
                "note" -> { val n=requireNotNull(contents[m.recordId]); require(n.status in (allowed + setOf("quarantined","retired"))); notes.add(n); n.conceptId }
                "question" -> { val q=requireNotNull(db.questionDao().getQuestionByIdSync(m.recordId)); require(q.status in (allowed + setOf("quarantined","retired"))); questions.add(q); q.conceptId }
                else -> throw IllegalArgumentException("Unknown membership type")
            }
            val concept=requireNotNull(db.conceptDao().getConceptById(conceptId))
            subjects.add(requireNotNull(chapters[concept.chapterId]).subjectId)
        }
        require(notes.isNotEmpty() && questions.isNotEmpty())
        require(subjects.all { policy.hasLocalAssignment(actor,it,AceGovernancePolicy.Role.PUBLISHER) })
        require(notes.map { it.conceptId }.toSet()==questions.map { it.conceptId }.toSet())
        require(dao.events(id,1).none { it.kind.startsWith(target.uppercase()+":{") })
        notes.filter { it.status in allowed }.forEach { db.conceptContentDao().updateContent(it.copy(status=target)) }
        questions.filter { it.status in allowed }.forEach { db.questionDao().updateQuestionStatus(it.id,target,it.verifiedAt) }
        dao.insertEvent(AcePublicationEventEntity(id,1,target.uppercase()+":"+JSONObject().put("reason",reason).toString(),digest,published.snapshotSha,actor,System.currentTimeMillis()))
    }
    /** Withdraw one owned record without modifying any other member or historical answers. */
    suspend fun withdrawRecord(id:String, digest:String, actor:String, recordType:String, recordId:String, target:String, reason:String) = db.withTransaction {
        require(recordType in setOf("note", "question") && recordId.matches(Regex("ace_[a-z0-9_]+")))
        require(target in setOf("quarantined", "retired") && reason.isNotBlank() && reason.length <= 500)
        val intake=intakeEvent(id,digest)
        val published=requireNotNull(dao.event(id,1,"PUBLISH"))
        require(published.packageSha==digest && published.snapshotSha==intake.snapshotSha)
        require(db.aceGovernanceDao().membership(recordType,recordId)?.packageId==id)
        val events=dao.events(id,1)
        val recordPrefix=target.uppercase()+":RECORD:"+recordType+":"+recordId+":"
        require(events.none { it.kind.startsWith(recordPrefix) || it.kind.startsWith(target.uppercase()+":{") })
        val allowed=if(target=="quarantined") setOf("published") else setOf("published","quarantined")
        val note=if(recordType=="note") requireNotNull(db.conceptContentDao().getAllContents().first().find { it.id==recordId }) else null
        val question=if(recordType=="question") requireNotNull(db.questionDao().getQuestionByIdSync(recordId)) else null
        require((note?.status ?: question?.status) in allowed)
        val concept=requireNotNull(db.conceptDao().getConceptById(requireNotNull(note?.conceptId ?: question?.conceptId)))
        val chapter=requireNotNull(db.chapterDao().getAllChaptersSync().find { it.id==concept.chapterId })
        require(policy.hasLocalAssignment(actor,chapter.subjectId,AceGovernancePolicy.Role.PUBLISHER))
        if(note!=null) db.conceptContentDao().updateContent(note.copy(status=target))
        if(question!=null) db.questionDao().updateQuestionStatus(question.id,target,question.verifiedAt)
        dao.insertEvent(AcePublicationEventEntity(id,1,recordPrefix+JSONObject().put("reason",reason).toString(),digest,published.snapshotSha,actor,System.currentTimeMillis()))
    }

}
