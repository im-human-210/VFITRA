package com.asharabbas.vfitra.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.asharabbas.vfitra.R
import com.asharabbas.vfitra.data.AppSettings
import com.asharabbas.vfitra.data.Focus
import com.asharabbas.vfitra.data.Language
import com.asharabbas.vfitra.data.MealCompletion
import com.asharabbas.vfitra.data.MealLibrary
import com.asharabbas.vfitra.data.MealOverrides
import com.asharabbas.vfitra.data.MealSlot
import com.asharabbas.vfitra.data.ReminderSettings
import com.asharabbas.vfitra.data.UserProfile
import com.asharabbas.vfitra.data.WaterEntry
import com.asharabbas.vfitra.data.WorkoutDay
import com.asharabbas.vfitra.data.WorkoutSession
import com.asharabbas.vfitra.data.formatMl
import com.asharabbas.vfitra.ui.components.CardSurface
import com.asharabbas.vfitra.ui.components.IconBadge
import com.asharabbas.vfitra.ui.components.NumberInput
import com.asharabbas.vfitra.ui.components.PageHeader
import com.asharabbas.vfitra.ui.components.PrimaryButton
import com.asharabbas.vfitra.ui.components.SecondaryButton
import com.asharabbas.vfitra.ui.components.SectionTitle
import com.asharabbas.vfitra.ui.components.SmallTag
import com.asharabbas.vfitra.ui.components.SoftIconButton
import com.asharabbas.vfitra.ui.components.isUrdu
import com.asharabbas.vfitra.ui.formatTime12
import com.asharabbas.vfitra.ui.focusKey
import com.asharabbas.vfitra.ui.slotKey
import com.asharabbas.vfitra.ui.theme.LocalLanguage
import com.asharabbas.vfitra.ui.theme.LocalVColors
import com.asharabbas.vfitra.ui.tr
import com.asharabbas.vfitra.ui.trf
import com.asharabbas.vfitra.ui.weekdayShortKey
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.sin
import kotlin.math.PI

@Composable
fun HomeScreen(
    profile: UserProfile,
    schedule: List<WorkoutDay>,
    sessions: List<WorkoutSession>,
    waterEntries: List<WaterEntry>,
    mealCompletions: List<MealCompletion>,
    mealOverrides: MealOverrides,
    settings: AppSettings,
    onStartWorkout: (WorkoutDay) -> Unit,
    onAddWater: (Int) -> Unit,
    onUndoWater: () -> Unit,
    onOpenMeals: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenWorkouts: () -> Unit,
) {
    val v = LocalVColors.current
    val lang = LocalLanguage.current
    val today = LocalDate.now()
    val todayEpoch = today.toEpochDay()
    val dow = today.dayOfWeek.value
    val todayPlan = schedule.firstOrNull { it.dayOfWeek == dow }
    val isRest = todayPlan == null || todayPlan.isRest
    val completedToday = sessions.any { it.dateEpochDay == todayEpoch }
    val waterToday = waterEntries.filter { it.epochDay == todayEpoch }.sumOf { it.amountMl }
    val goal = profile.waterGoalMl.coerceAtLeast(1)
    val waterProgress = (waterToday.toFloat() / goal).coerceIn(0f, 1f)
    val canUndo = waterEntries.any { it.epochDay == todayEpoch }
    val hour = LocalDateTime.now().hour
    val greeting = when (hour) {
        in 4..11 -> tr(lang, "greeting_morning")
        in 12..16 -> tr(lang, "greeting_afternoon")
        else -> tr(lang, "greeting_evening")
    }
    val dateLocale = if (lang == Language.UR) Locale("ur", "PK") else Locale.US
    val dateText = today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", dateLocale))

    var showCustomWater by remember { mutableStateOf(false) }
    var customWaterText by remember { mutableStateOf("") }

    // Today's four meals.
    val meals = MealSlot.entries.map { slot ->
        val overrideId = if (mealOverrides.epochDay == todayEpoch) mealOverrides.slots[slot.name] else null
        val meal = overrideId?.let { MealLibrary.get(it) }?.takeIf { it.slot == slot && it in MealLibrary.compatibleMeals(profile, slot) }
            ?: MealLibrary.pick(profile, slot, todayEpoch, 0)
        val eaten = mealCompletions.any { it.epochDay == todayEpoch && it.slot == slot.name }
        Triple(slot, meal, eaten)
    }

    // This week's strip and totals.
    val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val weekDays = (0L..6L).map { weekStart.plusDays(it) }
    val weekDone = weekDays.count { d -> sessions.any { it.dateEpochDay == d.toEpochDay() } }
    val weekPlanned = weekDays.count { d -> schedule.firstOrNull { it.dayOfWeek == d.dayOfWeek.value }?.isRest == false }
    val weekMinutes = sessions.filter { it.dateEpochDay in weekStart.toEpochDay()..weekStart.plusDays(6).toEpochDay() }.sumOf { it.durationMinutes }
    val nextReminder = nextReminderLabel(settings.reminders, lang)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        PageHeader(
            title = greeting, subtitle = dateText,
            trailing = {
                Image(
                    painter = painterResource(R.drawable.logo_mark), contentDescription = "VFITRA",
                    modifier = Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)),
                )
            },
        )

        // ------------------------------------------------------------ Today's workout
        SectionTitle(tr(lang, "today_workout"))
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(v.heroTop, v.heroBottom)))
        ) {
            Canvas(Modifier.matchParentSize()) {
                drawCircle(Color(0xFFB8DE66).copy(alpha = 0.08f), radius = size.minDimension * 0.55f, center = Offset(size.width * 0.92f, size.height * 0.1f))
                drawCircle(Color.White.copy(alpha = 0.04f), radius = size.minDimension * 0.32f, center = Offset(size.width * 0.78f, size.height * 0.95f))
                drawLine(Color.White.copy(alpha = 0.06f), Offset(size.width * 0.7f, 0f), Offset(size.width, size.height * 0.55f), strokeWidth = 2f)
            }
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                if (isRest) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SmallTag(tr(lang, "rest_day"), Color.White.copy(alpha = 0.12f), v.onHeroMuted)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Rounded.SelfImprovement, contentDescription = null, tint = v.lime, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(todayPlan?.let { if (lang == Language.UR) it.titleUr else it.titleEn } ?: tr(lang, "rest_day"), style = MaterialTheme.typography.headlineSmall, color = v.onHero)
                    Spacer(Modifier.height(6.dp))
                    Text(todayPlan?.let { if (lang == Language.UR) it.noteUr else it.noteEn }?.ifBlank { tr(lang, "rest_day_msg") } ?: tr(lang, "rest_day_msg"), style = MaterialTheme.typography.bodyMedium, color = v.onHeroMuted)
                } else {
                    val plan = todayPlan!!
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SmallTag(tr(lang, "today_workout").uppercase(), v.lime.copy(alpha = 0.18f), v.lime)
                        Spacer(Modifier.width(8.dp))
                        Text(tr(lang, focusKey(plan.focus)), style = MaterialTheme.typography.labelMedium, color = v.onHeroMuted)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(if (lang == Language.UR) plan.titleUr else plan.titleEn, style = MaterialTheme.typography.headlineSmall, color = v.onHero)
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = v.onHeroMuted, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(trf(lang, "duration_min", plan.durationMin), style = MaterialTheme.typography.labelMedium, color = v.onHeroMuted)
                        Spacer(Modifier.width(16.dp))
                        Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = v.onHeroMuted, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(trf(lang, "exercise_count", plan.exercises.size), style = MaterialTheme.typography.labelMedium, color = v.onHeroMuted)
                    }
                    Spacer(Modifier.height(18.dp))
                    if (completedToday) {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.09f)).padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.size(34.dp).clip(CircleShape).background(v.lime), contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = v.onLime, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(tr(lang, "completed_today"), style = MaterialTheme.typography.titleMedium, color = v.onHero)
                                Text(tr(lang, "completed_today_sub"), style = MaterialTheme.typography.bodySmall, color = v.onHeroMuted)
                            }
                        }
                    } else {
                        PrimaryButton(
                            text = tr(lang, "start_workout"), onClick = { onStartWorkout(plan) },
                            modifier = Modifier.fillMaxWidth(), icon = Icons.Rounded.PlayArrow,
                            color = v.lime, contentColor = v.onLime,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        // ------------------------------------------------------------ Water (prominent)
        SectionTitle(tr(lang, "water_title"), actionLabel = tr(lang, "manage").uppercase(), onAction = {
            showCustomWater = true
        })
        CardSurface(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.WaterDrop, v.water, v.waterContainer, size = 40.dp, iconSize = 21.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(trf(lang, "water_of_goal", formatMl(waterToday), formatMl(goal)), style = MaterialTheme.typography.titleMedium, color = v.textPrimary)
                            Text(
                                if (waterToday >= goal) tr(lang, "water_done") else trf(lang, "water_remaining", formatMl((goal - waterToday).coerceAtLeast(0))),
                                style = MaterialTheme.typography.bodySmall, color = v.textSecondary,
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(trf(lang, "water_progress", (waterProgress * 100).toInt()), style = MaterialTheme.typography.displaySmall, color = v.water)
                            Text(trf(lang, "water_glass_label", profile.waterGlassMl), style = MaterialTheme.typography.labelSmall, color = v.textSecondary)
                        }
                    }
                }
                Spacer(Modifier.width(10.dp))
                WaterGlass(progress = waterProgress, modifier = Modifier.width(76.dp).height(108.dp))
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                PrimaryButton(
                    text = trf(lang, "water_add", profile.waterGlassMl), onClick = { onAddWater(profile.waterGlassMl) },
                    modifier = Modifier.weight(1f), icon = Icons.Rounded.Add, color = v.water, contentColor = Color.White,
                )
                SecondaryButton(tr(lang, "water_custom"), { showCustomWater = true }, icon = Icons.Rounded.Edit)
                SoftIconButton(Icons.Rounded.Undo, contentDescription = tr(lang, "water_undo"), onClick = onUndoWater, enabled = canUndo, tint = if (canUndo) v.textPrimary else v.textSecondary.copy(alpha = 0.45f))
            }
        }

        Spacer(Modifier.height(22.dp))

        // ------------------------------------------------------------ Meals overview
        SectionTitle(tr(lang, "meals_title"), actionLabel = tr(lang, "view_meals"), onAction = onOpenMeals)
        CardSurface(modifier = Modifier.fillMaxWidth(), onClick = onOpenMeals, padding = PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr(lang, "meals_title"), style = MaterialTheme.typography.titleMedium, color = v.textPrimary, modifier = Modifier.weight(1f))
                Text(trf(lang, "meals_eaten", meals.count { it.third }), style = MaterialTheme.typography.labelMedium, color = v.textSecondary)
            }
            Spacer(Modifier.height(10.dp))
            meals.forEachIndexed { index, (slot, meal, eaten) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(22.dp).clip(CircleShape).background(if (eaten) v.primary else v.surfaceAlt)
                            .border(1.dp, if (eaten) v.primary else v.borderStrong, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (eaten) Icon(Icons.Rounded.Check, contentDescription = null, tint = v.onPrimary, modifier = Modifier.size(14.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(tr(lang, slotKey(slot)), style = MaterialTheme.typography.labelSmall, color = v.textSecondary)
                        Text(meal.name.get(lang), style = MaterialTheme.typography.bodyMedium, color = v.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (index < meals.lastIndex) Box(Modifier.fillMaxWidth().height(1.dp).background(v.border.copy(alpha = 0.65f)))
            }
        }

        Spacer(Modifier.height(22.dp))

        // ------------------------------------------------------------ Next reminder
        SectionTitle(tr(lang, "next_reminder"))
        CardSurface(modifier = Modifier.fillMaxWidth(), onClick = onOpenReminders, padding = PaddingValues(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(Icons.Rounded.Notifications, v.primary, v.primaryContainer)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(tr(lang, "next_reminder"), style = MaterialTheme.typography.labelSmall, color = v.textSecondary)
                    Text(nextReminder ?: tr(lang, "no_reminders"), style = MaterialTheme.typography.titleMedium, color = v.textPrimary, maxLines = 2)
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = v.textSecondary, modifier = Modifier.size(22.dp).rotate(if (isUrdu()) 180f else 0f))
            }
        }

        Spacer(Modifier.height(22.dp))

        // ------------------------------------------------------------ Weekly activity
        SectionTitle(tr(lang, "week_title"), actionLabel = tr(lang, "view_all"), onAction = onOpenProgress)
        CardSurface(modifier = Modifier.fillMaxWidth(), onClick = onOpenProgress, padding = PaddingValues(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                weekDays.forEach { day ->
                    val done = sessions.any { it.dateEpochDay == day.toEpochDay() }
                    val plan = schedule.firstOrNull { it.dayOfWeek == day.dayOfWeek.value }
                    val planned = plan != null && !plan.isRest
                    val isToday = day == today
                    val bg = when {
                        done -> v.primary
                        planned -> v.surfaceAlt
                        else -> Color.Transparent
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.size(34.dp).clip(CircleShape).background(bg)
                                .border(1.dp, if (isToday) v.primary else if (planned) v.borderStrong else v.border, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (done) Icon(Icons.Rounded.Check, contentDescription = null, tint = v.onPrimary, modifier = Modifier.size(17.dp))
                            else if (planned) Box(Modifier.size(6.dp).clip(CircleShape).background(v.textSecondary.copy(alpha = 0.55f)))
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            tr(lang, weekdayShortKey(day.dayOfWeek.value)), style = MaterialTheme.typography.labelSmall,
                            color = if (isToday) v.primary else v.textSecondary,
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(v.border))
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(trf(lang, "week_summary", weekDone, weekPlanned.coerceAtLeast(weekDone)), style = MaterialTheme.typography.titleMedium, color = v.textPrimary)
                    Text(trf(lang, "active_min", weekMinutes), style = MaterialTheme.typography.bodySmall, color = v.textSecondary)
                }
                Text(tr(lang, "view_all"), style = MaterialTheme.typography.labelMedium, color = v.primary)
            }
        }
        Spacer(Modifier.height(28.dp))
    }

    if (showCustomWater) {
        val amount = customWaterText.toIntOrNull()
        AlertDialog(
            onDismissRequest = { showCustomWater = false },
            containerColor = v.surface, shape = RoundedCornerShape(24.dp),
            title = { Text(tr(lang, "water_custom"), style = MaterialTheme.typography.titleLarge, color = v.textPrimary) },
            text = {
                Column {
                    Text(trf(lang, "water_of_goal", formatMl(waterToday), formatMl(goal)), style = MaterialTheme.typography.bodyMedium, color = v.textSecondary)
                    Spacer(Modifier.height(14.dp))
                    NumberInput(customWaterText, { customWaterText = it }, tr(lang, "water_custom"), Modifier.fillMaxWidth(), suffix = "ml")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (amount != null && amount in 10..3000) {
                        onAddWater(amount); customWaterText = ""; showCustomWater = false
                    }
                }, enabled = amount != null && amount in 10..3000) {
                    Text(tr(lang, "add") + (amount?.let { " $it ml" } ?: ""), color = if (amount != null) v.water else v.textSecondary, style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = { TextButton(onClick = { showCustomWater = false }) { Text(tr(lang, "cancel"), color = v.textSecondary) } },
        )
    }
}

@Composable
private fun WaterGlass(progress: Float, modifier: Modifier = Modifier) {
    val v = LocalVColors.current
    val level by animateFloatAsState(progress.coerceIn(0f, 1f), animationSpec = tween(700), label = "water_level")
    val transition = rememberInfiniteTransition(label = "water_wave")
    val wave by transition.animateFloat(0f, 1f, animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing)), label = "wave")
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val glass = Path().apply {
            moveTo(w * 0.15f, 0f); lineTo(w * 0.85f, 0f); lineTo(w * 0.95f, h * 0.82f)
            quadraticBezierTo(w * 0.95f, h * 0.97f, w * 0.78f, h * 0.97f)
            lineTo(w * 0.22f, h * 0.97f); quadraticBezierTo(w * 0.05f, h * 0.97f, w * 0.05f, h * 0.82f)
            close()
        }
        clipPath(glass) {
            drawRect(v.waterContainer.copy(alpha = 0.65f))
            if (level > 0.005f) {
                val top = h * (1f - level)
                val amp = (h * 0.025f) * (0.35f + level)
                for (layer in 0..1) {
                    val phase = wave * 2f * PI.toFloat() * (if (layer == 0) 1f else -1f)
                    val yBase = top + if (layer == 0) 0f else amp * 0.9f
                    val path = Path()
                    path.moveTo(0f, yBase)
                    val steps = 24
                    for (i in 0..steps) {
                        val x = w * i / steps
                        val y = yBase + sin((i.toFloat() / steps) * 2f * PI.toFloat() * 1.5f + phase) * amp
                        path.lineTo(x, y)
                    }
                    path.lineTo(w, h); path.lineTo(0f, h); path.close()
                    drawPath(path, if (layer == 0) v.water else v.water.copy(alpha = 0.38f))
                }
            }
        }
        drawPath(glass, v.borderStrong, style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        // Measurement ticks.
        for (i in 1..3) {
            val y = h * (0.25f * i + 0.12f)
            drawLine(v.borderStrong.copy(alpha = 0.7f), Offset(w * 0.72f, y), Offset(w * 0.85f, y), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}

/** Next enabled reminder, or null when no reminder is switched on. */
fun nextReminderLabel(r: ReminderSettings, lang: Language): String? {
    if (!r.workoutEnabled && !r.mealEnabled && !r.waterEnabled && !r.restDayEnabled && !r.weeklyEnabled) return null
    val now = LocalDateTime.now()
    val today = now.toLocalDate()
    data class Cand(val at: LocalDateTime, val key: String)
    val list = mutableListOf<Cand>()
    fun addDaily(key: String, minutes: Int, allowed: (LocalDate) -> Boolean = { true }) {
        for (i in 0..7) {
            val d = today.plusDays(i.toLong())
            if (!allowed(d)) continue
            val at = d.atTime(minutes / 60, minutes % 60)
            if (at.isAfter(now)) { list.add(Cand(at, key)); break }
        }
    }
    if (r.workoutEnabled) addDaily("nr_workout", r.workoutTime) { it.dayOfWeek.value in r.workoutDays }
    if (r.mealEnabled) listOf(r.breakfastTime, r.lunchTime, r.snackTime, r.dinnerTime).forEach { addDaily("nr_meal", it) }
    if (r.restDayEnabled) addDaily("nr_rest", r.restDayTime)
    if (r.weeklyEnabled) addDaily("nr_weekly", r.weeklyTime) { it.dayOfWeek.value == r.weeklyDay }
    if (r.waterEnabled) {
        val interval = r.waterIntervalMin.coerceAtLeast(15)
        val nowMin = now.hour * 60 + now.minute
        val start = r.waterStart
        val end = maxOf(r.waterEnd, start + interval)
        val at: LocalDateTime
        if (nowMin < start) {
            at = today.atTime(start / 60, start % 60)
        } else {
            val nextMin = ((nowMin - start) / interval + 1) * interval + start
            at = if (nextMin <= end) today.atTime((nextMin / 60) % 24, nextMin % 60) else today.plusDays(1).atTime(start / 60, start % 60)
        }
        if (at.isAfter(now)) list.add(Cand(at, "nr_water"))
    }
    val best = list.minByOrNull { it.at } ?: return null
    val time = formatTime12(best.at.hour * 60 + best.at.minute, lang)
    val dayText = when {
        best.at.toLocalDate() == today -> time
        best.at.toLocalDate() == today.plusDays(1) -> trf(lang, "nr_tomorrow", time)
        else -> tr(lang, weekdayShortKey(best.at.dayOfWeek.value)) + " " + time
    }
    return trf(lang, best.key, dayText)
}
