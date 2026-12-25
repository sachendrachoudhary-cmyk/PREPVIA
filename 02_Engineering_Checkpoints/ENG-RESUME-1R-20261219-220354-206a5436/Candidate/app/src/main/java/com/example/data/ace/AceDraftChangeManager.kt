package com.example.data.ace

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.model.QuestionOptionEntity
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import org.json.JSONArray
import java.security.MessageDigest

/** Isolated staging only. Never mutates published or legacy content. */
internal class AceDraftChangeManager(private val db: AppDatabase) {
    init { require(db.openHelper.databaseName == null) }
    private fun sha(s: String) = MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it.toInt() and 255) }
    private fun norm(s: String) = s.trim().lowercase().replace(Regex("\\s+"), " ")
    private fun JSONObject.keysExactly(vararg names: String) { require(keys().asSequence().toSet() == names.toSet()) }
    private fun JSONObject.text(key: String): String = (get(key) as? String ?: throw IllegalArgumentException(key)).also { require(it.isNotBlank() && it.length <= 100_000) }
    private fun JSONObject.id(key: String) = text(key).also { require(it.matches(Regex("ace_[a-z0-9_]{1,160}"))) }
    data class Result(val skipped: Boolean, val revision: AcePackageRevision)
    suspend fun apply(raw: String, expectedSha: String): Result {
        require(raw.length <= 4_000_000 && sha(raw).equals(expectedSha, true))
        val p = JSONObject(raw)
        p.keysExactly("schemaVersion", "contentVersion", "status", "packageId", "changes")
        require(p.get("schemaVersion") == 3 && p.get("status") == "draft" && p.get("contentVersion") is Int)
        val version = p.getInt("contentVersion"); val id = p.id("packageId")
        val changes = p.getJSONArray("changes"); require(changes.length() in 1..200)
        return db.withTransaction {
            val dao = db.acePackageRevisionDao()
            val prior = requireNotNull(dao.latest(id)) { "Unknown package" }
            require(prior.status == "draft")
            if (prior.contentVersion == version) {
                require(prior.sha256 == sha(raw) && prior.schemaVersion == 3)
                return@withTransaction Result(true, prior)
            }
            require(version.toLong() == prior.contentVersion.toLong() + 1L)
            val journal = JSONArray(); val seen = mutableSetOf<String>()
            var notes = 0; var questions = 0
            for (i in 0 until changes.length()) {
                val c = changes.getJSONObject(i)
                val oldId = c.id("oldId"); require(seen.add(oldId))
                val reason = c.text("reason")
                val entry = JSONObject().put("operation", c.text("operation")).put("oldId", oldId).put("reason", reason)
                when (c.text("operation")) {
                    "revise_note" -> {
                        c.keysExactly("operation", "oldId", "newId", "reason", "note", "source", "sourceSha256")
                        val all = db.conceptContentDao().getAllContents().first()
                        val old = requireNotNull(all.find { it.id == oldId })
                        require(old.status == "draft" && old.conceptId.startsWith("ace_") && old.aiProvider == "AI-assisted draft; expert review pending")
                        require(db.conceptContentDao().getLatestContentForConceptSync(old.conceptId) == old)
                        val newId = c.id("newId"); require(all.none { it.id == newId } && old.version < Int.MAX_VALUE)
                        val sourceHash = c.text("sourceSha256"); require(sourceHash.matches(Regex("[0-9a-f]{64}")))
                        val note = c.text("note")
                        db.conceptContentDao().insertContent(old.copy(id = newId, version = old.version + 1,
                            explanationSimple = note, explanationStandard = note, sourceNotes = "${c.text("source")}; SHA256=$sourceHash",
                            approvedBy = null, approvedAt = null))
                        // Old draft remains as historical version; latest version query selects the new draft.
                        entry.put("newId", newId); notes++
                    }
                    "revise_question", "retire_question" -> {
                        val revise = c.text("operation") == "revise_question"
                        if (revise) c.keysExactly("operation", "oldId", "newId", "reason", "prompt", "options", "correct", "explanation")
                        else c.keysExactly("operation", "oldId", "reason")
                        val old = requireNotNull(db.questionDao().getQuestionByIdSync(oldId))
                        require(old.status == "draft" && old.conceptId.startsWith("ace_") && old.aiProvider == "AI-assisted draft; expert review pending")
                        if (revise) {
                            val newId = c.id("newId"); require(db.questionDao().getQuestionByIdSync(newId) == null)
                            val prompt = c.text("prompt"); val explanation = c.text("explanation")
                            require(db.questionDao().getAllQuestionsSync().none { it.id != oldId && norm(it.prompt) == norm(prompt) })
                            val a = c.getJSONArray("options"); require(a.length() == 4 && c.get("correct") is Int)
                            val correct = c.getInt("correct"); require(correct in 0..3)
                            val opts = (0..3).map { (a.get(it) as? String ?: throw IllegalArgumentException("Option must be text")).trim() }
                            require(opts.all { it.isNotBlank() && it.length <= 100_000 } && opts.map(::norm).toSet().size == 4)
                            db.questionDao().insertQuestionIfAbsent(old.copy(id = newId, prompt = prompt, explanation = explanation, verifiedAt = null))
                            val expectedOptions = opts.mapIndexed { j, s -> QuestionOptionEntity("${newId}_$j", newId, "ABCD"[j].toString(), s, j == correct) }
                            db.questionOptionDao().insertOptionsIfAbsent(expectedOptions)
                            require(db.questionOptionDao().getOptionsForQuestionSync(newId) == expectedOptions)
                            entry.put("newId", newId); questions++
                        }
                        // Do not delete or replace original question/options, preserving historical references.
                        db.questionDao().updateQuestionStatus(oldId, "rejected", null)
                    }
                    else -> throw IllegalArgumentException("Unsupported operation")
                }
                journal.put(entry)
            }
            val row = AcePackageRevision(id, version, 3, sha(raw), prior.contentVersion, "draft", System.currentTimeMillis(), 0, 0, notes, questions, journal.toString())
            dao.insert(row)
            Result(false, row)
        }
    }
}
