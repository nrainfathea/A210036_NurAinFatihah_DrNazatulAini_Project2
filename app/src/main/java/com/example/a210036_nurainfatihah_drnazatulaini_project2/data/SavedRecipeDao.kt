package com.example.a210036_nurainfatihah_drnazatulaini_project2.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedRecipeDao {

    @Query("SELECT * FROM saved_recipes WHERE userId = :userId ORDER BY savedAt DESC")
    fun getSavedRecipes(userId: String): Flow<List<SavedRecipe>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedRecipe(recipe: SavedRecipe)

    @Delete
    suspend fun deleteSavedRecipe(recipe: SavedRecipe)

    @Query("SELECT EXISTS(SELECT 1 FROM saved_recipes WHERE recipeId = :recipeId AND userId = :userId)")
    suspend fun isRecipeSaved(recipeId: String, userId: String): Boolean
}