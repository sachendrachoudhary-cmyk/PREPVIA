package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ace.AceBulkDraftImporter
import com.example.data.local.AppDatabase
import com.example.data.model.*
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
class PrepviaAceBulkIntegrationTest {
    private fun hash(raw: String) = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it.toInt() and 255) }
    @Test fun bulkSafety() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java).allowMainThreadQueries().build()
        try {
            TeachingEngineRepository(db, GeminiClient()).initializeSeedDataIfNeeded()
            val raw = requireNotNull(javaClass.getResourceAsStream("/ace/bulk-draft-v2.json")).bufferedReader(Charsets.UTF_8).use { it.readText() }
            val importer = AceBulkDraftImporter(db)
            val profile = LearnerProfileEntity(id="ace_test_learner", createdAt=0L)
            db.learnerProfileDao().insertOrUpdateProfile(profile)
            suspend fun snapshot(): List<Any> = listOf(db.chapterDao().getAllChaptersSync().associateBy { it.id },
                db.conceptDao().getAllConceptsSync().associateBy { it.id }, db.conceptContentDao().getAllContents().first().associateBy { it.id },
                db.questionDao().getAllQuestionsSync().associateBy { it.id }, db.questionOptionDao().getAllOptionsSync().associateBy { it.id },
                requireNotNull(db.learnerProfileDao().getProfileSync(profile.id)))
            val before = snapshot()
            val preview = importer.importDraft(raw, hash(raw), true)
            assertEquals(AceBulkDraftImporter.Report(2,3,3,5,0,true), preview)
            assertEquals(before,snapshot())
            suspend fun reject(value: String, digest: String = hash(value)) {
                val old = snapshot()
                var failed = false
                try { importer.importDraft(value,digest) } catch (_: IllegalArgumentException) { failed = true }
                assertTrue("Expected rejection", failed)
                assertEquals(old,snapshot())
            }
            reject(raw,"0".repeat(64))
            reject(JSONObject(raw).put("status","published").toString())
            reject(JSONObject(raw).put("schemaVersion",99).toString())
            val bad = JSONObject(raw)
            bad.getJSONArray("units").getJSONObject(2).getJSONArray("questions").getJSONObject(0).put("correct",9)
            reject(bad.toString()) // late failure after two valid units
            val dup = JSONObject(raw)
            dup.getJSONArray("units").getJSONObject(2).getJSONArray("questions").getJSONObject(0).put("prompt",dup.getJSONArray("units").getJSONObject(0).getJSONArray("questions").getJSONObject(0).getString("prompt"))
            reject(dup.toString())
            assertEquals(AceBulkDraftImporter.Report(2,3,3,5,0,false),importer.importDraft(raw,hash(raw)))
            val after = snapshot()
            assertEquals(AceBulkDraftImporter.Report(0,0,0,0,5,false),importer.importDraft(raw,hash(raw)))
            assertEquals(after,snapshot())
            val expansion = JSONObject(raw)
            val units = expansion.getJSONArray("units")
            val unit = units.getJSONObject(0)
            val q = JSONObject(unit.getJSONArray("questions").getJSONObject(0).toString()).put("id","ace_bulk_extra_q").put("prompt","Classify 2-bromopentane by the carbon directly attached to Br.")
            unit.put("questions",JSONArray().put(q))
            expansion.put("units",JSONArray().put(unit))
            assertEquals(AceBulkDraftImporter.Report(0,0,0,1,0,false),importer.importDraft(expansion.toString(),hash(expansion.toString())))
            val newConcept = JSONObject(units.getJSONObject(1).toString()).put("conceptId","ace_bulk_extra_concept").put("concept","Bond polarity review")
            newConcept.getJSONArray("questions").getJSONObject(0).put("id","ace_bulk_extra_q2").put("prompt","Which atom is more electronegative in the C-Cl bond?")
            expansion.put("units",JSONArray().put(newConcept))
            assertEquals(AceBulkDraftImporter.Report(0,1,1,1,0,false),importer.importDraft(expansion.toString(),hash(expansion.toString())))
            val cross = JSONObject(expansion.toString())
            cross.getJSONArray("units").getJSONObject(0).getJSONArray("questions").getJSONObject(0).put("id","ace_bulk_duplicate")
            reject(cross.toString())
            assertEquals(profile,db.learnerProfileDao().getProfileSync(profile.id))
            assertTrue(db.questionDao().getActiveQuestions().first().none { it.id.startsWith("ace_") })
            assertNull(db.conceptContentDao().getLatestPublishedContentForConceptSync("ace_neet_halo_classification"))
            val final = snapshot()
            for (i in 0..4) {
                val original = before[i] as Map<*, *>
                val current = final[i] as Map<*, *>
                original.forEach { (id, value) -> assertEquals(value,current[id]) }
            }
            println("ACE_CORE04_PASS: 2 chapters, 4 concepts, 4 draft notes, 7 draft MCQs; dry run, rollback, expansion, duplicate rejection and baseline preservation checked")
        } finally { db.close() }
    }
}
