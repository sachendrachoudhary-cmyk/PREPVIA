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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentQuestionDisplay
import com.example.data.model.AssessmentResultEntity
import com.example.data.model.AssessmentReviewItem
import com.example.data.model.AssessmentSessionState
import com.example.data.model.AssessmentType
import com.example.data.model.QuestionNavStatus
import com.example.ui.theme.MasteryHigh
import com.example.ui.theme.MasteryLow
import com.example.ui.theme.MasteryMed
import kotlinx.coroutines.delay

/**
 * Phase 3D.1 â€” Authoritative Assessment Core UI Components
 */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AssessmentCatalogView(
    assessments: List<AssessmentDefinitionEntity>,
    results: List<AssessmentResultEntity>,
    selectedFilter: String,
    onFilterSelect: (String) -> Unit,
    onStartAssessment: (String) -> Unit,
    onReviewSession: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredAssessments = remember(assessments, selectedFilter) {
        if (selectedFilter == "ALL") assessments
        else assessments.filter { it.assessmentType == selectedFilter }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "NEET Biology Assessment Engine",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Authentic NCERT-grounded chapter tests, verified PYQ sprints, and adaptive mistake recovery simulations with exact +4 / -1 NEET marking.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Filters
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val filters = listOf(
                    "ALL" to "All Tests",
                    AssessmentType.CHAPTER_TEST.name to "Chapter Tests",
                    AssessmentType.FULL_SYLLABUS_TEST.name to "Grand Simulations",
                    AssessmentType.PYQ_TEST.name to "PYQ Sprints",
                    AssessmentType.MISTAKE_TEST.name to "Mistake Recovery"
                )
                filters.forEach { (key, label) ->
                    FilterChip(
                        selected = selectedFilter == key,
                        onClick = { onFilterSelect(key) },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }
        }

        // Assessment List
        item {
            Text(
                text = "Available Tests (${filteredAssessments.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        items(filteredAssessments) { test ->
            AssessmentCard(
                assessment = test,
                onStart = { onStartAssessment(test.id) }
            )
        }

        // Past Results History
        if (results.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Recent Test Attempts (${results.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            items(results) { result ->
                AssessmentResultCard(
                    result = result,
                    onReview = { onReviewSession(result.sessionId) }
                )
            }
        }
    }
}

@Composable
fun AssessmentCard(
    assessment: AssessmentDefinitionEntity,
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = assessment.assessmentType.replace("_", " "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Text(
                    text = "${assessment.durationSeconds / 60} Mins",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = assessment.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (assessment.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = assessment.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "${assessment.questionCount} Questions",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${assessment.maximumMarks} Marks (+${assessment.marksPerQuestion}/-${assessment.negativeMarks})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }

                Button(
                    onClick = onStart,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("start_test_${assessment.id}")
                ) {
                    Text("Start Test")
                }
            }
        }
    }
}

@Composable
fun AssessmentResultCard(
    result: AssessmentResultEntity,
    onReview: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                    text = result.assessmentTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Score: ${result.score}/${result.maximumMarks} (${result.percentage.toInt()}%) â€¢ Accuracy: ${result.accuracyPct.toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (result.percentage >= 70) MasteryHigh else if (result.percentage >= 50) MasteryMed else MasteryLow,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedButton(
                onClick = onReview,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("review_test_${result.sessionId}")
            ) {
                Text("Review")
            }
        }
    }
}

/**
 * Authoritative Active Assessment Runner Screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssessmentRunnerView(
    state: AssessmentSessionState,
    onSelectOption: (String, String) -> Unit,
    onClearAnswer: (String) -> Unit,
    onToggleMarkReview: (String) -> Unit,
    onSetConfidence: (String, Int) -> Unit,
    onNavigateQuestion: (Int) -> Unit,
    onTimerTick: (Long) -> Unit,
    onSubmit: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSubmitDialog by remember { mutableStateOf(false) }
    var showPaletteSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    // Persistent Timer Tick Loop
    LaunchedEffect(state.session.id, state.isFinished) {
        while (!state.isFinished) {
            val now = System.currentTimeMillis()
            val remainingMillis = (state.session.expiresAt - now).coerceAtLeast(0L)
            val remaining = remainingMillis / 1000L + if (remainingMillis % 1000L == 0L) 0L else 1L
            onTimerTick(remaining)
            if (remaining <= 0L) {
                break
            }
            delay(1000L)
        }
    }

    val currentQIndex = state.currentQuestionIndex.coerceIn(0, (state.questions.size - 1).coerceAtLeast(0))
    val currentQuestionDisplay = state.questions.getOrNull(currentQIndex)

    if (showSubmitDialog) {
        val answeredCount = state.questions.count { it.status == QuestionNavStatus.ANSWERED || it.status == QuestionNavStatus.ANSWERED_AND_MARKED }
        val markedCount = state.questions.count { it.isMarkedForReview }
        val unattemptedCount = state.questions.size - answeredCount

        AlertDialog(
            onDismissRequest = { showSubmitDialog = false },
            title = { Text("Submit Assessment?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Total Questions: ${state.questions.size}")
                    Text("Answered: $answeredCount", color = MasteryHigh, fontWeight = FontWeight.Bold)
                    Text("Unanswered: $unattemptedCount", color = MasteryLow)
                    Text("Marked for Review: $markedCount", color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Are you sure you want to finalize and submit your answers?", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitDialog = false
                        onSubmit()
                    },
                    modifier = Modifier.testTag("confirm_submit_test")
                ) {
                    Text("Submit Test")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showSubmitDialog = false }) {
                    Text("Continue Test")
                }
            }
        )
    }

    if (showPaletteSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPaletteSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Question Palette",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegendItem("Answered", MasteryHigh)
                    LegendItem("Marked", Color(0xFF8E24AA))
                    LegendItem("Ans & Marked", Color(0xFF6A1B9A))
                    LegendItem("Unattempted", MaterialTheme.colorScheme.outline)
                }

                Spacer(modifier = Modifier.height(16.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(260.dp)
                ) {
                    gridItemsIndexed(state.questions) { idx, q ->
                        val isCurrent = idx == state.currentQuestionIndex
                        val bgColor = when (q.status) {
                            QuestionNavStatus.ANSWERED -> MasteryHigh
                            QuestionNavStatus.MARKED_FOR_REVIEW -> Color(0xFF8E24AA)
                            QuestionNavStatus.ANSWERED_AND_MARKED -> Color(0xFF6A1B9A)
                            QuestionNavStatus.UNANSWERED -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val textColor = when (q.status) {
                            QuestionNavStatus.UNANSWERED -> MaterialTheme.colorScheme.onSurfaceVariant
                            else -> Color.White
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(bgColor)
                                .then(
                                    if (isCurrent) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                                    else Modifier
                                )
                                .clickable {
                                    onNavigateQuestion(idx)
                                    showPaletteSheet = false
                                }
                                .testTag("palette_q_${idx + 1}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    color = textColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                if (q.status == QuestionNavStatus.ANSWERED || q.status == QuestionNavStatus.ANSWERED_AND_MARKED) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Answered",
                                        tint = textColor,
                                        modifier = Modifier.size(10.dp)
                                    )
                                } else if (q.status == QuestionNavStatus.MARKED_FOR_REVIEW) {
                                    Icon(
                                        imageVector = Icons.Default.Bookmark,
                                        contentDescription = "Marked",
                                        tint = textColor,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val isMixedAssessment = state.definition.subjectId == "subj_combined" ||
            state.definition.selectionMode == "MIXED" ||
            (state.questions.any { it.question.conceptId.contains("chem", ignoreCase = true) } &&
             state.questions.any { !it.question.conceptId.contains("chem", ignoreCase = true) })

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("assessment_runner_screen")
    ) {
        // Top Runner App Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExit) {
                    Icon(Icons.Default.Close, contentDescription = "Exit Test")
                }

                // Title & Mode Pill
                if (isMixedAssessment) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = "MIXED TEST",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Timer Pill
                val mins = state.remainingTimeSeconds / 60
                val secs = state.remainingTimeSeconds % 60
                val timerColor = when {
                    state.remainingTimeSeconds < 60 -> MasteryLow
                    state.remainingTimeSeconds < 300 -> MasteryMed
                    else -> MaterialTheme.colorScheme.primary
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = timerColor.copy(alpha = 0.12f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, timerColor.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = timerColor, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = String.format("%02d:%02d", mins, secs),
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = timerColor
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showPaletteSheet = true },
                        modifier = Modifier.testTag("open_question_palette")
                    ) {
                        Icon(Icons.Default.GridOn, contentDescription = "Question Palette")
                    }

                    Button(
                        onClick = { showSubmitDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("submit_test_button")
                    ) {
                        Text("Submit")
                    }
                }
            }
        }

        if (state.isSubmitting) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Scoring and evaluating assessment...", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else if (currentQuestionDisplay != null) {
            val isChem = currentQuestionDisplay.question.conceptId.contains("chem", ignoreCase = true)
            val subjectName = if (isChem) "CHEMISTRY" else "BIOLOGY"
            val subjectColor = if (isChem) Color(0xFFF59E0B) else Color(0xFF10B981)

            // Main Question Body
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Question ${currentQIndex + 1} of ${state.questions.size}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = subjectColor.copy(alpha = 0.15f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, subjectColor.copy(alpha = 0.4f))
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

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (currentQuestionDisplay.pyqMapping != null) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = Color(0xFF1E88E5).copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = com.example.data.model.PyqProvenance.displayLabel(currentQuestionDisplay.pyqMapping),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF1E88E5),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = "+${currentQuestionDisplay.marks} / -${currentQuestionDisplay.negativeMarks}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                // Question Text Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        AcademicText(
                            text = currentQuestionDisplay.question.prompt,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(16.dp),
                            lineHeight = 24.sp
                        )
                    }
                }

                // Options
                items(currentQuestionDisplay.options) { option ->
                    val isSelected = currentQuestionDisplay.selectedOptionId == option.id
                    Card(
                        onClick = { onSelectOption(currentQuestionDisplay.question.id, option.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("option_${option.id}"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                            ) {
                                AcademicText(
                                    text = option.label,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            AcademicText(
                                text = option.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Confidence Rating (Phase 2B integration)
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Confidence Level:",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                (1..5).forEach { star ->
                                    val isPicked = (currentQuestionDisplay.confidenceLevel ?: 3) >= star
                                    IconButton(
                                        onClick = { onSetConfidence(currentQuestionDisplay.question.id, star) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Star,
                                            contentDescription = "Confidence $star",
                                            tint = if (isPicked) Color(0xFFFFB300) else MaterialTheme.colorScheme.outlineVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Navigation & Actions Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { onClearAnswer(currentQuestionDisplay.question.id) },
                            enabled = currentQuestionDisplay.selectedOptionId != null,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("clear_answer_button")
                        ) {
                            Text("Clear")
                        }

                        OutlinedButton(
                            onClick = { onToggleMarkReview(currentQuestionDisplay.question.id) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("mark_review_button")
                        ) {
                            Icon(
                                if (currentQuestionDisplay.isMarkedForReview) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (currentQuestionDisplay.isMarkedForReview) "Unmark" else "Mark")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { onNavigateQuestion(currentQIndex - 1) },
                            enabled = currentQIndex > 0,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                            modifier = Modifier.size(40.dp).testTag("prev_question_button")
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Previous", modifier = Modifier.size(18.dp))
                        }

                        OutlinedButton(
                            onClick = {
                                if (currentQIndex < state.questions.size - 1) {
                                    onNavigateQuestion(currentQIndex + 1)
                                } else {
                                    showSubmitDialog = true
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("skip_question_button")
                        ) {
                            Text("Skip")
                        }

                        OutlinedButton(
                            onClick = {
                                if (currentQIndex < state.questions.size - 1) {
                                    onNavigateQuestion(currentQIndex + 1)
                                } else {
                                    showSubmitDialog = true
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                            modifier = Modifier.size(40.dp).testTag("next_question_button")
                        ) {
                            Icon(Icons.Default.ArrowForward, contentDescription = "Next question", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}

/**
 * Authoritative Assessment Result & Diagnostic Breakdown Screen
 */
@Composable
fun AssessmentResultView(
    result: AssessmentResultEntity,
    reviewItems: List<AssessmentReviewItem>,
    onReviewDetailed: () -> Unit,
    onRetake: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Score Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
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
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "${result.score} / ${result.maximumMarks}",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "${result.percentage.toInt()}% Total Score â€¢ ${result.accuracyPct.toInt()}% Accuracy",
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

        // Metrics Breakdown Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricPill("Correct", "${result.correctCount}", MasteryHigh, Modifier.weight(1f))
                MetricPill("Incorrect", "${result.incorrectCount}", MasteryLow, Modifier.weight(1f))
                MetricPill("Unattempted", "${result.unattemptedCount}", MaterialTheme.colorScheme.outline, Modifier.weight(1f))
            }
        }

        // Weak Concepts Remediation Alert
        if (result.weakConcepts.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Concepts Needing Remediation (${result.weakConcepts.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Identified concept gaps have been automatically scheduled for spaced recall and logged in your Mistake Book for targeted Socratic tutor recovery.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        // Action Buttons
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onReviewDetailed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("review_detailed_answers_button")
                ) {
                    Icon(Icons.Default.MenuBook, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Review All Question Solutions & Citations")
                }

                OutlinedButton(
                    onClick = onExit,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Back to Test Catalog")
                }
            }
        }
    }
}

@Composable
private fun MetricPill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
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

/**
 * Phase 4G: Dedicated Mixed Biology + Chemistry Assessment Result & Diagnostic Screen
 */
@Composable
fun MixedAssessmentResultView(
    result: AssessmentResultEntity,
    reviewItems: List<AssessmentReviewItem>,
    breakdown: com.example.data.model.MixedAssessmentResultBreakdown? = null,
    onReviewDetailed: () -> Unit,
    onRetake: () -> Unit,
    onExit: () -> Unit,
    onRecoverMistake: ((conceptId: String, prompt: String) -> Unit)? = null,
    onPracticeConcept: ((conceptId: String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // Calculate subject-wise performance directly from reviewItems if breakdown is null
    var bioTotal = 0
    var bioCorrect = 0
    var bioIncorrect = 0
    var bioUnattempted = 0
    var bioScore = 0

    var chemTotal = 0
    var chemCorrect = 0
    var chemIncorrect = 0
    var chemUnattempted = 0
    var chemScore = 0

    var physTotal = 0
    var physCorrect = 0
    var physIncorrect = 0
    var physUnattempted = 0
    var physScore = 0

    val weakConcepts = mutableListOf<Pair<String, String>>() // conceptId, conceptName

    reviewItems.forEach { item ->
        val cId = item.questionDisplay.question.conceptId
        val qId = item.questionDisplay.question.id
        val isPhys = cId.startsWith("c_phys_") || qId.startsWith("q_phys_")
        val isChem = !isPhys && (cId.startsWith("c_chem_") || qId.startsWith("q_chem_") || (cId.contains("chem", ignoreCase = true) && !cId.contains("chemical_coord", ignoreCase = true)))

        if (isPhys) {
            physTotal++
            if (item.isCorrect) {
                physCorrect++
                physScore += 4
            } else if (item.selectedOption != null) {
                physIncorrect++
                physScore -= 1
                weakConcepts.add(item.questionDisplay.question.conceptId to item.questionDisplay.conceptName)
            } else {
                physUnattempted++
            }
        } else if (isChem) {
            chemTotal++
            if (item.isCorrect) {
                chemCorrect++
                chemScore += 4
            } else if (item.selectedOption != null) {
                chemIncorrect++
                chemScore -= 1
                weakConcepts.add(item.questionDisplay.question.conceptId to item.questionDisplay.conceptName)
            } else {
                chemUnattempted++
            }
        } else {
            bioTotal++
            if (item.isCorrect) {
                bioCorrect++
                bioScore += 4
            } else if (item.selectedOption != null) {
                bioIncorrect++
                bioScore -= 1
                weakConcepts.add(item.questionDisplay.question.conceptId to item.questionDisplay.conceptName)
            } else {
                bioUnattempted++
            }
        }
    }

    val bioMax = bioTotal * 4
    val chemMax = chemTotal * 4
    val physMax = physTotal * 4
    val bioAcc = if (bioTotal > 0) ((bioCorrect.toDouble() / bioTotal.toDouble()) * 100).toInt() else 0
    val chemAcc = if (chemTotal > 0) ((chemCorrect.toDouble() / chemTotal.toDouble()) * 100).toInt() else 0
    val physAcc = if (physTotal > 0) ((physCorrect.toDouble() / physTotal.toDouble()) * 100).toInt() else 0

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("mixed_assessment_result_view"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Score Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "MIXED ASSESSMENT COMPLETE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = result.assessmentTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "${result.score} / ${result.maximumMarks}",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "${result.percentage.toInt()}% Total Score â€¢ ${result.accuracyPct.toInt()}% Total Accuracy",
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

        // Metrics Breakdown Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricPill("Correct", "${result.correctCount}", MasteryHigh, Modifier.weight(1f))
                MetricPill("Incorrect", "${result.incorrectCount}", MasteryLow, Modifier.weight(1f))
                MetricPill("Unattempted", "${result.unattemptedCount}", MaterialTheme.colorScheme.outline, Modifier.weight(1f))
            }
        }

        // Subject Breakdown Cards (Biology + Chemistry + Physics)
        item {
            Text(
                text = "Subject-Wise Performance Breakdown",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        if (bioTotal > 0) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f))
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
                                        .background(Color(0xFF10B981))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                val bioWeightage = if (physTotal > 0) "50% Weightage" else "67% Weightage"
                                Text(
                                    text = "NEET Biology ($bioWeightage)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "$bioScore / $bioMax marks ($bioAcc%)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF10B981)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Questions: $bioTotal", style = MaterialTheme.typography.bodySmall)
                            Text(text = "Correct: $bioCorrect", style = MaterialTheme.typography.bodySmall, color = MasteryHigh)
                            Text(text = "Incorrect: $bioIncorrect", style = MaterialTheme.typography.bodySmall, color = MasteryLow)
                            Text(text = "Skipped: $bioUnattempted", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            }
        }

        if (chemTotal > 0) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF06B6D4).copy(alpha = 0.4f))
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
                                        .background(Color(0xFF06B6D4))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                val chemWeightage = if (physTotal > 0) "25% Weightage" else "33% Weightage"
                                Text(
                                    text = "NEET Chemistry ($chemWeightage)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "$chemScore / $chemMax marks ($chemAcc%)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0891B2)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Questions: $chemTotal", style = MaterialTheme.typography.bodySmall)
                            Text(text = "Correct: $chemCorrect", style = MaterialTheme.typography.bodySmall, color = MasteryHigh)
                            Text(text = "Incorrect: $chemIncorrect", style = MaterialTheme.typography.bodySmall, color = MasteryLow)
                            Text(text = "Skipped: $chemUnattempted", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            }
        }

        if (physTotal > 0) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.4f))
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
                                        .background(Color(0xFFF59E0B))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "NEET Physics (25% Weightage)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "$physScore / $physMax marks ($physAcc%)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD97706)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Questions: $physTotal", style = MaterialTheme.typography.bodySmall)
                            Text(text = "Correct: $physCorrect", style = MaterialTheme.typography.bodySmall, color = MasteryHigh)
                            Text(text = "Incorrect: $physIncorrect", style = MaterialTheme.typography.bodySmall, color = MasteryLow)
                            Text(text = "Skipped: $physUnattempted", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            }
        }

        // Recommended Next Best Action
        val actionTitle = breakdown?.nextBestActionTitle
            ?: if (weakConcepts.isNotEmpty()) "Remediate ${weakConcepts.first().second}" else "Review Full Test Solutions"
        val actionReason = breakdown?.nextBestActionReason
            ?: "Target weaknesses uncovered during this mixed assessment session."

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Recommended Next Step",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = actionTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = actionReason,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Action Buttons
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onReviewDetailed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("review_detailed_answers_button")
                ) {
                    Icon(Icons.Default.MenuBook, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Review All Question Solutions & Citations")
                }

                OutlinedButton(
                    onClick = onRetake,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("retake_mixed_test_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Retake Mixed Assessment")
                }

                OutlinedButton(
                    onClick = onExit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("return_to_dashboard_button")
                ) {
                    val returnText = if (physTotal > 0 || result.maximumMarks > 540) "Return to NEET 720 Dashboard" else "Return to NEET 540 Dashboard"
                    Text(returnText)
                }
            }
        }
    }
}

/**
 * Detailed Question Solutions & Citations Review Screen
 */
@Composable
fun AssessmentReviewListView(
    reviewItems: List<AssessmentReviewItem>,
    onBack: () -> Unit,
    onRecoverMistakeInTutor: ((conceptId: String, prompt: String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("assessment_review_screen")
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Assessment Solutions & NCERT Citations",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            itemsIndexed(reviewItems) { idx, revItem ->
                val cId = revItem.questionDisplay.question.conceptId
                val qId = revItem.questionDisplay.question.id
                val isPhys = cId.startsWith("c_phys_") || qId.startsWith("q_phys_")
                val isChem = !isPhys && (cId.startsWith("c_chem_") || qId.startsWith("q_chem_") || (cId.contains("chem", ignoreCase = true) && !cId.contains("chemical_coord", ignoreCase = true)))
                val subjectName = when {
                    isPhys -> "PHYSICS"
                    isChem -> "CHEMISTRY"
                    else -> "BIOLOGY"
                }
                val subjectColor = when {
                    isPhys -> Color(0xFFF59E0B) // Amber
                    isChem -> Color(0xFF06B6D4) // Cyan / Teal
                    else -> Color(0xFF10B981)   // Emerald
                }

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
                        AcademicText(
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
                                    AcademicText(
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

                        // Explanation
                        Text(
                            text = "NCERT Scientific Explanation:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        AcademicText(
                            text = revItem.explanation.ifBlank { "NCERT explanation provided for core concept mastery." },
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 2.dp)
                        )

                        if (revItem.pyqProvenance != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Verified PYQ Provenance: ${revItem.pyqProvenance}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF1E88E5),
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Citation: ${revItem.ncertCitation}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Socratic Tutor Recovery Action if Incorrect
                        if (!revItem.isCorrect && revItem.selectedOption != null && onRecoverMistakeInTutor != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { onRecoverMistakeInTutor(revItem.questionDisplay.question.conceptId, revItem.questionDisplay.question.prompt) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Recover Concept with AI Tutor")
                            }
                        }
                    }
                }
            }
        }
    }
}

