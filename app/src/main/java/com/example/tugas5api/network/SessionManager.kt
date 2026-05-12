package com.example.tugas5api.network

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("AppSession", Context.MODE_PRIVATE)

    fun saveSession(token: String, name: String) {
        val editor = prefs.edit()
        editor.putString("USER_TOKEN", token)
        editor.putString("USER_NAME", name)
        editor.apply() }

    fun getAuthToken(): String? {
        val token = prefs.getString("USER_TOKEN", null)
        return if (token != null) "Bearer $token" else null }

    fun getUserName(): String? {
        return prefs.getString("USER_NAME", "User") }

    fun clearSession() {
        prefs.edit().clear().apply() }
}