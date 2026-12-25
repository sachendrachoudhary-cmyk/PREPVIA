package com.example

import android.content.Context
import androidx.room.Room
import com.example.data.ace.AceDraftImporter
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.remote.GeminiClient
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Test-only ACE prototype. Never wired into the student application. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PrepviaAceCoreIntegrationTest {
    private val sample: String = requireNotNull(javaClass.getResourceAsStream("/ace/halo-classification-v1.json")).bufferedReader(Charsets.UTF_8).use { it.readText() }
    @Test fun draftImportSafety() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        try {
            val repo = TeachingEngineRepository(db, GeminiClient())
            repo.initializeSeedDataIfNeeded()
            val baseline = db.questionDao().getAllQuestionsSync().associateBy { it.id }
            AceDraftImporter(db).importDraft(sample)
            AceDraftImporter(db).importDraft(sample)
            val all = db.questionDao().getAllQuestionsSync().associateBy { it.id }
            assertEquals(baseline.size + 3, all.size)
            baseline.forEach { (id, q) -> assertEquals(q, all[id]) }
            assertEquals(1, db.chapterDao().getAllChaptersSync().count { it.id == "ace_neet_halo" })
            assertEquals(1, db.conceptDao().getAllConceptsSync().count { it.id == "ace_neet_halo_classification" })
            assertNull(db.conceptContentDao().getLatestPublishedContentForConceptSync("ace_neet_halo_classification"))
            assertTrue(db.questionDao().getActiveQuestions().first().none { it.id.startsWith("ace_halo_") })
            suspend fun rejected(raw: String) {
                var failed = false
                try { AceDraftImporter(db).importDraft(raw) } catch (_: IllegalArgumentException) { failed = true }
                assertTrue("Expected rejection", failed)
                assertEquals(all, db.questionDao().getAllQuestionsSync().associateBy { it.id })
            }
            rejected(sample.replace("\"status\": \"draft\"", "\"status\": \"published\""))
            rejected(sample.replace("\"correct\": 1", "\"correct\": 4"))
            rejected(sample.replace("\"schemaVersion\": 1", "\"schemaVersion\": 2"))
            rejected(sample.replace("Secondary alkyl halide", "Primary alkyl halide"))
            // Change IDs to force new chapter/concept insertion before a conflicting question;
            // the transaction must roll back those inserts.
            rejected(sample.replace("ace_neet_halo", "ace_neet_rollback").replace("Haloalkanes and Haloarenes", "Rollback probe"))
            assertTrue(db.chapterDao().getAllChaptersSync().none { it.id == "ace_neet_rollback" })
            assertNull(db.conceptDao().getConceptById("ace_neet_rollback_classification"))
            println("ACE_CORE03_PASS: 1 chapter, 1 concept, 1 draft note, 3 draft MCQs; repeat, rejection, rollback and active-query exclusion checked")
        } finally { db.close() }
    }
}
