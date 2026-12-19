package com.asharabbas.vfitra.data

import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * Builds a safe, home-only weekly plan from the profile.
 * Rules: no equipment, no weight-loss targets, minors get lighter age-appropriate work,
 * injuries substitute or remove risky movements, and at least one lighter day is kept
 * whenever the user trains 5+ days.
 */
object PlanGenerator {

    private data class Template(
        val titleEn: String,
        val titleUr: String,
        val focus: Focus,
        val ids: List<String>,
        val noteEn: String = "",
        val noteUr: String = "",
    )

    private val templates: Map<String, Template> = listOf(
        Template("Full Body Foundation", "پورے جسم کی بنیاد", Focus.FULL_BODY, listOf("jumpingJacks", "squat", "inclinePushUp", "gluteBridge", "plank", "birdDog", "shoulderRolls"), "Steady full-body work to build a base.", "مضبوط بنیاد کے لیے مستقل پورے جسم کی مشق۔"),
        Template("Full Body Flow", "فل باڈی فلو", Focus.FULL_BODY, listOf("jumpingJacks", "reverseLunge", "kneePushUp", "gluteBridgeMarch", "mountainClimber", "superman", "hamstringStretch"), "A balanced mix of strength and control.", "طاقت اور کنٹرول کا متوازن امتزاج۔"),
        Template("Upper Body Strength", "اوپری جسم کی طاقت", Focus.UPPER, listOf("shoulderRolls", "pushUp", "inclinePushUp", "pikePushUp", "chairDip", "scapularPushUp", "plank", "shoulderRolls"), "Chest, shoulders, arms and upper back.", "سینہ، کندھے، بازو اور اوپری کمر۔"),
        Template("Lower Body & Glutes", "نچلا جسم اور گلوٹس", Focus.LOWER, listOf("jumpingJacks", "squat", "reverseLunge", "gluteBridge", "calfRaise", "wallSit", "hamstringStretch"), "Legs, glutes and hips — no weights needed.", "ٹانگیں، گلوٹس اور ہپ — کسی وزن کی ضرورت نہیں۔"),
        Template("Core & Stability", "کور اور استحکام", Focus.CORE, listOf("shoulderRolls", "deadBug", "birdDog", "plank", "sidePlank", "gluteBridge", "superman", "catCow"), "Deep core, back and controlled breathing.", "گہرا کور، کمر اور کنٹرولڈ سانس۔"),
        Template("Mobility & Recovery", "لچک اور بحالی", Focus.MOBILITY, listOf("shoulderRolls", "catCow", "hipFlexorStretch", "hamstringStretch", "birdDog", "deadBug", "gluteBridge"), "Gentle mobility to loosen stiff joints. Keep it easy.", "سخت جوڑوں کو کھولنے کے لیے ہلکی حرکت۔ آرام سے کریں۔"),
        Template("Active Recovery", "ہلکی بحالی", Focus.RECOVERY, listOf("shoulderRolls", "catCow", "hipFlexorStretch", "hamstringStretch", "gluteBridge", "birdDog"), "Easy movement only. Recover well for your next session.", "صرف ہلکی حرکت۔ اگلے سیشن کے لیے اچھی طرح آرام کریں۔"),
        Template("Endurance Circuit", "برداشت کا سرکٹ", Focus.ENDURANCE, listOf("jumpingJacks", "highKnees", "mountainClimber", "squat", "kneePushUp", "plank", "calfRaise"), "Keep a steady rhythm and short rests.", "مستقل تال رکھیں اور مختصر آرام کریں۔"),
    ).associateBy { it.titleEn }

    private fun templateKeys(goal: Goal, days: Int): List<String> {
        val d = days.coerceIn(2, 7)
        val sequences: Map<Goal, List<List<String>>> = mapOf(
            Goal.STRENGTH to listOf(
                listOf("Full Body Foundation", "Full Body Flow"),
                listOf("Upper Body Strength", "Lower Body & Glutes", "Full Body Foundation"),
                listOf("Upper Body Strength", "Lower Body & Glutes", "Core & Stability", "Full Body Flow"),
                listOf("Upper Body Strength", "Lower Body & Glutes", "Core & Stability", "Full Body Foundation", "Mobility & Recovery"),
                listOf("Upper Body Strength", "Lower Body & Glutes", "Mobility & Recovery", "Full Body Foundation", "Core & Stability", "Full Body Flow"),
                listOf("Upper Body Strength", "Lower Body & Glutes", "Mobility & Recovery", "Full Body Foundation", "Core & Stability", "Full Body Flow", "Active Recovery"),
            ),
            Goal.OVERALL to listOf(
                listOf("Full Body Foundation", "Full Body Flow"),
                listOf("Full Body Foundation", "Full Body Flow", "Core & Stability"),
                listOf("Upper Body Strength", "Lower Body & Glutes", "Core & Stability", "Full Body Foundation"),
                listOf("Upper Body Strength", "Lower Body & Glutes", "Core & Stability", "Full Body Flow", "Mobility & Recovery"),
                listOf("Upper Body Strength", "Lower Body & Glutes", "Mobility & Recovery", "Full Body Foundation", "Core & Stability", "Full Body Flow"),
                listOf("Upper Body Strength", "Lower Body & Glutes", "Mobility & Recovery", "Full Body Foundation", "Core & Stability", "Full Body Flow", "Active Recovery"),
            ),
            Goal.CORE to listOf(
                listOf("Full Body Foundation", "Core & Stability"),
                listOf("Core & Stability", "Full Body Foundation", "Full Body Flow"),
                listOf("Core & Stability", "Upper Body Strength", "Lower Body & Glutes", "Full Body Foundation"),
                listOf("Core & Stability", "Full Body Foundation", "Upper Body Strength", "Lower Body & Glutes", "Mobility & Recovery"),
                listOf("Core & Stability", "Full Body Foundation", "Mobility & Recovery", "Upper Body Strength", "Lower Body & Glutes", "Full Body Flow"),
                listOf("Core & Stability", "Full Body Foundation", "Mobility & Recovery", "Upper Body Strength", "Lower Body & Glutes", "Full Body Flow", "Active Recovery"),
            ),
            Goal.MOBILITY to listOf(
                listOf("Mobility & Recovery", "Full Body Foundation"),
                listOf("Mobility & Recovery", "Full Body Foundation", "Core & Stability"),
                listOf("Mobility & Recovery", "Full Body Foundation", "Core & Stability", "Full Body Flow"),
                listOf("Mobility & Recovery", "Full Body Foundation", "Core & Stability", "Full Body Flow", "Mobility & Recovery"),
                listOf("Mobility & Recovery", "Full Body Foundation", "Core & Stability", "Mobility & Recovery", "Full Body Flow", "Active Recovery"),
                listOf("Mobility & Recovery", "Full Body Foundation", "Core & Stability", "Mobility & Recovery", "Full Body Flow", "Core & Stability", "Active Recovery"),
            ),
            Goal.ENDURANCE to listOf(
                listOf("Endurance Circuit", "Full Body Flow"),
                listOf("Endurance Circuit", "Full Body Foundation", "Core & Stability"),
                listOf("Endurance Circuit", "Full Body Flow", "Core & Stability", "Full Body Foundation"),
                listOf("Endurance Circuit", "Full Body Foundation", "Core & Stability", "Full Body Flow", "Mobility & Recovery"),
                listOf("Endurance Circuit", "Full Body Foundation", "Mobility & Recovery", "Core & Stability", "Full Body Flow", "Endurance Circuit"),
                listOf("Endurance Circuit", "Full Body Foundation", "Mobility & Recovery", "Core & Stability", "Full Body Flow", "Endurance Circuit", "Active Recovery"),
            ),
            Goal.MAINTAIN to listOf(
                listOf("Full Body Foundation", "Full Body Flow"),
                listOf("Full Body Foundation", "Full Body Flow", "Core & Stability"),
                listOf("Upper Body Strength", "Lower Body & Glutes", "Core & Stability", "Mobility & Recovery"),
                listOf("Upper Body Strength", "Lower Body & Glutes", "Core & Stability", "Full Body Foundation", "Mobility & Recovery"),
                listOf("Upper Body Strength", "Lower Body & Glutes", "Mobility & Recovery", "Full Body Foundation", "Core & Stability", "Full Body Flow"),
                listOf("Upper Body Strength", "Lower Body & Glutes", "Mobility & Recovery", "Full Body Foundation", "Core & Stability", "Full Body Flow", "Active Recovery"),
            ),
        )
        val seq = sequences[goal] ?: sequences.getValue(Goal.OVERALL)
        return seq[d - 2]
    }

    /** Substitute risky or too-hard movements, then remove exercises that still do not fit. */
    private fun adaptExercise(id: String, profile: UserProfile, exp: Experience): String? {
        val lim = profile.limitations
        var cur: String? = id

        fun swapIf(cond: Boolean, replacement: String?) {
            if (cond) cur = replacement
        }

        // Joint and medical limitations first.
        swapIf("shoulder" in lim, when (cur) {
            "pikePushUp", "chairDip", "scapularPushUp", "bearCrawl" -> null
            "pushUp", "widePushUp" -> "wallPushUp"
            "inclinePushUp", "kneePushUp" -> "wallPushUp"
            else -> cur
        })
        swapIf("wrist" in lim, when (cur) {
            "plank", "mountainClimber" -> "deadBug"
            "birdDog" -> "deadBug"
            "bearCrawl" -> "gluteBridge"
            "catCow" -> "shoulderRolls"
            "pushUp", "widePushUp", "inclinePushUp", "kneePushUp", "pikePushUp", "chairDip", "scapularPushUp" -> "wallPushUp"
            "burpee" -> "squat"
            else -> cur
        })
        swapIf("knee" in lim, when (cur) {
            "squat" -> "wallSit"
            "reverseLunge" -> "gluteBridge"
            "burpee" -> null
            "jumpingJacks" -> "shoulderRolls"
            "highKnees" -> "deadBug"
            "mountainClimber" -> "deadBug"
            else -> cur
        })
        swapIf("back" in lim, when (cur) {
            "superman" -> "birdDog"
            "burpee" -> null
            "mountainClimber" -> "deadBug"
            "bearCrawl" -> null
            else -> cur
        })
        swapIf("ankle" in lim, when (cur) {
            "jumpingJacks", "highKnees" -> "shoulderRolls"
            "calfRaise" -> "gluteBridge"
            "burpee" -> null
            else -> cur
        })
        if ("heart" in lim) {
            val e = cur?.let { ExerciseLibrary.get(it) }
            if (e != null && (!e.lowImpact || e.hiit)) cur = if (e.focus.contains(Focus.CORE)) "deadBug" else "shoulderRolls"
        }

        // Experience and age adapt difficulty.
        val maxDiff = when {
            profile.age < 14 -> Difficulty.BEGINNER
            profile.age < 18 -> if (exp == Experience.ADVANCED) Difficulty.INTERMEDIATE else exp
            else -> exp
        }
        var e = cur?.let { ExerciseLibrary.get(it) }
        if (e != null && e.difficulty.ordinal > maxDiff.ordinal) {
            val easierId = when (e.id) {
                "pushUp" -> if (maxDiff == Difficulty.BEGINNER) "inclinePushUp" else "kneePushUp"
                "widePushUp" -> if (maxDiff == Difficulty.BEGINNER) "kneePushUp" else "pushUp"
                "pikePushUp" -> if (maxDiff == Difficulty.BEGINNER) "wallPushUp" else "inclinePushUp"
                "chairDip" -> "inclinePushUp"
                "highKnees" -> "jumpingJacks"
                "mountainClimber" -> "plank"
                "burpee" -> if (maxDiff == Difficulty.BEGINNER) "squat" else "mountainClimber"
                "bearCrawl" -> "plank"
                else -> null
            }
            cur = easierId
            e = cur?.let { ExerciseLibrary.get(it) }
            if (e != null && e.difficulty.ordinal > maxDiff.ordinal) cur = null
        }
        return cur
    }

    fun generate(profile: UserProfile): List<WorkoutDay> {
        // Align selected days with the requested number of workout days.
        val selected = profile.preferredDays.filter { it in 1..7 }.toMutableSet()
        for (d in listOf(1, 3, 5, 2, 4, 6, 7)) {
            if (selected.size >= profile.daysPerWeek) break
            selected.add(d)
        }
        val trainingDays = selected.sorted().take(profile.daysPerWeek)
        val keys = templateKeys(profile.goal, profile.daysPerWeek)
        val age = profile.age

        val effectiveExp = when {
            age < 14 -> Experience.BEGINNER
            age < 18 && profile.experience == Experience.ADVANCED -> Experience.INTERMEDIATE
            else -> profile.experience
        }

        val planByDay = mutableMapOf<Int, WorkoutDay>()
        trainingDays.forEachIndexed { i, day ->
            val tpl = templates.getValue(keys[i % keys.size])
            // Adapt, de-duplicate and keep the original order.
            val seen = mutableSetOf<String>()
            val adapted = tpl.ids.mapNotNull { adaptExercise(it, profile, effectiveExp) }.filter { seen.add(it) }

            val budget = profile.dailyMinutes.coerceIn(8, 90) * 60
            var spent = 0
            val rx = mutableListOf<ExercisePrescription>()
            val isLight = tpl.focus == Focus.MOBILITY || tpl.focus == Focus.RECOVERY

            for ((idx, exId) in adapted.withIndex()) {
                val ex = ExerciseLibrary.get(exId)
                var sets = when (effectiveExp) {
                    Experience.BEGINNER -> 2
                    Experience.INTERMEDIATE -> 3
                    Experience.ADVANCED -> if (profile.goal == Goal.STRENGTH && !isLight) 4 else 3
                }
                if (age < 14) sets = sets.coerceAtMost(2)
                if (age < 18) sets = sets.coerceAtMost(3)
                if (isLight) sets = sets.coerceAtMost(2)
                if (profile.dailyMinutes <= 10) sets = sets.coerceAtMost(2)

                val repsFactor = when (effectiveExp) {
                    Experience.BEGINNER -> 0.8
                    Experience.INTERMEDIATE -> 1.0
                    Experience.ADVANCED -> 1.2
                } * when (profile.goal) {
                    Goal.STRENGTH -> 0.85
                    Goal.ENDURANCE -> 1.25
                    Goal.MOBILITY -> 0.85
                    Goal.OVERALL -> 1.0
                    Goal.CORE -> 1.0
                    Goal.MAINTAIN -> 1.0
                } * if (age < 14) 0.8 else 1.0

                val reps = ex.reps?.let { (it * repsFactor).roundToInt().coerceIn(4, 20) }
                val secs = ex.seconds?.let { (it * repsFactor).roundToInt().coerceIn(15, 60) }
                val rest = (ex.restSec + when (effectiveExp) {
                    Experience.BEGINNER -> 10
                    Experience.INTERMEDIATE -> 5
                    Experience.ADVANCED -> 0
                } + (if (profile.goal == Goal.STRENGTH) 10 else 0) + (if (isLight) 5 else 0)).coerceIn(15, 75)

                fun cost(s: Int): Int {
                    val active = secs ?: ((reps ?: 8) * 3)
                    return s * (active + rest) + 5
                }

                while (sets > 1 && spent + cost(sets) > budget) sets--
                if (spent + cost(sets) > budget) {
                    // Always keep at least the warm-up and two main moves when the budget is tiny.
                    if (rx.size >= 3) continue
                }
                spent += cost(sets)
                rx.add(ExercisePrescription(ex.id, sets, reps, secs, rest))
            }

            val duration = ceil(spent / 60.0).toInt().coerceAtLeast(5).coerceAtMost(profile.dailyMinutes)
            val noteEn = buildString {
                append(tpl.noteEn)
                if (age < 18) append(" Age-appropriate pacing: stop if anything hurts.")
                if (profile.limitations.isNotEmpty()) append(" Moves are adjusted for your limitations.")
            }.trim()
            val noteUr = buildString {
                append(tpl.noteUr)
                if (age < 18) append(" عمر کے مطابق رفتار: کچھ بھی تکلیف دے تو رک جائیں۔")
                if (profile.limitations.isNotEmpty()) append(" حرکتیں آپ کی محدودیت کے مطابق بدلی گئی ہیں۔")
            }.trim()
            planByDay[day] = WorkoutDay(day, tpl.titleEn, tpl.titleUr, tpl.focus, duration, false, rx, noteEn, noteUr)
        }

        return (1..7).map { day ->
            planByDay[day] ?: WorkoutDay(
                dayOfWeek = day,
                titleEn = "Rest & Recover",
                titleUr = "آرام اور بحالی",
                focus = Focus.RECOVERY,
                durationMin = 0,
                isRest = true,
                exercises = emptyList(),
                noteEn = "No workout today. Walk, stretch gently if you like, drink water and sleep well.",
                noteUr = "آج ورزش نہیں۔ ہلکی واک کریں، آرام سے اسٹریچ کریں، پانی پئیں اور اچھی نیند لیں۔",
            )
        }
    }
}
