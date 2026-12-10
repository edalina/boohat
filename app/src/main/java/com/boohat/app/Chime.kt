package com.boohat.app

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper

/**
 * The "rest is over" sound: one strike of a boxing-ring bell (see [BellSound]), synthesised in code
 * (no sound file to ship). Plays at media volume (the same as your music, so the side
 * volume buttons control it) and briefly lowers music instead of stopping it.
 */
object Chime {

    private val samples: ShortArray get() = BellSound.samples

    private val attributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    fun play(context: Context) {
        val audio = context.getSystemService(AudioManager::class.java) ?: return

        val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(attributes)
            .build()

        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(attributes)
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(BellSound.SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(samples.size * 2)
                .build()
        }.getOrNull() ?: return

        runCatching {
            audio.requestAudioFocus(focus)
            track.write(samples, 0, samples.size)
            track.play()
        }
        Handler(Looper.getMainLooper()).postDelayed({
            runCatching { track.stop() }
            track.release()
            audio.abandonAudioFocusRequest(focus)
        }, (BellSound.LENGTH_SECONDS * 1000).toLong() + 200)
    }

}
