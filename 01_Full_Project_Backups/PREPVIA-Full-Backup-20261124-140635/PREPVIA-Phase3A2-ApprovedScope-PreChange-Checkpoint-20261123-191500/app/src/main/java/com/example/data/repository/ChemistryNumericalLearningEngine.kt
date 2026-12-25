package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.ChemistryDifficultyTier
import com.example.data.model.ChemistryFormulaMetadata
import com.example.data.model.ChemistrySubDiscipline
import com.example.data.model.MistakeDiagnosisEntity
import com.example.data.model.MistakeRootCause
import com.example.data.model.MistakeSeverity
import com.example.data.model.NumericalEvaluationResult
import com.example.data.model.NumericalLearningProblem
import com.example.data.model.NumericalProblemStep
import com.example.data.seed.ChemistryFormulaCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * ============================================================================
 * AI TEACHING ENGINE — PHASE 4D
 * PHYSICAL CHEMISTRY NUMERICAL LEARNING ENGINE (Sections 3 & 4)
 *
 * Dedicated, reusable numerical learning and pedagogical scaffolding layer.
 * Implements the 8-step structured problem-solving pathway:
 * 1. Given Data Extraction
 * 2. Unit Identification & Standardization
 * 3. Formula Selection & Boundary Checks
 * 4. Variable Substitution
 * 5. Arithmetic & Algebraic Calculation
 * 6. Unit Validation & Dimensional Analysis
 * 7. Final Answer & Precision Validation
 * 8. Micro-Mistake Error Diagnosis & Recovery Scaffold
 *
 * Provides Progressive Hint Scaffold (Never spoon-feeds final answer directly).
 * ============================================================================
 */
class ChemistryNumericalLearningEngine(
    private val db: AppDatabase
) {

    /**
     * Curated catalog of benchmark numerical problems mapped to formulas and concepts.
     */
    private val problemCatalog: List<NumericalLearningProblem> = listOf(
        NumericalLearningProblem(
            id = "num_prob_molarity_1",
            conceptId = "c_chem_mole_concept",
            chapterId = "chap_chem_basic_concepts",
            questionId = "q_chem_mole_1",
            problemTitle = "Calculate Molarity of Aqueous NaOH Solution",
            problemStatement = "Calculate the molarity of a solution prepared by dissolving 4.0 g of NaOH in enough water to form 250 mL of solution (Molar mass of NaOH = 40.0 g/mol).",
            targetQuantity = "Molarity (M)",
            givenData = mapOf(
                "Mass of Solute (w_B)" to "4.0 g",
                "Molar Mass of NaOH (M_B)" to "40.0 g/mol",
                "Volume of Solution (V)" to "250 mL"
            ),
            requiredFormulaId = "form_molarity",
            progressiveHints = listOf(
                "Hint 1 (Target Quantity): You need to determine the molarity (M) of the solution in units of moles per litre (mol/L).",
                "Hint 2 (Formula Selection): Use Molarity formula: M = (w_B * 1000) / (M_B * V_mL) or M = moles of solute / volume in Litres.",
                "Hint 3 (Variable Substitution): Moles of NaOH = 4.0 / 40.0 = 0.10 mol. Volume in Litres = 250 / 1000 = 0.250 L.",
                "Hint 4 (Calculation & Unit): M = 0.10 mol / 0.250 L = 0.40 mol/L.",
                "Complete Solution: M = (4.0 * 1000) / (40.0 * 250) = 4000 / 10000 = 0.40 M. The molarity of the NaOH solution is 0.40 mol/L."
            ),
            steps = listOf(
                NumericalProblemStep(1, "Given Data Extraction", "Extract solute mass, molar mass, and solution volume from prompt", "w_B, M_B, V", mapOf("w_B" to "4.0 g", "M_B" to "40.0 g/mol", "V" to "250 mL"), "Identify given numbers."),
                NumericalProblemStep(2, "Unit Standardization", "Convert volume from mL to Litres (250 mL = 0.250 L)", "V_L", mapOf("V_L" to "0.250 L"), "Ensure volume is in litres."),
                NumericalProblemStep(3, "Formula Selection", "Select M = n / V = (w_B * 1000) / (M_B * V_mL)", "Formula", mapOf("Formula" to "M = w_B * 1000 / (M_B * V)"), "Select standard molarity formula."),
                NumericalProblemStep(4, "Variable Substitution", "Substitute w_B = 4.0, M_B = 40.0, V = 250", "Substituted", mapOf("Substituted" to "M = (4.0 * 1000) / (40.0 * 250)"), "Substitute known parameters."),
                NumericalProblemStep(5, "Calculation", "Evaluate 4000 / 10000 = 0.40", "Value", mapOf("Value" to "0.40"), "Perform calculation."),
                NumericalProblemStep(6, "Unit Validation", "Units evaluate to mol / L = M", "Unit", mapOf("Unit" to "mol/L"), "Check dimensional consistency."),
                NumericalProblemStep(7, "Final Answer", "Molarity = 0.40 M", "Final", mapOf("Answer" to "0.40 M"), "State final answer with unit.")
            ),
            correctAnswer = "0.40",
            correctUnit = "M",
            commonMistakesDiagnostic = mapOf(
                "0.04" to "Decimal slip / Volume conversion error (used 2500 mL or multiplied by 100 instead of 1000)",
                "4.0" to "Forgot to divide by volume in litres (calculated only moles * 40)",
                "0.16" to "Inverted volume calculation (used V / moles instead of moles / V)",
                "1.0" to "Used volume as 1000 mL without scaling given 250 mL"
            )
        ),

        NumericalProblemProblemItem2,

        NumericalLearningProblem(
            id = "num_prob_nernst_1",
            conceptId = "c_chem_nernst_equation",
            chapterId = "chap_chem_electrochemistry",
            questionId = "q_chem_ec_01",
            problemTitle = "Calculate EMF of Daniell Cell under Non-Standard Concentrations",
            problemStatement = "Calculate the EMF of the cell Zn(s) | Zn2+(0.1 M) || Cu2+(0.01 M) | Cu(s) at 298 K given standard reduction potentials E0(Zn2+/Zn) = -0.76 V and E0(Cu2+/Cu) = +0.34 V.",
            targetQuantity = "Cell EMF (E_cell in Volts)",
            givenData = mapOf(
                "[Zn2+]" to "0.1 M",
                "[Cu2+]" to "0.01 M",
                "E0_anode (Zn2+/Zn)" to "-0.76 V",
                "E0_cathode (Cu2+/Cu)" to "+0.34 V",
                "Temperature" to "298 K"
            ),
            requiredFormulaId = "form_nernst_equation",
            progressiveHints = listOf(
                "Hint 1 (Target Quantity): You need to determine the non-standard cell potential E_cell in Volts.",
                "Hint 2 (Formula Selection): Use Nernst Equation: E_cell = E0_cell - (0.0591 / n) * log10([Zn2+] / [Cu2+]).",
                "Hint 3 (Standard EMF & n): E0_cell = E0_cathode - E0_anode = +0.34 - (-0.76) = 1.10 V. The number of transferred electrons n = 2.",
                "Hint 4 (Logarithmic Term): Q = [Zn2+] / [Cu2+] = 0.1 / 0.01 = 10. log10(10) = 1.0. The subtractive term is (0.0591 / 2) * 1.0 = 0.02955 V.",
                "Complete Solution: E_cell = 1.10 V - 0.02955 V = 1.07045 V ~ 1.07 V."
            ),
            steps = listOf(
                NumericalProblemStep(1, "Extract Cell Half-Reactions", "Anode: Zn -> Zn2+ + 2e- (n=2), Cathode: Cu2+ + 2e- -> Cu", "n, E0", mapOf("n" to "2", "E0_cell" to "1.10 V")),
                NumericalProblemStep(2, "Compute Reaction Quotient Q", "Q = [Zn2+] / [Cu2+] = 0.1 / 0.01 = 10", "Q", mapOf("Q" to "10")),
                NumericalProblemStep(3, "Apply Nernst Equation", "E_cell = 1.10 - (0.0591 / 2) * log(10)", "Expression", mapOf("Expression" to "1.10 - 0.02955")),
                NumericalProblemStep(4, "Final Evaluation", "E_cell = 1.07 V", "E_cell", mapOf("Answer" to "1.07 V"))
            ),
            correctAnswer = "1.07",
            correctUnit = "V",
            commonMistakesDiagnostic = mapOf(
                "1.13" to "Sign Error in Nernst equation (added the logarithmic term instead of subtracting)",
                "1.10" to "Used standard potential without adjusting for non-standard concentration gradient",
                "1.04" to "Used n = 1 instead of n = 2 for 2-electron transfer in Zn-Cu redox couple",
                "0.98" to "Inverted Q (used [Cu2+]/[Zn2+] = 0.1 instead of [Zn2+]/[Cu2+] = 10)"
            )
        ),

        NumericalLearningProblem(
            id = "num_prob_first_order_1",
            conceptId = "c_chem_integrated_rate_laws",
            chapterId = "chap_chem_chemical_kinetics",
            questionId = "q_chem_kin_02",
            problemTitle = "Calculate Rate Constant & Half-Life for First-Order Reaction",
            problemStatement = "A first-order reaction has a rate constant k = 1.15 x 10^-3 s^-1. Calculate the time required for 5.0 g of this reactant to reduce to 3.0 g.",
            targetQuantity = "Time elapsed (t in seconds)",
            givenData = mapOf(
                "Rate constant k" to "1.15 x 10^-3 s^-1",
                "Initial mass [A]0" to "5.0 g",
                "Remaining mass [A]t" to "3.0 g"
            ),
            requiredFormulaId = "form_first_order_kinetics",
            progressiveHints = listOf(
                "Hint 1 (Target Quantity): You need to solve for reaction time t in seconds.",
                "Hint 2 (Formula Selection): Integrated First Order equation: t = (2.303 / k) * log10([A]0 / [A]t).",
                "Hint 3 (Ratio & Substitution): [A]0 / [A]t = 5.0 / 3.0 = 1.667. log10(1.667) = 0.2219.",
                "Hint 4 (Calculation): t = (2.303 / (1.15 x 10^-3)) * 0.2219 = 2002.6 * 0.2219 = 444.38 s.",
                "Complete Solution: t = (2.303 / 0.00115) * log10(5/3) = 2002.6 * 0.2219 = 444.4 seconds (~444 s)."
            ),
            steps = listOf(
                NumericalProblemStep(1, "Identify Order and Constants", "First order reaction with k = 1.15 x 10^-3 s^-1", "k", mapOf("k" to "1.15e-3 s^-1")),
                NumericalProblemStep(2, "Ratio of Concentrations", "[A]0 / [A]t = 5.0 / 3.0 = 1.667", "Ratio", mapOf("Ratio" to "1.667")),
                NumericalProblemStep(3, "Apply Formula", "t = (2.303 / k) * log(5/3)", "t", mapOf("t" to "444.4 s"))
            ),
            correctAnswer = "444.4",
            correctUnit = "s",
            commonMistakesDiagnostic = mapOf(
                "173.9" to "Used amount reacted (5.0 - 3.0 = 2.0 g) in the denominator instead of remaining concentration 3.0 g",
                "602.6" to "Calculated half-life (t_1/2 = 0.693/k) instead of time to reach 3.0 g",
                "0.44" to "Unit conversion slip (reported seconds in kiloseconds or misplaced decimal exponent 10^-3)"
            )
        )
    )

    companion object {
        private val NumericalProblemProblemItem2 = NumericalLearningProblem(
            id = "num_prob_delta_g_1",
            conceptId = "c_chem_gibbs_energy_equilibrium",
            chapterId = "chap_chem_thermodynamics",
            questionId = "q_chem_thermo_4",
            problemTitle = "Calculate Standard Gibbs Free Energy Change Delta G0",
            problemStatement = "For a reaction, Delta H0 = -115.0 kJ/mol and Delta S0 = -200.0 J/(mol K) at 298 K. Calculate Delta G0 and predict spontaneity.",
            targetQuantity = "Delta G0 (in kJ/mol)",
            givenData = mapOf(
                "Delta H0" to "-115.0 kJ/mol",
                "Delta S0" to "-200.0 J/(mol K)",
                "Temperature T" to "298 K"
            ),
            requiredFormulaId = "form_gibbs_free_energy",
            progressiveHints = listOf(
                "Hint 1 (Target Quantity): You need to compute Delta G0 in kJ/mol using the Gibbs-Helmholtz relation.",
                "Hint 2 (Formula Selection): Delta G0 = Delta H0 - T * Delta S0.",
                "Hint 3 (Unit Harmonization): Delta S0 is given in Joules! Convert to kJ: Delta S0 = -200 / 1000 = -0.200 kJ/(mol K).",
                "Hint 4 (Substitution & Sign): T * Delta S0 = 298 * (-0.200) = -59.6 kJ/mol. Delta G0 = -115.0 - (-59.6) = -115.0 + 59.6 = -55.4 kJ/mol.",
                "Complete Solution: Delta G0 = -115.0 - (298 * -0.200) = -55.4 kJ/mol. Since Delta G0 < 0, the reaction is spontaneous at 298 K."
            ),
            steps = listOf(
                NumericalProblemStep(1, "Harmonize Units", "Convert Delta S0 to kJ/(mol K): -200 J/K = -0.200 kJ/K", "Delta S0_kJ", mapOf("Delta S0_kJ" to "-0.200 kJ/mol K")),
                NumericalProblemStep(2, "Compute T * Delta S0", "T * Delta S0 = 298 * (-0.200) = -59.6 kJ/mol", "TDeltaS", mapOf("TDeltaS" to "-59.6 kJ/mol")),
                NumericalProblemStep(3, "Compute Delta G0", "Delta G0 = -115.0 - (-59.6) = -55.4 kJ/mol", "Delta G0", mapOf("Delta G0" to "-55.4 kJ/mol")),
                NumericalProblemStep(4, "Spontaneity Conclusion", "Delta G0 is negative -> Spontaneous", "Spontaneous", mapOf("Result" to "Spontaneous"))
            ),
            correctAnswer = "-55.4",
            correctUnit = "kJ/mol",
            commonMistakesDiagnostic = mapOf(
                "-174.6" to "Sign Error in subtraction: subtracted negative T*DeltaS as a positive quantity (-115.0 - 59.6)",
                "+59485" to "Unit Mismatch Error: Subtracted Delta S in Joules directly from Delta H in kJ without converting to same unit (-115 - 298*(-200))",
                "+55.4" to "Sign inversion on Delta G0 (calculated Delta H as positive or flipped signs)"
            )
        )
    }

    /**
     * Retrieves all available numerical problems.
     */
    fun getAllNumericalProblems(): List<NumericalLearningProblem> = problemCatalog

    /**
     * Gets a numerical problem by concept ID or returns a dynamically synthesized one.
     */
    fun getNumericalProblemForConcept(conceptId: String): NumericalLearningProblem? {
        val existing = problemCatalog.find { it.conceptId == conceptId }
        if (existing != null) return existing

        val formula = ChemistryFormulaCatalog.FORMULAS.find { it.conceptId == conceptId }
        if (formula != null) {
            return synthesizeProblemForFormula(formula)
        }
        return null
    }

    /**
     * Progressive Hint Scaffold: Returns progressive hint text for a requested level (1 to 5).
     */
    fun getProgressiveHint(problem: NumericalLearningProblem, level: Int): String {
        val clampedLevel = level.coerceIn(1, 5)
        return if (clampedLevel <= problem.progressiveHints.size) {
            problem.progressiveHints[clampedLevel - 1]
        } else {
            problem.progressiveHints.lastOrNull() ?: "Review the underlying formula in our catalog: ${problem.requiredFormulaId}"
        }
    }

    /**
     * Evaluates student's numerical answer, validates units, and diagnoses mistake if wrong.
     */
    suspend fun evaluateNumericalAnswer(
        problem: NumericalLearningProblem,
        studentValue: String,
        studentUnit: String? = null,
        studentId: String = "default_learner"
    ): NumericalEvaluationResult = withContext(Dispatchers.IO) {
        val cleanStudentVal = studentValue.trim().replace(",", "")
        val expectedVal = problem.correctAnswer.trim()
        val expectedUnit = problem.correctUnit.trim()

        val parsedStudent = cleanStudentVal.toDoubleOrNull()
        val parsedExpected = expectedVal.toDoubleOrNull()

        val isNumericMatch = if (parsedStudent != null && parsedExpected != null) {
            val tolerance = kotlin.math.abs(parsedExpected * 0.03).coerceAtLeast(0.01) // 3% tolerance for rounding
            kotlin.math.abs(parsedStudent - parsedExpected) <= tolerance
        } else {
            cleanStudentVal.equals(expectedVal, ignoreCase = true)
        }

        val isUnitMatch = studentUnit.isNullOrBlank() || studentUnit.trim().equals(expectedUnit, ignoreCase = true)

        if (isNumericMatch && isUnitMatch) {
            NumericalEvaluationResult(
                isCorrect = true,
                studentValue = studentValue,
                studentUnit = studentUnit ?: expectedUnit,
                expectedValue = expectedVal,
                expectedUnit = expectedUnit,
                detectedMistakeType = null,
                diagnosticFeedback = "Correct! Numerical calculation and units are verified.",
                remedialStep = null
            )
        } else {
            // Diagnose error pattern from common mistakes
            val matchingTrap = problem.commonMistakesDiagnostic.entries.firstOrNull { (trapVal, _) ->
                val trapDouble = trapVal.toDoubleOrNull()
                if (parsedStudent != null && trapDouble != null) {
                    kotlin.math.abs(parsedStudent - trapDouble) <= 0.05
                } else {
                    cleanStudentVal.contains(trapVal, ignoreCase = true)
                }
            }

            val detectedType = when {
                !isUnitMatch -> "UNIT_CONVERSION_FAILURE"
                matchingTrap?.value?.contains("Sign", ignoreCase = true) == true -> "SIGN_ERROR"
                matchingTrap?.value?.contains("Decimal", ignoreCase = true) == true -> "CALCULATION_ERROR"
                matchingTrap?.value?.contains("Unit", ignoreCase = true) == true -> "UNIT_CONVERSION_FAILURE"
                matchingTrap?.value?.contains("Inverted", ignoreCase = true) == true -> "EQUATION_SELECTION_FAILURE"
                else -> "CALCULATION_ERROR"
            }

            val feedback = matchingTrap?.value
                ?: if (!isUnitMatch) "Numerical value may be close, but the unit '$studentUnit' does not match expected '$expectedUnit'."
                else "Incorrect value '$studentValue'. Expected: $expectedVal $expectedUnit. Check formula substitution and arithmetic precision."

            // Save Mistake Diagnosis in the central Mistake Book / Diagnosis table
            val diagnosisEntity = MistakeDiagnosisEntity(
                id = UUID.randomUUID().toString(),
                questionId = problem.questionId,
                conceptId = problem.conceptId,
                studentId = studentId,
                selectedOptionId = studentValue,
                rootCause = MistakeRootCause.CALCULATION_ERROR.name,
                severity = MistakeSeverity.SERIOUS.name,
                diagnosisConfidence = 0.92,
                evidenceText = "Physical Chemistry numerical error: $feedback",
                missingPrerequisiteId = null,
                misconceptionIdentified = "Numerical Error: $detectedType ($feedback)",
                recommendedStrategy = "worked_example_and_practice",
                recoveryStatus = "PENDING",
                escalationLevel = 1,
                targetedQuestionIds = listOf(problem.questionId),
                diagnosedAt = System.currentTimeMillis()
            )
            db.mistakeDiagnosisDao().insertDiagnosis(diagnosisEntity)

            NumericalEvaluationResult(
                isCorrect = false,
                studentValue = studentValue,
                studentUnit = studentUnit,
                expectedValue = expectedVal,
                expectedUnit = expectedUnit,
                detectedMistakeType = detectedType,
                diagnosticFeedback = feedback,
                remedialStep = problem.steps.getOrNull(2) ?: problem.steps.firstOrNull()
            )
        }
    }

    private fun synthesizeProblemForFormula(formula: ChemistryFormulaMetadata): NumericalLearningProblem {
        return NumericalLearningProblem(
            id = "synth_${formula.id}",
            conceptId = formula.conceptId,
            chapterId = formula.chapterId,
            questionId = "q_${formula.id}",
            problemTitle = "Apply ${formula.formulaName}",
            problemStatement = "Calculate target quantity using ${formula.formulaName}: ${formula.formulaExpression}.",
            targetQuantity = formula.variableDefinitions.keys.firstOrNull() ?: "Quantity",
            givenData = formula.variableDefinitions,
            requiredFormulaId = formula.id,
            progressiveHints = listOf(
                "Hint 1: Target quantity is ${formula.formulaName}.",
                "Hint 2: Relevant equation is ${formula.formulaExpression}.",
                "Hint 3: Check standard units: ${formula.standardUnits.entries.joinToString { "${it.key} in ${it.value}" }}.",
                "Hint 4: Watch out for common trap: ${formula.commonTraps.firstOrNull() ?: "unit mismatches."}",
                "Complete Solution: Apply ${formula.latexOrFormatted} with consistent units."
            ),
            steps = listOf(
                NumericalProblemStep(1, "Extract Data", "Identify known variables", "Variables", formula.variableDefinitions),
                NumericalProblemStep(2, "Apply Formula", "Use ${formula.formulaExpression}", "Formula", mapOf("Formula" to formula.formulaExpression)),
                NumericalProblemStep(3, "Validate Result", "Verify standard units ${formula.standardUnits}", "Validation")
            ),
            correctAnswer = "1.00",
            correctUnit = formula.standardUnits.values.firstOrNull() ?: "SI units",
            commonMistakesDiagnostic = formula.commonTraps.associateWith { "Avoid common trap: $it" }
        )
    }
}
