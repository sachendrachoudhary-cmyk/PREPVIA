package com.example.data.seed

import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentQuestionEntity
import com.example.data.model.AssessmentSelectionMode
import com.example.data.model.AssessmentType
import java.util.UUID

/**
 * Phase 3D.1 — Standard Curated Assessment Seed Configurations
 */
object AssessmentSeedData {

    fun getDefaultAssessments(): List<AssessmentDefinitionEntity> {
        return listOf(
            AssessmentDefinitionEntity(
                id = "asmt_biomolecules_core",
                title = "Biomolecules Core Mastery Test",
                description = "Strict NCERT Class 11 Chapter 9 assessment covering amino acids, proteins, enzymes, lipids, and nucleic acids.",
                subjectId = "BIOLOGY",
                examType = "NEET",
                assessmentType = AssessmentType.CHAPTER_TEST.name,
                selectionMode = AssessmentSelectionMode.CURRICULUM.name,
                chapterId = "ch_biomolecules",
                durationSeconds = 1800,
                questionCount = 15,
                maximumMarks = 60,
                marksPerQuestion = 4,
                negativeMarks = 1,
                isPublished = true
            ),
            AssessmentDefinitionEntity(
                id = "asmt_breathing_core",
                title = "Breathing & Exchange of Gases Test",
                description = "Comprehensive assessment on pulmonary volumes, gas transport, respiratory regulation, and disorders.",
                subjectId = "BIOLOGY",
                examType = "NEET",
                assessmentType = AssessmentType.CHAPTER_TEST.name,
                selectionMode = AssessmentSelectionMode.CURRICULUM.name,
                chapterId = "ch_breathing_exchange",
                durationSeconds = 1800,
                questionCount = 15,
                maximumMarks = 60,
                marksPerQuestion = 4,
                negativeMarks = 1,
                isPublished = true
            ),
            AssessmentDefinitionEntity(
                id = "asmt_cell_cycle_core",
                title = "Cell Cycle & Division High-Yield Test",
                description = "Covers interphase sub-stages, mitosis checkpoints, meiotic prophase I substages, and chromosome dynamics.",
                subjectId = "BIOLOGY",
                examType = "NEET",
                assessmentType = AssessmentType.CHAPTER_TEST.name,
                selectionMode = AssessmentSelectionMode.CURRICULUM.name,
                chapterId = "ch_cell_cycle",
                durationSeconds = 1800,
                questionCount = 15,
                maximumMarks = 60,
                marksPerQuestion = 4,
                negativeMarks = 1,
                isPublished = true
            ),
            AssessmentDefinitionEntity(
                id = "asmt_plant_kingdom_core",
                title = "Plant Kingdom Classification & Life Cycles Test",
                description = "Tests algal pigments, bryophyte alternation of generations, pteridophyte heterospory, and gymnosperm ovules.",
                subjectId = "BIOLOGY",
                examType = "NEET",
                assessmentType = AssessmentType.CHAPTER_TEST.name,
                selectionMode = AssessmentSelectionMode.CURRICULUM.name,
                chapterId = "ch_plant_kingdom",
                durationSeconds = 1800,
                questionCount = 15,
                maximumMarks = 60,
                marksPerQuestion = 4,
                negativeMarks = 1,
                isPublished = true
            ),
            AssessmentDefinitionEntity(
                id = "asmt_reproductive_health_core",
                title = "Reproductive Health NCERT Drill",
                description = "Focuses on contraceptive mechanisms, IUD categories, ART techniques, and STI diagnoses.",
                subjectId = "BIOLOGY",
                examType = "NEET",
                assessmentType = AssessmentType.CHAPTER_TEST.name,
                selectionMode = AssessmentSelectionMode.CURRICULUM.name,
                chapterId = "ch_reproductive_health",
                durationSeconds = 1800,
                questionCount = 15,
                maximumMarks = 60,
                marksPerQuestion = 4,
                negativeMarks = 1,
                isPublished = true
            ),
            AssessmentDefinitionEntity(
                id = "asmt_human_health_core",
                title = "Human Health & Disease Diagnostic Test",
                description = "Covers innate/acquired immunity, antibody structure, pathogens, life cycle of Plasmodium, and cancer biology.",
                subjectId = "BIOLOGY",
                examType = "NEET",
                assessmentType = AssessmentType.CHAPTER_TEST.name,
                selectionMode = AssessmentSelectionMode.CURRICULUM.name,
                chapterId = "ch_human_health_disease",
                durationSeconds = 1800,
                questionCount = 15,
                maximumMarks = 60,
                marksPerQuestion = 4,
                negativeMarks = 1,
                isPublished = true
            ),
            AssessmentDefinitionEntity(
                id = "asmt_microbes_core",
                title = "Microbes in Human Welfare NCERT Test",
                description = "Household fermentation, industrial fermenters, biocontrol agents, mycorrhizae, and biogas generation.",
                subjectId = "BIOLOGY",
                examType = "NEET",
                assessmentType = AssessmentType.CHAPTER_TEST.name,
                selectionMode = AssessmentSelectionMode.CURRICULUM.name,
                chapterId = "ch_microbes_human_welfare",
                durationSeconds = 1800,
                questionCount = 15,
                maximumMarks = 60,
                marksPerQuestion = 4,
                negativeMarks = 1,
                isPublished = true
            ),
            AssessmentDefinitionEntity(
                id = "asmt_excretion_core",
                title = "Excretory Products & Elimination Test",
                description = "Nephron histology, counter-current mechanism, RAAS, ANF, and micturition reflex.",
                subjectId = "BIOLOGY",
                examType = "NEET",
                assessmentType = AssessmentType.CHAPTER_TEST.name,
                selectionMode = AssessmentSelectionMode.CURRICULUM.name,
                chapterId = "ch_excretory_products",
                durationSeconds = 1800,
                questionCount = 15,
                maximumMarks = 60,
                marksPerQuestion = 4,
                negativeMarks = 1,
                isPublished = true
            ),
            AssessmentDefinitionEntity(
                id = "asmt_anatomy_core",
                title = "Anatomy of Flowering Plants Test",
                description = "Meristems, complex permanent tissues, vascular bundles, secondary growth, and periderm.",
                subjectId = "BIOLOGY",
                examType = "NEET",
                assessmentType = AssessmentType.CHAPTER_TEST.name,
                selectionMode = AssessmentSelectionMode.CURRICULUM.name,
                chapterId = "ch_anatomy_flowering_plants",
                durationSeconds = 1800,
                questionCount = 15,
                maximumMarks = 60,
                marksPerQuestion = 4,
                negativeMarks = 1,
                isPublished = true
            ),
            AssessmentDefinitionEntity(
                id = "asmt_biotech_core",
                title = "Biotechnology Principles & Applications Test",
                description = "Restriction endonucleases, pBR322 vectors, PCR, agarose gel electrophoresis, Bt cotton, and RNAi.",
                subjectId = "BIOLOGY",
                examType = "NEET",
                assessmentType = AssessmentType.CHAPTER_TEST.name,
                selectionMode = AssessmentSelectionMode.CURRICULUM.name,
                chapterId = "ch_biotech_principles",
                durationSeconds = 1800,
                questionCount = 15,
                maximumMarks = 60,
                marksPerQuestion = 4,
                negativeMarks = 1,
                isPublished = true
            ),
            // Multi-Chapter / Mock tests
            AssessmentDefinitionEntity(
                id = "asmt_pyq_special_sprint",
                title = "Verified NEET Past-Year Questions (PYQ) Sprint",
                description = "Curated verified questions from NEET 2019–2024 with full provenance and authentic NCERT line links.",
                subjectId = "BIOLOGY",
                examType = "NEET",
                assessmentType = AssessmentType.PYQ_TEST.name,
                selectionMode = AssessmentSelectionMode.PYQ.name,
                durationSeconds = 1800,
                questionCount = 20,
                maximumMarks = 80,
                marksPerQuestion = 4,
                negativeMarks = 1,
                isPublished = true
            ),
            AssessmentDefinitionEntity(
                id = "asmt_adaptive_mastery_recovery",
                title = "Personalized Adaptive Mastery & Mistake Recovery Test",
                description = "Dynamically prioritized test targeting unresolved mistakes, prerequisite gaps, and weak concepts.",
                subjectId = "BIOLOGY",
                examType = "NEET",
                assessmentType = AssessmentType.MISTAKE_TEST.name,
                selectionMode = AssessmentSelectionMode.MISTAKE_BASED.name,
                durationSeconds = 1500,
                questionCount = 15,
                maximumMarks = 60,
                marksPerQuestion = 4,
                negativeMarks = 1,
                isPublished = true
            ),
            AssessmentDefinitionEntity(
                id = "asmt_neet_biology_grand_simulation",
                title = "NEET Biology Full Syllabus Grand Simulation",
                description = "Full syllabus multi-chapter timed exam strictly adhering to NEET NTA pattern (+4/-1 marking).",
                subjectId = "BIOLOGY",
                examType = "NEET",
                assessmentType = AssessmentType.FULL_SYLLABUS_TEST.name,
                selectionMode = AssessmentSelectionMode.MIXED.name,
                durationSeconds = 2700, // 45 mins
                questionCount = 45,
                maximumMarks = 180,
                marksPerQuestion = 4,
                negativeMarks = 1,
                isPublished = true
            )
        )
    }
}
