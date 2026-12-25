package com.example.data.ace

import androidx.room.withTransaction
import com.example.data.local.AppDatabase

internal enum class AceMixedFormat { MCQ, NUMERICAL }
internal data class AceSyntheticNumericalKey(val expected:String, val policy:AceNumericalEvaluator.Policy)
internal data class AceMixedQuota(val subject:String,val mcq:Int,val numerical:Int)
internal data class AceMixedKey(val id:String,val subject:String,val format:AceMixedFormat,val expected:String,
    val optionIds:Set<String> = emptySet(),val numericalPolicy:AceNumericalEvaluator.Policy? = null)
internal data class AceMixedAvailability(val subject:String,val mcq:Int,val numerical:Int)
internal data class AceMixedPreview(val scope:AceExamScope,val availability:List<AceMixedAvailability>,val ready:Boolean,val keys:List<AceMixedKey>)
internal data class AceMixedScore(val policyId:String,val marks:Int,val maximum:Int,val correct:Int,val incorrect:Int,val unanswered:Int)

/** Internal synthetic preview; keys must never be sent to student clients. */
internal class AceStagingMixedAssessment(private val db:AppDatabase) {
    private val syllabus=AceStagingSyllabusController(db)
    suspend fun preview(scope:AceExamScope,quotas:List<AceMixedQuota>,syntheticKeys:Map<String,AceSyntheticNumericalKey>):AceMixedPreview=db.withTransaction {
        require(scope.exam=="JEE_MAIN")
        require(quotas.isNotEmpty() && quotas.size<=3 && quotas.map { it.subject }.distinct().size==quotas.size)
        require(quotas.all { it.subject in setOf("PHYSICS","CHEMISTRY","MATHEMATICS") && it.mcq in 0..100 && it.numerical in 0..100 && it.mcq+it.numerical>0 })
        val dao=db.aceSyllabusDao()
        val units=dao.units().associateBy { it.unitId }
        val links=dao.links().associateBy { it.conceptId }
        val options=db.questionOptionDao().getAllOptionsSync().groupBy { it.questionId }
        val pool=mutableListOf<AceMixedKey>()
        for(q in db.questionDao().getEligiblePublishedQuestionsSync().sortedBy { it.id }) {
            val subject=units[links[q.conceptId]?.unitId]?.subject ?: continue
            if(subject !in quotas.map { it.subject } || !syllabus.conceptEligible(q.conceptId,scope.exam,scope.year,scope.revision) || q.prompt.isBlank() || q.explanation.isBlank()) continue
            val choices=options[q.id].orEmpty()
            if(q.questionType.equals("mcq",true)) {
                if(q.id in syntheticKeys || choices.size!=4 || choices.map { it.label }.toSet()!=setOf("A","B","C","D") || choices.count { it.isCorrect }!=1 || choices.any { it.text.isBlank() } || choices.map { it.text.trim().lowercase() }.distinct().size!=4) continue
                pool.add(AceMixedKey(q.id,subject,AceMixedFormat.MCQ,choices.single { it.isCorrect }.id,choices.map { it.id }.toSet()))
            } else if(q.questionType.equals("numerical",true)) {
                val key=syntheticKeys[q.id] ?: continue
                // Explicit synthetic key only. Do not reinterpret legacy options or Double metadata as a verified key.
                if(choices.isNotEmpty() || key.policy!=AceNumericalEvaluator.Policy(AceNumericalEvaluator.Format.INTEGER)) continue
                if(!validNumericalKey(key)) continue
                pool.add(AceMixedKey(q.id,subject,AceMixedFormat.NUMERICAL,key.expected,numericalPolicy=key.policy))
            }
        }
        val availability=quotas.map { quota -> AceMixedAvailability(quota.subject,pool.count { it.subject==quota.subject && it.format==AceMixedFormat.MCQ },pool.count { it.subject==quota.subject && it.format==AceMixedFormat.NUMERICAL }) }
        val ready=quotas.zip(availability).all { (q,a) -> a.mcq>=q.mcq && a.numerical>=q.numerical }
        val selected=if(ready) quotas.flatMap { q -> pool.filter { it.subject==q.subject && it.format==AceMixedFormat.MCQ }.take(q.mcq)+pool.filter { it.subject==q.subject && it.format==AceMixedFormat.NUMERICAL }.take(q.numerical) } else emptyList()
        AceMixedPreview(scope,availability,ready,selected)
    }
    private fun validNumericalKey(key:AceSyntheticNumericalKey):Boolean = try {
        AceNumericalEvaluator.evaluate(key.expected,key.expected,key.policy)==AceNumericalEvaluator.Result.CORRECT
    } catch (_:IllegalArgumentException) { false }
}

/** Synthetic standard +4/-1/0 policy; no live scoring, persistence or special-case official rules. */
internal object AceStagingMixedScorer {
    fun score(preview:AceMixedPreview,responses:Map<String,String>):AceMixedScore {
        require(preview.ready && preview.scope.exam=="JEE_MAIN" && preview.keys.isNotEmpty() && preview.keys.size<=600)
        val keys=preview.keys
        require(keys.map { it.id }.distinct().size==keys.size && responses.keys.all { id -> keys.any { it.id==id } })
        var correct=0; var incorrect=0; var unanswered=0
        for(key in keys) {
            val response=responses[key.id].orEmpty()
            val result=when(key.format) {
                AceMixedFormat.MCQ -> {
                    require(key.optionIds.size==4 && key.expected in key.optionIds && key.numericalPolicy==null)
                    when { response.isBlank() -> AceNumericalEvaluator.Result.UNANSWERED
                        response !in key.optionIds -> AceNumericalEvaluator.Result.INVALID
                        response==key.expected -> AceNumericalEvaluator.Result.CORRECT
                        else -> AceNumericalEvaluator.Result.INCORRECT }
                }
                AceMixedFormat.NUMERICAL -> {
                    require(key.optionIds.isEmpty() && key.numericalPolicy==AceNumericalEvaluator.Policy(AceNumericalEvaluator.Format.INTEGER))
                    AceNumericalEvaluator.evaluate(key.expected,response,requireNotNull(key.numericalPolicy))
                }
            }
            when(result) {
                AceNumericalEvaluator.Result.CORRECT -> correct++
                AceNumericalEvaluator.Result.INCORRECT -> incorrect++
                AceNumericalEvaluator.Result.UNANSWERED -> unanswered++
                AceNumericalEvaluator.Result.INVALID -> throw IllegalArgumentException("Invalid response for ${key.id}")
            }
        }
        return AceMixedScore("SYNTHETIC_JEE_MAIN_STANDARD_V1",4*correct-incorrect,4*keys.size,correct,incorrect,unanswered)
    }
}
