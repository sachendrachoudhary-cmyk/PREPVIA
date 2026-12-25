package com.example.data.seed

import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentSelectionMode
import com.example.data.model.AssessmentType
import com.example.data.model.ChapterEntity
import com.example.data.model.ConceptContentEntity
import com.example.data.model.ConceptDependencyEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.ContentClaimEntity
import com.example.data.model.CurriculumUnit
import com.example.data.model.NcertFactEntity
import com.example.data.model.PyqMappingEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.RevisionCardEntity
import com.example.data.model.SourceEvidenceEntity
import com.example.data.model.SubjectEntity

/**
 * ============================================================================
 * AI TEACHING ENGINE — PHASE 5B
 * PHYSICS CONTENT FOUNDATION — BATCH 1 MASTER SEED DATA
 *
 * Subject: PHYSICS (NEET Syllabus — Class XI Mechanics Core)
 * Foundational Chapters:
 * 1. Units and Measurements (NCERT Class XI Chapter 1/2)
 * 2. Kinematics (Straight Line & Plane / Vectors) (NCERT Class XI Chapter 2/3 & 4)
 * 3. Laws of Motion (NCERT Class XI Chapter 4/5)
 * 4. Work, Energy and Power (NCERT Class XI Chapter 5/6)
 * 5. System of Particles and Rotational Motion (NCERT Class XI Chapter 6/7)
 * 6. Gravitation (NCERT Class XI Chapter 7/8)
 * ============================================================================
 */
object PhysicsBatch1SeedData {

    val SUBJECT_PHYSICS = SubjectEntity(
        id = "subj_phys",
        courseId = "course_neet",
        name = "Physics"
    )

    // Official NCERT Units for Physics Mechanics (NEET Syllabus)
    val PHYSICS_MECHANICS_UNITS = listOf(
        CurriculumUnit("Unit I", "Physical World and Measurement", "Class XI", 1),
        CurriculumUnit("Unit II", "Kinematics", "Class XI", 2),
        CurriculumUnit("Unit III", "Laws of Motion", "Class XI", 1),
        CurriculumUnit("Unit IV", "Work, Energy and Power", "Class XI", 1),
        CurriculumUnit("Unit V", "Motion of System of Particles and Rigid Body", "Class XI", 1),
        CurriculumUnit("Unit VI", "Gravitation", "Class XI", 1)
    )

    /**
     * Batch 1 Seeded Physics Chapters (Class XI Core Mechanics)
     */
    fun getBatch1Chapters(): List<ChapterEntity> = listOf(
        ChapterEntity(
            id = PhysicsUnitsMeasurementsChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Units and Measurements",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = PhysicsMotionStraightLineChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Kinematics",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = PhysicsLawsMotionChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Laws of Motion",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = PhysicsWorkEnergyPowerChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Work, Energy and Power",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = PhysicsRotationalMotionChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "System of Particles and Rotational Motion",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = PhysicsGravitationChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Gravitation",
            levelLabel = "Class XI"
        )
    )

    fun getAllConcepts(): List<ConceptEntity> =
        PhysicsUnitsMeasurementsChapterData.getConcepts() +
        PhysicsMotionStraightLineChapterData.getConcepts() +
        PhysicsMotionPlaneChapterData.getConcepts() +
        PhysicsLawsMotionChapterData.getConcepts() +
        PhysicsWorkEnergyPowerChapterData.getConcepts() +
        PhysicsRotationalMotionChapterData.getConcepts() +
        PhysicsGravitationChapterData.getConcepts()

    fun getAllContents(): List<ConceptContentEntity> =
        PhysicsUnitsMeasurementsChapterData.getContents() +
        PhysicsMotionStraightLineChapterData.getContents() +
        PhysicsMotionPlaneChapterData.getContents() +
        PhysicsLawsMotionChapterData.getContents() +
        PhysicsWorkEnergyPowerChapterData.getContents() +
        PhysicsRotationalMotionChapterData.getContents() +
        PhysicsGravitationChapterData.getContents()

    fun getAllQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> =
        PhysicsUnitsMeasurementsChapterData.getQuestions() +
        PhysicsMotionStraightLineChapterData.getQuestions() +
        PhysicsMotionPlaneChapterData.getQuestions() +
        PhysicsLawsMotionChapterData.getQuestions() +
        PhysicsWorkEnergyPowerChapterData.getQuestions() +
        PhysicsRotationalMotionChapterData.getQuestions() +
        PhysicsGravitationChapterData.getQuestions()

    fun getAllDependencies(): List<ConceptDependencyEntity> =
        PhysicsUnitsMeasurementsChapterData.getDependencies() +
        PhysicsMotionStraightLineChapterData.getDependencies() +
        PhysicsMotionPlaneChapterData.getDependencies() +
        PhysicsLawsMotionChapterData.getDependencies() +
        PhysicsWorkEnergyPowerChapterData.getDependencies() +
        PhysicsRotationalMotionChapterData.getDependencies() +
        PhysicsGravitationChapterData.getDependencies()

    fun getAllNcertFacts(): List<NcertFactEntity> =
        PhysicsUnitsMeasurementsChapterData.getNcertFacts() +
        PhysicsMotionStraightLineChapterData.getNcertFacts() +
        PhysicsMotionPlaneChapterData.getNcertFacts() +
        PhysicsLawsMotionChapterData.getNcertFacts() +
        PhysicsWorkEnergyPowerChapterData.getNcertFacts() +
        PhysicsRotationalMotionChapterData.getNcertFacts() +
        PhysicsGravitationChapterData.getNcertFacts()

    fun getAllPyqMappings(): List<PyqMappingEntity> =
        PhysicsUnitsMeasurementsChapterData.getPyqMappings() +
        PhysicsMotionStraightLineChapterData.getPyqMappings() +
        PhysicsMotionPlaneChapterData.getPyqMappings() +
        PhysicsLawsMotionChapterData.getPyqMappings() +
        PhysicsWorkEnergyPowerChapterData.getPyqMappings() +
        PhysicsRotationalMotionChapterData.getPyqMappings() +
        PhysicsGravitationChapterData.getPyqMappings()

    fun getAllRevisionCards(): List<RevisionCardEntity> =
        PhysicsUnitsMeasurementsChapterData.getRevisionCards() +
        PhysicsMotionStraightLineChapterData.getRevisionCards() +
        PhysicsMotionPlaneChapterData.getRevisionCards() +
        PhysicsLawsMotionChapterData.getRevisionCards() +
        PhysicsWorkEnergyPowerChapterData.getRevisionCards() +
        PhysicsRotationalMotionChapterData.getRevisionCards() +
        PhysicsGravitationChapterData.getRevisionCards()

    fun getAllSourceEvidence(): List<SourceEvidenceEntity> =
        PhysicsUnitsMeasurementsChapterData.getSourceEvidence() +
        PhysicsMotionStraightLineChapterData.getSourceEvidence() +
        PhysicsMotionPlaneChapterData.getSourceEvidence() +
        PhysicsLawsMotionChapterData.getSourceEvidence() +
        PhysicsWorkEnergyPowerChapterData.getSourceEvidence() +
        PhysicsRotationalMotionChapterData.getSourceEvidence() +
        PhysicsGravitationChapterData.getSourceEvidence()

    fun getAllContentClaims(): List<ContentClaimEntity> =
        PhysicsUnitsMeasurementsChapterData.getContentClaims() +
        PhysicsMotionStraightLineChapterData.getContentClaims() +
        PhysicsMotionPlaneChapterData.getContentClaims() +
        PhysicsLawsMotionChapterData.getContentClaims() +
        PhysicsWorkEnergyPowerChapterData.getContentClaims() +
        PhysicsRotationalMotionChapterData.getContentClaims() +
        PhysicsGravitationChapterData.getContentClaims()

    /**
     * Default pre-configured assessments for Physics Mechanics in Assessment Core
     */
    fun getDefaultAssessments(): List<AssessmentDefinitionEntity> = listOf(
        AssessmentDefinitionEntity(
            id = "test_phys_units_measurements_mastery",
            title = "Units and Measurements — Core Diagnostic",
            description = "Dimensions, error propagation, significant figures, and dimensional analysis.",
            subjectId = SUBJECT_PHYSICS.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = PhysicsUnitsMeasurementsChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 3,
            maximumMarks = 12,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_phys_kinematics_mastery",
            title = "Kinematics (1D & 2D) — Motion Diagnostic",
            description = "Rectilinear motion, free fall under gravity, vectors, projectile motion, and relative velocity.",
            subjectId = SUBJECT_PHYSICS.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = PhysicsMotionStraightLineChapterData.CHAPTER_ID,
            durationSeconds = 1500,
            questionCount = 6,
            maximumMarks = 24,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_phys_laws_motion_mastery",
            title = "Laws of Motion & Friction — Dynamics Diagnostic",
            description = "Newton's laws, impulse, momentum conservation, friction, and circular banking.",
            subjectId = SUBJECT_PHYSICS.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = PhysicsLawsMotionChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 3,
            maximumMarks = 12,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_phys_work_energy_power_mastery",
            title = "Work, Energy and Power — Energetics Diagnostic",
            description = "Work-energy theorem, spring potential energy, conservative forces, power, and collisions.",
            subjectId = SUBJECT_PHYSICS.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = PhysicsWorkEnergyPowerChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 3,
            maximumMarks = 12,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_phys_rotational_motion_mastery",
            title = "Rotational Motion — Rigid Body Diagnostic",
            description = "Centre of mass, torque, angular momentum, moment of inertia theorems, and pure rolling down inclines.",
            subjectId = SUBJECT_PHYSICS.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = PhysicsRotationalMotionChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 3,
            maximumMarks = 12,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_phys_gravitation_mastery",
            title = "Gravitation — Orbital Mechanics Diagnostic",
            description = "Newton's gravitation, variation of g, gravitational potential, escape velocity, and satellite orbits.",
            subjectId = SUBJECT_PHYSICS.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = PhysicsGravitationChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 3,
            maximumMarks = 12,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_phys_batch1_grand_mechanics_assessment",
            title = "NEET Physics Batch 1 Grand Mechanics Assessment",
            description = "Comprehensive 20-question assessment across Classical Mechanics (Class XI Units I - VI).",
            subjectId = SUBJECT_PHYSICS.id,
            examType = "NEET",
            assessmentType = AssessmentType.SUBJECT_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            durationSeconds = 3000,
            questionCount = 20,
            maximumMarks = 80,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        )
    )
}
