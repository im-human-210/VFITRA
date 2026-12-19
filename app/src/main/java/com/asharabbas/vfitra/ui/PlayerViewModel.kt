package com.asharabbas.vfitra.ui

import android.app.Application
import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.asharabbas.vfitra.data.ExerciseLibrary
import com.asharabbas.vfitra.data.FitnessRepository
import com.asharabbas.vfitra.data.Language
import com.asharabbas.vfitra.data.WorkoutDay
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.ceil

enum class PlayerPhase { PREP, ACTIVE, REST, DONE }

data class PlayerState(
    val workout: WorkoutDay? = null,
    val exerciseIndex: Int = 0,
    val setIndex: Int = 0,
    val phase: PlayerPhase = PlayerPhase.PREP,
    val isPaused: Boolean = false,
    val remainingSec: Int = 5,
    val elapsedSec: Int = 0,
    val stageTotalSec: Int = 5,
    val totalElapsedSec: Int = 0,
    val completedSets: Int = 0,
    val completedReps: Int = 0,
    val exercisesCompleted: Int = 0,
    val voiceEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
)

/**
 * Workout engine. Phase end times use SystemClock.elapsedRealtime(), so timers stay
 * accurate across recomposition, screen changes and background/foreground switches.
 */
class PlayerViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = MutableStateFlow(PlayerState())
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    private var tickerJob: Job? = null
    private var lang: Language = Language.EN
    private var startedDay: Int = -1
    private var phaseEnd: Long = 0L
    private var activeStart: Long = 0L
    private var runStart: Long = 0L
    private var pausedAccum: Long = 0L
    private var pausedRemainMs: Long = 0L
    private var pausedActiveElapsedMs: Long = 0L
    private val completedKeys = mutableSetOf<String>()
    private val repsByKey = mutableMapOf<String, Int>()
    private var lastCountdownBeep = -1
    private var halfwaySpoken = false

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingSpeech: String? = null
    private var tone: ToneGenerator? = null
    private val prefs by lazy { app.getSharedPreferences(FitnessRepository.NOTIF_STATE_PREFS, Context.MODE_PRIVATE) }

    init {
        runCatching { tone = ToneGenerator(AudioManager.STREAM_MUSIC, 65) }
        tts = TextToSpeech(app) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                applyTtsLanguage()
                tts?.setSpeechRate(0.95f)
                pendingSpeech?.let { text ->
                    pendingSpeech = null
                    speak(text, flush = true)
                }
            }
        }
    }

    private fun applyTtsLanguage() {
        val engine = tts ?: return
        val primary = if (lang == Language.UR) Locale("ur", "PK") else Locale.US
        val res = engine.setLanguage(primary)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale.US)
        }
    }

    private fun now(): Long = SystemClock.elapsedRealtime()

    private fun totalElapsed(): Int {
        val s = _state.value
        val ms = pausedAccum + if (s.isPaused) 0L else (now() - runStart)
        return (ms / 1000L).toInt().coerceAtLeast(0)
    }

    private fun countCompletedExercises(): Int {
        val items = _state.value.workout?.exercises ?: return 0
        return items.indices.count { idx ->
            val sets = items[idx].sets
            (0 until sets).all { s -> completedKeys.contains("$idx:$s") }
        }
    }

    fun start(workout: WorkoutDay, language: Language) {
        if (workout.exercises.isEmpty()) return
        // A configuration change can call start again for the same session; keep it running.
        if (startedDay == workout.dayOfWeek && _state.value.workout != null && _state.value.phase != PlayerPhase.DONE) return
        startedDay = workout.dayOfWeek
        lang = language
        applyTtsLanguage()
        completedKeys.clear()
        repsByKey.clear()
        halfwaySpoken = false
        pausedAccum = 0L
        runStart = now()
        val voice = prefs.getBoolean("player_voice", true)
        val sound = prefs.getBoolean("player_sound", true)
        _state.value = PlayerState(workout = workout, voiceEnabled = voice, soundEnabled = sound)
        startPrep(5)
    }

    private fun startPrep(seconds: Int) {
        val s = _state.value
        val rx = s.workout?.exercises?.getOrNull(s.exerciseIndex) ?: return finishWorkout()
        val ex = ExerciseLibrary.get(rx.exerciseId)
        val now = now()
        phaseEnd = now + seconds * 1000L
        lastCountdownBeep = -1
        _state.value = s.copy(
            phase = PlayerPhase.PREP, isPaused = false, remainingSec = seconds,
            elapsedSec = 0, stageTotalSec = seconds, exercisesCompleted = countCompletedExercises(),
            totalElapsedSec = totalElapsed(),
        )
        if (s.exerciseIndex == 0 && s.setIndex == 0 && completedKeys.isEmpty() && pausedAccum == 0L) {
            speak(trf(lang, "voice_prep", ex.name.get(lang)), flush = true)
        } else {
            speak(trf(lang, "voice_next", ex.name.get(lang)), flush = true)
        }
        ensureTicker()
    }

    private fun ensureRunning() {
        val s = _state.value
        if (s.isPaused) {
            runStart = now()
            _state.value = s.copy(isPaused = false)
        }
    }

    private fun beginActive() {
        val s = _state.value
        val rx = s.workout?.exercises?.getOrNull(s.exerciseIndex) ?: return finishWorkout()
        val ex = ExerciseLibrary.get(rx.exerciseId)
        val now = now()
        lastCountdownBeep = -1
        if (rx.seconds != null) {
            phaseEnd = now + rx.seconds * 1000L
            activeStart = 0L
        } else {
            activeStart = now
            phaseEnd = 0L
        }
        _state.value = s.copy(
            phase = PlayerPhase.ACTIVE, isPaused = false,
            remainingSec = rx.seconds ?: 0, elapsedSec = 0, stageTotalSec = rx.seconds ?: 0,
            exercisesCompleted = countCompletedExercises(), totalElapsedSec = totalElapsed(),
        )
        val instruction = if (s.setIndex == 0) {
            ex.steps.firstOrNull()?.get(lang) ?: ""
        } else {
            ex.repsText.get(lang)
        }
        speak(trf(lang, "voice_start", ex.name.get(lang), s.setIndex + 1, rx.sets, instruction), flush = true)
        beep(short = true)
        vibrate(longArrayOf(0, 35))
        ensureTicker()
    }

    private fun finishSet() {
        val s = _state.value
        if (s.phase != PlayerPhase.ACTIVE) return
        val items = s.workout?.exercises ?: return
        val rx = items.getOrNull(s.exerciseIndex) ?: return
        val key = "${s.exerciseIndex}:${s.setIndex}"
        completedKeys.add(key)
        repsByKey[key] = rx.reps ?: 0

        val totalSets = items.sumOf { it.sets }
        if (totalSets >= 4 && completedKeys.size == totalSets / 2 && !halfwaySpoken) {
            halfwaySpoken = true
            speak(tr(lang, "voice_half"), flush = false)
        }

        val isLastSetOfLastExercise = s.exerciseIndex == items.lastIndex && s.setIndex + 1 >= rx.sets
        if (isLastSetOfLastExercise || completedKeys.size >= totalSets) {
            finishWorkout()
            return
        }

        val ex = ExerciseLibrary.get(rx.exerciseId)
        val nextName = if (s.setIndex + 1 < rx.sets) {
            ex.name.get(lang)
        } else {
            items.getOrNull(s.exerciseIndex + 1)?.let { ExerciseLibrary.get(it.exerciseId).name.get(lang) } ?: ""
        }
        val rest = rx.restSec.coerceAtLeast(10)
        phaseEnd = now() + rest * 1000L
        lastCountdownBeep = -1
        _state.value = s.copy(
            phase = PlayerPhase.REST, isPaused = false, remainingSec = rest, stageTotalSec = rest,
            elapsedSec = 0, completedSets = completedKeys.size,
            completedReps = repsByKey.values.sum(), exercisesCompleted = countCompletedExercises(),
            totalElapsedSec = totalElapsed(),
        )
        speak(trf(lang, "voice_rest", rest) + " " + trf(lang, "voice_next", nextName), flush = true)
        beep(short = false)
        vibrate(longArrayOf(0, 60, 70, 60))
        ensureTicker()
    }

    private fun afterRest() {
        val s = _state.value
        if (s.phase != PlayerPhase.REST) return
        val items = s.workout?.exercises ?: return
        val rx = items.getOrNull(s.exerciseIndex) ?: return
        ensureRunning()
        if (s.setIndex + 1 < rx.sets) {
            _state.value = _state.value.copy(setIndex = s.setIndex + 1)
            beginActive()
        } else if (s.exerciseIndex + 1 < items.size) {
            _state.value = _state.value.copy(exerciseIndex = s.exerciseIndex + 1, setIndex = 0)
            startPrep(3)
        } else {
            finishWorkout()
        }
    }

    private fun finishWorkout() {
        val s = _state.value
        tickerJob?.cancel(); tickerJob = null
        val elapsed = totalElapsed()
        _state.value = s.copy(
            phase = PlayerPhase.DONE, isPaused = false, remainingSec = 0, elapsedSec = 0,
            completedSets = completedKeys.size, completedReps = repsByKey.values.sum(),
            exercisesCompleted = countCompletedExercises(), totalElapsedSec = elapsed,
        )
        speak(tr(lang, "voice_complete"), flush = true)
        beep(short = false)
        vibrate(longArrayOf(0, 120, 80, 120, 80, 220))
    }

    private fun ensureTicker() {
        if (tickerJob?.isActive == true) return
        tickerJob = viewModelScope.launch {
            while (isActive) {
                delay(100)
                val s = _state.value
                if (s.phase == PlayerPhase.DONE) break
                if (s.isPaused) continue
                val now = now()
                when (s.phase) {
                    PlayerPhase.PREP, PlayerPhase.REST -> {
                        val remMs = phaseEnd - now
                        val remSec = ceil(remMs / 1000.0).toInt().coerceAtLeast(0)
                        if (remSec in 1..3 && remSec != lastCountdownBeep) {
                            lastCountdownBeep = remSec
                            beep(short = true)
                            if (s.phase == PlayerPhase.PREP) speak(remSec.toString(), flush = false)
                        }
                        if (remMs <= 0) {
                            if (s.phase == PlayerPhase.PREP) beginActive() else afterRest()
                        } else {
                            _state.value = s.copy(remainingSec = remSec, totalElapsedSec = totalElapsed())
                        }
                    }
                    PlayerPhase.ACTIVE -> {
                        val rx = s.workout?.exercises?.getOrNull(s.exerciseIndex)
                        if (rx?.seconds != null) {
                            val remMs = phaseEnd - now
                            val remSec = ceil(remMs / 1000.0).toInt().coerceAtLeast(0)
                            if (remSec in 1..3 && remSec != lastCountdownBeep) {
                                lastCountdownBeep = remSec
                                beep(short = true)
                                speak(remSec.toString(), flush = false)
                            }
                            if (remMs <= 0) {
                                finishSet()
                            } else {
                                _state.value = s.copy(
                                    remainingSec = remSec,
                                    elapsedSec = (s.stageTotalSec - remSec).coerceAtLeast(0),
                                    totalElapsedSec = totalElapsed(),
                                )
                            }
                        } else {
                            val e = ((now - activeStart) / 1000L).toInt().coerceAtLeast(0)
                            _state.value = s.copy(elapsedSec = e, totalElapsedSec = totalElapsed())
                        }
                    }
                    PlayerPhase.DONE -> {}
                }
            }
        }
    }

    fun togglePause() {
        val s = _state.value
        if (s.phase == PlayerPhase.DONE) return
        val now = now()
        if (s.isPaused) {
            runStart = now
            when (s.phase) {
                PlayerPhase.PREP, PlayerPhase.REST -> phaseEnd = now + pausedRemainMs
                PlayerPhase.ACTIVE -> if (s.workout?.exercises?.getOrNull(s.exerciseIndex)?.seconds != null) {
                    phaseEnd = now + pausedRemainMs
                } else {
                    activeStart = now - pausedActiveElapsedMs
                }
                else -> {}
            }
            _state.value = s.copy(isPaused = false)
            lastCountdownBeep = -1
        } else {
            pausedAccum += now - runStart
            when (s.phase) {
                PlayerPhase.PREP, PlayerPhase.REST -> pausedRemainMs = (phaseEnd - now).coerceAtLeast(0L)
                PlayerPhase.ACTIVE -> if (s.workout?.exercises?.getOrNull(s.exerciseIndex)?.seconds != null) {
                    pausedRemainMs = (phaseEnd - now).coerceAtLeast(0L)
                    pausedActiveElapsedMs = 0L
                } else {
                    pausedActiveElapsedMs = (now - activeStart).coerceAtLeast(0L)
                    pausedRemainMs = 0L
                }
                else -> {}
            }
            runCatching { tts?.stop() }
            _state.value = s.copy(isPaused = true, totalElapsedSec = totalElapsed())
        }
    }

    /** For repetition-based exercises the user confirms each set. */
    fun completeSet() {
        val s = _state.value
        if (s.phase != PlayerPhase.ACTIVE || s.isPaused) return
        val rx = s.workout?.exercises?.getOrNull(s.exerciseIndex) ?: return
        if (rx.seconds == null) finishSet()
    }

    fun skipRest() {
        if (_state.value.phase == PlayerPhase.REST) afterRest()
    }

    fun skipExercise() {
        val s = _state.value
        if (s.phase == PlayerPhase.DONE) return
        val items = s.workout?.exercises ?: return
        ensureRunning()
        if (s.exerciseIndex >= items.lastIndex) {
            finishWorkout()
        } else {
            _state.value = _state.value.copy(exerciseIndex = s.exerciseIndex + 1, setIndex = 0)
            startPrep(3)
        }
    }

    fun previousExercise() {
        val s = _state.value
        if (s.phase == PlayerPhase.DONE) return
        val items = s.workout?.exercises ?: return
        ensureRunning()
        val newIndex = if (s.exerciseIndex > 0) s.exerciseIndex - 1 else 0
        _state.value = _state.value.copy(exerciseIndex = newIndex, setIndex = 0)
        startPrep(3)
    }

    fun toggleVoice() {
        val enabled = !_state.value.voiceEnabled
        prefs.edit().putBoolean("player_voice", enabled).apply()
        _state.value = _state.value.copy(voiceEnabled = enabled)
        if (!enabled) runCatching { tts?.stop() }
    }

    fun toggleSound() {
        val enabled = !_state.value.soundEnabled
        prefs.edit().putBoolean("player_sound", enabled).apply()
        _state.value = _state.value.copy(soundEnabled = enabled)
    }

    private fun speak(text: String, flush: Boolean) {
        if (text.isBlank() || !_state.value.voiceEnabled) return
        if (!ttsReady) {
            pendingSpeech = text
            return
        }
        runCatching {
            tts?.speak(text, if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD, null, "vfitra_${now()}")
        }
    }

    private fun beep(short: Boolean) {
        if (!_state.value.soundEnabled) return
        runCatching {
            tone?.startTone(if (short) ToneGenerator.TONE_PROP_BEEP else ToneGenerator.TONE_PROP_ACK, if (short) 90 else 200)
        }
    }

    private fun vibrate(pattern: LongArray) {
        if (!_state.value.soundEnabled) return
        runCatching {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getApplication<Application>().getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getApplication<Application>().getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
            }
        }
    }

    override fun onCleared() {
        tickerJob?.cancel()
        runCatching { tts?.stop() }
        runCatching { tts?.shutdown() }
        tts = null
        runCatching { tone?.release() }
        tone = null
        super.onCleared()
    }
}
