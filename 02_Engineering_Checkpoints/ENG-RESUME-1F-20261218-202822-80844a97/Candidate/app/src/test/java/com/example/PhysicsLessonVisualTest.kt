package com.example

import com.example.ui.components.physicsWorkedFigure
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PhysicsLessonVisualTest {
    @Test
    fun projectileFigureIsAvailableInBothTracks() {
        assertSharedFigure("c_phys_projectile_motion", "c_jee_phys_projectile_motion")
    }

    @Test
    fun circuitFigureIsAvailableInBothTracks() {
        assertSharedFigure("c_phys_kirchhoff_wheatstone", "c_jee_phys_kirchhoff_circuits")
    }

    @Test
    fun bankingFigureIsAvailableInBothTracks() {
        assertSharedFigure("c_phys_circular_dynamics", "c_jee_phys_friction_circular_banking")
    }

    @Test
    fun unrelatedLessonDoesNotGetAWorkedFigure() {
        assertNull(physicsWorkedFigure("c_jee_phys_capacitors_dielectrics"))
    }

    private fun assertSharedFigure(neetConceptId: String, jeeConceptId: String) {
        val expected = physicsWorkedFigure(neetConceptId)
        assertNotNull(expected)
        assertEquals(expected, physicsWorkedFigure(jeeConceptId))
    }
}
