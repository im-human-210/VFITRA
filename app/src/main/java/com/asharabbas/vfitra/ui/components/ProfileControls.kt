package com.asharabbas.vfitra.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.asharabbas.vfitra.data.ALLERGY_IDS
import com.asharabbas.vfitra.data.Experience
import com.asharabbas.vfitra.data.FOOD_PREF_IDS
import com.asharabbas.vfitra.data.Gender
import com.asharabbas.vfitra.data.Goal
import com.asharabbas.vfitra.data.LIMITATION_IDS
import com.asharabbas.vfitra.data.Language
import com.asharabbas.vfitra.data.WATER_GLASS_OPTIONS
import com.asharabbas.vfitra.data.formatMl
import com.asharabbas.vfitra.ui.expKey
import com.asharabbas.vfitra.ui.expSubKey
import com.asharabbas.vfitra.ui.formatTime12
import com.asharabbas.vfitra.ui.goalKey
import com.asharabbas.vfitra.ui.goalSubKey
import com.asharabbas.vfitra.ui.theme.LocalLanguage
import com.asharabbas.vfitra.ui.theme.LocalVColors
import com.asharabbas.vfitra.ui.tr
import com.asharabbas.vfitra.ui.weekdayKey
import com.asharabbas.vfitra.ui.weekdayShortKey
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun FieldLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.titleSmall, color = LocalVColors.current.textPrimary, modifier = modifier.padding(bottom = 8.dp))
}

@Composable
fun SelectableOptionCard(
    title: String,
    subtitle: String?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    compact: Boolean = false,
) {
    val v = LocalVColors.current
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier.fillMaxWidth().clip(shape)
            .background(if (selected) v.primaryContainer.copy(alpha = 0.7f) else v.surface, shape)
            .border(if (selected) 1.5.dp else 1.dp, if (selected) v.primary else v.border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = if (compact) 11.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            IconBadge(icon, if (selected) v.onPrimaryContainer else v.textSecondary, if (selected) v.surface.copy(alpha = 0.7f) else v.surfaceAlt, size = 38.dp, iconSize = 19.dp)
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = v.textPrimary)
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = v.textSecondary)
            }
        }
        Spacer(Modifier.width(10.dp))
        Box(
            Modifier.size(22.dp).clip(CircleShape).border(2.dp, if (selected) v.primary else v.borderStrong, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) Box(Modifier.size(11.dp).clip(CircleShape).background(v.primary))
        }
    }
}

@Composable
fun GenderPicker(value: Gender, onChange: (Gender) -> Unit, modifier: Modifier = Modifier) {
    val v = LocalVColors.current
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Gender.entries.forEach { g ->
            val sel = g == value
            val shape = RoundedCornerShape(16.dp)
            Box(
                Modifier.weight(1f).clip(shape)
                    .background(if (sel) v.primary else v.surface, shape)
                    .border(1.dp, if (sel) v.primary else v.border, shape)
                    .clickable { onChange(g) }.padding(vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    tr(LocalLanguage.current, if (g == Gender.MALE) "male" else "female"),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (sel) v.onPrimary else v.textPrimary,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DobPickerField(dobEpochDay: Long?, onChange: (Long) -> Unit, lang: Language, modifier: Modifier = Modifier) {
    val v = LocalVColors.current
    var show by remember { mutableStateOf(false) }
    val formatter = remember(lang) { DateTimeFormatter.ofPattern("d MMMM yyyy", if (lang == Language.UR) Locale("ur", "PK") else Locale.US) }
    val label = dobEpochDay?.let { LocalDate.ofEpochDay(it).format(formatter) } ?: tr(lang, "select_dob")
    Row(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(v.surface)
            .border(1.dp, v.border, RoundedCornerShape(14.dp)).clickable { show = true }.padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = v.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = if (dobEpochDay == null) v.textSecondary else v.textPrimary, modifier = Modifier.weight(1f))
    }
    if (show) {
        val today = LocalDate.now()
        val state = rememberDatePickerState(
            initialSelectedDateMillis = dobEpochDay?.let { it * 86_400_000L },
            yearRange = (today.year - 90)..(today.year - 10),
        )
        DatePickerDialog(
            onDismissRequest = { show = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        onChange(date.toEpochDay())
                    }
                    show = false
                }) { Text(tr(lang, "done"), color = v.primary, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = { TextButton(onClick = { show = false }) { Text(tr(lang, "cancel"), color = v.textSecondary) } },
        ) { DatePicker(state = state, showModeToggle = false) }
    }
}

@Composable
fun NumberInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    suffix: String? = null,
    decimal: Boolean = false,
    isError: Boolean = false,
) {
    val v = LocalVColors.current
    OutlinedTextField(
        value = value, onValueChange = { onValueChange(it.filter { ch -> ch.isDigit() || (decimal && ch == '.') }.take(6)) },
        label = { Text(label) }, suffix = suffix?.let { { Text(it, color = v.textSecondary) } },
        singleLine = true, isError = isError, shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number),
        colors = appTextFieldColors(), modifier = modifier,
    )
}

@Composable
fun BodyFields(
    heightText: String, weightText: String,
    onHeight: (String) -> Unit, onWeight: (String) -> Unit,
    lang: Language, modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        NumberInput(heightText, onHeight, tr(lang, "height"), Modifier.weight(1f))
        NumberInput(weightText, onWeight, tr(lang, "weight"), Modifier.weight(1f), decimal = true)
    }
}

@Composable
fun ExperienceCards(value: Experience, onChange: (Experience) -> Unit, lang: Language, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Experience.entries.forEach { e ->
            SelectableOptionCard(
                title = tr(lang, expKey(e)), subtitle = tr(lang, expSubKey(e)),
                selected = value == e, onClick = { onChange(e) }, compact = true,
            )
        }
    }
}

private fun goalIcon(goal: Goal): ImageVector = when (goal) {
    Goal.STRENGTH -> Icons.Rounded.FitnessCenter
    Goal.OVERALL -> Icons.Rounded.FavoriteBorder
    Goal.CORE -> Icons.Rounded.SelfImprovement
    Goal.MOBILITY -> Icons.Rounded.AccessibilityNew
    Goal.ENDURANCE -> Icons.Rounded.DirectionsRun
    Goal.MAINTAIN -> Icons.Rounded.Verified
}

@Composable
fun GoalCards(value: Goal, onChange: (Goal) -> Unit, lang: Language, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Goal.entries.forEach { g ->
            SelectableOptionCard(
                title = tr(lang, goalKey(g)), subtitle = tr(lang, goalSubKey(g)),
                selected = value == g, onClick = { onChange(g) }, icon = goalIcon(g), compact = true,
            )
        }
    }
}

@Composable
fun DaysEditor(
    daysPerWeek: Int, selected: Set<Int>, onDaysPerWeek: (Int) -> Unit, onSelected: (Set<Int>) -> Unit,
    lang: Language, modifier: Modifier = Modifier,
) {
    val v = LocalVColors.current
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr(lang, "days_per_week"), style = MaterialTheme.typography.titleMedium, color = v.textPrimary, modifier = Modifier.weight(1f))
            Box(Modifier.clip(CircleShape).background(v.primaryContainer).padding(horizontal = 14.dp, vertical = 6.dp)) {
                Text("$daysPerWeek", style = MaterialTheme.typography.titleMedium, color = v.onPrimaryContainer)
            }
        }
        Slider(
            value = daysPerWeek.toFloat(), onValueChange = { onDaysPerWeek(it.toInt().coerceIn(2, 7)) },
            valueRange = 2f..7f, steps = 4,
            colors = SliderDefaults.colors(thumbColor = v.primary, activeTrackColor = v.primary, inactiveTrackColor = v.border, activeTickColor = v.onPrimary, inactiveTickColor = v.borderStrong),
        )
        Spacer(Modifier.height(6.dp))
        FieldLabel(tr(lang, "day_pick"))
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..7).forEach { d ->
                Pill(
                    text = tr(lang, weekdayShortKey(d)), selected = d in selected,
                    onClick = {
                        val next = selected.toMutableSet()
                        if (d in next) next.remove(d) else if (next.size < daysPerWeek) next.add(d)
                        onSelected(next)
                    },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            if (selected.size == daysPerWeek) tr(lang, "days_hint").replace("%d", daysPerWeek.toString())
            else trfLocal(lang, "err_days", daysPerWeek),
            style = MaterialTheme.typography.bodySmall, color = if (selected.size == daysPerWeek) v.textSecondary else v.warm,
        )
    }
}

@Composable
private fun trfLocal(lang: Language, key: String, vararg args: Any): String = com.asharabbas.vfitra.ui.trf(lang, key, *args)

@Composable
fun MinutesSelector(minutes: Int, onChange: (Int) -> Unit, lang: Language, modifier: Modifier = Modifier) {
    val v = LocalVColors.current
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr(lang, "minutes"), style = MaterialTheme.typography.titleMedium, color = v.textPrimary, modifier = Modifier.weight(1f))
            Text(com.asharabbas.vfitra.ui.trf(lang, "minutes_value", minutes), style = MaterialTheme.typography.titleMedium, color = v.primary)
        }
        Slider(
            value = minutes.toFloat(), onValueChange = { onChange(((it / 5f).toInt() * 5).coerceIn(10, 60)) },
            valueRange = 10f..60f, steps = 9,
            colors = SliderDefaults.colors(thumbColor = v.primary, activeTrackColor = v.primary, inactiveTrackColor = v.border, activeTickColor = v.onPrimary, inactiveTickColor = v.borderStrong),
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("10", style = MaterialTheme.typography.labelSmall, color = v.textSecondary)
            Text("60 min", style = MaterialTheme.typography.labelSmall, color = v.textSecondary)
        }
    }
}

@Composable
fun TimeField(label: String, minutes: Int, onChange: (Int) -> Unit, lang: Language, modifier: Modifier = Modifier) {
    val v = LocalVColors.current
    val context = LocalContext.current
    Column(modifier) {
        FieldLabel(label)
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(v.surface).border(1.dp, v.border, RoundedCornerShape(14.dp))
                .clickable {
                    android.app.TimePickerDialog(context, { _, h, m -> onChange(h * 60 + m) }, minutes / 60, minutes % 60, true).show()
                }.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.AccessTime, contentDescription = null, tint = v.primary, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(10.dp))
            Text(formatTime12(minutes, lang), style = MaterialTheme.typography.bodyLarge, color = v.textPrimary, modifier = Modifier.weight(1f))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LimitationsEditor(
    selected: Set<String>, onToggle: (String) -> Unit,
    note: String, onNote: (String) -> Unit, lang: Language, modifier: Modifier = Modifier,
) {
    val v = LocalVColors.current
    Column(modifier.fillMaxWidth()) {
        FieldLabel(tr(lang, "limitations"))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill(tr(lang, "lim_none"), selected.isEmpty(), onClick = { LIMITATION_IDS.forEach { if (it in selected) onToggle(it) } })
            LIMITATION_IDS.forEach { id ->
                Pill(tr(lang, "lim_$id"), id in selected, onClick = { onToggle(id) })
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = note, onValueChange = onNote, placeholder = { Text(tr(lang, "limitations_note_hint")) },
            shape = RoundedCornerShape(14.dp), colors = appTextFieldColors(), modifier = Modifier.fillMaxWidth(), maxLines = 3,
        )
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(v.surfaceAlt).padding(12.dp)) {
            Text(tr(lang, "limitations_safety"), style = MaterialTheme.typography.bodySmall, color = v.textSecondary)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FoodEditor(
    foodPrefs: Set<String>, onTogglePref: (String) -> Unit,
    allergies: Set<String>, onToggleAllergy: (String) -> Unit,
    other: String, onOther: (String) -> Unit, lang: Language, modifier: Modifier = Modifier,
) {
    val v = LocalVColors.current
    Column(modifier.fillMaxWidth()) {
        FieldLabel(tr(lang, "food_prefs"))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill(tr(lang, "pref_none"), foodPrefs.isEmpty(), onClick = { FOOD_PREF_IDS.forEach { if (it in foodPrefs) onTogglePref(it) } })
            FOOD_PREF_IDS.forEach { id -> Pill(tr(lang, "pref_$id"), id in foodPrefs, onClick = { onTogglePref(id) }) }
        }
        Spacer(Modifier.height(16.dp))
        FieldLabel(tr(lang, "allergies"))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ALLERGY_IDS.forEach { id -> Pill(tr(lang, "allergy_$id"), id in allergies, onClick = { onToggleAllergy(id) }) }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = other, onValueChange = onOther, placeholder = { Text(tr(lang, "other_allergies_hint")) },
            shape = RoundedCornerShape(14.dp), colors = appTextFieldColors(), modifier = Modifier.fillMaxWidth(), singleLine = true,
        )
    }
}

@Composable
fun LanguagePicker(lang: Language, onChange: (Language) -> Unit, modifier: Modifier = Modifier) {
    val v = LocalVColors.current
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Language.entries.forEach { l ->
            val sel = l == lang
            val shape = RoundedCornerShape(16.dp)
            Column(
                Modifier.weight(1f).clip(shape).background(if (sel) v.primaryContainer.copy(alpha = 0.7f) else v.surface, shape)
                    .border(if (sel) 1.5.dp else 1.dp, if (sel) v.primary else v.border, shape).clickable { onChange(l) }.padding(vertical = 14.dp, horizontal = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(if (l == Language.EN) "English" else "اردو", style = MaterialTheme.typography.titleMedium, color = if (sel) v.onPrimaryContainer else v.textPrimary)
                Spacer(Modifier.height(2.dp))
                Text(if (l == Language.EN) "Left to right" else "دائیں سے بائیں", style = MaterialTheme.typography.bodySmall, color = v.textSecondary, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun WaterGoalFields(
    goalText: String, glassMl: Int, onGoalText: (String) -> Unit, onGlass: (Int) -> Unit,
    lang: Language, modifier: Modifier = Modifier,
) {
    val v = LocalVColors.current
    Column(modifier.fillMaxWidth()) {
        NumberInput(goalText, onGoalText, tr(lang, "water_goal_edit"), Modifier.fillMaxWidth(), suffix = "ml")
        Spacer(Modifier.height(4.dp))
        Text(com.asharabbas.vfitra.ui.trf(lang, "water_goal_value", formatMl(goalText.toIntOrNull() ?: 0)), style = MaterialTheme.typography.bodySmall, color = v.textSecondary)
        Spacer(Modifier.height(14.dp))
        FieldLabel(tr(lang, "glass_size"))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WATER_GLASS_OPTIONS.forEach { ml ->
                Pill(com.asharabbas.vfitra.ui.trf(lang, "glass_value", ml), glassMl == ml, onClick = { onGlass(ml) }, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(tr(lang, "water_hint"), style = MaterialTheme.typography.bodySmall, color = v.textSecondary)
    }
}
