package com.example.data.model

import java.util.UUID
import kotlin.math.abs

/**
 * ============================================================================
 * PREPVIA AI TEACHING ENGINE — JEE CHEMISTRY ARCHITECTURE
 * Domain models supporting JEE Main & JEE Advanced Chemistry
 *
 * Implements:
 * 1. Subject Identity & Exam Scope (JEE Main 100 Marks, JEE Advanced 120 Marks)
 * 2. Chemical Sub-discipline Taxonomy (Physical, Inorganic, Organic)
 * 3. Cognitive Demand & Difficulty Tiers (Conceptual -> JEE Main -> JEE Advanced -> Synthesis)
 * 4. Question Formats (Single Choice MCQ, Numerical Value, Integer Type 0-9, Reaction Map)
 * 5. Structured Formula Intelligence & Stoichiometric/Thermodynamic Representation
 * 6. Multi-Step Chemical Problem Solving & Scaffolding Pathways
 * 7. Chemical Mistake Taxonomy & Diagnostic Attributes
 * 8. Independent Deterministic Verification Contracts
 * ============================================================================
 */

// ----------------------------------------------------------------------------
// 1. Subject Identity & JEE Exam Scope
// ----------------------------------------------------------------------------
const val JEE_CHEMISTRY_SUBJECT_ID = "subj_jee_chem"
const val JEE_CHEMISTRY_COURSE_ID = "course_jee"
const val JEE_CHEMISTRY_DISPLAY_NAME = "JEE Chemistry"
const val JEE_MAIN_MAX_MARKS_CHEMISTRY = 100
const val JEE_ADVANCED_MAX_MARKS_CHEMISTRY = 120

enum class JeeChemistryExamScope {
    JEE_MAIN,
    JEE_ADVANCED,
    DUAL_TRACK
}

// ----------------------------------------------------------------------------
// 2. Chemical Sub-disciplines (Physical, Inorganic, Organic)
// ----------------------------------------------------------------------------
enum class JeeChemistrySubDiscipline(val displayName: String, val focusArea: String) {
    PHYSICAL_CHEMISTRY("Physical Chemistry", "Thermodynamics, Equilibrium, Electrochemistry, Kinetics & Solutions"),
    INORGANIC_CHEMISTRY("Inorganic Chemistry", "Periodic Trends, Chemical Bonding, Coordination & d/f-Block"),
    ORGANIC_CHEMISTRY("Organic Chemistry", "Reaction Mechanisms, Stereochemistry, Functional Groups & Biomolecules");

    companion object {
        fun fromChapterId(chapterId: String): JeeChemistrySubDiscipline {
            val lower = chapterId.lowercase()
            return when {
                lower.contains("physical") || lower.contains("thermo") || lower.contains("equilibrium") ||
                lower.contains("electrochem") || lower.contains("kinetics") || lower.contains("solutions") ||
                lower.contains("stoichiometry") || lower.contains("atomic_structure") || lower.contains("states_matter") -> PHYSICAL_CHEMISTRY

                lower.contains("inorganic") || lower.contains("periodic") || lower.contains("bonding") ||
                lower.contains("coordination") || lower.contains("d_block") || lower.contains("f_block") ||
                lower.contains("p_block") || lower.contains("metallurgy") -> INORGANIC_CHEMISTRY

                lower.contains("organic") || lower.contains("hydrocarbon") || lower.contains("haloalkane") ||
                lower.contains("oxygen") || lower.contains("nitrogen") || lower.contains("biomolecule") ||
                lower.contains("goc") || lower.contains("mechanism") -> ORGANIC_CHEMISTRY

                else -> PHYSICAL_CHEMISTRY
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 3. Cognitive Demand & Difficulty Tiers
// ----------------------------------------------------------------------------
enum class JeeChemistryDifficultyTier(val displayName: String, val cognitiveDemandLevel: Int) {
    LEVEL_1_CONCEPTUAL("Conceptual Foundation (NCERT Facts & Definitions)", 1),
    LEVEL_2_JEE_MAIN("JEE Main Core (Standard Multi-Step & Direct Calculation)", 2),
    LEVEL_3_JEE_ADVANCED("JEE Advanced (Multi-Concept / Reaction Mechanisms & Calculations)", 3),
    LEVEL_4_SYNTHESIS("Non-Routine Synthesis (Complex Reaction Pathways & Non-Ideal States)", 4);

    companion object {
        fun fromDifficultyString(diff: String): JeeChemistryDifficultyTier {
            return when (diff.uppercase()) {
                "EASY", "SIMPLE", "LEVEL_1", "CONCEPTUAL" -> LEVEL_1_CONCEPTUAL
                "MEDIUM", "STANDARD", "LEVEL_2", "JEE_MAIN" -> LEVEL_2_JEE_MAIN
                "HARD", "ADVANCED", "LEVEL_3", "JEE_ADVANCED" -> LEVEL_3_JEE_ADVANCED
                "VERY_HARD", "SYNTHESIS", "LEVEL_4" -> LEVEL_4_SYNTHESIS
                else -> LEVEL_2_JEE_MAIN
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 4. Question Formats
// ----------------------------------------------------------------------------
enum class JeeChemistryQuestionFormat(val displayName: String) {
    SINGLE_CHOICE_MCQ("Single Correct Multiple Choice (4 Options)"),
    NUMERICAL_DECIMAL("Numerical Answer (Rounded to 2 decimal places)"),
    INTEGER_ANSWER("Non-Negative Integer Answer (0 to 9 or 0 to 9999)"),
    REACTION_MECHANISM_MAP("Reaction Pathway / Mechanism Step Problem")
}

// ----------------------------------------------------------------------------
// 5. Structured Formula Intelligence & Chemical Representation
// ----------------------------------------------------------------------------
data class JeeChemistryFormulaMetadata(
    val id: String,
    val formulaName: String,
    val formulaExpression: String,
    val latexOrFormatted: String,
    val chapterId: String,
    val conceptId: String,
    val subDiscipline: JeeChemistrySubDiscipline,
    val variableDefinitions: Map<String, String>, // e.g. "E_cell" -> "Cell Potential (V)", "n" -> "Moles of electrons transferred"
    val standardUnits: Map<String, String>,
    val domainRestrictions: List<String>,        // e.g. "T in Kelvin", "Dilute solutions (C < 0.1 M)"
    val boundaryConditions: List<String>,
    val commonTraps: List<String>,               // e.g. "Using ln instead of 2.303 log", "Confusing n in Nernst with stoich coefficients"
    val examRelevance: String = "CRITICAL",
    val examPathway: JeeChemistryExamScope = JeeChemistryExamScope.DUAL_TRACK
)

// ----------------------------------------------------------------------------
// 6. Multi-Step Chemical Problem Solving & Scaffolding
// ----------------------------------------------------------------------------
data class ChemicalProblemStep(
    val stepNumber: Int,
    val stepTitle: String,
    val stepDescription: String,
    val chemicalEquation: String,
    val intermediateResult: String? = null,
    val checkCondition: String? = null
)

data class ChemicalLearningProblem(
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
    val steps: List<ChemicalProblemStep>,
    val correctAnswer: String,
    val acceptableTolerance: Double = 0.02,
    val format: JeeChemistryQuestionFormat = JeeChemistryQuestionFormat.SINGLE_CHOICE_MCQ,
    val commonMistakesDiagnostic: Map<String, String>,
    val examPathway: JeeChemistryExamScope = JeeChemistryExamScope.JEE_MAIN,
    val isMultiConcept: Boolean = false
)

// ----------------------------------------------------------------------------
// 7. Chemistry Mistake Taxonomy & Diagnostic Attributes
// ----------------------------------------------------------------------------
enum class JeeChemistryMistakeTaxonomy(val displayName: String, val defaultIntervention: String) {
    STOICHIOMETRIC_RATIO_ERROR("Stoichiometric Mole Ratio Slip", "Balance the chemical equation and verify mole-to-mole ratios of reactants"),
    OXIDATION_NUMBER_CONFUSION("Oxidation State Miscalculation", "Trace formal oxidation states and electrons gained/lost per atom"),
    EQUILIBRIUM_EXPRESSION_ERROR("Equilibrium Law / Quotient Slip", "Pure solids and liquids have activity = 1; check powers equal stoichiometric coefficients"),
    REGIOSELECTIVITY_ERROR("Regioselectivity Error (Markovnikov / Saytzeff)", "Electrophiles attack to form the more stable carbocation intermediate"),
    STEREOCHEMICAL_INVERSION_ERROR("Stereochemical Confusion (Inversion vs Retention)", "SN2 proceeds with Walden inversion (backside attack); SN1 gives racemization"),
    ELECTRON_COUNT_RULE_VIOLATION("Octet / 18-Electron Rule Violation", "Verify valence electron counts and coordinate covalent bond donor pairs"),
    TEMPERATURE_DEPENDENCE_ERROR("Temperature / Endothermic Shift Slip", "Le Chatelier: Endothermic reactions absorb heat (K increases with T); Exothermic K decreases with T"),
    SOLUBILITY_PRODUCT_ION_POWER_ERROR("Solubility Product Ksp Stoichiometry Error", "For salt AxBy, Ksp = [A^(y+)]^x [B^(x-)]^y = (x^x y^y) s^(x+y)");

    companion object {
        fun diagnoseFromInput(wrongValue: String, diagnostics: Map<String, String>): Pair<JeeChemistryMistakeTaxonomy, String> {
            val matchedTrap = diagnostics.entries.firstOrNull { (k, _) ->
                val kNum = k.toDoubleOrNull()
                val wNum = wrongValue.toDoubleOrNull()
                if (kNum != null && wNum != null) {
                    abs(kNum - wNum) <= 0.05
                } else {
                    wrongValue.contains(k, ignoreCase = true)
                }
            }

            val explanation = matchedTrap?.value ?: "Chemical calculation slip. Verify mole balances, temperature units, and reaction mechanisms."
            val taxonomy = when {
                explanation.contains("Stoich", ignoreCase = true) || explanation.contains("Mole", ignoreCase = true) -> STOICHIOMETRIC_RATIO_ERROR
                explanation.contains("Oxidat", ignoreCase = true) || explanation.contains("Electron", ignoreCase = true) -> OXIDATION_NUMBER_CONFUSION
                explanation.contains("Equilibrium", ignoreCase = true) || explanation.contains("Quotient", ignoreCase = true) -> EQUILIBRIUM_EXPRESSION_ERROR
                explanation.contains("Regio", ignoreCase = true) || explanation.contains("Markovnikov", ignoreCase = true) || explanation.contains("Saytzeff", ignoreCase = true) -> REGIOSELECTIVITY_ERROR
                explanation.contains("Stereo", ignoreCase = true) || explanation.contains("Inversion", ignoreCase = true) || explanation.contains("Walden", ignoreCase = true) -> STEREOCHEMICAL_INVERSION_ERROR
                explanation.contains("Temperature", ignoreCase = true) || explanation.contains("Kelvin", ignoreCase = true) || explanation.contains("Endotherm", ignoreCase = true) -> TEMPERATURE_DEPENDENCE_ERROR
                explanation.contains("Ksp", ignoreCase = true) || explanation.contains("Solubility", ignoreCase = true) -> SOLUBILITY_PRODUCT_ION_POWER_ERROR
                else -> ELECTRON_COUNT_RULE_VIOLATION
            }
            return Pair(taxonomy, explanation)
        }
    }
}

// ----------------------------------------------------------------------------
// 8. Independent Verification Contract
// ----------------------------------------------------------------------------
data class ChemicalEvaluationResult(
    val isCorrect: Boolean,
    val studentValue: String,
    val expectedValue: String,
    val numericalMatchVerified: Boolean,
    val chemicalPrincipleVerified: Boolean,
    val detectedMistakeType: String?,
    val diagnosticFeedback: String,
    val remedialStep: ChemicalProblemStep?
)

// ----------------------------------------------------------------------------
// 9. JEE Chemistry Concept Metadata Contract (18-point PRD compliance)
// ----------------------------------------------------------------------------
data class JeeChemistryConceptMetadata(
    val conceptId: String,
    val chapterId: String,
    val conceptName: String,
    val learningObjective: String,
    val prerequisites: List<String>,
    val subDiscipline: JeeChemistrySubDiscipline,
    val examTrack: JeeChemistryExamScope,
    val primarySkillType: String,
    val expectedSolvingTimeSeconds: Int = 120, // 2 mins for JEE Main Chem, 3 mins for JEE Adv
    val officialNtaTopicRef: String,
    val officialJeeAdvancedRef: String,
    val isVerified: Boolean = true,
    val verificationMechanism: String = "Deterministic Chemistry Computational Engine"
)
