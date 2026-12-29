package com.framecraft.app.core.utils

import android.content.Context
import android.media.MediaActionSound
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class FeedbackUtils(private val context: Context) {
    private var shutterSound: MediaActionSound? = null

    private fun getOrCreateSound(): MediaActionSound {
        return shutterSound ?: MediaActionSound().also {
            it.load(MediaActionSound.SHUTTER_CLICK)
            shutterSound = it
        }
    }

    fun playShutterSound(enabled: Boolean) {
        if (!enabled) return
        runCatching {
            getOrCreateSound().play(MediaActionSound.SHUTTER_CLICK)
        }
    }

    fun playTickHaptic(enabled: Boolean) {
        if (!enabled) return
        vibrate(durationMs = 14L, amplitude = 90)
    }

    fun playShutterHaptic(enabled: Boolean) {
        if (!enabled) return
        vibrate(durationMs = 30L, amplitude = 180)
    }

    fun playLevelSnapHaptic(enabled: Boolean) {
        if (!enabled) return
        vibrate(durationMs = 10L, amplitude = 70)
    }

    private fun vibrate(durationMs: Long, amplitude: Int) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        }
    }

    fun release() {
        runCatching { shutterSound?.release() }
        shutterSound = null
    }
}
