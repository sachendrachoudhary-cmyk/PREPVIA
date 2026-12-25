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
import com.example.data.model.JEE_PHYSICS_COURSE_ID
import com.example.data.model.JEE_PHYSICS_DISPLAY_NAME
import com.example.data.model.JEE_PHYSICS_SUBJECT_ID
import com.example.data.model.NcertFactEntity
import com.example.data.model.PyqMappingEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.RevisionCardEntity
import com.example.data.model.SubjectEntity

/**
 * ============================================================================
 * PREPVIA AI TEACHING ENGINE — JEE PHYSICS
 * MASTER CURRICULUM FOUNDATION & SEED ORCHESTRATION
 * ============================================================================
 */
object JeePhysicsCurriculumFoundation {

    val COURSE_JEE = CourseEntity(
        id = JEE_PHYSICS_COURSE_ID,
        name = "Engineering Entrance (JEE Prep)",
        description = "Official NTA JEE Main and IIT JEE Advanced engineering entrance curriculum."
    )

    val SUBJECT_JEE_PHYSICS = SubjectEntity(
        id = JEE_PHYSICS_SUBJECT_ID,
        courseId = JEE_PHYSICS_COURSE_ID,
        name = JEE_PHYSICS_DISPLAY_NAME
    )

    val JEE_PHYSICS_UNITS = listOf(
        CurriculumUnit("Unit I", "Kinematics & 2D Motion", "Class XI", 1),
        CurriculumUnit("Unit II", "Laws of Motion & Friction", "Class XI", 1),
        CurriculumUnit("Unit III", "Work, Energy and Power", "Class XI", 1),
        CurriculumUnit("Unit IV", "Rotational Motion & Rigid Bodies", "Class XI", 1),
        CurriculumUnit("Unit V", "Gravitation & Planetary Motion", "Class XI", 1),
        CurriculumUnit("Unit VI", "Thermodynamics & Kinetic Theory", "Class XI", 1),
        CurriculumUnit("Unit VII", "Oscillations & Waves", "Class XI", 1),
        CurriculumUnit("Unit VIII", "Electrostatics & Capacitors", "Class XII", 1),
        CurriculumUnit("Unit IX", "Current Electricity & Magnetism", "Class XII", 2),
        CurriculumUnit("Unit X", "Optics & Modern Physics", "Class XII", 2)
    )

    fun getAllChapters(): List<ChapterEntity> =
        JeePhysicsMechanicsChapterData.getChapters() +
        JeePhysicsElectrodynamicsChapterData.getChapters() +
        JeePhysicsWavesOpticsModernChapterData.getChapters()

    fun getAllConcepts(): List<ConceptEntity> =
        JeePhysicsMechanicsChapterData.CONCEPTS +
        JeePhysicsElectrodynamicsChapterData.CONCEPTS +
        JeePhysicsWavesOpticsModernChapterData.CONCEPTS

    fun getAllContents(): List<ConceptContentEntity> =
        JeePhysicsMechanicsChapterData.CONTENTS +
        JeePhysicsElectrodynamicsChapterData.CONTENTS +
        JeePhysicsWavesOpticsModernChapterData.CONTENTS

    fun getAllQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> =
        JeePhysicsMechanicsChapterData.getQuestions() +
        JeePhysicsElectrodynamicsChapterData.getQuestions() +
        JeePhysicsWavesOpticsModernChapterData.getQuestions() +
        JeePhysicsExpandedQuestionLibrary.getQuestions()

    fun getAllDependencies(): List<ConceptDependencyEntity> =
        JeePhysicsMechanicsChapterData.getDependencies() +
        JeePhysicsElectrodynamicsChapterData.getDependencies() +
        JeePhysicsWavesOpticsModernChapterData.getDependencies()

    fun getAllNcertFacts(): List<NcertFactEntity> =
        JeePhysicsMechanicsChapterData.getNcertFacts() +
        JeePhysicsElectrodynamicsChapterData.getNcertFacts() +
        JeePhysicsWavesOpticsModernChapterData.getNcertFacts()

    fun getAllPyqMappings(): List<PyqMappingEntity> =
        JeePhysicsMechanicsChapterData.getPyqMappings() +
        JeePhysicsElectrodynamicsChapterData.getPyqMappings() +
        JeePhysicsWavesOpticsModernChapterData.getPyqMappings() +
        JeePhysicsExpandedQuestionLibrary.getPyqMappings()

    fun getAllRevisionCards(): List<RevisionCardEntity> =
        JeePhysicsMechanicsChapterData.getRevisionCards() +
        JeePhysicsElectrodynamicsChapterData.getRevisionCards() +
        JeePhysicsWavesOpticsModernChapterData.getRevisionCards()

    fun getDefaultAssessments(): List<AssessmentDefinitionEntity> =
        JeePhysicsMechanicsChapterData.getDefaultAssessments() +
        JeePhysicsElectrodynamicsChapterData.getDefaultAssessments() +
        JeePhysicsWavesOpticsModernChapterData.getDefaultAssessments() +
        listOf(
            AssessmentDefinitionEntity(
                id = "asmt_jee_main_physics_full_mock",
                title = "JEE Main Physics Full Mock Test",
                description = "Complete 100-mark full syllabus JEE Main physics test covering mechanics, electrodynamics, optics, and modern physics.",
                subjectId = JEE_PHYSICS_SUBJECT_ID,
                examType = "JEE_MAIN",
                assessmentType = AssessmentType.FULL_SYLLABUS_TEST.name,
                selectionMode = AssessmentSelectionMode.CURRICULUM.name,
                chapterId = null,
                durationSeconds = 3600,
                questionCount = 13,
                maximumMarks = 100,
                marksPerQuestion = 4,
                negativeMarks = 1,
                isPublished = true
            )
        )
}
