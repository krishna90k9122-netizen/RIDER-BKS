package com.example.riderbks.network

import android.content.Context
import com.example.riderbks.BuildConfig

class RiderSessionPreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var riderToken: String?
        get() = prefs.getString(KEY_TOKEN, null)
        set(value) = prefs.edit().putString(KEY_TOKEN, value).apply()

    var hasSeenOnboarding: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING_DONE, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING_DONE, value).apply()

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_LOGGED_IN, false)
        set(value) = prefs.edit().putBoolean(KEY_LOGGED_IN, value).apply()

    var isOnline: Boolean
        get() = prefs.getBoolean(KEY_IS_ONLINE, true)
        set(value) = prefs.edit().putBoolean(KEY_IS_ONLINE, value).apply()

    var notificationsEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIFICATIONS, true)
        set(value) = prefs.edit().putBoolean(KEY_NOTIFICATIONS, value).apply()

    var darkModeEnabled: Boolean
        get() = prefs.getBoolean(KEY_DARK_MODE, true)
        set(value) = prefs.edit().putBoolean(KEY_DARK_MODE, value).apply()

    var languageLabel: String
        get() = prefs.getString(KEY_LANGUAGE, "Hindi / English") ?: "Hindi / English"
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value).apply()

    var apiBaseUrl: String
        get() = prefs.getString(KEY_BASE_URL, BuildConfig.DEFAULT_BASE_URL)
            ?: BuildConfig.DEFAULT_BASE_URL
        set(value) = prefs.edit().putString(KEY_BASE_URL, value).apply()

    var activeOrderCode: String?
        get() = prefs.getString(KEY_ACTIVE_ORDER_CODE, null)
        set(value) = prefs.edit().putString(KEY_ACTIVE_ORDER_CODE, value).apply()

    var demoMode: Boolean
        get() = prefs.getBoolean(KEY_DEMO_MODE, true)
        set(value) = prefs.edit().putBoolean(KEY_DEMO_MODE, value).apply()

    fun clearSession() {
        prefs.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_ACTIVE_ORDER_CODE)
            .putBoolean(KEY_LOGGED_IN, false)
            .putBoolean(KEY_IS_ONLINE, false)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "bks_rider_session"
        private const val KEY_TOKEN = "rider_token"
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
        private const val KEY_LOGGED_IN = "logged_in"
        private const val KEY_IS_ONLINE = "is_online"
        private const val KEY_NOTIFICATIONS = "notifications_enabled"
        private const val KEY_DARK_MODE = "dark_mode_enabled"
        private const val KEY_LANGUAGE = "language_label"
        private const val KEY_BASE_URL = "api_base_url"
        private const val KEY_ACTIVE_ORDER_CODE = "active_order_code"
        private const val KEY_DEMO_MODE = "demo_mode"
    }
}
