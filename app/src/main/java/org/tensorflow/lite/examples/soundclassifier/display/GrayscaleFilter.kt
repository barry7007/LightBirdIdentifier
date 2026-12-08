package org.tensorflow.lite.examples.soundclassifier.display

import android.content.Context
import android.provider.Settings
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.preference.PreferenceManager

/**
 * Toggles the system display grayscale filter (Android's accessibility "monochromacy"
 * daltonizer). LightOS renders the whole UI grayscale via this filter and turns it off
 * only while Camera/Album show photos; we do the same while a bird photo is on screen.
 *
 * Chirp is a multi-Activity app, so several screens (Listen, Collection grid, Collection
 * detail) can each independently want colour at once, and Android starts the next Activity
 * before it stops the previous one: so per-Activity enable/disable calls would race and
 * clobber each other. [acquire]/[release] instead reference-count across the whole process;
 * the filter only actually flips when the count crosses 0. A single [ProcessLifecycleOwner]
 * observer forces it back on the moment the whole app (not just one Activity) leaves the
 * foreground, and re-applies it on return if anything still wants colour.
 *
 * Requires WRITE_SECURE_SETTINGS (signature|privileged), granted once over adb:
 *   adb shell pm grant org.woheller69.whobird android.permission.WRITE_SECURE_SETTINGS
 * Every call is wrapped so a missing grant degrades gracefully: the photo simply stays
 * grayscale instead of crashing.
 */
object GrayscaleFilter {
    private const val KEY_ENABLED = "accessibility_display_daltonizer_enabled"
    private const val PREF_SUSPENDED = "grayscale_filter_suspended"

    /** The "Colour photos" setting. Off means photos stay grayscale like the rest of LightOS. */
    const val PREF_COLOUR_PHOTOS = "colour_photos"

    private var wantCount = 0
    private var processObserverInstalled = false

    /** Call while a bird photo is on screen; always pair with a matching [release]. */
    @JvmStatic
    @Synchronized
    fun acquire(context: Context) {
        val appContext = context.applicationContext
        installProcessObserver(appContext)
        wantCount++
        if (wantCount == 1) applyDisabled(appContext)
    }

    @JvmStatic
    @Synchronized
    fun release(context: Context) {
        if (wantCount > 0) wantCount--
        if (wantCount == 0) applyEnabled(context.applicationContext)
    }

    /**
     * Crash/kill safety net: if a previous process turned the filter off and was killed
     * before any [release] ran (flag still set), put grayscale back on. Only meaningful at
     * a genuinely fresh process start: skipped if something in this process already holds
     * the filter open. Call once from every Activity's onCreate.
     */
    @JvmStatic
    fun recoverIfLeftOff(context: Context) {
        if (wantCount > 0) return
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        if (prefs.getBoolean(PREF_SUSPENDED, false)) {
            applyEnabled(context.applicationContext)
        }
    }

    /** Colour needs the adb grant; without it the setting would do nothing, so it is hidden. */
    @JvmStatic
    fun canShowColour(context: Context): Boolean =
        context.checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS") ==
            android.content.pm.PackageManager.PERMISSION_GRANTED

    @JvmStatic
    fun isColourEnabled(context: Context): Boolean =
        PreferenceManager.getDefaultSharedPreferences(context).getBoolean(PREF_COLOUR_PHOTOS, true)

    /** Stores the setting and applies it at once to any photo already on screen. */
    @JvmStatic
    @Synchronized
    fun setColourEnabled(context: Context, enabled: Boolean) {
        val appContext = context.applicationContext
        PreferenceManager.getDefaultSharedPreferences(appContext).edit()
            .putBoolean(PREF_COLOUR_PHOTOS, enabled)
            .apply()
        if (wantCount > 0) {
            if (enabled) applyDisabled(appContext) else applyEnabled(appContext)
        }
    }

    private fun applyDisabled(context: Context) {
        if (!PreferenceManager.getDefaultSharedPreferences(context).getBoolean(PREF_COLOUR_PHOTOS, true)) return
        val ok = runCatching { Settings.Secure.putInt(context.contentResolver, KEY_ENABLED, 0) }
            .getOrDefault(false)
        if (ok) {
            PreferenceManager.getDefaultSharedPreferences(context).edit()
                .putBoolean(PREF_SUSPENDED, true)
                .apply()
        }
    }

    private fun applyEnabled(context: Context) {
        runCatching { Settings.Secure.putInt(context.contentResolver, KEY_ENABLED, 1) }
        PreferenceManager.getDefaultSharedPreferences(context).edit()
            .putBoolean(PREF_SUSPENDED, false)
            .apply()
    }

    @Synchronized
    private fun installProcessObserver(appContext: Context) {
        if (processObserverInstalled) return
        processObserverInstalled = true
        ProcessLifecycleOwner.get().lifecycle.addObserver(
            LifecycleEventObserver { _, event ->
                when (event) {
                    // Whole app left the foreground: force grayscale back on regardless of
                    // wantCount, so the rest of LightOS never sits in colour behind us.
                    Lifecycle.Event.ON_STOP -> applyEnabled(appContext)
                    // Back in the foreground: re-apply colour if something still wants it.
                    Lifecycle.Event.ON_START -> if (wantCount > 0) applyDisabled(appContext)
                    else -> {}
                }
            },
        )
    }
}
