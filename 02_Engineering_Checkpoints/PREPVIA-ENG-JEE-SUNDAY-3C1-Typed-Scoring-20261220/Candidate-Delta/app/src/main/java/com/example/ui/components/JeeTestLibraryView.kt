package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.repository.JeeSundayAdmission
import androidx.compose.ui.platform.testTag

@Composable
fun JeeTestLibraryView(
    examType: String,
    assessments: List<AssessmentDefinitionEntity>,
    onStartAssessment: (String) -> Unit,
    modifier: Modifier = Modifier,
    sundayAuth: JeeSundayAdmission.Auth = JeeSundayAdmission.Auth.UNAVAILABLE
) {
    val route = JeeSundayAdmission.route(examType)
    if (!JeeSundayLibraryPolicy.isJee(route)) {
        TestLibraryScopeUnavailable(modifier)
        return
    }
    val examTitle = JeeSundayLibraryPolicy.title(route)

    // Deduplicate before filtering so a duplicate cannot override a held row.
    val matchingAssessments = assessments
        .distinctBy { it.id }
        .filter {
            JeeSundayLibraryPolicy.practiceVisible(
                examType, it.examType, it.assessmentType, it.isPublished,
                it.startTime, it.endTime, it.resultReleaseTime
            )
        }
        .sortedWith(
            compareBy<AssessmentDefinitionEntity> { it.assessmentType }
                .thenBy { it.title }
        )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("jee_library_list")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "$examTitle Test Library",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Practice tests and weekly exam status.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        item { JeeSundayStatusCard(route, sundayAuth) }

        if (matchingAssessments.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "No $examTitle practice tests are available yet.",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        } else {
            items(matchingAssessments, key = { it.id }) { assessment ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = assessment.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        if (assessment.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = assessment.description,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "${assessment.questionCount} questions",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "${(assessment.durationSeconds + 59) / 60} min",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "${assessment.maximumMarks} marks",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { onStartAssessment(assessment.id) },
                            modifier = Modifier.fillMaxWidth().testTag("jee_practice_start_${assessment.id}")
                        ) {
                            Text("Start Test")
                        }
                    }
                }
            }
        }
    }
}

/** The current release has no trusted live authority. This card intentionally has no launch CTA,
 * local clock/countdown, question data, or synthetic eligibility token. */
@Composable
internal fun JeeSundayStatusCard(route: JeeSundayAdmission.Route, auth: JeeSundayAdmission.Auth) {
    if (!JeeSundayLibraryPolicy.isJee(route)) return
    val advanced = route == JeeSundayAdmission.Route.JEE_ADVANCED
    Card(
        modifier = Modifier.fillMaxWidth().testTag("jee_sunday_status_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "${JeeSundayLibraryPolicy.title(route)} Sunday test",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Not available yet",
                modifier = Modifier.testTag("jee_sunday_unavailable"),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                if (advanced) "Planned format: Paper 1 and Paper 2 · 180 min each"
                else "Planned format: 75 questions · 300 marks · 180 min",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                if (advanced) "Planned weekly start: Sunday, 11:00 AM IST (Paper 1). Paper 2 timing will be announced."
                else "Planned weekly start: Sunday, 11:00 AM IST.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                JeeSundayLibraryPolicy.status(auth),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
internal fun TestLibraryScopeUnavailable(modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(16.dp).testTag("test_library_scope_unavailable"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Test library unavailable", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Select a supported examination in your profile to view its tests.", style = MaterialTheme.typography.bodyMedium)
    }
}
