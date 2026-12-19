package com.example.gamifiedroadsafetyawareness.idverification

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

/** A photo ready to upload: compressed JPEG, a preview, its quality report and the text the phone read. */
class PreparedPhoto(
    val jpeg: ByteArray,
    val preview: Bitmap,
    val quality: ImageQuality.Report,
    val ocrText: String?
)

/**
 * Turns a scanned or chosen photo into an upload: upright, at most 2000 px on the long edge, JPEG
 * under 5 MB, with quality checks and on-device text recognition. Nothing here is logged.
 */
object DocumentImageProcessor {
    private const val MAX_EDGE = 2000
    private const val QUALITY_SAMPLE_WIDTH = 800

    class UnreadablePhotoException : Exception("This file could not be opened as a photo.")

    suspend fun prepare(context: Context, uri: Uri): PreparedPhoto = withContext(Dispatchers.Default) {
        val bitmap = decodeUpright(context, uri) ?: throw UnreadablePhotoException()
        val quality = assess(bitmap)
        val jpeg = compress(bitmap)
        val text = recognizeText(bitmap)
        PreparedPhoto(jpeg, bitmap, quality, text)
    }

    private fun decodeUpright(context: Context, uri: Uri): Bitmap? {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_EDGE) sample *= 2
        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return null

        val rotation = resolver.openInputStream(uri)?.use {
            when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f

        val scale = minOf(1f, MAX_EDGE.toFloat() / maxOf(decoded.width, decoded.height))
        if (rotation == 0f && scale == 1f) return decoded
        val matrix = Matrix().apply {
            postScale(scale, scale)
            postRotate(rotation)
        }
        return Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
            if (it !== decoded) decoded.recycle()
        }
    }

    private fun assess(bitmap: Bitmap): ImageQuality.Report {
        val w = minOf(QUALITY_SAMPLE_WIDTH, bitmap.width)
        val h = maxOf(1, (bitmap.height.toLong() * w / bitmap.width).toInt())
        val small = Bitmap.createScaledBitmap(bitmap, w, h, true)
        val pixels = IntArray(w * h)
        small.getPixels(pixels, 0, w, 0, 0, w, h)
        if (small !== bitmap) small.recycle()
        return ImageQuality.assess(bitmap.width, bitmap.height, ImageQuality.toGray(pixels), w, h)
    }

    private fun compress(bitmap: Bitmap): ByteArray {
        var quality = 90
        while (true) {
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
            if (out.size() <= IdVerificationPolicy.MAX_UPLOAD_BYTES - 64 * 1024 || quality <= 50) return out.toByteArray()
            quality -= 10
        }
    }

    /** On-device OCR (Google Play services model). Returns null when the model is not available yet. */
    private suspend fun recognizeText(bitmap: Bitmap): String? = try {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            recognizer.process(InputImage.fromBitmap(bitmap, 0)).await().text
        } finally {
            recognizer.close()
        }
    } catch (e: Exception) {
        null
    }
}
