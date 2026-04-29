package com.splitease.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * Manages JWT token storage using SharedPreferences.
 */
class TokenManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)

    var token: String?
        get() = prefs.getString(Constants.KEY_TOKEN, null)
        set(value) = prefs.edit().putString(Constants.KEY_TOKEN, value).apply()

    var refreshToken: String?
        get() = prefs.getString(Constants.KEY_REFRESH_TOKEN, null)
        set(value) = prefs.edit().putString(Constants.KEY_REFRESH_TOKEN, value).apply()

    var userId: Int
        get() = prefs.getInt(Constants.KEY_USER_ID, -1)
        set(value) = prefs.edit().putInt(Constants.KEY_USER_ID, value).apply()

    var username: String?
        get() = prefs.getString(Constants.KEY_USERNAME, null)
        set(value) = prefs.edit().putString(Constants.KEY_USERNAME, value).apply()

    var email: String?
        get() = prefs.getString(Constants.KEY_EMAIL, null)
        set(value) = prefs.edit().putString(Constants.KEY_EMAIL, value).apply()

    var displayName: String?
        get() = prefs.getString(Constants.KEY_DISPLAY_NAME, null)
        set(value) = prefs.edit().putString(Constants.KEY_DISPLAY_NAME, value).apply()

    val isLoggedIn: Boolean
        get() = token != null

    fun saveUser(id: Int, username: String, email: String, displayName: String?,
                 accessToken: String, refreshToken: String) {
        this.userId = id
        this.username = username
        this.email = email
        this.displayName = displayName ?: username
        this.token = accessToken
        this.refreshToken = refreshToken
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
