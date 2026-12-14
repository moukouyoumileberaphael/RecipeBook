
package com.example.recipebook

import android.content.Context

class ThemePreferences(context: Context) {

    private val preferences = context.getSharedPreferences(
        "recipebook_theme_preferences",
        Context.MODE_PRIVATE
    )

    fun saveTheme(theme: String) {
        preferences.edit()
            .putString("selected_theme", theme)
            .apply()
    }

    fun getTheme(): String {
        return preferences.getString(
            "selected_theme",
            "System"
        ) ?: "System"
    }
}
