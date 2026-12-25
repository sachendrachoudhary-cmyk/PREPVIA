package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.remote.GeminiClient
import com.example.data.repository.AceStudentMcqPool
import com.example.data.repository.StudentCommandCenterService
import com.example.data.repository.TeachingEngineRepository
import com.example.data.repository.UnifiedLearningPriorityService
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * ============================================================================
 * PHASE 6A.4 — TARGETED RELEASE HARDENING VALIDATION TEST SUITE
 *
 * Validates:
 * 1. 6A-13: AI Domain-Specific Prompts & Offline Safe Fallback
 * 2. 6A-14: Repository Handling of AI Safe Refusals & Offline Content Preservation
 * 3. 6A-15: Dynamic Physics Scope Label (No Stale Batch 1 leakage)
 * 4. 6A-16: Student Command Center Mission Question Count Consistency
 * 5. Multi-Subject NEET 720/540 Scoring Architecture & Weights Preservation
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase6A4TargetedHardeningValidationTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: TeachingEngineRepository
    private lateinit var unifiedService: UnifiedLearningPriorityService
    private lateinit var commandCenterService: StudentCommandCenterService
    private lateinit var geminiClient: GeminiClient

    @Before
    fun setUp() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        geminiClient = GeminiClient()
        repo = TeachingEngineRepository(db, geminiClient)
        repo.initializeSeedDataIfNeeded()
        repo.seedPhysicsBatch1OnDemand()
        repo.seedPhysicsBatch2OnDemand()
        repo.seedPhysicsBatch3OnDemand()

        unifiedService = repo.unifiedLearningPriorityService
        commandCenterService = repo.studentCommandCenterService
    }

    @After
    fun tearDown() {
        db.close()
    }

    // ------------------------------------------------------------------------
    // 1. AI HARDENING: Offline Fallback & Subject-Aware Prompt Rules (6A-13)
    // ------------------------------------------------------------------------
    @Test
    fun test01_aiOfflineFallbackDoesNotFabricateContent() = runBlocking {
        // Calling generateConceptPackage with unseeded concept and offline client
        val offlinePackage = geminiClient.generateConceptPackage(
            conceptName = "Hypothetical Unseeded Topic",
            chapterName = "Unknown Chapter",
            subjectName = "Physics"
        )

        // Must report offline refusal safely without inventing fake MCQs or facts
        assertTrue("Offline package for unseeded concept must be flagged as offline refusal", offlinePackage.isOfflineRefusal)
        assertTrue("Must contain transparent offline message",
            offlinePackage.explanationStandard.contains("Offline mode active") ||
            offlinePackage.explanationStandard.contains("unavailable")
        )
        assertEquals("Must not fabricate questions when offline", 0, offlinePackage.questions.size)
    }

    @Test
    fun test02_aiTutorChatOfflineSafeResponse() = runBlocking {
        // Case 1: With approved content, tutorChat deterministically grounds on verified material without fabricating
        val chatResponse = geminiClient.tutorChat(
            conceptName = "Photoelectric Effect",
            approvedContent = "Threshold frequency is the minimum frequency of incident light required to eject photoelectrons.",
            userQuery = "Show the lesson summary"
        )
        assertNotNull(chatResponse)
        assertTrue("Offline chat with approved content must ground strictly on provided content",
            chatResponse.replyText.contains("Threshold frequency is the minimum frequency")
        )

        // Case 2: Without approved content, tutorChat returns transparent offline refusal message
        val emptyContentResponse = geminiClient.tutorChat(
            conceptName = "Unseeded Concept",
            approvedContent = "",
            userQuery = "Tell me something new"
        )
        assertNotNull(emptyContentResponse)
        assertTrue("Offline chat without content must return safe offline notice",
            emptyContentResponse.replyText.contains("Offline Mode") || emptyContentResponse.replyText.contains("offline")
        )
    }

    // ------------------------------------------------------------------------
    // 2. REPOSITORY RESILIENCE: Preservation of Existing Content on Refusal (6A-14)
    // ------------------------------------------------------------------------
    @Test
    fun test03_repositoryPreservesExistingContentWhenAiOfflineRefusal() = runBlocking {
        val kinematicsConcept = db.conceptDao().getAllConceptsSync().first { it.chapterId.startsWith("chap_phys_") }
        val existingContent = db.conceptContentDao().getLatestContentForConceptSync(kinematicsConcept.id)
        assertNotNull("Existing verified seeded content must exist", existingContent)

        // Attempting to generate concept package while offline
        val result = repo.generateConceptPackage(kinematicsConcept.id, useHighThinking = true)
        assertTrue("Result must be success", result.isSuccess)
        val content = result.getOrNull()
        assertNotNull("Returned content must not be null", content)
        // Must return the valid existing content rather than wiping it with an empty refusal
        assertEquals("Should preserve existing verified content id", existingContent!!.id, content!!.id)
        assertEquals("Should preserve existing verified explanation", existingContent.explanationStandard, content.explanationStandard)
    }

    // ------------------------------------------------------------------------
    // 3. DYNAMIC PHYSICS SCOPE LABEL: No Stale Batch 1 String (6A-15)
    // ------------------------------------------------------------------------
    @Test
    fun test04_dynamicPhysicsScopeLabelIntegrity() = runBlocking {
        val neet720 = unifiedService.computeUnifiedNeet720Readiness("test_student_scope")

        assertNotNull(neet720.physicsScopeLabel)
        assertFalse("Physics scope label must NOT contain stale Batch 1 text", neet720.physicsScopeLabel.contains("Batch 1"))
        assertTrue("Physics scope label must identify NEET Physics", neet720.physicsScopeLabel.startsWith("NEET Physics:"))
        assertTrue("Physics scope label must report chapters", neet720.physicsScopeLabel.contains("Chapters"))
        assertTrue("Physics scope label must report concepts", neet720.physicsScopeLabel.contains("Concepts"))
    }

    @Test
    fun test05_physicsReadinessMarkCeilingAndWeights() = runBlocking {
        val physReadiness = unifiedService.computePhysicsReadiness("test_student_marks")
        assertEquals("Physics max marks must be exactly 180", 180, physReadiness.maxPossibleMarks)
        assertTrue("Projected marks must not exceed 180", physReadiness.projectedMarks <= 180)
        assertTrue("Readiness pct must not exceed 100.0", physReadiness.readinessPct <= 100.0)
    }

    // ------------------------------------------------------------------------
    // 4. COMMAND CENTER MISSION QUESTION COUNT INTEGRITY (6A-16)
    // ------------------------------------------------------------------------
    @Test
    fun test06_mistakeRecoveryMissionQuestionsCountMatchesPayload() = runBlocking {
        val studentId = "test_mistake_payload_student"
        val q = db.questionDao().getAllQuestionsSync().first()
        val options = db.questionOptionDao().getOptionsForQuestionSync(q.id)
        val wrongOpt = options.firstOrNull { !it.isCorrect } ?: options.first()

        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                studentId = studentId,
                questionId = q.id,
                conceptId = q.conceptId,
                selectedOptionId = wrongOpt.id,
                rootCause = "CONCEPT_GAP",
                severity = "HIGH",
                recommendedStrategy = "review_notes",
                recoveryStatus = "DIAGNOSED"
            )
        )

        val mission = commandCenterService.dispatchMission(studentId, CommandMissionType.MISTAKE_RECOVERY)
        assertEquals("Questions count must match questionIds size", mission.questionIds.size, mission.questionsCount)
        assertTrue("Question count must be positive when diagnoses exist", mission.questionsCount > 0)
        assertTrue("Question IDs must contain diagnosed question", mission.questionIds.contains(q.id))
    }

    @Test
    fun test07_rapidRecallMissionQuestionsCountMatchesPayload() = runBlocking {
        val studentId = "test_recall_payload_student"
        val mission = commandCenterService.dispatchMission(studentId, CommandMissionType.RAPID_SPACED_RECALL)

        assertEquals("Questions count must match questionIds size exactly", mission.questionIds.size, mission.questionsCount)
        assertEquals("Destination route must be revision_session", "revision_session", mission.destinationRoute)
    }

    @Test
    fun test08_highYieldMissionQuestionsCountMatchesPayload() = runBlocking {
        val studentId = "test_high_yield_payload_student"
        val mission = commandCenterService.dispatchMission(studentId, CommandMissionType.HIGH_YIELD_CONCEPT)

        assertEquals("Questions count must match questionIds size exactly", mission.questionIds.size, mission.questionsCount)
        assertTrue("Mission should have executable questions", mission.questionsCount > 0)
        assertTrue("Questions count must equal questionIds length", mission.questionsCount == mission.questionIds.size)
    }

    @Test
    fun test09_numericalDrillMissionQuestionsCountMatchesPayload() = runBlocking {
        val studentId = "test_numerical_payload_student"
        val mission = commandCenterService.dispatchMission(studentId, CommandMissionType.NUMERICAL_PROBLEM_SOLVING)

        assertEquals("Questions count must match questionIds size exactly", mission.questionIds.size, mission.questionsCount)
        assertTrue("Numerical mission must have questions", mission.questionsCount > 0)
        assertTrue("Numerical mission must target Physics or Chemistry",
            mission.subjectType == SubjectType.PHYSICS || mission.subjectType == SubjectType.CHEMISTRY
        )
    }

    @Test
    fun test10_sundayFullMockUnavailableWhenNoVerifiedAssessmentExists() = runBlocking {
        val mission = commandCenterService.dispatchMission(
            "test_mock_unavailable_student",
            CommandMissionType.SUNDAY_FULL_MOCK
        )

        assertEquals("assessment_runner", mission.destinationRoute)
        assertEquals(SubjectType.COMBINED, mission.subjectType)
        assertFalse("Missing verified assessment must not be executable", mission.isExecutable)
        assertEquals(0, mission.questionsCount)
        assertNull(mission.targetAssessmentId)
    }

    @Test
    fun test10b_sundayFullMockAcceptsValid180QuestionAssessment() = runBlocking {
        val pools = AceStudentMcqPool.neet(db)
        val questions = pools.getValue("subj_bio").take(90) +
            pools.getValue("subj_chem").take(45) + pools.getValue("subj_phys").take(45)

        assertEquals("Fixture needs 180 real distinct questions", 180, questions.size)

        val assessmentId = "test_valid_neet_720_full_mock"

        db.assessmentDao().insertAssessment(
            AssessmentDefinitionEntity(
                id = assessmentId,
                title = "Regression Test NEET Full Mock",
                subjectId = "subj_combined",
                examType = "NEET",
                assessmentType = AssessmentType.FULL_SYLLABUS_TEST.name,
                selectionMode = "MIXED",
                durationSeconds = 10800,
                questionCount = 180,
                maximumMarks = 720,
                marksPerQuestion = 4,
                negativeMarks = 1,
                isPublished = true
            )
        )

        db.assessmentDao().insertAssessmentQuestions(
            questions.mapIndexed { index, question ->
                AssessmentQuestionEntity(
                    assessmentId = assessmentId,
                    questionId = question.id,
                    orderIndex = index + 1,
                    marks = 4,
                    negativeMarks = 1,
                    conceptId = question.conceptId
                )
            }
        )

        val mission = commandCenterService.dispatchMission(
            "test_mock_valid_student",
            CommandMissionType.SUNDAY_FULL_MOCK
        )

        assertTrue("Valid mock must be executable", mission.isExecutable)
        assertEquals(assessmentId, mission.targetAssessmentId)
        assertEquals(180, mission.questionsCount)
        assertEquals(180, mission.estimatedMinutes)
        assertEquals("assessment_runner", mission.destinationRoute)
        assertEquals(SubjectType.COMBINED, mission.subjectType)
    }

    @Test
    fun test10c_sundayFullMockRejects180QuestionsFromOnlyBiology() = runBlocking {
        // Deliberately malformed published fixture, in-memory only; never a real paper.
        val questions = AceStudentMcqPool.neet(db).getValue("subj_bio").take(180)
        assertEquals("Fixture needs 180 distinct Biology questions", 180, questions.map { it.id }.distinct().size)
        val assessmentId = "test_invalid_neeet_bio_only_full_mock"
        db.assessmentDao().insertAssessment(AssessmentDefinitionEntity(
            id = assessmentId, title = "Synthetic invalid full mock", subjectId = "subj_combined",
            examType = "NEET", assessmentType = AssessmentType.FULL_SYLLABUS_TEST.name,
            selectionMode = "MIXED", durationSeconds = 10800, questionCount = 180,
            maximumMarks = 720, marksPerQuestion = 4, negativeMarks = 1, isPublished = true
        ))
        db.assessmentDao().insertAssessmentQuestions(questions.mapIndexed { index, question ->
            AssessmentQuestionEntity(assessmentId = assessmentId, questionId = question.id,
                orderIndex = index + 1, marks = 4, negativeMarks = 1, conceptId = question.conceptId)
        })
        val mission = commandCenterService.dispatchMission("test_invalid_mock", CommandMissionType.SUNDAY_FULL_MOCK)
        assertFalse("180 Biology questions must not qualify as a full NEET mock", mission.isExecutable)
        assertNull(mission.targetAssessmentId)
        assertEquals(0, mission.questionsCount)
    }

    @Test
    fun test11_emptyMistakesMissionQuestionCountZeroIntegrity() = runBlocking {
        val studentId = "test_zero_mistakes_student"
        // Ensure no attempts or mistakes exist for this student
        val mission = commandCenterService.dispatchMission(studentId, CommandMissionType.MISTAKE_RECOVERY)

        assertEquals("When no mistakes exist, questionsCount must equal questionIds size",
            mission.questionIds.size, mission.questionsCount)
        if (mission.questionIds.isEmpty()) {
            assertEquals(0, mission.questionsCount)
            assertFalse("Mission without questions should not be executable", mission.isExecutable)
        }
    }
}
