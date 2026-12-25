package com.example

import com.example.ui.components.parseVisualSpec
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class LessonVisualRegressionTest {
    @Test fun noCardForMissingOrUnsupportedDefinitions() {
        listOf(null, "", "{}", "not json", """{"type":"geometry"}""", """{"steps":[{"name":"Empty"}]}""")
            .forEach { assertNull(parseVisualSpec(it)) }
    }

    @Test fun authoredStepsAndCasesRenderWithoutInventedLabels() {
        val spec = requireNotNull(parseVisualSpec("""{"title":"Tangent","steps":[{"name":"Slope","desc":"Differentiate."},{}],"nodes":[{"label":"Curve"}],"cases":["Horizontal tangent"]}"""))
        assertEquals("Tangent", spec.title)
        assertEquals("Differentiate.", spec.steps.single().details)
        assertEquals(listOf("Curve", "Horizontal tangent"), spec.labels)
    }
}
