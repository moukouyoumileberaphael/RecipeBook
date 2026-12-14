
package com.example.recipebook.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "collection_recipe_cross_ref",
    primaryKeys = ["collectionId", "recipeId"],
    foreignKeys = [
        ForeignKey(
            entity = RecipeCollectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["collectionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["recipeId"])
    ]
)
data class CollectionRecipeCrossRef(
    val collectionId: Int,
    val recipeId: Int
)
