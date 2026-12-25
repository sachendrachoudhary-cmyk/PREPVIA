package com.example.data.model

/**
 * Conservative display policy.
 * Answer verification and a paper-style reference do not independently
 * establish that a question was reproduced from an official exam paper.
 */
object PyqProvenance {
    private val paperQuestionPattern = Regex(
        """\bQ\s*\d+\b""",
        RegexOption.IGNORE_CASE
    )

    fun displayLabel(mapping: PyqMappingEntity): String {
        val reference = mapping.sourceReference.trim()
        val hasSpecificPaperQuestion =
            reference.isNotEmpty() &&
            paperQuestionPattern.containsMatchIn(reference)

        return if (hasSpecificPaperQuestion) {
            "Exam reference • ${mapping.examName} ${mapping.examYear}"
        } else {
            "Practice • ${mapping.examName} ${mapping.examYear}"
        }
    }
}
