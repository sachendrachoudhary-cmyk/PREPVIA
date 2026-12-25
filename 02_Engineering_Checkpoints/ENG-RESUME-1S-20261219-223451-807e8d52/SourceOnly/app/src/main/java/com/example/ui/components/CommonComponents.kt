package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.ui.platform.testTag
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.auth.AuthenticationState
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
    isDebugEnabled: Boolean = com.example.BuildConfig.DEBUG,
    showAdaptiveEngine: Boolean = true,
    accountName: String? = null,
    onSignOut: () -> Unit = {}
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
                PrepviaWordmark()
                val identity = when (authState) {
                    is AuthenticationState.Authenticated -> authState.identity
                    is AuthenticationState.AuthenticatedOffline -> authState.identity
                    else -> null
                }
                if (identity != null) {
                    AccountHeaderMenu(
                        name = accountName?.takeIf { it.isNotBlank() } ?: identity.displayName,
                        onProfile = onAccountClicked,
                        onSignOut = onSignOut
                    )
                } else {
                    IconButton(onClick = onAccountClicked, modifier = Modifier.testTag("auth_account_button")) {
                        Icon(Icons.Default.Person, contentDescription = "Account settings")
                    }
                }
            }

            // Role Navigation Tabs: Student-only in release; admin tools gated behind isDebugEnabled
            val roles = buildList {
                add(Triple(AppRole.LEARNER_PORTAL, "Learner Portal", Icons.Default.School))
                if (showAdaptiveEngine) add(Triple(AppRole.ADAPTIVE_ENGINE, "Adaptive AI", Icons.Default.AutoAwesome))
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

@Composable
internal fun AccountHeaderMenu(name: String?, onProfile: () -> Unit, onSignOut: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val initialLetters = name.orEmpty().trim().split(Regex("\\s+"))
        .filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase(Locale.ROOT) }.take(2)
    Box {
        IconButton(
            onClick = { expanded = true },
            modifier = Modifier.testTag("auth_account_button").semantics {
                contentDescription = "Account menu"
            }
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF0F1B3D),
                contentColor = Color.White
            ) {
                Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                    if (initialLetters.isEmpty()) Icon(Icons.Default.Person, contentDescription = null)
                    else Text(initialLetters, maxLines = 1, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            Text("Your account", modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                style = MaterialTheme.typography.titleSmall)
            DropdownMenuItem(text = { Text("Profile") }, onClick = {
                expanded = false
                onProfile()
            })
            DropdownMenuItem(text = { Text("Sign out") }, onClick = {
                expanded = false
                onSignOut()
            })
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
