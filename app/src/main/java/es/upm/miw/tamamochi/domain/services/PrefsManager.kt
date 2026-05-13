package es.upm.miw.tamamochi.domain.services

import android.content.Context
import android.content.SharedPreferences

class PrefsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "tamamochi_prefs"
        private const val KEY_TIME_MULTIPLIER = "time_multiplier"
        private const val KEY_NOTIFS_ENABLED = "notifs_enabled"
    }

    var timeMultiplier: Long
        get() = prefs.getLong(KEY_TIME_MULTIPLIER, 3600L) // 3600L por defecto
        set(value) = prefs.edit().putLong(KEY_TIME_MULTIPLIER, value).apply()

    var notificationsEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIFS_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_NOTIFS_ENABLED, value).apply()

    // Método para limpiar todas las preferencias si fuera necesario
    fun clear() {
        prefs.edit().clear().apply()
    }
}