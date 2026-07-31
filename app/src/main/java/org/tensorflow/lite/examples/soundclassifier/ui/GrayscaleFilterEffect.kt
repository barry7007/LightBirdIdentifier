package org.tensorflow.lite.examples.soundclassifier.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import org.tensorflow.lite.examples.soundclassifier.display.GrayscaleFilter

/**
 * While [active] is true, holds a reference on [GrayscaleFilter] so a bird photo shows in
 * colour; releases it the moment [active] flips false or this leaves composition. Safe to
 * use from multiple screens/Activities at once: see [GrayscaleFilter] for why a simple
 * per-Activity disable/restore doesn't work here.
 */
@Composable
fun GrayscaleFilterEffect(active: Boolean) {
    val context = LocalContext.current
    DisposableEffect(active) {
        if (active) GrayscaleFilter.acquire(context)
        onDispose { if (active) GrayscaleFilter.release(context) }
    }
}
