package com.example.data.ace

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import java.security.MessageDigest

/** v2 envelope over the accepted v1 concept importer. In-memory staging only. */
internal class AceBulkDraftImporter(private val db: AppDatabase) {
    private val single = AceDraftImporter(db)
    data class Report(val chaptersAdded: Int, val conceptsAdded: Int, val notesAdded: Int,
        val questionsAdded: Int, val questionsUnchanged: Int, val dryRun: Boolean)
    private class Preview(val report: Report) : RuntimeException("Rollback dry run")
    private fun norm(s: String) = s.trim().lowercase().replace(Regex("\\s+"), " ")
    suspend fun importDraft(raw: String, expectedSha256: String, dryRun: Boolean = false): Report {
        require(raw.length <= 4_000_000)
        val actual = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it.toInt() and 255) }
        require(actual.equals(expectedSha256, true)) { "Package digest mismatch" }
        val p = JSONObject(raw)
        require(p.keys().asSequence().toSet() == setOf("schemaVersion", "contentVersion", "status", "packageId", "units"))
        require(p.get("schemaVersion") == 2 && p.get("contentVersion") == 1 && p.getString("status") == "draft")
        require(p.getString("packageId").matches(Regex("ace_[a-z0-9_]+")))
        val a = p.getJSONArray("units")
        require(a.length() in 1..200)
        val units = (0 until a.length()).map { a.getJSONObject(it) }
        require(units.map { it.getString("conceptId") }.toSet().size == units.size)
        val ids = mutableSetOf<String>()
        val prompts = mutableSetOf<String>()
        for (u in units) {
            val qs = u.getJSONArray("questions")
            for (i in 0 until qs.length()) {
                val q = qs.getJSONObject(i)
                require(ids.add(q.getString("id"))) { "Duplicate package question ID" }
                require(prompts.add(norm(q.getString("prompt")))) { "Duplicate package prompt" }
            }
        }
        require(ids.size <= 5000)
        return try {
            db.withTransaction {
                val chapters = db.chapterDao().getAllChaptersSync().size
                val concepts = db.conceptDao().getAllConceptsSync().size
                val notes = db.conceptContentDao().getAllContents().first().size
                val existing = db.questionDao().getAllQuestionsSync()
                val byPrompt = existing.groupBy { norm(it.prompt) }
                for (u in units) {
                    val qs = u.getJSONArray("questions")
                    for (i in 0 until qs.length()) {
                        val q = qs.getJSONObject(i)
                        require(byPrompt[norm(q.getString("prompt"))].orEmpty().none { it.id != q.getString("id") }) {
                            "Prompt already exists under another question ID"
                        }
                    }
                    single.importDraft(u.toString())
                }
                val added = db.questionDao().getAllQuestionsSync().size - existing.size
                val result = Report(db.chapterDao().getAllChaptersSync().size - chapters,
                    db.conceptDao().getAllConceptsSync().size - concepts,
                    db.conceptContentDao().getAllContents().first().size - notes,
                    added, ids.size - added, dryRun)
                if (dryRun) throw Preview(result)
                result
            }
        } catch (preview: Preview) { preview.report }
    }
}
