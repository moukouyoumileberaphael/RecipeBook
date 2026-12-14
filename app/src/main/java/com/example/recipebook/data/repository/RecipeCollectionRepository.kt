
package com.example.recipebook.data.repository

import com.example.recipebook.data.local.CollectionRecipeDao
import com.example.recipebook.data.local.CollectionWithRecipes
import com.example.recipebook.data.local.RecipeCollectionDao
import com.example.recipebook.data.local.RecipeCollectionEntity
import kotlinx.coroutines.flow.Flow

class RecipeCollectionRepository(
    private val collectionDao: RecipeCollectionDao,
    private val collectionRecipeDao: CollectionRecipeDao
) {

    private fun normalizeEmail(email: String): String {
        val normalized = email.trim().lowercase()
        require(normalized.isNotBlank()) {
            "User email cannot be empty."
        }
        return normalized
    }

    fun getCollectionsForUser(
        userEmail: String,
        sortOption: String
    ): Flow<List<RecipeCollectionEntity>> {
        return collectionDao.getCollectionsForUser(
            userEmail = normalizeEmail(userEmail),
            sortOption = sortOption
        )
    }
    suspend fun createCollection(
        name: String,
        description: String,
        userEmail: String
    ): Long {

        val normalizedName = name.trim()

        require(normalizedName.isNotBlank()) {
            "Collection name cannot be empty."
        }

        require(normalizedName.length <= 50) {
            "Collection name cannot exceed 50 characters."
        }

        return collectionDao.insertCollection(
            RecipeCollectionEntity(
                name = normalizedName,
                description = description.trim(),
                ownerEmail = normalizeEmail(userEmail)
            )
        )
    }

    suspend fun getCollectionById(
        collectionId: Int,
        userEmail: String
    ): RecipeCollectionEntity? {
        return collectionDao.getCollectionById(
            collectionId,
            normalizeEmail(userEmail)
        )
    }

    suspend fun updateCollection(
        collection: RecipeCollectionEntity,
        userEmail: String
    ) {

        val email = normalizeEmail(userEmail)

        require(collection.name.isNotBlank()) {
            "Collection name cannot be empty."
        }

        require(collection.name.trim().length <= 50) {
            "Collection name cannot exceed 50 characters."
        }

        require(collection.ownerEmail.trim().lowercase() == email) {
            "You cannot update another user's collection."
        }

        val existing = collectionDao.getCollectionById(
            collection.id,
            email
        )

        require(existing != null) {
            "Collection not found or access denied."
        }

        collectionDao.updateCollection(
            collection.copy(
                name = collection.name.trim(),
                description = collection.description.trim(),
                ownerEmail = email
            )
        )
    }

    suspend fun deleteCollection(
        collectionId: Int,
        userEmail: String
    ) {
        collectionDao.deleteCollection(
            collectionId,
            normalizeEmail(userEmail)
        )
    }

    suspend fun getCollectionCount(
        userEmail: String
    ): Int {
        return collectionDao.getCollectionCount(
            normalizeEmail(userEmail)
        )
    }

    suspend fun addRecipeToCollection(
        collectionId: Int,
        recipeId: Int,
        userEmail: String
    ) {
        require(recipeId > 0) {
            "Recipe must be saved before adding it to a collection."
        }

        collectionRecipeDao.addRecipeToCollectionForUser(
            collectionId = collectionId,
            recipeId = recipeId,
            userEmail = normalizeEmail(userEmail)
        )
    }

    suspend fun removeRecipeFromCollection(
        collectionId: Int,
        recipeId: Int,
        userEmail: String
    ) {
        collectionRecipeDao.removeRecipeFromCollectionForUser(
            collectionId = collectionId,
            recipeId = recipeId,
            userEmail = normalizeEmail(userEmail)
        )
    }

    fun getCollectionWithRecipes(
        collectionId: Int,
        userEmail: String
    ): Flow<CollectionWithRecipes?> {
        return collectionRecipeDao.getCollectionWithRecipes(
            collectionId = collectionId,
            userEmail = normalizeEmail(userEmail)
        )
    }


    suspend fun getRecipeCount(
        collectionId: Int
    ): Int {
        return collectionRecipeDao.getRecipeCount(collectionId)
    }
    suspend fun getRecipeCountInCollection(collectionId: Int): Int {
        return collectionDao.getRecipeCountInCollection(collectionId)
    }
    suspend fun isRecipeInCollection(
        collectionId: Int,
        recipeId: Int
    ): Boolean {
        return collectionRecipeDao.isRecipeInCollection(
            collectionId,
            recipeId
        )
    }
}
