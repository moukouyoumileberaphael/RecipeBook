\# RecipeBook – Android Recipe Management Application



\## Overview



RecipeBook is an Android application developed using Kotlin and Jetpack Compose. It provides users with a convenient way to discover, organize, manage and save their favourite recipes.



The application combines local data storage with online recipe discovery to provide a practical cooking and recipe-management experience.



\## Features



\- \*\*User Authentication:\*\* Registration, login and session management.

\- \*\*Recipe Management:\*\* Create, edit and delete personal recipes.

\- \*\*Recipe Discovery:\*\* Explore online recipes using TheMealDB API.

\- \*\*Favorites:\*\* Save and manage favourite recipes.

\- \*\*Recipe Details:\*\* View ingredients, preparation time and cooking instructions.

\- \*\*Ingredient Checklist:\*\* Track ingredients while preparing a recipe.

\- \*\*Ratings:\*\* Rate recipes and view rating summaries.

\- \*\*Search and Filtering:\*\* Search recipes and filter by category, rating and other criteria.

\- \*\*Sorting:\*\* Organize recipes by name, preparation time and rating.

\- \*\*Collections:\*\* Create and manage personal recipe collections.

\- \*\*Recommendations:\*\* Discover recipes based on preferences and ratings.

\- \*\*Offline Support:\*\* Access locally stored recipes without an internet connection.

\- \*\*User Interface:\*\* Modern interface built with Jetpack Compose, including light and dark themes.



\## Technologies Used



| Technology | Purpose |

|---|---|

| Kotlin | Main programming language |

| Jetpack Compose | Modern Android UI |

| Room Database | Local data persistence |

| Kotlin Coroutines | Asynchronous operations |

| TheMealDB API | Online recipe data |

| Coil 3 | Image loading |

| Android Navigation | Screen navigation |

| Gradle | Build automation |



\## Architecture



The application uses a structured architecture separating the user interface, data access and business logic.



Main components include:



\- \*\*UI Layer:\*\* Jetpack Compose screens and components.

\- \*\*Data Layer:\*\* Room entities, DAOs and repositories.

\- \*\*Authentication:\*\* User accounts and session management.

\- \*\*Online Data:\*\* Integration with TheMealDB API.



\## Installation



1\. Clone the repository:



&#x20;  ```bash

&#x20;  git clone https://github.com/moukouyoumileberaphael/RecipeBook.git

&#x20;  ```



2\. Open the project in Android Studio.

3\. Allow Gradle to synchronize the project.

4\. Connect an Android device or start an emulator.

5\. Build and run the application.



\## Testing



The project includes tests covering important application components and functionality.



The release application was also built and launched successfully during project verification.



\## External API



Online recipes are retrieved using \[TheMealDB](https://www.themealdb.com/).



\## Screenshots



The following screenshots demonstrate the main RecipeBook application screens and features.



\### 1. Authentication



!\[Login](screenshots/01-login.png)



!\[Registration](screenshots/02-register.png)



\### 2. Main Application



!\[Home](screenshots/04-home.png)



!\[My Recipes](screenshots/06-my-recipes.png)



!\[Favorites](screenshots/08-favorites.png)



!\[Explore](screenshots/09-explore.png)



\### 3. Recipe Management



!\[My Collections](screenshots/07-my-collections.png)



!\[Create a Collection](screenshots/13-create-collection.png)



!\[Create a Recipe](screenshots/14-create-recipe.png)



\### 4. Recipe Details and Cooking



!\[Pancakes Recipe Details](screenshots/12-pancakes-recipe-details.png)



!\[Carrot Cake Recipe Details](screenshots/15-carrot-cake-recipe-details.png)



!\[Ingredients Checklist](screenshots/16-ingredients-checklist.png)



!\[Preparation Instructions](screenshots/17-preparation-instructions.png)



\### 5. Themes and Offline Behavior



!\[Light Theme Settings](screenshots/05-settings-light-theme.png)



!\[Dark Theme Settings](screenshots/10-settings-dark-theme.png)



!\[Explore While Offline](screenshots/11-explore-offline.png)



\## Author



\*\*MOUKOUYOU MILEBE RAPHAEL\*\*



Electronic Embedded Systems Engineering Student  

ESIGELEC



\## License



This project is available for educational and portfolio purposes. No formal open-source license has been specified.

