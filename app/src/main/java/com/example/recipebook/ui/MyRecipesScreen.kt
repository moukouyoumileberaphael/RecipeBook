
package com.example.recipebook.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.activity.compose.BackHandler
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.recipebook.data.local.RecipeEntity
import com.example.recipebook.data.repository.RecipeRepository
import com.example.recipebook.data.repository.RecipeRatingRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyRecipesScreen(
    repository: RecipeRepository,
    ratingRepository: RecipeRatingRepository,
    userEmail: String,
    onBackClick: () -> Unit,
    onAddRecipeClick: () -> Unit,
    onEditRecipeClick: (RecipeEntity) -> Unit,
    onRecipeClick: (RecipeEntity) -> Unit
) {
    BackHandler {
        onBackClick()
    }

    // OBSERVE PERSONAL RECIPES

    val recipes by repository
        .getPersonalRecipes(userEmail)
        .collectAsState(initial = emptyList())

    val coroutineScope = rememberCoroutineScope()

    var recipeToDelete by remember {
        mutableStateOf<RecipeEntity?>(null)
    }

    var isDeleting by remember {
        mutableStateOf(false)
    }

    Scaffold(

        // TOP BAR

        topBar = {
            TopAppBar(
                title = {
                    Text("My Recipes")
                },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("← Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = onAddRecipeClick
                    ) {
                        Text("+ Add")
                    }
                }
            )
        }

    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {

            Text(
                text = "Your Personal Collection",
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = "Manage the recipes you have created.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // EMPTY STATE

            if (recipes.isEmpty()) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "🍳",
                            style = MaterialTheme.typography.displayLarge
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "No Personal Recipes Yet",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(
                            text = "Create your first recipe to get started.",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(onClick = onAddRecipeClick) {
                            Text("Create My First Recipe")
                        }
                    }
                }

            } else {

                // PERSONAL RECIPE COUNT

                Text(
                    text = "${recipes.size} personal recipe(s)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(12.dp))

                // PERSONAL RECIPE LIST

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    items(
                        items = recipes,
                        key = { recipe -> recipe.id }
                    ) { recipe ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor =
                                    MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {

                                // RECIPE IMAGE

                                AsyncImage(
                                    model = recipe.imageUrl,
                                    contentDescription = recipe.name,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp)
                                )

                                Spacer(
                                    modifier = Modifier.height(8.dp)
                                )

                                // RECIPE NAME

                                Text(
                                    text = recipe.name,
                                    style = MaterialTheme.typography.titleLarge
                                )

                                // CATEGORY

                                Text(
                                    text = recipe.category,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                // PREPARATION TIME

                                Text(
                                    text = "⏱ ${recipe.preparationTime}",
                                    style = MaterialTheme.typography.bodySmall
                                )

                                Spacer(
                                    modifier = Modifier.height(6.dp)
                                )

                                // RECIPE RATING

                                PersonalRecipeCardRating(
                                    recipeId = recipe.id,
                                    ratingRepository = ratingRepository
                                )

                                Spacer(
                                    modifier = Modifier.height(12.dp)
                                )

                                // VIEW RECIPE BUTTON

                                Button(
                                    onClick = {
                                        onRecipeClick(recipe)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("View Recipe")
                                }

                                // EDIT AND DELETE BUTTONS

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {

                                    OutlinedButton(
                                        onClick = {
                                            onEditRecipeClick(recipe)
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Edit")
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            recipeToDelete = recipe
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Delete")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // DELETE CONFIRMATION DIALOG

    recipeToDelete?.let { recipe ->

        AlertDialog(

            onDismissRequest = {
                if (!isDeleting) {
                    recipeToDelete = null
                }
            },

            title = {
                Text("Delete Recipe?")
            },

            text = {
                Text(
                    "Are you sure you want to delete \"${recipe.name}\"? " +
                            "This action cannot be undone."
                )
            },

            confirmButton = {

                TextButton(
                    enabled = !isDeleting,
                    onClick = {
                        coroutineScope.launch {

                            isDeleting = true

                            repository.deletePersonalRecipe(
                                recipeId = recipe.id,
                                email = userEmail
                            )

                            isDeleting = false
                            recipeToDelete = null
                        }
                    }
                ) {

                    if (isDeleting) {
                        CircularProgressIndicator()
                    } else {
                        Text(
                            "Delete",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },

            dismissButton = {

                TextButton(
                    enabled = !isDeleting,
                    onClick = {
                        recipeToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}


// -----------------------------------------------------
// PERSONAL RECIPE CARD RATING
// This function is outside MyRecipesScreen.
// -----------------------------------------------------

@Composable
private fun PersonalRecipeCardRating(
    recipeId: Int,
    ratingRepository: RecipeRatingRepository
) {

    val averageRating = ratingRepository
        .getAverageRating(recipeId)
        .collectAsState(initial = null)
        .value

    val ratingCount = ratingRepository
        .getRatingCount(recipeId)
        .collectAsState(initial = 0)
        .value

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {

        if (ratingCount > 0) {

            Text(
                text = "⭐ ${
                    String.format(
                        java.util.Locale.US,
                        "%.1f",
                        averageRating ?: 0.0
                    )
                }",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = " ($ratingCount ratings)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

        } else {

            Text(
                text = "☆ No ratings yet",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
