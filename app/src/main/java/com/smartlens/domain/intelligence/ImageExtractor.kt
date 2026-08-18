package com.smartlens.domain.intelligence

import android.net.Uri

interface ImageExtractor {
    suspend fun extractText(uri: Uri): Result<String>
}
