package com.example.a210036_nurainfatihah_drnazatulaini_project2.ViewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a210036_nurainfatihah_drnazatulaini_project2.R
import com.example.a210036_nurainfatihah_drnazatulaini_project2.data.FoodItem
import com.example.a210036_nurainfatihah_drnazatulaini_project2.data.PantryItem
import com.example.a210036_nurainfatihah_drnazatulaini_project2.data.PantryRepository
import com.example.a210036_nurainfatihah_drnazatulaini_project2.data.SavedRecipe
import com.example.a210036_nurainfatihah_drnazatulaini_project2.data.ShoppingItem
import com.example.a210036_nurainfatihah_drnazatulaini_project2.data.UserAccount
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query as RetrofitQuery
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// ─── Spoonacular API key ──────────────────────────────────────────────────────
// Replace the value below with your real Spoonacular API key from spoonacular.com
private const val SPOONACULAR_API_KEY = "9041dca6fa5b466dab38c0e7d3253d8d"

// ─── Spoonacular API models ───────────────────────────────────────────────────
data class SpoonacularResponse(val results: List<SpoonacularRecipe>?)
data class SpoonacularRecipe(
    val id: Int,
    val title: String,
    val image: String?,
    val usedIngredientCount: Int = 0,
    val missedIngredientCount: Int = 0,
    val usedIngredients: List<SpoonacularIngredient> = emptyList(),
    val missedIngredients: List<SpoonacularIngredient> = emptyList()
)
data class SpoonacularIngredient(val name: String, val original: String)

interface SpoonacularApi {
    // Search recipes by ingredients the user has
    @GET("recipes/findByIngredients")
    suspend fun findByIngredients(
        @RetrofitQuery("ingredients") ingredients: String,
        @RetrofitQuery("number") number: Int = 10,
        @RetrofitQuery("ranking") ranking: Int = 1,
        @RetrofitQuery("apiKey") apiKey: String = SPOONACULAR_API_KEY
    ): List<SpoonacularRecipe>

    // General recipe search
    @GET("recipes/complexSearch")
    suspend fun searchRecipes(
        @RetrofitQuery("query") query: String,
        @RetrofitQuery("number") number: Int = 10,
        @RetrofitQuery("apiKey") apiKey: String = SPOONACULAR_API_KEY
    ): SpoonacularResponse
}

object SpoonacularClient {
    val api: SpoonacularApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.spoonacular.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SpoonacularApi::class.java)
    }
}

// ─── Community recipe data class (Firestore) ──────────────────────────────────
data class CommunityRecipe(
    val id: String = "",
    val title: String = "",
    val authorName: String = "",
    val authorId: String = "",
    val ingredients: String = "",   // comma-separated
    val instructions: String = "",
    val emoji: String = "🍽️",
    val postedAt: Long = 0L
)

class PantryViewModel(private val repository: PantryRepository) : ViewModel() {

    // ── Authentication & Session ──────────────────────────────────────────────
    var currentLoggedInUser by mutableStateOf("")
    private val activeUserSession = MutableStateFlow("")
    private var currentUserPassword = ""

    var activeUsernameState by mutableStateOf("")
        private set
    var selectedProfileImageRes by mutableStateOf(R.drawable.profile1)
        private set

    var consumedCount by mutableStateOf(0)
        private set
    var wastedCount by mutableStateOf(0)
        private set

    // ── Firebase ─────────────────────────────────────────────────────────────
    private val firestore = Firebase.firestore

    // Community recipes from Firestore
    private val _communityRecipes = MutableStateFlow<List<CommunityRecipe>>(emptyList())
    val communityRecipes: StateFlow<List<CommunityRecipe>> = _communityRecipes.asStateFlow()

    private val _isRecipesLoading = MutableStateFlow(false)
    val isRecipesLoading: StateFlow<Boolean> = _isRecipesLoading.asStateFlow()

    private val _recipeError = MutableStateFlow<String?>(null)
    val recipeError: StateFlow<String?> = _recipeError.asStateFlow()

    // Internet recipes from Spoonacular
    private val _internetRecipes = MutableStateFlow<List<SpoonacularRecipe>>(emptyList())
    val internetRecipes: StateFlow<List<SpoonacularRecipe>> = _internetRecipes.asStateFlow()

    private val _isInternetRecipesLoading = MutableStateFlow(false)
    val isInternetRecipesLoading: StateFlow<Boolean> = _isInternetRecipesLoading.asStateFlow()

    // Post recipe dialog state
    private val _postRecipeSuccess = MutableStateFlow(false)
    val postRecipeSuccess: StateFlow<Boolean> = _postRecipeSuccess.asStateFlow()

    init {
        loadCommunityRecipes()
    }

    // ── Auth functions ────────────────────────────────────────────────────────
    fun loginUser(userId: String, pass: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val user = repository.getUserAccount(userId)
            if (user != null && user.password == pass) {
                currentLoggedInUser = user.userId
                currentUserPassword = user.password
                activeUserSession.value = user.userId
                activeUsernameState = user.displayName
                selectedProfileImageRes = user.profileImageRes
                resetMetricsCounters()
                onResult(true)
            } else {
                if (userId == "theaverse" && pass == "1234") {
                    val defaultAdmin = UserAccount("theaverse", "1234", "theaverse", R.drawable.profile1)
                    repository.insertUserAccount(defaultAdmin)
                    currentLoggedInUser = "theaverse"
                    currentUserPassword = "1234"
                    activeUserSession.value = "theaverse"
                    activeUsernameState = "theaverse"
                    selectedProfileImageRes = defaultAdmin.profileImageRes
                    resetMetricsCounters()
                    onResult(true)
                } else {
                    onResult(false)
                }
            }
        }
    }

    fun registerUser(userId: String, pass: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val existing = repository.getUserAccount(userId)
            if (existing != null) {
                onResult(false)
            } else {
                val newUser = UserAccount(userId, pass, userId, R.drawable.profile1)
                repository.insertUserAccount(newUser)
                currentLoggedInUser = userId
                currentUserPassword = pass
                activeUserSession.value = userId
                activeUsernameState = userId
                selectedProfileImageRes = newUser.profileImageRes
                resetMetricsCounters()
                onResult(true)
            }
        }
    }

    fun saveProfileChanges(newDisplayName: String, newImageRes: Int) {
        if (newDisplayName.isNotBlank()) activeUsernameState = newDisplayName.trim()
        selectedProfileImageRes = newImageRes
        viewModelScope.launch {
            repository.insertUserAccount(
                UserAccount(currentLoggedInUser, currentUserPassword, activeUsernameState, selectedProfileImageRes)
            )
        }
    }

    fun logout() {
        currentLoggedInUser = ""
        currentUserPassword = ""
        activeUserSession.value = ""
        activeUsernameState = ""
        selectedProfileImageRes = R.drawable.profile1
        resetMetricsCounters()
    }

    private fun resetMetricsCounters() {
        consumedCount = 0
        wastedCount = 0
    }

    // ── Room streams ──────────────────────────────────────────────────────────
    @OptIn(ExperimentalCoroutinesApi::class)
    val pantryLists: StateFlow<List<PantryItem>> = activeUserSession
        .flatMapLatest { userId -> repository.getAllPantryItems(userId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val allFoodItemsState: StateFlow<List<FoodItem>> = activeUserSession
        .flatMapLatest { userId -> repository.getAllFoodItems(userId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val shoppingItems: StateFlow<List<ShoppingItem>> = activeUserSession
        .flatMapLatest { userId -> repository.getAllShoppingItems(userId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val savedRecipes: StateFlow<List<SavedRecipe>> = activeUserSession
        .flatMapLatest { userId -> repository.getSavedRecipes(userId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Food metrics ──────────────────────────────────────────────────────────
    fun getExpiredCount(): Int {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.time
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return allFoodItemsState.value.count {
            try { val d = sdf.parse(it.expiryDate); d != null && d.before(today) }
            catch (e: Exception) { false }
        }
    }

    fun getExpiringSoonCount(pantryTitle: String, foodItems: List<FoodItem>): Int {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val limitCal = Calendar.getInstance().apply {
            add(Calendar.DATE, 3)
            set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59); set(Calendar.MILLISECOND, 999)
        }
        val limitTime = limitCal.time
        return foodItems.filter { it.category.equals(pantryTitle, ignoreCase = true) }.count {
            try {
                val expDate = sdf.parse(it.expiryDate)
                if (expDate != null) {
                    val c = Calendar.getInstance().apply { time = expDate }
                    c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0)
                    c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0)
                    !c.time.after(limitTime)
                } else false
            } catch (e: Exception) { false }
        }
    }

    // ── Pantry & Food CRUD ────────────────────────────────────────────────────
    fun addPantryItem(name: String) {
        if (currentLoggedInUser.isEmpty() || name.isBlank()) return
        viewModelScope.launch {
            val backgroundRes: Int? = try {
                if (pantryLists.value.size % 2 == 0) R.drawable.fridge_bg else R.drawable.freezer_bg
            } catch (e: Exception) { null }
            repository.insertPantryItem(PantryItem(title = name.trim(), count = 0, icon = "📦", imageRes = backgroundRes, userId = currentLoggedInUser))
        }
    }

    fun removePantryItem(item: PantryItem) { viewModelScope.launch { repository.deletePantryItem(item) } }

    fun addFoodItem(pantryName: String, name2: String, cat: String, date: String, qty: Int, unit: String) {
        if (currentLoggedInUser.isEmpty() || name2.isBlank() || cat.isBlank() || qty <= 0) return
        viewModelScope.launch {
            repository.insertFoodItem(FoodItem(name = name2.trim(), quantity = qty, category = cat.trim(), expiryDate = date, unit = unit, userId = currentLoggedInUser))
            updatePantryCount(cat)
        }
    }

    fun consumeFoodItem(pantryName: String, foodItem: FoodItem) {
        viewModelScope.launch { consumedCount += foodItem.quantity; repository.deleteFoodItem(foodItem); updatePantryCount(foodItem.category) }
    }

    fun wasteFoodItem(pantryName: String, foodItem: FoodItem) {
        viewModelScope.launch { wastedCount += foodItem.quantity; repository.deleteFoodItem(foodItem); updatePantryCount(foodItem.category) }
    }

    fun deleteFoodItem(pantryName: String, foodItem: FoodItem) {
        viewModelScope.launch { repository.deleteFoodItem(foodItem); updatePantryCount(foodItem.category) }
    }

    private fun updatePantryCount(pantryName: String) {
        if (currentLoggedInUser.isEmpty()) return
        viewModelScope.launch {
            val list = repository.getAllFoodItems(currentLoggedInUser).first()
            val pantry = pantryLists.value.find { it.title.equals(pantryName, ignoreCase = true) }
            if (pantry != null) {
                val count = list.count { it.category.equals(pantryName, ignoreCase = true) }
                repository.updatePantryItem(pantry.copy(count = count))
            }
        }
    }

    // ── Shopping ──────────────────────────────────────────────────────────────
    fun addShoppingItem(name: String, emoji: String, qty: String, unit: String) {
        if (currentLoggedInUser.isEmpty()) return
        val parsedQty = qty.toIntOrNull() ?: 0
        if (name.isBlank() || parsedQty <= 0) return
        viewModelScope.launch {
            repository.insertShoppingItem(ShoppingItem(name = name.trim(), initialQuantity = parsedQty, weight = unit, emoji = emoji.ifBlank { "🛒" }, imageRes = R.drawable.fridge_bg, userId = currentLoggedInUser))
        }
    }

    fun updateShoppingQuantity(item: ShoppingItem, newQty: Int) {
        if (newQty <= 0) return
        viewModelScope.launch { repository.updateShoppingItem(item.copy(initialQuantity = newQty)) }
    }

    fun removeItem(item: ShoppingItem) { viewModelScope.launch { repository.deleteShoppingItem(item) } }

    // ── Phase 3: Firebase — Community Recipes ────────────────────────────────

    fun loadCommunityRecipes() {
        viewModelScope.launch {
            _isRecipesLoading.value = true
            _recipeError.value = null
            try {
                val snapshot = firestore.collection("community_recipes")
                    .orderBy("postedAt", Query.Direction.DESCENDING)
                    .limit(50)
                    .get().await()

                _communityRecipes.value = snapshot.documents.mapNotNull { doc ->
                    try {
                        CommunityRecipe(
                            id           = doc.id,
                            title        = doc.getString("title") ?: return@mapNotNull null,
                            authorName   = doc.getString("authorName") ?: "Anonymous",
                            authorId     = doc.getString("authorId") ?: "",
                            ingredients  = doc.getString("ingredients") ?: "",
                            instructions = doc.getString("instructions") ?: "",
                            emoji        = doc.getString("emoji") ?: "🍽️",
                            postedAt     = doc.getLong("postedAt") ?: 0L
                        )
                    } catch (e: Exception) { null }
                }
            } catch (e: Exception) {
                _recipeError.value = "Could not load recipes: ${e.message}"
            } finally {
                _isRecipesLoading.value = false
            }
        }
    }

    fun postCommunityRecipe(
        title        : String,
        ingredients  : String,
        instructions : String,
        emoji        : String
    ) {
        if (currentLoggedInUser.isEmpty() || title.isBlank() || ingredients.isBlank() || instructions.isBlank()) return
        viewModelScope.launch {
            try {
                val data = hashMapOf(
                    "title"        to title.trim(),
                    "authorName"   to activeUsernameState,
                    "authorId"     to currentLoggedInUser,
                    "ingredients"  to ingredients.trim(),
                    "instructions" to instructions.trim(),
                    "emoji"        to emoji.ifBlank { "🍽️" },
                    "postedAt"     to System.currentTimeMillis()
                )
                firestore.collection("community_recipes").add(data).await()
                _postRecipeSuccess.value = true
                loadCommunityRecipes()
            } catch (e: Exception) {
                _recipeError.value = "Failed to post: ${e.message}"
            }
        }
    }

    fun resetPostSuccess() { _postRecipeSuccess.value = false }

    fun updateCommunityRecipe(recipeId: String, title: String, ingredients: String, instructions: String, emoji: String) {
        viewModelScope.launch {
            try {
                val updates = mapOf(
                    "title"        to title.trim(),
                    "ingredients"  to ingredients.trim(),
                    "instructions" to instructions.trim(),
                    "emoji"        to emoji
                )
                firestore.collection("community_recipes").document(recipeId).update(updates).await()
                loadCommunityRecipes()
            } catch (e: Exception) {
                _recipeError.value = "Failed to update: ${e.message}"
            }
        }
    }

    fun deleteCommunityRecipe(recipeId: String) {
        viewModelScope.launch {
            try {
                firestore.collection("community_recipes").document(recipeId).delete().await()
                loadCommunityRecipes()
            } catch (e: Exception) {
                _recipeError.value = "Failed to delete: ${e.message}"
            }
        }
    }

    // ── Phase 3: Spoonacular — Internet recipes ───────────────────────────────

    fun searchInternetRecipes(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _isInternetRecipesLoading.value = true
            try {
                val results = SpoonacularClient.api.searchRecipes(query = query)
                _internetRecipes.value = results.results ?: emptyList()
            } catch (e: Exception) {
                _recipeError.value = "Internet search failed: ${e.message}"
                _internetRecipes.value = emptyList()
            } finally {
                _isInternetRecipesLoading.value = false
            }
        }
    }

    fun searchRecipesByPantryIngredients() {
        // Check if API key is configured
        if (SPOONACULAR_API_KEY == "YOUR_SPOONACULAR_API_KEY_HERE" || SPOONACULAR_API_KEY.isBlank()) {
            _recipeError.value = "Spoonacular API key not set. Get a free key at spoonacular.com/food-api"
            return
        }
        val ingredients = allFoodItemsState.value.take(5).joinToString(",") { it.name }
        if (ingredients.isBlank()) {
            _recipeError.value = "Your pantry is empty! Add some items first."
            return
        }
        viewModelScope.launch {
            _isInternetRecipesLoading.value = true
            _recipeError.value = null
            try {
                val results = SpoonacularClient.api.findByIngredients(ingredients = ingredients)
                _internetRecipes.value = results
                if (results.isEmpty()) {
                    _recipeError.value = "No recipes found for your current pantry items."
                }
            } catch (e: Exception) {
                _recipeError.value = "Search failed: ${e.message}"
                _internetRecipes.value = emptyList()
            } finally {
                _isInternetRecipesLoading.value = false
            }
        }
    }

    // ── Phase 3: Room — Save / unsave recipes locally ─────────────────────────

    fun saveRecipe(recipe: SavedRecipe) {
        viewModelScope.launch { repository.insertSavedRecipe(recipe) }
    }

    fun unsaveRecipe(recipe: SavedRecipe) {
        viewModelScope.launch { repository.deleteSavedRecipe(recipe) }
    }

    // ── Smart Shopping: add missing ingredients from a recipe ─────────────────

    fun addMissingIngredientsToShopping(ingredientsCsv: String) {
        if (currentLoggedInUser.isEmpty()) return
        val pantryNames = allFoodItemsState.value.map { it.name.lowercase().trim() }
        val recipeIngredients = ingredientsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
        val missing = recipeIngredients.filter { ingredient ->
            pantryNames.none { pantryItem -> pantryItem.contains(ingredient.lowercase()) || ingredient.lowercase().contains(pantryItem) }
        }
        viewModelScope.launch {
            missing.forEach { ingredientName ->
                repository.insertShoppingItem(
                    ShoppingItem(
                        name = ingredientName,
                        initialQuantity = 1,
                        weight = "piece",
                        emoji = "🛒",
                        imageRes = R.drawable.fridge_bg,
                        userId = currentLoggedInUser
                    )
                )
            }
        }
    }

    var selectedDiet by mutableStateOf("")
}