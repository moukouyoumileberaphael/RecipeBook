
package com.example.recipebook.data.remote

import com.example.recipebook.data.local.RecipeEntity

fun MealDto.toRecipeEntity(): RecipeEntity {

    val ingredients = listOf(
        strIngredient1 to strMeasure1,
        strIngredient2 to strMeasure2,
        strIngredient3 to strMeasure3,
        strIngredient4 to strMeasure4,
        strIngredient5 to strMeasure5,
        strIngredient6 to strMeasure6,
        strIngredient7 to strMeasure7,
        strIngredient8 to strMeasure8,
        strIngredient9 to strMeasure9,
        strIngredient10 to strMeasure10,
        strIngredient11 to strMeasure11,
        strIngredient12 to strMeasure12,
        strIngredient13 to strMeasure13,
        strIngredient14 to strMeasure14,
        strIngredient15 to strMeasure15,
        strIngredient16 to strMeasure16,
        strIngredient17 to strMeasure17,
        strIngredient18 to strMeasure18,
        strIngredient19 to strMeasure19,
        strIngredient20 to strMeasure20
    ).mapNotNull { (ingredient, measure) ->

        val ingredientName = ingredient?.trim().orEmpty()
        val quantity = measure?.trim().orEmpty()

        if (ingredientName.isNotEmpty()) {
            if (quantity.isNotEmpty()) {
                "$ingredientName - $quantity"
            } else {
                ingredientName
            }
        } else {
            null
        }
    }

    return RecipeEntity(
        id = 0,
        name = strMeal ?: "Unknown Recipe",
        category = strCategory ?: "Other",
        imageUrl = strMealThumb ?: "",
        preparationTime = "Not specified",
        isFavorite = false,
        description = strArea?.let {
            "Cuisine: $it"
        } ?: "",
        ingredients = ingredients.joinToString("\n"),
        instructions = strInstructions
            ?.replace("\r\n", "\n")
            ?.trim()
            ?: ""
    )
}
