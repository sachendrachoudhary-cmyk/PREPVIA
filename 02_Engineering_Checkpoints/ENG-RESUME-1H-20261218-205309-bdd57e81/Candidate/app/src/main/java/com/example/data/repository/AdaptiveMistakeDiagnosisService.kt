package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.MistakeDiagnosisEntity
import com.example.data.model.MistakeRootCause
import com.example.data.model.MistakeSeverity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Phase 2B Mistake Diagnosis & Recovery Engine 2.0 (Steps 4, 20, 21)
 * Analyzes incorrect student attempts, classifies root causes with evidence and confidence,
 * assesses severity, and manages the multi-step recovery pathway.
 */
class AdaptiveMistakeDiagnosisService(
    private val db: AppDatabase,
    private val prerequisiteService: AdaptivePrerequisiteService
) {

    suspend fun diagnoseMistake(
        questionId: String,
        conceptId: String,
        selectedOptionId: String,
        studentId: String = "default_learner",
        confidenceRating: Int = 3
    ): MistakeDiagnosisEntity = withContext(Dispatchers.IO) {
        val question = db.questionDao().getAllQuestionsSync().find { it.id == questionId }
        val options = db.questionOptionDao().getOptionsForQuestionSync(questionId)
        val selectedOption = options.find { it.id == selectedOptionId }
        val correctOption = options.find { it.isCorrect }
        val content = db.conceptContentDao().getLatestContentForConceptSync(conceptId)
        val ncertFacts = db.ncertFactDao().getFactsForConceptSync(conceptId)
        val conceptState = db.learnerConceptStateDao().getConceptState(conceptId, studentId)
        val weakPrereq = prerequisiteService.findEarliestWeakPrerequisite(conceptId, studentId)

        val selectedText = selectedOption?.text?.lowercase() ?: ""
        val explanationText = question?.explanation?.lowercase() ?: ""
        val misconceptions = content?.misconceptions ?: emptyList()

        // 1. Root Cause Classification Engine
        var rootCause = MistakeRootCause.CONCEPT_GAP
        var diagnosisConfidence = 0.85
        var evidence = "Student chose '${selectedOption?.label}: ${selectedOption?.text}'. Standard explanation required."
        var identifiedMisconception: String? = null
        var recommendedStrategy = "fundamental_explanation"

        val isPhysicsConcept = conceptId.contains("phys", ignoreCase = true) || question?.id?.contains("phys", ignoreCase = true) == true
        val isChemistryConcept = (conceptId.contains("chem", ignoreCase = true) && !conceptId.contains("chemical_coord", ignoreCase = true)) ||
                (question?.id?.contains("chem", ignoreCase = true) == true && question?.id?.contains("chemical_coord", ignoreCase = true) != true)
        val isNumericalPattern = selectedText.any { it.isDigit() } || explanationText.contains("calculate") || explanationText.contains("formula")
        if (isPhysicsConcept) {
            val promptText = question?.prompt?.lowercase() ?: ""
            if (promptText.contains("graph") || explanationText.contains("graph") || explanationText.contains("slope") || explanationText.contains("area under")) {
                rootCause = MistakeRootCause.GRAPH_INTERPRETATION_ERROR
                diagnosisConfidence = 0.94
                evidence = "Physics Graph Interpretation Error: Incorrect analysis of slope, intercept, or area under motion curve."
                identifiedMisconception = "Misinterpretation of physical graph kinematics/dynamics"
                recommendedStrategy = "worked_example_and_practice"
            } else if (promptText.contains("diagram") || promptText.contains("fbd") || promptText.contains("free body") || explanationText.contains("free body") || explanationText.contains("normal force") || explanationText.contains("tension")) {
                rootCause = MistakeRootCause.DIAGRAM_INTERPRETATION_ERROR
                diagnosisConfidence = 0.93
                evidence = "Physics Diagram/FBD Error: Misidentified forces or geometry in free-body diagram."
                identifiedMisconception = "Incorrect resolution of forces or vector components in diagram"
                recommendedStrategy = "worked_example_and_practice"
            } else if (selectedText.contains("[m") || selectedText.contains("[l") || selectedText.contains("[t") || explanationText.contains("dimension") || explanationText.contains("homogeneity")) {
                rootCause = MistakeRootCause.DIMENSION_ERROR
                diagnosisConfidence = 0.95
                evidence = "Physics Dimensional Error: Incompatible physical dimensions or violation of principle of homogeneity."
                identifiedMisconception = "Dimensional mismatch or incorrect fundamental power breakdown"
                recommendedStrategy = "fundamental_explanation"
            } else if (explanationText.contains("unit") || selectedText.contains("m/s") || selectedText.contains("km/h") || selectedText.contains("cm") || selectedText.contains("rad") || selectedText.contains("joule") || selectedText.contains("newton")) {
                rootCause = MistakeRootCause.UNIT_ERROR
                diagnosisConfidence = 0.92
                evidence = "Physics Unit Error: Non-SI unit conversion failure or incompatible unit selection."
                identifiedMisconception = "Failure to convert to standard SI units before calculation"
                recommendedStrategy = "worked_example_and_practice"
            } else if (selectedText.startsWith("-") || selectedText.startsWith("+") || explanationText.contains("sign") || explanationText.contains("direction") || explanationText.contains("vector")) {
                rootCause = MistakeRootCause.SIGN_ERROR
                diagnosisConfidence = 0.91
                evidence = "Physics Sign/Vector Error: Sign convention violation or vector direction reversal."
                identifiedMisconception = "Direction or coordinate convention inverted"
                recommendedStrategy = "worked_example_and_practice"
            } else if (promptText.contains("formula of") || promptText.contains("formula for") || explanationText.contains("formula recall") || explanationText.contains("recalled incorrectly")) {
                rootCause = MistakeRootCause.FORMULA_RECALL_ERROR
                diagnosisConfidence = 0.92
                evidence = "Physics Formula Recall Error: Failure to accurately retrieve standard algebraic or vector formula."
                identifiedMisconception = "Incorrect equation remembered for physical law"
                recommendedStrategy = "worked_example_and_practice"
            } else if (explanationText.contains("multi-step") || promptText.contains("successive") || promptText.contains("two stages") || explanationText.contains("two steps")) {
                rootCause = MistakeRootCause.MULTI_STEP_ERROR
                diagnosisConfidence = 0.90
                evidence = "Physics Multi-Step Reasoning Error: Intermediate variable calculation failed before final stage."
                identifiedMisconception = "Breakdown in multi-step problem chaining"
                recommendedStrategy = "worked_example_and_practice"
            } else if (explanationText.contains("formula") || explanationText.contains("theorem") || explanationText.contains("law")) {
                rootCause = MistakeRootCause.FORMULA_APPLICATION_ERROR
                diagnosisConfidence = 0.90
                evidence = "Physics Formula Error: Inapplicable formula selected or variable substitution error."
                identifiedMisconception = "Incorrect equation chosen for physical boundary conditions"
                recommendedStrategy = "worked_example_and_practice"
            } else if (selectedText.any { it.isDigit() } || explanationText.contains("calculate")) {
                rootCause = MistakeRootCause.CALCULATION_ERROR
                diagnosisConfidence = 0.89
                evidence = "Physics Calculation Error: Arithmetic error or numerical precision slip."
                identifiedMisconception = "Numerical calculation error"
                recommendedStrategy = "worked_example_and_practice"
            }
        }
        // Check 0: Chemistry Numerical & Calculation Diagnostics
        else if (isChemistryConcept && isNumericalPattern && (selectedText.contains("j") || selectedText.contains("v") || selectedText.contains("m") || selectedText.contains("k") || selectedText.contains("-") || selectedText.contains("+"))) {
            if (explanationText.contains("unit") || selectedText.contains("cm") || selectedText.contains("ml") || selectedText.contains("litre") || selectedText.contains("kj")) {
                rootCause = MistakeRootCause.CALCULATION_ERROR
                diagnosisConfidence = 0.93
                evidence = "Chemistry Numerical Error: Unit conversion / dimensional analysis error detected in distractor."
                identifiedMisconception = "Unit conversion slip or formula unit mismatch"
                recommendedStrategy = "worked_example_and_practice"
            } else if (selectedText.startsWith("-") || selectedText.startsWith("+") || explanationText.contains("sign") || explanationText.contains("delta")) {
                rootCause = MistakeRootCause.CALCULATION_ERROR
                diagnosisConfidence = 0.91
                evidence = "Chemistry Thermodynamic / Potential Sign Error: Inversion of sign in Gibbs free energy, cell potential, or enthalpy."
                identifiedMisconception = "Sign convention confusion in physical chemistry"
                recommendedStrategy = "worked_example_and_practice"
            } else {
                rootCause = MistakeRootCause.CALCULATION_ERROR
                diagnosisConfidence = 0.89
                evidence = "Chemistry Numerical Slip: Arithmetic calculation or formula substitution error."
                identifiedMisconception = "Numerical calculation error"
                recommendedStrategy = "worked_example_and_practice"
            }
        }
        // Check A: Prerequisite Gap
        else if (weakPrereq != null && (conceptState?.masteryScore ?: 0.0) < 50.0) {
            rootCause = MistakeRootCause.PREREQUISITE_GAP
            diagnosisConfidence = 0.92
            evidence = "Underlying prerequisite concept '${weakPrereq.name}' is unmastered or weak."
            recommendedStrategy = "prerequisite_lesson"
        }
        // Check B: Direct Misconception Match
        else {
            val matchingMisconception = misconceptions.firstOrNull { misc ->
                val mLower = misc.lowercase()
                val keywords = selectedText.split(" ").filter { it.length > 3 }
                keywords.any { mLower.contains(it) }
            }

            if (matchingMisconception != null) {
                rootCause = MistakeRootCause.MISCONCEPTION
                diagnosisConfidence = 0.90
                identifiedMisconception = matchingMisconception
                evidence = "Selected option aligns with common NEET misconception: $matchingMisconception"
                recommendedStrategy = "misconception_correction"
            }
            // Check C: Overconfidence Misconception or Careless Error
            else if (confidenceRating >= 4) {
                if ((conceptState?.masteryScore ?: 0.0) >= 70.0) {
                    rootCause = MistakeRootCause.CARELESS_ERROR
                    diagnosisConfidence = 0.88
                    evidence = "Student has high mastery (>=70%) and indicated high confidence, pointing to a reading/careless slip."
                    recommendedStrategy = "exam_discipline_strategy"
                } else {
                    rootCause = MistakeRootCause.MISCONCEPTION
                    diagnosisConfidence = 0.90
                    identifiedMisconception = "Overconfident selection of incorrect distractor: '$selectedText'"
                    evidence = "Student expressed high confidence ($confidenceRating/5) on an incorrect response, indicating a firmly held misconception."
                    recommendedStrategy = "misconception_correction"
                }
            }
            // Check D: Memory / Recall Failure
            else if (ncertFacts.isNotEmpty() && (conceptState?.retentionScore ?: 100.0) < 50.0) {
                rootCause = MistakeRootCause.MEMORY_FAILURE
                diagnosisConfidence = 0.86
                evidence = "Fact retention decay detected. Low retention score with lapse in specific NCERT factual recall."
                recommendedStrategy = "retrieval_and_revision"
            }
            // Check E: Application / Question Interpretation Failure
            else if (question?.difficulty == "HARD" || question?.difficulty == "VERY_HARD") {
                rootCause = MistakeRootCause.APPLICATION_FAILURE
                diagnosisConfidence = 0.82
                evidence = "High-difficulty synthesis/application question failed despite foundational concept familiarity."
                recommendedStrategy = "worked_example_and_practice"
            }
            // Check F: Insufficient Recall or Low Confidence
            else if (confidenceRating <= 2) {
                rootCause = MistakeRootCause.INSUFFICIENT_RECALL
                diagnosisConfidence = 0.80
                evidence = "Student expressed low confidence (<=2/5) suggesting incomplete factual retrieval."
                recommendedStrategy = "fundamental_explanation"
            }
            // Fallback: Ambiguous / Unknown
            else {
                rootCause = MistakeRootCause.CONCEPT_GAP
                diagnosisConfidence = 0.75
                evidence = "General conceptual gap on key mechanism. Correct statement: ${correctOption?.text ?: question?.explanation}"
                recommendedStrategy = "fundamental_explanation"
            }
        }

        // If confidence is low (< 0.65), fall back to UNKNOWN
        if (diagnosisConfidence < 0.65) {
            rootCause = MistakeRootCause.UNKNOWN
            evidence = "Ambiguous error pattern. Review recommended."
            recommendedStrategy = "fundamental_explanation"
        }

        // 2. Mistake Severity Classification (Step 21)
        val mistakeCount = conceptState?.mistakeCount ?: 0
        val isPyq = question?.id?.contains("pyq", ignoreCase = true) == true
        val severity = when {
            rootCause == MistakeRootCause.PREREQUISITE_GAP || (isPyq && mistakeCount >= 2) -> MistakeSeverity.CRITICAL
            mistakeCount >= 2 || rootCause == MistakeRootCause.MISCONCEPTION ||
                rootCause == MistakeRootCause.DIMENSION_ERROR || rootCause == MistakeRootCause.FORMULA_APPLICATION_ERROR ||
                rootCause == MistakeRootCause.GRAPH_INTERPRETATION_ERROR -> MistakeSeverity.SERIOUS
            rootCause == MistakeRootCause.CONCEPT_GAP || rootCause == MistakeRootCause.APPLICATION_FAILURE ||
                rootCause == MistakeRootCause.UNIT_ERROR || rootCause == MistakeRootCause.SIGN_ERROR ||
                rootCause == MistakeRootCause.DIAGRAM_INTERPRETATION_ERROR || rootCause == MistakeRootCause.MULTI_STEP_ERROR -> MistakeSeverity.MODERATE
            else -> MistakeSeverity.MINOR
        }

        // 3. Find 1-3 Targeted Recovery Questions (Step 20)
        val allConceptQuestions = db.questionDao().getQuestionsForConceptSync(conceptId)
        val candidateQuestionIds = if (allConceptQuestions.isNotEmpty()) {
            allConceptQuestions.map { it.id }
        } else {
            com.example.data.seed.PhysicsBatch1SeedData.getAllQuestions()
                .filter { it.first.conceptId == conceptId }
                .map { it.first.id }
        }
        val targetedQuestions = candidateQuestionIds
            .filter { it != questionId }
            .take(3)

        val diagnosisEntity = MistakeDiagnosisEntity(
            id = UUID.randomUUID().toString(),
            questionId = questionId,
            conceptId = conceptId,
            studentId = studentId,
            selectedOptionId = selectedOptionId,
            rootCause = rootCause.name,
            severity = severity.name,
            diagnosisConfidence = diagnosisConfidence,
            evidenceText = evidence,
            missingPrerequisiteId = weakPrereq?.id,
            misconceptionIdentified = identifiedMisconception,
            recommendedStrategy = recommendedStrategy,
            recoveryStatus = "PENDING",
            escalationLevel = if (severity == MistakeSeverity.CRITICAL) 1 else 0,
            targetedQuestionIds = targetedQuestions,
            diagnosedAt = System.currentTimeMillis(),
            resolvedAt = null
        )

        db.mistakeDiagnosisDao().insertDiagnosis(diagnosisEntity)
        diagnosisEntity
    }

    suspend fun resolveDiagnosis(diagnosisId: String) = withContext(Dispatchers.IO) {
        db.mistakeDiagnosisDao().updateRecoveryStatus(
            id = diagnosisId,
            status = "RESOLVED",
            resolvedAt = System.currentTimeMillis()
        )
    }

    suspend fun escalateDiagnosis(diagnosisId: String) = withContext(Dispatchers.IO) {
        db.mistakeDiagnosisDao().escalateDiagnosis(diagnosisId)
    }
}
