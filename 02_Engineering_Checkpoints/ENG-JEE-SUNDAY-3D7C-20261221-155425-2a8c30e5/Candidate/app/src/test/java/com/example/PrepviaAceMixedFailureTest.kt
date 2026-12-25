package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ace.*
import com.example.data.local.AppDatabase
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.remote.GeminiClient
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class PrepviaAceMixedFailureTest {
    private val scope=AceExamScope("JEE_MAIN",2027,1)
    private val integer=AceNumericalEvaluator.Policy(AceNumericalEvaluator.Format.INTEGER)
    private val subjects=listOf("PHYSICS","CHEMISTRY","MATHEMATICS")
    private val quotas=subjects.map { AceMixedQuota(it,20,5) }
    private fun denied(block:()->Unit) { try { block(); fail("Expected rejection") } catch (_:IllegalArgumentException) {} }
    private fun paper():AceMixedPreview {
        val keys=subjects.flatMap { s -> (1..20).map { i ->
            AceMixedKey("$s-m$i",s,AceMixedFormat.MCQ,"a",setOf("a","b","c","d"))
        }+(1..5).map { i -> AceMixedKey("$s-n$i",s,AceMixedFormat.NUMERICAL,"-12",numericalPolicy=integer) } }
        return AceMixedPreview(scope,subjects.map { AceMixedAvailability(it,20,5) },true,keys)
    }
    @Test fun fullPaperScoreMatrix() {
        val p=paper()
        fun check(c:Int,w:Int,skip:Int) {
            val responses=p.keys.take(c+w).mapIndexed { i,k -> k.id to if(i<c) k.expected else if(k.format==AceMixedFormat.MCQ) "b" else "0" }.toMap()
            val expected=AceMixedScore("SYNTHETIC_JEE_MAIN_STANDARD_V1",4*c-w,300,c,w,skip)
            assertEquals(expected,AceStagingMixedScorer.score(p,responses))
            assertEquals(expected,AceStagingMixedScorer.score(p,responses))
        }
        check(75,0,0); check(0,75,0); check(0,0,75); check(50,15,10); check(60,10,5); check(15,60,0)
        for (format in AceMixedFormat.values()) {
            val answers=p.keys.filter { it.format==format }.associate { it.id to it.expected }
            assertEquals(4*answers.size,AceStagingMixedScorer.score(p,answers).marks)
        }
    }
    @Test fun fullPaperInvalidResponsesFailClosed() {
        val p=paper(); val n=p.keys.first { it.format==AceMixedFormat.NUMERICAL }; val m=p.keys.first { it.format==AceMixedFormat.MCQ }
        val valid=p.keys.associate { it.id to it.expected }
        for (bad in listOf("-12.0","-12e0","NaN","1/0","9".repeat(1000))) denied { AceStagingMixedScorer.score(p,valid+(n.id to bad)) }
        denied { AceStagingMixedScorer.score(p,valid+(m.id to "unknown-option")) }
        denied { AceStagingMixedScorer.score(p,valid+("unknown-question" to "1")) }
        denied { AceStagingMixedScorer.score(p.copy(keys=p.keys+p.keys.first()),valid) }
        denied { AceStagingMixedScorer.score(p.copy(ready=false),valid) }
        assertEquals(300,AceStagingMixedScorer.score(p,valid).marks)
    }
    @Test fun fullQuotaPreviewAndIndependentShortages() = runBlocking {
        val db=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java).build()
        try {
            TeachingEngineRepository(db,GeminiClient()).initializeSeedDataIfNeeded()
            val s=AceStagingSyllabusController(db); val mixed=AceStagingMixedAssessment(db)
            val version=AceSyllabusVersionEntity("JEE_MAIN",2027,1,"Synthetic only","https://example.invalid/syllabus","a".repeat(64),"SYNTHETIC_ACTIVE")
            s.register(version)
            val chapters=db.chapterDao().getAllChaptersSync().associateBy { it.id }
            val concepts=db.conceptDao().getAllConceptsSync()
            val keys=mutableMapOf<String,AceSyntheticNumericalKey>()
            val subjectIds=listOf("subj_jee_phys","subj_jee_chem","subj_math")
            for ((index,subject) in subjects.withIndex()) {
                val concept=concepts.first { chapters[it.chapterId]?.subjectId==subjectIds[index] }
                val unit="full_unit_$index"; val topic="full_topic_$index"
                s.addTopic(AceSyllabusTopicEntity("JEE_MAIN",2027,1,topic,subject,"Synthetic reference"))
                s.addUnit(AceLearningUnitEntity(unit,subject,"Synthetic unit")); s.link(AceConceptLearningUnitEntity(concept.id,unit))
                s.map(AceSyllabusMappingEntity("JEE_MAIN",2027,1,unit,topic,"SYNTHETIC_ELIGIBLE","Synthetic mapping"))
                // Remove pre-existing eligibility on this concept inside the disposable DB only.
                for (q in db.questionDao().getAllQuestionsSync().filter { it.conceptId==concept.id }) db.questionDao().updateQuestionStatus(q.id,"draft",null)
                for(i in 1..20) {
                    val id="synthetic_full_${index}_m$i"
                    db.questionDao().insertQuestion(QuestionEntity(id=id,conceptId=concept.id,prompt="Synthetic $subject MCQ $i",explanation="Synthetic option A",status="published",aiProvider="Synthetic test"))
                    db.questionOptionDao().insertOptions(listOf("A","B","C","D").map { label -> QuestionOptionEntity(id="${id}_$label",questionId=id,label=label,text="Option $label",isCorrect=label=="A") })
                }
                for(i in 1..5) {
                    val id="synthetic_full_${index}_n$i"
                    db.questionDao().insertQuestion(QuestionEntity(id=id,conceptId=concept.id,questionType="numerical",prompt="Synthetic $subject: $i + 1",explanation="Synthetic arithmetic",status="published",aiProvider="Synthetic test"))
                    keys[id]=AceSyntheticNumericalKey((i+1).toString(),integer)
                }
            }
            val p=mixed.preview(scope,quotas,keys)
            assertTrue(p.ready); assertEquals(75,p.keys.size); assertEquals(75,p.keys.map { it.id }.toSet().size)
            assertEquals(subjects.map { AceMixedAvailability(it,20,5) },p.availability)
            for(subject in subjects) { assertEquals(20,p.keys.count { it.subject==subject && it.format==AceMixedFormat.MCQ }); assertEquals(5,p.keys.count { it.subject==subject && it.format==AceMixedFormat.NUMERICAL }) }
            assertEquals(p,mixed.preview(scope,quotas,keys)); assertEquals(300,AceStagingMixedScorer.score(p,p.keys.associate { it.id to it.expected }).marks)
            val missing=mixed.preview(scope,quotas,keys-"synthetic_full_0_n1")
            assertFalse(missing.ready); assertTrue(missing.keys.isEmpty()); assertEquals(AceMixedAvailability("PHYSICS",20,4),missing.availability.first())
            db.questionDao().updateQuestionStatus("synthetic_full_1_m1","quarantined",null)
            val short=mixed.preview(scope,quotas,keys)
            assertFalse(short.ready); assertTrue(short.keys.isEmpty()); assertEquals(AceMixedAvailability("CHEMISTRY",19,5),short.availability[1])
            db.questionDao().updateQuestionStatus("synthetic_full_1_m1","published",null)
            assertTrue(mixed.preview(scope,quotas,keys).ready)
            s.register(version.copy(revision=2,status="PROVISIONAL"))
            assertFalse(mixed.preview(scope,quotas,keys).ready); assertFalse(mixed.preview(scope.copy(revision=2),quotas,keys).ready)
        } finally { db.close() }
    }
}
