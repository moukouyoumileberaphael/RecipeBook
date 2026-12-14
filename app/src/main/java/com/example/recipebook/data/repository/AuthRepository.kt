
package com.example.recipebook.data.repository

import com.example.recipebook.data.local.UserDao
import com.example.recipebook.data.local.UserEntity

class AuthRepository(
    private val userDao: UserDao
) {

    // Check whether an account exists
    suspend fun accountExists(email: String): Boolean {
        return userDao.getUserByEmail(
            email.trim().lowercase()
        ) != null
    }

    // Register a new user
    suspend fun register(
        email: String,
        password: String
    ): Result<Unit> {

        val normalizedEmail = email.trim().lowercase()

        if (normalizedEmail.isBlank()) {
            return Result.failure(
                IllegalArgumentException("Email is required.")
            )
        }

        if (password.length < 8) {
            return Result.failure(
                IllegalArgumentException(
                    "Password must contain at least 8 characters."
                )
            )
        }

        return try {
            val existingUser =
                userDao.getUserByEmail(normalizedEmail)

            if (existingUser != null) {
                return Result.failure(
                    IllegalArgumentException(
                        "An account with this email already exists."
                    )
                )
            }

            val (passwordHash, passwordSalt) =
                PasswordHasher.hashPassword(password)

            userDao.registerUser(
                UserEntity(
                    email = normalizedEmail,
                    passwordHash = passwordHash,
                    passwordSalt = passwordSalt
                )
            )

            Result.success(Unit)

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    // Login an existing user
    suspend fun login(
        email: String,
        password: String
    ): Result<UserEntity> {

        val normalizedEmail = email.trim().lowercase()

        if (normalizedEmail.isBlank() || password.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    "Email and password are required."
                )
            )
        }

        return try {
            val user = userDao.getUserByEmail(normalizedEmail)

            if (user == null) {
                return Result.failure(
                    IllegalArgumentException(
                        "Invalid email or password."
                    )
                )
            }

            val passwordIsValid = PasswordHasher.verifyPassword(
                password = password,
                storedHash = user.passwordHash,
                storedSalt = user.passwordSalt
            )

            if (!passwordIsValid) {
                Result.failure(
                    IllegalArgumentException(
                        "Invalid email or password."
                    )
                )
            } else {
                Result.success(user)
            }

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
