
package com.example.recipebook.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.recipebook.data.local.RecipeEntity
import com.example.recipebook.data.repository.RecipeRepository
import kotlinx.coroutines.launch

@Composable
fun OnlineRecipesScreen(
    repository: RecipeRepository,
    onRecipeClick: (RecipeEntity) -> Unit
) {

    var searchText by remember {
        mutableStateOf("chicken")
    }

    var onlineRecipes by remember {
        mutableStateOf<List<RecipeEntity>>(emptyList())
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    var importedNames by remember {
        mutableStateOf(setOf<String>())
    }

    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // EXPLORE WELCOME HEADER

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = "Discover New Recipes 🍽️",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = "Explore delicious meals from around the world.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SEARCH FIELD

        OutlinedTextField(
            value = searchText,
            onValueChange = {
                searchText = it
            },
            label = {
                Text("Search recipes")
            },
            placeholder = {
                Text("e.g. chicken, pasta, dessert")
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        // SEARCH BUTTON

        Button(
            onClick = {
                if (searchText.isNotBlank()) {

                    coroutineScope.launch {

                        isLoading = true
                        errorMessage = ""
                        onlineRecipes = emptyList()

                        try {

                            onlineRecipes =
                                repository.searchOnlineRecipes(searchText.trim())

                            if (onlineRecipes.isEmpty()) {
                                errorMessage = "No recipes found. Try another recipe name."
                            }

                        } catch (exception: Exception) {

                            errorMessage =
                                "Unable to load recipes. Check your internet connection."

                        } finally {

                            isLoading = false
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            enabled = !isLoading
        ) {

            Text(
                text = if (isLoading) "Searching..." else "Search Online",
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // LOADING INDICATOR

        if (isLoading) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                CircularProgressIndicator()

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Searching for delicious recipes...",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        // ERROR MESSAGE

        if (errorMessage.isNotEmpty()) {

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer
            ) {

                Text(
                    text = errorMessage,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        // ONLINE RECIPE LIST

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
// EMPTY EXPLORE MESSAGE

            if (onlineRecipes.isEmpty() && !isLoading && errorMessage.isEmpty()) {

                item {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "🍽️",
                            style = MaterialTheme.typography.displayLarge
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Discover Something Delicious",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Search for your favorite meals and discover new recipes!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            items(
                items = onlineRecipes,
                key = { recipe ->
                    recipe.name
                }
            ) { recipe ->

                // RECIPE CARD

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 4.dp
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
                                .height(190.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    onRecipeClick(recipe)
                                },
                            contentScale = ContentScale.Crop
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // RECIPE NAME

                        Text(
                            text = recipe.name,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.clickable {
                                onRecipeClick(recipe)
                            }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // RECIPE CATEGORY

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {

                            Text(
                                text = recipe.category,
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 6.dp
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // SAVE RECIPE BUTTON

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        try {
                                            repository.importOnlineRecipes(listOf(recipe))

                                            importedNames = importedNames + recipe.name
                                            errorMessage = ""

                                        } catch (exception: Exception) {
                                            errorMessage = "Unable to save this recipe."
                                        }
                                    }
                                },
                                enabled = recipe.name !in importedNames,
                                shape = RoundedCornerShape(12.dp),
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = if (recipe.name in importedNames) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                )
                            ) {

                                Text(
                                    text = if (recipe.name in importedNames) {
                                        "Saved ✓"
                                    } else {
                                        "♡ Save Recipe"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
