package org.tensorflow.lite.examples.soundclassifier

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings as AndroidSettings
import androidx.activity.result.contract.ActivityResultContracts
import androidx.preference.PreferenceManager
import org.tensorflow.lite.examples.soundclassifier.databinding.ActivitySettingsBinding
import org.tensorflow.lite.examples.soundclassifier.ui.BottomNavDestination
import org.tensorflow.lite.examples.soundclassifier.ui.SettingsState
import org.tensorflow.lite.examples.soundclassifier.ui.setAppBottomNav
import org.tensorflow.lite.examples.soundclassifier.ui.setAppTopBar
import org.tensorflow.lite.examples.soundclassifier.ui.setSettingsScreen

class SettingsActivity : BaseActivity() {

    private lateinit var binding: ActivitySettingsBinding

    private val locationSearchLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data ?: return@registerForActivityResult
            val label = data.getStringExtra(LocationSearchActivity.EXTRA_LABEL) ?: return@registerForActivityResult
            val latitude = data.getDoubleExtra(LocationSearchActivity.EXTRA_LATITUDE, 0.0)
            val longitude = data.getDoubleExtra(LocationSearchActivity.EXTRA_LONGITUDE, 0.0)
            val sharedPref = PreferenceManager.getDefaultSharedPreferences(this)
            sharedPref.edit()
                .putBoolean("manual_location", true)
                .putString("manual_location_value", "$latitude/$longitude")
                .putString("manual_location_name", label)
                .apply()
            renderSettings()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.lightTopBar.setAppTopBar(title = getString(R.string.title_settings), onBack = { finish() })
        binding.bottomNav.setAppBottomNav(current = BottomNavDestination.SETTINGS) { destination ->
            when (destination) {
                BottomNavDestination.LISTEN -> startActivity(Intent(this, MainActivity::class.java))
                BottomNavDestination.COLLECTION -> startActivity(Intent(this, ViewActivity::class.java))
                BottomNavDestination.SETTINGS -> {}
            }
        }
        renderSettings()
    }

    override fun onResume() {
        super.onResume()
        renderSettings()
    }

    private fun renderSettings() {
        val sharedPref = PreferenceManager.getDefaultSharedPreferences(this)
        val manualLocation = sharedPref.getBoolean("manual_location", false)
        val locationSummary = if (manualLocation) {
            sharedPref.getString("manual_location_name", null) ?: getString(R.string.automatic_gps)
        } else {
            getString(R.string.automatic_gps)
        }
        val saveRecordingsEnabled = sharedPref.getBoolean("write_wav", false)
        val state = SettingsState(
            locationSummary = locationSummary,
            isManualLocation = manualLocation,
            thresholdPercent = sharedPref.getInt("model_threshold", 30),
            saveRecordingsEnabled = saveRecordingsEnabled,
            recordingsStorageSummary = formatStorage(WavUtils.getTotalRecordingsSize()),
        )
        binding.settingsContent.setSettingsScreen(
            state = state,
            onLocationClick = { locationSearchLauncher.launch(Intent(this, LocationSearchActivity::class.java)) },
            onUseAutomaticGps = {
                sharedPref.edit().putBoolean("manual_location", false).apply()
                renderSettings()
            },
            onThresholdChange = { percent ->
                sharedPref.edit().putInt("model_threshold", percent).apply()
                renderSettings()
            },
            onToggleSaveRecordings = {
                sharedPref.edit().putBoolean("write_wav", !saveRecordingsEnabled).apply()
                renderSettings()
            },
            onConfirmClearRecordings = {
                WavUtils.clearAllRecordings()
                renderSettings()
            },
            onLanguageClick = { openLanguageSettings() },
        )
    }

    private fun openLanguageSettings() {
        val intent = Intent(AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS)
        intent.addCategory(Intent.CATEGORY_DEFAULT)
        intent.data = Uri.parse("package:$packageName")
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY)
        intent.addFlags(Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)
        startActivity(intent)
    }

    private fun formatStorage(bytes: Long): String {
        if (bytes <= 0) return getString(R.string.storage_none)
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb < 0.1) "< 0.1 MB" else "%.1f MB".format(mb)
    }
}
