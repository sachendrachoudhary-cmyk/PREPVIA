package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ace.*
import com.example.data.local.AppDatabase
import com.example.data.remote.GeminiClient
import com.example.data.repository.TeachingEngineRepository
import com.example.data.repository.AssessmentQuestionSelectionService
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
class PrepviaAceSyllabusFailureTest {
    private val scope=AceExamScope("NEET",2027,1)
    private val expected=setOf("ace_halo_q01","ace_halo_q02","ace_halo_q03")
    private fun version(revision:Int=1,status:String="SYNTHETIC_ACTIVE")=AceSyllabusVersionEntity("NEET",2027,revision,"Synthetic only","https://example.invalid/syllabus","a".repeat(64),status)
    private suspend fun setup(block:suspend (AppDatabase,TeachingEngineRepository,AceStagingPublicationController,AceStagingSyllabusController,String,String)->Unit) {
        val db=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java).build()
        try {
            val repo=TeachingEngineRepository(db,GeminiClient()); repo.initializeSeedDataIfNeeded()
            val raw=requireNotNull(javaClass.getResourceAsStream("/ace/bulk-draft-v2.json")).bufferedReader().use { it.readText() }
            val id=JSONObject(raw).getString("packageId")
            val digest=MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8)).joinToString(""){ "%02x".format(it.toInt() and 255) }
            val p=AceStagingPublicationController(db); val s=AceStagingSyllabusController(db)
            db.aceGovernanceDao().insertReviewer(AceAcademicReviewerEntity("reviewer","subj_chem","REVIEWER",true))
            db.aceGovernanceDao().insertReviewer(AceAcademicReviewerEntity("publisher","subj_chem","PUBLISHER",true))
            val snapshot=p.intake(raw,digest,"author")
            val q=requireNotNull(db.questionDao().getQuestionByIdSync("ace_halo_q01"))
            s.register(version()); s.addTopic(AceSyllabusTopicEntity("NEET",2027,1,"t1","CHEMISTRY","Synthetic reference"))
            s.addUnit(AceLearningUnitEntity("u1","CHEMISTRY","Synthetic unit")); s.link(AceConceptLearningUnitEntity(q.conceptId,"u1"))
            s.map(AceSyllabusMappingEntity("NEET",2027,1,"u1","t1","SYNTHETIC_ELIGIBLE","Synthetic mapping"))
            p.review(id,digest,snapshot,"reviewer","APPROVE","Synthetic evidence"); p.publish(id,digest,"publisher")
            block(db,repo,p,s,id,digest)
        } finally { db.close() }
    }
    @Test fun sundayPreviewIsolationAndShortage() = runBlocking {
        setup { db,repo,_,_,_,_ ->
            val sunday=repo.sundayExamService
            val result=sunday.previewSyllabusAvailability(scope,3,"CHEMISTRY")
            assertTrue(result.ready); assertEquals(expected,result.questionIds.toSet())
            for (bad in listOf(scope.copy(year=2026),scope.copy(exam="JEE_MAIN"),scope.copy(exam="JEE_ADVANCED"),scope.copy(revision=2))) {
                val blocked=sunday.previewSyllabusAvailability(bad,1)
                assertFalse(blocked.ready); assertEquals(0,blocked.available); assertTrue(blocked.questionIds.isEmpty())
            }
            val wrongSubject=sunday.previewSyllabusAvailability(scope,1,"BIOLOGY")
            assertFalse(wrongSubject.ready); assertEquals(0,wrongSubject.available)
            val shortage=sunday.previewSyllabusAvailability(scope,4,"CHEMISTRY")
            assertFalse(shortage.ready); assertEquals(3,shortage.available); assertTrue(shortage.questionIds.isEmpty())
            assertEquals(result,sunday.previewSyllabusAvailability(scope,3,"CHEMISTRY"))
            assertEquals(expected,db.questionDao().getEligiblePublishedQuestionsSync().filter { it.id in expected }.map { it.id }.toSet())
        }
    }
    @Test fun malformedOptionsExcludedFromPreviewAndCoverage() = runBlocking {
        setup { db,repo,_,_,_,_ ->
            val coverage=AceStagingAssessmentCoverage(db)
            val options=db.questionOptionDao().getOptionsForQuestionSync("ace_halo_q01")
            val wrong=options.first { !it.isCorrect }; val correct=options.first { it.isCorrect }
            val variants=listOf(wrong.copy(isCorrect=true),wrong.copy(text=correct.text),wrong.copy(text=" "),wrong.copy(label="X"))
            for (invalid in variants) {
                db.questionOptionDao().insertOption(invalid)
                val preview=repo.sundayExamService.previewSyllabusAvailability(scope,3)
                assertFalse(preview.ready); assertEquals(2,preview.available); assertTrue(preview.questionIds.isEmpty())
                assertEquals(2,coverage.coverage(scope,3).single().eligibleQuestions)
                assertEquals(0,coverage.coverage(scope,3).single().unitsWithMinimumQuestions)
                db.questionOptionDao().insertOption(wrong)
                assertEquals(expected,repo.sundayExamService.previewSyllabusAvailability(scope,3).questionIds.toSet())
            }
            assertEquals(options,db.questionOptionDao().getOptionsForQuestionSync("ace_halo_q01"))
        }
    }
    @Test fun revisionHistoryAndWithdrawalRemainIndependent() = runBlocking {
        setup { db,repo,p,s,id,digest ->
            val dao=db.aceSyllabusDao()
            val original=dao.mapping("NEET",2027,1,"u1")
            s.register(version(2,"PROVISIONAL"))
            assertEquals(0,repo.sundayExamService.previewSyllabusAvailability(scope,1).available)
            assertEquals(0,repo.sundayExamService.previewSyllabusAvailability(scope.copy(revision=2),1).available)
            s.register(version(3)); s.addTopic(AceSyllabusTopicEntity("NEET",2027,3,"t1","CHEMISTRY","Synthetic reference"))
            s.map(AceSyllabusMappingEntity("NEET",2027,3,"u1","t1","SYNTHETIC_ELIGIBLE","Synthetic mapping"))
            val current=scope.copy(revision=3)
            assertEquals(expected,repo.sundayExamService.previewSyllabusAvailability(current,3).questionIds.toSet())
            p.withdrawRecord(id,digest,"publisher","question","ace_halo_q01","quarantined","Synthetic issue")
            db.questionDao().updateQuestionStatus("ace_halo_q01","published",null)
            assertEquals(expected-"ace_halo_q01",repo.sundayExamService.previewSyllabusAvailability(current,2).questionIds.toSet())
            assertEquals(0,repo.sundayExamService.previewSyllabusAvailability(scope,1).available)
            assertEquals(original,dao.mapping("NEET",2027,1,"u1")); assertEquals(version(),dao.version("NEET",2027,1))
            assertEquals(version(2,"PROVISIONAL"),dao.version("NEET",2027,2))
        }
    }
}
