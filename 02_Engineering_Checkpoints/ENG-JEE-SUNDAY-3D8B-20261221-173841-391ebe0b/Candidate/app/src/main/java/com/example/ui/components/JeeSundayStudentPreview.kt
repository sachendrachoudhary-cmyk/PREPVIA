package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.repository.JeeSundayAdmission
import com.example.data.repository.JeeSundayPaperContract
import com.example.data.repository.JeeSundayStudentPresentation

/** Disconnected synthetic-only preview. No nav route, authority token, callbacks, timer, answer
 * writes, result disclosure, or live paper. The next tranche implements typed interaction. */
@Composable
internal fun JeeSundayStudentPreview(state: JeeSundayStudentPresentation.State, modifier: Modifier = Modifier) {
    val route = state.route
    val title = when (route) {
        JeeSundayAdmission.Route.JEE_MAIN -> "JEE Main"
        JeeSundayAdmission.Route.JEE_ADVANCED -> "JEE Advanced"
        else -> null
    }
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
            .testTag("jee_student_preview"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (title == null || state.mode != JeeSundayStudentPresentation.Mode.SYNTHETIC_READ_ONLY) {
            Text(title?.let { "$it Sunday examination" } ?: "Examination unavailable",
                style = MaterialTheme.typography.titleLarge)
            Text("Examination service unavailable", Modifier.testTag("jee_student_blocked"))
        } else {
            val titleText = if (route == JeeSundayAdmission.Route.JEE_ADVANCED)
                "$title - Paper ${state.paperNumber}" else title
            Text(titleText, style = MaterialTheme.typography.headlineSmall)
            Text("Synthetic preview - read only", Modifier.testTag("jee_student_read_only"),
                color = MaterialTheme.colorScheme.primary)
            Text("${state.questions.size} questions  |  ${state.maximumMarks} maximum marks")
            state.questions.firstOrNull()?.let { q ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Question 1 of ${state.questions.size}", style = MaterialTheme.typography.titleMedium)
                        Text(when (q.subject) {
                            JeeSundayPaperContract.Subject.PHYSICS -> "Physics"
                            JeeSundayPaperContract.Subject.CHEMISTRY -> "Chemistry"
                            JeeSundayPaperContract.Subject.MATHEMATICS -> "Mathematics"
                            else -> q.subject.name
                        })
                        Text(q.prompt, Modifier.testTag("jee_student_question"))
                        Text(when (q.kind) {
                            JeeSundayPaperContract.Kind.SINGLE_CHOICE -> "Single choice"
                            JeeSundayPaperContract.Kind.MULTIPLE_CHOICE -> "Multiple choice"
                            JeeSundayPaperContract.Kind.INTEGER -> "Integer answer"
                            JeeSundayPaperContract.Kind.DECIMAL_RANGE -> "Numerical answer"
                            else -> q.kind.name
                        }, Modifier.testTag("jee_student_kind"))
                        q.options.forEach { option ->
                            Text("${option.label}. ${option.text}", Modifier.testTag("jee_student_option_${option.label}"))
                        }
                    }
                }
            }
        }
    }
}

