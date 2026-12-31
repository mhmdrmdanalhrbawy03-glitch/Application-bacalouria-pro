package com.example.data

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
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
import java.security.MessageDigest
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

sealed interface ApkValidationResult {
    data class Ready(val newVersionName: String, val newVersionCode: Long) : ApkValidationResult
    data class Invalid(val reasonAr: String) : ApkValidationResult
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
) {
    val isAudioOnlyStream: Boolean
        get() {
            val lower = playableUrl.lowercase(Locale.US)
            val pathPart = lower.substringBefore('?').substringBefore('#')
            return pathPart.endsWith(".mp3") || pathPart.endsWith(".m4a") ||
                pathPart.endsWith(".aac") || pathPart.endsWith(".ogg") ||
                lower.contains("qurango.net/radio/") ||
                lower.contains("/radio/")
        }
}

object VideoUrlHelper {
    fun resolve(rawUrl: String): ResolvedVideoSource {
        val trimmed = rawUrl.trim()
        val safeUrl = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        val lower = safeUrl.lowercase(Locale.US)

        val directExtensions = listOf(".mp4", ".m3u8", ".webm", ".mkv", ".mov", ".3gp", ".mpd", ".mp3", ".m4a", ".aac", ".ogg")
        val pathPart = lower.substringBefore('?').substringBefore('#')
        val isDirectStreamUrl = directExtensions.any { pathPart.endsWith(it) } ||
            lower.contains("qurango.net/radio/") ||
            lower.contains("playlist.m3u8") ||
            (lower.contains("/live/") && lower.contains(".m3u8"))
        if (isDirectStreamUrl) {
            return ResolvedVideoSource(VideoSourceType.DIRECT_STREAM, safeUrl)
        }

        extractYouTubeId(safeUrl)?.let { videoId ->
            val embed = "https://www.youtube-nocookie.com/embed/$videoId?playsinline=1&rel=0&modestbranding=1&autoplay=1"
            return ResolvedVideoSource(VideoSourceType.YOUTUBE_EMBED, embed)
        }

        extractVimeoId(safeUrl)?.let { vimeoId ->
            val embed = "https://player.vimeo.com/video/$vimeoId?autoplay=1&title=0&byline=0"
            return ResolvedVideoSource(VideoSourceType.VIMEO_EMBED, embed)
        }

        return ResolvedVideoSource(VideoSourceType.WEB_PAGE, safeUrl)
    }

    private fun extractYouTubeId(url: String): String? = try {
        val uri = java.net.URI(url)
        val host = uri.host?.lowercase(Locale.US).orEmpty()
        val path = uri.path.orEmpty()
        val query = uri.rawQuery.orEmpty()
        when {
            host.contains("youtu.be") -> path.trim('/').substringBefore('/').takeIf { it.length >= 6 }
            host.contains("youtube.com") || host.contains("youtube-nocookie.com") -> {
                when {
                    path.startsWith("/embed/") -> path.removePrefix("/embed/").substringBefore('/').takeIf { it.length >= 6 }
                    path.startsWith("/shorts/") -> path.removePrefix("/shorts/").substringBefore('/').takeIf { it.length >= 6 }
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

    private fun extractVimeoId(url: String): String? = try {
        val uri = java.net.URI(url)
        val host = uri.host?.lowercase(Locale.US).orEmpty()
        if (host.contains("vimeo.com")) {
            uri.path.orEmpty().split('/').lastOrNull { it.isNotEmpty() && it.all(Char::isDigit) && it.length >= 5 }
        } else null
    } catch (_: Exception) {
        null
    }
}

object InAppDownloadManager {
    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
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
            .ifBlank { "noor_quran_file" }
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
        val dir = File(context.filesDir, "updates").apply { mkdirs() }
        // Clean older APK copies so disk stays tidy
        dir.listFiles()?.forEach { old ->
            if (old.isFile && old.name != "noor-alquran-update.apk") runCatching { old.delete() }
        }
        val target = File(dir, "noor-alquran-update.apk")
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
                .header("User-Agent", "NoorAlQuran-Android-Updater")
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

            if (validateApk) {
                val contentType = responseContentTypeHint(tempFile)
                if (contentType == "html") {
                    tempFile.delete()
                    emit(DownloadState.Failed("الرابط يُرجع صفحة ويب وليس ملف تحديث APK مباشراً. يرجى استخدام رابط تحميل مباشر."))
                    return@flow
                }
                if (!isValidApkFile(tempFile)) {
                    tempFile.delete()
                    emit(DownloadState.Failed("الملف الذي تم تنزيله ليس حزمة تطبيق (APK) صالحة أو أن التنزيل لم يكتمل."))
                    return@flow
                }
            }

            if (destination.exists()) destination.delete()
            if (!tempFile.renameTo(destination)) {
                tempFile.copyTo(destination, overwrite = true)
                tempFile.delete()
            }
            if (validateApk) {
                runCatching { destination.setReadable(true, false) }
            }
            emit(DownloadState.Completed(destination))
        } catch (e: Exception) {
            if (tempFile.exists()) tempFile.delete()
            emit(DownloadState.Failed(e.localizedMessage ?: "حدث خطأ أثناء التنزيل. تحقق من الاتصال بالإنترنت."))
        }
    }

    private fun responseContentTypeHint(file: File): String = runCatching {
        if (!file.exists() || file.length() == 0L) return "empty"
        file.inputStream().use { stream ->
            val buf = ByteArray(128)
            val n = stream.read(buf)
            if (n <= 0) return "empty"
            val head = String(buf, 0, n, Charsets.UTF_8).trimStart().lowercase(Locale.US)
            if (head.startsWith("<!doctype") || head.startsWith("<html") || head.startsWith("<?xml")) "html" else "bin"
        }
    }.getOrDefault("bin")

    private fun isValidApkFile(file: File): Boolean {
        if (!file.exists() || file.length() < 10_240L) return false
        return try {
            // Confirm both ZIP header AND presence of AndroidManifest.xml inside the archive
            file.inputStream().use { stream ->
                val header = ByteArray(4)
                if (stream.read(header) < 4) return false
                if (header[0] != 0x50.toByte() || header[1] != 0x4B.toByte() ||
                    header[2] != 0x03.toByte() || header[3] != 0x04.toByte()
                ) return false
            }
            java.util.zip.ZipFile(file).use { zip ->
                zip.getEntry("AndroidManifest.xml") != null &&
                    (zip.getEntry("classes.dex") != null || zip.getEntry("resources.arsc") != null)
            }
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Validates that a downloaded APK can safely install OVER the currently installed app
     * ("نسخة على نسخة") without losing user data or throwing "App not installed".
     */
    @Suppress("DEPRECATION")
    fun validateApkForInPlaceUpdate(context: Context, apkFile: File): ApkValidationResult {
        return try {
            val pm = context.packageManager
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.GET_SIGNING_CERTIFICATES
            } else {
                PackageManager.GET_SIGNATURES
            }
            val archiveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.PackageInfoFlags.of(flags.toLong()))
            } else {
                pm.getPackageArchiveInfo(apkFile.absolutePath, flags)
            } ?: return ApkValidationResult.Invalid("ملف التحديث تالف أو غير مكتمل. أعد تنزيل التحديث.")

            if (archiveInfo.packageName != context.packageName) {
                return ApkValidationResult.Invalid(
                    "هذا الملف يخص تطبيقاً مختلفاً (${archiveInfo.packageName}) ولا يمكن تثبيته فوق النسخة الحالية."
                )
            }

            val installedInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
            } else {
                pm.getPackageInfo(context.packageName, flags)
            }

            val installedCode = packageVersionCode(installedInfo)
            val newCode = packageVersionCode(archiveInfo)
            if (newCode <= installedCode) {
                return ApkValidationResult.Invalid(
                    if (newCode == installedCode) {
                        "هذا التحديث مثبّت لديك بالفعل! أنت تعمل على أحدث إصدار متاح."
                    } else {
                        "الإصدار المحمّل أقدم من المثبّت حالياً. أنت تعمل على إصدار أحدث بالفعل."
                    }
                )
            }

            val installedSigs = extractSigningDigests(installedInfo)
            val archiveSigs = extractSigningDigests(archiveInfo)
            if (installedSigs.isNotEmpty() && archiveSigs.isNotEmpty() && installedSigs.intersect(archiveSigs).isEmpty()) {
                return ApkValidationResult.Invalid(
                    "مفتاح توقيع التحديث لا يطابق النسخة المثبّتة حالياً. لتفعيل التحديث (نسخة على نسخة) يجب بناء الإصدار بنفس مفتاح debug.keystore الثابت في المستودع."
                )
            }

            ApkValidationResult.Ready(
                newVersionName = archiveInfo.versionName ?: newCode.toString(),
                newVersionCode = newCode
            )
        } catch (_: Exception) {
            ApkValidationResult.Ready("", 0L)
        }
    }

    @Suppress("DEPRECATION")
    fun installedSigningFingerprint(context: Context): String = runCatching {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            PackageManager.GET_SIGNATURES
        }
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
        } else {
            pm.getPackageInfo(context.packageName, flags)
        }
        extractSigningDigests(info).firstOrNull()?.take(12)?.uppercase(Locale.US) ?: "غير متاح"
    }.getOrDefault("غير متاح")

    @Suppress("DEPRECATION")
    private fun packageVersionCode(info: PackageInfo): Long =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode else info.versionCode.toLong()

    @Suppress("DEPRECATION")
    private fun extractSigningDigests(info: PackageInfo): Set<String> {
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo
            when {
                signingInfo == null -> emptyArray()
                signingInfo.hasMultipleSigners() -> signingInfo.apkContentsSigners ?: emptyArray()
                else -> signingInfo.signingCertificateHistory ?: emptyArray()
            }
        } else {
            info.signatures ?: emptyArray()
        }
        return signatures.mapNotNull { sig ->
            runCatching {
                val md = MessageDigest.getInstance("SHA-256")
                md.digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
            }.getOrNull()
        }.toSet()
    }

    fun canInstallPackages(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else true

    fun openInstallPermissionSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    /**
     * Launches Android's in-place package installer ("نسخة على نسخة") safely across Android 7–15
     * without passing EXTRA_INSTALLER_PACKAGE_NAME (which causes some OEM installers to reject and
     * silently bounce back to the app).
     */
    @Suppress("DEPRECATION")
    fun launchApkInstaller(context: Context, apkFile: File): Result<Unit> {
        if (!apkFile.exists() || !isValidApkFile(apkFile)) {
            return Result.failure(IllegalStateException("ملف التحديث غير مكتمل أو تالف. يرجى إعادة التحميل."))
        }
        return try {
            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                clipData = ClipData.newRawUri("noor_update_apk", apkUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
            }

            val pm = context.packageManager
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(viewIntent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
            } else {
                pm.queryIntentActivities(viewIntent, PackageManager.MATCH_DEFAULT_ONLY)
            }
            resolved.forEach { info ->
                runCatching {
                    context.grantUriPermission(
                        info.activityInfo.packageName,
                        apkUri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
            }

            try {
                context.startActivity(viewIntent)
            } catch (_: Exception) {
                // Fallback for OEM ROMs expecting ACTION_INSTALL_PACKAGE
                val installIntent = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
                    setDataAndType(apkUri, "application/vnd.android.package-archive")
                    clipData = ClipData.newRawUri("noor_update_apk", apkUri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
                }
                context.startActivity(installIntent)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun openDownloadedFile(context: Context, file: File, fileType: String): Result<Unit> = try {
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
