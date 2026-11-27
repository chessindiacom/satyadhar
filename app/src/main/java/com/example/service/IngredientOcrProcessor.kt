package com.example.service

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.example.data.IngredientAnalyzer
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

data class OcrExtractionResult(
    val cleanedText: String,
    val fssaiLicense: String?
)

/**
 * On-device ML Kit Text Recognition (OCR) for Indian food packet back-labels:
 * - Zero API keys, 100% offline.
 * - Automatically detects and extracts 14-digit Indian FSSAI License Numbers (\b[12]\d{13}\b).
 */
object IngredientOcrProcessor {

    suspend fun extractFromUri(context: Context, uri: Uri): Result<OcrExtractionResult> {
        val inputImage = runCatching {
            InputImage.fromFilePath(context, uri)
        }.getOrElse { return Result.failure(it) }
        return processInputImage(inputImage)
    }

    suspend fun extractFromBitmap(bitmap: Bitmap, rotationDegrees: Int = 0): Result<OcrExtractionResult> {
        val inputImage = InputImage.fromBitmap(bitmap, rotationDegrees)
        return processInputImage(inputImage)
    }

    private suspend fun processInputImage(inputImage: InputImage): Result<OcrExtractionResult> {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        return suspendCancellableCoroutine { cont ->
            recognizer.process(inputImage)
                .addOnSuccessListener { visionText ->
                    recognizer.close()
                    val raw = visionText.text
                    val cleaned = raw
                        .replace("\n", ", ")
                        .replace(Regex("\\s+"), " ")
                        .trim()
                    val fssai = IngredientAnalyzer.extractFssaiLicense(raw)
                        ?: IngredientAnalyzer.extractFssaiLicense(raw.replace(" ", ""))
                    if (cont.isActive) {
                        cont.resume(Result.success(OcrExtractionResult(cleaned, fssai)))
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
