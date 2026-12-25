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
 * AI TEACHING ENGINE — PHASE 4A
 * CHEMISTRY CONTENT FOUNDATION — BATCH 2 MASTER SEED DATA
 *
 * Subject: CHEMISTRY (NEET / JEE)
 * Advanced Physical & Organic Class XI Chapters:
 * 1. States of Matter: Gases and Liquids (Physical Chemistry - Class XI Unit 5)
 * 2. Equilibrium (Physical Chemistry - Class XI Unit 7)
 * 3. Redox Reactions (Physical / Inorganic Chemistry - Class XI Unit 8)
 * 4. Organic Chemistry: Some Basic Principles & Techniques (GOC - Class XI Unit 12)
 * 5. Hydrocarbons (Organic Chemistry - Class XI Unit 13)
 * ============================================================================
 */
object ChemistryBatch2SeedData {

    /**
     * Batch 2 Seeded Chemistry Chapters
     */
    fun getBatch2Chapters(): List<ChapterEntity> = listOf(
        ChapterEntity(
            id = ChemistryStatesOfMatterChapterData.CHAPTER_ID,
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            name = "States of Matter: Gases and Liquids",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = ChemistryEquilibriumChapterData.CHAPTER_ID,
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            name = "Equilibrium",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = ChemistryRedoxReactionsChapterData.CHAPTER_ID,
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            name = "Redox Reactions",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = ChemistryOrganicBasicPrinciplesChapterData.CHAPTER_ID,
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            name = "Organic Chemistry – Some Basic Principles and Techniques",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = ChemistryHydrocarbonsChapterData.CHAPTER_ID,
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            name = "Hydrocarbons",
            levelLabel = "Class XI"
        )
    )

    fun getAllConcepts(): List<ConceptEntity> =
        ChemistryStatesOfMatterChapterData.getConcepts() +
        ChemistryEquilibriumChapterData.getConcepts() +
        ChemistryRedoxReactionsChapterData.getConcepts() +
        ChemistryOrganicBasicPrinciplesChapterData.getConcepts() +
        ChemistryHydrocarbonsChapterData.getConcepts()

    fun getAllContents(): List<ConceptContentEntity> =
        ChemistryStatesOfMatterChapterData.getContents() +
        ChemistryEquilibriumChapterData.getContents() +
        ChemistryRedoxReactionsChapterData.getContents() +
        ChemistryOrganicBasicPrinciplesChapterData.getContents() +
        ChemistryHydrocarbonsChapterData.getContents()

    fun getAllQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> =
        ChemistryStatesOfMatterChapterData.getQuestions() +
        ChemistryEquilibriumChapterData.getQuestions() +
        ChemistryRedoxReactionsChapterData.getQuestions() +
        ChemistryOrganicBasicPrinciplesChapterData.getQuestions() +
        ChemistryHydrocarbonsChapterData.getQuestions()

    fun getAllDependencies(): List<ConceptDependencyEntity> =
        ChemistryStatesOfMatterChapterData.getDependencies() +
        ChemistryEquilibriumChapterData.getDependencies() +
        ChemistryRedoxReactionsChapterData.getDependencies() +
        ChemistryOrganicBasicPrinciplesChapterData.getDependencies() +
        ChemistryHydrocarbonsChapterData.getDependencies()

    fun getAllNcertFacts(): List<NcertFactEntity> =
        ChemistryStatesOfMatterChapterData.getNcertFacts() +
        ChemistryEquilibriumChapterData.getNcertFacts() +
        ChemistryRedoxReactionsChapterData.getNcertFacts() +
        ChemistryOrganicBasicPrinciplesChapterData.getNcertFacts() +
        ChemistryHydrocarbonsChapterData.getNcertFacts()

    fun getAllPyqMappings(): List<PyqMappingEntity> =
        ChemistryStatesOfMatterChapterData.getPyqMappings() +
        ChemistryEquilibriumChapterData.getPyqMappings() +
        ChemistryRedoxReactionsChapterData.getPyqMappings() +
        ChemistryOrganicBasicPrinciplesChapterData.getPyqMappings() +
        ChemistryHydrocarbonsChapterData.getPyqMappings()

    fun getAllRevisionCards(): List<RevisionCardEntity> =
        ChemistryStatesOfMatterChapterData.getRevisionCards() +
        ChemistryEquilibriumChapterData.getRevisionCards() +
        ChemistryRedoxReactionsChapterData.getRevisionCards() +
        ChemistryOrganicBasicPrinciplesChapterData.getRevisionCards() +
        ChemistryHydrocarbonsChapterData.getRevisionCards()

    fun getAllSourceEvidence(): List<SourceEvidenceEntity> =
        ChemistryStatesOfMatterChapterData.getSourceEvidence() +
        ChemistryEquilibriumChapterData.getSourceEvidence() +
        ChemistryRedoxReactionsChapterData.getSourceEvidence() +
        ChemistryOrganicBasicPrinciplesChapterData.getSourceEvidence() +
        ChemistryHydrocarbonsChapterData.getSourceEvidence()

    fun getAllContentClaims(): List<ContentClaimEntity> =
        ChemistryStatesOfMatterChapterData.getContentClaims() +
        ChemistryEquilibriumChapterData.getContentClaims() +
        ChemistryRedoxReactionsChapterData.getContentClaims() +
        ChemistryOrganicBasicPrinciplesChapterData.getContentClaims() +
        ChemistryHydrocarbonsChapterData.getContentClaims()

    /**
     * Default pre-configured assessments for Chemistry Batch 2
     */
    fun getDefaultAssessments(): List<AssessmentDefinitionEntity> = listOf(
        AssessmentDefinitionEntity(
            id = "test_chem_states_of_matter_mastery",
            title = "States of Matter — Gas Laws & Real Gas Diagnostic",
            description = "Ideal gas laws, Dalton's law, Graham's law, van der Waals equation, compressibility factor Z, and critical phenomena.",
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = ChemistryStatesOfMatterChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 5,
            maximumMarks = 20,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_chem_equilibrium_mastery",
            title = "Chemical & Ionic Equilibrium Diagnostic",
            description = "Kp vs Kc, Le Chatelier principle, pH calculations, buffer solutions (Henderson-Hasselbalch), and solubility product Ksp.",
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = ChemistryEquilibriumChapterData.CHAPTER_ID,
            durationSeconds = 1500,
            questionCount = 5,
            maximumMarks = 20,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_chem_redox_reactions_mastery",
            title = "Redox Reactions & Titrations Diagnostic",
            description = "Oxidation number rules, disproportionation reactions, ion-electron balancing, and n-factor equivalent calculations.",
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = ChemistryRedoxReactionsChapterData.CHAPTER_ID,
            durationSeconds = 1200,
            questionCount = 5,
            maximumMarks = 20,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_chem_goc_mastery",
            title = "General Organic Chemistry (GOC) Diagnostic",
            description = "IUPAC nomenclature, isomerism, tautomerism, inductive/resonance/hyperconjugation effects, intermediates, and qualitative analysis.",
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = ChemistryOrganicBasicPrinciplesChapterData.CHAPTER_ID,
            durationSeconds = 1500,
            questionCount = 5,
            maximumMarks = 20,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_chem_hydrocarbons_mastery",
            title = "Hydrocarbons Mastery Diagnostic",
            description = "Alkanes conformations, Wurtz/Kolbe reactions, Markovnikov/anti-Markovnikov additions, ozonolysis, alkynes acidity, and aromatic SEAr.",
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            examType = "NEET",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = ChemistryHydrocarbonsChapterData.CHAPTER_ID,
            durationSeconds = 1500,
            questionCount = 5,
            maximumMarks = 20,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "test_chem_batch2_grand_assessment",
            title = "NEET Chemistry Batch 2 Grand Subject Assessment",
            description = "Comprehensive 25-question assessment across Advanced Physical Chemistry and Class XI Organic Foundations.",
            subjectId = ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id,
            examType = "NEET",
            assessmentType = AssessmentType.SUBJECT_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            durationSeconds = 3000,
            questionCount = 25,
            maximumMarks = 100,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        )
    )
}
