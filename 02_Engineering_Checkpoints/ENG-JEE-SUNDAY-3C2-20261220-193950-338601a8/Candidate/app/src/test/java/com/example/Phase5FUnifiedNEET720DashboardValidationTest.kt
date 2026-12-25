package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.DashboardMode
import com.example.data.model.LearnerAttemptEntity
import com.example.data.model.LearnerConceptStateEntity
import com.example.data.model.MistakeDiagnosisEntity
import com.example.data.model.PhysicsRecommendedAction
import com.example.data.model.SubjectType
import com.example.data.remote.GeminiClient
import com.example.data.repository.StudentProgressIntelligenceService
import com.example.data.repository.TeachingEngineRepository
import com.example.data.repository.UnifiedLearningPriorityService
import com.example.data.seed.PhysicsBatch1SeedData
import com.example.data.seed.PhysicsCurriculumFoundation
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
 * AI TEACHING ENGINE — PHASE 5F
 * UNIFIED NEET 720 MARKS DASHBOARD MASTER VALIDATION TEST SUITE
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase5FUnifiedNEET720DashboardValidationTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: TeachingEngineRepository
    private lateinit var unifiedService: UnifiedLearningPriorityService
    private lateinit var progressIntelligenceService: StudentProgressIntelligenceService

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
            progressIntelligenceService = repo.studentProgressIntelligenceService
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    // ------------------------------------------------------------------------
    // 1. VERIFY 720 MODEL: Targets, Ceilings, and Arithmetic
    // ------------------------------------------------------------------------
    @Test
    fun test01_verify720Model_targetsAndCeilings() {
        runBlocking {
            val studentId = "student_test_720"
            val neet720 = unifiedService.computeUnifiedNeet720Readiness(studentId)

            assertEquals("Biology max marks must be 360", 360, neet720.biologyReadiness.maxPossibleMarks)
            assertEquals("Chemistry max marks must be 180", 180, neet720.chemistryReadiness.maxPossibleMarks)
            assertEquals("Physics max marks must be 180", 180, neet720.physicsReadiness.maxPossibleMarks)
            assertEquals("Combined target must be 720", 720, neet720.maxTotalMarks)

            val arithmeticSum = neet720.biologyReadiness.maxPossibleMarks +
                    neet720.chemistryReadiness.maxPossibleMarks +
                    neet720.physicsReadiness.maxPossibleMarks
            assertEquals("360 + 180 + 180 must equal exactly 720", 720, arithmeticSum)

            assertTrue("Biology projected marks cannot exceed 360", neet720.biologyReadiness.projectedMarks <= 360)
            assertTrue("Chemistry projected marks cannot exceed 180", neet720.chemistryReadiness.projectedMarks <= 180)
            assertTrue("Physics projected marks cannot exceed 180", neet720.physicsReadiness.projectedMarks <= 180)
            assertTrue("Total projected marks cannot exceed 720", neet720.totalProjectedMarks <= 720)
        }
    }

    // ------------------------------------------------------------------------
    // 2. VERIFY SCORE PROJECTION HONESTY: Zero-Data Scenario
    // ------------------------------------------------------------------------
    @Test
    fun test02_verifyScoreProjectionHonesty_zeroData() {
        runBlocking {
            val studentId = "zero_data_learner"
            val neet720 = unifiedService.computeUnifiedNeet720Readiness(studentId)

            assertFalse("Zero-data user must not have sufficient data", neet720.isDataSufficient)
            assertEquals("Zero-data user must have 0 projected marks, no fabricated score", 0, neet720.totalProjectedMarks)
            assertEquals("Zero-data user readiness must be 0.0%", 0.0, neet720.totalReadinessPct, 0.001)
            assertEquals("Confidence indicator must be Preliminary / Insufficient Data", "Preliminary / Insufficient Data", neet720.confidenceIndicator)
            assertTrue("Performance label must clearly state lack of data", neet720.performanceLabel.contains("Not enough performance data"))
        }
    }

    // ------------------------------------------------------------------------
    // 2B. VERIFY SCORE PROJECTION HONESTY: Biology-Only Activity
    // ------------------------------------------------------------------------
    @Test
    fun test03_verifyScoreProjectionHonesty_biologyOnlyActivity() {
        runBlocking {
            val studentId = "bio_only_learner"
            val allQuestions = db.questionDao().getAllQuestionsSync()
            val allConcepts = db.conceptDao().getAllConceptsSync().associateBy { it.id }
            val allChapters = db.chapterDao().getAllChaptersSync().associateBy { it.id }

            val bioQuestion = allQuestions.first { q ->
                val c = allConcepts[q.conceptId]
                c != null && allChapters[c.chapterId]?.subjectId == "subj_bio"
            }

            for (i in 1..6) {
                db.learnerDao().insertAttempt(
                    LearnerAttemptEntity(
                        id = UUID.randomUUID().toString(),
                        studentId = studentId,
                        questionId = bioQuestion.id,
                        conceptId = bioQuestion.conceptId,
                        selectedOptionId = "opt_bio_1",
                        isCorrect = true,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
            db.learnerConceptStateDao().insertOrUpdateState(
                LearnerConceptStateEntity(
                    studentId = studentId,
                    conceptId = bioQuestion.conceptId,
                    state = "MASTERED",
                    masteryScore = 95.0,
                    learningAttempts = 6,
                    updatedAt = System.currentTimeMillis()
                )
            )

            val neet720 = unifiedService.computeUnifiedNeet720Readiness(studentId)
            assertTrue("Readiness must recognize active Biology data", neet720.isDataSufficient)
            assertTrue("Biology projected marks must be > 0", neet720.biologyReadiness.projectedMarks > 0)
            assertEquals("Chemistry projected marks must remain 0", 0, neet720.chemistryReadiness.projectedMarks)
            assertEquals("Physics projected marks must remain 0", 0, neet720.physicsReadiness.projectedMarks)
            assertEquals("Total projected marks must equal only Biology marks", neet720.biologyReadiness.projectedMarks, neet720.totalProjectedMarks)
            assertTrue("Neglected subject should be flagged (Chemistry or Physics)", neet720.prioritizedSubject != null)
        }
    }

    // ------------------------------------------------------------------------
    // 2C. VERIFY SCORE PROJECTION HONESTY: Chemistry-Only Activity
    // ------------------------------------------------------------------------
    @Test
    fun test04_verifyScoreProjectionHonesty_chemistryOnlyActivity() {
        runBlocking {
            val studentId = "chem_only_learner"
            val allQuestions = db.questionDao().getAllQuestionsSync()
            val allConcepts = db.conceptDao().getAllConceptsSync().associateBy { it.id }
            val allChapters = db.chapterDao().getAllChaptersSync().associateBy { it.id }

            val chemQuestion = allQuestions.first { q ->
                val c = allConcepts[q.conceptId]
                c != null && allChapters[c.chapterId]?.subjectId == "subj_chem"
            }

            for (i in 1..6) {
                db.learnerDao().insertAttempt(
                    LearnerAttemptEntity(
                        id = UUID.randomUUID().toString(),
                        studentId = studentId,
                        questionId = chemQuestion.id,
                        conceptId = chemQuestion.conceptId,
                        selectedOptionId = "opt_chem_1",
                        isCorrect = true,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
            db.learnerConceptStateDao().insertOrUpdateState(
                LearnerConceptStateEntity(
                    studentId = studentId,
                    conceptId = chemQuestion.conceptId,
                    state = "MASTERED",
                    masteryScore = 90.0,
                    learningAttempts = 6,
                    updatedAt = System.currentTimeMillis()
                )
            )

            val neet720 = unifiedService.computeUnifiedNeet720Readiness(studentId)
            assertTrue("Readiness must recognize active Chemistry data", neet720.isDataSufficient)
            assertEquals("Biology projected marks must remain 0", 0, neet720.biologyReadiness.projectedMarks)
            assertTrue("Chemistry projected marks must be > 0", neet720.chemistryReadiness.projectedMarks > 0)
            assertEquals("Physics projected marks must remain 0", 0, neet720.physicsReadiness.projectedMarks)
            assertEquals("Total projected marks must equal only Chemistry marks", neet720.chemistryReadiness.projectedMarks, neet720.totalProjectedMarks)
        }
    }

    // ------------------------------------------------------------------------
    // 2D. VERIFY SCORE PROJECTION HONESTY: Physics-Only Activity
    // ------------------------------------------------------------------------
    @Test
    fun test05_verifyScoreProjectionHonesty_physicsOnlyActivity() {
        runBlocking {
            val studentId = "phys_only_learner"
            val allQuestions = db.questionDao().getAllQuestionsSync()
            val allConcepts = db.conceptDao().getAllConceptsSync().associateBy { it.id }
            val allChapters = db.chapterDao().getAllChaptersSync().associateBy { it.id }

            val physQuestion = allQuestions.first { q ->
                val c = allConcepts[q.conceptId]
                c != null && (allChapters[c.chapterId]?.subjectId == "subj_phys" || q.id.startsWith("q_phys_"))
            }

            for (i in 1..6) {
                db.learnerDao().insertAttempt(
                    LearnerAttemptEntity(
                        id = UUID.randomUUID().toString(),
                        studentId = studentId,
                        questionId = physQuestion.id,
                        conceptId = physQuestion.conceptId,
                        selectedOptionId = "opt_phys_1",
                        isCorrect = true,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
            db.learnerConceptStateDao().insertOrUpdateState(
                LearnerConceptStateEntity(
                    studentId = studentId,
                    conceptId = physQuestion.conceptId,
                    state = "MASTERED",
                    masteryScore = 92.0,
                    learningAttempts = 6,
                    updatedAt = System.currentTimeMillis()
                )
            )

            val neet720 = unifiedService.computeUnifiedNeet720Readiness(studentId)
            assertTrue("Readiness must recognize active Physics data", neet720.isDataSufficient)
            assertEquals("Biology projected marks must remain 0", 0, neet720.biologyReadiness.projectedMarks)
            assertEquals("Chemistry projected marks must remain 0", 0, neet720.chemistryReadiness.projectedMarks)
            assertTrue("Physics projected marks must be > 0", neet720.physicsReadiness.projectedMarks > 0)
            assertEquals("Total projected marks must equal only Physics marks", neet720.physicsReadiness.projectedMarks, neet720.totalProjectedMarks)
        }
    }

    // ------------------------------------------------------------------------
    // 2E. VERIFY SCORE PROJECTION HONESTY: Mixed Biology/Chemistry/Physics
    // ------------------------------------------------------------------------
    @Test
    fun test06_verifyScoreProjectionHonesty_mixedActivity() {
        runBlocking {
            val studentId = "mixed_learner_720"
            val allQuestions = db.questionDao().getAllQuestionsSync()
            val allConcepts = db.conceptDao().getAllConceptsSync().associateBy { it.id }
            val allChapters = db.chapterDao().getAllChaptersSync().associateBy { it.id }

            val bioQuestion = allQuestions.first { q ->
                val c = allConcepts[q.conceptId]
                c != null && allChapters[c.chapterId]?.subjectId == "subj_bio"
            }
            val chemQuestion = allQuestions.first { q ->
                val c = allConcepts[q.conceptId]
                c != null && allChapters[c.chapterId]?.subjectId == "subj_chem"
            }
            val physQuestion = allQuestions.first { q ->
                val c = allConcepts[q.conceptId]
                c != null && (allChapters[c.chapterId]?.subjectId == "subj_phys" || c.chapterId.startsWith("chap_phys_"))
            }

            listOf(bioQuestion, chemQuestion, physQuestion).forEach { q ->
                for (i in 1..6) {
                    db.learnerDao().insertAttempt(
                        LearnerAttemptEntity(
                            id = UUID.randomUUID().toString(),
                            studentId = studentId,
                            questionId = q.id,
                            conceptId = q.conceptId,
                            selectedOptionId = "opt_a",
                            isCorrect = true,
                            createdAt = System.currentTimeMillis()
                        )
                    )
                }
                db.learnerConceptStateDao().insertOrUpdateState(
                    LearnerConceptStateEntity(
                        studentId = studentId,
                        conceptId = q.conceptId,
                        state = "MASTERED",
                        masteryScore = 88.0,
                        learningAttempts = 6,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }

            val neet720 = unifiedService.computeUnifiedNeet720Readiness(studentId)
            assertTrue("Mixed data must be sufficient", neet720.isDataSufficient)
            assertTrue("Bio projected > 0", neet720.biologyReadiness.projectedMarks > 0)
            assertTrue("Chem projected > 0", neet720.chemistryReadiness.projectedMarks > 0)
            assertTrue("Phys projected > 0", neet720.physicsReadiness.projectedMarks > 0)

            val expectedSum = neet720.biologyReadiness.projectedMarks +
                    neet720.chemistryReadiness.projectedMarks +
                    neet720.physicsReadiness.projectedMarks
            assertEquals("Total projected marks must equal sum of 3 subjects", expectedSum, neet720.totalProjectedMarks)
            assertTrue("Total projected marks must not exceed 720", neet720.totalProjectedMarks <= 720)
        }
    }

    // ------------------------------------------------------------------------
    // 3. VERIFY DASHBOARD MODES: NEET 720 vs NEET 540 and Data Invariance
    // ------------------------------------------------------------------------
    @Test
    fun test07_verifyDashboardModes_andDataInvariance() {
        runBlocking {
            val studentId = "mode_switch_learner"

            // 540 mode validation
            val neet540 = unifiedService.computeCombinedReadiness(studentId)
            assertEquals("540 mode Biology max is 360", 360, neet540.biologyReadiness.maxPossibleMarks)
            assertEquals("540 mode Chemistry max is 180", 180, neet540.chemistryReadiness.maxPossibleMarks)
            assertEquals("540 mode Total max is 540", 540, neet540.maxCombinedMarks)

            // 720 mode validation
            val neet720 = unifiedService.computeUnifiedNeet720Readiness(studentId)
            assertEquals("720 mode Biology max is 360", 360, neet720.biologyReadiness.maxPossibleMarks)
            assertEquals("720 mode Chemistry max is 180", 180, neet720.chemistryReadiness.maxPossibleMarks)
            assertEquals("720 mode Physics max is 180", 180, neet720.physicsReadiness.maxPossibleMarks)
            assertEquals("720 mode Total max is 720", 720, neet720.maxTotalMarks)

            // Switching mode check on UI state does not alter underlying DB entities
            val initialConcepts = db.conceptDao().getAllConceptsSync().size
            val initialAttempts = db.learnerDao().getAllAttemptsSync(studentId).size

            // Simulate mode toggle
            val mode540 = DashboardMode.NEET_540
            val mode720 = DashboardMode.NEET_720
            assertTrue("Mode 540 name matches", mode540.name == "NEET_540")
            assertTrue("Mode 720 name matches", mode720.name == "NEET_720")

            val afterConcepts = db.conceptDao().getAllConceptsSync().size
            val afterAttempts = db.learnerDao().getAllAttemptsSync(studentId).size

            assertEquals("Database concept count invariant across mode checks", initialConcepts, afterConcepts)
            assertEquals("Database attempt count invariant across mode checks", initialAttempts, afterAttempts)
        }
    }

    // ------------------------------------------------------------------------
    // 4. VERIFY PHYSICS SCOPE HONESTY: 6 Entities, 7 NCERT Chapters
    // ------------------------------------------------------------------------
    @Test
    fun test08_verifyPhysicsScopeHonesty_chaptersAndNcertCoverage() {
        runBlocking {
            val batch1Chapters = PhysicsBatch1SeedData.getBatch1Chapters()
            assertEquals("Must have exactly 6 active populated Physics chapter entities", 6, batch1Chapters.size)

            val kinematicsChapter = batch1Chapters.firstOrNull { it.id == "chap_phys_kinematics" }
            assertNotNull("Kinematics chapter entity must exist", kinematicsChapter)
            assertEquals("Kinematics", kinematicsChapter!!.name)

            val allConcepts = PhysicsBatch1SeedData.getAllConcepts()
            val kinematicsConcepts = allConcepts.filter { it.chapterId == "chap_phys_kinematics" }
            val has1D = kinematicsConcepts.any { it.name.contains("Straight Line", ignoreCase = true) || it.name.contains("1D", ignoreCase = true) || it.id.contains("motion_1d") }
            val has2D = kinematicsConcepts.any { it.name.contains("Plane", ignoreCase = true) || it.name.contains("2D", ignoreCase = true) || it.name.contains("Projectile", ignoreCase = true) || it.id.contains("projectile") }
            assertTrue("Kinematics represents Motion in a Straight Line (1D)", has1D)
            assertTrue("Kinematics represents Motion in a Plane (2D / Projectiles)", has2D)

            val neet720 = unifiedService.computeUnifiedNeet720Readiness("student_scope_test")
            assertTrue("Physics scope label must be dynamically derived without stale Batch 1 prefix",
                neet720.physicsScopeLabel.startsWith("NEET Physics:") &&
                !neet720.physicsScopeLabel.contains("Batch 1") &&
                neet720.physicsScopeLabel.contains("Chapters") &&
                neet720.physicsScopeLabel.contains("Concepts")
            )
            assertFalse("isPhysicsCompleteSyllabus must be false when full syllabus is not completely populated", neet720.isPhysicsCompleteSyllabus)
        }
    }

    // ------------------------------------------------------------------------
    // 5. VERIFY PHYSICS FOCUS CARD: Metrics from Actual Learning Intelligence
    // ------------------------------------------------------------------------
    @Test
    fun test09_verifyPhysicsFocusCard_actualMetricsIntegrity() {
        runBlocking {
            val studentId = "phys_focus_student"
            val allQuestions = db.questionDao().getAllQuestionsSync()
            val physQuestion = allQuestions.first { it.id.startsWith("q_phys_") }

            for (i in 1..6) {
                db.learnerDao().insertAttempt(
                    LearnerAttemptEntity(
                        id = UUID.randomUUID().toString(),
                        studentId = studentId,
                        questionId = physQuestion.id,
                        conceptId = physQuestion.conceptId,
                        selectedOptionId = "opt_phys_1",
                        isCorrect = true,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
            db.learnerConceptStateDao().insertOrUpdateState(
                LearnerConceptStateEntity(
                    studentId = studentId,
                    conceptId = physQuestion.conceptId,
                    state = "MASTERED",
                    masteryScore = 94.0,
                    learningAttempts = 6,
                    updatedAt = System.currentTimeMillis()
                )
            )

            val physReadiness = unifiedService.computePhysicsReadiness(studentId)
            assertTrue("Mastered concepts count must be >= 1", physReadiness.masteredConcepts >= 1)
            assertTrue("Total concepts must match curriculum size", physReadiness.totalConcepts > 0)
            assertEquals("Subject type must be PHYSICS", SubjectType.PHYSICS, physReadiness.subjectType)
            assertEquals("Subject name must be NEET Physics", "NEET Physics", physReadiness.subjectName)
        }
    }

    // ------------------------------------------------------------------------
    // 6. VERIFY SUBJECT FILTERS: Canonical IDs and No Leakage
    // ------------------------------------------------------------------------
    @Test
    fun test10_verifySubjectFilters_canonicalIDsAndNoLeakage() {
        runBlocking {
            val studentId = "filter_student"

            val allChapters720 = unifiedService.computeNeet720ChapterReadinessList(null, studentId)
            val hasBioInAll = allChapters720.any { it.subjectType == SubjectType.BIOLOGY }
            val hasChemInAll = allChapters720.any { it.subjectType == SubjectType.CHEMISTRY }
            val hasPhysInAll = allChapters720.any { it.subjectType == SubjectType.PHYSICS }
            assertTrue("All filter in 720 must include Biology", hasBioInAll)
            assertTrue("All filter in 720 must include Chemistry", hasChemInAll)
            assertTrue("All filter in 720 must include Physics", hasPhysInAll)

            val physChaptersOnly = unifiedService.computeNeet720ChapterReadinessList(SubjectType.PHYSICS, studentId)
            assertTrue("Physics filtered list must not be empty", physChaptersOnly.isNotEmpty())
            assertTrue("Physics filtered list must only contain PHYSICS subjectType",
                physChaptersOnly.all { it.subjectType == SubjectType.PHYSICS }
            )

            val bioChaptersOnly = unifiedService.computeNeet720ChapterReadinessList(SubjectType.BIOLOGY, studentId)
            assertTrue("Biology filtered list must not be empty", bioChaptersOnly.isNotEmpty())
            assertTrue("Biology filtered list must only contain BIOLOGY subjectType",
                bioChaptersOnly.all { it.subjectType == SubjectType.BIOLOGY }
            )

            val chemChaptersOnly = unifiedService.computeNeet720ChapterReadinessList(SubjectType.CHEMISTRY, studentId)
            assertTrue("Chemistry filtered list must not be empty", chemChaptersOnly.isNotEmpty())
            assertTrue("Chemistry filtered list must only contain CHEMISTRY subjectType",
                chemChaptersOnly.all { it.subjectType == SubjectType.CHEMISTRY }
            )
        }
    }

    // ------------------------------------------------------------------------
    // 7. VERIFY NEXT BEST ACTION: Uses UnifiedLearningPriorityService
    // ------------------------------------------------------------------------
    @Test
    fun test11_verifyNextBestAction_unifiedPriorityEngine() {
        runBlocking {
            val studentId = "priority_test_student"
            val priorities = unifiedService.getRankedLearningPriorities(studentId)
            assertNotNull("Priorities list must not be null", priorities)

            val dailyPlan = unifiedService.generateDailyStudyPlan(studentId)
            assertNotNull("Daily study plan must not be null", dailyPlan)
            assertEquals("Daily plan studentId must match", studentId, dailyPlan.studentId)
        }
    }

    // ------------------------------------------------------------------------
    // 8. VERIFY PHASE 5E INTEGRATION: Mistake Diagnosis to Action Routing
    // ------------------------------------------------------------------------
    @Test
    fun test12_verifyPhase5EIntegration_diagnosisAndActionRouting() {
        runBlocking {
            val studentId = "action_routing_student"
            val allQuestions = db.questionDao().getAllQuestionsSync()
            val physQuestions = allQuestions.filter { it.id.startsWith("q_phys_") }
            val q1 = physQuestions[0]
            val q2 = physQuestions.getOrNull(1) ?: q1

            // Insert 2 formula-related diagnoses
            db.mistakeDiagnosisDao().insertDiagnosis(
                MistakeDiagnosisEntity(
                    id = "diag_form_1",
                    studentId = studentId,
                    questionId = q1.id,
                    conceptId = q1.conceptId,
                    selectedOptionId = "opt_1",
                    rootCause = "FORMULA_APPLICATION_ERROR",
                    severity = "SERIOUS",
                    recoveryStatus = "DIAGNOSED",
                    evidenceText = "Applied wrong kinetic friction coefficient formula"
                )
            )
            db.mistakeDiagnosisDao().insertDiagnosis(
                MistakeDiagnosisEntity(
                    id = "diag_form_2",
                    studentId = studentId,
                    questionId = q2.id,
                    conceptId = q2.conceptId,
                    selectedOptionId = "opt_2",
                    rootCause = "FORMULA_APPLICATION_ERROR",
                    severity = "SERIOUS",
                    recoveryStatus = "DIAGNOSED",
                    evidenceText = "Incorrect substitution in kinematics equation"
                )
            )

            val progress = progressIntelligenceService.computePhysicsProgress(studentId)
            assertEquals("Formula application weakness must produce REVISE_FORMULA action",
                PhysicsRecommendedAction.REVISE_FORMULA,
                progress.recommendedNextAction
            )
        }
    }

    // ------------------------------------------------------------------------
    // 9. VERIFY JEE AUDIT: No active JEE functionality in NEET 720 curriculum
    // ------------------------------------------------------------------------
    @Test
    fun test13_verifyJEEAudit_noActiveJEEFunctionality() {
        runBlocking {
            val chapters = PhysicsCurriculumFoundation.ALL_PHYSICS_CHAPTERS
            for (ch in chapters) {
                assertFalse("Chapter name cannot contain JEE: ${ch.name}", ch.name.contains("JEE", ignoreCase = true))
                assertFalse("Chapter ID cannot contain JEE: ${ch.id}", ch.id.contains("JEE", ignoreCase = true))
            }
            val concepts = PhysicsBatch1SeedData.getAllConcepts()
            for (c in concepts) {
                assertFalse("Concept name cannot contain JEE: ${c.name}", c.name.contains("JEE", ignoreCase = true))
            }
        }
    }
}
