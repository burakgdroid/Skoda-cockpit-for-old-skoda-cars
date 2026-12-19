package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.AmbientAccent
import com.example.model.CockpitPreferences
import com.example.model.MaintenanceItem
import com.example.model.RapidEngine
import com.example.model.RapidTrim
import com.example.model.SpeedUnit
import com.example.model.defaultMaintenanceItems
import org.json.JSONArray
import org.json.JSONObject

class PreferencesRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadPreferences(): CockpitPreferences {
        val engineName = prefs.getString(KEY_ENGINE, RapidEngine.TSI_10_95.name)
        val trimName = prefs.getString(KEY_TRIM, RapidTrim.MONTE_CARLO.name)
        val accentName = prefs.getString(KEY_ACCENT, AmbientAccent.SPORT_RED.name)
        val unitName = prefs.getString(KEY_UNIT, SpeedUnit.KMH.name)

        return CockpitPreferences(
            vehicleNickname = prefs.getString(KEY_NICKNAME, "2017 Škoda Rapid Spaceback") ?: "2017 Škoda Rapid Spaceback",
            selectedEngine = RapidEngine.entries.firstOrNull { it.name == engineName } ?: RapidEngine.TSI_10_95,
            selectedTrim = RapidTrim.entries.firstOrNull { it.name == trimName } ?: RapidTrim.MONTE_CARLO,
            odometerKm = prefs.getInt(KEY_ODOMETER, 112450),
            ambientAccent = AmbientAccent.entries.firstOrNull { it.name == accentName } ?: AmbientAccent.SPORT_RED,
            darkTheme = prefs.getBoolean(KEY_DARK_THEME, true),
            speedUnit = SpeedUnit.entries.firstOrNull { it.name == unitName } ?: SpeedUnit.KMH,
            speedLimitKmh = prefs.getInt(KEY_SPEED_LIMIT, 120),
            keepScreenOn = prefs.getBoolean(KEY_KEEP_SCREEN_ON, true),
            dimNightOverlay = prefs.getBoolean(KEY_DIM_NIGHT, false)
        )
    }

    fun savePreferences(preferences: CockpitPreferences) {
        prefs.edit()
            .putString(KEY_NICKNAME, preferences.vehicleNickname)
            .putString(KEY_ENGINE, preferences.selectedEngine.name)
            .putString(KEY_TRIM, preferences.selectedTrim.name)
            .putInt(KEY_ODOMETER, preferences.odometerKm)
            .putString(KEY_ACCENT, preferences.ambientAccent.name)
            .putBoolean(KEY_DARK_THEME, preferences.darkTheme)
            .putString(KEY_UNIT, preferences.speedUnit.name)
            .putInt(KEY_SPEED_LIMIT, preferences.speedLimitKmh)
            .putBoolean(KEY_KEEP_SCREEN_ON, preferences.keepScreenOn)
            .putBoolean(KEY_DIM_NIGHT, preferences.dimNightOverlay)
            .apply()
    }

    fun loadMaintenanceItems(): List<MaintenanceItem> {
        val raw = prefs.getString(KEY_MAINTENANCE, null) ?: return defaultMaintenanceItems()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        MaintenanceItem(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            category = obj.optString("category", "Periyodik"),
                            nextDueKm = obj.optInt("nextDueKm", 120000),
                            note = obj.optString("note", ""),
                            completed = obj.optBoolean("completed", false)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            defaultMaintenanceItems()
        }
    }

    fun saveMaintenanceItems(items: List<MaintenanceItem>) {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
                .put("id", item.id)
                .put("title", item.title)
                .put("category", item.category)
                .put("nextDueKm", item.nextDueKm)
                .put("note", item.note)
                .put("completed", item.completed)
            array.put(obj)
        }
        prefs.edit().putString(KEY_MAINTENANCE, array.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "rapid_spaceback_cockpit_prefs"
        private const val KEY_NICKNAME = "nickname"
        private const val KEY_ENGINE = "engine"
        private const val KEY_TRIM = "trim"
        private const val KEY_ODOMETER = "odometer"
        private const val KEY_ACCENT = "accent"
        private const val KEY_DARK_THEME = "dark_theme"
        private const val KEY_UNIT = "unit"
        private const val KEY_SPEED_LIMIT = "speed_limit"
        private const val KEY_KEEP_SCREEN_ON = "keep_screen_on"
        private const val KEY_DIM_NIGHT = "dim_night"
        private const val KEY_MAINTENANCE = "maintenance_items"
    }
}
