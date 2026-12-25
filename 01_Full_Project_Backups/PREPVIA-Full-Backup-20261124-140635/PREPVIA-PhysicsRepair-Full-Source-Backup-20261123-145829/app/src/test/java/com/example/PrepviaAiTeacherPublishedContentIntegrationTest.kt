package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.ChapterEntity
import com.example.data.model.ConceptContentEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.CourseEntity
import com.example.data.model.SubjectEntity
import com.example.data.remote.GeneratedConceptPackage
import com.example.data.remote.GroundedTutorResponse
import com.example.data.remote.SearchGroundingResult
import com.example.data.remote.gateway.AiTeacherGateway
import com.example.data.remote.gateway.AiTeacherPackageRequest
import com.example.data.remote.gateway.AiTeacherSearchRequest
import com.example.data.remote.gateway.AiTeacherTutorRequest
import com.example.data.remote.gateway.DevelopmentSafeGateway
import com.example.data.repository.TeachingEngineRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Targeted integration test verifying that TeachingEngineRepository.askTutor()
 * passes only published concept content to the AI Teacher gateway.
 *
 * Verifies:
 * 1. When version 1 is published and version 2 is a draft, askTutor() sends version 1
 *    and never includes draft-only text.
 * 2. When only draft or approved-but-unpublished content exists, unpublished text
 *    is withheld and the existing safe fallback context is used.
 * 3. When multiple versions are published, the latest published version is passed.
 * 4. The student's original userQuery is passed through to the gateway unchanged.
 * 5. Runs deterministically using the fake gateway without network access or an API key.
 */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class PrepviaAiTeacherPublishedContentIntegrationTest {

    private lateinit var db: AppDatabase
    private lateinit var fakeGateway: RecordingFakeAiTeacherGateway
    private lateinit var repository: TeachingEngineRepository

    companion object {
        private const val TEST_CONCEPT_ID = "c_mitosis_cell_cycle"
        private const val TEST_CONCEPT_NAME = "Mitosis & Cell Division"
        private const val TEST_LEARNER_ID = "test_learner_01"
    }

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

                fakeGateway = RecordingFakeAiTeacherGateway()
        repository = TeachingEngineRepository(db = db, geminiClient = fakeGateway)

        // Seed tutor sessions because tutor_messages.sessionId
        // has a foreign key to tutor_sessions.id.
       
        // Seed parent records to satisfy Room foreign-key constraints
        runBlocking {
            db.courseDao().insertCourses(
                listOf(CourseEntity(id = "course_neet", name = "NEET UG", description = "NEET"))
            )
            db.subjectDao().insertSubjects(
                listOf(SubjectEntity(id = "sub_biology", courseId = "course_neet", name = "Biology"))
            )
            db.chapterDao().insertChapters(
                listOf(ChapterEntity(id = "chap_cell_cycle", subjectId = "sub_biology", name = "Cell Cycle", levelLabel = "Class XI"))
            )
            db.conceptDao().insertConcepts(
                listOf(
                    ConceptEntity(
                        id = TEST_CONCEPT_ID,
                        chapterId = "chap_cell_cycle",
                        name = TEST_CONCEPT_NAME,
                        slug = "mitosis-cell-division",
                        orderIndex = 1,
                        prerequisites = emptyList(),
                        difficulty = "MEDIUM"
                    )
                )
            )
            listOf(
                "session_test_01",
                "session_test_02",
                "session_test_03",
                "session_test_04",
                "session_test_05"
            ).forEach { sessionId ->
                db.tutorDao().insertSession(
                    com.example.data.model.TutorSessionEntity(
                        id = sessionId,
                        studentId = TEST_LEARNER_ID,
                        conceptId = TEST_CONCEPT_ID
                    )
                )
            }
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    // =========================================================================
    // TEST 1: Version 1 Published, Version 2 Draft -> Sends V1, Never Draft
    // =========================================================================
    @Test
    fun test01_whenVersion1PublishedAndVersion2Draft_sendsVersion1AndNeverDraft() = runBlocking {
        val publishedV1 = createContentEntity(
            id = "cc_mitosis_v1",
            version = 1,
            status = "published",
            explanationStandard = "PUBLISHED_V1_STANDARD: Mitosis produces two identical diploid cells.",
            explanationSimple = "PUBLISHED_V1_SIMPLE: Equational cell division.",
            analogy = "PUBLISHED_V1_ANALOGY: Photocopier replicating a blueprint."
        )
        val draftV2 = createContentEntity(
            id = "cc_mitosis_v2",
            version = 2,
            status = "draft",
            explanationStandard = "DRAFT_V2_UNAPPROVED_STANDARD: Unverified experimental draft notes.",
            explanationSimple = "DRAFT_V2_UNAPPROVED_SIMPLE: Incomplete draft notes.",
            analogy = "DRAFT_V2_ANALOGY: Unverified analogy."
        )

        // Insert individually per ConceptContentDao contract
        db.conceptContentDao().insertContent(publishedV1)
        db.conceptContentDao().insertContent(draftV2)

        val userQuery = "Explain the spindle apparatus formation in prometaphase."
        val response = repository.askTutor(
            sessionId = "session_test_01",
            conceptId = TEST_CONCEPT_ID,
            userQuery = userQuery,
            studentId = TEST_LEARNER_ID
        )

        assertNotNull(response)
        assertEquals("Gateway must be called exactly once", 1, fakeGateway.callCount)

        val sentApprovedContent = fakeGateway.lastApprovedContent
        assertNotNull("Approved content parameter must not be null", sentApprovedContent)

        // Must contain published v1 content
        assertTrue(
            "Approved content sent to gateway must contain published v1 explanation",
            sentApprovedContent!!.contains("PUBLISHED_V1_STANDARD")
        )
        assertTrue(
            "Approved content sent to gateway must contain published v1 analogy",
            sentApprovedContent.contains("PUBLISHED_V1_ANALOGY")
        )

        // Must NEVER contain draft v2 content
        assertFalse(
            "Draft v2 unapproved content must NEVER be passed to AI gateway",
            sentApprovedContent.contains("DRAFT_V2_UNAPPROVED")
        )
        assertFalse(
            "Draft v2 analogy must NEVER be passed to AI gateway",
            sentApprovedContent.contains("DRAFT_V2_ANALOGY")
        )
    }

    // =========================================================================
    // TEST 2: Only Draft or Approved-but-Unpublished Exists -> Safe Fallback
    // =========================================================================
    @Test
    fun test02_whenOnlyDraftOrApprovedExists_withholdsUnpublishedAndUsesSafeFallback() = runBlocking {
        val draftV1 = createContentEntity(
            id = "cc_mitosis_draft",
            version = 1,
            status = "draft",
            explanationStandard = "DRAFT_ONLY_STANDARD: Scratchpad notes on cell cycle.",
            explanationSimple = "DRAFT_ONLY_SIMPLE: Rough summary.",
            analogy = "DRAFT_ONLY_ANALOGY: Rough draft analogy."
        )
        val approvedV2 = createContentEntity(
            id = "cc_mitosis_approved_not_published",
            version = 2,
            status = "approved", // In CMS review, but NOT yet published
            explanationStandard = "APPROVED_NOT_PUBLISHED_STANDARD: Reviewed text awaiting publishing rollout.",
            explanationSimple = "APPROVED_NOT_PUBLISHED_SIMPLE: Reviewed simple text.",
            analogy = "APPROVED_NOT_PUBLISHED_ANALOGY: Reviewed analogy."
        )

        // Insert individually per ConceptContentDao contract
        db.conceptContentDao().insertContent(draftV1)
        db.conceptContentDao().insertContent(approvedV2)

        val userQuery = "What causes the metaphase plate alignment?"
        val response = repository.askTutor(
            sessionId = "session_test_02",
            conceptId = TEST_CONCEPT_ID,
            userQuery = userQuery,
            studentId = TEST_LEARNER_ID
        )

        assertNotNull(response)
        assertEquals("Gateway must be called exactly once", 1, fakeGateway.callCount)

        val sentApprovedContent = fakeGateway.lastApprovedContent
        assertNotNull(sentApprovedContent)

        // Strict non-leakage verification
        assertFalse(
            "Draft text must not be passed to AI gateway",
            sentApprovedContent!!.contains("DRAFT_ONLY")
        )
        assertFalse(
            "Approved-but-unpublished text must not be passed to AI gateway",
            sentApprovedContent.contains("APPROVED_NOT_PUBLISHED")
        )

        // Established fallback behavior verification: Contains safe concept anchor
        assertTrue(
            "Fallback context must anchor on concept name",
            sentApprovedContent.contains(TEST_CONCEPT_NAME) || sentApprovedContent.startsWith("Concept: ")
        )
    }

    // =========================================================================
    // TEST 3: Multiple Published Versions -> Passes Latest Published Version
    // =========================================================================
    @Test
    fun test03_whenMultipleVersionsPublished_sendsLatestPublishedVersion() = runBlocking {
        val publishedV1 = createContentEntity(
            id = "cc_mitosis_v1",
            version = 1,
            status = "published",
            explanationStandard = "V1_PUBLISHED_STANDARD: Initial syllabus explanation.",
            explanationSimple = "V1_PUBLISHED_SIMPLE: Initial simple explanation.",
            analogy = "V1_PUBLISHED_ANALOGY: Old analogy."
        )
        val publishedV2 = createContentEntity(
            id = "cc_mitosis_v2",
            version = 2,
            status = "published",
            explanationStandard = "V2_LATEST_PUBLISHED_STANDARD: Updated authoritative NCERT explanation with precise anaphase breakdown.",
            explanationSimple = "V2_LATEST_PUBLISHED_SIMPLE: Updated simple explanation.",
            analogy = "V2_LATEST_PUBLISHED_ANALOGY: Tug-of-war spindle tension analogy."
        )

        // Insert individually per ConceptContentDao contract
        db.conceptContentDao().insertContent(publishedV1)
        db.conceptContentDao().insertContent(publishedV2)

        val userQuery = "Explain the difference between anaphase in mitosis vs anaphase I in meiosis."
        val response = repository.askTutor(
            sessionId = "session_test_03",
            conceptId = TEST_CONCEPT_ID,
            userQuery = userQuery,
            studentId = TEST_LEARNER_ID
        )

        assertNotNull(response)
        val sentApprovedContent = fakeGateway.lastApprovedContent
        assertNotNull(sentApprovedContent)

        // Must contain the latest v2 published content
        assertTrue(
            "Gateway must receive latest published (v2) explanation",
            sentApprovedContent!!.contains("V2_LATEST_PUBLISHED_STANDARD")
        )
        assertTrue(
            "Gateway must receive latest published (v2) analogy",
            sentApprovedContent.contains("V2_LATEST_PUBLISHED_ANALOGY")
        )

        // Must not contain older superseded v1 explanation
        assertFalse(
            "Gateway must not receive superseded v1 explanation when v2 is published",
            sentApprovedContent.contains("V1_PUBLISHED_STANDARD")
        )
    }

    // =========================================================================
    // TEST 4: Student User Query is Passed Unchanged
    // =========================================================================
    @Test
    fun test04_verifiesStudentUserQueryPassedUnchanged() = runBlocking {
        val publishedContent = createContentEntity(
            id = "cc_mitosis_pub",
            version = 1,
            status = "published",
            explanationStandard = "Standard mitotic division explanation.",
            explanationSimple = "Simple cell division explanation.",
            analogy = "Blueprint copy analogy."
        )
        db.conceptContentDao().insertContent(publishedContent)

        val exactStudentQuery = "Why does the nuclear envelope break down during prometaphase, and does it reform in telophase?"
        val response = repository.askTutor(
            sessionId = "session_test_04",
            conceptId = TEST_CONCEPT_ID,
            userQuery = exactStudentQuery,
            studentId = TEST_LEARNER_ID
        )

        assertNotNull(response)
        assertEquals(
            "Student's original user query must be transmitted to the gateway verbatim",
            exactStudentQuery,
            fakeGateway.lastUserQuery
        )
        assertEquals(
            "Concept name must match test concept",
            TEST_CONCEPT_NAME,
            fakeGateway.lastConceptName
        )
    }

    // =========================================================================
    // TEST 5: Operates Deterministically with No Live Network / API Call
    // =========================================================================
    @Test
    fun test05_ensuresNoLiveNetworkCallOrApiKeyRequired() = runBlocking {
        val userQuery = "Testing purely offline deterministic tutor grounding."
        val response = repository.askTutor(
            sessionId = "session_test_05",
            conceptId = TEST_CONCEPT_ID,
            userQuery = userQuery,
            studentId = TEST_LEARNER_ID
        )

        assertNotNull("Response must complete successfully without network", response)
        assertEquals(
            "Grounded tutor response based on approved syllabus materials.",
            response
        )
        assertEquals("Gateway call count must be 1", 1, fakeGateway.callCount)
    }

    @Test
    fun tutorMessagesCannotBeReadByAnotherLearner() = runBlocking {
        try {
            repository.getTutorMessages("session_test_01", "different_learner")
            fail("A different learner must not retrieve this tutor session's messages.")
        } catch (_: SecurityException) {
            // Expected: session ownership is enforced before returning the Flow.
        }
    }

    @Test
    fun tutorQueryCannotBeSentUsingAnotherLearnersSession() = runBlocking {
        try {
            repository.askTutor(
                sessionId = "session_test_01",
                conceptId = TEST_CONCEPT_ID,
                userQuery = "Try to access another learner's tutor session.",
                studentId = "different_learner"
            )
            fail("A different learner must not send queries through this tutor session.")
        } catch (_: SecurityException) {
            // Expected: ownership is checked before any AI gateway call.
        }

        assertEquals("Unauthorized query must not reach the AI gateway", 0, fakeGateway.callCount)
    }

    @Test
    fun tutorQueryCannotUseSessionForDifferentConcept() = runBlocking {
        try {
            repository.askTutor(
                sessionId = "session_test_01",
                conceptId = "another_concept",
                userQuery = "Try to use a mismatched concept.",
                studentId = TEST_LEARNER_ID
            )
            fail("A tutor session must not be used for a different concept.")
        } catch (_: SecurityException) {
            // Expected: session concept is validated before content access or AI call.
        }

        assertEquals("Mismatched concept must not reach the AI gateway", 0, fakeGateway.callCount)
    }

    // --- Helper to build ConceptContentEntity instances with valid types ---
    private fun createContentEntity(
        id: String,
        version: Int,
        status: String,
        explanationStandard: String,
        explanationSimple: String,
        analogy: String
    ): ConceptContentEntity {
        return ConceptContentEntity(
            id = id,
            conceptId = TEST_CONCEPT_ID,
            version = version,
            explanationSimple = explanationSimple,
            explanationStandard = explanationStandard,
            explanationAdvanced = "Advanced notes for $id",
            keyPoints = listOf("Key point for $id"),
            commonMistakes = listOf("Common mistake for $id"),
            misconceptions = listOf("Misconception for $id"),
            analogy = analogy,
            examples = listOf("Example for $id"),
            diagramAssetUrl = "",
            visualSpec = "",
            formulaJson = "[]",
            sourceTier = 3, // Exact Int type as declared in ConceptContentEntity
            sourceNotes = "Verified reference",
            status = status,
            aiProvider = "HUMAN_AUTHOR",
            generatedAt = System.currentTimeMillis(),
            approvedAt = if (status == "draft") null else System.currentTimeMillis(),
            approvedBy = if (status == "draft") null else "Lead SME"
        )
    }

    // --- In-memory Recording Fake for AiTeacherGateway implementing exact contract ---
    private class RecordingFakeAiTeacherGateway : AiTeacherGateway {
        var callCount: Int = 0
        var lastConceptName: String? = null
        var lastApprovedContent: String? = null
        var lastUserQuery: String? = null
        var lastChatHistory: List<Pair<String, String>>? = null

        private val defaultResponse = GroundedTutorResponse(
            replyText = "Grounded tutor response based on approved syllabus materials.",
            tokensUsed = 45,
            modelUsed = "mock-ai-gateway",
            costUsd = 0.0001
        )

        override suspend fun tutorChat(request: AiTeacherTutorRequest): GroundedTutorResponse {
            callCount++
            lastConceptName = request.conceptName
            lastApprovedContent = request.approvedContent
            lastUserQuery = request.userQuery
            lastChatHistory = request.chatHistory
            return defaultResponse
        }

        override suspend fun tutorChat(
            conceptName: String,
            approvedContent: String,
            userQuery: String,
            chatHistory: List<Pair<String, String>>
        ): GroundedTutorResponse {
            callCount++
            lastConceptName = conceptName
            lastApprovedContent = approvedContent
            lastUserQuery = userQuery
            lastChatHistory = chatHistory
            return defaultResponse
        }

        override suspend fun generateConceptPackage(request: AiTeacherPackageRequest): GeneratedConceptPackage {
            return createOfflinePackage(
                conceptName = request.conceptName,
                chapterName = request.chapterName,
                subjectName = request.subjectName,
                sourceNotes = request.sourceNotes
            )
        }

        override suspend fun searchGroundingNotes(request: AiTeacherSearchRequest): SearchGroundingResult {
            return SearchGroundingResult(
                enrichedNotes = "Mock grounding notes for ${request.conceptName}",
                sources = emptyList(),
                tokensUsed = 0,
                costUsd = 0.0
            )
        }

        override suspend fun searchGroundingNotes(
            conceptName: String,
            subjectName: String
        ): SearchGroundingResult {
            return SearchGroundingResult(
                enrichedNotes = "Mock grounding notes for $conceptName",
                sources = emptyList(),
                tokensUsed = 0,
                costUsd = 0.0
            )
        }

        override fun createOfflinePackage(
            conceptName: String,
            chapterName: String,
            subjectName: String,
            sourceNotes: String
        ): GeneratedConceptPackage {
            return DevelopmentSafeGateway().createOfflinePackage(
                conceptName = conceptName,
                chapterName = chapterName,
                subjectName = subjectName,
                sourceNotes = sourceNotes
            )
        }
    }
}
