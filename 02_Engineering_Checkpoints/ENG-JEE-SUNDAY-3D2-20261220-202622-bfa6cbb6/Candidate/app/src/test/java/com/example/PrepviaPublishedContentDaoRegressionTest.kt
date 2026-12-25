package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.ConceptContentEntity
import com.example.data.model.ConceptEntity
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PrepviaPublishedContentDaoRegressionTest {

    private lateinit var db: AppDatabase

    @Before
    fun setUp() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        // Seed prerequisite reference data, including the chapter.
        TeachingEngineRepository(db).initializeSeedDataIfNeeded()
        Unit
    }

    @After
    fun tearDown() {
        db.close()
    }

    private suspend fun insertParentConcept(conceptId: String) {
        db.conceptDao().insertConcepts(
            listOf(
                ConceptEntity(
                    id = conceptId,
                    chapterId = "chap_plant_phys",
                    name = "Regression Test Concept $conceptId",
                    slug = "regression-test-${conceptId.replace('_', '-')}",
                    difficulty = "Medium",
                    prerequisites = emptyList(),
                    orderIndex = 0
                )
            )
        )
    }

    private fun content(
        id: String,
        conceptId: String,
        version: Int,
        status: String,
        explanation: String
    ) = ConceptContentEntity(
        id = id,
        conceptId = conceptId,
        version = version,
        explanationSimple = explanation,
        explanationStandard = explanation,
        explanationAdvanced = explanation,
        analogy = "Test analogy",
        status = status
    )

    @Test
    fun latestPublishedIsReturnedInsteadOfNewerDraft() = runBlocking {
        val conceptId = "test_published_content"
        insertParentConcept(conceptId)

        db.conceptContentDao().insertContent(
            content("published_v1", conceptId, 1, "PUBLISHED", "Published version one")
        )
        db.conceptContentDao().insertContent(
            content("draft_v2", conceptId, 2, "draft", "Unpublished draft")
        )

        val result = db.conceptContentDao()
            .getLatestPublishedContentForConceptSync(conceptId)

        assertEquals("published_v1", result?.id)
        assertEquals("Published version one", result?.explanationStandard)
    }

    @Test
    fun latestPublishedVersionWinsWhenMultiplePublishedVersionsExist() = runBlocking {
        val conceptId = "test_published_versions"
        insertParentConcept(conceptId)

        db.conceptContentDao().insertContent(
            content("published_v1", conceptId, 1, "published", "Older published version")
        )
        db.conceptContentDao().insertContent(
            content("published_v2", conceptId, 2, "PUBLISHED", "Newer published version")
        )

        val result = db.conceptContentDao()
            .getLatestPublishedContentForConceptSync(conceptId)

        assertEquals("published_v2", result?.id)
        assertEquals("Newer published version", result?.explanationStandard)
    }

    @Test
    fun returnsNullWhenOnlyDraftOrApprovedContentExists() = runBlocking {
        val draftConcept = "test_draft_only"
        val approvedConcept = "test_approved_only"

        insertParentConcept(draftConcept)
        insertParentConcept(approvedConcept)

        db.conceptContentDao().insertContent(
            content("draft_only", draftConcept, 1, "draft", "Draft must not be returned")
        )
        db.conceptContentDao().insertContent(
            content("approved_only", approvedConcept, 1, "approved", "Approval is not publication")
        )

        assertNull(
            db.conceptContentDao()
                .getLatestPublishedContentForConceptSync(draftConcept)
        )
        assertNull(
            db.conceptContentDao()
                .getLatestPublishedContentForConceptSync(approvedConcept)
        )
    }
}
