package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import com.example.ui.theme.snappyClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MintStepViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    viewModel: MintStepViewModel,
    onOnboardingComplete: () -> Unit
) {
    var step by remember { mutableStateOf(1) }

    // Onboarding Form States
    var userType by remember { mutableStateOf("Both") } // "Individual", "Business", "Both"
    var country by remember { mutableStateOf("Harare, Zimbabwe") }
    var currency by remember { mutableStateOf("USD") }
    var industry by remember { mutableStateOf("Retail & E-commerce") }
    var businessSize by remember { mutableStateOf("SME") }
    var financialGoals by remember { mutableStateOf("Grow business profits, invest, manage taxes") }
    var investmentInterests by remember { mutableStateOf("Stocks & Index Funds") }
    var preferredLearningTopics by remember { mutableStateOf("Accounting") }
    var experienceLevel by remember { mutableStateOf("Beginner") }
    var preferredLanguage by remember { mutableStateOf("English") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "MintStep Setup",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Step Indicator Header
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Step $step of 3",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { step / 3f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Scrollable Central Content
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when (step) {
                        1 -> StepOneUserType(
                            selectedType = userType,
                            onTypeSelected = { userType = it }
                        )
                        2 -> StepTwoBusinessDetails(
                            country = country,
                            onCountryChange = { country = it },
                            currency = currency,
                            onCurrencyChange = { currency = it },
                            industry = industry,
                            onIndustryChange = { industry = it },
                            businessSize = businessSize,
                            onBusinessSizeChange = { businessSize = it },
                            userType = userType
                        )
                        3 -> StepThreePreferences(
                            goals = financialGoals,
                            onGoalsChange = { financialGoals = it },
                            investments = investmentInterests,
                            onInvestmentsChange = { investmentInterests = it },
                            topics = preferredLearningTopics,
                            onTopicsChange = { preferredLearningTopics = it },
                            experience = experienceLevel,
                            onExperienceChange = { experienceLevel = it }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Bottom Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (step > 1) {
                        OutlinedButton(
                            onClick = { step-- },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("back_button")
                        ) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "Back")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Back")
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                    }

                    Button(
                        onClick = {
                            if (step < 3) {
                                step++
                            } else {
                                // Finalize onboarding
                                viewModel.finishOnboarding(
                                    userType = userType,
                                    country = country,
                                    currency = currency,
                                    industry = industry,
                                    businessSize = businessSize,
                                    goals = financialGoals,
                                    investments = investmentInterests,
                                    topics = preferredLearningTopics,
                                    experience = experienceLevel,
                                    language = preferredLanguage
                                )
                                onOnboardingComplete()
                            }
                        },
                        modifier = Modifier
                            .weight(1.5f)
                            .testTag("next_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(if (step == 3) "Get Started" else "Continue")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            if (step == 3) Icons.Default.Check else Icons.Default.ChevronRight,
                            contentDescription = "Next"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StepOneUserType(
    selectedType: String,
    onTypeSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Tell us about yourself",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "We will customize your financial dashboards, educational feed, and AI insights.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))

        UserTypeCard(
            title = "Personal Mode Only",
            description = "Manage budgets, savings goals, young investing, and financial habits.",
            icon = Icons.Default.Person,
            isSelected = selectedType == "Individual",
            onClick = { onTypeSelected("Individual") },
            tag = "type_individual"
        )

        Spacer(modifier = Modifier.height(16.dp))

        UserTypeCard(
            title = "Business Mode Only",
            description = "Track double-entry bookkeeping, invoices, inventory forecasting, and business taxes.",
            icon = Icons.Default.Business,
            isSelected = selectedType == "Business",
            onClick = { onTypeSelected("Business") },
            tag = "type_business"
        )

        Spacer(modifier = Modifier.height(16.dp))

        UserTypeCard(
            title = "Both (Recommended)",
            description = "Seamlessly toggle between personal wealth growth and robust SME metrics.",
            icon = Icons.Default.BusinessCenter,
            isSelected = selectedType == "Both",
            onClick = { onTypeSelected("Both") },
            tag = "type_both"
        )
    }
}

@Composable
fun UserTypeCard(
    title: String,
    description: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .snappyClickable { onClick() }
            .testTag(tag),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun StepTwoBusinessDetails(
    country: String,
    onCountryChange: (String) -> Unit,
    currency: String,
    onCurrencyChange: (String) -> Unit,
    industry: String,
    onIndustryChange: (String) -> Unit,
    businessSize: String,
    onBusinessSizeChange: (String) -> Unit,
    userType: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Your Operating Profile",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "This allows us to pre-configure tax calculations, local currencies, and supply-chain metrics.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = country,
            onValueChange = onCountryChange,
            label = { Text("Country / City") },
            leadingIcon = { Icon(Icons.Default.Place, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_country"),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = currency,
            onValueChange = onCurrencyChange,
            label = { Text("Preferred Currency (e.g. USD, EUR, ZWG, ZAR)") },
            leadingIcon = { Icon(Icons.Default.MonetizationOn, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_currency"),
            shape = RoundedCornerShape(12.dp)
        )

        if (userType != "Individual") {
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = industry,
                onValueChange = onIndustryChange,
                label = { Text("Primary Industry") },
                leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_industry"),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Business Scale",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Sole Trader", "SME", "Startup", "Enterprise").forEach { size ->
                    val isSelected = businessSize == size
                    FilterChip(
                        selected = isSelected,
                        onClick = { onBusinessSizeChange(size) },
                        label = { Text(size) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun StepThreePreferences(
    goals: String,
    onGoalsChange: (String) -> Unit,
    investments: String,
    onInvestmentsChange: (String) -> Unit,
    topics: String,
    onTopicsChange: (String) -> Unit,
    experience: String,
    onExperienceChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Tailor Your Co-Pilot",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Tell the AI Assistant and Lesson Feed what areas you want to prioritize.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = goals,
            onValueChange = onGoalsChange,
            label = { Text("What are your primary financial goals?") },
            leadingIcon = { Icon(Icons.Default.Flag, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_goals"),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = investments,
            onValueChange = onInvestmentsChange,
            label = { Text("What investment topics interest you?") },
            leadingIcon = { Icon(Icons.Default.TrendingUp, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_investments"),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Prioritized Educational Track",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Accounting", "Taxes", "Investing", "Marketing").forEach { topic ->
                val isSelected = topics == topic
                FilterChip(
                    selected = isSelected,
                    onClick = { onTopicsChange(topic) },
                    label = { Text(topic) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Financial Experience",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Beginner", "Intermediate", "Advanced").forEach { exp ->
                val isSelected = experience == exp
                FilterChip(
                    selected = isSelected,
                    onClick = { onExperienceChange(exp) },
                    label = { Text(exp) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
