
package com.example.recipebook.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeCollectionDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCollection(
        collection: RecipeCollectionEntity
    ): Long

    @Query("""
        SELECT * FROM recipe_collections
        WHERE ownerEmail = :userEmail
        ORDER BY
            CASE
                WHEN :sortOption = 'Newest First'
                THEN createdAt
            END DESC,
            CASE
                WHEN :sortOption = 'Oldest First'
                THEN createdAt
            END ASC,
            CASE
                WHEN :sortOption = 'Name (A–Z)'
                THEN LOWER(name)
            END ASC,
            CASE
                WHEN :sortOption = 'Most Recipes'
                THEN (
                    SELECT COUNT(*)
                    FROM collection_recipe_cross_ref
                    WHERE collectionId = recipe_collections.id
                )
            END DESC,
            createdAt DESC
    """)
    fun getCollectionsForUser(
        userEmail: String,
        sortOption: String
    ): Flow<List<RecipeCollectionEntity>>

    @Query("""
        SELECT * FROM recipe_collections
        WHERE id = :collectionId
        AND ownerEmail = :userEmail
        LIMIT 1
    """)
    suspend fun getCollectionById(
        collectionId: Int,
        userEmail: String
    ): RecipeCollectionEntity?

    @Update
    suspend fun updateCollection(
        collection: RecipeCollectionEntity
    )

    @Query("""
        DELETE FROM recipe_collections
        WHERE id = :collectionId
        AND ownerEmail = :userEmail
    """)
    suspend fun deleteCollection(
        collectionId: Int,
        userEmail: String
    )

    @Query("""
        SELECT COUNT(*) FROM recipe_collections
        WHERE ownerEmail = :userEmail
    """)
    suspend fun getCollectionCount(
        userEmail: String
    ): Int

    @Query("""
        SELECT COUNT(*)
        FROM collection_recipe_cross_ref
        WHERE collectionId = :collectionId
    """)
    suspend fun getRecipeCountInCollection(
        collectionId: Int
    ): Int
}
