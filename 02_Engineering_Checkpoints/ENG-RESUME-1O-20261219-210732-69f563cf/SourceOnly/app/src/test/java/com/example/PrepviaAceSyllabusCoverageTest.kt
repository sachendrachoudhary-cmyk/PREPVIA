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
class PrepviaAceSyllabusCoverageTest {
    @Test fun previewCoverageShortageAndWithdrawal() = runBlocking {
        val db=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java).build()
        try {
            TeachingEngineRepository(db,GeminiClient()).initializeSeedDataIfNeeded()
            val raw=requireNotNull(javaClass.getResourceAsStream("/ace/bulk-draft-v2.json")).bufferedReader().use { it.readText() }
            val id=JSONObject(raw).getString("packageId")
            val digest=MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8)).joinToString(""){ "%02x".format(it.toInt() and 255) }
            val p=AceStagingPublicationController(db); val s=AceStagingSyllabusController(db)
            val coverage=AceStagingAssessmentCoverage(db); val selection=AssessmentQuestionSelectionService(db)
            val scope=AceExamScope("NEET",2027,1)
            db.aceGovernanceDao().insertReviewer(AceAcademicReviewerEntity("reviewer","subj_chem","REVIEWER",true))
            db.aceGovernanceDao().insertReviewer(AceAcademicReviewerEntity("publisher","subj_chem","PUBLISHER",true))
            val snapshot=p.intake(raw,digest,"author")
            val q=requireNotNull(db.questionDao().getQuestionByIdSync("ace_halo_q01"))
            val version=AceSyllabusVersionEntity("NEET",2027,1,"Synthetic only","https://example.invalid/syllabus","a".repeat(64),"SYNTHETIC_ACTIVE")
            s.register(version)
            s.addTopic(AceSyllabusTopicEntity("NEET",2027,1,"t1","CHEMISTRY","Synthetic reference"))
            s.addTopic(AceSyllabusTopicEntity("NEET",2027,1,"gap","CHEMISTRY","Synthetic missing topic"))
            s.addUnit(AceLearningUnitEntity("u1","CHEMISTRY","Synthetic unit"))
            s.link(AceConceptLearningUnitEntity(q.conceptId,"u1"))
            s.map(AceSyllabusMappingEntity("NEET",2027,1,"u1","t1","SYNTHETIC_ELIGIBLE","Synthetic mapping"))
            assertEquals(0,selection.previewSyllabusAssessment(scope,1).available)
            p.review(id,digest,snapshot,"reviewer","APPROVE","Synthetic evidence")
            p.publish(id,digest,"publisher")
            val expected=setOf("ace_halo_q01","ace_halo_q02","ace_halo_q03")
            val paper=selection.previewSyllabusAssessment(scope,3,"CHEMISTRY")
            assertTrue(paper.ready); assertEquals(expected,paper.questionIds.toSet())
            val shortage=selection.previewSyllabusAssessment(scope,4)
            assertFalse(shortage.ready); assertEquals(3,shortage.available); assertTrue(shortage.questionIds.isEmpty())
            assertEquals(0,selection.previewSyllabusAssessment(scope,1,"BIOLOGY").available)
            assertEquals(0,selection.previewSyllabusAssessment(scope.copy(exam="JEE_MAIN"),1).available)
            val rows=coverage.coverage(scope,3).associateBy { it.topicId }
            assertEquals(AceTopicCoverage("t1","CHEMISTRY",1,1,1,3),rows["t1"])
            assertEquals(AceTopicCoverage("gap","CHEMISTRY",0,0,0,0),rows["gap"])
            p.withdrawRecord(id,digest,"publisher","question",q.id,"quarantined","Synthetic error")
            assertEquals(2,selection.previewSyllabusAssessment(scope,3).available)
            assertEquals(0,coverage.coverage(scope,3).first { it.topicId=="t1" }.unitsWithMinimumQuestions)
            s.register(version.copy(revision=2,status="PROVISIONAL"))
            assertEquals(0,selection.previewSyllabusAssessment(scope,1).available)
            assertEquals(0,coverage.coverage(scope).first { it.topicId=="t1" }.eligibleQuestions)
        } finally { db.close() }
    }
}
