package com.example

import androidx.compose.ui.text.style.BaselineShift
import com.example.data.remote.gateway.AiTeacherTutorRequest
import com.example.data.remote.gateway.ReviewedTutorAnswers
import com.example.data.seed.JeeChemistryPhysicalChapterData
import com.example.data.seed.MathApplicationsDerivativesChapterData
import com.example.data.seed.MathMatricesDeterminantsChapterData
import com.example.data.seed.ReviewedCurriculum
import com.example.ui.components.academicNotation
import org.junit.Assert.*
import org.junit.Test

class AcademicQualityRegressionTest {
    @Test fun exponentDoesNotConsumeAdjacentArithmetic() {
        val text = academicNotation("x^2+3 and x^n. q_(sp) and [A^(y+)]^x.")
        assertEquals("x2+3 and xn. qsp and [Ay+]x.", text.text)
        val marks = text.spanStyles.map { text.text.substring(it.start, it.end) to it.item.baselineShift }
        assertTrue(("2" to BaselineShift.Superscript) in marks)
        assertTrue(("n" to BaselineShift.Superscript) in marks)
        assertTrue(("y+" to BaselineShift.Superscript) in marks)
        assertTrue(("sp" to BaselineShift.Subscript) in marks)
        assertFalse(marks.any { it.first == "2+" })
    }

    @Test fun malformedFormulaStaysReadable() {
        assertEquals("x^(2 and y^", academicNotation("x^(2 and y^").text)
        assertEquals("HA ⇌ H⁺ + A⁻", academicNotation("HA <=> H⁺ + A⁻").text)
        assertFalse(academicNotation("[A^(y+)]^(x+y)").text.contains('^'))
    }

    @Test fun cramerRequestDoesNotReturnTheCurrentCalculusLesson() {
        assertTrue(ReviewedTutorAnswers.cramerQuestion("what is cramers law"))
        assertTrue(ReviewedTutorAnswers.cramerQuestion("What is Cramer’s rule?"))
        assertFalse(ReviewedTutorAnswers.cramerQuestion("use cramer's rule to solve x + y = 8"))
        val answer = ReviewedTutorAnswers.cramerAnswer()
        assertTrue(answer.contains("det(A) ≠ 0") && answer.contains("x = 2 and y = 1"))
        assertTrue(answer.contains("consistency still needs to be checked"))
        val request = AiTeacherTutorRequest(conceptName = "Tangents", approvedContent = "Tangent notes", userQuery = "What is Coulomb's law?")
        assertFalse(ReviewedTutorAnswers.safeReply(request).contains("Tangent notes"))
        assertTrue(ReviewedTutorAnswers.safeReply(request.copy(userQuery = "Show the lesson summary")).contains("Tangent notes"))
    }

    @Test fun correctionsApplyToLegacyPublishedLessonsOnly() {
        val cramer = MathMatricesDeterminantsChapterData.getContents().first { it.conceptId == ReviewedCurriculum.LINEAR_SYSTEMS }
        val oldTangent = MathApplicationsDerivativesChapterData.getContents().first { it.conceptId == ReviewedCurriculum.TANGENTS_NORMALS }
        val oldIonic = JeeChemistryPhysicalChapterData.CONTENTS.first { it.conceptId == ReviewedCurriculum.IONIC_EQUILIBRIUM }
        assertEquals(cramer.id, ReviewedCurriculum.correct(cramer).id)
        assertTrue(ReviewedCurriculum.correct(cramer).explanationStandard.contains("row reduction"))
        assertTrue(ReviewedCurriculum.correct(oldTangent).visualSpec.orEmpty().contains("\"steps\""))
        assertTrue(ReviewedCurriculum.correct(oldIonic).explanationStandard.contains("25 °C"))
        val newer = cramer.copy(version = 2)
        assertEquals(newer, ReviewedCurriculum.correct(newer))
    }
}
