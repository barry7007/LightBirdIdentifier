package org.tensorflow.lite.examples.soundclassifier.location

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.URLEncoder
import kotlin.text.Charsets.UTF_8

/**
 * A resolved place: [name] is the bare form for compact display, [label] is the fuller
 * "name, region, country" used in the disambiguation picker so same-named places (there are many
 * "Springfield"s) can be told apart. Mirrors light-sdk's weather-custom example, which uses the
 * same Open-Meteo geocoding endpoint for the same reason.
 */
data class LocationResult(
    val name: String,
    val label: String,
    val latitude: Double,
    val longitude: Double,
)

private const val NOMINATIM_USER_AGENT = "whoBIRD-LP3/1.0 (contact via https://github.com/woheller69/whoBIRD)"

object GeocodingRepository {
    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    @Serializable
    private data class GeocodingResponse(val results: List<GeocodingResult> = emptyList())

    @Serializable
    private data class GeocodingResult(
        val name: String,
        val latitude: Double,
        val longitude: Double,
        val country: String? = null,
        val admin1: String? = null,
    )

    class LocationNotFoundException : Exception("Location not found.")

    /** Resolves a search string to candidate places via Open-Meteo geocoding (no API key). */
    suspend fun searchLocations(query: String, count: Int = 5): Result<List<LocationResult>> = runCatching {
        val encoded = URLEncoder.encode(query.trim(), UTF_8.name())
        val response = client.get("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=$count")
        if (!response.status.isSuccess()) {
            throw IllegalStateException("Geocoding HTTP ${response.status.value}")
        }
        val geo: GeocodingResponse = response.body()
        if (geo.results.isEmpty()) throw LocationNotFoundException()
        geo.results.map { it.toLocationResult() }
    }

    private fun GeocodingResult.toLocationResult(): LocationResult {
        val region = listOfNotNull(admin1, country).joinToString(", ")
        return LocationResult(
            name = name,
            label = if (region.isEmpty()) name else "$name, $region",
            latitude = latitude,
            longitude = longitude,
        )
    }

    @Serializable
    private data class ReverseResponse(
        @SerialName("display_name") val displayName: String? = null,
        val address: ReverseAddress? = null,
    )

    @Serializable
    private data class ReverseAddress(
        val city: String? = null,
        val town: String? = null,
        val village: String? = null,
        val hamlet: String? = null,
        val municipality: String? = null,
        val county: String? = null,
        val country: String? = null,
    )

    /**
     * Resolves raw coordinates to a short place name via Nominatim/OpenStreetMap (no API key,
     * but usage-policy requires a descriptive User-Agent: no bulk/high-frequency use).
     */
    suspend fun reverseGeocode(latitude: Double, longitude: Double): String? = runCatching {
        val response = client.get(
            "https://nominatim.openstreetmap.org/reverse?format=json&lat=$latitude&lon=$longitude&zoom=10",
        ) {
            header(HttpHeaders.UserAgent, NOMINATIM_USER_AGENT)
        }
        if (!response.status.isSuccess()) return@runCatching null
        val result: ReverseResponse = response.body()
        val place = result.address?.let {
            it.city ?: it.town ?: it.village ?: it.hamlet ?: it.municipality ?: it.county
        }
        listOfNotNull(place, result.address?.country).joinToString(", ").ifBlank { null }
    }.getOrNull()
}
