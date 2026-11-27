package com.example.service

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * On-device ML Kit Text Recognition (OCR) to read ingredient labels
 * from back-of-pack Indian food photos with zero API keys and zero cost.
 */
object IngredientOcrProcessor {

    suspend fun extractTextFromUri(context: Context, uri: Uri): Result<String> {
        val inputImage = runCatching {
            InputImage.fromFilePath(context, uri)
        }.getOrElse { return Result.failure(it) }

        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        return suspendCancellableCoroutine { cont ->
            recognizer.process(inputImage)
                .addOnSuccessListener { visionText ->
                    recognizer.close()
                    val cleaned = visionText.text
                        .replace("\n", ", ")
                        .replace(Regex("\\s+"), " ")
                        .trim()
                    if (cont.isActive) {
                        cont.resume(Result.success(cleaned))
                    }
                }
                .addOnFailureListener { error ->
                    recognizer.close()
                    if (cont.isActive) {
                        cont.resume(Result.failure(error))
                    }
                }
        }
    }
}
