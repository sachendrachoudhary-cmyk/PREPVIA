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
 * AI TEACHING ENGINE — PHASE 4A
 * CHEMISTRY CONTENT FOUNDATION — BATCH 1 MASTER SEED DATA
 *
 * Subject: CHEMISTRY (NEET / JEE)
 * Foundational Chapters:
 * 1. Some Basic Concepts of Chemistry (Physical Chemistry - Class XI)
 * 2. Structure of Atom (Physical Chemistry - Class XI)
 * 3. Classification of Elements & Periodicity in Properties (Inorganic Chemistry - Class XI)
 * 4. Chemical Bonding & Molecular Structure (Inorganic/Physical - Class XI)
 * 5. Chemical Thermodynamics (Physical Chemistry - Class XI)
 * ============================================================================
 */
object ChemistryBatch1SeedData {

    val SUBJECT_CHEMISTRY = SubjectEntity(
        id = "subj_chem",
        courseId = "course_neet",
        name = "Chemistry"
    )

    // Official NCERT Units for Chemistry (NEET / JEE Syllabus)
    val CHEMISTRY_UNITS = listOf(
        CurriculumUnit("Unit I", "Basic Principles & Atomic Structure", "Class XI", 2),
        CurriculumUnit("Unit II", "Periodic Table & Chemical Bonding", "Class XI", 2),
        CurriculumUnit("Unit III", "Chemical Energetics & Equilibrium", "Class XI", 3),
        CurriculumUnit("Unit IV", "Organic Chemistry Foundations & Hydrocarbons", "Class XI", 2),
        CurriculumUnit("Unit V", "Solutions, Electrochemistry & Kinetics", "Class XII", 3),
        CurriculumUnit("Unit VI", "Inorganic Chemistry (d, f block & Coordination)", "Class XII", 2),
        CurriculumUnit("Unit VII", "Organic Functional Groups & Biomolecules", "Class XII", 5)
    )

    /**
     * Batch 1 Seeded Chemistry Chapters
     */
    fun getBatch1Chapters(): List<ChapterEntity> = listOf(
        ChapterEntity(
            id = ChemistryBasicConceptsChapterData.CHAPTER_ID,
            subjectId = SUBJECT_CHEMISTRY.id,
            name = "Some Basic Concepts of Chemistry",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = ChemistryAtomicStructureChapterData.CHAPTER_ID,
            subjectId = SUBJECT_CHEMISTRY.id,
            name = "Structure of Atom",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = ChemistryPeriodicTableChapterData.CHAPTER_ID,
            subjectId = SUBJECT_CHEMISTRY.id,
            name = "Classification of Elements and Periodicity in Properties",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = ChemistryChemicalBondingChapterData.CHAPTER_ID,
            subjectId = SUBJECT_CHEMISTRY.id,
            name = "Chemical Bonding and Molecular Structure",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = ChemistryThermodynamicsChapterData.CHAPTER_ID,
            subjectId = SUBJECT_CHEMISTRY.id,
            name = "Chemical Thermodynamics",
            levelLabel = "Class XI"
        )
    )

    fun getAllConcepts(): List<ConceptEntity> =
        ChemistryBasicConceptsChapterData.getConcepts() +
        ChemistryAtomicStructureChapterData.getConcepts() +
        ChemistryPeriodicTableChapterData.getConcepts() +
        ChemistryChemicalBondingChapterData.getConcepts() +
        ChemistryThermodynamicsChapterData.getConcepts()

    fun getAllContents(): List<ConceptContentEntity> =
        ChemistryBasicConceptsChapterData.getContents() +
        ChemistryAtomicStructureChapterData.getContents() +
        ChemistryPeriodicTableChapterData.getContents() +
        ChemistryChemicalBondingChapterData.getContents() +
        ChemistryThermodynamicsChapterData.getContents()

    fun getAllQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> =
        ChemistryBasicConceptsChapterData.getQuestions() +
        ChemistryAtomicStructureChapterData.getQuestions() +
        ChemistryPeriodicTableChapterData.getQuestions() +
        ChemistryChemicalBondingChapterData.getQuestions() +
        ChemistryThermodynamicsChapterData.getQuestions()

    fun getAllDependencies(): List<ConceptDependencyEntity> =
        ChemistryBasicConceptsChapterData.getDependencies() +
        ChemistryAtomicStructureChapterData.getDependencies() +
        ChemistryPeriodicTableChapterData.getDependencies() +
        ChemistryChemicalBondingChapterData.getDependencies() +
        ChemistryThermodynamicsChapterData.getDependencies()

    fun getAllNcertFacts(): List<NcertFactEntity> =
        ChemistryBasicConceptsChapterData.getNcertFacts() +
        ChemistryAtomicStructureChapterData.getNcertFacts() +
        ChemistryPeriodicTableChapterData.getNcertFacts() +
        ChemistryChemicalBondingChapterData.getNcertFacts() +
        ChemistryThermodynamicsChapterData.getNcertFacts()

    fun getAllPyqMappings(): List<PyqMappingEntity> =
        ChemistryBasicConceptsChapterData.getPyqMappings() +
        ChemistryAtomicStructureChapterData.getPyqMappings() +
        ChemistryPeriodicTableChapterData.getPyqMappings() +
        ChemistryChemicalBondingChapterData.getPyqMappings() +
        ChemistryThermodynamicsChapterData.getPyqMappings()

    fun getAllRevisionCards(): List<RevisionCardEntity> =
        ChemistryBasicConceptsChapterData.getRevisionCards() +
        ChemistryAtomicStructureChapterData.getRevisionCards() +
        ChemistryPeriodicTableChapterData.getRevisionCards() +
        ChemistryChemicalBondingChapterData.getRevisionCards() +
        ChemistryThermodynamicsChapterData.getRevisionCards()

    fun getAllSourceEvidence(): List<SourceEvidenceEntity> =
        ChemistryBasicConceptsChapterData.getSourceEvidence() +
        ChemistryAtomicStructureChapterData.getSourceEvidence() +
        ChemistryPeriodicTableChapterData.getSourceEvidence() +
        ChemistryChemicalBondingChapterData.getSourceEvidence() +
        ChemistryThermodynamicsChapterData.getSourceEvidence()

    fun getAllContentClaims(): List<ContentClaimEntity> =
        ChemistryBasicConceptsChapterData.getContentClaims() +
        ChemistryAtomicStructureChapterData.getContentClaims() +
        ChemistryPeriodicTableChapterData.getContentClaims() +
        ChemistryChemicalBondingChapterData.getContentClaims() +
        ChemistryThermodynamicsChapterData.getContentClaims()

    /**
     * Default pre-configured assessments for Chemistry in Assessment Core
     */
    fun getDefaultAssessments(): List<AssessmentDefinitionEntity> = listOf(
        AssessmentDefinitionEntity(
            id = "test_chem_basic_concepts_mastery",
            title = "Some Basic Concepts of Chemistry — Core Diagnostic",
            description = "Mole concept, stoichiometry, limiting reagent, molarity, and empirical formula calculations.",
            subjectId = SUBJECT_CHEMISTRY.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = ChemistryBasicConceptsChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 5,
            maximumMarks = 20,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_chem_atomic_structure_mastery",
            title = "Structure of Atom — Quantum & Spectral Diagnostic",
            description = "Bohr model, de Broglie, Heisenberg uncertainty, quantum numbers, nodes, and electronic configurations.",
            subjectId = SUBJECT_CHEMISTRY.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = ChemistryAtomicStructureChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 4,
            maximumMarks = 16,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_chem_periodic_table_mastery",
            title = "Periodic Classification & Periodicity Diagnostic",
            description = "Periodic trends in atomic/ionic radii, ionization enthalpy exceptions, and electron gain enthalpy anomalies.",
            subjectId = SUBJECT_CHEMISTRY.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = ChemistryPeriodicTableChapterData.CHAPTER_ID,
            durationSeconds = 900,
            questionCount = 3,
            maximumMarks = 12,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_chem_chemical_bonding_mastery",
            title = "Chemical Bonding & Molecular Structure Diagnostic",
            description = "Lewis structures, VSEPR geometries, hybridisation, dipole moments, MOT, and hydrogen bonding.",
            subjectId = SUBJECT_CHEMISTRY.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = ChemistryChemicalBondingChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 4,
            maximumMarks = 16,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_chem_thermodynamics_mastery",
            title = "Chemical Thermodynamics Diagnostic",
            description = "First Law, PV work, Hess's Law, enthalpy, entropy, and Gibbs free energy spontaneity.",
            subjectId = SUBJECT_CHEMISTRY.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = ChemistryThermodynamicsChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 4,
            maximumMarks = 16,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_chem_batch1_grand_assessment",
            title = "NEET Chemistry Batch 1 Grand Subject Assessment",
            description = "Comprehensive 20-question assessment across Physical and Inorganic foundations (Units I - III).",
            subjectId = SUBJECT_CHEMISTRY.id,
            examType = "NEET",
            assessmentType = AssessmentType.SUBJECT_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            durationSeconds = 2700,
            questionCount = 20,
            maximumMarks = 80,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        )
    )
}
