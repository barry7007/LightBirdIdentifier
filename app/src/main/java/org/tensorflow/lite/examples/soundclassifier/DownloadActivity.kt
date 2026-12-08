package org.tensorflow.lite.examples.soundclassifier

import android.content.Intent
import android.os.Bundle
import androidx.compose.ui.platform.ComposeView
import org.tensorflow.lite.examples.soundclassifier.ui.setDownloadScreen

class DownloadActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(
            ComposeView(this).apply {
                setDownloadScreen(
                    onDownload = { ModelDownload.start(this@DownloadActivity) },
                    onDone = ::startMain,
                )
            },
        )
    }

    override fun onResume() {
        super.onResume()
        if (Downloader.checkModels(this)) startMain()
    }

    private fun startMain() {
        if (isFinishing) return
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
