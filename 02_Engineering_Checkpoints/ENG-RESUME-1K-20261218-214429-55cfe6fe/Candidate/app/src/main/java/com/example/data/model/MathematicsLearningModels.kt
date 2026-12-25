package com.example.data.model

import java.util.UUID
import kotlin.math.abs

/**
 * ============================================================================
 * PREPVIA AI TEACHING ENGINE — JEE MATHEMATICS ARCHITECTURE
 * Domain models supporting JEE Main & JEE Advanced Mathematics
 *
 * Implements:
 * 1. JEE Mathematics Subject Identity & Exam Pathways (JEE Main & Advanced)
 * 2. Mathematical Sub-discipline Taxonomy (Algebra, Calculus, Coordinate Geometry, etc.)
 * 3. Cognitive Demand & Difficulty Tiers (Conceptual -> JEE Main -> JEE Advanced -> Non-Routine)
 * 4. Question Formats (Single Correct MCQ, Numerical / Integer Answer, Multi-Concept)
 * 5. Structured Formula Intelligence & Domain Restrictions
 * 6. Multi-Step Problem Solving & Scaffolding Pathways
 * 7. Mathematical Mistake Taxonomy & Diagnostic Attributes
 * 8. Independent Verification Contracts & Tolerances
 * ============================================================================
 */

// ----------------------------------------------------------------------------
// 1. Subject Identity & JEE Exam Scope
// ----------------------------------------------------------------------------
const val MATHEMATICS_SUBJECT_ID = "subj_math"
const val MATHEMATICS_COURSE_ID = "course_jee"
const val MATHEMATICS_DISPLAY_NAME = "Mathematics"
const val JEE_MAIN_MAX_MARKS_MATH = 100
const val JEE_ADVANCED_MAX_MARKS_MATH = 120

enum class MathematicsExamScope {
    JEE_MAIN,
    JEE_ADVANCED,
    DUAL_TRACK // Both JEE Main and Advanced
}

// ----------------------------------------------------------------------------
// 2. Mathematical Sub-disciplines (Official NTA & IIT JEE Classification)
// ----------------------------------------------------------------------------
enum class MathematicsSubDiscipline(val displayName: String, val classLevel: String) {
    ALGEBRA("Algebra", "Class XI & XII"),
    CALCULUS("Calculus (Differential & Integral)", "Class XII"),
    COORDINATE_GEOMETRY("Coordinate Geometry", "Class XI & XII"),
    TRIGONOMETRY("Trigonometry", "Class XI"),
    VECTORS_AND_3D("Vectors & 3D Geometry", "Class XII"),
    PROBABILITY_AND_STATISTICS("Probability & Statistics", "Class XII");

    companion object {
        fun fromChapterId(chapterId: String): MathematicsSubDiscipline {
            val lower = chapterId.lowercase()
            return when {
                lower.contains("sets") || lower.contains("relation") || lower.contains("complex") ||
                lower.contains("quadratic") || lower.contains("matrices") || lower.contains("determinant") ||
                lower.contains("permutation") || lower.contains("combination") || lower.contains("binomial") ||
                lower.contains("sequence") || lower.contains("series") -> ALGEBRA

                lower.contains("limit") || lower.contains("continuity") || lower.contains("differentia") ||
                lower.contains("derivative") || lower.contains("integral") || lower.contains("differential_eq") ||
                lower.contains("calculus") || lower.contains("tangent") || lower.contains("maxima") -> CALCULUS

                lower.contains("coordinate") || lower.contains("straight_line") || lower.contains("circle") ||
                lower.contains("parabola") || lower.contains("ellipse") || lower.contains("hyperbola") ||
                lower.contains("conic") -> COORDINATE_GEOMETRY

                lower.contains("trig") || lower.contains("inverse_trig") -> TRIGONOMETRY

                lower.contains("vector") || lower.contains("3d") || lower.contains("plane") ||
                lower.contains("three_dimensional") -> VECTORS_AND_3D

                lower.contains("probab") || lower.contains("statistic") || lower.contains("dispersion") ||
                lower.contains("variance") -> PROBABILITY_AND_STATISTICS

                else -> ALGEBRA
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 3. Cognitive Demand & Difficulty Tiers
// ----------------------------------------------------------------------------
enum class MathematicsDifficultyTier(val displayName: String, val cognitiveDemandLevel: Int) {
    LEVEL_1_CONCEPTUAL("Conceptual Foundation (NCERT / Direct Property)", 1),
    LEVEL_2_JEE_MAIN("JEE Main Core (Standard Multi-Step / Speed & Precision)", 2),
    LEVEL_3_JEE_ADVANCED("JEE Advanced (Multi-Concept / Analytical Depth)", 3),
    LEVEL_4_NON_ROUTINE("Non-Routine / Olympiad Rigor (Structural Transformation)", 4);

    companion object {
        fun fromDifficultyString(diff: String): MathematicsDifficultyTier {
            return when (diff.uppercase()) {
                "EASY", "SIMPLE", "LEVEL_1", "CONCEPTUAL" -> LEVEL_1_CONCEPTUAL
                "MEDIUM", "STANDARD", "LEVEL_2", "JEE_MAIN" -> LEVEL_2_JEE_MAIN
                "HARD", "ADVANCED", "LEVEL_3", "JEE_ADVANCED" -> LEVEL_3_JEE_ADVANCED
                "VERY_HARD", "OLYMPIAD", "LEVEL_4", "NON_ROUTINE" -> LEVEL_4_NON_ROUTINE
                else -> LEVEL_2_JEE_MAIN
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 4. Question Formats
// ----------------------------------------------------------------------------
enum class MathematicsQuestionFormat(val displayName: String) {
    SINGLE_CHOICE_MCQ("Single Correct Multiple Choice (4 Options)"),
    NUMERICAL_DECIMAL("Numerical Answer (Rounded to 2 decimal places)"),
    INTEGER_ANSWER("Non-Negative Integer Answer (0 to 9 or 0 to 9999)"),
    MULTI_CONCEPT_SYNTHESIS("Multi-Concept Synthesis Problem")
}

// ----------------------------------------------------------------------------
// 5. Structured Formula Intelligence & Domain Restrictions
// ----------------------------------------------------------------------------
data class MathematicsFormulaMetadata(
    val id: String,
    val formulaName: String,
    val formulaExpression: String,
    val latexOrFormatted: String,
    val chapterId: String,
    val conceptId: String,
    val subDiscipline: MathematicsSubDiscipline,
    val variableDefinitions: Map<String, String>, // e.g. "a" -> "first term", "r" -> "common ratio"
    val domainRestrictions: List<String>,        // e.g. "|r| < 1 for infinite GP", "x > 0 for ln(x)"
    val boundaryConditions: List<String>,        // e.g. "r != 1", "denominator != 0"
    val commonTraps: List<String>,               // e.g. "Forgetting to reject extraneous roots outside domain"
    val examRelevance: String = "CRITICAL",       // HIGH, CRITICAL, STANDARD
    val examPathway: MathematicsExamScope = MathematicsExamScope.DUAL_TRACK
)

// ----------------------------------------------------------------------------
// 6. Multi-Step Problem Solving & Scaffolding
// ----------------------------------------------------------------------------
data class MathematicalProblemStep(
    val stepNumber: Int,
    val stepTitle: String,
    val stepDescription: String,
    val algebraicExpression: String,
    val intermediateResult: String? = null,
    val checkCondition: String? = null
)

data class MathematicalLearningProblem(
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
    val steps: List<MathematicalProblemStep>,
    val correctAnswer: String,
    val acceptableTolerance: Double = 0.01,
    val format: MathematicsQuestionFormat = MathematicsQuestionFormat.SINGLE_CHOICE_MCQ,
    val commonMistakesDiagnostic: Map<String, String>, // wrong answer -> diagnostic explanation
    val examPathway: MathematicsExamScope = MathematicsExamScope.JEE_MAIN,
    val isMultiConcept: Boolean = false
)

// ----------------------------------------------------------------------------
// 7. Mathematics Mistake Taxonomy & Diagnostic Attributes
// ----------------------------------------------------------------------------
enum class MathematicsMistakeTaxonomy(val displayName: String, val defaultIntervention: String) {
    DOMAIN_RESTRICTION_ERROR("Domain Restriction Ignored", "Review allowed input set (e.g. log argument > 0, radican >= 0, denominator != 0)"),
    SIGN_CONVENTION_ERROR("Sign / Direction Slip", "Trace plus/minus signs during expansion or coordinate direction"),
    ALGEBRAIC_MANIPULATION_ERROR("Algebraic / Factorization Slip", "Re-expand and verify intermediate algebraic identities"),
    EXTRANEOUS_ROOT_INCLUSION("Extraneous Root Accepted", "Substitute candidate roots back into the original un-squared equation"),
    BOUNDARY_CONDITION_MISSED("Boundary / Endpoint Value Missed", "Check open vs closed intervals, asymptotes, and endpoints in optimization"),
    INTEGRATION_CONSTANT_OMISSION("Indefinite Constant / Limits Inverted", "Add +C for indefinite integrals or check lower/upper limit order"),
    CHAIN_RULE_DERIVATIVE_ERROR("Chain Rule / Product Rule Error", "Differentiate outer function then multiply by internal derivative"),
    GRAPH_ASYMPTOTE_CONFUSION("Asymptote / Discontinuity Confusion", "Analyze one-sided limits x -> a+ and x -> a- separately"),
    COMBINATORIAL_OVERCOUNTING("Overcounting / Under-counting Cases", "Use complementary counting or establish mutually disjoint cases"),
    MATRIX_NON_COMMUTATIVE_SLIP("Matrix Non-Commutativity Assumed", "Remember AB != BA in general for matrix multiplication");

    companion object {
        fun diagnoseFromInput(wrongValue: String, diagnostics: Map<String, String>): Pair<MathematicsMistakeTaxonomy, String> {
            val matchedTrap = diagnostics.entries.firstOrNull { (k, _) ->
                val kNum = k.toDoubleOrNull()
                val wNum = wrongValue.toDoubleOrNull()
                if (kNum != null && wNum != null) {
                    abs(kNum - wNum) <= 0.05
                } else {
                    wrongValue.contains(k, ignoreCase = true)
                }
            }

            val explanation = matchedTrap?.value ?: "Calculation slip. Review algebraic steps and domain constraints."
            val taxonomy = when {
                explanation.contains("Domain", ignoreCase = true) -> DOMAIN_RESTRICTION_ERROR
                explanation.contains("Sign", ignoreCase = true) -> SIGN_CONVENTION_ERROR
                explanation.contains("Extraneous", ignoreCase = true) -> EXTRANEOUS_ROOT_INCLUSION
                explanation.contains("Boundary", ignoreCase = true) || explanation.contains("Endpoint", ignoreCase = true) -> BOUNDARY_CONDITION_MISSED
                explanation.contains("Integration", ignoreCase = true) || explanation.contains("Constant", ignoreCase = true) -> INTEGRATION_CONSTANT_OMISSION
                explanation.contains("Chain", ignoreCase = true) || explanation.contains("Derivative", ignoreCase = true) -> CHAIN_RULE_DERIVATIVE_ERROR
                explanation.contains("Asymptote", ignoreCase = true) || explanation.contains("Discontinuity", ignoreCase = true) -> GRAPH_ASYMPTOTE_CONFUSION
                explanation.contains("Count", ignoreCase = true) || explanation.contains("Permutation", ignoreCase = true) -> COMBINATORIAL_OVERCOUNTING
                explanation.contains("Matrix", ignoreCase = true) -> MATRIX_NON_COMMUTATIVE_SLIP
                else -> ALGEBRAIC_MANIPULATION_ERROR
            }
            return Pair(taxonomy, explanation)
        }
    }
}

// ----------------------------------------------------------------------------
// 8. Independent Verification Contract
// ----------------------------------------------------------------------------
data class MathematicalEvaluationResult(
    val isCorrect: Boolean,
    val studentValue: String,
    val expectedValue: String,
    val algebraicEquivalenceVerified: Boolean,
    val domainVerified: Boolean,
    val rootsVerified: Boolean,
    val detectedMistakeType: String?,
    val diagnosticFeedback: String,
    val remedialStep: MathematicalProblemStep?
)

// ----------------------------------------------------------------------------
// 9. Mathematics Concept Rich Metadata Contract (18-point PRD compliance)
// ----------------------------------------------------------------------------
data class MathematicsConceptMetadata(
    val conceptId: String,
    val chapterId: String,
    val conceptName: String,
    val learningObjective: String,
    val prerequisites: List<String>,
    val subDiscipline: MathematicsSubDiscipline,
    val examTrack: MathematicsExamScope,
    val primarySkillType: String, // CONCEPTUAL, FORMULA, MULTI_STEP, NUMERICAL, GEOMETRIC_REPRESENTATION
    val expectedSolvingTimeSeconds: Int = 180, // 3 minutes typical for JEE Main, 4-5 mins for JEE Adv
    val officialNtaTopicRef: String,
    val officialJeeAdvancedRef: String,
    val isVerified: Boolean = true,
    val verificationMechanism: String = "Deterministic CAS / Analytical Proof Engine"
)
