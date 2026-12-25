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
 * AI TEACHING ENGINE — PHASE 5J
 * PHYSICS CONTENT EXPANSION — BATCH 3 MASTER SEED DATA
 *
 * Subject: PHYSICS (NEET Syllabus — Class XII Electrodynamics, Optics & Modern Physics)
 * Chapters Covered:
 * 1. Electrostatics (NCERT Class XII Chapters 1 & 2)
 * 2. Current Electricity (NCERT Class XII Chapter 3)
 * 3. Magnetic Effects of Current and Magnetism (NCERT Class XII Chapters 4 & 5)
 * 4. Electromagnetic Induction (NCERT Class XII Chapter 6)
 * 5. Alternating Current (NCERT Class XII Chapter 7)
 * 6. Electromagnetic Waves (NCERT Class XII Chapter 8)
 * 7. Optics: Ray & Wave Optics (NCERT Class XII Chapters 9 & 10)
 * 8. Dual Nature of Radiation and Matter (NCERT Class XII Chapter 11)
 * 9. Atoms (NCERT Class XII Chapter 12)
 * 10. Nuclei (NCERT Class XII Chapter 13)
 * 11. Semiconductor Electronics (NCERT Class XII Chapter 14)
 * ============================================================================
 */
object PhysicsBatch3SeedData {

    val SUBJECT_PHYSICS = SubjectEntity(
        id = "subj_phys",
        courseId = "course_neet",
        name = "Physics"
    )

    fun getBatch3Chapters(): List<ChapterEntity> = listOf(
        ChapterEntity(
            id = PhysicsElectrostaticsChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Electrostatics",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = PhysicsCurrentElectricityChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Current Electricity",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = PhysicsMagnetismChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Magnetic Effects of Current and Magnetism",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = PhysicsEmiChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Electromagnetic Induction",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = PhysicsAlternatingCurrentChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Alternating Current",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = PhysicsEmWavesChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Electromagnetic Waves",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = PhysicsOpticsChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Optics",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = PhysicsDualNatureChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Dual Nature of Radiation and Matter",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = PhysicsAtomsChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Atoms",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = PhysicsNucleiChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Nuclei",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = PhysicsSemiconductorsChapterData.CHAPTER_ID,
            subjectId = SUBJECT_PHYSICS.id,
            name = "Semiconductor Electronics",
            levelLabel = "Class XII"
        )
    )

    fun getAllConcepts(): List<ConceptEntity> =
        PhysicsElectrostaticsChapterData.getConcepts() +
        PhysicsCurrentElectricityChapterData.getConcepts() +
        PhysicsMagnetismChapterData.getConcepts() +
        PhysicsEmiChapterData.getConcepts() +
        PhysicsAlternatingCurrentChapterData.getConcepts() +
        PhysicsEmWavesChapterData.getConcepts() +
        PhysicsOpticsChapterData.getConcepts() +
        PhysicsDualNatureChapterData.getConcepts() +
        PhysicsAtomsChapterData.getConcepts() +
        PhysicsNucleiChapterData.getConcepts() +
        PhysicsSemiconductorsChapterData.getConcepts()

    fun getAllContents(): List<ConceptContentEntity> =
        PhysicsElectrostaticsChapterData.getContents() +
        PhysicsCurrentElectricityChapterData.getContents() +
        PhysicsMagnetismChapterData.getContents() +
        PhysicsEmiChapterData.getContents() +
        PhysicsAlternatingCurrentChapterData.getContents() +
        PhysicsEmWavesChapterData.getContents() +
        PhysicsOpticsChapterData.getContents() +
        PhysicsDualNatureChapterData.getContents() +
        PhysicsAtomsChapterData.getContents() +
        PhysicsNucleiChapterData.getContents() +
        PhysicsSemiconductorsChapterData.getContents()

    fun getAllQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> =
        PhysicsElectrostaticsChapterData.getQuestions() +
        PhysicsCurrentElectricityChapterData.getQuestions() +
        PhysicsMagnetismChapterData.getQuestions() +
        PhysicsEmiChapterData.getQuestions() +
        PhysicsAlternatingCurrentChapterData.getQuestions() +
        PhysicsEmWavesChapterData.getQuestions() +
        PhysicsOpticsChapterData.getQuestions() +
        PhysicsDualNatureChapterData.getQuestions() +
        PhysicsAtomsChapterData.getQuestions() +
        PhysicsNucleiChapterData.getQuestions() +
        PhysicsSemiconductorsChapterData.getQuestions()

    fun getAllDependencies(): List<ConceptDependencyEntity> =
        PhysicsElectrostaticsChapterData.getDependencies() +
        PhysicsCurrentElectricityChapterData.getDependencies() +
        PhysicsMagnetismChapterData.getDependencies() +
        PhysicsEmiChapterData.getDependencies() +
        PhysicsAlternatingCurrentChapterData.getDependencies() +
        PhysicsEmWavesChapterData.getDependencies() +
        PhysicsOpticsChapterData.getDependencies() +
        PhysicsDualNatureChapterData.getDependencies() +
        PhysicsAtomsChapterData.getDependencies() +
        PhysicsNucleiChapterData.getDependencies() +
        PhysicsSemiconductorsChapterData.getDependencies()

    fun getAllNcertFacts(): List<NcertFactEntity> =
        PhysicsElectrostaticsChapterData.getNcertFacts() +
        PhysicsCurrentElectricityChapterData.getNcertFacts() +
        PhysicsMagnetismChapterData.getNcertFacts() +
        PhysicsEmiChapterData.getNcertFacts() +
        PhysicsAlternatingCurrentChapterData.getNcertFacts() +
        PhysicsEmWavesChapterData.getNcertFacts() +
        PhysicsOpticsChapterData.getNcertFacts() +
        PhysicsDualNatureChapterData.getNcertFacts() +
        PhysicsAtomsChapterData.getNcertFacts() +
        PhysicsNucleiChapterData.getNcertFacts() +
        PhysicsSemiconductorsChapterData.getNcertFacts()

    fun getAllPyqMappings(): List<PyqMappingEntity> =
        PhysicsElectrostaticsChapterData.getPyqMappings() +
        PhysicsCurrentElectricityChapterData.getPyqMappings() +
        PhysicsMagnetismChapterData.getPyqMappings() +
        PhysicsEmiChapterData.getPyqMappings() +
        PhysicsAlternatingCurrentChapterData.getPyqMappings() +
        PhysicsEmWavesChapterData.getPyqMappings() +
        PhysicsOpticsChapterData.getPyqMappings() +
        PhysicsDualNatureChapterData.getPyqMappings() +
        PhysicsAtomsChapterData.getPyqMappings() +
        PhysicsNucleiChapterData.getPyqMappings() +
        PhysicsSemiconductorsChapterData.getPyqMappings()

    fun getAllRevisionCards(): List<RevisionCardEntity> =
        PhysicsElectrostaticsChapterData.getRevisionCards() +
        PhysicsCurrentElectricityChapterData.getRevisionCards() +
        PhysicsMagnetismChapterData.getRevisionCards() +
        PhysicsEmiChapterData.getRevisionCards() +
        PhysicsAlternatingCurrentChapterData.getRevisionCards() +
        PhysicsEmWavesChapterData.getRevisionCards() +
        PhysicsOpticsChapterData.getRevisionCards() +
        PhysicsDualNatureChapterData.getRevisionCards() +
        PhysicsAtomsChapterData.getRevisionCards() +
        PhysicsNucleiChapterData.getRevisionCards() +
        PhysicsSemiconductorsChapterData.getRevisionCards()

    fun getAllSourceEvidence(): List<SourceEvidenceEntity> =
        PhysicsElectrostaticsChapterData.getSourceEvidence() +
        PhysicsCurrentElectricityChapterData.getSourceEvidence() +
        PhysicsMagnetismChapterData.getSourceEvidence() +
        PhysicsEmiChapterData.getSourceEvidence() +
        PhysicsAlternatingCurrentChapterData.getSourceEvidence() +
        PhysicsEmWavesChapterData.getSourceEvidence() +
        PhysicsOpticsChapterData.getSourceEvidence() +
        PhysicsDualNatureChapterData.getSourceEvidence() +
        PhysicsAtomsChapterData.getSourceEvidence() +
        PhysicsNucleiChapterData.getSourceEvidence() +
        PhysicsSemiconductorsChapterData.getSourceEvidence()

    fun getAllContentClaims(): List<ContentClaimEntity> =
        PhysicsElectrostaticsChapterData.getContentClaims() +
        PhysicsCurrentElectricityChapterData.getContentClaims() +
        PhysicsMagnetismChapterData.getContentClaims() +
        PhysicsEmiChapterData.getContentClaims() +
        PhysicsAlternatingCurrentChapterData.getContentClaims() +
        PhysicsEmWavesChapterData.getContentClaims() +
        PhysicsOpticsChapterData.getContentClaims() +
        PhysicsDualNatureChapterData.getContentClaims() +
        PhysicsAtomsChapterData.getContentClaims() +
        PhysicsNucleiChapterData.getContentClaims() +
        PhysicsSemiconductorsChapterData.getContentClaims()

    /**
     * Default diagnostic assessments for Physics Batch 3 (Class XII)
     */
    fun getDefaultAssessments(): List<AssessmentDefinitionEntity> = listOf(
        AssessmentDefinitionEntity(
            id = "test_phys_electrostatics_mastery",
            title = "Electrostatics — Diagnostic Test",
            description = "Coulomb's law, Gauss's law, electrostatic potential, and capacitance with dielectrics.",
            subjectId = SUBJECT_PHYSICS.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = PhysicsElectrostaticsChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 5,
            maximumMarks = 20,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_phys_current_electricity_mastery",
            title = "Current Electricity — Diagnostic Test",
            description = "Drift velocity, Ohm's law, series/parallel combinations, Kirchhoff's laws, and Wheatstone bridge.",
            subjectId = SUBJECT_PHYSICS.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = PhysicsCurrentElectricityChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 5,
            maximumMarks = 20,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_phys_magnetism_mastery",
            title = "Magnetic Effects & Magnetism — Diagnostic Test",
            description = "Biot-Savart law, Ampere's circuital law, Lorentz force, cyclotron, and magnetic dipole moments.",
            subjectId = SUBJECT_PHYSICS.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = PhysicsMagnetismChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 5,
            maximumMarks = 20,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_phys_emi_ac_mastery",
            title = "EMI & Alternating Current — Diagnostic Test",
            description = "Faraday's laws, Lenz's law, motional EMF, series LCR resonance, and transformers.",
            subjectId = SUBJECT_PHYSICS.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = PhysicsAlternatingCurrentChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 5,
            maximumMarks = 20,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_phys_optics_mastery",
            title = "Optics: Ray & Wave — Diagnostic Test",
            description = "Refraction, Total Internal Reflection, lens maker formula, prism, and Young's double slit interference.",
            subjectId = SUBJECT_PHYSICS.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = PhysicsOpticsChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 5,
            maximumMarks = 20,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_phys_modern_physics_mastery",
            title = "Modern Physics & Electronics — Diagnostic Test",
            description = "Photoelectric effect, de Broglie waves, Bohr model, nuclear binding energy, and p-n diodes.",
            subjectId = SUBJECT_PHYSICS.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = PhysicsDualNatureChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 5,
            maximumMarks = 20,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_phys_batch3_class12_grand_mastery",
            title = "Physics Class XII — Grand Comprehensive Diagnostic",
            description = "Comprehensive assessment covering Electrodynamics, Magnetism, Optics, and Modern Physics.",
            subjectId = SUBJECT_PHYSICS.id,
            examType = "NEET",
            assessmentType = AssessmentType.SUBJECT_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = null,
            durationSeconds = 1800,
            questionCount = 15,
            maximumMarks = 60,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        )
    )
}
