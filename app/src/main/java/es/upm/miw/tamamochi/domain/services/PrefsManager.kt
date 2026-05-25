package es.upm.miw.tamamochi.domain.services

import android.content.Context
import android.content.SharedPreferences

class PrefsManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var timeMultiplier: Long
        get() = prefs.getLong(KEY_TIME_MULTIPLIER, 9L)
        set(value) = prefs.edit().putLong(KEY_TIME_MULTIPLIER, value).apply()

    var notificationsEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIFS_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_NOTIFS_ENABLED, value).apply()

    var appLanguage: String
        get() = prefs.getString(KEY_APP_LANGUAGE, "es") ?: "es"
        set(value) = prefs.edit().putString(KEY_APP_LANGUAGE, value).apply()

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "tamamochi_prefs"
        private const val KEY_TIME_MULTIPLIER = "time_multiplier"
        private const val KEY_NOTIFS_ENABLED = "notifs_enabled"
        private const val KEY_APP_LANGUAGE = "app_language"
    }
}