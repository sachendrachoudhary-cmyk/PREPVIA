package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONException
import org.json.JSONObject

internal data class VisualStep(val name: String, val details: String)
internal data class LessonVisual(val title: String, val steps: List<VisualStep>, val labels: List<String>)

internal fun parseVisualSpec(source: String?): LessonVisual? {
    if (source.isNullOrBlank()) return null
    return try {
        val json = JSONObject(source)
        val steps = json.optJSONArray("steps")?.let { array ->
            (0 until array.length()).mapNotNull { index ->
                val step = array.optJSONObject(index) ?: return@mapNotNull null
                val name = ((step.opt("name") as? String) ?: (step.opt("stage") as? String))?.trim().orEmpty()
                val description = (step.opt("desc") as? String)?.trim().orEmpty()
                if (name.isBlank() || description.isBlank()) null else VisualStep(name, description)
            }
        }.orEmpty()
        val nodes = json.optJSONArray("nodes")?.let { array ->
            (0 until array.length()).mapNotNull { index ->
                (array.optJSONObject(index)?.opt("label") as? String)?.trim()?.takeIf(String::isNotBlank)
            }
        }.orEmpty()
        val cases = json.optJSONArray("cases")?.let { array ->
            (0 until array.length()).mapNotNull { index ->
                (array.opt(index) as? String)?.trim()?.takeIf(String::isNotBlank)
            }
        }.orEmpty()
        val labels = (nodes + cases).distinct()
        if (steps.isEmpty() && labels.isEmpty()) null
        else LessonVisual(json.optString("title").ifBlank { "Concept Visual Flow" }, steps, labels)
    } catch (_: JSONException) {
        null
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VisualSpecDiagramViewer(visualSpecJson: String?, modifier: Modifier = Modifier) {
    val spec = remember(visualSpecJson) { parseVisualSpec(visualSpecJson) } ?: return
    var index by remember(spec) { mutableIntStateOf(0) }

    Card(
        modifier = modifier.fillMaxWidth().testTag("visual_spec_diagram_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(spec.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (spec.steps.size > 1) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    spec.steps.indices.forEach { step ->
                        FilterChip(selected = index == step, onClick = { index = step }, label = { Text("Step ${step + 1}") })
                    }
                }
            }
            spec.steps.getOrNull(index)?.let { step ->
                AcademicText(step.name, style = MaterialTheme.typography.titleSmall)
                AcademicText(step.details, style = MaterialTheme.typography.bodyMedium)
            }
            spec.labels.forEach { AcademicText("• $it", style = MaterialTheme.typography.bodyMedium) }
        }
    }
}
