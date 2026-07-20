package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserSettings
import com.example.ui.MintStepViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamificationScreen(viewModel: MintStepViewModel) {
    val settings by viewModel.userSettings.collectAsState()

    val level = settings?.level ?: 1
    val xp = settings?.xp ?: 0
    val streak = settings?.streakDays ?: 0
    val nextLevelXp = level * 100

    // Challenges list
    val challenges = listOf(
        ChallengeItem("Watch a Short Financial Lesson", "Complete a video in the For You feed", 30, true),
        ChallengeItem("Enter Bookkeeping Transactions", "Record a transaction in the general ledger", 10, true),
        ChallengeItem("Inquire with AI Co-pilot", "Ask a question about sales forecasting or tax write-offs", 15, false)
    )

    // Badges list
    val badges = listOf(
        BadgeItem("Mint Pioneer", "Completed onboarding profile", Icons.Default.Launch, true),
        BadgeItem("Master Bookkeeper", "Recorded first 5 ledger transactions", Icons.Default.ReceiptLong, true),
        BadgeItem("AI Visionary", "Queried AI Co-pilot for analytics", Icons.Default.AutoAwesome, true),
        BadgeItem("Logistics Guru", "Maintained inventory stock records", Icons.Default.Inventory2, false),
        BadgeItem("Community Voice", "Replied on a community thread", Icons.Default.QuestionAnswer, false)
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Daily Growth Streaks", fontWeight = FontWeight.Black) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Level & XP Hero Panel
            XpHeroCard(level = level, xp = xp, nextLevelXp = nextLevelXp, streak = streak)

            // Badges Section
            Text(
                "ACHIEVEMENT BADGES",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(badges) { badge ->
                    BadgeCard(badge = badge)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Daily Quests Section
            Text(
                "DAILY FINANCIAL CHALLENGES",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    challenges.forEach { quest ->
                        QuestRow(quest = quest)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Global Leaderboard
            Text(
                "GLOBAL MINTSTEP LEADERBOARD",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 48.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    LeaderboardRow(rank = 1, name = "Kudakwashe M.", xp = 1450, isUser = false)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(vertical = 8.dp))
                    LeaderboardRow(rank = 2, name = "Ruva Crafts (Harare)", xp = 1200, isUser = false)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(vertical = 8.dp))
                    LeaderboardRow(rank = 3, name = "Sipho CPA", xp = 980, isUser = false)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(vertical = 8.dp))
                    LeaderboardRow(rank = 4, name = "You (SME Partner)", xp = level * 100 + xp, isUser = true)
                }
            }
        }
    }
}

@Composable
fun XpHeroCard(
    level: Int,
    xp: Int,
    nextLevelXp: Int,
    streak: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                        )
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "LEVEL $level",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = "Financial Strategist",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = Color.Yellow)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$streak Days",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Experience Progress: $xp / $nextLevelXp XP",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { xp.toFloat() / nextLevelXp },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.3f)
                )
            }
        }
    }
}

data class ChallengeItem(val title: String, val desc: String, val xp: Int, val completed: Boolean)
data class BadgeItem(val title: String, val desc: String, val icon: ImageVector, val unlocked: Boolean)

@Composable
fun BadgeCard(badge: BadgeItem) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (badge.unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        if (badge.unlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.LightGray.copy(alpha = 0.3f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = badge.icon,
                    contentDescription = null,
                    tint = if (badge.unlocked) MaterialTheme.colorScheme.primary else Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        badge.title,
                        fontWeight = FontWeight.Bold,
                        color = if (badge.unlocked) MaterialTheme.colorScheme.onSurface else Color.Gray
                    )
                    if (badge.unlocked) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Default.CheckCircle, contentDescription = "Unlocked", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(12.dp))
                    }
                }
                Text(badge.desc, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }
    }
}

@Composable
fun QuestRow(quest: ChallengeItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(quest.title, fontWeight = FontWeight.Bold)
            Text(quest.desc, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }

        Box(
            modifier = Modifier
                .background(
                    if (quest.completed) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.LightGray.copy(alpha = 0.2f),
                    RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (quest.completed) Icons.Default.Check else Icons.Default.Star,
                    contentDescription = null,
                    tint = if (quest.completed) MaterialTheme.colorScheme.primary else Color.Gray,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (quest.completed) "Done" else "+${quest.xp} XP",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (quest.completed) MaterialTheme.colorScheme.primary else Color.DarkGray
                )
            }
        }
    }
}

@Composable
fun LeaderboardRow(rank: Int, name: String, xp: Int, isUser: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Color.Transparent,
                RoundedCornerShape(8.dp)
            )
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(
                        when (rank) {
                            1 -> Color(0xFFFFD700) // Gold
                            2 -> Color(0xFFC0C0C0) // Silver
                            3 -> Color(0xFFCD7F32) // Bronze
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$rank",
                    fontWeight = FontWeight.Bold,
                    color = if (rank <= 3) Color.White else MaterialTheme.colorScheme.onSurface,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = name,
                fontWeight = if (isUser) FontWeight.ExtraBold else FontWeight.Bold,
                color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }

        Text(
            text = "$xp XP",
            fontWeight = FontWeight.Black,
            color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}
