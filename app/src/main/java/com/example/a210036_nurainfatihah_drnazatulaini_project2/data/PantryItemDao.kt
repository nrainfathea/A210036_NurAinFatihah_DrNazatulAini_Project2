package com.example.a210036_nurainfatihah_drnazatulaini_project2.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PantryItemDao {

    // Isolate by userId so users only see their custom storage zones
    @Query("SELECT * FROM pantry_items WHERE userId = :userId")
    fun getAllPantryItems(userId: String): Flow<List<PantryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPantryItem(item: PantryItem)

    @Update
    suspend fun updatePantryItem(item: PantryItem)

    @Delete
    suspend fun deletePantryItem(item: PantryItem)
}