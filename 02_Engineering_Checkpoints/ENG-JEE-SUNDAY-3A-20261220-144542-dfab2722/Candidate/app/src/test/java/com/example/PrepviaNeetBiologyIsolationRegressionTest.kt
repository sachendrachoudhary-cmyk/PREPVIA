package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.repository.AceStudentMcqPool
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Red/green test against fresh disposable data; no external DB or network. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PrepviaNeetBiologyIsolationRegressionTest {
    private suspend fun withSeed(block: suspend (AppDatabase, TeachingEngineRepository) -> Unit) {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java)
            .allowMainThreadQueries().build()
        try { val repo = TeachingEngineRepository(db); repo.initializeSeedDataIfNeeded(); block(db, repo) }
        finally { db.close() }
    }

    @Test fun canonicalBiologyCurriculumExcludesOtherSubjects() = runBlocking {
        withSeed { db, repo ->
            val chapters = db.chapterDao().getAllChaptersSync().filter { it.subjectId == "subj_bio" }.map { it.id }.toSet()
            val expected = db.conceptDao().getAllConceptsSync().count { it.chapterId in chapters }
            assertEquals("Known current Biology seed count", 149, expected)
            val r = repo.unifiedLearningPriorityService.computeBiologyReadiness("isolated-empty")
            assertEquals(expected, r.totalConcepts)
            assertEquals(0, r.projectedMarks)
            assertFalse(r.isDataSufficient)
        }
    }

    @Test fun jeeOnlyActivityCannotRaiseNeetBiologyReadiness() = runBlocking {
        withSeed { db, repo ->
            val chapterSubjects = db.chapterDao().getAllChaptersSync().associate { it.id to it.subjectId }
            val conceptSubjects = db.conceptDao().getAllConceptsSync().associate { it.id to chapterSubjects[it.chapterId] }
            val questions = AceStudentMcqPool.eligible(db)
            val unified = repo.unifiedLearningPriorityService
            for (subject in listOf("subj_jee_phys", "subj_jee_chem", "subj_math", "subj_phys", "subj_chem", "subj_bio")) {
                val learner = "isolation-$subject"
                val sample = questions.filter { conceptSubjects[it.conceptId] == subject }.sortedBy { it.id }.take(6)
                assertEquals("Synthetic sample for $subject", 6, sample.size)
                for (q in sample) {
                    val correct = db.questionOptionDao().getOptionsForQuestionSync(q.id).single { it.isCorrect }
                    db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = learner, questionId = q.id,
                        conceptId = q.conceptId, selectedOptionId = correct.id, isCorrect = true))
                }
                if (subject != "subj_bio") {
                    // Deliberately add non-Biology mastery metadata to test the same boundary.
                    db.learnerConceptStateDao().insertOrUpdateState(LearnerConceptStateEntity(
                        studentId = learner, conceptId = sample.first().conceptId, masteryScore = 100.0, learningAttempts = 6, state = "MASTERED"))
                }
                val r = unified.computeBiologyReadiness(learner)
                if (subject == "subj_bio") {
                    assertEquals(100.0, r.recentAccuracyPct, 0.0)
                    assertTrue(r.projectedMarks > 0)
                    assertTrue(r.isDataSufficient)
                } else {
                    assertEquals("Non-Biology marks from $subject", 0, r.projectedMarks)
                    assertEquals(0.0, r.recentAccuracyPct, 0.0)
                    assertEquals(0, r.masteredConcepts)
                    assertFalse(r.isDataSufficient)
                }
            }
            assertEquals(0, unified.computeBiologyReadiness("independent-unattempted-learner").projectedMarks)
        }
    }

    @Test fun biologyResultRequiresExactSubjectAndNeetExam() = runBlocking {
        withSeed { db, repo ->
            val dao = db.assessmentDao()
            suspend fun result(learner: String, exam: String, subject: String) {
                val id = "isolation-paper-$learner"
                val sessionId = "isolation-session-$learner"
                // Explicitly unpublished, synthetic metadata only, never shown as a test.
                dao.insertAssessment(AssessmentDefinitionEntity(id = id, title = "Synthetic result probe",
                    subjectId = subject, examType = exam, isPublished = false))
                dao.insertSession(AssessmentSessionEntity(id = sessionId, assessmentId = id, studentId = learner,
                    status = AssessmentStatus.SUBMITTED.name))
                dao.insertResult(AssessmentResultEntity(id = "result-$learner", assessmentId = id,
                    sessionId = sessionId, studentId = learner, assessmentTitle = "Synthetic result probe",
                    subjectId = subject, examType = exam, percentage = 100.0))
            }
            result("jee-result", "JEE_MAIN", "BIOLOGY")
            result("ambiguous-result", "NEET", "not_bio")
            result("neet-result", "NEET", "subj_bio")
            val unified = repo.unifiedLearningPriorityService
            for (id in listOf("jee-result", "ambiguous-result")) {
                val r = unified.computeBiologyReadiness(id)
                assertEquals(0, r.testsCompleted)
                assertFalse(r.isDataSufficient)
            }
            val valid = unified.computeBiologyReadiness("neet-result")
            assertEquals(1, valid.testsCompleted)
            assertEquals(100.0, valid.avgAssessmentPct, 0.0)
            assertTrue(valid.isDataSufficient)
        }
    }
}
