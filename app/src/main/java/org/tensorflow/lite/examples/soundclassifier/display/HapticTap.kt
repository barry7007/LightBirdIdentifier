package org.tensorflow.lite.examples.soundclassifier.display

import android.content.Context
import android.os.VibrationEffect
import android.os.VibratorManager

/**
 * Fires a short, direct vibration pulse for a tap.
 *
 * Checked via `adb shell dumpsys vibrator_manager` on the LP3: this device's vibrator HAL
 * reports no supported prebaked effects (`mSupportedEffects=[]`), so Compose's default
 * `performHapticFeedback(HapticFeedbackType.*)`: which asks for a named effect like
 * HEAVY_CLICK and lets the OS substitute a generic fallback: produces a much fainter pulse
 * than LightOS' own UI, which the same dump shows calling a plain one-shot waveform directly
 * on the Vibrator instead. This mirrors that: same ~40ms, default-amplitude one-shot.
 */
object HapticTap {
    private const val DURATION_MS = 40L

    fun fire(context: Context) {
        runCatching {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                ?: return
            manager.defaultVibrator.vibrate(
                VibrationEffect.createOneShot(DURATION_MS, VibrationEffect.DEFAULT_AMPLITUDE),
            )
        }
    }
}
