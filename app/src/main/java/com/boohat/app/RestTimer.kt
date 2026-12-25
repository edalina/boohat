package com.boohat.app

import android.content.Context
import android.os.Build
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * App-wide rest timer, so it keeps running when you leave the workout screen.
 * Each exercise can have its own rest; otherwise the app default is used.
 */
class RestTimer(
    private val context: Context,
    private val scope: CoroutineScope,
    private val settings: Settings,
) {

    /** The app default rest, from Settings. */
    val defaultSeconds: Int get() = settings.restSeconds

    /** Wall-clock time the rest ends, or null when no rest is running. */
    var endAt by mutableStateOf<Long?>(null)
        private set

    var totalSeconds by mutableIntStateOf(defaultSeconds)
        private set

    private var job: Job? = null

    /**
     * Keeps the CPU awake during a rest: the countdown pauses when the phone sleeps, so with the
     * screen locked it would otherwise ring late. Released when the rest ends or is skipped.
     */
    private val wakeLock: PowerManager.WakeLock? by lazy {
        context.getSystemService(PowerManager::class.java)
            ?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "boohat:rest")
            ?.apply { setReferenceCounted(false) }
    }

    /** True when the running rest came from the app default rather than an exercise's own rest. */
    private var usingDefault = true

    /**
     * Starts a rest after a set. [exerciseSeconds] is the exercise's own rest:
     * null uses the app default, 0 means no timer for this exercise.
     */
    fun start(exerciseSeconds: Int? = null) {
        if (exerciseSeconds == 0) {
            stop()
            return
        }
        usingDefault = exerciseSeconds == null
        val seconds = exerciseSeconds ?: defaultSeconds
        totalSeconds = seconds
        endAt = System.currentTimeMillis() + seconds * 1000L
        schedule()
    }

    fun setDefault(seconds: Int) = settings.updateRestSeconds(seconds)

    /**
     * −15/+15 on the running timer. When the rest came from the app default, the new
     * length also becomes the default; an exercise's own rest is changed in its rest picker.
     */
    fun adjust(deltaSeconds: Int) {
        if (usingDefault) setDefault(defaultSeconds + deltaSeconds)

        val current = endAt ?: return
        val newEnd = current + deltaSeconds * 1000L
        if (newEnd <= System.currentTimeMillis()) {
            stop()
            return
        }
        endAt = newEnd
        totalSeconds = (totalSeconds + deltaSeconds).coerceAtLeast(1)
        schedule()
    }

    fun stop() {
        job?.cancel()
        job = null
        endAt = null
        wakeLock?.release()
    }

    private fun schedule() {
        job?.cancel()
        val end = endAt ?: return
        val remaining = (end - System.currentTimeMillis()).coerceAtLeast(0L)
        // The timeout is a safety net, with time to spare for the chime and vibration.
        wakeLock?.acquire(remaining + WAKE_MARGIN_MS)
        job = scope.launch {
            delay(remaining)
            endAt = null
            if (settings.chimeOnRestEnd) Chime.play(context)
            if (settings.vibrateOnRestEnd) vibrate()
        }
    }

    private fun vibrate() {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }
        vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 300, 150, 300), -1))
    }

    private companion object {
        /** How long the phone stays awake after a rest ends, so the 1-second chime can finish. */
        const val WAKE_MARGIN_MS = 3_000L
    }
}
