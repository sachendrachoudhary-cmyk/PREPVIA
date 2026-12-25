package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PrepviaAssessmentExamRoutingRegressionTest {
    private suspend fun withSeed(block: suspend (AppDatabase, TeachingEngineRepository) -> Unit) {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java)
            .allowMainThreadQueries().build()
        try { val repo = TeachingEngineRepository(db); repo.initializeSeedDataIfNeeded(); block(db, repo) }
        finally { db.close() }
    }

    @Test fun mainAdvancedAndNeetAreDisjoint() = runBlocking {
        withSeed { db, repo ->
            val all = db.assessmentDao().getAllPublishedAssessmentsSync()
            val exams = listOf("NEET", "JEE_MAIN", "JEE_ADVANCED")
            for (exam in exams) {
                val expected = all.filter { it.examType == exam }.map { it.id }.toSet()
                assertTrue("Expected existing seeded definitions for $exam", expected.isNotEmpty())
                val visible = repo.getAssessmentsForExam(exam)
                assertEquals("Explicit exam type must define the route for $exam", expected, visible.map { it.id }.toSet())
                assertTrue(visible.all { it.examType == exam })
            }
            assertTrue("Unknown exam must not silently become JEE", repo.getAssessmentsForExam("UNKNOWN").isEmpty())
        }
    }

    @Test fun wrongSubjectAndUnpublishedDefinitionsStayHidden() = runBlocking {
        withSeed { db, repo ->
            val dao = db.assessmentDao()
            val probes = listOf(
                AssessmentDefinitionEntity(id="synthetic_wrong_neet", title="Synthetic only", examType="NEET", subjectId="subj_math"),
                AssessmentDefinitionEntity(id="synthetic_wrong_jee", title="Synthetic only", examType="JEE_MAIN", subjectId="subj_bio"),
                AssessmentDefinitionEntity(id="synthetic_wrong_advanced", title="Synthetic only", examType="JEE_ADVANCED", subjectId="subj_phys"),
                AssessmentDefinitionEntity(id="synthetic_hidden_main", title="Synthetic only", examType="JEE_MAIN", subjectId="subj_math", isPublished=false)
            )
            // These are in-memory QA rows only. Never copied to an actual database.
            for (p in probes) dao.insertAssessment(p)
            val routes = listOf("NEET", "JEE_MAIN", "JEE_ADVANCED").flatMap { repo.getAssessmentsForExam(it) }
            assertTrue("Malformed exam/subject definitions and unpublished definitions are excluded",
                routes.none { row -> probes.any { it.id == row.id } })
            // Filtering is non-destructive, including malformed rows.
            for (p in probes) assertEquals(p, dao.getAssessmentById(p.id))
        }
    }
}
