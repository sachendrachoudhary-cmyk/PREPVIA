package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.LearnerAttemptEntity
import com.example.data.repository.AceStudentMcqPool
import com.example.data.repository.TeachingEngineRepository
import com.example.data.seed.AssessmentSeedData
import com.example.data.seed.ChemistryBatch1SeedData
import com.example.data.seed.ChemistryBatch2SeedData
import com.example.data.seed.ChemistryBatch3SeedData
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Observational diagnostics only. A passing probe does not certify academic or engineering eligibility. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PrepviaEngineeringScopeProbeTest {
    private fun emit(key: String, value: Any) {
        println("PREPVIA_SCOPE|${key}|${value}")
    }

    @Test fun freshSyntheticScopeAndReadinessObservation() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        try {
            val repo = TeachingEngineRepository(db)
            repo.initializeSeedDataIfNeeded()
            val unified = repo.unifiedLearningPriorityService
            val chapters = db.chapterDao().getAllChaptersSync()
            val concepts = db.conceptDao().getAllConceptsSync()
            val allQuestions = db.questionDao().getAllQuestionsSync()
            val eligible = AceStudentMcqPool.eligible(db)
            val published = db.questionDao().getEligiblePublishedQuestionsSync()
            val subjectByChapter = chapters.associate { it.id to it.subjectId }
            val chapterByConcept = concepts.associate { it.id to it.chapterId }
            fun subject(conceptId: String): String = chapterByConcept[conceptId]?.let(subjectByChapter::get) ?: "UNRESOLVED"
            val publishedAssessments = db.assessmentDao().getAllPublishedAssessmentsSync()
            val expectedDefaults = AssessmentSeedData.getDefaultAssessments() +
                ChemistryBatch1SeedData.getDefaultAssessments() +
                ChemistryBatch2SeedData.getDefaultAssessments() +
                ChemistryBatch3SeedData.getDefaultAssessments()
            emit("inventory.total", "chapters=${chapters.size},concepts=${concepts.size},rawQuestions=${allQuestions.size},published=${published.size},completeEligible=${eligible.size}")
            for (s in (chapters.map { it.subjectId }.toSet() + "UNRESOLVED").sorted()) {
                emit("inventory.$s", "chapters=${chapters.count { it.subjectId == s }},concepts=${concepts.count { subject(it.id) == s }},raw=${allQuestions.count { subject(it.conceptId) == s }},eligible=${eligible.count { subject(it.conceptId) == s }},assessments=${publishedAssessments.count { it.subjectId == s }}")
            }
            emit("seed.defaults.expected", expectedDefaults.size)
            for (d in expectedDefaults.sortedBy { it.id }) {
                val actual = db.assessmentDao().getAssessmentById(d.id)
                val links = if (actual != null) db.assessmentDao().getQuestionsForAssessment(d.id) else emptyList()
                emit("seed.default.${d.id}", "subject=${d.subjectId},exists=${actual != null},published=${actual?.isPublished ?: false},expectedCount=${d.questionCount},actualCount=${actual?.questionCount ?: -1},links=${links.size},eligibleLinks=${links.count { l -> eligible.any { it.id == l.questionId } }}")
            }
            for (exam in listOf("NEET", "JEE_MAIN", "JEE_ADVANCED")) {
                val ec = repo.getChaptersForExam(exam)
                val eq = repo.getQuestionsForExam(exam)
                val ea = repo.getAssessmentsForExam(exam)
                emit("exam.$exam", "chapters=${ec.size},concepts=${repo.getConceptsForExam(exam).size},questions=${eq.size},assessments=${ea.size}")
                emit("exam.$exam.questionSubjects", eq.groupingBy { subject(it.conceptId) }.eachCount().toSortedMap())
                emit("exam.$exam.assessmentExamTypes", ea.groupingBy { it.examType }.eachCount().toSortedMap())
            }
            val physChapters = unified.computePhysicsChapterReadinessList("scope-probe-empty")
            val neetPhysChapters = repo.getChaptersForExam("NEET").filter { it.subjectId == "subj_phys" }.map { it.id }.toSet()
            emit("readiness.physics.chapterIds", physChapters.map { it.chapterId }.sorted().joinToString(","))
            emit("readiness.physics.extraChapterIds", (physChapters.map { it.chapterId }.toSet() - neetPhysChapters).sorted().joinToString(",").ifEmpty { "NONE" })
            emit("readiness.physics.missingChapterIds", (neetPhysChapters - physChapters.map { it.chapterId }.toSet()).sorted().joinToString(",").ifEmpty { "NONE" })
            val pyqs = db.pyqMappingDao().getAllMappingsSync().filter { subject(it.conceptId) == "subj_phys" }
            emit("neet.physics.pyqRows", "rows=${pyqs.size},distinctMappedQuestions=${pyqs.map { it.questionId }.toSet().size},claimedVerified=${pyqs.count { it.isVerified }},eligibleMappedQuestions=${pyqs.map { it.questionId }.toSet().count { id -> eligible.any { it.id == id } }}")
            for ((name, predicate) in listOf(
                "bio" to { q: com.example.data.model.QuestionEntity -> unified.isBiologyQuestion(q) },
                "chem" to { q: com.example.data.model.QuestionEntity -> unified.isChemistryQuestion(q) },
                "phys" to { q: com.example.data.model.QuestionEntity -> unified.isPhysicsQuestion(q) }
            )) {
                val qs = allQuestions.filter(predicate)
                emit("legacyClassifier.$name.bySubject", qs.groupingBy { subject(it.conceptId) }.eachCount().toSortedMap())
                emit("legacyClassifier.$name.first", qs.firstOrNull()?.let { "${it.id},${subject(it.conceptId)}" } ?: "NONE")
            }
            suspend fun measure(label: String, learner: String) {
                for (r in listOf(unified.computeBiologyReadiness(learner), unified.computeChemistryReadiness(learner), unified.computePhysicsReadiness(learner))) {
                    emit("readiness.$label.${r.subjectType}", "concepts=${r.totalConcepts},marks=${r.projectedMarks},accuracy=${r.recentAccuracyPct},sufficient=${r.isDataSufficient},confidence=${r.confidenceState}")
                }
                emit("readiness.$label.combined540", unified.computeCombinedReadiness(learner).combinedProjectedMarks)
            }
            measure("empty", "scope-probe-empty")
            for (s in listOf("subj_bio","subj_chem","subj_phys","subj_jee_chem","subj_jee_phys","subj_math")) {
                val sample = eligible.filter { subject(it.conceptId) == s }.sortedBy { it.id }.take(6)
                assertTrue("Expected seeded question probe candidates for $s", sample.isNotEmpty())
                val learner = "scope-probe-$s"
                for (q in sample) {
                    val correct = db.questionOptionDao().getOptionsForQuestionSync(q.id).single { it.isCorrect }
                    db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = learner, questionId = q.id,
                        conceptId = q.conceptId, selectedOptionId = correct.id, isCorrect = true))
                }
                emit("attempts.$s", sample.size)
                measure(s, learner)
            }
            emit("probe.complete", "YES")
        } finally { db.close() }
    }
}
