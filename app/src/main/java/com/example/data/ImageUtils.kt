package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

object ImageUtils {

    @DrawableRes
    fun resolveDrawableRes(imageKey: String): Int = when (imageKey) {
        "hero" -> R.drawable.img_quran_hero_1798549449050
        "hall" -> R.drawable.img_quran_mosque_hall_1798549448794
        "science" -> R.drawable.img_quran_tajweed_1798549449173
        "math" -> R.drawable.img_quran_recitation_1798549449104
        "tech" -> R.drawable.img_quran_recitation_1798549449104
        else -> R.drawable.img_quran_hero_1798549449050
    }

    fun decodeBase64Bytes(base64Data: String): ByteArray? {
        if (base64Data.isBlank()) return null
        return try {
            Base64.decode(base64Data, Base64.DEFAULT)
        } catch (_: Exception) {
            null
        }
    }

    fun parseHexColor(hex: String, fallback: Color = Color(0xFF0D9488)): Color {
        return try {
            Color(android.graphics.Color.parseColor(hex))
        } catch (_: Exception) {
            fallback
        }
    }

    /**
     * Compresses an image picked via the zero-permission Android Photo Picker into a compact
     * Base64 JPEG string safely within our Firestore 120,000-character rule limit.
     */
    suspend fun encodeUriToCompactBase64(
        context: Context,
        uri: Uri,
        maxDimensionPx: Int = 420,
        quality: Int = 72
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext Result.failure(IllegalStateException("تعذّر قراءة الصورة المختارة."))

            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOptions)

            val largest = max(boundsOptions.outWidth, boundsOptions.outHeight).coerceAtLeast(1)
            var sampleSize = 1
            while (largest / sampleSize > maxDimensionPx * 2) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOptions)
                ?: return@withContext Result.failure(IllegalStateException("صيغة الصورة غير مدعومة."))

            val scale = minOf(
                1f,
                maxDimensionPx.toFloat() / max(decoded.width, decoded.height).coerceAtLeast(1)
            )
            val targetWidth = (decoded.width * scale).toInt().coerceAtLeast(1)
            val targetHeight = (decoded.height * scale).toInt().coerceAtLeast(1)
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(decoded, targetWidth, targetHeight, true)
            } else {
                decoded
            }

            val stream = ByteArrayOutputStream()
            var currentQuality = quality
            var encoded = ""
            do {
                stream.reset()
                scaled.compress(Bitmap.CompressFormat.JPEG, currentQuality, stream)
                encoded = Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
                currentQuality -= 10
            } while (encoded.length > 110_000 && currentQuality >= 30)

            if (scaled !== decoded) scaled.recycle()
            decoded.recycle()

            if (encoded.length > 118_000) {
                Result.failure(IllegalArgumentException("حجم الصورة كبير جداً، اختر صورة أصغر."))
            } else {
                Result.success(encoded)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
