package com.example.data.ace

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import java.net.URI

/** Synthetic staging only; no claim that supplied source or mapping is officially verified. */
internal class AceStagingSyllabusController(private val db:AppDatabase) {
    init { require(db.openHelper.databaseName == null) }
    private val dao=db.aceSyllabusDao()
    private val exams=setOf("NEET","JEE_MAIN","JEE_ADVANCED")
    private val subjects=mapOf("subj_bio" to "BIOLOGY","subj_chem" to "CHEMISTRY","subj_jee_chem" to "CHEMISTRY","subj_phys" to "PHYSICS","subj_jee_phys" to "PHYSICS","subj_math" to "MATHEMATICS")
    private fun allowed(exam:String,subject:String)= exam in exams && subject in subjects.values && (if(exam=="NEET") subject!="MATHEMATICS" else subject!="BIOLOGY")
    private suspend fun subject(conceptId:String):String? {
        val concept=db.conceptDao().getConceptById(conceptId) ?: return null
        val chapter=db.chapterDao().getAllChaptersSync().firstOrNull { it.id==concept.chapterId } ?: return null
        return subjects[chapter.subjectId]
    }
    suspend fun register(row:AceSyllabusVersionEntity) = db.withTransaction {
        require(row.exam in exams && row.year in 2000..2100 && row.authority.isNotBlank())
        require(row.status in setOf("PROVISIONAL","SYNTHETIC_ACTIVE"))
        val uri=URI(row.sourceUrl); require(uri.scheme=="https" && !uri.host.isNullOrBlank() && uri.userInfo==null)
        require(row.sourceSha.matches(Regex("[0-9a-f]{64}")))
        require(row.revision==(dao.latest(row.exam,row.year)?.revision ?: 0)+1)
        dao.insertVersion(row)
    }
    suspend fun addTopic(row:AceSyllabusTopicEntity)=db.withTransaction {
        require(dao.version(row.exam,row.year,row.revision)!=null && allowed(row.exam,row.subject) && row.topicId.isNotBlank() && row.reference.isNotBlank())
        dao.insertTopic(row)
    }
    suspend fun addUnit(row:AceLearningUnitEntity)=db.withTransaction {
        require(row.subject in subjects.values && row.unitId.isNotBlank() && row.title.isNotBlank()); dao.insertUnit(row)
    }
    suspend fun link(row:AceConceptLearningUnitEntity)=db.withTransaction {
        val unit=requireNotNull(dao.unit(row.unitId)); require(subject(row.conceptId)==unit.subject); dao.insertLink(row)
    }
    suspend fun map(row:AceSyllabusMappingEntity)=db.withTransaction {
        val version=requireNotNull(dao.version(row.exam,row.year,row.revision))
        val unit=requireNotNull(dao.unit(row.unitId)); val topic=requireNotNull(dao.topic(row.exam,row.year,row.revision,row.topicId))
        require(unit.subject==topic.subject && allowed(row.exam,unit.subject) && row.evidenceRef.isNotBlank())
        require(row.status in setOf("PROVISIONAL","REVIEW_PENDING","NOT_ELIGIBLE","SYNTHETIC_ELIGIBLE"))
        require(row.status!="SYNTHETIC_ELIGIBLE" || version.status=="SYNTHETIC_ACTIVE")
        dao.insertMapping(row)
    }
    suspend fun conceptEligible(conceptId:String,exam:String,year:Int,revision:Int):Boolean=db.withTransaction {
        val version=dao.latest(exam,year) ?: return@withTransaction false
        if(version.revision!=revision || version.status!="SYNTHETIC_ACTIVE") return@withTransaction false
        val unit=dao.link(conceptId)?.let { dao.unit(it.unitId) } ?: return@withTransaction false
        if(subject(conceptId)!=unit.subject || !allowed(exam,unit.subject)) return@withTransaction false
        val mapping=dao.mapping(exam,year,revision,unit.unitId) ?: return@withTransaction false
        val topic=dao.topic(exam,year,revision,mapping.topicId) ?: return@withTransaction false
        mapping.status=="SYNTHETIC_ELIGIBLE" && mapping.evidenceRef.isNotBlank() && topic.subject==unit.subject
    }
    suspend fun questionEligible(questionId:String,exam:String,year:Int,revision:Int):Boolean=db.withTransaction {
        val q=db.questionDao().getEligiblePublishedQuestionSync(questionId) ?: return@withTransaction false
        conceptEligible(q.conceptId,exam,year,revision)
    }
}
