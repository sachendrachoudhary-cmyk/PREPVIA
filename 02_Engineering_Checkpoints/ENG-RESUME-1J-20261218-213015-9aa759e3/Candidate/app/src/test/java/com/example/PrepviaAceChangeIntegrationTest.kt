package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ace.*
import com.example.data.local.AppDatabase
import com.example.data.remote.GeminiClient
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import org.json.JSONArray
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.security.MessageDigest

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PrepviaAceChangeIntegrationTest {
    private fun sha(s: String) = MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it.toInt() and 255) }
    @Test fun correctionsAndRollback() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java).build()
        try {
            TeachingEngineRepository(db, GeminiClient()).initializeSeedDataIfNeeded()
            val raw = requireNotNull(javaClass.getResourceAsStream("/ace/bulk-draft-v2.json")).bufferedReader().use { it.readText() }
            AceVersionedDraftImporter(db).importDraft(raw, sha(raw))
            val manager = AceDraftChangeManager(db)
            val old = requireNotNull(db.questionDao().getQuestionByIdSync("ace_halo_q01"))
            val options = db.questionOptionDao().getOptionsForQuestionSync(old.id)
            val note = requireNotNull(db.conceptContentDao().getLatestContentForConceptSync(old.conceptId))
            val active = db.questionDao().getActiveQuestions().first().associateBy { it.id }
            val revision = JSONObject().put("operation", "revise_question").put("oldId", old.id).put("newId", "ace_halo_q01_r2").put("reason", "Synthetic correction test").put("prompt", "Classify the bromine-bearing carbon of 2-bromobutane.").put("options", JSONArray(options.map { it.text })).put("correct", 1).put("explanation", "The carbon has two carbon neighbours.")
            val noteChange = JSONObject().put("operation", "revise_note").put("oldId", note.id).put("newId", "ace_halo_note_r2").put("reason", "Synthetic revision test").put("note", note.explanationStandard + " Methyl halides are distinct from primary halides.").put("source", "Synthetic test reference").put("sourceSha256", "a".repeat(64))
            val retirement = JSONObject().put("operation", "retire_question").put("oldId", "ace_halo_q02").put("reason", "Synthetic retirement test")
            val p = JSONObject().put("schemaVersion", 3).put("contentVersion", 2).put("status", "draft").put("packageId", "ace_bulk_pilot").put("changes", JSONArray().put(revision).put(noteChange).put(retirement))
            suspend fun reject(s: String, digest: String = sha(s)) {
                val before = db.questionDao().getAllQuestionsSync().associateBy { it.id }
                val beforeOptions = db.questionOptionDao().getAllOptionsSync().associateBy { it.id }
                val beforeNotes = db.conceptContentDao().getAllContents().first().associateBy { it.id }
                val history = db.acePackageRevisionDao().history("ace_bulk_pilot")
                var failed = false
                try { manager.apply(s, digest) } catch (_: IllegalArgumentException) { failed = true }
                assertTrue(failed); assertEquals(before, db.questionDao().getAllQuestionsSync().associateBy { it.id }); assertEquals(beforeOptions, db.questionOptionDao().getAllOptionsSync().associateBy { it.id }); assertEquals(beforeNotes, db.conceptContentDao().getAllContents().first().associateBy { it.id }); assertEquals(history, db.acePackageRevisionDao().history("ace_bulk_pilot"))
            }
            val bad = JSONObject(p.toString()); bad.getJSONArray("changes").getJSONObject(2).put("oldId", "ace_missing")
            reject(bad.toString()); reject(p.toString(), "0".repeat(64)); reject(JSONObject(p.toString()).put("status", "published").toString()); reject(JSONObject(p.toString()).put("contentVersion", 3).toString())
            val s = p.toString(); val result = manager.apply(s, sha(s)); assertFalse(result.skipped)
            assertEquals(1, result.revision.notesAdded); assertEquals(1, result.revision.questionsAdded)
            assertEquals(3, JSONArray(result.revision.changeSummary).length())
            assertEquals(old.copy(status = "rejected", verifiedAt = null), db.questionDao().getQuestionByIdSync(old.id))
            assertEquals(options, db.questionOptionDao().getOptionsForQuestionSync(old.id))
            assertEquals("draft", db.questionDao().getQuestionByIdSync("ace_halo_q01_r2")?.status)
            assertEquals("rejected", db.questionDao().getQuestionByIdSync("ace_halo_q02")?.status)
            assertEquals(note, db.conceptContentDao().getAllContents().first().find { it.id == note.id })
            assertEquals(note.version + 1, db.conceptContentDao().getLatestContentForConceptSync(note.conceptId)?.version)
            assertEquals(active, db.questionDao().getActiveQuestions().first().associateBy { it.id })
            assertTrue(manager.apply(s, sha(s)).skipped); reject(s + " ")
            println("ACE_V05_CHANGE_PASS")
        } finally { db.close() }
    }
}
