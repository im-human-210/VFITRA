package com.asharabbas.vfitra.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.asharabbas.vfitra.data.Exercise
import com.asharabbas.vfitra.data.ExerciseLibrary
import com.asharabbas.vfitra.data.Experience
import com.asharabbas.vfitra.data.Focus
import com.asharabbas.vfitra.data.Goal
import com.asharabbas.vfitra.data.LIMITATION_IDS
import com.asharabbas.vfitra.data.Language
import com.asharabbas.vfitra.data.UserProfile
import com.asharabbas.vfitra.data.WorkoutDay
import com.asharabbas.vfitra.data.WorkoutSession
import com.asharabbas.vfitra.ui.components.CardSurface
import com.asharabbas.vfitra.ui.components.ChoiceRow
import com.asharabbas.vfitra.ui.components.DaysEditor
import com.asharabbas.vfitra.ui.components.ExerciseArtwork
import com.asharabbas.vfitra.ui.components.ExperienceCards
import com.asharabbas.vfitra.ui.components.FieldLabel
import com.asharabbas.vfitra.ui.components.GoalCards
import com.asharabbas.vfitra.ui.components.MinutesSelector
import com.asharabbas.vfitra.ui.components.PageHeader
import com.asharabbas.vfitra.ui.components.Pill
import com.asharabbas.vfitra.ui.components.PrimaryButton
import com.asharabbas.vfitra.ui.components.SecondaryButton
import com.asharabbas.vfitra.ui.components.SectionTitle
import com.asharabbas.vfitra.ui.components.SmallTag
import com.asharabbas.vfitra.ui.components.StatTile
import com.asharabbas.vfitra.ui.components.TimeField
import com.asharabbas.vfitra.ui.components.TopBar
import com.asharabbas.vfitra.ui.components.appTextFieldColors
import com.asharabbas.vfitra.ui.components.isUrdu
import com.asharabbas.vfitra.ui.focusKey
import com.asharabbas.vfitra.ui.levelKey
import com.asharabbas.vfitra.ui.theme.LocalLanguage
import com.asharabbas.vfitra.ui.theme.LocalVColors
import com.asharabbas.vfitra.ui.tr
import com.asharabbas.vfitra.ui.trf
import com.asharabbas.vfitra.ui.weekdayKey
import com.asharabbas.vfitra.ui.weekdayShortKey
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

private val libraryFilters = listOf("filter_all", "filter_strength", "filter_core", "filter_mobility", "filter_cardio")

@Composable
fun WorkoutsScreen(
    profile: UserProfile,
    schedule: List<WorkoutDay>,
    sessions: List<WorkoutSession>,
    onStartWorkout: (WorkoutDay) -> Unit,
    onReschedule: (Int, Int) -> Unit,
    onUpdateProfile: (UserProfile) -> Unit,
    onOpenExercise: (String) -> Unit,
) {
    val v = LocalVColors.current
    val lang = LocalLanguage.current
    var tab by rememberSaveable { mutableIntStateOf(0) }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            PageHeader(title = tr(lang, "workouts_title"), subtitle = tr(lang, "equipment_free"))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(v.surfaceAlt).padding(4.dp)) {
                listOf("tab_plan", "tab_library").forEachIndexed { i, key ->
                    val sel = tab == i
                    Box(
                        Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                            .background(if (sel) v.surface else Color.Transparent)
                            .clickable { tab = i }.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(tr(lang, key), style = MaterialTheme.typography.labelLarge, color = if (sel) v.textPrimary else v.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }
        if (tab == 0) {
            WeeklyPlanTab(profile, schedule, sessions, onStartWorkout, onReschedule, onUpdateProfile)
        } else {
            ExerciseLibraryTab(onOpenExercise)
        }
    }
}

@Composable
private fun WeeklyPlanTab(
    profile: UserProfile,
    schedule: List<WorkoutDay>,
    sessions: List<WorkoutSession>,
    onStartWorkout: (WorkoutDay) -> Unit,
    onReschedule: (Int, Int) -> Unit,
    onUpdateProfile: (UserProfile) -> Unit,
) {
    val v = LocalVColors.current
    val lang = LocalLanguage.current
    val today = LocalDate.now()
    val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    var selectedDay by rememberSaveable { mutableIntStateOf(today.dayOfWeek.value) }
    var showMove by remember { mutableStateOf(false) }
    var showPrefs by remember { mutableStateOf(false) }
    val selectedDate = weekStart.plusDays((selectedDay - 1).toLong())
    val selectedPlan = schedule.firstOrNull { it.dayOfWeek == selectedDay }
    val selectedDone = sessions.any { it.dateEpochDay == selectedDate.toEpochDay() }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(12.dp))
        SectionTitle(tr(lang, "calendar_title"))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            (1..7).forEach { d ->
                val date = weekStart.plusDays((d - 1).toLong())
                val plan = schedule.firstOrNull { it.dayOfWeek == d }
                val isRest = plan == null || plan.isRest
                val done = sessions.any { it.dateEpochDay == date.toEpochDay() }
                val sel = selectedDay == d
                val isToday = date == today
                val shape = RoundedCornerShape(14.dp)
                Column(
                    Modifier.weight(1f).clip(shape)
                        .background(if (sel) v.primary else v.surface, shape)
                        .border(1.dp, if (sel) v.primary else if (isToday) v.primary.copy(alpha = 0.6f) else v.border, shape)
                        .clickable { selectedDay = d }.padding(vertical = 9.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(tr(lang, weekdayShortKey(d)), style = MaterialTheme.typography.labelSmall, color = if (sel) v.onPrimary.copy(alpha = 0.85f) else v.textSecondary, maxLines = 1)
                    Spacer(Modifier.height(4.dp))
                    Text(date.dayOfMonth.toString(), style = MaterialTheme.typography.titleMedium, color = if (sel) v.onPrimary else v.textPrimary)
                    Spacer(Modifier.height(5.dp))
                    when {
                        done -> Icon(Icons.Rounded.Check, contentDescription = tr(lang, "completed"), tint = if (sel) v.onPrimary else v.primary, modifier = Modifier.size(15.dp))
                        isRest -> Box(Modifier.size(6.dp).clip(CircleShape).background(if (sel) v.onPrimary.copy(alpha = 0.55f) else v.borderStrong))
                        else -> Box(Modifier.size(6.dp).clip(CircleShape).background(if (sel) v.lime else v.primary))
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))

        if (selectedPlan != null) {
            CardSurface(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SmallTag(tr(lang, focusKey(selectedPlan.focus)), v.primaryContainer, v.onPrimaryContainer)
                    Spacer(Modifier.width(8.dp))
                    if (selectedDate == today) SmallTag(tr(lang, "today_short"), v.surfaceAlt, v.textSecondary)
                    Spacer(Modifier.weight(1f))
                    if (selectedDone) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = v.success, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(tr(lang, "completed"), style = MaterialTheme.typography.labelSmall, color = v.success)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(if (lang == Language.UR) selectedPlan.titleUr else selectedPlan.titleEn, style = MaterialTheme.typography.headlineSmall, color = v.textPrimary)
                if (!selectedPlan.isRest) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = v.textSecondary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(trf(lang, "duration_min", selectedPlan.durationMin), style = MaterialTheme.typography.labelMedium, color = v.textSecondary)
                        Spacer(Modifier.width(14.dp))
                        Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = v.textSecondary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(trf(lang, "exercise_count", selectedPlan.exercises.size), style = MaterialTheme.typography.labelMedium, color = v.textSecondary)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    (if (lang == Language.UR) selectedPlan.noteUr else selectedPlan.noteEn).ifBlank { if (selectedPlan.isRest) tr(lang, "rest_day_msg") else "" },
                    style = MaterialTheme.typography.bodyMedium, color = v.textSecondary,
                )

                if (!selectedPlan.isRest) {
                    Spacer(Modifier.height(16.dp))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(v.border))
                    Spacer(Modifier.height(12.dp))
                    selectedPlan.exercises.forEachIndexed { index, rx ->
                        val ex = ExerciseLibrary.get(rx.exerciseId)
                        Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(28.dp).clip(CircleShape).background(v.surfaceAlt), contentAlignment = Alignment.Center) {
                                Text("${index + 1}", style = MaterialTheme.typography.labelMedium, color = v.textSecondary)
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(ex.name.get(lang), style = MaterialTheme.typography.titleSmall, color = v.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("${rx.sets} × ${ex.repsText.get(lang)}", style = MaterialTheme.typography.bodySmall, color = v.textSecondary)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(trf(lang, "rest_x", rx.restSec), style = MaterialTheme.typography.labelSmall, color = v.textSecondary)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    if (selectedDone) {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(v.successContainer).padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = v.onSuccessContainer, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(tr(lang, "completed_today_sub"), style = MaterialTheme.typography.bodyMedium, color = v.onSuccessContainer)
                        }
                    } else {
                        PrimaryButton(
                            tr(lang, "start_session"), { onStartWorkout(selectedPlan) },
                            Modifier.fillMaxWidth(), icon = Icons.Rounded.PlayArrow,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        } else {
            CardSurface(modifier = Modifier.fillMaxWidth()) {
                Text(tr(lang, "no_sessions"), style = MaterialTheme.typography.bodyMedium, color = v.textSecondary)
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SecondaryButton(tr(lang, "reschedule"), { showMove = true }, Modifier.weight(1f), icon = Icons.Rounded.SwapHoriz)
            SecondaryButton(tr(lang, "change_prefs"), { showPrefs = true }, Modifier.weight(1f), icon = Icons.Rounded.Edit)
        }
        Spacer(Modifier.height(28.dp))
    }

    if (showMove) {
        MoveDayDialog(from = selectedDay, schedule = schedule, lang = lang, onDismiss = { showMove = false }, onMove = { to ->
            onReschedule(selectedDay, to)
            selectedDay = to
            showMove = false
        })
    }
    if (showPrefs) {
        WorkoutPrefsDialog(profile = profile, onDismiss = { showPrefs = false }, onSave = { updated ->
            onUpdateProfile(updated)
            showPrefs = false
        })
    }
}

@Composable
private fun MoveDayDialog(from: Int, schedule: List<WorkoutDay>, lang: Language, onDismiss: () -> Unit, onMove: (Int) -> Unit) {
    val v = LocalVColors.current
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = v.surface, shape = RoundedCornerShape(24.dp),
        title = { Text(tr(lang, "move_day_title"), style = MaterialTheme.typography.titleLarge, color = v.textPrimary) },
        text = {
            Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState())) {
                Text(tr(lang, "move_day_body"), style = MaterialTheme.typography.bodyMedium, color = v.textSecondary)
                Spacer(Modifier.height(10.dp))
                schedule.filter { it.dayOfWeek != from }.forEach { day ->
                    val title = if (day.isRest) tr(lang, "rest_day") else if (lang == Language.UR) day.titleUr else day.titleEn
                    ChoiceRow(
                        text = tr(lang, weekdayKey(day.dayOfWeek)) + " · " + title,
                        selected = false, onClick = { onMove(day.dayOfWeek) },
                        icon = Icons.Rounded.CalendarMonth,
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr(lang, "cancel"), color = v.textSecondary, style = MaterialTheme.typography.labelLarge) } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutPrefsDialog(profile: UserProfile, onDismiss: () -> Unit, onSave: (UserProfile) -> Unit) {
    val v = LocalVColors.current
    val lang = LocalLanguage.current
    var daysPerWeek by remember(profile) { mutableIntStateOf(profile.daysPerWeek.coerceIn(2, 7)) }
    var selectedDays by remember(profile) { mutableStateOf(profile.preferredDays) }
    var minutes by remember(profile) { mutableIntStateOf(profile.dailyMinutes) }
    var startTime by remember(profile) { mutableIntStateOf(profile.startTimeMinutes) }
    var experience by remember(profile) { mutableStateOf(profile.experience) }
    var goal by remember(profile) { mutableStateOf(profile.goal) }
    var limitations by remember(profile) { mutableStateOf(profile.limitations) }

    fun setDayCount(n: Int) {
        daysPerWeek = n
        val cur = selectedDays.toMutableSet()
        if (cur.size > n) selectedDays = cur.sorted().take(n).toSet()
        else {
            for (d in listOf(1, 3, 5, 2, 4, 6, 7)) {
                if (cur.size >= n) break
                cur.add(d)
            }
            selectedDays = cur
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss, containerColor = v.surface, shape = RoundedCornerShape(24.dp),
        title = { Text(tr(lang, "prefs_title"), style = MaterialTheme.typography.titleLarge, color = v.textPrimary) },
        text = {
            Column(Modifier.heightIn(max = 500.dp).verticalScroll(rememberScrollState())) {
                DaysEditor(daysPerWeek, selectedDays, { setDayCount(it) }, { selectedDays = it }, lang)
                Spacer(Modifier.height(14.dp))
                MinutesSelector(minutes, { minutes = it }, lang)
                Spacer(Modifier.height(8.dp))
                TimeField(tr(lang, "start_time"), startTime, { startTime = it }, lang)
                Spacer(Modifier.height(18.dp))
                FieldLabel(tr(lang, "experience"))
                ExperienceCards(experience, { experience = it }, lang)
                Spacer(Modifier.height(18.dp))
                FieldLabel(tr(lang, "goal"))
                GoalCards(goal, { goal = it }, lang)
                Spacer(Modifier.height(18.dp))
                FieldLabel(tr(lang, "limitations"))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(tr(lang, "lim_none"), limitations.isEmpty(), onClick = { limitations = emptySet() })
                    LIMITATION_IDS.forEach { id ->
                        Pill(tr(lang, "lim_$id"), id in limitations, onClick = { limitations = if (id in limitations) limitations - id else limitations + id })
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (selectedDays.size == daysPerWeek) {
                        onSave(
                            profile.copy(
                                experience = experience, goal = goal, daysPerWeek = daysPerWeek,
                                preferredDays = selectedDays.sorted().toSet(), dailyMinutes = minutes,
                                startTimeMinutes = startTime, limitations = limitations,
                            )
                        )
                    }
                },
                enabled = selectedDays.size == daysPerWeek,
            ) { Text(tr(lang, "save_and_rebuild"), color = if (selectedDays.size == daysPerWeek) v.primary else v.textSecondary, style = MaterialTheme.typography.labelLarge) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr(lang, "cancel"), color = v.textSecondary, style = MaterialTheme.typography.labelLarge) } },
    )
}

@Composable
private fun ExerciseLibraryTab(onOpenExercise: (String) -> Unit) {
    val v = LocalVColors.current
    val lang = LocalLanguage.current
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("filter_all") }

    val filtered = ExerciseLibrary.all.filter { ex ->
        val q = query.trim().lowercase()
        val matchesQuery = q.isEmpty() || ex.name.en.lowercase().contains(q) || ex.name.ur.contains(q) ||
            ex.muscles.en.lowercase().contains(q) || ex.muscles.ur.contains(q)
        val matchesFilter = when (filter) {
            "filter_strength" -> ex.focus.any { it == Focus.UPPER || it == Focus.LOWER || it == Focus.FULL_BODY } && !ex.focus.contains(Focus.MOBILITY)
            "filter_core" -> ex.focus.contains(Focus.CORE)
            "filter_mobility" -> ex.focus.any { it == Focus.MOBILITY || it == Focus.RECOVERY }
            "filter_cardio" -> ex.hiit || ex.focus.contains(Focus.ENDURANCE) || ex.id == "jumpingJacks"
            else -> true
        }
        matchesQuery && matchesFilter
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                placeholder = { Text(tr(lang, "search_hint")) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true, shape = RoundedCornerShape(16.dp), colors = appTextFieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                libraryFilters.forEach { key ->
                    Pill(tr(lang, key), filter == key, onClick = { filter = key })
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                Column(Modifier.fillMaxWidth().padding(top = 36.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = v.textSecondary, modifier = Modifier.size(38.dp))
                    Spacer(Modifier.height(10.dp))
                    Text(tr(lang, "no_results"), style = MaterialTheme.typography.bodyMedium, color = v.textSecondary, textAlign = TextAlign.Center)
                }
            }
        } else {
            items(filtered, key = { it.id }) { ex ->
                CardSurface(modifier = Modifier.fillMaxWidth(), onClick = { onOpenExercise(ex.id) }, padding = PaddingValues(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ExerciseArtwork(ex.art, Modifier.width(108.dp).height(84.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(ex.name.get(lang), style = MaterialTheme.typography.titleMedium, color = v.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(2.dp))
                            Text(ex.muscles.get(lang), style = MaterialTheme.typography.bodySmall, color = v.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(7.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                SmallTag(tr(lang, levelKey(ex.difficulty.name)), v.surfaceAlt, v.textSecondary)
                                SmallTag(ex.repsText.get(lang), v.primaryContainer, v.onPrimaryContainer)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseDetailScreen(exercise: Exercise, onBack: () -> Unit) {
    val v = LocalVColors.current
    val lang = LocalLanguage.current
    Column(Modifier.fillMaxSize().background(v.background)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            TopBar(title = exercise.name.get(lang), onBack = onBack)
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            ExerciseArtwork(exercise.art, Modifier.fillMaxWidth().aspectRatio(1.42f), animate = true)
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SmallTag(tr(lang, levelKey(exercise.difficulty.name)), v.primaryContainer, v.onPrimaryContainer)
                exercise.focus.distinct().forEach { f -> SmallTag(tr(lang, focusKey(f)), v.surfaceAlt, v.textSecondary) }
            }
            Spacer(Modifier.height(14.dp))
            CardSurface(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = v.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr(lang, "detail_muscles"), style = MaterialTheme.typography.labelMedium, color = v.textSecondary)
                }
                Spacer(Modifier.height(6.dp))
                Text(exercise.muscles.get(lang), style = MaterialTheme.typography.titleMedium, color = v.textPrimary)
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("${exercise.sets} × ${exercise.repsText.get(lang)}", tr(lang, "detail_sets_reps"), Modifier.weight(1f))
                StatTile(trf(lang, "rest_x", exercise.restSec), tr(lang, "detail_rest"), Modifier.weight(1f))
            }

            Spacer(Modifier.height(22.dp))
            SectionTitle(tr(lang, "detail_steps"))
            CardSurface(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
                exercise.steps.forEachIndexed { index, step ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
                        Box(Modifier.size(26.dp).clip(CircleShape).background(v.primaryContainer), contentAlignment = Alignment.Center) {
                            Text("${index + 1}", style = MaterialTheme.typography.labelSmall, color = v.onPrimaryContainer)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(step.get(lang), style = MaterialTheme.typography.bodyLarge, color = v.textPrimary, modifier = Modifier.weight(1f))
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            CardSurface(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(16.dp), color = v.surfaceAlt, borderColor = v.border) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.SelfImprovement, contentDescription = null, tint = v.primary, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr(lang, "detail_posture"), style = MaterialTheme.typography.titleSmall, color = v.textPrimary)
                }
                Spacer(Modifier.height(6.dp))
                Text(exercise.posture.get(lang), style = MaterialTheme.typography.bodyMedium, color = v.textSecondary)
                Spacer(Modifier.height(12.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(v.border))
                Spacer(Modifier.height(12.dp))
                Text(tr(lang, "detail_breathing").uppercase(), style = MaterialTheme.typography.labelSmall, color = v.textSecondary)
                Spacer(Modifier.height(4.dp))
                Text(exercise.breathing.get(lang), style = MaterialTheme.typography.bodyMedium, color = v.textPrimary)
            }

            Spacer(Modifier.height(22.dp))
            SectionTitle(tr(lang, "detail_mistakes"))
            CardSurface(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
                exercise.mistakes.forEach { mistake ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = v.error, modifier = Modifier.size(17.dp).padding(top = 2.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(mistake.get(lang), style = MaterialTheme.typography.bodyMedium, color = v.textPrimary, modifier = Modifier.weight(1f))
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CardSurface(modifier = Modifier.weight(1f), color = v.successContainer, borderColor = Color.Transparent, padding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = null, tint = v.onSuccessContainer, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr(lang, "detail_easier"), style = MaterialTheme.typography.labelMedium, color = v.onSuccessContainer)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(exercise.easier.get(lang), style = MaterialTheme.typography.bodySmall, color = v.onSuccessContainer)
                }
                CardSurface(modifier = Modifier.weight(1f), color = v.primaryContainer, borderColor = Color.Transparent, padding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = null, tint = v.onPrimaryContainer, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr(lang, "detail_harder"), style = MaterialTheme.typography.labelMedium, color = v.onPrimaryContainer)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(exercise.harder.get(lang), style = MaterialTheme.typography.bodySmall, color = v.onPrimaryContainer)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = v.textSecondary, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr(lang, "limitations_safety"), style = MaterialTheme.typography.bodySmall, color = v.textSecondary)
            }
            Spacer(Modifier.height(30.dp))
        }
    }
}
