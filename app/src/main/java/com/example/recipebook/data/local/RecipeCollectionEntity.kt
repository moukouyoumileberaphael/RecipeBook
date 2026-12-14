
package com.example.recipebook.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "recipe_collections",
    indices = [
        Index(
            value = ["ownerEmail", "name"],
            unique = true
        )
    ]
)
data class RecipeCollectionEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,

    val description: String = "",

    val ownerEmail: String,

    val createdAt: Long = System.currentTimeMillis()
)
