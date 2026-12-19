package com.asharabbas.vfitra.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

val Context.vfitraDataStore: DataStore<Preferences> by preferencesDataStore(name = "vfitra_prefs")

data class MealOverrides(
    val epochDay: Long = 0L,
    val slots: Map<String, String> = emptyMap(),
)

/** Small, private, on-device preference store for theme, reminder switches and meal swaps. */
class SettingsStore(private val context: Context) {
    private object Keys {
        val THEME = stringPreferencesKey("theme_mode")
        val REMINDERS = stringPreferencesKey("reminders_json")
        val MEAL_OVERRIDES = stringPreferencesKey("meal_overrides_json")
        val OVERRIDE_DAY = longPreferencesKey("meal_overrides_day")
    }

    private val prefs = context.vfitraDataStore

    val settings: Flow<AppSettings> = prefs.data
        .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
        .map { p ->
            val theme = runCatching { ThemeMode.valueOf(p[Keys.THEME] ?: ThemeMode.SYSTEM.name) }
                .getOrDefault(ThemeMode.SYSTEM)
            val reminders = p[Keys.REMINDERS]?.let { decodeReminders(it) } ?: ReminderSettings()
            AppSettings(theme, reminders)
        }

    val mealOverrides: Flow<MealOverrides> = prefs.data
        .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
        .map { p ->
            val day = p[Keys.OVERRIDE_DAY] ?: 0L
            val map = p[Keys.MEAL_OVERRIDES]?.let { decodeOverrides(it) } ?: emptyMap()
            MealOverrides(day, map)
        }

    suspend fun settingsOnce(): AppSettings = settings.first()

    suspend fun setTheme(mode: ThemeMode) {
        prefs.edit { it[Keys.THEME] = mode.name }
    }

    suspend fun setReminders(r: ReminderSettings) {
        prefs.edit { it[Keys.REMINDERS] = encodeReminders(r) }
    }

    suspend fun setMealOverride(epochDay: Long, slot: MealSlot, mealId: String) {
        prefs.edit { p ->
            val oldDay = p[Keys.OVERRIDE_DAY] ?: 0L
            val map = (if (oldDay == epochDay) p[Keys.MEAL_OVERRIDES]?.let { decodeOverrides(it) } else null)
                ?.toMutableMap() ?: mutableMapOf()
            map[slot.name] = mealId
            p[Keys.OVERRIDE_DAY] = epochDay
            p[Keys.MEAL_OVERRIDES] = encodeOverrides(map)
        }
    }

    private fun encodeReminders(r: ReminderSettings): String = JSONObject().apply {
        put("workoutEnabled", r.workoutEnabled)
        put("workoutTime", r.workoutTime)
        put("workoutDays", JSONArray(r.workoutDays.sorted()))
        put("mealEnabled", r.mealEnabled)
        put("breakfastTime", r.breakfastTime)
        put("lunchTime", r.lunchTime)
        put("snackTime", r.snackTime)
        put("dinnerTime", r.dinnerTime)
        put("waterEnabled", r.waterEnabled)
        put("waterIntervalMin", r.waterIntervalMin)
        put("waterStart", r.waterStart)
        put("waterEnd", r.waterEnd)
        put("restDayEnabled", r.restDayEnabled)
        put("restDayTime", r.restDayTime)
        put("weeklyEnabled", r.weeklyEnabled)
        put("weeklyDay", r.weeklyDay)
        put("weeklyTime", r.weeklyTime)
    }.toString()

    private fun decodeReminders(raw: String): ReminderSettings = runCatching {
        val o = JSONObject(raw)
        val days = mutableSetOf<Int>()
        o.optJSONArray("workoutDays")?.let { a -> for (i in 0 until a.length()) days.add(a.optInt(i)) }
        ReminderSettings(
            workoutEnabled = o.optBoolean("workoutEnabled", false),
            workoutTime = o.optInt("workoutTime", 7 * 60),
            workoutDays = days.ifEmpty { setOf(1, 3, 5) },
            mealEnabled = o.optBoolean("mealEnabled", false),
            breakfastTime = o.optInt("breakfastTime", 8 * 60),
            lunchTime = o.optInt("lunchTime", 13 * 60 + 30),
            snackTime = o.optInt("snackTime", 17 * 60),
            dinnerTime = o.optInt("dinnerTime", 20 * 60),
            waterEnabled = o.optBoolean("waterEnabled", false),
            waterIntervalMin = o.optInt("waterIntervalMin", 120),
            waterStart = o.optInt("waterStart", 8 * 60),
            waterEnd = o.optInt("waterEnd", 22 * 60),
            restDayEnabled = o.optBoolean("restDayEnabled", false),
            restDayTime = o.optInt("restDayTime", 10 * 60),
            weeklyEnabled = o.optBoolean("weeklyEnabled", false),
            weeklyDay = o.optInt("weeklyDay", 7),
            weeklyTime = o.optInt("weeklyTime", 18 * 60),
        )
    }.getOrDefault(ReminderSettings())

    private fun encodeOverrides(map: Map<String, String>): String = JSONObject().apply {
        map.forEach { (k, v) -> put(k, v) }
    }.toString()

    private fun decodeOverrides(raw: String): Map<String, String> = runCatching {
        val o = JSONObject(raw)
        o.keys().asSequence().associateWith { key -> o.optString(key) }.filterValues { it.isNotBlank() }
    }.getOrDefault(emptyMap())
}
