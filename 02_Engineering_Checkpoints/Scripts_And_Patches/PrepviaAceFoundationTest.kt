package com.example

import android.content.Context
import androidx.room.Room
import androidx.room.withTransaction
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
class PrepviaAceFoundationTest {
    private val sample = """
      {"schemaVersion":1,"contentVersion":1,"status":"draft",
       "source":"NCERT Class XII Chemistry Part II, reprint 2026-27, Unit 6, sections 6.1.2-6.1.3, printed pp.160-161",
       "sourceSha256":"faca920f61f7ac668957201f3a8093d204f6364949f4e1ad733af6b01cc4cb17",
       "subjectId":"subj_chem","chapterId":"ace_neet_halo","chapter":"Haloalkanes and Haloarenes",
       "conceptId":"ace_neet_halo_classification","concept":"Classification by the carbon bearing halogen",
       "note":"Look at the carbon directly bonded to the halogen. If that carbon is saturated, classify its carbon neighbours to distinguish primary, secondary and tertiary alkyl halides. A halogen on a saturated carbon next to a double bond is allylic; next to an aromatic ring it is benzylic. Direct attachment to an alkene carbon is vinylic, while direct attachment to an aromatic ring carbon is aryl.",
       "questions":[
       {"id":"ace_halo_q01","prompt":"Which description fits CH3CH(Br)CH2CH3?","options":["Primary alkyl halide","Secondary alkyl halide","Tertiary alkyl halide","Aryl halide"],"correct":1,"explanation":"The carbon bearing bromine is attached to two other carbon atoms, so it is secondary."},
       {"id":"ace_halo_q02","prompt":"In CH2=CHCH2Cl, what is the position of the chlorine-bearing carbon?","options":["Vinylic","Aryl","Allylic","Benzylic"],"correct":2,"explanation":"The chlorine is attached to a saturated carbon adjacent to the double bond, not directly to the double bond."},
       {"id":"ace_halo_q03","prompt":"Which compound contains chlorine directly bonded to an aromatic ring carbon?","options":["C6H5CH2Cl","CH3CH2Cl","CH2=CHCl","C6H5Cl"],"correct":3,"explanation":"Chlorobenzene has chlorine directly attached to a ring carbon; benzyl chloride has an intervening CH2 group."}
       ]}
    """.trimIndent()

    // Prototype accepts draft v1 only; no publication or update operation exists.
    private suspend fun importDraft(db: AppDatabase, raw: String) {
        val p = JSONObject(raw)
        require(p.getInt("schemaVersion") == 1 && p.getInt("contentVersion") == 1)
        require(p.getString("status") == "draft")
        val source = p.getString("source").also { require(it.isNotBlank()) }
        val hash = p.getString("sourceSha256").also { require(it.matches(Regex("[0-9a-f]{64}"))) }
        fun id(key: String) = p.getString(key).also { require(it.matches(Regex("ace_[a-z0-9_]+"))) }
        val chapterId = id("chapterId")
        val conceptId = id("conceptId")
        val subject = p.getString("subjectId")
        val chapter = ChapterEntity(chapterId, subject, p.getString("chapter"), "Class XII")
        val concept = ConceptEntity(conceptId, chapterId, p.getString("concept"), conceptId)
        val note = p.getString("note").also { require(it.isNotBlank()) }
        val content = ConceptContentEntity(id = "${conceptId}_v1", conceptId = conceptId,
            explanationSimple = note, explanationStandard = note, explanationAdvanced = "Not yet developed",
            analogy = "", sourceNotes = "$source; SHA256=$hash", sourceTier = 3, status = "draft",
            aiProvider = "AI-assisted draft; expert review pending", generatedAt = 0L)
        val qs = p.getJSONArray("questions")
        require(qs.length() > 0)
        val questions = (0 until qs.length()).map { i ->
            val q = qs.getJSONObject(i)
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
        require(questions.map { it.first.prompt.trim().lowercase() }.toSet().size == questions.size)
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
            val oldContent = db.conceptContentDao().getLatestContentForConceptSync(conceptId)
            require(oldContent == null || oldContent == content)
            if (oldContent == null) db.conceptContentDao().insertContent(content)
            questions.forEach { (q, options) ->
                val old = db.questionDao().getQuestionByIdSync(q.id)
                require(old == null || old == q)
                if (old == null) {
                    db.questionDao().insertQuestionIfAbsent(q)
                    db.questionOptionDao().insertOptionsIfAbsent(options)
                }
                require(db.questionOptionDao().getOptionsForQuestionSync(q.id) == options)
            }
        }
    }

    @Test fun draftImportSafety() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        try {
            val repo = TeachingEngineRepository(db, GeminiClient())
            repo.initializeSeedDataIfNeeded()
            val baseline = db.questionDao().getAllQuestionsSync().associateBy { it.id }
            importDraft(db, sample)
            importDraft(db, sample)
            val all = db.questionDao().getAllQuestionsSync().associateBy { it.id }
            assertEquals(baseline.size + 3, all.size)
            baseline.forEach { (id, q) -> assertEquals(q, all[id]) }
            assertEquals(1, db.chapterDao().getAllChaptersSync().count { it.id == "ace_neet_halo" })
            assertEquals(1, db.conceptDao().getAllConceptsSync().count { it.id == "ace_neet_halo_classification" })
            assertNull(db.conceptContentDao().getLatestPublishedContentForConceptSync("ace_neet_halo_classification"))
            assertTrue(db.questionDao().getActiveQuestions().first().none { it.id.startsWith("ace_halo_") })
            suspend fun rejected(raw: String) {
                var failed = false
                try { importDraft(db, raw) } catch (_: IllegalArgumentException) { failed = true }
                assertTrue("Expected rejection", failed)
                assertEquals(all, db.questionDao().getAllQuestionsSync().associateBy { it.id })
            }
            rejected(sample.replace("\"status\":\"draft\"", "\"status\":\"published\""))
            rejected(sample.replace("\"correct\":1", "\"correct\":4"))
            rejected(sample.replace("\"schemaVersion\":1", "\"schemaVersion\":2"))
            rejected(sample.replace("Secondary alkyl halide", "Primary alkyl halide"))
            // Change IDs to force new chapter/concept insertion before a conflicting question;
            // the transaction must roll back those inserts.
            rejected(sample.replace("ace_neet_halo", "ace_neet_rollback").replace("Haloalkanes and Haloarenes", "Rollback probe"))
            assertTrue(db.chapterDao().getAllChaptersSync().none { it.id == "ace_neet_rollback" })
            assertNull(db.conceptDao().getConceptById("ace_neet_rollback_classification"))
            println("ACE_FOUNDATION_PASS: 1 chapter, 1 concept, 1 draft note, 3 draft MCQs; repeat, rejection, rollback and active-query exclusion checked")
        } finally { db.close() }
    }
}
