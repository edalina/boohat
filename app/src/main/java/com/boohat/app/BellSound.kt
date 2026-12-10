package com.boohat.app

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * The rest-end chime: an upbeat "bling", like a sparkle or a coin pickup.
 * - "bl": a quick, soft grace note (G6) that is over almost at once,
 * - "ing": a bright note a fourth higher (C7) 70 ms later, with a faint octave-up sparkle on top.
 * Rising notes sound upbeat. Each note is a mallet on a metal bar: a pure fundamental plus the bar's
 * quieter, quickly fading overtones. No noise and no detuning, so there is no click and no wobble.
 * Plain Kotlin with no Android code, so it can be rendered to a WAV in a unit test.
 */
object BellSound {

    const val SAMPLE_RATE = 44_100
    const val LENGTH_SECONDS = 1.0

    /** When the main note ("ing") starts. */
    const val SECOND_NOTE_SECONDS = 0.07

    private const val GRACE_HZ = 1568.0 // G6
    private const val MAIN_HZ = 2093.0 // C7

    /** Overtone (frequency ratio, loudness, decay time in seconds) of a struck metal bar. */
    private val partials = listOf(
        Triple(1.00, 1.00, 0.45),
        Triple(2.76, 0.30, 0.10),
        Triple(5.40, 0.12, 0.04),
        Triple(8.93, 0.05, 0.02),
    )

    val samples: ShortArray by lazy { render() }

    private fun render(): ShortArray {
        val total = (SAMPLE_RATE * LENGTH_SECONDS).toInt()
        val mix = DoubleArray(total)
        strike(mix, GRACE_HZ, startSec = 0.0, level = 0.5, ring = 0.25, brightness = 0.6, attackSec = 0.002)
        strike(mix, MAIN_HZ, startSec = SECOND_NOTE_SECONDS, level = 1.0, ring = 0.9, brightness = 0.8, attackSec = 0.002)
        strike(mix, MAIN_HZ * 2, startSec = SECOND_NOTE_SECONDS, level = 0.15, ring = 0.3, brightness = 0.0, attackSec = 0.002)

        val fadeOut = (0.3 * SAMPLE_RATE).toInt() // smooth ring-out over the last 0.3 s
        for (i in total - fadeOut until total) mix[i] *= 0.5 * (1 - cos(PI * (total - i) / fadeOut))

        val peak = mix.maxOf { abs(it) }.coerceAtLeast(1e-9)
        return ShortArray(total) { i -> (mix[i] / peak * 0.8 * Short.MAX_VALUE).toInt().toShort() }
    }

    /**
     * Adds one mallet strike. [ring] stretches how long the note sustains, [brightness] scales the
     * overtones (lower is mellower) and [attackSec] is how gently the mallet lands (longer is softer).
     */
    private fun strike(
        mix: DoubleArray, hz: Double, startSec: Double, level: Double,
        ring: Double, brightness: Double, attackSec: Double,
    ) {
        val start = (startSec * SAMPLE_RATE).toInt()
        for (i in start until mix.size) {
            val t = (i - start).toDouble() / SAMPLE_RATE
            var value = 0.0
            for ((index, partial) in partials.withIndex()) {
                val (ratio, loudness, decay) = partial
                val tone = if (index == 0) 1.0 else brightness
                value += tone * loudness * exp(-t / (decay * ring)) * sin(2 * PI * hz * ratio * t)
            }
            val attack = min(1.0, t / attackSec)
            mix[i] += level * attack * value
        }
    }
}
