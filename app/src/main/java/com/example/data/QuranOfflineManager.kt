package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

sealed interface AudioDownloadState {
    data class Progress(val percent: Int, val downloadedBytes: Long, val totalBytes: Long) : AudioDownloadState
    data class Completed(val file: File) : AudioDownloadState
    data class Error(val message: String) : AudioDownloadState
}

data class DownloadedSurahAudio(
    val reciterId: String,
    val reciterNameAr: String,
    val surahNumber: Int,
    val sizeBytes: Long,
    val file: File
)

/**
 * Manages verified offline downloads of Quran Surah recitations with multi-server fallback
 * (MP3Quran primary + AlQuran Cloud backup) and strict audio header verification so broken
 * or HTML error responses are never saved as offline recitations.
 */
object QuranOfflineManager {
    private const val AUDIO_ROOT = "quran_audio"
    private const val MIN_VALID_MP3_BYTES = 16_384L

    fun audioFile(context: Context, reciter: QuranReciter, surahNumber: Int): File =
        audioFileById(context, reciter.id, surahNumber)

    fun audioFileById(context: Context, reciterId: String, surahNumber: Int): File =
        File(context.filesDir, "$AUDIO_ROOT/$reciterId/$surahNumber.mp3")

    fun isValidMp3File(file: File): Boolean {
        if (!file.exists() || file.length() < MIN_VALID_MP3_BYTES) return false
        return runCatching {
            file.inputStream().use { stream ->
                val header = ByteArray(10)
                val read = stream.read(header)
                if (read < 3) return false
                // Valid ID3v2 tag ("ID3")
                val isId3 = header[0] == 0x49.toByte() && header[1] == 0x44.toByte() && header[2] == 0x33.toByte()
                // Valid raw MPEG audio frame sync (11 set bits: 0xFF followed by 0xE0..0xFF)
                val isMpegSync = (header[0].toInt() and 0xFF) == 0xFF && (header[1].toInt() and 0xE0) == 0xE0
                // Reject obvious HTML/JSON/XML text payloads
                val isHtmlOrJson = header[0] == '<'.code.toByte() || header[0] == '{'.code.toByte()
                (isId3 || isMpegSync) && !isHtmlOrJson
            }
        }.getOrDefault(false)
    }

    fun isAudioDownloaded(context: Context, reciter: QuranReciter, surahNumber: Int): Boolean {
        val f = audioFile(context, reciter, surahNumber)
        if (!f.exists()) return false
        if (!isValidMp3File(f)) {
            runCatching { f.delete() }
            return false
        }
        return true
    }

    fun playableAudioUri(context: Context, reciter: QuranReciter, surahNumber: Int): String {
        val local = audioFile(context, reciter, surahNumber)
        return if (local.exists() && isValidMp3File(local)) {
            local.toURI().toString()
        } else {
            if (local.exists()) runCatching { local.delete() }
            QuranReciters.fullSurahAudioUrl(reciter, surahNumber)
        }
    }

    fun downloadSurahAudio(
        context: Context,
        reciter: QuranReciter,
        surahNumber: Int
    ): Flow<AudioDownloadState> = flow {
        val target = audioFile(context, reciter, surahNumber)
        if (target.exists() && isValidMp3File(target)) {
            emit(AudioDownloadState.Completed(target))
            return@flow
        } else if (target.exists()) {
            runCatching { target.delete() }
        }

        target.parentFile?.mkdirs()
        val partFile = File(target.parentFile, "$surahNumber.mp3.part")
        val candidates = QuranReciters.fullSurahCandidateUrls(reciter, surahNumber)
        var lastErrorMsg = "تعذّر تنزيل التلاوة حالياً. تأكد من اتصالك بالإنترنت وحاول مرة أخرى."

        for (url in candidates) {
            try {
                if (partFile.exists()) partFile.delete()
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "Mozilla/5.0 (Android) NoorAlQuran")
                    .header("Accept", "audio/mpeg,audio/*,*/*;q=0.5")
                    .build()

                val succeeded = QuranRepository.client.newCall(request).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        lastErrorMsg = "التلاوة غير متاحة مؤقتاً لهذا القارئ. جرّب قارئاً آخر أو أعد المحاولة."
                        return@use false
                    }
                    val contentType = resp.header("Content-Type").orEmpty().lowercase(Locale.US)
                    if (contentType.contains("text/html") || contentType.contains("application/json")) {
                        lastErrorMsg = "الخادم أرجع ملفاً غير صالح للصوت، سيتم تجربة مصدر بديل..."
                        return@use false
                    }
                    val body = resp.body ?: run {
                        lastErrorMsg = "ملف التلاوة فارغ."
                        return@use false
                    }

                    val totalBytes = body.contentLength()
                    var downloaded = 0L
                    var lastPercent = -1

                    body.byteStream().use { input ->
                        FileOutputStream(partFile).use { output ->
                            val buffer = ByteArray(16 * 1024)
                            while (true) {
                                currentCoroutineContext().ensureActive()
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                downloaded += read
                                val percent = if (totalBytes > 0L) {
                                    ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 99)
                                } else 0
                                if (percent != lastPercent || totalBytes <= 0L) {
                                    lastPercent = percent
                                    emit(AudioDownloadState.Progress(percent, downloaded, totalBytes))
                                }
                            }
                            output.flush()
                        }
                    }

                    if (!isValidMp3File(partFile)) {
                        runCatching { partFile.delete() }
                        lastErrorMsg = "ملف التلاوة الذي تم تنزيله غير مكتمل أو غير صالح للتشغيل."
                        return@use false
                    }

                    if (target.exists()) target.delete()
                    if (!partFile.renameTo(target)) {
                        partFile.copyTo(target, overwrite = true)
                        partFile.delete()
                    }
                    true
                }

                if (succeeded) {
                    emit(AudioDownloadState.Completed(target))
                    return@flow
                }
            } catch (e: Exception) {
                runCatching { partFile.delete() }
                if (e is kotlinx.coroutines.CancellationException) throw e
                lastErrorMsg = "تعذّر التنزيل، تحقق من الاتصال بالإنترنت."
            }
        }

        emit(AudioDownloadState.Error(lastErrorMsg))
    }.flowOn(Dispatchers.IO)

    fun deleteSurahAudio(context: Context, reciterId: String, surahNumber: Int): Boolean {
        val f = audioFileById(context, reciterId, surahNumber)
        return if (f.exists()) f.delete() else false
    }

    fun listDownloaded(context: Context): List<DownloadedSurahAudio> {
        val root = File(context.filesDir, AUDIO_ROOT)
        if (!root.exists()) return emptyList()
        val results = mutableListOf<DownloadedSurahAudio>()
        root.listFiles()?.filter { it.isDirectory }?.forEach { reciterDir ->
            val reciterId = reciterDir.name
            val reciterName = QuranReciters.byId(reciterId)?.nameAr ?: reciterId
            reciterDir.listFiles()?.filter {
                it.isFile && it.extension.equals("mp3", ignoreCase = true)
            }?.forEach { file ->
                if (!isValidMp3File(file)) {
                    runCatching { file.delete() }
                    return@forEach
                }
                val surahNum = file.nameWithoutExtension.toIntOrNull() ?: return@forEach
                results.add(
                    DownloadedSurahAudio(
                        reciterId = reciterId,
                        reciterNameAr = reciterName,
                        surahNumber = surahNum,
                        sizeBytes = file.length(),
                        file = file
                    )
                )
            }
        }
        return results.sortedWith(compareBy({ it.reciterNameAr }, { it.surahNumber }))
    }

    fun totalStorageBytes(context: Context): Long {
        val root = File(context.filesDir, AUDIO_ROOT)
        if (!root.exists()) return 0L
        return root.walkTopDown()
            .filter { it.isFile && it.extension.equals("mp3", ignoreCase = true) && isValidMp3File(it) }
            .sumOf { it.length() }
    }

    fun clearAllAudio(context: Context): Boolean {
        val root = File(context.filesDir, AUDIO_ROOT)
        return if (root.exists()) root.deleteRecursively() else true
    }

    suspend fun downloadSurahForOfflineReading(
        context: Context,
        summary: QuranSurahSummary
    ): Result<QuranSurahContent> = withContext(Dispatchers.IO) {
        QuranRepository.fetchSurahContent(context, summary)
    }

    fun formatBytes(bytes: Long): String {
        if (bytes < 1024L) return "$bytes ب"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format(Locale.US, "%.0f ك.ب", kb)
        val mb = kb / 1024.0
        return String.format(Locale.US, "%.1f م.ب", mb)
    }
}
