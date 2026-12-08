package org.tensorflow.lite.examples.soundclassifier

import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.io.IOException
import java.math.BigInteger
import java.net.URL
import java.security.MessageDigest
import kotlin.concurrent.thread

/**
 * First-run download of the two BirdNET models, with progress the Compose download screen can
 * observe. Upstream's [Downloader.downloadModels] drives XML views directly, so it cannot feed
 * a Compose screen; this reuses its URLs, sizes and checksums and leaves that file alone.
 *
 * Each model is written to a `.part` file and only renamed into place once its checksum
 * matches, so [Downloader.checkModels] never sees a half-written model.
 */
object ModelDownload {
    sealed interface State {
        data object Idle : State
        data class Running(val percent: Int) : State
        data object Failed : State
        data object Done : State
    }

    private class Model(val url: String, val fileName: String, val md5s: Set<String>)

    private val models = listOf(
        Model(Downloader.model16URL, Downloader.modelFILE, setOf(Downloader.model16MD5, Downloader.model32MD5)),
        Model(Downloader.metaModelURL, Downloader.metaModelFILE, setOf(Downloader.metaModelMD5, Downloader.metaModelV1MD5)),
    )

    private val _state = MutableStateFlow<State>(State.Idle)
    val state: StateFlow<State> = _state

    fun start(context: Context) {
        if (_state.value is State.Running) return
        _state.value = State.Running(0)
        val dir = context.applicationContext.getDir("filesdir", Context.MODE_PRIVATE)
        thread(name = "model-download") {
            try {
                val total = Downloader.model16Size + Downloader.metaModelSize
                var done = 0L
                for (model in models) {
                    val target = File(dir, model.fileName)
                    if (target.exists() && md5(target) in model.md5s) {
                        done += target.length()
                        continue
                    }
                    val part = File(dir, model.fileName + ".part")
                    val connection = URL(model.url).openConnection().apply {
                        connectTimeout = 10_000
                        readTimeout = 15_000
                    }
                    connection.getInputStream().use { input ->
                        part.outputStream().use { output ->
                            val buffer = ByteArray(64 * 1024)
                            while (true) {
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                done += read
                                val percent = (done * 100 / total).toInt().coerceIn(0, 99)
                                if ((_state.value as? State.Running)?.percent != percent) {
                                    _state.value = State.Running(percent)
                                }
                            }
                        }
                    }
                    if (md5(part) !in model.md5s) {
                        part.delete()
                        throw IOException("Checksum mismatch for ${model.fileName}")
                    }
                    target.delete()
                    if (!part.renameTo(target)) throw IOException("Could not store ${model.fileName}")
                }
                _state.value = State.Done
            } catch (e: Exception) {
                Log.w("whoBIRD", "Model download failed", e)
                _state.value = State.Failed
            }
        }
    }

    /** Same formatting as [Downloader.checkModels], so the two always agree on a file. */
    private fun md5(file: File): String {
        val digest = MessageDigest.getInstance("MD5")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read == -1) break
                digest.update(buffer, 0, read)
            }
        }
        return BigInteger(1, digest.digest()).toString(16)
    }
}
