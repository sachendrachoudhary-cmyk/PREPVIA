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
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class PrepviaAceExtendedQualityTest {
    private val scope=AceExamScope("JEE_MAIN",2027,1)
    private val policy=AceNumericalEvaluator.Policy(AceNumericalEvaluator.Format.INTEGER)
    private val ref=AceRecordedReference("Synthetic title","Synthetic authority","2027","Unit 1","page 1","a".repeat(64))
    private fun num(id:String, difficulty:String="Medium")=QuestionEntity(id=id,conceptId="c",questionType="numerical",prompt="Find x",explanation="Synthetic explanation",difficulty=difficulty)
    private fun screen(qs:List<QuestionEntity>,keys:Map<String,AceSyntheticNumericalKey>,refs:Map<String,AceRecordedReference> = emptyMap(),
        opts:List<QuestionOptionEntity> = emptyList(), exam:AceExamScope=scope)=AceExtendedAcademicScreen.screen(emptyList(),qs,opts,keys,refs,setOf("c","empty"),setOf("c"),emptySet(),exam,2)
    @Test fun numericalKeysAndFormatSafety() {
        val a=num("a"); val b=num("b")
        val keys=mapOf("a" to AceSyntheticNumericalKey("25",policy),"b" to AceSyntheticNumericalKey("025",policy))
        val good=screen(listOf(a,b),keys)
        assertFalse(good.issues.any { it.code=="FORMAT_REQUIRES_SPECIALIST_SCREEN" || it.code=="CONFLICTING_NUMERICAL_KEYS" })
        val conflict=screen(listOf(a,b),keys+ ("b" to AceSyntheticNumericalKey("26",policy)))
        assertEquals(listOf("a","b"),conflict.issues.single { it.code=="CONFLICTING_NUMERICAL_KEYS" }.recordIds)
        val bad=screen(listOf(a,b),mapOf("a" to AceSyntheticNumericalKey("2.5",policy)),opts=listOf(QuestionOptionEntity(id="o",questionId="a",label="A",text="1",isCorrect=true)))
        assertTrue(bad.issues.map { it.code }.containsAll(listOf("NUMERICAL_KEY_OR_POLICY_INVALID","NUMERICAL_KEY_MISSING","NUMERICAL_HAS_OPTIONS")))
        assertTrue(screen(listOf(a),mapOf("a" to AceSyntheticNumericalKey("2.5",AceNumericalEvaluator.Policy(AceNumericalEvaluator.Format.DECIMAL)))).issues.any { it.code=="JEE_MAIN_NUMERICAL_POLICY_MISMATCH" })
        assertTrue(screen(listOf(a),keys.filterKeys { it=="a" },exam=scope.copy(exam="NEET")).issues.any { it.code=="NEET_NUMERICAL_FORMAT_NOT_ENABLED" })
    }
    @Test fun referencesAndDifficultyNeverEstablishApproval() {
        val qs=listOf(num("a","Easy"),num("b","Hard"),num("d","Mystery"))
        val keys=qs.associate { it.id to AceSyntheticNumericalKey("1",policy) }
        val r=screen(qs,keys,mapOf("question:a" to ref,"question:b" to ref.copy(sha256="bad")))
        assertTrue(r.issues.any { it.code=="SOURCE_INDEPENDENT_REVIEW_PENDING" && it.recordIds==listOf("question:a") })
        assertTrue(r.issues.any { it.code=="SOURCE_REFERENCE_INCOMPLETE" && it.recordIds==listOf("question:b") })
        assertTrue(r.issues.any { it.code=="SOURCE_REFERENCE_MISSING" && it.recordIds==listOf("question:d") })
        assertEquals(AceDifficultyProfile("c",3,1,0,1,1,false,true),r.profiles.first())
        assertEquals(AceDifficultyProfile("empty",0,0,0,0,0,true,false),r.profiles.last())
        assertFalse(r.humanApprovalEstablished); assertFalse(r.officialSourceVerified)
        assertEquals(r,screen(qs.reversed(),keys,mapOf("question:a" to ref,"question:b" to ref.copy(sha256="bad"))))
    }
    @Test fun databaseSnapshotAndRevisionGate()=runBlocking {
        val db=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java).build()
        try {
            TeachingEngineRepository(db,GeminiClient()).initializeSeedDataIfNeeded()
            val chapters=db.chapterDao().getAllChaptersSync().filter { it.subjectId=="subj_chem" }.map { it.id }.toSet()
            var selected:QuestionEntity?=null
            for(question in db.questionDao().getEligiblePublishedQuestionsSync()) {
                if(db.conceptDao().getConceptById(question.conceptId)?.chapterId?.let { it in chapters }==true) { selected=question; break }
            }
            val q=requireNotNull(selected)
            val ids=setOf(q.conceptId); val s=AceStagingSyllabusController(db); val report=AceStagingQualityInventory(db)
            val before=db.questionDao().getAllQuestionsSync().associateBy { it.id }
            assertTrue(report.screen(scope,ids,emptyMap(),emptyMap()).syllabusMappedConcepts.isEmpty())
            val v=AceSyllabusVersionEntity("JEE_MAIN",2027,1,"Synthetic","https://example.invalid/syllabus","a".repeat(64),"SYNTHETIC_ACTIVE")
            s.register(v); s.addTopic(AceSyllabusTopicEntity("JEE_MAIN",2027,1,"t","CHEMISTRY","Synthetic"))
            s.addUnit(AceLearningUnitEntity("u","CHEMISTRY","Synthetic")); s.link(AceConceptLearningUnitEntity(q.conceptId,"u"))
            s.map(AceSyllabusMappingEntity("JEE_MAIN",2027,1,"u","t","SYNTHETIC_ELIGIBLE","Synthetic"))
            val mapped=report.screen(scope,ids,emptyMap(),emptyMap())
            assertEquals(ids,mapped.syllabusMappedConcepts); assertTrue(q.id in mapped.governanceAndSyllabusQuestionIds)
            s.register(v.copy(revision=2,status="PROVISIONAL"))
            val stale=report.screen(scope,ids,emptyMap(),emptyMap())
            assertTrue(stale.syllabusMappedConcepts.isEmpty()); assertTrue(stale.governanceAndSyllabusQuestionIds.isEmpty())
            assertEquals(before,db.questionDao().getAllQuestionsSync().associateBy { it.id })
        } finally { db.close() }
    }
}
