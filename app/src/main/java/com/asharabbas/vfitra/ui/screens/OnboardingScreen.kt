package com.asharabbas.vfitra.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asharabbas.vfitra.R
import com.asharabbas.vfitra.data.Experience
import com.asharabbas.vfitra.data.Gender
import com.asharabbas.vfitra.data.Goal
import com.asharabbas.vfitra.data.Language
import com.asharabbas.vfitra.data.UserProfile
import com.asharabbas.vfitra.data.formatMl
import com.asharabbas.vfitra.ui.components.BodyFields
import com.asharabbas.vfitra.ui.components.DaysEditor
import com.asharabbas.vfitra.ui.components.DobPickerField
import com.asharabbas.vfitra.ui.components.ExperienceCards
import com.asharabbas.vfitra.ui.components.FieldLabel
import com.asharabbas.vfitra.ui.components.FoodEditor
import com.asharabbas.vfitra.ui.components.GenderPicker
import com.asharabbas.vfitra.ui.components.GoalCards
import com.asharabbas.vfitra.ui.components.LanguagePicker
import com.asharabbas.vfitra.ui.components.LimitationsEditor
import com.asharabbas.vfitra.ui.components.MinutesSelector
import com.asharabbas.vfitra.ui.components.PrimaryButton
import com.asharabbas.vfitra.ui.components.SecondaryButton
import com.asharabbas.vfitra.ui.components.SoftIconButton
import com.asharabbas.vfitra.ui.components.TimeField
import com.asharabbas.vfitra.ui.components.WaterGoalFields
import com.asharabbas.vfitra.ui.components.isUrdu
import com.asharabbas.vfitra.ui.goalKey
import com.asharabbas.vfitra.ui.theme.LocalLanguage
import com.asharabbas.vfitra.ui.theme.LocalVColors
import com.asharabbas.vfitra.ui.tr
import com.asharabbas.vfitra.ui.trf
import java.time.LocalDate
import java.time.Period

private val stepKeys = listOf("ob_about_you", "ob_your_body", "ob_exp_goal", "ob_schedule", "ob_health_food", "ob_lang_water")

@Composable
fun OnboardingScreen(onComplete: (UserProfile) -> Unit) {
    val v = LocalVColors.current
    var step by rememberSaveable { mutableIntStateOf(0) } // 0 = welcome, 1..6 = questions
    var lang by rememberSaveable { mutableStateOf(Language.EN) }
    var gender by rememberSaveable { mutableStateOf(Gender.MALE) }
    var dob by rememberSaveable { mutableStateOf<Long?>(null) }
    var heightText by rememberSaveable { mutableStateOf("") }
    var weightText by rememberSaveable { mutableStateOf("") }
    var experience by rememberSaveable { mutableStateOf(Experience.BEGINNER) }
    var goal by rememberSaveable { mutableStateOf(Goal.OVERALL) }
    var daysPerWeek by rememberSaveable { mutableIntStateOf(3) }
    var selectedDays by rememberSaveable { mutableStateOf(setOf(1, 3, 5)) }
    var minutes by rememberSaveable { mutableIntStateOf(20) }
    var startTime by rememberSaveable { mutableIntStateOf(7 * 60) }
    var limitations by rememberSaveable { mutableStateOf(setOf<String>()) }
    var limitationsNote by rememberSaveable { mutableStateOf("") }
    var foodPrefs by rememberSaveable { mutableStateOf(setOf<String>()) }
    var allergies by rememberSaveable { mutableStateOf(setOf<String>()) }
    var otherAllergies by rememberSaveable { mutableStateOf("") }
    var waterGoalText by rememberSaveable { mutableStateOf("2000") }
    var glassMl by rememberSaveable { mutableIntStateOf(200) }
    var error by remember { mutableStateOf<String?>(null) }
    val scroll = rememberScrollState()
    LaunchedEffect(step) { scroll.scrollTo(0); error = null }

    fun toggle(set: Set<String>, id: String): Set<String> = if (id in set) set - id else set + id

    fun setDayCount(n: Int) {
        daysPerWeek = n
        val cur = selectedDays.toMutableSet()
        if (cur.size > n) {
            selectedDays = cur.sorted().take(n).toSet()
        } else {
            for (d in listOf(1, 3, 5, 2, 4, 6, 7)) {
                if (cur.size >= n) break
                cur.add(d)
            }
            selectedDays = cur
        }
    }

    fun validateAndNext() {
        error = null
        when (step) {
            1 -> {
                val d = dob
                if (d == null) { error = tr(lang, "err_dob"); return }
                val age = Period.between(LocalDate.ofEpochDay(d), LocalDate.now()).years
                if (age < 10 || age > 90) { error = tr(lang, "ob_error_profile"); return }
            }
            2 -> {
                val h = heightText.toIntOrNull()
                val w = weightText.toFloatOrNull()
                if (h == null || h !in 120..220) { error = tr(lang, "err_height"); return }
                if (w == null || w !in 30f..250f) { error = tr(lang, "err_weight"); return }
            }
            4 -> {
                if (selectedDays.size != daysPerWeek) { error = trf(lang, "ob_error_days", daysPerWeek); return }
            }
            6 -> {
                val g = waterGoalText.toIntOrNull()
                if (g == null || g !in 500..6000) { error = tr(lang, "err_water"); return }
                val d = dob ?: run { error = tr(lang, "err_dob"); return }
                val h = heightText.toIntOrNull() ?: run { error = tr(lang, "err_height"); return }
                val w = weightText.toFloatOrNull() ?: run { error = tr(lang, "err_weight"); return }
                onComplete(
                    UserProfile(
                        gender = gender, dobEpochDay = d, heightCm = h, weightKg = w, experience = experience,
                        goal = goal, daysPerWeek = daysPerWeek, preferredDays = selectedDays.sorted().toSet(),
                        dailyMinutes = minutes, startTimeMinutes = startTime, limitations = limitations,
                        limitationsNote = limitationsNote.trim(), foodPreferences = foodPrefs, allergies = allergies,
                        otherAllergies = otherAllergies.trim(), language = lang, waterGoalMl = g, waterGlassMl = glassMl,
                    )
                )
                return
            }
        }
        step += 1
    }

    Box(Modifier.fillMaxSize().background(v.background)) {
        if (step == 0) {
            WelcomeStep(onStart = { step = 1 })
        } else {
            Column(
                Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding().padding(horizontal = 20.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    SoftIconButton(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = tr(lang, "back"), onClick = {
                        if (step > 1) step -= 1 else step = 0
                    })
                    Spacer(Modifier.size(12.dp))
                    Text(trf(lang, "ob_step", step, 6), style = MaterialTheme.typography.labelMedium, color = v.textSecondary, modifier = Modifier.weight(1f))
                    LanguageToggle(lang) { lang = it }
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    repeat(6) { i ->
                        Box(
                            Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(4.dp))
                                .background(if (i < step) v.primary else v.surfaceAlt)
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                AnimatedContent(targetState = step, transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(120)) }, label = "onboarding_step") { current ->
                    Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(scroll)) {
                        Text(tr(lang, stepKeys[current - 1]), style = MaterialTheme.typography.headlineMedium, color = v.textPrimary)
                        Spacer(Modifier.height(16.dp))
                        when (current) {
                            1 -> {
                                FieldLabel(tr(lang, "gender"))
                                GenderPicker(gender, { gender = it })
                                Spacer(Modifier.height(18.dp))
                                FieldLabel(tr(lang, "dob"))
                                DobPickerField(dob, { dob = it }, lang)
                                val d = dob
                                if (d != null) {
                                    val age = Period.between(LocalDate.ofEpochDay(d), LocalDate.now()).years
                                    Spacer(Modifier.height(12.dp))
                                    Row(
                                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(v.primaryContainer.copy(alpha = 0.65f)).padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(trf(lang, "age_calc", age), style = MaterialTheme.typography.titleMedium, color = v.onPrimaryContainer)
                                    }
                                    if (age < 18) {
                                        Spacer(Modifier.height(10.dp))
                                        Text(tr(lang, "age_minor_note"), style = MaterialTheme.typography.bodySmall, color = v.textSecondary)
                                    }
                                }
                            }
                            2 -> {
                                BodyFields(heightText, weightText, { heightText = it }, { weightText = it }, lang)
                                Spacer(Modifier.height(16.dp))
                                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(v.surfaceAlt).padding(14.dp)) {
                                    Text(tr(lang, "privacy_short") + " — " + tr(lang, "privacy_short").let { if (lang == Language.UR) "یہ تفصیل صرف اسی فون پر رہتی ہے۔" else "these details stay only on this phone." }, style = MaterialTheme.typography.bodySmall, color = v.textSecondary)
                                }
                            }
                            3 -> {
                                FieldLabel(tr(lang, "experience"))
                                ExperienceCards(experience, { experience = it }, lang)
                                Spacer(Modifier.height(20.dp))
                                FieldLabel(tr(lang, "goal"))
                                GoalCards(goal, { goal = it }, lang)
                            }
                            4 -> {
                                DaysEditor(daysPerWeek, selectedDays, { setDayCount(it) }, { selectedDays = it }, lang)
                                Spacer(Modifier.height(20.dp))
                                MinutesSelector(minutes, { minutes = it }, lang)
                                Spacer(Modifier.height(12.dp))
                                TimeField(tr(lang, "start_time"), startTime, { startTime = it }, lang)
                            }
                            5 -> {
                                LimitationsEditor(
                                    limitations, { limitations = toggle(limitations, it) },
                                    limitationsNote, { limitationsNote = it }, lang,
                                )
                                Spacer(Modifier.height(22.dp))
                                FoodEditor(
                                    foodPrefs, { foodPrefs = toggle(foodPrefs, it) },
                                    allergies, { allergies = toggle(allergies, it) },
                                    otherAllergies, { otherAllergies = it }, lang,
                                )
                            }
                            6 -> {
                                FieldLabel(tr(lang, "language"))
                                LanguagePicker(lang, { lang = it })
                                Spacer(Modifier.height(20.dp))
                                WaterGoalFields(waterGoalText, glassMl, { waterGoalText = it }, { glassMl = it }, lang)
                                Spacer(Modifier.height(16.dp))
                                Column(
                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(v.surfaceAlt).padding(16.dp)
                                ) {
                                    Text(tr(lang, "privacy_short"), style = MaterialTheme.typography.labelMedium, color = v.primary)
                                    Spacer(Modifier.height(6.dp))
                                    dob?.let { d ->
                                        val age = Period.between(LocalDate.ofEpochDay(d), LocalDate.now()).years
                                        val genderLabel = tr(lang, if (gender == Gender.MALE) "male" else "female")
                                        Text(
                                            trf(lang, "age_calc", age) + " · " + genderLabel,
                                            style = MaterialTheme.typography.bodyMedium, color = v.textPrimary,
                                        )
                                    }
                                    Text(
                                        trf(lang, "ob_summary", tr(lang, goalKey(goal)), daysPerWeek, minutes),
                                        style = MaterialTheme.typography.bodyMedium, color = v.textPrimary,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(trf(lang, "water_goal_value", formatMl(waterGoalText.toIntOrNull() ?: 0)), style = MaterialTheme.typography.bodySmall, color = v.textSecondary)
                                }
                                Spacer(Modifier.height(8.dp))
                            }
                        }
                        Spacer(Modifier.height(22.dp))
                    }
                }
                if (error != null) {
                    Text(
                        error!!, style = MaterialTheme.typography.bodyMedium, color = v.error,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), textAlign = TextAlign.Center,
                    )
                }
                Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (step > 1) {
                        SecondaryButton(tr(lang, "back"), { step -= 1 }, Modifier.weight(0.42f))
                    }
                    PrimaryButton(
                        text = if (step == 6) tr(lang, "ob_finish") else tr(lang, "continue"),
                        onClick = { validateAndNext() }, modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeStep(onStart: () -> Unit) {
    val v = LocalVColors.current
    val lang = LocalLanguage.current
    Column(
        Modifier.fillMaxSize().background(v.background).statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(34.dp))
        Image(
            painter = painterResource(R.drawable.logo_mark), contentDescription = "VFITRA logo",
            modifier = Modifier.size(108.dp).clip(RoundedCornerShape(28.dp)),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "VFITRA",
            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 8.sp),
            color = v.textPrimary,
        )
        Spacer(Modifier.height(4.dp))
        Text(tr(lang, "tagline"), style = MaterialTheme.typography.titleMedium, color = v.textSecondary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(30.dp))
        Text(tr(lang, "ob_welcome_title"), style = MaterialTheme.typography.headlineLarge, color = v.textPrimary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text(tr(lang, "ob_welcome_body"), style = MaterialTheme.typography.bodyLarge, color = v.textSecondary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(v.surface).border(1.dp, v.border, RoundedCornerShape(20.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            WelcomeFeature(Icons.Rounded.FitnessCenter, tr(lang, "equipment_free"))
            WelcomeFeature(Icons.Rounded.Restaurant, tr(lang, "meals_screen_sub"))
            WelcomeFeature(Icons.Rounded.CloudOff, tr(lang, "privacy_short") + " · " + (if (lang == Language.UR) "کوئی اکاؤنٹ نہیں" else "no account"))
        }
        Spacer(Modifier.height(26.dp))
        PrimaryButton(tr(lang, "ob_start"), onStart, Modifier.fillMaxWidth(), icon = Icons.Rounded.FitnessCenter)
        Spacer(Modifier.height(22.dp))
        Text("DEVELOPED BY ASHAR ABBAS", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.8.sp), color = v.textSecondary.copy(alpha = 0.75f), textAlign = TextAlign.Center)
        Spacer(Modifier.height(22.dp))
    }
}

@Composable
private fun WelcomeFeature(icon: ImageVector, text: String) {
    val v = LocalVColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(v.primaryContainer), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = v.onPrimaryContainer, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = v.textPrimary, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun LanguageToggle(lang: Language, onChange: (Language) -> Unit) {
    val v = LocalVColors.current
    Row(Modifier.clip(RoundedCornerShape(20.dp)).background(v.surfaceAlt).padding(3.dp)) {
        listOf(Language.EN to "EN", Language.UR to "اردو").forEach { (l, label) ->
            val sel = l == lang
            Box(
                Modifier.clip(RoundedCornerShape(16.dp)).background(if (sel) v.surface else Color.Transparent)
                    .clickable { onChange(l) }.padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = if (sel) v.textPrimary else v.textSecondary)
            }
        }
    }
}
