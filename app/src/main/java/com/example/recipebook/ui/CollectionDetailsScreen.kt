
package com.example.recipebook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.recipebook.data.local.RecipeCollectionEntity
import com.example.recipebook.data.local.RecipeEntity
import com.example.recipebook.data.repository.RecipeCollectionRepository
import kotlinx.coroutines.launch

@Composable
fun CollectionDetailsScreen(
    collection: RecipeCollectionEntity,
    collectionRepository: RecipeCollectionRepository,
    userEmail: String,
    onBackClick: () -> Unit,
    onRecipeClick: (RecipeEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onBackClick()
    }

    val collectionData by collectionRepository
        .getCollectionWithRecipes(
            collectionId = collection.id,
            userEmail = userEmail
        )
        .collectAsState(initial = null)

    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBackClick) {
                Text("← Back")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = collection.name,
                style = MaterialTheme.typography.headlineSmall
            )
        }

        if (collection.description.isNotBlank()) {
            Text(
                text = collection.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        val recipes = collectionData?.recipes.orEmpty()

        Text(
            text = "${recipes.size} recipes",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        if (collectionData == null) {
            Text("Loading collection...")
        } else if (recipes.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "🍽️",
                    style = MaterialTheme.typography.displayMedium
                )

                Text(
                    text = "No recipes in this collection yet",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "You can add recipes to this collection from your recipe details."
                )
            }
        } else {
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
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = recipe.imageUrl,
                                contentDescription = recipe.name,
                                modifier = Modifier
                                    .width(100.dp)
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        onRecipeClick(recipe)
                                    }
                                    .padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = recipe.name,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = recipe.category,
                                    style = MaterialTheme.typography.bodySmall
                                )

                                Text(
                                    text = recipe.preparationTime,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            TextButton(
                                onClick = {
                                    coroutineScope.launch {
                                        collectionRepository.removeRecipeFromCollection(
                                            collectionId = collection.id,
                                            recipeId = recipe.id,
                                            userEmail = userEmail
                                        )
                                    }
                                }
                            ) {
                                Text("Remove")
                            }
                        }
                    }
                }
            }
        }
    }
}
