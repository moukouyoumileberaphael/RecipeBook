
package com.example.recipebook.ui
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import com.example.recipebook.data.repository.RecipeCollectionRepository
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Color
import com.example.recipebook.data.repository.RecipeRatingRepository
import kotlinx.coroutines.launch
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState

import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.activity.compose.BackHandler
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.recipebook.data.local.RecipeEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailsScreen(
    recipe: RecipeEntity,
    ratingRepository: RecipeRatingRepository,
    collectionRepository: RecipeCollectionRepository,
    userEmail: String,
    onBackClick: () -> Unit
){
    BackHandler {
        onBackClick()
    }

    // RECIPE RATING STATE

    var selectedRating by remember(recipe.id) {
        mutableIntStateOf(0)
    }

    val coroutineScope = rememberCoroutineScope()
// RECIPE COLLECTION STATE

    val collections by collectionRepository
        .getCollectionsForUser(
            userEmail = userEmail,
            sortOption = "Newest First"
        )
        .collectAsState(initial = emptyList())

    var showCollectionDialog by remember {
        mutableStateOf(false)
    }

    var collectionMessage by remember {
        mutableStateOf<String?>(null)
    }
    val averageRating = ratingRepository
        .getAverageRating(recipe.id)
        .collectAsState(initial = null)
        .value

    val ratingCount = ratingRepository
        .getRatingCount(recipe.id)
        .collectAsState(initial = 0)
        .value

    LaunchedEffect(recipe.id, userEmail) {
        if (recipe.id > 0) {
            val existingRating = ratingRepository.getUserRating(
                recipeId = recipe.id,
                userEmail = userEmail
            )

            selectedRating = existingRating?.rating ?: 0
        } else {
            selectedRating = 0
        }
    }
    // INGREDIENT CHECKBOX STATE

    val checkedIngredients = remember(recipe.id) {
        mutableStateMapOf<Int, Boolean>()
    }

    Scaffold(

        topBar = {

            TopAppBar(
                title = {
                    Text("Recipe Details")
                },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("← Back")
                    }
                }
            )
        }

    ) { paddingValues ->
// ADD TO COLLECTION DIALOG

        if (showCollectionDialog) {
            AlertDialog(
                onDismissRequest = {
                    showCollectionDialog = false
                },
                title = {
                    Text("Add to Collection")
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (collections.isEmpty()) {
                            Text(
                                "You don't have any collections yet. " +
                                        "Create one from My Collections."
                            )
                        } else {
                            collections.forEach { collection ->
                                TextButton(
                                    onClick = {
                                        coroutineScope.launch {
                                            try {
                                                val alreadyAdded =
                                                    collectionRepository.isRecipeInCollection(
                                                        collection.id,
                                                        recipe.id
                                                    )

                                                if (alreadyAdded) {
                                                    collectionMessage =
                                                        "This recipe is already in this collection."
                                                } else {
                                                    collectionRepository.addRecipeToCollection(
                                                        collectionId = collection.id,
                                                        recipeId = recipe.id,
                                                        userEmail = userEmail
                                                    )

                                                    collectionMessage =
                                                        "Recipe added to ${collection.name}!"

                                                    showCollectionDialog = false
                                                }
                                            } catch (exception: Exception) {
                                                collectionMessage =
                                                    "Could not add this recipe to the collection."
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(collection.name)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showCollectionDialog = false
                        }
                    ) {
                        Text("Close")
                    }
                }
            )
        }
        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),

            verticalArrangement = Arrangement.spacedBy(16.dp)

        ) {

            // RECIPE IMAGE

            AsyncImage(
                model = recipe.imageUrl,
                contentDescription = recipe.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .clip(RoundedCornerShape(24.dp)),
                contentScale = ContentScale.Crop
            )

// RECIPE CATEGORY BADGE

            Surface(
                shape = RoundedCornerShape(50.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {

                Text(
                    text = "🍽️ ${recipe.category}",
                    modifier = Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

// RECIPE NAME

            Text(
                text = recipe.name,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            // ADD RECIPE TO COLLECTION

            if (recipe.id > 0) {
                Button(
                    onClick = {
                        showCollectionDialog = true
                        collectionMessage = null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("📚 Add to Collection")
                }
            } else {
                Text(
                    text = "Save this recipe before adding it to a collection.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            // RECIPE RATINGS

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Recipe Rating",
                        style = MaterialTheme.typography.titleLarge
                    )

                    if (recipe.id > 0) {

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Your rating:",
                                style = MaterialTheme.typography.bodyLarge
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            for (star in 1..5) {
                                TextButton(
                                    onClick = {
                                        coroutineScope.launch {
                                            ratingRepository.rateRecipe(
                                                recipeId = recipe.id,
                                                userEmail = userEmail,
                                                rating = star
                                            )

                                            selectedRating = star
                                        }
                                    }
                                ) {
                                    Text(
                                        text = if (star <= selectedRating) "★" else "☆",
                                        color = if (star <= selectedRating) {
                                            Color(0xFFFFB300)
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        style = MaterialTheme.typography.headlineSmall
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (ratingCount > 0) {
                                "⭐ ${
                                    String.format(
                                        java.util.Locale.US,
                                        "%.1f",
                                        averageRating ?: 0.0
                                    )
                                } / 5.0  ($ratingCount ratings)"
                            } else {
                                "No ratings yet. Be the first to rate!"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = if (selectedRating > 0) {
                                "You rated this recipe $selectedRating out of 5 stars."
                            } else {
                                "Tap a star to rate this recipe."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )

                    } else {
                        Text(
                            text = "Save this online recipe before rating it.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
// RECIPE INFORMATION

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column {

                        Text(
                            text = "Preparation Time",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "⏱️ ${recipe.preparationTime}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Text(
                        text = "🍴",
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
            }
            HorizontalDivider()

            // DESCRIPTION

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Text(
                    text = "About This Recipe",
                    style = MaterialTheme.typography.titleLarge
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {

                    Text(
                        text = recipe.description.ifBlank {
                            "No description available."
                        },
                        modifier = Modifier.padding(18.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider()

            // INGREDIENTS

            Text(
                text = "Ingredients",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "Check each ingredient as you prepare it.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // INGREDIENT LIST

            val ingredientList = recipe.ingredients
                .lines()
                .filter { it.isNotBlank() }
                .map { it.trim() }

            // PROGRESS CALCULATIONS

            val checkedCount = ingredientList.indices.count { index ->
                checkedIngredients[index] == true
            }

            val totalIngredients = ingredientList.size

            val progress = if (totalIngredients > 0) {
                checkedCount.toFloat() / totalIngredients
            } else {
                0f
            }

            val progressPercentage = (progress * 100).toInt()

            // PREPARATION PROGRESS

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
// COMPLETION MESSAGE

                if (totalIngredients > 0 && checkedCount == totalIngredients) {

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {

                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                text = "🎉",
                                style = MaterialTheme.typography.displayMedium
                            )

                            Text(
                                text = "All Ingredients Ready!",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )

                            Text(
                                text = "You're ready to prepare this delicious recipe!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Preparation Progress",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Text(
                            text = "$progressPercentage%",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surface
                    )

                    Text(
                        text = "$checkedCount of $totalIngredients ingredients completed",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // INGREDIENT CHECKLIST

            if (ingredientList.isEmpty()) {

                Text(
                    text = "No ingredients available.",
                    style = MaterialTheme.typography.bodyLarge
                )

            } else {

                ingredientList.forEachIndexed { index, ingredient ->

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = if (checkedIngredients[index] == true) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Checkbox(
                                checked = checkedIngredients[index] ?: false,
                                onCheckedChange = { isChecked ->
                                    checkedIngredients[index] = isChecked
                                }
                            )

                            Text(
                                text = ingredient,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 8.dp),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (checkedIngredients[index] == true) {
                                Text(
                                    text = "✓",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider()

            // PREPARATION INSTRUCTIONS

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "How to Prepare",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Follow these steps to prepare your recipe.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val instructionList = recipe.instructions
                    .lines()
                    .filter { it.isNotBlank() }
                    .map { it.trim() }

                if (instructionList.isEmpty()) {

                    Text(
                        text = "No preparation instructions available.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                } else {

                    instructionList.forEachIndexed { index, instruction ->

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {

                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.Top
                            ) {

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primary
                                ) {

                                    Text(
                                        text = "${index + 1}",
                                        modifier = Modifier.padding(
                                            horizontal = 14.dp,
                                            vertical = 8.dp
                                        ),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }

                                Text(
                                    text = instruction,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 14.dp),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Spacer(
                modifier = Modifier.height(16.dp)
            )
        }
    }
}
