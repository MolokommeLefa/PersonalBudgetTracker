package com.budgettracker.util

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("budget_session", Context.MODE_PRIVATE)

    fun save(userId: Int, username: String) =
        prefs.edit().putInt("userId", userId).putString("username", username).apply()

    fun userId(): Int = prefs.getInt("userId", -1)
    fun username(): String = prefs.getString("username", "") ?: ""
    fun isLoggedIn(): Boolean = userId() != -1
    fun logout() = prefs.edit().clear().apply()
}
