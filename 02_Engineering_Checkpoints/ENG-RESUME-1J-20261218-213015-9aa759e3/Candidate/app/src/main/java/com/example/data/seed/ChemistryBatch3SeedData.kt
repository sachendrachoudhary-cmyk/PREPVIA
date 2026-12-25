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

/**
 * ============================================================================
 * AI TEACHING ENGINE — PHASE 4C
 * CHEMISTRY CONTENT FOUNDATION — BATCH 3 (CLASS XII BATCH 1) MASTER SEED DATA
 *
 * Subject: CHEMISTRY (NEET / JEE)
 * Core Class XII Physical & Inorganic Chapters:
 * 1. Solutions (Physical Chemistry - Class XII Unit 1)
 * 2. Electrochemistry (Physical Chemistry - Class XII Unit 2)
 * 3. Chemical Kinetics (Physical Chemistry - Class XII Unit 3)
 * 4. The d- and f-Block Elements (Inorganic Chemistry - Class XII Unit 4)
 * 5. Coordination Compounds (Inorganic Chemistry - Class XII Unit 5)
 * ============================================================================
 */
object ChemistryBatch3SeedData {

    /**
     * Batch 3 Seeded Chemistry Chapters (Class XII Batch 1)
     */
    fun getBatch3Chapters(): List<ChapterEntity> = listOf(
        ChapterEntity(
            id = ChemistrySolutionsChapterData.CHAPTER_ID,
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            name = "Solutions",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = ChemistryElectrochemistryChapterData.CHAPTER_ID,
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            name = "Electrochemistry",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = ChemistryChemicalKineticsChapterData.CHAPTER_ID,
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            name = "Chemical Kinetics",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = ChemistryDfBlockChapterData.CHAPTER_ID,
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            name = "The d- and f-Block Elements",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = ChemistryCoordinationCompoundsChapterData.CHAPTER_ID,
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            name = "Coordination Compounds",
            levelLabel = "Class XII"
        )
    )

    fun getAllConcepts(): List<ConceptEntity> =
        ChemistrySolutionsChapterData.getConcepts() +
        ChemistryElectrochemistryChapterData.getConcepts() +
        ChemistryChemicalKineticsChapterData.getConcepts() +
        ChemistryDfBlockChapterData.getConcepts() +
        ChemistryCoordinationCompoundsChapterData.getConcepts()

    fun getAllContents(): List<ConceptContentEntity> =
        ChemistrySolutionsChapterData.getContents() +
        ChemistryElectrochemistryChapterData.getContents() +
        ChemistryChemicalKineticsChapterData.getContents() +
        ChemistryDfBlockChapterData.getContents() +
        ChemistryCoordinationCompoundsChapterData.getContents()

    fun getAllQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> =
        ChemistrySolutionsChapterData.getQuestions() +
        ChemistryElectrochemistryChapterData.getQuestions() +
        ChemistryChemicalKineticsChapterData.getQuestions() +
        ChemistryDfBlockChapterData.getQuestions() +
        ChemistryCoordinationCompoundsChapterData.getQuestions()

    fun getAllDependencies(): List<ConceptDependencyEntity> =
        ChemistrySolutionsChapterData.getDependencies() +
        ChemistryElectrochemistryChapterData.getDependencies() +
        ChemistryChemicalKineticsChapterData.getDependencies() +
        ChemistryDfBlockChapterData.getDependencies() +
        ChemistryCoordinationCompoundsChapterData.getDependencies()

    fun getAllNcertFacts(): List<NcertFactEntity> =
        ChemistrySolutionsChapterData.getNcertFacts() +
        ChemistryElectrochemistryChapterData.getNcertFacts() +
        ChemistryChemicalKineticsChapterData.getNcertFacts() +
        ChemistryDfBlockChapterData.getNcertFacts() +
        ChemistryCoordinationCompoundsChapterData.getNcertFacts()

    fun getAllPyqMappings(): List<PyqMappingEntity> =
        ChemistrySolutionsChapterData.getPyqMappings() +
        ChemistryElectrochemistryChapterData.getPyqMappings() +
        ChemistryChemicalKineticsChapterData.getPyqMappings() +
        ChemistryDfBlockChapterData.getPyqMappings() +
        ChemistryCoordinationCompoundsChapterData.getPyqMappings()

    fun getAllRevisionCards(): List<RevisionCardEntity> =
        ChemistrySolutionsChapterData.getRevisionCards() +
        ChemistryElectrochemistryChapterData.getRevisionCards() +
        ChemistryChemicalKineticsChapterData.getRevisionCards() +
        ChemistryDfBlockChapterData.getRevisionCards() +
        ChemistryCoordinationCompoundsChapterData.getRevisionCards()

    fun getAllSourceEvidence(): List<SourceEvidenceEntity> =
        ChemistrySolutionsChapterData.getSourceEvidence() +
        ChemistryElectrochemistryChapterData.getSourceEvidence() +
        ChemistryChemicalKineticsChapterData.getSourceEvidence() +
        ChemistryDfBlockChapterData.getSourceEvidence() +
        ChemistryCoordinationCompoundsChapterData.getSourceEvidence()

    fun getAllContentClaims(): List<ContentClaimEntity> =
        ChemistrySolutionsChapterData.getContentClaims() +
        ChemistryElectrochemistryChapterData.getContentClaims() +
        ChemistryChemicalKineticsChapterData.getContentClaims() +
        ChemistryDfBlockChapterData.getContentClaims() +
        ChemistryCoordinationCompoundsChapterData.getContentClaims()

    /**
     * Default pre-configured assessments for Chemistry Batch 3 (Class XII Batch 1)
     */
    fun getDefaultAssessments(): List<AssessmentDefinitionEntity> = listOf(
        AssessmentDefinitionEntity(
            id = "test_chem_solutions_mastery",
            title = "Solutions — Colligative Properties & Raoult's Law Diagnostic",
            description = "Henry's law, Raoult's law, positive/negative deviations, azeotropes, colligative properties, and van 't Hoff factor calculations.",
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = ChemistrySolutionsChapterData.CHAPTER_ID,
            conceptId = null,
            durationSeconds = 900,
            questionCount = 4,
            maximumMarks = 16,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_chem_electrochem_mastery",
            title = "Electrochemistry — Nernst & Conductance Diagnostic",
            description = "Galvanic cells, Nernst equation, Gibbs energy, Kohlrausch's law, Faraday's electrolysis laws, and commercial batteries.",
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = ChemistryElectrochemistryChapterData.CHAPTER_ID,
            conceptId = null,
            durationSeconds = 720,
            questionCount = 3,
            maximumMarks = 12,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_chem_kinetics_mastery",
            title = "Chemical Kinetics — Integrated Laws & Arrhenius Diagnostic",
            description = "Reaction rates, order vs molecularity, zero and first-order integrated laws, half-life formulas, and Arrhenius activation energy.",
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = ChemistryChemicalKineticsChapterData.CHAPTER_ID,
            conceptId = null,
            durationSeconds = 720,
            questionCount = 3,
            maximumMarks = 12,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_chem_df_block_mastery",
            title = "d- and f-Block Elements — Trends & Compounds Diagnostic",
            description = "3d periodic trends, magnetic moment calculations, KMnO4, K2Cr2O7 redox chemistry, and Lanthanoid contraction consequences.",
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = ChemistryDfBlockChapterData.CHAPTER_ID,
            conceptId = null,
            durationSeconds = 720,
            questionCount = 3,
            maximumMarks = 12,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_chem_coordination_mastery",
            title = "Coordination Compounds — Werner, Isomerism & CFT Diagnostic",
            description = "Werner's primary/secondary valencies, IUPAC complex naming, geometrical & optical isomerism, and crystal field splitting.",
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = ChemistryCoordinationCompoundsChapterData.CHAPTER_ID,
            conceptId = null,
            durationSeconds = 720,
            questionCount = 3,
            maximumMarks = 12,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_chem_class12_batch1_grand_diagnostic",
            title = "Class XII Chemistry Batch 1 — Grand Diagnostic Examination",
            description = "Comprehensive multi-chapter mock covering Solutions, Electrochemistry, Kinetics, d/f-Block, and Coordination Compounds.",
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            examType = "NEET",
            assessmentType = AssessmentType.SUBJECT_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = null,
            conceptId = null,
            durationSeconds = 2700,
            questionCount = 16,
            maximumMarks = 64,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        )
    )
}
