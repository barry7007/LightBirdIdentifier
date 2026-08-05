package org.tensorflow.lite.examples.soundclassifier.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.thelightphone.sdk.ui.LightColors
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LocalHapticsEnabled

/**
 * [LightTheme] plus the one thing a standalone app has to supply itself: haptics turned on.
 *
 * From SDK 0.1.0, `lightClickable` — which every [com.thelightphone.sdk.ui.LightBarButton] and
 * so every top bar in this app goes through — only vibrates when `LocalHapticsEnabled` is true.
 * It is seeded **false** and corrected from the `GetUserPreferences` service call, which
 * production LightOS (568 on the LP3) does not implement: the refresh returns null, the seed
 * stands, and every SDK-drawn button goes silent. Inside a real SDK tool `LightActivity` would
 * provide this local; Chirp is a plain Android app that only borrows `sdk:ui`, so nothing
 * provides it and the default wins.
 *
 * Without this, taps in the app body would still buzz — those use [fuglClickable], which fires
 * the vibrator directly — while the back button and every other bar icon would not. That
 * inconsistency is worse than either extreme.
 *
 * Not fixable in `light-sdk/`: this repo is public, so the submodule has to point at
 * lightphone/light-sdk. The private fork patches the seed instead; here the provider is the
 * equivalent, and it costs no upstream surface at all.
 */
@Composable
fun ChirpTheme(
    colors: LightColors,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalHapticsEnabled provides true) {
        LightTheme(colors = colors, content = content)
    }
}
