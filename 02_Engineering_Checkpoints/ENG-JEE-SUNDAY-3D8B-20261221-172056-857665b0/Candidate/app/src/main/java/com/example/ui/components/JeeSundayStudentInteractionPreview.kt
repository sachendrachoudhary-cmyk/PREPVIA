package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.repository.JeeSundayAdmission
import com.example.data.repository.JeeSundayPaperContract
import com.example.data.repository.JeeSundayStudentInteraction as DraftFlow

/** Synthetic-only stateless renderer. The event owner must reduce against latest state.
 * Disconnected from production navigation and all persistent stores. */
@Composable
internal fun JeeSundayStudentInteractionPreview(
    state: DraftFlow.State,
    onEvent: (DraftFlow.Event) -> Unit,
    modifier: Modifier = Modifier
) {
    val q = state.current()
    val draft = state.currentDraft()
    val counts = state.summary()
    val status = state.statusAt(state.currentIndex)
    val title = if (state.paper.route == JeeSundayAdmission.Route.JEE_ADVANCED)
        "JEE Advanced - Paper ${state.paper.paperNumber}" else "JEE Main"
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("jee_interaction_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            Text("Synthetic interaction preview - drafts are not saved", color = MaterialTheme.colorScheme.primary)
            Text("${counts.answered} answered | ${counts.unanswered} blank | ${counts.invalid} invalid | ${counts.marked} review",
                Modifier.testTag("jee_interaction_summary"),
                style = MaterialTheme.typography.bodyMedium)
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                OutlinedButton(
                    onClick = { onEvent(DraftFlow.navigate(state, state.currentIndex - 1)) },
                    enabled = state.currentIndex > 0,
                    modifier = Modifier.testTag("jee_interaction_previous")
                ) { Text("Previous") }
                Button(
                    onClick = { onEvent(DraftFlow.navigate(state, state.currentIndex + 1)) },
                    enabled = state.currentIndex + 1 < state.paper.questions.size,
                    modifier = Modifier.testTag("jee_interaction_next")
                ) { Text("Next") }
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Question ${state.currentIndex + 1} of ${state.paper.questions.size}",
                        Modifier.testTag("jee_interaction_number"),
                        style = MaterialTheme.typography.titleMedium)
                    Text(when(q.subject) {
                        JeeSundayPaperContract.Subject.PHYSICS -> "Physics"
                        JeeSundayPaperContract.Subject.CHEMISTRY -> "Chemistry"
                        JeeSundayPaperContract.Subject.MATHEMATICS -> "Mathematics"
                        else -> q.subject.name
                    })
                    Text(q.prompt, Modifier.testTag("jee_interaction_question"))
                    when(q.kind) {
                        JeeSundayPaperContract.Kind.SINGLE_CHOICE,
                        JeeSundayPaperContract.Kind.MULTIPLE_CHOICE -> {
                            Text(if (q.kind == JeeSundayPaperContract.Kind.SINGLE_CHOICE) "Select one option" else "Select all applicable options")
                            q.options.forEach { option ->
                                FilterChip(
                                    selected = option.id in draft.selectedIds,
                                    onClick = { onEvent(DraftFlow.option(state, option.id)) },
                                    label = { Text("${option.label}. ${option.text}") },
                                    modifier = Modifier.fillMaxWidth().testTag("jee_interaction_option_${option.label}")
                                )
                            }
                        }
                        else -> {
                            val invalid = status == DraftFlow.Status.INVALID || status == DraftFlow.Status.MARKED_INVALID
                            OutlinedTextField(
                                value = draft.numericDraft,
                                onValueChange = { value -> if (value.length <= 48) onEvent(DraftFlow.number(state, value)) },
                                label = { Text(if (q.kind == JeeSundayPaperContract.Kind.INTEGER) "Integer answer" else "Numerical answer") },
                                singleLine = true,
                                isError = invalid,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                modifier = Modifier.fillMaxWidth().testTag("jee_interaction_numeric")
                            )
                            if (invalid) Text("Enter a valid ${if (q.kind == JeeSundayPaperContract.Kind.INTEGER) "integer" else "number (up to two decimal places)"}.",
                                Modifier.testTag("jee_interaction_invalid"),
                                color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onEvent(DraftFlow.clear(state)) },
                    modifier = Modifier.weight(1f).testTag("jee_interaction_clear")) { Text("Clear") }
                OutlinedButton(onClick = { onEvent(DraftFlow.review(state)) },
                    modifier = Modifier.weight(1f).testTag("jee_interaction_review")) {
                    Text(if (state.currentMarked()) "Remove review" else "Mark review")
                }
            }
        }
        item {
            Text("Question palette", style = MaterialTheme.typography.titleMedium)
            Text("A: answered · B: blank · I: invalid · R: marked for review", style = MaterialTheme.typography.bodySmall)
        }
        items((state.paper.questions.indices.toList()).chunked(5)) { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { i ->
                    val label = when(state.statusAt(i)) {
                        DraftFlow.Status.ANSWERED -> "A"
                        DraftFlow.Status.INVALID -> "I"
                        DraftFlow.Status.MARKED_ANSWERED -> "A+R"
                        DraftFlow.Status.MARKED_INVALID -> "I+R"
                        DraftFlow.Status.MARKED_UNANSWERED -> "B+R"
                        else -> "B"
                    }
                    val target = Modifier.weight(1f).testTag("jee_interaction_palette_${i+1}")
                    if (i == state.currentIndex) {
                        Button(onClick = { onEvent(DraftFlow.navigate(state, i)) },
                            modifier = target, contentPadding = PaddingValues(4.dp)) { Text("${i+1}\n$label") }
                    } else {
                        OutlinedButton(onClick = { onEvent(DraftFlow.navigate(state, i)) },
                            modifier = target, contentPadding = PaddingValues(4.dp)) { Text("${i+1}\n$label") }
                    }
                }
                repeat(5-row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

