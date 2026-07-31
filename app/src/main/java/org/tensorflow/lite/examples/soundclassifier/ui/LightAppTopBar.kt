package org.tensorflow.lite.examples.soundclassifier.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightIcon
import com.thelightphone.sdk.ui.LightIconConfiguration
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightThemeController
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import org.tensorflow.lite.examples.soundclassifier.R

/** A single icon action rendered either as [LightTopBar]'s right slot or in the secondary action row. */
data class TopBarAction(
    val icon: LightIconConfiguration,
    val contentDescription: String,
    val onClick: () -> Unit,
)

/**
 * The app's LightOS-native top bar. [LightTopBar] itself only has one left/right slot, so screens
 * needing more than one trailing action (e.g. the history screen's share/save/delete) get their
 * overflow rendered as a second row of plain [LightIcon]s beneath the bar.
 */
@Composable
fun AppTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    rightAction: TopBarAction? = null,
    extraActions: List<TopBarAction> = emptyList(),
) {
    val colors by LightThemeController.colors.collectAsState()
    LightTheme(colors = colors) {
        Column(modifier = Modifier.fillMaxWidth()) {
            LightTopBar(
                leftButton = onBack?.let {
                    LightBarButton.LightIcon(icon = LightIcons.BACK, onClick = it, contentDescription = stringResource(R.string.action_back))
                },
                center = LightTopBarCenter.Text(title),
                rightButton = rightAction?.let {
                    LightBarButton.LightIcon(
                        icon = it.icon,
                        onClick = it.onClick,
                        contentDescription = it.contentDescription,
                    )
                },
            )
            if (extraActions.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    extraActions.forEach { action ->
                        LightIcon(
                            icon = action.icon,
                            contentDescription = action.contentDescription,
                            modifier = Modifier
                                .padding(start = 20.dp)
                                .fuglClickable(onClick = action.onClick),
                        )
                    }
                }
            }
        }
    }
}

@JvmOverloads
fun ComposeView.setAppTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    rightAction: TopBarAction? = null,
    extraActions: List<TopBarAction> = emptyList(),
) {
    setContent {
        AppTopBar(title = title, onBack = onBack, rightAction = rightAction, extraActions = extraActions)
    }
}
