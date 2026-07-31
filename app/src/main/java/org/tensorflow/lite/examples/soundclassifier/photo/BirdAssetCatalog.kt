package org.tensorflow.lite.examples.soundclassifier.photo

import android.content.Context
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Lazily-loaded, index-aligned Macaulay Library asset IDs from the bundled `assets.txt`
 * (index-aligned with the model's label list: see SoundClassifier/ViewActivity/BirdInfoActivity,
 * which each keep their own copy of this same file for their own label-matching purposes).
 * Used by the Compose UI to look up a species photo without needing a SoundClassifier instance.
 */
object BirdAssetCatalog {
    @Volatile
    private var assetIds: List<String>? = null

    @Synchronized
    private fun load(context: Context): List<String> {
        assetIds?.let { return it }
        val loaded = BufferedReader(InputStreamReader(context.assets.open("assets.txt"))).useLines { lines ->
            lines.map { it.trim() }.toList()
        }
        assetIds = loaded
        return loaded
    }

    fun assetIdFor(context: Context, speciesIndex: Int): String? {
        val ids = load(context)
        return ids.getOrNull(speciesIndex)
    }
}
