package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import com.example.ui.theme.snappyClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FinancialTransaction
import com.example.data.InventoryItem
import com.example.data.ShortVideo
import com.example.data.UserSettings
import com.example.ui.MintStepViewModel
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MintStepViewModel,
    onNavigateTo: (String) -> Unit,
    onPlayVideo: (ShortVideo) -> Unit
) {
    val settings by viewModel.userSettings.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val inventory by viewModel.inventory.collectAsState()
    val videos by viewModel.videos.collectAsState()

    val currency = settings?.currency ?: "USD"
    val businessName = if (settings?.industry.isNullOrEmpty()) "BOX Technologies" else "${settings?.industry?.split(" ")?.firstOrNull() ?: "BOX"} Technologies"

    // Filter transactions based on selected mode
    val currentMode = viewModel.selectedDashboardMode
    val filteredTransactions = transactions.filter { it.mode == currentMode }

    // Computations
    val totalIncome = filteredTransactions.filter { it.isIncome }.sumOf { it.amount }
    val totalExpense = filteredTransactions.filter { !it.isIncome }.sumOf { it.amount }
    val netBalance = totalIncome - totalExpense

    val inventoryValue = inventory.sumOf { it.quantity * it.unitPrice }
    val lowStockAlerts = inventory.count { it.quantity <= it.lowStockThreshold }

    // Simple Tax Estimation (15% VAT / Corporate rate mock)
    val estimatedTax = if (currentMode == "Business") (totalIncome - totalExpense).coerceAtLeast(0.0) * 0.15 else 0.0

    // Health Score calculation (dynamic based on balance ratio)
    val healthScore = remember(totalIncome, totalExpense) {
        if (totalIncome == 0.0) 65 else {
            val ratio = (totalIncome - totalExpense) / totalIncome
            when {
                ratio >= 0.5 -> 92
                ratio >= 0.2 -> 81
                ratio >= 0.0 -> 72
                else -> 48
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background)
    ) {
        // --- Premium Header ---
        DashboardHeader(
            settings = settings,
            businessName = businessName,
            currentMode = currentMode,
            onToggleMode = { viewModel.toggleDashboardMode() },
            onNavigateTo = onNavigateTo
        )

        // --- Core Stats Showcase ---
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (currentMode == "Business") "Business Health Score" else "Personal Health Score",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$healthScore",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "/100",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.6f),
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.5f), CircleShape)
                                .padding(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (netBalance >= 0) "+4% from last week" else "-2% from last week",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 10.sp
                            )
                        }
                    }

                    // Circular Health Score Gauge
                    HealthScoreBadge(score = healthScore, mode = currentMode)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Income / Expenses Breakdown Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MiniStatCard(
                        title = "Monthly Income",
                        amount = totalIncome,
                        currency = currency,
                        isPositive = true,
                        icon = Icons.Default.ArrowUpward,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatCard(
                        title = "Monthly Expenses",
                        amount = totalExpense,
                        currency = currency,
                        isPositive = false,
                        icon = Icons.Default.ArrowDownward,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // --- Business Mode Details ---
        if (currentMode == "Business") {
            BusinessSpecificMetrics(
                inventoryValue = inventoryValue,
                lowStockCount = lowStockAlerts,
                estimatedTax = estimatedTax,
                currency = currency,
                onNavigateTo = onNavigateTo
            )
        } else {
            // --- Personal Mode Details ---
            PersonalSpecificMetrics(
                settings = settings,
                currency = currency
            )
        }

        // --- Quick Actions ---
        QuickActionsBar(onNavigateTo = onNavigateTo, currentMode = currentMode)

        // --- AI Daily Insight Card ---
        AiDailyInsightCard(
            currentMode = currentMode,
            netBalance = netBalance,
            lowStockCount = lowStockAlerts,
            onAskAi = { onNavigateTo("ai") }
        )

        // --- Recommended TikTok Lessons ---
        RecommendedVideosSection(
            videos = videos,
            onPlayVideo = onPlayVideo,
            onSeeAll = { onNavigateTo("videos") }
        )

        // --- Recent Transaction Log Preview ---
        RecentTransactionsSection(
            transactions = filteredTransactions.take(4),
            currency = currency,
            onSeeAll = { onNavigateTo("accounting") }
        )

        Spacer(modifier = Modifier.height(48.dp))
    }
}

@Composable
fun DashboardHeader(
    settings: UserSettings?,
    businessName: String,
    currentMode: String,
    onToggleMode: () -> Unit,
    onNavigateTo: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(MaterialTheme.colorScheme.primary, shape = CircleShape)
                    .snappyClickable { onNavigateTo("gamification") },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "L${settings?.level ?: 1}",
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 14.sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = if (currentMode == "Business") "Business Mode" else "Personal Mode",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (currentMode == "Business") businessName else "Hello, ${settings?.preferredLearningTopics?.split(",")?.firstOrNull() ?: "Member"}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Mode Switcher + Notifications
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Mode Switch Toggle Card
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .snappyClickable { onToggleMode() }
                    .testTag("mode_switch"),
                color = MaterialTheme.colorScheme.primaryContainer,
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (currentMode == "Business") Icons.Default.Business else Icons.Default.Person,
                        contentDescription = "Switch Mode",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Switch",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            IconButton(onClick = { onNavigateTo("ai") }) {
                Icon(Icons.Default.Psychology, contentDescription = "AI Co-pilot", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun HealthScoreBadge(score: Int, mode: String) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.outlineVariant
    val textColor = MaterialTheme.colorScheme.onBackground
    Box(
        modifier = Modifier
            .size(76.dp),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 6.dp.toPx()
            // Track
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = strokeWidth,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )
            // Progress
            val sweepAngle = (score / 100f) * 360f
            drawArc(
                color = primaryColor,
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = strokeWidth,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$score",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = primaryColor
            )
            Text(
                text = if (mode == "Business") "SME Score" else "Health",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 7.sp,
                fontWeight = FontWeight.Bold,
                color = textColor.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun MiniStatCard(
    title: String,
    amount: Double,
    currency: String,
    isPositive: Boolean,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isPositive) MaterialTheme.colorScheme.primary else Color(0xFFEF4444),
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = formatMoney(amount, currency),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { if (isPositive) 0.78f else 0.45f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape),
                color = if (isPositive) MaterialTheme.colorScheme.primary else Color(0xFFEF4444),
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
        }
    }
}

@Composable
fun BusinessSpecificMetrics(
    inventoryValue: Double,
    lowStockCount: Int,
    estimatedTax: Double,
    currency: String,
    onNavigateTo: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Inventory Card
        Card(
            modifier = Modifier
                .weight(1f)
                .snappyClickable { onNavigateTo("inventory") },
            colors = CardDefaults.cardColors(
                containerColor = if (lowStockCount > 0) Color(0xFFFFF7ED) else Color.White
            ),
            border = BorderStroke(
                width = 1.dp,
                color = if (lowStockCount > 0) Color(0xFFFFCBB2) else MaterialTheme.colorScheme.outline
            ),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Inventory Value",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (lowStockCount > 0) Color(0xFFC2410C) else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatMoney(inventoryValue, currency),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (lowStockCount > 0) Color(0xFFC2410C) else MaterialTheme.colorScheme.onSurface
                )
                if (lowStockCount > 0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "🚨 $lowStockCount low items",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFEA580C)
                    )
                } else {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Stock is healthy",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Tax Estimate Card
        Card(
            modifier = Modifier
                .weight(1f)
                .snappyClickable { onNavigateTo("accounting") },
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Estimated Tax Provision",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatMoney(estimatedTax, currency),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Based on VAT (15%)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun PersonalSpecificMetrics(
    settings: UserSettings?,
    currency: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Target Savings Goal Tracker",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = settings?.financialGoals ?: "Build an emergency fund",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Level Progress: ${settings?.xp ?: 0}/200 XP",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { ((settings?.xp ?: 0) % 100) / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}

@Composable
fun QuickActionsBar(onNavigateTo: (String) -> Unit, currentMode: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            "QUICK ACTIONS",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionButton(
                icon = Icons.Default.AddCard,
                label = "Record Transaction",
                onClick = { onNavigateTo("accounting") },
                modifier = Modifier.weight(1f)
            )
            if (currentMode == "Business") {
                QuickActionButton(
                    icon = Icons.Default.Inventory2,
                    label = "Manage Stock",
                    onClick = { onNavigateTo("inventory") },
                    modifier = Modifier.weight(1f)
                )
            } else {
                QuickActionButton(
                    icon = Icons.Default.EmojiEvents,
                    label = "Streaks & Level",
                    onClick = { onNavigateTo("gamification") },
                    modifier = Modifier.weight(1f)
                )
            }
            QuickActionButton(
                icon = Icons.Default.Psychology,
                label = "Ask Co-pilot",
                onClick = { onNavigateTo("ai") },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun QuickActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .snappyClickable { onClick() },
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AiDailyInsightCard(
    currentMode: String,
    netBalance: Double,
    lowStockCount: Int,
    onAskAi: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1A1C18) // High contrast dark theme banner
        ),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, Color(0xFF2E312B))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(MaterialTheme.colorScheme.primary, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (currentMode == "Business") "AI BUSINESS INSIGHT" else "AI PERSONAL INSIGHT",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF9AD667), // Vibrant light green for deep contrast
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                val insight = if (currentMode == "Business") {
                    if (lowStockCount > 0) {
                        "Your coffee beans inventory is running low. Based on sales, restock with 12 bags to prevent a weekend deficit."
                    } else if (netBalance > 500) {
                        "Sales are up 14% this week. This is an opportune time to reinvest 200 USD in marketing to double your lead flow."
                    } else {
                        "Good steady cash flow! Let's review upcoming tax provisions or build local business strategies."
                    }
                } else {
                    if (netBalance < 100) {
                        "You spent more on Groceries than normal this week. Reallocate 30 USD from your dining budget to balance."
                    } else {
                        "You've saved 15% of your income this month. Put this extra surplus towards index funds to level up!"
                    }
                }
                Text(
                    text = insight,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFE1E3DA), // Soft contrast white-charcoal
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Tap to chat with AI Assistant ➔",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9AD667),
                    modifier = Modifier.snappyClickable { onAskAi() }
                )
            }
        }
    }
}

@Composable
fun RecommendedVideosSection(
    videos: List<ShortVideo>,
    onPlayVideo: (ShortVideo) -> Unit,
    onSeeAll: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "FOR YOU LESSONS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "See All",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.snappyClickable { onSeeAll() }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(videos) { video ->
                VideoThumbnailCard(video = video, onPlayVideo = onPlayVideo)
            }
        }
    }
}

@Composable
fun VideoThumbnailCard(
    video: ShortVideo,
    onPlayVideo: (ShortVideo) -> Unit
) {
    Surface(
        modifier = Modifier
            .width(180.dp)
            .height(110.dp)
            .clip(RoundedCornerShape(16.dp))
            .snappyClickable { onPlayVideo(video) },
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Simulated thumbnail background with solid colors & text overlays since actual image generation is mocked
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
                            )
                        )
                    )
            )

            // Content Description & Category Badge
            Box(
                modifier = Modifier
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .align(Alignment.TopStart)
            ) {
                Text(
                    text = video.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.sp
                )
            }

            // Duration Badge
            Box(
                modifier = Modifier
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .align(Alignment.BottomEnd)
            ) {
                Text(
                    text = video.duration,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontSize = 8.sp
                )
            }

            // Play Icon overlay
            Icon(
                imageVector = Icons.Default.PlayCircle,
                contentDescription = "Play Lesson",
                tint = Color.White,
                modifier = Modifier
                    .size(28.dp)
                    .align(Alignment.Center)
            )

            // Video Title
            Text(
                text = video.title,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .fillMaxWidth(0.7f)
            )
        }
    }
}

@Composable
fun RecentTransactionsSection(
    transactions: List<FinancialTransaction>,
    currency: String,
    onSeeAll: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "RECENT LEDGER TRANSACTIONS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "See All",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.snappyClickable { onSeeAll() }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No transactions recorded yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column {
                    transactions.forEachIndexed { index, tx ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            if (tx.isIncome) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color(0xFFFFEBEE),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (tx.isIncome) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                        contentDescription = null,
                                        tint = if (tx.isIncome) MaterialTheme.colorScheme.primary else Color(0xFFD32F2F),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = tx.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = tx.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Text(
                                text = "${if (tx.isIncome) "+" else "-"}${formatMoney(tx.amount, currency)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (tx.isIncome) MaterialTheme.colorScheme.primary else Color(0xFFD32F2F)
                            )
                        }

                        if (index < transactions.size - 1) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

fun formatMoney(amount: Double, currency: String): String {
    val format = NumberFormat.getCurrencyInstance(Locale.US)
    format.currency = Currency.getInstance("USD") // Use USD symbol for neat formatting or replace manually
    val formatted = format.format(amount)
    return formatted.replace("$", "$currency ")
}
