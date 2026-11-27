package com.example.data

import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log
import java.util.concurrent.Executors

enum class GameSound {
    TAP,
    REVEAL,
    HIDE,
    VOTE_CAST,
    VICTORY,
    ALERT
}

object SoundEffectsPlayer {
    private const val TAG = "SoundEffects"
    private val audioExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "ImposterAudio").apply { isDaemon = true }
    }

    @Volatile
    private var sharedGenerator: ToneGenerator? = null

    fun play(sound: GameSound, enabled: Boolean) {
        if (!enabled) return
        audioExecutor.execute {
            try {
                val (tone, durationMs) = when (sound) {
                    GameSound.TAP -> ToneGenerator.TONE_PROP_BEEP to 40
                    GameSound.REVEAL -> ToneGenerator.TONE_PROP_ACK to 95
                    GameSound.HIDE -> ToneGenerator.TONE_PROP_PROMPT to 65
                    GameSound.VOTE_CAST -> ToneGenerator.TONE_PROP_BEEP2 to 80
                    GameSound.VICTORY -> ToneGenerator.TONE_SUP_CONFIRM to 200
                    GameSound.ALERT -> ToneGenerator.TONE_PROP_NACK to 150
                }
                val generator = sharedGenerator ?: ToneGenerator(AudioManager.STREAM_MUSIC, 45).also {
                    sharedGenerator = it
                }
                generator.startTone(tone, durationMs)
            } catch (t: Throwable) {
                sharedGenerator = null
                Log.d(TAG, "Sound playback skipped: ${t.message}")
            }
        }
    }
}
