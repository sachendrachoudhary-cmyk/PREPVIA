package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.billing.BillingDeploymentStatus
import com.example.data.billing.StandardNeetProducts
import com.example.data.billing.SubscriptionAccountState
import com.example.data.billing.SubscriptionStatus
import com.example.data.entitlement.AccessType
import com.example.data.entitlement.UserEntitlement
import kotlinx.coroutines.launch

/**
 * PHASE 7F: Commercial Paywall & Subscription Management Screen.
 *
 * Provides a production-grade, Google Play Policy compliant paywall:
 * - Highlights NEET Pro subscriptions and one-time crash course.
 * - Displays active subscription state, grace period alerts, and expiration dates.
 * - Supports Google Play purchase launch, purchase restoration, and Play Store subscription management.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeetCommercialPaywallView(
    currentEntitlement: UserEntitlement?,
    subscriptionState: SubscriptionAccountState?,
    deploymentStatus: BillingDeploymentStatus = BillingDeploymentStatus.YELLOW_LOCALLY_PREPARED,
    onPurchaseClicked: (String) -> Unit = {},
    onRestoreClicked: () -> Unit = {},
    onManageSubscriptionsClicked: (String) -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var selectedProductId by remember { mutableStateOf(StandardNeetProducts.PRODUCT_ANNUAL_PRO) }
    var isProcessing by remember { mutableStateOf(false) }

    val isUserPaid = currentEntitlement?.accessType == AccessType.PAID || currentEntitlement?.accessType == AccessType.ADMIN

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isUserPaid) "Manage Subscription" else "Upgrade to NEET Pro",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("paywall_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Checking Google Play for past purchases...")
                            }
                            onRestoreClicked()
                        },
                        modifier = Modifier.testTag("restore_purchases_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Restore,
                            contentDescription = "Restore Purchases"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF1E3A8A), Color(0xFF3B82F6), Color(0xFF6366F1))
                        )
                    )
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "NEET Pro Star",
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "PREPVIA PRO",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Master Every High-Yield Concept",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Grace Period / Account Hold Warning Banner
            if (subscriptionState != null && subscriptionState.status != SubscriptionStatus.ACTIVE) {
                val bannerColor = if (subscriptionState.status == SubscriptionStatus.IN_GRACE_PERIOD) {
                    Color(0xFFFFF3CD)
                } else {
                    Color(0xFFF8D7DA)
                }
                val textColor = if (subscriptionState.status == SubscriptionStatus.IN_GRACE_PERIOD) {
                    Color(0xFF856404)
                } else {
                    Color(0xFF721C24)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("subscription_warning_banner"),
                    colors = CardDefaults.cardColors(containerColor = bannerColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Warning",
                            tint = textColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = subscriptionState.status.displayName,
                                fontWeight = FontWeight.Bold,
                                color = textColor,
                                fontSize = 14.sp
                            )
                            val message = if (subscriptionState.status == SubscriptionStatus.IN_GRACE_PERIOD) {
                                "Renewal payment failed. Update payment method in Google Play to keep access."
                            } else {
                                "Access paused due to payment issue. Update payment method in Google Play."
                            }
                            Text(
                                text = message,
                                color = textColor,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Deployment Status Notice (YELLOW_LOCALLY_PREPARED)
            Surface(
                color = Color(0xFFF3F4F6),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("deployment_status_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEAB308))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Deployment: Locally Prepared (Sandbox Test Mode)",
                        fontSize = 11.sp,
                        color = Color(0xFF4B5563),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Plan Selection Cards
            Text(
                text = "Choose Your Preparation Plan",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            // 1. Annual Pro Card (Best Value)
            PlanOptionCard(
                title = "NEET AI Annual Pro",
                price = "₹3,999",
                period = "/ year",
                badge = "BEST VALUE • 33% OFF",
                badgeColor = Color(0xFF10B981),
                description = "Full 365-day access to all Physics, Chemistry & Biology AI tutoring",
                isSelected = selectedProductId == StandardNeetProducts.PRODUCT_ANNUAL_PRO,
                testTag = "plan_annual_pro",
                onClick = { selectedProductId = StandardNeetProducts.PRODUCT_ANNUAL_PRO }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Monthly Pro Card
            PlanOptionCard(
                title = "NEET AI Monthly Pro",
                price = "₹499",
                period = "/ month",
                badge = null,
                badgeColor = Color.Transparent,
                description = "Flexible monthly subscription. Cancel anytime in Google Play.",
                isSelected = selectedProductId == StandardNeetProducts.PRODUCT_MONTHLY_PRO,
                testTag = "plan_monthly_pro",
                onClick = { selectedProductId = StandardNeetProducts.PRODUCT_MONTHLY_PRO }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 3. Crash Course Card
            PlanOptionCard(
                title = "NEET 2026 Crash Course",
                price = "₹1,499",
                period = " one-time",
                badge = "6 MONTH ACCESS",
                badgeColor = Color(0xFF6366F1),
                description = "One-time payment • Valid for 6 Months (180 days access through NEET 2026 Exam)",
                isSelected = selectedProductId == StandardNeetProducts.PRODUCT_CRASH_COURSE,
                testTag = "plan_crash_course",
                onClick = { selectedProductId = StandardNeetProducts.PRODUCT_CRASH_COURSE }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // What's Included Feature List
            Text(
                text = "Pro Features Included",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))

            FeatureBullet(text = "Unlimited AI Teacher Socratic Voice Dialogues")
            FeatureBullet(text = "Personalized 3-Question Diagnostic Assessment Engine")
            FeatureBullet(text = "Automated Mistake Book & Spaced Repetition Recovery")
            FeatureBullet(text = "Sunday Mock Exam AI Analytics & All-India Rank Predictor")
            FeatureBullet(text = "Complete NCERT Botanical & Zoological Video Explanations")

            Spacer(modifier = Modifier.height(28.dp))

            // Primary Action Button
            Button(
                onClick = {
                    isProcessing = true
                    onPurchaseClicked(selectedProductId)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("upgrade_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Continue with Google Play",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Manage Subscriptions in Play Store
            if (isUserPaid) {
                OutlinedButton(
                    onClick = {
                        onManageSubscriptionsClicked(selectedProductId)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("manage_subscription_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Manage Subscription in Play Store")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Legal & Play Policy Disclaimers
            Text(
                text = "Payment will be charged to your Google Play account upon confirmation. " +
                        "Subscriptions automatically renew unless canceled in Google Play Store " +
                        "at least 24 hours before the current period ends. You can manage or cancel your " +
                        "subscription anytime in Google Play > Payments & Subscriptions.",
                fontSize = 11.sp,
                color = Color(0xFF6B7280),
                textAlign = TextAlign.Center,
                lineHeight = 15.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun PlanOptionCard(
    title: String,
    price: String,
    period: String,
    badge: String?,
    badgeColor: Color,
    description: String,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFEFF6FF) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) Color(0xFF2563EB) else Color(0xFFE5E7EB)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (badge != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = badgeColor.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = badge,
                                    color = badgeColor,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = description,
                        fontSize = 12.sp,
                        color = Color(0xFF6B7280),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = price,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = Color(0xFF1E3A8A)
                    )
                    Text(
                        text = period,
                        fontSize = 12.sp,
                        color = Color(0xFF6B7280),
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureBullet(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = Color(0xFF10B981),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
