
package com.example.recipebook.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeRatingDao {

    // Save a rating or update an existing user's rating
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveRating(rating: RecipeRatingEntity)

    // Get the current user's rating for a recipe
    @Query("""
        SELECT * FROM recipe_ratings
        WHERE recipeId = :recipeId
        AND userEmail = :userEmail
        LIMIT 1
    """)
    suspend fun getUserRating(
        recipeId: Int,
        userEmail: String
    ): RecipeRatingEntity?

    // Observe all ratings for a recipe
    @Query("""
        SELECT * FROM recipe_ratings
        WHERE recipeId = :recipeId
        ORDER BY ratedAt DESC
    """)
    fun getRatingsForRecipe(
        recipeId: Int
    ): Flow<List<RecipeRatingEntity>>

    // Calculate average rating
    @Query("""
        SELECT AVG(rating)
        FROM recipe_ratings
        WHERE recipeId = :recipeId
    """)
    fun getAverageRating(
        recipeId: Int
    ): Flow<Double?>

    // Count ratings
    @Query("""
        SELECT COUNT(*)
        FROM recipe_ratings
        WHERE recipeId = :recipeId
    """)
    fun getRatingCount(
        recipeId: Int
    ): Flow<Int>

    // Delete a user's rating
    @Query("""
        DELETE FROM recipe_ratings
        WHERE recipeId = :recipeId
        AND userEmail = :userEmail
    """)
    suspend fun deleteRating(
        recipeId: Int,
        userEmail: String
    )
    @Query("""
    SELECT
        recipeId,
        AVG(rating) AS averageRating,
        COUNT(*) AS ratingCount
    FROM recipe_ratings
    GROUP BY recipeId
""")
    fun getAllRatingSummaries(): Flow<List<RecipeRatingSummary>>
}
