package com.example.data.ace

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.model.*
import kotlinx.coroutines.flow.first
import org.json.JSONObject

/** Reusable draft-only v1 staging importer. Not wired to any student database or startup. */
internal class AceDraftImporter(private val db: AppDatabase) {
    init {
        require(db.openHelper.databaseName == null) { "ACE draft staging requires an in-memory database" }
    }
    private fun normalized(value: String) = value.trim().lowercase().replace(Regex("\\s+"), " ")
    suspend fun importDraft(raw: String) {
        require(raw.length <= 1_000_000) { "Package exceeds staging limit" }
        val p = JSONObject(raw)
        require(p.keys().asSequence().toSet() == setOf("schemaVersion", "contentVersion", "status", "source", "sourceSha256", "subjectId", "chapterId", "chapter", "conceptId", "concept", "note", "questions"))
        require(p.get("schemaVersion") is Int && p.get("contentVersion") is Int)
        require(p.getInt("schemaVersion") == 1 && p.getInt("contentVersion") == 1)
        require(p.getString("status") == "draft")
        val source = p.getString("source").also { require(it.isNotBlank()) }
        val hash = p.getString("sourceSha256").also { require(it.matches(Regex("[0-9a-f]{64}"))) }
        fun id(key: String) = p.getString(key).also { require(it.matches(Regex("ace_[a-z0-9_]+"))) }
        val chapterId = id("chapterId")
        val conceptId = id("conceptId")
        val subject = p.getString("subjectId")
        require(subject in setOf("subj_chem", "subj_bio", "subj_phys", "subj_jee_chem", "subj_jee_phys", "subj_math"))
        require(p.getString("chapter").isNotBlank() && p.getString("concept").isNotBlank())
        val chapter = ChapterEntity(chapterId, subject, p.getString("chapter"), "Class XII")
        val concept = ConceptEntity(conceptId, chapterId, p.getString("concept"), conceptId)
        val note = p.getString("note").also { require(it.isNotBlank()) }
        val content = ConceptContentEntity(id = "${conceptId}_v1", conceptId = conceptId,
            explanationSimple = note, explanationStandard = note, explanationAdvanced = "Not yet developed",
            analogy = "", sourceNotes = "$source; SHA256=$hash", sourceTier = 3, status = "draft",
            aiProvider = "AI-assisted draft; expert review pending", generatedAt = 0L)
        val qs = p.getJSONArray("questions")
        require(qs.length() in 1..500)
        val questions = (0 until qs.length()).map { i ->
            val q = qs.getJSONObject(i)
            require(q.keys().asSequence().toSet() == setOf("id", "prompt", "options", "correct", "explanation"))
            require(q.get("correct") is Int)
            val qid = q.getString("id").also { require(it.matches(Regex("ace_[a-z0-9_]+"))) }
            val prompt = q.getString("prompt").also { require(it.isNotBlank()) }
            val explanation = q.getString("explanation").also { require(it.isNotBlank()) }
            val a = q.getJSONArray("options")
            require(a.length() == 4)
            val options = (0..3).map { a.getString(it).trim() }
            require(options.all { it.isNotBlank() } && options.map { it.lowercase() }.toSet().size == 4)
            val correct = q.getInt("correct")
            require(correct in 0..3)
            QuestionEntity(id = qid, conceptId = conceptId, prompt = prompt, explanation = explanation,
                status = "draft", aiProvider = "AI-assisted draft; expert review pending", generatedAt = 0L) to
                options.mapIndexed { j, text -> QuestionOptionEntity("${qid}_$j", qid, "ABCD"[j].toString(), text, j == correct) }
        }
        require(questions.map { it.first.id }.toSet().size == questions.size)
        require(questions.map { normalized(it.first.prompt) }.toSet().size == questions.size)
        db.withTransaction {
            require(db.subjectDao().getAllSubjects().first().any { it.id == subject })
            val chapters = db.chapterDao().getAllChaptersSync()
            val oldChapter = chapters.find { it.id == chapterId }
            require(oldChapter == null || oldChapter == chapter)
            require(chapters.none { it.id != chapterId && it.subjectId == subject && it.name.equals(chapter.name, true) })
            db.chapterDao().insertChapters(listOf(chapter))
            val oldConcept = db.conceptDao().getConceptById(conceptId)
            require(oldConcept == null || oldConcept == concept)
            db.conceptDao().insertConcept(concept)
            val allContents = db.conceptContentDao().getAllContents().first()
            require(allContents.none { it.id == content.id && it.conceptId != conceptId })
            val oldContent = db.conceptContentDao().getLatestContentForConceptSync(conceptId)
            // An additive import must match the current draft's entire payload and provenance.
            // Only the revision identity may differ; never overwrite an existing note.
            require(oldContent == null || oldContent.copy(id = content.id, version = content.version) == content) {
                "Incoming note or provenance does not match the latest draft revision"
            }
            if (oldContent == null) db.conceptContentDao().insertContent(content)
            questions.forEach { (q, options) ->
                val old = db.questionDao().getQuestionByIdSync(q.id)
                require(db.questionDao().getQuestionsForConceptSync(conceptId).none {
                    it.id != q.id && normalized(it.prompt) == normalized(q.prompt)
                })
                require(old == null || old == q)
                if (old == null) {
                    db.questionDao().insertQuestionIfAbsent(q)
                    db.questionOptionDao().insertOptionsIfAbsent(options)
                }
                require(db.questionOptionDao().getOptionsForQuestionSync(q.id) == options)
            }
        }
    }

}
