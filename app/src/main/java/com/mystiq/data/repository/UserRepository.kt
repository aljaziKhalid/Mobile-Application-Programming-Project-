
package com.mystiq.data.repository

import androidx.room.withTransaction
import com.mystiq.data.local.MystiqDatabase
import com.mystiq.data.local.dao.UserDao
import com.mystiq.data.local.dao.UserProfileDao
import com.mystiq.data.local.entity.UserEntity
import com.mystiq.data.local.entity.UserProfileEntity
import kotlinx.coroutines.flow.first

class UserRepository(
    private val database: MystiqDatabase,
    private val userDao: UserDao,
    private val userProfileDao: UserProfileDao
) {

    suspend fun registerUser(
        fullName: String,
        username: String,
        email: String,
        password: String
    ): Result<Long> {

        return try {
            val normalizedEmail = email.trim().lowercase()

            val userId = database.withTransaction {

                // Check whether email already exists
                val existingUser = userDao.getUserByEmail(normalizedEmail)

                if (existingUser != null) {
                    throw IllegalArgumentException("Email already exists")
                }

                // Generate password hash and salt
                val credentials = PasswordHasher.createCredentials(password)

                // Create user
                val newUser = UserEntity(
                    username = username.trim(),
                    email = normalizedEmail,
                    passwordHash = credentials.passwordHash,
                    passwordSalt = credentials.passwordSalt
                )

                val insertedUserId = userDao.insertUser(newUser)

                // Create user profile
                val profile = UserProfileEntity(
                    userId = insertedUserId,
                    fullName = fullName.trim()
                )

                userProfileDao.insertProfile(profile)

                insertedUserId
            }

            Result.success(userId)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginUser(
        email: String,
        password: String
    ): UserEntity? {

        val normalizedEmail = email.trim().lowercase()

        val user = userDao.getUserByEmail(normalizedEmail)
            ?: return null

        val isPasswordCorrect = PasswordHasher.verifyPassword(
            password = password,
            storedHash = user.passwordHash,
            storedSalt = user.passwordSalt
        )

        return if (isPasswordCorrect) user else null
    }
    suspend fun updateProfileChoices(
        userId: Long,
        gender: String?,
        bodyShape: String?
    ) {
        val profile = userProfileDao
            .getProfileByUserId(userId)
            .first()
            ?: throw IllegalStateException("User profile not found")

        userProfileDao.updateProfile(
            profile.copy(
                gender = gender?.takeIf { it.isNotBlank() } ?: profile.gender,
                bodyShape = bodyShape?.takeIf { it.isNotBlank() } ?: profile.bodyShape
            )
        )
    }
}
