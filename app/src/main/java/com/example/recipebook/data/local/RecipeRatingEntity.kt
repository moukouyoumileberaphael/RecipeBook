
package com.example.recipebook.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "recipe_ratings",
    primaryKeys = ["recipeId", "userEmail"],
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userEmail"])
    ]
)
data class RecipeRatingEntity(
    val recipeId: Int,
    val userEmail: String,
    val rating: Int,
    val ratedAt: Long = System.currentTimeMillis()
)
