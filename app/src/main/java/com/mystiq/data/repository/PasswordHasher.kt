
package com.mystiq.data.repository

import android.util.Base64
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class PasswordCredentials(
    val passwordHash: String,
    val passwordSalt: String
)

object PasswordHasher {

    private const val ITERATIONS = 210_000
    private const val KEY_LENGTH = 256
    private const val SALT_LENGTH = 16

    fun createCredentials(password: String): PasswordCredentials {
        val salt = ByteArray(SALT_LENGTH)
        SecureRandom().nextBytes(salt)

        val saltString = Base64.encodeToString(
            salt,
            Base64.NO_WRAP
        )

        val hash = hashPassword(password, salt)

        return PasswordCredentials(
            passwordHash = hash,
            passwordSalt = saltString
        )
    }

    fun verifyPassword(
        password: String,
        storedHash: String,
        storedSalt: String
    ): Boolean {

        val salt = Base64.decode(
            storedSalt,
            Base64.NO_WRAP
        )

        val calculatedHash = hashPassword(password, salt)

        return calculatedHash == storedHash
    }

    private fun hashPassword(
        password: String,
        salt: ByteArray
    ): String {

        val spec = PBEKeySpec(
            password.toCharArray(),
            salt,
            ITERATIONS,
            KEY_LENGTH
        )

        return try {
            val secretKeyFactory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")

            val hash = secretKeyFactory.generateSecret(spec).encoded

            Base64.encodeToString(
                hash,
                Base64.NO_WRAP
            )
        } finally {
            spec.clearPassword()
        }
    }
}
