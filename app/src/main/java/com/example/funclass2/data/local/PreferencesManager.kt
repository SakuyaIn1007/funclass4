package com.example.funclass2.data.local

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {

    private val loginPrefs: SharedPreferences =
        context.getSharedPreferences(PREFS_LOGIN, Context.MODE_PRIVATE)

    private val classroomPrefs: SharedPreferences =
        context.getSharedPreferences(PREFS_CLASSROOM, Context.MODE_PRIVATE)

    var isLoggedIn: Boolean
        get() = loginPrefs.getBoolean(KEY_IS_LOGGED_IN, false)
        set(value) = loginPrefs.edit().putBoolean(KEY_IS_LOGGED_IN, value).apply()

    var username: String
        get() = loginPrefs.getString(KEY_USERNAME, "") ?: ""
        set(value) = loginPrefs.edit().putString(KEY_USERNAME, value).apply()

    var realName: String
        get() = loginPrefs.getString(KEY_REAL_NAME, "") ?: ""
        set(value) = loginPrefs.edit().putString(KEY_REAL_NAME, value).apply()

    var userId: Int
        get() = loginPrefs.getInt(KEY_USER_ID, 0)
        set(value) = loginPrefs.edit().putInt(KEY_USER_ID, value).apply()

    var userRole: String
        get() = loginPrefs.getString(KEY_USER_ROLE, "") ?: ""
        set(value) = loginPrefs.edit().putString(KEY_USER_ROLE, value).apply()

    var headimg: String
        get() = loginPrefs.getString(KEY_HEADIMG, "") ?: ""
        set(value) = loginPrefs.edit().putString(KEY_HEADIMG, value).apply()

    var token: String
        get() = loginPrefs.getString(KEY_TOKEN, "") ?: ""
        set(value) = loginPrefs.edit().putString(KEY_TOKEN, value).apply()

    var phone: String
        get() = loginPrefs.getString(KEY_PHONE, "") ?: ""
        set(value) = loginPrefs.edit().putString(KEY_PHONE, value).apply()

    var classroomRealName: String
        get() = classroomPrefs.getString(KEY_CLASSROOM_REAL_NAME, "") ?: ""
        set(value) = classroomPrefs.edit().putString(KEY_CLASSROOM_REAL_NAME, value).apply()

    fun saveLoginInfo(
        username: String,
        realName: String?,
        userId: Int?,
        userRole: String?,
        headimg: String?,
        token: String?,
        phone: String?
    ) {
        loginPrefs.edit()
            .putString(KEY_USERNAME, username)
            .putString(KEY_REAL_NAME, realName)
            .putInt(KEY_USER_ID, userId ?: 0)
            .putString(KEY_USER_ROLE, userRole)
            .putString(KEY_HEADIMG, headimg)
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_TOKEN, token)
            .putString(KEY_PHONE, phone)
            .apply()
    }

    fun logout() {
        loginPrefs.edit().clear().apply()
    }

    fun clearAll() {
        loginPrefs.edit().clear().apply()
        classroomPrefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_LOGIN = "login_prefs"
        private const val PREFS_CLASSROOM = "classroom_prefs"
        private const val KEY_IS_LOGGED_IN = "isLoggedIn"
        private const val KEY_USERNAME = "username"
        private const val KEY_REAL_NAME = "realName"
        private const val KEY_USER_ID = "userId"
        private const val KEY_USER_ROLE = "userRole"
        private const val KEY_HEADIMG = "headimg"
        private const val KEY_TOKEN = "token"
        private const val KEY_PHONE = "phone"
        private const val KEY_CLASSROOM_REAL_NAME = "realName"
    }
}
