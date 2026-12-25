package com.example.data.ace

import com.example.data.model.ConceptContentEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import java.text.Normalizer

internal enum class AceIssueSeverity { P0, P1, P2 }
internal data class AceStructuralIssue(val code: String, val severity: AceIssueSeverity, val recordIds: List<String>)
internal data class AceStructuralReport(val issues: List<AceStructuralIssue>, val questionCount: Int, val noteCount: Int) {
    val hasBlockingIssues: Boolean get() = issues.any { it.severity != AceIssueSeverity.P2 }
    // Structural screening is never independent scientific approval.
    val humanApprovalEstablished: Boolean get() = false
}
internal object AceAcademicStructuralScreen {
    // Preserve case, signs, superscripts and chemical/mathematical notation.
    private fun normalized(s: String): String = Normalizer.normalize(s, Normalizer.Form.NFC)
        .trim().replace(Regex("\\s+"), " ")
    fun screen(notes: List<ConceptContentEntity>, questions: List<QuestionEntity>, options: List<QuestionOptionEntity>): AceStructuralReport {
        val issues = mutableListOf<AceStructuralIssue>()
        fun issue(code: String, severity: AceIssueSeverity, ids: List<String>) {
            issues.add(AceStructuralIssue(code, severity, ids.sorted()))
        }
        fun one(code: String, severity: AceIssueSeverity, id: String) = issue(code, severity, listOf(id))
        for ((id, rows) in questions.groupBy { it.id }) if (rows.size > 1) one("DUPLICATE_QUESTION_ID", AceIssueSeverity.P0, id)
        for ((id, rows) in notes.groupBy { it.id }) if (rows.size > 1) one("DUPLICATE_NOTE_ID", AceIssueSeverity.P0, id)
        for ((id, rows) in options.groupBy { it.id }) if (rows.size > 1) one("DUPLICATE_OPTION_ID", AceIssueSeverity.P0, id)
        val questionIds = questions.map { it.id }.toSet()
        val byQuestion = options.groupBy { it.questionId }
        for (o in options) if (o.questionId !in questionIds) one("ORPHAN_OPTION_IN_INPUT", AceIssueSeverity.P1, o.id)
        for (n in notes) {
            if (n.conceptId.isBlank() || n.id.isBlank() || n.version < 1) one("INVALID_NOTE_IDENTITY", AceIssueSeverity.P1, n.id)
            if (n.explanationSimple.isBlank() || n.explanationStandard.isBlank()) one("MISSING_NOTE_EXPLANATION", AceIssueSeverity.P1, n.id)
            if (n.explanationAdvanced.isBlank()) one("MISSING_ADVANCED_NOTE", AceIssueSeverity.P2, n.id)
        }
        val valid = mutableListOf<Pair<QuestionEntity, List<QuestionOptionEntity>>>()
        for (q in questions) {
            if (q.id.isBlank() || q.conceptId.isBlank()) one("INVALID_QUESTION_IDENTITY", AceIssueSeverity.P1, q.id)
            if (q.prompt.isBlank()) one("MISSING_PROMPT", AceIssueSeverity.P1, q.id)
            if (q.explanation.isBlank()) one("MISSING_EXPLANATION", AceIssueSeverity.P1, q.id)
            if (q.difficulty.isBlank()) one("MISSING_DIFFICULTY", AceIssueSeverity.P1, q.id)
            if (q.questionType != "mcq") {
                one("FORMAT_REQUIRES_SPECIALIST_SCREEN", AceIssueSeverity.P1, q.id)
                continue
            }
            val opts = byQuestion[q.id].orEmpty()
            val labelsOk = opts.size == 4 && opts.map { it.label }.toSet() == setOf("A", "B", "C", "D")
            val texts = opts.map { normalized(it.text) }
            val textsOk = texts.none { it.isBlank() } && texts.distinct().size == 4
            val keyOk = opts.count { it.isCorrect } == 1
            if (!labelsOk) one("INVALID_OPTION_LABELS_OR_COUNT", AceIssueSeverity.P1, q.id)
            if (!textsOk) one("INVALID_OPTION_TEXT", AceIssueSeverity.P1, q.id)
            if (!keyOk) one("INVALID_CORRECT_COUNT", AceIssueSeverity.P0, q.id)
            if (labelsOk && textsOk && keyOk && q.prompt.isNotBlank()) valid.add(q to opts)
        }
        // Same concept + same normalized prompt: flag review, not automatic deletion.
        for (group in questions.filter { it.prompt.isNotBlank() }.groupBy { it.conceptId to normalized(it.prompt) }.values) {
            if (group.size > 1) issue("REPEATED_PROMPT", AceIssueSeverity.P2, group.map { it.id })
        }
        // Compare answer text, not option letter; only identical option sets are comparable.
        val comparable = valid.groupBy { (q, opts) -> Triple(q.conceptId, normalized(q.prompt), opts.map { normalized(it.text) }.sorted()) }
        for (group in comparable.values) {
            if (group.size < 2) continue
            val keys = group.map { (_, opts) -> normalized(opts.single { it.isCorrect }.text) }.toSet()
            if (keys.size > 1) issue("CONFLICTING_RECORDED_KEYS", AceIssueSeverity.P0, group.map { it.first.id })
        }
        return AceStructuralReport(issues.distinct().sortedWith(compareBy({ it.severity.ordinal }, { it.code }, { it.recordIds.joinToString("\u0000") })), questions.size, notes.size)
    }
}
