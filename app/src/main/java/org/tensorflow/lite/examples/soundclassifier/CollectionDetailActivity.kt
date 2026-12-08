package org.tensorflow.lite.examples.soundclassifier

import android.os.Bundle
import org.tensorflow.lite.examples.soundclassifier.databinding.ActivityCollectionDetailBinding
import org.tensorflow.lite.examples.soundclassifier.ui.CollectionDetail
import org.tensorflow.lite.examples.soundclassifier.ui.setAppTopBar
import org.tensorflow.lite.examples.soundclassifier.ui.setCollectionDetail

class CollectionDetailActivity : BaseActivity() {

    private lateinit var binding: ActivityCollectionDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollectionDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val detail = CollectionDetail(
            speciesIndex = intent.getIntExtra(EXTRA_SPECIES_INDEX, 0),
            commonName = intent.getStringExtra(EXTRA_COMMON_NAME) ?: "",
            scientificName = intent.getStringExtra(EXTRA_SCIENTIFIC_NAME) ?: "",
            millis = intent.getLongExtra(EXTRA_MILLIS, 0L),
            latitude = intent.getFloatExtra(EXTRA_LATITUDE, 0f),
            longitude = intent.getFloatExtra(EXTRA_LONGITUDE, 0f),
        )

        binding.lightTopBar.setAppTopBar(
            title = detail.commonName,
            onBack = { finish() },
        )
        binding.detailContent.setCollectionDetail(
            detail = detail,
            onPlayRecording = if (WavUtils.hasWaveFile(detail.millis)) {
                { WavUtils.playWaveFile(this, detail.millis) }
            } else {
                null
            },
            onDeleteConfirmed = {
                val deletedMillis = BirdDBHelper.getInstance(this).deleteEntriesForSpecies(detail.speciesIndex)
                deletedMillis.forEach { WavUtils.deleteWaveFile(it) }
                finish()
            },
        )
    }

    companion object {
        const val EXTRA_SPECIES_INDEX = "species_index"
        const val EXTRA_COMMON_NAME = "common_name"
        const val EXTRA_SCIENTIFIC_NAME = "scientific_name"
        const val EXTRA_MILLIS = "millis"
        const val EXTRA_LATITUDE = "latitude"
        const val EXTRA_LONGITUDE = "longitude"
    }
}
