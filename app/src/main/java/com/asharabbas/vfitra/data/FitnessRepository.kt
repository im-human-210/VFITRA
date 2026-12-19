package com.asharabbas.vfitra.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import com.asharabbas.vfitra.data.local.AppDatabase
import com.asharabbas.vfitra.data.local.MealCompletionEntity
import com.asharabbas.vfitra.data.local.MeasurementEntity
import com.asharabbas.vfitra.data.local.WaterEntryEntity
import com.asharabbas.vfitra.data.local.toDomain
import com.asharabbas.vfitra.data.local.toEntity
import com.asharabbas.vfitra.notifications.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Single source of truth for all local data. Nothing here leaves the device. */
class FitnessRepository(private val context: Context) {
    private val db = AppDatabase.get(context)
    private val settingsStore = SettingsStore(context)

    val profile: Flow<UserProfile?> = db.profileDao().observe().map { it?.toDomain() }
    val schedule: Flow<List<WorkoutDay>> = db.scheduleDao().observeAll().map { list -> list.map { it.toDomain() } }
    val sessions: Flow<List<WorkoutSession>> = db.sessionDao().observeAll().map { list -> list.map { it.toDomain() } }
    val waterEntries: Flow<List<WaterEntry>> = db.waterDao().observeAll().map { list -> list.map { it.toDomain() } }
    val mealCompletions: Flow<List<MealCompletion>> = db.mealDao().observeAll().map { list -> list.map { it.toDomain() } }
    val measurements: Flow<List<BodyMeasurement>> = db.measurementDao().observeAll().map { list -> list.map { it.toDomain() } }
    val settings: Flow<AppSettings> = settingsStore.settings
    val mealOverrides: Flow<MealOverrides> = settingsStore.mealOverrides

    suspend fun getProfileOnce(): UserProfile? = db.profileDao().getOnce()?.toDomain()
    suspend fun getScheduleOnce(): List<WorkoutDay> = db.scheduleDao().getAllOnce().map { it.toDomain() }
    suspend fun getSessionsOnce(): List<WorkoutSession> = db.sessionDao().getAllOnce().map { it.toDomain() }
    suspend fun getWaterOnce(): List<WaterEntry> = db.waterDao().getAllOnce().map { it.toDomain() }
    suspend fun getSettingsOnce(): AppSettings = settingsStore.settingsOnce()

    /** Save profile and (re)build the weekly plan from the latest preferences. */
    suspend fun saveProfile(profile: UserProfile, regenerate: Boolean = true) {
        db.profileDao().upsert(profile.toEntity())
        if (regenerate) {
            val days = PlanGenerator.generate(profile)
            db.scheduleDao().replaceAll(days.map { it.toEntity() })
        }
    }

    suspend fun regenerateSchedule() {
        val profile = getProfileOnce() ?: return
        db.scheduleDao().replaceAll(PlanGenerator.generate(profile).map { it.toEntity() })
    }

    /** Swap the contents of two week days, so a workout can move to another day. */
    suspend fun rescheduleDay(from: Int, to: Int) {
        if (from == to || from !in 1..7 || to !in 1..7) return
        val all = getScheduleOnce().associateBy { it.dayOfWeek }.toMutableMap()
        val a = all[from] ?: return
        val b = all[to] ?: return
        all[from] = b.copy(dayOfWeek = from)
        all[to] = a.copy(dayOfWeek = to)
        db.scheduleDao().replaceAll(all.values.sortedBy { it.dayOfWeek }.map { it.toEntity() })
    }

    suspend fun addWater(epochDay: Long, amountMl: Int) {
        if (amountMl <= 0) return
        val now = System.currentTimeMillis()
        db.waterDao().insert(WaterEntryEntity(epochDay = epochDay, amountMl = amountMl, timestamp = now))
        context.getSharedPreferences(NOTIF_STATE_PREFS, Context.MODE_PRIVATE)
            .edit().putLong("last_water_log", now).apply()
    }

    suspend fun undoLastWater(epochDay: Long) {
        if (epochDay != java.time.LocalDate.now().toEpochDay()) return
        db.waterDao().lastForDay(epochDay)?.let { db.waterDao().deleteById(it.id) }
    }

    suspend fun completeMeal(epochDay: Long, slot: MealSlot, mealId: String) {
        db.mealDao().upsert(MealCompletionEntity(epochDay = epochDay, mealId = mealId, slot = slot.name, timestamp = System.currentTimeMillis()))
    }

    suspend fun uncompleteMeal(epochDay: Long, slot: MealSlot) {
        db.mealDao().delete(epochDay, slot.name)
    }

    suspend fun swapMeal(epochDay: Long, slot: MealSlot, mealId: String) {
        settingsStore.setMealOverride(epochDay, slot, mealId)
    }

    suspend fun saveSession(session: WorkoutSession) {
        db.sessionDao().insert(session.toEntity())
    }

    suspend fun addMeasurement(epochDay: Long, weightKg: Float?, waistCm: Float?, chestCm: Float?, notes: String) {
        db.measurementDao().insert(MeasurementEntity(epochDay = epochDay, weightKg = weightKg, waistCm = waistCm, chestCm = chestCm, notes = notes.trim()))
    }

    suspend fun deleteMeasurement(id: Long) = db.measurementDao().deleteById(id)

    suspend fun updateTheme(mode: ThemeMode) = settingsStore.setTheme(mode)

    suspend fun updateReminders(settings: ReminderSettings) {
        settingsStore.setReminders(settings)
        ReminderScheduler.sync(context, settings)
    }

    suspend fun updateLanguage(profile: UserProfile, language: Language) {
        saveProfile(profile.copy(language = language), regenerate = false)
    }

    suspend fun updateWater(profile: UserProfile, goalMl: Int, glassMl: Int) {
        saveProfile(profile.copy(waterGoalMl = goalMl, waterGlassMl = glassMl), regenerate = false)
    }

    /** Erase all local data and cancel reminder work. Used only by the explicit reset button. */
    suspend fun factoryReset() {
        db.profileDao().clear()
        db.scheduleDao().clear()
        db.sessionDao().clear()
        db.waterDao().clear()
        db.mealDao().clear()
        db.measurementDao().clear()
        context.vfitraDataStore.edit { it.clear() }
        context.getSharedPreferences(NOTIF_STATE_PREFS, Context.MODE_PRIVATE).edit().clear().apply()
        ReminderScheduler.cancel(context)
    }

    suspend fun sessionAddedToday(epochDay: Long): Boolean = getSessionsOnce().any { it.dateEpochDay == epochDay }

    companion object {
        const val NOTIF_STATE_PREFS = "vfitra_notif_state"
    }
}
