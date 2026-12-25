package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.data.model.AdaptiveRecommendationEntity
import com.example.data.model.AdaptiveTeachingMode
import com.example.data.model.AdminAdaptiveConfigEntity
import com.example.data.model.ChapterReadiness
import com.example.data.model.ConceptKnowledgeState
import com.example.data.model.LearnerConceptStateEntity
import com.example.data.model.MistakeDiagnosisEntity
import com.example.data.model.PlannedActivity
import com.example.data.model.ReadinessSnapshotEntity
import com.example.data.model.WeakAreaAnalysis
import com.example.ui.theme.MasteryHigh
import com.example.ui.theme.MasteryLow
import com.example.ui.theme.MasteryMed
import com.example.ui.viewmodel.TeachingEngineViewModel
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AdaptiveLearningScreen(
    viewModel: TeachingEngineViewModel,
    uiState: UiState,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(
        "Daily Plan & Actions",
        "NEET Readiness",
        "Mistake Diagnosis",
        "Knowledge State & Engine"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Engine Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF673AB7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Prepvia Adaptive Engine",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = Color(0xFFEDE7F6),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "PHASE 2B",
                                        color = Color(0xFF673AB7),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Deterministic Mastery 2.0 • Spaced Repetition • Root Cause Diagnosis",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.refreshAdaptiveDashboard() },
                        modifier = Modifier.testTag("refresh_adaptive_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Scrollable Sub-tabs
                ScrollableTabRow(
                    selectedTabIndex = uiState.adaptiveTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = Color(0xFF673AB7),
                    edgePadding = 0.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[uiState.adaptiveTab]),
                            color = Color(0xFF673AB7)
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = uiState.adaptiveTab == index,
                            onClick = { viewModel.setAdaptiveTab(index) },
                            modifier = Modifier.testTag("adaptive_subtab_$index"),
                            text = {
                                Text(
                                    text = title,
                                    fontWeight = if (uiState.adaptiveTab == index) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 12.sp,
                                    color = if (uiState.adaptiveTab == index) Color(0xFF673AB7) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        )
                    }
                }
            }
        }

        // Tab Content Views
        Box(modifier = Modifier.fillMaxSize()) {
            when (uiState.adaptiveTab) {
                0 -> DailyPlanAndRecommendationsView(viewModel = viewModel, uiState = uiState)
                1 -> NeetReadinessAndChaptersView(viewModel = viewModel, uiState = uiState)
                2 -> MistakeDiagnosisAndRecoveryView(viewModel = viewModel, uiState = uiState)
                3 -> KnowledgeMapAndConfigView(viewModel = viewModel, uiState = uiState)
            }
        }
    }
}

/**
 * Tab 0: Daily Plan & Recommendations View
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DailyPlanAndRecommendationsView(
    viewModel: TeachingEngineViewModel,
    uiState: UiState
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Daily Time-Aware Study Plan Selector
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                tint = Color(0xFF673AB7),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Personalized Daily Study Plan",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            color = Color(0xFFEDE7F6),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "${uiState.selectedAllocatedMinutes} Min Session",
                                color = Color(0xFF673AB7),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Select your available study time today. The engine automatically balances mistake recovery, spaced revision, and high-yield NEET practice.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Time Slot Selectors: 5m, 15m, 30m, 60m
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(5, 15, 30, 60).forEach { mins ->
                            val isSelected = uiState.selectedAllocatedMinutes == mins
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { viewModel.setAllocatedPlanMinutes(mins) }
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) Color(0xFF673AB7) else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(10.dp)
                                    ),
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) Color(0xFFEDE7F6) else MaterialTheme.colorScheme.surface
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${mins}m",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (isSelected) Color(0xFF673AB7) else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = when(mins) {
                                            5 -> "Sprint"
                                            15 -> "Quick"
                                            30 -> "Standard"
                                            else -> "Deep"
                                        },
                                        fontSize = 10.sp,
                                        color = if (isSelected) Color(0xFF673AB7) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Planned Activities
                    Text(
                        text = "SCHEDULED ACTIVITIES (${uiState.plannedActivities.size})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (uiState.plannedActivities.isEmpty()) {
                        Text(
                            text = "No activities generated yet. Select a duration above to calculate your plan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        uiState.plannedActivities.forEach { act ->
                            PlannedActivityItem(
                                activity = act,
                                onStart = {
                                    viewModel.selectConcept(act.conceptId)
                                    viewModel.setStudentTab(1)
                                }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }

        // Section: Real-time Adaptive Recommendations
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFF673AB7),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Priority AI Recommendations",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    color = Color(0xFFE8F5E9),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Step 26 Engine",
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        if (uiState.adaptiveRecommendations.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No pending recommendations. Keep practicing questions to feed the adaptive algorithm!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(uiState.adaptiveRecommendations) { rec ->
                AdaptiveRecommendationCard(
                    recommendation = rec,
                    conceptName = uiState.concepts.find { it.id == rec.conceptId }?.name ?: "NEET Concept",
                    onAction = {
                        viewModel.selectConcept(rec.conceptId)
                        when (rec.action) {
                            "STUDY_NOW", "LEARN_PREREQUISITE" -> viewModel.setStudentTab(1)
                            "REVISE_NOW" -> viewModel.setStudentTab(1)
                            "PRACTICE_NOW" -> viewModel.setStudentTab(3)
                            "RECOVER_MISTAKE" -> viewModel.setAdaptiveTab(2)
                            else -> viewModel.setStudentTab(2)
                        }
                    }
                )
            }
        }
    }
}

/**
 * Tab 1: NEET Readiness & Chapter Breakdown View
 */
@Composable
private fun NeetReadinessAndChaptersView(
    viewModel: TeachingEngineViewModel,
    uiState: UiState
) {
    val readiness = uiState.latestReadiness

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Overall Readiness Hero Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "NEET Biology Readiness Index",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Multi-factor exam prediction model (v2.0)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            color = Color(0xFFEDE7F6),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Speed,
                                    contentDescription = null,
                                    tint = Color(0xFF673AB7),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${readiness?.overallBiologyReadiness?.toInt() ?: 45}%",
                                    color = Color(0xFF673AB7),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Marks Projection Badge
                    Surface(
                        color = Color(0xFFF3E5F5),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Surface(
                                        color = Color(0xFFEDE7F6),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "LEARNING ANALYTICS ESTIMATE",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF673AB7),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            text = "${readiness?.estimatedNeetMarks ?: 160}",
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF4A148C)
                                        )
                                        Text(
                                            text = " / 360 Marks",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Target: 340+ (Govt Seat)",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Gap: ${340 - (readiness?.estimatedNeetMarks ?: 160)} marks",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if ((readiness?.estimatedNeetMarks ?: 160) >= 340) Color(0xFF2E7D32) else Color(0xFFC62828)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Analytics heuristic estimate based on curriculum mastery & coverage. Not a guaranteed exam score or admission probability.",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 6-Factor Subsystem Metrics Grid
                    Text(
                        text = "READINESS FACTOR BREAKDOWN",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ReadinessFactorRow(
                        label = "Syllabus Coverage",
                        value = "${readiness?.syllabusCoveragePct?.toInt() ?: 20}%",
                        progress = (readiness?.syllabusCoveragePct?.toFloat() ?: 20f) / 100f,
                        color = Color(0xFF2196F3)
                    )
                    ReadinessFactorRow(
                        label = "Active Concept Mastery",
                        value = "${readiness?.activeMasteryAvg?.toInt() ?: 55}%",
                        progress = (readiness?.activeMasteryAvg?.toFloat() ?: 55f) / 100f,
                        color = Color(0xFF4CAF50)
                    )
                    ReadinessFactorRow(
                        label = "Memory Retention Index",
                        value = "${readiness?.retentionIndex?.toInt() ?: 80}%",
                        progress = (readiness?.retentionIndex?.toFloat() ?: 80f) / 100f,
                        color = Color(0xFFFF9800)
                    )
                    ReadinessFactorRow(
                        label = "PYQ Exam Accuracy",
                        value = "${readiness?.pyqMasteryScore?.toInt() ?: 70}%",
                        progress = (readiness?.pyqMasteryScore?.toFloat() ?: 70f) / 100f,
                        color = Color(0xFF9C27B0)
                    )
                    ReadinessFactorRow(
                        label = "Confidence Calibration",
                        value = "${readiness?.confidenceCalibrationScore?.toInt() ?: 75}%",
                        progress = (readiness?.confidenceCalibrationScore?.toFloat() ?: 75f) / 100f,
                        color = Color(0xFF009688)
                    )
                }
            }
        }

        // Section: Chapter-Level Readiness
        item {
            Text(
                text = "CHAPTER-LEVEL READINESS BREAKDOWN",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(uiState.chapterReadinessList) { cr ->
            ChapterReadinessCard(
                chapterReadiness = cr,
                onStudyChapter = {
                    val firstConcept = uiState.concepts.find { it.chapterId == cr.chapterId }
                    if (firstConcept != null) {
                        viewModel.selectConcept(firstConcept.id)
                        viewModel.setStudentTab(1)
                    }
                }
            )
        }
    }
}

/**
 * Tab 2: Mistake Diagnosis & Root-Cause Recovery View
 */
@Composable
private fun MistakeDiagnosisAndRecoveryView(
    viewModel: TeachingEngineViewModel,
    uiState: UiState
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Summary Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.BugReport,
                                contentDescription = null,
                                tint = Color(0xFFD32F2F),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Mistake Diagnosis Engine (v2.0)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            color = Color(0xFFFFEBEE),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "${uiState.unresolvedDiagnoses.size} Unresolved",
                                color = Color(0xFFD32F2F),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Identifies exact cognitive root causes (Prerequisite Gap, Misconception, Careless Error, Memory Lapse) and provides 3 targeted recovery questions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // List of Active Diagnoses
        if (uiState.unresolvedDiagnoses.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Zero Active Mistake Backlog!",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "All diagnosed mistakes have been remediated or no errors logged yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(uiState.unresolvedDiagnoses) { diagnosis ->
                val concept = uiState.concepts.find { it.id == diagnosis.conceptId }
                val question = uiState.allQuestions.find { it.id == diagnosis.questionId }

                MistakeDiagnosisCard(
                    diagnosis = diagnosis,
                    conceptName = concept?.name ?: "NEET Concept",
                    questionStem = question?.prompt ?: "Question prompt",
                    onResolve = { viewModel.resolveMistakeDiagnosis(diagnosis.id) },
                    onEscalate = { viewModel.escalateMistakeDiagnosis(diagnosis.id) },
                    onStudyConcept = {
                        viewModel.selectConcept(diagnosis.conceptId)
                        viewModel.setStudentTab(1)
                    }
                )
            }
        }
    }
}

/**
 * Tab 3: Knowledge Map & Adaptive Engine Config View
 */
@Composable
private fun KnowledgeMapAndConfigView(
    viewModel: TeachingEngineViewModel,
    uiState: UiState
) {
    var recentPerfWeight by remember(uiState.adminAdaptiveConfig) { mutableFloatStateOf(uiState.adminAdaptiveConfig.recentPerformanceWeight.toFloat()) }
    var histPerfWeight by remember(uiState.adminAdaptiveConfig) { mutableFloatStateOf(uiState.adminAdaptiveConfig.historicalPerformanceWeight.toFloat()) }
    var diffWeight by remember(uiState.adminAdaptiveConfig) { mutableFloatStateOf(uiState.adminAdaptiveConfig.questionDifficultyWeight.toFloat()) }
    var retentionWeight by remember(uiState.adminAdaptiveConfig) { mutableFloatStateOf(uiState.adminAdaptiveConfig.retentionScoreWeight.toFloat()) }
    var mistakeWeight by remember(uiState.adminAdaptiveConfig) { mutableFloatStateOf(uiState.adminAdaptiveConfig.mistakeRecoveryWeight.toFloat()) }
    var prereqWeight by remember(uiState.adminAdaptiveConfig) { mutableFloatStateOf(uiState.adminAdaptiveConfig.prerequisiteMasteryWeight.toFloat()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Concept Knowledge States Grid Summary
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Curriculum Knowledge State Distribution",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Real-time state classification across all 34+ NEET Biology concepts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val states = uiState.conceptStates
                    val mastered = states.count { it.state == "MASTERED" }
                    val strong = states.count { it.state == "STRONG" }
                    val proficient = states.count { it.state == "PROFICIENT" }
                    val developing = states.count { it.state == "DEVELOPING" }
                    val learning = states.count { it.state == "LEARNING" }
                    val weak = states.count { it.state == "WEAK" }
                    val atRisk = states.count { it.state == "AT_RISK" }
                    val forgotten = states.count { it.state == "FORGOTTEN" }
                    val unknown = states.count { it.state == "UNKNOWN" } + (uiState.concepts.size - states.size).coerceAtLeast(0)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        KnowledgeStateChip(label = "Mastered", count = mastered, color = Color(0xFF2E7D32), modifier = Modifier.weight(1f))
                        KnowledgeStateChip(label = "Strong", count = strong, color = Color(0xFF43A047), modifier = Modifier.weight(1f))
                        KnowledgeStateChip(label = "Proficient", count = proficient, color = Color(0xFF1E88E5), modifier = Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        KnowledgeStateChip(label = "Developing", count = developing, color = Color(0xFFFB8C00), modifier = Modifier.weight(1f))
                        KnowledgeStateChip(label = "Learning", count = learning, color = Color(0xFF00ACC1), modifier = Modifier.weight(1f))
                        KnowledgeStateChip(label = "Weak", count = weak, color = Color(0xFFE53935), modifier = Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        KnowledgeStateChip(label = "At-Risk", count = atRisk, color = Color(0xFF8E24AA), modifier = Modifier.weight(1f))
                        KnowledgeStateChip(label = "Forgotten", count = forgotten, color = Color(0xFFD81B60), modifier = Modifier.weight(1f))
                        KnowledgeStateChip(label = "Unknown", count = unknown, color = Color(0xFF757575), modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Engine Configuration Sliders
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = null,
                                tint = Color(0xFF673AB7),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Adaptive Algorithm Weights",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = {
                                val updated = uiState.adminAdaptiveConfig.copy(
                                    recentPerformanceWeight = recentPerfWeight.toDouble(),
                                    historicalPerformanceWeight = histPerfWeight.toDouble(),
                                    questionDifficultyWeight = diffWeight.toDouble(),
                                    retentionScoreWeight = retentionWeight.toDouble(),
                                    mistakeRecoveryWeight = mistakeWeight.toDouble(),
                                    prerequisiteMasteryWeight = prereqWeight.toDouble()
                                )
                                viewModel.saveAdminAdaptiveConfig(updated)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Save Weights", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    ConfigWeightSlider(label = "Recent Performance Weight", value = recentPerfWeight, onValueChange = { recentPerfWeight = it })
                    ConfigWeightSlider(label = "Historical Performance Weight", value = histPerfWeight, onValueChange = { histPerfWeight = it })
                    ConfigWeightSlider(label = "Difficulty Scaling Weight", value = diffWeight, onValueChange = { diffWeight = it })
                    ConfigWeightSlider(label = "Retention Score Weight", value = retentionWeight, onValueChange = { retentionWeight = it })
                    ConfigWeightSlider(label = "Mistake Recovery Weight", value = mistakeWeight, onValueChange = { mistakeWeight = it })
                    ConfigWeightSlider(label = "Prerequisite Dependency Weight", value = prereqWeight, onValueChange = { prereqWeight = it })
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Sub-components
// -------------------------------------------------------------

@Composable
private fun PlannedActivityItem(
    activity: PlannedActivity,
    onStart: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                val (badgeBg, badgeText, badgeIcon) = when (activity.activityType) {
                    "RECOVER" -> Triple(Color(0xFFFFEBEE), Color(0xFFD32F2F), Icons.Default.BugReport)
                    "REVISE" -> Triple(Color(0xFFFFF3E0), Color(0xFFE65100), Icons.Default.Refresh)
                    "PRACTICE" -> Triple(Color(0xFFE3F2FD), Color(0xFF1565C0), Icons.Default.Quiz)
                    else -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), Icons.Default.MenuBook)
                }

                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(imageVector = badgeIcon, contentDescription = null, tint = badgeText, modifier = Modifier.size(20.dp))
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = activity.conceptName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = badgeBg,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = activity.activityType,
                                color = badgeText,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = activity.reason,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${activity.allocatedMinutes}m",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(onClick = onStart, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Start",
                        tint = Color(0xFF673AB7)
                    )
                }
            }
        }
    }
}

@Composable
private fun AdaptiveRecommendationCard(
    recommendation: AdaptiveRecommendationEntity,
    conceptName: String,
    onAction: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val (actionColor, actionBg) = when (recommendation.action) {
                        "RECOVER_MISTAKE" -> Pair(Color(0xFFD32F2F), Color(0xFFFFEBEE))
                        "LEARN_PREREQUISITE" -> Pair(Color(0xFFE65100), Color(0xFFFFF3E0))
                        "REVISE_NOW" -> Pair(Color(0xFFF57C00), Color(0xFFFFF8E1))
                        "STUDY_NOW" -> Pair(Color(0xFF2E7D32), Color(0xFFE8F5E9))
                        "PRACTICE_NOW" -> Pair(Color(0xFF1565C0), Color(0xFFE3F2FD))
                        else -> Pair(Color(0xFF673AB7), Color(0xFFEDE7F6))
                    }

                    Surface(
                        color = actionBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = recommendation.action.replace("_", " "),
                            color = actionColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    if (recommendation.isPrimaryDailyFocus) {
                        Surface(
                            color = Color(0xFFFFD54F),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "TOP PRIORITY",
                                color = Color(0xFF5D4037),
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "${recommendation.recommendedDurationMinutes}m",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = conceptName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = recommendation.reason,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Execute Action", fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun ReadinessFactorRow(
    label: String,
    value: String,
    progress: Float,
    color: Color
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(modifier = Modifier.height(3.dp))
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.15f)
        )
    }
}

@Composable
private fun ChapterReadinessCard(
    chapterReadiness: ChapterReadiness,
    onStudyChapter: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chapterReadiness.chapterName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Coverage: ${chapterReadiness.coveragePct.toInt()}% • Retention: ${chapterReadiness.retentionPct.toInt()}%",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = when {
                        chapterReadiness.readinessScore >= 80 -> Color(0xFFE8F5E9)
                        chapterReadiness.readinessScore >= 50 -> Color(0xFFFFF3E0)
                        else -> Color(0xFFFFEBEE)
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${chapterReadiness.readinessScore.toInt()}% Ready",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = when {
                            chapterReadiness.readinessScore >= 80 -> Color(0xFF2E7D32)
                            chapterReadiness.readinessScore >= 50 -> Color(0xFFE65100)
                            else -> Color(0xFFD32F2F)
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (chapterReadiness.weakConcepts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Color(0xFFE65100),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Weak Areas: ${chapterReadiness.weakConcepts.take(2).joinToString(", ")}",
                        fontSize = 11.sp,
                        color = Color(0xFFE65100),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onStudyChapter,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Study Chapter", fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun MistakeDiagnosisCard(
    diagnosis: MistakeDiagnosisEntity,
    conceptName: String,
    questionStem: String,
    onResolve: () -> Unit,
    onEscalate: () -> Unit,
    onStudyConcept: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Root Cause Chip
                Surface(
                    color = when (diagnosis.rootCause) {
                        "PREREQUISITE_GAP" -> Color(0xFFFFEBEE)
                        "MISCONCEPTION" -> Color(0xFFFFF3E0)
                        "CARELESS_ERROR" -> Color(0xFFE1F5FE)
                        "MEMORY_FAILURE" -> Color(0xFFF3E5F5)
                        else -> Color(0xFFEDE7F6)
                    },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = diagnosis.rootCause.replace("_", " "),
                        color = when (diagnosis.rootCause) {
                            "PREREQUISITE_GAP" -> Color(0xFFD32F2F)
                            "MISCONCEPTION" -> Color(0xFFE65100)
                            "CARELESS_ERROR" -> Color(0xFF0288D1)
                            "MEMORY_FAILURE" -> Color(0xFF7B1FA2)
                            else -> Color(0xFF512DA8)
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                // Severity Badge
                Surface(
                    color = when (diagnosis.severity) {
                        "CRITICAL" -> Color(0xFFD32F2F)
                        "SERIOUS" -> Color(0xFFF57C00)
                        "MODERATE" -> Color(0xFFFBC02D)
                        else -> Color(0xFF388E3C)
                    },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = diagnosis.severity,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = conceptName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = questionStem,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = "DIAGNOSTIC EVIDENCE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = diagnosis.evidenceText,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onStudyConcept,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Study Concept", fontSize = 11.sp)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onEscalate,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Escalate", fontSize = 11.sp, color = Color(0xFFD32F2F))
                    }

                    Button(
                        onClick = onResolve,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Mark Resolved", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun KnowledgeStateChip(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                color = color
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun ConfigWeightSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(text = String.format(Locale.US, "%.2f", value), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF673AB7))
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0.0f..1.0f,
            modifier = Modifier.height(24.dp)
        )
    }
}
