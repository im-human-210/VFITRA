package com.asharabbas.vfitra.ui.screens

import android.app.Application
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.asharabbas.vfitra.data.ExerciseLibrary
import com.asharabbas.vfitra.data.Language
import com.asharabbas.vfitra.data.WorkoutDay
import com.asharabbas.vfitra.ui.PlayerPhase
import com.asharabbas.vfitra.ui.PlayerViewModel
import com.asharabbas.vfitra.ui.components.CardSurface
import com.asharabbas.vfitra.ui.components.ConfirmDialog
import com.asharabbas.vfitra.ui.components.ExerciseArtwork
import com.asharabbas.vfitra.ui.components.PrimaryButton
import com.asharabbas.vfitra.ui.components.SecondaryButton
import com.asharabbas.vfitra.ui.components.SmallTag
import com.asharabbas.vfitra.ui.components.SoftIconButton
import com.asharabbas.vfitra.ui.components.StatTile
import com.asharabbas.vfitra.ui.theme.LocalVColors
import com.asharabbas.vfitra.ui.tr
import com.asharabbas.vfitra.ui.trf

private fun clock(sec: Int): String {
    val s = sec.coerceAtLeast(0)
    return "%d:%02d".format(s / 60, s % 60)
}

@Composable
fun PlayerScreen(
    workout: WorkoutDay,
    language: Language,
    onExit: () -> Unit,
    onSave: (elapsedSeconds: Int, exercisesCompleted: Int, totalExercises: Int, completedSets: Int, totalReps: Int) -> Unit,
) {
    val v = LocalVColors.current
    val app = LocalContext.current.applicationContext as Application
    val vm: PlayerViewModel = viewModel(factory = viewModelFactory { initializer { PlayerViewModel(app) } })
    val state by vm.state.collectAsStateWithLifecycle()
    var showExit by remember { mutableStateOf(false) }
    LaunchedEffect(workout.dayOfWeek) { vm.start(workout, language) }

    val items = workout.exercises
    val totalSetsPlanned = items.sumOf { it.sets }
    val s = state
    val rx = items.getOrNull(s.exerciseIndex)
    val ex = rx?.let { ExerciseLibrary.get(it.exerciseId) }

    BackHandler {
        if (s.phase == PlayerPhase.DONE) {
            onSave(s.totalElapsedSec, s.exercisesCompleted, items.size, s.completedSets, s.completedReps)
            onExit()
        } else {
            showExit = true
        }
    }

    if (s.phase == PlayerPhase.DONE) {
        CompletionContent(
            workout = workout, language = language,
            elapsedSec = s.totalElapsedSec, exercisesCompleted = s.exercisesCompleted,
            totalExercises = items.size, completedSets = s.completedSets, totalReps = s.completedReps,
            onSave = {
                onSave(s.totalElapsedSec, s.exercisesCompleted, items.size, s.completedSets, s.completedReps)
                onExit()
            },
            onDiscard = onExit,
        )
    } else if (rx != null && ex != null) {
        Column(
            Modifier.fillMaxSize().background(v.background).statusBarsPadding().navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            // Top controls
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                SoftIconButton(Icons.Rounded.Close, contentDescription = tr(language, "player_exit"), onClick = { showExit = true })
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (language == Language.UR) workout.titleUr else workout.titleEn, style = MaterialTheme.typography.titleMedium, color = v.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(trf(language, "player_of", s.exerciseIndex + 1, items.size), style = MaterialTheme.typography.labelSmall, color = v.textSecondary)
                }
                SoftIconButton(
                    if (s.voiceEnabled) Icons.Rounded.RecordVoiceOver else Icons.Rounded.RecordVoiceOver,
                    contentDescription = tr(language, if (s.voiceEnabled) "player_voice_off" else "player_voice_on"),
                    onClick = { vm.toggleVoice() }, tint = if (s.voiceEnabled) v.primary else v.textSecondary, background = if (s.voiceEnabled) v.primaryContainer else v.surfaceAlt,
                )
                Spacer(Modifier.width(8.dp))
                SoftIconButton(
                    if (s.soundEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                    contentDescription = tr(language, if (s.soundEnabled) "player_sound_off" else "player_sound_on"),
                    onClick = { vm.toggleSound() }, tint = if (s.soundEnabled) v.primary else v.textSecondary, background = if (s.soundEnabled) v.primaryContainer else v.surfaceAlt,
                )
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = if (totalSetsPlanned == 0) 0f else (s.completedSets.toFloat() / totalSetsPlanned).coerceIn(0f, 1f),
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                color = v.primary, trackColor = v.surfaceAlt,
            )

            // Demonstration illustration
            ExerciseArtwork(ex.art, Modifier.fillMaxWidth().weight(1f).padding(top = 14.dp, bottom = 12.dp), animate = true)

            // Exercise info
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                SmallTag(
                    when (s.phase) {
                        PlayerPhase.PREP -> tr(language, "player_prep")
                        PlayerPhase.ACTIVE -> tr(language, "player_set").replace("%d", (s.setIndex + 1).toString()).replace("%d", rx.sets.toString())
                        else -> tr(language, "player_rest")
                    },
                    if (s.phase == PlayerPhase.REST) v.waterContainer else v.primaryContainer,
                    if (s.phase == PlayerPhase.REST) v.onWaterContainer else v.onPrimaryContainer,
                )
                if (s.isPaused) {
                    Spacer(Modifier.width(8.dp))
                    SmallTag(tr(language, "player_pause"), v.surfaceAlt, v.warm)
                }
                Spacer(Modifier.weight(1f))
                Text(
                    if (s.phase == PlayerPhase.ACTIVE) trf(language, "player_set", s.setIndex + 1, rx.sets) else ex.repsText.get(language),
                    style = MaterialTheme.typography.labelMedium, color = v.textSecondary,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(ex.name.get(language), style = MaterialTheme.typography.headlineSmall, color = v.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)

            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val bigTime = when (s.phase) {
                    PlayerPhase.PREP -> s.remainingSec.toString()
                    PlayerPhase.REST -> clock(s.remainingSec)
                    PlayerPhase.ACTIVE -> if (rx.seconds != null) clock(s.remainingSec) else clock(s.elapsedSec)
                    else -> "0:00"
                }
                Text(bigTime, style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold), color = if (s.phase == PlayerPhase.REST) v.water else v.textPrimary)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    val detail = when (s.phase) {
                        PlayerPhase.PREP -> tr(language, "player_prep_sub")
                        PlayerPhase.REST -> {
                            val nextName = if (s.setIndex + 1 < rx.sets) ex.name.get(language)
                            else items.getOrNull(s.exerciseIndex + 1)?.let { ExerciseLibrary.get(it.exerciseId).name.get(language) } ?: ""
                            trf(language, "player_rest_sub", nextName)
                        }
                        PlayerPhase.ACTIVE -> if (rx.seconds != null) ex.repsText.get(language) else trf(language, "player_rep_target", rx.reps ?: 0)
                        else -> ""
                    }
                    Text(
                        when (s.phase) {
                            PlayerPhase.PREP -> tr(language, "player_prep")
                            PlayerPhase.REST -> tr(language, "player_rest")
                            PlayerPhase.ACTIVE -> if (rx.seconds != null) tr(language, "player_time_left") else tr(language, "player_elapsed")
                            else -> ""
                        },
                        style = MaterialTheme.typography.labelMedium, color = v.textSecondary,
                    )
                    Text(detail, style = MaterialTheme.typography.bodyMedium, color = v.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                if (s.phase == PlayerPhase.ACTIVE && rx.reps != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${rx.reps}", style = MaterialTheme.typography.headlineSmall, color = v.primary)
                        Text(tr(language, "player_summary_reps"), style = MaterialTheme.typography.labelSmall, color = v.textSecondary)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            // Contextual action area (stable height so the layout does not jump)
            Box(Modifier.fillMaxWidth().heightIn(min = 54.dp), contentAlignment = Alignment.Center) {
                when {
                    s.phase == PlayerPhase.ACTIVE && rx.reps != null -> PrimaryButton(
                        text = tr(language, "player_complete_set"), onClick = { vm.completeSet() },
                        modifier = Modifier.fillMaxWidth(), enabled = !s.isPaused, icon = Icons.Rounded.Check,
                    )
                    s.phase == PlayerPhase.REST -> PrimaryButton(
                        text = tr(language, "player_next"), onClick = { vm.skipRest() },
                        modifier = Modifier.fillMaxWidth(), icon = Icons.Rounded.SkipNext,
                    )
                    s.phase == PlayerPhase.ACTIVE && rx.seconds != null -> Text(
                        if (s.isPaused) tr(language, "player_resume") else tr(language, "player_do_reps"),
                        style = MaterialTheme.typography.bodyMedium, color = v.textSecondary, textAlign = TextAlign.Center,
                    )
                    s.isPaused -> Text(tr(language, "player_pause"), style = MaterialTheme.typography.titleMedium, color = v.warm, textAlign = TextAlign.Center)
                    else -> Text(tr(language, "player_prep_sub"), style = MaterialTheme.typography.bodySmall, color = v.textSecondary, textAlign = TextAlign.Center)
                }
            }
            Spacer(Modifier.height(10.dp))

            // Transport controls
            Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                TransportControl(Icons.Rounded.SkipPrevious, tr(language, "player_prev"), { vm.previousExercise() })
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        onClick = { vm.togglePause() }, shape = CircleShape, color = v.primary, contentColor = v.onPrimary,
                        modifier = Modifier.size(64.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(if (s.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause, contentDescription = tr(language, if (s.isPaused) "player_resume" else "player_pause"), modifier = Modifier.size(30.dp))
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(tr(language, if (s.isPaused) "player_resume" else "player_pause"), style = MaterialTheme.typography.labelSmall, color = v.textSecondary)
                }
                TransportControl(Icons.Rounded.SkipNext, tr(language, "player_skip"), { vm.skipExercise() })
            }
        }
    }

    if (showExit) {
        ConfirmDialog(
            title = tr(language, "player_exit_title"), body = tr(language, "player_exit_body"),
            confirmText = tr(language, "player_exit_end"), dismissText = tr(language, "player_exit_stay"),
            onConfirm = { showExit = false; onExit() }, onDismiss = { showExit = false }, danger = true,
        )
    }
}

@Composable
private fun TransportControl(icon: ImageVector, label: String, onClick: () -> Unit) {
    val v = LocalVColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        SoftIconButton(icon, contentDescription = label, onClick = onClick, size = 50.dp, iconSize = 23.dp)
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = v.textSecondary)
    }
}

@Composable
private fun CompletionContent(
    workout: WorkoutDay,
    language: Language,
    elapsedSec: Int,
    exercisesCompleted: Int,
    totalExercises: Int,
    completedSets: Int,
    totalReps: Int,
    onSave: () -> Unit,
    onDiscard: () -> Unit,
) {
    val v = LocalVColors.current
    Column(
        Modifier.fillMaxSize().background(v.background).statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(40.dp))
        Box(Modifier.size(92.dp).clip(CircleShape).background(v.primaryContainer), contentAlignment = Alignment.Center) {
            Box(Modifier.size(66.dp).clip(CircleShape).background(v.primary), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = v.onPrimary, modifier = Modifier.size(36.dp))
            }
        }
        Spacer(Modifier.height(22.dp))
        Text(tr(language, "player_finish_title"), style = MaterialTheme.typography.headlineLarge, color = v.textPrimary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(tr(language, "player_finish_sub"), style = MaterialTheme.typography.bodyLarge, color = v.textSecondary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(18.dp))
        SmallTag(
            (if (language == Language.UR) workout.titleUr else workout.titleEn) + " · " + clock(elapsedSec),
            v.primaryContainer, v.onPrimaryContainer,
        )
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(clock(elapsedSec), tr(language, "player_summary_time"), Modifier.weight(1f))
            StatTile("$exercisesCompleted / $totalExercises", tr(language, "player_summary_exercises"), Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile("$completedSets", tr(language, "player_summary_sets"), Modifier.weight(1f))
            StatTile("$totalReps", tr(language, "player_summary_reps"), Modifier.weight(1f))
        }
        Spacer(Modifier.height(26.dp))
        CardSurface(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(16.dp), color = v.surfaceAlt, borderColor = v.border) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = v.primary, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(10.dp))
                Text(tr(language, "completed_today_sub"), style = MaterialTheme.typography.bodyMedium, color = v.textSecondary)
            }
        }
        Spacer(Modifier.height(22.dp))
        PrimaryButton(tr(language, "player_save"), onSave, Modifier.fillMaxWidth(), icon = Icons.Rounded.Check)
        Spacer(Modifier.height(8.dp))
        SecondaryButton(tr(language, "player_exit_end"), onDiscard, Modifier.fillMaxWidth())
        Spacer(Modifier.height(28.dp))
    }
}
