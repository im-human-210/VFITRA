package com.asharabbas.vfitra.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.asharabbas.vfitra.R
import com.asharabbas.vfitra.data.ExerciseLibrary
import com.asharabbas.vfitra.data.Language
import com.asharabbas.vfitra.data.ThemeMode
import com.asharabbas.vfitra.data.UserProfile
import com.asharabbas.vfitra.ui.components.AppHorizontalDivider
import com.asharabbas.vfitra.ui.screens.AboutScreen
import com.asharabbas.vfitra.ui.screens.ExerciseDetailScreen
import com.asharabbas.vfitra.ui.screens.HomeScreen
import com.asharabbas.vfitra.ui.screens.MealsScreen
import com.asharabbas.vfitra.ui.screens.OnboardingScreen
import com.asharabbas.vfitra.ui.screens.PlayerScreen
import com.asharabbas.vfitra.ui.screens.ProfileEditScreen
import com.asharabbas.vfitra.ui.screens.ProgressScreen
import com.asharabbas.vfitra.ui.screens.ReminderSettingsScreen
import com.asharabbas.vfitra.ui.screens.SettingsScreen
import com.asharabbas.vfitra.ui.screens.StorageScreen
import com.asharabbas.vfitra.ui.screens.WorkoutsScreen
import com.asharabbas.vfitra.ui.theme.LocalLanguage
import com.asharabbas.vfitra.ui.theme.LocalVColors
import com.asharabbas.vfitra.ui.theme.VFitraTheme
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun VFitraRoot(vm: AppViewModel) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val ready by vm.ready.collectAsStateWithLifecycle()
    val language = profile?.language ?: Language.EN

    VFitraTheme(themeMode = settings.theme, language = language) {
        val nav = rememberNavController()
        val snackbar = remember { SnackbarHostState() }
        val v = LocalVColors.current
        LaunchedEffect(Unit) {
            vm.messages.collect { msg -> snackbar.showSnackbar(msg) }
        }
        Box(Modifier.fillMaxSize().background(v.background)) {
            NavHost(
                navController = nav, startDestination = "splash",
                enterTransition = { fadeIn(tween(220)) }, exitTransition = { fadeOut(tween(150)) },
                popEnterTransition = { fadeIn(tween(220)) }, popExitTransition = { fadeOut(tween(150)) },
            ) {
                composable("splash") {
                    SplashScreen(
                        ready = ready,
                        destination = { vm.startDestination.value ?: if (vm.profile.value != null) "main" else "onboarding" },
                        onFinished = { dest ->
                            nav.navigate(dest) { popUpTo("splash") { inclusive = true } }
                        },
                    )
                }
                composable("onboarding") {
                    OnboardingScreen(onComplete = { newProfile ->
                        vm.completeOnboarding(newProfile)
                        nav.navigate("main") { popUpTo("onboarding") { inclusive = true } }
                    })
                }
                composable("main") { MainShell(vm, nav) }
                composable(
                    "player/{day}",
                    arguments = listOf(navArgument("day") { type = NavType.IntType }),
                ) { entry ->
                    val day = entry.arguments?.getInt("day") ?: LocalDate.now().dayOfWeek.value
                    val schedule by vm.schedule.collectAsStateWithLifecycle()
                    val workout = schedule.firstOrNull { it.dayOfWeek == day && !it.isRest }
                    if (workout == null) {
                        LaunchedEffect(day) { nav.popBackStack() }
                    } else {
                        PlayerScreen(
                            workout = workout, language = language,
                            onExit = { nav.popBackStack() },
                            onSave = { elapsed, exercisesDone, totalExercises, sets, reps ->
                                vm.saveSession(workout, elapsed, exercisesDone, totalExercises, sets, reps)
                            },
                        )
                    }
                }
                composable(
                    "exercise/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id") ?: ""
                    ExerciseDetailScreen(ExerciseLibrary.get(id), onBack = { nav.popBackStack() })
                }
                composable("profile_edit") {
                    profile?.let { p ->
                        ProfileEditScreen(
                            profile = p, onBack = { nav.popBackStack() },
                            onSave = { updated ->
                                vm.updateProfile(updated, regenerate = true)
                                nav.popBackStack()
                            },
                        )
                    }
                }
                composable("reminders") {
                    val currentSettings by vm.settings.collectAsStateWithLifecycle()
                    ReminderSettingsScreen(
                        reminders = currentSettings.reminders, onBack = { nav.popBackStack() },
                        onUpdate = { vm.updateReminders(it) },
                    )
                }
                composable("storage") {
                    val sessions by vm.sessions.collectAsStateWithLifecycle()
                    val water by vm.waterEntries.collectAsStateWithLifecycle()
                    val meals by vm.mealCompletions.collectAsStateWithLifecycle()
                    val measurements by vm.measurements.collectAsStateWithLifecycle()
                    val schedule by vm.schedule.collectAsStateWithLifecycle()
                    StorageScreen(
                        profileExists = vm.profile.value != null, scheduleCount = schedule.size,
                        sessions = sessions, waterEntries = water, mealCompletions = meals, measurements = measurements,
                        onBack = { nav.popBackStack() },
                        onReset = {
                            vm.resetAll {
                                nav.navigate("onboarding") { popUpTo("main") { inclusive = true }; launchSingleTop = true }
                            }
                        },
                    )
                }
                composable("about") { AboutScreen(onBack = { nav.popBackStack() }) }
            }
            SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 84.dp, start = 16.dp, end = 16.dp))
        }
    }
}

@Composable
private fun SplashScreen(ready: Boolean, destination: () -> String, onFinished: (String) -> Unit) {
    val v = LocalVColors.current
    val lang = LocalLanguage.current
    val scale = remember { Animatable(0.84f) }
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch {
            alpha.animateTo(1f, animationSpec = tween(650))
        }
        scale.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    LaunchedEffect(ready) {
        if (ready) {
            kotlinx.coroutines.delay(1100)
            onFinished(destination())
        }
    }
    Box(Modifier.fillMaxSize().background(v.background).systemBarsPadding()) {
        Column(
            Modifier.align(Alignment.Center).padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.logo_mark), contentDescription = "VFITRA logo",
                modifier = Modifier.size(132.dp).graphicsLayer {
                    scaleX = scale.value; scaleY = scale.value; this.alpha = alpha.value
                },
            )
            Spacer(Modifier.height(24.dp))
            Text(
                "VFITRA",
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 9.sp),
                color = v.textPrimary,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                tr(lang, "tagline"), style = MaterialTheme.typography.bodyLarge, color = v.textSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(22.dp))
            Box(Modifier.width(42.dp).height(3.dp).clip(RoundedCornerShape(3.dp)).background(v.lime))
        }
        Column(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("DEVELOPED BY", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.6.sp), color = v.textSecondary.copy(alpha = 0.75f))
            Spacer(Modifier.height(3.dp))
            Text("ASHAR ABBAS", style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.8.sp, fontWeight = FontWeight.Bold), color = v.textPrimary.copy(alpha = 0.9f))
        }
    }
}

private data class TabItem(val key: String, val icon: ImageVector)

@Composable
private fun MainShell(vm: AppViewModel, nav: NavHostController) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val schedule by vm.schedule.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val waterEntries by vm.waterEntries.collectAsStateWithLifecycle()
    val mealCompletions by vm.mealCompletions.collectAsStateWithLifecycle()
    val measurements by vm.measurements.collectAsStateWithLifecycle()
    val mealOverrides by vm.mealOverrides.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val v = LocalVColors.current
    val lang = LocalLanguage.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf(
        TabItem("home", Icons.Rounded.Home), TabItem("workouts", Icons.Rounded.FitnessCenter),
        TabItem("meals", Icons.Rounded.Restaurant), TabItem("progress", Icons.Rounded.Insights),
        TabItem("settings", Icons.Rounded.Settings),
    )

    androidx.activity.compose.BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }

    Scaffold(
        containerColor = v.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Column {
                AppHorizontalDivider()
                NavigationBar(containerColor = v.surface, tonalElevation = 0.dp) {
                    tabs.forEachIndexed { index, tab ->
                        val sel = selectedTab == index
                        NavigationBarItem(
                            selected = sel, onClick = { selectedTab = index },
                            icon = { Icon(tab.icon, contentDescription = tr(lang, tab.key), modifier = Modifier.size(23.dp)) },
                            label = {
                                Text(
                                    tr(lang, tab.key), style = MaterialTheme.typography.labelSmall, maxLines = 1,
                                    fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                                )
                            },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = v.onPrimaryContainer, selectedTextColor = v.textPrimary,
                                indicatorColor = v.primaryContainer, unselectedIconColor = v.textSecondary, unselectedTextColor = v.textSecondary,
                            ),
                        )
                    }
                }
            }
        },
    ) { inner ->
        Box(Modifier.fillMaxSize().padding(inner).statusBarsPadding()) {
            val p = profile
            if (p == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = v.primary) }
            } else {
                when (selectedTab) {
                    0 -> HomeScreen(
                        profile = p, schedule = schedule, sessions = sessions, waterEntries = waterEntries,
                        mealCompletions = mealCompletions, mealOverrides = mealOverrides, settings = settings,
                        onStartWorkout = { nav.navigate("player/${it.dayOfWeek}") { launchSingleTop = true } },
                        onAddWater = { vm.addWater(it) }, onUndoWater = { vm.undoWater() },
                        onOpenMeals = { selectedTab = 2 }, onOpenProgress = { selectedTab = 3 },
                        onOpenReminders = { nav.navigate("reminders") }, onOpenWorkouts = { selectedTab = 1 },
                    )
                    1 -> WorkoutsScreen(
                        profile = p, schedule = schedule, sessions = sessions,
                        onStartWorkout = { nav.navigate("player/${it.dayOfWeek}") { launchSingleTop = true } },
                        onReschedule = { from, to -> vm.reschedule(from, to) },
                        onUpdateProfile = { vm.updateProfile(it, regenerate = true) },
                        onOpenExercise = { nav.navigate("exercise/$it") { launchSingleTop = true } },
                    )
                    2 -> MealsScreen(
                        profile = p, mealCompletions = mealCompletions, mealOverrides = mealOverrides,
                        onToggleMeal = { day, slot, mealId, done -> vm.toggleMeal(day, slot, mealId, done) },
                        onSwapMeal = { day, slot, mealId -> vm.swapMeal(day, slot, mealId) },
                    )
                    3 -> ProgressScreen(
                        profile = p, schedule = schedule, sessions = sessions, waterEntries = waterEntries,
                        measurements = measurements,
                        onAddMeasurement = { w, wa, ch, notes -> vm.saveMeasurement(w, wa, ch, notes) },
                        onDeleteMeasurement = { vm.deleteMeasurement(it) },
                    )
                    else -> SettingsScreen(
                        profile = p, settings = settings, scheduleCount = schedule.size, sessionCount = sessions.size,
                        waterCount = waterEntries.size, mealCount = mealCompletions.size, measurementCount = measurements.size,
                        onOpenProfile = { nav.navigate("profile_edit") },
                        onOpenReminders = { nav.navigate("reminders") },
                        onOpenAbout = { nav.navigate("about") }, onOpenStorage = { nav.navigate("storage") },
                        onUpdateTheme = { vm.updateTheme(it) },
                        onUpdateLanguage = { prof, l -> vm.updateLanguage(prof, l) },
                        onUpdateWater = { prof, goal, glass -> vm.updateWaterGoal(prof, goal, glass) },
                        onUpdateProfile = { vm.updateProfile(it, regenerate = true) },
                    )
                }
            }
        }
    }
}
