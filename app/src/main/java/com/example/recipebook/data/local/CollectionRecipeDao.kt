
package com.example.recipebook.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Junction
import androidx.room.Relation
import androidx.room.Embedded
import kotlinx.coroutines.flow.Flow

data class CollectionWithRecipes(

    @Embedded
    val collection: RecipeCollectionEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = CollectionRecipeCrossRef::class,
            parentColumn = "collectionId",
            entityColumn = "recipeId"
        )
    )
    val recipes: List<RecipeEntity>
)

@Dao
interface CollectionRecipeDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addRecipeToCollection(
        crossRef: CollectionRecipeCrossRef
    )
    @Query("""
    INSERT OR IGNORE INTO collection_recipe_cross_ref
    (collectionId, recipeId)
    SELECT :collectionId, :recipeId
    WHERE EXISTS (
        SELECT 1 FROM recipe_collections
        WHERE id = :collectionId
        AND ownerEmail = :userEmail
    )
    AND EXISTS (
        SELECT 1 FROM recipes
        WHERE id = :recipeId
        AND (ownerEmail IS NULL OR ownerEmail = :userEmail)
    )
""")
    suspend fun addRecipeToCollectionForUser(
        collectionId: Int,
        recipeId: Int,
        userEmail: String
    )

    @Query("""
    DELETE FROM collection_recipe_cross_ref
    WHERE collectionId = :collectionId
    AND recipeId = :recipeId
    AND EXISTS (
        SELECT 1 FROM recipe_collections
        WHERE id = :collectionId
        AND ownerEmail = :userEmail
    )
""")
    suspend fun removeRecipeFromCollectionForUser(
        collectionId: Int,
        recipeId: Int,
        userEmail: String
    )
    @Query("""
        DELETE FROM collection_recipe_cross_ref
        WHERE collectionId = :collectionId
        AND recipeId = :recipeId
    """)
    suspend fun removeRecipeFromCollection(
        collectionId: Int,
        recipeId: Int
    )

    @Transaction
    @Query("""
        SELECT * FROM recipe_collections
        WHERE id = :collectionId
        AND ownerEmail = :userEmail
        LIMIT 1
    """)
    fun getCollectionWithRecipes(
        collectionId: Int,
        userEmail: String
    ): Flow<CollectionWithRecipes?>

    @Query("""
        SELECT COUNT(*) FROM collection_recipe_cross_ref
        WHERE collectionId = :collectionId
    """)
    suspend fun getRecipeCount(
        collectionId: Int
    ): Int

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM collection_recipe_cross_ref
            WHERE collectionId = :collectionId
            AND recipeId = :recipeId
        )
    """)
    suspend fun isRecipeInCollection(
        collectionId: Int,
        recipeId: Int
    ): Boolean
}
