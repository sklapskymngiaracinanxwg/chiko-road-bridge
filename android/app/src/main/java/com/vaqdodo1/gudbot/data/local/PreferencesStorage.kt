package com.vaqdodo1.gudbot.data.local

import android.content.Context
import android.content.SharedPreferences

class PreferencesStorage(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE)

    fun readInt(key: String, fallback: Int): Int = prefs.getInt(key, fallback)

    fun writeInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    fun readBoolean(key: String, fallback: Boolean): Boolean = prefs.getBoolean(key, fallback)

    fun writeBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    fun readString(key: String, fallback: String): String = prefs.getString(key, fallback) ?: fallback

    fun writeString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val STORE_NAME = "chiko_road_bridge_store"
        const val KEY_BEST_FLOW = "best_flow"
        const val KEY_UNLOCKED = "unlocked_scheme"
        const val KEY_STARS = "scheme_stars"
        const val KEY_TUTORIAL_SEEN = "tutorial_seen"
        const val KEY_FLOW_SPEED = "flow_speed"
        const val KEY_ROUTE_MARKERS = "route_markers"
    }
}
