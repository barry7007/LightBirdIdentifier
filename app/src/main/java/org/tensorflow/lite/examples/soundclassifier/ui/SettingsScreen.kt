package org.tensorflow.lite.examples.soundclassifier.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightThemeController
import org.tensorflow.lite.examples.soundclassifier.R

data class SettingsState(
    val locationSummary: String,
    val isManualLocation: Boolean,
    val thresholdPercent: Int,
    val saveRecordingsEnabled: Boolean,
    val recordingsStorageSummary: String,
    /** Null hides the row: colour needs an adb grant this install does not have. */
    val colourPhotosEnabled: Boolean? = null,
)

@Composable
fun SettingsScreen(
    state: SettingsState,
    onLocationClick: () -> Unit,
    onUseAutomaticGps: () -> Unit,
    onThresholdChange: (Int) -> Unit,
    onToggleSaveRecordings: () -> Unit,
    onConfirmClearRecordings: () -> Unit,
    onToggleColourPhotos: () -> Unit,
) {
    val colors by LightThemeController.colors.collectAsState()
    var showLocationMenu by remember { mutableStateOf(false) }
    var showClearRecordingsMenu by remember { mutableStateOf(false) }

    ChirpTheme(colors = colors) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            SettingsRow(
                label = stringResource(R.string.settings_location_label),
                value = state.locationSummary,
                description = stringResource(R.string.settings_location_description),
                onClick = onLocationClick,
                onLongClick = if (state.isManualLocation) {
                    { showLocationMenu = true }
                } else {
                    null
                },
            )
            SettingsDivider()

            SettingsHeader(label = stringResource(R.string.settings_threshold_label))
            LightText(text = "${state.thresholdPercent}%", variant = LightTextVariant.Subtitle)
            var sliderValue by remember(state.thresholdPercent) { mutableFloatStateOf(state.thresholdPercent.toFloat()) }
            Slider(
                value = sliderValue,
                onValueChange = { sliderValue = it },
                onValueChangeFinished = { onThresholdChange(sliderValue.toInt()) },
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = colors.content,
                    activeTrackColor = colors.content,
                    inactiveTrackColor = colors.contentSecondary,
                ),
            )
            LightText(
                text = stringResource(R.string.settings_threshold_description),
                variant = LightTextVariant.Detail,
                lighten = true,
            )
            SettingsDivider()

            SettingsRow(
                label = stringResource(R.string.settings_save_recordings_label),
                value = stringResource(if (state.saveRecordingsEnabled) R.string.value_on else R.string.value_off),
                description = stringResource(R.string.settings_save_recordings_description),
                onClick = onToggleSaveRecordings,
            )
            SettingsDivider()

            SettingsRow(
                label = stringResource(R.string.settings_recordings_label),
                value = state.recordingsStorageSummary,
                description = stringResource(R.string.settings_recordings_description),
                onClick = { showClearRecordingsMenu = true },
            )
            if (state.colourPhotosEnabled != null) {
                SettingsDivider()

                SettingsRow(
                    label = stringResource(R.string.settings_colour_photos_label),
                    value = stringResource(if (state.colourPhotosEnabled) R.string.value_on else R.string.value_off),
                    description = stringResource(R.string.settings_colour_photos_description),
                    onClick = onToggleColourPhotos,
                )
            }
        }

        if (showLocationMenu) {
            FullScreenOptionMenu(
                options = listOf(
                    MenuOption(stringResource(R.string.dialog_use_gps_instead)) {
                        onUseAutomaticGps()
                        showLocationMenu = false
                    },
                ),
                onDismiss = { showLocationMenu = false },
            )
        }

        if (showClearRecordingsMenu) {
            FullScreenOptionMenu(
                options = listOf(
                    MenuOption(stringResource(R.string.action_delete_all_recordings)) {
                        onConfirmClearRecordings()
                        showClearRecordingsMenu = false
                    },
                ),
                onDismiss = { showClearRecordingsMenu = false },
            )
        }
    }
}

@Composable
private fun SettingsHeader(label: String) {
    LightText(text = label, variant = LightTextVariant.Superfine)
}

@Composable
private fun SettingsRow(
    label: String,
    value: String,
    description: String?,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fuglCombinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        SettingsHeader(label)
        LightText(text = value, variant = LightTextVariant.Subtitle)
        if (description != null) {
            LightText(text = description, variant = LightTextVariant.Detail, lighten = true)
        }
    }
}

@Composable
private fun SettingsDivider() {
    Box(modifier = Modifier.height(24.dp))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color(0x33FFFFFF)),
    )
    Box(modifier = Modifier.height(24.dp))
}

fun ComposeView.setSettingsScreen(
    state: SettingsState,
    onLocationClick: () -> Unit,
    onUseAutomaticGps: () -> Unit,
    onThresholdChange: (Int) -> Unit,
    onToggleSaveRecordings: () -> Unit,
    onConfirmClearRecordings: () -> Unit,
    onToggleColourPhotos: () -> Unit,
) {
    setContent {
        SettingsScreen(state, onLocationClick, onUseAutomaticGps, onThresholdChange, onToggleSaveRecordings, onConfirmClearRecordings, onToggleColourPhotos)
    }
}
