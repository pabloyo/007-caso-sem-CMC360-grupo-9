package com.example.rackify

import android.content.Context
import android.content.SharedPreferences

object SettingsManager {
    private const val PREF_NAME = "rackify_settings"
    private const val KEY_VIBRATION = "vibration_enabled"
    private const val KEY_NOTIFICATIONS = "notifications_enabled"

    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun isVibrationEnabled(context: Context): Boolean {
        return getPreferences(context).getBoolean(KEY_VIBRATION, true)
    }

    fun setVibrationEnabled(context: Context, enabled: Boolean) {
        getPreferences(context).edit().putBoolean(KEY_VIBRATION, enabled).apply()
    }

    fun isNotificationsEnabled(context: Context): Boolean {
        return getPreferences(context).getBoolean(KEY_NOTIFICATIONS, true)
    }

    fun setNotificationsEnabled(context: Context, enabled: Boolean) {
        getPreferences(context).edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply()
    }
}
