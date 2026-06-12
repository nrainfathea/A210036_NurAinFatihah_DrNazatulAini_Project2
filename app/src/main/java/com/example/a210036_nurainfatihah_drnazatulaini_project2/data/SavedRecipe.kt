package com.example.a210036_nurainfatihah_drnazatulaini_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_recipes")
data class SavedRecipe(
    @PrimaryKey val recipeId: String,   // Firestore doc ID or Spoonacular ID
    val userId: String,
    val title: String,
    val authorName: String,             // "Community" or username
    val ingredients: String,            // comma-separated ingredient list
    val instructions: String,
    val emoji: String = "🍽️",
    val source: String = "community",   // "community" or "internet"
    val savedAt: Long = System.currentTimeMillis()
)