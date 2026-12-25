package com.example.data.model

import java.util.UUID
import kotlin.math.abs

/**
 * ============================================================================
 * PREPVIA AI TEACHING ENGINE — JEE PHYSICS ARCHITECTURE
 * Domain models supporting JEE Main & JEE Advanced Physics
 *
 * Implements:
 * 1. Subject Identity & Exam Scope (JEE Main 100 Marks, JEE Advanced 120 Marks)
 * 2. Physical Sub-discipline Taxonomy (Mechanics, Electrodynamics, Optics, etc.)
 * 3. Cognitive Demand & Difficulty Tiers (Conceptual -> JEE Main -> JEE Advanced -> Olympiad)
 * 4. Question Formats (Single Choice MCQ, Numerical Value, Integer Type 0-9)
 * 5. Structured Formula Intelligence & Physical Variable Representation
 * 6. Multi-Step Physical Problem Solving & Scaffolding Pathways
 * 7. Physical Mistake Taxonomy & Diagnostic Attributes
 * 8. Independent Deterministic Verification Contracts
 * ============================================================================
 */

// ----------------------------------------------------------------------------
// 1. Subject Identity & JEE Exam Scope
// ----------------------------------------------------------------------------
const val JEE_PHYSICS_SUBJECT_ID = "subj_jee_phys"
const val JEE_PHYSICS_COURSE_ID = "course_jee"
const val JEE_PHYSICS_DISPLAY_NAME = "JEE Physics"
const val JEE_MAIN_MAX_MARKS_PHYSICS = 100
const val JEE_ADVANCED_MAX_MARKS_PHYSICS = 120

enum class JeePhysicsExamScope {
    JEE_MAIN,
    JEE_ADVANCED,
    DUAL_TRACK
}

// ----------------------------------------------------------------------------
// 2. Physical Sub-disciplines (Official NTA & IIT JEE Classification)
// ----------------------------------------------------------------------------
enum class JeePhysicsSubDiscipline(val displayName: String, val classLevel: String) {
    MECHANICS("Classical & Rotational Mechanics", "Class XI"),
    PROPERTIES_OF_MATTER("Fluids & Bulk Properties", "Class XI"),
    THERMODYNAMICS_AND_KTG("Thermal Physics & Thermodynamics", "Class XI"),
    OSCILLATIONS_AND_WAVES("Oscillations, Waves & Acoustics", "Class XI"),
    ELECTRODYNAMICS("Electromagnetism & Circuits", "Class XII"),
    OPTICS("Ray & Wave Optics", "Class XII"),
    MODERN_PHYSICS("Modern Physics & Semiconductors", "Class XII");

    companion object {
        fun fromChapterId(chapterId: String): JeePhysicsSubDiscipline {
            val lower = chapterId.lowercase()
            return when {
                lower.contains("kinematics") || lower.contains("laws_motion") ||
                lower.contains("work_energy") || lower.contains("rotational") ||
                lower.contains("gravitation") || lower.contains("mechanics") -> MECHANICS

                lower.contains("fluid") || lower.contains("matter") || lower.contains("elasticity") ||
                lower.contains("surface_tension") || lower.contains("viscosity") -> PROPERTIES_OF_MATTER

                lower.contains("thermo") || lower.contains("heat") || lower.contains("calorimetry") ||
                lower.contains("ktg") || lower.contains("kinetic_theory") -> THERMODYNAMICS_AND_KTG

                lower.contains("oscillation") || lower.contains("shm") || lower.contains("waves") ||
                lower.contains("sound") || lower.contains("doppler") -> OSCILLATIONS_AND_WAVES

                lower.contains("electrostat") || lower.contains("capacit") || lower.contains("current") ||
                lower.contains("magnet") || lower.contains("emi") || lower.contains("alternating") ||
                lower.contains("induction") -> ELECTRODYNAMICS

                lower.contains("optic") || lower.contains("lens") || lower.contains("prism") ||
                lower.contains("interference") || lower.contains("diffraction") -> OPTICS

                lower.contains("atom") || lower.contains("nucle") || lower.contains("dual") ||
                lower.contains("photoelectric") || lower.contains("semiconductor") ||
                lower.contains("modern") -> MODERN_PHYSICS

                else -> MECHANICS
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 3. Cognitive Demand & Difficulty Tiers
// ----------------------------------------------------------------------------
enum class JeePhysicsDifficultyTier(val displayName: String, val cognitiveDemandLevel: Int) {
    LEVEL_1_CONCEPTUAL("Conceptual Foundation (Direct Law / Principle)", 1),
    LEVEL_2_JEE_MAIN("JEE Main Core (Standard Multi-Step & Speed)", 2),
    LEVEL_3_JEE_ADVANCED("JEE Advanced (Deep Analytical / Multi-Concept)", 3),
    LEVEL_4_OLYMPIAD("Non-Routine / Olympiad (Complex Boundary / Integration)", 4);

    companion object {
        fun fromDifficultyString(diff: String): JeePhysicsDifficultyTier {
            return when (diff.uppercase()) {
                "EASY", "SIMPLE", "LEVEL_1", "CONCEPTUAL" -> LEVEL_1_CONCEPTUAL
                "MEDIUM", "STANDARD", "LEVEL_2", "JEE_MAIN" -> LEVEL_2_JEE_MAIN
                "HARD", "ADVANCED", "LEVEL_3", "JEE_ADVANCED" -> LEVEL_3_JEE_ADVANCED
                "VERY_HARD", "OLYMPIAD", "LEVEL_4" -> LEVEL_4_OLYMPIAD
                else -> LEVEL_2_JEE_MAIN
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 4. Question Formats
// ----------------------------------------------------------------------------
enum class JeePhysicsQuestionFormat(val displayName: String) {
    SINGLE_CHOICE_MCQ("Single Correct Multiple Choice (4 Options)"),
    NUMERICAL_DECIMAL("Numerical Answer (Rounded to 2 decimal places)"),
    INTEGER_ANSWER("Non-Negative Integer Answer (0 to 9 or 0 to 9999)"),
    MULTI_CONCEPT_SYNTHESIS("Multi-Concept Synthesis Problem")
}

// ----------------------------------------------------------------------------
// 5. Structured Formula Intelligence & Physical Variable Representation
// ----------------------------------------------------------------------------
data class JeePhysicsFormulaMetadata(
    val id: String,
    val formulaName: String,
    val formulaExpression: String,
    val latexOrFormatted: String,
    val chapterId: String,
    val conceptId: String,
    val subDiscipline: JeePhysicsSubDiscipline,
    val variableDefinitions: Map<String, String>, // e.g. "v" -> "Velocity (m/s)", "m" -> "Mass (kg)"
    val siUnits: Map<String, String>,
    val domainRestrictions: List<String>,        // e.g. "v << c for classical mechanics", "T in Kelvin"
    val boundaryConditions: List<String>,
    val commonTraps: List<String>,               // e.g. "Forgetting centrifugal force in non-inertial frame"
    val examRelevance: String = "CRITICAL",
    val examPathway: JeePhysicsExamScope = JeePhysicsExamScope.DUAL_TRACK
)

// ----------------------------------------------------------------------------
// 6. Multi-Step Physical Problem Solving & Scaffolding
// ----------------------------------------------------------------------------
data class PhysicalProblemStep(
    val stepNumber: Int,
    val stepTitle: String,
    val stepDescription: String,
    val physicalEquation: String,
    val intermediateResult: String? = null,
    val checkCondition: String? = null
)

data class PhysicalLearningProblem(
    val id: String,
    val conceptId: String,
    val chapterId: String,
    val questionId: String,
    val problemTitle: String,
    val problemStatement: String,
    val targetQuantity: String,
    val givenData: Map<String, String>,
    val requiredFormulaId: String,
    val progressiveHints: List<String>,
    val steps: List<PhysicalProblemStep>,
    val correctAnswer: String,
    val acceptableTolerance: Double = 0.02,
    val format: JeePhysicsQuestionFormat = JeePhysicsQuestionFormat.SINGLE_CHOICE_MCQ,
    val commonMistakesDiagnostic: Map<String, String>,
    val examPathway: JeePhysicsExamScope = JeePhysicsExamScope.JEE_MAIN,
    val isMultiConcept: Boolean = false
)

// ----------------------------------------------------------------------------
// 7. Physics Mistake Taxonomy & Diagnostic Attributes
// ----------------------------------------------------------------------------
enum class JeePhysicsMistakeTaxonomy(val displayName: String, val defaultIntervention: String) {
    SIGN_CONVENTION_ERROR("Sign Convention / Direction Error", "Check Cartesian coordinate frame (+/- for g, displacement, and forces)"),
    VECTOR_COMPONENT_ERROR("Vector Resolution Slip", "Verify sin vs cos resolution along perpendicular axes"),
    CONSERVATION_LAW_MISAPPLICATION("Conservation Law Misapplied", "Verify isolated system condition (external force = 0 for momentum, non-conservative work = 0 for energy)"),
    FRAME_OF_REFERENCE_ERROR("Frame of Reference Confusion", "Add pseudo-force (-m*a) if analyzing in an accelerating non-inertial frame"),
    UNITS_DIMENSIONAL_SLIP("Units / Dimensional Inconsistency", "Convert all quantities to base SI units (meters, seconds, kilograms, Amperes, Kelvin)"),
    BOUNDARY_CONDITION_MISSED("Boundary Condition / Endpoint Error", "Check initial/final states, zero potential at infinity, or static equilibrium limits"),
    ENERGY_MOMENTUM_CONFUSION("Kinetic Energy vs Momentum Confusion", "Recall momentum is conserved in all collisions; kinetic energy only in elastic ones"),
    LCR_PHASOR_CONFUSION("Phasor / Phase Angle Slip in AC", "Check inductive reactance leads current while capacitive reactance lags by 90 degrees");

    companion object {
        fun diagnoseFromInput(wrongValue: String, diagnostics: Map<String, String>): Pair<JeePhysicsMistakeTaxonomy, String> {
            val matchedTrap = diagnostics.entries.firstOrNull { (k, _) ->
                val kNum = k.toDoubleOrNull()
                val wNum = wrongValue.toDoubleOrNull()
                if (kNum != null && wNum != null) {
                    abs(kNum - wNum) <= 0.05
                } else {
                    wrongValue.contains(k, ignoreCase = true)
                }
            }

            val explanation = matchedTrap?.value ?: "Physical calculation slip. Check formulas, coordinate axes, and SI units."
            val taxonomy = when {
                explanation.contains("Sign", ignoreCase = true) || explanation.contains("Direction", ignoreCase = true) -> SIGN_CONVENTION_ERROR
                explanation.contains("Vector", ignoreCase = true) || explanation.contains("Resolution", ignoreCase = true) || explanation.contains("Component", ignoreCase = true) -> VECTOR_COMPONENT_ERROR
                explanation.contains("Conservation", ignoreCase = true) || explanation.contains("Momentum", ignoreCase = true) -> CONSERVATION_LAW_MISAPPLICATION
                explanation.contains("Frame", ignoreCase = true) || explanation.contains("Pseudo", ignoreCase = true) -> FRAME_OF_REFERENCE_ERROR
                explanation.contains("Unit", ignoreCase = true) || explanation.contains("Dimension", ignoreCase = true) -> UNITS_DIMENSIONAL_SLIP
                explanation.contains("Phasor", ignoreCase = true) || explanation.contains("Phase", ignoreCase = true) -> LCR_PHASOR_CONFUSION
                explanation.contains("Energy", ignoreCase = true) -> ENERGY_MOMENTUM_CONFUSION
                else -> BOUNDARY_CONDITION_MISSED
            }
            return Pair(taxonomy, explanation)
        }
    }
}

// ----------------------------------------------------------------------------
// 8. Independent Verification Contract
// ----------------------------------------------------------------------------
data class PhysicalEvaluationResult(
    val isCorrect: Boolean,
    val studentValue: String,
    val expectedValue: String,
    val numericalMatchVerified: Boolean,
    val dimensionalConsistencyVerified: Boolean,
    val detectedMistakeType: String?,
    val diagnosticFeedback: String,
    val remedialStep: PhysicalProblemStep?
)

// ----------------------------------------------------------------------------
// 9. JEE Physics Concept Metadata Contract (18-point PRD compliance)
// ----------------------------------------------------------------------------
data class JeePhysicsConceptMetadata(
    val conceptId: String,
    val chapterId: String,
    val conceptName: String,
    val learningObjective: String,
    val prerequisites: List<String>,
    val subDiscipline: JeePhysicsSubDiscipline,
    val examTrack: JeePhysicsExamScope,
    val primarySkillType: String,
    val expectedSolvingTimeSeconds: Int = 180, // 3 mins for JEE Main, 4-5 mins for JEE Adv
    val officialNtaTopicRef: String,
    val officialJeeAdvancedRef: String,
    val isVerified: Boolean = true,
    val verificationMechanism: String = "Deterministic Physics Computational Engine"
)
