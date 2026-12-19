package com.asharabbas.vfitra.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.asharabbas.vfitra.data.AppSettings
import com.asharabbas.vfitra.data.BodyMeasurement
import com.asharabbas.vfitra.data.ExercisePrescription
import com.asharabbas.vfitra.data.Experience
import com.asharabbas.vfitra.data.Focus
import com.asharabbas.vfitra.data.Gender
import com.asharabbas.vfitra.data.Goal
import com.asharabbas.vfitra.data.Language
import com.asharabbas.vfitra.data.MealCompletion
import com.asharabbas.vfitra.data.ThemeMode
import com.asharabbas.vfitra.data.UserProfile
import com.asharabbas.vfitra.data.WaterEntry
import com.asharabbas.vfitra.data.WorkoutDay
import com.asharabbas.vfitra.data.WorkoutSession
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val gender: String,
    val dobEpochDay: Long,
    val heightCm: Int,
    val weightKg: Float,
    val experience: String,
    val goal: String,
    val daysPerWeek: Int,
    val preferredDays: String,
    val dailyMinutes: Int,
    val startTimeMinutes: Int,
    val limitations: String,
    val limitationsNote: String,
    val foodPreferences: String,
    val allergies: String,
    val otherAllergies: String,
    val language: String,
    val waterGoalMl: Int,
    val waterGlassMl: Int,
    val updatedAt: Long,
)

@Entity(tableName = "schedule")
data class ScheduleEntity(
    @PrimaryKey val dayOfWeek: Int,
    val titleEn: String,
    val titleUr: String,
    val focus: String,
    val durationMin: Int,
    val isRest: Boolean,
    val exercisesJson: String,
    val noteEn: String,
    val noteUr: String,
)

@Entity(tableName = "sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val dayOfWeek: Int,
    val titleEn: String,
    val titleUr: String,
    val focus: String,
    val durationMinutes: Int,
    val exercisesCompleted: Int,
    val totalExercises: Int,
    val totalReps: Int,
    val totalSets: Int,
    val completedAt: Long,
)

@Entity(tableName = "water_entries", indices = [Index("epochDay")])
data class WaterEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val epochDay: Long,
    val amountMl: Int,
    val timestamp: Long,
)

@Entity(tableName = "meal_completions", indices = [Index(value = ["epochDay", "slot"], unique = true)])
data class MealCompletionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val epochDay: Long,
    val mealId: String,
    val slot: String,
    val timestamp: Long,
)

@Entity(tableName = "measurements")
data class MeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val epochDay: Long,
    val weightKg: Float?,
    val waistCm: Float?,
    val chestCm: Float?,
    val notes: String,
)

private fun Set<String>.encode(): String = joinToString("|") { it.replace("|", "") }
private fun String.decodeSet(): Set<String> = split("|").filter { it.isNotBlank() }.toSet()

fun ProfileEntity.toDomain(): UserProfile = UserProfile(
    gender = runCatching { Gender.valueOf(gender) }.getOrDefault(Gender.MALE),
    dobEpochDay = dobEpochDay,
    heightCm = heightCm,
    weightKg = weightKg,
    experience = runCatching { Experience.valueOf(experience) }.getOrDefault(Experience.BEGINNER),
    goal = runCatching { Goal.valueOf(goal) }.getOrDefault(Goal.OVERALL),
    daysPerWeek = daysPerWeek,
    preferredDays = preferredDays.split(",").mapNotNull { it.toIntOrNull() }.toSet(),
    dailyMinutes = dailyMinutes,
    startTimeMinutes = startTimeMinutes,
    limitations = limitations.decodeSet(),
    limitationsNote = limitationsNote,
    foodPreferences = foodPreferences.decodeSet(),
    allergies = allergies.decodeSet(),
    otherAllergies = otherAllergies,
    language = runCatching { Language.valueOf(language) }.getOrDefault(Language.EN),
    waterGoalMl = waterGoalMl,
    waterGlassMl = waterGlassMl,
)

fun UserProfile.toEntity(updatedAt: Long = System.currentTimeMillis()): ProfileEntity = ProfileEntity(
    gender = gender.name,
    dobEpochDay = dobEpochDay,
    heightCm = heightCm,
    weightKg = weightKg,
    experience = experience.name,
    goal = goal.name,
    daysPerWeek = daysPerWeek,
    preferredDays = preferredDays.sorted().joinToString(","),
    dailyMinutes = dailyMinutes,
    startTimeMinutes = startTimeMinutes,
    limitations = limitations.encode(),
    limitationsNote = limitationsNote,
    foodPreferences = foodPreferences.encode(),
    allergies = allergies.encode(),
    otherAllergies = otherAllergies,
    language = language.name,
    waterGoalMl = waterGoalMl,
    waterGlassMl = waterGlassMl,
    updatedAt = updatedAt,
)

fun WorkoutDay.toEntity(): ScheduleEntity {
    val arr = JSONArray()
    exercises.forEach { e ->
        arr.put(JSONObject().apply {
            put("id", e.exerciseId)
            put("sets", e.sets)
            put("reps", e.reps ?: JSONObject.NULL)
            put("seconds", e.seconds ?: JSONObject.NULL)
            put("rest", e.restSec)
        })
    }
    return ScheduleEntity(dayOfWeek, titleEn, titleUr, focus.name, durationMin, isRest, arr.toString(), noteEn, noteUr)
}

fun ScheduleEntity.toDomain(): WorkoutDay {
    val list = mutableListOf<ExercisePrescription>()
    runCatching {
        val arr = JSONArray(exercisesJson)
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                ExercisePrescription(
                    exerciseId = o.getString("id"),
                    sets = o.optInt("sets", 2),
                    reps = if (o.isNull("reps")) null else o.optInt("reps"),
                    seconds = if (o.isNull("seconds")) null else o.optInt("seconds"),
                    restSec = o.optInt("rest", 40),
                )
            )
        }
    }
    return WorkoutDay(
        dayOfWeek = dayOfWeek,
        titleEn = titleEn,
        titleUr = titleUr,
        focus = runCatching { Focus.valueOf(focus) }.getOrDefault(Focus.RECOVERY),
        durationMin = durationMin,
        isRest = isRest,
        exercises = list,
        noteEn = noteEn,
        noteUr = noteUr,
    )
}

fun WorkoutSessionEntity.toDomain() = WorkoutSession(
    id, dateEpochDay, dayOfWeek, titleEn, titleUr, focus, durationMinutes,
    exercisesCompleted, totalExercises, totalReps, totalSets, completedAt,
)

fun WorkoutSession.toEntity() = WorkoutSessionEntity(
    id, dateEpochDay, dayOfWeek, titleEn, titleUr, focus, durationMinutes,
    exercisesCompleted, totalExercises, totalReps, totalSets, completedAt,
)

fun WaterEntryEntity.toDomain() = WaterEntry(id, epochDay, amountMl, timestamp)
fun WaterEntry.toEntity() = WaterEntryEntity(id, epochDay, amountMl, timestamp)

fun MealCompletionEntity.toDomain() = MealCompletion(id, epochDay, mealId, slot, timestamp)
fun MealCompletion.toEntity() = MealCompletionEntity(id, epochDay, mealId, slot, timestamp)

fun MeasurementEntity.toDomain() = BodyMeasurement(id, epochDay, weightKg, waistCm, chestCm, notes)
fun BodyMeasurement.toEntity() = MeasurementEntity(id, epochDay, weightKg, waistCm, chestCm, notes)
