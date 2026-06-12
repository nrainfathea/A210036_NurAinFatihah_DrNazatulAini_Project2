package com.example.a210036_nurainfatihah_drnazatulaini_project2.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FoodItem::class,
        PantryItem::class,
        ShoppingItem::class,
        UserAccount::class,
        SavedRecipe::class   // Phase 3: locally saved recipes
    ],
    version = 6,             // bumped from 5 → 6 for new SavedRecipe table
    exportSchema = false
)
abstract class PantryDatabase : RoomDatabase() {

    abstract fun foodItemDao(): FoodItemDao
    abstract fun shoppingItemDao(): ShoppingItemDao
    abstract fun pantryItemDao(): PantryItemDao
    abstract fun userAccountDao(): UserAccountDao
    abstract fun savedRecipeDao(): SavedRecipeDao  // Phase 3

    companion object {
        @Volatile
        private var INSTANCE: PantryDatabase? = null

        fun getDatabase(context: Context): PantryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PantryDatabase::class.java,
                    "thea_pantry_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}