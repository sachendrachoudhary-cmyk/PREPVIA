package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.AdaptiveDifficulty
import com.example.data.model.AdaptiveTeachingMode
import com.example.data.model.ChemistrySubDiscipline
import com.example.data.model.ConceptKnowledgeState
import com.example.data.model.ConfidenceCalibrationType
import com.example.data.model.LearnerAttemptEntity
import com.example.data.model.LearnerConceptStateEntity
import com.example.data.model.MistakeDiagnosisEntity
import com.example.data.model.RetentionStateEntity
import com.example.data.model.SubjectType
import com.example.data.remote.GeminiClient
import com.example.data.repository.AITeacherAgent
import com.example.data.repository.AdaptiveMasteryService
import com.example.data.repository.AdaptiveMistakeDiagnosisService
import com.example.data.repository.AdaptivePrerequisiteService
import com.example.data.repository.AdaptiveQuestionSelectionService
import com.example.data.repository.AdaptiveReadinessService
import com.example.data.repository.AdaptiveSpacedRepetitionService
import com.example.data.repository.AssessmentEngineService
import com.example.data.repository.AssessmentQuestionSelectionService
import com.example.data.repository.AssessmentScoringService
import com.example.data.repository.TeachingEngineRepository
import com.example.data.repository.UnifiedLearningPriorityService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
 * AI TEACHING ENGINE — PHASE 4E
 * UNIFIED NEET BIOLOGY + CHEMISTRY LEARNING INTELLIGENCE & STUDENT EXPERIENCE
 * MASTER VALIDATION SUITE
 *
 * Verifies all 38+ critical capabilities:
 * 1. Unified Subject Model (Biology, Chemistry, Future Physics/Math extensibility)
 * 2. Multi-Subject Readiness & Projected NEET Scores (Biology 360, Chemistry 180, Combined 540)
 * 3. Honest Labeling & Zero-Data State Handling (No hallucinations, projectedMarks = 0)
 * 4. Deterministic Learning Priority Engine & Subject Balancing
 * 5. Cross-Subject "Today's Study Plan" (Recovery, Concept, Practice, Revision, Test)
 * 6. Comprehensive Chapter Readiness Matrix across 47 Curriculum Chapters (32 Bio + 15 Chem)
 * 7. Mixed Biology + Chemistry Assessment Engine & Result Breakdown
 * 8. Mistake Book Unification & Cross-Subject Behavioral Patterns (Overconfidence, Careless, Unit errors)
 * 9. Unified Spaced Revision & Rapid Recall (30s, 2m, 5m)
 * 10. Grounded AI Teacher Cross-Subject Routing & Strict Trust Boundary
 * 11. Learning Trends & Real-Activity Study Streaks
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase4EUnifiedLearningIntelligenceValidationTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: TeachingEngineRepository
    private lateinit var unifiedService: UnifiedLearningPriorityService
    private lateinit var aiTeacherAgent: AITeacherAgent

    @Before
    fun setUp() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        repo = TeachingEngineRepository(db, GeminiClient())
        repo.initializeSeedDataIfNeeded()

        unifiedService = repo.unifiedLearningPriorityService
        aiTeacherAgent = AITeacherAgent(
            db = db,
            masteryService = repo.adaptiveMasteryService,
            mistakeDiagnosisService = repo.adaptiveMistakeDiagnosisService,
            prerequisiteService = repo.adaptivePrerequisiteService,
            spacedRepetitionService = repo.adaptiveSpacedRepetitionService,
            questionSelectionService = repo.adaptiveQuestionSelectionService,
            readinessService = repo.adaptiveReadinessService,
            strategyService = repo.teachingStrategyService,
            nextBestActionService = repo.nextBestActionService,
            geminiClient = GeminiClient()
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    // ========================================================================
    // TEST 1: UNIFIED SUBJECT MODEL & FUTURE COMPATIBILITY
    // ========================================================================
    @Test
    fun test01_UnifiedSubjectModel_ResolutionAndFutureCompatibility() {
        assertEquals(SubjectType.BIOLOGY, SubjectType.fromId("subj_bio"))
        assertEquals(SubjectType.BIOLOGY, SubjectType.fromId("BIOLOGY"))
        assertEquals(SubjectType.CHEMISTRY, SubjectType.fromId("subj_chem"))
        assertEquals(SubjectType.CHEMISTRY, SubjectType.fromId("CHEMISTRY"))
        assertEquals(SubjectType.PHYSICS, SubjectType.fromId("subj_phys"))
        assertEquals(SubjectType.MATHEMATICS, SubjectType.fromId("subj_math"))
        assertEquals(SubjectType.COMBINED, SubjectType.fromId("subj_combined"))

        assertEquals(360, SubjectType.BIOLOGY.maxNeetMarks)
        assertEquals(180, SubjectType.CHEMISTRY.maxNeetMarks)
        assertEquals(540, SubjectType.COMBINED.maxNeetMarks)
    }

    // ========================================================================
    // TEST 2: HONEST READINESS FOR FIRST-TIME STUDENT (ZERO DATA)
    // ========================================================================
    @Test
    fun test02_HonestReadiness_FirstTimeStudent_ZeroData() = runBlocking {
        val studentId = "new_aspirant_001"
        val bioReadiness = unifiedService.computeBiologyReadiness(studentId)
        val chemReadiness = unifiedService.computeChemistryReadiness(studentId)
        val combined = unifiedService.computeCombinedReadiness(studentId)

        assertFalse(bioReadiness.isDataSufficient)
        assertEquals(0, bioReadiness.projectedMarks)
        assertEquals(360, bioReadiness.maxPossibleMarks)
        assertEquals("Not enough performance data yet.", bioReadiness.performanceLabel)

        assertFalse(chemReadiness.isDataSufficient)
        assertEquals(0, chemReadiness.projectedMarks)
        assertEquals(180, chemReadiness.maxPossibleMarks)
        assertEquals("Not enough performance data yet.", chemReadiness.performanceLabel)

        assertFalse(combined.isDataSufficient)
        assertEquals(0, combined.combinedProjectedMarks)
        assertEquals(540, combined.maxCombinedMarks)
        assertEquals("Not enough performance data yet.", combined.performanceLabel)
    }

    // ========================================================================
    // TEST 3: BIOLOGY-ONLY ACTIVE STUDENT PROGRESS & READINESS
    // ========================================================================
    @Test
    fun test03_BiologyOnlyStudent_ReadinessAndScoreProjection() = runBlocking {
        val studentId = "bio_focused_student"

        // Seed 10 Biology attempts with 80% accuracy
        val bioConcepts = db.conceptDao().getAllConceptsSync().filter { !it.chapterId.contains("chem", ignoreCase = true) }
        val sampleBioConcept = bioConcepts.first()
        val bioQuestions = db.questionDao().getAllQuestionsSync().filter { !it.conceptId.contains("chem", ignoreCase = true) }
        val sampleQuestion = bioQuestions.first()

        for (i in 1..10) {
            db.learnerDao().insertAttempt(
                LearnerAttemptEntity(
                    studentId = studentId,
                    questionId = sampleQuestion.id,
                    conceptId = sampleBioConcept.id,
                    selectedOptionId = "opt_1",
                    isCorrect = i <= 8,
                    createdAt = System.currentTimeMillis()
                )
            )
        }

        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                studentId = studentId,
                conceptId = sampleBioConcept.id,
                masteryScore = 80.0,
                state = "STRONG",
                learningAttempts = 10,
                updatedAt = System.currentTimeMillis()
            )
        )

        val bioReadiness = unifiedService.computeBiologyReadiness(studentId)
        val chemReadiness = unifiedService.computeChemistryReadiness(studentId)
        val combined = unifiedService.computeCombinedReadiness(studentId)

        assertTrue("Biology readiness must be sufficient", bioReadiness.isDataSufficient)
        assertTrue("Biology projected marks must be > 0", bioReadiness.projectedMarks > 0)
        assertEquals(360, bioReadiness.maxPossibleMarks)

        // Chemistry must remain honestly insufficient
        assertFalse("Chemistry must have no activity", chemReadiness.isDataSufficient)
        assertEquals(0, chemReadiness.projectedMarks)

        // Combined must reflect Biology performance + Chemistry gap
        assertTrue("Combined readiness should recognize active Biology", combined.isDataSufficient)
        assertEquals(bioReadiness.projectedMarks, combined.combinedProjectedMarks)
        assertEquals(SubjectType.CHEMISTRY, combined.prioritizedSubject)
    }

    // ========================================================================
    // TEST 4: CHEMISTRY-ONLY ACTIVE STUDENT WITH SUB-DISCIPLINES
    // ========================================================================
    @Test
    fun test04_ChemistryOnlyStudent_SubDisciplineProgress() = runBlocking {
        val studentId = "chem_focused_student"

        // Seed attempts across Physical, Inorganic, Organic
        val chemConcepts = db.conceptDao().getAllConceptsSync().filter { it.chapterId.contains("chem", ignoreCase = true) }
        val physicalConcept = chemConcepts.first { ChemistrySubDiscipline.fromChapterId(it.chapterId) == ChemistrySubDiscipline.PHYSICAL }
        val inorganicConcept = chemConcepts.first { ChemistrySubDiscipline.fromChapterId(it.chapterId) == ChemistrySubDiscipline.INORGANIC }
        val organicConcept = chemConcepts.first { ChemistrySubDiscipline.fromChapterId(it.chapterId) == ChemistrySubDiscipline.ORGANIC }

        val chemQuestions = db.questionDao().getAllQuestionsSync().filter { it.conceptId.contains("chem", ignoreCase = true) }

        listOf(physicalConcept, inorganicConcept, organicConcept).forEachIndexed { idx, concept ->
            val chemQ = chemQuestions.firstOrNull { it.conceptId == concept.id } ?: chemQuestions.first()
            for (i in 1..5) {
                db.learnerDao().insertAttempt(
                    LearnerAttemptEntity(
                        studentId = studentId,
                        questionId = chemQ.id,
                        conceptId = concept.id,
                        selectedOptionId = "opt_1",
                        isCorrect = i <= 4,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
            db.learnerConceptStateDao().insertOrUpdateState(
                LearnerConceptStateEntity(
                    studentId = studentId,
                    conceptId = concept.id,
                    masteryScore = 85.0,
                    state = "MASTERED",
                    learningAttempts = 5,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }

        val chemReadiness = unifiedService.computeChemistryReadiness(studentId)

        assertTrue(chemReadiness.isDataSufficient)
        assertTrue(chemReadiness.projectedMarks > 0)
        assertEquals(180, chemReadiness.maxPossibleMarks)
        assertEquals(3, chemReadiness.chemistrySubDisciplines.size)

        val physicalSub = chemReadiness.chemistrySubDisciplines.find { it.subDiscipline == ChemistrySubDiscipline.PHYSICAL }
        assertNotNull(physicalSub)
        assertEquals(1, physicalSub!!.studiedConcepts)
        assertEquals(1, physicalSub.masteredConcepts)
        assertEquals(80.0, physicalSub.accuracyPct, 0.5)
    }

    // ========================================================================
    // TEST 5: DETERMINISTIC LEARNING PRIORITY ENGINE & SUBJECT BALANCING
    // ========================================================================
    @Test
    fun test05_LearningPriorityEngine_SubjectBalancing() = runBlocking {
        val studentId = "imbalanced_student"

        // Student is strong in Biology (88%) but weak in Chemistry (30%)
        val bioConcepts = db.conceptDao().getAllConceptsSync().filter { !it.chapterId.contains("chem", ignoreCase = true) }
        val chemConcepts = db.conceptDao().getAllConceptsSync().filter { it.chapterId.contains("chem", ignoreCase = true) }

        val allQuestions = db.questionDao().getAllQuestionsSync()
        val qBio = allQuestions.first { !it.conceptId.contains("chem", ignoreCase = true) }
        val qChem = allQuestions.first { it.conceptId.contains("chem", ignoreCase = true) }

        // Boost Biology
        bioConcepts.take(5).forEach { c ->
            db.learnerConceptStateDao().insertOrUpdateState(
                LearnerConceptStateEntity(
                    studentId = studentId,
                    conceptId = c.id,
                    masteryScore = 88.0,
                    state = "MASTERED",
                    learningAttempts = 10,
                    updatedAt = System.currentTimeMillis()
                )
            )
            for (i in 1..5) {
                db.learnerDao().insertAttempt(LearnerAttemptEntity(studentId = studentId, questionId = qBio.id, conceptId = c.id, selectedOptionId = "opt_1", isCorrect = true, createdAt = System.currentTimeMillis()))
            }
        }

        // Add low mastery & critical mistake in Chemistry
        val weakChem = chemConcepts.first()
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                studentId = studentId,
                conceptId = weakChem.id,
                masteryScore = 30.0,
                state = "WEAK",
                learningAttempts = 5,
                updatedAt = System.currentTimeMillis()
            )
        )
        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                id = UUID.randomUUID().toString(),
                questionId = qChem.id,
                conceptId = weakChem.id,
                studentId = studentId,
                selectedOptionId = "opt_wrong",
                rootCause = "CONCEPTUAL_MISUNDERSTANDING",
                severity = "CRITICAL",
                misconceptionIdentified = "Confusion in Gibbs Free Energy and Spontaneity Criteria",
                evidenceText = "Selected non-spontaneous when delta G is negative",
                recoveryStatus = "DIAGNOSED",
                diagnosedAt = System.currentTimeMillis()
            )
        )

        val priorities = unifiedService.getRankedLearningPriorities(studentId)
        val (nextBestAction, secondary) = unifiedService.getNextBestAction(studentId)

        assertFalse("Priorities list must not be empty", priorities.isEmpty())
        assertEquals("Top priority must be Chemistry due to critical mistake + subject balancing", SubjectType.CHEMISTRY, nextBestAction.subjectType)
        assertEquals("RECOVER_MISTAKE", nextBestAction.recommendedAction)
        assertEquals("CRITICAL", nextBestAction.urgency)
        assertTrue(nextBestAction.priorityScore >= 95.0)
    }

    // ========================================================================
    // TEST 6: CROSS-SUBJECT TODAY'S STUDY PLAN
    // ========================================================================
    @Test
    fun test06_CrossSubjectTodaysStudyPlan_Generation() = runBlocking {
        val studentId = "daily_study_student"

        // New student plan
        val emptyPlan = unifiedService.generateDailyStudyPlan("brand_new_student")
        assertFalse(emptyPlan.isPersonalized)
        assertEquals("Build your study history to unlock a personalized plan.", emptyPlan.statusMessage)

        // Active student plan
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val bioConcept = allConcepts.first { !it.chapterId.contains("chem", ignoreCase = true) }
        val chemConcept = allConcepts.first { it.chapterId.contains("chem", ignoreCase = true) }

        // Add overdue revision
        db.retentionStateDao().insertOrUpdateRetention(
            RetentionStateEntity(
                studentId = studentId,
                conceptId = bioConcept.id,
                recallStage = 1,
                retentionScore = 40.0,
                riskLevel = "HIGH",
                lastRecallTime = System.currentTimeMillis() - 172800000L,
                nextScheduledRecall = System.currentTimeMillis() - 86400000L, // 1 day overdue
                updatedAt = System.currentTimeMillis()
            )
        )

        // Add low mastery in Chemistry
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                studentId = studentId,
                conceptId = chemConcept.id,
                masteryScore = 42.0,
                state = "DEVELOPING",
                learningAttempts = 6,
                updatedAt = System.currentTimeMillis()
            )
        )

        val chemQuestions = db.questionDao().getAllQuestionsSync().filter { it.conceptId.contains("chem", ignoreCase = true) }
        val qChemStudy = chemQuestions.firstOrNull { it.conceptId == chemConcept.id } ?: chemQuestions.first()

        for (i in 1..6) {
            db.learnerDao().insertAttempt(
                LearnerAttemptEntity(
                    studentId = studentId,
                    questionId = qChemStudy.id,
                    conceptId = chemConcept.id,
                    selectedOptionId = "opt_1",
                    isCorrect = i <= 3,
                    createdAt = System.currentTimeMillis()
                )
            )
        }

        val activePlan = unifiedService.generateDailyStudyPlan(studentId)

        assertTrue(activePlan.isPersonalized)
        assertNotNull("Must include spaced revision item", activePlan.spacedRevision)
        assertNotNull("Must include targeted practice item", activePlan.targetedPractice)
        assertTrue("Estimated study minutes must be > 0", activePlan.totalEstimatedMinutes > 0)
    }

    // ========================================================================
    // TEST 7: CHAPTER READINESS MATRIX ACROSS ALL 47 CHAPTERS
    // ========================================================================
    @Test
    fun test07_ChapterReadiness_Full47Chapters_Classifications() = runBlocking {
        val studentId = "chapter_readiness_user"
        val allChapters = db.chapterDao().getAllChaptersSync()

        val bioChapters = allChapters.filter { it.id.startsWith("chap_bio_") || it.subjectId == "subj_bio" }
        val chemChapters = allChapters.filter { it.id.startsWith("chap_chem_") || it.subjectId == "subj_chem" }

        assertEquals(32, bioChapters.size)
        assertEquals(15, chemChapters.size)

        val fullMatrix = unifiedService.computeChapterReadinessList(null, studentId)
        assertEquals(47, fullMatrix.size)

        val bioOnlyMatrix = unifiedService.computeChapterReadinessList(SubjectType.BIOLOGY, studentId)
        assertEquals(32, bioOnlyMatrix.size)

        val chemOnlyMatrix = unifiedService.computeChapterReadinessList(SubjectType.CHEMISTRY, studentId)
        assertEquals(15, chemOnlyMatrix.size)

        // All unstudied chapters must be UNKNOWN
        assertTrue(fullMatrix.all { it.knowledgeState == ConceptKnowledgeState.UNKNOWN })
    }

    // ========================================================================
    // TEST 8: MIXED BIOLOGY + CHEMISTRY ASSESSMENT CREATION & RESULT BREAKDOWN
    // ========================================================================
    @Test
    fun test08_MixedAssessment_CreationAndEvaluationBreakdown() = runBlocking {
        val studentId = "mixed_test_student"

        // Create 20-question mixed test
        val assessmentDef = unifiedService.createMixedAssessment(
            title = "NEET Biology + Chemistry Benchmark Mock 1",
            requestedQuestionCount = 20,
            durationMinutes = 30,
            studentId = studentId
        )

        assertEquals("subj_combined", assessmentDef.subjectId)
        assertTrue("Assessment questions must be populated", assessmentDef.questionCount > 0)
        assertEquals(assessmentDef.questionCount * 4, assessmentDef.maximumMarks)

        // Start session
        val sessionState = repo.startAssessment(assessmentDef.id, studentId)
        assertNotNull(sessionState)

        // Simulate answers: answer all Biology correctly, answer 50% Chemistry correctly
        val questions = sessionState.questions
        for (q in questions) {
            val isChem = q.question.conceptId.contains("chem", ignoreCase = true)
            val correctOption = q.options.firstOrNull { it.isCorrect }
            val wrongOption = q.options.firstOrNull { !it.isCorrect }

            val selected = if (isChem && q.orderIndex % 2 == 0) wrongOption?.id else correctOption?.id
            repo.saveAssessmentAnswer(
                sessionId = sessionState.session.id,
                questionId = q.question.id,
                selectedOptionId = selected,
                timeSpentSeconds = 45,
                isMarkedForReview = false,
                confidenceLevel = 4
            )
        }

        // Submit assessment
        val evalResult = repo.submitAssessment(sessionState.session.id, isAutoSubmit = false)
        assertTrue(evalResult.result.correctCount > 0)

        // Generate unified breakdown
        val breakdown = unifiedService.generateAssessmentBreakdown(sessionState.session.id)

        assertTrue(breakdown.biologyQuestionsCount > 0)
        assertTrue(breakdown.chemistryQuestionsCount > 0)
        assertEquals(breakdown.biologyQuestionsCount + breakdown.chemistryQuestionsCount, evalResult.result.correctCount + evalResult.result.incorrectCount + evalResult.result.unattemptedCount)
        assertEquals(100.0, breakdown.biologyAccuracyPct, 0.1)
        assertTrue(breakdown.chemistryAccuracyPct < 100.0)
    }

    // ========================================================================
    // TEST 9: CROSS-SUBJECT MISTAKE PATTERNS & BEHAVIORAL DIAGNOSIS
    // ========================================================================
    @Test
    fun test09_CrossSubjectMistakePatterns_Detection() = runBlocking {
        val studentId = "pattern_test_student"

        val bioConcept = db.conceptDao().getAllConceptsSync().first { !it.chapterId.contains("chem", ignoreCase = true) }
        val chemConcept = db.conceptDao().getAllConceptsSync().first { it.chapterId.contains("chem", ignoreCase = true) }

        val allQuestions = db.questionDao().getAllQuestionsSync()
        val qBio = allQuestions.first { !it.conceptId.contains("chem", ignoreCase = true) }
        val qChem = allQuestions.first { it.conceptId.contains("chem", ignoreCase = true) }

        // Record overconfidence (confidence 5 + wrong answer) in both subjects
        repo.adaptiveReadinessService.recordConfidenceCalibration(
            questionId = qBio.id,
            conceptId = bioConcept.id,
            confidenceRating = 5,
            isCorrect = false,
            studentId = studentId
        )
        repo.adaptiveReadinessService.recordConfidenceCalibration(
            questionId = qChem.id,
            conceptId = chemConcept.id,
            confidenceRating = 4,
            isCorrect = false,
            studentId = studentId
        )

        // Record chemistry unit error
        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                id = UUID.randomUUID().toString(),
                questionId = qChem.id,
                conceptId = chemConcept.id,
                studentId = studentId,
                selectedOptionId = "opt_wrong",
                rootCause = "CALCULATION_OR_UNIT_ERROR",
                severity = "SERIOUS",
                misconceptionIdentified = "Units conversion error in Ideal Gas Equation",
                evidenceText = "Did not convert Celsius to Kelvin and mL to L",
                recoveryStatus = "DIAGNOSED",
                diagnosedAt = System.currentTimeMillis()
            )
        )

        val patterns = unifiedService.getCrossSubjectMistakePatterns(studentId)

        val overconfidencePattern = patterns.find { it.patternType == "OVERCONFIDENCE" }
        assertNotNull("Must detect overconfidence pattern", overconfidencePattern)
        assertEquals(2, overconfidencePattern!!.occurrenceCount)
        assertTrue(overconfidencePattern.affectedSubjects.contains(SubjectType.BIOLOGY))
        assertTrue(overconfidencePattern.affectedSubjects.contains(SubjectType.CHEMISTRY))

        val unitPattern = patterns.find { it.patternType == "UNIT_CONVERSION_ERROR" }
        assertNotNull("Must detect Chemistry unit conversion pattern", unitPattern)
    }

    // ========================================================================
    // TEST 10: UNIFIED SPACED REVISION & RAPID RECALL (30s, 2m, 5m)
    // ========================================================================
    @Test
    fun test10_UnifiedSpacedRevision_SchedulesAndRapidRecall() = runBlocking {
        val studentId = "revision_test_user"

        val bioConcept = db.conceptDao().getAllConceptsSync().first { !it.chapterId.contains("chem", ignoreCase = true) }
        val chemConcept = db.conceptDao().getAllConceptsSync().first { it.chapterId.contains("chem", ignoreCase = true) }

        // Overdue Bio concept
        db.retentionStateDao().insertOrUpdateRetention(
            RetentionStateEntity(
                studentId = studentId,
                conceptId = bioConcept.id,
                recallStage = 1,
                retentionScore = 30.0,
                riskLevel = "CRITICAL",
                lastRecallTime = System.currentTimeMillis() - (5 * 86400000L),
                nextScheduledRecall = System.currentTimeMillis() - (2 * 86400000L), // 2 days overdue
                updatedAt = System.currentTimeMillis()
            )
        )

        // Today Chem concept
        db.retentionStateDao().insertOrUpdateRetention(
            RetentionStateEntity(
                studentId = studentId,
                conceptId = chemConcept.id,
                recallStage = 2,
                retentionScore = 70.0,
                riskLevel = "LOW",
                lastRecallTime = System.currentTimeMillis() - 86400000L,
                nextScheduledRecall = System.currentTimeMillis() + 3600000L, // 1 hr from now (Today)
                updatedAt = System.currentTimeMillis()
            )
        )

        val schedule = unifiedService.getUnifiedRevisionSchedule(null, studentId)

        assertEquals(1, schedule["OVERDUE"]?.size)
        assertEquals(1, schedule["TODAY"]?.size)
        assertEquals(bioConcept.id, schedule["OVERDUE"]?.first()?.conceptId)
        assertEquals(chemConcept.id, schedule["TODAY"]?.first()?.conceptId)
        assertEquals(SubjectType.BIOLOGY, schedule["OVERDUE"]?.first()?.subjectType)
        assertEquals(SubjectType.CHEMISTRY, schedule["TODAY"]?.first()?.subjectType)
    }

    // ========================================================================
    // TEST 11: AI TEACHER CROSS-SUBJECT ROUTING & GROUNDED TRUST BOUNDARY
    // ========================================================================
    @Test
    fun test11_AiTeacher_CrossSubjectRoutingAndTrustBoundary() = runBlocking {
        // 1. Asking Chemistry question while in Biology session
        val handoffChem = unifiedService.detectCrossSubjectHandoff(
            currentSubjectId = "subj_bio",
            userQuery = "What is the Nernst equation in electrochemistry?"
        )
        assertTrue("Must detect Chemistry query in Biology", handoffChem.isHandled)
        assertEquals(SubjectType.CHEMISTRY, handoffChem.targetSubject)
        assertFalse(handoffChem.isRefusal)

        // 2. Asking Physics question (Outside verified Phase 4E syllabus)
        val handoffPhysics = unifiedService.detectCrossSubjectHandoff(
            currentSubjectId = "subj_bio",
            userQuery = "Explain Newton's third law of motion"
        )
        assertTrue("Must handle Physics query", handoffPhysics.isHandled)
        assertTrue("Must provide grounded refusal for unactivated Physics syllabus", handoffPhysics.isRefusal)
        assertEquals(SubjectType.PHYSICS, handoffPhysics.targetSubject)

        // 3. Asking off-topic alien sci-fi question
        val handoffAlien = unifiedService.detectCrossSubjectHandoff(
            currentSubjectId = "subj_chem",
            userQuery = "How do extraterrestrial alien warp drives work?"
        )
        assertTrue("Must handle off-topic queries", handoffAlien.isHandled)
        assertTrue("Must refuse off-topic sci-fi queries", handoffAlien.isRefusal)
    }

    // ========================================================================
    // TEST 12: LEARNING TRENDS & REAL-ACTIVITY STUDY STREAKS
    // ========================================================================
    @Test
    fun test12_LearningTrendsAndStudyStreaks() = runBlocking {
        val studentId = "streak_trend_student"

        // New student trends
        val initialTrend = unifiedService.computeLearningTrend(studentId)
        assertFalse(initialTrend.isDataSufficient)
        assertEquals("Not enough data for a trend.", initialTrend.trendSummary)

        val initialStreak = unifiedService.computeStudyStreak(studentId)
        assertEquals(0, initialStreak.currentStreakDays)
        assertFalse(initialStreak.isActiveToday)

        // Add 6 active attempts today
        val bioConcept = db.conceptDao().getAllConceptsSync().first()
        val bioQuestions = db.questionDao().getAllQuestionsSync().filter { !it.conceptId.contains("chem", ignoreCase = true) }
        val sampleQ = bioQuestions.first()

        for (i in 1..6) {
            db.learnerDao().insertAttempt(
                LearnerAttemptEntity(
                    studentId = studentId,
                    questionId = sampleQ.id,
                    conceptId = bioConcept.id,
                    selectedOptionId = "opt_1",
                    isCorrect = i <= 5,
                    createdAt = System.currentTimeMillis()
                )
            )
        }

        val updatedTrend = unifiedService.computeLearningTrend(studentId)
        assertTrue(updatedTrend.isDataSufficient)
        assertNotNull(updatedTrend.accuracyLast7Days)

        val updatedStreak = unifiedService.computeStudyStreak(studentId)
        assertEquals(1, updatedStreak.currentStreakDays)
        assertTrue(updatedStreak.isActiveToday)
        assertEquals(6, updatedStreak.totalActivitiesCompleted)
    }

    // ========================================================================
    // TEST 13: DATABASE SAFETY & OFFLINE-FIRST INTEGRITY
    // ========================================================================
    @Test
    fun test13_DatabaseIntegrity_OfflineFirstVerification() = runBlocking {
        val totalCourses = db.courseDao().getAllCourses().first().size
        val totalSubjects = db.subjectDao().getAllSubjects().first().size
        val totalChapters = db.chapterDao().getAllChapters().first().size
        val totalConcepts = db.conceptDao().getAllConcepts().first().size
        val totalQuestions = db.questionDao().getAllQuestions().first().size

        assertTrue("Must have seeded courses", totalCourses >= 2)
        assertTrue("Must have Biology & Chemistry subjects", totalSubjects >= 2)
        assertTrue("Must have at least 47 chapters across Biology and Chemistry", totalChapters >= 47)
        assertTrue("Must have at least 50+ concepts", totalConcepts >= 50)
        assertTrue("Must have at least 100+ questions", totalQuestions >= 100)
    }
}
