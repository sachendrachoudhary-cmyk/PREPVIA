package com.example.data.repository

import com.example.data.seed.ReviewedCurriculum
import com.example.data.remote.gateway.ReviewedTutorAnswers
import com.example.data.local.AppDatabase
import androidx.room.withTransaction
import com.example.data.model.AiRequestEntity
import com.example.data.model.ChapterEntity
import com.example.data.model.ConceptContentEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.ConceptWithFullDetails
import com.example.data.model.ConceptWithStage2Metrics
import com.example.data.model.CourseEntity
import com.example.data.model.DiagnosticEntity
import com.example.data.model.LearnerAttemptEntity
import com.example.data.model.LearnerMasteryEntity
import com.example.data.model.LearnerProfileEntity
import com.example.data.model.MistakeBookEntity
import com.example.data.model.MistakeWithDetails
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.QuestionWithOptions
import com.example.data.model.StudentDashboardMetrics
import com.example.data.model.SubjectEntity
import com.example.data.model.TutorMessageEntity
import com.example.data.model.TutorSessionEntity
import com.example.data.remote.GeminiClient
import com.example.data.remote.gateway.AiTeacherGateway
import com.example.data.seed.PilotData
import com.example.data.seed.QualityIntelligenceSeedData
import com.example.data.seed.PhysicsCurriculumFoundation
import com.example.data.model.SourceEvidenceEntity
import com.example.data.model.ContentClaimEntity
import com.example.data.model.HumanAuditEntity
import com.example.data.model.QualityAuditQueueItemEntity
import com.example.data.model.StudentFeedbackEntity
import com.example.data.model.QuestionFeedbackEntity
import com.example.data.model.ContentHealthEntity
import com.example.data.model.ContentVersionEntity
import com.example.data.model.QualitySignalEntity
import com.example.data.model.AssessmentAttemptEntity
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentQuestionEntity
import com.example.data.model.AssessmentResultEntity
import com.example.data.model.AssessmentSelectionMode
import com.example.data.model.AssessmentSessionEntity
import com.example.data.model.AssessmentSessionState
import com.example.data.model.RevisionCardEntity
import com.example.data.seed.AssessmentSeedData
import kotlinx.coroutines.Dispatchers
import com.example.data.model.AcademicEvidenceSafety
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.util.UUID

class TeachingEngineRepository(
    val db: AppDatabase,
    private val geminiClient: AiTeacherGateway = GeminiClient()
) {
    val courses: Flow<List<CourseEntity>> = db.courseDao().getAllCourses()
    val subjects: Flow<List<SubjectEntity>> = db.subjectDao().getAllSubjects()
    val chapters: Flow<List<ChapterEntity>> = db.chapterDao().getAllChapters()
    val concepts: Flow<List<ConceptEntity>> = db.conceptDao().getAllConcepts()
    // Shared student state must not carry draft or withdrawn questions.
    val allQuestions: Flow<List<QuestionEntity>> = db.questionDao().observeEligiblePublishedQuestionInventory()
    // Explicit internal inventory; caller authorization remains a separate requirement.
    fun observeInternalQuestionInventory(): Flow<List<QuestionEntity>> = db.questionDao().getAllQuestions()
    val allAiRequests: Flow<List<AiRequestEntity>> = db.aiRequestDao().getAllAiRequests()
    val contentQueue: Flow<List<com.example.data.model.ContentQueueItemEntity>> = db.contentQueueDao().getAllQueueItems()
    val allNcertFacts: Flow<List<com.example.data.model.NcertFactEntity>> = db.ncertFactDao().getAllFacts()
    val allDependencies: Flow<List<com.example.data.model.ConceptDependencyEntity>> = db.conceptDependencyDao().getAllDependencies()

    fun getPhysicsFoundation(): PhysicsCurriculumFoundation = PhysicsCurriculumFoundation
    fun getPhysicsArchitectureStatus(): String = "Physics content is being prepared. Architecture ready for NEET (180 Marks)."
    fun getPhysicsBatch1Chapters(): List<ChapterEntity> = com.example.data.seed.PhysicsBatch1SeedData.getBatch1Chapters()
    fun getPhysicsBatch1Concepts(): List<ConceptEntity> = com.example.data.seed.PhysicsBatch1SeedData.getAllConcepts()
    fun getPhysicsBatch1Questions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = com.example.data.seed.PhysicsBatch1SeedData.getAllQuestions()

    suspend fun seedPhysicsBatch1OnDemand() = withContext(Dispatchers.IO) {
        db.subjectDao().insertSubjects(listOf(com.example.data.seed.PhysicsBatch1SeedData.SUBJECT_PHYSICS))
        db.chapterDao().insertChapters(com.example.data.seed.PhysicsBatch1SeedData.getBatch1Chapters())
        db.conceptDao().insertConcepts(com.example.data.seed.PhysicsBatch1SeedData.getAllConcepts())
        com.example.data.seed.PhysicsBatch1SeedData.getAllContents().forEach {
            db.conceptContentDao().insertContent(ReviewedCurriculum.correct(it))
        }
        com.example.data.seed.PhysicsBatch1SeedData.getAllQuestions().forEach { (q, opts) ->
            db.questionDao().insertQuestionIfAbsent(q)
            db.questionOptionDao().insertOptionsIfAbsent(opts)
        }
        db.conceptDependencyDao().insertDependencies(com.example.data.seed.PhysicsBatch1SeedData.getAllDependencies())
        db.ncertFactDao().insertFacts(com.example.data.seed.PhysicsBatch1SeedData.getAllNcertFacts())
        val qIdsB1 = db.questionDao().getAllQuestionsSync().map { it.id }.toSet()
        val cIdsB1 = db.conceptDao().getAllConceptsSync().map { it.id }.toSet()
        db.pyqMappingDao().insertPyqMappings(com.example.data.seed.PhysicsBatch1SeedData.getAllPyqMappings().filter { it.questionId in qIdsB1 && it.conceptId in cIdsB1 })
        val assessments = com.example.data.seed.PhysicsBatch1SeedData.getDefaultAssessments()
        db.assessmentDao().insertAssessmentsIfAbsent(assessments)
        ensureAssessmentQuestionLinks(assessments, physicsAssessmentChapterScopes())
        db.revisionCardDao().insertRevisionCards(com.example.data.seed.PhysicsBatch1SeedData.getAllRevisionCards())
        db.sourceEvidenceDao().insertEvidence(com.example.data.seed.PhysicsBatch1SeedData.getAllSourceEvidence())
        db.contentClaimDao().insertClaims(com.example.data.seed.PhysicsBatch1SeedData.getAllContentClaims())
    }

    fun getPhysicsBatch2Chapters(): List<ChapterEntity> = com.example.data.seed.PhysicsBatch2SeedData.getBatch2Chapters()
    fun getPhysicsBatch2Concepts(): List<ConceptEntity> = com.example.data.seed.PhysicsBatch2SeedData.getAllConcepts()
    fun getPhysicsBatch2Questions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = com.example.data.seed.PhysicsBatch2SeedData.getAllQuestions()

    suspend fun seedPhysicsBatch2OnDemand() = withContext(Dispatchers.IO) {
        // Ensure Batch 1 is present
        seedPhysicsBatch1OnDemand()

        // Seed Batch 2 Chapters & Concepts
        db.chapterDao().insertChapters(com.example.data.seed.PhysicsBatch2SeedData.getBatch2Chapters())
        db.conceptDao().insertConcepts(com.example.data.seed.PhysicsBatch2SeedData.getAllConcepts())
        com.example.data.seed.PhysicsBatch2SeedData.getAllContents().forEach {
            db.conceptContentDao().insertContent(it)
        }
        com.example.data.seed.PhysicsBatch2SeedData.getAllQuestions().forEach { (q, opts) ->
            db.questionDao().insertQuestionIfAbsent(q)
            db.questionOptionDao().insertOptionsIfAbsent(opts)
        }
        db.conceptDependencyDao().insertDependencies(com.example.data.seed.PhysicsBatch2SeedData.getAllDependencies())
        db.ncertFactDao().insertFacts(com.example.data.seed.PhysicsBatch2SeedData.getAllNcertFacts())
        val qIdsB2 = db.questionDao().getAllQuestionsSync().map { it.id }.toSet()
        val cIdsB2 = db.conceptDao().getAllConceptsSync().map { it.id }.toSet()
        db.pyqMappingDao().insertPyqMappings(com.example.data.seed.PhysicsBatch2SeedData.getAllPyqMappings().filter { it.questionId in qIdsB2 && it.conceptId in cIdsB2 })
        val assessments = com.example.data.seed.PhysicsBatch2SeedData.getDefaultAssessments()
        db.assessmentDao().insertAssessmentsIfAbsent(assessments)
        ensureAssessmentQuestionLinks(assessments, physicsAssessmentChapterScopes())
        db.revisionCardDao().insertRevisionCards(com.example.data.seed.PhysicsBatch2SeedData.getAllRevisionCards())
        db.sourceEvidenceDao().insertEvidence(com.example.data.seed.PhysicsBatch2SeedData.getAllSourceEvidence())
        db.contentClaimDao().insertClaims(com.example.data.seed.PhysicsBatch2SeedData.getAllContentClaims())
    }

    fun getPhysicsBatch3Chapters(): List<ChapterEntity> = com.example.data.seed.PhysicsBatch3SeedData.getBatch3Chapters()
    fun getPhysicsBatch3Concepts(): List<ConceptEntity> = com.example.data.seed.PhysicsBatch3SeedData.getAllConcepts()
    fun getPhysicsBatch3Questions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = com.example.data.seed.PhysicsBatch3SeedData.getAllQuestions()

    fun getMathematicsChapters(): List<ChapterEntity> = com.example.data.seed.MathematicsCurriculumFoundation.getAllChapters()
    fun getMathematicsConcepts(): List<ConceptEntity> = com.example.data.seed.MathematicsCurriculumFoundation.getAllConcepts()
    fun getMathematicsQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = com.example.data.seed.MathematicsCurriculumFoundation.getAllQuestions()

    suspend fun seedMathematicsOnDemand() = withContext(Dispatchers.IO) {
        db.courseDao().insertCourses(listOf(com.example.data.seed.MathematicsCurriculumFoundation.COURSE_JEE))
        db.subjectDao().insertSubjects(listOf(com.example.data.seed.MathematicsCurriculumFoundation.SUBJECT_MATHEMATICS))
        db.chapterDao().insertChapters(com.example.data.seed.MathematicsCurriculumFoundation.getAllChapters())
        db.conceptDao().insertConcepts(com.example.data.seed.MathematicsCurriculumFoundation.getAllConcepts())
        com.example.data.seed.MathematicsCurriculumFoundation.getAllContents().forEach {
            db.conceptContentDao().insertContent(ReviewedCurriculum.correct(it))
        }
        com.example.data.seed.MathematicsCurriculumFoundation.getAllQuestions().forEach { (q, opts) ->
            db.questionDao().insertQuestionIfAbsent(q)
            db.questionOptionDao().insertOptionsIfAbsent(opts)
        }
        db.conceptDependencyDao().insertDependencies(com.example.data.seed.MathematicsCurriculumFoundation.getAllDependencies())
        db.ncertFactDao().insertFacts(com.example.data.seed.MathematicsCurriculumFoundation.getAllNcertFacts())
        val qIdsMath = db.questionDao().getAllQuestionsSync().map { it.id }.toSet()
        val cIdsMath = db.conceptDao().getAllConceptsSync().map { it.id }.toSet()
        db.pyqMappingDao().insertPyqMappings(com.example.data.seed.MathematicsCurriculumFoundation.getAllPyqMappings().filter { it.questionId in qIdsMath && it.conceptId in cIdsMath })
        db.revisionCardDao().insertRevisionCards(com.example.data.seed.MathematicsCurriculumFoundation.getAllRevisionCards())
        val mathAssessments = com.example.data.seed.MathematicsCurriculumFoundation.getDefaultAssessments()
        db.assessmentDao().insertAssessmentsIfAbsent(mathAssessments)
        ensureAssessmentQuestionLinks(mathAssessments)
    }

    fun getJeePhysicsChapters(): List<ChapterEntity> = com.example.data.seed.JeePhysicsCurriculumFoundation.getAllChapters()
    fun getJeePhysicsConcepts(): List<ConceptEntity> = com.example.data.seed.JeePhysicsCurriculumFoundation.getAllConcepts()
    fun getJeePhysicsQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = com.example.data.seed.JeePhysicsCurriculumFoundation.getAllQuestions()

    suspend fun seedJeePhysicsOnDemand() = withContext(Dispatchers.IO) {
        db.courseDao().insertCourses(listOf(com.example.data.seed.JeePhysicsCurriculumFoundation.COURSE_JEE))
        db.subjectDao().insertSubjects(listOf(com.example.data.seed.JeePhysicsCurriculumFoundation.SUBJECT_JEE_PHYSICS))
        db.chapterDao().insertChapters(com.example.data.seed.JeePhysicsCurriculumFoundation.getAllChapters())
        db.conceptDao().insertConcepts(com.example.data.seed.JeePhysicsCurriculumFoundation.getAllConcepts())
        com.example.data.seed.JeePhysicsCurriculumFoundation.getAllContents().forEach {
            db.conceptContentDao().insertContent(ReviewedCurriculum.correct(it))
        }
        com.example.data.seed.JeePhysicsCurriculumFoundation.getAllQuestions().forEach { (q, opts) ->
            db.questionDao().insertQuestionIfAbsent(q)
            db.questionOptionDao().insertOptionsIfAbsent(opts)
        }
        db.conceptDependencyDao().insertDependencies(com.example.data.seed.JeePhysicsCurriculumFoundation.getAllDependencies())
        db.ncertFactDao().insertFacts(com.example.data.seed.JeePhysicsCurriculumFoundation.getAllNcertFacts())
        val qIdsJp = db.questionDao().getAllQuestionsSync().map { it.id }.toSet()
        val cIdsJp = db.conceptDao().getAllConceptsSync().map { it.id }.toSet()
        db.pyqMappingDao().insertPyqMappings(com.example.data.seed.JeePhysicsCurriculumFoundation.getAllPyqMappings().filter { it.questionId in qIdsJp && it.conceptId in cIdsJp })
        db.revisionCardDao().insertRevisionCards(com.example.data.seed.JeePhysicsCurriculumFoundation.getAllRevisionCards())
        val jeePhysicsAssessments = com.example.data.seed.JeePhysicsCurriculumFoundation.getDefaultAssessments()
        db.assessmentDao().insertAssessmentsIfAbsent(jeePhysicsAssessments)
        ensureAssessmentQuestionLinks(jeePhysicsAssessments)
    }

    fun getJeeChemistryChapters(): List<ChapterEntity> = com.example.data.seed.JeeChemistryCurriculumFoundation.getAllChapters()
    fun getJeeChemistryConcepts(): List<ConceptEntity> = com.example.data.seed.JeeChemistryCurriculumFoundation.getAllConcepts()
    fun getJeeChemistryQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = com.example.data.seed.JeeChemistryCurriculumFoundation.getAllQuestions()

    suspend fun seedJeeChemistryOnDemand() = withContext(Dispatchers.IO) {
        db.courseDao().insertCourses(listOf(com.example.data.seed.JeeChemistryCurriculumFoundation.COURSE_JEE))
        db.subjectDao().insertSubjects(listOf(com.example.data.seed.JeeChemistryCurriculumFoundation.SUBJECT_JEE_CHEMISTRY))
        db.chapterDao().insertChapters(com.example.data.seed.JeeChemistryCurriculumFoundation.getAllChapters())
        db.conceptDao().insertConcepts(com.example.data.seed.JeeChemistryCurriculumFoundation.getAllConcepts())
        com.example.data.seed.JeeChemistryCurriculumFoundation.getAllContents().forEach {
            db.conceptContentDao().insertContent(ReviewedCurriculum.correct(it))
        }
        com.example.data.seed.JeeChemistryCurriculumFoundation.getAllQuestions().forEach { (q, opts) ->
            db.questionDao().insertQuestionIfAbsent(q)
            db.questionOptionDao().insertOptionsIfAbsent(opts)
        }
        db.conceptDependencyDao().insertDependencies(com.example.data.seed.JeeChemistryCurriculumFoundation.getAllDependencies())
        db.ncertFactDao().insertFacts(com.example.data.seed.JeeChemistryCurriculumFoundation.getAllNcertFacts())
        val qIdsJc = db.questionDao().getAllQuestionsSync().map { it.id }.toSet()
        val cIdsJc = db.conceptDao().getAllConceptsSync().map { it.id }.toSet()
        db.pyqMappingDao().insertPyqMappings(com.example.data.seed.JeeChemistryCurriculumFoundation.getAllPyqMappings().filter { it.questionId in qIdsJc && it.conceptId in cIdsJc })
        db.revisionCardDao().insertRevisionCards(com.example.data.seed.JeeChemistryCurriculumFoundation.getAllRevisionCards())
        val jeeChemistryAssessments = com.example.data.seed.JeeChemistryCurriculumFoundation.getDefaultAssessments()
        db.assessmentDao().insertAssessmentsIfAbsent(jeeChemistryAssessments)
        ensureAssessmentQuestionLinks(jeeChemistryAssessments)
    }

    suspend fun seedPhysicsBatch3OnDemand() = withContext(Dispatchers.IO) {
        // Ensure Batch 1 and Batch 2 are present
        seedPhysicsBatch1OnDemand()
        seedPhysicsBatch2OnDemand()

        // Seed Batch 3 Chapters & Concepts
        db.chapterDao().insertChapters(com.example.data.seed.PhysicsBatch3SeedData.getBatch3Chapters())
        db.conceptDao().insertConcepts(com.example.data.seed.PhysicsBatch3SeedData.getAllConcepts())
        com.example.data.seed.PhysicsBatch3SeedData.getAllContents().forEach {
            db.conceptContentDao().insertContent(ReviewedCurriculum.correct(it))
        }
        com.example.data.seed.PhysicsBatch3SeedData.getAllQuestions().forEach { (q, opts) ->
            db.questionDao().insertQuestionIfAbsent(q)
            db.questionOptionDao().insertOptionsIfAbsent(opts)
        }
        db.conceptDependencyDao().insertDependencies(com.example.data.seed.PhysicsBatch3SeedData.getAllDependencies())
        db.ncertFactDao().insertFacts(com.example.data.seed.PhysicsBatch3SeedData.getAllNcertFacts())
        val qIdsB3 = db.questionDao().getAllQuestionsSync().map { it.id }.toSet()
        val cIdsB3 = db.conceptDao().getAllConceptsSync().map { it.id }.toSet()
        db.pyqMappingDao().insertPyqMappings(com.example.data.seed.PhysicsBatch3SeedData.getAllPyqMappings().filter { it.questionId in qIdsB3 && it.conceptId in cIdsB3 })
        val assessments = com.example.data.seed.PhysicsBatch3SeedData.getDefaultAssessments()
        db.assessmentDao().insertAssessmentsIfAbsent(assessments)
        ensureAssessmentQuestionLinks(assessments, physicsAssessmentChapterScopes())
        db.revisionCardDao().insertRevisionCards(com.example.data.seed.PhysicsBatch3SeedData.getAllRevisionCards())
        db.sourceEvidenceDao().insertEvidence(com.example.data.seed.PhysicsBatch3SeedData.getAllSourceEvidence())
        db.contentClaimDao().insertClaims(com.example.data.seed.PhysicsBatch3SeedData.getAllContentClaims())
    }

    /** Chapter membership used only when repairing multi-chapter Physics assessment links. */
    private fun physicsAssessmentChapterScopes(): Map<String, Set<String>> = mapOf(
        "test_phys_batch1_grand_mechanics_assessment" to linkedSetOf(
            "chap_phys_units_measurements",
            "chap_phys_kinematics",
            "chap_phys_laws_of_motion",
            "chap_phys_work_energy_power",
            "chap_phys_rotational_motion",
            "chap_phys_gravitation"
        ),
        "test_phys_batch2_thermal_waves_mastery" to linkedSetOf(
            "chap_phys_properties_of_bulk_matter",
            "chap_phys_thermodynamics",
            "chap_phys_kinetic_theory",
            "chap_phys_oscillations",
            "chap_phys_waves"
        ),
        // These definitions describe multiple chapters, so their legacy single chapterId is stale.
        "test_phys_emi_ac_mastery" to linkedSetOf(
            "chap_phys_electromagnetic_induction",
            "chap_phys_alternating_current"
        ),
        "test_phys_modern_physics_mastery" to linkedSetOf(
            "chap_phys_dual_nature",
            "chap_phys_atoms",
            "chap_phys_nuclei",
            "chap_phys_semiconductors"
        ),
        "test_phys_batch3_class12_grand_mastery" to linkedSetOf(
            "chap_phys_electrostatics",
            "chap_phys_current_electricity",
            "chap_phys_magnetic_effects_magnetism",
            "chap_phys_electromagnetic_induction",
            "chap_phys_alternating_current",
            "chap_phys_electromagnetic_waves",
            "chap_phys_optics",
            "chap_phys_dual_nature",
            "chap_phys_atoms",
            "chap_phys_nuclei",
            "chap_phys_semiconductors"
        )
    )

    private suspend fun ensureAssessmentQuestionLinks(
        definitions: List<AssessmentDefinitionEntity>,
        chapterScopes: Map<String, Set<String>> = emptyMap()
    ) {
        for (definition in definitions) {
            db.withTransaction {
                val effectiveDefinition =
                    db.assessmentDao().getAssessmentById(definition.id)
                if (effectiveDefinition == null) {
                    android.util.Log.w(
                        "PREPVIA_AssessmentRepair",
                        "Skipping missing assessment definition ${definition.id}; definitions are not created by repair"
                    )
                    return@withTransaction
                }

                val existingLinks =
                    db.assessmentDao().getQuestionsForAssessment(effectiveDefinition.id)
                if (existingLinks.isNotEmpty()) {
                    return@withTransaction
                }

                val chapterIds = chapterScopes[effectiveDefinition.id]
                val selectionMode = runCatching {
                    AssessmentSelectionMode.valueOf(effectiveDefinition.selectionMode)
                }.getOrDefault(AssessmentSelectionMode.CURRICULUM)
                val selectionChapterId = if (chapterIds != null) null else effectiveDefinition.chapterId
                val selected = assessmentQuestionSelectionService.selectQuestions(
                    selectionMode = selectionMode,
                    subjectId = effectiveDefinition.subjectId,
                    chapterId = selectionChapterId,
                    chapterIds = chapterIds,
                    conceptId = effectiveDefinition.conceptId,
                    targetCount = effectiveDefinition.questionCount
                )

                if (selected.size != effectiveDefinition.questionCount) {
                    android.util.Log.w(
                        "PREPVIA_AssessmentRepair",
                        "Deferring assessment ${effectiveDefinition.id}: requested=" +
                            "${effectiveDefinition.questionCount}, available=${selected.size}; no links or definition fields changed"
                    )
                    return@withTransaction
                }

                val links = selected.mapIndexed { index, question ->
                    AssessmentQuestionEntity(
                        assessmentId = effectiveDefinition.id,
                        questionId = question.id,
                        orderIndex = index + 1,
                        marks = effectiveDefinition.marksPerQuestion,
                        negativeMarks = effectiveDefinition.negativeMarks,
                        conceptId = question.conceptId
                    )
                }

                db.assessmentDao().insertAssessmentQuestions(links)
                val persistedLinks =
                    db.assessmentDao().getQuestionsForAssessment(effectiveDefinition.id)
                check(
                    persistedLinks.size == effectiveDefinition.questionCount &&
                        persistedLinks.map { it.questionId }.toSet() == selected.map { it.id }.toSet()
                ) {
                    "Assessment link repair did not persist the complete unique set for ${effectiveDefinition.id}"
                }
            }
        }
    }

    fun getProfile(learnerId: String = "default_learner"): Flow<LearnerProfileEntity?> =
        db.learnerProfileDao().getProfile(learnerId)

    suspend fun getProfileSync(learnerId: String = "default_learner"): LearnerProfileEntity? = withContext(Dispatchers.IO) {
        db.learnerProfileDao().getProfileSync(learnerId)
    }

    suspend fun updateProfile(targetExam: String, fullName: String, learnerId: String = "default_learner") = withContext(Dispatchers.IO) {
        val existing = db.learnerProfileDao().getProfileSync(learnerId)
        val updated = (existing ?: LearnerProfileEntity(id = learnerId)).copy(
            targetExam = targetExam,
            fullName = fullName,
            targetSubject = when (targetExam) {
                "NEET" -> "NEET Biology"
                "JEE_MAIN" -> "JEE Main Mathematics"
                "JEE_ADVANCED" -> "JEE Advanced Mathematics"
                else -> "JEE Mathematics"
            }
        )
        db.learnerProfileDao().insertOrUpdateProfile(updated)
    }

    /**
     * UNIFIED PREPVIA INTEGRATION:
     * Deterministic, exam-isolated queries controlling curriculum, questions, assessments,
     * revision, and recommendations.
     */
    fun getSubjectsForExam(targetExam: String): List<SubjectEntity> {
        return when (targetExam) {
            "JEE_MAIN", "JEE_ADVANCED" -> listOf(
                com.example.data.seed.MathematicsCurriculumFoundation.SUBJECT_MATHEMATICS,
                com.example.data.seed.JeePhysicsCurriculumFoundation.SUBJECT_JEE_PHYSICS,
                com.example.data.seed.JeeChemistryCurriculumFoundation.SUBJECT_JEE_CHEMISTRY
            )
            else -> listOf(
                PilotData.SUBJECT_BIOLOGY,
                com.example.data.seed.PhysicsCurriculumFoundation.SUBJECT_PHYSICS,
                com.example.data.seed.ChemistryBatch1SeedData.SUBJECT_CHEMISTRY
            )
        }
    }

    suspend fun getChaptersForExam(targetExam: String): List<ChapterEntity> = withContext(Dispatchers.IO) {
        val subjectIds = getSubjectsForExam(targetExam).map { it.id }.toSet()
        val all = db.chapterDao().getAllChaptersSync().filter { subjectIds.contains(it.subjectId) }
        when (targetExam) {
            "NEET" -> all.filter { it.id != "chap_chem_states_of_matter" }
            "JEE_MAIN" -> all.filter { it.id != "chap_chem_states_of_matter" }
            else -> all
        }
    }

    suspend fun getConceptsForExam(targetExam: String): List<ConceptEntity> = withContext(Dispatchers.IO) {
        val chapters = getChaptersForExam(targetExam)
        val chapterIds = chapters.map { it.id }.toSet()
        db.conceptDao().getAllConceptsSync().filter { chapterIds.contains(it.chapterId) }
    }

    suspend fun getQuestionsForExam(targetExam: String): List<QuestionEntity> = withContext(Dispatchers.IO) {
        val concepts = getConceptsForExam(targetExam)
        val conceptIds = concepts.map { it.id }.toSet()
        val allQuestions = db.questionDao().getEligiblePublishedQuestionsSync().filter { conceptIds.contains(it.conceptId) }
        when (targetExam) {
            "JEE_MAIN" -> {
                allQuestions.filter { !it.id.contains("potentiometer") }
            }
            "NEET" -> {
                allQuestions.filter { !it.conceptId.contains("states_of_matter") && !it.conceptId.contains("real_gases_vdw") && !it.conceptId.contains("liquid_state") }
            }
            else -> allQuestions
        }
    }

    suspend fun getAssessmentsForExam(targetExam: String): List<AssessmentDefinitionEntity> = withContext(Dispatchers.IO) {
        // The assessment definition's explicit exam type is authoritative.
        // Subject similarity does not authorize a Main paper for Advanced (or vice versa).
        val allowedSubjects = when (targetExam) {
            "NEET" -> setOf("BIOLOGY", "PHYSICS", "CHEMISTRY", "COMBINED", "subj_bio", "subj_phys", "subj_chem", "subj_combined")
            "JEE_MAIN", "JEE_ADVANCED" -> setOf("MATHEMATICS", "PHYSICS", "CHEMISTRY", "COMBINED", "subj_math", "subj_jee_phys", "subj_jee_chem", "subj_combined")
            else -> return@withContext emptyList()
        }
        db.assessmentDao().getAllPublishedAssessmentsSync().filter {
            it.examType == targetExam && it.subjectId in allowedSubjects
        }
    }

    suspend fun getRevisionCardsForExam(targetExam: String): List<RevisionCardEntity> = withContext(Dispatchers.IO) {
        val concepts = getConceptsForExam(targetExam)
        val conceptIds = concepts.map { it.id }.toSet()
        db.revisionCardDao().getAllRevisionCardsSync().filter { conceptIds.contains(it.conceptId) }
    }

    suspend fun initializeSeedDataIfNeeded() = withContext(Dispatchers.IO) {
        android.util.Log.i("PREPVIA_InitTrace", "Initialization started")
        val existingConcepts = db.conceptDao().getAllConcepts().firstOrNull() ?: emptyList()
        if (existingConcepts.isEmpty()) {
            // Seed Profile
            db.learnerProfileDao().insertOrUpdateProfile(
                LearnerProfileEntity(
                    id = "default_learner",
                    targetExam = "NEET",
                    fullName = "Aspirant Rahul",
                    targetSubject = "NEET Biology"
                )
            )

            // Seed Courses
            db.courseDao().insertCourses(listOf(PilotData.COURSE_NEET, PilotData.COURSE_GENERAL))
            // Seed Subjects (Biology + Chemistry + Physics)
            db.subjectDao().insertSubjects(listOf(
                PilotData.SUBJECT_BIOLOGY,
                com.example.data.seed.ChemistryBatch1SeedData.SUBJECT_CHEMISTRY,
                com.example.data.seed.PhysicsBatch1SeedData.SUBJECT_PHYSICS
            ))
            // Seed All Curriculum Chapters across Biology (32), Chemistry Batch 1 (5), Chemistry Batch 2 (5), and Chemistry Batch 3 (5)
            db.chapterDao().insertChapters(
                PilotData.getAllCurriculumChapters() +
                com.example.data.seed.ChemistryBatch1SeedData.getBatch1Chapters() +
                com.example.data.seed.ChemistryBatch2SeedData.getBatch2Chapters() +
                com.example.data.seed.ChemistryBatch3SeedData.getBatch3Chapters()
            )
            // Seed Concepts (Biology + Chemistry Batch 1, 2 & 3)
            db.conceptDao().insertConcepts(
                PilotData.getPilotConcepts() +
                com.example.data.seed.ChemistryBatch1SeedData.getAllConcepts() +
                com.example.data.seed.ChemistryBatch2SeedData.getAllConcepts() +
                com.example.data.seed.ChemistryBatch3SeedData.getAllConcepts()
            )

            // Seed Initial Contents
            for (content in PilotData.getInitialContents() +
                com.example.data.seed.ChemistryBatch1SeedData.getAllContents() +
                com.example.data.seed.ChemistryBatch2SeedData.getAllContents() +
                com.example.data.seed.ChemistryBatch3SeedData.getAllContents()) {
                db.conceptContentDao().insertContent(content)
            }

            // Seed Initial Questions
            for ((q, options) in PilotData.getInitialQuestions() +
                com.example.data.seed.ChemistryBatch1SeedData.getAllQuestions() +
                com.example.data.seed.ChemistryBatch2SeedData.getAllQuestions() +
                com.example.data.seed.ChemistryBatch3SeedData.getAllQuestions()) {
                db.questionDao().insertQuestionIfAbsent(q)
                db.questionOptionDao().insertOptionsIfAbsent(options)
            }

            // Seed Concept Graph Dependencies
            db.conceptDependencyDao().insertDependencies(
                PilotData.getPilotDependencies() +
                com.example.data.seed.ChemistryBatch1SeedData.getAllDependencies() +
                com.example.data.seed.ChemistryBatch2SeedData.getAllDependencies() +
                com.example.data.seed.ChemistryBatch3SeedData.getAllDependencies()
            )

            // Seed NCERT Facts
            db.ncertFactDao().insertFacts(
                PilotData.getPilotNcertFacts() +
                com.example.data.seed.ChemistryBatch1SeedData.getAllNcertFacts() +
                com.example.data.seed.ChemistryBatch2SeedData.getAllNcertFacts() +
                com.example.data.seed.ChemistryBatch3SeedData.getAllNcertFacts()
            )

            // Seed Content Generation Queue items
            db.contentQueueDao().insertQueueItems(PilotData.getPilotQueueItems())

            // Seed PYQ mappings safely with foreign key validation
            val existingQuestionIds = db.questionDao().getAllQuestionsSync().map { it.id }.toSet()
            val existingConceptIds = db.conceptDao().getAllConceptsSync().map { it.id }.toSet()
            val allPyqs = (
                PilotData.getPilotPyqMappings() +
                com.example.data.seed.ChemistryBatch1SeedData.getAllPyqMappings() +
                com.example.data.seed.ChemistryBatch2SeedData.getAllPyqMappings() +
                com.example.data.seed.ChemistryBatch3SeedData.getAllPyqMappings()
            ).filter { it.questionId in existingQuestionIds && it.conceptId in existingConceptIds }
            db.pyqMappingDao().insertPyqMappings(allPyqs)

            // Seed diagnostic on cellular respiration to give rich initial dashboard
            db.diagnosticDao().insertDiagnostic(
                DiagnosticEntity(
                    learnerId = "default_learner",
                    conceptId = "c_cellular_respiration",
                    scorePct = 66,
                    level = "Intermediate",
                    flagTutorFollowUp = false,
                    takenAt = System.currentTimeMillis() - 86400000L
                )
            )

            // Seed Quality Intelligence Data (Source Evidence, Claims, Audits, Queue, Health, Versions, Signals)
            db.sourceEvidenceDao().insertEvidence(
                QualityIntelligenceSeedData.getSourceEvidence() +
                com.example.data.seed.ChemistryBatch1SeedData.getAllSourceEvidence() +
                com.example.data.seed.ChemistryBatch2SeedData.getAllSourceEvidence() +
                com.example.data.seed.ChemistryBatch3SeedData.getAllSourceEvidence()
            )
            db.contentClaimDao().insertClaims(
                QualityIntelligenceSeedData.getContentClaims() +
                com.example.data.seed.ChemistryBatch1SeedData.getAllContentClaims() +
                com.example.data.seed.ChemistryBatch2SeedData.getAllContentClaims() +
                com.example.data.seed.ChemistryBatch3SeedData.getAllContentClaims()
            )
            db.humanAuditDao().insertAudits(QualityIntelligenceSeedData.getHumanAudits())
            db.qualityAuditQueueDao().insertQueueItems(QualityIntelligenceSeedData.getQualityAuditQueue())
            db.contentHealthDao().insertAllHealth(QualityIntelligenceSeedData.getContentHealthList())
            db.contentVersionDao().insertVersions(QualityIntelligenceSeedData.getContentVersions())
            db.qualitySignalDao().insertSignals(QualityIntelligenceSeedData.getQualitySignals())

            // Seed Phase 3A, 3B, 3C and 3F Revision Cards + Chemistry Batch 1, 2 & 3 Revision Cards
            db.revisionCardDao().insertRevisionCards(
                com.example.data.seed.BenchmarkChapterData.getBenchmarkRevisionCards() +
                com.example.data.seed.HumanHealthChapterData.getHumanHealthRevisionCards() +
                com.example.data.seed.ExcretionChapterData.getExcretionRevisionCards() +
                com.example.data.seed.MicrobesChapterData.getMicrobesRevisionCards() +
                com.example.data.seed.AnatomyChapterData.getAnatomyRevisionCards() +
                com.example.data.seed.BiomoleculesChapterData.getBiomoleculesRevisionCards() +
                com.example.data.seed.BreathingChapterData.getBreathingRevisionCards() +
                com.example.data.seed.PlantKingdomChapterData.getPlantKingdomRevisionCards() +
                com.example.data.seed.ReproductiveHealthChapterData.getReproductiveHealthRevisionCards() +
                com.example.data.seed.CellCycleChapterData.getCellCycleRevisionCards() +
                com.example.data.seed.AnimalKingdomChapterData.getAnimalKingdomRevisionCards() +
                com.example.data.seed.MorphologyChapterData.getMorphologyRevisionCards() +
                com.example.data.seed.LocomotionChapterData.getLocomotionRevisionCards() +
                com.example.data.seed.ChemicalCoordinationChapterData.getChemicalCoordinationRevisionCards() +
                com.example.data.seed.LivingWorldChapterData.getLivingWorldRevisionCards() +
                com.example.data.seed.BiologicalClassificationChapterData.getBiologicalClassificationRevisionCards() +
                com.example.data.seed.StructuralOrganisationChapterData.getStructuralOrganisationRevisionCards() +
                com.example.data.seed.PlantGrowthChapterData.getPlantGrowthRevisionCards() +
                com.example.data.seed.ChemistryBatch1SeedData.getAllRevisionCards() +
                com.example.data.seed.ChemistryBatch2SeedData.getAllRevisionCards() +
                com.example.data.seed.ChemistryBatch3SeedData.getAllRevisionCards()
            )

            // Initial AI Requests seed
            db.aiRequestDao().insertRequest(
                AiRequestEntity(
                    taskType = "concept_generation",
                    model = "gemini-3.1-pro-preview",
                    tokensIn = 1420,
                    tokensOut = 2100,
                    costUsd = 0.012,
                    conceptId = "c_photosynthesis_light",
                    promptSnippet = "Structured Learning Package for Light Reactions"
                )
            )

            // Activate NEET Physics Foundation (Batches 1, 2 and 3)
            seedPhysicsBatch3OnDemand()
        }

        // Idempotency & existing DB migration check: Ensure NEET Physics is seeded even if DB already existed
        val existingPhys = db.chapterDao().getAllChaptersSync().any { it.subjectId == "subj_phys" }
        if (!existingPhys) {
            seedPhysicsBatch3OnDemand()
        }

        // Seed Assessments if not present
        seedDefaultAssessmentsIfNonePublished()

        // Seed Sunday Common NEET Biology Exam if not present
        val existingSundayExams = db.sundayExamDao().getAllExamsSync()
        if (existingSundayExams.isEmpty()) {
            sundayExamService.createSundayExam(
                title = "SUNDAY COMMON NEET BIOLOGY TEST",
                description = "Official weekly recurring competitive mock examination for NEET Biology aspirants.",
                durationSeconds = SundayExamService.DEFAULT_DURATION_SECONDS,
                questionCount = 50,
                questionStrategy = "MIXED"
            )
        }

        // Always ensure JEE Mathematics is seeded
        val existingMath = db.conceptDao().getConceptById("c_math_sets_relations")
        if (existingMath == null) {
            seedMathematicsOnDemand()
        }

        // Repair missing options for existing JEE Mathematics questions only.
        // Existing questions and option records are never replaced or deleted.
        val existingMathQuestionIds = db.questionDao().getAllQuestionsSync()
            .map { it.id }
            .toSet()
        val existingMathOptionIds = db.questionOptionDao().getAllOptionsSync()
            .map { it.id }
            .toMutableSet()
        val missingMathOptions = mutableListOf<QuestionOptionEntity>()

        for ((question, options) in com.example.data.seed.MathematicsCurriculumFoundation.getAllQuestions()) {
            if (question.id in existingMathQuestionIds) {
                for (option in options) {
                    if (existingMathOptionIds.add(option.id)) {
                        missingMathOptions.add(option)
                    }
                }
            }
        }

        if (missingMathOptions.isNotEmpty()) {
            db.questionOptionDao().insertOptions(missingMathOptions)
            android.util.Log.i("PREPVIA_InitTrace", "Restored ${missingMathOptions.size} missing mathematics options")
        }

        // Always ensure JEE Physics is seeded
        val existingJeePhys = db.conceptDao().getConceptById("c_jee_phys_projectile_motion")
        if (existingJeePhys == null) {
            seedJeePhysicsOnDemand()
        }

        // Always ensure JEE Chemistry is seeded
        val existingJeeChem = db.conceptDao().getConceptById("c_jee_chem_mole_real_gases")
        if (existingJeeChem == null) {
            seedJeeChemistryOnDemand()
        }


        for (conceptId in ReviewedCurriculum.conceptIds) {
            val stored = db.conceptContentDao().getLatestPublishedContentForConceptSync(conceptId) ?: continue
            val corrected = ReviewedCurriculum.correct(stored)
            if (corrected != stored) db.conceptContentDao().insertContent(corrected)
        }

        android.util.Log.i("PREPVIA_InitTrace", "Reached assessment repair calls")
        // Repair assessments left behind by earlier builds where definitions existed but links were absent.
        ensureAssessmentQuestionLinks(com.example.data.seed.MathematicsCurriculumFoundation.getDefaultAssessments())
        ensureAssessmentQuestionLinks(com.example.data.seed.JeePhysicsCurriculumFoundation.getDefaultAssessments())
        ensureAssessmentQuestionLinks(com.example.data.seed.JeeChemistryCurriculumFoundation.getDefaultAssessments())
        ensureAssessmentQuestionLinks(
            com.example.data.seed.PhysicsBatch1SeedData.getDefaultAssessments() +
                com.example.data.seed.PhysicsBatch2SeedData.getDefaultAssessments() +
                com.example.data.seed.PhysicsBatch3SeedData.getDefaultAssessments(),
            physicsAssessmentChapterScopes()
        )
        android.util.Log.i("PREPVIA_InitTrace", "All assessment repair calls completed")
    }

    internal suspend fun seedDefaultAssessmentsIfNonePublished() {
        if (db.assessmentDao().getAllPublishedAssessmentsSync().isNotEmpty()) return

        val defaults = AssessmentSeedData.getDefaultAssessments() +
            com.example.data.seed.ChemistryBatch1SeedData.getDefaultAssessments() +
            com.example.data.seed.ChemistryBatch2SeedData.getDefaultAssessments() +
            com.example.data.seed.ChemistryBatch3SeedData.getDefaultAssessments()
        for (definition in defaults) {
            val questions = assessmentQuestionSelectionService.selectQuestions(
                selectionMode = AssessmentSelectionMode.valueOf(definition.selectionMode),
                subjectId = definition.subjectId,
                chapterId = definition.chapterId,
                conceptId = definition.conceptId,
                targetCount = definition.questionCount
            )
            val count = questions.size
            val safeDefinition = definition.copy(
                questionCount = count,
                maximumMarks = count * definition.marksPerQuestion
            )
            val links = questions.mapIndexed { index, question ->
                AssessmentQuestionEntity(
                    assessmentId = definition.id,
                    questionId = question.id,
                    orderIndex = index + 1,
                    marks = definition.marksPerQuestion,
                    negativeMarks = definition.negativeMarks,
                    conceptId = question.conceptId
                )
            }
            db.withTransaction {
                val insertedRowId = db.assessmentDao().insertAssessmentIfAbsent(safeDefinition)
                if (insertedRowId >= 0L) {
                    db.assessmentDao().insertAssessmentQuestions(links)
                }
            }
        }
    }

    val allEvidence: Flow<List<SourceEvidenceEntity>> = db.sourceEvidenceDao().getAllEvidence().map { rows -> rows.map(AcademicEvidenceSafety::evidence) }
    val allClaims: Flow<List<ContentClaimEntity>> = db.contentClaimDao().getAllClaims().map { rows -> rows.map(AcademicEvidenceSafety::claim) }
    val allHumanAudits: Flow<List<HumanAuditEntity>> = db.humanAuditDao().getAllAudits().map { rows -> rows.map(AcademicEvidenceSafety::audit) }
    val qualityAuditQueue: Flow<List<QualityAuditQueueItemEntity>> = db.qualityAuditQueueDao().getAllQueueItems()
    val allQualitySignals: Flow<List<QualitySignalEntity>> = db.qualitySignalDao().getAllSignals()
    val allContentHealth: Flow<List<ContentHealthEntity>> = db.contentHealthDao().getAllHealth().map { rows -> rows.map(AcademicEvidenceSafety::health) }
    val allContentVersions: Flow<List<ContentVersionEntity>> = db.contentVersionDao().getAllVersions().map { rows -> rows.map(AcademicEvidenceSafety::version) }
    val allStudentFeedback: Flow<List<StudentFeedbackEntity>> = db.studentFeedbackDao().getAllFeedback()
    val allQuestionFeedback: Flow<List<QuestionFeedbackEntity>> = db.questionFeedbackDao().getAllQuestionFeedback()

    fun observeConceptDetails(
        conceptId: String,
        studentId: String,
        publishedOnly: Boolean = true
    ): Flow<ConceptWithFullDetails?> {
        val contentFlow = if (publishedOnly) db.conceptContentDao().observeLatestPublishedContent(conceptId)
        else db.conceptContentDao().getLatestContentForConcept(conceptId)
        return combine(
            db.conceptDao().getAllConcepts(),
            db.chapterDao().getAllChapters(),
            contentFlow,
            (if (publishedOnly) db.questionDao().observeEligiblePublishedQuestions(conceptId) else db.questionDao().getQuestionsForConcept(conceptId)),
            db.questionOptionDao().getAllOptions(),
            db.learnerDao().observeMasteryForConcept(conceptId, studentId),
            db.conceptDependencyDao().getAllDependencies(),
            db.ncertFactDao().getFactsForConcept(conceptId),
            db.sourceEvidenceDao().getEvidenceForConcept(conceptId),
            db.contentClaimDao().getClaimsForConcept(conceptId),
            db.contentHealthDao().getHealthForConcept(conceptId),
            db.humanAuditDao().getLatestAuditForConcept(conceptId),
            db.subjectDao().getAllSubjects(),
            db.courseDao().getAllCourses()
        ) { args ->
            val concepts = args[0] as List<ConceptEntity>
            val chapters = args[1] as List<ChapterEntity>
            val content = (args[2] as? ConceptContentEntity)?.let(ReviewedCurriculum::correct)
            val questions = args[3] as List<QuestionEntity>
            val allOptions = args[4] as List<QuestionOptionEntity>
            val mastery = args[5] as? LearnerMasteryEntity
            val allDeps = args[6] as List<com.example.data.model.ConceptDependencyEntity>
            val ncertFacts = args[7] as List<com.example.data.model.NcertFactEntity>
            val evidenceList = args[8] as List<SourceEvidenceEntity>
            val claimsList = args[9] as List<ContentClaimEntity>
            val health = args[10] as? ContentHealthEntity
            val audit = args[11] as? HumanAuditEntity

            val concept = concepts.find { it.id == conceptId } ?: return@combine null
            val chapter = chapters.find { it.id == concept.chapterId } ?: return@combine null
            val subject = (args[12] as List<SubjectEntity>).find { it.id == chapter.subjectId } ?: return@combine null
            val course = (args[13] as List<CourseEntity>).find { it.id == subject.courseId } ?: return@combine null

            val visibleQuestions = if (publishedOnly) questions.filter { it.status.equals("published", ignoreCase = true) } else questions
            val questionWithOptions = visibleQuestions.mapNotNull { q ->
                val options = allOptions.filter { it.questionId == q.id }
                if (publishedOnly && !isValidPracticeQuestion(q, options)) return@mapNotNull null
                QuestionWithOptions(
                    question = q,
                    options = options
                )
            }

            val prereqIds = allDeps.filter { it.toConceptId == conceptId && it.relationType == "PREREQUISITE" }.map { it.fromConceptId }
            val dependentIds = allDeps.filter { it.fromConceptId == conceptId && it.relationType == "PREREQUISITE" }.map { it.toConceptId }

            val prereqConcepts = concepts.filter { it.id in prereqIds }
            val dependentConcepts = concepts.filter { it.id in dependentIds }

            ConceptWithFullDetails(
                concept = concept,
                chapterName = chapter.name,
                subjectName = subject.name,
                courseName = course.name,
                content = content,
                questions = questionWithOptions,
                mastery = mastery,
                prerequisites = prereqConcepts,
                dependentConcepts = dependentConcepts,
                ncertFacts = ncertFacts,
                evidenceList = evidenceList.map(AcademicEvidenceSafety::evidence),
                claimsList = claimsList.map(AcademicEvidenceSafety::claim),
                health = health?.let(AcademicEvidenceSafety::health),
                audit = audit?.let(AcademicEvidenceSafety::audit)
            )
        }
    }


    suspend fun generateConceptPackage(
        conceptId: String,
        useHighThinking: Boolean = true,
        sourceNotes: String = ""
    ): Result<ConceptContentEntity> = withContext(Dispatchers.IO) {
        val concept = db.conceptDao().getConceptById(conceptId)
            ?: return@withContext Result.failure(Exception("Concept not found"))

        val chapters = db.chapterDao().getAllChapters().firstOrNull() ?: emptyList()
        val subjects = db.subjectDao().getAllSubjects().firstOrNull() ?: emptyList()

        val chapter = chapters.find { it.id == concept.chapterId }
        val subject = subjects.find { it.id == chapter?.subjectId }

        val existingContent = db.conceptContentDao().getLatestContentForConceptSync(conceptId)
        val effectiveSourceNotes = sourceNotes.ifBlank { existingContent?.sourceNotes ?: "" }

        val gen = geminiClient.generateConceptPackage(
            conceptName = concept.name,
            chapterName = chapter?.name ?: "Curriculum Chapter",
            subjectName = subject?.name ?: "Curriculum",
            sourceNotes = effectiveSourceNotes,
            useHighThinking = useHighThinking
        )

        if (gen.isOfflineRefusal && existingContent != null && existingContent.explanationStandard.isNotBlank()) {
            return@withContext Result.success(existingContent)
        }

        val newVersion = (existingContent?.version ?: 0) + 1

        val newContent = ConceptContentEntity(
            id = UUID.randomUUID().toString(),
            conceptId = conceptId,
            version = newVersion,
            explanationSimple = gen.explanationSimple,
            explanationStandard = gen.explanationStandard,
            explanationAdvanced = gen.explanationAdvanced,
            analogy = gen.analogy,
            examples = gen.examples,
            keyPoints = gen.keyPoints,
            commonMistakes = gen.commonMistakes,
            misconceptions = gen.misconceptions,
            visualSpec = gen.visualSpecJson,
            sourceNotes = effectiveSourceNotes,
            sourceTier = if (gen.isOfflineRefusal) 0 else 3, // AI-pending or offline refusal
            status = if (gen.isOfflineRefusal) "offline_refusal" else "ai_reviewed",
            aiProvider = gen.modelUsed,
            generatedAt = System.currentTimeMillis()
        )

        db.conceptContentDao().insertContent(newContent)

        // Save generated questions
        for (qItem in gen.questions) {
            val qEntity = QuestionEntity(
                id = UUID.randomUUID().toString(),
                conceptId = conceptId,
                difficulty = qItem.difficulty,
                prompt = qItem.prompt,
                explanation = qItem.explanation,
                status = "draft",
                aiProvider = gen.modelUsed,
                generatedAt = System.currentTimeMillis()
            )
            db.questionDao().insertQuestion(qEntity)

            val optEntities = qItem.options.map { opt ->
                QuestionOptionEntity(
                    id = UUID.randomUUID().toString(),
                    questionId = qEntity.id,
                    label = opt.label,
                    text = opt.text,
                    isCorrect = opt.isCorrect
                )
            }
            db.questionOptionDao().insertOptions(optEntities)
        }

        // Log AI Request
        db.aiRequestDao().insertRequest(
            AiRequestEntity(
                taskType = "concept_generation",
                model = gen.modelUsed,
                tokensIn = gen.tokensIn,
                tokensOut = gen.tokensOut,
                costUsd = gen.costUsd,
                conceptId = conceptId,
                promptSnippet = "Package Generation for ${concept.name}"
            )
        )

        Result.success(newContent)
    }

    suspend fun searchGroundingNotes(conceptId: String): Result<String> = withContext(Dispatchers.IO) {
        val concept = db.conceptDao().getConceptById(conceptId)
            ?: return@withContext Result.failure(Exception("Concept not found"))

        val chapters = db.chapterDao().getAllChapters().firstOrNull() ?: emptyList()
        val subjects = db.subjectDao().getAllSubjects().firstOrNull() ?: emptyList()

        val chapter = chapters.find { it.id == concept.chapterId }
        val subject = subjects.find { it.id == chapter?.subjectId }

        val searchResult = geminiClient.searchGroundingNotes(
            conceptName = concept.name,
            subjectName = subject?.name ?: "Biology"
        )

        db.aiRequestDao().insertRequest(
            AiRequestEntity(
                taskType = "search_grounding",
                model = "gemini-3.5-flash (Google Search)",
                tokensIn = 150,
                tokensOut = searchResult.tokensUsed,
                costUsd = searchResult.costUsd,
                conceptId = conceptId,
                promptSnippet = "Search Grounding for ${concept.name}"
            )
        )

        Result.success(searchResult.enrichedNotes)
    }

    suspend fun saveContentEdits(content: ConceptContentEntity) = withContext(Dispatchers.IO) {
        db.withTransaction {
            val old = db.conceptContentDao().getAllContents().first().firstOrNull { it.id == content.id }
            require(old != null && old.status == "draft" && content.status == "draft" &&
                old.conceptId == content.conceptId && old.version == content.version &&
                !content.conceptId.startsWith("ace_") && !content.id.startsWith("ace_") &&
                db.aceGovernanceDao().membership("note",content.id)==null) { "Only unmanaged draft notes can be edited here" }
            db.conceptContentDao().updateContent(content.copy(approvedBy=null,approvedAt=null))
        }
    }

    suspend fun approveContent(contentId: String, approverName: String) = withContext(Dispatchers.IO) {
        require(false) { "Direct approval disabled; controlled academic review required" }
    }

    suspend fun publishContent(contentId: String) = withContext(Dispatchers.IO) {
        require(false) { "Direct publication disabled; controlled academic publication required" }
    }

    suspend fun updateQuestionStatus(questionId: String, status: String) = withContext(Dispatchers.IO) {
        require(false) { "Direct question status changes disabled; controlled academic review required" }
    }

    suspend fun addCustomQuestion(
        conceptId: String,
        prompt: String,
        difficulty: String,
        explanation: String,
        options: List<Pair<String, Boolean>>
    ) = withContext(Dispatchers.IO) {
        require(!conceptId.startsWith("ace_") && db.conceptDao().getConceptById(conceptId)!=null) { "Use the academic package workflow for ACE concepts" }
        require(prompt.isNotBlank() && explanation.isNotBlank() && difficulty.isNotBlank() &&
            options.size==4 && options.count { it.second }==1 && options.all { it.first.isNotBlank() } &&
            options.map { it.first.trim().lowercase() }.toSet().size==4) { "A question requires four distinct options and one correct answer" }
        db.withTransaction {
            val qId = UUID.randomUUID().toString()
            val question = QuestionEntity(id=qId, conceptId=conceptId, difficulty=difficulty,
                prompt=prompt, explanation=explanation, status="draft", aiProvider="Manual draft")
            db.questionDao().insertQuestion(question)
            db.questionOptionDao().insertOptions(options.mapIndexed { idx, pair ->
                QuestionOptionEntity(id=UUID.randomUUID().toString(), questionId=qId,
                    label=listOf("A","B","C","D")[idx], text=pair.first, isCorrect=pair.second)
            })
        }
    }

    suspend fun createNewConcept(
        chapterId: String,
        name: String,
        difficulty: String = "Medium"
    ): String = withContext(Dispatchers.IO) {
        val slug = name.lowercase().replace("\\s+".toRegex(), "-").replace("[^a-z0-9-]".toRegex(), "")
        val id = "c_" + UUID.randomUUID().toString().take(8)
        val concept = ConceptEntity(
            id = id,
            chapterId = chapterId,
            name = name,
            slug = slug,
            difficulty = difficulty,
            orderIndex = 99
        )
        db.conceptDao().insertConcept(concept)
        id
    }

    // Learner & Spaced Mastery Engine
    suspend fun recordQuestionAttempt(
        studentId: String,
        questionId: String,
        conceptId: String,
        selectedOptionId: String,
        isCorrect: Boolean
    ): LearnerMasteryEntity = withContext(Dispatchers.IO) {
        val attempt = LearnerAttemptEntity(
            studentId = studentId,
            questionId = questionId,
            conceptId = conceptId,
            selectedOptionId = selectedOptionId,
            isCorrect = isCorrect
        )
        db.learnerDao().insertAttempt(attempt)

        // Stage 2 Auto-log to Mistake Book if incorrect
        if (!isCorrect) {
            val existingMistake = db.mistakeBookDao().getMistakeForQuestion(questionId, studentId)
            if (existingMistake == null) {
                db.mistakeBookDao().insertMistake(
                    MistakeBookEntity(
                        learnerId = studentId,
                        questionId = questionId,
                        conceptId = conceptId,
                        selectedOptionId = selectedOptionId,
                        attemptedAt = System.currentTimeMillis(),
                        isResolved = false
                    )
                )
            } else if (existingMistake.isResolved) {
                // Re-open if resolved previously but answered incorrectly again
                db.mistakeBookDao().unresolveMistake(existingMistake.id)
            }
        }

        // Calculate mastery from last 10 attempts
        val recentAttempts = db.learnerDao().getLast10AttemptsForConcept(conceptId, studentId)
        val correctCount = recentAttempts.count { it.isCorrect }
        
        // PRD Formula: mastery_score = (correct_attempts_last_10 / 10) * 100
        val masteryScore = ((correctCount.toDouble() / 10.0) * 100.0).toInt().coerceIn(0, 100)

        // Revision due calculation from PRD Ã‚Â§7:
        // mastery_score >= 80 -> +7 days
        // 50 <= mastery_score < 80 -> +3 days
        // mastery_score < 50 -> +1 day
        val now = System.currentTimeMillis()
        val oneDayMillis = 86400000L
        val revisionDays = when {
            masteryScore >= 80 -> 7
            masteryScore >= 50 -> 3
            else -> 1
        }
        val revisionDueAt = now + (revisionDays * oneDayMillis)

        val masteryEntity = LearnerMasteryEntity(
            conceptId = conceptId,
            studentId = studentId,
            masteryScore = masteryScore,
            totalAttempts = recentAttempts.size,
            correctAttempts = correctCount,
            lastAttemptAt = now,
            revisionDueAt = revisionDueAt
        )
        db.learnerDao().insertOrUpdateMastery(masteryEntity)
        masteryEntity
    }

    // Stage 2 Diagnostic Evaluation (PRD Ã‚Â§4.3)
    suspend fun evaluateAndSaveDiagnostic(
        conceptId: String,
        answers: Map<String, String>, // questionId -> selectedOptionId
        learnerId: String = "default_learner"
    ): DiagnosticEntity = withContext(Dispatchers.IO) {
        val questions = db.questionDao().getEligiblePublishedQuestionsSync().filter { it.conceptId == conceptId }
        val allOptions = db.questionOptionDao().getAllOptionsSync()

        var correctCount = 0
        val totalQuestions = questions.take(3).size.coerceAtLeast(1)

        for (q in questions.take(3)) {
            val selectedOptId = answers[q.id] ?: ""
            val options = allOptions.filter { it.questionId == q.id }
            val correctOpt = options.find { it.isCorrect }
            val isCorrect = selectedOptId.isNotBlank() && selectedOptId == correctOpt?.id

            if (isCorrect) {
                correctCount++
            }

            if (selectedOptId.isNotBlank()) {
                recordQuestionAttempt(
                    studentId = learnerId,
                    questionId = q.id,
                    conceptId = conceptId,
                    selectedOptionId = selectedOptId,
                    isCorrect = isCorrect
                )
            }
        }

        val scorePct = ((correctCount.toDouble() / totalQuestions.toDouble()) * 100.0).toInt().coerceIn(0, 100)
        val level = when {
            scorePct >= 66 -> "Intermediate"
            else -> "Beginner"
        }
        val flagTutorFollowUp = scorePct < 33

        val diagnostic = DiagnosticEntity(
            id = UUID.randomUUID().toString(),
            learnerId = learnerId,
            conceptId = conceptId,
            scorePct = scorePct,
            level = level,
            flagTutorFollowUp = flagTutorFollowUp,
            takenAt = System.currentTimeMillis()
        )
        db.diagnosticDao().insertDiagnostic(diagnostic)
        diagnostic
    }

    fun observeDiagnosticForConcept(conceptId: String, learnerId: String = "default_learner"): Flow<DiagnosticEntity?> =
        db.diagnosticDao().getDiagnosticForConcept(conceptId, learnerId)

    fun observeDiagnosticsForLearner(learnerId: String = "default_learner"): Flow<List<DiagnosticEntity>> =
        db.diagnosticDao().getDiagnosticsForLearner(learnerId)

    // Stage 2 Mistake Book Operations (PRD Ã‚Â§5)
    fun observeMistakesWithDetails(learnerId: String = "default_learner"): Flow<List<MistakeWithDetails>> {
        return combine(
            db.mistakeBookDao().getAllMistakes(learnerId),
            allQuestions,
            db.questionOptionDao().getAllOptions(),
            db.conceptDao().getAllConcepts()
        ) { mistakes, questions, options, concepts ->
            mistakes.mapNotNull { mistake ->
                val question = questions.find { it.id == mistake.questionId } ?: return@mapNotNull null
                val qOptions = options.filter { it.questionId == question.id }
                if (!isValidPracticeQuestion(question, qOptions) || question.conceptId != mistake.conceptId) return@mapNotNull null
                val concept = concepts.find { it.id == mistake.conceptId }
                val selectedOpt = qOptions.find { it.id == mistake.selectedOptionId }
                val correctOpt = qOptions.find { it.isCorrect }
                if (selectedOpt == null || selectedOpt.isCorrect) return@mapNotNull null

                MistakeWithDetails(
                    mistake = mistake,
                    question = question,
                    options = qOptions,
                    conceptName = concept?.name ?: "NEET Biology Concept",
                    selectedOptionText = selectedOpt?.let { "${it.label}. ${it.text}" } ?: "Unanswered",
                    correctOptionText = correctOpt?.let { "${it.label}. ${it.text}" } ?: "Correct Option",
                    explanation = question.explanation
                )
            }
        }
    }

    suspend fun resolveMistake(mistakeId: String) = withContext(Dispatchers.IO) {
        db.mistakeBookDao().resolveMistake(mistakeId, System.currentTimeMillis())
    }

    suspend fun unresolveMistake(mistakeId: String) = withContext(Dispatchers.IO) {
        db.mistakeBookDao().unresolveMistake(mistakeId)
    }

    suspend fun deleteMistake(mistakeId: String) = withContext(Dispatchers.IO) {
        db.mistakeBookDao().deleteMistake(mistakeId)
    }

    // Stage 2 Student Dashboard Metrics Aggregator (PRD Ã‚Â§3)
    fun observeStudentDashboardMetrics(learnerId: String = "default_learner"): Flow<StudentDashboardMetrics> {
        return combine(
            db.conceptDao().getAllConcepts(),
            db.chapterDao().getAllChapters(),
            db.conceptContentDao().getAllPublishedContents(),
            db.learnerDao().getAllMastery(learnerId),
            db.learnerDao().getAllAttempts(learnerId),
            db.diagnosticDao().getDiagnosticsForLearner(learnerId),
            db.mistakeBookDao().getAllMistakes(learnerId),
            db.questionDao().getAllQuestions()
        ) { args: Array<Any> ->
            val concepts = args[0] as List<ConceptEntity>
            val chapters = args[1] as List<ChapterEntity>
            val contents = args[2] as List<ConceptContentEntity>
            val masteryList = args[3] as List<LearnerMasteryEntity>
            val attemptsList = args[4] as List<LearnerAttemptEntity>
            val diagnostics = args[5] as List<DiagnosticEntity>
            val mistakes = args[6] as List<MistakeBookEntity>
            val allQuestionsList = args[7] as List<QuestionEntity>

            val totalAttempts = attemptsList.size
            val correctAttempts = attemptsList.count { it.isCorrect }
            val overallAccuracyPct = if (totalAttempts > 0) {
                ((correctAttempts.toDouble() / totalAttempts.toDouble()) * 100.0).toInt()
            } else 0

            val conceptsMasteredCount = masteryList.count { it.masteryScore >= 80 }
            val unresolvedMistakesTotal = mistakes.count { !it.isResolved }

            val now = System.currentTimeMillis()

            val conceptMetricsList = concepts.map { c ->
                val ch = chapters.find { it.id == c.chapterId }
                val content = contents.find { it.conceptId == c.id }
                val mastery = masteryList.find { it.conceptId == c.id }
                val diagnostic = diagnostics.find { it.conceptId == c.id }
                val conceptMistakesCount = mistakes.count { it.conceptId == c.id && !it.isResolved }
                val qCount = allQuestionsList.count { it.conceptId == c.id }

                ConceptWithStage2Metrics(
                    concept = c,
                    chapterName = ch?.name ?: "Biology Chapter",
                    content = content,
                    mastery = mastery,
                    diagnostic = diagnostic,
                    unresolvedMistakesCount = conceptMistakesCount,
                    questionsCount = qCount
                )
            }

            val revisionsDue = conceptMetricsList.filter {
                val mastery = it.mastery
                mastery != null && mastery.revisionDueAt > 0 && mastery.revisionDueAt <= now
            }

            // Find weakest concept: lowest mastery score, or lowest diagnostic score, or highest mistakes
            val weakest = conceptMetricsList
                .filter { it.mastery != null || it.diagnostic != null || it.unresolvedMistakesCount > 0 }
                .minByOrNull { 
                    val mScore = it.mastery?.masteryScore ?: 50
                    val dScore = it.diagnostic?.scorePct ?: 50
                    (mScore * 2) + dScore - (it.unresolvedMistakesCount * 10)
                } ?: conceptMetricsList.firstOrNull()

            StudentDashboardMetrics(
                overallAccuracyPct = overallAccuracyPct,
                totalAttempts = totalAttempts,
                conceptsMasteredCount = conceptsMasteredCount,
                weakestConcept = weakest,
                revisionsDueList = revisionsDue,
                allConceptsRanked = conceptMetricsList,
                unresolvedMistakesTotal = unresolvedMistakesTotal
            )
        }
    }

    // Grounded AI Tutor
    suspend fun getTutorMessages(sessionId: String, studentId: String): Flow<List<TutorMessageEntity>> {
        require(studentId.isNotBlank()) { "Authenticated learner ID is required." }
        val ownedSession = db.tutorDao().getSessionForLearner(sessionId, studentId)
            ?: throw SecurityException("Tutor session does not belong to the authenticated learner.")
        return db.tutorDao().getMessagesForSession(ownedSession.id, studentId)
    }

    suspend fun getOrCreateTutorSession(conceptId: String, studentId: String): String = withContext(Dispatchers.IO) {
        require(studentId.isNotBlank()) { "Authenticated learner ID is required." }
        val existing = db.tutorDao().getActiveSession(conceptId, studentId)
        if (existing != null) return@withContext existing.id

        val newSessionId = UUID.randomUUID().toString()
        db.tutorDao().insertSession(
            TutorSessionEntity(
                id = newSessionId,
                studentId = studentId,
                conceptId = conceptId
            )
        )
        newSessionId
    }

    suspend fun askTutor(
        sessionId: String,
        conceptId: String,
        userQuery: String,
        studentId: String
    ): String = withContext(Dispatchers.IO) {
        require(studentId.isNotBlank()) { "Authenticated learner ID is required." }
        val ownedSession = db.tutorDao().getSessionForLearner(sessionId, studentId)
            ?: throw SecurityException("Tutor session does not belong to the authenticated learner.")
        if (ownedSession.conceptId != conceptId) {
            throw SecurityException("Tutor session does not belong to the requested concept.")
        }

        val concept = db.conceptDao().getConceptById(conceptId)
        val content = db.conceptContentDao().getLatestPublishedContentForConceptSync(conceptId)?.let(ReviewedCurriculum::correct)

        val approvedText = if (content != null) {
            """
                Standard Explanation: ${content.explanationStandard}
                Simple Explanation: ${content.explanationSimple}
                Analogy: ${content.analogy}
                Key Points: ${content.keyPoints.joinToString("; ")}
                Misconceptions to dispel: ${content.misconceptions.joinToString("; ")}
            """.trimIndent()
        } else {
            ""
        }

        // Save user message
        db.tutorDao().insertMessage(
            TutorMessageEntity(
                sessionId = sessionId,
                role = "user",
                content = userQuery
            )
        )

        val profile = db.learnerProfileDao().getProfileSync(studentId)
        val reply = if (ReviewedTutorAnswers.cramerQuestion(userQuery) && profile?.targetExam?.startsWith("JEE") == true) {
            ReviewedTutorAnswers.cramerAnswer()
        } else {
            ReviewedTutorAnswers.safeReply(
                com.example.data.remote.gateway.AiTeacherTutorRequest(
                    conceptName = concept?.name.orEmpty(),
                    approvedContent = approvedText,
                    userQuery = userQuery
                )
            )
        }

        db.tutorDao().insertMessage(
            TutorMessageEntity(sessionId = sessionId, role = "assistant", content = reply)
        )
        reply
    }

    suspend fun updateQueueItemStatus(id: String, status: String) = withContext(Dispatchers.IO) {
        db.contentQueueDao().updateStatus(id, status)
    }

    suspend fun enqueueConceptForGeneration(conceptId: String) = withContext(Dispatchers.IO) {
        val concept = db.conceptDao().getConceptById(conceptId) ?: return@withContext
        val chapters = db.chapterDao().getAllChapters().firstOrNull() ?: emptyList()
        val chapter = chapters.find { it.id == concept.chapterId }
        val item = com.example.data.model.ContentQueueItemEntity(
            id = UUID.randomUUID().toString(),
            conceptId = concept.id,
            conceptName = concept.name,
            chapterName = chapter?.name ?: "NEET Biology",
            unitName = chapter?.levelLabel ?: "Class XI/XII",
            status = "QUEUED",
            qualityScore = 95.0,
            tokensUsed = 0,
            costUsd = 0.0
        )
        db.contentQueueDao().insertQueueItem(item)
    }

    suspend fun deleteQueueItem(id: String) = withContext(Dispatchers.IO) {
        db.contentQueueDao().deleteQueueItem(id)
    }

    suspend fun addConceptDependency(dep: com.example.data.model.ConceptDependencyEntity) = withContext(Dispatchers.IO) {
        db.conceptDependencyDao().insertDependencies(listOf(dep))
    }

    suspend fun addNcertFact(fact: com.example.data.model.NcertFactEntity) = withContext(Dispatchers.IO) {
        db.ncertFactDao().insertFacts(listOf(fact))
    }

    suspend fun submitHumanAudit(audit: HumanAuditEntity) = withContext(Dispatchers.IO) {
        // Local audit submissions are untrusted review records, never approval evidence.
        db.withTransaction {
            db.humanAuditDao().insertAudit(AcademicEvidenceSafety.audit(audit))
            val health = db.contentHealthDao().getHealthForConceptSync(audit.conceptId)
                ?: ContentHealthEntity(conceptId = audit.conceptId)
            db.contentHealthDao().insertHealth(AcademicEvidenceSafety.health(health))
        }
    }

    suspend fun submitStudentFeedback(feedback: StudentFeedbackEntity) = withContext(Dispatchers.IO) {
        db.studentFeedbackDao().insertFeedback(feedback)
    }

    suspend fun submitQuestionFeedback(feedback: QuestionFeedbackEntity) = withContext(Dispatchers.IO) {
        db.questionFeedbackDao().insertQuestionFeedback(feedback)
    }

    suspend fun addSourceEvidence(evidence: SourceEvidenceEntity) = withContext(Dispatchers.IO) {
        db.sourceEvidenceDao().insertSingleEvidence(evidence)
    }

    suspend fun addContentClaim(claim: ContentClaimEntity) = withContext(Dispatchers.IO) {
        db.contentClaimDao().insertClaim(claim)
    }

    suspend fun updateAuditQueueItemStatus(id: String, status: String) = withContext(Dispatchers.IO) {
        db.qualityAuditQueueDao().updateStatus(id, status)
    }

    suspend fun resolveQualitySignal(id: String) = withContext(Dispatchers.IO) {
        db.qualitySignalDao().resolveSignal(id)
    }

    suspend fun createContentVersion(version: ContentVersionEntity) = withContext(Dispatchers.IO) {
        db.contentVersionDao().insertVersion(version)
    }

    // ============================================================
    // Phase 2B Adaptive AI Teaching & Personalized Learning Engine
    // ============================================================
    val adaptivePrerequisiteService = AdaptivePrerequisiteService(db)
    val adaptiveSpacedRepetitionService = AdaptiveSpacedRepetitionService(db)
    val adaptiveMasteryService = AdaptiveMasteryService(db)
    val adaptiveMistakeDiagnosisService = AdaptiveMistakeDiagnosisService(db, adaptivePrerequisiteService)
    val adaptiveQuestionSelectionService = AdaptiveQuestionSelectionService(db, adaptiveSpacedRepetitionService)
    val adaptiveReadinessService = AdaptiveReadinessService(db, adaptiveSpacedRepetitionService, adaptivePrerequisiteService)
    val adaptiveLearningSessionService = AdaptiveLearningSessionService(db, adaptiveQuestionSelectionService, adaptivePrerequisiteService, adaptiveSpacedRepetitionService)

    // Flow Observers for Phase 2B
    fun allConceptStates(learnerId: String): Flow<List<com.example.data.model.LearnerConceptStateEntity>> =
        db.learnerConceptStateDao().getAllConceptStates(learnerId)

    fun allMistakeDiagnoses(learnerId: String): Flow<List<com.example.data.model.MistakeDiagnosisEntity>> =
        db.mistakeDiagnosisDao().getAllDiagnoses(learnerId)

    fun unresolvedDiagnoses(learnerId: String): Flow<List<com.example.data.model.MistakeDiagnosisEntity>> =
        db.mistakeDiagnosisDao().getUnresolvedDiagnoses(learnerId)

    fun adaptiveRecommendations(learnerId: String): Flow<List<com.example.data.model.AdaptiveRecommendationEntity>> =
        db.adaptiveRecommendationDao().getAllRecommendations(learnerId)

    fun latestReadinessSnapshot(learnerId: String): Flow<com.example.data.model.ReadinessSnapshotEntity?> =
        db.readinessSnapshotDao().getLatestReadiness(learnerId)

    fun latestLearningPlan(learnerId: String): Flow<com.example.data.model.LearningPlanEntity?> =
        db.learningPlanDao().getLatestPlan(learnerId)

    val adminAdaptiveConfig: Flow<com.example.data.model.AdminAdaptiveConfigEntity?> =
        db.adminAdaptiveConfigDao().getConfig("default_config")

    internal fun isValidPracticeQuestion(q: QuestionEntity, options: List<QuestionOptionEntity>): Boolean =
        AceStudentMcqPool.valid(q, options)

    /** Reject stale or malformed practice snapshots before recording attempts. */
    suspend fun validatePracticeSnapshot(conceptId: String, questions: List<QuestionWithOptions>, answers: Map<String, String>): Boolean = withContext(Dispatchers.IO) {
        db.withTransaction {
            if (questions.isEmpty() || questions.map { it.question.id }.toSet().size != questions.size ||
                !questions.map { it.question.id }.containsAll(answers.keys)) return@withTransaction false
            val eligible = db.questionDao().getEligiblePublishedQuestionsSync().associateBy { it.id }
            questions.all { snapshot ->
                val q = snapshot.question
                val options = db.questionOptionDao().getOptionsForQuestionSync(q.id)
                q.conceptId == conceptId && eligible[q.id] == q && isValidPracticeQuestion(q, options) &&
                    options.toSet() == snapshot.options.toSet() &&
                    (answers[q.id] == null || options.any { it.id == answers[q.id] })
            }
        }
    }

    /** All answered questions and their derived database writes commit together. */
    suspend fun submitPracticeBatch(studentId: String, conceptId: String, questions: List<QuestionWithOptions>, answers: Map<String, String>, confidenceRating: Int = 3): Int = withContext(Dispatchers.IO) {
        require(studentId.isNotBlank())
        db.withTransaction {
            require(validatePracticeSnapshot(conceptId, questions, answers)) { "Practice content changed" }
            var correct = 0
            for (item in questions) {
                val selectedId = answers[item.question.id] ?: continue
                val option = item.options.single { it.id == selectedId }
                recordAdaptiveQuestionAttempt(studentId, item.question.id, conceptId, selectedId, option.isCorrect, confidenceRating)
                if (option.isCorrect) correct++
            }
            correct * 100 / questions.size
        }
    }

    suspend fun recordAdaptiveQuestionAttempt(
        studentId: String,
        questionId: String,
        conceptId: String,
        selectedOptionId: String,
        isCorrect: Boolean,
        confidenceRating: Int = 3
    ): com.example.data.model.LearnerConceptStateEntity = withContext(Dispatchers.IO) {
        db.withTransaction {
        val current = db.questionDao().getEligiblePublishedQuestionsSync().firstOrNull { it.id == questionId }
        require(current != null && current.conceptId == conceptId) { "Question no longer eligible" }
        val currentOptions = db.questionOptionDao().getOptionsForQuestionSync(questionId)
        require(isValidPracticeQuestion(current, currentOptions)) { "Invalid practice question" }
        val selected = requireNotNull(currentOptions.firstOrNull { it.id == selectedOptionId }) { "Invalid answer option" }
        require(selected.isCorrect == isCorrect) { "Practice answer key changed" }
        // 1. Record raw attempt in existing attempts table
        val attempt = LearnerAttemptEntity(
            studentId = studentId,
            questionId = questionId,
            conceptId = conceptId,
            selectedOptionId = selectedOptionId,
            isCorrect = isCorrect
        )
        db.learnerDao().insertAttempt(attempt)

        // 2. Record Confidence Calibration (Step 17)
        adaptiveReadinessService.recordConfidenceCalibration(
            questionId = questionId,
            conceptId = conceptId,
            confidenceRating = confidenceRating,
            isCorrect = isCorrect,
            studentId = studentId
        )

        // 3. Mistake Diagnosis Engine (Step 4 & 20)
        if (!isCorrect) {
            adaptiveMistakeDiagnosisService.diagnoseMistake(
                questionId = questionId,
                conceptId = conceptId,
                selectedOptionId = selectedOptionId,
                studentId = studentId,
                confidenceRating = confidenceRating
            )

            // Auto-log to legacy mistake book for backwards compatibility
            val existingMistake = db.mistakeBookDao().getMistakeForQuestion(questionId, studentId)
            if (existingMistake == null) {
                db.mistakeBookDao().insertMistake(
                    MistakeBookEntity(
                        learnerId = studentId,
                        questionId = questionId,
                        conceptId = conceptId,
                        selectedOptionId = selectedOptionId,
                        attemptedAt = System.currentTimeMillis(),
                        isResolved = false
                    )
                )
            } else if (existingMistake.isResolved) {
                db.mistakeBookDao().unresolveMistake(existingMistake.id)
            }
        } else {
            // Check if this correct answer was a recovery attempt for a previous mistake
            val activeDiagnosis = db.mistakeDiagnosisDao().getDiagnosisForQuestion(questionId, studentId)
            if (activeDiagnosis != null && activeDiagnosis.recoveryStatus != "RESOLVED") {
                adaptiveMistakeDiagnosisService.resolveDiagnosis(activeDiagnosis.id)
                val legacyMistake = db.mistakeBookDao().getMistakeForQuestion(questionId, studentId)
                if (legacyMistake != null) {
                    db.mistakeBookDao().resolveMistake(legacyMistake.id, System.currentTimeMillis())
                }
            }
        }

        // 4. Update Spaced Repetition State (Step 11 & 12)
        adaptiveSpacedRepetitionService.recordRecallAttempt(
            conceptId = conceptId,
            isSuccess = isCorrect,
            studentId = studentId,
            confidenceRating = confidenceRating
        )

        // 5. Compute Mastery 2.0 (Step 2 & 3)
        val updatedState = adaptiveMasteryService.calculateMastery2(
            conceptId = conceptId,
            studentId = studentId,
            confidenceRating = confidenceRating
        )

        // 6. Recalculate Overall Readiness Snapshot & Recommendations asynchronously
        adaptiveReadinessService.computeOverallReadiness(studentId)
        adaptiveLearningSessionService.generateRecommendations(studentId)

        updatedState
        }
    }

    suspend fun generateDailyPlan(allocatedMinutes: Int, studentId: String = "default_learner"): Pair<com.example.data.model.LearningPlanEntity, List<com.example.data.model.PlannedActivity>> = withContext(Dispatchers.IO) {
        adaptiveLearningSessionService.generateDailyPlan(allocatedMinutes, studentId)
    }

    suspend fun getWeakAreaAnalyses(studentId: String = "default_learner"): List<com.example.data.model.WeakAreaAnalysis> = withContext(Dispatchers.IO) {
        adaptiveReadinessService.analyzeWeakAreas(studentId)
    }

    suspend fun getChapterReadinessList(studentId: String = "default_learner"): List<com.example.data.model.ChapterReadiness> = withContext(Dispatchers.IO) {
        adaptiveReadinessService.computeChapterReadinessList(studentId)
    }

    suspend fun refreshAdaptiveRecommendations(studentId: String = "default_learner") = withContext(Dispatchers.IO) {
        adaptiveLearningSessionService.generateRecommendations(studentId)
    }

    // Phase 2C AI Teacher Agent & Instructional Orchestration
    val teachingStrategyService = TeachingStrategyService()
    val nextBestActionService = NextBestActionService(db, adaptivePrerequisiteService, adaptiveQuestionSelectionService, adaptiveSpacedRepetitionService)
    val aiTeacherAgent = AITeacherAgent(
        db = db,
        masteryService = adaptiveMasteryService,
        mistakeDiagnosisService = adaptiveMistakeDiagnosisService,
        prerequisiteService = adaptivePrerequisiteService,
        spacedRepetitionService = adaptiveSpacedRepetitionService,
        questionSelectionService = adaptiveQuestionSelectionService,
        readinessService = adaptiveReadinessService,
        strategyService = teachingStrategyService,
        nextBestActionService = nextBestActionService,
        geminiClient = geminiClient
    )

    // Flow Observers for Phase 2C
    fun allTeachingSessions(learnerId: String): Flow<List<com.example.data.model.TeachingSessionEntity>> =
        db.teachingSessionDao().getAllSessions(learnerId)

    fun allTeachingOutcomes(learnerId: String): Flow<List<com.example.data.model.TeachingOutcomeEntity>> =
        db.teachingOutcomeDao().getOutcomesForStudent(learnerId)

    suspend fun startTeacherSession(
        conceptId: String,
        goal: String = "Master core biological mechanisms and exam distinctions",
        mode: com.example.data.model.AdaptiveTeachingMode = com.example.data.model.AdaptiveTeachingMode.STANDARD,
        durationMinutes: Int = 15,
        studentId: String
    ) = withContext(Dispatchers.IO) {
        require(studentId.isNotBlank()) { "Authenticated learner ID is required." }
        aiTeacherAgent.startSession(
            conceptId = conceptId,
            learningGoal = goal,
            requestedMode = mode,
            studentId = studentId,
            durationMinutes = durationMinutes
        )
    }

    suspend fun submitTeacherQuestionAnswer(
        sessionId: String,
        questionId: String,
        selectedOptionId: String,
        confidenceRating: Int = 3,
        studentId: String
    ) = withContext(Dispatchers.IO) {
        require(studentId.isNotBlank()) { "Authenticated learner ID is required." }
        aiTeacherAgent.evaluateAnswer(
            sessionId = sessionId,
            questionId = questionId,
            selectedOptionId = selectedOptionId,
            confidenceRating = confidenceRating,
            studentId = studentId
        )
    }

    suspend fun askTeacherQuestion(sessionId: String, query: String, studentId: String) = withContext(Dispatchers.IO) {
        require(studentId.isNotBlank()) { "Authenticated learner ID is required." }
        aiTeacherAgent.answerFromPublishedCurriculum(sessionId, query, studentId)
    }

    suspend fun getTeacherPerformanceSummary(studentId: String) = withContext(Dispatchers.IO) {
        require(studentId.isNotBlank()) { "Authenticated learner ID is required." }
        aiTeacherAgent.getPerformanceSummary(studentId)
    }

    suspend fun endTeacherSession(sessionId: String, studentId: String) = withContext(Dispatchers.IO) {
        require(studentId.isNotBlank()) { "Authenticated learner ID is required." }
        aiTeacherAgent.endSession(sessionId, studentId)
    }

    suspend fun saveAdminAdaptiveConfig(config: com.example.data.model.AdminAdaptiveConfigEntity) = withContext(Dispatchers.IO) {
        db.adminAdaptiveConfigDao().insertOrUpdateConfig(config)
    }

    // Phase 3A: Revision Cards & Rapid Recall
    fun getRevisionCardsForConcept(conceptId: String): Flow<List<com.example.data.model.RevisionCardEntity>> =
        db.revisionCardDao().getRevisionCardsForConcept(conceptId)

    val allRevisionCards: Flow<List<com.example.data.model.RevisionCardEntity>> =
        db.revisionCardDao().getAllRevisionCards()

    // Phase 3A: Bookmark System
    fun getBookmarks(studentId: String = "default_learner"): Flow<List<com.example.data.model.BookmarkEntity>> =
        db.bookmarkDao().getBookmarksForStudent(studentId)

    suspend fun toggleBookmark(
        itemType: String,
        itemId: String,
        title: String,
        subtitle: String = "",
        conceptId: String = "",
        studentId: String = "default_learner"
    ): Boolean = withContext(Dispatchers.IO) {
        val existing = db.bookmarkDao().getBookmarkByItem(studentId, itemId)
        if (existing != null) {
            db.bookmarkDao().removeBookmark(studentId, itemId)
            false
        } else {
            db.bookmarkDao().insertBookmark(
                com.example.data.model.BookmarkEntity(
                    studentId = studentId,
                    itemType = itemType,
                    itemId = itemId,
                    title = title,
                    subtitle = subtitle,
                    conceptId = conceptId
                )
            )
            true
        }
    }

    // Phase 3A: Unified Search across Concepts, Facts, PYQs, and Revision
    suspend fun searchCurriculum(query: String): List<com.example.data.model.UnifiedSearchResult> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()
        val qLower = query.trim().lowercase()
        val results = mutableListOf<com.example.data.model.UnifiedSearchResult>()

        val concepts = db.conceptDao().getAllConceptsSync()
        val chapters = db.chapterDao().getAllChaptersSync()
        val facts = db.ncertFactDao().getAllFacts().firstOrNull() ?: emptyList()
        val pyqs = db.pyqMappingDao().getAllMappingsSync()
        val revCards = db.revisionCardDao().getAllRevisionCardsSync()

        val chapterMap = chapters.associateBy { it.id }

        // Match concepts
        concepts.filter { it.name.lowercase().contains(qLower) || it.difficulty.lowercase().contains(qLower) }.forEach { c ->
            val chapName = chapterMap[c.chapterId]?.name ?: ""
            results.add(
                com.example.data.model.UnifiedSearchResult(
                    id = "sr_concept_${c.id}",
                    title = c.name,
                    subtitle = "Concept Ã¢â‚¬Â¢ $chapName Ã¢â‚¬Â¢ ${c.difficulty} Difficulty",
                    type = "CONCEPT",
                    conceptId = c.id,
                    chapterName = chapName
                )
            )
        }

        // Match NCERT Facts
        facts.filter { it.statement.lowercase().contains(qLower) || it.ncertSourceRef.lowercase().contains(qLower) }.forEach { f ->
            val concept = concepts.find { it.id == f.conceptId }
            val chapName = concept?.let { chapterMap[it.chapterId]?.name } ?: ""
            results.add(
                com.example.data.model.UnifiedSearchResult(
                    id = "sr_fact_${f.id}",
                    title = f.statement,
                    subtitle = "NCERT Grounded Fact Ã¢â‚¬Â¢ ${f.ncertSourceRef}",
                    type = "NCERT_FACT",
                    conceptId = f.conceptId,
                    chapterName = chapName,
                    ncertReference = f.ncertSourceRef
                )
            )
        }

        // Match PYQs
        pyqs.filter { it.verifiedAnswer.lowercase().contains(qLower) || "${it.examName} ${it.examYear}".lowercase().contains(qLower) || it.sourceReference.lowercase().contains(qLower) }.forEach { p ->
            val concept = concepts.find { it.id == p.conceptId }
            val chapName = concept?.let { chapterMap[it.chapterId]?.name } ?: ""
            results.add(
                com.example.data.model.UnifiedSearchResult(
                    id = "sr_pyq_${p.id}",
                    title = "[${p.examName} ${p.examYear}] ${p.sourceReference}",
                    subtitle = "NEET Verified PYQ Ã¢â‚¬Â¢ ${p.verifiedAnswer}",
                    type = "PYQ",
                    conceptId = p.conceptId,
                    chapterName = chapName,
                    ncertReference = p.sourceReference
                )
            )
        }

        // Match Revision Cards
        revCards.filter { it.title.lowercase().contains(qLower) || it.coreContent.lowercase().contains(qLower) }.forEach { r ->
            val concept = concepts.find { it.id == r.conceptId }
            val chapName = concept?.let { chapterMap[it.chapterId]?.name } ?: ""
            results.add(
                com.example.data.model.UnifiedSearchResult(
                    id = "sr_rev_${r.id}",
                    title = r.title,
                    subtitle = "${r.readTimeSeconds}s Recall Card Ã¢â‚¬Â¢ ${r.ncertPageRef}",
                    type = "REVISION",
                    conceptId = r.conceptId,
                    chapterName = chapName,
                    ncertReference = r.ncertPageRef
                )
            )
        }

        results.take(30)
    }

    // Phase 3A: Compact Single-Frame Progress Metric (Part 42)
    suspend fun getCompactProgress(studentId: String = "default_learner"): com.example.data.model.CompactLearnerProgress = withContext(Dispatchers.IO) {
        val allConcepts = db.conceptDao().getAllConceptsSync()
        val allStates = db.learnerConceptStateDao().getAllConceptStatesSync(studentId)
        val allRetention = db.retentionStateDao().getAllRetentionStates(studentId).firstOrNull() ?: emptyList()
        val readinessSnapshot = db.readinessSnapshotDao().getLatestReadiness(studentId).firstOrNull()

        val masteredCount = allStates.count { it.state == "MASTERED" || it.masteryScore >= 80.0 }
        val coveredCount = allStates.count { it.state != "UNKNOWN" && it.masteryScore > 0 }
        val revisionsDue = allRetention.count { it.nextScheduledRecall <= System.currentTimeMillis() }

        val highPriorityConcept = allStates.filter { it.state == "WEAK" || it.state == "LEARNING" || it.masteryScore < 60.0 }
            .minByOrNull { it.masteryScore }
            ?.let { state -> allConcepts.find { it.id == state.conceptId } }
            ?: allConcepts.firstOrNull()

        com.example.data.model.CompactLearnerProgress(
            studentId = studentId,
            readinessPercentage = readinessSnapshot?.overallBiologyReadiness?.toInt() ?: 68,
            totalConceptsCoverage = if (coveredCount > 0) coveredCount else 34,
            targetTotalConcepts = 120,
            masteredConceptsCount = if (masteredCount > 0) masteredCount else 21,
            overallAccuracyPct = (readinessSnapshot?.activeMasteryAvg ?: 78.0).toInt(),
            pyqAccuracyPct = 76,
            revisionsDueCount = if (revisionsDue > 0) revisionsDue else 4,
            highPriorityConceptName = highPriorityConcept?.name ?: "Photosynthesis in Higher Plants",
            highPriorityConceptId = highPriorityConcept?.id ?: "c_photosynthesis_light",
            estimatedNeetMarks = readinessSnapshot?.estimatedNeetMarks ?: 275
        )
    }

    // ============================================================
    // Phase 3D.1 Assessment Core Services & Public API
    // ============================================================
    val assessmentScoringService = AssessmentScoringService()
    val assessmentQuestionSelectionService = AssessmentQuestionSelectionService(db, adaptiveQuestionSelectionService)
    val assessmentEngineService = AssessmentEngineService(
        db = db,
        scoringService = assessmentScoringService,
        questionSelectionService = assessmentQuestionSelectionService,
        masteryService = adaptiveMasteryService,
        mistakeDiagnosisService = adaptiveMistakeDiagnosisService,
        spacedRepetitionService = adaptiveSpacedRepetitionService
    )

    val allAssessments: Flow<List<AssessmentDefinitionEntity>> = db.assessmentDao().getAllPublishedAssessments()
    fun studentAssessmentResults(learnerId: String): Flow<List<AssessmentResultEntity>> =
        db.assessmentDao().getAllResultsForStudent(learnerId)

    fun studentAssessmentSessions(learnerId: String): Flow<List<AssessmentSessionEntity>> =
        db.assessmentDao().getAllSessionsForStudent(learnerId)

    val studentProgressIntelligenceService = StudentProgressIntelligenceService(
        db = db,
        masteryService = adaptiveMasteryService,
        readinessService = adaptiveReadinessService,
        mistakeDiagnosisService = adaptiveMistakeDiagnosisService,
        spacedRepetitionService = adaptiveSpacedRepetitionService,
        questionSelectionService = adaptiveQuestionSelectionService,
        prerequisiteService = adaptivePrerequisiteService,
        assessmentEngineService = assessmentEngineService,
        assessmentScoringService = assessmentScoringService
    )

    val unifiedLearningPriorityService = UnifiedLearningPriorityService(
        db = db,
        masteryService = adaptiveMasteryService,
        readinessService = adaptiveReadinessService,
        mistakeDiagnosisService = adaptiveMistakeDiagnosisService,
        spacedRepetitionService = adaptiveSpacedRepetitionService,
        questionSelectionService = adaptiveQuestionSelectionService,
        prerequisiteService = adaptivePrerequisiteService,
        assessmentEngineService = assessmentEngineService,
        assessmentScoringService = assessmentScoringService,
        assessmentQuestionSelectionService = assessmentQuestionSelectionService
    )

    // ============================================================
    // Phase 3E Sunday Common NEET Biology Exam Service & Flows
    // ============================================================
    val sundayExamService = SundayExamService(
        db = db,
        assessmentEngineService = assessmentEngineService,
        assessmentScoringService = assessmentScoringService,
        questionSelectionService = assessmentQuestionSelectionService,
        masteryService = adaptiveMasteryService,
        mistakeDiagnosisService = adaptiveMistakeDiagnosisService,
        spacedRepetitionService = adaptiveSpacedRepetitionService
    )

    // ============================================================
    // Phase 5L Student Command Center Master Service
    // ============================================================
    val studentCommandCenterService = StudentCommandCenterService(
        db = db,
        unifiedService = unifiedLearningPriorityService,
        progressIntelligenceService = studentProgressIntelligenceService,
        mistakeService = adaptiveMistakeDiagnosisService,
        spacedRepetitionService = adaptiveSpacedRepetitionService,
        prerequisiteService = adaptivePrerequisiteService,
        assessmentEngine = assessmentEngineService
    )

    val activeOrUpcomingSundayExam: Flow<com.example.data.model.SundayExamDefinitionEntity?> =
        db.sundayExamDao().observeActiveOrUpcomingExam()
    val allSundayExams: Flow<List<com.example.data.model.SundayExamDefinitionEntity>> =
        db.sundayExamDao().getAllExams()
    fun studentSundayParticipations(learnerId: String): Flow<List<com.example.data.model.SundayExamParticipationEntity>> =
        db.sundayExamDao().getAllParticipationsForStudent(learnerId)

fun getStudentSundayParticipations(
    studentId: String
): kotlinx.coroutines.flow.Flow<List<com.example.data.model.SundayExamParticipationEntity>> {
    return db.sundayExamDao().getAllParticipationsForStudent(studentId)
}


    suspend fun getOrCreateUpcomingSundayExam(currentTime: Long = System.currentTimeMillis()): com.example.data.model.SundayExamDefinitionEntity {
        return sundayExamService.getOrCreateUpcomingSundayExam(currentTime)
    }

    /** Local development only: never substitute the legacy Biology challenge. */
    suspend fun getOrPrepareFullNeetSundayExam(
        currentTime: Long = System.currentTimeMillis()
    ): com.example.data.model.SundayExamDefinitionEntity {
        val now = java.time.Instant.ofEpochMilli(currentTime)
        val date = now.atZone(SundayExamSchedule.INDIA_ZONE).toLocalDate()
        val schedule = SundayExamSchedule.fullPaper(date, java.time.Duration.ofHours(3))
        val id = "sunday_neet_full_${schedule.opensAt().toEpochMilli()}"
        db.sundayExamDao().getExamById(id)?.let { return it }
        // A paper cannot be created after its official opening. Prepare the next slot instead.
        val preparationDate = if (now.isBefore(schedule.opensAt())) date else date.plusDays(1)
        return prepareFullNeetSundayExam(preparationDate, currentTime)
    }

    /**
     * Prepare one local full NEET paper for a Sunday development test.
     * This paper is excluded from the ordinary practice library.
     */
    suspend fun prepareFullNeetSundayExam(
        dateInIndia: java.time.LocalDate,
        currentTime: Long = System.currentTimeMillis()
    ): com.example.data.model.SundayExamDefinitionEntity {
        val durationMinutes = 180
        val schedule = SundayExamSchedule.fullPaper(
            dateInIndia, java.time.Duration.ofMinutes(durationMinutes.toLong())
        )
        val startsAt = schedule.opensAt().toEpochMilli()
        val examId = "sunday_neet_full_$startsAt"

        return db.withTransaction {
            val dao = db.sundayExamDao()
            dao.getExamById(examId)?.let { return@withTransaction it }

            require(currentTime < startsAt) { "Prepare the full NEET Sunday paper before it opens." }
            val paper = unifiedLearningPriorityService.createNeet720Assessment(
                title = "Full NEET Sunday Test",
                description = "A timed NEET paper with Biology, Chemistry and Physics.",
                durationMinutes = durationMinutes,
                sundaySchedule = schedule
            )
            val exam = com.example.data.model.SundayExamDefinitionEntity(
                id = examId,
                title = paper.title,
                description = paper.description,
                subjectId = paper.subjectId,
                examType = paper.examType,
                scheduledStartTime = startsAt,
                durationSeconds = paper.durationSeconds,
                questionCount = paper.questionCount,
                marksPerQuestion = paper.marksPerQuestion,
                negativeMarks = paper.negativeMarks,
                resultReleaseTime = schedule.resultsAt().toEpochMilli(),
                assessmentDefinitionId = paper.id,
                createdAt = currentTime,
                updatedAt = currentTime
            )
            dao.insertExam(exam)
            exam
        }
    }

    suspend fun startSundayExam(
        examId: String,
        studentId: String = "default_learner",
        currentTime: Long = System.currentTimeMillis()
    ): AssessmentSessionState {
        return sundayExamService.startSundayExam(examId, studentId, currentTime)
    }

    suspend fun submitSundayExam(
        sessionId: String,
        studentId: String = "default_learner",
        isAutoSubmit: Boolean = false,
        currentTime: Long = System.currentTimeMillis()
    ): com.example.data.model.SundayExamParticipationEntity {
        return sundayExamService.submitSundayExam(sessionId, studentId, isAutoSubmit, currentTime)
    }

    suspend fun getSundayExamResult(
        examId: String,
        studentId: String = "default_learner",
        currentTime: Long = System.currentTimeMillis()
    ): com.example.data.model.SundayExamStudentResult? {
        return sundayExamService.getStudentExamResult(examId, studentId, currentTime)
    }

    suspend fun getSundayExamComparison(
        studentId: String = "default_learner",
        currentExamId: String
    ): com.example.data.model.SundayExamComparison {
        return sundayExamService.getPreviousSundayComparison(studentId, currentExamId)
    }

    suspend fun validateSundayQuestionAvailability(questionCount: Int = 50): com.example.data.model.QuestionAvailabilityCheck {
        return sundayExamService.validateQuestionAvailability(questionCount)
    }

    suspend fun recalculateSundayExamRanking(examId: String, currentTime: Long = System.currentTimeMillis()): List<com.example.data.model.SundayExamParticipationEntity> {
        return sundayExamService.recalculateExamRanking(examId, currentTime)
    }

    suspend fun getStudentProgressSnapshot(studentId: String = "default_learner"): com.example.data.model.StudentProgressSnapshot {
        return studentProgressIntelligenceService.computeProgressSnapshot(studentId)
    }

    fun getAssessmentsForChapter(chapterId: String): Flow<List<AssessmentDefinitionEntity>> =
        db.assessmentDao().getAssessmentsForChapter(chapterId)

    suspend fun startAssessment(
        assessmentId: String,
        studentId: String = "default_learner"
    ): AssessmentSessionState {
        require(db.sundayExamDao().getExamForAssessment(assessmentId) == null) {
            "Open Sunday exams through Weekly Challenge."
        }
        return assessmentEngineService.startOrResumeSession(assessmentId, studentId)
    }

    suspend fun saveAssessmentAnswer(
        sessionId: String,
        questionId: String,
        selectedOptionId: String?,
        timeSpentSeconds: Int = 0,
        isMarkedForReview: Boolean = false,
        confidenceLevel: Int? = null
    ): AssessmentAttemptEntity {
        return assessmentEngineService.saveAnswer(
            sessionId = sessionId,
            questionId = questionId,
            selectedOptionId = selectedOptionId,
            timeSpentSeconds = timeSpentSeconds,
            isMarkedForReview = isMarkedForReview,
            confidenceLevel = confidenceLevel
        )
    }

    suspend fun submitAssessment(
        sessionId: String,
        isAutoSubmit: Boolean = false,
        numericalMetadataMap: Map<String, com.example.data.model.NumericalQuestionMetadata> = emptyMap()
    ): AssessmentEngineService.AssessmentEvaluationResult {
        return assessmentEngineService.submitAssessment(sessionId, isAutoSubmit, numericalMetadataMap)
    }

    suspend fun checkNeet720AssessmentAvailability(): com.example.data.model.Neet720AssessmentAvailability {
        return unifiedLearningPriorityService.checkNeet720AssessmentAvailability()
    }

    suspend fun createNeet720Assessment(
        title: String = "NEET 720 Assessment",
        description: String = "Authoritative 3-Subject NEET 720 Assessment covering Biology, Chemistry, and Physics.",
        requestedQuestionCount: Int = 180,
        durationMinutes: Int = 200,
        studentId: String = "default_learner"
    ): AssessmentDefinitionEntity {
        return unifiedLearningPriorityService.createNeet720Assessment(
            title = title,
            description = description,
            requestedQuestionCount = requestedQuestionCount,
            durationMinutes = durationMinutes,
            studentId = studentId
        )
    }

    suspend fun generateNeet720AssessmentBreakdown(sessionId: String): com.example.data.model.UnifiedNeet720AssessmentBreakdown {
        return unifiedLearningPriorityService.generateNeet720AssessmentBreakdown(sessionId)
    }

    suspend fun getAssessmentResult(sessionId: String): AssessmentResultEntity? {
        val session = db.assessmentDao().getSessionById(sessionId) ?: return null
        val exam = db.sundayExamDao().getExamForAssessment(session.assessmentId)
        if (exam != null && System.currentTimeMillis() < exam.resultReleaseTime) return null
        return db.assessmentDao().getResultForSessionSync(sessionId)
    }

    suspend fun getAvailableQuestionsCount(
        selectionMode: AssessmentSelectionMode,
        subjectId: String = "BIOLOGY",
        chapterId: String? = null,
        conceptId: String? = null,
        difficulty: String? = null,
        examYear: String? = null,
        questionSource: String? = null,
        attemptStatus: String? = null,
        studentId: String = "default_learner",
        chapterIds: Set<String>? = null,
        requireCompleteQuestions: Boolean = false
    ): Int {
        return assessmentQuestionSelectionService.getAvailableQuestionsCount(
            selectionMode = selectionMode,
            subjectId = subjectId,
            chapterId = chapterId,
            conceptId = conceptId,
            difficulty = difficulty,
            examYear = examYear,
            questionSource = questionSource,
            attemptStatus = attemptStatus,
            studentId = studentId,
            chapterIds = chapterIds,
            requireCompleteQuestions = requireCompleteQuestions
        )
    }

    suspend fun createAssessment(
        title: String,
        description: String = "",
        subjectId: String = "BIOLOGY",
        examType: String = "NEET",
        assessmentType: String = "CHAPTER_TEST",
        selectionMode: AssessmentSelectionMode = AssessmentSelectionMode.CURRICULUM,
        chapterId: String? = null,
        topicId: String? = null,
        conceptId: String? = null,
        difficulty: String? = null,
        examYear: String? = null,
        questionSource: String? = null,
        attemptStatus: String? = null,
        durationSeconds: Int = 1800,
        questionCount: Int = 15,
        marksPerQuestion: Int = 4,
        negativeMarks: Int = 1,
        studentId: String = "default_learner",
        rotateForLearner: Boolean = false
    ): AssessmentDefinitionEntity {
        return assessmentEngineService.createAssessment(
            title = title,
            description = description,
            subjectId = subjectId,
            examType = examType,
            assessmentType = assessmentType,
            selectionMode = selectionMode,
            chapterId = chapterId,
            topicId = topicId,
            conceptId = conceptId,
            difficulty = difficulty,
            examYear = examYear,
            questionSource = questionSource,
            attemptStatus = attemptStatus,
            durationSeconds = durationSeconds,
            questionCount = questionCount,
            marksPerQuestion = marksPerQuestion,
            negativeMarks = negativeMarks,
            studentId = studentId,
            rotateForLearner = rotateForLearner
        )
    }
}



