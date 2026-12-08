package org.tensorflow.lite.examples.soundclassifier.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightThemeController
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import org.tensorflow.lite.examples.soundclassifier.ModelDownload
import org.tensorflow.lite.examples.soundclassifier.R

/**
 * First-run screen: one line of explanation and one action. While the models download the
 * action is replaced by a percentage, and the app moves on by itself when they are in place.
 */
@Composable
fun DownloadScreen(onDownload: () -> Unit, onDone: () -> Unit) {
    val colors by LightThemeController.colors.collectAsState()
    val state by ModelDownload.state.collectAsState()

    LaunchedEffect(state) {
        if (state == ModelDownload.State.Done) onDone()
    }

    ChirpTheme(colors = colors) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .systemBarsPadding(),
        ) {
            LightTopBar(center = LightTopBarCenter.Text(stringResource(R.string.app_name)))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                LightText(
                    text = stringResource(R.string.download_model_text),
                    variant = LightTextVariant.Copy,
                    align = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(32.dp))
                when (val s = state) {
                    is ModelDownload.State.Running, ModelDownload.State.Done -> LightText(
                        text = "${(s as? ModelDownload.State.Running)?.percent ?: 100}%",
                        variant = LightTextVariant.Heading,
                    )
                    else -> {
                        if (s == ModelDownload.State.Failed) {
                            LightText(
                                text = stringResource(R.string.error_download),
                                variant = LightTextVariant.Fine,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        LightText(
                            text = stringResource(R.string.download_model),
                            variant = LightTextVariant.Heading,
                            underline = true,
                            modifier = Modifier
                                .fuglClickable(onClick = onDownload)
                                .padding(12.dp),
                        )
                    }
                }
            }
        }
    }
}

fun ComposeView.setDownloadScreen(onDownload: () -> Unit, onDone: () -> Unit) {
    setContent { DownloadScreen(onDownload, onDone) }
}
