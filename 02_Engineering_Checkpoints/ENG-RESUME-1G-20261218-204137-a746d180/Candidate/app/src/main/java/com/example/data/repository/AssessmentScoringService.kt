package com.example.data.repository

import com.example.data.model.AssessmentAttemptEntity
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentQuestionEntity
import com.example.data.model.ConceptAssessmentMetric
import com.example.data.model.NumericalEvaluationResult
import com.example.data.model.NumericalQuestionMetadata
import com.example.data.model.PhysicalDimension
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.ToleranceConfig
import com.example.data.model.ToleranceType
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.sign

/**
 * Phase 3D.1 / 5D — Assessment Centralized Scoring & Evaluation Service
 *
 * Provides deterministic evaluation for all assessments across Biology, Chemistry, and Physics.
 * Supports:
 * - Standard MCQ option selection matching
 * - Numerical answer evaluation with scientific notation, equivalent representations,
 *   unit awareness, dimensional validation, and configurable tolerance.
 * - Robust NEET scoring safeguards (safe division, zero-score edge cases, NaN/Infinity prevention).
 * - Per-concept metrics and diagnostics.
 */
class AssessmentScoringService {

    data class ScoringOutput(
        val rawScore: Int,
        val maximumMarks: Int,
        val percentage: Double,
        val correctCount: Int,
        val incorrectCount: Int,
        val unattemptedCount: Int,
        val accuracyPct: Double,
        val totalTimeSpentSeconds: Int,
        val conceptMetrics: List<ConceptAssessmentMetric>,
        val weakConceptIds: List<String>,
        val conceptBreakdownJson: String,
        val evaluatedAttempts: List<AssessmentAttemptEntity>
    )

    fun evaluateSession(
        sessionId: String = "",
        definition: AssessmentDefinitionEntity,
        assessmentQuestions: List<AssessmentQuestionEntity>,
        attempts: List<AssessmentAttemptEntity>,
        questionsMap: Map<String, QuestionEntity>,
        optionsMap: Map<String, List<QuestionOptionEntity>>,
        conceptsNameMap: Map<String, String>,
        numericalMetadataMap: Map<String, NumericalQuestionMetadata> = emptyMap()
    ): ScoringOutput {
        val effectiveSessionId = if (sessionId.isNotBlank()) sessionId else (attempts.firstOrNull()?.sessionId ?: "")
        var correctCount = 0
        var incorrectCount = 0
        var unattemptedCount = 0
        var totalScore = 0
        var totalMaxMarks = 0
        var totalTimeSpent = 0

        val attemptsByQuestionId = attempts.associateBy { it.questionId }
        val conceptStats = mutableMapOf<String, MutableConceptStats>()
        val updatedAttempts = mutableListOf<AssessmentAttemptEntity>()

        for (aq in assessmentQuestions) {
            val q = questionsMap[aq.questionId]
            val options = optionsMap[aq.questionId] ?: emptyList()
            val correctOption = options.find { it.isCorrect }
            val attempt = attemptsByQuestionId[aq.questionId]

            val conceptId = if (aq.conceptId.isNotBlank()) aq.conceptId else (q?.conceptId ?: "")
            val stats = conceptStats.getOrPut(conceptId) {
                MutableConceptStats(
                    conceptId = conceptId,
                    conceptTitle = conceptsNameMap[conceptId] ?: "Concept $conceptId"
                )
            }
            stats.totalQuestions++

            val marksForCorrect = if (aq.marks > 0) aq.marks else definition.marksPerQuestion
            val marksForIncorrect = if (aq.negativeMarks >= 0) aq.negativeMarks else definition.negativeMarks
            totalMaxMarks += marksForCorrect

            val selectedOptionId = attempt?.selectedOptionId
            val isAttempted = !selectedOptionId.isNullOrBlank()

            if (!isAttempted) {
                unattemptedCount++
                val newAttempt = (attempt ?: AssessmentAttemptEntity(
                    sessionId = effectiveSessionId,
                    questionId = aq.questionId,
                    conceptId = conceptId
                )).copy(
                    sessionId = effectiveSessionId,
                    isCorrect = false,
                    conceptId = conceptId
                )
                updatedAttempts.add(newAttempt)
            } else {
                stats.attempted++
                val timeSpent = attempt.timeSpentSeconds
                totalTimeSpent += timeSpent

                // 1. Check MCQ option match
                val isOptionMatch = options.isNotEmpty() && (
                    selectedOptionId == correctOption?.id ||
                    (correctOption != null && (
                        selectedOptionId.equals(correctOption.label, ignoreCase = true) ||
                        selectedOptionId.trim().equals(correctOption.text.trim(), ignoreCase = true)
                    ))
                )

                // 2. Check numerical match if metadata exists
                val numMeta = numericalMetadataMap[aq.questionId]
                val isNumericalMatch = if (numMeta != null) {
                    evaluateNumericalAnswer(
                        studentInput = selectedOptionId,
                        metadata = numMeta
                    ).isCorrect
                } else false

                val isCorrect = isOptionMatch || isNumericalMatch

                if (isCorrect) {
                    correctCount++
                    totalScore += marksForCorrect
                    stats.correct++
                } else {
                    incorrectCount++
                    totalScore -= marksForIncorrect
                    stats.incorrect++
                }

                val newAttempt = attempt.copy(
                    sessionId = if (attempt.sessionId.isNotBlank()) attempt.sessionId else effectiveSessionId,
                    isCorrect = isCorrect,
                    conceptId = conceptId
                )
                updatedAttempts.add(newAttempt)
            }
        }

        val totalAttempted = correctCount + incorrectCount
        val rawAccuracy = if (totalAttempted > 0) {
            (correctCount.toDouble() / totalAttempted.toDouble()) * 100.0
        } else {
            0.0
        }
        val accuracyPct = if (rawAccuracy.isNaN() || rawAccuracy.isInfinite()) 0.0 else (if (rawAccuracy == -0.0) 0.0 else rawAccuracy)

        val rawPercentage = if (totalMaxMarks > 0) {
            (totalScore.toDouble() / totalMaxMarks.toDouble()) * 100.0
        } else {
            0.0
        }
        val percentage = if (rawPercentage.isNaN() || rawPercentage.isInfinite()) 0.0 else (if (rawPercentage == -0.0) 0.0 else rawPercentage)

        val conceptMetrics = conceptStats.values.map { cs ->
            val conceptAccuracy = if (cs.attempted > 0) {
                (cs.correct.toDouble() / cs.attempted.toDouble()) * 100.0
            } else {
                0.0
            }
            val needsRemediation = cs.incorrect > 0 || (cs.attempted > 0 && conceptAccuracy < 70.0)
            ConceptAssessmentMetric(
                conceptId = cs.conceptId,
                conceptTitle = cs.conceptTitle,
                totalQuestions = cs.totalQuestions,
                attempted = cs.attempted,
                correct = cs.correct,
                incorrect = cs.incorrect,
                accuracyPct = if (conceptAccuracy.isNaN() || conceptAccuracy.isInfinite()) 0.0 else (if (conceptAccuracy == -0.0) 0.0 else conceptAccuracy),
                needsRemediation = needsRemediation
            )
        }

        val weakConceptIds = conceptMetrics
            .filter { it.needsRemediation }
            .map { it.conceptId }

        // JSON serialization for persistence
        val jsonArray = JSONArray()
        for (m in conceptMetrics) {
            val obj = JSONObject()
            obj.put("conceptId", m.conceptId)
            obj.put("conceptTitle", m.conceptTitle)
            obj.put("totalQuestions", m.totalQuestions)
            obj.put("attempted", m.attempted)
            obj.put("correct", m.correct)
            obj.put("incorrect", m.incorrect)
            obj.put("accuracyPct", m.accuracyPct)
            obj.put("needsRemediation", m.needsRemediation)
            jsonArray.put(obj)
        }

        return ScoringOutput(
            rawScore = totalScore,
            maximumMarks = totalMaxMarks,
            percentage = percentage,
            correctCount = correctCount,
            incorrectCount = incorrectCount,
            unattemptedCount = unattemptedCount,
            accuracyPct = accuracyPct,
            totalTimeSpentSeconds = totalTimeSpent,
            conceptMetrics = conceptMetrics,
            weakConceptIds = weakConceptIds,
            conceptBreakdownJson = jsonArray.toString(),
            evaluatedAttempts = updatedAttempts
        )
    }

    /**
     * Evaluates a student's numerical answer against structured metadata.
     */
    fun evaluateNumericalAnswer(
        studentInput: String,
        metadata: NumericalQuestionMetadata
    ): NumericalEvaluationResult {
        return evaluateNumericalAnswer(
            studentInput = studentInput,
            expectedValue = metadata.correctValue,
            expectedUnit = metadata.expectedUnit,
            toleranceConfig = metadata.toleranceConfig
        )
    }

    /**
     * Core Numerical Evaluation Engine.
     * Parses student input, normalizes scientific notation & signed numbers,
     * validates physical units and dimensional compatibility, and evaluates within tolerance.
     */
    fun evaluateNumericalAnswer(
        studentInput: String,
        expectedValue: Double,
        expectedUnit: String? = null,
        toleranceConfig: ToleranceConfig = ToleranceConfig()
    ): NumericalEvaluationResult {
        val trimmedInput = studentInput.trim()
        val expUnit = expectedUnit?.trim()?.takeIf { it.isNotEmpty() }

        if (trimmedInput.isEmpty()) {
            return NumericalEvaluationResult(
                isCorrect = false,
                studentValue = "",
                studentUnit = null,
                expectedValue = expectedValue.toString(),
                expectedUnit = expUnit ?: "",
                detectedMistakeType = "UNATTEMPTED",
                diagnosticFeedback = "No numerical answer provided.",
                remedialStep = null
            )
        }

        // Parse student numeric value and optional unit
        val parsed = parseUnitAwareAnswer(trimmedInput)
        if (parsed == null) {
            return NumericalEvaluationResult(
                isCorrect = false,
                studentValue = trimmedInput,
                studentUnit = null,
                expectedValue = expectedValue.toString(),
                expectedUnit = expUnit ?: "",
                detectedMistakeType = "CALCULATION_ERROR",
                diagnosticFeedback = "Malformed numeric input: Could not parse '$trimmedInput' into a valid physical value.",
                remedialStep = null
            )
        }

        val (rawStudentNum, rawStudentUnit) = parsed

        // Unit and Dimension Validation
        var normalizedStudentValue = rawStudentNum
        var normalizedExpectedValue = expectedValue

        if (expUnit != null) {
            val expDimInfo = getUnitDimensionInfo(expUnit)
            if (rawStudentUnit != null) {
                val studentDimInfo = getUnitDimensionInfo(rawStudentUnit)
                if (studentDimInfo == null || expDimInfo == null) {
                    if (!rawStudentUnit.equals(expUnit, ignoreCase = true)) {
                        return NumericalEvaluationResult(
                            isCorrect = false,
                            studentValue = rawStudentNum.toString(),
                            studentUnit = rawStudentUnit,
                            expectedValue = expectedValue.toString(),
                            expectedUnit = expUnit,
                            detectedMistakeType = "UNIT_ERROR",
                            diagnosticFeedback = "Unit mismatch: Expected unit '$expUnit', but received '$rawStudentUnit'.",
                            remedialStep = null
                        )
                    }
                } else if (studentDimInfo.dimension != expDimInfo.dimension) {
                    // Incompatible physical dimensions (e.g. Force vs Time, Energy vs Length)
                    return NumericalEvaluationResult(
                        isCorrect = false,
                        studentValue = rawStudentNum.toString(),
                        studentUnit = rawStudentUnit,
                        expectedValue = expectedValue.toString(),
                        expectedUnit = expUnit,
                        detectedMistakeType = "DIMENSION_ERROR",
                        diagnosticFeedback = "Incompatible physical dimensions: Expected ${expDimInfo.dimension.formatDimension()} ($expUnit), but received ${studentDimInfo.dimension.formatDimension()} ($rawStudentUnit).",
                        remedialStep = null
                    )
                } else {
                    // Compatible dimensions: normalize both to base SI
                    normalizedStudentValue = rawStudentNum * studentDimInfo.toBaseSiFactor
                    normalizedExpectedValue = expectedValue * expDimInfo.toBaseSiFactor
                }
            } else {
                normalizedStudentValue = rawStudentNum
                normalizedExpectedValue = expectedValue
            }
        }

        // Tolerance check
        val isCorrect = toleranceConfig.isWithinTolerance(normalizedStudentValue, normalizedExpectedValue)

        if (isCorrect) {
            return NumericalEvaluationResult(
                isCorrect = true,
                studentValue = rawStudentNum.toString(),
                studentUnit = rawStudentUnit,
                expectedValue = expectedValue.toString(),
                expectedUnit = expUnit ?: "",
                detectedMistakeType = null,
                diagnosticFeedback = "Correct numerical answer within accepted tolerance (${toleranceConfig.toleranceType.name}).",
                remedialStep = null
            )
        }

        // Error Diagnosis
        val detectedMistake: String
        val feedback: String

        val absStudent = abs(normalizedStudentValue)
        val absExpected = abs(normalizedExpectedValue)

        if (sign(normalizedStudentValue) != sign(normalizedExpectedValue) && toleranceConfig.isWithinTolerance(absStudent, absExpected)) {
            detectedMistake = "SIGN_ERROR"
            feedback = "Sign convention error: The magnitude is correct, but the sign/direction is reversed."
        } else if (absExpected > 1e-9 && (
            toleranceConfig.isWithinTolerance(absStudent * 10.0, absExpected) ||
            toleranceConfig.isWithinTolerance(absStudent * 100.0, absExpected) ||
            toleranceConfig.isWithinTolerance(absStudent * 1000.0, absExpected) ||
            toleranceConfig.isWithinTolerance(absStudent / 10.0, absExpected) ||
            toleranceConfig.isWithinTolerance(absStudent / 100.0, absExpected) ||
            toleranceConfig.isWithinTolerance(absStudent / 1000.0, absExpected)
        )) {
            detectedMistake = "UNIT_ERROR"
            feedback = "Decimal order of magnitude error (10^x factor): Check SI metric prefix or decimal shift."
        } else {
            detectedMistake = "CALCULATION_ERROR"
            feedback = "Numerical calculation error: Value '$rawStudentNum' differs from expected '$expectedValue' beyond tolerance."
        }

        return NumericalEvaluationResult(
            isCorrect = false,
            studentValue = rawStudentNum.toString(),
            studentUnit = rawStudentUnit,
            expectedValue = expectedValue.toString(),
            expectedUnit = expUnit ?: "",
            detectedMistakeType = detectedMistake,
            diagnosticFeedback = feedback,
            remedialStep = null
        )
    }

    /**
     * Parses numeric value with full support for:
     * - standard decimal & integer: 2, 2.0, 2.00, -5, +10
     * - standard exponential scientific: 2e3, 2.5E-4
     * - text scientific: 2 x 10^3, 2 * 10^3, 2 × 10³
     */
    fun parseNumericalValue(raw: String): Double? {
        val parsed = parseUnitAwareAnswer(raw)
        return parsed?.first
    }

    /**
     * Splits raw input into (numericValue, unitSymbol).
     * Handles signed numbers, spaces, scientific notation, and trailing units.
     */
    fun parseUnitAwareAnswer(raw: String): Pair<Double, String?>? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null

        val s = trimmed
            .replace('−', '-')
            .replace('×', 'x')
            .replace('*', 'x')

        // 1. Pure numeric check
        val pureNum = parsePureNumeric(s)
        if (pureNum != null) {
            return Pair(pureNum, null)
        }

        // 2. Regex for number + unit
        val unitPattern = Regex("""^([+-]?\s*\d+(?:\.\d+)?(?:\s*(?:[eE][+-]?\d+|x\s*10\^?[+-]?\d+|x\s*10[⁰¹²³⁴⁵⁶⁷⁸⁹⁺⁻]+))?)\s*([a-zA-Z°μÅ/^\-²³⁰¹⁴⁵⁶⁷⁸⁹]+.*)$""")
        val match = unitPattern.find(s)
        if (match != null) {
            val numPart = match.groupValues[1].trim()
            val unitPart = match.groupValues[2].trim()
            val num = parsePureNumeric(numPart)
            if (num != null && unitPart.isNotEmpty()) {
                return Pair(num, unitPart)
            }
        }

        // 3. Fallback: find first non-exponential letter
        val firstLetterIdx = s.indexOfFirst { it.isLetter() && it != 'e' && it != 'E' && it != 'x' }
        if (firstLetterIdx > 0) {
            val numPart = s.substring(0, firstLetterIdx).trim()
            val unitPart = s.substring(firstLetterIdx).trim()
            val num = parsePureNumeric(numPart)
            if (num != null && unitPart.isNotEmpty()) {
                return Pair(num, unitPart)
            }
        }

        return null
    }

    private fun parsePureNumeric(raw: String): Double? {
        val clean = raw.replace(" ", "").trim()
        if (clean.isEmpty()) return null

        val x10Regex = Regex("""^([+-]?\d*\.?\d+)?(?:(?:x|\*|×)?10\^?([+-]?\d+)|(?:x|\*|×)?10([⁰¹²³⁴⁵⁶⁷⁸⁹⁺⁻]+))$""", RegexOption.IGNORE_CASE)
        val match = x10Regex.find(clean)
        if (match != null) {
            val mantissaStr = match.groupValues[1]
            val mantissa = when (mantissaStr) {
                "", "+" -> 1.0
                "-" -> -1.0
                else -> mantissaStr.toDoubleOrNull() ?: 1.0
            }
            val exponent = if (match.groupValues[2].isNotEmpty()) {
                match.groupValues[2].toIntOrNull() ?: return null
            } else if (match.groupValues[3].isNotEmpty()) {
                parseSuperscriptExponent(match.groupValues[3]) ?: return null
            } else {
                return null
            }
            val res = mantissa * Math.pow(10.0, exponent.toDouble())
            return if (res.isNaN() || res.isInfinite()) null else (if (res == -0.0) 0.0 else res)
        }

        return try {
            val v = clean.toDouble()
            if (v.isNaN() || v.isInfinite()) null else (if (v == -0.0) 0.0 else v)
        } catch (e: Exception) {
            null
        }
    }

    private fun parseSuperscriptExponent(s: String): Int? {
        var isNegative = false
        val digits = StringBuilder()
        for (ch in s) {
            when (ch) {
                '⁻', '-' -> isNegative = true
                '⁺', '+' -> {}
                '⁰' -> digits.append('0')
                '¹' -> digits.append('1')
                '²' -> digits.append('2')
                '³' -> digits.append('3')
                '⁴' -> digits.append('4')
                '⁵' -> digits.append('5')
                '⁶' -> digits.append('6')
                '⁷' -> digits.append('7')
                '⁸' -> digits.append('8')
                '⁹' -> digits.append('9')
                else -> return null
            }
        }
        if (digits.isEmpty()) return null
        val v = digits.toString().toIntOrNull() ?: return null
        return if (isNegative) -v else v
    }

    data class UnitDimensionInfo(
        val dimension: PhysicalDimension,
        val toBaseSiFactor: Double
    )

    private fun getUnitDimensionInfo(unitStr: String): UnitDimensionInfo? {
        val normalizedUnit = unitStr.trim().lowercase()
            .replace(" ", "")
            .replace("^", "")

        return when (normalizedUnit) {
            // Length [L] -> m
            "m", "meter", "meters", "metre", "metres" -> UnitDimensionInfo(PhysicalDimension.LENGTH, 1.0)
            "km", "kilometer", "kilometres" -> UnitDimensionInfo(PhysicalDimension.LENGTH, 1000.0)
            "cm", "centimeter", "centimetres" -> UnitDimensionInfo(PhysicalDimension.LENGTH, 0.01)
            "mm", "millimeter", "millimetres" -> UnitDimensionInfo(PhysicalDimension.LENGTH, 0.001)
            "nm", "nanometer" -> UnitDimensionInfo(PhysicalDimension.LENGTH, 1e-9)
            "pm", "picometer" -> UnitDimensionInfo(PhysicalDimension.LENGTH, 1e-12)
            "å", "angstrom" -> UnitDimensionInfo(PhysicalDimension.LENGTH, 1e-10)

            // Mass [M] -> kg
            "kg", "kilogram", "kilograms" -> UnitDimensionInfo(PhysicalDimension.MASS, 1.0)
            "g", "gram", "grams" -> UnitDimensionInfo(PhysicalDimension.MASS, 0.001)
            "mg", "milligram", "milligrams" -> UnitDimensionInfo(PhysicalDimension.MASS, 1e-6)

            // Time [T] -> s
            "s", "sec", "second", "seconds" -> UnitDimensionInfo(PhysicalDimension.TIME, 1.0)
            "ms", "millisecond" -> UnitDimensionInfo(PhysicalDimension.TIME, 0.001)
            "min", "minute", "minutes" -> UnitDimensionInfo(PhysicalDimension.TIME, 60.0)
            "h", "hr", "hour", "hours" -> UnitDimensionInfo(PhysicalDimension.TIME, 3600.0)

            // Velocity [LT⁻¹] -> m/s
            "m/s", "ms-1", "msec-1", "m/sec" -> UnitDimensionInfo(PhysicalDimension.VELOCITY, 1.0)
            "km/h", "km/hr", "kmh-1" -> UnitDimensionInfo(PhysicalDimension.VELOCITY, 1.0 / 3.6)
            "cm/s", "cms-1" -> UnitDimensionInfo(PhysicalDimension.VELOCITY, 0.01)

            // Acceleration [LT⁻²] -> m/s²
            "m/s2", "m/s²", "ms-2" -> UnitDimensionInfo(PhysicalDimension.ACCELERATION, 1.0)
            "cm/s2", "cm/s²", "cms-2" -> UnitDimensionInfo(PhysicalDimension.ACCELERATION, 0.01)

            // Force [MLT⁻²] -> N
            "n", "newton", "newtons" -> UnitDimensionInfo(PhysicalDimension.FORCE, 1.0)
            "kn" -> UnitDimensionInfo(PhysicalDimension.FORCE, 1000.0)
            "mn" -> UnitDimensionInfo(PhysicalDimension.FORCE, 0.001)
            "dyne" -> UnitDimensionInfo(PhysicalDimension.FORCE, 1e-5)

            // Energy & Work [ML²T⁻²] -> J
            "j", "joule", "joules" -> UnitDimensionInfo(PhysicalDimension.WORK_ENERGY, 1.0)
            "kj" -> UnitDimensionInfo(PhysicalDimension.WORK_ENERGY, 1000.0)
            "mj" -> UnitDimensionInfo(PhysicalDimension.WORK_ENERGY, 1e6)
            "cal", "calorie", "calories" -> UnitDimensionInfo(PhysicalDimension.WORK_ENERGY, 4.184)
            "kcal" -> UnitDimensionInfo(PhysicalDimension.WORK_ENERGY, 4184.0)
            "ev" -> UnitDimensionInfo(PhysicalDimension.WORK_ENERGY, 1.602176634e-19)
            "mev" -> UnitDimensionInfo(PhysicalDimension.WORK_ENERGY, 1.602176634e-13)

            // Power [ML²T⁻³] -> W
            "w", "watt", "watts" -> UnitDimensionInfo(PhysicalDimension.POWER, 1.0)
            "kw" -> UnitDimensionInfo(PhysicalDimension.POWER, 1000.0)
            "mw" -> UnitDimensionInfo(PhysicalDimension.POWER, 1e6)
            "hp" -> UnitDimensionInfo(PhysicalDimension.POWER, 746.0)

            // Pressure [ML⁻¹T⁻²] -> Pa
            "pa", "pascal" -> UnitDimensionInfo(PhysicalDimension.PRESSURE, 1.0)
            "kpa" -> UnitDimensionInfo(PhysicalDimension.PRESSURE, 1000.0)
            "mpa" -> UnitDimensionInfo(PhysicalDimension.PRESSURE, 1e6)
            "atm" -> UnitDimensionInfo(PhysicalDimension.PRESSURE, 101325.0)
            "bar" -> UnitDimensionInfo(PhysicalDimension.PRESSURE, 100000.0)
            "n/m2", "n/m²" -> UnitDimensionInfo(PhysicalDimension.PRESSURE, 1.0)

            // Frequency [T⁻¹] -> Hz
            "hz", "hertz", "s-1" -> UnitDimensionInfo(PhysicalDimension.FREQUENCY, 1.0)
            "khz" -> UnitDimensionInfo(PhysicalDimension.FREQUENCY, 1000.0)
            "mhz" -> UnitDimensionInfo(PhysicalDimension.FREQUENCY, 1e6)

            // Electric Current [A] -> A
            "a", "amp", "ampere", "amperes" -> UnitDimensionInfo(PhysicalDimension.CURRENT, 1.0)
            "ma" -> UnitDimensionInfo(PhysicalDimension.CURRENT, 0.001)

            // Electric Potential [ML²T⁻³A⁻¹] -> V
            "v", "volt", "volts" -> UnitDimensionInfo(PhysicalDimension.VOLTAGE, 1.0)
            "mv" -> UnitDimensionInfo(PhysicalDimension.VOLTAGE, 0.001)
            "kv" -> UnitDimensionInfo(PhysicalDimension.VOLTAGE, 1000.0)

            // Dimensionless
            "rad", "radian", "deg", "degree", "°", "%", "sr", "steradian" -> UnitDimensionInfo(PhysicalDimension.DIMENSIONLESS, 1.0)

            else -> null
        }
    }

    private data class MutableConceptStats(
        val conceptId: String,
        val conceptTitle: String,
        var totalQuestions: Int = 0,
        var attempted: Int = 0,
        var correct: Int = 0,
        var incorrect: Int = 0
    )
}
