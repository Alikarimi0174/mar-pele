package com.buffy.boardgames.ui

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator

/** The game events that have a sound and a vibration. */
enum class GameEvent { ROLL, MOVE, SNAKE, LADDER, CAPTURE, WIN, INVALID }

/**
 * The only place that plays sounds and vibrations, so game code reports events
 * instead of calling the audio and haptics APIs itself.
 *
 * The tones are generated at runtime, so the app needs no sound files, and the
 * settings screen can switch sound and haptics off.
 */
@Suppress("DEPRECATION")
object FeedbackManager {

    private var tones: ToneGenerator? = null
    private var vibrator: Vibrator? = null
    private var prepared = false

    fun play(context: Context, event: GameEvent) {
        when (event) {
            GameEvent.ROLL -> {
                beep(context, ToneGenerator.TONE_PROP_BEEP, 80)
                buzz(context, 18L)
            }
            GameEvent.MOVE -> beep(context, ToneGenerator.TONE_PROP_BEEP2, 70)
            GameEvent.SNAKE -> {
                beep(context, ToneGenerator.TONE_PROP_NACK, 220)
                buzz(context, 60L)
            }
            GameEvent.LADDER -> beep(context, ToneGenerator.TONE_PROP_ACK, 180)
            GameEvent.CAPTURE -> {
                beep(context, ToneGenerator.TONE_PROP_ACK, 160)
                buzz(context, 45L)
            }
            GameEvent.WIN -> {
                beep(context, ToneGenerator.TONE_PROP_ACK, 350)
                buzz(context, 120L)
            }
            GameEvent.INVALID -> {
                beep(context, ToneGenerator.TONE_PROP_NACK, 120)
                buzz(context, 50L)
            }
        }
    }

    /** Frees the audio device; call when the activity is finishing. */
    fun release() {
        tones?.release()
        tones = null
        vibrator = null
        prepared = false
    }

    private fun beep(context: Context, tone: Int, millis: Int) {
        if (!GameSettings.sound(context)) return
        prepare(context)
        tones?.startTone(tone, millis)
    }

    private fun buzz(context: Context, millis: Long) {
        if (!GameSettings.haptics(context)) return
        prepare(context)

        val device = vibrator ?: return
        if (!device.hasVibrator()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            device.vibrate(VibrationEffect.createOneShot(millis, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            device.vibrate(millis)
        }
    }

    private fun prepare(context: Context) {
        if (prepared) return
        prepared = true
        tones = try {
            ToneGenerator(AudioManager.STREAM_MUSIC, 60)
        } catch (error: RuntimeException) {
            null
        }
        vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }
}
