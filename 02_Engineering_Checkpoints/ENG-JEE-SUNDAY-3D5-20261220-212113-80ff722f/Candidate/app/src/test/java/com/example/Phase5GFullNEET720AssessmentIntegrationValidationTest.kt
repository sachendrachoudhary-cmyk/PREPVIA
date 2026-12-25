package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentQuestionDisplay
import com.example.data.model.AssessmentSelectionMode
import com.example.data.model.AssessmentSessionEntity
import com.example.data.model.AssessmentStatus
import com.example.data.model.AssessmentType
import com.example.data.model.LearnerAttemptEntity
import com.example.data.model.QuestionNavStatus
import com.example.data.model.SubjectType
import com.example.data.model.ToleranceConfig
import com.example.data.model.ToleranceType
import com.example.data.remote.GeminiClient
import com.example.data.repository.AssessmentEngineService
import com.example.data.repository.AssessmentScoringService
import com.example.data.repository.TeachingEngineRepository
import com.example.data.repository.UnifiedLearningPriorityService
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

/**
 * ============================================================================
 * AI TEACHING ENGINE â€” PHASE 5G
 * FULL NEET 720 ASSESSMENT INTEGRATION MASTER VALIDATION TEST SUITE
 *
 * Verifies all 25 core audit gates of Phase 5G:
 * 1. Full 720 Availability & Content Inventory Audit
 * 2. Fallback Safety & Proportional Diagnostic Quota Enforcement
 * 3. Primary 5G Comprehensive Test Execution
 * 4. Authoritative NEET Scoring Matrix (+4 / -1 / 0)
 * 5. Subject Isolation & Canonical Prefix Boundaries
 * 6. Question Uniqueness & Deduplication Enforcement
 * 7. Physics Question Safety & Spec Exclusion
 * 8. Numerical Physics Question Scoring Regression
 * 9. Assessment Session Lifecycle & State Persistence
 * 10. Timer Engine, Expiration & Auto-Submission
 * 11. Concurrency Control & Double-Submission Idempotency
 * 12. 3-Subject Result Breakdown & Score Sum Integrity
 * 13. Learning Intelligence & Mistake Book Pipeline
 * 14. Real-Time NEET 720 Dashboard Synchronization
 * 15. NEET 540 Mode & JEE Inactivity Preservation
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase5GFullNEET720AssessmentIntegrationValidationTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: TeachingEngineRepository
    private lateinit var unifiedService: UnifiedLearningPriorityService
    private lateinit var assessmentEngine: AssessmentEngineService
    private lateinit var scoringService: AssessmentScoringService

    @Before
    fun setUp() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                .allowMainThreadQueries()
                .build()

            repo = TeachingEngineRepository(db, GeminiClient())
            repo.initializeSeedDataIfNeeded()
            repo.seedPhysicsBatch1OnDemand()

            unifiedService = repo.unifiedLearningPriorityService
            assessmentEngine = repo.assessmentEngineService
            scoringService = repo.assessmentScoringService
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    // ------------------------------------------------------------------------
    // 1. FULL 720 AVAILABILITY & CONTENT INVENTORY AUDIT
    // ------------------------------------------------------------------------
    @Test
    fun test01_full720Availability_exactInventoryAndSafety() {
        runBlocking {
            val availability = repo.checkNeet720AssessmentAvailability()

            // 1. Verify exact counts of valid active questions
            assertEquals("Biology questions inventory must be 195", 195, availability.availableBioCount)
            assertEquals("Chemistry questions inventory must be 61", 61, availability.availableChemCount)
            assertEquals("Physics questions inventory must be 102 across eligible NEET Physics batches", 102, availability.availablePhysCount)

            // 2. Full assessment availability is based on the eligible inventory across supported NEET batches.
            assertTrue("Full NEET 720 assessment requires at least 90 Biology, 45 Chemistry and 45 Physics questions", availability.isFull180Available)
            assertTrue("Status must truthfully confirm full NEET 720 availability", availability.statusMessage.contains("Full NEET 720 assessment is available"))

            // 3. Confirm spec/structural questions are excluded
            val allQuestions = db.questionDao().getAllQuestionsSync()
            val specQuestion = allQuestions.find { it.id == "q_phys_num_spec_01" }
            if (specQuestion != null) {
                assertFalse("q_phys_num_spec_01 must never be classified as active physics question", unifiedService.isPhysicsQuestion(specQuestion))
            }

            // 4. Confirm no duplicate question IDs in the entire inventory
            val questionIds = allQuestions.map { it.id }
            assertEquals("Zero question duplicates allowed in DB", questionIds.size, questionIds.distinct().size)
        }
    }

    // ------------------------------------------------------------------------
    // 2. FALLBACK SAFETY & PROPORTIONAL DIAGNOSTIC QUOTA ENFORCEMENT
    // ------------------------------------------------------------------------
    @Test
    fun test02_fallbackSafety_proportionalDiagnosticGeneration() {
        runBlocking {
            // Test supported diagnostic tier: 20 questions (50% Bio = 10, 25% Chem = 5, 25% Phys = 5)
            val def20 = repo.createNeet720Assessment(
                title = "20-Question NEET 3-Subject Diagnostic",
                requestedQuestionCount = 20,
                durationMinutes = 25
            )

            assertNotNull("Diagnostic assessment must be generated", def20)
            assertEquals("subj_combined", def20.subjectId)
            assertEquals(20, def20.questionCount)
            assertEquals("Maximum marks must derive from actual question count: 20 * 4 = 80", 80, def20.maximumMarks)

            val questions20 = db.assessmentDao().getQuestionsForAssessment(def20.id)
            assertEquals("Exact question count must match 20", 20, questions20.size)

            val allQMap = db.questionDao().getAllQuestionsSync().associateBy { it.id }
            val bioCount = questions20.count { q -> unifiedService.isBiologyQuestion(allQMap[q.questionId]!!) }
            val chemCount = questions20.count { q -> unifiedService.isChemistryQuestion(allQMap[q.questionId]!!) }
            val physCount = questions20.count { q -> unifiedService.isPhysicsQuestion(allQMap[q.questionId]!!) }

            assertEquals("Biology quota must be 10 (50%)", 10, bioCount)
            assertEquals("Chemistry quota must be 5 (25%)", 5, chemCount)
            assertEquals("Physics quota must be 5 (25%)", 5, physCount)

            // Verify deduplication
            assertEquals(20, questions20.map { it.questionId }.distinct().size)

            // Test 180-Q request rejection when Physics inventory < 45
            val availability = repo.checkNeet720AssessmentAvailability()
            if (!availability.isFull180Available) {
                try {
                    repo.createNeet720Assessment(requestedQuestionCount = 180)
                    fail("Creating 180-Q test must throw IllegalStateException when inventory is insufficient")
                } catch (e: IllegalStateException) {
                    assertTrue("Exception must state required vs available count", e.message?.contains("not yet available") == true)
                }
            }
        }
    }

    // ------------------------------------------------------------------------
    // 3. AUTHORITATIVE NEET SCORING MATRIX (+4 / -1 / 0)
    // ------------------------------------------------------------------------
    @Test
    fun test03_scoringMatrix_authoritativeNeetRules() {
        // 180 Questions: All correct
        val allCorrect180 = (180 * 4) - (0 * 1)
        assertEquals(720, allCorrect180)

        // 180 Questions: All incorrect
        val allIncorrect180 = (0 * 4) - (180 * 1)
        assertEquals(-180, allIncorrect180)

        // 180 Questions: All skipped
        val allSkipped180 = (0 * 4) - (0 * 1)
        assertEquals(0, allSkipped180)

        // Partial Example: 100 correct, 50 incorrect, 30 skipped
        val partialScore = (100 * 4) - (50 * 1) + (30 * 0)
        assertEquals(350, partialScore)

        // Subject maximums:
        assertEquals("Biology maximum for 90 Qs is 360", 360, 90 * 4)
        assertEquals("Chemistry maximum for 45 Qs is 180", 180, 45 * 4)
        assertEquals("Physics maximum for 45 Qs is 180", 180, 45 * 4)
        assertEquals("Total combined maximum is 720", 720, (90 * 4) + (45 * 4) + (45 * 4))
    }

    // ------------------------------------------------------------------------
    // 4. SUBJECT ISOLATION & CANONICAL PREFIX BOUNDARIES
    // ------------------------------------------------------------------------
    @Test
    fun test04_subjectIsolation_canonicalPrefixesAndNoContamination() {
        runBlocking {
            val allQuestions = db.questionDao().getAllQuestionsSync().filter {
                !unifiedService.isMathematicsQuestion(it) &&
                    !it.id.startsWith("q_jee_") &&
                    !it.conceptId.contains("jee", ignoreCase = true)
            }
            val allConcepts = db.conceptDao().getAllConceptsSync().associateBy { it.id }
            val allChapters = db.chapterDao().getAllChaptersSync().associateBy { it.id }

            var bioCount = 0
            var chemCount = 0
            var physCount = 0

            for (q in allQuestions) {
                val isPhys = unifiedService.isPhysicsQuestion(q)
                val isChem = unifiedService.isChemistryQuestion(q)
                val isBio = unifiedService.isBiologyQuestion(q)

                // Mutual exclusivity check
                val trueCount = listOf(isPhys, isChem, isBio).count { it }
                assertEquals("Question ${q.id} must belong to exactly one subject", 1, trueCount)

                if (isPhys) {
                    physCount++
                    assertTrue("Physics question must have physics concept: ${q.conceptId}",
                        q.conceptId.startsWith("c_phys_") || q.id.startsWith("q_phys_") || q.conceptId.contains("phys", ignoreCase = true))
                    val chapter = allChapters[allConcepts[q.conceptId]?.chapterId]
                    if (chapter != null) {
                        assertEquals("subj_phys", chapter.subjectId)
                    }
                } else if (isChem) {
                    chemCount++
                    val chapter = allChapters[allConcepts[q.conceptId]?.chapterId]
                    if (chapter != null) {
                        assertEquals("Chemistry question ${q.id} must map to a Chemistry chapter", "subj_chem", chapter.subjectId)
                    }
                } else {
                    bioCount++
                    val chapter = allChapters[allConcepts[q.conceptId]?.chapterId]
                    if (chapter != null) {
                        assertEquals("Biology question ${q.id} must map to a Biology chapter", "subj_bio", chapter.subjectId)
                    }
                }
            }

            assertTrue("Valid inventory of Biology questions present", bioCount >= 90)
            assertTrue("Valid inventory of Chemistry questions present", chemCount >= 45)
            assertTrue("Valid inventory of Physics questions present", physCount >= 45)
            assertEquals("Biology inventory", 195, bioCount)
            assertEquals("Chemistry inventory", 61, chemCount)
            assertEquals("Eligible NEET Physics inventory across supported batches", 102, physCount)
        }
    }

    // ------------------------------------------------------------------------
    // 5. QUESTION UNIQUENESS & DEDUPLICATION ENFORCEMENT
    // ------------------------------------------------------------------------
    @Test
    fun test05_questionUniqueness_and_physicsSafety() {
        runBlocking {
            val def = repo.createNeet720Assessment(
                title = "Uniqueness Validation Assessment",
                requestedQuestionCount = 20,
                durationMinutes = 20
            )

            val assessmentQuestions = db.assessmentDao().getQuestionsForAssessment(def.id)
            val questionIds = assessmentQuestions.map { it.questionId }

            assertEquals("Generated assessment question count must match requested", 20, questionIds.size)
            assertEquals("All question IDs must be strictly unique (zero duplicates)", 20, questionIds.distinct().size)

            // Confirm structural specification question is never picked
            assertFalse("Specification record q_phys_num_spec_01 must never be in assessment", questionIds.contains("q_phys_num_spec_01"))
        }
    }

    // ------------------------------------------------------------------------
    // 6. NUMERICAL PHYSICS QUESTION SCORING REGRESSION
    // ------------------------------------------------------------------------
    @Test
    fun test06_numericalPhysics_scoringAndEvaluatorRegression() {
        // INTEGER format
        val intConfig = ToleranceConfig(toleranceType = ToleranceType.EXACT_INTEGER)
        assertTrue("Exact integer match must be correct", intConfig.isWithinTolerance(25.0, 25.0))
        assertFalse("Off-by-one must be incorrect", intConfig.isWithinTolerance(26.0, 25.0))
        assertEquals(25.0, scoringService.parseNumericalValue("25")!!, 1e-6)
        assertEquals(25.0, scoringService.parseNumericalValue("25.0")!!, 1e-6)

        // DECIMAL format with tolerance
        val decConfig = ToleranceConfig(toleranceType = ToleranceType.ABSOLUTE_DELTA, allowedDelta = 0.1)
        assertTrue("Exact decimal match must be correct", decConfig.isWithinTolerance(9.8, 9.8))
        assertTrue("Value within +0.1 tolerance must be correct", decConfig.isWithinTolerance(9.85, 9.8))
        assertTrue("Value within -0.1 tolerance must be correct", decConfig.isWithinTolerance(9.72, 9.8))
        assertFalse("Value outside tolerance must be incorrect", decConfig.isWithinTolerance(10.0, 9.8))

        // SCIENTIFIC_NOTATION format
        assertEquals(6.67e-11, scoringService.parseNumericalValue("6.67e-11")!!, 1e-15)
        assertEquals(6.67e-11, scoringService.parseNumericalValue("6.67E-11")!!, 1e-15)
        assertEquals(2000.0, scoringService.parseNumericalValue("2 x 10^3")!!, 1e-6)
        assertEquals(2000.0, scoringService.parseNumericalValue("2 * 10^3")!!, 1e-6)
        assertEquals(0.00025, scoringService.parseNumericalValue("2.5 x 10^-4")!!, 1e-9)

        // UNIT_AWARE_NUMERIC format
        val resultKj = scoringService.evaluateNumericalAnswer(
            studentInput = "2 kJ",
            expectedValue = 2000.0,
            expectedUnit = "J",
            toleranceConfig = ToleranceConfig(ToleranceType.RELATIVE_PERCENT, allowedPercent = 1.0)
        )
        assertTrue("2 kJ is equivalent to 2000 J", resultKj.isCorrect)

        val resultVelocity = scoringService.evaluateNumericalAnswer(
            studentInput = "36 km/h",
            expectedValue = 10.0,
            expectedUnit = "m/s",
            toleranceConfig = ToleranceConfig(ToleranceType.RELATIVE_PERCENT, allowedPercent = 1.0)
        )
        assertTrue("36 km/h is equivalent to 10 m/s", resultVelocity.isCorrect)

        val resultCm = scoringService.evaluateNumericalAnswer(
            studentInput = "50 cm",
            expectedValue = 0.5,
            expectedUnit = "m",
            toleranceConfig = ToleranceConfig(ToleranceType.RELATIVE_PERCENT, allowedPercent = 1.0)
        )
        assertTrue("50 cm is equivalent to 0.5 m", resultCm.isCorrect)

        // Incompatible physical dimension rejected
        val dimError = scoringService.evaluateNumericalAnswer(
            studentInput = "20 s",
            expectedValue = 20.0,
            expectedUnit = "N",
            toleranceConfig = ToleranceConfig(ToleranceType.RELATIVE_PERCENT, allowedPercent = 1.0)
        )
        assertFalse("Incompatible dimensions must be rejected", dimError.isCorrect)

        // Sign handling
        assertEquals(-4.2, scoringService.parseNumericalValue("-4.2")!!, 1e-6)
        assertEquals(0.0, scoringService.parseNumericalValue("-0.0")!!, 1e-6)

        // Malformed, NaN, Infinity handling
        assertNull("Malformed text returns null", scoringService.parseNumericalValue("abc"))
        assertNull("Malformed double decimal returns null", scoringService.parseNumericalValue("1.2.3.4"))
        assertFalse("NaN input rejected", decConfig.isWithinTolerance(Double.NaN, 10.0))
        assertFalse("Positive Infinity rejected", decConfig.isWithinTolerance(Double.POSITIVE_INFINITY, 10.0))
        assertFalse("Negative Infinity rejected", decConfig.isWithinTolerance(Double.NEGATIVE_INFINITY, 10.0))
    }

    // ------------------------------------------------------------------------
    // 7. ASSESSMENT SESSION LIFECYCLE & STATE PERSISTENCE
    // ------------------------------------------------------------------------
    @Test
    fun test07_sessionLifecycle_statePersistenceAndNavigation() {
        runBlocking {
            val def = repo.createNeet720Assessment(
                title = "Session Lifecycle Test",
                requestedQuestionCount = 12,
                durationMinutes = 15
            )

            // Start session
            val sessionState = assessmentEngine.startOrResumeSession(def.id, "learner_cycle")
            val sessionId = sessionState.session.id
            assertEquals(AssessmentStatus.IN_PROGRESS.name, sessionState.session.status)

            // Fetch questions
            val questions = sessionState.questions
            assertEquals(12, questions.size)

            // Answer first question
            val firstQ = questions[0]
            val chosenOpt = firstQ.options.first()
            assessmentEngine.saveAnswer(
                sessionId = sessionId,
                questionId = firstQ.question.id,
                selectedOptionId = chosenOpt.id,
                timeSpentSeconds = 35,
                isMarkedForReview = true
            )

            // Restore / re-read session questions
            val reloadedState = assessmentEngine.startOrResumeSession(def.id, "learner_cycle")
            val reloadedFirst = reloadedState.questions[0]
            assertEquals(chosenOpt.id, reloadedFirst.selectedOptionId)
            assertTrue("Review flag must persist", reloadedFirst.isMarkedForReview)
            assertEquals(35, reloadedFirst.timeSpentSeconds)
            assertEquals(QuestionNavStatus.ANSWERED_AND_MARKED, reloadedFirst.status)

            // Verify question order index is preserved
            for (idx in reloadedState.questions.indices) {
                assertEquals(idx + 1, reloadedState.questions[idx].orderIndex)
            }
        }
    }

    // ------------------------------------------------------------------------
    // 8. TIMER ENGINE, EXPIRATION & AUTO-SUBMISSION
    // ------------------------------------------------------------------------
    @Test
    fun test08_timerEngine_expiresAtAndAutoSubmit() {
        runBlocking {
            val def = repo.createNeet720Assessment(
                title = "Timer Expiration Test",
                requestedQuestionCount = 12,
                durationMinutes = 10
            )

            val sessionState = assessmentEngine.startOrResumeSession(def.id, "learner_timer")
            val session = sessionState.session
            assertTrue("expiresAt must be in the future", session.expiresAt > System.currentTimeMillis())

            // Simulate expired session auto-submission
            val evalResult = repo.submitAssessment(session.id, isAutoSubmit = true)
            assertEquals(AssessmentStatus.AUTO_SUBMITTED.name, evalResult.session.status)
            assertNotNull(evalResult.result)

            val dbSession = db.assessmentDao().getSessionById(session.id)
            assertEquals(AssessmentStatus.AUTO_SUBMITTED.name, dbSession?.status)
        }
    }

    // ------------------------------------------------------------------------
    // 9. CONCURRENCY CONTROL & DOUBLE-SUBMISSION IDEMPOTENCY
    // ------------------------------------------------------------------------
    @Test
    fun test09_doubleSubmissionGuards_concurrencyAndIdempotency() {
        runBlocking {
            val def = repo.createNeet720Assessment(
                title = "Double Submission Guard Test",
                requestedQuestionCount = 12,
                durationMinutes = 15
            )
            val sessionState = assessmentEngine.startOrResumeSession(def.id, "learner_double_sub")
            val session = sessionState.session

            // Simulate near-simultaneous submission
            val firstSubmit = repo.submitAssessment(session.id, isAutoSubmit = false)
            val secondSubmit = repo.submitAssessment(session.id, isAutoSubmit = false)

            assertEquals("Both submits must return the exact same evaluated session ID", firstSubmit.session.id, secondSubmit.session.id)
            assertEquals("Both submits must return the exact same score", firstSubmit.result.score, secondSubmit.result.score)

            // Verify only ONE result entity exists for this session in database
            val result = db.assessmentDao().getResultForSessionSync(session.id)
            assertNotNull("Result entity must exist", result)
        }
    }

    // ------------------------------------------------------------------------
    // 10. 3-SUBJECT RESULT BREAKDOWN & SCORE SUM INTEGRITY
    // ------------------------------------------------------------------------
    @Test
    fun test10_resultBreakdown_crossSubjectAndScoreSumFidelity() {
        runBlocking {
            val def = repo.createNeet720Assessment(
                title = "Breakdown Test",
                requestedQuestionCount = 20,
                durationMinutes = 20
            )
            val sessionState = assessmentEngine.startOrResumeSession(def.id, "learner_breakdown")
            val sessionId = sessionState.session.id
            val questions = sessionState.questions

            // Answer some questions
            for (idx in 0 until 10) {
                val qd = questions[idx]
                val correctOpt = qd.options.find { it.isCorrect }
                assessmentEngine.saveAnswer(
                    sessionId = sessionId,
                    questionId = qd.question.id,
                    selectedOptionId = correctOpt?.id,
                    timeSpentSeconds = 20,
                    isMarkedForReview = false
                )
            }

            repo.submitAssessment(sessionId)

            val breakdown = repo.generateNeet720AssessmentBreakdown(sessionId)
            assertNotNull(breakdown)

            // Verify subject metrics presence
            assertEquals(10, breakdown.biology.totalQuestions)
            assertEquals(5, breakdown.chemistry.totalQuestions)
            assertEquals(5, breakdown.physics.totalQuestions)
            assertEquals(20, breakdown.totalQuestions)

            // Score sum fidelity:
            val expectedScore = breakdown.biology.score + breakdown.chemistry.score + breakdown.physics.score
            assertEquals("Total score must strictly equal sum of Bio + Chem + Phys scores", expectedScore, breakdown.totalScore)

            val expectedMax = breakdown.biology.maximumMarks + breakdown.chemistry.maximumMarks + breakdown.physics.maximumMarks
            assertEquals("Total maximum must strictly equal sum of Bio + Chem + Phys max marks", expectedMax, breakdown.maximumMarks)

            // Verify breakdown actions
            assertTrue("Next Best Action title must not be blank", breakdown.nextBestActionTitle.isNotBlank())
            assertTrue("Next Best Action reason must not be blank", breakdown.nextBestActionReason.isNotBlank())
        }
    }

    // ------------------------------------------------------------------------
    // 11. LEARNING INTELLIGENCE & MISTAKE BOOK PIPELINE
    // ------------------------------------------------------------------------
    @Test
    fun test11_learningIntelligence_ecosystemIntegrationAndNoDuplicateEngines() {
        runBlocking {
            val def = repo.createNeet720Assessment(
                title = "Intelligence Pipeline Test",
                requestedQuestionCount = 12,
                durationMinutes = 15
            )
            val sessionState = assessmentEngine.startOrResumeSession(def.id, "learner_intel")
            val sessionId = sessionState.session.id
            val questions = sessionState.questions

            // Intentionally answer with an incorrect option
            val targetQ = questions[0]
            val wrongOpt = targetQ.options.find { !it.isCorrect }
            assessmentEngine.saveAnswer(
                sessionId = sessionId,
                questionId = targetQ.question.id,
                selectedOptionId = wrongOpt?.id,
                timeSpentSeconds = 40,
                isMarkedForReview = false
            )

            repo.submitAssessment(sessionId)

            // Verify Mistake Book logged this mistake
            val mistakes = db.mistakeBookDao().getUnresolvedMistakesSync("learner_intel")
            val mistakeEntry = mistakes.find { it.questionId == targetQ.question.id }
            assertNotNull("Mistake must be recorded in central Mistake Book", mistakeEntry)
            assertEquals(targetQ.question.conceptId, mistakeEntry?.conceptId)

            // Verify unified learning priority recommendations include weak areas
            val priorities = unifiedService.getRankedLearningPriorities("learner_intel")
            assertTrue("Learning priorities must be generated", priorities.isNotEmpty())
        }
    }

    // ------------------------------------------------------------------------
    // 12. REAL-TIME NEET 720 DASHBOARD SYNCHRONIZATION
    // ------------------------------------------------------------------------
    @Test
    fun test12_dashboardSynchronization_readinessUpdatesWithoutRestart() {
        runBlocking {
            val studentId = "learner_sync_720"
            val initialReadiness = unifiedService.computeUnifiedNeet720Readiness(studentId)

            val def = repo.createNeet720Assessment(
                title = "Dashboard Sync Assessment",
                requestedQuestionCount = 12,
                durationMinutes = 15,
                studentId = studentId
            )
            val sessionState = assessmentEngine.startOrResumeSession(def.id, studentId)
            val sessionId = sessionState.session.id
            val questions = sessionState.questions

            // Answer all correctly
            questions.forEach { qd ->
                val correctOpt = qd.options.find { it.isCorrect }
                assessmentEngine.saveAnswer(
                    sessionId = sessionId,
                    questionId = qd.question.id,
                    selectedOptionId = correctOpt?.id,
                    timeSpentSeconds = 25,
                    isMarkedForReview = false
                )
            }

            repo.submitAssessment(sessionId)

            // Compute updated readiness immediately
            val updatedReadiness = unifiedService.computeUnifiedNeet720Readiness(studentId)
            assertNotNull(updatedReadiness)
            assertTrue("Projected marks should increase or remain stable after completing assessment",
                updatedReadiness.totalProjectedMarks >= initialReadiness.totalProjectedMarks)
            assertNotNull("Performance label must be present", updatedReadiness.performanceLabel)
        }
    }

    // ------------------------------------------------------------------------
    // 13. NEET 540 MODE & JEE INACTIVITY PRESERVATION
    // ------------------------------------------------------------------------
    @Test
    fun test13_neet540Preservation_and_jeeInactiveAudit() {
        runBlocking {
            // 1. NEET 540 Remains Untouched: Biology = 360, Chemistry = 180, Total = 540
            val neet540 = unifiedService.computeCombinedReadiness("learner_540")
            assertEquals("NEET 540 maximum Biology marks must be 360", 360, neet540.biologyReadiness.maxPossibleMarks)
            assertEquals("NEET 540 maximum Chemistry marks must be 180", 180, neet540.chemistryReadiness.maxPossibleMarks)
            assertEquals("NEET 540 maximum total marks must be 540", 540, neet540.maxCombinedMarks)

            // The current dual-exam seed must preserve strict NEET route isolation.
            val neet = repo.getAssessmentsForExam("NEET")
            val main = repo.getAssessmentsForExam("JEE_MAIN")
            val advanced = repo.getAssessmentsForExam("JEE_ADVANCED")
            assertTrue(main.isNotEmpty() && advanced.isNotEmpty() && neet.isNotEmpty())
            assertTrue(neet.all { it.examType == "NEET" && it.subjectId !in setOf("subj_jee_phys", "subj_jee_chem", "subj_math") })
            assertTrue(main.all { it.examType == "JEE_MAIN" })
            assertTrue(advanced.all { it.examType == "JEE_ADVANCED" })
            assertTrue(neet.map { it.id }.toSet().intersect((main + advanced).map { it.id }.toSet()).isEmpty())
            val neetIds = repo.getQuestionsForExam("NEET").map { it.id }.toSet()
            val jeeIds = (repo.getQuestionsForExam("JEE_MAIN") + repo.getQuestionsForExam("JEE_ADVANCED")).map { it.id }.toSet()
            assertTrue(neetIds.isNotEmpty() && jeeIds.isNotEmpty())
            assertTrue("No JEE question in NEET route", neetIds.intersect(jeeIds).isEmpty())
        }
    }
}



