package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.repository.JeeSundayAdmission
import com.example.data.repository.JeeSundayControlledResultPreview as Preview
import com.example.data.repository.JeeSundayPaperContract

/** No live routing or result action. Render the latest synthetic gate projection only. */
@Composable
internal fun JeeSundayControlledResultInterface(
    state: Preview.State,
    modifier: Modifier = Modifier
) {
    val title = when (state.route) {
        JeeSundayAdmission.Route.JEE_MAIN -> "JEE Main"
        JeeSundayAdmission.Route.JEE_ADVANCED -> "JEE Advanced"
        else -> "Examination"
    }
    val overall = state.overall
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("jee_controlled_result"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("$title results", style = MaterialTheme.typography.headlineSmall)
            Text("Synthetic result preview — no real result", color = MaterialTheme.colorScheme.primary)
        }
        if (state.status == Preview.Status.SYNTHETIC_RESULT && overall != null) {
            item {
                ElevatedCard(Modifier.fillMaxWidth().testTag("jee_result_marks_card")) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (state.route == JeeSundayAdmission.Route.JEE_ADVANCED) "Combined marks" else "Total marks",
                            style = MaterialTheme.typography.titleMedium)
                        Text("${overall.marks} / ${overall.maximum}",
                            Modifier.testTag("jee_result_marks"), style = MaterialTheme.typography.headlineLarge)
                        Text("${overall.questions} questions")
                        ResultOutcomes(overall)
                    }
                }
            }
            item {
                Text("Subject performance", style = MaterialTheme.typography.titleLarge)
                Card(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        state.subjects.forEach { subject ->
                            val label = when (subject.subject) {
                                JeeSundayPaperContract.Subject.PHYSICS -> "Physics"
                                JeeSundayPaperContract.Subject.CHEMISTRY -> "Chemistry"
                                JeeSundayPaperContract.Subject.MATHEMATICS -> "Mathematics"
                                else -> subject.subject.name
                            }
                            Row(Modifier.fillMaxWidth().testTag("jee_result_subject_${subject.subject.name}"),
                                horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(label)
                                Text("${subject.summary.marks} / ${subject.summary.maximum}",
                                    style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
            }
            if (state.route == JeeSundayAdmission.Route.JEE_ADVANCED) {
                state.papers.forEach { paper ->
                    item {
                        Card(Modifier.fillMaxWidth().testTag("jee_result_paper_${paper.paperNumber}")) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Paper ${paper.paperNumber}", style = MaterialTheme.typography.titleMedium)
                                Text("${paper.summary.marks} / ${paper.summary.maximum}",
                                    style = MaterialTheme.typography.headlineSmall)
                                ResultOutcomes(paper.summary)
                            }
                        }
                    }
                }
            }
        } else {
            item {
                val message = when (state.status) {
                    Preview.Status.AUTH_REQUIRED -> "Authentication required"
                    Preview.Status.SCOPE_BLOCKED -> "Result not available for this examination profile"
                    Preview.Status.INCOMPLETE -> "Result not available — required finalized evidence is incomplete"
                    Preview.Status.BEFORE_RELEASE -> "Result not yet released"
                    Preview.Status.AUTHORITY_UNAVAILABLE -> "Release verification unavailable"
                    Preview.Status.INTEGRITY_BLOCKED -> "Result evidence could not be verified"
                    Preview.Status.DENIED -> "Result access denied"
                    else -> "Result unavailable"
                }
                Card(Modifier.fillMaxWidth().testTag("jee_result_hidden")) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(message, style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.testTag("jee_result_status_${state.status.name}"))
                        Text("No marks or results are displayed.")
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultOutcomes(summary: Preview.Summary) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Full credit")
            Text(summary.full.toString())
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Partial credit")
            Text(summary.partial.toString())
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Incorrect")
            Text(summary.incorrect.toString())
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Unanswered")
            Text(summary.unanswered.toString())
        }
    }
}
