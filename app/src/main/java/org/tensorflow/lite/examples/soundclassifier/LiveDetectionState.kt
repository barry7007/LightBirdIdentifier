package org.tensorflow.lite.examples.soundclassifier

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.tensorflow.lite.examples.soundclassifier.location.GeocodingRepository

/** One qualifying live detection: mirrors what used to be written straight into a TextView. */
data class DetectionResult(
  val speciesIndex: Int,
  val commonName: String,
  val scientificName: String,
  val confidencePercent: Int,
  val detectedAtMillis: Long,
)

/**
 * Bridge between [SoundClassifier] (which owns the actual inference loop) and the Compose UI
 * (which just renders whatever's here). Replaces the old pattern of SoundClassifier reaching
 * directly into ActivityMainBinding's views.
 */
object LiveDetectionState {
  private val _primary = MutableStateFlow<DetectionResult?>(null)
  val primary: StateFlow<DetectionResult?> = _primary.asStateFlow()

  private val _secondary = MutableStateFlow<DetectionResult?>(null)
  val secondary: StateFlow<DetectionResult?> = _secondary.asStateFlow()

  private val _locationText = MutableStateFlow<String?>(null)
  val locationText: StateFlow<String?> = _locationText.asStateFlow()

  /** Nearest place name: either the manually-chosen name, or reverse-geocoded from live GPS. */
  private val _placeName = MutableStateFlow<String?>(null)
  val placeName: StateFlow<String?> = _placeName.asStateFlow()

  /** True once the user pauses listening (audio capture keeps running; inference does not). */
  private val _isPaused = MutableStateFlow(false)
  val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

  private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
  private var reverseGeocodeJob: Job? = null

  fun setPrimary(result: DetectionResult?) {
    _primary.value = result
  }

  fun setSecondary(result: DetectionResult?) {
    _secondary.value = result
  }

  fun setLocationText(text: String) {
    _locationText.value = text
  }

  fun setPaused(paused: Boolean) {
    _isPaused.value = paused
  }

  /** Manual mode: the name is already known from the search the user did: no network needed. */
  @JvmStatic
  fun setManualPlaceName(name: String?) {
    reverseGeocodeJob?.cancel()
    _placeName.value = name
  }

  /**
   * Automatic mode: resolves live GPS coordinates to a place name. Callers (LocationHelper)
   * already only invoke this when the rounded (~1km) coordinate has actually changed, so this
   * naturally stays well within Nominatim's usage-policy request rate without extra throttling
   * here.
   */
  @JvmStatic
  fun updatePlaceNameFromCoordinates(latitude: Double, longitude: Double) {
    reverseGeocodeJob?.cancel()
    reverseGeocodeJob = scope.launch {
      val name = GeocodingRepository.reverseGeocode(latitude, longitude)
      _placeName.value = name
    }
  }
}
