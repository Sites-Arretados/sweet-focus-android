package com.xiloapps.sweetfocus.data.sessionimmersion

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

interface SessionAmbientAudioPlayer {
    fun play(preset: AmbientSoundPreset, volumePercent: Int)
    fun setVolume(volumePercent: Int)
    fun stop()
    fun release()
}

class AndroidSessionAmbientAudioPlayer(
    private val context: Context
) : SessionAmbientAudioPlayer {
    private val appContext = context.applicationContext
    private val soundPool = SoundPool.Builder()
        .setMaxStreams(1)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
        )
        .build()
    private val sampleIdsByPreset = buildMap {
        AmbientSoundPreset.entries.forEach { preset ->
            val soundRes = preset.soundRes ?: return@forEach
            put(preset, soundPool.load(appContext, soundRes, 1))
        }
    }
    private val loadedSampleIds = mutableSetOf<Int>()
    private var currentStreamId: Int = 0
    private var currentPreset: AmbientSoundPreset? = null
    private var currentVolume = 1f
    private var pendingPlay: PendingPlay? = null

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedSampleIds += sampleId
                maybeStartPending(sampleId)
            }
        }
    }

    override fun play(preset: AmbientSoundPreset, volumePercent: Int) {
        val sampleId = sampleIdsByPreset[preset] ?: return
        val clampedVolume = volumePercent.coerceIn(0, 100) / 100f
        stop()
        currentPreset = preset
        currentVolume = clampedVolume
        if (sampleId in loadedSampleIds) {
            startSample(sampleId, clampedVolume)
        } else {
            pendingPlay = PendingPlay(preset = preset, sampleId = sampleId)
        }
    }

    override fun setVolume(volumePercent: Int) {
        val clampedVolume = volumePercent.coerceIn(0, 100) / 100f
        currentVolume = clampedVolume
        if (currentStreamId != 0) {
            soundPool.setVolume(currentStreamId, clampedVolume, clampedVolume)
        }
    }

    override fun stop() {
        if (currentStreamId != 0) {
            soundPool.stop(currentStreamId)
        }
        currentStreamId = 0
        currentPreset = null
        pendingPlay = null
    }

    override fun release() {
        soundPool.setOnLoadCompleteListener(null)
        stop()
        soundPool.release()
    }

    private fun maybeStartPending(sampleId: Int) {
        val pending = pendingPlay ?: return
        if (pending.sampleId != sampleId || pending.preset != currentPreset) {
            return
        }
        startSample(sampleId, currentVolume)
        pendingPlay = null
    }

    private fun startSample(sampleId: Int, volume: Float) {
        val streamId = soundPool.play(
            sampleId,
            volume,
            volume,
            1,
            LOOP_FOREVER,
            1f
        )
        if (streamId != 0) {
            currentStreamId = streamId
        }
    }

    private data class PendingPlay(
        val preset: AmbientSoundPreset,
        val sampleId: Int
    )

    companion object {
        private const val LOOP_FOREVER = -1
    }
}
