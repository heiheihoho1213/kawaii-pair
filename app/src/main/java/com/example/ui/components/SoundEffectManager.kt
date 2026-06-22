package com.example.ui.components

import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log

object SoundEffectManager {
    private var toneGenerator: ToneGenerator? = null

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 85)
        } catch (e: Exception) {
            Log.e("SoundEffectManager", "Failed to init ToneGenerator: ${e.message}")
        }
    }

    fun playClick() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 50)
        } catch (e: Exception) {
            // Safe fallback
        }
    }

    fun playSuccess() {
        try {
            // Quick happy pip-pip chime
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 100)
        } catch (e: Exception) {
            // Safe fallback
        }
    }

    fun playError() {
        try {
            // Negative buzzer tone
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 180)
        } catch (e: Exception) {
            // Safe fallback
        }
    }

    fun playShuffle() {
        try {
            // Dynamic chirp double tones
            toneGenerator?.startTone(ToneGenerator.TONE_CDMA_PIP, 120)
        } catch (e: Exception) {
            // Safe fallback
        }
    }

    fun playWin() {
        try {
            // Ascending high value chime
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_PROMPT, 350)
        } catch (e: Exception) {
            // Safe fallback
        }
    }

    fun playLose() {
        try {
            // Long low sad tone
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 400)
        } catch (e: Exception) {
            // Safe fallback
        }
    }
}
