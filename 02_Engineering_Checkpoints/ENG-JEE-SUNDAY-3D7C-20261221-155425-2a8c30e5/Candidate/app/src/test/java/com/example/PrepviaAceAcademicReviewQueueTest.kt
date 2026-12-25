package com.example

import com.example.data.ace.*
import com.example.data.model.*
import org.junit.Assert.*
import org.junit.Test

class PrepviaAceAcademicReviewQueueTest {
    private val scope=AceExamScope("JEE_MAIN",2027,1)
    private val ref=AceRecordedReference("Synthetic","Synthetic","2027","Unit","Page 1","a".repeat(64))
    private fun q(id:String)=QuestionEntity(id=id,conceptId="c",prompt="Find x",explanation="Synthetic explanation")
    private fun n(id:String)=ConceptContentEntity(id=id,conceptId="c",explanationSimple="Simple",explanationStandard="Standard",explanationAdvanced="Advanced",analogy="Example")
    private fun opts(id:String,correct:String="A")=listOf("A","B","C","D").map { QuestionOptionEntity(id="${id}_$it",questionId=id,label=it,text=it,isCorrect=it==correct) }
    private fun screen(ns:List<ConceptContentEntity>,qs:List<QuestionEntity>,os:List<QuestionOptionEntity>,ids:Set<String> = setOf("c"),refs:Map<String,AceRecordedReference> = emptyMap())=AceAcademicReviewQueue.screen(ns,qs,os,emptyMap(),refs,ids,ids,emptySet(),scope,1)
    @Test fun criticalConflictsAndDeterministicQueue() {
        val ns=listOf(n("n")); val qs=listOf(q("a"),q("b")); val os=opts("a")+opts("b","B")
        val r=screen(ns,qs,os)
        assertEquals(AceReadiness.BLOCKED_CRITICAL,r.readiness)
        assertEquals(listOf("a","b"),r.queue.first().targets.map { it.id })
        assertEquals(AceReadiness.BLOCKED_CRITICAL,r.concepts.single().readiness)
        assertEquals(r,screen(ns,qs.reversed(),os.reversed()))
        assertFalse(r.publicationAuthorized)
    }
    @Test fun typedIdentityAndOptionPropagation() {
        val ns=listOf(n("same")); val qs=listOf(q("same")); val os=opts("same")
        val r=screen(ns,qs,os,setOf("c"),mapOf("note:same" to ref))
        assertEquals(AceReadiness.REVIEW_REQUIRED,r.records.single { it.target.type==AceReviewRecordType.NOTE }.readiness)
        assertEquals(AceReadiness.CORRECTION_REQUIRED,r.records.single { it.target.type==AceReviewRecordType.QUESTION }.readiness)
        val dup=screen(ns,qs,os+os.first())
        assertEquals(AceReadiness.BLOCKED_CRITICAL,dup.records.single { it.target.type==AceReviewRecordType.QUESTION }.readiness)
        assertFalse(dup.humanApprovalEstablished); assertFalse(dup.sourceVerified)
    }
    @Test fun emptyAndMissingInventoryNeverReady() {
        val empty=screen(emptyList(),emptyList(),emptyList(),emptySet())
        assertEquals(AceReadiness.BLOCKED_CRITICAL,empty.readiness)
        val gap=screen(emptyList(),emptyList(),emptyList())
        assertEquals(AceReadiness.CORRECTION_REQUIRED,gap.readiness)
        assertTrue(gap.queue.map { it.issue.code }.containsAll(listOf("NOTE_INVENTORY_EMPTY","QUESTION_INVENTORY_EMPTY")))
        val complete=screen(listOf(n("n")),listOf(q("q")),opts("q"),refs=mapOf("note:n" to ref,"question:q" to ref))
        assertFalse(complete.publicationAuthorized); assertFalse(complete.humanApprovalEstablished)
    }
}
