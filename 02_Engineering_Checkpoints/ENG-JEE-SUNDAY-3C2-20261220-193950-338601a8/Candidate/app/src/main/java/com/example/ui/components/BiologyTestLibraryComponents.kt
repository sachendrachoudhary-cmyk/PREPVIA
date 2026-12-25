package com.example.ui.components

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentResultEntity
import com.example.data.model.AssessmentReviewItem
import com.example.data.model.AssessmentSelectionMode
import com.example.data.model.ChapterEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.LearnerConceptStateEntity
import com.example.data.model.MistakeWithDetails
import com.example.data.model.PyqMappingEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.StudentDashboardMetrics
import com.example.data.repository.TeachingEngineRepository
import com.example.ui.theme.MasteryHigh
import com.example.ui.theme.MasteryLow
import com.example.ui.theme.MasteryMed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Data container for pre-flight test launch configuration
 */
data class ConfiguredTestPreFlight(
    val title: String,
    val scopeDescription: String,
    val questionCount: Int,
    val availableCount: Int,
    val durationSeconds: Int,
    val isTimed: Boolean,
    val marksPerQuestion: Int = 4,
    val negativeMarks: Int = 1,
    val selectionMode: AssessmentSelectionMode,
    val chapterId: String? = null,
    val topicId: String? = null,
    val conceptId: String? = null,
    val difficulty: String = "ALL",
    val examYear: String? = null,
    val questionSource: String = "ALL",
    val attemptStatus: String = "ALL"
)

/**
 * Phase 3D.2 — Authoritative Biology Assessment & Test Library Root Screen
 */
@Composable
fun BiologyTestLibraryView(
    progressSummary: StudentDashboardMetrics?,
    chapters: List<ChapterEntity>,
    concepts: List<ConceptEntity>,
    conceptStates: List<LearnerConceptStateEntity>,
    mistakes: List<MistakeWithDetails>,
    pastResults: List<AssessmentResultEntity>,
    activeTab: Int,
    onTabSelected: (Int) -> Unit,
    onConfigureChapterTest: (chapterId: String, count: Int, difficulty: String, timed: Boolean, source: String) -> Unit,
    onConfigureConceptTest: (conceptId: String, count: Int, difficulty: String, timed: Boolean) -> Unit,
    onConfigurePyqDrill: (chapterId: String?, year: String, difficulty: String, attemptStatus: String, count: Int) -> Unit,
    onConfigureMistakeTest: (count: Int) -> Unit,
    onConfigureMixedTest: (presetName: String, count: Int, durationMins: Int, difficulty: String) -> Unit,
    onOpenResultDetail: (AssessmentResultEntity) -> Unit,
    onReviewResultSolutions: (sessionId: String) -> Unit,
    onRetakeAssessment: (assessmentId: String) -> Unit,
    onPracticeConcept: (conceptId: String) -> Unit,
    activeSundayExam: com.example.data.model.SundayExamDefinitionEntity? = null,
    activeSundayParticipation: com.example.data.model.SundayExamParticipationEntity? = null,
    allSundayExams: List<com.example.data.model.SundayExamDefinitionEntity> = emptyList(),
    studentSundayParticipations: List<com.example.data.model.SundayExamParticipationEntity> = emptyList(),
    onStartSundayExam: (examId: String) -> Unit = {},
    onViewSundayResult: (examId: String) -> Unit = {},
    onLaunchMixedBioChemTest: ((count: Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tabTitles = listOf(
        "Sunday Exam",
        "Chapter Tests",
        "Concept Tests",
        "PYQ Drills",
        "Mistake Recovery",
        "Mixed Biology",
        "Test History"
    )

    val tabIcons = listOf(
        Icons.Default.Star,
        Icons.Default.MenuBook,
        Icons.Default.Science,
        Icons.Default.AutoAwesome,
        Icons.Default.Warning,
        Icons.Default.School,
        Icons.Default.History
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("biology_test_library_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Single-Frame Compact Biology Progress Summary Card
        item {
            Spacer(modifier = Modifier.height(4.dp))
            BiologyProgressSummaryCard(progress = progressSummary)
        }

        // 2. Category Tabs Row
        item {
            ScrollableTabRow(
                selectedTabIndex = activeTab,
                edgePadding = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("test_library_category_tabs")
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = activeTab == index,
                        onClick = { onTabSelected(index) },
                        modifier = Modifier.testTag("test_category_tab_$index"),
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = tabIcons[index],
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = title,
                                    fontSize = 12.sp,
                                    fontWeight = if (activeTab == index) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    )
                }
            }
        }

        item {
            Text("Swipe the tabs to explore more test types", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        // 3. Category Content Sections
        when (activeTab) {
            0 -> {
                // Category 0: Sunday Common NEET Biology Exam
                item {
                    SundayExamSection(
                        activeExam = activeSundayExam,
                        participation = activeSundayParticipation,
                        pastParticipations = studentSundayParticipations,
                        allExams = allSundayExams,
                        onStartExam = onStartSundayExam,
                        onViewResult = onViewSundayResult,
                        onReviewSolutions = onReviewResultSolutions
                    )
                }
            }
            1 -> {
                // Category 1: Chapter Tests
                item {
                    ChapterTestsSection(
                        chapters = chapters,
                        concepts = concepts,
                        conceptStates = conceptStates,
                        onConfigureTest = onConfigureChapterTest
                    )
                }
            }
            2 -> {
                // Category 2: Topic & Concept Tests
                item {
                    ConceptTestsSection(
                        chapters = chapters,
                        concepts = concepts,
                        conceptStates = conceptStates,
                        onConfigureTest = onConfigureConceptTest
                    )
                }
            }
            3 -> {
                // Category 3: PYQ Drills
                item {
                    PyqDrillsSection(
                        chapters = chapters,
                        onConfigurePyqDrill = onConfigurePyqDrill
                    )
                }
            }
            4 -> {
                // Category 4: Mistake Recovery Tests
                item {
                    MistakeRecoverySection(
                        mistakes = mistakes,
                        conceptStates = conceptStates,
                        onStartRecovery = onConfigureMistakeTest
                    )
                }
            }
            5 -> {
                // Category 5: Mixed Biology Tests
                item {
                    MixedBiologySection(
                        onConfigureMixedTest = onConfigureMixedTest,
                        onLaunchMixedBioChemTest = onLaunchMixedBioChemTest
                    )
                }
            }
            6 -> {
                // Category 6: My Test History
                item {
                    TestHistorySection(
                        results = pastResults,
                        onOpenResult = onOpenResultDetail,
                        onReviewSolutions = onReviewResultSolutions,
                        onRetake = onRetakeAssessment
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

/**
 * Single-Frame Compact Biology Progress Summary Card
 */
@Composable
fun BiologyProgressSummaryCard(
    progress: StudentDashboardMetrics?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("biology_progress_summary_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.TrendingUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Assessment readiness",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val hasAttempts = (progress?.totalAttempts ?: 0) > 0
            Surface(
                modifier = Modifier.fillMaxWidth().testTag("assessment_accuracy_summary"),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Recorded answer accuracy",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = if (hasAttempts) "${progress?.overallAccuracyPct}%" else "Not measured",
                        style = if (hasAttempts) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (hasAttempts) "Based on ${progress?.totalAttempts} recorded attempts"
                            else "Answer practice questions to see your accuracy.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Metrics Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactMetricPill(
                    label = "Available",
                    value = progress?.allConceptsRanked?.size?.toString() ?: "—",
                    sub = "Concepts",
                    modifier = Modifier.weight(1f)
                )
                CompactMetricPill(
                    label = "Mastered",
                    value = progress?.conceptsMasteredCount?.toString() ?: "—",
                    sub = "High Retention",
                    color = MasteryHigh,
                    modifier = Modifier.weight(1f)
                )
                CompactMetricPill(
                    label = "Revisions Due",
                    value = progress?.revisionsDueList?.size?.toString() ?: "—",
                    sub = "Spaced Recall",
                    color = if ((progress?.revisionsDueList?.size ?: 0) > 0) MasteryMed else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CompactMetricPill(
    label: String,
    value: String,
    sub: String,
    color: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = color)
            Text(text = sub, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/**
 * Category 1: Chapter Tests View
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChapterTestsSection(
    chapters: List<ChapterEntity>,
    concepts: List<ConceptEntity>,
    conceptStates: List<LearnerConceptStateEntity>,
    onConfigureTest: (chapterId: String, count: Int, difficulty: String, timed: Boolean, source: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedChapterId by remember { mutableStateOf(chapters.firstOrNull()?.id ?: "") }
    var questionCount by remember { mutableStateOf(15) }
    var difficulty by remember { mutableStateOf("ALL") }
    var isTimed by remember { mutableStateOf(true) }
    var questionSource by remember { mutableStateOf("ALL") }

    val chapterMap = chapters.associateBy { it.id }
    val activeChapter = chapterMap[selectedChapterId] ?: chapters.firstOrNull()
    val chapterConcepts = concepts.filter { it.chapterId == activeChapter?.id }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "Select Chapter to Assess",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // Chapter Selection Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            chapters.forEach { chapter ->
                val isSelected = chapter.id == (activeChapter?.id ?: "")
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedChapterId = chapter.id },
                    label = { Text(chapter.name, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                    modifier = Modifier.testTag("chapter_chip_${chapter.id}")
                )
            }
        }

        // Configuration Card for Selected Chapter
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Test Settings: ${activeChapter?.name ?: "Biology Chapter"}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Covers ${chapterConcepts.size} core NCERT concepts in this chapter.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Divider()

                // Question Count Selector
                Text(text = "Question Count:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(10, 15, 20, 30, 45).forEach { count ->
                        FilterChip(
                            selected = questionCount == count,
                            onClick = { questionCount = count },
                            label = { Text("$count Qs") },
                            modifier = Modifier.testTag("count_chip_$count")
                        )
                    }
                }

                // Difficulty Selector
                Text(text = "Difficulty Level:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ALL", "Easy", "Medium", "Hard").forEach { diff ->
                        FilterChip(
                            selected = difficulty.equals(diff, ignoreCase = true),
                            onClick = { difficulty = diff },
                            label = { Text(diff) },
                            modifier = Modifier.testTag("diff_chip_$diff")
                        )
                    }
                }

                // Question Source Selector
                Text(text = "Question Source:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ALL" to "Mixed All", "CORE_NCERT" to "Other practice", "VERIFIED_PYQ" to "PYQ-flagged (unverified)").forEach { (srcKey, srcLabel) ->
                        FilterChip(
                            selected = questionSource == srcKey,
                            onClick = { questionSource = srcKey },
                            label = { Text(srcLabel) },
                            modifier = Modifier.testTag("src_chip_$srcKey")
                        )
                    }
                }

                // Timed vs Untimed
                Text(text = "Examination Mode:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isTimed,
                        onClick = { isTimed = true },
                        label = { Text("Timed (${questionCount} mins)") }
                    )
                    FilterChip(
                        selected = !isTimed,
                        onClick = { isTimed = false },
                        label = { Text("Untimed Practice") }
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        activeChapter?.id?.let { chId ->
                            onConfigureTest(chId, questionCount, difficulty, isTimed, questionSource)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_configure_chapter_test"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Prepare Chapter Assessment")
                }
            }
        }
    }
}

/**
 * Category 2: Concept Tests View
 */
@Composable
fun ConceptTestsSection(
    chapters: List<ChapterEntity>,
    concepts: List<ConceptEntity>,
    conceptStates: List<LearnerConceptStateEntity>,
    onConfigureTest: (conceptId: String, count: Int, difficulty: String, timed: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedChapterId by remember { mutableStateOf(chapters.firstOrNull()?.id ?: "") }
    val filteredConcepts = concepts.filter { it.chapterId == selectedChapterId }
    var selectedConceptId by remember { mutableStateOf(filteredConcepts.firstOrNull()?.id ?: "") }
    var questionCount by remember { mutableStateOf(5) }
    var difficulty by remember { mutableStateOf("ALL") }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "Micro-Assessment on Specific Concept",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // Chapter Filter
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            chapters.forEach { ch ->
                FilterChip(
                    selected = ch.id == selectedChapterId,
                    onClick = {
                        selectedChapterId = ch.id
                        selectedConceptId = concepts.firstOrNull { it.chapterId == ch.id }?.id ?: ""
                    },
                    label = { Text(ch.name, fontSize = 11.sp) }
                )
            }
        }

        // Concepts List in Chapter
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Select Concept (${filteredConcepts.size} in chapter):",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                filteredConcepts.forEach { concept ->
                    val isSelected = concept.id == selectedConceptId
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedConceptId = concept.id }
                            .testTag("concept_row_${concept.id}"),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = if (isSelected) CardDefaults.outlinedCardBorder() else null
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${concept.orderIndex}. ${concept.name}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                                Text(
                                    text = "Difficulty: ${concept.difficulty}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Options Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Questions:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(3, 5, 10).forEach { cnt ->
                            FilterChip(
                                selected = questionCount == cnt,
                                onClick = { questionCount = cnt },
                                label = { Text("$cnt Qs") }
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (selectedConceptId.isNotBlank()) {
                            onConfigureTest(selectedConceptId, questionCount, difficulty, true)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_configure_concept_test"),
                    enabled = selectedConceptId.isNotBlank(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Prepare Concept Test")
                }
            }
        }
    }
}

/**
 * Category 3: PYQ Drills View
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PyqDrillsSection(
    chapters: List<ChapterEntity>,
    onConfigurePyqDrill: (chapterId: String?, year: String, difficulty: String, attemptStatus: String, count: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedYear by remember { mutableStateOf("ALL") }
    var selectedChapterId by remember { mutableStateOf<String?>(null) }
    var difficulty by remember { mutableStateOf("ALL") }
    var attemptStatus by remember { mutableStateOf("ALL") }
    var questionCount by remember { mutableStateOf(15) }

    val years = listOf("ALL", "2024", "2023", "2022", "2021", "2020", "2019", "2018")

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pyq_drills_section"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF1E88E5), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "NEET Biology Past Year Questions (PYQ)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Practice strictly verified past NEET examination questions with exact provenance and citations.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Divider()

            // Exam Year Chips
            Text(text = "Filter by Exam Year:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                years.forEach { year ->
                    FilterChip(
                        selected = selectedYear == year,
                        onClick = { selectedYear = year },
                        label = { Text(if (year == "ALL") "All Years" else "NEET $year") },
                        modifier = Modifier.testTag("pyq_year_$year")
                    )
                }
            }

            // Chapter Filter
            Text(text = "Filter by Chapter:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedChapterId == null,
                    onClick = { selectedChapterId = null },
                    label = { Text("Entire Biology Syllabus") }
                )
                chapters.forEach { ch ->
                    FilterChip(
                        selected = selectedChapterId == ch.id,
                        onClick = { selectedChapterId = ch.id },
                        label = { Text(ch.name) }
                    )
                }
            }

            // Attempt Status Filter
            Text(text = "Question Status:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL" to "All PYQs", "UNATTEMPTED" to "Unattempted Only", "ATTEMPTED" to "Re-test Attempted").forEach { (stKey, stLabel) ->
                    FilterChip(
                        selected = attemptStatus == stKey,
                        onClick = { attemptStatus = stKey },
                        label = { Text(stLabel) }
                    )
                }
            }

            // Question Count
            Text(text = "Question Target:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(10, 15, 25, 45).forEach { cnt ->
                    FilterChip(
                        selected = questionCount == cnt,
                        onClick = { questionCount = cnt },
                        label = { Text("$cnt Qs") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    onConfigurePyqDrill(selectedChapterId, selectedYear, difficulty, attemptStatus, questionCount)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_start_pyq_drill"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5))
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Prepare PYQ Drill")
            }
        }
    }
}

/**
 * Category 4: Mistake Recovery Tests View
 */
@Composable
fun MistakeRecoverySection(
    mistakes: List<MistakeWithDetails>,
    conceptStates: List<LearnerConceptStateEntity>,
    onStartRecovery: (count: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var questionCount by remember { mutableStateOf(5) }
    val unresolvedCount = mistakes.count { it.mistake.resolvedAt == null }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mistake_recovery_section"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Mistake Recovery Assessment",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Text(
                text = "Targeted 3 to 10 question drill generated dynamically from your active Mistake Book and lowest-mastery concepts.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "$unresolvedCount Unresolved Mistakes in Book",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Auto-prioritizes repeated errors and high-yield concepts",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(text = "Drill Length:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(3, 5, 8, 10).forEach { cnt ->
                    FilterChip(
                        selected = questionCount == cnt,
                        onClick = { questionCount = cnt },
                        label = { Text("$cnt Questions") },
                        modifier = Modifier.testTag("mistake_count_$cnt")
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = { onStartRecovery(questionCount) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_start_mistake_recovery"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Launch Mistake Recovery Test")
            }
        }
    }
}

/**
 * Category 5: Mixed Biology Tests View
 */
@Composable
fun MixedBiologySection(
    onConfigureMixedTest: (presetName: String, count: Int, durationMins: Int, difficulty: String) -> Unit,
    onLaunchMixedBioChemTest: ((count: Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mixed_biology_section"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Mixed Biology + Chemistry 540 Diagnostic Card
            if (onLaunchMixedBioChemTest != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "NEET 540 Mixed (Bio + Chem) Diagnostic",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "Realistic NEET distribution: ~67% Biology (360/540) + ~33% Chemistry (180/540). Assesses both subjects with detailed breakdown.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(10, 20, 45, 90).forEach { cnt ->
                                OutlinedButton(
                                    onClick = { onLaunchMixedBioChemTest(cnt) },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.testTag("btn_mixed_biochem_${cnt}q")
                                ) {
                                    Text("$cnt Qs", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                Divider()
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Full Biology Syllabus Mock Tests",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Comprehensive mock assessments spanning all 107 verified Biology concepts with balanced distribution.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Divider()

            // Presets
            val presets = listOf(
                Triple("Biology Section Mock (45 Qs)", 45, 45),
                Triple("Full NEET Biology Mock (90 Qs)", 90, 90),
                Triple("Rapid Mixed Sprint (20 Qs)", 20, 20)
            )

            presets.forEach { (name, count, duration) ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(text = "$count Questions • $duration Minutes • NEET Marking (+4 / -1)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Button(
                            onClick = { onConfigureMixedTest(name, count, duration, "ALL") },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("btn_launch_mixed_${count}q")
                        ) {
                            Text("Start")
                        }
                    }
                }
            }
        }
    }
}

/**
 * Category 6: My Test History View
 */
@Composable
fun TestHistorySection(
    results: List<AssessmentResultEntity>,
    onOpenResult: (AssessmentResultEntity) -> Unit,
    onReviewSolutions: (sessionId: String) -> Unit,
    onRetake: (assessmentId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Completed Assessment History (${results.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        if (results.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.HourglassBottom, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "No Tests Completed Yet", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Complete a Chapter Test, PYQ Drill, or Mock Test to view detailed score history and accuracy analytics.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            results.forEach { result ->
                val dateStr = try {
                    val sdf = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
                    sdf.format(Date(result.evaluatedAt))
                } catch (e: Exception) {
                    "Recently Completed"
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_history_item_${result.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = result.assessmentTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = dateStr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Score Badge
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (result.accuracyPct >= 80) MasteryHigh.copy(alpha = 0.15f) else MasteryMed.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "${result.score} / ${result.maximumMarks} (${result.accuracyPct.toInt()}%)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (result.accuracyPct >= 80) MasteryHigh else MasteryMed,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Correct: ${result.correctCount} | Wrong: ${result.incorrectCount} | Unattempted: ${result.unattemptedCount}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${result.timeSpentSeconds / 60}m ${result.timeSpentSeconds % 60}s",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onOpenResult(result) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("View Result", fontSize = 11.sp)
                            }

                            OutlinedButton(
                                onClick = { onReviewSolutions(result.sessionId) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Solutions", fontSize = 11.sp)
                            }

                            Button(
                                onClick = { onRetake(result.assessmentId) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Retake", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Pre-Flight Test Launch Dialog with Honest Question Count Handling
 */
@Composable
fun TestPreFlightDialog(
    preFlight: ConfiguredTestPreFlight,
    onDismiss: () -> Unit,
    onStartTest: (questionCountToUse: Int) -> Unit
) {
    val isInsufficient = preFlight.availableCount < preFlight.questionCount
    val actualCountToUse = if (isInsufficient) preFlight.availableCount else preFlight.questionCount

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Test Confirmation", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = preFlight.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Scope: ${preFlight.scopeDescription}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Divider()

                // Test specs
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Target Questions:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text(text = "${preFlight.questionCount} Questions", style = MaterialTheme.typography.bodySmall)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Marking Scheme:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text(text = "+${preFlight.marksPerQuestion} / -${preFlight.negativeMarks} (NEET)", style = MaterialTheme.typography.bodySmall)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Time Limit:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text(text = if (preFlight.isTimed) "${preFlight.durationSeconds / 60} Minutes" else "Untimed Practice", style = MaterialTheme.typography.bodySmall)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Difficulty / Source:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text(text = "${preFlight.difficulty} • ${preFlight.questionSource}", style = MaterialTheme.typography.bodySmall)
                }

                // Insufficient content honest warning (No fake questions / no duplicate questions)
                if (isInsufficient) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFFF3E0),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFB74D))
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFE65100), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (preFlight.availableCount > 0)
                                    "Only ${preFlight.availableCount} verified questions are currently available for this specific filter. You can proceed with ${preFlight.availableCount} questions or adjust filters."
                                else
                                    "No verified questions match this filter currently. Please adjust your criteria.",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                color = Color(0xFFE65100)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (preFlight.availableCount > 0) {
                Button(
                    onClick = { onStartTest(actualCountToUse) },
                    modifier = Modifier.testTag("btn_confirm_start_test")
                ) {
                    Text(if (isInsufficient) "Start $actualCountToUse-Question Test" else "Start Assessment")
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(if (preFlight.availableCount > 0) "Adjust Filters" else "Close")
            }
        }
    )
}

/**
 * Filtered Solutions Review Screen (Part 22)
 */
@Composable
fun FilteredAssessmentReviewView(
    reviewItems: List<AssessmentReviewItem>,
    filter: String,
    onFilterChanged: (String) -> Unit,
    onBack: () -> Unit,
    onRecoverMistakeInTutor: (conceptId: String, questionPrompt: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredList = when (filter) {
        "INCORRECT" -> reviewItems.filter { !it.isCorrect && it.selectedOption != null }
        "MARKED" -> reviewItems.filter { it.questionDisplay.isMarkedForReview }
        "UNATTEMPTED" -> reviewItems.filter { it.selectedOption == null }
        else -> reviewItems
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("filtered_assessment_review_screen")
    ) {
        // App bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Assessment Solutions & Citations",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Solution Filters Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "ALL" to "All (${reviewItems.size})",
                        "INCORRECT" to "Incorrect (${reviewItems.count { !it.isCorrect && it.selectedOption != null }})",
                        "MARKED" to "Marked (${reviewItems.count { it.questionDisplay.isMarkedForReview }})",
                        "UNATTEMPTED" to "Unattempted (${reviewItems.count { it.selectedOption == null }})"
                    ).forEach { (fKey, fLabel) ->
                        FilterChip(
                            selected = filter == fKey,
                            onClick = { onFilterChanged(fKey) },
                            label = { Text(fLabel, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }

        // Review Questions List
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (filteredList.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MasteryHigh, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No questions in this filter", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                itemsIndexed(filteredList) { idx, revItem ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (revItem.isCorrect) MasteryHigh.copy(alpha = 0.5f)
                            else if (revItem.selectedOption != null) MasteryLow.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            val isChem = revItem.questionDisplay.question.conceptId.contains("chem", ignoreCase = true)
                            val subjectName = if (isChem) "CHEMISTRY" else "BIOLOGY"
                            val subjectColor = if (isChem) Color(0xFFF59E0B) else Color(0xFF10B981)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Question ${idx + 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = subjectColor.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = subjectName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = subjectColor,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                val statusText = when {
                                    revItem.isCorrect -> "Correct (+4)"
                                    revItem.selectedOption != null -> "Incorrect (-1)"
                                    else -> "Unattempted (0)"
                                }
                                val statusColor = when {
                                    revItem.isCorrect -> MasteryHigh
                                    revItem.selectedOption != null -> MasteryLow
                                    else -> MaterialTheme.colorScheme.outline
                                }

                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = revItem.questionDisplay.question.prompt,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Options breakdown
                            revItem.questionDisplay.options.forEach { opt ->
                                val isCorrectOpt = opt.isCorrect
                                val isSelectedOpt = opt.id == revItem.selectedOption?.id

                                val optBg = when {
                                    isCorrectOpt -> MasteryHigh.copy(alpha = 0.12f)
                                    isSelectedOpt && !isCorrectOpt -> MasteryLow.copy(alpha = 0.12f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                }

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = optBg,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${opt.label}. ${opt.text}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = if (isCorrectOpt || isSelectedOpt) FontWeight.Bold else FontWeight.Normal,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (isCorrectOpt) {
                                            Icon(Icons.Default.Check, contentDescription = "Correct", tint = MasteryHigh, modifier = Modifier.size(16.dp))
                                        } else if (isSelectedOpt) {
                                            Icon(Icons.Default.Close, contentDescription = "Your answer", tint = MasteryLow, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(8.dp))

                            // Scientific Explanation
                            Text(
                                text = "NCERT Scientific Explanation:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = revItem.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 2.dp)
                            )

                            if (revItem.pyqProvenance != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Exam reference (not independently verified): ${revItem.pyqProvenance}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF1E88E5),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Source status: ${revItem.ncertCitation}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            // Action button to recover in AI Tutor if incorrect
                            if (!revItem.isCorrect && revItem.selectedOption != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        onRecoverMistakeInTutor(
                                            revItem.questionDisplay.question.conceptId,
                                            revItem.questionDisplay.question.prompt
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Recover This Concept with AI Tutor", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Authoritative Biology Assessment Result & Detailed Diagnostic Performance View
 */
@Composable
fun BiologyAssessmentResultView(
    result: AssessmentResultEntity,
    reviewItems: List<AssessmentReviewItem>,
    concepts: List<ConceptEntity>,
    chapters: List<ChapterEntity>,
    conceptStates: List<LearnerConceptStateEntity>,
    onReviewDetailed: () -> Unit,
    onRetake: () -> Unit,
    onPracticeConcept: (conceptId: String) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val conceptMap = concepts.associateBy { it.id }
    val chapterMap = chapters.associateBy { it.id }
    val stateMap = conceptStates.associateBy { it.conceptId }

    // Aggregate concept performance from reviewItems
    val itemsByConcept = reviewItems.groupBy { it.questionDisplay.question.conceptId }
    val itemsByChapter = reviewItems.groupBy {
        val concept = conceptMap[it.questionDisplay.question.conceptId]
        concept?.chapterId ?: ""
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("biology_assessment_result_view"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Score Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = result.assessmentTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "${result.score} / ${result.maximumMarks}",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "${result.percentage.toInt()}% Total Score • ${result.accuracyPct.toInt()}% Accuracy",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Time Spent: ${result.timeSpentSeconds / 60}m ${result.timeSpentSeconds % 60}s",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // 2. Metrics Breakdown Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricScorePill("Correct", "${result.correctCount}", MasteryHigh, Modifier.weight(1f))
                MetricScorePill("Incorrect", "${result.incorrectCount}", MasteryLow, Modifier.weight(1f))
                MetricScorePill("Unattempted", "${result.unattemptedCount}", MaterialTheme.colorScheme.outline, Modifier.weight(1f))
            }
        }

        // 3. Recommended Next Action Card
        item {
            val primaryWeak = result.weakConcepts.firstOrNull()?.let { conceptMap[it]?.name }
            val recommendedAction = when {
                result.incorrectCount > 0 -> "Recover ${result.incorrectCount} mistake(s) from this assessment in your Mistake Book."
                primaryWeak != null -> "Targeted review recommended for '$primaryWeak'."
                result.accuracyPct < 70 -> "Revise core NCERT key points and retake this test."
                else -> "Great performance! Advance to the next Biology chapter or PYQ Drill."
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Recommended Next Action",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = recommendedAction,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // 4. "WHAT SHOULD YOU WORK ON?" Weak Concepts Alert
        if (result.weakConcepts.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "WHAT SHOULD YOU WORK ON? (${result.weakConcepts.size} Concepts)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Gaps detected during this assessment have been logged to your Mistake Book and scheduled for spaced recall.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        result.weakConcepts.forEach { cId ->
                            val cName = conceptMap[cId]?.name ?: cId
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = cName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                    OutlinedButton(
                                        onClick = { onPracticeConcept(cId) },
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text("Practice", fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Concept Performance Breakdown
        item {
            Text(
                text = "Concept-by-Concept Performance",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(itemsByConcept.entries.toList()) { (conceptId, items) ->
            val concept = conceptMap[conceptId]
            val correct = items.count { it.isCorrect }
            val total = items.size
            val accuracy = if (total > 0) (correct * 100) / total else 0
            val mastery = stateMap[conceptId]?.masteryScore?.toInt() ?: 60

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = concept?.name ?: "Biology Concept",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (accuracy >= 75) MasteryHigh.copy(alpha = 0.15f) else MasteryLow.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "$accuracy% ($correct/$total)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (accuracy >= 75) MasteryHigh else MasteryLow,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { accuracy / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = if (accuracy >= 75) MasteryHigh else MasteryLow,
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Active Mastery: $mastery%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = { onPracticeConcept(conceptId) },
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Practice Concept", fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // 6. Chapter Performance Breakdown
        if (itemsByChapter.size > 1) {
            item {
                Text(
                    text = "Chapter Performance Summary",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(itemsByChapter.entries.toList()) { (chId, items) ->
                val chName = chapterMap[chId]?.name ?: "Chapter"
                val correct = items.count { it.isCorrect }
                val total = items.size
                val acc = if (total > 0) (correct * 100) / total else 0

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = chName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text(text = "$total Questions in Test • $correct Correct", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = "$acc%",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (acc >= 75) MasteryHigh else MasteryLow
                        )
                    }
                }
            }
        }

        // 7. Navigation Action Buttons
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onReviewDetailed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("review_detailed_answers_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.MenuBook, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Review All Question Solutions & Citations")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onRetake,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Retake Test")
                    }

                    OutlinedButton(
                        onClick = onExit,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Test Library")
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricScorePill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

