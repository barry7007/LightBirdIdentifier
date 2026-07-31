package org.tensorflow.lite.examples.soundclassifier.ui

import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.thelightphone.sdk.ui.LightIcon
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import org.tensorflow.lite.examples.soundclassifier.R

/** One row in a [FullScreenOptionMenu]. */
data class MenuOption(val label: String, val onClick: () -> Unit)

/**
 * Matches the native LightOS long-press pattern (e.g. Messages' "Copy / Forward / Delete"):
 * a plain left-aligned list of text options in a full black screen, dismissed via a
 * bottom-centered X: never a native Android AlertDialog, never a bounded Popup/Dialog that
 * only covers the content area under the top bar.
 *
 * This is the ONE shared component for every delete/confirm surface in the app (Collection
 * per-entry delete, Settings location "use GPS instead", Settings "clear all recordings", …).
 * It's backed by a real Compose [Dialog] resized to the full window (not the default
 * wrap-content dialog sizing) specifically so it renders as a separate Android window layered
 * over the calling screen's own top bar / bottom nav ComposeViews: a Composable swapped in
 * place inside one of those ComposeViews would only ever fill that ComposeView's own bounds,
 * leaving the top bar and bottom nav visible above/below it.
 */
@Composable
fun FullScreenOptionMenu(options: List<MenuOption>, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect {
            dialogWindow?.let { window ->
                window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT)
                window.setDimAmount(0f)
                WindowCompat.setDecorFitsSystemWindows(window, false)
            }
        }
        FullScreenOptionMenuContent(options = options, onDismiss = onDismiss)
    }
}

@Composable
private fun FullScreenOptionMenuContent(options: List<MenuOption>, onDismiss: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 24.dp, vertical = 32.dp),
    ) {
        options.forEach { option ->
            LightText(
                text = option.label,
                variant = LightTextVariant.Heading,
                modifier = Modifier
                    .fuglClickable(onClick = option.onClick)
                    .padding(bottom = 16.dp),
            )
        }
        Box(modifier = Modifier.weight(1f))
        LightIcon(
            icon = LightIcons.CLOSE,
            size = 2f,
            contentDescription = stringResource(R.string.action_close),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .fuglClickable(onClick = onDismiss),
        )
    }
}
