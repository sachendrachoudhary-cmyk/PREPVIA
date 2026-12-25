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

@Composable
fun JeeTestLibraryView(
    examType: String,
    assessments: List<AssessmentDefinitionEntity>,
    onStartAssessment: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val examTitle = when (examType) {
        "JEE_ADVANCED" -> "JEE Advanced"
        else -> "JEE Main"
    }

    val matchingAssessments = assessments
        .filter { it.isPublished && it.examType == examType }
        .distinctBy { it.id }
        .sortedWith(
            compareBy<AssessmentDefinitionEntity> { it.assessmentType }
                .thenBy { it.title }
        )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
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
                text = "Showing published $examTitle assessments only.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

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
                            text = "No $examTitle tests are available yet.",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "No assessments from another exam will be shown here.",
                            style = MaterialTheme.typography.bodyMedium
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
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Start Test")
                        }
                    }
                }
            }
        }
    }
}