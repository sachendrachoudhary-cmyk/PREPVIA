package com.example.data.seed

import com.example.data.model.*
import java.util.UUID

/**
 * ============================================================================
 * AI TEACHING ENGINE — PHASE 5A
 * PHYSICS CURRICULUM ARCHITECTURE & STRUCTURAL FOUNDATION
 *
 * Provides the formal architectural baseline for NEET Physics:
 * - 19 NCERT Units across Class XI & Class XII
 * - 21 Structural Placeholder Chapters (chap_phys_*)
 * - Structural Concepts with Skill Types, Metadata & Formulas (c_phys_*)
 * - Formula Intelligence & Physical Variable Representation
 * - DAG Concept Dependency Graph
 * - Official NCERT Curriculum Source Evidence & Auditable Provenance
 * - Structural Numerical Problem Specifications
 * - Visual & Graph Diagram Specifications
 * ============================================================================
 */
object PhysicsCurriculumFoundation {

    // ------------------------------------------------------------------------
    // Subject Identity (Section 3)
    // ------------------------------------------------------------------------
    val SUBJECT_PHYSICS = SubjectEntity(
        id = PHYSICS_SUBJECT_ID,
        courseId = PHYSICS_COURSE_ID,
        name = PHYSICS_DISPLAY_NAME
    )

    // ------------------------------------------------------------------------
    // Official NCERT Units for NEET Physics (Section 5)
    // ------------------------------------------------------------------------
    val PHYSICS_UNITS = listOf(
        // Class XI Units
        CurriculumUnit("Unit I", "Physical World & Measurement", "Class XI", 1),
        CurriculumUnit("Unit II", "Kinematics", "Class XI", 1),
        CurriculumUnit("Unit III", "Laws of Motion", "Class XI", 1),
        CurriculumUnit("Unit IV", "Work, Energy and Power", "Class XI", 1),
        CurriculumUnit("Unit V", "Motion of System of Particles & Rigid Body", "Class XI", 1),
        CurriculumUnit("Unit VI", "Gravitation", "Class XI", 1),
        CurriculumUnit("Unit VII", "Properties of Bulk Matter", "Class XI", 1),
        CurriculumUnit("Unit VIII", "Thermodynamics", "Class XI", 1),
        CurriculumUnit("Unit IX", "Behaviour of Perfect Gas & Kinetic Theory", "Class XI", 1),
        CurriculumUnit("Unit X", "Oscillations and Waves", "Class XI", 2),

        // Class XII Units
        CurriculumUnit("Unit XI", "Electrostatics", "Class XII", 1),
        CurriculumUnit("Unit XII", "Current Electricity", "Class XII", 1),
        CurriculumUnit("Unit XIII", "Magnetic Effects of Current & Magnetism", "Class XII", 1),
        CurriculumUnit("Unit XIV", "Electromagnetic Induction & Alternating Currents", "Class XII", 2),
        CurriculumUnit("Unit XV", "Electromagnetic Waves", "Class XII", 1),
        CurriculumUnit("Unit XVI", "Optics", "Class XII", 1),
        CurriculumUnit("Unit XVII", "Dual Nature of Radiation & Matter", "Class XII", 1),
        CurriculumUnit("Unit XVIII", "Atoms and Nuclei", "Class XII", 1),
        CurriculumUnit("Unit XIX", "Electronic Devices", "Class XII", 1)
    )

    // ------------------------------------------------------------------------
    // 21 Major Structural Chapters (Section 6)
    // ------------------------------------------------------------------------
    val ALL_PHYSICS_CHAPTERS: List<ChapterEntity> = listOf(
        // Class XI (11 Chapters)
        ChapterEntity(
            id = "chap_phys_units_measurements",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "Units and Measurements",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = "chap_phys_kinematics",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "Kinematics",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = "chap_phys_laws_of_motion",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "Laws of Motion",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = "chap_phys_work_energy_power",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "Work, Energy and Power",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = "chap_phys_rotational_motion",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "System of Particles and Rotational Motion",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = "chap_phys_gravitation",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "Gravitation",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = "chap_phys_properties_of_bulk_matter",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "Properties of Bulk Matter",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = "chap_phys_thermodynamics",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "Thermodynamics",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = "chap_phys_kinetic_theory",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "Kinetic Theory",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = "chap_phys_oscillations",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "Oscillations",
            levelLabel = "Class XI"
        ),
        ChapterEntity(
            id = "chap_phys_waves",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "Waves",
            levelLabel = "Class XI"
        ),

        // Class XII (10 Chapters)
        ChapterEntity(
            id = "chap_phys_electrostatics",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "Electrostatics",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = "chap_phys_current_electricity",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "Current Electricity",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = "chap_phys_magnetic_effects_magnetism",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "Magnetic Effects of Current and Magnetism",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = "chap_phys_electromagnetic_induction",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "Electromagnetic Induction",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = "chap_phys_alternating_current",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "Alternating Current",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = "chap_phys_electromagnetic_waves",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "Electromagnetic Waves",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = "chap_phys_optics",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "Optics",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = "chap_phys_dual_nature_matter_radiation",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "Dual Nature of Matter and Radiation",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = "chap_phys_atoms_nuclei",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "Atoms and Nuclei",
            levelLabel = "Class XII"
        ),
        ChapterEntity(
            id = "chap_phys_electronic_devices",
            subjectId = PHYSICS_SUBJECT_ID,
            name = "Electronic Devices",
            levelLabel = "Class XII"
        )
    )

    // ------------------------------------------------------------------------
    // Structural Concepts (Section 8)
    // ------------------------------------------------------------------------
    val STRUCTURAL_CONCEPTS: List<ConceptEntity> = listOf(
        // Chapter 1: Units and Measurements
        ConceptEntity(
            id = "c_phys_si_units",
            chapterId = "chap_phys_units_measurements",
            name = "SI Base Units & Derived Quantities",
            slug = "si-base-units-derived-quantities",
            difficulty = "Easy",
            prerequisites = emptyList(),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_dimensional_analysis",
            chapterId = "chap_phys_units_measurements",
            name = "Dimensional Analysis & Applications",
            slug = "dimensional-analysis-applications",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_si_units"),
            orderIndex = 2
        ),

        // Chapter 2: Kinematics
        ConceptEntity(
            id = "c_phys_vectors",
            chapterId = "chap_phys_kinematics",
            name = "Vectors: Addition, Resolution & Dot/Cross Products",
            slug = "vectors-resolution-products",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_dimensional_analysis"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_motion_1d",
            chapterId = "chap_phys_kinematics",
            name = "Rectilinear Motion & Kinematic Equations",
            slug = "rectilinear-motion-kinematic-equations",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_vectors"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_phys_projectile_motion",
            chapterId = "chap_phys_kinematics",
            name = "Projectile Motion in 2D",
            slug = "projectile-motion-2d",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_motion_1d"),
            orderIndex = 3
        ),

        // Chapter 3: Laws of Motion
        ConceptEntity(
            id = "c_phys_newton_laws",
            chapterId = "chap_phys_laws_of_motion",
            name = "Newton's Laws of Motion & Free Body Diagrams",
            slug = "newtons-laws-free-body-diagrams",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_vectors", "c_phys_motion_1d"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_friction",
            chapterId = "chap_phys_laws_of_motion",
            name = "Static & Kinetic Friction",
            slug = "static-kinetic-friction",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_newton_laws"),
            orderIndex = 2
        ),

        // Chapter 4: Work, Energy and Power
        ConceptEntity(
            id = "c_phys_work_energy_theorem",
            chapterId = "chap_phys_work_energy_power",
            name = "Work-Energy Theorem & Conservative Forces",
            slug = "work-energy-theorem-conservative-forces",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_newton_laws"),
            orderIndex = 1
        ),

        // Chapter 5: Rotational Motion
        ConceptEntity(
            id = "c_phys_rotational_motion_torque",
            chapterId = "chap_phys_rotational_motion",
            name = "Torque, Moment of Inertia & Angular Momentum",
            slug = "torque-moment-inertia-angular-momentum",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_work_energy_theorem"),
            orderIndex = 1
        ),

        // Chapter 6: Gravitation
        ConceptEntity(
            id = "c_phys_gravitation_newton",
            chapterId = "chap_phys_gravitation",
            name = "Universal Law of Gravitation & Gravitational Potential",
            slug = "universal-law-gravitation-potential",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_newton_laws"),
            orderIndex = 1
        ),

        // Chapter 7: Properties of Bulk Matter
        ConceptEntity(
            id = "c_phys_fluid_mechanics",
            chapterId = "chap_phys_properties_of_bulk_matter",
            name = "Fluid Pressure, Pascal's Principle & Bernoulli's Theorem",
            slug = "fluid-pressure-bernoulli-theorem",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_newton_laws"),
            orderIndex = 1
        ),

        // Chapter 8: Thermodynamics
        ConceptEntity(
            id = "c_phys_first_law_thermo",
            chapterId = "chap_phys_thermodynamics",
            name = "First Law of Thermodynamics & Heat Engines",
            slug = "first-law-thermodynamics-heat-engines",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_work_energy_theorem"),
            orderIndex = 1
        ),

        // Chapter 9: Kinetic Theory
        ConceptEntity(
            id = "c_phys_kinetic_gas_theory",
            chapterId = "chap_phys_kinetic_theory",
            name = "Kinetic Theory of Gases & Degrees of Freedom",
            slug = "kinetic-theory-gases-degrees-freedom",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_first_law_thermo"),
            orderIndex = 1
        ),

        // Chapter 10: Oscillations
        ConceptEntity(
            id = "c_phys_simple_harmonic_motion",
            chapterId = "chap_phys_oscillations",
            name = "Simple Harmonic Motion (SHM) & Energy in SHM",
            slug = "simple-harmonic-motion-energy",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_newton_laws", "c_phys_work_energy_theorem"),
            orderIndex = 1
        ),

        // Chapter 11: Waves
        ConceptEntity(
            id = "c_phys_wave_motion",
            chapterId = "chap_phys_waves",
            name = "Transverse & Longitudinal Waves, Doppler Effect",
            slug = "transverse-longitudinal-waves-doppler",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_simple_harmonic_motion"),
            orderIndex = 1
        ),

        // Chapter 12: Electrostatics
        ConceptEntity(
            id = "c_phys_coulomb_law_field",
            chapterId = "chap_phys_electrostatics",
            name = "Coulomb's Law, Electric Field & Gauss's Law",
            slug = "coulombs-law-electric-field-gauss",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_vectors"),
            orderIndex = 1
        ),

        // Chapter 13: Current Electricity
        ConceptEntity(
            id = "c_phys_ohm_kirchhoff",
            chapterId = "chap_phys_current_electricity",
            name = "Ohm's Law, Kirchhoff's Circuit Rules & Wheatstone Bridge",
            slug = "ohms-law-kirchhoff-rules-wheatstone",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_coulomb_law_field"),
            orderIndex = 1
        ),

        // Chapter 14: Magnetic Effects of Current
        ConceptEntity(
            id = "c_phys_biot_savart_lorentz",
            chapterId = "chap_phys_magnetic_effects_magnetism",
            name = "Biot-Savart Law, Ampere's Law & Lorentz Force",
            slug = "biot-savart-ampere-lorentz-force",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_current_electricity"),
            orderIndex = 1
        ),

        // Chapter 15: Electromagnetic Induction
        ConceptEntity(
            id = "c_phys_faraday_lenz_emi",
            chapterId = "chap_phys_electromagnetic_induction",
            name = "Faraday's Laws of Induction & Lenz's Law",
            slug = "faradays-laws-lenzs-law-induction",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_biot_savart_lorentz"),
            orderIndex = 1
        ),

        // Chapter 16: Alternating Current
        ConceptEntity(
            id = "c_phys_ac_lcr_circuits",
            chapterId = "chap_phys_alternating_current",
            name = "AC Voltage across LCR Series Circuits & Resonance",
            slug = "ac-voltage-lcr-circuits-resonance",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_faraday_lenz_emi"),
            orderIndex = 1
        ),

        // Chapter 17: Electromagnetic Waves
        ConceptEntity(
            id = "c_phys_em_spectrum",
            chapterId = "chap_phys_electromagnetic_waves",
            name = "Electromagnetic Wave Characteristics & EM Spectrum",
            slug = "electromagnetic-waves-characteristics-spectrum",
            difficulty = "Easy",
            prerequisites = listOf("c_phys_faraday_lenz_emi"),
            orderIndex = 1
        ),

        // Chapter 18: Optics
        ConceptEntity(
            id = "c_phys_geometric_wave_optics",
            chapterId = "chap_phys_optics",
            name = "Ray Optics, Refraction through Lenses & Interference (YDSE)",
            slug = "ray-optics-refraction-lenses-interference-ydse",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_wave_motion"),
            orderIndex = 1
        ),

        // Chapter 19: Dual Nature of Matter
        ConceptEntity(
            id = "c_phys_photoelectric_effect",
            chapterId = "chap_phys_dual_nature_matter_radiation",
            name = "Photoelectric Effect & de Broglie Wavelength",
            slug = "photoelectric-effect-de-broglie-wavelength",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_em_spectrum"),
            orderIndex = 1
        ),

        // Chapter 20: Atoms and Nuclei
        ConceptEntity(
            id = "c_phys_bohr_radioactivity",
            chapterId = "chap_phys_atoms_nuclei",
            name = "Bohr's Model of Hydrogen Atom & Nuclear Binding Energy",
            slug = "bohrs-model-nuclear-binding-energy",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_photoelectric_effect"),
            orderIndex = 1
        ),

        // Chapter 21: Electronic Devices
        ConceptEntity(
            id = "c_phys_semiconductors_diodes",
            chapterId = "chap_phys_electronic_devices",
            name = "Semiconductor P-N Junction Diode & Logic Gates",
            slug = "semiconductor-pn-junction-diode-logic-gates",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_current_electricity"),
            orderIndex = 1
        )
    )

    // ------------------------------------------------------------------------
    // Concept Dependency Graph (DAG) (Section 9)
    // ------------------------------------------------------------------------
    val STRUCTURAL_DEPENDENCIES: List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_si_units",
            toConceptId = "c_phys_dimensional_analysis",
            relationType = "PREREQUISITE",
            note = "Understanding SI units is required for dimensional formulas"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_dimensional_analysis",
            toConceptId = "c_phys_vectors",
            relationType = "PREREQUISITE",
            note = "Vector quantities require unit and dimensional awareness"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_vectors",
            toConceptId = "c_phys_motion_1d",
            relationType = "PREREQUISITE",
            note = "Velocity and displacement are vector representations"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_motion_1d",
            toConceptId = "c_phys_newton_laws",
            relationType = "PREREQUISITE",
            note = "Acceleration from kinematics is used in Newton's second law"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_newton_laws",
            toConceptId = "c_phys_work_energy_theorem",
            relationType = "PREREQUISITE",
            note = "Force and acceleration integrate directly into work and energy"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_work_energy_theorem",
            toConceptId = "c_phys_rotational_motion_torque",
            relationType = "PREREQUISITE",
            note = "Linear work and energy translate into rotational kinetic energy"
        )
    )

    // ------------------------------------------------------------------------
    // Structured Formula Intelligence Exemplars (Sections 10, 11)
    // ------------------------------------------------------------------------
    val STRUCTURAL_FORMULAS: List<PhysicsFormulaEntity> = listOf(
        PhysicsFormulaEntity(
            formulaId = "form_phys_newton_second_law",
            conceptId = "c_phys_newton_laws",
            name = "Newton's Second Law of Motion",
            expression = "F = m * a",
            latexExpression = "\\vec{F} = m\\vec{a} = \\frac{d\\vec{p}}{dt}",
            variables = listOf(
                FormulaVariable("F", "Net Force", "Force", "N", "[M L T^-2]", "Vector sum of all external forces acting on mass"),
                FormulaVariable("m", "Inertial Mass", "Mass", "kg", "[M]", "Constant mass of the body in non-relativistic regime"),
                FormulaVariable("a", "Acceleration", "Acceleration", "m/s^2", "[L T^-2]", "Linear acceleration produced")
            ),
            units = mapOf("F" to "N", "m" to "kg", "a" to "m/s^2"),
            conditions = listOf("Inertial reference frame", "Constant mass (non-relativistic)", "Net external force"),
            description = "Fundamental equation of classical mechanics connecting net force to acceleration",
            sourceEvidence = "NCERT Physics Class XI, Chapter 5 (Laws of Motion), Section 5.4"
        ),
        PhysicsFormulaEntity(
            formulaId = "form_phys_work_energy",
            conceptId = "c_phys_work_energy_theorem",
            name = "Work-Energy Theorem",
            expression = "W_net = Delta K = 0.5 * m * (v^2 - u^2)",
            latexExpression = "W_{\\text{net}} = \\Delta K = \\frac{1}{2}m(v^2 - u^2)",
            variables = listOf(
                FormulaVariable("W_net", "Net Work", "Work", "J", "[M L^2 T^-2]", "Total work done by all forces (conservative + non-conservative)"),
                FormulaVariable("m", "Mass", "Mass", "kg", "[M]", "Mass of the particle"),
                FormulaVariable("v", "Final Speed", "Velocity", "m/s", "[L T^-1]", "Speed at end of displacement"),
                FormulaVariable("u", "Initial Speed", "Velocity", "m/s", "[L T^-1]", "Speed at start of displacement")
            ),
            units = mapOf("W_net" to "J", "m" to "kg", "v" to "m/s", "u" to "m/s"),
            conditions = listOf("Valid for both constant and variable forces", "Inertial frame"),
            description = "Equates net mechanical work done to change in kinetic energy",
            sourceEvidence = "NCERT Physics Class XI, Chapter 6 (Work, Energy and Power), Section 6.2"
        ),
        PhysicsFormulaEntity(
            formulaId = "form_phys_coulomb_law",
            conceptId = "c_phys_coulomb_law_field",
            name = "Coulomb's Law of Electrostatics",
            expression = "F = (1 / (4 * pi * epsilon_0)) * (|q1 * q2| / r^2)",
            latexExpression = "F = \\frac{1}{4\\pi\\varepsilon_0}\\frac{|q_1 q_2|}{r^2}",
            variables = listOf(
                FormulaVariable("F", "Electrostatic Force", "Force", "N", "[M L T^-2]", "Magnitude of electrostatic force between point charges"),
                FormulaVariable("q1", "Charge 1", "Electric Charge", "C", "[I T]", "Magnitude of first point charge"),
                FormulaVariable("q2", "Charge 2", "Electric Charge", "C", "[I T]", "Magnitude of second point charge"),
                FormulaVariable("r", "Distance", "Length", "m", "[L]", "Separation distance between charges"),
                FormulaVariable("epsilon_0", "Permittivity of Free Space", "Permittivity", "C^2/(N m^2)", "[M^-1 L^-3 T^4 I^2]", "8.854e-12 C^2/(N m^2)")
            ),
            units = mapOf("F" to "N", "q1" to "C", "q2" to "C", "r" to "m"),
            conditions = listOf("Stationary point charges", "Vacuum / free space medium", "Inverse square law regime"),
            description = "Quantifies mutual electrostatic attraction or repulsion between stationary point charges",
            sourceEvidence = "NCERT Physics Class XII, Chapter 1 (Electric Charges and Fields), Section 1.6"
        )
    )

    // ------------------------------------------------------------------------
    // NCERT Source Evidence Provenance (Section 7, 33)
    // ------------------------------------------------------------------------
    val STRUCTURAL_EVIDENCE: List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            evidenceId = "evi_phys_ncert_xi_ch1",
            conceptId = "c_phys_si_units",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XI",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 2: Units and Measurements",
            section = "2.2 The International System of Units",
            page = "Pages 16-19",
            sourceReference = "NCERT Physics Class XI, Ch 2, Sec 2.2",
            sourceLocation = "Table 2.1: SI Base Quantities and Units",
            evidenceText = "The base units in SI are metre (m), kilogram (kg), second (s), ampere (A), kelvin (K), mole (mol), and candela (cd).",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "National Curriculum Committee"
        ),
        SourceEvidenceEntity(
            evidenceId = "evi_phys_ncert_xi_ch5",
            conceptId = "c_phys_newton_laws",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XI",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 5: Laws of Motion",
            section = "5.4 Second Law of Motion",
            page = "Pages 93-96",
            sourceReference = "NCERT Physics Class XI, Ch 5, Sec 5.4",
            sourceLocation = "Equation 5.4: F = ma",
            evidenceText = "The rate of change of momentum of a body is directly proportional to the applied force and takes place in the direction in which the force acts.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "National Curriculum Committee"
        )
    )

    // ------------------------------------------------------------------------
    // Structural Numerical Problem Contracts (Sections 14, 15, 16, 17, 18, 19)
    // ------------------------------------------------------------------------
    val STRUCTURAL_NUMERICAL_SPECS: List<NumericalQuestionMetadata> = listOf(
        NumericalQuestionMetadata(
            questionId = "q_phys_num_spec_01",
            conceptId = "c_phys_newton_laws",
            chapterId = "chap_phys_laws_of_motion",
            subjectId = PHYSICS_SUBJECT_ID,
            problemStatement = "A constant force acts on a body of mass 5.0 kg for a duration of 2.0 s. It increases the speed from 3.0 m/s to 7.0 m/s. Find the magnitude of the force.",
            givenValues = mapOf("mass" to "5.0 kg", "time" to "2.0 s", "initial_velocity" to "3.0 m/s", "final_velocity" to "7.0 m/s"),
            requiredQuantity = "Force",
            expectedUnit = "N",
            correctValue = 10.0,
            toleranceConfig = ToleranceConfig(ToleranceType.RELATIVE_PERCENT, allowedPercent = 1.0),
            answerType = NumericalAnswerType.DECIMAL,
            solutionSteps = listOf(
                StructuredSolutionStep(
                    stepNumber = 1,
                    stepTitle = "Calculate Acceleration",
                    explanation = "Use the first kinematic equation: a = (v - u) / t",
                    formulaReference = "v = u + a * t",
                    substitution = "a = (7.0 - 3.0) / 2.0",
                    calculation = "4.0 / 2.0 = 2.0",
                    result = "2.0",
                    unit = "m/s^2",
                    conceptReference = "c_phys_motion_1d"
                ),
                StructuredSolutionStep(
                    stepNumber = 2,
                    stepTitle = "Calculate Net Force",
                    explanation = "Apply Newton's Second Law: F = m * a",
                    formulaReference = "F = m * a",
                    substitution = "F = 5.0 * 2.0",
                    calculation = "5.0 * 2.0 = 10.0",
                    result = "10.0",
                    unit = "N",
                    conceptReference = "c_phys_newton_laws"
                )
            ),
            formulaReferences = listOf("form_phys_newton_second_law"),
            difficulty = "Standard"
        )
    )

    // ------------------------------------------------------------------------
    // Structural Visual & Graph Specifications (Sections 21, 22)
    // ------------------------------------------------------------------------
    val STRUCTURAL_VISUAL_SPECS: List<PhysicsVisualSpecification> = listOf(
        PhysicsVisualSpecification(
            visualId = "vis_phys_fbd_block_incline",
            conceptId = "c_phys_newton_laws",
            type = PhysicsVisualType.FREE_BODY_DIAGRAM,
            title = "Free Body Diagram: Block on Rough Inclined Plane",
            description = "Resolution of forces acting on a block of mass m on an incline of angle θ",
            elements = listOf("Inclined Plane", "Block (mass m)", "Gravity vector (mg downwards)", "Normal reaction (N perpendicular to incline)", "Friction force (f_s up incline)"),
            labels = listOf("mg sin θ", "mg cos θ", "N", "f_s", "θ"),
            relationships = mapOf("N" to "mg cos θ", "f_max" to "μ N"),
            sourceEvidence = "NCERT Physics Class XI, Figure 5.12"
        ),
        PhysicsVisualSpecification(
            visualId = "vis_phys_kinematic_vt_graph",
            conceptId = "c_phys_motion_1d",
            type = PhysicsVisualType.MOTION_GRAPH,
            title = "Velocity-Time Graph for Uniformly Accelerated Motion",
            description = "Linear v-t graph where slope represents acceleration and area under curve gives displacement",
            elements = listOf("X-axis: Time (s)", "Y-axis: Velocity (m/s)", "Straight line with slope a", "Trapezoidal area under line"),
            labels = listOf("Slope = dv/dt = a", "Area = Integral v dt = Displacement s"),
            relationships = mapOf("Slope" to "Acceleration", "Area" to "Displacement"),
            sourceEvidence = "NCERT Physics Class XI, Figure 3.5"
        )
    )

    // ------------------------------------------------------------------------
    // Validation Routines (Section 38)
    // ------------------------------------------------------------------------
    fun validateCurriculumHierarchy(): Boolean {
        val chapterIds = ALL_PHYSICS_CHAPTERS.map { it.id }.toSet()
        // Every chapter belongs to Physics subject
        val allValidSubject = ALL_PHYSICS_CHAPTERS.all { it.subjectId == PHYSICS_SUBJECT_ID }
        // Every concept belongs to an existing chapter
        val allValidChapters = STRUCTURAL_CONCEPTS.all { chapterIds.contains(it.chapterId) }
        return allValidSubject && allValidChapters
    }

    fun validateNoOrphans(): Boolean {
        val chapterIds = ALL_PHYSICS_CHAPTERS.map { it.id }.toSet()
        return STRUCTURAL_CONCEPTS.none { !chapterIds.contains(it.chapterId) }
    }

    fun validateUniqueIds(): Boolean {
        val chapterIds = ALL_PHYSICS_CHAPTERS.map { it.id }
        val conceptIds = STRUCTURAL_CONCEPTS.map { it.id }
        return chapterIds.size == chapterIds.toSet().size && conceptIds.size == conceptIds.toSet().size
    }

    fun validateDagDependencies(): Boolean {
        val conceptIds = STRUCTURAL_CONCEPTS.map { it.id }.toSet()
        return STRUCTURAL_DEPENDENCIES.all {
            conceptIds.contains(it.fromConceptId) && conceptIds.contains(it.toConceptId)
        }
    }
}
