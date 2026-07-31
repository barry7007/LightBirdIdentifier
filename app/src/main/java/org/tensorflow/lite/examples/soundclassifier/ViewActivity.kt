package org.tensorflow.lite.examples.soundclassifier

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import org.tensorflow.lite.examples.soundclassifier.databinding.ActivityViewBinding
import org.tensorflow.lite.examples.soundclassifier.ui.BottomNavDestination
import org.tensorflow.lite.examples.soundclassifier.ui.CollectionEntry
import org.tensorflow.lite.examples.soundclassifier.ui.setAppBottomNav
import org.tensorflow.lite.examples.soundclassifier.ui.setAppTopBar
import org.tensorflow.lite.examples.soundclassifier.ui.setCollectionGrid
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.util.Locale


class ViewActivity : BaseActivity() {

    private lateinit var binding: ActivityViewBinding
    private lateinit var database: BirdDBHelper
    private lateinit var labelList: List<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewBinding.inflate(layoutInflater)
        database = BirdDBHelper.getInstance(this)
        setContentView(binding.root)

        binding.lightTopBar.setAppTopBar(
            title = getString(R.string.title_birds_heard),
            onBack = { finish() },
        )
        binding.bottomNav.setAppBottomNav(current = BottomNavDestination.COLLECTION) { destination ->
            when (destination) {
                BottomNavDestination.LISTEN -> startActivity(Intent(this, MainActivity::class.java))
                BottomNavDestination.COLLECTION -> {}
                BottomNavDestination.SETTINGS -> startActivity(Intent(this, SettingsActivity::class.java))
            }
        }

        loadLabels(this)
        renderCollection()
    }

    override fun onResume() {
        super.onResume()
        renderCollection()
    }

    private fun renderCollection() {
        // Condensed: one tile per species (its most confident detection), matching the
        // Collection-grid's one-tile-per-identified-species model.
        val entries = database.getAllBirdObservations(false)
            .sortedByDescending { it.millis }
            .map { obs ->
                CollectionEntry(
                    speciesIndex = obs.speciesId,
                    commonName = labelList[obs.speciesId].split("_").last(),
                    scientificName = labelList[obs.speciesId].split("_").first(),
                    millis = obs.millis,
                    latitude = obs.latitude,
                    longitude = obs.longitude,
                )
            }
        binding.gridContent.setCollectionGrid(
            entries = entries,
            onEntryClick = { entry ->
                startActivity(Intent(this, CollectionDetailActivity::class.java).apply {
                    putExtra(CollectionDetailActivity.EXTRA_SPECIES_INDEX, entry.speciesIndex)
                    putExtra(CollectionDetailActivity.EXTRA_COMMON_NAME, entry.commonName)
                    putExtra(CollectionDetailActivity.EXTRA_SCIENTIFIC_NAME, entry.scientificName)
                    putExtra(CollectionDetailActivity.EXTRA_MILLIS, entry.millis)
                    putExtra(CollectionDetailActivity.EXTRA_LATITUDE, entry.latitude)
                    putExtra(CollectionDetailActivity.EXTRA_LONGITUDE, entry.longitude)
                })
            },
            onDeleteConfirmed = { entry ->
                val deletedMillis = database.deleteEntriesForSpecies(entry.speciesIndex)
                deletedMillis.forEach { WavUtils.deleteWaveFile(it) }
                renderCollection()
            },
        )
    }

    /** Retrieve labels from "labels.txt" file */
    private fun loadLabels(context: Context) {
        val localeList = context.resources.configuration.locales
        var language = localeList.get(0).language

        if (language == "en") {
            val country = localeList.get(0).country
            language = when (country) {
                "GB" -> "en_uk"
                else -> "en"
            }
        } else if (language == "pt") {
            val country = localeList.get(0).country
            language = when (country) {
                "BR" -> "pt_BR"
                else -> "pt_PT"
            }
        } else if (language == "nb" || language == "nn") {
            language = "no"
        }

        var filename = "labels_${language}.txt"

        val assetManager = context.assets
        try {
            val mapList = assetManager.list("")?.toMutableList()
            if (mapList != null && !mapList.contains(filename)) {
                filename = "labels_en.txt"
            }
        } catch (ex: IOException) {
            ex.printStackTrace()
            filename = "labels_en.txt"
        }

        try {
            val reader = BufferedReader(InputStreamReader(context.assets.open(filename)))
            val wordList = mutableListOf<String>()
            reader.useLines { lines -> lines.forEach { wordList.add(it) } }
            labelList = wordList.map { it.toTitleCase() }
        } catch (e: IOException) {
            Log.e("ViewActivity", "Failed to read labels $filename: ${e.message}")
        }
    }

    private fun String.toTitleCase() =
        splitToSequence("_")
            .map { it.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() } }
            .joinToString("_")
            .trim()
}
