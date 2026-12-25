package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.repository.JeeSundayStudentInteraction
import com.example.data.repository.JeeSundayStudentSubmission as SyntheticSubmission

/** Disconnected synthetic confirmation UI. State owner supplies time samples and invokes reducer.
 * No backend, auth, persistence, real attempt submission or result disclosure. */
@Composable
internal fun JeeSundaySubmissionPreview(
    state: SyntheticSubmission.State,
    onEdit: (JeeSundayStudentInteraction.Event) -> Unit,
    onRequest: () -> Unit,
    onConfirm: (SyntheticSubmission.Confirmation) -> Unit,
    onCancel: (SyntheticSubmission.Confirmation) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().testTag("jee_submission_preview")) {
        when(state.phase) {
            SyntheticSubmission.Phase.EDITING -> {
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Button(onClick = onRequest, modifier = Modifier.fillMaxWidth().testTag("jee_submission_request")) {
                        Text("Review synthetic submission")
                    }
                    if(state.notice == SyntheticSubmission.Notice.INVALID_DRAFTS) {
                        Text("Correct or clear invalid numerical drafts before confirming.",
                            Modifier.testTag("jee_submission_invalid"),
                            color = MaterialTheme.colorScheme.error)
                    }
                }
                JeeSundayTimedInteractionPreview(state.timer,onEdit,Modifier.weight(1f))
            }
            SyntheticSubmission.Phase.CONFIRMING -> {
                val confirmation = state.confirmation
                if(confirmation != null) {
                    Column(Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Confirm synthetic submission", Modifier.testTag("jee_submission_confirmation"),
                            style = MaterialTheme.typography.headlineSmall)
                        Text("Time remaining: ${state.timer.displayTime()}")
                        Text("${confirmation.answered} answered | ${confirmation.unanswered} blank | ${confirmation.marked} review",
                            Modifier.testTag("jee_submission_confirmation_summary"))
                        Text("Confirming locks all draft answers in this preview. No real exam will be submitted.")
                        Button(onClick = { onConfirm(confirmation) },
                            modifier = Modifier.fillMaxWidth().testTag("jee_submission_confirm")) {
                            Text("Confirm preview")
                        }
                        OutlinedButton(onClick = { onCancel(confirmation) },
                            modifier = Modifier.fillMaxWidth().testTag("jee_submission_cancel")) {
                            Text("Return to questions")
                        }
                    }
                }
            }
            SyntheticSubmission.Phase.FINALIZED -> {
                val proof = state.submission
                if(proof != null) {
                    Column(Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Synthetic submission finalized", Modifier.testTag("jee_submission_finalized"),
                            style = MaterialTheme.typography.headlineSmall)
                        Text(if(proof.origin == SyntheticSubmission.Origin.DEADLINE_AUTO)
                            "Time ended - automatically finalized" else "Manually confirmed")
                        Text("${proof.answered} answered | ${proof.unanswered} blank | ${proof.invalidExcluded} invalid excluded",
                            Modifier.testTag("jee_submission_final_counts"))
                        Text("Editing is locked. This is preview evidence only, not an actual submission or result.")
                    }
                }
            }
            SyntheticSubmission.Phase.CLOCK_LOCKED -> {
                Text("Clock unavailable - no submission", Modifier.padding(16.dp).testTag("jee_submission_clock_locked"),
                    style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.error)
                Text("Drafts retained; editing is locked until authoritative recovery is available.",
                    Modifier.padding(horizontal = 16.dp))
            }
            else -> Text("Submission unavailable", Modifier.padding(16.dp))
        }
    }
}

