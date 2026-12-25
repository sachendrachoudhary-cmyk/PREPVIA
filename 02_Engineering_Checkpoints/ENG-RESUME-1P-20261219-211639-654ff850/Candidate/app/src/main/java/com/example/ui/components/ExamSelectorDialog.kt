package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ExamSelectorDialog(
    currentExam: String,
    currentName: String,
    onDismiss: () -> Unit,
    onConfirm: (exam: String, name: String) -> Unit
) {
    var selectedExam by remember { mutableStateOf(currentExam) }
    var learnerName by remember { mutableStateOf(currentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Target Exam & Learner Profile",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = learnerName,
                    onValueChange = { learnerName = it },
                    label = { Text("Aspirant Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_aspirant_name")
                )

                Text(
                    text = "Select Primary Competitive Exam",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // NEET Option
                ExamCardOption(
                    title = "NEET (National Eligibility Cum Entrance Test)",
                    subject = "Medical • 10 Core Biology Concepts Live",
                    icon = Icons.Default.MedicalServices,
                    tag = "ACTIVE PILOT",
                    tagColor = Color(0xFF2E7D32),
                    isSelected = selectedExam == "NEET",
                    onClick = { selectedExam = "NEET" }
                )

                // JEE Main Option
                ExamCardOption(
                    title = "JEE Main (Engineering Entrance)",
                    subject = "Mathematics • 13 Units & Full Syllabus Live",
                    icon = Icons.Default.LocalFireDepartment,
                    tag = "ACTIVE",
                    tagColor = Color(0xFF2E7D32),
                    isSelected = selectedExam == "JEE_MAIN",
                    onClick = { selectedExam = "JEE_MAIN" }
                )

                // JEE Advanced Option
                ExamCardOption(
                    title = "JEE Advanced (IIT Entrance)",
                    subject = "Advanced Mathematics • Multi-Concept & Numerical",
                    icon = Icons.Default.School,
                    tag = "ACTIVE",
                    tagColor = Color(0xFF6A1B9A),
                    isSelected = selectedExam == "JEE_ADVANCED",
                    onClick = { selectedExam = "JEE_ADVANCED" }
                )

                // Foundation Option
                ExamCardOption(
                    title = "K-12 Science Foundation (Olympiad)",
                    subject = "Conceptual Science & Deep Thinking",
                    icon = Icons.Default.Psychology,
                    tag = "BETA",
                    tagColor = Color(0xFF1565C0),
                    isSelected = selectedExam == "FOUNDATION",
                    onClick = { selectedExam = "FOUNDATION" }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedExam, learnerName) },
                modifier = Modifier.testTag("btn_confirm_exam")
            ) {
                Text("Save Profile")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ExamCardOption(
    title: String,
    subject: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tag: String,
    tagColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("exam_option_$tag"),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        border = if (isSelected) CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary)
        ) else null,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(tagColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tagColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = title.take(22) + if (title.length > 22) "..." else "",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = tagColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = tag,
                            color = tagColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = subject,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }
            if (isSelected) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
