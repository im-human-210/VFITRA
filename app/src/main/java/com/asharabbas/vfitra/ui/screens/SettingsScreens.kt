package com.asharabbas.vfitra.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings as AndroidSettings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.asharabbas.vfitra.BuildConfig
import com.asharabbas.vfitra.R
import com.asharabbas.vfitra.data.AppSettings
import com.asharabbas.vfitra.data.BodyMeasurement
import com.asharabbas.vfitra.data.Experience
import com.asharabbas.vfitra.data.Gender
import com.asharabbas.vfitra.data.Goal
import com.asharabbas.vfitra.data.Language
import com.asharabbas.vfitra.data.MealCompletion
import com.asharabbas.vfitra.data.ReminderSettings
import com.asharabbas.vfitra.data.ThemeMode
import com.asharabbas.vfitra.data.UserProfile
import com.asharabbas.vfitra.data.WaterEntry
import com.asharabbas.vfitra.data.WorkoutSession
import com.asharabbas.vfitra.data.formatMl
import com.asharabbas.vfitra.notifications.Notifications
import com.asharabbas.vfitra.ui.components.AppHorizontalDivider
import com.asharabbas.vfitra.ui.components.BodyFields
import com.asharabbas.vfitra.ui.components.CardSurface
import com.asharabbas.vfitra.ui.components.ChoiceRow
import com.asharabbas.vfitra.ui.components.ConfirmDialog
import com.asharabbas.vfitra.ui.components.DaysEditor
import com.asharabbas.vfitra.ui.components.DobPickerField
import com.asharabbas.vfitra.ui.components.ExperienceCards
import com.asharabbas.vfitra.ui.components.FieldLabel
import com.asharabbas.vfitra.ui.components.FoodEditor
import com.asharabbas.vfitra.ui.components.GenderPicker
import com.asharabbas.vfitra.ui.components.GoalCards
import com.asharabbas.vfitra.ui.components.IconBadge
import com.asharabbas.vfitra.ui.components.LanguagePicker
import com.asharabbas.vfitra.ui.components.LimitationsEditor
import com.asharabbas.vfitra.ui.components.MinutesSelector
import com.asharabbas.vfitra.ui.components.PageHeader
import com.asharabbas.vfitra.ui.components.Pill
import com.asharabbas.vfitra.ui.components.PrimaryButton
import com.asharabbas.vfitra.ui.components.SecondaryButton
import com.asharabbas.vfitra.ui.components.SectionTitle
import com.asharabbas.vfitra.ui.components.SmallTag
import com.asharabbas.vfitra.ui.components.TimeField
import com.asharabbas.vfitra.ui.components.TopBar
import com.asharabbas.vfitra.ui.components.WaterGoalFields
import com.asharabbas.vfitra.ui.components.buttonShape
import com.asharabbas.vfitra.ui.components.isUrdu
import com.asharabbas.vfitra.ui.expKey
import com.asharabbas.vfitra.ui.goalKey
import com.asharabbas.vfitra.ui.theme.LocalLanguage
import com.asharabbas.vfitra.ui.theme.LocalVColors
import com.asharabbas.vfitra.ui.themeKey
import com.asharabbas.vfitra.ui.tr
import com.asharabbas.vfitra.ui.trf
import com.asharabbas.vfitra.ui.weekdayKey
import com.asharabbas.vfitra.ui.weekdayShortKey
import java.time.LocalDate
import java.time.Period

private const val INSTAGRAM_URL = "https://www.instagram.com/imashar_99/"

/** Original line icon for the Instagram link (brand glyphs are not in Material Icons). */
private val InstagramIcon: ImageVector by lazy {
    ImageVector.Builder(name = "Instagram", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f).apply {
        path(
            fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.9f,
            strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(7f, 3f); lineTo(17f, 3f)
            arcToRelative(4f, 4f, 0f, false, true, 4f, 4f); lineTo(21f, 17f)
            arcToRelative(4f, 4f, 0f, false, true, -4f, 4f); lineTo(7f, 21f)
            arcToRelative(4f, 4f, 0f, false, true, -4f, -4f); lineTo(3f, 7f)
            arcToRelative(4f, 4f, 0f, false, true, 4f, -4f); close()
            moveTo(16f, 12f); arcToRelative(4f, 4f, 0f, true, true, -8f, 0f); arcToRelative(4f, 4f, 0f, true, true, 8f, 0f); close()
            moveTo(17.5f, 6.5f); arcToRelative(0.9f, 0.9f, 0f, true, true, -1.8f, 0f); arcToRelative(0.9f, 0.9f, 0f, true, true, 1.8f, 0f); close()
        }
    }.build()
}

private fun openInstagram(context: Context, failMessage: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(INSTAGRAM_URL)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.onFailure { Toast.makeText(context, failMessage, Toast.LENGTH_SHORT).show() }
}

private fun openAppSettings(context: Context) {
    runCatching {
        context.startActivity(
            Intent(AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + context.packageName))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

@Composable
private fun SettingsRow(icon: ImageVector, title: String, subtitle: String?, onClick: () -> Unit, trailingText: String? = null) {
    val v = LocalVColors.current
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, v.primary, v.primaryContainer, size = 38.dp, iconSize = 19.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = v.textPrimary)
            if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = v.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        if (trailingText != null) {
            Spacer(Modifier.width(8.dp))
            Text(trailingText, style = MaterialTheme.typography.labelMedium, color = v.primary, maxLines = 1)
        } else {
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = v.textSecondary, modifier = Modifier.size(20.dp).rotate(if (isUrdu()) 180f else 0f))
        }
    }
}

@Composable
fun SettingsScreen(
    profile: UserProfile,
    settings: AppSettings,
    scheduleCount: Int,
    sessionCount: Int,
    waterCount: Int,
    mealCount: Int,
    measurementCount: Int,
    onOpenProfile: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenStorage: () -> Unit,
    onUpdateTheme: (ThemeMode) -> Unit,
    onUpdateLanguage: (UserProfile, Language) -> Unit,
    onUpdateWater: (UserProfile, Int, Int) -> Unit,
    onUpdateProfile: (UserProfile) -> Unit,
) {
    val v = LocalVColors.current
    val lang = LocalLanguage.current
    val context = LocalContext.current
    var showTheme by remember { mutableStateOf(false) }
    var showLanguage by remember { mutableStateOf(false) }
    var showWater by remember { mutableStateOf(false) }
    var showPrefs by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
        PageHeader(title = tr(lang, "settings_title"))

        // Profile summary card
        CardSurface(modifier = Modifier.fillMaxWidth(), onClick = onOpenProfile, padding = PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(52.dp).clip(CircleShape).background(v.primaryContainer), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = v.onPrimaryContainer, modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(tr(lang, "settings_your_profile"), style = MaterialTheme.typography.labelSmall, color = v.textSecondary)
                    Spacer(Modifier.height(2.dp))
                    Text(trf(lang, "profile_line", profile.age, tr(lang, goalKey(profile.goal)), tr(lang, expKey(profile.experience))), style = MaterialTheme.typography.titleMedium, color = v.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = v.textSecondary, modifier = Modifier.size(21.dp).rotate(if (isUrdu()) 180f else 0f))
            }
        }

        Spacer(Modifier.height(22.dp))
        SectionTitle(tr(lang, "tab_plan"))
        CardSurface(Modifier.fillMaxWidth(), padding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)) {
            SettingsRow(Icons.Rounded.Person, tr(lang, "settings_profile"), tr(lang, "settings_profile_sub"), onOpenProfile)
            AppHorizontalDivider(Modifier.padding(start = 58.dp, end = 8.dp))
            SettingsRow(Icons.Rounded.FitnessCenter, tr(lang, "settings_workout"), tr(lang, "settings_workout_sub"), { showPrefs = true })
            AppHorizontalDivider(Modifier.padding(start = 58.dp, end = 8.dp))
            SettingsRow(Icons.Rounded.WaterDrop, tr(lang, "settings_water"), tr(lang, "settings_water_sub"), { showWater = true }, trailingText = formatMl(profile.waterGoalMl))
            AppHorizontalDivider(Modifier.padding(start = 58.dp, end = 8.dp))
            SettingsRow(Icons.Rounded.Notifications, tr(lang, "settings_reminders"), tr(lang, "settings_reminders_sub"), onOpenReminders)
        }

        Spacer(Modifier.height(22.dp))
        SectionTitle(tr(lang, "settings"))
        CardSurface(Modifier.fillMaxWidth(), padding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)) {
            SettingsRow(Icons.Rounded.Language, tr(lang, "settings_language"), tr(lang, "settings_language_sub"), { showLanguage = true }, trailingText = if (profile.language == Language.UR) "اردو" else "English")
            AppHorizontalDivider(Modifier.padding(start = 58.dp, end = 8.dp))
            SettingsRow(Icons.Rounded.DarkMode, tr(lang, "settings_theme"), tr(lang, "settings_theme_sub"), { showTheme = true }, trailingText = tr(lang, themeKey(settings.theme)))
            AppHorizontalDivider(Modifier.padding(start = 58.dp, end = 8.dp))
            SettingsRow(Icons.Rounded.Storage, tr(lang, "settings_storage"), tr(lang, "settings_storage_sub"), onOpenStorage)
            AppHorizontalDivider(Modifier.padding(start = 58.dp, end = 8.dp))
            SettingsRow(Icons.Rounded.Info, tr(lang, "settings_about"), tr(lang, "settings_about_sub"), onOpenAbout)
        }

        Spacer(Modifier.height(22.dp))
        SectionTitle(tr(lang, "settings_developer"))
        DeveloperCard(lang = lang, onInstagram = { openInstagram(context, tr(lang, "insta_open_failed")) })

        Spacer(Modifier.height(28.dp))
    }

    if (showTheme) {
        AlertDialog(
            onDismissRequest = { showTheme = false }, containerColor = v.surface, shape = RoundedCornerShape(24.dp),
            title = { Text(tr(lang, "theme_title"), style = MaterialTheme.typography.titleLarge, color = v.textPrimary) },
            text = {
                Column {
                    ThemeMode.entries.forEach { mode ->
                        ChoiceRow(tr(lang, themeKey(mode)), settings.theme == mode, onClick = { onUpdateTheme(mode); showTheme = false })
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showTheme = false }) { Text(tr(lang, "cancel"), color = v.textSecondary) } },
        )
    }
    if (showLanguage) {
        AlertDialog(
            onDismissRequest = { showLanguage = false }, containerColor = v.surface, shape = RoundedCornerShape(24.dp),
            title = { Text(tr(lang, "lang_title"), style = MaterialTheme.typography.titleLarge, color = v.textPrimary) },
            text = {
                Column {
                    Language.entries.forEach { l ->
                        ChoiceRow(if (l == Language.EN) "English" else "اردو", profile.language == l, onClick = {
                            showLanguage = false
                            onUpdateLanguage(profile, l)
                        })
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showLanguage = false }) { Text(tr(lang, "cancel"), color = v.textSecondary) } },
        )
    }
    if (showWater) {
        WaterGoalDialog(profile = profile, onDismiss = { showWater = false }, onSave = { goal, glass ->
            onUpdateWater(profile, goal, glass); showWater = false
        })
    }
    if (showPrefs) {
        WorkoutPrefsDialog(profile = profile, onDismiss = { showPrefs = false }, onSave = { updated ->
            onUpdateProfile(updated); showPrefs = false
        })
    }
}

@Composable
private fun DeveloperCard(lang: Language, onInstagram: () -> Unit, modifier: Modifier = Modifier) {
    val v = LocalVColors.current
    val brandBg = Brush.linearGradient(listOf(v.heroTop, v.heroBottom))
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(brandBg).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.logo_mark), contentDescription = null, modifier = Modifier.size(52.dp).clip(RoundedCornerShape(15.dp)))
            Spacer(Modifier.width(14.dp))
            Column {
                Text("DEVELOPED BY", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.2.sp), color = v.onHeroMuted)
                Spacer(Modifier.height(2.dp))
                Text("ASHAR ABBAS", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp), color = v.onHero)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(tr(lang, "about_dev_desc"), style = MaterialTheme.typography.bodySmall, color = v.onHeroMuted)
        Spacer(Modifier.height(14.dp))
        Surface(
            onClick = onInstagram, shape = RoundedCornerShape(14.dp), color = Color.White.copy(alpha = 0.10f), contentColor = v.onHero,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)), modifier = Modifier.fillMaxWidth(),
        ) {
            Row(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(InstagramIcon, contentDescription = tr(lang, "about_instagram_handle"), tint = v.lime, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Text(tr(lang, "about_instagram_handle"), style = MaterialTheme.typography.titleMedium, color = v.onHero, modifier = Modifier.weight(1f))
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = v.onHeroMuted, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun WaterGoalDialog(profile: UserProfile, onDismiss: () -> Unit, onSave: (Int, Int) -> Unit) {
    val v = LocalVColors.current
    val lang = LocalLanguage.current
    var goalText by remember { mutableStateOf(profile.waterGoalMl.toString()) }
    var glassMl by remember { mutableIntStateOf(profile.waterGlassMl) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = v.surface, shape = RoundedCornerShape(24.dp),
        title = { Text(tr(lang, "water_goal_title"), style = MaterialTheme.typography.titleLarge, color = v.textPrimary) },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                WaterGoalFields(goalText, glassMl, { goalText = it }, { glassMl = it }, lang)
                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = v.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val goal = goalText.toIntOrNull()
                if (goal == null || goal !in 500..6000 || glassMl !in 100..1000) error = tr(lang, "water_range_error")
                else { error = null; onSave(goal, glassMl) }
            }) { Text(tr(lang, "save"), color = v.primary, style = MaterialTheme.typography.labelLarge) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr(lang, "cancel"), color = v.textSecondary, style = MaterialTheme.typography.labelLarge) } },
    )
}

// ---------------------------------------------------------------------------
// Edit profile
// ---------------------------------------------------------------------------

@Composable
fun ProfileEditScreen(profile: UserProfile, onBack: () -> Unit, onSave: (UserProfile) -> Unit) {
    val v = LocalVColors.current
    val lang = LocalLanguage.current
    var gender by remember(profile) { mutableStateOf(profile.gender) }
    var dob by remember(profile) { mutableStateOf<Long?>(profile.dobEpochDay) }
    var heightText by remember(profile) { mutableStateOf(profile.heightCm.toString()) }
    var weightText by remember(profile) { mutableStateOf(if (profile.weightKg % 1f == 0f) profile.weightKg.toInt().toString() else profile.weightKg.toString()) }
    var experience by remember(profile) { mutableStateOf(profile.experience) }
    var goal by remember(profile) { mutableStateOf(profile.goal) }
    var daysPerWeek by remember(profile) { mutableIntStateOf(profile.daysPerWeek.coerceIn(2, 7)) }
    var selectedDays by remember(profile) { mutableStateOf(profile.preferredDays) }
    var minutes by remember(profile) { mutableIntStateOf(profile.dailyMinutes) }
    var startTime by remember(profile) { mutableIntStateOf(profile.startTimeMinutes) }
    var limitations by remember(profile) { mutableStateOf(profile.limitations) }
    var limitationsNote by remember(profile) { mutableStateOf(profile.limitationsNote) }
    var foodPrefs by remember(profile) { mutableStateOf(profile.foodPreferences) }
    var allergies by remember(profile) { mutableStateOf(profile.allergies) }
    var otherAllergies by remember(profile) { mutableStateOf(profile.otherAllergies) }
    var language by remember(profile) { mutableStateOf(profile.language) }
    var waterGoalText by remember(profile) { mutableStateOf(profile.waterGoalMl.toString()) }
    var glassMl by remember(profile) { mutableIntStateOf(profile.waterGlassMl) }
    var error by remember { mutableStateOf<String?>(null) }
    val scroll = rememberScrollState()

    fun toggle(set: Set<String>, id: String): Set<String> = if (id in set) set - id else set + id
    fun setDayCount(n: Int) {
        daysPerWeek = n
        val cur = selectedDays.toMutableSet()
        if (cur.size > n) selectedDays = cur.sorted().take(n).toSet()
        else {
            for (d in listOf(1, 3, 5, 2, 4, 6, 7)) { if (cur.size >= n) break; cur.add(d) }
            selectedDays = cur
        }
    }

    Column(Modifier.fillMaxSize().background(v.background).statusBarsPadding().navigationBarsPadding().imePadding()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            TopBar(title = tr(lang, "edit_profile_title"), onBack = onBack)
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(horizontal = 20.dp)) {
            SectionTitle(tr(lang, "section_personal"))
            FieldLabel(tr(lang, "gender"))
            GenderPicker(gender, { gender = it })
            Spacer(Modifier.height(16.dp))
            FieldLabel(tr(lang, "dob"))
            DobPickerField(dob, { dob = it }, lang)
            dob?.let { d ->
                Spacer(Modifier.height(10.dp))
                Text(trf(lang, "age_calc", Period.between(LocalDate.ofEpochDay(d), LocalDate.now()).years), style = MaterialTheme.typography.bodyMedium, color = v.textSecondary)
            }
            Spacer(Modifier.height(16.dp))
            BodyFields(heightText, weightText, { heightText = it }, { weightText = it }, lang)

            Spacer(Modifier.height(24.dp))
            SectionTitle(tr(lang, "ob_exp_goal"))
            FieldLabel(tr(lang, "experience"))
            ExperienceCards(experience, { experience = it }, lang)
            Spacer(Modifier.height(16.dp))
            FieldLabel(tr(lang, "goal"))
            GoalCards(goal, { goal = it }, lang)

            Spacer(Modifier.height(24.dp))
            SectionTitle(tr(lang, "ob_schedule"))
            DaysEditor(daysPerWeek, selectedDays, { setDayCount(it) }, { selectedDays = it }, lang)
            Spacer(Modifier.height(16.dp))
            MinutesSelector(minutes, { minutes = it }, lang)
            Spacer(Modifier.height(10.dp))
            TimeField(tr(lang, "start_time"), startTime, { startTime = it }, lang)

            Spacer(Modifier.height(24.dp))
            SectionTitle(tr(lang, "section_health"))
            LimitationsEditor(limitations, { limitations = toggle(limitations, it) }, limitationsNote, { limitationsNote = it }, lang)

            Spacer(Modifier.height(24.dp))
            SectionTitle(tr(lang, "section_food"))
            FoodEditor(foodPrefs, { foodPrefs = toggle(foodPrefs, it) }, allergies, { allergies = toggle(allergies, it) }, otherAllergies, { otherAllergies = it }, lang)

            Spacer(Modifier.height(24.dp))
            SectionTitle(tr(lang, "ob_lang_water"))
            FieldLabel(tr(lang, "language"))
            LanguagePicker(language, { language = it })
            Spacer(Modifier.height(16.dp))
            WaterGoalFields(waterGoalText, glassMl, { waterGoalText = it }, { glassMl = it }, lang)
            Spacer(Modifier.height(28.dp))
        }
        if (error != null) {
            Text(error!!, style = MaterialTheme.typography.bodyMedium, color = v.error, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp))
        }
        Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
            PrimaryButton(tr(lang, "save"), {
                val h = heightText.toIntOrNull()
                val w = weightText.toFloatOrNull()
                val d = dob
                val g = waterGoalText.toIntOrNull()
                error = when {
                    selectedDays.size != daysPerWeek -> trf(lang, "err_days", daysPerWeek)
                    d == null || Period.between(LocalDate.ofEpochDay(d), LocalDate.now()).years !in 10..90 -> tr(lang, "ob_error_profile")
                    h == null || h !in 120..220 -> tr(lang, "err_height")
                    w == null || w !in 30f..250f -> tr(lang, "err_weight")
                    g == null || g !in 500..6000 || glassMl !in 100..1000 -> tr(lang, "err_water")
                    else -> null
                }
                if (error == null) {
                    onSave(
                        profile.copy(
                            gender = gender, dobEpochDay = d!!, heightCm = h!!, weightKg = w!!, experience = experience, goal = goal,
                            daysPerWeek = daysPerWeek, preferredDays = selectedDays.sorted().toSet(), dailyMinutes = minutes,
                            startTimeMinutes = startTime, limitations = limitations, limitationsNote = limitationsNote.trim(),
                            foodPreferences = foodPrefs, allergies = allergies, otherAllergies = otherAllergies.trim(),
                            language = language, waterGoalMl = g!!, waterGlassMl = glassMl,
                        )
                    )
                }
            }, Modifier.fillMaxWidth())
        }
    }
}

// ---------------------------------------------------------------------------
// Reminders
// ---------------------------------------------------------------------------

@Composable
private fun ReminderCard(
    title: String, subtitle: String?, enabled: Boolean, onToggle: (Boolean) -> Unit,
    content: @Composable () -> Unit,
) {
    val v = LocalVColors.current
    CardSurface(Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = v.textPrimary)
                if (!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = v.textSecondary)
                }
            }
            Spacer(Modifier.width(10.dp))
            Switch(
                checked = enabled, onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = v.onPrimary, checkedTrackColor = v.primary,
                    uncheckedThumbColor = v.textSecondary, uncheckedTrackColor = v.surfaceAlt, uncheckedBorderColor = v.borderStrong,
                ),
            )
        }
        if (enabled) {
            Spacer(Modifier.height(12.dp))
            AppHorizontalDivider()
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun ReminderPermissionCard(canNotify: Boolean, denied: Boolean, onRequest: () -> Unit) {
    val v = LocalVColors.current
    val lang = LocalLanguage.current
    val context = LocalContext.current
    CardSurface(
        Modifier.fillMaxWidth(),
        color = if (canNotify) v.successContainer else v.surface,
        borderColor = if (canNotify) Color.Transparent else v.border,
        padding = PaddingValues(16.dp),
    ) {
        if (canNotify) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = v.onSuccessContainer, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(tr(lang, "rem_permission_granted"), style = MaterialTheme.typography.titleSmall, color = v.onSuccessContainer)
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(Icons.Rounded.Notifications, v.primary, v.primaryContainer, size = 38.dp, iconSize = 19.dp)
                Spacer(Modifier.width(10.dp))
                Text(tr(lang, "rem_permission_title"), style = MaterialTheme.typography.titleMedium, color = v.textPrimary)
            }
            Spacer(Modifier.height(8.dp))
            Text(tr(lang, if (denied) "rem_permission_denied" else "rem_permission_body"), style = MaterialTheme.typography.bodyMedium, color = v.textSecondary)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (Build.VERSION.SDK_INT >= 33) {
                    PrimaryButton(tr(lang, "rem_permission_btn"), onRequest, Modifier.weight(1f))
                }
                SecondaryButton(tr(lang, "rem_open_settings"), { openAppSettings(context) }, if (Build.VERSION.SDK_INT >= 33) Modifier else Modifier.weight(1f))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReminderSettingsScreen(reminders: ReminderSettings, onBack: () -> Unit, onUpdate: (ReminderSettings) -> Unit) {
    val v = LocalVColors.current
    val lang = LocalLanguage.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var workoutEnabled by remember(reminders) { mutableStateOf(reminders.workoutEnabled) }
    var workoutTime by remember(reminders) { mutableIntStateOf(reminders.workoutTime) }
    var workoutDays by remember(reminders) { mutableStateOf(reminders.workoutDays) }
    var mealEnabled by remember(reminders) { mutableStateOf(reminders.mealEnabled) }
    var breakfastTime by remember(reminders) { mutableIntStateOf(reminders.breakfastTime) }
    var lunchTime by remember(reminders) { mutableIntStateOf(reminders.lunchTime) }
    var snackTime by remember(reminders) { mutableIntStateOf(reminders.snackTime) }
    var dinnerTime by remember(reminders) { mutableIntStateOf(reminders.dinnerTime) }
    var waterEnabled by remember(reminders) { mutableStateOf(reminders.waterEnabled) }
    var waterInterval by remember(reminders) { mutableIntStateOf(reminders.waterIntervalMin) }
    var waterStart by remember(reminders) { mutableIntStateOf(reminders.waterStart) }
    var waterEnd by remember(reminders) { mutableIntStateOf(reminders.waterEnd) }
    var restEnabled by remember(reminders) { mutableStateOf(reminders.restDayEnabled) }
    var restTime by remember(reminders) { mutableIntStateOf(reminders.restDayTime) }
    var weeklyEnabled by remember(reminders) { mutableStateOf(reminders.weeklyEnabled) }
    var weeklyDay by remember(reminders) { mutableIntStateOf(reminders.weeklyDay) }
    var weeklyTime by remember(reminders) { mutableIntStateOf(reminders.weeklyTime) }

    var canNotify by remember { mutableStateOf(Notifications.canPost(context)) }
    var denied by rememberSaveable { mutableStateOf(false) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) canNotify = Notifications.canPost(context)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        canNotify = Notifications.canPost(context)
        denied = !granted
    }

    Column(Modifier.fillMaxSize().background(v.background).statusBarsPadding().navigationBarsPadding().imePadding()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            TopBar(title = tr(lang, "reminders_title"), onBack = onBack)
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ReminderPermissionCard(canNotify = canNotify, denied = denied, onRequest = {
                if (Build.VERSION.SDK_INT >= 33) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                else openAppSettings(context)
            })

            ReminderCard(tr(lang, "rem_workout"), tr(lang, "rem_workout_on"), workoutEnabled, { workoutEnabled = it }) {
                TimeField(tr(lang, "rem_workout_time"), workoutTime, { workoutTime = it }, lang)
                Spacer(Modifier.height(14.dp))
                FieldLabel(tr(lang, "rem_workout_days"))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    (1..7).forEach { d ->
                        Pill(tr(lang, weekdayShortKey(d)), d in workoutDays, onClick = {
                            workoutDays = if (d in workoutDays) {
                                if (workoutDays.size > 1) workoutDays - d else workoutDays
                            } else workoutDays + d
                        })
                    }
                }
            }

            ReminderCard(tr(lang, "rem_rest"), null, restEnabled, { restEnabled = it }) {
                TimeField(tr(lang, "rem_rest_time"), restTime, { restTime = it }, lang)
            }

            ReminderCard(tr(lang, "rem_meals"), null, mealEnabled, { mealEnabled = it }) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TimeField(tr(lang, "rem_breakfast"), breakfastTime, { breakfastTime = it }, lang, Modifier.weight(1f))
                    TimeField(tr(lang, "rem_lunch"), lunchTime, { lunchTime = it }, lang, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TimeField(tr(lang, "rem_snack"), snackTime, { snackTime = it }, lang, Modifier.weight(1f))
                    TimeField(tr(lang, "rem_dinner"), dinnerTime, { dinnerTime = it }, lang, Modifier.weight(1f))
                }
            }

            ReminderCard(tr(lang, "rem_water"), null, waterEnabled, { waterEnabled = it }) {
                FieldLabel(tr(lang, "rem_water_interval"))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(60, 90, 120, 180).forEach { m ->
                        Pill(trf(lang, "rem_every_min", m), waterInterval == m, onClick = { waterInterval = m })
                    }
                }
                Spacer(Modifier.height(14.dp))
                FieldLabel(tr(lang, "rem_water_window"))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TimeField(tr(lang, "start_time"), waterStart, { waterStart = it }, lang, Modifier.weight(1f))
                    TimeField(tr(lang, "end_time_short"), waterEnd, { waterEnd = it }, lang, Modifier.weight(1f))
                }
            }

            ReminderCard(tr(lang, "rem_weekly"), null, weeklyEnabled, { weeklyEnabled = it }) {
                FieldLabel(tr(lang, "rem_weekly_day"))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    (1..7).forEach { d -> Pill(tr(lang, weekdayShortKey(d)), weeklyDay == d, onClick = { weeklyDay = d }) }
                }
                Spacer(Modifier.height(14.dp))
                TimeField(tr(lang, "rem_weekly_time"), weeklyTime, { weeklyTime = it }, lang)
            }

            Row(Modifier.fillMaxWidth().padding(top = 2.dp)) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = v.textSecondary, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                Spacer(Modifier.width(8.dp))
                Text(tr(lang, "rem_hint"), style = MaterialTheme.typography.bodySmall, color = v.textSecondary)
            }
            Spacer(Modifier.height(4.dp))
        }
        Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
            PrimaryButton(tr(lang, "save"), {
                onUpdate(
                    ReminderSettings(
                        workoutEnabled = workoutEnabled, workoutTime = workoutTime, workoutDays = workoutDays,
                        mealEnabled = mealEnabled, breakfastTime = breakfastTime, lunchTime = lunchTime, snackTime = snackTime, dinnerTime = dinnerTime,
                        waterEnabled = waterEnabled, waterIntervalMin = waterInterval, waterStart = waterStart, waterEnd = waterEnd,
                        restDayEnabled = restEnabled, restDayTime = restTime,
                        weeklyEnabled = weeklyEnabled, weeklyDay = weeklyDay, weeklyTime = weeklyTime,
                    )
                )
                onBack()
            }, Modifier.fillMaxWidth())
        }
    }
}

// ---------------------------------------------------------------------------
// Offline storage
// ---------------------------------------------------------------------------

@Composable
private fun StorageRow(icon: ImageVector, title: String, value: String) {
    val v = LocalVColors.current
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon, v.primary, v.primaryContainer, size = 36.dp, iconSize = 18.dp)
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, color = v.textPrimary, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.labelMedium, color = v.textSecondary, textAlign = TextAlign.End)
    }
}

@Composable
fun StorageScreen(
    profileExists: Boolean, scheduleCount: Int, sessions: List<WorkoutSession>, waterEntries: List<WaterEntry>,
    mealCompletions: List<MealCompletion>, measurements: List<BodyMeasurement>,
    onBack: () -> Unit, onReset: () -> Unit,
) {
    val v = LocalVColors.current
    val lang = LocalLanguage.current
    var showReset by remember { mutableStateOf(false) }
    fun count(n: Int): String = if (n == 1) tr(lang, "one_entry") else trf(lang, "entry_count", n)

    Column(Modifier.fillMaxSize().background(v.background).statusBarsPadding().navigationBarsPadding()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            TopBar(title = tr(lang, "storage_title"), onBack = onBack)
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Text(tr(lang, "storage_sub"), style = MaterialTheme.typography.bodyMedium, color = v.textSecondary)
            Spacer(Modifier.height(14.dp))
            CardSurface(Modifier.fillMaxWidth(), padding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                StorageRow(Icons.Rounded.Person, tr(lang, "storage_profile"), if (profileExists) tr(lang, "one_entry") else count(0))
                AppHorizontalDivider()
                StorageRow(Icons.Rounded.FitnessCenter, tr(lang, "storage_schedule"), count(scheduleCount))
                AppHorizontalDivider()
                StorageRow(Icons.Rounded.Notifications, tr(lang, "storage_sessions"), count(sessions.size))
                AppHorizontalDivider()
                StorageRow(Icons.Rounded.WaterDrop, tr(lang, "storage_water"), count(waterEntries.size))
                AppHorizontalDivider()
                StorageRow(Icons.Rounded.Restaurant, tr(lang, "storage_meals"), count(mealCompletions.size))
                AppHorizontalDivider()
                StorageRow(Icons.Rounded.SelfImprovement, tr(lang, "storage_measure"), count(measurements.size))
                AppHorizontalDivider()
                StorageRow(Icons.Rounded.Info, tr(lang, "storage_media"), tr(lang, "storage_media_value"))
            }
            Spacer(Modifier.height(14.dp))
            CardSurface(Modifier.fillMaxWidth(), color = v.surfaceAlt, borderColor = v.border, padding = PaddingValues(16.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = v.primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(tr(lang, "storage_note"), style = MaterialTheme.typography.bodyMedium, color = v.textSecondary)
                }
            }
            Spacer(Modifier.height(22.dp))
            SectionTitle(tr(lang, "storage_reset"))
            CardSurface(Modifier.fillMaxWidth(), borderColor = v.error.copy(alpha = 0.28f), padding = PaddingValues(16.dp)) {
                Text(tr(lang, "storage_reset_sub"), style = MaterialTheme.typography.bodyMedium, color = v.textSecondary)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { showReset = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp), shape = buttonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = v.error.copy(alpha = 0.11f), contentColor = v.error),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr(lang, "storage_reset"), style = MaterialTheme.typography.labelLarge)
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
    if (showReset) {
        ConfirmDialog(
            title = tr(lang, "storage_reset_title"), body = tr(lang, "storage_reset_body"),
            confirmText = tr(lang, "storage_reset_confirm"), dismissText = tr(lang, "cancel"),
            onConfirm = { showReset = false; onReset() }, onDismiss = { showReset = false }, danger = true,
        )
    }
}

// ---------------------------------------------------------------------------
// About + developer credit
// ---------------------------------------------------------------------------

@Composable
private fun AboutSection(icon: ImageVector, title: String, body: String) {
    val v = LocalVColors.current
    CardSurface(Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon, v.primary, v.primaryContainer, size = 38.dp, iconSize = 19.dp)
            Spacer(Modifier.width(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = v.textPrimary)
        }
        Spacer(Modifier.height(10.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = v.textSecondary)
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val v = LocalVColors.current
    val lang = LocalLanguage.current
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().background(v.background).statusBarsPadding().navigationBarsPadding()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            TopBar(title = tr(lang, "about_title"), onBack = onBack)
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Image(painterResource(R.drawable.logo_mark), contentDescription = "VFITRA", modifier = Modifier.size(92.dp).clip(RoundedCornerShape(26.dp)))
                Spacer(Modifier.height(12.dp))
                Text("VFITRA", style = MaterialTheme.typography.headlineLarge.copy(letterSpacing = 5.sp, fontWeight = FontWeight.ExtraBold), color = v.textPrimary)
                Spacer(Modifier.height(2.dp))
                Text(trf(lang, "about_version", BuildConfig.VERSION_NAME), style = MaterialTheme.typography.labelMedium, color = v.textSecondary)
                Spacer(Modifier.height(14.dp))
                Text(tr(lang, "about_body"), style = MaterialTheme.typography.bodyLarge, color = v.textSecondary, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(24.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AboutSection(Icons.Rounded.SelfImprovement, tr(lang, "about_safety_title"), tr(lang, "about_safety_body"))
                AboutSection(Icons.Rounded.Lock, tr(lang, "about_privacy_title"), tr(lang, "about_privacy_body"))
                AboutSection(Icons.Rounded.Restaurant, tr(lang, "about_food_title"), tr(lang, "about_food_body"))
            }
            Spacer(Modifier.height(24.dp))
            SectionTitle(tr(lang, "about_dev_title"))
            DeveloperCard(lang = lang, onInstagram = { openInstagram(context, tr(lang, "insta_open_failed")) })
            Spacer(Modifier.height(18.dp))
            Text(tr(lang, "about_copyright"), style = MaterialTheme.typography.bodySmall, color = v.textSecondary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Text("VFITRA · " + tr(lang, "privacy_short"), style = MaterialTheme.typography.labelSmall, color = v.textSecondary.copy(alpha = 0.8f), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(30.dp))
        }
    }
}
