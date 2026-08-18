package com.smartlens.data.intelligence

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.smartlens.domain.intelligence.ImageExtractor
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class MlKitImageExtractor @Inject constructor(
    @ApplicationContext private val context: Context
) : ImageExtractor {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    override suspend fun extractText(uri: Uri): Result<String> {
        return try {
            val image = InputImage.fromFilePath(context, uri)
            val visionText = recognizer.process(image).await()
            if (visionText.text.isBlank()) {
                Result.failure(Exception("No text found in image"))
            } else {
                Result.success(visionText.text)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
