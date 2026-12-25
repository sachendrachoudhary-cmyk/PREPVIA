package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentResultEntity
import com.example.data.model.AssessmentSelectionMode
import com.example.data.model.AssessmentType
import com.example.data.model.LearnerAttemptEntity
import com.example.data.model.LearnerConceptStateEntity
import com.example.data.model.MistakeDiagnosisEntity
import com.example.data.model.PhysicsRecommendedAction
import com.example.data.model.PhysicsSubDiscipline
import com.example.data.model.PhysicsWeaknessType
import com.example.data.model.RetentionStateEntity
import com.example.data.model.SampleSizeConfidence
import com.example.data.model.SubjectType
import com.example.data.repository.AdaptiveMasteryService
import com.example.data.repository.AdaptiveMistakeDiagnosisService
import com.example.data.repository.AdaptivePrerequisiteService
import com.example.data.repository.AdaptiveReadinessService
import com.example.data.repository.AssessmentScoringService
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
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class Phase5EPhysicsLearningIntelligenceValidationTest {

    private lateinit var db: AppDatabase
    private lateinit var intelligenceService: StudentProgressIntelligenceService
    private lateinit var unifiedPriorityService: UnifiedLearningPriorityService
    private lateinit var prerequisiteService: AdaptivePrerequisiteService
    private lateinit var mistakeService: AdaptiveMistakeDiagnosisService
    private lateinit var teachingRepo: TeachingEngineRepository

    @Before
    fun setup() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        teachingRepo = TeachingEngineRepository(db)
        teachingRepo.initializeSeedDataIfNeeded()
        teachingRepo.seedPhysicsBatch1OnDemand()

        prerequisiteService = teachingRepo.adaptivePrerequisiteService
        mistakeService = teachingRepo.adaptiveMistakeDiagnosisService
        intelligenceService = teachingRepo.studentProgressIntelligenceService
        unifiedPriorityService = teachingRepo.unifiedLearningPriorityService
    }

    @After
    fun tearDown() {
        db.close()
    }

    // ------------------------------------------------------------------------
    // 1-4. Baseline 0-Attempt Safe Defaults
    // ------------------------------------------------------------------------
    @Test
    fun test01_to_04_physicsProgressZeroDataSafeDefaults() = runBlocking {
        val progress = intelligenceService.computePhysicsProgress("new_student")

        // 1. Zero readiness and marks
        assertEquals("Readiness percent must be 0.0 with no attempts", 0.0, progress.overallReadinessPct, 1e-4)
        assertEquals("Projected marks must be 0 with no attempts", 0, progress.projectedPhysicsNeetMarks)

        // 2. Sample size confidence NO_DATA
        assertEquals(SampleSizeConfidence.NO_DATA, progress.sampleSizeConfidence)
        assertFalse("Data must not be marked sufficient with 0 attempts", progress.isDataSufficient)

        // 3. Recommended action must be TAKE_DIAGNOSTIC
        assertEquals(PhysicsRecommendedAction.TAKE_DIAGNOSTIC, progress.recommendedNextAction)
        assertNotNull(progress.recommendedActionTargetId)

        // 4. Sub-disciplines must all be initialized
        assertEquals("All 8 sub-disciplines must be evaluated", 8, progress.subDisciplineProgresses.size)
        val mechanics = progress.subDisciplineProgresses.find { it.subDiscipline == PhysicsSubDiscipline.MECHANICS }
        assertNotNull("Mechanics subdiscipline must exist", mechanics)
        assertTrue("Mechanics concepts count must be > 0", mechanics!!.totalConcepts > 0)
    }

    // ------------------------------------------------------------------------
    // 5-8. Student Progress with Active Learning & Mistake Book
    // ------------------------------------------------------------------------
    @Test
    fun test05_to_08_physicsProgressWithLearningDataAndMistakes() = runBlocking {
        val studentId = "phys_learner_01"

        // Insert concept states for kinematics
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                studentId = studentId,
                conceptId = "c_phys_motion_1d",
                state = "MASTERED",
                masteryScore = 85.0,
                learningAttempts = 10,
                updatedAt = System.currentTimeMillis()
            )
        )
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                studentId = studentId,
                conceptId = "c_phys_free_fall_gravity",
                state = "DEVELOPING",
                masteryScore = 55.0,
                learningAttempts = 4,
                updatedAt = System.currentTimeMillis()
            )
        )

        // Insert attempts
        for (i in 1..8) {
            db.learnerDao().insertAttempt(
                LearnerAttemptEntity(
                    id = "att_phys_$i",
                    studentId = studentId,
                    questionId = "q_phys_kin_1",
                    conceptId = "c_phys_free_fall_gravity",
                    selectedOptionId = if (i <= 6) "opt_phys_kin_1_a" else "opt_phys_kin_1_b",
                    isCorrect = i <= 6,
                    createdAt = System.currentTimeMillis()
                )
            )
        }

        // Insert mistake diagnoses
        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                id = "diag_phys_01",
                studentId = studentId,
                questionId = "q_phys_kin_1",
                conceptId = "c_phys_free_fall_gravity",
                selectedOptionId = "opt_phys_kin_1_b",
                rootCause = "FORMULA_RECALL_FAILURE",
                severity = "SERIOUS",
                recoveryStatus = "DIAGNOSED",
                evidenceText = "Substituted u sin(θ) instead of u^2 sin(2θ) / g"
            )
        )
        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                id = "diag_phys_02",
                studentId = studentId,
                questionId = "q_phys_kin_2",
                conceptId = "c_phys_kinematic_graphs",
                selectedOptionId = "opt_phys_kin_2_b",
                rootCause = "FORMULA_SUBSTITUTION_ERROR",
                severity = "SERIOUS",
                recoveryStatus = "DIAGNOSED",
                evidenceText = "Selected option with sin^2(θ)"
            )
        )

        val progress = intelligenceService.computePhysicsProgress(studentId)

        // 5. Studied and mastered concepts count
        assertEquals("Studied concepts must be 2", 2, progress.studiedConcepts)
        assertEquals("Mastered concepts must be 1", 1, progress.masteredConcepts)

        // 6. Accuracy calculated correctly (6 / 8 = 75.0%)
        assertEquals(75.0, progress.accuracyPct, 1e-4)

        // 7. Active mistakes counted
        assertEquals(2, progress.activeMistakesCount)

        // 8. Deterministic next action: Formula errors -> REVISE_FORMULA
        assertEquals(PhysicsRecommendedAction.REVISE_FORMULA, progress.recommendedNextAction)
    }

    // ------------------------------------------------------------------------
    // 9-11. Mistake Pattern Heuristics (Sign, Unit, Calculation)
    // ------------------------------------------------------------------------
    @Test
    fun test09_to_11_physicsMistakePatterns() = runBlocking {
        val studentId = "phys_patterns_student"

        // Insert sign error diagnoses
        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                id = "diag_sign_1",
                studentId = studentId,
                questionId = "q_phys_nl_1",
                conceptId = "c_phys_fbd_equilibrium",
                selectedOptionId = "opt_phys_nl_1_b",
                rootCause = "SIGN_CONVENTION_ERROR",
                severity = "SERIOUS",
                recoveryStatus = "DIAGNOSED",
                evidenceText = "Inverted acceleration sign"
            )
        )
        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                id = "diag_sign_2",
                studentId = studentId,
                questionId = "q_phys_fric_1",
                conceptId = "c_phys_friction",
                selectedOptionId = "opt_phys_fric_1_b",
                rootCause = "VECTOR_DIRECTION_ERROR",
                severity = "SERIOUS",
                recoveryStatus = "DIAGNOSED",
                evidenceText = "Inverted reaction force orientation"
            )
        )

        val progress = intelligenceService.computePhysicsProgress(studentId)
        val pattern = progress.mistakePatternAnalysis

        // 9. Sign direction error pattern detected
        assertTrue("Must detect systemic sign error pattern with >= 2 sign errors", pattern.hasSystemicSignErrorPattern)
        assertEquals(2, pattern.signDirectionErrorsCount)

        // 10. Top weakness classified as SIGN_DIRECTION_WEAKNESS
        assertTrue(
            "Top weaknesses must include sign direction weakness",
            pattern.topDetectedWeaknesses.contains(PhysicsWeaknessType.SIGN_DIRECTION_WEAKNESS)
        )

        // 11. Weakness recommendations
        assertEquals(PhysicsRecommendedAction.PRACTICE_DIAGRAMS, progress.recommendedNextAction)
    }

    // ------------------------------------------------------------------------
    // 12-14. Full NEET 720 Architectural Preview (Additive, Non-Disruptive)
    // ------------------------------------------------------------------------
    @Test
    fun test12_to_14_architecturalNeet720Readiness() = runBlocking {
        val studentId = "student_neet_720"

        val preview720 = intelligenceService.computeArchitecturalNeet720Readiness(studentId)

        // 12. Maximum possible marks must be 720
        assertEquals(720, preview720.maxPossibleMarks)

        // 13. Subject boundaries
        assertTrue("Biology marks within [0, 360]", preview720.biologyMarks in 0..360)
        assertTrue("Chemistry marks within [0, 180]", preview720.chemistryMarks in 0..180)
        assertTrue("Physics marks within [0, 180]", preview720.physicsMarks in 0..180)

        // 14. Total score equals sum of components
        assertEquals(
            "Total score must equal sum of Bio + Chem + Phys",
            preview720.biologyMarks + preview720.chemistryMarks + preview720.physicsMarks,
            preview720.totalProjectedScore
        )
    }

    // ------------------------------------------------------------------------
    // 15-16. Production NEET 540 Invariant Protection
    // ------------------------------------------------------------------------
    @Test
    fun test15_to_16_productionNeet540Unchanged() = runBlocking {
        val studentId = "student_540_check"

        val (bioSnapshot, chemReadiness) = intelligenceService.computeCombinedNeetReadiness(studentId)

        // 15. Biology projected marks bounded to 360
        assertTrue("Bio projected score <= 360", bioSnapshot.projectedBiologyScore <= 360)

        // 16. Combined NEET score ceiling is 540
        assertTrue("Combined NEET projected score ceiling must be 540", chemReadiness.combinedNeetProjectedScore <= 540)
    }

    // ------------------------------------------------------------------------
    // 17-20. UnifiedLearningPriorityService Integration
    // ------------------------------------------------------------------------
    @Test
    fun test17_to_20_unifiedLearningPriorityServiceIntegration() = runBlocking {
        val studentId = "unified_phys_learner"

        // 17. computePhysicsReadiness returns 180 max marks
        val physReadiness = unifiedPriorityService.computePhysicsReadiness(studentId)
        assertEquals(SubjectType.PHYSICS, physReadiness.subjectType)
        assertEquals(180, physReadiness.maxPossibleMarks)
        assertEquals(162, physReadiness.targetMarks)

        // 18. computePhysicsReadinessArchitecturalPreview delegates directly
        val preview = unifiedPriorityService.computePhysicsReadinessArchitecturalPreview(studentId)
        assertEquals(physReadiness.subjectType, preview.subjectType)
        assertEquals(physReadiness.maxPossibleMarks, preview.maxPossibleMarks)

        // 19. computeChapterReadinessList for PHYSICS returns 21 chapters
        val physChapters = unifiedPriorityService.computeChapterReadinessList(SubjectType.PHYSICS, studentId)
        val chapterIds = db.chapterDao().getAllChaptersSync().filter { it.subjectId == "subj_phys" }.map { it.id }.toSet()
        assertEquals(22, chapterIds.size)
        assertEquals(chapterIds, physChapters.map { it.chapterId }.toSet())
        assertEquals(22, physChapters.size)
        assertTrue("All chapters belong to PHYSICS", physChapters.all { it.subjectType == SubjectType.PHYSICS })

        // 20. Cross-subject mistake patterns identify physics sign/direction errors
        db.mistakeDiagnosisDao().insertDiagnosis(
            MistakeDiagnosisEntity(
                id = "diag_cross_1",
                studentId = studentId,
                questionId = "q_phys_kin_1",
                conceptId = "c_phys_motion_1d",
                selectedOptionId = "opt_phys_kin_1_b",
                rootCause = "SIGN_CONVENTION_ERROR",
                severity = "SERIOUS",
                recoveryStatus = "DIAGNOSED",
                evidenceText = "Inverted sign of dot product"
            )
        )
        val patterns = unifiedPriorityService.getCrossSubjectMistakePatterns(studentId)
        val signPattern = patterns.find { it.patternType == "SIGN_DIRECTION_ERROR" }
        assertNotNull("Must identify SIGN_DIRECTION_ERROR pattern", signPattern)
        assertTrue(signPattern!!.affectedSubjects.contains(SubjectType.PHYSICS))
    }

    // ------------------------------------------------------------------------
    // 21-23. Prerequisite Fallback & Next Action Logic
    // ------------------------------------------------------------------------
    @Test
    fun test21_to_23_prerequisiteFallbackAndNextAction() = runBlocking {
        val studentId = "prereq_test_learner"

        // Weak concept whose prerequisite is also weak
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                studentId = studentId,
                conceptId = "c_phys_free_fall_gravity",
                state = "WEAK",
                masteryScore = 30.0,
                learningAttempts = 4
            )
        )
        db.learnerConceptStateDao().insertOrUpdateState(
            LearnerConceptStateEntity(
                studentId = studentId,
                conceptId = "c_phys_motion_1d",
                state = "WEAK",
                masteryScore = 35.0,
                learningAttempts = 3
            )
        )

        val progress = intelligenceService.computePhysicsProgress(studentId)

        // 21. Identifies weak concepts
        assertTrue("Must detect weak concepts count >= 1", progress.weakConcepts >= 1)

        // 22. Next action directs student to review foundational prerequisite
        assertEquals(PhysicsRecommendedAction.REVIEW_PREREQUISITE, progress.recommendedNextAction)
        assertNotNull(progress.recommendedActionTargetId)

        // 23. Target ID is the earlier foundational concept
        assertEquals("c_phys_motion_1d", progress.recommendedActionTargetId)
    }

    // ------------------------------------------------------------------------
    // 24-25. Unified Revision Schedule with Physics
    // ------------------------------------------------------------------------
    @Test
    fun test24_to_25_unifiedRevisionScheduleWithPhysics() = runBlocking {
        val studentId = "revision_test_learner"
        val pastDueTime = System.currentTimeMillis() - 86400000L * 2 // 2 days overdue

        db.retentionStateDao().insertOrUpdateRetention(
            RetentionStateEntity(
                conceptId = "c_phys_work_energy_theorem",
                studentId = studentId,
                recallStage = 1,
                retentionScore = 60.0,
                nextScheduledRecall = pastDueTime
            )
        )

        val schedule = unifiedPriorityService.getUnifiedRevisionSchedule(SubjectType.PHYSICS, studentId)
        val overdue = schedule["OVERDUE"]

        // 24. Physics overdue revision captured
        assertNotNull(overdue)
        assertTrue("Must contain at least 1 overdue item", overdue!!.isNotEmpty())

        // 25. Subject type and discipline correctly set
        val item = overdue.first()
        assertEquals(SubjectType.PHYSICS, item.subjectType)
        assertEquals("c_phys_work_energy_theorem", item.conceptId)
        assertEquals(PhysicsSubDiscipline.MECHANICS.name, item.subDiscipline)
    }
}
