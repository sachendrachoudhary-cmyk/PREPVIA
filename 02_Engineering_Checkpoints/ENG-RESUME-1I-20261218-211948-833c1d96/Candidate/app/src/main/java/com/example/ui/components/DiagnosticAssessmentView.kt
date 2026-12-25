package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ConceptWithFullDetails
import com.example.data.model.DiagnosticEntity

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiagnosticAssessmentView(
    conceptDetails: ConceptWithFullDetails?,
    selectedAnswers: Map<String, String>, // questionId -> optionId
    isSubmitted: Boolean,
    diagnosticResult: DiagnosticEntity?,
    onSelectAnswer: (questionId: String, optionId: String) -> Unit,
    onSubmitDiagnostic: () -> Unit,
    onResetDiagnostic: () -> Unit,
    onStartStudyAtTier: (tier: String) -> Unit,
    onOpenAiTutor: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (conceptDetails == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Please select a concept from the dashboard to begin the diagnostic test.")
        }
        return
    }

    val diagnosticQuestions = conceptDetails.questions.take(3)
    val answeredCount = diagnosticQuestions.count { selectedAnswers.containsKey(it.question.id) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            // Header Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("banner_diagnostic_header"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Quiz,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "3-Question Rapid Diagnostic",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "PRD §4 Engine",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Assessing prior knowledge for: ${conceptDetails.concept.name}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Answer 3 curated questions to calibrate your personalized learning tier (Beginner vs. Intermediate).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Answered $answeredCount of ${diagnosticQuestions.size}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${((answeredCount.toDouble() / diagnosticQuestions.size.coerceAtLeast(1)) * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { answeredCount.toFloat() / diagnosticQuestions.size.coerceAtLeast(1) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }
            }
        }

        // Diagnostic Result Card (if submitted)
        if (isSubmitted && diagnosticResult != null) {
            item {
                DiagnosticOutcomeCard(
                    result = diagnosticResult,
                    onStartStudyAtTier = onStartStudyAtTier,
                    onOpenAiTutor = onOpenAiTutor,
                    onRetake = onResetDiagnostic
                )
            }
        }

        // Questions List
        itemsIndexed(diagnosticQuestions, key = { _, q -> q.question.id }) { index, qWithOpts ->
            DiagnosticQuestionItem(
                index = index + 1,
                questionWithOptions = qWithOpts,
                selectedOptionId = selectedAnswers[qWithOpts.question.id],
                isSubmitted = isSubmitted,
                onSelectOption = { optId ->
                    if (!isSubmitted) {
                        onSelectAnswer(qWithOpts.question.id, optId)
                    }
                }
            )
        }

        // Submit / Reset Action Buttons
        item {
            if (!isSubmitted) {
                Button(
                    onClick = onSubmitDiagnostic,
                    enabled = answeredCount == diagnosticQuestions.size,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_submit_diagnostic"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit Diagnostic & Get Level Placement", fontWeight = FontWeight.Bold)
                }
            } else {
                OutlinedButton(
                    onClick = onResetDiagnostic,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("btn_retake_diagnostic"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Retake Diagnostic Assessment")
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun DiagnosticOutcomeCard(
    result: DiagnosticEntity,
    onStartStudyAtTier: (String) -> Unit,
    onOpenAiTutor: () -> Unit,
    onRetake: () -> Unit
) {
    val isBeginner = result.level == "Beginner"
    val tierColor = if (isBeginner) Color(0xFFE65100) else Color(0xFF2E7D32)
    val recommendedTier = if (isBeginner) "simple" else "standard"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_diagnostic_outcome"),
        colors = CardDefaults.cardColors(
            containerColor = if (isBeginner) Color(0xFFFFF3E0) else Color(0xFFE8F5E9)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isBeginner) Icons.Default.Warning else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = tierColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Diagnostic Placement Result",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = tierColor
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = tierColor.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "Score: ${result.scorePct}%",
                        color = tierColor,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Assigned Level: ${result.level} Tier",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isBeginner) {
                    "Your score indicates fundamental concepts should be reinforced first. We have routed your notes to the Simple Explanation tier (prerequisite analogies & intuitive models)."
                } else {
                    "Great conceptual grasp! You are ready for Standard NCERT & Advanced Entrance-level material."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // PRD §4.3: Flag AI Tutor Follow-up if score < 33%
            if (result.flagTutorFollowUp) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFFFEBEE)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFC62828),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "AI Tutor Follow-Up Recommended",
                                color = Color(0xFFC62828),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                text = "Score was under 33%. Ask the Grounded AI Tutor to explain the foundational logic step-by-step.",
                                color = Color(0xFFB71C1C),
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onStartStudyAtTier(recommendedTier) },
                    colors = ButtonDefaults.buttonColors(containerColor = tierColor),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isBeginner) "Study Simple Tier" else "Study Standard Tier",
                        fontSize = 11.sp
                    )
                }

                if (result.flagTutorFollowUp) {
                    OutlinedButton(
                        onClick = onOpenAiTutor,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("AI Tutor", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosticQuestionItem(
    index: Int,
    questionWithOptions: com.example.data.model.QuestionWithOptions,
    selectedOptionId: String?,
    isSubmitted: Boolean,
    onSelectOption: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("diagnostic_question_$index"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "QUESTION $index OF 3",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 10.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "${questionWithOptions.question.difficulty} • NEET",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            AcademicText(
                text = questionWithOptions.question.prompt,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Options
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                questionWithOptions.options.forEach { opt ->
                    val isSelected = selectedOptionId == opt.id
                    val isCorrect = opt.isCorrect

                    val (containerColor, borderColor, textColor) = when {
                        isSubmitted && isCorrect -> Triple(
                            Color(0xFFE8F5E9),
                            Color(0xFF2E7D32),
                            Color(0xFF1B5E20)
                        )
                        isSubmitted && isSelected && !isCorrect -> Triple(
                            Color(0xFFFFEBEE),
                            Color(0xFFC62828),
                            Color(0xFFB71C1C)
                        )
                        isSelected -> Triple(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        else -> Triple(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.outlineVariant,
                            MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isSubmitted) { onSelectOption(opt.id) }
                            .testTag("diagnostic_option_${opt.label}"),
                        shape = RoundedCornerShape(8.dp),
                        color = containerColor,
                        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(borderColor.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = opt.label,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = borderColor
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            AcademicText(
                                text = opt.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = textColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (isSubmitted) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "NCERT Rationale",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        AcademicText(
                            text = questionWithOptions.question.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
