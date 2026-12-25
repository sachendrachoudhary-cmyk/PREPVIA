package com.example

import com.example.data.repository.AssessmentCoverageRotation
import com.example.data.repository.AssessmentRotationItem
import org.junit.Assert.assertEquals
import org.junit.Test

class AssessmentCoverageRotationTest {
    @Test
    fun coversMultipleChaptersAndConceptsWithinPaper() {
        val pool = listOf(
            AssessmentRotationItem("a1", "a", "a1"),
            AssessmentRotationItem("a1-repeat", "a", "a1"),
            AssessmentRotationItem("a2", "a", "a2"),
            AssessmentRotationItem("b1", "b", "b1")
        )
        assertEquals(listOf("a1", "b1", "a2"), AssessmentCoverageRotation.select(pool, emptyMap(), 3))
    }

    @Test
    fun shortTestsPrioritizeConceptsMissingFromThePreviousPaper() {
        val pool = listOf(
            AssessmentRotationItem("q1", "a", "first"),
            AssessmentRotationItem("q2", "a", "first"),
            AssessmentRotationItem("q3", "a", "second")
        )
        assertEquals(listOf("q3"), AssessmentCoverageRotation.select(pool, mapOf("q1" to 1L), 1))
    }

    @Test
    fun prioritizesUnseenThenLeastRecentlySeenInSameConcept() {
        val pool = listOf("q1", "q2", "q3").map { AssessmentRotationItem(it, "a", "concept") }
        val exposure = mapOf("q1" to 8L, "q2" to 2L, "unrelated" to 99L)
        assertEquals(listOf("q3", "q2"), AssessmentCoverageRotation.select(pool, exposure, 2))
    }

    @Test
    fun shortMultiChapterTestsCycleChapters() {
        val pool = listOf(
            AssessmentRotationItem("q1", "a", "first"),
            AssessmentRotationItem("q2", "a", "second"),
            AssessmentRotationItem("q3", "b", "third")
        )
        assertEquals(listOf("q3"), AssessmentCoverageRotation.select(pool, mapOf("q1" to 1L), 1))
    }

    @Test
    fun limitedBankReturnsOnlyUniqueEligibleQuestions() {
        val question = AssessmentRotationItem("q1", "a", "first")
        assertEquals(listOf("q1"), AssessmentCoverageRotation.select(listOf(question, question), emptyMap(), 15))
        assertEquals(emptyList<String>(), AssessmentCoverageRotation.select(listOf(question), emptyMap(), 0))
    }
}
