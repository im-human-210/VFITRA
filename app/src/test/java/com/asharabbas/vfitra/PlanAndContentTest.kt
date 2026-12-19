package com.asharabbas.vfitra

import com.asharabbas.vfitra.data.Difficulty
import com.asharabbas.vfitra.data.ExerciseLibrary
import com.asharabbas.vfitra.data.Experience
import com.asharabbas.vfitra.data.Focus
import com.asharabbas.vfitra.data.Gender
import com.asharabbas.vfitra.data.Goal
import com.asharabbas.vfitra.data.Language
import com.asharabbas.vfitra.data.MealArt
import com.asharabbas.vfitra.data.MealLibrary
import com.asharabbas.vfitra.data.MealSlot
import com.asharabbas.vfitra.data.PlanGenerator
import com.asharabbas.vfitra.data.UserProfile
import com.asharabbas.vfitra.data.WorkoutDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Pure JVM tests for the plan engine, safety rules and offline content libraries. */
class PlanAndContentTest {

    private fun profile(
        age: Int = 28,
        experience: Experience = Experience.INTERMEDIATE,
        goal: Goal = Goal.OVERALL,
        days: Int = 3,
        minutes: Int = 25,
        limitations: Set<String> = emptySet(),
        foodPreferences: Set<String> = emptySet(),
        allergies: Set<String> = emptySet(),
    ): UserProfile {
        val preferred = listOf(1, 2, 3, 4, 5, 6, 7).take(days).toSet()
        return UserProfile(
            gender = Gender.MALE, dobEpochDay = LocalDate.now().minusYears(age.toLong()).toEpochDay(),
            heightCm = 172, weightKg = 68f, experience = experience, goal = goal, daysPerWeek = days,
            preferredDays = preferred, dailyMinutes = minutes, startTimeMinutes = 7 * 60,
            limitations = limitations, limitationsNote = "", foodPreferences = foodPreferences,
            allergies = allergies, otherAllergies = "", language = Language.EN, waterGoalMl = 2000, waterGlassMl = 200,
        )
    }

    private fun allExerciseIds(days: List<WorkoutDay>): Set<String> =
        days.flatMap { it.exercises }.map { it.exerciseId }.toSet()

    @Test fun plan_isValidForEveryDayCountAndGoal() {
        for (goal in Goal.entries) {
            for (count in 2..7) {
                for (minutes in listOf(10, 20, 35, 60)) {
                    val plan = PlanGenerator.generate(profile(goal = goal, days = count, minutes = minutes))
                    assertEquals("seven day rows", 7, plan.size)
                    assertEquals((1..7).toList(), plan.map { it.dayOfWeek })
                    val training = plan.filter { !it.isRest }
                    assertEquals("training days match availability", count, training.size)
                    for (day in plan) {
                        if (day.isRest) {
                            assertTrue("rest days have no exercises", day.exercises.isEmpty())
                        } else {
                            assertTrue("session is not empty", day.exercises.isNotEmpty())
                            assertTrue("duration fits availability", day.durationMin in 5..minutes)
                            assertTrue("training day is reasonably short", day.exercises.size <= 9)
                        }
                        for (rx in day.exercises) {
                            val ex = ExerciseLibrary.all.firstOrNull { it.id == rx.exerciseId }
                            assertNotNull("exercise exists: ${rx.exerciseId}", ex)
                            assertTrue("sets in range", rx.sets in 1..4)
                            assertTrue("rest in range", rx.restSec in 15..75)
                            assertTrue("reps or seconds is set", rx.reps != null || rx.seconds != null)
                        }
                    }
                }
            }
        }
    }

    @Test fun sixAndSevenDayPlansAlwaysIncludeGentleRecovery() {
        for (goal in Goal.entries) {
            for (count in listOf(6, 7)) {
                val plan = PlanGenerator.generate(profile(goal = goal, days = count, minutes = 30))
                val gentle = plan.count { it.focus == Focus.MOBILITY || it.focus == Focus.RECOVERY }
                assertTrue("$goal with $count days needs a mobility/recovery day", gentle >= 1)
            }
        }
    }

    @Test fun minorPlansAreAgeAppropriate() {
        // 15-year-old advanced profile is capped at intermediate difficulty and three sets.
        val teen = PlanGenerator.generate(profile(age = 15, experience = Experience.ADVANCED, goal = Goal.STRENGTH, days = 4, minutes = 35))
        for (rx in teen.flatMap { it.exercises }) {
            val ex = ExerciseLibrary.all.first { it.id == rx.exerciseId }
            assertTrue("teen difficulty capped: ${ex.id}", ex.difficulty.ordinal <= Difficulty.INTERMEDIATE.ordinal)
            assertTrue("teen sets capped: ${ex.id}", rx.sets <= 3)
        }
        // Under 14 is capped at beginner difficulty and two sets.
        val child = PlanGenerator.generate(profile(age = 12, experience = Experience.ADVANCED, goal = Goal.ENDURANCE, days = 4, minutes = 30))
        for (rx in child.flatMap { it.exercises }) {
            val ex = ExerciseLibrary.all.first { it.id == rx.exerciseId }
            assertTrue("child difficulty capped: ${ex.id}", ex.difficulty == Difficulty.BEGINNER)
            assertTrue("child sets capped: ${ex.id}", rx.sets <= 2)
        }
    }

    @Test fun kneeLimitationRemovesHighImpactKneeMoves() {
        val plan = PlanGenerator.generate(profile(limitations = setOf("knee"), days = 6, minutes = 35))
        val ids = allExerciseIds(plan)
        for (bad in listOf("squat", "reverseLunge", "jumpingJacks", "highKnees", "burpee")) {
            assertFalse("knee limitation must avoid $bad", bad in ids)
        }
        assertTrue("plan still has sessions", plan.any { it.exercises.isNotEmpty() })
    }

    @Test fun shoulderAndWristLimitationsReplaceRiskyMoves() {
        val shoulder = allExerciseIds(PlanGenerator.generate(profile(experience = Experience.ADVANCED, goal = Goal.STRENGTH, limitations = setOf("shoulder"), days = 5, minutes = 35)))
        for (bad in listOf("pikePushUp", "chairDip", "scapularPushUp", "bearCrawl", "burpee")) {
            assertFalse("shoulder limitation must avoid $bad", bad in shoulder)
        }
        val wrist = allExerciseIds(PlanGenerator.generate(profile(goal = Goal.OVERALL, limitations = setOf("wrist"), days = 6, minutes = 35)))
        for (bad in listOf("pushUp", "inclinePushUp", "kneePushUp", "widePushUp", "pikePushUp", "plank", "mountainClimber", "birdDog", "burpee", "bearCrawl", "catCow")) {
            assertFalse("wrist limitation must avoid $bad", bad in wrist)
        }
        assertTrue("wrist-friendly plan still has content", wrist.isNotEmpty())
    }

    @Test fun mealLibraryIsCompleteAndAllergySafe() {
        val ids = MealLibrary.all.map { it.id }
        assertEquals("meal ids are unique", ids.size, ids.toSet().size)
        for (slot in MealSlot.entries) {
            val meals = MealLibrary.all.filter { it.slot == slot }
            assertTrue("at least 4 meals for $slot", meals.size >= 4)
            for (meal in meals) {
                assertTrue(meal.kcal > 0 && meal.protein > 0 && meal.carbs > 0 && meal.fat > 0)
                assertTrue(meal.name.en.isNotBlank() && meal.name.ur.isNotBlank())
                assertTrue(meal.serving.en.isNotBlank() && meal.serving.ur.isNotBlank())
                assertTrue("meal art exists for ${meal.id}", MealArt.entries.contains(meal.art))
            }
        }
        // Every slot must still have a safe option when all supported allergens are selected and the user is vegetarian.
        val restricted = profile(
            foodPreferences = setOf("vegetarian", "no_red_meat"),
            allergies = setOf("dairy", "nuts", "eggs", "fish", "gluten", "soy"),
        )
        for (slot in MealSlot.entries) {
            val options = MealLibrary.compatibleMeals(restricted, slot)
            assertTrue("safe option for $slot", options.isNotEmpty())
            assertTrue("vegetarian filter", options.all { it.vegetarian })
            assertTrue("allergen filter", options.all { it.allergens.isEmpty() })
            val picked = MealLibrary.pick(restricted, slot, 20_000L, 0)
            assertTrue("picked meal is safe", picked in options)
        }
    }

    @Test fun exerciseLibraryHasCompleteBilingualGuidance() {
        assertTrue("library size", ExerciseLibrary.all.size >= 20)
        val ids = ExerciseLibrary.all.map { it.id }
        assertEquals("exercise ids are unique", ids.size, ids.toSet().size)
        for (ex in ExerciseLibrary.all) {
            assertTrue("name en ${ex.id}", ex.name.en.isNotBlank())
            assertTrue("name ur ${ex.id}", ex.name.ur.isNotBlank())
            assertTrue("steps ${ex.id}", ex.steps.size >= 3)
            assertTrue("mistakes ${ex.id}", ex.mistakes.size >= 2)
            assertTrue("posture ${ex.id}", ex.posture.en.isNotBlank() && ex.posture.ur.isNotBlank())
            assertTrue("breathing ${ex.id}", ex.breathing.en.isNotBlank() && ex.breathing.ur.isNotBlank())
            assertTrue("easier ${ex.id}", ex.easier.en.isNotBlank() && ex.easier.ur.isNotBlank())
            assertTrue("harder ${ex.id}", ex.harder.en.isNotBlank() && ex.harder.ur.isNotBlank())
            assertTrue("reps or seconds ${ex.id}", ex.reps != null || ex.seconds != null)
            for (step in ex.steps) assertTrue("step text ${ex.id}", step.en.isNotBlank() && step.ur.isNotBlank())
        }
        for (required in listOf("pushUp", "inclinePushUp", "kneePushUp", "pikePushUp", "squat", "reverseLunge", "gluteBridge", "plank", "sidePlank", "deadBug", "birdDog", "superman", "mountainClimber", "calfRaise", "wallSit", "scapularPushUp")) {
            assertTrue("required exercise $required", required in ids)
        }
    }
}
