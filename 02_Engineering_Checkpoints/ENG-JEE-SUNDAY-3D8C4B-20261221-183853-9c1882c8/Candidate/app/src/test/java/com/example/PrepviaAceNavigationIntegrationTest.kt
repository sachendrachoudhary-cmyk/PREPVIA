package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.remote.GeminiClient
import com.example.data.repository.TeachingEngineRepository
import com.example.ui.screens.StudentExam
import com.example.ui.viewmodel.LessonResumeStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PrepviaAceNavigationIntegrationTest {
    @Test fun fullSeedNavigationAndResumeVisibility() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        try {
            val repo = TeachingEngineRepository(db, GeminiClient())
            repo.initializeSeedDataIfNeeded()
            val chapters = db.chapterDao().getAllChaptersSync()
            val topics = db.conceptDao().getAllConceptsSync()
            assertEquals(107, chapters.size)
            assertEquals(353, topics.size)
            val neet = StudentExam.NEET
            val jee = StudentExam.JEE
            assertEquals(chapters.map { it.id }.toSet(), (neet.chapters(chapters) + jee.chapters(chapters)).map { it.id }.toSet())
            assertTrue(neet.chapters(chapters).map { it.id }.intersect(jee.chapters(chapters).map { it.id }.toSet()).isEmpty())
            val store = LessonResumeStore(context)
            var visible = 0
            var questionCount = 0
            for (topic in topics) {
                val chapter = chapters.single { it.id == topic.chapterId }
                val exam = if (chapter.subjectId in setOf("subj_bio", "subj_phys", "subj_chem")) neet else jee
                val other = if (exam == neet) jee else neet
                assertEquals(topics.filter { it.chapterId == chapter.id }.map { it.id }.toSet(), exam.chapterTopics(chapters, topics, topic.id).map { it.id }.toSet())
                assertTrue(other.chapterTopics(chapters, topics, topic.id).isEmpty())
                val detail = requireNotNull(withTimeout(15000) { repo.observeConceptDetails(topic.id, "integration-a", true).first() })
                assertEquals(topic.id, detail.concept.id)
                questionCount += detail.questions.size
                if (detail.content != null) {
                    visible++
                    val key = if (exam == neet) "NEET" else "JEE_MAIN"
                    store.save("integration-a", key, topic.id)
                    assertEquals(topic.id, LessonResumeStore(context).read("integration-a", key))
                    assertNull(store.read("integration-b", key))
                }
            }
            assertEquals(331, visible)
            assertEquals(565, questionCount)
            val allNotes = db.conceptContentDao().getAllContents().first()
            val note = db.conceptContentDao().getAllPublishedContents().first().first { candidate -> allNotes.count { it.conceptId == candidate.conceptId } == 1 }
            val topic = topics.single { it.id == note.conceptId }
            val chapter = chapters.single { it.id == topic.chapterId }
            val key = if (chapter.subjectId in setOf("subj_bio", "subj_phys", "subj_chem")) "NEET" else "JEE_MAIN"
            store.save("integration-a", key, topic.id)
            db.conceptContentDao().updateContent(note.copy(status = "quarantined"))
            assertEquals(topic.id, store.read("integration-a", key))
            assertNull(withTimeout(15000) { repo.observeConceptDetails(topic.id, "integration-a", true).first() }?.content)
            println("INTEGRATION_PASS chapters=107 topics=353 visible=331 questions=565")
        } finally { db.close() }
    }
}
