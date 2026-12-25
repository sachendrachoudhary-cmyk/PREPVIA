package com.example.data.seed

import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentSelectionMode
import com.example.data.model.AssessmentType
import com.example.data.model.ChapterEntity
import com.example.data.model.ConceptContentEntity
import com.example.data.model.ConceptDependencyEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.CourseEntity
import com.example.data.model.CurriculumUnit
import com.example.data.model.JEE_CHEMISTRY_COURSE_ID
import com.example.data.model.JEE_CHEMISTRY_DISPLAY_NAME
import com.example.data.model.JEE_CHEMISTRY_SUBJECT_ID
import com.example.data.model.NcertFactEntity
import com.example.data.model.PyqMappingEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.RevisionCardEntity
import com.example.data.model.SubjectEntity

/**
 * ============================================================================
 * PREPVIA AI TEACHING ENGINE — JEE CHEMISTRY
 * MASTER CURRICULUM FOUNDATION & SEED ORCHESTRATION
 *
 * Provides complete curriculum mapping for JEE Main and JEE Advanced Chemistry:
 * - Physical Chemistry (Stoichiometry, Thermo, Equilibrium, Electrochemistry, Kinetics, Solutions)
 * - Inorganic Chemistry (Bonding & MOT, Coordination Chemistry, d/f-Block Elements)
 * - Organic Chemistry (GOC, Aromaticity, SN1/SN2/E1/E2 Mechanisms, Carbonyl Reactions)
 * - Independent Deterministic Chemistry Verification Catalog
 * - PYQ Mappings, NCERT Facts, DAG Concept Dependencies
 * - Rapid Revision Cards (30s, 2m, 5m)
 * - Comprehensive Default Chapter Tests & JEE Chemistry Mock Assessments
 * ============================================================================
 */
object JeeChemistryCurriculumFoundation {

    val COURSE_JEE = CourseEntity(
        id = JEE_CHEMISTRY_COURSE_ID,
        name = "Engineering Entrance (JEE Prep)",
        description = "Official NTA JEE Main and IIT JEE Advanced engineering entrance curriculum."
    )

    val SUBJECT_JEE_CHEMISTRY = SubjectEntity(
        id = JEE_CHEMISTRY_SUBJECT_ID,
        courseId = JEE_CHEMISTRY_COURSE_ID,
        name = JEE_CHEMISTRY_DISPLAY_NAME
    )

    val JEE_CHEMISTRY_UNITS = listOf(
        // Physical Chemistry Units
        CurriculumUnit("Unit I", "Some Basic Concepts & Real Gases", "Class XI", 1),
        CurriculumUnit("Unit II", "Chemical Thermodynamics", "Class XI", 1),
        CurriculumUnit("Unit III", "Chemical & Ionic Equilibrium", "Class XI", 1),
        CurriculumUnit("Unit IV", "Redox & Electrochemistry", "Class XII", 1),
        CurriculumUnit("Unit V", "Chemical Kinetics", "Class XII", 1),
        CurriculumUnit("Unit VI", "Solutions & Colligative Properties", "Class XII", 1),

        // Inorganic Chemistry Units
        CurriculumUnit("Unit VII", "Chemical Bonding & Molecular Structure", "Class XI", 1),
        CurriculumUnit("Unit VIII", "Coordination Compounds", "Class XII", 1),
        CurriculumUnit("Unit IX", "d- and f-Block Elements", "Class XII", 1),

        // Organic Chemistry Units
        CurriculumUnit("Unit X", "Basic Principles of Organic Chemistry", "Class XI", 1),
        CurriculumUnit("Unit XI", "Hydrocarbons & Aromatic Compounds", "Class XI", 1),
        CurriculumUnit("Unit XII", "Haloalkanes & Reaction Mechanisms", "Class XII", 1),
        CurriculumUnit("Unit XIII", "Oxygen & Nitrogen Containing Compounds", "Class XII", 1)
    )

    fun getAllChapters(): List<ChapterEntity> =
        JeeChemistryPhysicalChapterData.getChapters() +
        JeeChemistryInorganicChapterData.getChapters() +
        JeeChemistryOrganicChapterData.getChapters()

    fun getAllConcepts(): List<ConceptEntity> =
        JeeChemistryPhysicalChapterData.CONCEPTS +
        JeeChemistryInorganicChapterData.CONCEPTS +
        JeeChemistryOrganicChapterData.CONCEPTS

    fun getAllContents(): List<ConceptContentEntity> =
        JeeChemistryPhysicalChapterData.CONTENTS +
        JeeChemistryInorganicChapterData.CONTENTS +
        JeeChemistryOrganicChapterData.CONTENTS

    fun getAllQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> =
        JeeChemistryPhysicalChapterData.getQuestions() +
        JeeChemistryInorganicChapterData.getQuestions() +
        JeeChemistryOrganicChapterData.getQuestions() +
        JeeChemistryExpandedQuestionLibrary.getQuestions()

    fun getAllDependencies(): List<ConceptDependencyEntity> =
        JeeChemistryPhysicalChapterData.getDependencies() +
        JeeChemistryInorganicChapterData.getDependencies() +
        JeeChemistryOrganicChapterData.getDependencies()

    fun getAllNcertFacts(): List<NcertFactEntity> =
        JeeChemistryPhysicalChapterData.getNcertFacts() +
        JeeChemistryInorganicChapterData.getNcertFacts() +
        JeeChemistryOrganicChapterData.getNcertFacts()

    fun getAllPyqMappings(): List<PyqMappingEntity> =
        JeeChemistryPhysicalChapterData.getPyqMappings() +
        JeeChemistryInorganicChapterData.getPyqMappings() +
        JeeChemistryOrganicChapterData.getPyqMappings() +
        JeeChemistryExpandedQuestionLibrary.getPyqMappings()

    fun getAllRevisionCards(): List<RevisionCardEntity> =
        JeeChemistryPhysicalChapterData.getRevisionCards() +
        JeeChemistryInorganicChapterData.getRevisionCards() +
        JeeChemistryOrganicChapterData.getRevisionCards()

    fun getDefaultAssessments(): List<AssessmentDefinitionEntity> =
        JeeChemistryPhysicalChapterData.getDefaultAssessments() +
        JeeChemistryInorganicChapterData.getDefaultAssessments() +
        JeeChemistryOrganicChapterData.getDefaultAssessments() +
        listOf(
            AssessmentDefinitionEntity(
                id = "asmt_jee_main_chemistry_full_mock",
                title = "JEE Main Chemistry Full Mock Test",
                description = "Complete 100-mark full syllabus JEE Main chemistry test covering physical, inorganic, and organic chemistry.",
                subjectId = JEE_CHEMISTRY_SUBJECT_ID,
                examType = "JEE_MAIN",
                assessmentType = AssessmentType.SUBJECT_TEST.name,
                selectionMode = AssessmentSelectionMode.CURRICULUM.name,
                durationSeconds = 3600,
                questionCount = 13,
                maximumMarks = 100,
                marksPerQuestion = 4,
                negativeMarks = 1
            )
        )
}
