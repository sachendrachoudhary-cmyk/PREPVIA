package com.example

import com.example.data.seed.ChemistryEquilibriumChapterData
import com.example.data.seed.MathMatricesDeterminantsChapterData
import com.example.ui.components.AcademicPilot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AcademicTypesettingPilotTest {
    @Test
    fun pilotIsScopedToTheTwoReviewedLessonsAndTheirPracticeQuestions() {
        assertNotNull(AcademicPilot.lesson(AcademicPilot.DETERMINANTS))
        assertNotNull(AcademicPilot.lesson(AcademicPilot.IONIC_EQUILIBRIUM))
        assertNull(AcademicPilot.lesson("c_math_tangents_normals"))
        assertNull(AcademicPilot.question(AcademicPilot.DETERMINANTS, AcademicPilot.IONIC_PRACTICE))
        assertNull(AcademicPilot.question(AcademicPilot.IONIC_EQUILIBRIUM, AcademicPilot.DETERMINANTS_PRACTICE))

        val (math, mathOptions) = MathMatricesDeterminantsChapterData.getQuestions()
            .single { it.first.id == AcademicPilot.DETERMINANTS_PRACTICE }
        val (chem, chemOptions) = ChemistryEquilibriumChapterData.getQuestions()
            .single { it.first.id == AcademicPilot.IONIC_PRACTICE }
        assertEquals("No such value of a exists", mathOptions.single { it.isCorrect }.text)
        assertEquals("6.98", chemOptions.single { it.isCorrect }.text)
        assertNotNull(AcademicPilot.question(math.conceptId, math.id))
        assertNotNull(AcademicPilot.question(chem.conceptId, chem.id))
    }

    @Test
    fun pilotIncludesRealMathStructureAndAccessibleText() {
        val lesson = requireNotNull(AcademicPilot.lesson(AcademicPilot.DETERMINANTS))
        val chemistry = requireNotNull(AcademicPilot.lesson(AcademicPilot.IONIC_EQUILIBRIUM))
        val mathEquations = lesson.flatMap { it.equations }
        val chemistryEquations = chemistry.flatMap { it.equations }
        assertTrue(mathEquations.any { "<mfrac>" in it.math })
        assertTrue(mathEquations.any { "<mtable" in it.math })
        assertTrue(chemistryEquations.any { "<msqrt>" in it.math })
        assertTrue(chemistryEquations.any { "<msup>" in it.math })
        assertTrue((mathEquations + chemistryEquations).all { it.spoken.isNotBlank() })
    }
}
