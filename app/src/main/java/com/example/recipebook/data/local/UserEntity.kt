
package com.example.recipebook.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(

    @PrimaryKey
    val email: String,

    val passwordHash: String,

    val passwordSalt: String,

    val createdAt: Long = System.currentTimeMillis()
)
