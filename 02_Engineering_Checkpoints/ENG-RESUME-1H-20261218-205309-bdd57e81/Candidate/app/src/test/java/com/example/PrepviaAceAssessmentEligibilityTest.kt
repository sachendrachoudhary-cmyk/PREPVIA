package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.AssessmentSelectionMode
import com.example.data.repository.AceStudentMcqPool
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class PrepviaAceAssessmentEligibilityTest {
    @Test fun adaptiveAndGeneralSelectionExcludeInvalidQuestions() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java).build()
        try {
            val repo = TeachingEngineRepository(db); repo.initializeSeedDataIfNeeded()
            val q = AceStudentMcqPool.eligible(db).first()
            val options = db.questionOptionDao().getOptionsForQuestionSync(q.id)
            val candidates = db.questionDao().getQuestionsForConceptSync(q.conceptId)
            candidates.filter { it.id != q.id }.forEach { db.questionDao().updateQuestionStatus(it.id, "draft", null) }
            assertEquals(q.id, repo.adaptiveQuestionSelectionService.selectOptimalQuestion(q.conceptId, "synthetic-adaptive")?.question?.id)
            val selector = repo.assessmentQuestionSelectionService
            assertEquals(listOf(q.id), selector.selectQuestions(AssessmentSelectionMode.FIXED, subjectId="ALL", fixedQuestionIds=listOf(q.id, q.id), targetCount=2).map { it.id })
            db.questionOptionDao().insertOption(options.first().copy(text=""))
            assertNull(repo.adaptiveQuestionSelectionService.selectOptimalQuestion(q.conceptId, "synthetic-adaptive"))
            assertTrue(selector.selectQuestions(AssessmentSelectionMode.FIXED, subjectId="ALL", fixedQuestionIds=listOf(q.id), targetCount=1).isEmpty())
            db.questionOptionDao().insertOption(options.first())
            db.questionDao().updateQuestionStatus(q.id, "quarantined", null)
            assertNull(repo.adaptiveQuestionSelectionService.selectOptimalQuestion(q.conceptId, "synthetic-adaptive"))
            assertTrue(selector.selectQuestions(AssessmentSelectionMode.FIXED, subjectId="ALL", fixedQuestionIds=listOf(q.id), targetCount=1).isEmpty())
        } finally { db.close() }
    }
    @Test fun fullNeetQuotasAndShortageUseSameEligibleInventory() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java).build()
        try {
            val repo = TeachingEngineRepository(db); repo.initializeSeedDataIfNeeded(); repo.seedPhysicsBatch1OnDemand()
            val pools = AceStudentMcqPool.neet(db)
            val availability = repo.checkNeet720AssessmentAvailability()
            assertEquals(pools["subj_bio"].orEmpty().size, availability.availableBioCount)
            assertEquals(pools["subj_chem"].orEmpty().size, availability.availableChemCount)
            assertEquals(pools["subj_phys"].orEmpty().size, availability.availablePhysCount)
            assertTrue(availability.isFull180Available)
            val paper = repo.createNeet720Assessment(durationMinutes=180)
            val links = db.assessmentDao().getQuestionsForAssessment(paper.id)
            val subjectByQuestion = pools.flatMap { (subject, questions) -> questions.map { it.id to subject } }.toMap()
            assertEquals(180, links.map { it.questionId }.toSet().size)
            assertEquals(720, paper.maximumMarks)
            assertEquals(mapOf("subj_bio" to 90, "subj_chem" to 45, "subj_phys" to 45), links.groupingBy { requireNotNull(subjectByQuestion[it.questionId]) }.eachCount())
            val physics = pools.getValue("subj_phys")
            physics.drop(44).forEach { db.questionDao().updateQuestionStatus(it.id,"quarantined",null) }
            val reduced = repo.checkNeet720AssessmentAvailability()
            assertEquals(44, reduced.availablePhysCount)
            assertFalse(reduced.isFull180Available)
            val before = db.assessmentDao().getAllPublishedAssessmentsSync().map { it.id }.toSet()
            assertTrue(runCatching { repo.createNeet720Assessment(durationMinutes=180) }.isFailure)
            assertEquals(before, db.assessmentDao().getAllPublishedAssessmentsSync().map { it.id }.toSet())
            assertEquals(links, db.assessmentDao().getQuestionsForAssessment(paper.id))
        } finally { db.close() }
    }
}
