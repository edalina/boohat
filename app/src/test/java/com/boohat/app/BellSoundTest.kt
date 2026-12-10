package com.boohat.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs

class BellSoundTest {

    private val samples = BellSound.samples

    @Test
    fun isAQuickRisingBling() {
        assertEquals((BellSound.SAMPLE_RATE * BellSound.LENGTH_SECONDS).toInt(), samples.size)
        fun loudness(fromSec: Double, toSec: Double) =
            samples.slice((fromSec * BellSound.SAMPLE_RATE).toInt() until (toSec * BellSound.SAMPLE_RATE).toInt())
                .maxOf { abs(it.toInt()) }
        val main = BellSound.SECOND_NOTE_SECONDS
        // A soft grace note, then the louder main note.
        assertTrue(loudness(0.0, main) > 1000)
        assertTrue(loudness(main, main + 0.05) > loudness(0.0, main))
        // The main note rings out and ends in silence.
        assertTrue(loudness(0.5, 0.6) > 1000)
        assertTrue(loudness(0.5, 0.6) < loudness(main, main + 0.05))
        assertTrue(loudness(0.98, 1.0) < 200)
    }

    /** Writes app/build/bell-preview.wav so the sound can be listened to on a PC. */
    @Test
    fun writesPreviewWav() {
        val data = ByteBuffer.allocate(samples.size * 2).order(ByteOrder.LITTLE_ENDIAN)
        samples.forEach { data.putShort(it) }
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray()); putInt(36 + data.capacity()); put("WAVE".toByteArray())
            put("fmt ".toByteArray()); putInt(16); putShort(1); putShort(1)
            putInt(BellSound.SAMPLE_RATE); putInt(BellSound.SAMPLE_RATE * 2); putShort(2); putShort(16)
            put("data".toByteArray()); putInt(data.capacity())
        }
        File("build").mkdirs()
        File("build/bell-preview.wav").writeBytes(header.array() + data.array())
    }
}
