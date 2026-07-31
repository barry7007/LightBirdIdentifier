package org.tensorflow.lite.examples.soundclassifier

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import org.tensorflow.lite.examples.soundclassifier.databinding.ActivityLocationSearchBinding
import org.tensorflow.lite.examples.soundclassifier.ui.setLocationSearchScreen

class LocationSearchActivity : BaseActivity() {

    private lateinit var binding: ActivityLocationSearchBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLocationSearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.locationSearchContent.setLocationSearchScreen(
            onSelect = { location ->
                setResult(
                    Activity.RESULT_OK,
                    Intent().apply {
                        putExtra(EXTRA_NAME, location.name)
                        putExtra(EXTRA_LABEL, location.label)
                        putExtra(EXTRA_LATITUDE, location.latitude)
                        putExtra(EXTRA_LONGITUDE, location.longitude)
                    },
                )
                finish()
            },
            onCancel = {
                setResult(Activity.RESULT_CANCELED)
                finish()
            },
        )
    }

    companion object {
        const val EXTRA_NAME = "name"
        const val EXTRA_LABEL = "label"
        const val EXTRA_LATITUDE = "latitude"
        const val EXTRA_LONGITUDE = "longitude"
    }
}
