package org.tensorflow.lite.examples.soundclassifier.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.thelightphone.sdk.ui.LightIcon
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightThemeController
import org.tensorflow.lite.examples.soundclassifier.LiveDetectionState
import org.tensorflow.lite.examples.soundclassifier.R

/** The app's 3 top-level screens, matching Botany's flat (no FAB) bottom-nav row exactly. */
enum class BottomNavDestination {
    LISTEN,
    COLLECTION,
    SETTINGS,
}

@Composable
fun AppBottomNav(
    current: BottomNavDestination,
    onNavigate: (BottomNavDestination) -> Unit,
) {
    val colors by LightThemeController.colors.collectAsState()
    val isPaused by LiveDetectionState.isPaused.collectAsState()

    LightTheme(colors = colors) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .padding(horizontal = 32.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val listenIcon = if (current == BottomNavDestination.LISTEN && !isPaused) {
                LightIcons.PAUSE
            } else {
                LightIcons.MICROPHONE
            }
            LightIcon(
                icon = listenIcon,
                size = 2f,
                contentDescription = stringResource(R.string.nav_listen),
                modifier = Modifier.fuglClickable { onNavigate(BottomNavDestination.LISTEN) },
            )
            LightIcon(
                icon = LightIcons.LIST,
                size = 2f,
                contentDescription = stringResource(R.string.nav_collection),
                modifier = Modifier.fuglClickable { onNavigate(BottomNavDestination.COLLECTION) },
            )
            LightIcon(
                icon = LightIcons.SETTINGS,
                size = 2f,
                contentDescription = stringResource(R.string.nav_settings),
                modifier = Modifier.fuglClickable { onNavigate(BottomNavDestination.SETTINGS) },
            )
        }
    }
}

fun ComposeView.setAppBottomNav(
    current: BottomNavDestination,
    onNavigate: (BottomNavDestination) -> Unit,
) {
    setContent {
        AppBottomNav(current = current, onNavigate = onNavigate)
    }
}
