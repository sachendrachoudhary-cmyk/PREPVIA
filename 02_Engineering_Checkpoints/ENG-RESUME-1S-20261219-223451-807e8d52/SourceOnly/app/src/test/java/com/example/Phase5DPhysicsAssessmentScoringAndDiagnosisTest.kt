package com.example

import com.example.data.model.AssessmentAttemptEntity
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentQuestionEntity
import com.example.data.model.MistakeRootCause
import com.example.data.model.MistakeSeverity
import com.example.data.model.NumericalAnswerType
import com.example.data.model.NumericalQuestionMetadata
import com.example.data.model.PhysicalDimension
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.ToleranceConfig
import com.example.data.model.ToleranceType
import com.example.data.repository.AssessmentScoringService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Phase 5D — Physics Assessment Scoring & Diagnosis Verification Test Suite
 *
 * Verifies:
 * 1. ToleranceConfig logic across EXACT_INTEGER, EXACT_DECIMAL, ABSOLUTE_DELTA, RELATIVE_PERCENT
 * 2. Robust scientific notation and numerical parsing
 * 3. UnitAwareAnswer normalization across SI and derived units
 * 4. Dimensional analysis & incompatible dimension rejection (DIMENSION_ERROR)
 * 5. Physics mistake root cause classification (SIGN_ERROR, UNIT_ERROR, CALCULATION_ERROR, etc.)
 * 6. Full AssessmentScoringService evaluation session integrating both MCQ and numerical questions
 * 7. Scoring safeguards: zero division, -0.0 handling, NaN/Infinity prevention
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase5DPhysicsAssessmentScoringAndDiagnosisTest {

    private lateinit var scoringService: AssessmentScoringService

    @Before
    fun setUp() {
        scoringService = AssessmentScoringService()
    }

    // -------------------------------------------------------------------------
    // 1. ToleranceConfig Verification
    // -------------------------------------------------------------------------

    @Test
    fun testExactIntegerTolerance() {
        val config = ToleranceConfig(toleranceType = ToleranceType.EXACT_INTEGER)
        assertTrue("Exact integer 25 matches 25", config.isWithinTolerance(25.0, 25.0))
        assertTrue("Exact integer 25.00001 matches 25 within epsilon", config.isWithinTolerance(25.00001, 25.0))
        assertFalse("Integer 25 does not match 26", config.isWithinTolerance(26.0, 25.0))
        assertFalse("Integer 25 does not match 25.5", config.isWithinTolerance(25.5, 25.0))
    }

    @Test
    fun testExactDecimalTolerance() {
        val config = ToleranceConfig(toleranceType = ToleranceType.EXACT_DECIMAL, allowedDelta = 0.001)
        assertTrue("Exact decimal 9.8 matches 9.8", config.isWithinTolerance(9.8, 9.8))
        assertTrue("Decimal 9.8005 matches 9.8 within 0.001 delta", config.isWithinTolerance(9.8005, 9.8))
        assertFalse("Decimal 9.805 exceeds 0.001 delta", config.isWithinTolerance(9.805, 9.8))
    }

    @Test
    fun testAbsoluteDeltaTolerance() {
        val config = ToleranceConfig(toleranceType = ToleranceType.ABSOLUTE_DELTA, allowedDelta = 0.5)
        assertTrue("Value 10.5 matches 10.0 with delta 0.5", config.isWithinTolerance(10.5, 10.0))
        assertTrue("Value 9.5 matches 10.0 with delta 0.5", config.isWithinTolerance(9.5, 10.0))
        assertTrue("Value 10.0 matches 10.0 exactly", config.isWithinTolerance(10.0, 10.0))
        assertFalse("Value 10.6 exceeds delta 0.5", config.isWithinTolerance(10.6, 10.0))
        assertFalse("Value 9.4 exceeds delta 0.5", config.isWithinTolerance(9.4, 10.0))
    }

    @Test
    fun testRelativePercentTolerance() {
        val config = ToleranceConfig(toleranceType = ToleranceType.RELATIVE_PERCENT, allowedPercent = 2.0)
        assertTrue("100 matches 100", config.isWithinTolerance(100.0, 100.0))
        assertTrue("102 is within 2%", config.isWithinTolerance(102.0, 100.0))
        assertTrue("98 is within 2%", config.isWithinTolerance(98.0, 100.0))
        assertFalse("103 exceeds 2%", config.isWithinTolerance(103.0, 100.0))
        assertFalse("97 exceeds 2%", config.isWithinTolerance(97.0, 100.0))
    }

    @Test
    fun testToleranceWithZeroExpectedValue() {
        val configPercent = ToleranceConfig(toleranceType = ToleranceType.RELATIVE_PERCENT, allowedPercent = 2.0)
        assertTrue("0.0 matches 0.0 in relative percent", configPercent.isWithinTolerance(0.0, 0.0))
        assertFalse("5.0 does not match 0.0 in relative percent", configPercent.isWithinTolerance(5.0, 0.0))

        val configDelta = ToleranceConfig(toleranceType = ToleranceType.ABSOLUTE_DELTA, allowedDelta = 0.1)
        assertTrue("0.05 matches 0.0 with delta 0.1", configDelta.isWithinTolerance(0.05, 0.0))
        assertFalse("0.15 does not match 0.0 with delta 0.1", configDelta.isWithinTolerance(0.15, 0.0))
    }

    @Test
    fun testToleranceEdgeCasesNaNAndInfinity() {
        val config = ToleranceConfig(toleranceType = ToleranceType.RELATIVE_PERCENT, allowedPercent = 2.0)
        assertFalse("NaN rejected", config.isWithinTolerance(Double.NaN, 10.0))
        assertFalse("Expected NaN rejected", config.isWithinTolerance(10.0, Double.NaN))
        assertFalse("Positive Infinity rejected", config.isWithinTolerance(Double.POSITIVE_INFINITY, 10.0))
        assertFalse("Negative Infinity rejected", config.isWithinTolerance(Double.NEGATIVE_INFINITY, 10.0))
    }

    // -------------------------------------------------------------------------
    // 2. Numerical Parsing & Scientific Notation
    // -------------------------------------------------------------------------

    @Test
    fun testParseStandardDecimalsAndIntegers() {
        assertEquals(25.0, scoringService.parseNumericalValue("25")!!, 1e-6)
        assertEquals(10.5, scoringService.parseNumericalValue("10.5")!!, 1e-6)
        assertEquals(-4.2, scoringService.parseNumericalValue("-4.2")!!, 1e-6)
        assertEquals(0.0, scoringService.parseNumericalValue("0")!!, 1e-6)
        assertEquals(0.0, scoringService.parseNumericalValue("-0.0")!!, 1e-6)
        assertEquals(15.0, scoringService.parseNumericalValue("+15")!!, 1e-6)
    }

    @Test
    fun testParseExponentialNotation() {
        assertEquals(2000.0, scoringService.parseNumericalValue("2e3")!!, 1e-6)
        assertEquals(2000.0, scoringService.parseNumericalValue("2E3")!!, 1e-6)
        assertEquals(0.00025, scoringService.parseNumericalValue("2.5e-4")!!, 1e-9)
        assertEquals(150.0, scoringService.parseNumericalValue("+1.5e2")!!, 1e-6)
        assertEquals(-320.0, scoringService.parseNumericalValue("-3.2e+2")!!, 1e-6)
    }

    @Test
    fun testParseMultiplicativeScientificNotation() {
        assertEquals(2000.0, scoringService.parseNumericalValue("2 x 10^3")!!, 1e-6)
        assertEquals(2000.0, scoringService.parseNumericalValue("2 * 10^3")!!, 1e-6)
        assertEquals(0.00025, scoringService.parseNumericalValue("2.5 x 10^-4")!!, 1e-9)
        assertEquals(1000.0, scoringService.parseNumericalValue("10^3")!!, 1e-6)
        assertEquals(0.001, scoringService.parseNumericalValue("10^-3")!!, 1e-6)
        assertEquals(-2000.0, scoringService.parseNumericalValue("-2 x 10^3")!!, 1e-6)
    }

    @Test
    fun testParseUnicodeSuperscriptScientificNotation() {
        assertEquals(2000.0, scoringService.parseNumericalValue("2 × 10³")!!, 1e-6)
        assertEquals(0.00025, scoringService.parseNumericalValue("2.5 × 10⁻⁴")!!, 1e-9)
        assertEquals(6022000.0, scoringService.parseNumericalValue("6.022 × 10⁶")!!, 1.0)
    }

    @Test
    fun testParseMalformedInputsReturnGracefully() {
        assertNull(scoringService.parseNumericalValue(""))
        assertNull(scoringService.parseNumericalValue("   "))
        assertNull(scoringService.parseNumericalValue("abc"))
        assertNull(scoringService.parseNumericalValue("1.2.3.4"))
        assertNull(scoringService.parseNumericalValue("++5"))
        assertNull(scoringService.parseNumericalValue("--10"))
    }

    // -------------------------------------------------------------------------
    // 3. Unit-Aware Normalization & Dimensional Analysis
    // -------------------------------------------------------------------------

    @Test
    fun testEquivalentUnitConversionsWorkEnergy() {
        val resultKj = scoringService.evaluateNumericalAnswer(
            studentInput = "2 kJ",
            expectedValue = 2000.0,
            expectedUnit = "J",
            toleranceConfig = ToleranceConfig(ToleranceType.RELATIVE_PERCENT, allowedPercent = 1.0)
        )
        assertTrue("2 kJ is equivalent to 2000 J", resultKj.isCorrect)
        assertNull(resultKj.detectedMistakeType)

        val resultJoules = scoringService.evaluateNumericalAnswer(
            studentInput = "2000 J",
            expectedValue = 2.0,
            expectedUnit = "kJ",
            toleranceConfig = ToleranceConfig(ToleranceType.RELATIVE_PERCENT, allowedPercent = 1.0)
        )
        assertTrue("2000 J is equivalent to 2 kJ", resultJoules.isCorrect)
    }

    @Test
    fun testEquivalentUnitConversionsLengthAndVelocity() {
        val resultCm = scoringService.evaluateNumericalAnswer(
            studentInput = "50 cm",
            expectedValue = 0.5,
            expectedUnit = "m",
            toleranceConfig = ToleranceConfig(ToleranceType.RELATIVE_PERCENT, allowedPercent = 1.0)
        )
        assertTrue("50 cm is equivalent to 0.5 m", resultCm.isCorrect)

        val resultVelocity = scoringService.evaluateNumericalAnswer(
            studentInput = "36 km/h",
            expectedValue = 10.0,
            expectedUnit = "m/s",
            toleranceConfig = ToleranceConfig(ToleranceType.RELATIVE_PERCENT, allowedPercent = 1.0)
        )
        assertTrue("36 km/h is equivalent to 10 m/s", resultVelocity.isCorrect)
    }

    @Test
    fun testIncompatiblePhysicalDimensionsRejected() {
        // Expected Force [MLT⁻²] in N, student provides Time in seconds
        val result = scoringService.evaluateNumericalAnswer(
            studentInput = "20 s",
            expectedValue = 20.0,
            expectedUnit = "N",
            toleranceConfig = ToleranceConfig(ToleranceType.RELATIVE_PERCENT, allowedPercent = 2.0)
        )
        assertFalse("Force and Time are dimensionally incompatible", result.isCorrect)
        assertEquals("DIMENSION_ERROR", result.detectedMistakeType)
        assertTrue("Feedback mentions dimensions", result.diagnosticFeedback.contains("Incompatible physical dimensions"))
    }

    @Test
    fun testEnergyVsLengthIncompatibleDimensions() {
        val result = scoringService.evaluateNumericalAnswer(
            studentInput = "100 m",
            expectedValue = 100.0,
            expectedUnit = "J",
            toleranceConfig = ToleranceConfig(ToleranceType.RELATIVE_PERCENT, allowedPercent = 2.0)
        )
        assertFalse("Energy and Length are incompatible", result.isCorrect)
        assertEquals("DIMENSION_ERROR", result.detectedMistakeType)
    }

    // -------------------------------------------------------------------------
    // 4. Mistake Diagnosis: Sign, Unit, and Calculation Errors
    // -------------------------------------------------------------------------

    @Test
    fun testSignErrorDiagnosis() {
        val result = scoringService.evaluateNumericalAnswer(
            studentInput = "-10 m/s",
            expectedValue = 10.0,
            expectedUnit = "m/s",
            toleranceConfig = ToleranceConfig(ToleranceType.ABSOLUTE_DELTA, allowedDelta = 0.2)
        )
        assertFalse("Reversed sign is incorrect", result.isCorrect)
        assertEquals("SIGN_ERROR", result.detectedMistakeType)
        assertTrue("Feedback mentions sign error", result.diagnosticFeedback.contains("Sign convention error"))
    }

    @Test
    fun testUnitErrorOrderOfMagnitudeDiagnosis() {
        // Student answered 200 J instead of 2000 J (off by factor of 10)
        val result = scoringService.evaluateNumericalAnswer(
            studentInput = "200 J",
            expectedValue = 2000.0,
            expectedUnit = "J",
            toleranceConfig = ToleranceConfig(ToleranceType.RELATIVE_PERCENT, allowedPercent = 2.0)
        )
        assertFalse("200 J is incorrect for 2000 J", result.isCorrect)
        assertEquals("UNIT_ERROR", result.detectedMistakeType)
        assertTrue("Feedback mentions order of magnitude", result.diagnosticFeedback.contains("order of magnitude"))
    }

    @Test
    fun testCalculationErrorDiagnosis() {
        val result = scoringService.evaluateNumericalAnswer(
            studentInput = "17.4 m/s",
            expectedValue = 25.0,
            expectedUnit = "m/s",
            toleranceConfig = ToleranceConfig(ToleranceType.RELATIVE_PERCENT, allowedPercent = 2.0)
        )
        assertFalse("17.4 is incorrect for 25.0", result.isCorrect)
        assertEquals("CALCULATION_ERROR", result.detectedMistakeType)
    }

    @Test
    fun testUnattemptedNumericalAnswer() {
        val result = scoringService.evaluateNumericalAnswer(
            studentInput = "   ",
            expectedValue = 50.0,
            expectedUnit = "N"
        )
        assertFalse(result.isCorrect)
        assertEquals("UNATTEMPTED", result.detectedMistakeType)
    }

    // -------------------------------------------------------------------------
    // 5. Numerical Question Metadata Evaluation
    // -------------------------------------------------------------------------

    @Test
    fun testEvaluateWithNumericalMetadata() {
        val metadata = NumericalQuestionMetadata(
            questionId = "q_phys_num_01",
            conceptId = "c_phys_work_01",
            chapterId = "chap_phys_work",
            problemStatement = "A force of 10 N displaces an object by 5 m in the direction of force. Calculate work done.",
            givenValues = mapOf("F" to "10 N", "d" to "5 m"),
            requiredQuantity = "Work",
            expectedUnit = "J",
            correctValue = 50.0,
            toleranceConfig = ToleranceConfig(ToleranceType.RELATIVE_PERCENT, allowedPercent = 2.0),
            answerType = NumericalAnswerType.DECIMAL
        )

        val correctAttempt = scoringService.evaluateNumericalAnswer("50 J", metadata)
        assertTrue("50 J is correct", correctAttempt.isCorrect)

        val correctWithoutUnit = scoringService.evaluateNumericalAnswer("50", metadata)
        assertTrue("50 without unit is also accepted within tolerance", correctWithoutUnit.isCorrect)

        val incorrectAttempt = scoringService.evaluateNumericalAnswer("40 J", metadata)
        assertFalse("40 J is incorrect", incorrectAttempt.isCorrect)
        assertEquals("CALCULATION_ERROR", incorrectAttempt.detectedMistakeType)
    }

    // -------------------------------------------------------------------------
    // 6. Full Session Evaluation Integrating MCQ and Numerical Questions
    // -------------------------------------------------------------------------

    @Test
    fun testEvaluateSessionWithMcqAndNumericalPhysics() {
        val definition = AssessmentDefinitionEntity(
            id = "test_def_phys",
            title = "Physics Mixed Assessment",
            marksPerQuestion = 4,
            negativeMarks = 1
        )

        val questions = listOf(
            AssessmentQuestionEntity(
                id = "aq1",
                assessmentId = "test_def_phys",
                questionId = "q_mcq_1",
                conceptId = "c_phys_kinematics",
                orderIndex = 1
            ),
            AssessmentQuestionEntity(
                id = "aq2",
                assessmentId = "test_def_phys",
                questionId = "q_num_2",
                conceptId = "c_phys_work",
                orderIndex = 2
            ),
            AssessmentQuestionEntity(
                id = "aq3",
                assessmentId = "test_def_phys",
                questionId = "q_num_3",
                conceptId = "c_phys_gravitation",
                orderIndex = 3
            )
        )

        val questionsMap = mapOf(
            "q_mcq_1" to QuestionEntity(
                id = "q_mcq_1",
                conceptId = "c_phys_kinematics",
                prompt = "Slope of v-t graph represents:",
                explanation = "Slope of v-t graph represents acceleration.",
                difficulty = "Easy"
            ),
            "q_num_2" to QuestionEntity(
                id = "q_num_2",
                conceptId = "c_phys_work",
                prompt = "Calculate work done:",
                explanation = "Work done equals force times displacement.",
                difficulty = "Medium"
            ),
            "q_num_3" to QuestionEntity(
                id = "q_num_3",
                conceptId = "c_phys_gravitation",
                prompt = "Calculate gravitational force:",
                explanation = "Gravitational force follows inverse square law.",
                difficulty = "Hard"
            )
        )

        val optionsMap = mapOf(
            "q_mcq_1" to listOf(
                QuestionOptionEntity(id = "opt1_a", questionId = "q_mcq_1", label = "A", text = "Acceleration", isCorrect = true),
                QuestionOptionEntity(id = "opt1_b", questionId = "q_mcq_1", label = "B", text = "Velocity", isCorrect = false)
            )
        )

        val numericalMap = mapOf(
            "q_num_2" to NumericalQuestionMetadata(
                questionId = "q_num_2",
                conceptId = "c_phys_work",
                chapterId = "chap_phys_work",
                problemStatement = "Calculate work done:",
                givenValues = emptyMap(),
                requiredQuantity = "Work",
                expectedUnit = "J",
                correctValue = 100.0,
                toleranceConfig = ToleranceConfig(ToleranceType.RELATIVE_PERCENT, allowedPercent = 2.0)
            ),
            "q_num_3" to NumericalQuestionMetadata(
                questionId = "q_num_3",
                conceptId = "c_phys_gravitation",
                chapterId = "chap_phys_grav",
                problemStatement = "Calculate force:",
                givenValues = emptyMap(),
                requiredQuantity = "Force",
                expectedUnit = "N",
                correctValue = 50.0,
                toleranceConfig = ToleranceConfig(ToleranceType.RELATIVE_PERCENT, allowedPercent = 2.0)
            )
        )

        // Attempt:
        // q_mcq_1: correct (opt1_a) -> +4 marks
        // q_num_2: correct ("0.1 kJ" = 100 J) -> +4 marks
        // q_num_3: incorrect ("-50 N" - sign error) -> -1 mark
        val attempts = listOf(
            AssessmentAttemptEntity(sessionId = "sess_01", questionId = "q_mcq_1", selectedOptionId = "opt1_a", timeSpentSeconds = 30),
            AssessmentAttemptEntity(sessionId = "sess_01", questionId = "q_num_2", selectedOptionId = "0.1 kJ", timeSpentSeconds = 45),
            AssessmentAttemptEntity(sessionId = "sess_01", questionId = "q_num_3", selectedOptionId = "-50 N", timeSpentSeconds = 60)
        )

        val conceptsNameMap = mapOf(
            "c_phys_kinematics" to "Kinematics",
            "c_phys_work" to "Work and Energy",
            "c_phys_gravitation" to "Gravitation"
        )

        val output = scoringService.evaluateSession(
            sessionId = "sess_01",
            definition = definition,
            assessmentQuestions = questions,
            attempts = attempts,
            questionsMap = questionsMap,
            optionsMap = optionsMap,
            conceptsNameMap = conceptsNameMap,
            numericalMetadataMap = numericalMap
        )

        assertEquals("2 correct out of 3", 2, output.correctCount)
        assertEquals("1 incorrect", 1, output.incorrectCount)
        assertEquals("0 unattempted", 0, output.unattemptedCount)
        assertEquals("Raw score: 4 + 4 - 1 = 7", 7, output.rawScore)
        assertEquals("Max marks: 12", 12, output.maximumMarks)
        assertEquals("Accuracy: 66.67%", (2.0 / 3.0) * 100.0, output.accuracyPct, 0.1)
        assertEquals("Time spent: 135s", 135, output.totalTimeSpentSeconds)
        assertTrue("Weak concept identified for gravitation", output.weakConceptIds.contains("c_phys_gravitation"))
    }

    // -------------------------------------------------------------------------
    // 7. Scoring Safeguards & Robust Edge Cases
    // -------------------------------------------------------------------------

    @Test
    fun testZeroQuestionsSessionSafeguards() {
        val definition = AssessmentDefinitionEntity(id = "def_zero", title = "Empty")
        val output = scoringService.evaluateSession(
            sessionId = "sess_empty",
            definition = definition,
            assessmentQuestions = emptyList(),
            attempts = emptyList(),
            questionsMap = emptyMap(),
            optionsMap = emptyMap(),
            conceptsNameMap = emptyMap()
        )

        assertEquals("Raw score is 0", 0, output.rawScore)
        assertEquals("Percentage is 0.0 without NaN", 0.0, output.percentage, 1e-9)
        assertEquals("Accuracy is 0.0 without NaN", 0.0, output.accuracyPct, 1e-9)
        assertFalse("Accuracy is not -0.0", output.accuracyPct.equals(-0.0))
        assertFalse("Percentage is not -0.0", output.percentage.equals(-0.0))
    }

    @Test
    fun testAllUnattemptedSession() {
        val definition = AssessmentDefinitionEntity(id = "def_unattempted", title = "Unattempted", marksPerQuestion = 4, negativeMarks = 1)
        val questions = listOf(
            AssessmentQuestionEntity(id = "aq1", assessmentId = "def_unattempted", questionId = "q1", conceptId = "c1")
        )
        val output = scoringService.evaluateSession(
            sessionId = "s1",
            definition = definition,
            assessmentQuestions = questions,
            attempts = emptyList(),
            questionsMap = emptyMap(),
            optionsMap = emptyMap(),
            conceptsNameMap = emptyMap()
        )

        assertEquals(1, output.unattemptedCount)
        assertEquals(0, output.correctCount)
        assertEquals(0, output.incorrectCount)
        assertEquals(0, output.rawScore)
        assertEquals(0.0, output.accuracyPct, 1e-9)
        assertEquals(0.0, output.percentage, 1e-9)
    }

    // -------------------------------------------------------------------------
    // 8. Physics Root Cause & Severity Mapping Verification
    // -------------------------------------------------------------------------

    @Test
    fun testPhysicsMistakeRootCausesExistInEnum() {
        val causes = MistakeRootCause.values().map { it.name }
        assertTrue(causes.contains("UNIT_ERROR"))
        assertTrue(causes.contains("DIMENSION_ERROR"))
        assertTrue(causes.contains("SIGN_ERROR"))
        assertTrue(causes.contains("FORMULA_RECALL_ERROR"))
        assertTrue(causes.contains("FORMULA_APPLICATION_ERROR"))
        assertTrue(causes.contains("CONCEPT_CONFLATION"))
        assertTrue(causes.contains("GRAPH_INTERPRETATION_ERROR"))
        assertTrue(causes.contains("DIAGRAM_INTERPRETATION_ERROR"))
        assertTrue(causes.contains("MULTI_STEP_ERROR"))
    }
}
