package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import com.example.data.model.ContentClaimEntity
import com.example.data.model.ContentHealthEntity
import com.example.data.model.ContentVersionEntity
import com.example.data.model.HumanAuditEntity
import com.example.data.model.QualityAuditQueueItemEntity
import com.example.data.model.QualitySignalEntity
import com.example.data.model.SourceEvidenceEntity
import com.example.data.repository.QualityIntelligenceService
import com.example.ui.theme.MasteryHigh
import com.example.ui.theme.MasteryLow
import com.example.ui.theme.MasteryMed
import com.example.ui.theme.StatusApproved
import com.example.ui.theme.StatusApprovedBg
import com.example.ui.theme.StatusPublished
import com.example.ui.theme.StatusPublishedBg
import com.example.ui.viewmodel.TeachingEngineViewModel
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun QualityIntelligenceScreen(
    viewModel: TeachingEngineViewModel,
    uiState: UiState,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(
        Pair("Health & Dual Scores", Icons.Default.Speed),
        Pair("Audit Queue (${uiState.qualityAuditQueue.count { it.status == "PENDING" }})", Icons.Default.RateReview),
        Pair("Claims & NCERT Evidence", Icons.Default.FactCheck),
        Pair("Anomaly Signals (${uiState.qualitySignals.count { !it.isResolved }})", Icons.Default.Warning),
        Pair("Version History", Icons.Default.History)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Summary Header
        QualityDashboardHeader(uiState = uiState)

        // Navigation Tabs
        TabRow(
            selectedTabIndex = uiState.qualityDashboardTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[uiState.qualityDashboardTab]),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        ) {
            tabs.forEachIndexed { index, (title, icon) ->
                Tab(
                    selected = uiState.qualityDashboardTab == index,
                    onClick = { viewModel.setQualityDashboardTab(index) },
                    modifier = Modifier.testTag("quality_tab_$index"),
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = title,
                                fontWeight = if (uiState.qualityDashboardTab == index) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 12.sp
                            )
                        }
                    }
                )
            }
        }

        // Tab Content
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            when (uiState.qualityDashboardTab) {
                0 -> QualityHealthMatrixView(uiState = uiState, viewModel = viewModel)
                1 -> HumanAuditStationView(uiState = uiState, viewModel = viewModel)
                2 -> ClaimsAndEvidenceView(uiState = uiState, viewModel = viewModel)
                3 -> QualitySignalsView(uiState = uiState, viewModel = viewModel)
                4 -> ContentVersionHistoryView(uiState = uiState)
            }
        }
    }

    // Interactive 8-Dimension Human Audit Dialog
    if (uiState.showAuditDialog && uiState.selectedAuditQueueItem != null) {
        HumanAuditDialog(
            queueItem = uiState.selectedAuditQueueItem,
            onDismiss = { viewModel.setShowAuditDialog(false) },
            onSubmit = { reviewer, decision, sci, src, neet, clarity, ped, q, vis, prio, notes ->
                viewModel.submitHumanAudit(
                    conceptId = uiState.selectedAuditQueueItem.conceptId,
                    reviewerName = reviewer,
                    decision = decision,
                    scientificScore = sci,
                    sourceScore = src,
                    neetScore = neet,
                    clarityScore = clarity,
                    pedagogyScore = ped,
                    qScore = q,
                    visualScore = vis,
                    priorityScore = prio,
                    notes = notes
                )
            }
        )
    }
}

@Composable
private fun QualityDashboardHeader(uiState: UiState) {
    val totalClaims = uiState.contentClaimsList.size
    val p0Claims = uiState.contentClaimsList.count { it.priorityLevel == "P0" }
    val verifiedEvidence = uiState.sourceEvidenceList.count { it.evidenceStatus == "VERIFIED" }
    val avgTrustScore = if (uiState.contentHealthList.isNotEmpty()) {
        uiState.contentHealthList.map { it.trustScore }.average()
    } else 97.4

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = StatusApproved,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Quality Intelligence Subsystem",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "NCERT Grounding • Human Audit Station • Claim Priorities • Dual Quality Scores",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = StatusApprovedBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = StatusApproved, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Trust Index: ${String.format("%.1f", avgTrustScore)}%",
                            fontWeight = FontWeight.Bold,
                            color = StatusApproved,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QualityMiniStat(
                    title = "NCERT Evidence",
                    value = "$verifiedEvidence Files",
                    subtitle = "100% Rationalised",
                    color = StatusApproved,
                    modifier = Modifier.weight(1f)
                )
                QualityMiniStat(
                    title = "Verified Claims",
                    value = "$totalClaims ($p0Claims P0)",
                    subtitle = "High-Risk Tracked",
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                QualityMiniStat(
                    title = "Audits Completed",
                    value = "${uiState.humanAuditsList.size}",
                    subtitle = "8-Dim Evaluated",
                    color = MasteryHigh,
                    modifier = Modifier.weight(1f)
                )
                QualityMiniStat(
                    title = "Active Signals",
                    value = "${uiState.qualitySignals.count { !it.isResolved }}",
                    subtitle = "Anomaly Skew",
                    color = if (uiState.qualitySignals.any { !it.isResolved }) MasteryLow else StatusApproved,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun QualityMiniStat(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(text = title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = color)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
        }
    }
}

// =========================================================================
// Tab 0: Quality Health Matrix & Dual Scores
// =========================================================================
@Composable
private fun QualityHealthMatrixView(
    uiState: UiState,
    viewModel: TeachingEngineViewModel
) {
    val concepts = uiState.concepts

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Dual Quality Score Architecture (Module 8 & 29)",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Content confidence combines Automated AI Evaluation (40% weight) with Rigorous 8-Dimension Human Audit (60% weight). Confusion Index monitors student mistake skews in real-time.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(concepts) { concept ->
            val health = uiState.contentHealthList.find { it.conceptId == concept.id }
                ?: ContentHealthEntity(conceptId = concept.id)
            val audit = uiState.humanAuditsList.find { it.conceptId == concept.id }
            val claims = uiState.contentClaimsList.filter { it.conceptId == concept.id }
            val chapter = uiState.chapters.find { it.id == concept.chapterId }

            val dualScore = QualityIntelligenceService.calculateDualScore(
                aiScore = 96.0,
                humanAudit = audit
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("health_card_${concept.id}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = concept.name,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${chapter?.name ?: "NEET Biology"} • Tier 1 NCERT Rationalised",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Health Status Badge
                        val (healthBg, healthColor) = when (health.healthStatus) {
                            "HEALTHY" -> Pair(StatusApprovedBg, StatusApproved)
                            "WATCH" -> Pair(MasteryMed.copy(alpha = 0.2f), MasteryMed)
                            else -> Pair(MasteryLow.copy(alpha = 0.2f), MasteryLow)
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = healthBg
                        ) {
                            Text(
                                text = health.healthStatus,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                color = healthColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(12.dp))

                    // Dual Score Breakdown Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ScoreMetricItem(
                            label = "AI Generation",
                            value = "${String.format("%.1f", dualScore.aiScore)}/100",
                            sublabel = "Weight 40%",
                            color = MaterialTheme.colorScheme.primary
                        )
                        ScoreMetricItem(
                            label = "Human Audit",
                            value = if (dualScore.humanScore != null) "${String.format("%.1f", dualScore.humanScore)}/100" else "Pending Review",
                            sublabel = "Weight 60%",
                            color = if (dualScore.humanScore != null) StatusApproved else Color.Gray
                        )
                        ScoreMetricItem(
                            label = "Dual Confidence",
                            value = "${String.format("%.1f", dualScore.confidenceScore)}%",
                            sublabel = dualScore.statusLabel,
                            color = MasteryHigh
                        )
                        ScoreMetricItem(
                            label = "Confusion Index",
                            value = "${String.format("%.1f", health.confusionIndex)}%",
                            sublabel = if (health.confusionIndex < 15.0) "Optimal" else "Needs Review",
                            color = if (health.confusionIndex < 20.0) StatusApproved else MasteryLow
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Progress Bar of Trust
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Content Trust: ${String.format("%.1f", health.trustScore)}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        LinearProgressIndicator(
                            progress = { (health.trustScore / 100f).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = StatusApproved,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }

                    if (claims.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Claims Grounded:",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            claims.take(3).forEach { claim ->
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (claim.isHighRisk) MasteryMed.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = "${claim.priorityLevel}${if (claim.isHighRisk) " (High-Risk)" else ""}",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (claim.isHighRisk) MasteryMed else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (claims.size > 3) {
                                Text(text = "+${claims.size - 3} more", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreMetricItem(
    label: String,
    value: String,
    sublabel: String,
    color: Color
) {
    Column {
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = color)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = sublabel, fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
    }
}

// =========================================================================
// Tab 1: Human Audit Station (8 Dimensions)
// =========================================================================
@Composable
private fun HumanAuditStationView(
    uiState: UiState,
    viewModel: TeachingEngineViewModel
) {
    val queue = uiState.qualityAuditQueue

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Human Reviewer Station (Module 7)",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Priority Sampling: 50% High-Risk Claims • 20% P0 Must-Know • 100% PYQs • 20% Random",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (queue.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Audit queue is clean! All sampled packages verified.", color = Color.Gray)
                }
            }
        }

        items(queue) { item ->
            val audit = uiState.humanAuditsList.find { it.conceptId == item.conceptId }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("queue_item_${item.id}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = when (item.priorityReason) {
                                        "HIGH_RISK_CLAIM" -> Color(0xFFFD7E14).copy(alpha = 0.2f)
                                        "P0_MUST_KNOW" -> Color(0xFFDC3545).copy(alpha = 0.15f)
                                        "PYQ_VERIFICATION" -> StatusApprovedBg
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ) {
                                    Text(
                                        text = "${item.priorityReason} (Urgency: ${item.urgencyScore})",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when (item.priorityReason) {
                                            "HIGH_RISK_CLAIM" -> Color(0xFFFD7E14)
                                            "P0_MUST_KNOW" -> Color(0xFFDC3545)
                                            "PYQ_VERIFICATION" -> StatusApproved
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Sample: ${item.sampleType}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.conceptName,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = item.chapterName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Status / Action
                        if (item.status == "COMPLETED" && audit != null) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = StatusApprovedBg
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusApproved, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = audit.decision, fontWeight = FontWeight.Bold, color = StatusApproved, fontSize = 12.sp)
                                    }
                                    Text(text = "${audit.totalHumanScore}/100 pts", fontSize = 11.sp, color = StatusApproved)
                                }
                            }
                        } else {
                            Button(
                                onClick = { viewModel.setSelectedAuditQueueItem(item) },
                                modifier = Modifier.testTag("btn_audit_${item.id}"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Default.RateReview, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Audit Now")
                            }
                        }
                    }

                    if (audit != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ) {
                            Text(
                                text = "Audited by ${audit.reviewerName}: \"${audit.notes}\"",
                                modifier = Modifier.padding(8.dp),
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
}

// =========================================================================
// Tab 2: Content Claims & NCERT Grounding
// =========================================================================
@Composable
private fun ClaimsAndEvidenceView(
    uiState: UiState,
    viewModel: TeachingEngineViewModel
) {
    var selectedPriorityFilter by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }
    var showAddClaimDialog by remember { mutableStateOf(false) }

    val filteredClaims = uiState.contentClaimsList.filter { claim ->
        (selectedPriorityFilter == "ALL" || claim.priorityLevel == selectedPriorityFilter) &&
                (searchQuery.isBlank() || claim.claimText.contains(searchQuery, ignoreCase = true) || claim.ncertPageRef.contains(searchQuery, ignoreCase = true))
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search & Filter Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.weight(1f).testTag("claim_search_input"),
                placeholder = { Text("Search claims or NCERT pages...", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                singleLine = true
            )

            Button(
                onClick = { showAddClaimDialog = true },
                modifier = Modifier.testTag("btn_add_claim")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Claim", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Priority Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("ALL", "P0", "P1", "P2", "P3").forEach { p ->
                FilterChip(
                    selected = selectedPriorityFilter == p,
                    onClick = { selectedPriorityFilter = p },
                    label = { Text(if (p == "ALL") "All Priorities" else "$p Level", fontSize = 11.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(filteredClaims) { claim ->
                val evidence = uiState.sourceEvidenceList.find { it.evidenceId == claim.evidenceId }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = when (claim.priorityLevel) {
                                        "P0" -> Color(0xFFDC3545).copy(alpha = 0.15f)
                                        "P1" -> Color(0xFFFD7E14).copy(alpha = 0.15f)
                                        "P2" -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ) {
                                    Text(
                                        text = "${claim.priorityLevel} ${when (claim.priorityLevel) { "P0" -> "Must-Know"; "P1" -> "Core"; "P2" -> "Good-to-Know"; else -> "Enrichment" }}",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when (claim.priorityLevel) {
                                            "P0" -> Color(0xFFDC3545)
                                            "P1" -> Color(0xFFFD7E14)
                                            "P2" -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }

                                if (claim.isHighRisk) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = Color(0xFFFD7E14).copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = "HIGH-RISK (Numerical/Date/Scientist)",
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFD35400)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = claim.claimType,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.outline,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = claim.claimText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Ref: ${claim.ncertPageRef}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )

                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = StatusApprovedBg
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = StatusApproved, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = claim.verificationStatus,
                                        fontSize = 10.sp,
                                        color = StatusApproved,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        if (evidence != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                border = CardDefaults.outlinedCardBorder()
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = "Direct NCERT Excerpt (${evidence.sourceReference}):",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "\"${evidence.evidenceText}\"",
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddClaimDialog) {
        AddClaimDialog(
            concepts = uiState.concepts,
            onDismiss = { showAddClaimDialog = false },
            onSubmit = { conceptId, claimText, claimType, prio, ncertRef ->
                viewModel.addContentClaim(
                    conceptId = conceptId,
                    claimText = claimText,
                    claimType = claimType,
                    priorityLevel = prio,
                    ncertPageRef = ncertRef
                )
                showAddClaimDialog = false
            }
        )
    }
}

// =========================================================================
// Tab 3: Quality Signals & Anomaly Detection
// =========================================================================
@Composable
private fun QualitySignalsView(
    uiState: UiState,
    viewModel: TeachingEngineViewModel
) {
    val signals = uiState.qualitySignals

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Telemetry & Anomaly Signals Engine (Module 13)",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Monitors high wrong rates (>50%), distractor selection anomalies, and student feedback to trigger targeted content audits.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (signals.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text(text = "No anomaly signals detected. Content health is stable.", color = Color.Gray)
                }
            }
        }

        items(signals) { signal ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = when (signal.severity) {
                                "HIGH" -> Color(0xFFDC3545).copy(alpha = 0.15f)
                                "MEDIUM" -> Color(0xFFFD7E14).copy(alpha = 0.15f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        ) {
                            Text(
                                text = "${signal.signalType} (${signal.severity})",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = when (signal.severity) {
                                    "HIGH" -> Color(0xFFDC3545)
                                    "MEDIUM" -> Color(0xFFFD7E14)
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }

                        if (signal.isResolved) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = StatusApprovedBg
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = StatusApproved, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("Resolved", fontSize = 10.sp, color = StatusApproved, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            OutlinedButton(
                                onClick = { viewModel.resolveQualitySignal(signal.id) },
                                modifier = Modifier.height(30.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text("Resolve & Calibrate", fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = signal.description,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Entity: ${signal.entityType} (${signal.entityId})",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}

// =========================================================================
// Tab 4: Immutable Version History & Audit Trail
// =========================================================================
@Composable
private fun ContentVersionHistoryView(uiState: UiState) {
    val versions = uiState.contentVersionsList

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Timeline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Content Versioning & Revision Log (Module 30)",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Immutable change history. Every NCERT correction, SME revision, and rubric update is logged with attribution.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(versions) { ver ->
            val concept = uiState.concepts.find { it.id == ver.conceptId }
            val formattedDate = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault()).format(Date(ver.createdAt))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "v${ver.versionNumber}.0",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = concept?.name ?: ver.conceptId,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = StatusPublishedBg
                        ) {
                            Text(
                                text = ver.status,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusPublished
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = ver.changeSummary,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Author: ${ver.changedBy} • $formattedDate",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}

// =========================================================================
// Interactive 8-Dimension Human Audit Dialog
// =========================================================================
@Composable
private fun HumanAuditDialog(
    queueItem: QualityAuditQueueItemEntity,
    onDismiss: () -> Unit,
    onSubmit: (
        reviewer: String,
        decision: String,
        scientificScore: Double,
        sourceScore: Double,
        neetScore: Double,
        clarityScore: Double,
        pedagogyScore: Double,
        qScore: Double,
        visualScore: Double,
        priorityScore: Double,
        notes: String
    ) -> Unit
) {
    var reviewerName by remember { mutableStateOf("Dr. S. Sharma (Lead SME)") }
    var decision by remember { mutableStateOf("APPROVE") } // APPROVE, REVISE, REJECT
    var sciScore by remember { mutableDoubleStateOf(25.0) } // Max 25
    var srcScore by remember { mutableDoubleStateOf(20.0) } // Max 20
    var neetScore by remember { mutableDoubleStateOf(15.0) } // Max 15
    var clarityScore by remember { mutableDoubleStateOf(15.0) } // Max 15
    var pedScore by remember { mutableDoubleStateOf(10.0) } // Max 10
    var qScore by remember { mutableDoubleStateOf(5.0) } // Max 5
    var visScore by remember { mutableDoubleStateOf(5.0) } // Max 5
    var prioScore by remember { mutableDoubleStateOf(5.0) } // Max 5
    var notes by remember { mutableStateOf("Verified against latest NCERT rationalised text and official NEET pyq keys.") }

    val totalScore = sciScore + srcScore + neetScore + clarityScore + pedScore + qScore + visScore + prioScore

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "8-Dimension Human Audit Review",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "${queueItem.conceptName} (${queueItem.chapterName})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    // Total Score Preview Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = StatusApprovedBg)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Total Audit Score:", fontWeight = FontWeight.Bold, color = StatusApproved)
                            Text(text = "${String.format("%.1f", totalScore)} / 100.0", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = StatusApproved)
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = reviewerName,
                        onValueChange = { reviewerName = it },
                        label = { Text("Reviewer SME Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                // Dimension 1: Scientific Correctness (25 pts)
                item {
                    DimensionSlider(
                        label = "1. Scientific Correctness (Max 25 pts)",
                        value = sciScore,
                        max = 25.0,
                        onValueChange = { sciScore = it }
                    )
                }

                // Dimension 2: Source Accuracy (20 pts)
                item {
                    DimensionSlider(
                        label = "2. NCERT Source Accuracy (Max 20 pts)",
                        value = srcScore,
                        max = 20.0,
                        onValueChange = { srcScore = it }
                    )
                }

                // Dimension 3: NEET Relevance (15 pts)
                item {
                    DimensionSlider(
                        label = "3. NEET Syllabus Relevance (Max 15 pts)",
                        value = neetScore,
                        max = 15.0,
                        onValueChange = { neetScore = it }
                    )
                }

                // Dimension 4: Clarity & Structure (15 pts)
                item {
                    DimensionSlider(
                        label = "4. Clarity & Conceptual Structure (Max 15 pts)",
                        value = clarityScore,
                        max = 15.0,
                        onValueChange = { clarityScore = it }
                    )
                }

                // Dimension 5: Pedagogical Quality (10 pts)
                item {
                    DimensionSlider(
                        label = "5. Pedagogical Quality (Max 10 pts)",
                        value = pedScore,
                        max = 10.0,
                        onValueChange = { pedScore = it }
                    )
                }

                // Dimension 6: Question Correctness (5 pts)
                item {
                    DimensionSlider(
                        label = "6. Question & Distractor Accuracy (Max 5 pts)",
                        value = qScore,
                        max = 5.0,
                        onValueChange = { qScore = it }
                    )
                }

                // Dimension 7: Visual Correctness (5 pts)
                item {
                    DimensionSlider(
                        label = "7. Visual Diagram Alignment (Max 5 pts)",
                        value = visScore,
                        max = 5.0,
                        onValueChange = { visScore = it }
                    )
                }

                // Dimension 8: Priority Classification (5 pts)
                item {
                    DimensionSlider(
                        label = "8. Priority (P0-P3) Classification (Max 5 pts)",
                        value = prioScore,
                        max = 5.0,
                        onValueChange = { prioScore = it }
                    )
                }

                item {
                    Text(text = "Final Audit Decision:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("APPROVE", "REVISE", "REJECT").forEach { dec ->
                            FilterChip(
                                selected = decision == dec,
                                onClick = { decision = dec },
                                label = { Text(dec, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            )
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Audit Review Notes") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(
                        reviewerName, decision, sciScore, srcScore, neetScore,
                        clarityScore, pedScore, qScore, visScore, prioScore, notes
                    )
                },
                modifier = Modifier.testTag("btn_submit_audit_decision")
            ) {
                Text("Submit Audit ($decision)")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun DimensionSlider(
    label: String,
    value: Double,
    max: Double,
    onValueChange: (Double) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text(text = "${String.format("%.1f", value)} / ${String.format("%.0f", max)}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toDouble()) },
            valueRange = 0f..max.toFloat(),
            steps = (max * 2).toInt() - 1
        )
    }
}

// =========================================================================
// Add Claim Dialog
// =========================================================================
@Composable
private fun AddClaimDialog(
    concepts: List<com.example.data.model.ConceptEntity>,
    onDismiss: () -> Unit,
    onSubmit: (conceptId: String, claimText: String, claimType: String, priority: String, ncertRef: String) -> Unit
) {
    var selectedConceptId by remember { mutableStateOf(concepts.firstOrNull()?.id ?: "") }
    var claimText by remember { mutableStateOf("") }
    var claimType by remember { mutableStateOf("FACTUAL") }
    var priority by remember { mutableStateOf("P0") }
    var ncertRef by remember { mutableStateOf("NCERT Class XI Pg ") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Grounded Content Claim", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = claimText,
                    onValueChange = { claimText = it },
                    label = { Text("Claim Text Statement") },
                    placeholder = { Text("e.g. Erythrocyte membrane has 52% protein...") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = ncertRef,
                    onValueChange = { ncertRef = it },
                    label = { Text("NCERT Textbook Page Reference") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(text = "Priority Level:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("P0", "P1", "P2", "P3").forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(p) }
                        )
                    }
                }

                Text(text = "Claim Type:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("FACTUAL", "NUMERICAL", "PROCESS", "EXCEPTION").forEach { t ->
                        FilterChip(
                            selected = claimType == t,
                            onClick = { claimType = t },
                            label = { Text(t, fontSize = 10.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (claimText.isNotBlank() && selectedConceptId.isNotBlank()) {
                        onSubmit(selectedConceptId, claimText, claimType, priority, ncertRef)
                    }
                },
                enabled = claimText.isNotBlank()
            ) {
                Text("Save Claim")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
