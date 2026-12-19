package com.asharabbas.vfitra.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.asharabbas.vfitra.data.AppSettings
import com.asharabbas.vfitra.data.BodyMeasurement
import com.asharabbas.vfitra.data.FitnessRepository
import com.asharabbas.vfitra.data.Language
import com.asharabbas.vfitra.data.MealCompletion
import com.asharabbas.vfitra.data.MealOverrides
import com.asharabbas.vfitra.data.MealSlot
import com.asharabbas.vfitra.data.ReminderSettings
import com.asharabbas.vfitra.data.ThemeMode
import com.asharabbas.vfitra.data.UserProfile
import com.asharabbas.vfitra.data.WaterEntry
import com.asharabbas.vfitra.data.WorkoutDay
import com.asharabbas.vfitra.data.WorkoutSession
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.ceil

class AppViewModel(app: Application) : AndroidViewModel(app) {
    val repo = FitnessRepository(app)
    private val scope get() = viewModelScope

    val profile: StateFlow<UserProfile?> = repo.profile.stateIn(scope, SharingStarted.Eagerly, null)
    val schedule: StateFlow<List<WorkoutDay>> = repo.schedule.stateIn(scope, SharingStarted.Eagerly, emptyList())
    val sessions: StateFlow<List<WorkoutSession>> = repo.sessions.stateIn(scope, SharingStarted.Eagerly, emptyList())
    val waterEntries: StateFlow<List<WaterEntry>> = repo.waterEntries.stateIn(scope, SharingStarted.Eagerly, emptyList())
    val mealCompletions: StateFlow<List<MealCompletion>> = repo.mealCompletions.stateIn(scope, SharingStarted.Eagerly, emptyList())
    val measurements: StateFlow<List<BodyMeasurement>> = repo.measurements.stateIn(scope, SharingStarted.Eagerly, emptyList())
    val settings: StateFlow<AppSettings> = repo.settings.stateIn(scope, SharingStarted.Eagerly, AppSettings())
    val mealOverrides: StateFlow<MealOverrides> = repo.mealOverrides.stateIn(scope, SharingStarted.Eagerly, MealOverrides())

    val ready = MutableStateFlow(false)
    val startDestination = MutableStateFlow<String?>(null)
    val messages = MutableSharedFlow<String>(extraBufferCapacity = 4)

    init {
        scope.launch {
            val existing = runCatching { repo.getProfileOnce() }.getOrNull()
            startDestination.value = if (existing != null) "main" else "onboarding"
            ready.value = true
        }
    }

    private fun say(text: String) {
        messages.tryEmit(text)
    }

    fun completeOnboarding(profile: UserProfile) = scope.launch {
        runCatching { repo.saveProfile(profile, regenerate = true) }
            .onFailure { say(tr(profile.language, "save_failed")) }
    }

    fun updateProfile(profile: UserProfile, regenerate: Boolean = true) = scope.launch {
        runCatching { repo.saveProfile(profile, regenerate) }
            .onFailure { say(tr(profile.language, "save_failed")) }
    }

    fun updateTheme(mode: ThemeMode) = scope.launch { repo.updateTheme(mode) }

    fun updateLanguage(profile: UserProfile, lang: Language) = scope.launch {
        repo.updateLanguage(profile, lang)
    }

    fun updateWaterGoal(profile: UserProfile, goalMl: Int, glassMl: Int) = scope.launch {
        repo.updateWater(profile, goalMl, glassMl)
    }

    fun updateReminders(reminders: ReminderSettings) = scope.launch { repo.updateReminders(reminders) }

    fun reschedule(from: Int, to: Int) = scope.launch { repo.rescheduleDay(from, to) }

    fun regenerateSchedule() = scope.launch { repo.regenerateSchedule() }

    fun addWater(amountMl: Int, epochDay: Long = LocalDate.now().toEpochDay()) = scope.launch {
        repo.addWater(epochDay, amountMl)
    }

    fun undoWater(epochDay: Long = LocalDate.now().toEpochDay()) = scope.launch {
        repo.undoLastWater(epochDay)
    }

    fun toggleMeal(epochDay: Long, slot: MealSlot, mealId: String, currentlyDone: Boolean) = scope.launch {
        if (currentlyDone) repo.uncompleteMeal(epochDay, slot) else repo.completeMeal(epochDay, slot, mealId)
    }

    fun swapMeal(epochDay: Long, slot: MealSlot, nextMealId: String) = scope.launch {
        repo.swapMeal(epochDay, slot, nextMealId)
    }

    fun saveMeasurement(weightKg: Float?, waistCm: Float?, chestCm: Float?, notes: String) = scope.launch {
        repo.addMeasurement(LocalDate.now().toEpochDay(), weightKg, waistCm, chestCm, notes)
    }

    fun deleteMeasurement(id: Long) = scope.launch { repo.deleteMeasurement(id) }

    fun saveSession(
        workout: WorkoutDay,
        elapsedSeconds: Int,
        exercisesCompleted: Int,
        totalExercises: Int,
        completedSets: Int,
        totalReps: Int,
    ) = scope.launch {
        if (completedSets <= 0) return@launch
        val today = LocalDate.now()
        repo.saveSession(
            WorkoutSession(
                dateEpochDay = today.toEpochDay(),
                dayOfWeek = today.dayOfWeek.value,
                titleEn = workout.titleEn,
                titleUr = workout.titleUr,
                focus = workout.focus.name,
                durationMinutes = ceil(elapsedSeconds / 60.0).toInt().coerceAtLeast(1),
                exercisesCompleted = exercisesCompleted.coerceAtMost(totalExercises),
                totalExercises = totalExercises,
                totalReps = totalReps,
                totalSets = completedSets,
                completedAt = System.currentTimeMillis(),
            )
        )
    }

    fun resetAll(onDone: () -> Unit = {}) = scope.launch {
        repo.factoryReset()
        onDone()
    }
}
