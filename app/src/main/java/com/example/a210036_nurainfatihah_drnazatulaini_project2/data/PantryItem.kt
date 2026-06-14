package com.example.a210036_nurainfatihah_drnazatulaini_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pantry_items")
data class PantryItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val count: Int,
    val icon: String,
    val imageRes: Int?,
    val userId: String
)