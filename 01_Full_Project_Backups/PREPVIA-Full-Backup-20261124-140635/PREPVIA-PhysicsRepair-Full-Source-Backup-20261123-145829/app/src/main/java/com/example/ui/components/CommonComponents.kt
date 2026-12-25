package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.ui.platform.testTag
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import com.example.ui.theme.MasteryHigh
import com.example.ui.theme.MasteryLow
import com.example.ui.theme.MasteryMed
import com.example.ui.theme.StatusAiReviewed
import com.example.ui.theme.StatusAiReviewedBg
import com.example.ui.theme.StatusApproved
import com.example.ui.theme.StatusApprovedBg
import com.example.ui.theme.StatusDraft
import com.example.ui.theme.StatusDraftBg
import com.example.ui.theme.StatusPublished
import com.example.ui.theme.StatusPublishedBg
import com.example.ui.viewmodel.AppRole
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val (bgColor, textColor, label, icon) = when (status.lowercase()) {
        "published" -> Quadruple(StatusPublishedBg, StatusPublished, "PUBLISHED", Icons.Default.Public)
        "approved" -> Quadruple(StatusApprovedBg, StatusApproved, "APPROVED", Icons.Default.Verified)
        "ai_reviewed" -> Quadruple(StatusAiReviewedBg, StatusAiReviewed, "AI REVIEWED", Icons.Default.AutoAwesome)
        "verified" -> Quadruple(StatusApprovedBg, StatusApproved, "VERIFIED", Icons.Default.CheckCircle)
        "rejected" -> Quadruple(Color(0xFFF8D7DA), Color(0xFF721C24), "REJECTED", Icons.Default.Pending)
        else -> Quadruple(StatusDraftBg, StatusDraft, "DRAFT", Icons.Default.EditNote)
    }

    Surface(
        modifier = modifier.testTag("status_badge_$status"),
        shape = RoundedCornerShape(12.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = textColor,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun MasteryBadge(masteryScore: Int, revisionDueAt: Long = 0L, modifier: Modifier = Modifier) {
    val (color, label) = when {
        masteryScore >= 80 -> Pair(MasteryHigh, "Mastered ($masteryScore%)")
        masteryScore >= 50 -> Pair(MasteryMed, "Proficient ($masteryScore%)")
        masteryScore > 0 -> Pair(MasteryLow, "Developing ($masteryScore%)")
        else -> Pair(Color.Gray, "Unassessed")
    }

    val now = System.currentTimeMillis()
    val isDue = revisionDueAt > 0 && revisionDueAt <= now
    val dueText = when {
        revisionDueAt == 0L -> ""
        isDue -> " â€¢ Revision Due Today!"
        else -> {
            val days = ((revisionDueAt - now) / 86400000L).coerceAtLeast(1)
            " â€¢ Revise in ${days}d"
        }
    }

    Surface(
        modifier = modifier.testTag("mastery_badge"),
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.15f),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$label$dueText",
                color = color,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun TopRoleNavigationBar(
    currentRole: AppRole,
    onRoleSelected: (AppRole) -> Unit,
    authState: com.example.data.auth.AuthenticationState = com.example.data.auth.AuthenticationState.SignedOut,
    onAccountClicked: () -> Unit = {},
    modifier: Modifier = Modifier,
    isDebugEnabled: Boolean = com.example.BuildConfig.DEBUG
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Prepvia",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "NEET & JEE â€¢ Unified Preparation Platform",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }

                // Phase 7A: Account / Identity Button
                val isAuth = authState is com.example.data.auth.AuthenticationState.Authenticated
                val isOfflineAuth = authState is com.example.data.auth.AuthenticationState.AuthenticatedOffline
                Surface(
                    onClick = onAccountClicked,
                    shape = RoundedCornerShape(20.dp),
                    color = if (isAuth) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.testTag("auth_account_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isAuth || isOfflineAuth) Icons.Default.AccountCircle else Icons.Default.Person,
                            contentDescription = "Account Settings",
                            tint = if (isAuth) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when (authState) {
                                is com.example.data.auth.AuthenticationState.Authenticated -> authState.identity.displayName?.take(12) ?: "Student"
                                is com.example.data.auth.AuthenticationState.AuthenticatedOffline -> "Offline"
                                else -> "Guest"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isAuth) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Role Navigation Tabs: Student-only in release; admin tools gated behind isDebugEnabled
            val roles = buildList {
                add(Triple(AppRole.LEARNER_PORTAL, "Learner Portal", Icons.Default.School))
                add(Triple(AppRole.ADAPTIVE_ENGINE, "Adaptive AI", Icons.Default.AutoAwesome))
                add(Triple(AppRole.AI_TEACHER, "AI Teacher", Icons.Default.EditNote))
                if (isDebugEnabled) {
                    add(Triple(AppRole.ADMIN_CMS, "Content Studio", Icons.Default.AdminPanelSettings))
                    add(Triple(AppRole.QUALITY_INTELLIGENCE, "Quality Intelligence", Icons.Default.Verified))
                    add(Triple(AppRole.AI_ANALYTICS, "Usage & Cost", Icons.Default.Analytics))
                }
            }

            val selectedIndex = roles.indexOfFirst { it.first == currentRole }.coerceAtLeast(0)

            ScrollableTabRow(
                selectedTabIndex = selectedIndex,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                edgePadding = 8.dp,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            ) {
                roles.forEachIndexed { index, (role, title, icon) ->
                    Tab(
                        selected = currentRole == role,
                        onClick = { onRoleSelected(role) },
                        modifier = Modifier.testTag("tab_${role.name.lowercase()}"),
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = title,
                                    fontWeight = if (currentRole == role) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

