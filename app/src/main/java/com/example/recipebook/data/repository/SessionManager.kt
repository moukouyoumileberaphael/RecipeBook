
package com.example.recipebook.data.repository

import android.content.Context

class SessionManager(context: Context) {

    private val preferences = context.getSharedPreferences(
        "recipebook_session",
        Context.MODE_PRIVATE
    )

    fun saveSession(email: String) {
        preferences.edit()
            .putString("logged_in_email", email)
            .apply()
    }

    fun getLoggedInEmail(): String? {
        return preferences.getString("logged_in_email", null)
    }

    fun clearSession() {
        preferences.edit()
            .remove("logged_in_email")
            .apply()
    }
}
