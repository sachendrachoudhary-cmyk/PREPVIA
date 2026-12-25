package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ace.*
import com.example.data.local.AppDatabase
import com.example.data.local.DatabaseMigrations
import com.example.data.model.LearnerProfileEntity
import com.example.data.remote.GeminiClient
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.json.JSONArray
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.security.MessageDigest

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PrepviaAceVersionIntegrationTest {
    private fun sha(raw: String) = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it.toInt() and 255) }
    @Test fun versionSafety() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java).build()
        try {
            TeachingEngineRepository(db, GeminiClient()).initializeSeedDataIfNeeded()
            val importer = AceVersionedDraftImporter(db)
            val raw = requireNotNull(javaClass.getResourceAsStream("/ace/bulk-draft-v2.json")).bufferedReader().use { it.readText() }
            val id = JSONObject(raw).getString("packageId")
            val dao = db.acePackageRevisionDao()
            val first = importer.importDraft(raw, sha(raw))
            assertFalse(first.skipped); assertEquals(5, first.revision.questionsAdded)
            assertTrue(importer.importDraft(raw, sha(raw)).skipped)
            suspend fun reject(s: String, digest: String = sha(s)) {
                val before = dao.history(id)
                val questions = db.questionDao().getAllQuestionsSync().associateBy { it.id }
                val chapters = db.chapterDao().getAllChaptersSync().associateBy { it.id }
                val concepts = db.conceptDao().getAllConceptsSync().associateBy { it.id }
                var failed = false
                try { importer.importDraft(s, digest) } catch (_: IllegalArgumentException) { failed = true }
                assertTrue("Expected rejection", failed)
                assertEquals(before, dao.history(id)); assertEquals(questions, db.questionDao().getAllQuestionsSync().associateBy { it.id })
                assertEquals(chapters, db.chapterDao().getAllChaptersSync().associateBy { it.id }); assertEquals(concepts, db.conceptDao().getAllConceptsSync().associateBy { it.id })
            }
            reject(raw + " "); reject(raw, "0".repeat(64))
            reject(JSONObject(raw).put("contentVersion", 3).toString())
            reject(JSONObject(raw).put("contentVersion", 2).put("status", "published").toString())
            val expansion = JSONObject(raw).put("contentVersion", 2)
            val unit = expansion.getJSONArray("units").getJSONObject(0)
            val q = JSONObject(unit.getJSONArray("questions").getJSONObject(0).toString()).put("id", "ace_v05_extra").put("prompt", "Classify 1-bromobutane by the carbon bonded to bromine.")
            unit.put("questions", JSONArray().put(q)); expansion.put("units", JSONArray().put(unit))
            val bad = JSONObject(expansion.toString())
            bad.getJSONArray("units").getJSONObject(0).getJSONArray("questions").getJSONObject(0).put("correct", 9)
            reject(bad.toString())
            val next = expansion.toString()
            val second = importer.importDraft(next, sha(next))
            assertEquals(1, second.revision.questionsAdded); assertEquals(1, second.revision.previousVersion)
            assertEquals(listOf(1,2), dao.history(id).map { it.contentVersion })
            assertTrue(importer.importDraft(next, sha(next)).skipped)
            reject(raw)
            println("ACE_V05_VERSION_PASS")
        } finally { db.close() }
    }
    @Test fun actualV10MigrationAndRegistryReopen() = runBlocking {
        val fixture = File(requireNotNull(System.getenv("ACE_V10_FIXTURE")))
        check(fixture.isFile)
        val copy = File.createTempFile("ace_v11_", ".db")
        fixture.copyTo(copy, overwrite = true)
        val old = SQLiteDatabase.openDatabase(copy.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
        val count = try {
            assertEquals(10, old.version)
            old.rawQuery("SELECT COUNT(*) FROM questions", null).use { it.moveToFirst(); it.getInt(0) }
        } finally { old.close() }
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        fun open() = Room.databaseBuilder(ctx, AppDatabase::class.java, copy.absolutePath).addMigrations(*DatabaseMigrations.ALL_MIGRATIONS).build()
        val record = AcePackageRevision("ace_registry_test", 1, 2, "a".repeat(64), null, "draft", 123L, 0,0,0,0,"Synthetic registry probe")
        try {
            val db = open()
            try {
                assertEquals(15, db.openHelper.writableDatabase.version)
                assertEquals(count, db.questionDao().getAllQuestionsSync().size)
                assertEquals(LearnerProfileEntity(id="ace_v10_fixture", createdAt=123L), db.learnerProfileDao().getProfileSync("ace_v10_fixture"))
                assertNull(db.acePackageRevisionDao().latest(record.packageId))
                db.acePackageRevisionDao().insert(record)
            } finally { db.close() }
            val reopened = open()
            try {
                assertEquals(record, reopened.acePackageRevisionDao().latest(record.packageId))
                assertEquals(count, reopened.questionDao().getAllQuestionsSync().size)
                assertNotNull(reopened.learnerProfileDao().getProfileSync("ace_v10_fixture"))
                var rejected = false
                try { AceVersionedDraftImporter(reopened) } catch (_: IllegalArgumentException) { rejected = true }
                assertTrue("Live DB guard must remain", rejected)
            } finally { reopened.close() }
            println("ACE_V05_MIGRATION_PASS")
        } finally { SQLiteDatabase.deleteDatabase(copy) }
    }
}
