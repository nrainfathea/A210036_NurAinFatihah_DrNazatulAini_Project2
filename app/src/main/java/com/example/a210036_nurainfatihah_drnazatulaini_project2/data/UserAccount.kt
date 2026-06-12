package com.example.a210036_nurainfatihah_drnazatulaini_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.a210036_nurainfatihah_drnazatulaini_project2.R

@Entity(tableName = "user_accounts")
data class UserAccount(
    @PrimaryKey
    val userId: String, // Keep this static as the stable account ID reference
    val password: String,
    val displayName: String, // NEW COLUMN: For custom name changes
    val profileImageRes: Int = R.drawable.profile1
)