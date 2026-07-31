package org.tensorflow.lite.examples.soundclassifier.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
import org.tensorflow.lite.examples.soundclassifier.R
import org.tensorflow.lite.examples.soundclassifier.photo.BirdAssetCatalog
import org.tensorflow.lite.examples.soundclassifier.photo.SpeciesPhoto
import org.tensorflow.lite.examples.soundclassifier.photo.SpeciesPhotoRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** One species tile in the Collection grid: mirrors Botany's grid entry exactly. */
data class CollectionEntry(
    val speciesIndex: Int,
    val commonName: String,
    val scientificName: String,
    val millis: Long,
    val latitude: Float,
    val longitude: Float,
)

@Composable
fun CollectionGridScreen(
    entries: List<CollectionEntry>,
    onEntryClick: (CollectionEntry) -> Unit,
    onDeleteConfirmed: (CollectionEntry) -> Unit,
) {
    val colors by LightThemeController.colors.collectAsState()
    var pendingDelete by remember { mutableStateOf<CollectionEntry?>(null) }
    var visiblePhotoCount by remember { mutableIntStateOf(0) }

    GrayscaleFilterEffect(active = visiblePhotoCount > 0)

    LightTheme(colors = colors) {
        if (entries.isEmpty()) {
            EmptyCollectionState()
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(entries) { entry ->
                    CollectionTile(
                        entry,
                        onClick = { onEntryClick(entry) },
                        onLongClick = { pendingDelete = entry },
                        onPhotoAvailableChanged = { hasPhoto ->
                            visiblePhotoCount += if (hasPhoto) 1 else -1
                        },
                    )
                }
            }
        }

        val toDelete = pendingDelete
        if (toDelete != null) {
            FullScreenOptionMenu(
                options = listOf(
                    MenuOption(stringResource(R.string.action_delete)) {
                        onDeleteConfirmed(toDelete)
                        pendingDelete = null
                    },
                ),
                onDismiss = { pendingDelete = null },
            )
        }
    }
}

@Composable
private fun EmptyCollectionState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        LightText(
            text = stringResource(R.string.collection_empty_title),
            variant = LightTextVariant.Heading,
            align = TextAlign.Center,
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
        LightText(
            text = stringResource(R.string.collection_empty_subtitle),
            variant = LightTextVariant.Fine,
            align = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp),
        )
    }
}

@Composable
private fun CollectionTile(
    entry: CollectionEntry,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onPhotoAvailableChanged: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val photo by produceState<SpeciesPhoto?>(initialValue = null, key1 = entry.speciesIndex) {
        val assetId = BirdAssetCatalog.assetIdFor(context, entry.speciesIndex)
        value = assetId?.let { SpeciesPhotoRepository.getPhoto(context, it) }
    }
    var notifiedAvailable by remember { mutableStateOf(false) }
    LaunchedEffect(photo) {
        val hasPhoto = photo != null
        if (hasPhoto != notifiedAvailable) {
            onPhotoAvailableChanged(hasPhoto)
            notifiedAvailable = hasPhoto
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            if (notifiedAvailable) {
                onPhotoAvailableChanged(false)
                notifiedAvailable = false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .fuglCombinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        if (photo != null) {
            AsyncImage(
                model = photo!!.file,
                contentDescription = entry.commonName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Box(
                modifier = Modifier.fillMaxSize().background(Color(0xFF1A1A1A)),
                contentAlignment = Alignment.Center,
            ) {
                LightIcon(icon = LightIcons.MICROPHONE, size = 3f)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xCC000000)),
                    ),
                )
                .padding(12.dp),
        ) {
            Column {
                LightText(text = entry.commonName, variant = LightTextVariant.Detail)
                LightText(text = formatTileDate(entry.millis), variant = LightTextVariant.Superfine)
            }
        }
    }
}

private fun formatTileDate(millis: Long): String =
    SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(millis))

fun ComposeView.setCollectionGrid(
    entries: List<CollectionEntry>,
    onEntryClick: (CollectionEntry) -> Unit,
    onDeleteConfirmed: (CollectionEntry) -> Unit,
) {
    setContent { CollectionGridScreen(entries, onEntryClick, onDeleteConfirmed) }
}
