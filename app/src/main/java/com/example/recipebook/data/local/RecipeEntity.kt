
package com.example.recipebook.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class RecipeEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,
    val category: String,
    val imageUrl: String,
    val preparationTime: String,

    @ColumnInfo(defaultValue = "0")
    val isFavorite: Boolean = false,

    @ColumnInfo(defaultValue = "''")
    val description: String = "",

    @ColumnInfo(defaultValue = "''")
    val ingredients: String = "",

    @ColumnInfo(defaultValue = "''")
    val instructions: String = "",

    @ColumnInfo(defaultValue = "NULL")
    val ownerEmail: String? = null
)
