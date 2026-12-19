package com.asharabbas.vfitra.data

import java.time.LocalDate
import java.time.Period

enum class Language { EN, UR }
enum class Gender { MALE, FEMALE }
enum class Experience { BEGINNER, INTERMEDIATE, ADVANCED }
enum class Goal { STRENGTH, OVERALL, CORE, MOBILITY, ENDURANCE, MAINTAIN }
enum class Focus { FULL_BODY, UPPER, LOWER, CORE, MOBILITY, RECOVERY, ENDURANCE }
enum class Difficulty { BEGINNER, INTERMEDIATE, ADVANCED }
enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class MealSlot { BREAKFAST, LUNCH, SNACK, DINNER }

enum class ExerciseArt {
    PUSHUP, WIDE_PUSHUP, INCLINE_PUSHUP, KNEE_PUSHUP, PIKE_PUSHUP, SQUAT, LUNGE, GLUTE_BRIDGE,
    PLANK, SIDE_PLANK, DEAD_BUG, BIRD_DOG, SUPERMAN, MOUNTAIN_CLIMBER, CALF_RAISE,
    WALL_SIT, SCAPULAR, JUMPING_JACK, HIGH_KNEES, CHAIR_DIP, CAT_COW, HIP_STRETCH,
    HAMSTRING_STRETCH, SHOULDER_ROLL, BEAR_CRAWL, BURPEE, GLUTE_BRIDGE_MARCH
}

enum class MealArt {
    CHANA, OMELETTE, OATS, YOGURT_BOWL, FRUIT, DAL_RICE, CHICKEN_ROTI, FISH_RICE,
    VEG_CURRY, ROTI, ROASTED_CHANA, NUTS, MILK, VEGETABLE, EGG_TOAST, RICE_BOWL
}

data class Bi(val en: String, val ur: String) {
    fun get(lang: Language): String = if (lang == Language.UR) ur else en
}

data class Exercise(
    val id: String,
    val name: Bi,
    val art: ExerciseArt,
    val focus: List<Focus>,
    val muscles: Bi,
    val steps: List<Bi>,
    val posture: Bi,
    val breathing: Bi,
    val mistakes: List<Bi>,
    val difficulty: Difficulty,
    val sets: Int,
    val reps: Int?,
    val seconds: Int?,
    val repsText: Bi,
    val restSec: Int,
    val easier: Bi,
    val harder: Bi,
    val lowImpact: Boolean = false,
    val kneeFriendly: Boolean = true,
    val shoulderLoad: Boolean = false,
    val wristLoad: Boolean = false,
    val hiit: Boolean = false,
) {
    val isTimed: Boolean get() = seconds != null
    fun estimatedActiveSeconds(reps: Int?): Int = seconds ?: ((reps ?: 8) * 3)
}

data class ExercisePrescription(
    val exerciseId: String,
    val sets: Int,
    val reps: Int?,
    val seconds: Int?,
    val restSec: Int,
)

data class WorkoutDay(
    val dayOfWeek: Int,
    val titleEn: String,
    val titleUr: String,
    val focus: Focus,
    val durationMin: Int,
    val isRest: Boolean,
    val exercises: List<ExercisePrescription>,
    val noteEn: String = "",
    val noteUr: String = "",
)

data class UserProfile(
    val gender: Gender,
    val dobEpochDay: Long,
    val heightCm: Int,
    val weightKg: Float,
    val experience: Experience,
    val goal: Goal,
    val daysPerWeek: Int,
    val preferredDays: Set<Int>,
    val dailyMinutes: Int,
    val startTimeMinutes: Int,
    val limitations: Set<String>,
    val limitationsNote: String,
    val foodPreferences: Set<String>,
    val allergies: Set<String>,
    val otherAllergies: String,
    val language: Language,
    val waterGoalMl: Int,
    val waterGlassMl: Int,
) {
    val birthDate: LocalDate get() = LocalDate.ofEpochDay(dobEpochDay)
    fun ageOn(date: LocalDate = LocalDate.now()): Int =
        Period.between(birthDate, date).years.coerceAtLeast(0)

    val age: Int get() = ageOn()
    val isMinor: Boolean get() = age < 18
    val isChild: Boolean get() = age < 14
}

data class Meal(
    val id: String,
    val slot: MealSlot,
    val name: Bi,
    val desc: Bi,
    val serving: Bi,
    val kcal: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val allergens: Set<String>,
    val vegetarian: Boolean,
    val redMeat: Boolean = false,
    val fish: Boolean = false,
    val art: MealArt,
)

data class ReminderSettings(
    val workoutEnabled: Boolean = false,
    val workoutTime: Int = 7 * 60,
    val workoutDays: Set<Int> = setOf(1, 3, 5),
    val mealEnabled: Boolean = false,
    val breakfastTime: Int = 8 * 60,
    val lunchTime: Int = 13 * 60 + 30,
    val snackTime: Int = 17 * 60,
    val dinnerTime: Int = 20 * 60,
    val waterEnabled: Boolean = false,
    val waterIntervalMin: Int = 120,
    val waterStart: Int = 8 * 60,
    val waterEnd: Int = 22 * 60,
    val restDayEnabled: Boolean = false,
    val restDayTime: Int = 10 * 60,
    val weeklyEnabled: Boolean = false,
    val weeklyDay: Int = 7,
    val weeklyTime: Int = 18 * 60,
)

data class AppSettings(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val reminders: ReminderSettings = ReminderSettings(),
)

data class WorkoutSession(
    val id: Long = 0,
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

data class WaterEntry(
    val id: Long = 0,
    val epochDay: Long,
    val amountMl: Int,
    val timestamp: Long,
)

data class MealCompletion(
    val id: Long = 0,
    val epochDay: Long,
    val mealId: String,
    val slot: String,
    val timestamp: Long,
)

data class BodyMeasurement(
    val id: Long = 0,
    val epochDay: Long,
    val weightKg: Float? = null,
    val waistCm: Float? = null,
    val chestCm: Float? = null,
    val notes: String = "",
)

// Stable ID lists used across onboarding, settings and safety rules.
val LIMITATION_IDS = listOf("knee", "back", "shoulder", "wrist", "ankle", "heart")
val FOOD_PREF_IDS = listOf("vegetarian", "no_red_meat")
val ALLERGY_IDS = listOf("dairy", "nuts", "eggs", "fish", "gluten", "soy")
val WATER_GLASS_OPTIONS = listOf(150, 200, 250, 300)

fun formatMl(ml: Int): String = if (ml >= 1000) {
    val l = ml / 1000f
    if (ml % 1000 == 0) "${ml / 1000} L" else String.format(java.util.Locale.US, "%.1f L", l)
} else "$ml ml"

fun formatMinutes(total: Int): String {
    val h = total / 60
    val m = total % 60
    return if (h == 0) "$m min" else if (m == 0) "$h h" else "$h h $m min"
}
