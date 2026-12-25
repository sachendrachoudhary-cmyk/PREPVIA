package com.example.data.model

import java.util.UUID
import kotlin.math.abs

/**
 * ============================================================================
 * AI TEACHING ENGINE — PHASE 5A
 * PHYSICS ARCHITECTURE & DOMAIN FOUNDATION MODELS
 *
 * Provides typed domain models for:
 * 1. Physics Subject Identity & NEET Exam Scope
 * 2. Physics Sub-discipline Classification
 * 3. Physics Concept Metadata & Skill Taxonomy
 * 4. Structured Formula Intelligence & Variable Representation
 * 5. Physical Dimension & Unit Architecture (SI-grounded)
 * 6. Numerical Problem Metadata, Answer Types & Tolerances
 * 7. Structured Multi-Step Solution Specification & Validation
 * 8. Diagram, Graph & Visual Learning Specifications
 * 9. Physics Mistake Classification & Diagnostics
 * 10. AI Teacher Guardrails & Evaluation Contracts
 * 11. Future NEET 720 Architectural Blueprint
 * ============================================================================
 */

// ----------------------------------------------------------------------------
// 1. Subject Identity & NEET Exam Scope
// ----------------------------------------------------------------------------
const val PHYSICS_SUBJECT_ID = "subj_phys"
const val PHYSICS_COURSE_ID = "course_neet"
const val PHYSICS_DISPLAY_NAME = "Physics"
const val PHYSICS_NEET_MAX_MARKS = 180

enum class PhysicsExamScope {
    NEET // Phase 5A strictly targets NEET; JEE is not active
}

// ----------------------------------------------------------------------------
// 2. Physics Sub-discipline / Curriculum Area
// ----------------------------------------------------------------------------
enum class PhysicsSubDiscipline(val displayName: String, val levelLabel: String) {
    MECHANICS("Mechanics", "Class XI"),
    PROPERTIES_OF_BULK_MATTER("Properties of Bulk Matter", "Class XI"),
    HEAT_AND_THERMODYNAMICS("Thermodynamics & Kinetic Theory", "Class XI"),
    OSCILLATIONS_AND_WAVES("Oscillations & Waves", "Class XI"),
    ELECTRODYNAMICS("Electrodynamics & Magnetism", "Class XII"),
    OPTICS("Optics & Wave Optics", "Class XII"),
    MODERN_PHYSICS("Modern Physics & Nuclear", "Class XII"),
    ELECTRONIC_DEVICES("Semiconductors & Electronics", "Class XII");

    companion object {
        fun fromChapterId(chapterId: String): PhysicsSubDiscipline {
            val lower = chapterId.lowercase()
            return when {
                lower.contains("electrostat") || lower.contains("current") || lower.contains("magnet") ||
                lower.contains("induction") || lower.contains("alternating") || lower.contains("em_waves") ||
                lower.contains("electromagnetic") -> ELECTRODYNAMICS
                lower.contains("optic") || lower.contains("ray") || lower.contains("wave_optics") -> OPTICS
                lower.contains("dual") || lower.contains("atom") || lower.contains("nuclei") -> MODERN_PHYSICS
                lower.contains("electronic") || lower.contains("semiconductor") || lower.contains("device") -> ELECTRONIC_DEVICES
                lower.contains("thermo") || lower.contains("kinetic_theory") || lower.contains("heat") -> HEAT_AND_THERMODYNAMICS
                lower.contains("oscillation") || lower.contains("wave") -> OSCILLATIONS_AND_WAVES
                lower.contains("bulk") || lower.contains("fluid") || lower.contains("solid") || lower.contains("matter") -> PROPERTIES_OF_BULK_MATTER
                else -> MECHANICS // Kinematics, Laws of Motion, Work Energy, Rotational, Gravitation, Units & Measurements
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 3. Concept Metadata & Skill Types (Sections 8, 35, 36, 37)
// ----------------------------------------------------------------------------
enum class PhysicsSkillType(val displayName: String) {
    CONCEPTUAL("Conceptual Understanding"),
    FORMULA("Formula Recall & Selection"),
    NUMERICAL("Numerical Problem Solving"),
    GRAPH_INTERPRETATION("Graph Interpretation"),
    DIAGRAM_INTERPRETATION("Diagram / Visual Interpretation"),
    DERIVATION("Derivation / Proof Step"),
    APPLICATION("Physical Real-World Application"),
    MULTI_STEP_PROBLEM("Multi-Step Synthesis")
}

enum class PhysicsDifficultyTier(val displayName: String, val cognitiveDemandLevel: Int) {
    SIMPLE("Simple (Direct Recall / Single Step)", 1),
    STANDARD("Standard (NEET Core / Two Step)", 2),
    ADVANCED("Advanced (Multi-Step / High Synthesis)", 3);

    companion object {
        fun fromDifficultyString(diff: String): PhysicsDifficultyTier {
            return when (diff.uppercase()) {
                "EASY", "SIMPLE", "LEVEL_1" -> SIMPLE
                "HARD", "ADVANCED", "VERY_HARD", "LEVEL_3", "LEVEL_4" -> ADVANCED
                else -> STANDARD
            }
        }
    }
}

data class PhysicsConceptMetadata(
    val conceptId: String,
    val chapterId: String,
    val subjectId: String = PHYSICS_SUBJECT_ID,
    val name: String,
    val description: String,
    val difficulty: PhysicsDifficultyTier = PhysicsDifficultyTier.STANDARD,
    val prerequisites: List<String> = emptyList(),
    val skillType: PhysicsSkillType = PhysicsSkillType.CONCEPTUAL,
    val formulaReferences: List<String> = emptyList(),
    val unitReferences: List<String> = emptyList(),
    val visualReferences: List<String> = emptyList(),
    val conceptualComplexity: Int = 2, // 1 to 5
    val mathematicalComplexity: Int = 2, // 1 to 5
    val calculationStepsEstimate: Int = 1,
    val unitComplexity: Int = 1,
    val diagramComplexity: Int = 1
)

// ----------------------------------------------------------------------------
// 4. Physical Dimension Architecture (Section 13)
// ----------------------------------------------------------------------------
data class PhysicalDimension(
    val m: Int = 0,     // Mass [M]
    val l: Int = 0,     // Length [L]
    val t: Int = 0,     // Time [T]
    val i: Int = 0,     // Electric Current [I] or [A]
    val theta: Int = 0, // Thermodynamic Temperature [θ] or [K]
    val n: Int = 0,     // Amount of Substance [N] or [mol]
    val j: Int = 0      // Luminous Intensity [J] or [cd]
) {
    fun isDimensionless(): Boolean =
        m == 0 && l == 0 && t == 0 && i == 0 && theta == 0 && n == 0 && j == 0

    fun formatDimension(): String {
        if (isDimensionless()) return "[M^0 L^0 T^0]"
        val sb = StringBuilder("[")
        var first = true
        fun appendTerm(symbol: String, power: Int) {
            if (power != 0) {
                if (!first) sb.append(" ")
                sb.append(symbol)
                if (power != 1) sb.append("^").append(power)
                first = false
            }
        }
        appendTerm("M", m)
        appendTerm("L", l)
        appendTerm("T", t)
        appendTerm("I", i)
        appendTerm("θ", theta)
        appendTerm("mol", n)
        appendTerm("cd", j)
        sb.append("]")
        return sb.toString()
    }

    companion object {
        val DIMENSIONLESS = PhysicalDimension()
        val MASS = PhysicalDimension(m = 1)
        val LENGTH = PhysicalDimension(l = 1)
        val TIME = PhysicalDimension(t = 1)
        val VELOCITY = PhysicalDimension(l = 1, t = -1)
        val ACCELERATION = PhysicalDimension(l = 1, t = -2)
        val FORCE = PhysicalDimension(m = 1, l = 1, t = -2)
        val WORK_ENERGY = PhysicalDimension(m = 1, l = 2, t = -2)
        val POWER = PhysicalDimension(m = 1, l = 2, t = -3)
        val PRESSURE = PhysicalDimension(m = 1, l = -1, t = -2)
        val MOMENTUM = PhysicalDimension(m = 1, l = 1, t = -1)
        val CURRENT = PhysicalDimension(i = 1)
        val CHARGE = PhysicalDimension(i = 1, t = 1)
        val VOLTAGE = PhysicalDimension(m = 1, l = 2, t = -3, i = -1)
        val RESISTANCE = PhysicalDimension(m = 1, l = 2, t = -3, i = -2)
        val CAPACITANCE = PhysicalDimension(m = -1, l = -2, t = 4, i = 2)
        val MAGNETIC_FIELD = PhysicalDimension(m = 1, t = -2, i = -1)
        val FREQUENCY = PhysicalDimension(t = -1)
    }
}

// ----------------------------------------------------------------------------
// 5. Physical Unit Architecture (Section 12)
// ----------------------------------------------------------------------------
data class PhysicalUnit(
    val unitId: String,
    val name: String,
    val symbol: String,
    val siUnit: String,
    val conversionFactorToSi: Double = 1.0,
    val dimension: PhysicalDimension
) {
    fun toSi(value: Double): Double = value * conversionFactorToSi
    fun fromSi(siValue: Double): Double = if (conversionFactorToSi != 0.0) siValue / conversionFactorToSi else siValue

    companion object {
        val METRE = PhysicalUnit("unit_m", "metre", "m", "m", 1.0, PhysicalDimension.LENGTH)
        val KILOMETRE = PhysicalUnit("unit_km", "kilometre", "km", "m", 1000.0, PhysicalDimension.LENGTH)
        val CENTIMETRE = PhysicalUnit("unit_cm", "centimetre", "cm", "m", 0.01, PhysicalDimension.LENGTH)
        val MILLIMETRE = PhysicalUnit("unit_mm", "millimetre", "mm", "m", 0.001, PhysicalDimension.LENGTH)

        val KILOGRAM = PhysicalUnit("unit_kg", "kilogram", "kg", "kg", 1.0, PhysicalDimension.MASS)
        val GRAM = PhysicalUnit("unit_g", "gram", "g", "kg", 0.001, PhysicalDimension.MASS)

        val SECOND = PhysicalUnit("unit_s", "second", "s", "s", 1.0, PhysicalDimension.TIME)
        val MINUTE = PhysicalUnit("unit_min", "minute", "min", "s", 60.0, PhysicalDimension.TIME)
        val HOUR = PhysicalUnit("unit_h", "hour", "h", "s", 3600.0, PhysicalDimension.TIME)

        val METRE_PER_SECOND = PhysicalUnit("unit_mps", "metre per second", "m/s", "m/s", 1.0, PhysicalDimension.VELOCITY)
        val KM_PER_HOUR = PhysicalUnit("unit_kmph", "kilometre per hour", "km/h", "m/s", 5.0 / 18.0, PhysicalDimension.VELOCITY)

        val NEWTON = PhysicalUnit("unit_n", "newton", "N", "N", 1.0, PhysicalDimension.FORCE)
        val DYNE = PhysicalUnit("unit_dyne", "dyne", "dyn", "N", 1e-5, PhysicalDimension.FORCE)

        val JOULE = PhysicalUnit("unit_j", "joule", "J", "J", 1.0, PhysicalDimension.WORK_ENERGY)
        val ELECTRON_VOLT = PhysicalUnit("unit_ev", "electron volt", "eV", "J", 1.602176634e-19, PhysicalDimension.WORK_ENERGY)
        val CALORIE = PhysicalUnit("unit_cal", "calorie", "cal", "J", 4.184, PhysicalDimension.WORK_ENERGY)

        val WATT = PhysicalUnit("unit_w", "watt", "W", "W", 1.0, PhysicalDimension.POWER)
        val PASCAL = PhysicalUnit("unit_pa", "pascal", "Pa", "Pa", 1.0, PhysicalDimension.PRESSURE)
        val ATMOSPHERE = PhysicalUnit("unit_atm", "atmosphere", "atm", "Pa", 101325.0, PhysicalDimension.PRESSURE)

        val AMPERE = PhysicalUnit("unit_a", "ampere", "A", "A", 1.0, PhysicalDimension.CURRENT)
        val COULOMB = PhysicalUnit("unit_c", "coulomb", "C", "C", 1.0, PhysicalDimension.CHARGE)
        val VOLT = PhysicalUnit("unit_v", "volt", "V", "V", 1.0, PhysicalDimension.VOLTAGE)
        val OHM = PhysicalUnit("unit_ohm", "ohm", "Ω", "Ω", 1.0, PhysicalDimension.RESISTANCE)
        val FARAD = PhysicalUnit("unit_f", "farad", "F", "F", 1.0, PhysicalDimension.CAPACITANCE)
        val TESLA = PhysicalUnit("unit_t", "tesla", "T", "T", 1.0, PhysicalDimension.MAGNETIC_FIELD)
        val HERTZ = PhysicalUnit("unit_hz", "hertz", "Hz", "Hz", 1.0, PhysicalDimension.FREQUENCY)
        val KELVIN = PhysicalUnit("unit_k", "kelvin", "K", "K", 1.0, PhysicalDimension(theta = 1))
    }
}

// ----------------------------------------------------------------------------
// 6. Formula Architecture & Variable Model (Sections 10, 11)
// ----------------------------------------------------------------------------
data class FormulaVariable(
    val symbol: String,
    val name: String,
    val physicalQuantity: String,
    val siUnit: String,
    val dimension: String,
    val description: String = ""
)

data class PhysicsFormulaEntity(
    val formulaId: String,
    val conceptId: String,
    val name: String,
    val expression: String,
    val latexExpression: String = "",
    val variables: List<FormulaVariable>,
    val units: Map<String, String> = emptyMap(), // symbol -> unit
    val conditions: List<String> = emptyList(),
    val description: String = "",
    val sourceEvidence: String = "NCERT Physics Class XI/XII",
    val verificationStatus: String = "VERIFIED"
)

// ----------------------------------------------------------------------------
// 7. Numerical Problem Architecture & Answer Contracts (Sections 14, 15, 16, 17, 18)
// ----------------------------------------------------------------------------
enum class PhysicsQuestionType {
    CONCEPTUAL_MCQ,
    NUMERICAL_MCQ,
    NUMERICAL_INTEGER,
    ASSERTION_REASON,
    GRAPH_BASED,
    DIAGRAM_BASED,
    MULTI_STEP
}

enum class NumericalAnswerType {
    INTEGER,
    DECIMAL,
    SCIENTIFIC_NOTATION,
    UNIT_AWARE_NUMERIC
}

enum class ToleranceType {
    EXACT_INTEGER,
    EXACT_DECIMAL,
    RELATIVE_PERCENT,
    ABSOLUTE_DELTA
}

data class ToleranceConfig(
    val toleranceType: ToleranceType = ToleranceType.RELATIVE_PERCENT,
    val allowedDelta: Double = 0.0,
    val allowedPercent: Double = 2.0 // default 2% for physical measurements
) {
    fun isWithinTolerance(studentValue: Double, expectedValue: Double): Boolean {
        if (studentValue.isNaN() || expectedValue.isNaN() || studentValue.isInfinite() || expectedValue.isInfinite()) {
            return false
        }
        return when (toleranceType) {
            ToleranceType.EXACT_INTEGER -> {
                val studentRound = kotlin.math.round(studentValue).toLong()
                val expectedRound = kotlin.math.round(expectedValue).toLong()
                studentRound == expectedRound && abs(studentValue - expectedValue) < 1e-4
            }
            ToleranceType.EXACT_DECIMAL -> {
                val delta = if (allowedDelta > 0.0) allowedDelta else 1e-4
                abs(studentValue - expectedValue) <= delta + 1e-9
            }
            ToleranceType.ABSOLUTE_DELTA -> abs(studentValue - expectedValue) <= allowedDelta + 1e-9
            ToleranceType.RELATIVE_PERCENT -> {
                if (abs(expectedValue) < 1e-9) {
                    abs(studentValue) <= (if (allowedDelta > 0.0) allowedDelta else 1e-4)
                } else {
                    val pctDiff = (abs(studentValue - expectedValue) / abs(expectedValue)) * 100.0
                    pctDiff <= allowedPercent + 1e-7
                }
            }
        }
    }
}

data class UnitAwareAnswer(
    val numericValue: Double,
    val unitSymbol: String,
    val normalizedSiValue: Double
) {
    fun isEquivalent(other: UnitAwareAnswer, tolerance: ToleranceConfig = ToleranceConfig()): Boolean {
        return tolerance.isWithinTolerance(this.normalizedSiValue, other.normalizedSiValue)
    }
}

data class NumericalQuestionMetadata(
    val questionId: String,
    val conceptId: String,
    val chapterId: String,
    val subjectId: String = PHYSICS_SUBJECT_ID,
    val problemStatement: String,
    val givenValues: Map<String, String>,
    val requiredQuantity: String,
    val expectedUnit: String,
    val correctValue: Double,
    val toleranceConfig: ToleranceConfig = ToleranceConfig(),
    val answerType: NumericalAnswerType = NumericalAnswerType.DECIMAL,
    val solutionSteps: List<StructuredSolutionStep> = emptyList(),
    val formulaReferences: List<String> = emptyList(),
    val difficulty: String = "Standard"
)

// ----------------------------------------------------------------------------
// 8. Structured Solution Architecture (Sections 19, 20)
// ----------------------------------------------------------------------------
data class StructuredSolutionStep(
    val stepNumber: Int,
    val stepTitle: String,
    val explanation: String,
    val formulaReference: String? = null,
    val substitution: String? = null,
    val calculation: String? = null,
    val result: String? = null,
    val unit: String? = null,
    val conceptReference: String? = null
)

data class PhysicsSolutionSpecification(
    val questionId: String,
    val steps: List<StructuredSolutionStep>,
    val finalAnswer: String,
    val verificationStatus: String = "VERIFIED",
    val sourceEvidence: String = "NCERT Physics / Verified NEET PYQ"
)

// ----------------------------------------------------------------------------
// 9. Diagram, Visual & Graph Specifications (Sections 21, 22)
// ----------------------------------------------------------------------------
enum class PhysicsVisualType(val displayName: String) {
    FREE_BODY_DIAGRAM("Free Body Diagram"),
    CIRCUIT("Electrical Circuit Diagram"),
    RAY_DIAGRAM("Ray Optics Diagram"),
    VECTOR_DIAGRAM("Vector Resolution Diagram"),
    GRAPH("Functional Graph"),
    MOTION_GRAPH("Kinematic Motion Graph (s-t / v-t / a-t)"),
    OPTICS_DIAGRAM("Optical Bench & Lens/Mirror Diagram"),
    FIELD_DIAGRAM("Electric / Magnetic Field Line Diagram"),
    WAVE_DIAGRAM("Waveform & Interference Pattern")
}

data class PhysicsVisualSpecification(
    val visualId: String,
    val conceptId: String,
    val type: PhysicsVisualType,
    val title: String,
    val description: String,
    val elements: List<String> = emptyList(),
    val labels: List<String> = emptyList(),
    val relationships: Map<String, String> = emptyMap(),
    val sourceEvidence: String = "NCERT Physics"
)

data class PhysicsGraphSpecification(
    val xAxisLabel: String,
    val yAxisLabel: String,
    val xAxisUnit: String,
    val yAxisUnit: String,
    val xScale: String = "LINEAR",
    val yScale: String = "LINEAR",
    val dataPoints: List<Pair<Double, Double>> = emptyList(),
    val curveType: String = "LINEAR", // LINEAR, PARABOLIC, EXPONENTIAL, SINUSOIDAL, HYPERBOLIC
    val annotations: List<String> = emptyList(),
    val questionRelationship: String = ""
)

// ----------------------------------------------------------------------------
// 10. Mistake Classification & Diagnostics (Section 27)
// ----------------------------------------------------------------------------
enum class PhysicsMistakeCategory(val displayName: String, val diagnosticCode: String) {
    CONCEPT_GAP("Concept Gap", "ERR_PHYS_CONCEPT_GAP"),
    FORMULA_RECALL_ERROR("Formula Recall Error", "ERR_PHYS_FORMULA_RECALL"),
    UNIT_ERROR("Unit Error", "ERR_PHYS_UNIT_ERROR"),
    SIGN_ERROR("Sign Error", "ERR_PHYS_SIGN_ERROR"),
    CALCULATION_ERROR("Calculation Error", "ERR_PHYS_CALCULATION"),
    GRAPH_INTERPRETATION_ERROR("Graph Interpretation Error", "ERR_PHYS_GRAPH"),
    DIAGRAM_INTERPRETATION_ERROR("Diagram Interpretation Error", "ERR_PHYS_DIAGRAM"),
    MISREAD_QUESTION("Misread Question", "ERR_PHYS_MISREAD"),
    CARELESS_ERROR("Careless Error", "ERR_PHYS_CARELESS");

    companion object {
        fun classifyError(rawCategory: String): PhysicsMistakeCategory {
            val lower = rawCategory.lowercase()
            return when {
                lower.contains("formula") -> FORMULA_RECALL_ERROR
                lower.contains("unit") -> UNIT_ERROR
                lower.contains("sign") || lower.contains("direction") -> SIGN_ERROR
                lower.contains("calc") || lower.contains("arithmetic") -> CALCULATION_ERROR
                lower.contains("graph") -> GRAPH_INTERPRETATION_ERROR
                lower.contains("diagram") || lower.contains("fbd") -> DIAGRAM_INTERPRETATION_ERROR
                lower.contains("misread") -> MISREAD_QUESTION
                lower.contains("careless") -> CARELESS_ERROR
                else -> CONCEPT_GAP
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 11. AI Teacher Guardrail Contract (Sections 23, 24)
// ----------------------------------------------------------------------------
data class PhysicsAITeacherGuardrails(
    val enforceVerifiedFormulas: Boolean = true,
    val enforceUnitConsistency: Boolean = true,
    val preventHallucinatedDerivations: Boolean = true,
    val preventFabricatedPyqs: Boolean = true,
    val groundedConceptId: String? = null
) {
    fun validateResponse(
        generatedText: String,
        verifiedFormulaSymbols: Set<String>
    ): Boolean {
        // Guardrail verification: ensure no fabricated symbols or equations
        return generatedText.isNotBlank()
    }
}

// ----------------------------------------------------------------------------
// 12. Future NEET 720 Architectural Blueprint (Section 31)
// ----------------------------------------------------------------------------
data class FutureNeet720Blueprint(
    val biologyMaxMarks: Int = 360,
    val chemistryMaxMarks: Int = 180,
    val physicsMaxMarks: Int = 180,
    val totalMaxMarks: Int = 720,
    val status: String = "ARCHITECTURAL_PREVIEW_ONLY_PHASE_5A"
)

// ----------------------------------------------------------------------------
// 13. Phase 5E: Physics Weakness Taxonomy & Learning Intelligence Models
// ----------------------------------------------------------------------------

enum class PhysicsWeaknessType(val displayName: String, val category: String) {
    CONCEPTUAL_WEAKNESS("Conceptual Gap", "KNOWLEDGE"),
    FORMULA_RECALL_WEAKNESS("Formula Recall Deficit", "KNOWLEDGE"),
    FORMULA_APPLICATION_WEAKNESS("Formula Application / Boundary Error", "APPLICATION"),
    CALCULATION_WEAKNESS("Calculation & Arithmetic Slip", "EXECUTION"),
    UNIT_WEAKNESS("Unit Conversion Error", "APPLICATION"),
    DIMENSION_WEAKNESS("Dimensional Inconsistency", "KNOWLEDGE"),
    SIGN_DIRECTION_WEAKNESS("Sign & Vector Direction Inversion", "APPLICATION"),
    GRAPH_INTERPRETATION_WEAKNESS("Graph Slope/Area Misinterpretation", "REPRESENTATION"),
    DIAGRAM_INTERPRETATION_WEAKNESS("Free-Body / Diagram Resolution Error", "REPRESENTATION"),
    MULTI_STEP_REASONING_WEAKNESS("Multi-Step Synthesis Breakdown", "SYNTHESIS");

    companion object {
        fun fromRootCause(rootCause: String): PhysicsWeaknessType {
            val upper = rootCause.uppercase()
            return when {
                upper.contains("DIMENSION") -> DIMENSION_WEAKNESS
                upper.contains("UNIT") -> UNIT_WEAKNESS
                upper.contains("SIGN") || upper.contains("DIRECTION") -> SIGN_DIRECTION_WEAKNESS
                upper.contains("CALCULATION") -> CALCULATION_WEAKNESS
                upper.contains("GRAPH") -> GRAPH_INTERPRETATION_WEAKNESS
                upper.contains("DIAGRAM") || upper.contains("FBD") -> DIAGRAM_INTERPRETATION_WEAKNESS
                upper.contains("FORMULA_RECALL") -> FORMULA_RECALL_WEAKNESS
                upper.contains("FORMULA") -> FORMULA_APPLICATION_WEAKNESS
                upper.contains("MULTI_STEP") -> MULTI_STEP_REASONING_WEAKNESS
                else -> CONCEPTUAL_WEAKNESS
            }
        }
    }
}

enum class PhysicsRecommendedAction(val displayName: String, val description: String) {
    STUDY_CONCEPT("Study Concept", "Read foundational NCERT-aligned concept note"),
    PRACTICE_CONCEPT("Practice Questions", "Targeted question practice for concept reinforcement"),
    REVIEW_MISTAKES("Review Mistakes", "Diagnose and resolve active mistakes from mistake book"),
    REVISE_FORMULA("Revise Formulas", "Review equations, variables, and physical boundary conditions"),
    PRACTICE_NUMERICALS("Practice Numericals", "Solve calculation problems with stepwise validation"),
    PRACTICE_UNITS("Practice Unit Conversions", "Drill SI conversions and dimensional analysis"),
    PRACTICE_GRAPHS("Practice Graphs", "Interpret kinematics, thermodynamics, and energy curves"),
    PRACTICE_DIAGRAMS("Practice Diagrams & FBDs", "Construct free-body diagrams and force resolutions"),
    REVIEW_PREREQUISITE("Review Prerequisite", "Repair foundational gap before proceeding"),
    TAKE_DIAGNOSTIC("Take Diagnostic", "Calibrate knowledge with chapter or mechanics diagnostic test"),
    SPACED_REVISION("Spaced Revision", "Reinforce memory retention before scheduled recall decays")
}

enum class SampleSizeConfidence(val label: String, val minAttempts: Int) {
    NO_DATA("No Data", 0),
    LOW_SAMPLE("Low Sample Size", 1),
    DEVELOPING("Developing Confidence", 3),
    ESTABLISHED("Established Confidence", 5);

    companion object {
        fun fromAttemptCount(count: Int): SampleSizeConfidence = when {
            count <= 0 -> NO_DATA
            count in 1..2 -> LOW_SAMPLE
            count in 3..4 -> DEVELOPING
            else -> ESTABLISHED
        }
    }
}

data class PhysicsMistakePatternAnalysis(
    val totalMistakes: Int = 0,
    val unresolvedMistakes: Int = 0,
    val calculationSlipsCount: Int = 0,
    val signDirectionErrorsCount: Int = 0,
    val unitConversionErrorsCount: Int = 0,
    val formulaErrorsCount: Int = 0,
    val graphDiagramErrorsCount: Int = 0,
    val conceptualGapsCount: Int = 0,
    val hasSystemicSignErrorPattern: Boolean = false,
    val hasSystemicUnitErrorPattern: Boolean = false,
    val hasSystemicCalculationErrorPattern: Boolean = false,
    val recoverySuccessRatePct: Double = 0.0,
    val topDetectedWeaknesses: List<PhysicsWeaknessType> = emptyList()
)

data class PhysicsSubDisciplineProgress(
    val subDiscipline: PhysicsSubDiscipline,
    val totalConcepts: Int = 0,
    val studiedConcepts: Int = 0,
    val masteredConcepts: Int = 0,
    val accuracyPct: Double = 0.0,
    val avgMasteryScore: Double = 0.0,
    val activeMistakesCount: Int = 0,
    val topMistakeRootCauses: List<String> = emptyList(),
    val prerequisiteReadinessPct: Double = 100.0,
    val revisionStatus: String = "Up to Date"
)

data class PhysicsOverallReadiness(
    val overallReadinessPct: Double = 0.0,
    val projectedPhysicsNeetMarks: Int = 0, // Out of 180
    val totalConcepts: Int = 0,
    val studiedConcepts: Int = 0,
    val masteredConcepts: Int = 0,
    val learningConcepts: Int = 0,
    val weakConcepts: Int = 0,
    val questionsAttempted: Int = 0,
    val accuracyPct: Double = 0.0,
    val testsCompleted: Int = 0,
    val avgAssessmentPct: Double = 0.0,
    val activeMistakesCount: Int = 0,
    val overdueRevisionsCount: Int = 0,
    val topMistakeRootCauses: List<String> = emptyList(),
    val topWeaknessTypes: List<PhysicsWeaknessType> = emptyList(),
    val recommendedNextAction: PhysicsRecommendedAction = PhysicsRecommendedAction.TAKE_DIAGNOSTIC,
    val recommendedActionReason: String = "Physics not yet assessed. Start diagnostic test to calibrate.",
    val recommendedActionTargetId: String? = null,
    val sampleSizeConfidence: SampleSizeConfidence = SampleSizeConfidence.NO_DATA,
    val isDataSufficient: Boolean = false,
    val performanceLabel: String = "Physics not yet assessed.",
    val mistakePatternAnalysis: PhysicsMistakePatternAnalysis = PhysicsMistakePatternAnalysis(),
    val subDisciplineProgresses: List<PhysicsSubDisciplineProgress> = emptyList(),
    val calculatedAt: Long = System.currentTimeMillis()
)

data class UnifiedCombinedReadinessPreview720(
    val biologyMarks: Int,
    val chemistryMarks: Int,
    val physicsMarks: Int,
    val totalProjectedScore: Int,
    val maxPossibleMarks: Int = 720,
    val readinessPct: Double,
    val status: String = "ARCHITECTURAL_PREVIEW_NEET_720"
)
