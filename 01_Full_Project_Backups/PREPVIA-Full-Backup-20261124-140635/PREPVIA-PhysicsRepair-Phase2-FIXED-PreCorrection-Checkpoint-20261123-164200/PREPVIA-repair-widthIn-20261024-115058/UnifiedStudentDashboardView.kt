package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.ChapterEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.LearnerProfileEntity
import com.example.data.model.RevisionCardEntity
import com.example.data.model.SubjectEntity

/**
 * ============================================================================
 * PREPVIA UNIFIED STUDENT DASHBOARD
 * Clean, single-learner dashboard strictly aligned to the active examination:
 * NEET, JEE Main, or JEE Advanced.
 * Displays:
 * 1. Selected Exam header & Switcher
 * 2. Exam-Filtered Subjects (NEET: Bio/Phys/Chem; JEE: Math/Phys/Chem)
 * 3. Today's Learning Actions
 * 4. Weak Concepts
 * 5. Pending Revision (Rapid Recall)
 * 6. Practice Recommendation
 * 7. Upcoming Test (with +4/-1 exam marking rules)
 * 8. Overall Mastery & Progress
 * ============================================================================
 */
@Composable
fun UnifiedStudentDashboardView(
    profile: LearnerProfileEntity,
    subjects: List<SubjectEntity>,
    chapters: List<ChapterEntity>,
    weakConcepts: List<ConceptEntity>,
    pendingRevisions: List<RevisionCardEntity>,
    upcomingTest: AssessmentDefinitionEntity?,
    masteredCount: Int,
    totalConceptCount: Int,
    overallReadinessPct: Double,
    projectedMarks: Int,
    maxPossibleMarks: Int,
    onChangeExamClick: () -> Unit,
    onStartLesson: (conceptId: String) -> Unit,
    onStartPractice: (conceptId: String) -> Unit,
    onStartRevision: (cardId: String) -> Unit,
    onLaunchTest: (assessmentId: String) -> Unit,
    onViewMistakes: () -> Unit,
    onSubjectClick: (subjectId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isJee = profile.targetExam.startsWith("JEE")
    val examDisplayName = when (profile.targetExam) {
        "JEE_MAIN" -> "JEE Main"
        "JEE_ADVANCED" -> "JEE Advanced"
        else -> "NEET"
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("unified_student_dashboard"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            // 1. Exam Header & Switcher Banner
            ExamHeaderCard(
                examName = examDisplayName,
                learnerName = profile.fullName,
                isJee = isJee,
                overallReadinessPct = overallReadinessPct,
                projectedMarks = projectedMarks,
                maxPossibleMarks = maxPossibleMarks,
                onChangeExamClick = onChangeExamClick
            )
        }

        // 2. Exam-Filtered Subjects Row
        item {
            Text(
                text = "Target Subjects ($examDisplayName)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                subjects.forEach { subject ->
                    val subjectColor = when {
                        subject.id.contains("bio") -> Color(0xFF2E7D32)
                        subject.id.contains("math") -> Color(0xFF1565C0)
                        subject.id.contains("phys") -> Color(0xFFE65100)
                        else -> Color(0xFF6A1B9A)
                    }
                    val icon = when {
                        subject.id.contains("bio") -> Icons.Default.MedicalServices
                        subject.id.contains("math") -> Icons.Default.Calculate
                        subject.id.contains("phys") -> Icons.Default.Science
                        else -> Icons.Default.Psychology
                    }
                    val chapterCount = chapters.count { it.subjectId == subject.id }

                    SubjectReadinessCard(
                        subjectName = subject.name,
                        chapterCount = chapterCount,
                        accentColor = subjectColor,
                        icon = icon,
                        onClick = { onSubjectClick(subject.id) },
                        modifier = Modifier.widthIn(min = 144.dp, max = 200.dp).width(160.dp)
                    )
                }
            }
        }

        // 3. Today's Learning Actions
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_today_action"),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Today's Learning Action",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val actionTitle = if (weakConcepts.isNotEmpty()) {
                        "Target Weak Concept: ${weakConcepts.first().name}"
                    } else if (pendingRevisions.isNotEmpty()) {
                        "Complete Rapid Recall: ${pendingRevisions.first().title}"
                    } else {
                        "Start Diagnostic Calibration for $examDisplayName"
                    }

                    Text(
                        text = actionTitle,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (weakConcepts.isNotEmpty()) {
                                onStartLesson(weakConcepts.first().id)
                            } else if (pendingRevisions.isNotEmpty()) {
                                onStartRevision(pendingRevisions.first().id)
                            } else if (chapters.isNotEmpty()) {
                                onStartLesson(chapters.first().id)
                            }
                        },
                        modifier = Modifier.testTag("btn_start_today_action")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Start Now")
                    }
                }
            }
        }

        // 4. Progress & Mastery
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_mastery_progress"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Curriculum Mastery & Progress",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Mastered Concepts: $masteredCount / $totalConceptCount",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "${overallReadinessPct.toInt()}% Ready",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val progressFraction = if (totalConceptCount > 0) {
                        (masteredCount.toFloat() / totalConceptCount.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }

        // 5. Weak Concepts List (Exam-Filtered)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Weak Concepts (${weakConcepts.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                if (weakConcepts.isNotEmpty()) {
                    Text(
                        text = "Resolve in Mistake Book",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable(onClick = onViewMistakes)
                            .testTag("btn_view_all_mistakes")
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (weakConcepts.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("No critical weak concepts detected in $examDisplayName.", fontSize = 13.sp)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    weakConcepts.take(3).forEach { concept ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onStartLesson(concept.id) }
                                .testTag("card_weak_concept_${concept.id}"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = concept.name, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                                Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // 6. Pending Rapid Revision Cards
        item {
            Text(
                text = "Pending Rapid Revision (${pendingRevisions.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (pendingRevisions.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("All rapid revisions are up to date!", fontSize = 13.sp)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    pendingRevisions.take(3).forEach { card ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onStartRevision(card.id) }
                                .testTag("card_pending_rev_${card.id}"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(card.title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "${card.readTimeSeconds}s Read â€¢ ${card.cardType}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(
                                    onClick = { onStartRevision(card.id) },
                                    modifier = Modifier.testTag("btn_quick_recall_${card.id}")
                                ) {
                                    Text("Recall", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7. Practice Recommendation & Upcoming Test
        item {
            Text(
                text = "Upcoming Assessment & Practice",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            val test = upcomingTest
            if (test != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_upcoming_test"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = test.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "+${test.marksPerQuestion} / -${test.negativeMarks} Marks",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = test.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { onLaunchTest(test.id) },
                            modifier = Modifier.testTag("btn_launch_upcoming_test")
                        ) {
                            Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Launch Test (${test.durationSeconds / 60} mins)")
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("No tests scheduled. Explore practice MCQs in Practice Tab.", fontSize = 13.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ExamHeaderCard(
    examName: String,
    learnerName: String,
    isJee: Boolean,
    overallReadinessPct: Double,
    projectedMarks: Int,
    maxPossibleMarks: Int,
    onChangeExamClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_exam_header"),
        colors = CardDefaults.cardColors(
            containerColor = if (isJee) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Aspirant: $learnerName",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = examName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                OutlinedButton(
                    onClick = onChangeExamClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("btn_change_exam")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Switch Exam", fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Projected Score",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$projectedMarks / $maxPossibleMarks",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Readiness Calibrated",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${overallReadinessPct.toInt()}%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectReadinessCard(
    subjectName: String,
    chapterCount: Int,
    accentColor: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.testTag("card_subject_${subjectName.lowercase().replace(" ", "_")}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(accentColor.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = subjectName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
            Text(
                text = "$chapterCount Chapters",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

