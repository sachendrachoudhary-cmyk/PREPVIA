package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AssessmentResultEntity
import com.example.data.model.CrossSubjectMistakePattern
import com.example.data.model.DashboardMode
import com.example.data.model.LearnerProfileEntity
import com.example.data.model.LearningPriorityItem
import com.example.data.model.LearningTrendSnapshot
import com.example.data.model.MixedAssessmentResultBreakdown
import com.example.data.model.StudyStreakRecord
import com.example.data.model.SubjectType
import com.example.data.model.UnifiedChapterReadiness
import com.example.data.model.UnifiedCombinedReadiness
import com.example.data.model.UnifiedDailyStudyPlan
import com.example.data.model.UnifiedNeet720Readiness
import com.example.data.model.UnifiedRevisionItem
import com.example.data.model.UnifiedSubjectReadiness
import com.example.ui.theme.MasteryHigh
import com.example.ui.theme.MasteryLow
import com.example.ui.theme.MasteryMed
import kotlin.math.roundToInt

// Color tokens for subjects
private val BiologyColor = Color(0xFF10B981) // Emerald
private val ChemistryColor = Color(0xFF06B6D4) // Cyan / Teal
private val CombinedColor = Color(0xFF6366F1) // Indigo
private val PhysicsColor = Color(0xFFF59E0B) // Amber (Phase 5)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun UnifiedNeet540DashboardView(
    profile: LearnerProfileEntity,
    combinedReadiness: UnifiedCombinedReadiness?,
    biologyReadiness: UnifiedSubjectReadiness?,
    chemistryReadiness: UnifiedSubjectReadiness?,
    subjectFilter: SubjectType,
    priorities: List<LearningPriorityItem>,
    dailyPlan: UnifiedDailyStudyPlan?,
    chapterReadiness: List<UnifiedChapterReadiness>,
    mistakePatterns: List<CrossSubjectMistakePattern>,
    revisionQueue: List<UnifiedRevisionItem>,
    learningTrends: LearningTrendSnapshot?,
    studyStreak: StudyStreakRecord,
    recentResults: List<AssessmentResultEntity>,
    activeMixedBreakdown: MixedAssessmentResultBreakdown?,
    isLoading: Boolean,
    onSubjectFilterChanged: (SubjectType) -> Unit,
    onRefresh: () -> Unit,
    onPriorityAction: (LearningPriorityItem) -> Unit,
    onStartStudy: (conceptId: String) -> Unit,
    onStartPractice: (conceptId: String) -> Unit,
    onOpenMistakes: () -> Unit,
    onOpenRevision: () -> Unit,
    onOpenTests: () -> Unit,
    onOpenPyqs: () -> Unit,
    onLaunchMixedTest: (questionCount: Int) -> Unit,
    onViewMixedBreakdown: (sessionId: String) -> Unit,
    onDismissMixedBreakdown: () -> Unit,
    dashboardMode: DashboardMode = DashboardMode.NEET_720,
    physicsReadiness: UnifiedSubjectReadiness? = null,
    neet720Readiness: UnifiedNeet720Readiness? = null,
    onDashboardModeChanged: ((DashboardMode) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showMixedTestDialog by remember { mutableStateOf(false) }
    var selectedRevisionDurationTab by remember { mutableStateOf(0) } // 0: 30s, 1: 2m, 2: 5m
    var selectedMistakeFilter by remember { mutableStateOf("ALL") }

    if (showMixedTestDialog) {
        MixedTestLauncherDialog(
            onDismiss = { showMixedTestDialog = false },
            onLaunch = { count ->
                showMixedTestDialog = false
                onLaunchMixedTest(count)
            }
        )
    }

    if (activeMixedBreakdown != null) {
        MixedAssessmentBreakdownDialog(
            breakdown = activeMixedBreakdown,
            onDismiss = onDismissMixedBreakdown,
            onStartAction = {
                onDismissMixedBreakdown()
                onOpenRevision()
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("unified_540_dashboard"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            // 1. Dashboard Header with Scope & Coverage Clarity
            UnifiedDashboardHeader(
                profile = profile,
                isLoading = isLoading,
                onRefresh = onRefresh
            )
            if (onDashboardModeChanged != null) {
                Spacer(modifier = Modifier.height(8.dp))
                DashboardModeSelector(
                    currentMode = dashboardMode,
                    onModeSelected = onDashboardModeChanged
                )
            }
        }

        item {
            if (dashboardMode == DashboardMode.NEET_720) {
                Hero720MarksHubCard(
                    neet720Readiness = neet720Readiness,
                    biologyReadiness = biologyReadiness,
                    chemistryReadiness = chemistryReadiness,
                    physicsReadiness = physicsReadiness,
                    onLaunchMixedTest = { showMixedTestDialog = true }
                )
            } else {
                // 2. Hero 540 Marks Hub Card & Score Projection
                Hero540MarksHubCard(
                    combinedReadiness = combinedReadiness,
                    biologyReadiness = biologyReadiness,
                    chemistryReadiness = chemistryReadiness,
                    onLaunchMixedTest = { showMixedTestDialog = true }
                )
            }
        }

        item {
            // 3. Subject Switcher Segmented Tabs (ALL | BIOLOGY | CHEMISTRY | PHYSICS)
            SubjectSwitcherTabRow(
                selectedSubject = subjectFilter,
                onSubjectSelected = onSubjectFilterChanged,
                dashboardMode = dashboardMode
            )
        }

        // 4. Subject Focus Core Cards
        item {
            when (subjectFilter) {
                SubjectType.COMBINED -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        biologyReadiness?.let { bio ->
                            BiologyFocusCard(
                                readiness = bio,
                                onStudy = { onStartStudy("") },
                                onPractice = { onStartPractice("") }
                            )
                        }
                        chemistryReadiness?.let { chem ->
                            ChemistryFocusCard(
                                readiness = chem,
                                onStudy = { onStartStudy("") },
                                onPractice = { onStartPractice("") }
                            )
                        }
                        if (dashboardMode == DashboardMode.NEET_720) {
                            physicsReadiness?.let { phys ->
                                PhysicsFocusCard(
                                    readiness = phys,
                                    onStudy = { onStartStudy("") },
                                    onPractice = { onStartPractice("") }
                                )
                            }
                        }
                    }
                }
                SubjectType.BIOLOGY -> {
                    biologyReadiness?.let { bio ->
                        BiologyFocusCard(
                            readiness = bio,
                            onStudy = { onStartStudy("") },
                            onPractice = { onStartPractice("") }
                        )
                    }
                }
                SubjectType.CHEMISTRY -> {
                    chemistryReadiness?.let { chem ->
                        ChemistryFocusCard(
                            readiness = chem,
                            onStudy = { onStartStudy("") },
                            onPractice = { onStartPractice("") }
                        )
                    }
                }
                SubjectType.PHYSICS -> {
                    if (physicsReadiness != null) {
                        PhysicsFocusCard(
                            readiness = physicsReadiness,
                            onStudy = { onStartStudy("") },
                            onPractice = { onStartPractice("") }
                        )
                    } else {
                        PhysicsArchitectureStatusCard()
                    }
                }
                else -> {}
            }
        }

        // 5. Next Best Action Card ("WHAT SHOULD I DO NOW?")
        item {
            NextBestActionHeroSection(
                topPriority = priorities.firstOrNull(),
                onActionClicked = { item -> onPriorityAction(item) }
            )
        }

        // 6. Today's Cross-Subject Action Queue
        dailyPlan?.let { plan ->
            item {
                TodayStudyPlanSection(
                    plan = plan,
                    onActionClicked = { item -> onPriorityAction(item) }
                )
            }
        }

        // 7. Quick Action Navigation Shortcuts
        item {
            QuickActionsGrid(
                onOpenStudy = { onStartStudy("") },
                onOpenPractice = { onStartPractice("") },
                onOpenRevision = onOpenRevision,
                onOpenMistakes = onOpenMistakes,
                onOpenPyqs = onOpenPyqs,
                onOpenTests = onOpenTests,
                onLaunchMixedTest = { showMixedTestDialog = true }
            )
        }

        // 8. Weakness Intelligence (Top Weak Concepts)
        val weakChapters = chapterReadiness.filter { it.knowledgeState.name == "WEAK" || it.masteryPct < 60.0 }.take(4)
        if (weakChapters.isNotEmpty() || priorities.any { it.recommendedAction.contains("PRACTICE") || it.recommendedAction.contains("MISTAKE") }) {
            item {
                WeaknessIntelligenceSection(
                    priorities = priorities.filter { it.urgency == "CRITICAL" || it.urgency == "HIGH" }.take(4),
                    weakChapters = weakChapters,
                    onStudyConcept = onStartStudy,
                    onPracticeConcept = onStartPractice
                )
            }
        }

        // 9. Spaced Rapid Recall Queue (30s / 2m / 5m)
        if (revisionQueue.isNotEmpty()) {
            item {
                SpacedRapidRecallSection(
                    revisions = revisionQueue,
                    selectedTab = selectedRevisionDurationTab,
                    onTabSelected = { selectedRevisionDurationTab = it },
                    onRevise = { item -> onStartStudy(item.conceptId) }
                )
            }
        }

        // 10. Cross-Subject Mistake Intelligence
        item {
            MistakeIntelligenceSummaryCard(
                mistakePatterns = mistakePatterns,
                totalUnresolved = combinedReadiness?.totalUnresolvedMistakes ?: 0,
                selectedFilter = selectedMistakeFilter,
                onFilterChanged = { selectedMistakeFilter = it },
                onOpenMistakeBook = onOpenMistakes
            )
        }

        // 11. Recent Assessments & Mixed Breakdown
        if (recentResults.isNotEmpty()) {
            item {
                RecentAssessmentsSection(
                    recentResults = recentResults.take(4),
                    onViewBreakdown = onViewMixedBreakdown,
                    onOpenTests = onOpenTests
                )
            }
        }

        // 12. Learning Trends & Study Consistency
        item {
            StudyConsistencyAndTrendsCard(
                streak = studyStreak,
                trends = learningTrends
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * 1. Unified Dashboard Header
 */
@Composable
fun UnifiedDashboardHeader(
    profile: LearnerProfileEntity,
    isLoading: Boolean,
    onRefresh: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_header"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "AI TEACHING ENGINE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.2.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = "540 MARKS COVERED",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 9.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = "Your NEET Preparation",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Biology (360) + Chemistry (180) • Physics (180) in Phase 5",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        IconButton(
            onClick = onRefresh,
            modifier = Modifier.testTag("refresh_dashboard_button")
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh Intelligence",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * 2. Hero 540 Marks Hub Card
 */
@Composable
fun Hero540MarksHubCard(
    combinedReadiness: UnifiedCombinedReadiness?,
    biologyReadiness: UnifiedSubjectReadiness?,
    chemistryReadiness: UnifiedSubjectReadiness?,
    onLaunchMixedTest: () -> Unit
) {
    val projectedCombined = combinedReadiness?.combinedProjectedMarks ?: 0
    val maxMarks = 540
    val targetMarks = 490
    val readinessPct = combinedReadiness?.combinedReadinessPct ?: 0.0
    val isDataSufficient = combinedReadiness?.isDataSufficient == true
    val confidenceLabel = combinedReadiness?.confidenceIndicator ?: "Preliminary"
    val performanceLabel = combinedReadiness?.performanceLabel ?: "Build your study history to unlock your readiness estimate."

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_540_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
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
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "PROJECTED NEET SCORE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Covered Syllabus (540 Marks)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when {
                        confidenceLabel.contains("High", ignoreCase = true) -> BiologyColor.copy(alpha = 0.15f)
                        confidenceLabel.contains("Calibrating", ignoreCase = true) -> Color(0xFFF59E0B).copy(alpha = 0.15f)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Text(
                        text = confidenceLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            confidenceLabel.contains("High", ignoreCase = true) -> BiologyColor
                            confidenceLabel.contains("Calibrating", ignoreCase = true) -> Color(0xFFD97706)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Score Display & Gauge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = if (isDataSufficient || projectedCombined > 0) "$projectedCombined" else "--",
                            fontSize = 42.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = " / $maxMarks",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                        )
                    }

                    Text(
                        text = if (isDataSufficient) "Target: $targetMarks/540 (${(targetMarks - projectedCombined).coerceAtLeast(0)} marks gap)"
                        else "Calibrating based on initial practice",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${readinessPct.roundToInt()}%",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Readiness",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Linear Progress Indicator
            LinearProgressIndicator(
                progress = (readinessPct / 100.0).toFloat().coerceIn(0.02f, 1f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(14.dp))

            // Subject Split Breakdown Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Biology Component
                val bioProj = biologyReadiness?.projectedMarks ?: 0
                val bioPct = biologyReadiness?.readinessPct ?: 0.0
                SubjectMiniProgressCard(
                    subjectName = "Biology",
                    maxMarks = 360,
                    projectedMarks = bioProj,
                    readinessPct = bioPct,
                    color = BiologyColor,
                    isDataSufficient = biologyReadiness?.isDataSufficient == true,
                    modifier = Modifier.weight(1f)
                )

                // Chemistry Component
                val chemProj = chemistryReadiness?.projectedMarks ?: 0
                val chemPct = chemistryReadiness?.readinessPct ?: 0.0
                SubjectMiniProgressCard(
                    subjectName = "Chemistry",
                    maxMarks = 180,
                    projectedMarks = chemProj,
                    readinessPct = chemPct,
                    color = ChemistryColor,
                    isDataSufficient = chemistryReadiness?.isDataSufficient == true,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Honest status banner & quick mixed test launcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = performanceLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onLaunchMixedTest,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("launch_mixed_test_hero_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Quiz,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Mixed Test", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun SubjectMiniProgressCard(
    subjectName: String,
    maxMarks: Int,
    projectedMarks: Int,
    readinessPct: Double,
    color: Color,
    isDataSufficient: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = subjectName,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Text(
                    text = "${readinessPct.roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (isDataSufficient || projectedMarks > 0) "$projectedMarks / $maxMarks" else "Calibrating",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = (readinessPct / 100.0).toFloat().coerceIn(0.05f, 1f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = color,
                trackColor = color.copy(alpha = 0.15f)
            )
        }
    }
}

/**
 * 3. Subject Switcher Segmented Tabs
 */
@Composable
fun SubjectSwitcherTabRow(
    selectedSubject: SubjectType,
    onSubjectSelected: (SubjectType) -> Unit,
    dashboardMode: DashboardMode = DashboardMode.NEET_720
) {
    val options = listOf(
        Pair(SubjectType.COMBINED, if (dashboardMode == DashboardMode.NEET_720) "All (720 Marks)" else "All (540 Marks)"),
        Pair(SubjectType.BIOLOGY, "Biology (360)"),
        Pair(SubjectType.CHEMISTRY, "Chemistry (180)"),
        Pair(SubjectType.PHYSICS, if (dashboardMode == DashboardMode.NEET_720) "Physics (180)" else "Physics (Prep)")
    )

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { (subject, label) ->
                val isSelected = selectedSubject == subject
                val tabColor = when (subject) {
                    SubjectType.BIOLOGY -> BiologyColor
                    SubjectType.CHEMISTRY -> ChemistryColor
                    SubjectType.PHYSICS -> Color(0xFF3F51B5)
                    else -> MaterialTheme.colorScheme.primary
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSubjectSelected(subject) }
                        .testTag("subject_filter_${subject.name.lowercase()}"),
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                    shadowElevation = if (isSelected) 2.dp else 0.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) tabColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

/**
 * 4A. Biology Focus Card (360 Marks)
 */
@Composable
fun BiologyFocusCard(
    readiness: UnifiedSubjectReadiness,
    onStudy: () -> Unit,
    onPractice: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("biology_focus_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                            .background(BiologyColor, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "NEET BIOLOGY (360 MARKS)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = BiologyColor
                    )
                }

                Text(
                    text = "${readiness.readinessPct.roundToInt()}% Readiness",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4-Stat Metric Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricKpiPill("Mastered", "${readiness.masteredConcepts}", BiologyColor, Modifier.weight(1f))
                MetricKpiPill("Learning", "${readiness.learningConcepts}", Color(0xFF3B82F6), Modifier.weight(1f))
                MetricKpiPill("Weak", "${readiness.weakConcepts}", MasteryLow, Modifier.weight(1f))
                MetricKpiPill("Overdue", "${readiness.overdueRevisions}", Color(0xFFF59E0B), Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Accuracy: ${readiness.recentAccuracyPct.roundToInt()}% • ${readiness.totalConcepts} Concepts",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onStudy,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("bio_study_button")
                    ) {
                        Text("Study", fontSize = 12.sp)
                    }

                    Button(
                        onClick = onPractice,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BiologyColor),
                        modifier = Modifier.testTag("bio_practice_button")
                    ) {
                        Text("Practice", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

/**
 * 4B. Chemistry Focus Card (180 Marks) with Sub-Discipline Breakdown
 */
@Composable
fun ChemistryFocusCard(
    readiness: UnifiedSubjectReadiness,
    onStudy: () -> Unit,
    onPractice: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chemistry_focus_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                            .background(ChemistryColor, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "NEET CHEMISTRY (180 MARKS)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = ChemistryColor
                    )
                }

                Text(
                    text = "${readiness.readinessPct.roundToInt()}% Readiness",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sub-Discipline Progress Pills (Physical, Inorganic, Organic)
            if (readiness.chemistrySubDisciplines.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    readiness.chemistrySubDisciplines.forEach { disc ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = disc.subDiscipline.name.take(8),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${disc.avgMasteryScore.roundToInt()}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ChemistryColor
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // 4-Stat Metric Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricKpiPill("Mastered", "${readiness.masteredConcepts}", ChemistryColor, Modifier.weight(1f))
                MetricKpiPill("Learning", "${readiness.learningConcepts}", Color(0xFF3B82F6), Modifier.weight(1f))
                MetricKpiPill("Weak", "${readiness.weakConcepts}", MasteryLow, Modifier.weight(1f))
                MetricKpiPill("Overdue", "${readiness.overdueRevisions}", Color(0xFFF59E0B), Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Accuracy: ${readiness.recentAccuracyPct.roundToInt()}% • ${readiness.totalConcepts} Concepts",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onStudy,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("chem_study_button")
                    ) {
                        Text("Study", fontSize = 12.sp)
                    }

                    Button(
                        onClick = onPractice,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ChemistryColor),
                        modifier = Modifier.testTag("chem_practice_button")
                    ) {
                        Text("Practice", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun MetricKpiPill(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        }
    }
}

/**
 * 5. Next Best Action Hero Section ("WHAT SHOULD I DO NOW?")
 */
@Composable
fun NextBestActionHeroSection(
    topPriority: LearningPriorityItem?,
    onActionClicked: (LearningPriorityItem) -> Unit
) {
    if (topPriority == null) return

    val subjectColor = if (topPriority.subjectType == SubjectType.CHEMISTRY) ChemistryColor else BiologyColor
    val urgencyColor = when (topPriority.urgency) {
        "CRITICAL" -> MasteryLow
        "HIGH" -> Color(0xFFF59E0B)
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("next_best_action_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "WHAT SHOULD I DO NOW?",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = urgencyColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "${topPriority.urgency} PRIORITY",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = urgencyColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = subjectColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = topPriority.subjectType.displayName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = subjectColor,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = topPriority.chapterName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = topPriority.conceptName.ifBlank { topPriority.chapterName },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = topPriority.priorityReason,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "~${topPriority.estimatedMinutes} mins",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = { onActionClicked(topPriority) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("execute_next_best_action_button")
                ) {
                    Text(
                        text = when (topPriority.recommendedAction) {
                            "RECOVER_MISTAKE", "MISTAKE" -> "Start Recovery"
                            "PRACTICE_WEAK", "PRACTICE" -> "Start Practice"
                            "REVISE_OVERDUE", "REVISE" -> "Start Revision"
                            "LEARN_PREREQUISITE", "LEARN_CONCEPT" -> "Study Concept"
                            "CHAPTER_TEST", "TEST" -> "Take Test"
                            else -> "Start Now"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

/**
 * 6. Today's Cross-Subject Action Queue
 */
@Composable
fun TodayStudyPlanSection(
    plan: UnifiedDailyStudyPlan,
    onActionClicked: (LearningPriorityItem) -> Unit
) {
    val items = listOfNotNull(
        plan.priorityRecovery,
        plan.conceptLearning,
        plan.targetedPractice,
        plan.spacedRevision,
        plan.assessmentTask
    )

    if (items.isEmpty()) return

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "TODAY'S STUDY PLAN",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "${plan.totalEstimatedMinutes} mins • Balanced Cross-Subject Plan",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items.forEach { item ->
                StudyPlanTaskRow(item = item, onClick = { onActionClicked(item) })
            }
        }
    }
}

@Composable
fun StudyPlanTaskRow(
    item: LearningPriorityItem,
    onClick: () -> Unit
) {
    val subjectColor = if (item.subjectType == SubjectType.CHEMISTRY) ChemistryColor else BiologyColor
    val categoryLabel = when (item.recommendedAction) {
        "RECOVER_MISTAKE", "MISTAKE" -> "Mistake Recovery"
        "LEARN_PREREQUISITE", "LEARN_CONCEPT" -> "Core Concept"
        "PRACTICE_WEAK", "PRACTICE" -> "Targeted Practice"
        "REVISE_OVERDUE", "REVISE" -> "Spaced Recall"
        "CHAPTER_TEST", "TEST" -> "Diagnostic Test"
        else -> "Study Task"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("plan_item_${item.conceptId}"),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(subjectColor.copy(alpha = 0.12f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (item.recommendedAction) {
                            "RECOVER_MISTAKE", "MISTAKE" -> Icons.Default.BookmarkRemove
                            "LEARN_PREREQUISITE", "LEARN_CONCEPT" -> Icons.Default.MenuBook
                            "PRACTICE_WEAK", "PRACTICE" -> Icons.Default.CheckCircle
                            "REVISE_OVERDUE", "REVISE" -> Icons.Default.Schedule
                            else -> Icons.Default.Quiz
                        },
                        contentDescription = null,
                        tint = subjectColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = categoryLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = subjectColor,
                            fontSize = 10.sp
                        )
                        Text(
                            text = " • ${item.subjectType.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp
                        )
                    }

                    Text(
                        text = item.conceptName.ifBlank { item.chapterName },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = item.priorityReason,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${item.estimatedMinutes}m",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * 7. Quick Action Navigation Grid
 */
@Composable
fun QuickActionsGrid(
    onOpenStudy: () -> Unit,
    onOpenPractice: () -> Unit,
    onOpenRevision: () -> Unit,
    onOpenMistakes: () -> Unit,
    onOpenPyqs: () -> Unit,
    onOpenTests: () -> Unit,
    onLaunchMixedTest: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "QUICK ACTIONS",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickActionButton("Study", Icons.Default.MenuBook, BiologyColor, onOpenStudy, Modifier.weight(1f))
            QuickActionButton("Practice", Icons.Default.CheckCircle, Color(0xFF3B82F6), onOpenPractice, Modifier.weight(1f))
            QuickActionButton("Recall", Icons.Default.Schedule, Color(0xFFF59E0B), onOpenRevision, Modifier.weight(1f))
            QuickActionButton("Mistakes", Icons.Default.BookmarkRemove, MasteryLow, onOpenMistakes, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickActionButton("Exam-mapped", Icons.Default.Star, Color(0xFF8B5CF6), onOpenPyqs, Modifier.weight(1f))
            QuickActionButton("NEET Tests", Icons.Default.Timer, ChemistryColor, onOpenTests, Modifier.weight(1f))
            QuickActionButton("Mixed 540", Icons.Default.AutoAwesome, CombinedColor, onLaunchMixedTest, Modifier.weight(1f))
        }
    }
}

@Composable
fun QuickActionButton(
    label: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clickable { onClick() }
            .testTag("quick_action_${label.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * 8. Weakness Intelligence Section
 */
@Composable
fun WeaknessIntelligenceSection(
    priorities: List<LearningPriorityItem>,
    weakChapters: List<UnifiedChapterReadiness>,
    onStudyConcept: (String) -> Unit,
    onPracticeConcept: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "YOUR WEAKEST AREAS",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )
            Text(
                text = "Root-Cause Intelligence",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            priorities.forEach { item ->
                val subjectColor = if (item.subjectType == SubjectType.CHEMISTRY) ChemistryColor else BiologyColor
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MasteryLow.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = subjectColor.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = item.subjectType.displayName.take(7),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = subjectColor,
                                        fontSize = 9.sp,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = item.chapterName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.conceptName.ifBlank { item.chapterName },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = item.priorityReason,
                                style = MaterialTheme.typography.bodySmall,
                                color = MasteryLow,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { onStudyConcept(item.conceptId) },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Study", fontSize = 11.sp)
                            }
                            Button(
                                onClick = { onPracticeConcept(item.conceptId) },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MasteryLow)
                            ) {
                                Text("Fix", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 9. Spaced Rapid Recall Section
 */
@Composable
fun SpacedRapidRecallSection(
    revisions: List<UnifiedRevisionItem>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onRevise: (UnifiedRevisionItem) -> Unit
) {
    val durationTabs = listOf("30s Flashcard", "2m Fast Recall", "5m Deep Review")

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SPACED RAPID RECALL",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )
            Text(
                text = "${revisions.size} due items",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Duration filter tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            durationTabs.forEachIndexed { index, label ->
                val isSelected = selectedTab == index
                FilterChip(
                    selected = isSelected,
                    onClick = { onTabSelected(index) },
                    label = { Text(label, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            revisions.take(4).forEach { rev ->
                val subjectColor = if (rev.subjectType == SubjectType.CHEMISTRY) ChemistryColor else BiologyColor
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = subjectColor.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = rev.subjectType.displayName.take(7),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = subjectColor,
                                        fontSize = 9.sp,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                if (rev.daysOverdue > 0) {
                                    Text(
                                        text = "${rev.daysOverdue}d overdue",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF59E0B),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = rev.conceptName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = rev.reason,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = { onRevise(rev) },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Revise", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

/**
 * 10. Mistake Intelligence Summary Card
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MistakeIntelligenceSummaryCard(
    mistakePatterns: List<CrossSubjectMistakePattern>,
    totalUnresolved: Int,
    selectedFilter: String,
    onFilterChanged: (String) -> Unit,
    onOpenMistakeBook: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mistake_intelligence_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MasteryLow.copy(alpha = 0.2f))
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
                            .size(28.dp)
                            .background(MasteryLow.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkRemove,
                            contentDescription = null,
                            tint = MasteryLow,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "MISTAKE BOOK INTELLIGENCE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        letterSpacing = 1.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MasteryLow.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "$totalUnresolved Unresolved",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MasteryLow,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Behavioral patterns detected
            if (mistakePatterns.isNotEmpty()) {
                Text(
                    text = "Behavioral Root-Cause Patterns:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    mistakePatterns.take(3).forEach { pat ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(Color(0xFFF59E0B), CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${pat.patternTitle} (${pat.occurrenceCount}x)",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Button(
                onClick = onOpenMistakeBook,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MasteryLow),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recover_mistakes_button")
            ) {
                Text("Recover Unresolved Mistakes", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

/**
 * 11. Recent Assessments Section
 */
@Composable
fun RecentAssessmentsSection(
    recentResults: List<AssessmentResultEntity>,
    onViewBreakdown: (sessionId: String) -> Unit,
    onOpenTests: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "RECENT NEET ASSESSMENTS",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )
            TextButton(onClick = onOpenTests) {
                Text("View All Tests", fontSize = 12.sp)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            recentResults.forEach { result ->
                val isMixed = result.subjectId.contains("mixed", ignoreCase = true) || result.assessmentTitle.contains("Mixed", ignoreCase = true)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onViewBreakdown(result.sessionId) }
                        .testTag("recent_result_${result.id}"),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (isMixed) CombinedColor.copy(alpha = 0.15f) else BiologyColor.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = if (isMixed) "MIXED 540" else result.subjectId.take(7),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isMixed) CombinedColor else BiologyColor,
                                        fontSize = 9.sp,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = result.assessmentType,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = result.assessmentTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${result.score} / ${result.maximumMarks}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${result.percentage.roundToInt()}% accuracy",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (result.percentage >= 75) BiologyColor else MasteryLow
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 12. Study Consistency & Learning Trends Card
 */
@Composable
fun StudyConsistencyAndTrendsCard(
    streak: StudyStreakRecord,
    trends: LearningTrendSnapshot?
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("study_consistency_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Streak Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color(0xFFF97316).copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color(0xFFEA580C),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "STUDY STREAK",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEA580C)
                        )
                        Text(
                            text = "${streak.currentStreakDays} Day Streak",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (streak.isActiveToday) BiologyColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = if (streak.isActiveToday) "Active Today" else "Start Activity",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (streak.isActiveToday) BiologyColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(12.dp))

            // Learning Trends Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricKpiPill(
                    label = "7-Day Acc",
                    value = trends?.accuracyLast7Days?.let { "${it.roundToInt()}%" } ?: "--",
                    accentColor = BiologyColor,
                    modifier = Modifier.weight(1f)
                )
                MetricKpiPill(
                    label = "30-Day Acc",
                    value = trends?.accuracyLast30Days?.let { "${it.roundToInt()}%" } ?: "--",
                    accentColor = Color(0xFF3B82F6),
                    modifier = Modifier.weight(1f)
                )
                MetricKpiPill(
                    label = "Revisions",
                    value = "${trends?.revisionsCompletedCount ?: 0}",
                    accentColor = Color(0xFFF59E0B),
                    modifier = Modifier.weight(1f)
                )
                MetricKpiPill(
                    label = "Mistakes Fixed",
                    value = "${trends?.mistakesRecoveredCount ?: 0}",
                    accentColor = MasteryLow,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = trends?.trendSummary ?: streak.streakStatusMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Mixed Test Launcher Dialog
 */
@Composable
fun MixedTestLauncherDialog(
    onDismiss: () -> Unit,
    onLaunch: (questionCount: Int) -> Unit
) {
    var selectedCount by remember { mutableStateOf(20) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Quiz,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Launch Mixed NEET Test")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Proportionally balanced across NEET Biology (67%) and NEET Chemistry (33%) covering 540 marks.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "Select Question Count:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                val counts = listOf(
                    Pair(10, "10 Qs • 15 mins"),
                    Pair(20, "20 Qs • 30 mins (Recommended)"),
                    Pair(45, "45 Qs • 60 mins (Half Mock)"),
                    Pair(90, "90 Qs • 120 mins (Full 540 Mock)")
                )

                counts.forEach { (count, label) ->
                    val isSelected = selectedCount == count
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedCount = count },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onLaunch(selectedCount) },
                modifier = Modifier.testTag("confirm_launch_mixed_test_button")
            ) {
                Text("Start Test")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

/**
 * Mixed Assessment Breakdown Dialog
 */
@Composable
fun MixedAssessmentBreakdownDialog(
    breakdown: MixedAssessmentResultBreakdown,
    onDismiss: () -> Unit,
    onStartAction: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = breakdown.assessmentTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Score Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Score: ${breakdown.totalScore} / ${breakdown.maxMarks}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${breakdown.overallAccuracyPct.roundToInt()}% Overall",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Divider()

                // Subject Split
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        color = BiologyColor.copy(alpha = 0.1f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BiologyColor.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Biology Split", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = BiologyColor)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("${breakdown.biologyCorrectCount} / ${breakdown.biologyQuestionsCount} Correct", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text("${breakdown.biologyAccuracyPct.roundToInt()}% Accuracy", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        color = ChemistryColor.copy(alpha = 0.1f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ChemistryColor.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Chemistry Split", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ChemistryColor)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("${breakdown.chemistryCorrectCount} / ${breakdown.chemistryQuestionsCount} Correct", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text("${breakdown.chemistryAccuracyPct.roundToInt()}% Accuracy", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    if (breakdown.physicsQuestionsCount > 0) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            color = PhysicsColor.copy(alpha = 0.1f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, PhysicsColor.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Physics Split", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = PhysicsColor)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("${breakdown.physicsCorrectCount} / ${breakdown.physicsQuestionsCount} Correct", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text("${breakdown.physicsAccuracyPct.roundToInt()}% Accuracy", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                // Next Best Action
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Next Best Step:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = breakdown.nextBestActionTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = breakdown.nextBestActionReason,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onStartAction) {
                Text("Take Recommended Action")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

/**
 * Phase 5A: Minimal Structural UI Card communicating Physics architecture status honestly.
 */
@Composable
fun PhysicsArchitectureStatusCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_physics_architecture_status"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF3F51B5).copy(alpha = 0.08f)
        ),
        border = BorderStroke(1.dp, Color(0xFF3F51B5).copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF3F51B5).copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "NEET Physics (180 Marks)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3F51B5),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "Phase 5A Architecture",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "Physics Architecture Foundation",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Physics content is being prepared. Architecture ready for NEET (180 Marks).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Divider(
                modifier = Modifier.padding(vertical = 4.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "• 21 NCERT Chapters Foundation Defined",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "• Formula, Unit & Dimension Intelligence Initialized",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "• Numerical Problem & Solution-Step Specifications Ready",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "• Unified NEET Scoring (+4 / -1 / 0) & Mistake Book Integrated",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Phase 5F: Dashboard Mode Selector (NEET 720 Preparation vs NEET 540)
 */
@Composable
fun DashboardModeSelector(
    currentMode: DashboardMode,
    onModeSelected: (DashboardMode) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_mode_selector")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            DashboardMode.values().forEach { mode ->
                val isSelected = currentMode == mode
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onModeSelected(mode) }
                        .testTag(if (mode == DashboardMode.NEET_720) "mode_chip_720" else "mode_chip_540"),
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    shadowElevation = if (isSelected) 2.dp else 0.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (mode == DashboardMode.NEET_720) "NEET 720 (Full Syllabus)" else "NEET 540 (Bio + Chem)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * Phase 5F: Hero 720 Marks Hub Card & Honest Score Projection across Biology 360 + Chemistry 180 + Physics 180 = 720 Marks.
 */
@Composable
fun Hero720MarksHubCard(
    neet720Readiness: UnifiedNeet720Readiness?,
    biologyReadiness: UnifiedSubjectReadiness?,
    chemistryReadiness: UnifiedSubjectReadiness?,
    physicsReadiness: UnifiedSubjectReadiness?,
    onLaunchMixedTest: () -> Unit
) {
    val projectedTotal = neet720Readiness?.totalProjectedMarks ?: 0
    val maxMarks = 720
    val targetMarks = neet720Readiness?.targetTotalMarks ?: 650
    val readinessPct = neet720Readiness?.totalReadinessPct ?: 0.0
    val isDataSufficient = neet720Readiness?.isDataSufficient == true
    val confidenceLabel = neet720Readiness?.confidenceIndicator ?: "Preliminary / Insufficient Data"
    val performanceLabel = neet720Readiness?.performanceLabel ?: "Build your study history across Biology, Chemistry, and Physics to unlock readiness."
    val scopeLabel = neet720Readiness?.physicsScopeLabel ?: "NEET Physics: Populated Curriculum Scope"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_720_card")
            .testTag("hero_720_marks_hub_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header with badge and confidence pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(CombinedColor.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = CombinedColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "PROJECTED NEET SCORE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Full NEET Syllabus (720 Marks)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when {
                        confidenceLabel.contains("High", ignoreCase = true) -> BiologyColor.copy(alpha = 0.15f)
                        confidenceLabel.contains("Calibrating", ignoreCase = true) -> Color(0xFFF59E0B).copy(alpha = 0.15f)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Text(
                        text = confidenceLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            confidenceLabel.contains("High", ignoreCase = true) -> BiologyColor
                            confidenceLabel.contains("Calibrating", ignoreCase = true) -> Color(0xFFD97706)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Score Display & Gauge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = if (isDataSufficient || projectedTotal > 0) "$projectedTotal" else "--",
                            fontSize = 42.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = " / $maxMarks",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                        )
                    }

                    Text(
                        text = if (isDataSufficient) "Target: $targetMarks/720 (${(targetMarks - projectedTotal).coerceAtLeast(0)} marks gap)"
                        else "Calibrating based on initial practice",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${readinessPct.roundToInt()}%",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Readiness",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Linear Progress Indicator
            LinearProgressIndicator(
                progress = (readinessPct / 100.0).toFloat().coerceIn(0.02f, 1f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(14.dp))

            // 3-Subject Split Breakdown Row (Biology 360, Chemistry 180, Physics 180)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val bioProj = biologyReadiness?.projectedMarks ?: 0
                val bioPct = biologyReadiness?.readinessPct ?: 0.0
                SubjectMiniProgressCard(
                    subjectName = "Biology",
                    maxMarks = 360,
                    projectedMarks = bioProj,
                    readinessPct = bioPct,
                    color = BiologyColor,
                    isDataSufficient = biologyReadiness?.isDataSufficient == true,
                    modifier = Modifier.weight(1f)
                )

                val chemProj = chemistryReadiness?.projectedMarks ?: 0
                val chemPct = chemistryReadiness?.readinessPct ?: 0.0
                SubjectMiniProgressCard(
                    subjectName = "Chemistry",
                    maxMarks = 180,
                    projectedMarks = chemProj,
                    readinessPct = chemPct,
                    color = ChemistryColor,
                    isDataSufficient = chemistryReadiness?.isDataSufficient == true,
                    modifier = Modifier.weight(1f)
                )

                val physProj = physicsReadiness?.projectedMarks ?: 0
                val physPct = physicsReadiness?.readinessPct ?: 0.0
                SubjectMiniProgressCard(
                    subjectName = "Physics",
                    maxMarks = 180,
                    projectedMarks = physProj,
                    readinessPct = physPct,
                    color = PhysicsColor,
                    isDataSufficient = physicsReadiness?.isDataSufficient == true,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Physics Scope Transparency Notice
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = PhysicsColor.copy(alpha = 0.1f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = PhysicsColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = scopeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Honest status banner & quick mixed test launcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = performanceLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onLaunchMixedTest,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("launch_mixed_test_hero_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Quiz,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Mixed Test", fontSize = 12.sp)
                }
            }
        }
    }
}

/**
 * Phase 5F: Physics Focus Card (180 Marks)
 */
@Composable
fun PhysicsFocusCard(
    readiness: UnifiedSubjectReadiness,
    onStudy: () -> Unit,
    onPractice: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("physics_focus_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                            .background(PhysicsColor, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "NEET PHYSICS (180 MARKS)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = PhysicsColor
                    )
                }

                Text(
                    text = "${readiness.readinessPct.roundToInt()}% Readiness",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4-Stat Metric Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricKpiPill("Mastered", "${readiness.masteredConcepts}", PhysicsColor, Modifier.weight(1f))
                MetricKpiPill("Learning", "${readiness.learningConcepts}", Color(0xFF3B82F6), Modifier.weight(1f))
                MetricKpiPill("Weak", "${readiness.weakConcepts}", MasteryLow, Modifier.weight(1f))
                MetricKpiPill("Overdue", "${readiness.overdueRevisions}", Color(0xFFF59E0B), Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Scope transparency badge
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = PhysicsColor.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Populated Scope: ${readiness.totalConcepts} Concepts in Active Curriculum",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Accuracy: ${readiness.recentAccuracyPct.roundToInt()}% • ${readiness.totalConcepts} Concepts",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onStudy,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("phys_study_button")
                    ) {
                        Text("Study", fontSize = 12.sp)
                    }

                    Button(
                        onClick = onPractice,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PhysicsColor),
                        modifier = Modifier.testTag("phys_practice_button")
                    ) {
                        Text("Practice", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

