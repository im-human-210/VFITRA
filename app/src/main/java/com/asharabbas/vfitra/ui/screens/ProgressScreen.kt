package com.asharabbas.vfitra.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.asharabbas.vfitra.data.BodyMeasurement
import com.asharabbas.vfitra.data.Language
import com.asharabbas.vfitra.data.UserProfile
import com.asharabbas.vfitra.data.WaterEntry
import com.asharabbas.vfitra.data.WorkoutDay
import com.asharabbas.vfitra.data.WorkoutSession
import com.asharabbas.vfitra.data.formatMl
import com.asharabbas.vfitra.ui.components.AppHorizontalDivider
import com.asharabbas.vfitra.ui.components.CardSurface
import com.asharabbas.vfitra.ui.components.ConfirmDialog
import com.asharabbas.vfitra.ui.components.NumberInput
import com.asharabbas.vfitra.ui.components.PageHeader
import com.asharabbas.vfitra.ui.components.SectionTitle
import com.asharabbas.vfitra.ui.components.SmallTag
import com.asharabbas.vfitra.ui.components.SoftIconButton
import com.asharabbas.vfitra.ui.components.StatTile
import com.asharabbas.vfitra.ui.components.appTextFieldColors
import com.asharabbas.vfitra.ui.theme.LocalLanguage
import com.asharabbas.vfitra.ui.theme.LocalVColors
import com.asharabbas.vfitra.ui.tr
import com.asharabbas.vfitra.ui.trf
import com.asharabbas.vfitra.ui.weekdayShortKey
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(
    profile: UserProfile,
    schedule: List<WorkoutDay>,
    sessions: List<WorkoutSession>,
    waterEntries: List<WaterEntry>,
    measurements: List<BodyMeasurement>,
    onAddMeasurement: (Float?, Float?, Float?, String) -> Unit,
    onDeleteMeasurement: (Long) -> Unit,
) {
    val v = LocalVColors.current
    val lang = LocalLanguage.current
    val today = LocalDate.now()
    val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val weekDays = (0L..6L).map { weekStart.plusDays(it) }
    val locale = if (lang == Language.UR) Locale("ur", "PK") else Locale.US
    val dateFmt = remember(lang) { DateTimeFormatter.ofPattern("d MMM yyyy", locale) }

    val totalMinutes = sessions.sumOf { it.durationMinutes }
    val weekSessions = sessions.count { it.dateEpochDay in weekStart.toEpochDay()..weekStart.plusDays(6).toEpochDay() }
    val last28Start = today.minusDays(27).toEpochDay()
    val activeDays = sessions.filter { it.dateEpochDay in last28Start..today.toEpochDay() }.map { it.dateEpochDay }.distinct().size
    val plannedDays = schedule.count { !it.isRest } * 4
    val consistency = if (plannedDays == 0) 0 else ((activeDays.toFloat() / plannedDays) * 100).roundToInt().coerceIn(0, 100)
    val dailyMinutes = weekDays.map { d -> sessions.filter { it.dateEpochDay == d.toEpochDay() }.sumOf { it.durationMinutes } }
    val last7 = (6L downTo 0L).map { today.minusDays(it) }
    val dailyWater = last7.map { d -> waterEntries.filter { it.epochDay == d.toEpochDay() }.sumOf { it.amountMl } }
    val avgWater = if (dailyWater.isEmpty()) 0 else dailyWater.sum() / dailyWater.size
    val weekLabels = weekDays.map { tr(lang, weekdayShortKey(it.dayOfWeek.value)) }
    val waterLabels = last7.map { tr(lang, weekdayShortKey(it.dayOfWeek.value)) }

    // Milestones, all calculated from real local history.
    val weekStreak = sessions.groupBy { LocalDate.ofEpochDay(it.dateEpochDay).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) }
        .any { (_, list) -> list.map { it.dateEpochDay }.distinct().size >= 3 }
    val waterGoalDays = waterEntries.groupBy { it.epochDay }.any { (day, list) -> day <= today.toEpochDay() && list.sumOf { it.amountMl } >= profile.waterGoalMl }
    val milestones = listOf(
        tr(lang, "milestone_first") to (sessions.size >= 1),
        tr(lang, "milestone_three") to (sessions.size >= 3),
        tr(lang, "milestone_ten") to (sessions.size >= 10),
        tr(lang, "milestone_twentyfive") to (sessions.size >= 25),
        tr(lang, "milestone_streak") to weekStreak,
        tr(lang, "milestone_water") to waterGoalDays,
    )

    var showAdd by remember { mutableStateOf(false) }
    var deleteId by remember { mutableStateOf<Long?>(null) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
        PageHeader(title = tr(lang, "progress_screen_title"), subtitle = tr(lang, "progress_screen_sub"))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile("${sessions.size}", tr(lang, "stat_workouts"), Modifier.weight(1f))
            StatTile("$totalMinutes", tr(lang, "stat_minutes"), Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile("$weekSessions", tr(lang, "stat_this_week"), Modifier.weight(1f))
            StatTile("$consistency%", tr(lang, "stat_consistency"), Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile("${sessions.sumOf { it.totalSets }}", tr(lang, "stat_sets"), Modifier.weight(1f))
            StatTile("${sessions.sumOf { it.totalReps }}", tr(lang, "stat_reps"), Modifier.weight(1f))
        }

        Spacer(Modifier.height(22.dp))
        SectionTitle(tr(lang, "weekly_activity"))
        CardSurface(Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr(lang, "chart_legend"), style = MaterialTheme.typography.titleSmall, color = v.textPrimary)
                    Text(trf(lang, "minutes_total", dailyMinutes.sum()), style = MaterialTheme.typography.bodySmall, color = v.textSecondary)
                }
                Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = v.primary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(12.dp))
            BarChart(values = dailyMinutes, labels = weekLabels, color = v.primary, highlightIndex = today.dayOfWeek.value - 1)
        }

        Spacer(Modifier.height(12.dp))
        SectionTitle(tr(lang, "water_history"))
        CardSurface(Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(trf(lang, "day_avg_water", formatMl(avgWater)), style = MaterialTheme.typography.titleSmall, color = v.textPrimary)
                    Text(trf(lang, "water_of_goal", formatMl(avgWater), formatMl(profile.waterGoalMl)) + " / " + tr(lang, "stat_water_avg"), style = MaterialTheme.typography.bodySmall, color = v.textSecondary)
                }
                Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = v.water, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(12.dp))
            BarChart(values = dailyWater, labels = waterLabels, color = v.water, highlightIndex = 6)
        }

        Spacer(Modifier.height(22.dp))
        SectionTitle(tr(lang, "milestones"))
        CardSurface(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
            milestones.forEachIndexed { index, (title, achieved) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(26.dp).clip(CircleShape).background(if (achieved) v.primaryContainer else v.surfaceAlt),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (achieved) Icon(Icons.Rounded.Check, contentDescription = null, tint = v.onPrimaryContainer, modifier = Modifier.size(15.dp))
                        else Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = v.textSecondary.copy(alpha = 0.5f), modifier = Modifier.size(14.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        title, style = MaterialTheme.typography.bodyMedium,
                        color = if (achieved) v.textPrimary else v.textSecondary,
                        fontWeight = if (achieved) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.weight(1f),
                    )
                    if (achieved) SmallTag(tr(lang, "done"), v.primaryContainer, v.onPrimaryContainer)
                }
                if (index < milestones.lastIndex) AppHorizontalDivider(Modifier.padding(vertical = 2.dp))
            }
        }

        Spacer(Modifier.height(22.dp))
        SectionTitle(tr(lang, "history_title"))
        CardSurface(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
            if (sessions.isEmpty()) {
                Text(tr(lang, "no_sessions"), style = MaterialTheme.typography.bodyMedium, color = v.textSecondary)
            } else {
                sessions.take(6).forEachIndexed { index, s ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(v.primaryContainer), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = v.onPrimaryContainer, modifier = Modifier.size(19.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(if (lang == Language.UR) s.titleUr else s.titleEn, style = MaterialTheme.typography.titleSmall, color = v.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                LocalDate.ofEpochDay(s.dateEpochDay).format(dateFmt) + " · " + trf(lang, "duration_min", s.durationMinutes),
                                style = MaterialTheme.typography.bodySmall, color = v.textSecondary,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(trf(lang, "sets_count", s.totalSets), style = MaterialTheme.typography.labelSmall, color = v.primary)
                            if (s.totalReps > 0) Text("${s.totalReps} " + tr(lang, "player_summary_reps").lowercase(), style = MaterialTheme.typography.labelSmall, color = v.textSecondary)
                        }
                    }
                    if (index < minOf(sessions.size, 6) - 1) AppHorizontalDivider(Modifier.padding(vertical = 2.dp))
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        SectionTitle(tr(lang, "measurements_title"), actionLabel = tr(lang, "add"), onAction = { showAdd = true })
        Text(tr(lang, "measurements_sub"), style = MaterialTheme.typography.bodySmall, color = v.textSecondary, modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp))
        Spacer(Modifier.height(10.dp))
        CardSurface(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
            if (measurements.isEmpty()) {
                Text(tr(lang, "measurement_empty"), style = MaterialTheme.typography.bodyMedium, color = v.textSecondary)
            } else {
                measurements.take(6).forEachIndexed { index, m ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(LocalDate.ofEpochDay(m.epochDay).format(dateFmt), style = MaterialTheme.typography.titleSmall, color = v.textPrimary)
                            val parts = buildList {
                                m.weightKg?.let { add("${tr(lang, "measurement_weight")}: ${fmt(it)}") }
                                m.waistCm?.let { add("${tr(lang, "measurement_waist")}: ${fmt(it)}") }
                                m.chestCm?.let { add("${tr(lang, "measurement_chest")}: ${fmt(it)}") }
                            }
                            Text(parts.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = v.textSecondary)
                            if (m.notes.isNotBlank()) Text(m.notes, style = MaterialTheme.typography.bodySmall, color = v.textSecondary)
                        }
                        SoftIconButton(Icons.Rounded.Delete, contentDescription = tr(lang, "delete"), onClick = { deleteId = m.id }, size = 38.dp, iconSize = 18.dp, tint = v.textSecondary, bordered = false)
                    }
                    if (index < minOf(measurements.size, 6) - 1) AppHorizontalDivider(Modifier.padding(vertical = 2.dp))
                }
            }
        }
        Spacer(Modifier.height(30.dp))
    }

    if (showAdd) {
        AddMeasurementDialog(lang = lang, onDismiss = { showAdd = false }, onSave = { w, wa, ch, notes ->
            onAddMeasurement(w, wa, ch, notes)
            showAdd = false
        })
    }
    deleteId?.let { id ->
        ConfirmDialog(
            title = tr(lang, "measurement_delete_q"), body = tr(lang, "measurements_sub"),
            confirmText = tr(lang, "delete"), dismissText = tr(lang, "cancel"),
            onConfirm = { onDeleteMeasurement(id); deleteId = null }, onDismiss = { deleteId = null }, danger = true,
        )
    }
}

private fun fmt(value: Float): String =
    if (value == value.toInt().toFloat()) value.toInt().toString() else String.format(Locale.US, "%.1f", value)

@Composable
private fun BarChart(values: List<Int>, labels: List<String>, color: Color, highlightIndex: Int) {
    val v = LocalVColors.current
    Canvas(Modifier.fillMaxWidth().height(118.dp)) {
        val maxV = (values.maxOrNull() ?: 1).coerceAtLeast(1)
        val chartH = size.height - 4.dp.toPx()
        val baseY = chartH
        for (g in 1..3) {
            val y = baseY * g / 3f
            drawLine(v.border.copy(alpha = 0.65f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
        }
        val slot = size.width / values.size.coerceAtLeast(1)
        val bw = slot * 0.44f
        values.forEachIndexed { i, value ->
            val bh = if (value <= 0) 3.dp.toPx() else (value.toFloat() / maxV * (chartH - 4.dp.toPx())).coerceAtLeast(7.dp.toPx())
            val x = slot * i + (slot - bw) / 2f
            val barColor = when {
                value <= 0 -> v.surfaceAlt
                i == highlightIndex -> color
                else -> color.copy(alpha = 0.38f)
            }
            drawRoundRect(color = barColor, topLeft = Offset(x, baseY - bh), size = Size(bw, bh), cornerRadius = CornerRadius(bw / 2f, bw / 2f))
        }
    }
    Spacer(Modifier.height(6.dp))
    Row(Modifier.fillMaxWidth()) {
        labels.forEachIndexed { i, label ->
            Text(
                label, style = MaterialTheme.typography.labelSmall,
                color = if (i == highlightIndex) LocalVColors.current.primary else LocalVColors.current.textSecondary,
                textAlign = TextAlign.Center, modifier = Modifier.weight(1f), maxLines = 1,
            )
        }
    }
}

@Composable
private fun AddMeasurementDialog(
    lang: Language, onDismiss: () -> Unit, onSave: (Float?, Float?, Float?, String) -> Unit,
) {
    val v = LocalVColors.current
    var weight by remember { mutableStateOf("") }
    var waist by remember { mutableStateOf("") }
    var chest by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss, containerColor = v.surface, shape = RoundedCornerShape(24.dp),
        title = { Text(tr(lang, "measurement_add"), style = MaterialTheme.typography.titleLarge, color = v.textPrimary) },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                Text(tr(lang, "measurements_sub"), style = MaterialTheme.typography.bodySmall, color = v.textSecondary)
                Spacer(Modifier.height(12.dp))
                NumberInput(weight, { weight = it }, tr(lang, "measurement_weight"), Modifier.fillMaxWidth(), decimal = true)
                Spacer(Modifier.height(10.dp))
                NumberInput(waist, { waist = it }, tr(lang, "measurement_waist"), Modifier.fillMaxWidth(), decimal = true)
                Spacer(Modifier.height(10.dp))
                NumberInput(chest, { chest = it }, tr(lang, "measurement_chest"), Modifier.fillMaxWidth(), decimal = true)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = notes, onValueChange = { notes = it.take(160) }, placeholder = { Text(tr(lang, "measurement_notes")) },
                    shape = RoundedCornerShape(14.dp), colors = appTextFieldColors(), modifier = Modifier.fillMaxWidth(), maxLines = 2,
                )
                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = v.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val w = weight.toFloatOrNull()
                val wa = waist.toFloatOrNull()
                val ch = chest.toFloatOrNull()
                when {
                    weight.isNotBlank() && (w == null || w !in 20f..350f) -> error = tr(lang, "err_number")
                    waist.isNotBlank() && (wa == null || wa !in 30f..250f) -> error = tr(lang, "err_number")
                    chest.isNotBlank() && (ch == null || ch !in 40f..200f) -> error = tr(lang, "err_number")
                    w == null && wa == null && ch == null -> error = tr(lang, "err_measure")
                    else -> { error = null; onSave(w, wa, ch, notes.trim()) }
                }
            }) { Text(tr(lang, "measurement_save"), color = v.primary, style = MaterialTheme.typography.labelLarge) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr(lang, "cancel"), color = v.textSecondary, style = MaterialTheme.typography.labelLarge) } },
    )
}
