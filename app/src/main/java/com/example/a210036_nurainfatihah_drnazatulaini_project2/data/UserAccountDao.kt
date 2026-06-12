package com.example.a210036_nurainfatihah_drnazatulaini_project2.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserAccountDao {

    // ambil data user berdasarkan userId untuk Login
    @Query("SELECT * FROM user_accounts WHERE userId = :userId LIMIT 1")
    suspend fun getUserAccount(userId: String): UserAccount?

    // FIXED: Changed from IGNORE to REPLACE so profile updates overwrite old data safely
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserAccount(user: UserAccount): Long
}