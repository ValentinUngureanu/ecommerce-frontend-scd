package com.ecommerce.app.util

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("user_session", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_USER_ID = "logged_user_id"
    }

    fun saveUserId(userId: Long) {
        prefs.edit().putLong(KEY_USER_ID, userId).apply()
    }

    fun getUserId(): Long {
        return prefs.getLong(KEY_USER_ID, -1L)
    }

    fun logout() {
        prefs.edit().clear().apply()
    }

    fun isLoggedIn(): Boolean {
        return getUserId() != -1L
    }
    fun getProfilePictureUrl(): String? {
        return prefs.getString("user_profile_pic", null)
    }
    fun saveProfilePictureUrl(url: String?) {
        prefs.edit().putString("user_profile_pic", url).apply()
    }
}