package com.example.a210036_nurainfatihah_drnazatulaini_project2.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class PantryRepository(private val database: PantryDatabase) {

    val allFoodItems: Flow<List<FoodItem>> = flowOf(emptyList())
    val allShoppingItems: Flow<List<ShoppingItem>> = flowOf(emptyList())
    val allPantryItems: Flow<List<PantryItem>> = flowOf(emptyList())

    // FoodItem
    fun getAllFoodItems(userId: String): Flow<List<FoodItem>> = database.foodItemDao().getAllFoodItems(userId)
    suspend fun insertFoodItem(foodItem: FoodItem) = database.foodItemDao().insertFoodItem(foodItem)
    suspend fun updateFoodItem(foodItem: FoodItem) = database.foodItemDao().updateFoodItem(foodItem)
    suspend fun deleteFoodItem(foodItem: FoodItem) = database.foodItemDao().deleteFoodItem(foodItem)

    // ShoppingItem
    fun getAllShoppingItems(userId: String): Flow<List<ShoppingItem>> = database.shoppingItemDao().getAllShoppingItems(userId)
    suspend fun insertShoppingItem(item: ShoppingItem) = database.shoppingItemDao().insertShoppingItem(item)
    suspend fun updateShoppingItem(item: ShoppingItem) = database.shoppingItemDao().updateShoppingItem(item)
    suspend fun deleteShoppingItem(item: ShoppingItem) = database.shoppingItemDao().deleteShoppingItem(item)

    // PantryItem
    fun getAllPantryItems(userId: String): Flow<List<PantryItem>> = database.pantryItemDao().getAllPantryItems(userId)
    suspend fun insertPantryItem(item: PantryItem) = database.pantryItemDao().insertPantryItem(item)
    suspend fun updatePantryItem(item: PantryItem) = database.pantryItemDao().updatePantryItem(item)
    suspend fun deletePantryItem(item: PantryItem) = database.pantryItemDao().deletePantryItem(item)

    // UserAccount
    suspend fun getUserAccount(userId: String): UserAccount? = database.userAccountDao().getUserAccount(userId)
    suspend fun insertUserAccount(user: UserAccount): Long = database.userAccountDao().insertUserAccount(user)

    // SavedRecipe (Phase 3 — local Room)
    fun getSavedRecipes(userId: String): Flow<List<SavedRecipe>> = database.savedRecipeDao().getSavedRecipes(userId)
    suspend fun insertSavedRecipe(recipe: SavedRecipe) = database.savedRecipeDao().insertSavedRecipe(recipe)
    suspend fun deleteSavedRecipe(recipe: SavedRecipe) = database.savedRecipeDao().deleteSavedRecipe(recipe)
    suspend fun isRecipeSaved(recipeId: String, userId: String): Boolean = database.savedRecipeDao().isRecipeSaved(recipeId, userId)
}