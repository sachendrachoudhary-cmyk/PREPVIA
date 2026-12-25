package com.example.data.ace

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.model.*
import kotlinx.coroutines.flow.first
import java.math.BigDecimal
import java.text.Normalizer

/** Recorded provenance is not verified provenance. Keys and references supplied here are synthetic inputs. */
internal data class AceRecordedReference(val title:String,val authority:String,val edition:String,
    val chapter:String,val locator:String,val sha256:String)
internal data class AceDifficultyProfile(val conceptId:String,val total:Int,val basic:Int,val intermediate:Int,
    val advanced:Int,val unknown:Int,val belowMinimum:Boolean,val missingDifficultyBand:Boolean)
internal data class AceExtendedQualityReport(val issues:List<AceStructuralIssue>,val profiles:List<AceDifficultyProfile>,
    val syllabusMappedConcepts:Set<String>,val governanceAndSyllabusQuestionIds:Set<String>) {
    val hasBlockingIssues:Boolean get()=issues.any { it.severity!=AceIssueSeverity.P2 }
    val humanApprovalEstablished:Boolean get()=false
    val officialSourceVerified:Boolean get()=false
}
internal object AceExtendedAcademicScreen {
    private fun normalized(text:String)=Normalizer.normalize(text,Normalizer.Form.NFC).trim().replace(Regex("\\s+")," ")
    fun screen(notes:List<ConceptContentEntity>, questions:List<QuestionEntity>, options:List<QuestionOptionEntity>,
        numericalKeys:Map<String,AceSyntheticNumericalKey>, references:Map<String,AceRecordedReference>,
        conceptIds:Set<String>, mappedConcepts:Set<String>, publishedQuestionIds:Set<String>,
        scope:AceExamScope, minimum:Int=10):AceExtendedQualityReport {
        require(minimum in 1..1000)
        require(scope.exam in setOf("NEET","JEE_MAIN","JEE_ADVANCED") && scope.year in 2000..2100 && scope.revision>0)
        require(notes.all { it.conceptId in conceptIds } && questions.all { it.conceptId in conceptIds })
        require(mappedConcepts.all { it in conceptIds })
        val nums=questions.filter { it.questionType=="numerical" }
        val numIds=nums.map { it.id }.toSet()
        val issues=AceAcademicStructuralScreen.screen(notes,questions,options).issues.filterNot {
            it.code=="FORMAT_REQUIRES_SPECIALIST_SCREEN" && it.recordIds.single() in numIds &&
                questions.filter { q -> q.id==it.recordIds.single() }.all { q -> q.questionType=="numerical" }
        }.toMutableList()
        fun one(code:String,severity:AceIssueSeverity,id:String) { issues.add(AceStructuralIssue(code,severity,listOf(id))) }
        val valid=mutableListOf<Pair<QuestionEntity,AceSyntheticNumericalKey>>()
        val optionsByQuestion=options.groupBy { it.questionId }
        for(q in nums) {
            if(optionsByQuestion[q.id].orEmpty().isNotEmpty()) one("NUMERICAL_HAS_OPTIONS",AceIssueSeverity.P1,q.id)
            val key=numericalKeys[q.id]
            if(key==null) one("NUMERICAL_KEY_MISSING",AceIssueSeverity.P0,q.id)
            else {
                val ok=try { AceNumericalEvaluator.evaluate(key.expected,key.expected,key.policy)==AceNumericalEvaluator.Result.CORRECT } catch(_:IllegalArgumentException) { false }
                if(!ok) one("NUMERICAL_KEY_OR_POLICY_INVALID",AceIssueSeverity.P0,q.id)
                else {
                    if(scope.exam=="JEE_MAIN" && key.policy!=AceNumericalEvaluator.Policy(AceNumericalEvaluator.Format.INTEGER)) one("JEE_MAIN_NUMERICAL_POLICY_MISMATCH",AceIssueSeverity.P1,q.id)
                    valid.add(q to key)
                }
            }
            if(scope.exam=="NEET") one("NEET_NUMERICAL_FORMAT_NOT_ENABLED",AceIssueSeverity.P1,q.id)
            if(scope.exam=="JEE_ADVANCED") one("ADVANCED_FORMAT_REVIEW_REQUIRED",AceIssueSeverity.P1,q.id)
        }
        for(id in numericalKeys.keys-numIds) one("UNEXPECTED_NUMERICAL_KEY",AceIssueSeverity.P1,id)
        for(group in valid.filter { it.first.prompt.isNotBlank() }.groupBy { it.first.conceptId to normalized(it.first.prompt) }.values) {
            if(group.size<2) continue
            val policies=group.map { it.second.policy }.distinct()
            val ids=group.map { it.first.id }.sorted()
            if(policies.size!=1) issues.add(AceStructuralIssue("NUMERICAL_POLICY_DIFFERENCE",AceIssueSeverity.P2,ids))
            else if(group.map { BigDecimal(it.second.expected.trim().replace('−','-')).stripTrailingZeros() }.distinct().size>1)
                issues.add(AceStructuralIssue("CONFLICTING_NUMERICAL_KEYS",AceIssueSeverity.P0,ids))
        }
        // Typed keys avoid collisions between notes and questions with the same ID.
        val records=notes.map { "note:${it.id}" }+questions.map { "question:${it.id}" }
        for(id in records.distinct()) {
            val ref=references[id]
            if(ref==null) one("SOURCE_REFERENCE_MISSING",AceIssueSeverity.P1,id)
            else if(listOf(ref.title,ref.authority,ref.edition,ref.chapter,ref.locator).any { it.isBlank() } || !ref.sha256.matches(Regex("[0-9a-f]{64}")))
                one("SOURCE_REFERENCE_INCOMPLETE",AceIssueSeverity.P1,id)
            else one("SOURCE_INDEPENDENT_REVIEW_PENDING",AceIssueSeverity.P2,id)
        }
        for(id in references.keys-records.toSet()) one("UNEXPECTED_SOURCE_REFERENCE",AceIssueSeverity.P1,id)
        for(id in conceptIds-mappedConcepts) one("SYLLABUS_MAPPING_NOT_ELIGIBLE",AceIssueSeverity.P1,id)
        val profiles=conceptIds.sorted().map { id ->
            val qs=questions.filter { it.conceptId==id }
            val basic=qs.count { it.difficulty.trim().lowercase() in setOf("easy","basic") }
            val mid=qs.count { it.difficulty.trim().lowercase() in setOf("medium","intermediate") }
            val adv=qs.count { it.difficulty.trim().lowercase() in setOf("hard","advanced") }
            val unknown=qs.size-basic-mid-adv
            if(unknown>0) one("UNKNOWN_DIFFICULTY_LABEL",AceIssueSeverity.P2,id)
            if(qs.size<minimum) one("QUESTION_INVENTORY_BELOW_TARGET",AceIssueSeverity.P2,id)
            val missing=qs.size>=minimum && minOf(basic,mid,adv)==0
            if(missing) one("DIFFICULTY_BAND_MISSING",AceIssueSeverity.P2,id)
            AceDifficultyProfile(id,qs.size,basic,mid,adv,unknown,qs.size<minimum,missing)
        }
        val eligible=questions.filter { it.id in publishedQuestionIds && it.conceptId in mappedConcepts }.map { it.id }.toSet()
        return AceExtendedQualityReport(issues.distinct().sortedWith(compareBy({it.severity.ordinal},{it.code},{it.recordIds.joinToString("\u0000")})),profiles,mappedConcepts.toSet(),eligible)
    }
}
/** Read-only snapshot of selected concepts in an isolated staging database. No publication or live assessment changes. */
internal class AceStagingQualityInventory(private val db:AppDatabase) {
    private val syllabus=AceStagingSyllabusController(db)
    suspend fun screen(scope:AceExamScope,conceptIds:Set<String>,keys:Map<String,AceSyntheticNumericalKey>,
        references:Map<String,AceRecordedReference>,minimum:Int=10):AceExtendedQualityReport=db.withTransaction {
        require(conceptIds.isNotEmpty() && conceptIds.size<=1000)
        for(id in conceptIds) require(db.conceptDao().getConceptById(id)!=null)
        val notes=db.conceptContentDao().getAllContents().first().filter { it.conceptId in conceptIds }
        val questions=db.questionDao().getAllQuestionsSync().filter { it.conceptId in conceptIds }
        val ids=questions.map { it.id }.toSet()
        val options=db.questionOptionDao().getAllOptionsSync().filter { it.questionId in ids }
        val mapped=conceptIds.filter { syllabus.conceptEligible(it,scope.exam,scope.year,scope.revision) }.toSet()
        val published=db.questionDao().getEligiblePublishedQuestionsSync().map { it.id }.toSet()
        AceExtendedAcademicScreen.screen(notes,questions,options,keys,references,conceptIds,mapped,published,scope,minimum)
    }
}
