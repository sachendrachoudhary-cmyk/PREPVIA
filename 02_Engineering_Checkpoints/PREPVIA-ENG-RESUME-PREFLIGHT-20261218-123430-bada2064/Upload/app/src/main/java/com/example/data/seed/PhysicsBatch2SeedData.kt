package com.example.data.seed

import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentSelectionMode
import com.example.data.model.AssessmentType
import com.example.data.model.ChapterEntity
import com.example.data.model.ConceptContentEntity
import com.example.data.model.ConceptDependencyEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.ContentClaimEntity
import com.example.data.model.NcertFactEntity
import com.example.data.model.PyqMappingEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.RevisionCardEntity
import com.example.data.model.SourceEvidenceEntity
import com.example.data.model.SubjectEntity

/**
 * ============================================================================
 * AI TEACHING ENGINE — PHASE 5H
 * PHYSICS CONTENT EXPANSION — BATCH 2 MASTER SEED DATA
 *
 * Subject: PHYSICS (NEET Syllabus — Class XI Thermal, Bulk Matter & Wave Mechanics)
 * Chapters Covered:
 * 1. Properties of Bulk Matter (NCERT Class XI Chapter 9 & 10)
 * 2. Thermodynamics (NCERT Class XI Chapter 11)
 * 3. Kinetic Theory of Gases (NCERT Class XI Chapter 12)
 * 4. Oscillations (NCERT Class XI Chapter 13)
 * 5. Waves (NCERT Class XI Chapter 14)
 * ============================================================================
 */
object PhysicsBatch2SeedData {

    val SUBJECT_PHYSICS = SubjectEntity(
        id = "subj_phys",
        courseId = "course_neet",
        name = "Physics"
    )

    fun getBatch2Chapters(): List<ChapterEntity> = listOf(
        ChapterEntity(
            id = PhysicsBulkMatterChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Properties of Bulk Matter",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = PhysicsThermodynamicsChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Thermodynamics",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = PhysicsKineticTheoryChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Kinetic Theory",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = PhysicsOscillationsChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Oscillations",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = PhysicsWavesChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Waves",
            levelLabel = "Class XI"
        )
    )

    fun getAllConcepts(): List<ConceptEntity> =
        PhysicsBulkMatterChapterData.getConcepts() +
        PhysicsThermodynamicsChapterData.getConcepts() +
        PhysicsKineticTheoryChapterData.getConcepts() +
        PhysicsOscillationsChapterData.getConcepts() +
        PhysicsWavesChapterData.getConcepts()

    fun getAllContents(): List<ConceptContentEntity> =
        PhysicsBulkMatterChapterData.getContents() +
        PhysicsThermodynamicsChapterData.getContents() +
        PhysicsKineticTheoryChapterData.getContents() +
        PhysicsOscillationsChapterData.getContents() +
        PhysicsWavesChapterData.getContents()

    fun getAllQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> =
        PhysicsBulkMatterChapterData.getQuestions() +
        PhysicsThermodynamicsChapterData.getQuestions() +
        PhysicsKineticTheoryChapterData.getQuestions() +
        PhysicsOscillationsChapterData.getQuestions() +
        PhysicsWavesChapterData.getQuestions()

    fun getAllDependencies(): List<ConceptDependencyEntity> =
        PhysicsBulkMatterChapterData.getDependencies() +
        PhysicsThermodynamicsChapterData.getDependencies() +
        PhysicsKineticTheoryChapterData.getDependencies() +
        PhysicsOscillationsChapterData.getDependencies() +
        PhysicsWavesChapterData.getDependencies()

    fun getAllNcertFacts(): List<NcertFactEntity> =
        PhysicsBulkMatterChapterData.getNcertFacts() +
        PhysicsThermodynamicsChapterData.getNcertFacts() +
        PhysicsKineticTheoryChapterData.getNcertFacts() +
        PhysicsOscillationsChapterData.getNcertFacts() +
        PhysicsWavesChapterData.getNcertFacts()

    fun getAllPyqMappings(): List<PyqMappingEntity> =
        PhysicsBulkMatterChapterData.getPyqMappings() +
        PhysicsThermodynamicsChapterData.getPyqMappings() +
        PhysicsKineticTheoryChapterData.getPyqMappings() +
        PhysicsOscillationsChapterData.getPyqMappings() +
        PhysicsWavesChapterData.getPyqMappings()

    fun getAllRevisionCards(): List<RevisionCardEntity> =
        PhysicsBulkMatterChapterData.getRevisionCards() +
        PhysicsThermodynamicsChapterData.getRevisionCards() +
        PhysicsKineticTheoryChapterData.getRevisionCards() +
        PhysicsOscillationsChapterData.getRevisionCards() +
        PhysicsWavesChapterData.getRevisionCards()

    fun getAllSourceEvidence(): List<SourceEvidenceEntity> =
        PhysicsBulkMatterChapterData.getSourceEvidence() +
        PhysicsThermodynamicsChapterData.getSourceEvidence() +
        PhysicsKineticTheoryChapterData.getSourceEvidence() +
        PhysicsOscillationsChapterData.getSourceEvidence() +
        PhysicsWavesChapterData.getSourceEvidence()

    fun getAllContentClaims(): List<ContentClaimEntity> =
        PhysicsBulkMatterChapterData.getContentClaims() +
        PhysicsThermodynamicsChapterData.getContentClaims() +
        PhysicsKineticTheoryChapterData.getContentClaims() +
        PhysicsOscillationsChapterData.getContentClaims() +
        PhysicsWavesChapterData.getContentClaims()

    /**
     * Default diagnostic assessments for Physics Batch 2
     */
    fun getDefaultAssessments(): List<AssessmentDefinitionEntity> = listOf(
        AssessmentDefinitionEntity(
            id = "test_phys_bulk_matter_mastery",
            title = "Properties of Bulk Matter — Diagnostic",
            description = "Elasticity, stress-strain, Pascal's law, Archimedes principle, Stokes' law, and surface tension.",
            subjectId = SUBJECT_PHYSICS.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = PhysicsBulkMatterChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 5,
            maximumMarks = 20,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_phys_thermodynamics_mastery",
            title = "Thermodynamics — Thermal Processes Diagnostic",
            description = "Zeroth law, first law, isothermal, adiabatic, cyclic processes, and Carnot efficiency.",
            subjectId = SUBJECT_PHYSICS.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = PhysicsThermodynamicsChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 5,
            maximumMarks = 20,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_phys_kinetic_theory_mastery",
            title = "Kinetic Theory — Molecular Dynamics Diagnostic",
            description = "Gas pressure, molecular speeds (v_rms, v_avg, v_mp), degrees of freedom, equipartition, and mean free path.",
            subjectId = SUBJECT_PHYSICS.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = PhysicsKineticTheoryChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 5,
            maximumMarks = 20,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_phys_oscillations_mastery",
            title = "Oscillations — Harmonic Motion Diagnostic",
            description = "Kinematics of SHM, energy conservation in SHM, spring-mass systems, and simple pendulum.",
            subjectId = SUBJECT_PHYSICS.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = PhysicsOscillationsChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 5,
            maximumMarks = 20,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_phys_waves_mastery",
            title = "Waves — Acoustics & Wave Mechanics Diagnostic",
            description = "Progressive wave equation, transverse wave speed on string, sound speed in air, organ pipe harmonics, and beats.",
            subjectId = SUBJECT_PHYSICS.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = PhysicsWavesChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 5,
            maximumMarks = 20,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_phys_batch2_thermal_waves_mastery",
            title = "Physics Thermal & Wave Mechanics — Combined Diagnostic",
            description = "Comprehensive diagnostic covering Properties of Matter, Thermodynamics, KTG, Oscillations, and Waves.",
            subjectId = SUBJECT_PHYSICS.id,
            examType = "NEET",
            assessmentType = AssessmentType.SUBJECT_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = null,
            durationSeconds = 1800,
            questionCount = 10,
            maximumMarks = 40,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        )
    )
}
