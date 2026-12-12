package com.mystiq.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mystiq.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow
@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    suspend fun getUserById(userId: Long): UserEntity?

    // Used by the User Info screen. Fails if another user already has this email (unique index).
    @Query("UPDATE users SET email = :email WHERE userId = :userId")
    suspend fun updateEmail(userId: Long, email: String)
    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    fun observeUserById(userId: Long): Flow<UserEntity?>
}