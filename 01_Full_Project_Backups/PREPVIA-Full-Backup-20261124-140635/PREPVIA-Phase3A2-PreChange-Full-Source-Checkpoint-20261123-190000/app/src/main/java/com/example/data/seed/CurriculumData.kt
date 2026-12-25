package com.example.data.seed

import com.example.data.model.ChapterEntity
import com.example.data.model.CurriculumUnit

object CurriculumData {
    val UNITS = listOf(
        CurriculumUnit("Unit I", "Diversity in the Living World", "Class XI", 4),
        CurriculumUnit("Unit II", "Structural Organisation in Animals and Plants", "Class XI", 3),
        CurriculumUnit("Unit III", "Cell: Structure and Functions", "Class XI", 3),
        CurriculumUnit("Unit IV", "Plant Physiology", "Class XI", 3),
        CurriculumUnit("Unit V", "Human Physiology", "Class XI", 6),
        CurriculumUnit("Unit VI", "Reproduction", "Class XII", 3),
        CurriculumUnit("Unit VII", "Genetics and Evolution", "Class XII", 3),
        CurriculumUnit("Unit VIII", "Biology and Human Welfare", "Class XII", 2),
        CurriculumUnit("Unit IX", "Biotechnology", "Class XII", 2),
        CurriculumUnit("Unit X", "Ecology and Environment", "Class XII", 3)
    )

    val BIOLOGY_UNITS = UNITS
    val CHEMISTRY_UNITS = ChemistryBatch1SeedData.CHEMISTRY_UNITS
    val MATHEMATICS_UNITS = MathematicsCurriculumFoundation.MATHEMATICS_UNITS
    val JEE_PHYSICS_UNITS = JeePhysicsCurriculumFoundation.JEE_PHYSICS_UNITS
    val JEE_CHEMISTRY_UNITS = JeeChemistryCurriculumFoundation.JEE_CHEMISTRY_UNITS

    fun getUnitsForSubject(subjectId: String): List<CurriculumUnit> = when (subjectId) {
        "subj_chem" -> CHEMISTRY_UNITS
        "subj_math" -> MATHEMATICS_UNITS
        "subj_jee_phys" -> JEE_PHYSICS_UNITS
        "subj_jee_chem" -> JEE_CHEMISTRY_UNITS
        else -> BIOLOGY_UNITS
    }

    fun getAllCurriculumChapters(subjectId: String = "subj_bio"): List<ChapterEntity> = when (subjectId) {
        "subj_math" -> MathematicsCurriculumFoundation.getAllChapters()
        "subj_jee_phys" -> JeePhysicsCurriculumFoundation.getAllChapters()
        "subj_jee_chem" -> JeeChemistryCurriculumFoundation.getAllChapters()
        else -> listOf(
        // Unit I: Diversity in the Living World (Class XI)
        ChapterEntity("chap_living_world", subjectId, "The Living World", "Class XI"),
        ChapterEntity("chap_bio_class", subjectId, "Biological Classification", "Class XI"),
        ChapterEntity("chap_plant_king", subjectId, "Plant Kingdom", "Class XI"),
        ChapterEntity("chap_animal_king", subjectId, "Animal Kingdom", "Class XI"),

        // Unit II: Structural Organisation (Class XI)
        ChapterEntity("chap_morphology", subjectId, "Morphology of Flowering Plants", "Class XI"),
        ChapterEntity("chap_anatomy", subjectId, "Anatomy of Flowering Plants", "Class XI"),
        ChapterEntity("chap_struct_org_animals", subjectId, "Structural Organisation in Animals", "Class XI"),

        // Unit III: Cell: Structure and Functions (Class XI)
        ChapterEntity("chap_cell_unit", subjectId, "Cell: The Unit of Life", "Class XI"),
        ChapterEntity("chap_biomolecules", subjectId, "Biomolecules", "Class XI"),
        ChapterEntity("chap_cell_cycle", subjectId, "Cell Cycle and Cell Division", "Class XI"),

        // Unit IV: Plant Physiology (Class XI)
        ChapterEntity("chap_plant_phys", subjectId, "Plant Physiology", "Class XI"),
        ChapterEntity("chap_photosynthesis", subjectId, "Photosynthesis in Higher Plants", "Class XI"),
        ChapterEntity("chap_plant_growth", subjectId, "Plant Growth and Development", "Class XI"),

        // Unit V: Human Physiology (Class XI)
        ChapterEntity("chap_breathing", subjectId, "Breathing and Exchange of Gases", "Class XI"),
        ChapterEntity("chap_human_phys", subjectId, "Human Physiology & Circulation", "Class XI"),
        ChapterEntity("chap_excretion", subjectId, "Excretory Products and Elimination", "Class XI"),
        ChapterEntity("chap_locomotion", subjectId, "Locomotion and Movement", "Class XI"),
        ChapterEntity("chap_neural", subjectId, "Neural Control and Coordination", "Class XI"),
        ChapterEntity("chap_chemical_coord", subjectId, "Chemical Coordination & Integration", "Class XI"),

        // Unit VI: Reproduction (Class XII)
        ChapterEntity("chap_sexual_repro_plants", subjectId, "Sexual Reproduction in Flowering Plants", "Class XII"),
        ChapterEntity("chap_human_repro", subjectId, "Human Reproduction", "Class XII"),
        ChapterEntity("chap_repro_health", subjectId, "Reproductive Health", "Class XII"),

        // Unit VII: Genetics and Evolution (Class XII)
        ChapterEntity("chap_genetics", subjectId, "Genetics & Variation", "Class XII"),
        ChapterEntity("chap_molecular", subjectId, "Molecular Basis of Inheritance", "Class XII"),
        ChapterEntity("chap_evolution", subjectId, "Evolution", "Class XII"),

        // Unit VIII: Biology and Human Welfare (Class XII)
        ChapterEntity("chap_human_health", subjectId, "Human Health and Disease", "Class XII"),
        ChapterEntity("chap_microbes", subjectId, "Microbes in Human Welfare", "Class XII"),

        // Unit IX: Biotechnology (Class XII) - PILOT CHAPTER HOST
        ChapterEntity("chap_biotech_principles", subjectId, "Biotechnology: Principles and Processes", "Class XII"),
        ChapterEntity("chap_biotech_applications", subjectId, "Biotechnology and Its Applications", "Class XII"),

        // Unit X: Ecology and Environment (Class XII)
        ChapterEntity("chap_organisms_pop", subjectId, "Organisms and Populations", "Class XII"),
        ChapterEntity("chap_ecology", subjectId, "Ecology & Environment", "Class XII"),
        ChapterEntity("chap_biodiversity", subjectId, "Biodiversity and Conservation", "Class XII")
    )
}
}
