package com.example

import com.example.data.ace.*
import com.example.data.model.*
import org.junit.Assert.*
import org.junit.Test

class PrepviaAceAcademicStructuralScreenTest {
    private fun q(id: String, prompt: String = "Find x", concept: String = "c") = QuestionEntity(id=id, conceptId=concept, prompt=prompt, explanation="A worked explanation")
    private fun opts(id: String, correct: String = "A", texts: List<String> = listOf("1", "2", "3", "4")) = listOf("A", "B", "C", "D").mapIndexed { i, l -> QuestionOptionEntity(id="${id}_$l", questionId=id, label=l, text=texts[i], isCorrect=l==correct) }
    private fun screen(qs: List<QuestionEntity>, os: List<QuestionOptionEntity>, ns: List<ConceptContentEntity> = emptyList()) = AceAcademicStructuralScreen.screen(ns, qs, os)
    @Test fun validStructureIsNotHumanApproval() {
        val r=screen(listOf(q("q")), opts("q"))
        assertTrue(r.issues.isEmpty()); assertFalse(r.hasBlockingIssues); assertFalse(r.humanApprovalEstablished)
        assertEquals(1,r.questionCount)
    }
    @Test fun malformedAndIncompleteRecords() {
        val bad=q("bad").copy(prompt="", explanation="", difficulty="")
        val n=ConceptContentEntity(id="n",conceptId="c",explanationSimple="",explanationStandard="",explanationAdvanced="",analogy="")
        val r=screen(listOf(bad,q("num").copy(questionType="numerical")), opts("bad").map { it.copy(isCorrect=true) }.dropLast(1)+opts("orphan"),listOf(n))
        val codes=r.issues.map { it.code }.toSet()
        assertTrue(codes.containsAll(listOf("MISSING_PROMPT","MISSING_EXPLANATION","MISSING_DIFFICULTY","INVALID_OPTION_LABELS_OR_COUNT","INVALID_CORRECT_COUNT","MISSING_NOTE_EXPLANATION","ORPHAN_OPTION_IN_INPUT","FORMAT_REQUIRES_SPECIALIST_SCREEN")))
        assertTrue(r.hasBlockingIssues); assertFalse(r.humanApprovalEstablished)
    }
    @Test fun reorderedOptionsAndConflictingKeys() {
        val qs=listOf(q("a"),q("b","  Find   x "),q("c"))
        val os=opts("a")+opts("b","B",listOf("2","1","3","4"))+opts("c","C")
        val r=screen(qs,os)
        assertEquals(listOf("a","b","c"),r.issues.single { it.code=="CONFLICTING_RECORDED_KEYS" }.recordIds)
        assertTrue(r.hasBlockingIssues)
        val same=screen(qs.take(2),os.take(8))
        assertEquals(listOf("REPEATED_PROMPT"),same.issues.map { it.code }); assertFalse(same.hasBlockingIssues)
        assertEquals(r,screen(qs.reversed(),os.reversed()))
    }
    @Test fun notationAndScopePreserved() {
        val qs=listOf(q("a","Co"),q("b","CO"),q("c","Co", "other"),q("d","x²"),q("e","x2"))
        assertTrue(screen(qs,qs.flatMap { opts(it.id) }).issues.isEmpty())
        val duplicate=screen(listOf(q("a"),q("a")),opts("a","A",listOf("1","1 ","3","4")))
        assertTrue(duplicate.issues.any { it.code=="DUPLICATE_QUESTION_ID" }); assertTrue(duplicate.issues.any { it.code=="INVALID_OPTION_TEXT" })
    }
}
