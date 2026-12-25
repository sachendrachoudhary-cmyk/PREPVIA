package com.example.data.ace

import com.example.data.model.*

internal enum class AceReviewRecordType { NOTE, QUESTION, OPTION, CONCEPT, INVENTORY }
internal data class AceReviewTarget(val type:AceReviewRecordType,val id:String)
internal enum class AceReadiness { BLOCKED_CRITICAL, CORRECTION_REQUIRED, REVIEW_REQUIRED, HUMAN_APPROVAL_REQUIRED }
internal data class AceReviewItem(val issue:AceStructuralIssue,val targets:List<AceReviewTarget>,val action:String)
internal data class AceRecordReadiness(val target:AceReviewTarget,val readiness:AceReadiness)
internal data class AceAcademicReviewReport(val queue:List<AceReviewItem>,val records:List<AceRecordReadiness>,
    val concepts:List<AceRecordReadiness>,val readiness:AceReadiness,val profiles:List<AceDifficultyProfile>) {
    val publicationAuthorized:Boolean get()=false
    val humanApprovalEstablished:Boolean get()=false
    val sourceVerified:Boolean get()=false
}
/** Read-only planning report. No production approval or publication authority. */
internal object AceAcademicReviewQueue {
    private val noteCodes=setOf("DUPLICATE_NOTE_ID","INVALID_NOTE_IDENTITY","MISSING_NOTE_EXPLANATION","MISSING_ADVANCED_NOTE")
    private val optionCodes=setOf("DUPLICATE_OPTION_ID","ORPHAN_OPTION_IN_INPUT")
    private val conceptCodes=setOf("SYLLABUS_MAPPING_NOT_ELIGIBLE","UNKNOWN_DIFFICULTY_LABEL","QUESTION_INVENTORY_BELOW_TARGET","DIFFICULTY_BAND_MISSING","NOTE_INVENTORY_EMPTY","QUESTION_INVENTORY_EMPTY")
    private val questionCodes=setOf("DUPLICATE_QUESTION_ID","INVALID_QUESTION_IDENTITY","MISSING_PROMPT","MISSING_EXPLANATION","MISSING_DIFFICULTY","FORMAT_REQUIRES_SPECIALIST_SCREEN","INVALID_OPTION_LABELS_OR_COUNT","INVALID_OPTION_TEXT","INVALID_CORRECT_COUNT","REPEATED_PROMPT","CONFLICTING_RECORDED_KEYS","NUMERICAL_HAS_OPTIONS","NUMERICAL_KEY_MISSING","NUMERICAL_KEY_OR_POLICY_INVALID","JEE_MAIN_NUMERICAL_POLICY_MISMATCH","NEET_NUMERICAL_FORMAT_NOT_ENABLED","ADVANCED_FORMAT_REVIEW_REQUIRED","UNEXPECTED_NUMERICAL_KEY","NUMERICAL_POLICY_DIFFERENCE","CONFLICTING_NUMERICAL_KEYS")
    private fun target(code:String,id:String):AceReviewTarget=when {
        code in noteCodes -> AceReviewTarget(AceReviewRecordType.NOTE,id)
        code in optionCodes -> AceReviewTarget(AceReviewRecordType.OPTION,id)
        code in conceptCodes -> AceReviewTarget(AceReviewRecordType.CONCEPT,id)
        code in questionCodes -> AceReviewTarget(AceReviewRecordType.QUESTION,id)
        code.startsWith("SOURCE_") || code=="UNEXPECTED_SOURCE_REFERENCE" -> when {
            id.startsWith("note:") -> AceReviewTarget(AceReviewRecordType.NOTE,id.removePrefix("note:"))
            id.startsWith("question:") -> AceReviewTarget(AceReviewRecordType.QUESTION,id.removePrefix("question:"))
            else -> AceReviewTarget(AceReviewRecordType.INVENTORY,id)
        }
        else -> AceReviewTarget(AceReviewRecordType.INVENTORY,id)
    }
    private fun readiness(issues:List<AceReviewItem>)=when {
        issues.any { it.issue.severity==AceIssueSeverity.P0 } -> AceReadiness.BLOCKED_CRITICAL
        issues.any { it.issue.severity==AceIssueSeverity.P1 } -> AceReadiness.CORRECTION_REQUIRED
        issues.isNotEmpty() -> AceReadiness.REVIEW_REQUIRED
        else -> AceReadiness.HUMAN_APPROVAL_REQUIRED
    }
    fun screen(notes:List<ConceptContentEntity>,questions:List<QuestionEntity>,options:List<QuestionOptionEntity>,
        keys:Map<String,AceSyntheticNumericalKey>,references:Map<String,AceRecordedReference>,conceptIds:Set<String>,
        mappedConcepts:Set<String>,publishedQuestionIds:Set<String>,scope:AceExamScope,minimum:Int=10):AceAcademicReviewReport {
        val report=AceExtendedAcademicScreen.screen(notes,questions,options,keys,references,conceptIds,mappedConcepts,publishedQuestionIds,scope,minimum)
        val issues=report.issues.toMutableList()
        if(conceptIds.isEmpty()) issues.add(AceStructuralIssue("EMPTY_INVENTORY",AceIssueSeverity.P0,listOf("inventory")))
        for(id in conceptIds) {
            if(notes.none { it.conceptId==id }) issues.add(AceStructuralIssue("NOTE_INVENTORY_EMPTY",AceIssueSeverity.P1,listOf(id)))
            if(questions.none { it.conceptId==id }) issues.add(AceStructuralIssue("QUESTION_INVENTORY_EMPTY",AceIssueSeverity.P1,listOf(id)))
        }
        val queue=issues.map { it.copy(recordIds=it.recordIds.distinct().sorted()) }.distinct()
            .sortedWith(compareBy({it.severity.ordinal},{it.code},{it.recordIds.joinToString("\u0000")}))
            .map { issue -> AceReviewItem(issue,issue.recordIds.map { target(issue.code,it) }.distinct(),when {
                issue.code=="SOURCE_INDEPENDENT_REVIEW_PENDING" -> "Verify original document and academic relationship independently"
                issue.code in conceptCodes -> "Inspect concept coverage or syllabus mapping"
                issue.severity==AceIssueSeverity.P0 -> "Investigate critical defect before publication"
                issue.severity==AceIssueSeverity.P1 -> "Correct or resolve recorded defect"
                else -> "Request independent academic review"
            }) }
        val recordTargets=(notes.map { AceReviewTarget(AceReviewRecordType.NOTE,it.id) }+questions.map { AceReviewTarget(AceReviewRecordType.QUESTION,it.id) }).distinct().sortedWith(compareBy({it.type.ordinal},{it.id}))
        fun affects(item:AceReviewItem,record:AceReviewTarget):Boolean=item.targets.any { target ->
            target==record || (record.type==AceReviewRecordType.QUESTION && target.type==AceReviewRecordType.OPTION && options.any { it.id==target.id && it.questionId==record.id }) ||
                (target.type==AceReviewRecordType.CONCEPT && when(record.type) {
                    AceReviewRecordType.NOTE -> notes.any { it.id==record.id && it.conceptId==target.id }
                    AceReviewRecordType.QUESTION -> questions.any { it.id==record.id && it.conceptId==target.id }
                    else -> false
                })
        }
        val records=recordTargets.map { r -> AceRecordReadiness(r,readiness(queue.filter { affects(it,r) })) }
        val concepts=conceptIds.sorted().map { id ->
            val c=AceReviewTarget(AceReviewRecordType.CONCEPT,id)
            val members=recordTargets.filter { r -> when(r.type) {
                AceReviewRecordType.NOTE -> notes.any { it.id==r.id && it.conceptId==id }
                AceReviewRecordType.QUESTION -> questions.any { it.id==r.id && it.conceptId==id }
                else -> false
            } }
            AceRecordReadiness(c,readiness(queue.filter { c in it.targets || members.any { r -> affects(it,r) } }))
        }
        return AceAcademicReviewReport(queue,records,concepts,readiness(queue),report.profiles)
    }
}
