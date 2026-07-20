package com.example.data

import com.example.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

// --- Gemini Request / Response Data Structures (using Moshi) ---

data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

data class Content(
    val parts: List<Part>
)

data class Part(
    val text: String
)

data class GenerationConfig(
    val temperature: Float? = null,
    val topP: Float? = null,
    val topK: Int? = null
)

data class GenerateContentResponse(
    val candidates: List<Candidate>? = null
)

data class Candidate(
    val content: Content? = null
)

// --- Retrofit Setup ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

// --- Helper class to build and run Gemini Prompts ---

object GeminiAssistant {

    suspend fun askGemini(
        systemInstruction: String,
        prompt: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "API Key is not configured. Please enter your GEMINI_API_KEY in the Secrets Panel."
        }

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = systemInstruction))),
            generationConfig = GenerationConfig(temperature = 0.7f)
        )

        try {
            val response = GeminiClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "No insights available at the moment. Try asking in a different way!"
        } catch (e: Exception) {
            "Error calling AI Assistant: ${e.message ?: "Unknown network issue"}. Please verify your network connection and API key configuration."
        }
    }

    /**
     * Helper to build a comprehensive context from local transactions and inventory items
     * to feed into Gemini so the model knows the user's real business/personal state.
     */
    fun buildContextPrompt(
        settings: UserSettings?,
        transactions: List<FinancialTransaction>,
        inventory: List<InventoryItem>,
        selectedMode: String
    ): String {
        val type = settings?.userType ?: "Both"
        val industry = settings?.industry ?: "General"
        val currency = settings?.currency ?: "USD"
        val country = settings?.country ?: "Global"

        val incomeCount = transactions.count { it.isIncome }
        val expenseCount = transactions.count { !it.isIncome }
        val totalIncome = transactions.filter { it.isIncome }.sumOf { it.amount }
        val totalExpense = transactions.filter { !it.isIncome }.sumOf { it.amount }
        val balance = totalIncome - totalExpense

        val recentTxStr = transactions.take(8).joinToString("\n") { tx ->
            "- ${tx.title}: ${if (tx.isIncome) "+" else "-"}$currency${tx.amount} (${tx.category}) on ${tx.mode} Mode"
        }

        val inventoryStr = inventory.take(10).joinToString("\n") { item ->
            "- ${item.name}: Stock = ${item.quantity}, Price = $currency${item.unitPrice}, SKU = ${item.sku}, Supplier = ${item.supplierName}"
        }

        return """
            USER METADATA:
            - User Mode: $selectedMode
            - User Setup Profile: $type
            - Country: $country
            - Preferred Currency: $currency
            - Primary Industry: $industry
            
            FINANCIAL OVERVIEW:
            - Net Current Balance: $currency$balance
            - Total Recorded Transactions: ${transactions.size} ($incomeCount Income, $expenseCount Expense entries)
            - Total Income sum: $currency$totalIncome
            - Total Expense sum: $currency$totalExpense
            
            RECENT TRANSACTIONS:
            $recentTxStr
            
            CURRENT INVENTORY STATUS:
            $inventoryStr
        """.trimIndent()
    }
}
