package com.austodotracker.app.util

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object OcrHelper {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    suspend fun readOdometerFromFile(context: Context, file: File): OcrResult {
        val uri = Uri.fromFile(file)
        return readOdometerFromUri(context, uri)
    }

    suspend fun readOdometerFromUri(context: Context, uri: Uri): OcrResult =
        suspendCancellableCoroutine { cont ->
            val image = InputImage.fromFilePath(context, uri)
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    val reading = extractOdometer(visionText.text)
                    cont.resume(OcrResult(rawText = visionText.text, reading = reading))
                }
                .addOnFailureListener { e -> cont.resumeWithException(e) }
        }

    private fun extractOdometer(rawText: String): Int? {
        val cleaned = rawText
            .replace(",", "").replace(".", "").replace(" ", "")
            .replace("O", "0").replace("I", "1").replace("l", "1")
        val candidates = Regex("\\d{4,8}").findAll(cleaned)
            .mapNotNull { it.value.toIntOrNull() }
            .filter { it in 1_000..9_999_999 }
            .toList()
        return candidates.firstOrNull { it.toString().length in 5..6 } ?: candidates.maxOrNull()
    }
}

data class OcrResult(val rawText: String, val reading: Int?)
