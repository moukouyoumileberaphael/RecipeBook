
package com.example.recipebook.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.recipebook.data.local.RecipeEntity
import com.example.recipebook.data.repository.RecipeRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeFormScreen(
    repository: RecipeRepository,
    userEmail: String,
    recipeToEdit: RecipeEntity? = null,
    onBackClick: () -> Unit,
    onSaveSuccess: () -> Unit
) {
    var name by remember(recipeToEdit) {
        mutableStateOf(recipeToEdit?.name ?: "")
    }

    var category by remember(recipeToEdit) {
        mutableStateOf(recipeToEdit?.category ?: "")
    }

    var preparationTime by remember(recipeToEdit) {
        mutableStateOf(recipeToEdit?.preparationTime ?: "")
    }

    var imageUrl by remember(recipeToEdit) {
        mutableStateOf(recipeToEdit?.imageUrl ?: "")
    }

    var description by remember(recipeToEdit) {
        mutableStateOf(recipeToEdit?.description ?: "")
    }

    var ingredients by remember(recipeToEdit) {
        mutableStateOf(recipeToEdit?.ingredients ?: "")
    }

    var instructions by remember(recipeToEdit) {
        mutableStateOf(recipeToEdit?.instructions ?: "")
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var isSaving by remember {
        mutableStateOf(false)
    }

    val coroutineScope = rememberCoroutineScope()

    val isEditing = recipeToEdit != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditing) "Edit Recipe"
                        else "Create Recipe"
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("← Back")
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = if (isEditing) {
                    "Update your personal recipe"
                } else {
                    "Add a new recipe to your collection"
                },
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Recipe Name *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Category *") },
                placeholder = {
                    Text("Breakfast, Lunch, Dinner, Dessert...")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = preparationTime,
                onValueChange = { preparationTime = it },
                label = { Text("Preparation Time *") },
                placeholder = { Text("30 minutes") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = imageUrl,
                onValueChange = { imageUrl = it },
                label = { Text("Image URL") },
                placeholder = {
                    Text("https://example.com/image.jpg")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            OutlinedTextField(
                value = ingredients,
                onValueChange = { ingredients = it },
                label = { Text("Ingredients *") },
                placeholder = {
                    Text("Enter one ingredient per line")
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4
            )

            OutlinedTextField(
                value = instructions,
                onValueChange = { instructions = it },
                label = { Text("Preparation Instructions *") },
                placeholder = {
                    Text("Enter each preparation step on a new line")
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 5
            )

            errorMessage?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (
                        name.isBlank() ||
                        category.isBlank() ||
                        preparationTime.isBlank() ||
                        ingredients.isBlank() ||
                        instructions.isBlank()
                    ) {
                        errorMessage =
                            "Please fill in all required fields."
                    } else {
                        errorMessage = null

                        coroutineScope.launch {
                            isSaving = true

                            try {
                                if (recipeToEdit == null) {

                                    val newRecipe = RecipeEntity(
                                        name = name.trim(),
                                        category = category.trim(),
                                        imageUrl = imageUrl.trim(),
                                        preparationTime = preparationTime.trim(),
                                        description = description.trim(),
                                        ingredients = ingredients.trim(),
                                        instructions = instructions.trim(),
                                        ownerEmail = userEmail.trim().lowercase()
                                    )

                                    repository.addPersonalRecipe(
                                        recipe = newRecipe,
                                        email = userEmail
                                    )

                                } else {

                                    val updatedRecipe = recipeToEdit.copy(
                                        name = name.trim(),
                                        category = category.trim(),
                                        imageUrl = imageUrl.trim(),
                                        preparationTime = preparationTime.trim(),
                                        description = description.trim(),
                                        ingredients = ingredients.trim(),
                                        instructions = instructions.trim()
                                    )

                                    val updated =
                                        repository.updatePersonalRecipe(
                                            recipe = updatedRecipe,
                                            email = userEmail
                                        )

                                    if (!updated) {
                                        errorMessage =
                                            "You cannot edit this recipe."
                                        return@launch
                                    }
                                }

                                onSaveSuccess()

                            } catch (exception: Exception) {
                                errorMessage =
                                    exception.message
                                        ?: "Unable to save the recipe."
                            } finally {
                                isSaving = false
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving
            ) {
                Text(
                    if (isSaving) "Saving..."
                    else if (isEditing) "Update Recipe"
                    else "Save Recipe"
                )
            }

            TextButton(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving
            ) {
                Text("Cancel")
            }
        }
    }
}
