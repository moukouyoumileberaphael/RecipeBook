
package com.example.recipebook.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {

    // Retrieve all recipes, ordered alphabetically
    @Query("SELECT * FROM recipes ORDER BY name ASC")
    fun getAllRecipes(): Flow<List<RecipeEntity>>

    // Retrieve a recipe by its ID
    @Query("SELECT * FROM recipes WHERE id = :recipeId")
    suspend fun getRecipeById(recipeId: Int): RecipeEntity?
    @Query("SELECT * FROM recipes WHERE name = :recipeName LIMIT 1")
    suspend fun getRecipeByName(recipeName: String): RecipeEntity?

    // Retrieve favorite recipes
    @Query("SELECT * FROM recipes WHERE isFavorite = 1 ORDER BY name ASC")
    fun getFavoriteRecipes(): Flow<List<RecipeEntity>>

    // Update the favorite status of a recipe
    @Query("UPDATE recipes SET isFavorite = :favorite WHERE id = :recipeId")
    suspend fun updateFavoriteStatus(
        recipeId: Int,
        favorite: Boolean
    )

    // Insert a single recipe
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: RecipeEntity)

    // Insert multiple recipes
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipes(recipes: List<RecipeEntity>)

    // Update an existing recipe
    @Update
    suspend fun updateRecipe(recipe: RecipeEntity)

    // Delete a recipe
    @Delete
    suspend fun deleteRecipe(recipe: RecipeEntity)

    // Delete all recipes
    @Query("DELETE FROM recipes")
    suspend fun deleteAllRecipes()
    @Query("""
    SELECT * FROM recipes
    WHERE ownerEmail IS NULL OR ownerEmail = :email
    ORDER BY name ASC
""")
    fun getRecipesForUser(email: String): Flow<List<RecipeEntity>>

    @Query("""
    SELECT * FROM recipes
    WHERE (ownerEmail IS NULL OR ownerEmail = :email)
    AND isFavorite = 1
    ORDER BY name ASC
""")
    fun getFavoriteRecipesForUser(email: String): Flow<List<RecipeEntity>>

    @Query("""
    SELECT * FROM recipes
    WHERE ownerEmail = :email
    ORDER BY name ASC
""")
    fun getPersonalRecipes(email: String): Flow<List<RecipeEntity>>
    @Query("""
    SELECT * FROM recipes
    WHERE id = :recipeId
    AND ownerEmail = :email
    LIMIT 1
""")
    suspend fun getPersonalRecipeById(
        recipeId: Int,
        email: String
    ): RecipeEntity?

    @Query("""
    DELETE FROM recipes
    WHERE id = :recipeId
    AND ownerEmail = :email
""")
    suspend fun deletePersonalRecipe(
        recipeId: Int,
        email: String
    )
}
