
package com.example.recipebook
import androidx.compose.material3.TextButton
import com.example.recipebook.ui.SettingsScreen
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.recipebook.ui.CollectionDetailsScreen
import com.example.recipebook.ui.MyCollectionsScreen
import com.example.recipebook.data.local.RecipeCollectionEntity
import com.example.recipebook.data.repository.RecipeCollectionRepository
import com.example.recipebook.data.local.RecipeRatingSummary
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.foundation.layout.width
import com.example.recipebook.data.repository.RecipeRatingRepository
import com.example.recipebook.ui.MyRecipesScreen
import com.example.recipebook.ui.RecipeFormScreen
import com.example.recipebook.data.repository.SessionManager
import com.example.recipebook.ui.LoginScreen
import com.example.recipebook.ui.RegisterScreen
import com.example.recipebook.data.repository.AuthRepository
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.Icon
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.recipebook.data.local.RecipeDatabase
import com.example.recipebook.data.local.RecipeEntity
import com.example.recipebook.data.repository.RecipeRepository
import com.example.recipebook.ui.OnlineRecipesScreen
import com.example.recipebook.ui.RecipeDetailsScreen
import com.example.recipebook.ui.theme.RecipeBookTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
// ---------------------------------------------------------
// INITIAL RECIPE DATA
// ---------------------------------------------------------

private val initialRecipes = listOf(

    RecipeEntity(
        name = "Chicken Handi",
        category = "Dinner",
        imageUrl = "https://www.themealdb.com/images/media/meals/wyxwsp1486979827.jpg",
        preparationTime = "30 minutes",
        description = "A rich and creamy chicken curry cooked with tomatoes, spices and aromatic herbs.",
        ingredients = """
            Chicken
            Tomatoes
            Onion
            Garlic
            Ginger
            Cooking cream
            Cooking oil
            Garam masala
            Salt
            Chili powder
        """.trimIndent(),
        instructions = """
            1. Heat oil in a pan.
            2. Add onions, garlic and ginger.
            3. Add tomatoes and spices.
            4. Add chicken and cook thoroughly.
            5. Add cream and simmer until the sauce thickens.
            6. Serve hot with rice or bread.
        """.trimIndent()
    ),

    RecipeEntity(
        name = "Pancakes",
        category = "Breakfast",
        imageUrl = "https://www.themealdb.com/images/media/meals/rwuyqx1511383174.jpg",
        preparationTime = "20 minutes",
        description = "Soft and fluffy pancakes, perfect for a delicious breakfast.",
        ingredients = """
            Flour
            Milk
            Eggs
            Sugar
            Baking powder
            Salt
            Butter
        """.trimIndent(),
        instructions = """
            1. Mix flour, sugar, baking powder and salt.
            2. Add milk and eggs.
            3. Mix until the batter is smooth.
            4. Heat a lightly buttered pan.
            5. Pour in some batter.
            6. Cook both sides until golden brown.
            7. Serve with your preferred toppings.
        """.trimIndent()
    ),

    RecipeEntity(
        name = "Spicy Arrabiata Penne",
        category = "Lunch",
        imageUrl = "https://www.themealdb.com/images/media/meals/ustsqw1468250014.jpg",
        preparationTime = "25 minutes",
        description = "Italian penne pasta served with a spicy tomato and garlic sauce.",
        ingredients = """
            Penne pasta
            Tomatoes
            Garlic
            Olive oil
            Chili flakes
            Salt
            Black pepper
            Fresh parsley
        """.trimIndent(),
        instructions = """
            1. Cook the penne pasta in salted boiling water.
            2. Heat olive oil in a pan.
            3. Add garlic and chili flakes.
            4. Add chopped tomatoes and simmer.
            5. Season with salt and black pepper.
            6. Add the cooked pasta and mix.
            7. Garnish with parsley and serve.
        """.trimIndent()
    ),

    RecipeEntity(
        name = "Carrot Cake",
        category = "Dessert",
        imageUrl = "https://www.themealdb.com/images/media/meals/vrspxv1511722107.jpg",
        preparationTime = "45 minutes",
        description = "A moist and sweet carrot cake with a soft texture and delicious flavor.",
        ingredients = """
            Grated carrots
            Flour
            Eggs
            Sugar
            Vegetable oil
            Baking powder
            Cinnamon
            Salt
        """.trimIndent(),
        instructions = """
            1. Preheat the oven to 180°C.
            2. Mix flour, baking powder, cinnamon and salt.
            3. Whisk eggs, sugar and oil.
            4. Add grated carrots.
            5. Combine the wet and dry ingredients.
            6. Pour the batter into a cake tin.
            7. Bake for approximately 35–45 minutes.
            8. Allow to cool before serving.
        """.trimIndent()
    )
)
// ---------------------------------------------------------
// RECOMMEND RECIPES BASED ON FAVORITE CATEGORIES
// ---------------------------------------------------------

private fun recommendRecipesByFavoriteCategories(
    allRecipes: List<RecipeEntity>,
    favoriteRecipes: List<RecipeEntity>
): List<RecipeEntity> {

    // Identify recipes already in the user's favorites.
    val favoriteIds = favoriteRecipes
        .map { it.id }
        .toSet()

    // Count how often each category appears in favorites.
    val categoryPreferences = favoriteRecipes
        .groupingBy { it.category.trim().lowercase() }
        .eachCount()

    // Recommend other recipes from preferred categories.
    return allRecipes
        .filter { recipe ->
            recipe.id !in favoriteIds &&
                    categoryPreferences.containsKey(
                        recipe.category.trim().lowercase()
                    )
        }
        .sortedWith(
            compareByDescending<RecipeEntity> { recipe ->
                categoryPreferences[
                    recipe.category.trim().lowercase()
                ] ?: 0
            }.thenBy { recipe ->
                recipe.name.lowercase()
            }
        )

}
// ---------------------------------------------------------
// RECOMMEND HIGHLY RATED RECIPES
// ---------------------------------------------------------

private fun recommendHighlyRatedRecipes(
    allRecipes: List<RecipeEntity>,
    favoriteRecipes: List<RecipeEntity>,
    ratingSummaries: List<RecipeRatingSummary>
): List<RecipeEntity> {

    val favoriteIds = favoriteRecipes
        .map { it.id }
        .toSet()

    val ratingMap = ratingSummaries.associateBy {
        it.recipeId
    }

    return allRecipes
        .filter { recipe ->
            val summary = ratingMap[recipe.id]

            recipe.id !in favoriteIds &&
                    summary != null &&
                    summary.averageRating >= 4.0 &&
                    summary.ratingCount >= 1
        }
        .sortedByDescending { recipe ->
            ratingMap[recipe.id]?.averageRating ?: 0.0
        }
}
// ---------------------------------------------------------
// RECOMMEND SIMILAR RECIPES
// ---------------------------------------------------------

private fun recommendSimilarRecipes(
    selectedRecipe: RecipeEntity,
    allRecipes: List<RecipeEntity>
): List<RecipeEntity> {

    return allRecipes
        .filter { recipe ->
            recipe.id != selectedRecipe.id &&
                    recipe.category.trim().equals(
                        selectedRecipe.category.trim(),
                        ignoreCase = true
                    )
        }
        .sortedBy { recipe ->
            recipe.name.lowercase()
        }
}
// ---------------------------------------------------------
// MAIN ACTIVITY
// ---------------------------------------------------------

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        val database =
            RecipeDatabase.getDatabase(applicationContext)

        val repository =
            RecipeRepository(database.recipeDao())
        val ratingRepository =
            RecipeRatingRepository(database.recipeRatingDao())
        val authRepository =
            AuthRepository(database.userDao())
        val sessionManager = SessionManager(applicationContext)
        val collectionRepository = RecipeCollectionRepository(
            collectionDao = database.recipeCollectionDao(),
            collectionRecipeDao = database.collectionRecipeDao()
        )

        setContent {

            val themePreferences = remember {
                ThemePreferences(this@MainActivity)
            }

            var selectedTheme by remember {
                mutableStateOf(themePreferences.getTheme())
            }

            RecipeBookTheme(
                darkTheme = when (selectedTheme) {
                    "Light" -> false
                    "Dark" -> true
                    else -> isSystemInDarkTheme()
                }
            ) {

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AuthenticationRoot(
                        recipeRepository = repository,
                        ratingRepository = ratingRepository,
                        collectionRepository = collectionRepository,
                        authRepository = authRepository,
                        sessionManager = sessionManager,
                        selectedTheme = selectedTheme,
                        onThemeChange = { newTheme ->
                            selectedTheme = newTheme
                            themePreferences.saveTheme(newTheme)
                        }
                    )
            }
        }
    }
}


@Composable
private fun AuthenticationRoot(
    recipeRepository: RecipeRepository,
    ratingRepository: RecipeRatingRepository,
    collectionRepository: RecipeCollectionRepository,
    authRepository: AuthRepository,
    sessionManager: SessionManager,
    selectedTheme: String,
    onThemeChange: (String) -> Unit
) {
    var currentScreen by remember {
        mutableStateOf("login")
    }

    var isAuthenticated by remember {
        mutableStateOf(false)
    }

    var isCheckingSession by remember {
        mutableStateOf(true)
    }

    var currentUserEmail by remember {
        mutableStateOf<String?>(null)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    val coroutineScope = rememberCoroutineScope()

    // Restore an existing session
    LaunchedEffect(Unit) {
        val savedEmail = sessionManager.getLoggedInEmail()

        if (savedEmail != null &&
            authRepository.accountExists(savedEmail)
        ) {
            currentUserEmail = savedEmail
            isAuthenticated = true
        } else {
            sessionManager.clearSession()
        }

        isCheckingSession = false
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        if (isCheckingSession) {

            androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )

        } else if (isAuthenticated && currentUserEmail != null) {

            RecipeHomeScreen(
                repository = recipeRepository,
                ratingRepository = ratingRepository,
                collectionRepository = collectionRepository,
                userEmail = currentUserEmail!!,
                onLogoutClick = {
                    sessionManager.clearSession()
                    currentUserEmail = null
                    isAuthenticated = false
                    currentScreen = "login"
                    errorMessage = null
                },
                selectedTheme = selectedTheme,
                onThemeChange = onThemeChange

            )

        } else if (currentScreen == "login") {

            LoginScreen(
                onLoginClick = { email, password ->

                    coroutineScope.launch {

                        val result = authRepository.login(
                            email,
                            password
                        )

                        result.onSuccess { user ->

                            sessionManager.saveSession(user.email)
                            currentUserEmail = user.email
                            errorMessage = null
                            isAuthenticated = true

                        }

                        result.onFailure { error ->

                            errorMessage =
                                error.message ?: "Login failed."
                        }
                    }
                },
                onRegisterClick = {
                    errorMessage = null
                    currentScreen = "register"
                }
            )

        } else {

            RegisterScreen(
                onRegisterClick = { email, password ->

                    coroutineScope.launch {

                        val result = authRepository.register(
                            email,
                            password
                        )

                        result.onSuccess {

                            val normalizedEmail =
                                email.trim().lowercase()

                            sessionManager.saveSession(normalizedEmail)
                            currentUserEmail = normalizedEmail
                            errorMessage = null
                            isAuthenticated = true

                        }

                        result.onFailure { error ->

                            errorMessage =
                                error.message ?: "Registration failed."
                        }
                    }
                },
                onLoginClick = {
                    errorMessage = null
                    currentScreen = "login"
                }
            )
        }

        errorMessage?.let { message ->

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}



@Composable
fun RecipeHomeScreen(
    repository: RecipeRepository,
    ratingRepository: RecipeRatingRepository,
    collectionRepository: RecipeCollectionRepository,
    userEmail: String,
    onLogoutClick: () -> Unit,
    selectedTheme: String,
    onThemeChange: (String) -> Unit
) {
    @Composable
    fun RecipeCardRating(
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
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = "($ratingCount ratings)",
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
    var searchText by remember {
        mutableStateOf("")
    }

    // Store the complete selected recipe.
    // Supports online recipes not yet saved in Room.

    var selectedRecipe by remember {
        mutableStateOf<RecipeEntity?>(null)
    }
// Personal recipe management navigation
    var managementScreen by remember {
        mutableStateOf("none")
    }
    var selectedCollection by remember {
        mutableStateOf<RecipeCollectionEntity?>(null)
    }
    var recipeBeingEdited by remember {
        mutableStateOf<RecipeEntity?>(null)
    }
    var selectedCategory by remember {
        mutableStateOf("All")
    }
    var selectedSort by remember {
        mutableStateOf("Default")
    }
    var minimumRating by remember {
        mutableIntStateOf(0)
    }
    var selectedScreen by remember {
        mutableStateOf("Home")
    }

    val categories = listOf(
        "All",
        "Breakfast",
        "Lunch",
        "Dinner",
        "Dessert"
    )

    // Observe recipes visible to the logged-in user.

    val recipes by repository.getRecipesForUser(userEmail)
        .collectAsState(initial = emptyList())

    // Observe favorite recipes visible to the logged-in user.

    val favoriteRecipes by repository.getFavoriteRecipesForUser(userEmail)
        .collectAsState(initial = emptyList())
    val ratingSummaries by ratingRepository
        .getAllRatingSummaries()
        .collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    LaunchedEffect(selectedScreen) {
        if (selectedScreen == "Home" || selectedScreen == "Favorites") {
            listState.animateScrollToItem(0)
        }
    }

    // -----------------------------------------------------
    // INITIALIZE RECIPE DATA
    // -----------------------------------------------------

    LaunchedEffect(repository) {

        val existingRecipes =
            repository.getAllRecipes().first()

        if (existingRecipes.isEmpty()) {
            repository.insertRecipes(initialRecipes)
        }
    }

    // -----------------------------------------------------
    // SELECT HOME OR FAVORITES DATA
    // -----------------------------------------------------

    val displayedRecipes =
        if (selectedScreen == "Favorites") {
            favoriteRecipes
        } else {
            recipes
        }
// Personalized recommendations based on favorite categories.

    val categoryRecommendedRecipes =
        recommendRecipesByFavoriteCategories(
            allRecipes = recipes,
            favoriteRecipes = favoriteRecipes
        )
    val highlyRatedRecipes = recommendHighlyRatedRecipes(
        allRecipes = recipes,
        favoriteRecipes = favoriteRecipes,
        ratingSummaries = ratingSummaries
    )
    // -----------------------------------------------------
    // SEARCH AND CATEGORY FILTERING
    // -----------------------------------------------------

    val filteredRecipes = displayedRecipes.filter { recipe ->

        val matchesSearch = recipe.name.contains(
            searchText,
            ignoreCase = true
        )

        val matchesCategory =
            selectedCategory == "All" ||
                    recipe.category.equals(
                        selectedCategory,
                        ignoreCase = true
                    )

        matchesSearch && matchesCategory
    }
    val sortedRecipes = when (selectedSort) {

        "Name (A–Z)" -> {
            filteredRecipes.sortedBy { recipe ->
                recipe.name.lowercase()
            }
        }

        "Preparation time" -> {
            filteredRecipes.sortedBy { recipe ->
                Regex("\\d+")
                    .find(recipe.preparationTime)
                    ?.value
                    ?.toIntOrNull()
                    ?: Int.MAX_VALUE
            }
        }

        "Highest rated" -> {
            val ratingMap = ratingSummaries.associateBy {
                it.recipeId
            }

            filteredRecipes.sortedWith(
                compareByDescending<RecipeEntity> {
                    ratingMap[it.id]?.averageRating ?: 0.0
                }.thenByDescending {
                    ratingMap[it.id]?.ratingCount ?: 0
                }
            )
        }

        else -> filteredRecipes
    }
    val ratingFilteredRecipes = sortedRecipes.filter { recipe ->

        if (minimumRating == 0) {
            true
        } else {
            val averageRating = ratingSummaries
                .firstOrNull { it.recipeId == recipe.id }
                ?.averageRating ?: 0.0

            averageRating >= minimumRating
        }
    }
    // -----------------------------------------------------
    // MAIN SCAFFOLD
    // -----------------------------------------------------

    Scaffold(
        bottomBar = {

            // Hide navigation when recipe details are open.

            if (selectedRecipe == null && managementScreen == "none") {

                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {

                    // HOME

                    NavigationBarItem(
                        selected = selectedScreen == "Home",
                        onClick = {
                            selectedScreen = "Home"
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Home,
                                contentDescription = "Home"
                            )
                        },
                        label = {
                            Text("Home")
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )

                    // FAVORITES

                    NavigationBarItem(
                        selected = selectedScreen == "Favorites",
                        onClick = {
                            selectedScreen = "Favorites"
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = "Favorites"
                            )
                        },
                        label = {
                            Text("Favorites")
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )

                    // EXPLORE

                    NavigationBarItem(
                        selected = selectedScreen == "Explore",
                        onClick = {
                            selectedScreen = "Explore"
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Explore,
                                contentDescription = "Explore"
                            )
                        },
                        label = {
                            Text("Explore")
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }

    ) { paddingValues ->

        // -------------------------------------------------
        // SCREEN ROUTING
        // -------------------------------------------------

        if (selectedRecipe != null) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // RECIPE DETAILS
                RecipeDetailsScreen(
                    recipe = selectedRecipe!!,
                    ratingRepository = ratingRepository,
                    collectionRepository = collectionRepository,
                    userEmail = userEmail,
                    onBackClick = { selectedRecipe = null }
                )
            }

        } else if (managementScreen == "Settings") {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                SettingsScreen(
                    selectedTheme = selectedTheme,
                    onThemeChange = onThemeChange,
                    onBackClick = {
                        managementScreen = "none"
                    }
                )
            }

        } else if (managementScreen == "MyRecipes") {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // MY PERSONAL RECIPES
                MyRecipesScreen(
                    repository = repository,
                    ratingRepository = ratingRepository,
                    userEmail = userEmail,
                    onBackClick = {
                        managementScreen = "none"
                    },
                    onAddRecipeClick = {
                        recipeBeingEdited = null
                        managementScreen = "AddRecipe"
                    },
                    onEditRecipeClick = { recipe ->
                        recipeBeingEdited = recipe
                        managementScreen = "EditRecipe"
                    },
                    onRecipeClick = { recipe ->
                        selectedRecipe = recipe
                    }
                )
            }

        } else if (
            managementScreen == "MyCollections" &&
            selectedCollection == null
        ) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                MyCollectionsScreen(
                    collectionRepository = collectionRepository,
                    userEmail = userEmail,
                    onBackClick = {
                        managementScreen = "none"
                    },
                    onCollectionClick = { collection ->
                        selectedCollection = collection
                    }
                )
            }

        } else if (selectedCollection != null) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                CollectionDetailsScreen(
                    collection = selectedCollection!!,
                    collectionRepository = collectionRepository,
                    userEmail = userEmail,
                    onBackClick = {
                        selectedCollection = null
                    },
                    onRecipeClick = { recipe ->
                        selectedRecipe = recipe
                    }
                )
            }

        } else if (
            managementScreen == "AddRecipe" ||
            managementScreen == "EditRecipe"
        ) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // ADD OR EDIT RECIPE
                RecipeFormScreen(
                    repository = repository,
                    userEmail = userEmail,

                    recipeToEdit = if (managementScreen == "EditRecipe") {
                        recipeBeingEdited
                    } else {
                        null
                    },

                    onBackClick = {
                        managementScreen = "MyRecipes"
                    },

                    onSaveSuccess = {
                        recipeBeingEdited = null
                        managementScreen = "MyRecipes"
                    }
                )
            }

        } else if (selectedScreen == "Explore") {
            // -------------------------------------------------
            // ONLINE RECIPES SCREEN
            // -------------------------------------------------

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {

                OnlineRecipesScreen(
                    repository = repository,
                    onRecipeClick = { recipe ->
                        selectedRecipe = recipe
                    }
                )
            }

        } else {

            // -------------------------------------------------
            // HOME AND FAVORITES CONTENT
            // -------------------------------------------------

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)

            ) {

                // APPLICATION HEADER

                item {

                    if (selectedScreen == "Favorites") {

                        // FAVORITES HEADER

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {

                            Column(
                                modifier = Modifier.padding(22.dp)
                            ) {

                                Text(
                                    text = "❤️ My Favorites",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Your favorite recipes, all in one place.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                    } else {

                        // HOME WELCOME HEADER

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {

                            Column(
                                modifier = Modifier.padding(22.dp)
                            ) {

                                Text(
                                    text = "🍽️ RecipeBook",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {

                                    TextButton(
                                        onClick = {
                                            managementScreen = "MyRecipes"
                                        }
                                    ) {
                                        Text("My Recipes")
                                    }
                                    TextButton(
                                        onClick = {
                                            managementScreen = "MyCollections"
                                        }
                                    ) {
                                        Text("My Collections")
                                    }
                                    TextButton(
                                        onClick = onLogoutClick
                                    ) {
                                        Text("Log Out")
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        managementScreen = "Settings"
                                    }
                                ) {
                                    Text("Settings")
                                }
                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Discover delicious recipes!",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = "Find your next favorite meal.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )

                            }
                        }
                    }
                }
// RECOMMENDED FOR YOU

                if (selectedScreen == "Home") {

                    val recommendedRecipes = (
                            categoryRecommendedRecipes + highlyRatedRecipes
                            )
                        .distinctBy { it.id }
                        .take(5)

                    if (recommendedRecipes.isNotEmpty()) {

                        item {

                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {

                                Text(
                                    text = "Recommended for You",
                                    style = MaterialTheme.typography.titleLarge
                                )

                                Text(
                                    text = "Discover recipes you might enjoy.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {

                                    items(
                                        items = recommendedRecipes,
                                        key = { recipe -> "recommended_${recipe.id}" }
                                    ) { recipe ->

                                        Card(
                                            modifier = Modifier
                                                .width(220.dp)
                                                .clickable {
                                                    selectedRecipe = recipe
                                                },
                                            shape = RoundedCornerShape(16.dp),
                                            elevation = CardDefaults.cardElevation(
                                                defaultElevation = 3.dp
                                            )
                                        ) {

                                            Column {

                                                AsyncImage(
                                                    model = recipe.imageUrl,
                                                    contentDescription = recipe.name,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(120.dp),
                                                    contentScale = ContentScale.Crop
                                                )

                                                Column(
                                                    modifier = Modifier.padding(12.dp)
                                                ) {

                                                    Text(
                                                        text = recipe.name,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        maxLines = 1
                                                    )

                                                    Spacer(
                                                        modifier = Modifier.height(4.dp)
                                                    )

                                                    Text(
                                                        text = recipe.category,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )

                                                    RecipeCardRating(
                                                        recipeId = recipe.id,
                                                        ratingRepository = ratingRepository
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                // SEARCH FIELD

                item {

                    OutlinedTextField(
                        value = searchText,
                        onValueChange = {
                            searchText = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Search recipes...")
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp)
                    )

                }

                // CATEGORY FILTERS

                item {

                    Text(
                        text = "Categories",
                        style = MaterialTheme.typography.titleLarge
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        items(categories) { category ->

                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = {
                                    selectedCategory = category
                                },
                                label = {
                                    Text(category)
                                }
                            )
                        }
                    }
                }
// SORTING CONTROLS

                item {

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = "Sort recipes",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Minimum rating",
                            style = MaterialTheme.typography.titleMedium
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(
                                listOf(
                                    0,
                                    3,
                                    4,
                                    5
                                )
                            ) { rating ->

                                FilterChip(
                                    selected = minimumRating == rating,
                                    onClick = {
                                        minimumRating = rating
                                    },
                                    label = {
                                        Text(
                                            if (rating == 0) {
                                                "All"
                                            } else {
                                                "$rating stars & above"
                                            }
                                        )
                                    }
                                )
                            }
                        }
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            items(
                                listOf(
                                    "Default",
                                    "Name (A–Z)",
                                    "Preparation time",
                                    "Highest rated"
                                )
                            ) { sortOption ->

                                FilterChip(
                                    selected = selectedSort == sortOption,
                                    onClick = {
                                        selectedSort = sortOption
                                    },
                                    label = {
                                        Text(sortOption)
                                    }
                                )
                            }
                        }
                    }
                }
                // RECIPE LIST HEADING

                item {

                    Text(
                        text = if (selectedScreen == "Favorites") {
                            "Favorite Recipes"
                        } else {
                            "Popular Recipes"
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                // RECIPE CARDS

                items(
                    items = ratingFilteredRecipes,
                    key = { recipe -> recipe.id }
                ) { recipe ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedRecipe = recipe
                            },
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 4.dp
                        )
                    ) {

                        Column {

                            // RECIPE IMAGE WITH CATEGORY LABEL

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp),
                                contentAlignment = Alignment.BottomStart
                            ) {

                                AsyncImage(
                                    model = recipe.imageUrl,
                                    contentDescription = recipe.name,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(
                                            RoundedCornerShape(
                                                topStart = 20.dp,
                                                topEnd = 20.dp
                                            )
                                        ),
                                    contentScale = ContentScale.Crop
                                )

                                Surface(
                                    modifier = Modifier.padding(12.dp),
                                    shape = RoundedCornerShape(50.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = recipe.category,
                                        modifier = Modifier.padding(
                                            horizontal = 14.dp,
                                            vertical = 7.dp
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }

                            // RECIPE INFORMATION

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text(
                                        text = recipe.name,
                                        style = MaterialTheme.typography.titleLarge
                                    )

                                    Spacer(
                                        modifier = Modifier.height(8.dp)
                                    )

                                    Text(
                                        text = "◷  ${recipe.preparationTime}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    RecipeCardRating(
                                        recipeId = recipe.id,
                                        ratingRepository = ratingRepository
                                    )
                                }

                                // FAVORITE BUTTON

                                IconButton(
                                    onClick = {
                                        coroutineScope.launch {
                                            repository.updateFavoriteStatus(
                                                recipeId = recipe.id,
                                                favorite = !recipe.isFavorite
                                            )
                                        }
                                    }
                                ) {

                                    Text(
                                        text = if (recipe.isFavorite) "♥" else "♡",
                                        fontSize = 30.sp,
                                        color = if (recipe.isFavorite) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // EMPTY LIST MESSAGE

                if (filteredRecipes.isEmpty()) {

                    item {

                        if (selectedScreen == "Favorites") {

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {

                                Text(
                                    text = "♡",
                                    fontSize = 64.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = "No Favorites Yet",
                                    style = MaterialTheme.typography.titleLarge
                                )

                                Text(
                                    text = "Tap the heart on any recipe to save it here.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                        } else {

                            Text(
                                text = if (recipes.isEmpty()) {
                                    "Loading recipes..."
                                } else {
                                    "No recipes found."
                                },
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
        }
    }
}
}
