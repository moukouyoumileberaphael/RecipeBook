
package com.example.recipebook.data.repository

import com.example.recipebook.data.local.RecipeDao
import com.example.recipebook.data.local.RecipeEntity
import com.example.recipebook.data.remote.RetrofitClient
import com.example.recipebook.data.remote.toRecipeEntity
import kotlinx.coroutines.flow.Flow

class RecipeRepository(
    private val recipeDao: RecipeDao
) {

    // ==========================================
    // PERSONAL RECIPE MANAGEMENT
    // ==========================================

    // Add a personal recipe for the logged-in user
    suspend fun addPersonalRecipe(
        recipe: RecipeEntity,
        email: String
    ) {
        val normalizedEmail = email.trim().lowercase()

        recipeDao.insertRecipe(
            recipe.copy(
                id = 0,
                ownerEmail = normalizedEmail
            )
        )
    }

    // Update a personal recipe only if it belongs to the user
    suspend fun updatePersonalRecipe(
        recipe: RecipeEntity,
        email: String
    ): Boolean {
        val normalizedEmail = email.trim().lowercase()

        val existingRecipe = recipeDao.getPersonalRecipeById(
            recipe.id,
            normalizedEmail
        ) ?: return false

        recipeDao.updateRecipe(
            recipe.copy(
                ownerEmail = existingRecipe.ownerEmail
            )
        )

        return true
    }

    // Delete a personal recipe only if it belongs to the user
    suspend fun deletePersonalRecipe(
        recipeId: Int,
        email: String
    ): Boolean {
        val normalizedEmail = email.trim().lowercase()

        val existingRecipe = recipeDao.getPersonalRecipeById(
            recipeId,
            normalizedEmail
        ) ?: return false

        recipeDao.deletePersonalRecipe(
            existingRecipe.id,
            normalizedEmail
        )

        return true
    }

    // Retrieve only recipes created by a specific user
    fun getPersonalRecipes(
        email: String
    ): Flow<List<RecipeEntity>> {
        return recipeDao.getPersonalRecipes(
            email.trim().lowercase()
        )
    }

    // ==========================================
    // GENERAL RECIPE RETRIEVAL
    // ==========================================

    // Retrieve all recipes
    fun getAllRecipes(): Flow<List<RecipeEntity>> =
        recipeDao.getAllRecipes()

    // Retrieve all favorite recipes
    fun getFavoriteRecipes(): Flow<List<RecipeEntity>> =
        recipeDao.getFavoriteRecipes()

    // Retrieve recipes visible to a specific user
    fun getRecipesForUser(
        email: String
    ): Flow<List<RecipeEntity>> =
        recipeDao.getRecipesForUser(email.trim().lowercase())

    // Retrieve favorite recipes visible to a specific user
    fun getFavoriteRecipesForUser(
        email: String
    ): Flow<List<RecipeEntity>> =
        recipeDao.getFavoriteRecipesForUser(email.trim().lowercase())

    // Retrieve a recipe by ID
    suspend fun getRecipeById(
        id: Int
    ): RecipeEntity? =
        recipeDao.getRecipeById(id)

    // ==========================================
    // GENERAL DATABASE OPERATIONS
    // ==========================================

    // Insert multiple recipes
    suspend fun insertRecipes(
        recipes: List<RecipeEntity>
    ) {
        recipeDao.insertRecipes(recipes)
    }

    // Insert a single recipe
    suspend fun insertRecipe(
        recipe: RecipeEntity
    ) {
        recipeDao.insertRecipe(recipe)
    }

    // Update an existing recipe
    suspend fun updateRecipe(
        recipe: RecipeEntity
    ) {
        recipeDao.updateRecipe(recipe)
    }

    // Delete a recipe
    suspend fun deleteRecipe(
        recipe: RecipeEntity
    ) {
        recipeDao.deleteRecipe(recipe)
    }

    // Update favorite status
    suspend fun updateFavoriteStatus(
        recipeId: Int,
        favorite: Boolean
    ) {
        recipeDao.updateFavoriteStatus(recipeId, favorite)
    }

    // ==========================================
    // ONLINE RECIPE SEARCH
    // ==========================================

    // Search recipes from TheMealDB API
    suspend fun searchOnlineRecipes(
        mealName: String
    ): List<RecipeEntity> {

        val response = RetrofitClient.apiService.searchMeals(mealName)

        return response.meals
            ?.map { meal ->
                meal.toRecipeEntity()
            }
            ?: emptyList()
    }

    // ==========================================
    // IMPORT ONLINE RECIPES INTO ROOM
    // ==========================================

    suspend fun importOnlineRecipes(
        recipes: List<RecipeEntity>
    ) {
        recipes.forEach { onlineRecipe ->

            val existingRecipe =
                recipeDao.getRecipeByName(onlineRecipe.name)

            if (existingRecipe != null) {

                recipeDao.updateRecipe(
                    onlineRecipe.copy(
                        id = existingRecipe.id,
                        isFavorite = existingRecipe.isFavorite
                    )
                )

            } else {

                recipeDao.insertRecipe(onlineRecipe)
            }
        }
    }
}
