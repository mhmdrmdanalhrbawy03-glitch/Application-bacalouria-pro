package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.concurrent.TimeUnit

sealed interface DownloadState {
    data object Idle : DownloadState
    data class Downloading(
        val progress: Float,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : DownloadState
    data class Completed(val file: File) : DownloadState
    data class Failed(val message: String) : DownloadState
}

enum class VideoSourceType {
    DIRECT_STREAM,
    YOUTUBE_EMBED,
    VIMEO_EMBED,
    WEB_PAGE
}

data class ResolvedVideoSource(
    val type: VideoSourceType,
    val playableUrl: String
)

object VideoUrlHelper {
    fun resolve(rawUrl: String): ResolvedVideoSource {
        val trimmed = rawUrl.trim()
        val safeUrl = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        val lower = safeUrl.lowercase(Locale.US)

        // Direct video & audio streams played natively via Media3 ExoPlayer
        val directExtensions = listOf(".mp4", ".m3u8", ".webm", ".mkv", ".mov", ".3gp", ".mpd", ".mp3", ".m4a", ".aac")
        val pathPart = lower.substringBefore('?').substringBefore('#')
        if (directExtensions.any { pathPart.endsWith(it) }) {
            return ResolvedVideoSource(VideoSourceType.DIRECT_STREAM, safeUrl)
        }

        // YouTube URLs -> embed player URL
        extractYouTubeId(safeUrl)?.let { videoId ->
            val embed = "https://www.youtube.com/embed/$videoId?playsinline=1&rel=0&modestbranding=1&autoplay=1"
            return ResolvedVideoSource(VideoSourceType.YOUTUBE_EMBED, embed)
        }

        // Vimeo URLs -> embed player URL
        extractVimeoId(safeUrl)?.let { vimeoId ->
            val embed = "https://player.vimeo.com/video/$vimeoId?autoplay=1&title=0&byline=0"
            return ResolvedVideoSource(VideoSourceType.VIMEO_EMBED, embed)
        }

        return ResolvedVideoSource(VideoSourceType.WEB_PAGE, safeUrl)
    }

    private fun extractYouTubeId(url: String): String? {
        return try {
            val uri = java.net.URI(url)
            val host = uri.host?.lowercase(Locale.US).orEmpty()
            val path = uri.path.orEmpty()
            val query = uri.rawQuery.orEmpty()
            when {
                host.contains("youtu.be") -> path.trim('/').substringBefore('/').takeIf { it.length >= 6 }
                host.contains("youtube.com") || host.contains("youtube-nocookie.com") -> {
                    when {
                        path.startsWith("/embed/") ->
                            path.removePrefix("/embed/").substringBefore('/').takeIf { it.length >= 6 }
                        path.startsWith("/shorts/") ->
                            path.removePrefix("/shorts/").substringBefore('/').takeIf { it.length >= 6 }
                        else -> query.split('&')
                            .firstOrNull { it.startsWith("v=") }
                            ?.removePrefix("v=")
                            ?.substringBefore('#')
                            ?.takeIf { it.length >= 6 }
                    }
                }
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun extractVimeoId(url: String): String? {
        return try {
            val uri = java.net.URI(url)
            val host = uri.host?.lowercase(Locale.US).orEmpty()
            if (host.contains("vimeo.com")) {
                uri.path.orEmpty().split('/').lastOrNull { it.isNotEmpty() && it.all(Char::isDigit) && it.length >= 5 }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }
}

object InAppDownloadManager {
    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format(Locale.US, "%.0f KB", kb)
        val mb = kb / 1024.0
        return String.format(Locale.US, "%.1f MB", mb)
    }

    fun sanitizeFileName(raw: String, fallbackExt: String): String {
        val base = raw.trim()
            .replace(Regex("[^a-zA-Z0-9._\\-\\u0600-\\u06FF]+"), "_")
            .trim('_')
            .take(60)
            .ifBlank { "academy_file" }
        val cleanExt = fallbackExt.trim().trimStart('.').lowercase(Locale.US).ifBlank { "pdf" }
        return if (base.contains('.')) base else "$base.$cleanExt"
    }

    fun downloadMaterial(context: Context, material: StudyMaterial): Flow<DownloadState> = flow {
        val url = material.fileUrl.trim()
        if (!url.startsWith("https://")) {
            emit(DownloadState.Failed("يجب أن يبدأ رابط الملف بـ https:// لضمان التحميل الآمن."))
            return@flow
        }
        val dir = File(context.filesDir, "materials").apply { mkdirs() }
        val ext = when (material.fileType.uppercase(Locale.US)) {
            "PDF" -> "pdf"
            "DOCX" -> "docx"
            "PPT" -> "pptx"
            "IMAGE" -> "jpg"
            "ZIP" -> "zip"
            else -> MimeTypeMap.getFileExtensionFromUrl(url).ifBlank { "bin" }
        }
        val safeId = material.id.ifBlank { "doc" }.take(20)
        val target = File(dir, "${safeId}_${sanitizeFileName(material.title, ext)}")
        emitAllDownload(url = url, destination = target, validateApk = false).collect { emit(it) }
    }.flowOn(Dispatchers.IO)

    fun downloadUpdateApk(context: Context, apkUrl: String): Flow<DownloadState> = flow {
        val url = apkUrl.trim()
        if (!url.startsWith("https://")) {
            emit(DownloadState.Failed("رابط التحديث غير صالح — يجب أن يبدأ بـ https://"))
            return@flow
        }
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val target = File(dir, "manar-academy-update.apk")
        emitAllDownload(url = url, destination = target, validateApk = true).collect { emit(it) }
    }.flowOn(Dispatchers.IO)

    private fun emitAllDownload(
        url: String,
        destination: File,
        validateApk: Boolean
    ): Flow<DownloadState> = flow {
        val tempFile = File(destination.parentFile, "${destination.name}.part")
        try {
            if (tempFile.exists()) tempFile.delete()
            emit(DownloadState.Downloading(progress = 0f, downloadedBytes = 0L, totalBytes = -1L))

            val request = Request.Builder()
                .url(url)
                .header("Accept", "*/*")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    emit(DownloadState.Failed("تعذّر التحميل (رمز الخادم ${response.code}). تأكد من أن الرابط مباشر ومتاح."))
                    return@flow
                }
                val body = response.body ?: run {
                    emit(DownloadState.Failed("الاستجابة فارغة من الخادم."))
                    return@flow
                }
                val totalBytes = body.contentLength()
                var downloaded = 0L
                val buffer = ByteArray(16 * 1024)
                var lastEmitTime = 0L

                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        var read = input.read(buffer)
                        while (read != -1) {
                            output.write(buffer, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastEmitTime >= 120L || (totalBytes > 0L && downloaded == totalBytes)) {
                                lastEmitTime = now
                                val progress = if (totalBytes > 0L) (downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else -1f
                                emit(DownloadState.Downloading(progress, downloaded, totalBytes))
                            }
                            read = input.read(buffer)
                        }
                        output.flush()
                    }
                }
            }

            if (validateApk && !isValidApkFile(tempFile)) {
                tempFile.delete()
                emit(DownloadState.Failed("الملف الذي تم تنزيله ليس حزمة تطبيق (APK) صالحة. تأكد من وضع رابط تنزيل مباشر للـ APK."))
                return@flow
            }

            if (destination.exists()) destination.delete()
            if (!tempFile.renameTo(destination)) {
                tempFile.copyTo(destination, overwrite = true)
                tempFile.delete()
            }
            emit(DownloadState.Completed(destination))
        } catch (e: Exception) {
            if (tempFile.exists()) tempFile.delete()
            emit(DownloadState.Failed(e.localizedMessage ?: "حدث خطأ أثناء التنزيل. تحقق من الاتصال بالإنترنت."))
        }
    }

    private fun isValidApkFile(file: File): Boolean {
        if (!file.exists() || file.length() < 10_240L) return false
        return try {
            file.inputStream().use { stream ->
                val header = ByteArray(4)
                if (stream.read(header) < 4) return false
                // APK is a ZIP archive starting with PK\x03\x04
                header[0] == 0x50.toByte() && header[1] == 0x4B.toByte() &&
                    header[2] == 0x03.toByte() && header[3] == 0x04.toByte()
            }
        } catch (_: Exception) {
            false
        }
    }

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallPermissionSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File): Result<Unit> {
        return try {
            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun openDownloadedFile(context: Context, file: File, fileType: String): Result<Unit> {
        return try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val mime = when (fileType.uppercase(Locale.US)) {
                "PDF" -> "application/pdf"
                "DOCX" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                "PPT" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
                "IMAGE" -> "image/*"
                "ZIP" -> "application/zip"
                else -> "*/*"
            }
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "فتح الملف"))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
