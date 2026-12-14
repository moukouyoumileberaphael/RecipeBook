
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.recipebook.data.local.RecipeCollectionEntity
import com.example.recipebook.data.repository.RecipeCollectionRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyCollectionsScreen(
    collectionRepository: RecipeCollectionRepository,
    userEmail: String,
    onBackClick: () -> Unit,
    onCollectionClick: (RecipeCollectionEntity) -> Unit
) {
    BackHandler {
        onBackClick()
    }

    // COROUTINE SCOPE

    val coroutineScope = rememberCoroutineScope()

    // COLLECTION SORTING STATE

    var selectedCollectionSort by remember {
        mutableStateOf("Newest First")
    }
    var collectionSearchText by remember {
        mutableStateOf("")
    }
    // COLLECTIONS FROM DATABASE

    val collections by collectionRepository
        .getCollectionsForUser(
            userEmail = userEmail,
            sortOption = selectedCollectionSort
        )
        .collectAsState(initial = emptyList())
    val filteredCollections = collections.filter { collection ->
        collection.name.contains(
            collectionSearchText.trim(),
            ignoreCase = true
        ) || collection.description.contains(
            collectionSearchText.trim(),
            ignoreCase = true
        )
    }
    // CREATE COLLECTION STATE

    var showCreateDialog by remember {
        mutableStateOf(false)
    }

    var collectionName by remember {
        mutableStateOf("")
    }

    var collectionDescription by remember {
        mutableStateOf("")
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    // DELETE COLLECTION STATE

    var collectionToDelete by remember {
        mutableStateOf<RecipeCollectionEntity?>(null)
    }

    // EDIT COLLECTION STATE

    var collectionToEdit by remember {
        mutableStateOf<RecipeCollectionEntity?>(null)
    }

    var editCollectionName by remember {
        mutableStateOf("")
    }

    var editCollectionDescription by remember {
        mutableStateOf("")
    }

    // MAIN COLLECTION SCREEN

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    collectionName = ""
                    collectionDescription = ""
                    errorMessage = null
                    showCreateDialog = true
                }
            ) {
                Text("+")
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {

            // HEADER

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                TextButton(
                    onClick = onBackClick
                ) {
                    Text("← Back")
                }

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text(
                    text = "My Collections",
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            // DESCRIPTION

            Text(
                text = "Organize your favorite recipes into personal collections.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            // SORTING TITLE

            Text(
                text = "Sort collections",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(
                    top = 8.dp,
                    bottom = 4.dp
                )
            )

            // SORTING OPTIONS

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
// COLLECTION SEARCH FIELD

                OutlinedTextField(
                    value = collectionSearchText,
                    onValueChange = {
                        collectionSearchText = it
                    },
                    label = {
                        Text("Search collections")
                    },
                    placeholder = {
                        Text("Enter collection name or description")
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
                val sortOptions = listOf(
                    "Newest First",
                    "Oldest First",
                    "Name (A–Z)",
                    "Most Recipes"
                )

                sortOptions.forEach { option ->

                    TextButton(
                        onClick = {
                            selectedCollectionSort = option
                        }
                    ) {

                        Text(
                            text = if (selectedCollectionSort == option) {
                                "✓ $option"
                            } else {
                                option
                            }
                        )
                    }
                }
            }

            // EMPTY STATE OR COLLECTION LIST

            if (collections.isEmpty()) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Text(
                        text = "📚",
                        style = MaterialTheme.typography.displayMedium
                    )

                    Text(
                        text = "No collections yet",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "Create your first collection to organize your recipes.",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Button(
                        onClick = {
                            errorMessage = null
                            collectionName = ""
                            collectionDescription = ""
                            showCreateDialog = true
                        },
                        modifier = Modifier.padding(top = 16.dp)
                    ) {
                        Text("Create Collection")
                    }
                }

            } else {

                // COLLECTION LIST

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    items(
                        items = filteredCollections,
                        key = { collection -> collection.id }
                    ) { collection ->

                        // COLLECTION CARD

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onCollectionClick(collection)
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                // COLLECTION NAME AND ACTIONS

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Text(
                                        text = "📁 ${collection.name}",
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Row {

                                        // EDIT BUTTON

                                        TextButton(
                                            onClick = {
                                                collectionToEdit = collection
                                                editCollectionName = collection.name
                                                editCollectionDescription =
                                                    collection.description
                                                errorMessage = null
                                            }
                                        ) {
                                            Text("Edit")
                                        }

                                        // DELETE BUTTON

                                        TextButton(
                                            onClick = {
                                                collectionToDelete = collection
                                            }
                                        ) {
                                            Text("Delete")
                                        }
                                    }
                                }

                                // COLLECTION DESCRIPTION

                                if (collection.description.isNotBlank()) {

                                    Text(
                                        text = collection.description,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }

                                // RECIPE COUNT

                                val recipeCount by collectionRepository
                                    .getCollectionWithRecipes(
                                        collectionId = collection.id,
                                        userEmail = userEmail
                                    )
                                    .collectAsState(initial = null)

                                val count = recipeCount?.recipes?.size ?: 0

                                Text(
                                    text = if (count == 1) {
                                        "🍽️ 1 recipe"
                                    } else {
                                        "🍽️ $count recipes"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 8.dp)
                                )

                                // OPEN COLLECTION HINT

                                Text(
                                    text = "Tap to view recipes",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 8.dp)
                                )

                                // CREATION DATE

                                val formattedDate = remember(collection.createdAt) {
                                    SimpleDateFormat(
                                        "MMMM dd, yyyy",
                                        Locale.getDefault()
                                    ).format(Date(collection.createdAt))
                                }

                                Text(
                                    text = "📅 Created on $formattedDate",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // CREATE COLLECTION DIALOG

    if (showCreateDialog) {

        AlertDialog(
            onDismissRequest = {
                showCreateDialog = false
            },

            title = {
                Text("Create Collection")
            },

            text = {

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    OutlinedTextField(
                        value = collectionName,
                        onValueChange = {
                            collectionName = it
                            errorMessage = null
                        },
                        label = {
                            Text("Collection name")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = collectionDescription,
                        onValueChange = {
                            collectionDescription = it
                        },
                        label = {
                            Text("Description (optional)")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    errorMessage?.let { message ->

                        Text(
                            text = message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },

            confirmButton = {

                Button(
                    onClick = {

                        if (collectionName.isBlank()) {

                            errorMessage =
                                "Please enter a collection name."

                        } else {

                            coroutineScope.launch {

                                try {

                                    collectionRepository.createCollection(
                                        name = collectionName,
                                        description = collectionDescription,
                                        userEmail = userEmail
                                    )

                                    showCreateDialog = false
                                    collectionName = ""
                                    collectionDescription = ""
                                    errorMessage = null

                                } catch (exception: Exception) {

                                    errorMessage =
                                        "Could not create collection. Check whether this name already exists."
                                }
                            }
                        }
                    }
                ) {
                    Text("Create")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showCreateDialog = false
                        errorMessage = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // DELETE COLLECTION DIALOG

    collectionToDelete?.let { collection ->

        AlertDialog(
            onDismissRequest = {
                collectionToDelete = null
            },

            title = {
                Text("Delete Collection")
            },

            text = {
                Text(
                    "Delete \"${collection.name}\"? Its recipes will not be deleted."
                )
            },

            confirmButton = {

                Button(
                    onClick = {

                        coroutineScope.launch {

                            try {

                                collectionRepository.deleteCollection(
                                    collectionId = collection.id,
                                    userEmail = userEmail
                                )

                                collectionToDelete = null

                            } catch (exception: Exception) {

                                collectionToDelete = null
                            }
                        }
                    }
                ) {
                    Text("Delete")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        collectionToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // EDIT COLLECTION DIALOG

    collectionToEdit?.let { collection ->

        AlertDialog(
            onDismissRequest = {
                collectionToEdit = null
                errorMessage = null
            },

            title = {
                Text("Edit Collection")
            },

            text = {

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    OutlinedTextField(
                        value = editCollectionName,
                        onValueChange = {
                            editCollectionName = it
                            errorMessage = null
                        },
                        label = {
                            Text("Collection name")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editCollectionDescription,
                        onValueChange = {
                            editCollectionDescription = it
                        },
                        label = {
                            Text("Description")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    errorMessage?.let { message ->

                        Text(
                            text = message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },

            confirmButton = {

                Button(
                    onClick = {

                        if (editCollectionName.isBlank()) {

                            errorMessage =
                                "Collection name cannot be empty."

                        } else if (editCollectionName.trim().length > 50) {

                            errorMessage =
                                "Collection name cannot exceed 50 characters."

                        } else {

                            coroutineScope.launch {

                                try {

                                    collectionRepository.updateCollection(
                                        collection = collection.copy(
                                            name = editCollectionName.trim(),
                                            description = editCollectionDescription.trim()
                                        ),
                                        userEmail = userEmail
                                    )

                                    collectionToEdit = null
                                    errorMessage = null

                                } catch (exception: Exception) {

                                    errorMessage =
                                        "Could not update collection. Check whether this name already exists."
                                }
                            }
                        }
                    }
                ) {
                    Text("Save Changes")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        collectionToEdit = null
                        errorMessage = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
