package com.example.data.ace

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.model.QuestionEntity
import kotlinx.coroutines.flow.first

internal data class AceExamScope(val exam:String,val year:Int,val revision:Int)
internal data class AceTopicCoverage(val topicId:String,val subject:String,val mappedUnits:Int,val unitsWithNotes:Int,val unitsWithMinimumQuestions:Int,val eligibleQuestions:Int)
internal data class AceAssessmentPreview(val available:Int,val requested:Int,val questionIds:List<String>) { val ready:Boolean get()=available>=requested && questionIds.size==requested }
/** Synthetic preview only. No student exam creation or official syllabus activation. */
internal class AceStagingAssessmentCoverage(private val db:AppDatabase) {
    private val controller=AceStagingSyllabusController(db)
    private val dao=db.aceSyllabusDao()
    private suspend fun eligibleConcepts(scope:AceExamScope):Set<String> = dao.links().filter {
        controller.conceptEligible(it.conceptId,scope.exam,scope.year,scope.revision)
    }.map { it.conceptId }.toSet()
    private suspend fun pool(concepts:Set<String>):List<QuestionEntity> {
        val options=db.questionOptionDao().getAllOptionsSync().groupBy { it.questionId }
        return db.questionDao().getEligiblePublishedQuestionsSync().filter { q ->
            val choices=options[q.id].orEmpty()
            q.conceptId in concepts && q.questionType.equals("mcq",true) && q.prompt.isNotBlank() && q.explanation.isNotBlank() &&
                choices.size==4 && choices.map { it.label }.toSet()==setOf("A","B","C","D") && choices.count { it.isCorrect }==1 &&
                choices.all { it.text.isNotBlank() } && choices.map { it.text.trim().lowercase() }.distinct().size==4
        }.sortedBy { it.id }
    }
    suspend fun preview(scope:AceExamScope,requested:Int,subject:String?=null):AceAssessmentPreview=db.withTransaction {
        require(requested in 1..1000)
        require(subject==null || subject in setOf("BIOLOGY","PHYSICS","CHEMISTRY","MATHEMATICS"))
        val eligible=eligibleConcepts(scope)
        val units=dao.units().associateBy { it.unitId }
        val concepts=dao.links().filter { it.conceptId in eligible && (subject==null || units[it.unitId]?.subject==subject) }.map { it.conceptId }.toSet()
        val questions=pool(concepts)
        // Never return a partial paper. This is a preview, not an assessment record.
        AceAssessmentPreview(questions.size,requested,if(questions.size>=requested) questions.take(requested).map { it.id } else emptyList())
    }
    suspend fun coverage(scope:AceExamScope,minimumQuestions:Int=10):List<AceTopicCoverage> = db.withTransaction {
        require(minimumQuestions in 1..1000)
        val eligible=eligibleConcepts(scope)
        val links=dao.links().filter { it.conceptId in eligible }.groupBy { it.unitId }
        val questions=pool(eligible).groupBy { it.conceptId }
        val notes=db.conceptContentDao().getAllPublishedContents().first().map { it.conceptId }.toSet()
        val units=dao.units()
        dao.topics(scope.exam,scope.year,scope.revision).map { topic ->
            val mapped=units.filter { unit ->
                val mapping=dao.mapping(scope.exam,scope.year,scope.revision,unit.unitId)
                mapping?.topicId==topic.topicId && links[unit.unitId].orEmpty().isNotEmpty()
            }
            val counts=mapped.map { unit -> links[unit.unitId].orEmpty().sumOf { questions[it.conceptId].orEmpty().size } }
            AceTopicCoverage(topic.topicId,topic.subject,mapped.size,mapped.count { unit -> links[unit.unitId].orEmpty().any { it.conceptId in notes } },counts.count { it>=minimumQuestions },counts.sum())
        }
    }
}
