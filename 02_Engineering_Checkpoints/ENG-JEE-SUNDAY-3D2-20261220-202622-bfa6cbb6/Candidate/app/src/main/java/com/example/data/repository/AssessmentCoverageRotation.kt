package com.example.data.repository

internal data class AssessmentRotationItem(val id: String, val chapterId: String, val conceptId: String)

internal object AssessmentCoverageRotation {
    fun select(
        pool: List<AssessmentRotationItem>,
        displayedAt: Map<String, Long>,
        limit: Int
    ): List<String> {
        if (limit <= 0) return emptyList()
        val remaining = pool.distinctBy { it.id }.toMutableList()
        val selected = ArrayList<String>(minOf(limit, remaining.size))
        val selectedInChapter = mutableMapOf<String, Int>()
        val selectedInConcept = mutableMapOf<String, Int>()

        fun lastShown(item: AssessmentRotationItem) = displayedAt[item.id] ?: Long.MIN_VALUE

        val lastChapterExposure = remaining.groupBy { it.chapterId }.mapValues { (_, items) ->
            items.maxOf(::lastShown)
        }
        val lastConceptExposure = remaining.groupBy { it.conceptId }.mapValues { (_, items) ->
            items.maxOf(::lastShown)
        }
        val priority = compareBy<AssessmentRotationItem>(
            { selectedInChapter.getOrDefault(it.chapterId, 0) },
            { selectedInConcept.getOrDefault(it.conceptId, 0) },
            { lastChapterExposure.getValue(it.chapterId) },
            { lastConceptExposure.getValue(it.conceptId) },
            { lastShown(it) }
        )
        while (selected.size < limit && remaining.isNotEmpty()) {
            val next = remaining.minWithOrNull(priority) ?: break
            remaining.remove(next)
            selected.add(next.id)
            selectedInChapter[next.chapterId] = selectedInChapter.getOrDefault(next.chapterId, 0) + 1
            selectedInConcept[next.conceptId] = selectedInConcept.getOrDefault(next.conceptId, 0) + 1
        }
        return selected
    }
}
