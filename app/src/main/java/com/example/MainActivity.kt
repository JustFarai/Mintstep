package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ShortVideo
import com.example.ui.MintStepViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PremiumMotion

class MainActivity : ComponentActivity() {
    private val viewModel: MintStepViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val settingsState by viewModel.userSettings.collectAsStateWithLifecycle()
                var currentTab by remember { mutableStateOf("home") }
                var activeVideo by remember { mutableStateOf<ShortVideo?>(null) }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val settings = settingsState
                    if (settings == null) {
                        // Loading initial settings state
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else if (!settings.isSetupComplete) {
                        // Gather operating profile details on first run
                        OnboardingScreen(
                            viewModel = viewModel,
                            onOnboardingComplete = {
                                // Transition to main app
                            }
                        )
                    } else {
                        // Render full application with premium Bottom Nav Bar
                        Scaffold(
                            bottomBar = {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.testTag("bottom_nav_bar")
                                ) {
                                    NavigationBarItem(
                                        selected = currentTab == "home",
                                        onClick = { currentTab = "home" },
                                        icon = { Icon(Icons.Default.Dashboard, contentDescription = "Home") },
                                        label = { Text("Home") },
                                        modifier = Modifier.testTag("nav_home")
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == "accounting",
                                        onClick = { currentTab = "accounting" },
                                        icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Ledger") },
                                        label = { Text("Ledger") },
                                        modifier = Modifier.testTag("nav_accounting")
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == "inventory",
                                        onClick = { currentTab = "inventory" },
                                        icon = { Icon(Icons.Default.Inventory, contentDescription = "Stock") },
                                        label = { Text("Stock") },
                                        modifier = Modifier.testTag("nav_inventory")
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == "videos",
                                        onClick = { currentTab = "videos" },
                                        icon = { Icon(Icons.Default.PlayCircle, contentDescription = "Lessons") },
                                        label = { Text("Lessons") },
                                        modifier = Modifier.testTag("nav_lessons")
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == "community",
                                        onClick = { currentTab = "community" },
                                        icon = { Icon(Icons.Default.People, contentDescription = "Community") },
                                        label = { Text("Forum") },
                                        modifier = Modifier.testTag("nav_community")
                                    )
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                AnimatedContent(
                                    targetState = currentTab,
                                    transitionSpec = {
                                        fadeIn(animationSpec = PremiumMotion.snappyTween(180)) +
                                                slideInHorizontally(
                                                    initialOffsetX = { 40 },
                                                    animationSpec = PremiumMotion.snappyTween()
                                                ) togetherWith
                                                fadeOut(animationSpec = PremiumMotion.snappyTween(140)) +
                                                slideOutHorizontally(
                                                    targetOffsetX = { -40 },
                                                    animationSpec = PremiumMotion.snappyTween()
                                                )
                                    },
                                    label = "page_transition"
                                ) { targetTab ->
                                    when (targetTab) {
                                        "home" -> DashboardScreen(
                                            viewModel = viewModel,
                                            onNavigateTo = { target ->
                                                if (target == "gamification") {
                                                    currentTab = "gamification"
                                                } else {
                                                    currentTab = target
                                                }
                                            },
                                            onPlayVideo = { video ->
                                                activeVideo = video
                                            }
                                        )
                                        "accounting" -> AccountingScreen(viewModel = viewModel)
                                        "inventory" -> InventoryScreen(viewModel = viewModel)
                                        "videos" -> VideoScreen(
                                            viewModel = viewModel,
                                            activeVideo = activeVideo,
                                            onCloseActiveVideo = { activeVideo = null }
                                        )
                                        "community" -> CommunityScreen(viewModel = viewModel)
                                        "gamification" -> GamificationScreen(viewModel = viewModel)
                                        "ai" -> AiScreen(viewModel = viewModel)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
