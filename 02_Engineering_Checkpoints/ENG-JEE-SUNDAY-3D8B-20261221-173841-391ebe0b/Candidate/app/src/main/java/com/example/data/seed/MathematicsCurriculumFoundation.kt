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
import com.example.data.model.MATHEMATICS_COURSE_ID
import com.example.data.model.MATHEMATICS_DISPLAY_NAME
import com.example.data.model.MATHEMATICS_SUBJECT_ID
import com.example.data.model.NcertFactEntity
import com.example.data.model.PyqMappingEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.RevisionCardEntity
import com.example.data.model.SubjectEntity

/**
 * ============================================================================
 * PREPVIA AI TEACHING ENGINE — JEE MATHEMATICS
 * MASTER CURRICULUM FOUNDATION & SEED ORCHESTRATION
 *
 * Provides complete curriculum mapping for JEE Main and JEE Advanced:
 * - 13 Official NTA & IIT JEE Curriculum Units
 * - 13 Chapters covering full Class XI & XII syllabus
 * - 39 Core Concepts with complete 18-point PRD metadata
 * - Independent Mathematical Verification Catalog
 * - PYQ Mappings, NCERT/NTA Facts, Concept Graph Dependencies
 * - Rapid Revision Cards (30s, 2m, 5m)
 * - Comprehensive Default Chapter Tests & JEE Mock Assessments
 * ============================================================================
 */
object MathematicsCurriculumFoundation {

    val COURSE_JEE = CourseEntity(
        id = MATHEMATICS_COURSE_ID,
        name = "Engineering Entrance (JEE Prep)",
        description = "Official NTA JEE Main and IIT JEE Advanced engineering entrance curriculum."
    )

    val SUBJECT_MATHEMATICS = SubjectEntity(
        id = MATHEMATICS_SUBJECT_ID,
        courseId = MATHEMATICS_COURSE_ID,
        name = MATHEMATICS_DISPLAY_NAME
    )

    val MATHEMATICS_UNITS = listOf(
        CurriculumUnit("Unit I", "Sets, Relations and Functions", "Class XI", 1),
        CurriculumUnit("Unit II", "Complex Numbers and Quadratic Equations", "Class XI", 1),
        CurriculumUnit("Unit III", "Matrices and Determinants", "Class XII", 1),
        CurriculumUnit("Unit IV", "Permutations and Combinations", "Class XI", 1),
        CurriculumUnit("Unit V", "Binomial Theorem, Sequences and Series", "Class XI", 1),
        CurriculumUnit("Unit VI", "Limit, Continuity and Differentiability", "Class XII", 1),
        CurriculumUnit("Unit VII", "Applications of Derivatives", "Class XII", 1),
        CurriculumUnit("Unit VIII", "Integral Calculus", "Class XII", 1),
        CurriculumUnit("Unit IX", "Differential Equations", "Class XII", 1),
        CurriculumUnit("Unit X", "Coordinate Geometry (Lines, Circles & Conics)", "Class XI", 1),
        CurriculumUnit("Unit XI", "Vectors and 3D Geometry", "Class XII", 1),
        CurriculumUnit("Unit XII", "Trigonometry and Inverse Trigonometric Functions", "Class XI", 1),
        CurriculumUnit("Unit XIII", "Probability and Statistics", "Class XII", 1)
    )

    fun getAllChapters(): List<ChapterEntity> = listOf(
        ChapterEntity(
            id = MathSetsRelationsFunctionsChapterData.CHAPTER_ID,
            subjectId = MATHEMATICS_SUBJECT_ID,
            name = "Sets, Relations and Functions",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = MathComplexQuadraticChapterData.CHAPTER_ID,
            subjectId = MATHEMATICS_SUBJECT_ID,
            name = "Complex Numbers and Quadratic Equations",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = MathMatricesDeterminantsChapterData.CHAPTER_ID,
            subjectId = MATHEMATICS_SUBJECT_ID,
            name = "Matrices and Determinants",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = MathPermutationsCombinationsChapterData.CHAPTER_ID,
            subjectId = MATHEMATICS_SUBJECT_ID,
            name = "Permutations and Combinations",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = MathBinomialSequencesChapterData.CHAPTER_ID,
            subjectId = MATHEMATICS_SUBJECT_ID,
            name = "Binomial Theorem, Sequences and Series",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = MathLimitsContinuityChapterData.CHAPTER_ID,
            subjectId = MATHEMATICS_SUBJECT_ID,
            name = "Limits, Continuity and Differentiability",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = MathApplicationsDerivativesChapterData.CHAPTER_ID,
            subjectId = MATHEMATICS_SUBJECT_ID,
            name = "Applications of Derivatives",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = MathIntegralCalculusChapterData.CHAPTER_ID,
            subjectId = MATHEMATICS_SUBJECT_ID,
            name = "Integral Calculus",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = MathDifferentialEquationsChapterData.CHAPTER_ID,
            subjectId = MATHEMATICS_SUBJECT_ID,
            name = "Differential Equations",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = MathCoordinateGeometryChapterData.CHAPTER_ID,
            subjectId = MATHEMATICS_SUBJECT_ID,
            name = "Coordinate Geometry",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = MathVectors3DChapterData.CHAPTER_ID,
            subjectId = MATHEMATICS_SUBJECT_ID,
            name = "Vectors and 3D Geometry",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = MathTrigonometryChapterData.CHAPTER_ID,
            subjectId = MATHEMATICS_SUBJECT_ID,
            name = "Trigonometry and Inverse Trigonometric Functions",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = MathProbabilityStatisticsChapterData.CHAPTER_ID,
            subjectId = MATHEMATICS_SUBJECT_ID,
            name = "Probability and Statistics",
            levelLabel = "Class XII"
        )
    )

    fun getAllConcepts(): List<ConceptEntity> =
        MathSetsRelationsFunctionsChapterData.getConcepts() +
        MathComplexQuadraticChapterData.getConcepts() +
        MathMatricesDeterminantsChapterData.getConcepts() +
        MathPermutationsCombinationsChapterData.getConcepts() +
        MathBinomialSequencesChapterData.getConcepts() +
        MathLimitsContinuityChapterData.getConcepts() +
        MathApplicationsDerivativesChapterData.getConcepts() +
        MathIntegralCalculusChapterData.getConcepts() +
        MathDifferentialEquationsChapterData.getConcepts() +
        MathCoordinateGeometryChapterData.getConcepts() +
        MathVectors3DChapterData.getConcepts() +
        MathTrigonometryChapterData.getConcepts() +
        MathProbabilityStatisticsChapterData.getConcepts()

    fun getAllContents(): List<ConceptContentEntity> =
        MathSetsRelationsFunctionsChapterData.getContents() +
        MathComplexQuadraticChapterData.getContents() +
        MathMatricesDeterminantsChapterData.getContents() +
        MathPermutationsCombinationsChapterData.getContents() +
        MathBinomialSequencesChapterData.getContents() +
        MathLimitsContinuityChapterData.getContents() +
        MathApplicationsDerivativesChapterData.getContents() +
        MathIntegralCalculusChapterData.getContents() +
        MathDifferentialEquationsChapterData.getContents() +
        MathCoordinateGeometryChapterData.getContents() +
        MathVectors3DChapterData.getContents() +
        MathTrigonometryChapterData.getContents() +
        MathProbabilityStatisticsChapterData.getContents()

    fun getAllQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> =
        MathSetsRelationsFunctionsChapterData.getQuestions() +
        MathComplexQuadraticChapterData.getQuestions() +
        MathMatricesDeterminantsChapterData.getQuestions() +
        MathPermutationsCombinationsChapterData.getQuestions() +
        MathBinomialSequencesChapterData.getQuestions() +
        MathLimitsContinuityChapterData.getQuestions() +
        MathApplicationsDerivativesChapterData.getQuestions() +
        MathIntegralCalculusChapterData.getQuestions() +
        MathDifferentialEquationsChapterData.getQuestions() +
        MathCoordinateGeometryChapterData.getQuestions() +
        MathVectors3DChapterData.getQuestions() +
        MathTrigonometryChapterData.getQuestions() +
        MathProbabilityStatisticsChapterData.getQuestions() +
        MathematicsExpandedQuestionLibrary.getQuestions()

    fun getAllDependencies(): List<ConceptDependencyEntity> =
        MathSetsRelationsFunctionsChapterData.getDependencies() +
        MathComplexQuadraticChapterData.getDependencies() +
        MathMatricesDeterminantsChapterData.getDependencies() +
        MathPermutationsCombinationsChapterData.getDependencies() +
        MathBinomialSequencesChapterData.getDependencies() +
        MathLimitsContinuityChapterData.getDependencies() +
        MathApplicationsDerivativesChapterData.getDependencies() +
        MathIntegralCalculusChapterData.getDependencies() +
        MathDifferentialEquationsChapterData.getDependencies() +
        MathCoordinateGeometryChapterData.getDependencies() +
        MathVectors3DChapterData.getDependencies() +
        MathTrigonometryChapterData.getDependencies() +
        MathProbabilityStatisticsChapterData.getDependencies()

    fun getAllNcertFacts(): List<NcertFactEntity> =
        MathSetsRelationsFunctionsChapterData.getNcertFacts() +
        MathComplexQuadraticChapterData.getNcertFacts() +
        MathMatricesDeterminantsChapterData.getNcertFacts() +
        MathPermutationsCombinationsChapterData.getNcertFacts() +
        MathBinomialSequencesChapterData.getNcertFacts() +
        MathLimitsContinuityChapterData.getNcertFacts() +
        MathApplicationsDerivativesChapterData.getNcertFacts() +
        MathIntegralCalculusChapterData.getNcertFacts() +
        MathDifferentialEquationsChapterData.getNcertFacts() +
        MathCoordinateGeometryChapterData.getNcertFacts() +
        MathVectors3DChapterData.getNcertFacts() +
        MathTrigonometryChapterData.getNcertFacts() +
        MathProbabilityStatisticsChapterData.getNcertFacts()

    fun getAllPyqMappings(): List<PyqMappingEntity> =
        MathSetsRelationsFunctionsChapterData.getPyqMappings() +
        MathComplexQuadraticChapterData.getPyqMappings() +
        MathMatricesDeterminantsChapterData.getPyqMappings() +
        MathPermutationsCombinationsChapterData.getPyqMappings() +
        MathBinomialSequencesChapterData.getPyqMappings() +
        MathLimitsContinuityChapterData.getPyqMappings() +
        MathApplicationsDerivativesChapterData.getPyqMappings() +
        MathIntegralCalculusChapterData.getPyqMappings() +
        MathDifferentialEquationsChapterData.getPyqMappings() +
        MathCoordinateGeometryChapterData.getPyqMappings() +
        MathVectors3DChapterData.getPyqMappings() +
        MathTrigonometryChapterData.getPyqMappings() +
        MathProbabilityStatisticsChapterData.getPyqMappings() +
        MathematicsExpandedQuestionLibrary.getPyqMappings()

    fun getAllRevisionCards(): List<RevisionCardEntity> =
        MathSetsRelationsFunctionsChapterData.getRevisionCards() +
        MathComplexQuadraticChapterData.getRevisionCards() +
        MathMatricesDeterminantsChapterData.getRevisionCards() +
        MathPermutationsCombinationsChapterData.getRevisionCards() +
        MathBinomialSequencesChapterData.getRevisionCards() +
        MathLimitsContinuityChapterData.getRevisionCards() +
        MathApplicationsDerivativesChapterData.getRevisionCards() +
        MathIntegralCalculusChapterData.getRevisionCards() +
        MathDifferentialEquationsChapterData.getRevisionCards() +
        MathCoordinateGeometryChapterData.getRevisionCards() +
        MathVectors3DChapterData.getRevisionCards() +
        MathTrigonometryChapterData.getRevisionCards() +
        MathProbabilityStatisticsChapterData.getRevisionCards()

    fun getDefaultAssessments(): List<AssessmentDefinitionEntity> = listOf(
        AssessmentDefinitionEntity(
            id = "asmt_jee_math_algebra_diagnostic",
            title = "JEE Mathematics: Algebra & Quadratics Diagnostic",
            description = "Evaluation covering Sets, Relations, Functions, Complex Numbers and Quadratics.",
            subjectId = MATHEMATICS_SUBJECT_ID,
            examType = "JEE_MAIN",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = MathComplexQuadraticChapterData.CHAPTER_ID,
            durationSeconds = 1800,
            questionCount = 10,
            maximumMarks = 40,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "asmt_jee_math_calculus_adv",
            title = "JEE Advanced: Differential & Integral Calculus Sprint",
            description = "Multi-concept calculus evaluation spanning limits, differentiability, tangents, integrals and areas.",
            subjectId = MATHEMATICS_SUBJECT_ID,
            examType = "JEE_ADVANCED",
            assessmentType = AssessmentType.TOPIC_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = MathIntegralCalculusChapterData.CHAPTER_ID,
            durationSeconds = 2400,
            questionCount = 10,
            maximumMarks = 40,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        ),
        AssessmentDefinitionEntity(
            id = "asmt_jee_math_full_mock",
            title = "JEE Main Mathematics Full Mock Test",
            description = "Standard 25-Question full syllabus JEE Main Mathematics simulation.",
            subjectId = MATHEMATICS_SUBJECT_ID,
            examType = "JEE_MAIN",
            assessmentType = AssessmentType.FULL_SYLLABUS_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = null,
            durationSeconds = 3600,
            questionCount = 25,
            maximumMarks = 100,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        )
    )
}
