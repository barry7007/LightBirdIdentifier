package org.tensorflow.lite.examples.soundclassifier.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightTextInputEditor
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightThemeController
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import com.thelightphone.sdk.ui.defaultKeyboardOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.tensorflow.lite.examples.soundclassifier.R
import org.tensorflow.lite.examples.soundclassifier.location.GeocodingRepository
import org.tensorflow.lite.examples.soundclassifier.location.LocationResult

private sealed interface LocationSearchMode {
    data object Input : LocationSearchMode
    data class Results(val query: String, val results: List<LocationResult>) : LocationSearchMode
    data class Error(val query: String, val message: String) : LocationSearchMode
}

@Composable
fun LocationSearchScreen(onSelect: (LocationResult) -> Unit, onCancel: () -> Unit) {
    val colors by LightThemeController.colors.collectAsState()
    var mode by remember { mutableStateOf<LocationSearchMode>(LocationSearchMode.Input) }
    val textFieldState = rememberTextFieldState("")
    val keyboardOptionsFlow = remember { MutableStateFlow(defaultKeyboardOptions()) }
    val scope = rememberCoroutineScope()
    val notFoundMessage = stringResource(R.string.location_search_not_found)

    LightTheme(colors = colors) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            when (val m = mode) {
                is LocationSearchMode.Input -> {
                    LightTextInputEditor(
                        title = stringResource(R.string.location_search_title),
                        editorKey = "location-search",
                        keyboardOptionsFlow = keyboardOptionsFlow,
                        state = textFieldState,
                        onSubmit = { query ->
                            val text = query.toString()
                            scope.launch {
                                GeocodingRepository.searchLocations(text).fold(
                                    onSuccess = { results -> mode = LocationSearchMode.Results(text, results) },
                                    onFailure = { mode = LocationSearchMode.Error(text, notFoundMessage) },
                                )
                            }
                        },
                        onBack = onCancel,
                        submitIcon = LightIcons.SEARCH,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                is LocationSearchMode.Results -> {
                    LocationResultsList(
                        query = m.query,
                        results = m.results,
                        onSelect = onSelect,
                        onBack = { mode = LocationSearchMode.Input },
                    )
                }
                is LocationSearchMode.Error -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        LightTopBar(
                            leftButton = LightBarButton.LightIcon(
                                icon = LightIcons.BACK,
                                onClick = { mode = LocationSearchMode.Input },
                                contentDescription = stringResource(R.string.action_back),
                            ),
                            center = LightTopBarCenter.Text("\"${m.query}\""),
                        )
                        LightText(
                            text = m.message,
                            variant = LightTextVariant.Copy,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationResultsList(
    query: String,
    results: List<LocationResult>,
    onSelect: (LocationResult) -> Unit,
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LightTopBar(
            leftButton = LightBarButton.LightIcon(
                icon = LightIcons.BACK,
                onClick = onBack,
                contentDescription = stringResource(R.string.action_back),
            ),
            center = LightTopBarCenter.Text("\"$query\""),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            results.forEach { location ->
                LightText(
                    text = location.label,
                    variant = LightTextVariant.Heading,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .fuglClickable(onClick = { onSelect(location) })
                        .padding(vertical = 12.dp),
                )
            }
        }
    }
}

fun ComposeView.setLocationSearchScreen(onSelect: (LocationResult) -> Unit, onCancel: () -> Unit) {
    setContent { LocationSearchScreen(onSelect, onCancel) }
}
