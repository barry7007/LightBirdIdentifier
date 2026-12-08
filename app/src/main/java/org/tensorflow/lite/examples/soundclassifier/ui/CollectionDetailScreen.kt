package org.tensorflow.lite.examples.soundclassifier.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.thelightphone.sdk.ui.LightIcon
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightThemeController
import org.tensorflow.lite.examples.soundclassifier.R
import org.tensorflow.lite.examples.soundclassifier.location.GeocodingRepository
import org.tensorflow.lite.examples.soundclassifier.photo.BirdAssetCatalog
import org.tensorflow.lite.examples.soundclassifier.photo.SpeciesPhoto
import org.tensorflow.lite.examples.soundclassifier.photo.SpeciesPhotoRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CollectionDetail(
    val speciesIndex: Int,
    val commonName: String,
    val scientificName: String,
    val millis: Long,
    val latitude: Float,
    val longitude: Float,
)

@Composable
fun CollectionDetailScreen(
    detail: CollectionDetail,
    onPlayRecording: (() -> Unit)?,
    onDeleteConfirmed: () -> Unit,
) {
    val colors by LightThemeController.colors.collectAsState()
    val context = LocalContext.current
    var showDeleteMenu by remember { mutableStateOf(false) }
    val photo by produceState<SpeciesPhoto?>(initialValue = null, key1 = detail.speciesIndex) {
        val assetId = BirdAssetCatalog.assetIdFor(context, detail.speciesIndex)
        value = assetId?.let { SpeciesPhotoRepository.getPhoto(context, it) }
    }
    val placeName by produceState<String?>(initialValue = null, key1 = detail.latitude, key2 = detail.longitude) {
        value = GeocodingRepository.reverseGeocode(detail.latitude.toDouble(), detail.longitude.toDouble())
    }

    GrayscaleFilterEffect(active = photo != null)

    ChirpTheme(colors = colors) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(220.dp)) {
                if (photo != null) {
                    AsyncImage(
                        model = photo!!.file,
                        contentDescription = detail.commonName,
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
                LightText(text = detail.commonName, variant = LightTextVariant.Subtitle)
                LightText(text = detail.scientificName, variant = LightTextVariant.Subheading)
                LightText(text = stringResource(R.string.seen_date, formatSeenDate(detail.millis)), variant = LightTextVariant.Detail)
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                ThinDivider()
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                val locationValue = placeName?.let { "$it\n${formatLocation(detail.latitude, detail.longitude)}" }
                    ?: formatLocation(detail.latitude, detail.longitude)
                InfoSectionPublic(label = stringResource(R.string.info_location), value = locationValue)
                photo?.credit?.let { credit ->
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
                    InfoSectionPublic(label = stringResource(R.string.info_photo), value = credit)
                }

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))
                ThinDivider()
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                // Null when this bird has no saved clip ("Save recordings" was off when it was
                // heard): a play row that does nothing is worse than no row.
                if (onPlayRecording != null) {
                    ActionRow(icon = LightIcons.PLAY, label = stringResource(R.string.action_play_recording), onClick = onPlayRecording)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                }
                ActionRow(icon = LightIcons.TRASH, label = stringResource(R.string.action_delete), onClick = { showDeleteMenu = true })
            }
        }

        if (showDeleteMenu) {
            FullScreenOptionMenu(
                options = listOf(
                    MenuOption(stringResource(R.string.action_delete)) {
                        showDeleteMenu = false
                        onDeleteConfirmed()
                    },
                ),
                onDismiss = { showDeleteMenu = false },
            )
        }
    }
}

@Composable
private fun ActionRow(icon: com.thelightphone.sdk.ui.LightIconConfiguration, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().fuglClickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LightIcon(icon = icon, size = 2f)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
        LightText(text = label, variant = LightTextVariant.Paragraph)
    }
}

@Composable
private fun InfoSectionPublic(label: String, value: String) {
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

private fun formatSeenDate(millis: Long): String =
    SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(millis))

private fun formatLocation(latitude: Float, longitude: Float): String =
    "%.2f, %.2f".format(latitude, longitude)

fun ComposeView.setCollectionDetail(
    detail: CollectionDetail,
    onPlayRecording: (() -> Unit)?,
    onDeleteConfirmed: () -> Unit,
) {
    setContent { CollectionDetailScreen(detail, onPlayRecording, onDeleteConfirmed) }
}
