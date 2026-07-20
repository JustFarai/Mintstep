package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface AiState {
    object Idle : AiState
    object Loading : AiState
    data class Success(val response: String) : AiState
    data class Error(val message: String) : AiState
}

class MintStepViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = MintStepRepository(database)

    // --- Core States ---
    val userSettings: StateFlow<UserSettings?> = repository.userSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val transactions: StateFlow<List<FinancialTransaction>> = repository.allTransactionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inventory: StateFlow<List<InventoryItem>> = repository.allInventoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val videos: StateFlow<List<ShortVideo>> = repository.allVideosFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val communityPosts: StateFlow<List<CommunityPost>> = repository.allCommunityPostsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Navigation & UI Filter States ---
    var selectedDashboardMode by mutableStateOf("Business") // "Personal" or "Business"
    var selectedVideoCategory by mutableStateOf("All")
    var selectedCommunityName by mutableStateOf("All")
    var activeCommentsPostId by mutableStateOf<Int?>(null)

    // Observe comments for the active detailed post
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeComments: StateFlow<List<CommunityComment>> = snapshotFlow { activeCommentsPostId }
        .flatMapLatest { postId ->
            if (postId != null) repository.getCommentsForPost(postId) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- AI Assistant States ---
    var aiState by mutableStateOf<AiState>(AiState.Idle)
        private set

    init {
        viewModelScope.launch {
            // Trigger pre-population
            repository.prepopulateDefaultData()
            
            // Adjust dashboard mode to match onboarding if settings exist
            userSettings.collectLatest { settings ->
                if (settings != null) {
                    if (settings.userType == "Individual") {
                        selectedDashboardMode = "Personal"
                    } else if (settings.userType == "Business") {
                        selectedDashboardMode = "Business"
                    }
                }
            }
        }
    }

    // --- User Profile & Onboarding ---
    fun finishOnboarding(
        userType: String,
        country: String,
        currency: String,
        industry: String,
        businessSize: String,
        goals: String,
        investments: String,
        topics: String,
        experience: String,
        language: String
    ) {
        viewModelScope.launch {
            val currentSettings = userSettings.value ?: UserSettings()
            val updated = currentSettings.copy(
                isSetupComplete = true,
                userType = userType,
                country = country,
                currency = currency,
                industry = industry,
                businessSize = businessSize,
                financialGoals = goals,
                investmentInterests = investments,
                preferredLearningTopics = topics,
                experienceLevel = experience,
                preferredLanguage = language,
                xp = currentSettings.xp + 50 // Onboarding reward
            )
            repository.saveUserSettings(updated)
            
            selectedDashboardMode = if (userType == "Individual") "Personal" else "Business"
        }
    }

    fun toggleDashboardMode() {
        selectedDashboardMode = if (selectedDashboardMode == "Business") "Personal" else "Business"
    }

    // --- Transactions (Accounting) ---
    fun addTransaction(
        title: String,
        amount: Double,
        isIncome: Boolean,
        category: String,
        mode: String,
        notes: String = ""
    ) {
        viewModelScope.launch {
            val transaction = FinancialTransaction(
                title = title,
                amount = amount,
                isIncome = isIncome,
                category = category,
                mode = mode,
                notes = notes,
                timestamp = System.currentTimeMillis()
            )
            repository.insertTransaction(transaction)
            addXp(10) // 10 XP per bookkeeping entry
        }
    }

    fun deleteTransaction(transaction: FinancialTransaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    // --- Inventory Management ---
    fun addInventoryItem(
        name: String,
        sku: String,
        quantity: Int,
        unitPrice: Double,
        expiryDate: String?,
        supplierName: String,
        lowStockThreshold: Int
    ) {
        viewModelScope.launch {
            val item = InventoryItem(
                name = name,
                sku = sku,
                quantity = quantity,
                unitPrice = unitPrice,
                expiryDate = expiryDate,
                supplierName = supplierName,
                lowStockThreshold = lowStockThreshold
            )
            repository.insertInventoryItem(item)
            addXp(15) // XP for maintaining inventory
        }
    }

    fun deleteInventoryItem(item: InventoryItem) {
        viewModelScope.launch {
            repository.deleteInventoryItem(item)
        }
    }

    // --- Short Videos Feed (Gamified Learning) ---
    fun likeVideo(videoId: String) {
        viewModelScope.launch {
            val videoList = videos.value
            val target = videoList.find { it.id == videoId } ?: return@launch
            val updated = target.copy(
                likedByUser = !target.likedByUser,
                likesCount = if (target.likedByUser) target.likesCount - 1 else target.likesCount + 1
            )
            repository.updateVideo(updated)
            if (updated.likedByUser) {
                addXp(5) // XP for engaging with content
            }
        }
    }

    fun saveVideo(videoId: String) {
        viewModelScope.launch {
            val videoList = videos.value
            val target = videoList.find { it.id == videoId } ?: return@launch
            val updated = target.copy(savedByUser = !target.savedByUser)
            repository.updateVideo(updated)
            if (updated.savedByUser) {
                addXp(5)
            }
        }
    }

    fun watchVideoCompletion(videoId: String) {
        viewModelScope.launch {
            // Award learning streak or completion XP
            addXp(30) // Large reward for completing a financial lesson!
            val current = userSettings.value ?: UserSettings()
            repository.saveUserSettings(
                current.copy(
                    streakDays = current.streakDays + 1,
                    lastStreakTimestamp = System.currentTimeMillis()
                )
            )
        }
    }

    // --- Community (Reddit + Quora Collaboration) ---
    fun addCommunityPost(communityName: String, title: String, content: String, author: String) {
        viewModelScope.launch {
            val post = CommunityPost(
                communityName = communityName,
                title = title,
                content = content,
                author = author,
                timestamp = System.currentTimeMillis()
            )
            repository.insertCommunityPost(post)
            addXp(20) // 20 XP for collaborating
        }
    }

    fun addCommunityComment(postId: Int, author: String, content: String) {
        viewModelScope.launch {
            val comment = CommunityComment(
                postId = postId,
                author = author,
                content = content,
                timestamp = System.currentTimeMillis()
            )
            repository.insertCommunityComment(comment)
            addXp(10)
        }
    }

    // --- Gamification ---
    fun addXp(amount: Int) {
        viewModelScope.launch {
            val settings = userSettings.value ?: return@launch
            var newXp = settings.xp + amount
            var newLevel = settings.level
            // Simple formula: 100 XP per level
            while (newXp >= newLevel * 100) {
                newXp -= (newLevel * 100)
                newLevel += 1
            }
            repository.saveUserSettings(
                settings.copy(
                    xp = newXp,
                    level = newLevel
                )
            )
        }
    }

    // --- AI Assistant Integration ---
    fun askAi(question: String) {
        viewModelScope.launch {
            aiState = AiState.Loading
            
            val systemPrompt = """
                You are MintStep AI, a premier financial co-pilot and business intelligence coach. 
                The user is querying you about their finances, business, taxes, or general investing.
                You have real-time offline access to their transaction details, settings, and stock levels.
                Be direct, highly professional (yet warm), and provide concrete, numbers-based insights.
                Explain accounting terms simply. Use clear headings, bullet points, and highlight areas of concern or opportunities.
                Always respect the currency configured by the user. Keep recommendations highly actionable.
            """.trimIndent()

            val statsPrompt = GeminiAssistant.buildContextPrompt(
                settings = userSettings.value,
                transactions = transactions.value,
                inventory = inventory.value,
                selectedMode = selectedDashboardMode
            )

            val fullUserPrompt = """
                $statsPrompt
                
                USER QUESTION:
                $question
                
                Provide your expert financial co-pilot analysis and recommendation.
            """.trimIndent()

            val answer = GeminiAssistant.askGemini(
                systemInstruction = systemPrompt,
                prompt = fullUserPrompt
            )

            aiState = if (answer.startsWith("Error")) {
                AiState.Error(answer)
            } else {
                AiState.Success(answer)
            }
        }
    }

    fun clearAiState() {
        aiState = AiState.Idle
    }
}
