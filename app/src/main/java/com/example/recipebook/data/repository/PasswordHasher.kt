
package com.example.recipebook.data.repository

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {

    private const val ITERATIONS = 210_000
    private const val KEY_LENGTH = 256
    private const val SALT_LENGTH = 16

    fun hashPassword(password: String): Pair<String, String> {

        val salt = ByteArray(SALT_LENGTH)
        SecureRandom().nextBytes(salt)

        val hash = generateHash(password, salt)

        return Pair(
            Base64.encodeToString(hash, Base64.NO_WRAP),
            Base64.encodeToString(salt, Base64.NO_WRAP)
        )
    }

    fun verifyPassword(
        password: String,
        storedHash: String,
        storedSalt: String
    ): Boolean {

        return try {
            val salt = Base64.decode(storedSalt, Base64.NO_WRAP)
            val expectedHash = Base64.decode(storedHash, Base64.NO_WRAP)
            val actualHash = generateHash(password, salt)

            MessageDigest.isEqual(expectedHash, actualHash)
        } catch (exception: Exception) {
            false
        }
    }

    private fun generateHash(
        password: String,
        salt: ByteArray
    ): ByteArray {

        val spec = PBEKeySpec(
            password.toCharArray(),
            salt,
            ITERATIONS,
            KEY_LENGTH
        )

        return try {
            SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded
        } finally {
            spec.clearPassword()
        }
    }
}
