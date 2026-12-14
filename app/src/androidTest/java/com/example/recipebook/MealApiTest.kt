package com.example.recipebook

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.recipebook.data.remote.RetrofitClient
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MealApiTest {

    @Test
    fun searchChickenRecipesFromApi() {
        runBlocking {
            val response = RetrofitClient.apiService
                .searchMeals("chicken")

            val meals = response.meals

            assertNotNull("API should return meals", meals)

            assertTrue(
                "At least one chicken recipe should be returned",
                !meals.isNullOrEmpty()
            )

            meals?.forEach { meal ->
                println("API RECIPE: ${meal.strMeal}")
            }
        }
    }
}