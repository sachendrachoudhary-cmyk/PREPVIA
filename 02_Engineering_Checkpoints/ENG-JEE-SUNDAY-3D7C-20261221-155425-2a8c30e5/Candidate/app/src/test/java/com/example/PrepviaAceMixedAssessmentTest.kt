package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ace.*
import com.example.data.local.AppDatabase
import com.example.data.remote.GeminiClient
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.json.JSONObject
import java.security.MessageDigest

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class PrepviaAceMixedAssessmentTest {
    private val scope=AceExamScope("JEE_MAIN",2027,1)
    private val integer=AceNumericalEvaluator.Policy(AceNumericalEvaluator.Format.INTEGER)
    private fun denied(block:()->Unit) { try { block(); fail("Expected rejection") } catch (_:IllegalArgumentException) {} }
    private fun paper():AceMixedPreview = AceMixedPreview(scope,emptyList(),true,listOf(
        AceMixedKey("m","CHEMISTRY",AceMixedFormat.MCQ,"a",setOf("a","b","c","d")),
        AceMixedKey("n","CHEMISTRY",AceMixedFormat.NUMERICAL,"-12",numericalPolicy=integer),
        AceMixedKey("s","PHYSICS",AceMixedFormat.NUMERICAL,"3",numericalPolicy=integer)))
    @Test fun deterministicMixedScoring() {
        val p=paper()
        assertEquals(AceMixedScore("SYNTHETIC_JEE_MAIN_STANDARD_V1",7,12,2,1,0),AceStagingMixedScorer.score(p,mapOf("m" to "a","n" to "−12","s" to "4")))
        assertEquals(AceMixedScore("SYNTHETIC_JEE_MAIN_STANDARD_V1",0,12,0,0,3),AceStagingMixedScorer.score(p,emptyMap()))
        assertEquals(-3,AceStagingMixedScorer.score(p,mapOf("m" to "b","n" to "0","s" to "4")).marks)
    }
    @Test fun invalidResponsesAndKeysFailClosed() {
        val p=paper()
        for(r in listOf(mapOf("n" to "-12.0"),mapOf("m" to "A"),mapOf("unknown" to "1"))) denied { AceStagingMixedScorer.score(p,r) }
        denied { AceStagingMixedScorer.score(p.copy(ready=false),emptyMap()) }
        denied { AceStagingMixedScorer.score(p.copy(keys=p.keys+p.keys.first()),emptyMap()) }
        denied { AceStagingMixedScorer.score(p.copy(keys=listOf(p.keys[1].copy(expected="NaN"))),emptyMap()) }
    }
    @Test fun mappedMixedPreviewAndIndependentShortage() = runBlocking {
        val db=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java).build()
        try {
            TeachingEngineRepository(db,GeminiClient()).initializeSeedDataIfNeeded()
            val raw=requireNotNull(javaClass.getResourceAsStream("/ace/bulk-draft-v2.json")).bufferedReader().use { it.readText() }
            val id=JSONObject(raw).getString("packageId")
            val digest=MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8)).joinToString(""){ "%02x".format(it.toInt() and 255) }
            val p=AceStagingPublicationController(db); val s=AceStagingSyllabusController(db); val mixed=AceStagingMixedAssessment(db)
            db.aceGovernanceDao().insertReviewer(AceAcademicReviewerEntity("reviewer","subj_chem","REVIEWER",true))
            db.aceGovernanceDao().insertReviewer(AceAcademicReviewerEntity("publisher","subj_chem","PUBLISHER",true))
            val snapshot=p.intake(raw,digest,"author")
            val q=requireNotNull(db.questionDao().getQuestionByIdSync("ace_halo_q01"))
            val version=AceSyllabusVersionEntity("JEE_MAIN",2027,1,"Synthetic only","https://example.invalid/syllabus","a".repeat(64),"SYNTHETIC_ACTIVE")
            s.register(version); s.addTopic(AceSyllabusTopicEntity("JEE_MAIN",2027,1,"t1","CHEMISTRY","Synthetic reference"))
            s.addUnit(AceLearningUnitEntity("u1","CHEMISTRY","Synthetic unit")); s.link(AceConceptLearningUnitEntity(q.conceptId,"u1"))
            s.map(AceSyllabusMappingEntity("JEE_MAIN",2027,1,"u1","t1","SYNTHETIC_ELIGIBLE","Synthetic mapping"))
            val quota=listOf(AceMixedQuota("CHEMISTRY",2,1))
            val num=q.copy(id="synthetic_mixed_n",questionType="numerical",prompt="Synthetic: 7+5?",explanation="7+5=12",status="published")
            // Legacy-compatible synthetic probe only: ACE numerical import/publication is not implemented.
            db.questionDao().insertQuestion(num)
            val keys=mapOf(num.id to AceSyntheticNumericalKey("12",integer))
            assertFalse(mixed.preview(scope,quota,keys).ready)
            p.review(id,digest,snapshot,"reviewer","APPROVE","Synthetic evidence"); p.publish(id,digest,"publisher")
            val ready=mixed.preview(scope,quota,keys)
            assertTrue(ready.ready); assertEquals(3,ready.keys.size); assertEquals(AceMixedAvailability("CHEMISTRY",3,1),ready.availability.single())
            assertEquals(12,AceStagingMixedScorer.score(ready,ready.keys.associate { it.id to it.expected }).marks)
            val shortage=mixed.preview(scope,listOf(AceMixedQuota("CHEMISTRY",2,2)),keys)
            assertFalse(shortage.ready); assertTrue(shortage.keys.isEmpty())
            assertFalse(mixed.preview(scope,quota,emptyMap()).ready)
            assertFalse(mixed.preview(scope,quota,mapOf(num.id to AceSyntheticNumericalKey("12.0",integer))).ready)
            assertFalse(mixed.preview(scope.copy(year=2028),quota,keys).ready)
            db.questionDao().updateQuestionStatus(num.id,"quarantined",null)
            assertFalse(mixed.preview(scope,quota,keys).ready)
            db.questionDao().updateQuestionStatus(num.id,"published",null)
            s.register(version.copy(revision=2,status="PROVISIONAL"))
            assertFalse(mixed.preview(scope,quota,keys).ready)
        } finally { db.close() }
    }
}
