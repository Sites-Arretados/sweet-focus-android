package com.xiloapps.sweetfocus.data.sessionimmersion

import android.content.Context
import android.media.MediaPlayer

interface SessionAmbientAudioPlayer {
    fun play(preset: AmbientSoundPreset, volumePercent: Int)
    fun stop()
    fun release()
}

class AndroidSessionAmbientAudioPlayer(
    private val context: Context
) : SessionAmbientAudioPlayer {
    private var mediaPlayer: MediaPlayer? = null

    override fun play(preset: AmbientSoundPreset, volumePercent: Int) {
        val rawRes = preset.soundRes ?: return
        stop()

        val player = MediaPlayer.create(context.applicationContext, rawRes) ?: return
        player.isLooping = true
        val clampedVolume = volumePercent.coerceIn(0, 100) / 100f
        player.setVolume(clampedVolume, clampedVolume)
        player.start()
        mediaPlayer = player
    }

    override fun stop() {
        mediaPlayer?.runCatching {
            if (isPlaying) {
                stop()
            }
            reset()
            release()
        }
        mediaPlayer = null
    }

    override fun release() {
        stop()
    }
}
