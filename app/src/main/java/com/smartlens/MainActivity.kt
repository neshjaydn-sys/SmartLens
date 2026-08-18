package com.smartlens

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.smartlens.core.common.SharedContent
import com.smartlens.presentation.MainApp
import com.smartlens.presentation.theme.SmartLensTheme
import com.smartlens.data.camera.CameraManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var cameraManager: CameraManager

    private var sharedContent by mutableStateOf<SharedContent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        sharedContent = handleIntent(intent)

        setContent {
            MainApp(
                cameraManager = cameraManager,
                sharedContent = sharedContent,
                onSharedContentConsumed = { sharedContent = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        sharedContent = handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?): SharedContent? {
        if (intent?.action != Intent.ACTION_SEND) return null

        if (intent.type?.startsWith("text/") == true) {
            val content = intent.getStringExtra(Intent.EXTRA_TEXT) ?: intent.getStringExtra(Intent.EXTRA_SUBJECT)
            if (content != null) {
                val type = if (content.startsWith("http")) "URL" else "MESSAGE"
                return SharedContent(content, type)
            }
        } else if (intent.type?.startsWith("image/") == true) {
            val imageUri = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
            if (imageUri != null) {
                return SharedContent(imageUri.toString(), "IMAGE")
            }
        }
        
        return null
    }
}
