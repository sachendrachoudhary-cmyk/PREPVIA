package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.remote.GeminiClient
import com.example.data.repository.TeachingEngineRepository
import com.example.data.model.QuestionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.text.Normalizer
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PrepviaRuntimeAcademicInventoryTest {
    private fun emit(vararg fields: Any?) {
        println(fields.joinToString("\t") { (it?.toString() ?: "").replace(Regex("[\\t\\r\\n]+"), " ") })
    }
    private fun key(s: String): String = Normalizer.normalize(s, Normalizer.Form.NFC)
        .trim().replace(Regex("\\s+"), " ")
    @Test
    fun inventory() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries().build()
        try {
            val repo = TeachingEngineRepository(db, GeminiClient())
            repo.initializeSeedDataIfNeeded()
            val courses = db.courseDao().getAllCourses().first()
            val subjects = db.subjectDao().getAllSubjects().first()
            val chapters = db.chapterDao().getAllChaptersSync()
            val concepts = db.conceptDao().getAllConceptsSync()
            val notes = db.conceptContentDao().getAllContents().first()
            val questions = db.questionDao().getAllQuestionsSync()
            val options = db.questionOptionDao().getAllOptionsSync()
            val byConcept = questions.groupBy { it.conceptId }
            val noteByConcept = notes.groupBy { it.conceptId }
            val byQuestion = options.groupBy { it.questionId }
            val byChapter = concepts.groupBy { it.chapterId }
            val bySubject = chapters.groupBy { it.subjectId }
            fun published(q: QuestionEntity) = q.status.equals("published", true)
            fun verified(q: QuestionEntity) = q.status.equals("verified", true)
            fun fourChoice(q: QuestionEntity): Boolean {
                val opts = byQuestion[q.id].orEmpty()
                return opts.size == 4 && opts.map { it.label }.toSet().size == 4 &&
                    opts.all { it.text.isNotBlank() } && opts.map { key(it.text) }.toSet().size == 4 &&
                    opts.count { it.isCorrect } == 1 && q.prompt.isNotBlank() && q.explanation.isNotBlank()
            }
            fun practiceCandidates(qs: List<QuestionEntity>) = qs.filter {
                published(it) && it.id != "q_phys_num_spec_01" && it.questionType.lowercase(Locale.ROOT) in setOf("mcq", "pyq") && fourChoice(it)
            }.distinctBy { key(it.prompt) }.size
            emit("AUDIT_BEGIN", "fresh_in_memory", "normal_repository_initialization")
            emit("TOTAL", courses.size, subjects.size, chapters.size, concepts.size, notes.size, questions.size, options.size)
            emit("SUBJECT_HEADER", "course_id", "course", "subject_id", "subject", "chapters", "concepts", "published_note_concepts", "questions", "published", "verified", "concepts_below_10_four_choice_candidates")
            for (course in courses.sortedBy { it.id }) {
                emit("COURSE", course.id, course.name)
                for (subject in subjects.filter { it.courseId == course.id }.sortedBy { it.id }) {
                    val chs = bySubject[subject.id].orEmpty()
                    val cs = chs.flatMap { byChapter[it.id].orEmpty() }
                    val qs = cs.flatMap { byConcept[it.id].orEmpty() }
                    emit("SUBJECT", course.id, course.name, subject.id, subject.name, chs.size, cs.size,
                        cs.count { c -> noteByConcept[c.id].orEmpty().any { it.status.equals("published", true) } },
                        qs.size, qs.count(::published), qs.count(::verified), cs.count { practiceCandidates(byConcept[it.id].orEmpty()) < 10 })
                    emit("SUBJECT_STATUS", subject.id, qs.groupingBy { it.status }.eachCount().toSortedMap())
                    emit("SUBJECT_TYPE", subject.id, qs.groupingBy { it.questionType }.eachCount().toSortedMap())
                    emit("SUBJECT_DIFFICULTY", subject.id, qs.groupingBy { it.difficulty }.eachCount().toSortedMap())
                }
            }
            emit("CHAPTER_HEADER", "subject_id", "chapter_id", "class", "chapter", "concepts", "questions", "published", "verified", "published_note_concepts", "sum_concept_four_choice_candidates")
            emit("CONCEPT_HEADER", "chapter_id", "concept_id", "concept", "note_versions", "published_notes", "questions", "published", "verified", "four_choice_candidates", "missing_explanations", "published_numerical_type")
            for (ch in chapters.sortedBy { it.id }) {
                val cs = byChapter[ch.id].orEmpty()
                val qs = cs.flatMap { byConcept[it.id].orEmpty() }
                emit("CHAPTER", ch.subjectId, ch.id, ch.levelLabel, ch.name, cs.size, qs.size, qs.count(::published), qs.count(::verified),
                    cs.count { c -> noteByConcept[c.id].orEmpty().any { it.status.equals("published", true) } },
                    cs.sumOf { practiceCandidates(byConcept[it.id].orEmpty()) })
                for (c in cs.sortedBy { it.id }) {
                    val n = noteByConcept[c.id].orEmpty()
                    val q = byConcept[c.id].orEmpty()
                    emit("CONCEPT", ch.id, c.id, c.name, n.size, n.count { it.status.equals("published", true) }, q.size,
                        q.count(::published), q.count(::verified), practiceCandidates(q), q.count { it.explanation.isBlank() },
                        q.count { published(it) && it.questionType.equals("numerical", true) })
                }
            }
            for (q in questions.sortedBy { it.id }) {
                if (q.prompt.isBlank() || q.explanation.isBlank() || (q.questionType.equals("mcq", true) && !fourChoice(q))) {
                    emit("QUESTION_STRUCTURE_FLAG", q.id, q.conceptId, q.status, q.questionType, byQuestion[q.id].orEmpty().size,
                        byQuestion[q.id].orEmpty().count { it.isCorrect }, q.prompt.isBlank(), q.explanation.isBlank())
                }
            }
            for (group in questions.filter { it.prompt.isNotBlank() }.groupBy { key(it.prompt) }.values.filter { it.size > 1 }) {
                emit("DUPLICATE_PROMPT_CANDIDATE", group.map { it.id }.sorted().joinToString(","), group.map { it.conceptId }.distinct().sorted().joinToString(","))
            }
            fun orphans(kind: String, ids: List<String>) { emit("ORPHAN", kind, ids.size, ids.sorted().joinToString(",")) }
            val courseIds = courses.map { it.id }.toSet(); val subjectIds = subjects.map { it.id }.toSet()
            val chapterIds = chapters.map { it.id }.toSet(); val conceptIds = concepts.map { it.id }.toSet()
            val questionIds = questions.map { it.id }.toSet()
            orphans("subject_course", subjects.filter { it.courseId !in courseIds }.map { it.id })
            orphans("chapter_subject", chapters.filter { it.subjectId !in subjectIds }.map { it.id })
            orphans("concept_chapter", concepts.filter { it.chapterId !in chapterIds }.map { it.id })
            orphans("note_concept", notes.filter { it.conceptId !in conceptIds }.map { it.id })
            orphans("question_concept", questions.filter { it.conceptId !in conceptIds }.map { it.id })
            orphans("option_question", options.filter { it.questionId !in questionIds }.map { it.id })
            emit("AUDIT_END", "COMPLETED")
        } finally { db.close() }
    }
}
