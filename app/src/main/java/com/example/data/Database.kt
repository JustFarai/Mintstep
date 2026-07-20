package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- Entities ---

@Entity(tableName = "user_settings")
data class UserSettings(
    @PrimaryKey val id: Int = 1,
    val isSetupComplete: Boolean = false,
    val userType: String = "Both", // "Individual", "Business", "Both"
    val country: String = "United States",
    val currency: String = "USD",
    val industry: String = "Technology",
    val businessSize: String = "Sole Trader",
    val financialGoals: String = "Grow wealth, optimize taxes",
    val investmentInterests: String = "Stocks, Real Estate",
    val preferredLearningTopics: String = "Accounting, Taxes, Investing",
    val experienceLevel: String = "Intermediate",
    val preferredLanguage: String = "English",
    val streakDays: Int = 3,
    val lastStreakTimestamp: Long = System.currentTimeMillis(),
    val xp: Int = 120,
    val level: Int = 2
)

@Entity(tableName = "transactions")
data class FinancialTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val amount: Double,
    val isIncome: Boolean,
    val category: String, // e.g. "Sales", "Marketing", "Salary", "Rent"
    val mode: String, // "Personal" or "Business"
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = ""
)

@Entity(tableName = "inventory_items")
data class InventoryItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val sku: String,
    val quantity: Int,
    val unitPrice: Double,
    val expiryDate: String? = null,
    val supplierName: String = "",
    val lowStockThreshold: Int = 5
)

@Entity(tableName = "videos")
data class ShortVideo(
    @PrimaryKey val id: String,
    val title: String,
    val creatorName: String,
    val creatorBio: String = "",
    val verifiedCreator: Boolean = true,
    val duration: String,
    val category: String,
    val likesCount: Int,
    val likedByUser: Boolean = false,
    val savedByUser: Boolean = false,
    val description: String,
    val youtubeUrl: String = ""
)

@Entity(tableName = "community_posts")
data class CommunityPost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val communityName: String, // e.g. "Restaurant Owners", "SMEs"
    val title: String,
    val content: String,
    val author: String,
    val votes: Int = 1,
    val commentsCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "community_comments")
data class CommunityComment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val postId: Int,
    val author: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

// --- DAOs ---

@Dao
interface UserSettingsDao {
    @Query("SELECT * FROM user_settings WHERE id = 1")
    fun getUserSettingsFlow(): Flow<UserSettings?>

    @Query("SELECT * FROM user_settings WHERE id = 1")
    suspend fun getUserSettings(): UserSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserSettings(settings: UserSettings)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactionsFlow(): Flow<List<FinancialTransaction>>

    @Query("SELECT * FROM transactions WHERE mode = :mode ORDER BY timestamp DESC")
    fun getTransactionsByModeFlow(mode: String): Flow<List<FinancialTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: FinancialTransaction)

    @Delete
    suspend fun deleteTransaction(transaction: FinancialTransaction)

    @Query("DELETE FROM transactions")
    suspend fun clearAll()
}

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory_items ORDER BY name ASC")
    fun getAllInventoryFlow(): Flow<List<InventoryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: InventoryItem)

    @Delete
    suspend fun deleteItem(item: InventoryItem)

    @Query("DELETE FROM inventory_items")
    suspend fun clearAll()
}

@Dao
interface VideoDao {
    @Query("SELECT * FROM videos ORDER BY id ASC")
    fun getAllVideosFlow(): Flow<List<ShortVideo>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideos(videos: List<ShortVideo>)

    @Update
    suspend fun updateVideo(video: ShortVideo)
}

@Dao
interface CommunityDao {
    @Query("SELECT * FROM community_posts ORDER BY timestamp DESC")
    fun getAllPostsFlow(): Flow<List<CommunityPost>>

    @Query("SELECT * FROM community_posts WHERE communityName = :communityName ORDER BY timestamp DESC")
    fun getPostsByCommunityFlow(communityName: String): Flow<List<CommunityPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: CommunityPost): Long

    @Query("SELECT * FROM community_comments WHERE postId = :postId ORDER BY timestamp ASC")
    fun getCommentsForPostFlow(postId: Int): Flow<List<CommunityComment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommunityComment)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<CommunityPost>)
}

// --- AppDatabase ---

@Database(
    entities = [
        UserSettings::class,
        FinancialTransaction::class,
        InventoryItem::class,
        ShortVideo::class,
        CommunityPost::class,
        CommunityComment::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userSettingsDao(): UserSettingsDao
    abstract fun transactionDao(): TransactionDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun videoDao(): VideoDao
    abstract fun communityDao(): CommunityDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mintstep_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// --- Repository ---

class MintStepRepository(private val db: AppDatabase) {
    val userSettingsFlow: Flow<UserSettings?> = db.userSettingsDao().getUserSettingsFlow()
    val allTransactionsFlow: Flow<List<FinancialTransaction>> = db.transactionDao().getAllTransactionsFlow()
    val allInventoryFlow: Flow<List<InventoryItem>> = db.inventoryDao().getAllInventoryFlow()
    val allVideosFlow: Flow<List<ShortVideo>> = db.videoDao().getAllVideosFlow()
    val allCommunityPostsFlow: Flow<List<CommunityPost>> = db.communityDao().getAllPostsFlow()

    suspend fun getUserSettings(): UserSettings? = db.userSettingsDao().getUserSettings()
    suspend fun saveUserSettings(settings: UserSettings) = db.userSettingsDao().saveUserSettings(settings)

    fun getTransactionsByMode(mode: String): Flow<List<FinancialTransaction>> =
        db.transactionDao().getTransactionsByModeFlow(mode)

    suspend fun insertTransaction(transaction: FinancialTransaction) =
        db.transactionDao().insertTransaction(transaction)

    suspend fun deleteTransaction(transaction: FinancialTransaction) =
        db.transactionDao().deleteTransaction(transaction)

    suspend fun insertInventoryItem(item: InventoryItem) =
        db.inventoryDao().insertItem(item)

    suspend fun deleteInventoryItem(item: InventoryItem) =
        db.inventoryDao().deleteItem(item)

    suspend fun insertVideos(videos: List<ShortVideo>) =
        db.videoDao().insertVideos(videos)

    suspend fun updateVideo(video: ShortVideo) =
        db.videoDao().updateVideo(video)

    fun getPostsByCommunity(communityName: String): Flow<List<CommunityPost>> =
        db.communityDao().getPostsByCommunityFlow(communityName)

    suspend fun insertCommunityPost(post: CommunityPost): Long =
        db.communityDao().insertPost(post)

    fun getCommentsForPost(postId: Int): Flow<List<CommunityComment>> =
        db.communityDao().getCommentsForPostFlow(postId)

    suspend fun insertCommunityComment(comment: CommunityComment) =
        db.communityDao().insertComment(comment)

    suspend fun prepopulateDefaultData() {
        // Prepopulate default items if empty
        val settings = db.userSettingsDao().getUserSettings()
        if (settings == null) {
            db.userSettingsDao().saveUserSettings(UserSettings(isSetupComplete = false))
        }

        if (settings == null || !settings.isSetupComplete) {
            // Populate standard videos
            val defaultVideos = listOf(
                ShortVideo(
                    id = "v1",
                    title = "Double-Entry Accounting Made Simple",
                    creatorName = "Sipho Khumalo, CPA",
                    creatorBio = "SME financial consultant with 10+ years experience helping business owners grow.",
                    verifiedCreator = true,
                    duration = "1:15",
                    category = "Accounting",
                    likesCount = 1420,
                    likedByUser = false,
                    savedByUser = false,
                    description = "Every transaction has two sides: a debit and a credit. Understand how to track your business income and expenses like a pro!"
                ),
                ShortVideo(
                    id = "v2",
                    title = "Top 3 Tax Write-Offs For Freelancers",
                    creatorName = "Elena Rostova",
                    creatorBio = "Tax attorney specializing in micro-enterprise tax planning and digital nomads.",
                    verifiedCreator = true,
                    duration = "0:45",
                    category = "Taxes",
                    likesCount = 890,
                    likedByUser = false,
                    savedByUser = false,
                    description = "Stop leaving money on the table. Learn how your home office, software subscriptions, and internet bills can reduce your taxable income."
                ),
                ShortVideo(
                    id = "v3",
                    title = "The Golden Rule of Inventory Restocking",
                    creatorName = "Kojo Mensah",
                    creatorBio = "Supply chain manager and founder of Logistics Hub.",
                    verifiedCreator = false,
                    duration = "2:30",
                    category = "Inventory",
                    likesCount = 312,
                    likedByUser = false,
                    savedByUser = false,
                    description = "How do you calculate your safety stock and reorder points? Avoid stock-outs during high seasons with this simple math formula."
                ),
                ShortVideo(
                    id = "v4",
                    title = "How to Value and Price Your Services",
                    creatorName = "Sarah Jenkins",
                    creatorBio = "Pricing strategist and author of 'Charge Your Worth'.",
                    verifiedCreator = true,
                    duration = "1:55",
                    category = "Pricing",
                    likesCount = 2450,
                    likedByUser = false,
                    savedByUser = false,
                    description = "Are you charging hourly or value-based? Discover why pricing hourly keeps you poor and how to switch to package pricing today."
                ),
                ShortVideo(
                    id = "v5",
                    title = "Compound Interest: The 8th Wonder",
                    creatorName = "Marcus Aurelius Finance",
                    creatorBio = "Personal finance educator promoting simple, passive index investing.",
                    verifiedCreator = true,
                    duration = "3:10",
                    category = "Investing",
                    likesCount = 5600,
                    likedByUser = false,
                    savedByUser = false,
                    description = "See how saving just $100 a month starting at age 20 turns into half a million dollars by retirement. Visual breakdown of compound interest!"
                )
            )
            db.videoDao().insertVideos(defaultVideos)

            // Populate community posts
            val defaultPosts = listOf(
                CommunityPost(
                    communityName = "Restaurant Owners",
                    title = "How are you dealing with rising raw material costs?",
                    content = "Hey everyone! Over the last month, the cost of cooking oil and fresh tomatoes has gone up by almost 20% in my area. I don't want to raise menu prices too aggressively and scare away regular customers. Are you substituting ingredients, shrinking portions, or just accepting lower margins?",
                    author = "ChefBongani",
                    votes = 15,
                    commentsCount = 3
                ),
                CommunityPost(
                    communityName = "Zimbabwe SMEs",
                    title = "Best mobile payment gateways for local businesses?",
                    content = "We are setting up an online ordering system for our craft business in Harare. What are the most reliable payment gateways that support EcoCash, Zimswitch, and USD cards? Ideally with low transaction fees and fast settlement times.",
                    author = "RuvaCrafts",
                    votes = 24,
                    commentsCount = 2
                ),
                CommunityPost(
                    communityName = "Investing",
                    title = "Is it better to pay off 7% debt or invest in index funds?",
                    content = "I have about $5,000 extra. Should I put it towards my student loan (fixed at 7% interest) or put it into an S&P 500 index fund? Historically, index funds return 8-10%, but debt payoff is a guaranteed 7% return. What would you do?",
                    author = "StudentSaver",
                    votes = 42,
                    commentsCount = 5
                )
            )
            db.communityDao().insertPosts(defaultPosts)

            // Pre-populate some financial transactions to show immediate stats!
            val defaultTransactions = listOf(
                FinancialTransaction(title = "Client Project - Web Design", amount = 1200.0, isIncome = true, category = "Sales", mode = "Business", timestamp = System.currentTimeMillis() - 86400000 * 2),
                FinancialTransaction(title = "Monthly Office Rent", amount = 450.0, isIncome = false, category = "Rent", mode = "Business", timestamp = System.currentTimeMillis() - 86400000 * 4),
                FinancialTransaction(title = "Google Workspace Subscription", amount = 12.0, isIncome = false, category = "Software", mode = "Business", timestamp = System.currentTimeMillis() - 86400000 * 1),
                FinancialTransaction(title = "Product Sales - Retail Store", amount = 350.0, isIncome = true, category = "Sales", mode = "Business", timestamp = System.currentTimeMillis() - 3600000 * 5),
                FinancialTransaction(title = "Paid Invoice #1024", amount = 850.0, isIncome = true, category = "Sales", mode = "Business", timestamp = System.currentTimeMillis() - 3600000 * 12),
                FinancialTransaction(title = "Salary Payout", amount = 2800.0, isIncome = true, category = "Salary", mode = "Personal", timestamp = System.currentTimeMillis() - 86400000 * 10),
                FinancialTransaction(title = "Grocery Shopping", amount = 125.50, isIncome = false, category = "Groceries", mode = "Personal", timestamp = System.currentTimeMillis() - 3600000 * 3),
                FinancialTransaction(title = "Gas Station", amount = 45.0, isIncome = false, category = "Transport", mode = "Personal", timestamp = System.currentTimeMillis() - 3600000 * 8),
                FinancialTransaction(title = "Dividend Payout", amount = 75.0, isIncome = true, category = "Investing", mode = "Personal", timestamp = System.currentTimeMillis() - 86400000 * 5)
            )
            for (tx in defaultTransactions) {
                db.transactionDao().insertTransaction(tx)
            }

            // Pre-populate some inventory items
            val defaultInventory = listOf(
                InventoryItem(name = "Premium Coffee Beans (1kg)", sku = "COFFEE-1KG-001", quantity = 15, unitPrice = 18.50, expiryDate = "2027-01-15", supplierName = "Andean Coffee Co.", lowStockThreshold = 5),
                InventoryItem(name = "Organic Whole Milk (1L)", sku = "MILK-ORG-1L", quantity = 3, unitPrice = 2.40, expiryDate = "2026-07-28", supplierName = "Dairy Gold Distributors", lowStockThreshold = 6),
                InventoryItem(name = "Biodegradable Takeaway Cups", sku = "CUPS-BIO-500", quantity = 450, unitPrice = 0.12, expiryDate = null, supplierName = "EcoPackaging Ltd.", lowStockThreshold = 100),
                InventoryItem(name = "Stainless Steel Stirrer", sku = "STIRRER-SS-01", quantity = 12, unitPrice = 4.50, expiryDate = null, supplierName = "Kitchenware Pros", lowStockThreshold = 2)
            )
            for (item in defaultInventory) {
                db.inventoryDao().insertItem(item)
            }
        }
    }
}
