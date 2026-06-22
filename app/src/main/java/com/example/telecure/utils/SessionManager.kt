package com.example.telecure.utils

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("TeleCurePrefs", Context.MODE_PRIVATE)

    fun saveSession(uid: String, name: String, email: String, userType: String) {
        prefs.edit().apply {
            putString("uid", uid)
            putString("name", name)
            putString("email", email)
            putString("userType", userType)
            putBoolean("loggedIn", true)
            apply()
        }
    }

    fun getUserId(): String = prefs.getString("uid", "") ?: ""
    fun getUserName(): String = prefs.getString("name", "User") ?: "User"
    fun getUserEmail(): String = prefs.getString("email", "") ?: ""
    fun getUserType(): String = prefs.getString("userType", "patient") ?: "patient"
    fun isLoggedIn(): Boolean = prefs.getBoolean("loggedIn", false)
    fun saveFcmToken(token: String) = prefs.edit().putString("fcmToken", token).apply()
    fun getFcmToken(): String = prefs.getString("fcmToken", "") ?: ""

    fun clearSession() = prefs.edit().clear().apply()
}
