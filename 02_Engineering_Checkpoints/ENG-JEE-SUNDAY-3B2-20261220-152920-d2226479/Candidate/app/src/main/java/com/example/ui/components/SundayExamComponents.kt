package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AssessmentResultEntity
import com.example.data.model.StudentExamState
import com.example.data.model.SundayExamChapterMetric
import com.example.data.model.SundayExamComparison
import com.example.data.model.SundayExamConceptMetric
import com.example.data.model.SundayExamDefinitionEntity
import com.example.data.model.SundayExamParticipationEntity
import com.example.data.model.SundayExamPublicationStatus
import com.example.data.model.SundayExamStudentResult
import com.example.ui.theme.MasteryHigh
import com.example.ui.theme.MasteryLow
import com.example.ui.theme.MasteryMed
import com.example.ui.theme.StatusApproved
import com.example.ui.theme.StatusApprovedBg
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Phase 3E — Sunday Common NEET Biology Exam UI Components
 */

@Composable
fun SundayExamBannerCard(
    exam: SundayExamDefinitionEntity,
    participation: SundayExamParticipationEntity?,
    onStartExam: (examId: String) -> Unit,
    onViewResult: (examId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentTime by remember(exam.id) { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(exam.id) {
        while (true) {
            currentTime = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val closeTime = exam.scheduledStartTime + exam.durationSeconds * 1000L
    val closeLabel = Instant.ofEpochMilli(closeTime).atZone(ZoneId.of("Asia/Kolkata")).format(DateTimeFormatter.ofPattern("h:mm a"))
    val resultLabel = Instant.ofEpochMilli(exam.resultReleaseTime).atZone(ZoneId.of("Asia/Kolkata")).format(DateTimeFormatter.ofPattern("h:mm a"))
    val isExamLive = currentTime in exam.scheduledStartTime until closeTime
    val isAfterClose = currentTime >= closeTime
    val isResultReleased = currentTime >= exam.resultReleaseTime

    val statusText = when {
        isResultReleased -> "RESULTS PUBLISHED"
        isAfterClose -> "PROCESSING RESULTS"
        isExamLive -> "EXAM IS LIVE"
        else -> "UPCOMING THIS SUNDAY"
    }

    val statusBg = when {
        isResultReleased -> MaterialTheme.colorScheme.primaryContainer
        isAfterClose -> Color(0xFFFFF3E0)
        isExamLive -> Color(0xFFE8F5E9)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val statusColor = when {
        isResultReleased -> MaterialTheme.colorScheme.primary
        isAfterClose -> Color(0xFFE65100)
        isExamLive -> Color(0xFF2E7D32)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val india = ZoneId.of("Asia/Kolkata")
    val dateLabel = Instant.ofEpochMilli(exam.scheduledStartTime).atZone(india)
        .format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", java.util.Locale.ENGLISH))
    val startLabel = Instant.ofEpochMilli(exam.scheduledStartTime).atZone(india)
        .format(DateTimeFormatter.ofPattern("h:mm a", java.util.Locale.ENGLISH))
    val hasSubmitted = participation?.status in listOf(
        StudentExamState.SUBMITTED.name,
        StudentExamState.AUTO_SUBMITTED.name,
        StudentExamState.RESULT_PUBLISHED.name
    )
    val countdownTarget = when {
        currentTime < exam.scheduledStartTime -> exam.scheduledStartTime
        hasSubmitted && !isResultReleased -> exam.resultReleaseTime
        isExamLive -> closeTime
        isAfterClose && !isResultReleased -> exam.resultReleaseTime
        else -> null
    }
    Card(
        modifier = modifier.fillMaxWidth().testTag("sunday_exam_banner_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Star, null, tint = MaterialTheme.colorScheme.primary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(exam.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(exam.description, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Surface(shape = RoundedCornerShape(8.dp), color = statusBg) {
                Text(statusText, style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold, color = statusColor,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
            Text(dateLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("$startLabel – $closeLabel IST", style = MaterialTheme.typography.bodyMedium)
            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SundayDetailRow("Questions", "${exam.questionCount}")
                    SundayDetailRow("Duration", "${exam.durationSeconds / 60} min")
                    SundayDetailRow("Maximum marks", "${exam.questionCount * exam.marksPerQuestion}")
                    SundayDetailRow("Marking (correct / wrong / blank)", "+${exam.marksPerQuestion} / -${exam.negativeMarks} / 0")
                }
            }
            Text("Results: ${Instant.ofEpochMilli(exam.resultReleaseTime).atZone(india).format(DateTimeFormatter.ofPattern("EEE, dd MMM", java.util.Locale.ENGLISH))}, $resultLabel IST",
                style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            if (countdownTarget != null) {
                val seconds = ((countdownTarget - currentTime).coerceAtLeast(0L) + 999L) / 1000L
                val countdown = String.format(java.util.Locale.ROOT, "%02d:%02d:%02d", seconds / 3600, (seconds / 60) % 60, seconds % 60)
                Surface(modifier = Modifier.fillMaxWidth().testTag("sunday_exam_countdown"),
                    shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary) {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(when {
                            currentTime < exam.scheduledStartTime -> "EXAM OPENS IN"
                            hasSubmitted || isAfterClose -> "RESULTS RELEASE IN"
                            else -> "EXAM CLOSES IN"
                        }, style = MaterialTheme.typography.labelMedium)
                        Text(countdown, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Divider()
            when {
                hasSubmitted -> {
                    Text(if (isResultReleased) "Exam completed" else "Answers submitted and frozen",
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (isResultReleased && participation != null) {
                        Text("Score: ${participation.score}/${participation.maximumMarks}", style = MaterialTheme.typography.bodyMedium)
                    }
                    Button(onClick = { onViewResult(exam.id) },
                        modifier = Modifier.fillMaxWidth().testTag("btn_view_sunday_result")) {
                        Text(if (isResultReleased) "View Analytics" else "Pending Result")
                    }
                }
                isExamLive -> {
                    Text("Late entry: only the remaining exam time is available.", style = MaterialTheme.typography.bodySmall)
                    Button(onClick = { onStartExam(exam.id) },
                        modifier = Modifier.fillMaxWidth().testTag("btn_start_sunday_exam")) {
                        Text(if (participation?.status == StudentExamState.STARTED.name) "Resume Sunday Exam" else "Start Sunday Exam")
                    }
                }
                isAfterClose -> {
                    Text(if (isResultReleased) "Exam closed. Results available for submitted attempts." else "Exam closed. Results pending.",
                        style = MaterialTheme.typography.bodyMedium)
                    OutlinedButton(onClick = { onViewResult(exam.id) }, modifier = Modifier.fillMaxWidth()) { Text("Check Status") }
                }
                else -> OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
                    Text("Opens at $startLabel IST")
                }
            }
        }
    }
}

@Composable
private fun SundayDetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold, textAlign = androidx.compose.ui.text.style.TextAlign.End)
    }
}

/**
 * Phase 3E — Sunday Exam Section in Biology Test Library
 */
@Composable
fun SundayExamSection(
    activeExam: SundayExamDefinitionEntity?,
    participation: SundayExamParticipationEntity?,
    pastParticipations: List<SundayExamParticipationEntity>,
    allExams: List<SundayExamDefinitionEntity>,
    onStartExam: (examId: String) -> Unit,
    onViewResult: (examId: String) -> Unit,
    onReviewSolutions: (sessionId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Live / Upcoming Banner
        if (activeExam != null) {
            SundayExamBannerCard(
                exam = activeExam,
                participation = participation,
                onStartExam = onStartExam,
                onViewResult = onViewResult
            )
        }

        // 2. Competition & Cohort Summary Card
        val examsWithParticipants = allExams.filter { it.totalParticipants > 0 && it.resultReleaseTime <= System.currentTimeMillis() && it.questionCount == 180 }
        if (examsWithParticipants.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("TOTAL COHORT", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${examsWithParticipants.sumOf { it.totalParticipants }} Students", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("AVG SCORE", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val avg = examsWithParticipants.map { it.averageScore }.average()
                        Text("${if (avg.isNaN()) 0 else avg.toInt()} / 720", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("TOP SCORE", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val top = examsWithParticipants.maxOfOrNull { it.topScore } ?: 0
                        Text("$top / 720", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // 3. Past Sunday Exam History
        Text(
            text = "Sunday Exam History",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (pastParticipations.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No Sunday tests attempted yet",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Join every Sunday at 11:00 AM IST to practice a full NEET paper.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            val examMap = allExams.associateBy { it.id }
            pastParticipations.filter { part -> examMap[part.examId]?.resultReleaseTime?.let { it <= System.currentTimeMillis() } == true }.forEach { part ->
                val exam = examMap[part.examId]
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = exam?.title ?: "SUNDAY COMMON NEET TEST",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                val dateStr = exam?.scheduledStartTime?.let {
                                    val zdt = Instant.ofEpochMilli(it).atZone(ZoneId.of("Asia/Kolkata"))
                                    zdt.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
                                } ?: "Sunday"
                                Text(
                                    text = dateStr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (part.score >= 140) StatusApprovedBg else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = "Rank #${part.rank.takeIf { it > 0 }?.toString() ?: "-"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (part.score >= 140) StatusApproved else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Score: ${part.score}/${part.maximumMarks} (${part.percentage.toInt()}%)",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Accuracy: ${part.accuracyPct}% • Percentile: ${part.percentile}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                onClick = { onViewResult(part.examId) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("View Analytics", fontSize = 11.sp)
                            }

                            OutlinedButton(
                                onClick = { onReviewSolutions(part.sessionId) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Solutions", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Phase 3E — Full Sunday Exam Student Result View
 */
@Composable
fun SundayExamResultView(
    resultBundle: SundayExamStudentResult,
    onReviewSolutions: (sessionId: String) -> Unit,
    onRecoverMistakeInTutor: (conceptId: String, reason: String) -> Unit,
    onPracticeChapter: (chapterId: String) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!resultBundle.isResultReleased) {
        SundayExamPendingResultScreen(
            exam = resultBundle.exam,
            participation = resultBundle.participation,
            countdownSeconds = resultBundle.countdownSeconds,
            onExit = onExit
        )
        return
    }

    val exam = resultBundle.exam
    val part = resultBundle.participation
    val comp = resultBundle.comparison

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("sunday_exam_result_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Bar & Title
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onExit) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = exam.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Authoritative NEET Biology Competitive Result",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 1. Primary Score & Rank Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("YOUR NEET SCORE", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "${part.score} / ${part.maximumMarks}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "+4 for correct, -1 for wrong",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("COMPETITION RANK", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "#${part.rank}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "out of ${part.totalParticipants} participants",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(12.dp))

                    // Cohort Stats Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("PERCENTILE", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${part.percentile}%", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("ACCURACY", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${part.accuracyPct}%", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = if (part.accuracyPct >= 75) MasteryHigh else MasteryMed)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("AVG COHORT", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${exam.averageScore.toInt()} / 720", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("TOP SCORE", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${exam.topScore} / 720", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // 2. Previous Sunday Comparison Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (comp.hasPreviousExam && comp.deltaPercentage >= 0) Icons.Default.Star else Icons.Default.Info,
                        contentDescription = null,
                        tint = if (comp.hasPreviousExam && comp.deltaPercentage >= 0) MasteryHigh else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Sunday Progress Comparison",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = comp.displayText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // 3. Question Attempt Breakdown Chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = StatusApprovedBg.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("CORRECT (+4)", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = StatusApproved)
                        Text("${part.correctCount}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = StatusApproved)
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("WRONG (-1)", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = MaterialTheme.colorScheme.error)
                        Text("${part.incorrectCount}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("SKIPPED (0)", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${part.unattemptedCount}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 4. Chapter Performance Breakdown (Strongest vs Weakest)
        item {
            Text(
                text = "Chapter Performance Breakdown",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        if (resultBundle.allChapterMetrics.isNotEmpty()) {
            items(resultBundle.allChapterMetrics) { ch ->
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = ch.chapterName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (ch.isLimitedQuestions) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = "Limited questions",
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "Correct: ${ch.correct} • Wrong: ${ch.incorrect} • Total: ${ch.questionsTotal}",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = "${ch.accuracyPct.toInt()}%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (ch.accuracyPct >= 70) MasteryHigh else if (ch.accuracyPct >= 50) MasteryMed else MasteryLow
                        )
                    }
                }
            }
        }

        // 5. Concept Weakness & Diagnosis
        if (resultBundle.attentionConcepts.isNotEmpty()) {
            item {
                Text(
                    text = "Concepts Needing Attention (${resultBundle.attentionConcepts.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            }

            items(resultBundle.attentionConcepts) { concept ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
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
                                text = concept.conceptTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${concept.incorrect} mistake${if (concept.incorrect > 1) "s" else ""} • Accuracy: ${concept.accuracyPct.toInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        OutlinedButton(
                            onClick = { onRecoverMistakeInTutor(concept.conceptId, concept.conceptTitle) },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Recover", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // 6. Next Best Action Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Next Best Action",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = resultBundle.nextBestActionReason,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // 7. Solutions Action Button
        item {
            Button(
                onClick = { onReviewSolutions(part.sessionId) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_review_sunday_solutions"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Review All Questions & Solutions", fontWeight = FontWeight.Bold)
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

/**
 * Screen displayed when student submits during exam window and results are still processing
 */
@Composable
fun SundayExamPendingResultScreen(
    exam: SundayExamDefinitionEntity,
    participation: SundayExamParticipationEntity,
    countdownSeconds: Long,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var remaining by remember { mutableStateOf(countdownSeconds) }

    LaunchedEffect(countdownSeconds) {
        remaining = countdownSeconds
        while (remaining > 0) {
            delay(1000)
            remaining--
        }
    }

    val mins = remaining / 60
    val secs = remaining % 60

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
            .testTag("sunday_exam_pending_result_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Answers Submitted & Frozen",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Scores and explanations are withheld until ${Instant.ofEpochMilli(exam.resultReleaseTime).atZone(ZoneId.of("Asia/Kolkata")).format(DateTimeFormatter.ofPattern("h:mm a"))} IST.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "RESULTS RELEASE IN",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = String.format("%02d:%02d", mins, secs),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedButton(
            onClick = onExit,
            modifier = Modifier.fillMaxWidth(0.6f),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("Back to Test Library")
        }
    }
}


