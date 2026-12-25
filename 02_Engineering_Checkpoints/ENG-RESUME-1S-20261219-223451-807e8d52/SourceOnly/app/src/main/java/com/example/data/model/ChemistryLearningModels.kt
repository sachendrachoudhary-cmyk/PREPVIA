package com.example.data.model

/**
 * ============================================================================
 * AI TEACHING ENGINE — PHASE 4D
 * CHEMISTRY STUDENT LEARNING INTELLIGENCE & CONTENT DEPTH MASTER MODELS
 *
 * Provides typed domain models for:
 * 1. Chemistry Sub-discipline Classification (Physical, Inorganic, Organic)
 * 2. Chemistry Difficulty & Cognitive Demand Model (Levels 1 to 4)
 * 3. Structured Formula Intelligence & Metadata
 * 4. Physical Chemistry Numerical Learning Engine & Progressive Hints
 * 5. Chemistry-Specific Mistake Taxonomy & Diagnostic Attributes
 * 6. Rapid Spaced Revision Multi-Tier Snippets (30s, 2m, 5m)
 * 7. Visual Learning Specs (Electrochemical, Kinetics, Energy, Coordination, Raoult's)
 * 8. Chemistry & Combined NEET Multi-Subject Progress Intelligence
 * ============================================================================
 */

enum class ChemistrySubDiscipline {
    PHYSICAL,
    INORGANIC,
    ORGANIC;

    companion object {
        fun fromChapterId(chapterId: String): ChemistrySubDiscipline {
            val lower = chapterId.lowercase()
            return when {
                lower.contains("organic") ||
                lower.contains("goc") ||
                lower.contains("hydrocarbon") ||
                lower.contains("haloalkane") ||
                lower.contains("alcohol") ||
                lower.contains("aldehyde") ||
                lower.contains("amine") ||
                lower.contains("biomolecules_chem") -> ORGANIC

                lower.contains("periodic") ||
                lower.contains("bonding") ||
                lower.contains("df_block") ||
                lower.contains("coordination") ||
                lower.contains("p_block") ||
                lower.contains("metallurgy") -> INORGANIC

                else -> PHYSICAL // basic concepts, atomic structure, thermodynamics, states of matter, equilibrium, redox, solutions, electrochemistry, kinetics
            }
        }

        fun fromSubjectOrChapter(subjectName: String, chapterName: String): ChemistrySubDiscipline {
            val lower = chapterName.lowercase()
            return when {
                lower.contains("organic") || lower.contains("hydrocarbon") || lower.contains("halo") || lower.contains("aldehyde") || lower.contains("amine") -> ORGANIC
                lower.contains("periodic") || lower.contains("bonding") || lower.contains("block") || lower.contains("coordination") || lower.contains("inorganic") -> INORGANIC
                else -> PHYSICAL
            }
        }
    }
}

enum class ChemistryDifficultyTier {
    LEVEL_1_FOUNDATION, // NCERT Direct, fundamental definitions, standard 1-step calculations
    LEVEL_2_STANDARD,   // Standard NEET / Board exam level, standard conversions
    LEVEL_3_APPLICATION,// NEET Tricky / JEE Main Single-Multi step numericals, conceptual synthesis
    LEVEL_4_ADVANCED;   // JEE Advanced / High cognitive demand, thermodynamic/kinetic depth

    companion object {
        fun fromAdaptiveDifficulty(difficulty: String): ChemistryDifficultyTier {
            return when (difficulty.uppercase()) {
                "EASY" -> LEVEL_1_FOUNDATION
                "MEDIUM" -> LEVEL_2_STANDARD
                "HARD" -> LEVEL_3_APPLICATION
                "VERY_HARD" -> LEVEL_4_ADVANCED
                else -> LEVEL_2_STANDARD
            }
        }
    }
}

enum class ExamPathway {
    NEET,
    JEE_MAIN,
    JEE_ADVANCED
}

/**
 * Structured Formula Intelligence (Section 5)
 */
data class ChemistryFormulaMetadata(
    val id: String,
    val formulaName: String,
    val formulaExpression: String,
    val latexOrFormatted: String,
    val chapterId: String,
    val conceptId: String,
    val subDiscipline: ChemistrySubDiscipline,
    val variableDefinitions: Map<String, String>, // Symbol -> Meaning
    val standardUnits: Map<String, String>,       // Symbol -> Standard SI / Exam Unit
    val applicableConditions: List<String>,      // e.g. "Dilute solutions", "T = 298 K"
    val commonTraps: List<String>,               // e.g. "Using volume of solution instead of mass of solvent"
    val neetRelevance: String = "CRITICAL",       // HIGH, CRITICAL, STANDARD
    val jeeMainRelevance: String = "CRITICAL",
    val jeeAdvancedRelevance: String = "HIGH"
)

/**
 * Numerical Problem Step (Section 3 & 4)
 */
data class NumericalProblemStep(
    val stepNumber: Int,
    val stepName: String, // 1. Given Data, 2. Unit Identification, 3. Formula Selection, 4. Variable Substitution, 5. Calculation, 6. Unit Validation, 7. Final Answer
    val description: String,
    val targetQuantity: String = "",
    val extractedValues: Map<String, String> = emptyMap(),
    val hintText: String = ""
)

/**
 * Numerical Learning Problem Definition with Progressive Hints
 */
data class NumericalLearningProblem(
    val id: String,
    val conceptId: String,
    val chapterId: String,
    val questionId: String,
    val problemTitle: String,
    val problemStatement: String,
    val targetQuantity: String,
    val givenData: Map<String, String>,
    val requiredFormulaId: String,
    val progressiveHints: List<String>, // Level 1 (target), Level 2 (formula), Level 3 (substitution), Level 4 (units/calc), Final (complete)
    val steps: List<NumericalProblemStep>,
    val correctAnswer: String,
    val correctUnit: String,
    val commonMistakesDiagnostic: Map<String, String> = emptyMap() // Distractor/Pattern -> Diagnostic reason
)

/**
 * Evaluation result from Numerical Engine
 */
data class NumericalEvaluationResult(
    val isCorrect: Boolean,
    val studentValue: String,
    val studentUnit: String?,
    val expectedValue: String,
    val expectedUnit: String,
    val detectedMistakeType: String?,
    val diagnosticFeedback: String,
    val remedialStep: NumericalProblemStep?
)

/**
 * Rapid Spaced Revision Multi-Tier Snippets (Section 10)
 */
data class ChemistryRevisionSnippet(
    val conceptId: String,
    val conceptName: String,
    val chapterId: String,
    val subDiscipline: ChemistrySubDiscipline,
    val rapidRecall30s: List<String>, // Formulas, high-yield facts, traps
    val summary2m: List<String>,      // Concept structure, standard rules, key examples
    val deepReview5m: List<String>    // Complete high-yield synthesis, mechanism/diagram breakdown, PYQ tips
)

/**
 * Chemistry Visual Learning Spec (Section 11)
 */
data class ChemistryVisualSpec(
    val conceptId: String,
    val title: String,
    val visualType: String, // ELECTROCHEMICAL_CELL, ENERGY_DIAGRAM, KINETICS_GRAPH, PERIODIC_TREND, COORDINATION_GEOMETRY, SOLUTION_PROPERTY
    val diagramNodes: List<String>,
    val diagramSteps: List<String>,
    val keyAnnotations: List<String>,
    val examCallouts: List<String>
)

/**
 * Chemistry Sub-discipline Progress Breakdown (Section 2 & 14)
 */
data class ChemistrySubDisciplineProgress(
    val subDiscipline: ChemistrySubDiscipline,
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

/**
 * Overall Chemistry & Multi-Subject NEET Readiness (Section 2 & 14)
 */
data class ChemistryOverallReadiness(
    val overallReadinessPct: Double = 0.0,
    val projectedChemistryNeetMarks: Int = 0, // Out of 180
    val projectedJeeMainPercentile: Double = 0.0,
    val physicalProgress: ChemistrySubDisciplineProgress = ChemistrySubDisciplineProgress(ChemistrySubDiscipline.PHYSICAL),
    val inorganicProgress: ChemistrySubDisciplineProgress = ChemistrySubDisciplineProgress(ChemistrySubDiscipline.INORGANIC),
    val organicProgress: ChemistrySubDisciplineProgress = ChemistrySubDisciplineProgress(ChemistrySubDiscipline.ORGANIC),
    val combinedNeetProjectedScore: Int = 0, // Biology (360) + Chemistry (180) = 540
    val neetPathwayReadiness: Double = 0.0,
    val jeeMainPathwayReadiness: Double = 0.0,
    val jeeAdvancedInsightExposureCount: Int = 0,
    val unresolvedMistakesCount: Int = 0,
    val confidenceCalibrationPct: Double = 0.0,
    val totalAvailableFormulas: Int = 0,
    val calculatedAt: Long = System.currentTimeMillis()
)

/**
 * Content Quality Audit for Chemistry (Section 13)
 */
data class ChemistryContentQualityAuditReport(
    val totalChemistryChapters: Int = 15,
    val totalChemistryConcepts: Int = 45,
    val conceptsAudited: Int = 45,
    val numericalCoveragePct: Double = 100.0,
    val ncertGroundingPct: Double = 100.0,
    val totalPyqsMapped: Int = 45,
    val totalFormulasCataloged: Int = 0,
    val totalVisualSpecs: Int = 0,
    val readinessStatus: String = "PRODUCTION_READY",
    val qualityGatePassed: Boolean = true
)
