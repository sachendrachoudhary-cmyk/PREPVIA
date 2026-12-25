package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.repository.JeeSundayStudentInteraction
import com.example.data.repository.JeeSundayStudentTimerRecovery

/** Stateless synthetic countdown renderer. No real clock, process storage, worker or
 * submission. The external synthetic test owner supplies time samples to the reducer. */
@Composable
internal fun JeeSundayTimedInteractionPreview(
    state: JeeSundayStudentTimerRecovery.State,
    onEvent: (JeeSundayStudentInteraction.Event) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().testTag("jee_timed_preview")) {
        Surface(color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Synthetic examination timer", style = MaterialTheme.typography.titleMedium)
                Text(state.displayTime(), Modifier.testTag("jee_timed_countdown"),
                    style = MaterialTheme.typography.headlineMedium)
                when (state.phase) {
                    JeeSundayStudentTimerRecovery.Phase.OPEN -> Text("Time remaining")
                    JeeSundayStudentTimerRecovery.Phase.TIME_ENDED -> Text("Time ended - answer editing locked",
                        Modifier.testTag("jee_timed_ended"), color = MaterialTheme.colorScheme.error)
                    JeeSundayStudentTimerRecovery.Phase.CLOCK_UNCERTAIN -> Text("Clock unavailable - answer editing locked",
                        Modifier.testTag("jee_timed_uncertain"), color = MaterialTheme.colorScheme.error)
                    else -> Text("Timer unavailable")
                }
            }
        }
        if (state.phase == JeeSundayStudentTimerRecovery.Phase.OPEN) {
            JeeSundayStudentInteractionPreview(state.interaction, onEvent, Modifier.weight(1f))
        } else {
            Text("Drafts retained in this preview. No submission or result release.",
                Modifier.padding(16.dp).testTag("jee_timed_locked_notice"))
        }
    }
}

