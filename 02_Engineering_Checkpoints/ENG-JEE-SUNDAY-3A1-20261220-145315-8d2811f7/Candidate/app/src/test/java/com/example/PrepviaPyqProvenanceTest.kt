package com.example

import com.example.data.model.PyqMappingEntity
import com.example.data.model.PyqProvenance
import org.junit.Assert.assertEquals
import org.junit.Test

class PrepviaPyqProvenanceTest {

    @Test
    fun verifiedAnswerAloneDoesNotProduceOfficialLabel() {
        val mapping = PyqMappingEntity(
            id = "test_1",
            questionId = "question_1",
            conceptId = "concept_1",
            examName = "NEET-UG",
            examYear = "2023",
            isVerified = true,
            sourceReference = "NEET-UG Official Question Paper & NTA Key",
            verificationStatus = "VERIFIED"
        )

        assertEquals(
            "Practice • NEET-UG 2023",
            PyqProvenance.displayLabel(mapping)
        )
    }

    @Test
    fun paperCodeWithoutSourceVerificationIsNotOfficial() {
        val mapping = PyqMappingEntity(
            id = "test_2",
            questionId = "question_2",
            conceptId = "concept_2",
            examName = "NEET-UG",
            examYear = "2020",
            sourceReference = "NEET 2020 Question Paper Code F1 Q142",
            verificationStatus = "VERIFIED"
        )

        assertEquals(
            "Exam reference • NEET-UG 2020",
            PyqProvenance.displayLabel(mapping)
        )
    }

    @Test
    fun sourceVerifiedStatusAloneDoesNotProduceOfficialLabel() {
        val mapping = PyqMappingEntity(
            id = "test_3",
            questionId = "question_3",
            conceptId = "concept_3",
            examName = "NEET-UG",
            examYear = "2020",
            sourceReference = "Official paper code F1 Q142",
            verificationStatus = "SOURCE_VERIFIED"
        )

        assertEquals(
            "Exam reference • NEET-UG 2020",
            PyqProvenance.displayLabel(mapping)
        )
    }

    @Test
    fun missingPaperReferenceRemainsPractice() {
        val mapping = PyqMappingEntity(
            id = "test_4",
            questionId = "question_4",
            conceptId = "concept_4",
            examName = "NEET-UG",
            examYear = "2021",
            sourceReference = "",
            verificationStatus = "HUMAN_VERIFIED"
        )

        assertEquals(
            "Practice • NEET-UG 2021",
            PyqProvenance.displayLabel(mapping)
        )
    }
}

