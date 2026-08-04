package org.tensorflow.lite.examples.soundclassifier.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.thelightphone.sdk.ui.LightIcon
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightThemeController
import org.tensorflow.lite.examples.soundclassifier.DetectionResult
import org.tensorflow.lite.examples.soundclassifier.LiveDetectionState
import org.tensorflow.lite.examples.soundclassifier.R
import org.tensorflow.lite.examples.soundclassifier.photo.BirdAssetCatalog
import org.tensorflow.lite.examples.soundclassifier.photo.SpeciesPhoto
import org.tensorflow.lite.examples.soundclassifier.photo.SpeciesPhotoRepository

@Composable
fun MainScreenContent() {
    val colors by LightThemeController.colors.collectAsState()
    val primary by LiveDetectionState.primary.collectAsState()
    val secondary by LiveDetectionState.secondary.collectAsState()
    val locationText by LiveDetectionState.locationText.collectAsState()
    val placeName by LiveDetectionState.placeName.collectAsState()
    val isPaused by LiveDetectionState.isPaused.collectAsState()
    var primaryHasPhoto by remember { mutableStateOf(false) }
    var secondaryHasPhoto by remember { mutableStateOf(false) }

    GrayscaleFilterEffect(active = primaryHasPhoto || secondaryHasPhoto)

    LightTheme(colors = colors) {
        if (primary == null && secondary == null) {
            IdleState(isPaused = isPaused, locationText = locationText, placeName = placeName)
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                primary?.let { ResultBlock(it, locationText, placeName, onPhotoAvailable = { primaryHasPhoto = it }) }
                if (primary != null && secondary != null) {
                    ThinDivider()
                }
                secondary?.let { ResultBlock(it, locationText, placeName, onPhotoAvailable = { secondaryHasPhoto = it }) }
            }
        }
    }
}

@Composable
private fun IdleState(isPaused: Boolean, locationText: String?, placeName: String?) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        LightIcon(
            icon = LightIcons.MICROPHONE,
            size = 10f,
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))
        LightText(
            text = stringResource(if (isPaused) R.string.paused_status else R.string.listening_status),
            variant = LightTextVariant.Heading,
            align = TextAlign.Center,
        )
        if (placeName != null) {
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
            LightText(
                text = placeName,
                variant = LightTextVariant.Fine,
                align = TextAlign.Center,
            )
        }
        if (locationText != null) {
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
            LightText(
                text = locationText,
                variant = LightTextVariant.Fine,
                align = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ResultBlock(result: DetectionResult, locationText: String?, placeName: String?, onPhotoAvailable: (Boolean) -> Unit) {
    val context = LocalContext.current
    val photo by produceState<SpeciesPhoto?>(initialValue = null, key1 = result.speciesIndex) {
        val assetId = BirdAssetCatalog.assetIdFor(context, result.speciesIndex)
        value = assetId?.let { SpeciesPhotoRepository.getPhoto(context, it) }
    }
    LaunchedEffect(photo) { onPhotoAvailable(photo != null) }
    DisposableEffect(Unit) { onDispose { onPhotoAvailable(false) } }

    Column(modifier = Modifier.fillMaxWidth()) {
        // 176dp, not 220: the match label needs its own line (see below), and at 220 the
        // photo left too little room above the bottom bar — the scientific name fell off
        // the first screen. Trimming the photo keeps percentage, common and scientific
        // name all visible without scrolling.
        Box(modifier = Modifier.fillMaxWidth().height(176.dp)) {
            if (photo != null) {
                AsyncImage(
                    model = photo!!.file,
                    contentDescription = result.commonName,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color(0xFF1A1A1A)),
                    contentAlignment = Alignment.Center,
                ) {
                    LightIcon(icon = LightIcons.MICROPHONE, size = 6f)
                }
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            // The match label gets its own line above the name, following the same
            // label-above-value shape as InfoSection below. It used to sit in a Box with
            // align(TopEnd), where nothing reserved space for it and a long common name ran
            // underneath it. Putting it beside the name in a Row fixes the overlap but costs
            // the title the width it needs — "Eurasian Blackbird" then wraps to two lines and
            // the second one collides with the bottom bar. Off its own line, the title keeps
            // the full width and stays on one line.
            LightText(
                text = stringResource(R.string.confidence_match, result.confidencePercent),
                variant = LightTextVariant.Detail,
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
            LightText(text = result.commonName, variant = LightTextVariant.Subtitle)
            LightText(text = result.scientificName, variant = LightTextVariant.Subheading)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
            ThinDivider()
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

            InfoSection(label = stringResource(R.string.info_heard), value = formatHeardTime(result.detectedAtMillis))
            if (locationText != null) {
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
                val locationValue = if (placeName != null) "$placeName\n$locationText" else locationText
                InfoSection(label = stringResource(R.string.info_location), value = locationValue)
            }
            photo?.credit?.let { credit ->
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
                InfoSection(label = stringResource(R.string.info_photo), value = credit)
            }
        }
    }
}

@Composable
private fun InfoSection(label: String, value: String) {
    Column {
        LightText(text = label, variant = LightTextVariant.Superfine)
        LightText(text = value, variant = LightTextVariant.Paragraph)
    }
}

@Composable
private fun ThinDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color(0x33FFFFFF)),
    )
}

private fun formatHeardTime(millis: Long): String {
    if (millis == 0L) return "just now"
    val formatter = java.text.SimpleDateFormat("MMM d, HH:mm", java.util.Locale.getDefault())
    return formatter.format(java.util.Date(millis))
}

fun ComposeView.setMainScreenContent() {
    setContent { MainScreenContent() }
}
