package org.tensorflow.lite.examples.soundclassifier.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import org.tensorflow.lite.examples.soundclassifier.display.HapticTap

/**
 * Chirp's shared tap affordance: no visual press indication, and a direct-vibrator haptic
 * pulse (see [HapticTap]): used in place of the SDK's `lightClickable` throughout this
 * app's own screens so every tap feels consistent (that one goes through Compose's default
 * `performHapticFeedback`, which falls back to a much fainter generic click on this hardware).
 */
@Composable
fun Modifier.fuglClickable(
    enabled: Boolean = true,
    onClickLabel: String? = null,
    role: Role? = null,
    onClick: () -> Unit,
): Modifier {
    val context = LocalContext.current
    return clickable(
        interactionSource = null,
        indication = null,
        enabled = enabled,
        onClickLabel = onClickLabel,
        role = role,
        onClick = {
            HapticTap.fire(context)
            onClick()
        },
    )
}

/** Like [fuglClickable] but also supports long-press, for rows with a long-press delete menu. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Modifier.fuglCombinedClickable(
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
): Modifier {
    val context = LocalContext.current
    return combinedClickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = {
            HapticTap.fire(context)
            onClick()
        },
        onLongClick = onLongClick?.let {
            {
                HapticTap.fire(context)
                it()
            }
        },
    )
}
