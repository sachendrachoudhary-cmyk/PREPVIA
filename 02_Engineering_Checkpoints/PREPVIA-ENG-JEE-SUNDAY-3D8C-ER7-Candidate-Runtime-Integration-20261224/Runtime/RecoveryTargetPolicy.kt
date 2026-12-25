package com.example.data.repository

import com.example.data.seed.AssessmentSeedData
import com.example.data.seed.ChemistryBatch1SeedData
import com.example.data.seed.ChemistryBatch2SeedData
import com.example.data.seed.ChemistryBatch3SeedData
import com.example.data.local.AppDatabase

/** Inert, internal recovery metadata. No release API, entity conversion or persistence. */
internal object RecoveryTargetPolicy {
    // Single compile-time identity list also used in Room's published-list queries.
    const val HELD_SQL_IDS = "'asmt_adaptive_mastery_recovery','asmt_anatomy_core','asmt_biomolecules_core','asmt_biotech_core','asmt_breathing_core','asmt_cell_cycle_core','asmt_excretion_core','asmt_human_health_core','asmt_microbes_core','asmt_neet_biology_grand_simulation','asmt_plant_kingdom_core','asmt_pyq_special_sprint','asmt_reproductive_health_core','test_chem_atomic_structure_mastery','test_chem_basic_concepts_mastery','test_chem_batch1_grand_assessment','test_chem_batch2_grand_assessment','test_chem_chemical_bonding_mastery','test_chem_class12_batch1_grand_diagnostic','test_chem_coordination_mastery','test_chem_df_block_mastery','test_chem_electrochem_mastery','test_chem_equilibrium_mastery','test_chem_goc_mastery','test_chem_hydrocarbons_mastery','test_chem_kinetics_mastery','test_chem_periodic_table_mastery','test_chem_redox_reactions_mastery','test_chem_solutions_mastery','test_chem_states_of_matter_mastery','test_chem_thermodynamics_mastery'"
    const val DENIED = "Assessment is on controlled recovery hold."
    private val reserved = HELD_SQL_IDS.split(',').map { it.trim('\'') }.toSet()
    fun isHeld(id: String): Boolean = id in reserved
    fun requireUnheld(id: String) { check(!isHeld(id)) { DENIED } }

    data class Contract(
        val id: String, val provider: String, val subject: String, val exam: String,
        val type: String, val mode: String, val chapter: String?, val count: Int,
        val marks: Int, val positive: Int, val negative: Int, val duration: Int,
        val proposedChapterNotAuthorized: String, val legacyMappingHeld: Boolean,
        val specialModeHeld: Boolean, val technicalDeficit: Int, val holdReasons: List<String>
    )
    data class Descriptor(
        val contract: Contract, val title: String, val description: String,
        val topic: String?, val concept: String?, val shuffleQuestions: Boolean,
        val shuffleOptions: Boolean, val allowNavigation: Boolean, val allowBackNavigation: Boolean,
        val autoSubmitOnTimeout: Boolean, val startTime: Long?, val endTime: Long?,
        val resultReleaseTime: Long?, val historicalPublishedFlag: Boolean
    )
    enum class State { HELD, CONFLICT_HOLD }
    data class Inspection(val descriptor: Descriptor, val state: State)

    private val contracts = listOf(
        Contract("asmt_adaptive_mastery_recovery", "AssessmentSeedData", "BIOLOGY", "NEET", "MISTAKE_TEST", "MISTAKE_BASED", null, 15, 60, 4, 1, 1500, "-", false, true, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PERSONALIZED_MODE_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("asmt_anatomy_core", "AssessmentSeedData", "BIOLOGY", "NEET", "CHAPTER_TEST", "CURRICULUM", "ch_anatomy_flowering_plants", 15, 60, 4, 1, 1800, "chap_anatomy", true, false, 10, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "COUNT_OR_MARKS_MISMATCH", "MAPPING_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("asmt_biomolecules_core", "AssessmentSeedData", "BIOLOGY", "NEET", "CHAPTER_TEST", "CURRICULUM", "ch_biomolecules", 15, 60, 4, 1, 1800, "chap_biomolecules", true, false, 10, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "COUNT_OR_MARKS_MISMATCH", "MAPPING_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("asmt_biotech_core", "AssessmentSeedData", "BIOLOGY", "NEET", "CHAPTER_TEST", "CURRICULUM", "ch_biotech_principles", 15, 60, 4, 1, 1800, "chap_biotech_principles", false, false, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("asmt_breathing_core", "AssessmentSeedData", "BIOLOGY", "NEET", "CHAPTER_TEST", "CURRICULUM", "ch_breathing_exchange", 15, 60, 4, 1, 1800, "chap_breathing", true, false, 10, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "COUNT_OR_MARKS_MISMATCH", "MAPPING_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD")),
        Contract("asmt_cell_cycle_core", "AssessmentSeedData", "BIOLOGY", "NEET", "CHAPTER_TEST", "CURRICULUM", "ch_cell_cycle", 15, 60, 4, 1, 1800, "chap_cell_cycle", true, false, 10, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "COUNT_OR_MARKS_MISMATCH", "MAPPING_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("asmt_excretion_core", "AssessmentSeedData", "BIOLOGY", "NEET", "CHAPTER_TEST", "CURRICULUM", "ch_excretory_products", 15, 60, 4, 1, 1800, "chap_excretion", true, false, 10, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "COUNT_OR_MARKS_MISMATCH", "MAPPING_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD")),
        Contract("asmt_human_health_core", "AssessmentSeedData", "BIOLOGY", "NEET", "CHAPTER_TEST", "CURRICULUM", "ch_human_health_disease", 15, 60, 4, 1, 1800, "chap_human_health", true, false, 6, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "COUNT_OR_MARKS_MISMATCH", "MAPPING_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("asmt_microbes_core", "AssessmentSeedData", "BIOLOGY", "NEET", "CHAPTER_TEST", "CURRICULUM", "ch_microbes_human_welfare", 15, 60, 4, 1, 1800, "chap_microbes", true, false, 10, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "COUNT_OR_MARKS_MISMATCH", "MAPPING_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("asmt_neet_biology_grand_simulation", "AssessmentSeedData", "BIOLOGY", "NEET", "FULL_SYLLABUS_TEST", "MIXED", null, 45, 180, 4, 1, 2700, "-", false, true, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "GRAND_COVERAGE_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("asmt_plant_kingdom_core", "AssessmentSeedData", "BIOLOGY", "NEET", "CHAPTER_TEST", "CURRICULUM", "ch_plant_kingdom", 15, 60, 4, 1, 1800, "chap_plant_king", true, false, 10, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "COUNT_OR_MARKS_MISMATCH", "MAPPING_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("asmt_pyq_special_sprint", "AssessmentSeedData", "BIOLOGY", "NEET", "PYQ_TEST", "PYQ", null, 20, 80, 4, 1, 1800, "-", false, true, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "PYQ_EXACT_AUTHENTICATION_HOLD", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("asmt_reproductive_health_core", "AssessmentSeedData", "BIOLOGY", "NEET", "CHAPTER_TEST", "CURRICULUM", "ch_reproductive_health", 15, 60, 4, 1, 1800, "chap_repro_health", true, false, 10, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "COUNT_OR_MARKS_MISMATCH", "MAPPING_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD")),
        Contract("test_chem_atomic_structure_mastery", "ChemistryBatch1SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_atomic_structure", 4, 16, 4, 1, 1200, "chap_chem_atomic_structure", false, false, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("test_chem_basic_concepts_mastery", "ChemistryBatch1SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_basic_concepts", 5, 20, 4, 1, 1200, "chap_chem_basic_concepts", false, false, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("test_chem_batch1_grand_assessment", "ChemistryBatch1SeedData", "subj_chem", "NEET", "SUBJECT_TEST", "CURRICULUM", null, 20, 80, 4, 1, 2700, "-", false, false, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("test_chem_batch2_grand_assessment", "ChemistryBatch2SeedData", "subj_chem", "NEET", "SUBJECT_TEST", "CURRICULUM", null, 25, 100, 4, 1, 3000, "-", false, false, 5, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "COUNT_OR_MARKS_MISMATCH", "EXACT_BATCH_SCOPE_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("test_chem_chemical_bonding_mastery", "ChemistryBatch1SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_chemical_bonding", 4, 16, 4, 1, 1200, "chap_chem_chemical_bonding", false, false, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("test_chem_class12_batch1_grand_diagnostic", "ChemistryBatch3SeedData", "subj_chem", "NEET", "SUBJECT_TEST", "CURRICULUM", null, 16, 64, 4, 1, 2700, "-", false, false, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("test_chem_coordination_mastery", "ChemistryBatch3SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_coordination_compounds", 3, 12, 4, 1, 720, "chap_chem_coordination_compounds", false, false, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD")),
        Contract("test_chem_df_block_mastery", "ChemistryBatch3SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_df_block", 3, 12, 4, 1, 720, "chap_chem_df_block", false, false, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD")),
        Contract("test_chem_electrochem_mastery", "ChemistryBatch3SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_electrochemistry", 3, 12, 4, 1, 720, "chap_chem_electrochemistry", false, false, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("test_chem_equilibrium_mastery", "ChemistryBatch2SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_equilibrium", 5, 20, 4, 1, 1500, "chap_chem_equilibrium", false, false, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD")),
        Contract("test_chem_goc_mastery", "ChemistryBatch2SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_organic_basic_principles", 5, 20, 4, 1, 1500, "chap_chem_organic_basic_principles", false, false, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("test_chem_hydrocarbons_mastery", "ChemistryBatch2SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_hydrocarbons", 5, 20, 4, 1, 1500, "chap_chem_hydrocarbons", false, false, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("test_chem_kinetics_mastery", "ChemistryBatch3SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_chemical_kinetics", 3, 12, 4, 1, 720, "chap_chem_chemical_kinetics", false, false, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD")),
        Contract("test_chem_periodic_table_mastery", "ChemistryBatch1SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_periodic_table", 3, 12, 4, 1, 900, "chap_chem_periodic_table", false, false, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD")),
        Contract("test_chem_redox_reactions_mastery", "ChemistryBatch2SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_redox_reactions", 5, 20, 4, 1, 1200, "chap_chem_redox_reactions", false, false, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("test_chem_solutions_mastery", "ChemistryBatch3SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_solutions", 4, 16, 4, 1, 900, "chap_chem_solutions", false, false, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
        Contract("test_chem_states_of_matter_mastery", "ChemistryBatch2SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_states_of_matter", 5, 20, 4, 1, 1200, "chap_chem_states_of_matter", false, true, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "EXAM_ROUTE_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD")),
        Contract("test_chem_thermodynamics_mastery", "ChemistryBatch1SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_thermodynamics", 4, 16, 4, 1, 1200, "chap_chem_thermodynamics", false, false, 0, listOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD"))
    )
    private fun build(): List<Descriptor> {
        val sources = listOf(
            "AssessmentSeedData" to AssessmentSeedData.getDefaultAssessments(),
            "ChemistryBatch1SeedData" to ChemistryBatch1SeedData.getDefaultAssessments(),
            "ChemistryBatch2SeedData" to ChemistryBatch2SeedData.getDefaultAssessments(),
            "ChemistryBatch3SeedData" to ChemistryBatch3SeedData.getDefaultAssessments()
        ).flatMap { (provider, definitions) -> definitions.map { provider to it } }
        check(contracts.size == 31 && contracts.map { it.id }.toSet() == reserved && reserved.size == 31)
        check(sources.size == 31 && sources.map { it.second.id }.toSet() == reserved)
        return sources.map { (provider, d) ->
            val c = contracts.single { it.id == d.id }
            check(provider == c.provider && d.subjectId == c.subject && d.examType == c.exam &&
                d.assessmentType == c.type && d.selectionMode == c.mode && d.chapterId == c.chapter &&
                d.questionCount == c.count && d.maximumMarks == c.marks && d.marksPerQuestion == c.positive &&
                d.negativeMarks == c.negative && d.durationSeconds == c.duration && d.isPublished &&
                c.count * c.positive == c.marks && c.holdReasons.contains("PUBLICATION_NOT_AUTHORIZED")) {
                "Recovery catalog contract mismatch"
            }
            Descriptor(c, d.title, d.description, d.topicId, d.conceptId, d.shuffleQuestions, d.shuffleOptions,
                d.allowNavigation, d.allowBackNavigation, d.autoSubmitOnTimeout, d.startTime, d.endTime,
                d.resultReleaseTime, d.isPublished)
        }.sortedBy { it.contract.id }
    }
    private val catalog by lazy { build() }
    // Defensive copies: no mutable list returned from the internal authority.
    fun descriptors(): List<Descriptor> = catalog.map { d ->
        d.copy(contract = d.contract.copy(holdReasons = d.contract.holdReasons.toList()))
    }
    suspend fun inspect(db: AppDatabase): List<Inspection> = descriptors().map { d ->
        val state = if (db.assessmentDao().getAssessmentById(d.contract.id) == null) State.HELD else State.CONFLICT_HOLD
        Inspection(d, state)
    }
}
