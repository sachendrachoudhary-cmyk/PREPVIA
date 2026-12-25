package com.example

import com.example.data.seed.JeePhysicsElectrodynamicsChapterData
import com.example.data.seed.JeePhysicsMechanicsChapterData
import com.example.data.seed.PhysicsCurrentElectricityChapterData
import com.example.data.seed.PhysicsLawsMotionChapterData
import com.example.data.seed.PhysicsMotionPlaneChapterData
import com.example.data.seed.ReviewedCurriculum
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhysicsContentReviewTest {
    private val lessons = PhysicsMotionPlaneChapterData.getContents() +
        PhysicsLawsMotionChapterData.getContents() +
        PhysicsCurrentElectricityChapterData.getContents() +
        JeePhysicsMechanicsChapterData.CONTENTS +
        JeePhysicsElectrodynamicsChapterData.CONTENTS

    private fun corrected(id: String) = ReviewedCurriculum.correct(lessons.single { it.conceptId == id })

    @Test
    fun bothProjectileLessonsStateTheLandingHeightCondition() {
        assertTrue(corrected("c_phys_projectile_motion").explanationStandard.contains("assume landing at launch height"))
        val jee = corrected("c_jee_phys_projectile_motion")
        assertTrue(jee.explanationStandard.contains("returns to launch height"))
        assertTrue(jee.explanationAdvanced.contains("v²/(g |cos φ|)"))
        assertFalse(jee.explanationAdvanced.contains("v^3"))
    }

    @Test
    fun bankingBoundsAndFrictionCoefficientsAreQualified() {
        val neet = corrected("c_phys_circular_dynamics")
        assertTrue(neet.explanationStandard.contains("minimum is zero"))
        assertFalse(neet.explanationStandard.contains("zero tire wear"))
        val jee = corrected("c_jee_phys_friction_circular_banking")
        assertTrue(jee.explanationStandard.contains("can hold the vehicle at rest"))
        assertTrue(jee.explanationAdvanced.contains("a1 = mu_k * g"))
    }

    @Test
    fun circuitLessonsSpecifyTheSignConventionsAndInitialConditions() {
        assertTrue(corrected("c_phys_kirchhoff_wheatstone").explanationStandard.contains("internal resistance separately"))
        assertTrue(corrected("c_jee_phys_kirchhoff_circuits").keyPoints.any { it.contains("initially uncharged capacitor") })
    }

    @Test
    fun correctionsAreIdempotentAndLeaveLaterVersionsAlone() {
        val targeted = lessons.filter { it.conceptId in ReviewedCurriculum.conceptIds }
        assertEquals(6, targeted.size)
        for (lesson in targeted) {
            val patched = ReviewedCurriculum.correct(lesson)
            assertFalse(lesson == patched)
            assertEquals(patched, ReviewedCurriculum.correct(patched))
            val later = lesson.copy(version = 2)
            assertEquals(later, ReviewedCurriculum.correct(later))
        }
    }
}
