package com.ecommerce.app.util

import android.content.Context
import android.content.SharedPreferences



class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("user_session", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_USER_ID = "logged_user_id"
        private const val KEY_PROFILE_PIC = "user_profile_pic"
        private const val KEY_USERNAME = "user_username"
        private const val KEY_EMAIL = "user_email"
        private const val KEY_PHONE = "user_phone"
        private const val KEY_LOCATION = "user_location"
    }

    // --- ID UTILIZATOR ---
    fun saveUserId(userId: Long) {
        prefs.edit().putLong(KEY_USER_ID, userId).apply()
    }

    fun getUserId(): Long {
        return prefs.getLong(KEY_USER_ID, -1L)
    }

    // --- POZĂ PROFIL ---
    fun saveProfilePictureUrl(url: String?) {
        prefs.edit().putString(KEY_PROFILE_PIC, url).apply()
    }

    fun getProfilePictureUrl(): String? {
        return prefs.getString(KEY_PROFILE_PIC, null)
    }

    // --- USERNAME ---
    fun saveUsername(username: String?) {
        prefs.edit().putString(KEY_USERNAME, username).apply()
    }

    fun getUsername(): String {
        return prefs.getString(KEY_USERNAME, "") ?: ""
    }

    // --- EMAIL ---
    fun saveEmail(email: String?) {
        prefs.edit().putString(KEY_EMAIL, email).apply()
    }

    fun getEmail(): String {
        return prefs.getString(KEY_EMAIL, "") ?: ""
    }

    // --- TELEFON (Nou) ---
    fun savePhone(phone: String?) {
        prefs.edit().putString(KEY_PHONE, phone).apply()
    }

    fun getPhone(): String {
        return prefs.getString(KEY_PHONE, "Nespecificat") ?: "Nespecificat"
    }

    // --- LOCAȚIE (Nou) ---
    fun saveLocation(location: String?) {
        prefs.edit().putString(KEY_LOCATION, location).apply()
    }

    fun getLocation(): String {
        return prefs.getString(KEY_LOCATION, "Nespecificat") ?: "Nespecificat"
    }

    // --- SESIUNE ---
    fun logout() {
        prefs.edit().clear().apply()
    }

    fun isLoggedIn(): Boolean {
        return getUserId() != -1L
    }
}