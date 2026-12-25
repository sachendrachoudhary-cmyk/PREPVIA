package com.example

import com.example.data.model.ChapterEntity
import com.example.data.model.ConceptEntity
import com.example.ui.screens.StudentExam
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudentExamScopeTest {
    @Test
    fun curriculumAndTopicsStayWithinTheRegisteredExam() {
        val chapters = listOf(
            ChapterEntity(id = "bio", subjectId = "subj_bio", name = "Biology"),
            ChapterEntity(id = "neet-physics", subjectId = "subj_phys", name = "Laws of Motion"),
            ChapterEntity(id = "neet-chem", subjectId = "subj_chem", name = "Atomic Structure"),
            ChapterEntity(id = "math", subjectId = "subj_math", name = "Mathematics"),
            ChapterEntity(id = "jee-physics", subjectId = "subj_jee_phys", name = "Laws of Motion"),
            ChapterEntity(id = "jee-chem", subjectId = "subj_jee_chem", name = "Atomic Structure"),
            ChapterEntity(id = "internal", subjectId = "draft", name = "Unassigned")
        )
        val topics = (chapters.map { it.id } + "missing").map { chapterId ->
            ConceptEntity(id = chapterId, chapterId = chapterId, name = chapterId, slug = chapterId)
        }
        val neet = StudentExam.forProfile("NEET")
        val jee = StudentExam.forProfile("JEE_MAIN")
        assertEquals(listOf("bio", "neet-physics", "neet-chem"), neet.chapters(chapters).map { it.id })
        assertEquals(listOf("math", "jee-physics", "jee-chem"), jee.chapters(chapters).map { it.id })
        assertEquals(listOf("bio", "neet-physics", "neet-chem"), neet.concepts(chapters, topics).map { it.id })
        assertEquals(listOf("math", "jee-physics", "jee-chem"), jee.concepts(chapters, topics).map { it.id })
    }

    @Test
    fun assessmentHistoryKeepsTheEnrollmentBoundaryForLegacyJeeAdvancedProfiles() {
        val neet = StudentExam.forProfile("NEET")
        val jee = StudentExam.forProfile("JEE_ADVANCED")
        assertTrue(neet.includesAssessment("NEET"))
        assertFalse(neet.includesAssessment("JEE_MAIN"))
        assertFalse(jee.includesAssessment("NEET"))
        assertTrue(jee.includesAssessment("JEE_MAIN"))
        assertTrue(jee.includesAssessment("JEE_ADVANCED"))
        assertFalse(jee.includesAssessment("UNKNOWN"))
    }
}
