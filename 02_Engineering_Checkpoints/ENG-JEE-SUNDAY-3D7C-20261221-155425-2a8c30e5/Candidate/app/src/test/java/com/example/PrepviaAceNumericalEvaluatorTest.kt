package com.example

import com.example.data.ace.AceNumericalEvaluator as E
import org.junit.Assert.*
import org.junit.Test
import java.math.RoundingMode

class PrepviaAceNumericalEvaluatorTest {
    private val integer = E.Policy(E.Format.INTEGER)
    private val decimal = E.Policy(E.Format.DECIMAL)
    @Test fun exactIntegerAndDecimal() {
        assertEquals(E.Result.CORRECT, E.evaluate("-12", "−12", integer))
        assertEquals(E.Result.CORRECT, E.evaluate("25", "+025", integer))
        assertEquals(E.Result.INCORRECT, E.evaluate("25", "24", integer))
        assertEquals(E.Result.INVALID, E.evaluate("25", "25.0", integer))
        assertEquals(E.Result.CORRECT, E.evaluate("3.14", "3.140", decimal))
        assertEquals(E.Result.INCORRECT, E.evaluate("3.14", "3.14000000000001", decimal))
        assertEquals(E.Result.CORRECT, E.evaluate("0", "-0", integer))
        assertEquals(E.Result.INCORRECT, E.evaluate("9007199254740993", "9007199254740992", integer))
    }
    @Test fun absoluteAndRelativeBoundaries() {
        val abs = E.Policy(E.Format.DECIMAL, E.Match.ABSOLUTE, "0.02")
        assertEquals(E.Result.CORRECT, E.evaluate("9.81", "9.79", abs))
        assertEquals(E.Result.INCORRECT, E.evaluate("9.81", "9.789999", abs))
        val rel = E.Policy(E.Format.DECIMAL, E.Match.RELATIVE_PERCENT, "2")
        assertEquals(E.Result.CORRECT, E.evaluate("-100", "-102", rel))
        assertEquals(E.Result.INCORRECT, E.evaluate("-100", "-102.00001", rel))
        assertEquals(E.Result.CORRECT, E.evaluate("0", "0", rel))
        assertEquals(E.Result.INCORRECT, E.evaluate("0", "0.00001", rel))
    }
    @Test fun invalidAndBoundedInput() {
        val sci = E.Policy(E.Format.SCIENTIFIC)
        assertEquals(E.Result.CORRECT, E.evaluate("0.002", "2E−3", sci))
        assertEquals(E.Result.INVALID, E.evaluate("0.002", "2E-3", decimal))
        assertEquals(E.Result.UNANSWERED, E.evaluate("1", "  ", integer))
        for (bad in listOf("NaN", "Infinity", "1/0", "5*5", "1,000", "1 m", "1e999", "1e-999", "1".repeat(65), " ".repeat(129))) {
            assertEquals(bad, E.Result.INVALID, E.evaluate("1", bad, sci))
        }
    }
    @Test fun keyPolicyAndAuthoringRounding() {
        fun denied(block: () -> Unit) { try { block(); fail("Expected invalid configuration") } catch (_: IllegalArgumentException) {} }
        denied { E.evaluate("1.5", "1", integer) }
        denied { E.evaluate("1", "1", E.Policy(E.Format.INTEGER,E.Match.ABSOLUTE,"1")) }
        denied { E.evaluate("1", "1", E.Policy(E.Format.DECIMAL,E.Match.ABSOLUTE,"-1")) }
        denied { E.evaluate("1", "1", E.Policy(E.Format.DECIMAL,E.Match.EXACT,"1")) }
        denied { E.evaluate("1", "1", E.Policy(E.Format.DECIMAL,E.Match.RELATIVE_PERCENT,"101")) }
        assertEquals("3", E.roundedIntegerKey("2.5", RoundingMode.HALF_UP))
        assertEquals("-3", E.roundedIntegerKey("-2.5", RoundingMode.HALF_UP))
        assertEquals("2", E.roundedIntegerKey("2.5", RoundingMode.HALF_EVEN))
        denied { E.roundedIntegerKey("2.5", RoundingMode.UP) }
        denied { E.roundedIntegerKey("1e100", RoundingMode.HALF_UP) }
    }
}
