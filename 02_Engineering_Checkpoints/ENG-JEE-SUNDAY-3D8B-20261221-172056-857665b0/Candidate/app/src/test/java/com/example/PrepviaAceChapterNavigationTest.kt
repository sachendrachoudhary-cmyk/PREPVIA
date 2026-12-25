package com.example

import com.example.data.model.ChapterEntity
import com.example.data.model.ConceptEntity
import com.example.ui.screens.StudentExam
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrepviaAceChapterNavigationTest {
    @Test fun chapterSelectorNeverMixesSubjectsOrCourses() {
        val chapters = listOf(
            ChapterEntity("kin", "subj_phys", "Kinematics"),
            ChapterEntity("bio", "subj_bio", "Plant Physiology"),
            ChapterEntity("chem", "subj_chem", "Atomic Structure"),
            ChapterEntity("jee", "subj_jee_phys", "Mechanics"),
            ChapterEntity("empty", "subj_bio", "Empty")
        )
        val topics = listOf(
            ConceptEntity("k2", "kin", "Graphs", "graphs", orderIndex = 2),
            ConceptEntity("b", "bio", "Photosynthesis", "photosynthesis"),
            ConceptEntity("c", "chem", "Atoms", "atoms"),
            ConceptEntity("j", "jee", "Motion", "motion"),
            ConceptEntity("k1", "kin", "Vectors", "vectors", orderIndex = 1)
        )
        assertEquals(listOf("k1", "k2"), StudentExam.NEET.chapterTopics(chapters, topics, "k2").map { it.id })
        assertEquals(listOf("c"), StudentExam.NEET.chapterTopics(chapters, topics, "c").map { it.id })
        assertEquals(listOf("b"), StudentExam.NEET.chapterTopics(chapters, topics, "b").map { it.id })
        assertEquals(listOf("j"), StudentExam.JEE.chapterTopics(chapters, topics, "j").map { it.id })
        assertTrue(StudentExam.NEET.chapterTopics(chapters, topics, "j").isEmpty())
        assertTrue(StudentExam.JEE.chapterTopics(chapters, topics, "k1").isEmpty())
        assertTrue(StudentExam.NEET.chapterTopics(chapters, topics, null).isEmpty())
        assertTrue(StudentExam.NEET.chapterTopics(chapters, topics, "missing").isEmpty())
        assertTrue(StudentExam.NEET.chapters(chapters).any { it.id == "empty" })
    }
}
