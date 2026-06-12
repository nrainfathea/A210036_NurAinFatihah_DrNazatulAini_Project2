package com.example.a210036_nurainfatihah_drnazatulaini_project2.data

import androidx.annotation.DrawableRes
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shopping_items")
data class ShoppingItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val initialQuantity: Int,
    val weight: String,
    val emoji: String,
    @DrawableRes val imageRes: Int,
    val userId: String
)