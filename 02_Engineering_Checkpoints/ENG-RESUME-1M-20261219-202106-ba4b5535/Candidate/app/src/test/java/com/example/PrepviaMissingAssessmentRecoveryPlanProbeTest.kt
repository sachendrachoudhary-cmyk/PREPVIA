package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.repository.AceStudentMcqPool
import com.example.data.repository.TeachingEngineRepository
import com.example.data.seed.AssessmentSeedData
import com.example.data.seed.ChemistryBatch1SeedData
import com.example.data.seed.ChemistryBatch2SeedData
import com.example.data.seed.ChemistryBatch3SeedData
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Read-only recovery planning on a fresh disposable seed. Counts are upper bounds, not approval. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PrepviaMissingAssessmentRecoveryPlanProbeTest {
    @Test fun planMissingLegacyDefinitionsWithoutActivation() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java)
            .allowMainThreadQueries().build()
        try {
            val repo = TeachingEngineRepository(db)
            repo.initializeSeedDataIfNeeded()
            val dao = db.assessmentDao()
            val before = dao.getAllPublishedAssessmentsSync().map { it.id }.toSet()
            val chapters = repo.getChaptersForExam("NEET").associateBy { it.id }
            val concepts = repo.getConceptsForExam("NEET").associateBy { it.id }
            val eligibleIds = AceStudentMcqPool.eligible(db).map { it.id }.toSet()
            val questions = repo.getQuestionsForExam("NEET").filter { it.id in eligibleIds }
            val defaults = AssessmentSeedData.getDefaultAssessments() + ChemistryBatch1SeedData.getDefaultAssessments() +
                ChemistryBatch2SeedData.getDefaultAssessments() + ChemistryBatch3SeedData.getDefaultAssessments()
            assertEquals(31, defaults.size)
            val existence = defaults.associate { it.id to (dao.getAssessmentById(it.id) != null) }
            for (d in defaults.sortedBy { it.id }) {
                val subject = if (d.subjectId == "BIOLOGY") "subj_bio" else d.subjectId
                val scoped = questions.filter { q ->
                    val c = concepts[q.conceptId]
                    c != null && chapters[c.chapterId]?.subjectId == subject &&
                        (d.chapterId == null || c.chapterId == d.chapterId) &&
                        (d.conceptId == null || c.id == d.conceptId)
                }
                val reason = when {
                    existence[d.id] == true -> "EXISTS_PRESERVE"
                    d.chapterId != null && d.chapterId !in chapters -> "HOLD_CHAPTER_OUTSIDE_CURRENT_ROUTE"
                    d.selectionMode == "PYQ" -> "HOLD_INDEPENDENT_PYQ_PROVENANCE"
                    d.selectionMode == "MISTAKE_BASED" || d.selectionMode == "ADAPTIVE" -> "HOLD_PERSONALIZED_MODE"
                    scoped.size < d.questionCount -> "HOLD_INSUFFICIENT_POOL"
                    else -> "CANDIDATE_CAPACITY_ONLY_REVIEW_REQUIRED"
                }
                println("PREPVIA_SCOPE|recovery.${d.id}|subject=${d.subjectId},mode=${d.selectionMode},requested=${d.questionCount},upperBound=${scoped.size},disposition=$reason,activated=false")
            }
            assertEquals(before, dao.getAllPublishedAssessmentsSync().map { it.id }.toSet())
            assertEquals(existence, defaults.associate { it.id to (dao.getAssessmentById(it.id) != null) })
            println("PREPVIA_SCOPE|recovery.complete|YES")
        } finally { db.close() }
    }
}
