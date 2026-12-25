package com.example.data.remote.gateway

import com.example.data.seed.ReviewedCurriculum
import java.util.Locale

/** Explicit topic routing. An unrelated lesson is never presented as an answer. */
internal object ReviewedTutorAnswers {
    private val cramerDefinition = Regex(
        "^(?:(?:what is|explain|define|tell me about) )?(?:the )?cramer s (?:rule|law)(?: in math(?:ematics)?)?$"
    )
    private val cramerCompactDefinition = Regex(
        "^(?:(?:what is|explain|define|tell me about) )?(?:the )?cramers? (?:rule|law)(?: in math(?:ematics)?)?$"
    )
    private val shortcuts = setOf(
        "explain this step by step", "summarize this lesson", "show the lesson summary"
    )

    fun cramerQuestion(query: String): Boolean =
        normalize(query).let { it.matches(cramerDefinition) || it.matches(cramerCompactDefinition) }

    fun cramerAnswer(): String =
        "Cramer’s rule · JEE Mathematics\n\n" +
            ReviewedCurriculum.CRAMER_SUMMARY + "\n\n" +
            ReviewedCurriculum.CRAMER_EXAMPLE + "\n\n" +
            ReviewedCurriculum.SINGULAR_SYSTEM + "\n\nSource: " + ReviewedCurriculum.DETERMINANTS_SOURCE + "."

    fun isSummaryRequest(query: String): Boolean = normalize(query) in shortcuts

    fun safeReply(request: AiTeacherTutorRequest): String {
        if (request.approvedContent.isNotBlank() && isSummaryRequest(request.userQuery)) {
            return "Published lesson notes for “${request.conceptName}”\n\n${request.approvedContent.trim()}"
        }
        if (request.approvedContent.isBlank()) return AiTeacherGatewayConfig.OFFLINE_REFUSAL_MESSAGE
        return "I don’t have a verified answer to this question. Open the matching syllabus topic or choose “Show the lesson summary” to see the published notes for the current lesson."
    }

    private fun normalize(text: String): String = text.lowercase(Locale.ROOT)
        .replace(Regex("[^\\p{L}\\p{N}]+"), " ").trim()
}
