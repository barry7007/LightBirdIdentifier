package org.tensorflow.lite.examples.soundclassifier.photo

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException

/**
 * A cached color photo (+ photographer credit) for one species, sourced from Macaulay Library
 * (Cornell Lab of Ornithology): the same source whoBIRD's bundled `assets.txt` asset IDs already
 * point at, just fetched as a raw image instead of rendered through their embed webpage.
 */
data class SpeciesPhoto(val file: File, val credit: String?)

/**
 * Fetches and disk-caches a species photo keyed by its Macaulay Library asset ID (from
 * `assets.txt`, index-aligned with the label list). Cache is global per asset ID, not per
 * observation: there are only ~6522 possible species, so this fills in lazily as species are
 * actually encountered rather than ever needing to store an image per individual detection.
 *
 * These are individually-copyrighted contributor photos (confirmed via the embed page's
 * `© <photographer>` metadata), not blanket-licensed like the BirdNET model: so the credit line
 * is fetched and cached alongside the image and should be shown with it.
 */
object SpeciesPhotoRepository {
    private const val TAG = "SpeciesPhotoRepository"
    private const val NO_ASSET = "NO_ASSET"
    private const val IMAGE_SIZE = 1200
    private val client = OkHttpClient()
    private val creditRegex = Regex("""name="description" content="([^"]+)"""")

    suspend fun getPhoto(context: Context, assetId: String): SpeciesPhoto? {
        if (assetId.isBlank() || assetId == NO_ASSET) return null
        return withContext(Dispatchers.IO) {
            val cacheDir = File(context.filesDir, "species_photos").apply { mkdirs() }
            val imageFile = File(cacheDir, "$assetId.jpg")
            val creditFile = File(cacheDir, "$assetId.credit.txt")

            if (!imageFile.exists() && !fetchImage(assetId, imageFile)) {
                return@withContext null
            }
            if (!creditFile.exists()) {
                fetchCredit(assetId)?.let { creditFile.writeText(it) }
            }
            val credit = creditFile.takeIf { it.exists() }?.readText()?.ifBlank { null }
            SpeciesPhoto(imageFile, credit)
        }
    }

    private fun fetchImage(assetId: String, dest: File): Boolean {
        val url = "https://cdn.download.ams.birds.cornell.edu/api/v2/asset/$assetId/$IMAGE_SIZE"
        return try {
            client.newCall(Request.Builder().url(url).build()).execute().use { response ->
                val body = response.body
                if (!response.isSuccessful || body == null) {
                    Log.w(TAG, "Photo fetch failed for $assetId: HTTP ${response.code}")
                    return false
                }
                dest.outputStream().use { out -> body.byteStream().copyTo(out) }
                true
            }
        } catch (e: IOException) {
            Log.w(TAG, "Photo fetch failed for $assetId", e)
            false
        }
    }

    private fun fetchCredit(assetId: String): String? {
        val url = "https://macaulaylibrary.org/asset/$assetId/embed"
        return try {
            client.newCall(Request.Builder().url(url).build()).execute().use { response ->
                if (!response.isSuccessful) return null
                val html = response.body?.string() ?: return null
                parseCredit(html)
            }
        } catch (e: IOException) {
            Log.w(TAG, "Credit fetch failed for $assetId", e)
            null
        }
    }

    /**
     * The embed page's meta description looks like:
     * "Macaulay Library ML38312361; Rufous-faced Warbler; Abroscopus albogularis; © Ed Thomas; Nantou County, Taiwan; 02 May 2016"
     *: pull out just the "© <photographer>" segment.
     */
    private fun parseCredit(html: String): String? {
        val content = creditRegex.find(html)?.groupValues?.get(1) ?: return null
        return content.split(";")
            .map { it.trim() }
            .firstOrNull { it.startsWith("©") }
            ?.let { "$it · Macaulay Library" }
    }
}
