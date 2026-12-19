package com.asharabbas.vfitra.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.asharabbas.vfitra.data.FitnessRepository
import com.asharabbas.vfitra.data.Language
import com.asharabbas.vfitra.data.MealLibrary
import com.asharabbas.vfitra.data.MealSlot
import com.asharabbas.vfitra.data.SettingsStore
import com.asharabbas.vfitra.data.local.AppDatabase
import com.asharabbas.vfitra.data.local.toDomain
import com.asharabbas.vfitra.ui.trf
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Runs about every 15 minutes while any reminder is enabled. It shows only due,
 * enabled notifications, once per day/slot, and never speaks for a disabled switch.
 */
class ReminderWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext
        if (!Notifications.canPost(app)) return Result.success()

        val store = SettingsStore(app)
        val r = store.settingsOnce().reminders
        if (!ReminderScheduler.anyEnabled(r)) return Result.success()

        val db = AppDatabase.get(app)
        val profile = db.profileDao().getOnce()?.toDomain()
        val lang = profile?.language ?: Language.EN
        val now = LocalDateTime.now()
        val today = LocalDate.now()
        val todayEpoch = today.toEpochDay()
        val minute = now.hour * 60 + now.minute
        val dow = today.dayOfWeek.value
        val nowMs = System.currentTimeMillis()
        val prefs = app.getSharedPreferences(FitnessRepository.NOTIF_STATE_PREFS, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        var changed = false

        fun due(time: Int): Boolean = minute >= time && minute <= time + 29

        fun fireOnce(key: String, id: Int, channel: String, title: String, body: String) {
            val stamp = "$todayEpoch|$key"
            if (prefs.getString("sent_$key", null) == stamp) return
            Notifications.show(app, id, channel, title, body)
            editor.putString("sent_$key", stamp)
            changed = true
        }

        runCatching {
            val schedule = db.scheduleDao().getAllOnce().map { it.toDomain() }
            val todayPlan = schedule.firstOrNull { it.dayOfWeek == dow }
            val isRest = todayPlan?.isRest ?: true

            // Workout reminder
            if (r.workoutEnabled && dow in r.workoutDays && due(r.workoutTime) && todayPlan != null && !todayPlan.isRest && todayPlan.exercises.isNotEmpty()) {
                val title = if (lang == Language.UR) todayPlan.titleUr else todayPlan.titleEn
                val body = trf(lang, "notif_workout_body", title, trf(lang, "duration_min", todayPlan.durationMin))
                fireOnce("workout", 1001, Notifications.CH_WORKOUT, trf(lang, "notif_workout_title"), body)
            }

            // Rest-day reminder
            if (r.restDayEnabled && isRest && due(r.restDayTime)) {
                fireOnce("rest", 1301, Notifications.CH_WORKOUT, trf(lang, "notif_rest_title"), trf(lang, "notif_rest_body"))
            }

            // Meal reminders
            if (r.mealEnabled) {
                val overrides = store.mealOverrides.first()
                fun mealFor(slot: MealSlot) = (
                    if (overrides.epochDay == todayEpoch) overrides.slots[slot.name]?.let { MealLibrary.get(it) } else null
                    )?.takeIf { it.slot == slot } ?: MealLibrary.pick(profile, slot, todayEpoch, 0)
                if (due(r.breakfastTime)) {
                    val m = mealFor(MealSlot.BREAKFAST)
                    fireOnce("breakfast", 1101, Notifications.CH_MEALS, trf(lang, "notif_breakfast_title"), trf(lang, "notif_breakfast_body", m.name.get(lang)))
                }
                if (due(r.lunchTime)) {
                    val m = mealFor(MealSlot.LUNCH)
                    fireOnce("lunch", 1102, Notifications.CH_MEALS, trf(lang, "notif_lunch_title"), trf(lang, "notif_lunch_body", m.name.get(lang)))
                }
                if (due(r.snackTime)) {
                    val m = mealFor(MealSlot.SNACK)
                    fireOnce("snack", 1103, Notifications.CH_MEALS, trf(lang, "notif_snack_title"), trf(lang, "notif_snack_body", m.name.get(lang)))
                }
                if (due(r.dinnerTime)) {
                    val m = mealFor(MealSlot.DINNER)
                    fireOnce("dinner", 1104, Notifications.CH_MEALS, trf(lang, "notif_dinner_title"), trf(lang, "notif_dinner_body", m.name.get(lang)))
                }
            }

            // Water reminder: active hours, interval since last nudge or logged glass.
            if (r.waterEnabled && minute >= r.waterStart && minute <= r.waterEnd) {
                val lastReminder = prefs.getLong("last_water_reminder", 0L)
                val lastLog = prefs.getLong("last_water_log", 0L)
                val last = maxOf(lastReminder, lastLog)
                if (last == 0L || nowMs - last >= r.waterIntervalMin * 60_000L) {
                    val glass = profile?.waterGlassMl ?: 200
                    fireOnce("water_service", 1201, Notifications.CH_WATER, trf(lang, "notif_water_title"), trf(lang, "notif_water_body", glass))
                    // The service key changes every interval, so a glass can be suggested several times a day.
                    editor.remove("sent_water_service")
                    editor.putLong("last_water_reminder", nowMs)
                    changed = true
                }
            }

            // Weekly progress reminder
            if (r.weeklyEnabled && dow == r.weeklyDay && due(r.weeklyTime)) {
                fireOnce("weekly", 1401, Notifications.CH_PROGRESS, trf(lang, "notif_weekly_title"), trf(lang, "notif_weekly_body"))
            }
        }

        if (changed) editor.apply()
        return Result.success()
    }
}
