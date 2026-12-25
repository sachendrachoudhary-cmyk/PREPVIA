package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChapterProgressItem
import com.example.data.model.LearnerProfileEntity
import com.example.data.model.StudentProgressSnapshot
import com.example.data.model.WeakConceptProgressItem
import kotlin.math.roundToInt

@Composable
fun StudentProgressIntelligenceScreen(
    snapshot: StudentProgressSnapshot,
    profile: LearnerProfileEntity,
    onRefresh: () -> Unit,
    onNextBestAction: (actionType: String, targetId: String) -> Unit,
    onStartStudy: (conceptId: String) -> Unit,
    onStartPractice: (conceptId: String) -> Unit,
    onOpenMistakes: () -> Unit,
    onOpenRevision: () -> Unit,
    onOpenPyqs: () -> Unit,
    onOpenTests: () -> Unit,
    onSelectChapter: (chapterId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAllChapters by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("progress_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            // Screen Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "BIOLOGY PREPARATION",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = "Your Preparation Intelligence",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF2E7D32))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Curriculum practice",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("refresh_progress_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Progress Data",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // 1. Primary NEET Biology Readiness & Projected Score Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("readiness_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                ),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "NEET BIOLOGY READINESS",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (snapshot.isFirstTimeStudent) MaterialTheme.colorScheme.surfaceVariant else Color(0xFF1B5E20).copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = if (snapshot.isFirstTimeStudent) "Starting Phase" else "${snapshot.readinessPercent.roundToInt()}% Ready",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (snapshot.isFirstTimeStudent) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF2E7D32)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (snapshot.isFirstTimeStudent) "0.0%" else "${String.format("%.1f", snapshot.readinessPercent)}%",
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.testTag("readiness_score_text")
                            )
                            Text(
                                text = if (snapshot.isFirstTimeStudent) "Complete practice questions to compute readiness" else "Multi-factor NCERT syllabus readiness",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Projected Score Tile
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "PROJECTED SCORE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = "${snapshot.projectedBiologyScore} / 360",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.testTag("projected_score_text")
                                )
                                Text(
                                    text = "Based on current data",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { (snapshot.readinessPercent / 100f).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    )
                }
            }
        }

        // 2. What Should I Study Now? (Next Best Action Card)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("next_best_action_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f))
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "WHAT SHOULD I STUDY NOW?",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary,
                                letterSpacing = 0.8.sp
                            )
                        }

                        val actionTagColor = when (snapshot.nextBestActionType) {
                            "RECOVER" -> Color(0xFFC62828)
                            "REVISE" -> Color(0xFFE65100)
                            "PREREQUISITE" -> Color(0xFF6A1B9A)
                            "TEST" -> Color(0xFF0277BD)
                            else -> MaterialTheme.colorScheme.primary
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = actionTagColor.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = snapshot.nextBestActionType.replace("_", " "),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = actionTagColor,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = snapshot.nextBestActionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = snapshot.nextBestActionReason,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Goal: ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = snapshot.nextBestActionExpectedOutcome,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            onNextBestAction(snapshot.nextBestActionType, snapshot.nextBestActionTargetId)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("next_best_action_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = when (snapshot.nextBestActionType) {
                                "RECOVER" -> Icons.Default.BookmarkRemove
                                "REVISE" -> Icons.Default.Refresh
                                "TEST" -> Icons.Default.Timer
                                "PRACTICE" -> Icons.Default.Quiz
                                else -> Icons.Default.MenuBook
                            },
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (snapshot.nextBestActionType) {
                                "RECOVER" -> "Recover Mistake Now"
                                "REVISE" -> "Start Spaced Revision"
                                "TEST" -> "Take Chapter Test"
                                "PRACTICE" -> "Start Targeted Practice"
                                "PREREQUISITE" -> "Learn Prerequisite Concept"
                                else -> "Start Learning Concept"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 3. Concept Mastery Distribution
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mastery_distribution_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CONCEPT MASTERY DISTRIBUTION",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${snapshot.totalConcepts} Active Concepts",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Multi-Segment Distribution Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        val total = snapshot.totalConcepts.coerceAtLeast(1).toFloat()
                        if (snapshot.masteredConcepts > 0) {
                            Box(
                                modifier = Modifier
                                    .weight((snapshot.masteredConcepts / total).coerceAtLeast(0.01f))
                                    .height(10.dp)
                                    .background(Color(0xFF2E7D32))
                            )
                        }
                        if (snapshot.strongConcepts > 0) {
                            Box(
                                modifier = Modifier
                                    .weight((snapshot.strongConcepts / total).coerceAtLeast(0.01f))
                                    .height(10.dp)
                                    .background(Color(0xFF43A047))
                            )
                        }
                        if (snapshot.proficientConcepts > 0) {
                            Box(
                                modifier = Modifier
                                    .weight((snapshot.proficientConcepts / total).coerceAtLeast(0.01f))
                                    .height(10.dp)
                                    .background(Color(0xFF0288D1))
                            )
                        }
                        if (snapshot.developingConcepts > 0) {
                            Box(
                                modifier = Modifier
                                    .weight((snapshot.developingConcepts / total).coerceAtLeast(0.01f))
                                    .height(10.dp)
                                    .background(Color(0xFFFB8C00))
                            )
                        }
                        if (snapshot.weakConcepts > 0) {
                            Box(
                                modifier = Modifier
                                    .weight((snapshot.weakConcepts / total).coerceAtLeast(0.01f))
                                    .height(10.dp)
                                    .background(Color(0xFFE53935))
                            )
                        }
                        if (snapshot.unknownConcepts > 0) {
                            Box(
                                modifier = Modifier
                                    .weight((snapshot.unknownConcepts / total).coerceAtLeast(0.01f))
                                    .height(10.dp)
                                    .background(Color(0xFFB0BEC5))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Knowledge States Grid
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MasteryBadgeItem(
                                label = "Mastered",
                                count = snapshot.masteredConcepts,
                                color = Color(0xFF2E7D32),
                                modifier = Modifier.weight(1f)
                            )
                            MasteryBadgeItem(
                                label = "Strong",
                                count = snapshot.strongConcepts,
                                color = Color(0xFF43A047),
                                modifier = Modifier.weight(1f)
                            )
                            MasteryBadgeItem(
                                label = "Proficient",
                                count = snapshot.proficientConcepts,
                                color = Color(0xFF0288D1),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MasteryBadgeItem(
                                label = "Developing",
                                count = snapshot.developingConcepts,
                                color = Color(0xFFFB8C00),
                                modifier = Modifier.weight(1f)
                            )
                            MasteryBadgeItem(
                                label = "Weak / At Risk",
                                count = snapshot.weakConcepts + snapshot.atRiskConcepts,
                                color = Color(0xFFE53935),
                                modifier = Modifier.weight(1f)
                            )
                            MasteryBadgeItem(
                                label = "Not Started",
                                count = snapshot.unknownConcepts,
                                color = Color(0xFF78909C),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 4. Performance Metrics (2x2 Quad Cards)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Row 1: Questions & PYQs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricQuadCard(
                        title = "PRACTICE MCQS",
                        primaryValue = "${snapshot.questionsAttempted}",
                        secondaryLabel = if (snapshot.questionsAttempted > 0) "${snapshot.questionAccuracy}% Accuracy" else "0 Attempts",
                        subtitle = "Total Biology Bank: ${snapshot.totalAvailableQuestions}",
                        icon = Icons.Default.Quiz,
                        accentColor = MaterialTheme.colorScheme.primary,
                        actionText = "Practice",
                        onAction = { onStartPractice("") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_mcqs_card")
                    )

                    MetricQuadCard(
                        title = "EXAM-MAPPED PRACTICE",
                        primaryValue = "${snapshot.pyqsAttempted}",
                        secondaryLabel = if (snapshot.pyqsAttempted > 0) "${snapshot.pyqAccuracy}% Accuracy" else "0 Attempted",
                        subtitle = "Mapping rows: ${snapshot.totalAvailablePyqs}",
                        icon = Icons.Default.Star,
                        accentColor = Color(0xFFF57C00),
                        actionText = "Practice",
                        onAction = onOpenPyqs,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_pyq_card")
                    )
                }

                // Row 2: NEET Tests & Spaced Revision
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricQuadCard(
                        title = "NEET TESTS",
                        primaryValue = "${snapshot.testsCompleted}",
                        secondaryLabel = if (snapshot.testsCompleted > 0) "Avg: ${snapshot.averageTestScore.roundToInt()}%" else "No tests yet",
                        subtitle = if (snapshot.bestTestScore > 0) "Best: ${snapshot.bestTestScore.roundToInt()}%" else "Chapter & Mock Tests",
                        icon = Icons.Default.Timer,
                        accentColor = Color(0xFF0288D1),
                        actionText = "Test Library",
                        onAction = onOpenTests,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_tests_card")
                    )

                    MetricQuadCard(
                        title = "SPACED REVISION",
                        primaryValue = "${snapshot.revisionDueToday + snapshot.revisionOverdue}",
                        secondaryLabel = "${snapshot.revisionOverdue} Overdue",
                        subtitle = "${snapshot.revisionDueSoon} Due Soon",
                        icon = Icons.Default.Refresh,
                        accentColor = if (snapshot.revisionOverdue > 0) Color(0xFFD32F2F) else Color(0xFF388E3C),
                        actionText = "Revise",
                        onAction = onOpenRevision,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_revision_card")
                    )
                }
            }
        }

        // 5. Mistakes & Recovery Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mistakes_status_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (snapshot.unresolvedMistakes > 0) Color(0xFFFFEBEE) else MaterialTheme.colorScheme.surface
                ),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(
                        if (snapshot.unresolvedMistakes > 0) Color(0xFFEF5350) else MaterialTheme.colorScheme.outline
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (snapshot.unresolvedMistakes > 0) Color(0xFFD32F2F) else Color(0xFF2E7D32),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (snapshot.unresolvedMistakes > 0) Icons.Default.BookmarkRemove else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "MISTAKE BOOK",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (snapshot.unresolvedMistakes > 0) Color(0xFFC62828) else Color(0xFF2E7D32)
                            )
                            Text(
                                text = if (snapshot.unresolvedMistakes > 0) {
                                    "${snapshot.unresolvedMistakes} Unresolved (${snapshot.criticalMistakes} Critical · ${snapshot.seriousMistakes} Serious)"
                                } else {
                                    "Zero unresolved misconceptions!"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenMistakes,
                        modifier = Modifier.testTag("recover_mistakes_btn"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (snapshot.unresolvedMistakes > 0) Color(0xFFC62828) else MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            text = if (snapshot.unresolvedMistakes > 0) "Recover" else "View",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // 6. Weakness Intelligence (Needs Attention Section)
        if (snapshot.topWeakConcepts.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weak_concepts_section")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color(0xFFD32F2F),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "NEEDS ATTENTION",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD32F2F)
                            )
                        }
                        Text(
                            text = "${snapshot.topWeakConcepts.size} Priority Concepts",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        snapshot.topWeakConcepts.forEach { item ->
                            WeakConceptRow(
                                item = item,
                                onAction = {
                                    when (item.actionType) {
                                        "RECOVER" -> onOpenMistakes()
                                        "REVISE" -> onStartStudy(item.conceptId)
                                        "PRACTICE" -> onStartPractice(item.conceptId)
                                        else -> onStartStudy(item.conceptId)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // 7. Chapter Progress Breakdown
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chapter_progress_section")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "CHAPTER PROGRESS",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Syllabus Mastery by Chapter",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = { showAllChapters = !showAllChapters },
                        modifier = Modifier.testTag("all_chapters_toggle"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (showAllChapters) "Show Top" else "View All (${snapshot.chapterProgressList.size})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = if (showAllChapters) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val displayedChapters = if (showAllChapters) {
                    snapshot.chapterProgressList
                } else {
                    snapshot.chapterProgressList.take(5)
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    displayedChapters.forEach { chapter ->
                        ChapterProgressCard(
                            item = chapter,
                            onClick = { onSelectChapter(chapter.chapterId) }
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MasteryBadgeItem(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.1f),
        modifier = modifier.padding(horizontal = 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
        }
    }
}

@Composable
private fun MetricQuadCard(
    title: String,
    primaryValue: String,
    secondaryLabel: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    actionText: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = primaryValue,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = secondaryLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                fontSize = 11.sp
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onAction,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(6.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 4.dp, horizontal = 8.dp)
            ) {
                Text(
                    text = actionText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun WeakConceptRow(
    item: WeakConceptProgressItem,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.conceptName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${item.chapterName} · ${item.reason}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onAction,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("weak_item_action_${item.conceptId}"),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when (item.actionType) {
                        "RECOVER" -> Color(0xFFC62828)
                        "REVISE" -> Color(0xFFE65100)
                        else -> MaterialTheme.colorScheme.primary
                    }
                )
            ) {
                Text(
                    text = item.actionLabel,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun ChapterProgressCard(
    item: ChapterProgressItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.chapterName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when (item.revisionStatus) {
                        "Overdue" -> Color(0xFFFFEBEE)
                        "Due Today" -> Color(0xFFFFF3E0)
                        "Up to Date" -> Color(0xFFE8F5E9)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Text(
                        text = item.revisionStatus,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = when (item.revisionStatus) {
                            "Overdue" -> Color(0xFFC62828)
                            "Due Today" -> Color(0xFFE65100)
                            "Up to Date" -> Color(0xFF2E7D32)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${item.masteredConcepts}/${item.totalConcepts} Concepts Mastered (${item.masteryPercent.roundToInt()}%)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = if (item.questionsAttempted > 0) "${item.questionsAttempted} MCQs · ${item.accuracyPercent.roundToInt()}% Acc" else "0 MCQs attempted",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (item.questionsAttempted > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { (item.masteryPercent / 100f).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (item.masteryPercent >= 75.0) Color(0xFF2E7D32) else if (item.masteryPercent >= 50.0) Color(0xFFFB8C00) else Color(0xFFE53935),
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}
