package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.repository.JeeSundayAdvancedJourney as Journey
import com.example.data.repository.JeeSundayStudentInteraction
import com.example.data.repository.JeeSundayStudentSubmission

/** Synthetic pair journey only; the external harness owns clock observations and immutable state. */
@Composable
internal fun JeeSundayAdvancedJourneyPreview(
    state: Journey.State,
    onStart: (Int) -> Unit,
    onEdit: (Int, JeeSundayStudentInteraction.Event) -> Unit,
    onRequest: (Int) -> Unit,
    onConfirm: (Int, JeeSundayStudentSubmission.Confirmation) -> Unit,
    onCancel: (Int, JeeSundayStudentSubmission.Confirmation) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().testTag("jee_advanced_journey")) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("JEE Advanced", style = MaterialTheme.typography.titleLarge)
            Text("Synthetic examination journey — no real exam")
            Text("Paper 1: " + if (state.firstFinalized) "Finalized" else "Not finalized",
                Modifier.testTag("jee_advanced_p1_status"))
            Text("Paper 2: " + if (state.secondFinalized) "Finalized" else "Not finalized",
                Modifier.testTag("jee_advanced_p2_status"))
            when (state.phase) {
                Journey.Phase.PAPER1_UPCOMING -> Text("Paper 1 has not opened.", Modifier.testTag("jee_advanced_upcoming"))
                Journey.Phase.PAPER1_READY -> Button(onClick = { onStart(1) }, modifier = Modifier.testTag("jee_advanced_start_p1")) { Text("Start Paper 1 preview") }
                Journey.Phase.BETWEEN_PAPERS -> Text("Paper 1 is locked. Wait until Paper 2 opens.", Modifier.testTag("jee_advanced_break"))
                Journey.Phase.PAPER2_READY -> Button(onClick = { onStart(2) }, modifier = Modifier.testTag("jee_advanced_start_p2")) { Text("Start Paper 2 preview") }
                Journey.Phase.BOTH_FINALIZED -> Text("Both synthetic papers finalized. No results available.", Modifier.testTag("jee_advanced_complete"))
                Journey.Phase.PAPER1_MISSED -> Text("Paper 1 window missed. Journey unavailable.", Modifier.testTag("jee_advanced_missed"))
                Journey.Phase.PAPER2_MISSED -> Text("Paper 2 window missed. Pair incomplete.", Modifier.testTag("jee_advanced_missed"))
                Journey.Phase.CLOCK_LOCKED -> Text("Clock uncertain. Journey locked.", Modifier.testTag("jee_advanced_locked"), color = MaterialTheme.colorScheme.error)
                else -> {}
            }
        }
        val active = state.active
        if (active != null) {
            val paper = state.activePaper()
            if (active.phase == JeeSundayStudentSubmission.Phase.EDITING) {
                val q = active.timer.interaction.current()
                Text("Section ${q.sectionIndex + 1}: +${q.fullMarks} / −${q.penalty}" +
                    if (q.subsetPartialCredit) " · partial credit applies" else "",
                    Modifier.padding(horizontal = 16.dp).testTag("jee_advanced_section_policy"),
                    style = MaterialTheme.typography.bodySmall)
            }
            JeeSundaySubmissionPreview(
                state = active,
                onEdit = { onEdit(paper, it) },
                onRequest = { onRequest(paper) },
                onConfirm = { onConfirm(paper, it) },
                onCancel = { onCancel(paper, it) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
