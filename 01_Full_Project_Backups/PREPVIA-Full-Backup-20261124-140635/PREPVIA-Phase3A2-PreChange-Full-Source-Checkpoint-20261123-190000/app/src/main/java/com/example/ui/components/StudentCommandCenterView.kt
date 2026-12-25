package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CommandAlert
import com.example.data.model.CommandAlertLevel
import com.example.data.model.CommandMissionType
import com.example.data.model.DailyVelocityTracker
import com.example.data.model.StudentCommandCenterState
import com.example.data.model.SubjectCommandSummary
import com.example.data.model.SubjectType
import com.example.data.model.TacticalMissionPayload

/**
 * ============================================================================
 * AI TEACHING ENGINE — PHASE 5L
 * STUDENT COMMAND CENTER MASTER VIEW
 *
 * Unified operational command center for NEET 720:
 * - Mission Readiness Header (Projected Score 0..720, Target 650+, Gap)
 * - Daily Velocity & Study Momentum Tracker
 * - Quick-Strike Mission Dispatcher
 * - Urgent Intervention Alerts
 * - 3-Subject Tactical Command Panels (Bio, Chem, Phys)
 * ============================================================================
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentCommandCenterView(
    state: StudentCommandCenterState,
    onDispatchMission: (CommandMissionType) -> Unit,
    onLaunchSubject: (SubjectType) -> Unit = {},
    onResolveAlert: (String) -> Unit = {},
    onRefresh: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
            .testTag("student_command_center"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        // 1. Mission Control Header
        item {
            CommandCenterHeader(
                state = state,
                onRefresh = onRefresh
            )
        }

        // 2. Daily Velocity & Momentum Meter
        item {
            DailyVelocityCard(
                velocity = state.dailyVelocity
            )
        }

        // 3. Quick-Strike Action Dispatcher
        item {
            QuickStrikeMissionsSection(
                onDispatchMission = onDispatchMission
            )
        }

        // 4. Urgent Intervention Alerts (if present)
        if (state.urgentAlerts.isNotEmpty()) {
            item {
                UrgentAlertsSection(
                    alerts = state.urgentAlerts,
                    onDispatchMission = onDispatchMission,
                    onResolveAlert = onResolveAlert
                )
            }
        }

        // 5. 3-Subject Tactical Panels (Bio, Chem, Phys)
        item {
            Text(
                text = "Subject Command Panels (720 Marks)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        items(state.subjectSummaries) { summary ->
            SubjectCommandCard(
                summary = summary,
                onActionClick = { onLaunchSubject(summary.subjectType) }
            )
        }

        // 6. Anti-Bias Multi-Subject Fairness Card
        item {
            AntiBiasFairnessCard(
                fairnessScore = state.antiBiasFairnessScore
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Top Mission Control Header displaying 720 score projection and tactical readiness.
 */
@Composable
fun CommandCenterHeader(
    state: StudentCommandCenterState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("command_center_header"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "NEET 720 COMMAND CENTER",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Tactical Mission Control",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when (state.tacticalReadinessStatus) {
                        "MISSION_READY" -> Color(0xFF2E7D32)
                        "CRITICAL_GAPS" -> Color(0xFFC62828)
                        "CALIBRATING" -> Color(0xFF1565C0)
                        else -> Color(0xFF6A1B9A)
                    },
                    modifier = Modifier.testTag("mission_readiness_badge")
                ) {
                    Text(
                        text = state.tacticalReadinessStatus.replace("_", " "),
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Projected Score vs Target
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "PROJECTED NEET SCORE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.testTag("projected_score_720")
                    ) {
                        Text(
                            text = "${state.projectedScore720}",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = " / 720",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.testTag("gap_to_target_badge")
                ) {
                    Text(
                        text = "TARGET: ${state.targetScore720}+",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (state.gapToTarget == 0) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                        border = BorderStroke(1.dp, if (state.gapToTarget == 0) Color(0xFF81C784) else Color(0xFFFFB74D))
                    ) {
                        Text(
                            text = if (state.gapToTarget == 0) "Target Met!" else "Gap: -${state.gapToTarget} pts",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = if (state.gapToTarget == 0) Color(0xFF2E7D32) else Color(0xFFE65100),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Overall Readiness Bar
            LinearProgressIndicator(
                progress = { (state.overallReadinessPct / 100.0).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surface
            )
        }
    }
}

/**
 * Daily velocity and study streak card.
 */
@Composable
fun DailyVelocityCard(
    velocity: DailyVelocityTracker,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_velocity_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = "Velocity",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Today's Study Velocity",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when (velocity.velocityStatus) {
                        "AHEAD_OF_PACE" -> Color(0xFFE8F5E9)
                        "ON_TRACK" -> Color(0xFFE3F2FD)
                        "BEHIND_PACE" -> Color(0xFFFFF3E0)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier.testTag("velocity_status_chip")
                ) {
                    Text(
                        text = velocity.velocityStatus.replace("_", " "),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when (velocity.velocityStatus) {
                            "AHEAD_OF_PACE" -> Color(0xFF2E7D32)
                            "ON_TRACK" -> Color(0xFF1565C0)
                            "BEHIND_PACE" -> Color(0xFFE65100)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.testTag("daily_questions_meter")) {
                    Text(
                        text = "Questions Solved",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${velocity.questionsAttemptedToday} / ${velocity.targetQuestionsPerDay} target",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Active Streak",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.testTag("study_streak_chip")
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "Streak",
                            tint = Color(0xFFFF6D00),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${velocity.currentStreakDays} Days",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF6D00)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { (velocity.questionsCompletionPct / 100.0).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = Color(0xFF2E7D32),
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}

/**
 * Tactical Strike Action quick-launch row.
 */
@Composable
fun QuickStrikeMissionsSection(
    onDispatchMission: (CommandMissionType) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("strike_actions_row")
    ) {
        Text(
            text = "Tactical Quick-Strike Missions",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                StrikeActionButton(
                    title = "Mistake Drill",
                    subtitle = "Recover Errors",
                    icon = Icons.Default.BookmarkRemove,
                    tag = "strike_action_mistake_recovery",
                    containerColor = Color(0xFFFFEBEE),
                    contentColor = Color(0xFFC62828),
                    onClick = { onDispatchMission(CommandMissionType.MISTAKE_RECOVERY) }
                )
            }
            item {
                StrikeActionButton(
                    title = "Spaced Recall",
                    subtitle = "5-Min Review",
                    icon = Icons.Default.Refresh,
                    tag = "strike_action_rapid_recall",
                    containerColor = Color(0xFFE8F5E9),
                    contentColor = Color(0xFF2E7D32),
                    onClick = { onDispatchMission(CommandMissionType.RAPID_SPACED_RECALL) }
                )
            }
            item {
                StrikeActionButton(
                    title = "High-Yield",
                    subtitle = "Core Priority",
                    icon = Icons.Default.AutoAwesome,
                    tag = "strike_action_high_yield",
                    containerColor = Color(0xFFEDE7F6),
                    contentColor = Color(0xFF6A1B9A),
                    onClick = { onDispatchMission(CommandMissionType.HIGH_YIELD_CONCEPT) }
                )
            }
            item {
                StrikeActionButton(
                    title = "Numerical Drill",
                    subtitle = "Physics & Chem",
                    icon = Icons.Default.Calculate,
                    tag = "strike_action_numerical",
                    containerColor = Color(0xFFFFF3E0),
                    contentColor = Color(0xFFE65100),
                    onClick = { onDispatchMission(CommandMissionType.NUMERICAL_PROBLEM_SOLVING) }
                )
            }
            item {
                StrikeActionButton(
                    title = "Sunday Mock",
                    subtitle = "Full 720 Exam",
                    icon = Icons.Default.Timer,
                    tag = "strike_action_mock_exam",
                    containerColor = Color(0xFFE3F2FD),
                    contentColor = Color(0xFF1565C0),
                    onClick = { onDispatchMission(CommandMissionType.SUNDAY_FULL_MOCK) }
                )
            }
        }
    }
}

@Composable
fun StrikeActionButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tag: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.3f)),
        modifier = Modifier
            .width(130.dp)
            .height(95.dp)
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = contentColor.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Urgent intervention alerts section.
 */
@Composable
fun UrgentAlertsSection(
    alerts: List<CommandAlert>,
    onDispatchMission: (CommandMissionType) -> Unit,
    onResolveAlert: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("urgent_alerts_section"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.NotificationsActive,
                contentDescription = "Alerts",
                tint = Color(0xFFD32F2F),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Tactical Urgent Alerts (${alerts.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        alerts.forEach { alert ->
            UrgentAlertCard(
                alert = alert,
                onAction = { onDispatchMission(alert.actionableMission) }
            )
        }
    }
}

@Composable
fun UrgentAlertCard(
    alert: CommandAlert,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("urgent_alert_item"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = when (alert.level) {
                CommandAlertLevel.CRITICAL -> Color(0xFFFFEBEE)
                CommandAlertLevel.WARNING -> Color(0xFFFFF8E1)
                else -> Color(0xFFF3E5F5)
            }
        ),
        border = BorderStroke(
            1.dp,
            when (alert.level) {
                CommandAlertLevel.CRITICAL -> Color(0xFFEF9A9A)
                CommandAlertLevel.WARNING -> Color(0xFFFFE082)
                else -> Color(0xFFCE93D8)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alert.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = when (alert.level) {
                        CommandAlertLevel.CRITICAL -> Color(0xFFB71C1C)
                        CommandAlertLevel.WARNING -> Color(0xFFF57F17)
                        else -> Color(0xFF4A148C)
                    }
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = alert.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Button(
                onClick = onAction,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when (alert.level) {
                        CommandAlertLevel.CRITICAL -> Color(0xFFC62828)
                        CommandAlertLevel.WARNING -> Color(0xFFF57F17)
                        else -> Color(0xFF6A1B9A)
                    }
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("action_dispatch_button")
            ) {
                Text(
                    text = alert.actionLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Individual subject command card (Biology 360, Chemistry 180, Physics 180).
 */
@Composable
fun SubjectCommandCard(
    summary: SubjectCommandSummary,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tag = when (summary.subjectType) {
        SubjectType.BIOLOGY -> "subject_command_card_bio"
        SubjectType.CHEMISTRY -> "subject_command_card_chem"
        SubjectType.PHYSICS -> "subject_command_card_phys"
        else -> "subject_command_card"
    }

    val themeColor = when (summary.subjectType) {
        SubjectType.BIOLOGY -> Color(0xFF2E7D32)
        SubjectType.CHEMISTRY -> Color(0xFF00695C)
        SubjectType.PHYSICS -> Color(0xFF1565C0)
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onActionClick)
            .testTag(tag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(themeColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = summary.subjectName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "${summary.projectedMarks} / ${summary.maxMarks} Marks",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = themeColor
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Weakness & Next Action
            if (summary.weakestConceptName != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Weakness",
                        tint = Color(0xFFE65100),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Weakest Link: ${summary.weakestConceptName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE65100),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = summary.immediateNextAction,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Open Mission",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = themeColor
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open",
                        tint = themeColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

/**
 * Multi-subject anti-bias fairness score card.
 */
@Composable
fun AntiBiasFairnessCard(
    fairnessScore: Double,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("anti_bias_fairness_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = "Fairness",
                    tint = if (fairnessScore >= 80.0) Color(0xFF2E7D32) else Color(0xFFE65100),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Curriculum Balance & Anti-Bias",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (fairnessScore >= 80.0) "Balanced 720 study distribution" else "Skew detected across subjects",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "${fairnessScore.toInt()}%",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (fairnessScore >= 80.0) Color(0xFF2E7D32) else Color(0xFFE65100)
            )
        }
    }
}
