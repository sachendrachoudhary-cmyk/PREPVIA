package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ace.*
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.remote.GeminiClient
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class PrepviaAceAcademicQualityFinalTest {
    private val scope=AceExamScope("JEE_MAIN",2027,1)
    private val policy=AceNumericalEvaluator.Policy(AceNumericalEvaluator.Format.INTEGER)
    private val ref=AceRecordedReference("Synthetic title","Synthetic authority","2027","Unit 1","page 1","a".repeat(64))
    private fun q(id:String,prompt:String,concept:String="c",type:String="mcq",difficulty:String="Medium")=QuestionEntity(id=id,conceptId=concept,questionType=type,prompt=prompt,explanation="Synthetic explanation",difficulty=difficulty)
    private fun note(id:String,concept:String="c")=ConceptContentEntity(id=id,conceptId=concept,explanationSimple="Simple",explanationStandard="Standard",explanationAdvanced="Advanced",analogy="Example")
    private fun opts(id:String,correct:String="A")=listOf("A","B","C","D").map { QuestionOptionEntity(id="${id}_$it",questionId=id,label=it,text=it,isCorrect=it==correct) }
    @Test fun integratedDefectsAndDeterminism() {
        val ns=listOf(note("n"),note("cleanNote","clean"))
        val qs=listOf(q("a","Find x"),q("b","  Find   x "),q("numA","Find y",type="numerical"),q("numB","Find y",type="numerical"),q("missing","Find z",type="numerical"),q("bad","Other"),q("co","Co","clean"),q("CO","CO","clean"),q("square","x²","clean"),q("plain","x2","clean"))
        val os=opts("a")+opts("b","B")+opts("bad").dropLast(1).map { it.copy(isCorrect=false) }+listOf("co","CO","square","plain").flatMap { opts(it) }
        val keys=mapOf("numA" to AceSyntheticNumericalKey("25",policy),"numB" to AceSyntheticNumericalKey("26",policy))
        val refs=mapOf("note:n" to ref,"note:cleanNote" to ref)+qs.filter { it.id!="missing" }.associate { "question:${it.id}" to ref }
        val ids=setOf("c","clean","gap")
        val mapped=setOf("c","clean")
        fun screen(n:List<ConceptContentEntity>,q:List<QuestionEntity>,o:List<QuestionOptionEntity>)=AceAcademicReviewQueue.screen(n,q,o,keys,refs,ids,mapped,emptySet(),scope,3)
        val r=screen(ns,qs,os)
        assertEquals(AceReadiness.BLOCKED_CRITICAL,r.readiness)
        val codes=r.queue.map { it.issue.code }.toSet()
        assertTrue(codes.containsAll(listOf("CONFLICTING_RECORDED_KEYS","CONFLICTING_NUMERICAL_KEYS","NUMERICAL_KEY_MISSING","INVALID_CORRECT_COUNT","INVALID_OPTION_LABELS_OR_COUNT","SOURCE_REFERENCE_MISSING","SOURCE_INDEPENDENT_REVIEW_PENDING","SYLLABUS_MAPPING_NOT_ELIGIBLE","NOTE_INVENTORY_EMPTY","QUESTION_INVENTORY_EMPTY","DIFFICULTY_BAND_MISSING","REPEATED_PROMPT")))
        assertEquals(listOf("numA","numB"),r.queue.single { it.issue.code=="CONFLICTING_NUMERICAL_KEYS" }.issue.recordIds)
        assertFalse(r.queue.filter { it.issue.code=="REPEATED_PROMPT" }.any { it.issue.recordIds.any { id -> id in setOf("co","CO","square","plain") } })
        assertEquals(AceReadiness.BLOCKED_CRITICAL,r.concepts.single { it.target.id=="c" }.readiness)
        assertEquals(AceReadiness.REVIEW_REQUIRED,r.concepts.single { it.target.id=="clean" }.readiness)
        assertEquals(AceReadiness.CORRECTION_REQUIRED,r.concepts.single { it.target.id=="gap" }.readiness)
        assertEquals(r.queue.size,r.queue.map { it.issue }.distinct().size)
        assertEquals(r,screen(ns.reversed(),qs.reversed(),os.reversed()))
        assertFalse(r.publicationAuthorized); assertFalse(r.humanApprovalEstablished); assertFalse(r.sourceVerified)
    }
    @Test fun cleanAndEmptyNeverAuthorizePublication() {
        val ns=listOf(note("n")); val qs=listOf(q("q","Find x"))
        val os=opts("q")
        assertTrue(AceAcademicStructuralScreen.screen(ns,qs,os).issues.isEmpty())
        val r=AceAcademicReviewQueue.screen(ns,qs,os,emptyMap(),mapOf("note:n" to ref,"question:q" to ref),setOf("c"),setOf("c"),setOf("q"),scope,1)
        assertEquals(AceReadiness.REVIEW_REQUIRED,r.readiness)
        assertTrue(r.queue.any { it.issue.code=="SOURCE_INDEPENDENT_REVIEW_PENDING" })
        assertFalse(r.publicationAuthorized); assertFalse(r.humanApprovalEstablished); assertFalse(r.sourceVerified)
        val empty=AceAcademicReviewQueue.screen(emptyList(),emptyList(),emptyList(),emptyMap(),emptyMap(),emptySet(),emptySet(),emptySet(),scope)
        assertEquals(AceReadiness.BLOCKED_CRITICAL,empty.readiness); assertFalse(empty.publicationAuthorized)
    }
    @Test fun databaseSnapshotRevisionAndReview()=runBlocking {
        val db=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java).build()
        try {
            TeachingEngineRepository(db,GeminiClient()).initializeSeedDataIfNeeded()
            val chapters=db.chapterDao().getAllChaptersSync().filter { it.subjectId=="subj_chem" }.map { it.id }.toSet()
            var selected:QuestionEntity?=null
            for(question in db.questionDao().getEligiblePublishedQuestionsSync()) {
                if(db.conceptDao().getConceptById(question.conceptId)?.chapterId?.let { it in chapters }==true) { selected=question; break }
            }
            val q=requireNotNull(selected); val ids=setOf(q.conceptId)
            val s=AceStagingSyllabusController(db); val adapter=AceStagingQualityInventory(db)
            val v=AceSyllabusVersionEntity("JEE_MAIN",2027,1,"Synthetic","https://example.invalid/syllabus","a".repeat(64),"SYNTHETIC_ACTIVE")
            s.register(v); s.addTopic(AceSyllabusTopicEntity("JEE_MAIN",2027,1,"t","CHEMISTRY","Synthetic"))
            s.addUnit(AceLearningUnitEntity("u","CHEMISTRY","Synthetic")); s.link(AceConceptLearningUnitEntity(q.conceptId,"u"))
            s.map(AceSyllabusMappingEntity("JEE_MAIN",2027,1,"u","t","SYNTHETIC_ELIGIBLE","Synthetic"))
            val allNotes=db.conceptContentDao().getAllContents().first().associateBy { it.id }
            val allQuestions=db.questionDao().getAllQuestionsSync().associateBy { it.id }
            val allOptions=db.questionOptionDao().getAllOptionsSync().associateBy { it.id }
            val ns=allNotes.values.filter { it.conceptId in ids }; val qs=allQuestions.values.filter { it.conceptId in ids }
            val os=allOptions.values.filter { o -> qs.any { it.id==o.questionId } }
            fun review(snapshot:AceExtendedQualityReport)=AceAcademicReviewQueue.screen(ns,qs,os,emptyMap(),emptyMap(),ids,snapshot.syllabusMappedConcepts,snapshot.governanceAndSyllabusQuestionIds,scope)
            val mapped=adapter.screen(scope,ids,emptyMap(),emptyMap())
            assertTrue(q.id in mapped.governanceAndSyllabusQuestionIds)
            val before=review(mapped)
            assertFalse(before.queue.any { it.issue.code=="SYLLABUS_MAPPING_NOT_ELIGIBLE" })
            s.register(v.copy(revision=2,status="PROVISIONAL"))
            val stale=adapter.screen(scope,ids,emptyMap(),emptyMap())
            assertTrue(stale.governanceAndSyllabusQuestionIds.isEmpty())
            val after=review(stale)
            assertTrue(after.queue.any { it.issue.code=="SYLLABUS_MAPPING_NOT_ELIGIBLE" })
            assertFalse(after.publicationAuthorized)
            assertEquals(allNotes,db.conceptContentDao().getAllContents().first().associateBy { it.id })
            assertEquals(allQuestions,db.questionDao().getAllQuestionsSync().associateBy { it.id })
            assertEquals(allOptions,db.questionOptionDao().getAllOptionsSync().associateBy { it.id })
        } finally { db.close() }
    }
}
