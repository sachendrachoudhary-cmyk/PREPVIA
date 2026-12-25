package com.example.data.ace

import java.math.BigDecimal
import java.math.RoundingMode

/** Staging-only deterministic foundation; no live scoring integration. */
internal object AceNumericalEvaluator {
    enum class Format { INTEGER, DECIMAL, SCIENTIFIC }
    enum class Match { EXACT, ABSOLUTE, RELATIVE_PERCENT }
    enum class Result { CORRECT, INCORRECT, UNANSWERED, INVALID }
    data class Policy(val format: Format, val match: Match = Match.EXACT,
                      val tolerance: String = "0")
    private val decimal = Regex("[+-]?(?:[0-9]+(?:\\.[0-9]+)?|\\.[0-9]+)")
    private val integer = Regex("[+-]?[0-9]+")
    private val scientific = Regex("[+-]?(?:[0-9]+(?:\\.[0-9]+)?|\\.[0-9]+)(?:[eE][+-]?[0-9]{1,3})?")

    private fun parse(raw: String, format: Format): BigDecimal? {
        if (raw.length > 128) return null
        val text = raw.trim().replace('−', '-')
        val pattern = when (format) {
            Format.INTEGER -> integer
            Format.DECIMAL -> decimal
            Format.SCIENTIFIC -> scientific
        }
        if (!pattern.matches(text)) return null
        val value = try { BigDecimal(text) } catch (_: NumberFormatException) { return null }
        if (value.precision() > 64 || value.scale() !in -100..100) return null
        return value
    }

    /** Invalid answer keys or policies are programming/content errors, not student mistakes. */
    fun evaluate(expected: String, student: String, policy: Policy): Result {
        val key = requireNotNull(parse(expected, policy.format)) { "Invalid answer key" }
        val tolerance = requireNotNull(parse(policy.tolerance, Format.DECIMAL)) { "Invalid tolerance" }
        require(tolerance.signum() >= 0)
        require(policy.match != Match.EXACT || tolerance.signum() == 0)
        require(policy.format != Format.INTEGER || policy.match == Match.EXACT)
        require(policy.match != Match.RELATIVE_PERCENT || tolerance <= BigDecimal("100"))
        if (student.length > 128) return Result.INVALID
        if (student.isBlank()) return Result.UNANSWERED
        val answer = parse(student, policy.format) ?: return Result.INVALID
        val difference = answer.subtract(key).abs()
        val correct = when (policy.match) {
            Match.EXACT -> difference.signum() == 0
            Match.ABSOLUTE -> difference <= tolerance
            Match.RELATIVE_PERCENT -> difference.multiply(BigDecimal("100")) <= key.abs().multiply(tolerance)
        }
        return if (correct) Result.CORRECT else Result.INCORRECT
    }

    /** Authoring helper only: never rounds a student's submitted answer. */
    fun roundedIntegerKey(raw: String, tieRule: RoundingMode): String {
        require(tieRule in setOf(RoundingMode.HALF_UP, RoundingMode.HALF_DOWN, RoundingMode.HALF_EVEN))
        val value = requireNotNull(parse(raw, Format.SCIENTIFIC))
        val result = value.setScale(0, tieRule).toPlainString()
        require(parse(result, Format.INTEGER) != null) { "Rounded key exceeds supported bounds" }
        return result
    }
}
