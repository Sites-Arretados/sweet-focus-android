package com.xiloapps.sweetfocus.data.sessionimmersion

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

interface SessionTransitionFeedbackPlayer {
    fun playTransitionCue(soundEnabled: Boolean, vibrationEnabled: Boolean)
    fun playCompletionCue(soundEnabled: Boolean, vibrationEnabled: Boolean)
    fun release()
}

class AndroidSessionTransitionFeedbackPlayer(
    private val context: Context
) : SessionTransitionFeedbackPlayer {
    private val toneGenerator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 70)
    private val vibrator: Vibrator? = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        }
        else -> {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }
    }

    override fun playTransitionCue(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        playCue(
            soundEnabled = soundEnabled,
            vibrationEnabled = vibrationEnabled,
            toneType = ToneGenerator.TONE_PROP_BEEP,
            vibrationPattern = longArrayOf(0L, 30L)
        )
    }

    override fun playCompletionCue(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        playCue(
            soundEnabled = soundEnabled,
            vibrationEnabled = vibrationEnabled,
            toneType = ToneGenerator.TONE_PROP_ACK,
            vibrationPattern = longArrayOf(0L, 20L, 40L, 30L)
        )
    }

    override fun release() {
        toneGenerator.release()
    }

    private fun playCue(
        soundEnabled: Boolean,
        vibrationEnabled: Boolean,
        toneType: Int,
        vibrationPattern: LongArray
    ) {
        if (soundEnabled) {
            toneGenerator.startTone(toneType, 120)
        }
        if (vibrationEnabled) {
            val activeVibrator = vibrator
            if (activeVibrator?.hasVibrator() == true) {
                runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        activeVibrator.vibrate(
                            VibrationEffect.createWaveform(vibrationPattern, -1)
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        activeVibrator.vibrate(vibrationPattern, -1)
                    }
                }
            }
        }
    }
}
