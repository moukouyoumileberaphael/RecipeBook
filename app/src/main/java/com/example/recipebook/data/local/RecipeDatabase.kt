
package com.example.recipebook.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        RecipeEntity::class,
        UserEntity::class,
        RecipeRatingEntity::class,
        RecipeCollectionEntity::class,
        CollectionRecipeCrossRef::class
    ],
    version = 8,
    exportSchema = false
)
abstract class RecipeDatabase : RoomDatabase() {

    abstract fun recipeDao(): RecipeDao

    abstract fun userDao(): UserDao

    abstract fun recipeRatingDao(): RecipeRatingDao

    abstract fun recipeCollectionDao(): RecipeCollectionDao
    abstract fun collectionRecipeDao(): CollectionRecipeDao
    companion object {

        @Volatile
        private var INSTANCE: RecipeDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE recipes ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE recipes ADD COLUMN description TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE recipes ADD COLUMN ingredients TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE recipes ADD COLUMN instructions TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `users` (
                        `email` TEXT NOT NULL,
                        `passwordHash` TEXT NOT NULL,
                        `passwordSalt` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`email`)
                    )
                    """.trimIndent()
                )
            }
        }

        // Version 4 -> 5: add recipe ownership
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE recipes ADD COLUMN ownerEmail TEXT DEFAULT NULL"
                )
            }
        }

        // Version 5 -> 6: add recipe ratings
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `recipe_ratings` (
                        `recipeId` INTEGER NOT NULL,
                        `userEmail` TEXT NOT NULL,
                        `rating` INTEGER NOT NULL,
                        `ratedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`recipeId`, `userEmail`),
                        FOREIGN KEY(`recipeId`)
                            REFERENCES `recipes`(`id`)
                            ON UPDATE NO ACTION
                            ON DELETE CASCADE
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_recipe_ratings_userEmail`
                    ON `recipe_ratings` (`userEmail`)
                    """.trimIndent()
                )
            }
        }

        // Version 6 -> 7: add recipe collections
        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `recipe_collections` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `ownerEmail` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE UNIQUE INDEX IF NOT EXISTS
                    `index_recipe_collections_ownerEmail_name`
                    ON `recipe_collections` (`ownerEmail`, `name`)
                    """.trimIndent()
                )
            }
        }
        // Version 7 -> 8: connect collections and recipes
        private val MIGRATION_7_8 = object : Migration(7, 8)
        {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS `collection_recipe_cross_ref` (
                `collectionId` INTEGER NOT NULL,
                `recipeId` INTEGER NOT NULL,
                PRIMARY KEY(`collectionId`, `recipeId`),
                FOREIGN KEY(`collectionId`)
                    REFERENCES `recipe_collections`(`id`)
                    ON UPDATE NO ACTION
                    ON DELETE CASCADE,
                FOREIGN KEY(`recipeId`)
                    REFERENCES `recipes`(`id`)
                    ON UPDATE NO ACTION
                    ON DELETE CASCADE
            )
            """.trimIndent()
                )

                db.execSQL(
                    """
            CREATE INDEX IF NOT EXISTS
            `index_collection_recipe_cross_ref_recipeId`
            ON `collection_recipe_cross_ref` (`recipeId`)
            """.trimIndent()
                )

            }

        }
        fun getDatabase(context: Context): RecipeDatabase {
            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RecipeDatabase::class.java,
                    "recipe_database"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7
                    )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8
                    )
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
