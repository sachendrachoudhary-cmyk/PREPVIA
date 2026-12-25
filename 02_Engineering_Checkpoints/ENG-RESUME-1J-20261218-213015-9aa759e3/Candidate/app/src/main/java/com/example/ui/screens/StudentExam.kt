package com.example.ui.screens

import com.example.data.model.ChapterEntity
import com.example.data.model.ConceptEntity

internal enum class StudentExam(val label: String, private val subjects: Set<String>) {
    NEET("NEET", setOf("subj_bio", "subj_phys", "subj_chem")),
    JEE("JEE", setOf("subj_math", "subj_jee_phys", "subj_jee_chem"));

    fun chapters(chapters: List<ChapterEntity>): List<ChapterEntity> =
        chapters.filter { it.subjectId in subjects }

    fun concepts(availableChapters: List<ChapterEntity>, concepts: List<ConceptEntity>): List<ConceptEntity> {
        val chapterIds = chapters(availableChapters).map { it.id }.toSet()
        return concepts.filter { it.chapterId in chapterIds }
    }

    fun chapterTopics(availableChapters: List<ChapterEntity>, concepts: List<ConceptEntity>, selectedId: String?): List<ConceptEntity> {
        val active = this.concepts(availableChapters, concepts)
        val chapterId = active.firstOrNull { it.id == selectedId }?.chapterId ?: return emptyList()
        return active.filter { it.chapterId == chapterId }.sortedBy { it.orderIndex }
    }

    fun includesAssessment(examType: String): Boolean =
        if (this == JEE) examType == "JEE_MAIN" || examType == "JEE_ADVANCED" else examType == "NEET"

    companion object {
        fun forProfile(targetExam: String): StudentExam =
            if (targetExam.startsWith("JEE")) JEE else NEET
    }
}
