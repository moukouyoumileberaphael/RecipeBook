
package com.example.recipebook.data.repository
import com.example.recipebook.data.local.RecipeRatingSummary
import com.example.recipebook.data.local.RecipeRatingDao
import com.example.recipebook.data.local.RecipeRatingEntity
import kotlinx.coroutines.flow.Flow

class RecipeRatingRepository(
    private val ratingDao: RecipeRatingDao
) {

    // Save or update a user's rating
    suspend fun rateRecipe(
        recipeId: Int,
        userEmail: String,
        rating: Int
    ) {
        require(rating in 1..5) {
            "Rating must be between 1 and 5 stars."
        }

        val normalizedEmail = userEmail.trim().lowercase()

        require(normalizedEmail.isNotBlank()) {
            "User email cannot be empty."
        }

        ratingDao.saveRating(
            RecipeRatingEntity(
                recipeId = recipeId,
                userEmail = normalizedEmail,
                rating = rating
            )
        )
    }

    // Get the current user's rating
    suspend fun getUserRating(
        recipeId: Int,
        userEmail: String
    ): RecipeRatingEntity? {
        return ratingDao.getUserRating(
            recipeId,
            userEmail.trim().lowercase()
        )
    }

    // Observe all ratings for a recipe
    fun getRatingsForRecipe(
        recipeId: Int
    ): Flow<List<RecipeRatingEntity>> {
        return ratingDao.getRatingsForRecipe(recipeId)
    }

    // Observe average rating
    fun getAverageRating(
        recipeId: Int
    ): Flow<Double?> {
        return ratingDao.getAverageRating(recipeId)
    }

    // Observe number of ratings
    fun getRatingCount(
        recipeId: Int
    ): Flow<Int> {
        return ratingDao.getRatingCount(recipeId)
    }

    // Remove a user's rating
    suspend fun deleteRating(
        recipeId: Int,
        userEmail: String
    ) {
        ratingDao.deleteRating(
            recipeId,
            userEmail.trim().lowercase()
        )
    }
    fun getAllRatingSummaries(): Flow<List<RecipeRatingSummary>> =
        ratingDao.getAllRatingSummaries()
}
