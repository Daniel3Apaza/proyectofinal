package com.dan.proyecto_final.util

import android.content.Context

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("dogwalk_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TOKEN = "token"
        private const val KEY_ROLE = "role"
        private const val KEY_USER_ID = "user_id"

        private const val KEY_WALKER_ACTIVE = "walker_active"
    }

    fun saveSession(token: String, role: String, userId: Int) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_ROLE, role)
            .putInt(KEY_USER_ID, userId)
            .apply()
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun isLoggedIn(): Boolean = !getToken().isNullOrEmpty()

    fun getRole(): String? = prefs.getString(KEY_ROLE, null)

    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)

    // ✅ NUEVO
    fun setWalkerActive(active: Boolean) {
        prefs.edit().putBoolean(KEY_WALKER_ACTIVE, active).apply()
    }

    fun isWalkerActive(): Boolean = prefs.getBoolean(KEY_WALKER_ACTIVE, false)

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
