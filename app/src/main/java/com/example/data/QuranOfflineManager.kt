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
 * Manages one-time offline downloads of Quran Surah MP3 recitations and text/tafsir caches
 * in app-private storage (zero storage permissions required).
 */
object QuranOfflineManager {
    private const val AUDIO_ROOT = "quran_audio"
    private const val MIN_VALID_MP3_BYTES = 10_240L

    fun audioFile(context: Context, reciter: QuranReciter, surahNumber: Int): File =
        audioFileById(context, reciter.id, surahNumber)

    fun audioFileById(context: Context, reciterId: String, surahNumber: Int): File =
        File(context.filesDir, "$AUDIO_ROOT/$reciterId/$surahNumber.mp3")

    fun isAudioDownloaded(context: Context, reciter: QuranReciter, surahNumber: Int): Boolean {
        val f = audioFile(context, reciter, surahNumber)
        return f.exists() && f.length() >= MIN_VALID_MP3_BYTES
    }

    /**
     * Returns a local file URI if downloaded offline, otherwise the verified HTTPS CDN URL.
     */
    fun playableAudioUri(context: Context, reciter: QuranReciter, surahNumber: Int): String {
        val local = audioFile(context, reciter, surahNumber)
        return if (local.exists() && local.length() >= MIN_VALID_MP3_BYTES) {
            local.toURI().toString()
        } else {
            QuranReciters.fullSurahAudioUrl(reciter, surahNumber)
        }
    }

    /**
     * Streams a Surah MP3 to app-private storage using an atomic `.part` file and reports progress.
     */
    fun downloadSurahAudio(
        context: Context,
        reciter: QuranReciter,
        surahNumber: Int
    ): Flow<AudioDownloadState> = flow {
        val target = audioFile(context, reciter, surahNumber)
        if (target.exists() && target.length() >= MIN_VALID_MP3_BYTES) {
            emit(AudioDownloadState.Completed(target))
            return@flow
        }

        target.parentFile?.mkdirs()
        val partFile = File(target.parentFile, "$surahNumber.mp3.part")
        val url = QuranReciters.fullSurahAudioUrl(reciter, surahNumber)

        try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "NoorAlQuran-Android")
                .build()

            QuranRepository.client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    emit(AudioDownloadState.Error("تعذّر تنزيل التلاوة (رمز ${resp.code})"))
                    return@flow
                }
                val body = resp.body ?: run {
                    emit(AudioDownloadState.Error("ملف التلاوة فارغ."))
                    return@flow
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

                if (partFile.length() < MIN_VALID_MP3_BYTES) {
                    partFile.delete()
                    emit(AudioDownloadState.Error("الملف المنزل غير مكتمل، حاول مرة أخرى."))
                    return@flow
                }

                if (target.exists()) target.delete()
                if (!partFile.renameTo(target)) {
                    partFile.copyTo(target, overwrite = true)
                    partFile.delete()
                }
                emit(AudioDownloadState.Completed(target))
            }
        } catch (e: Exception) {
            runCatching { partFile.delete() }
            if (e is kotlinx.coroutines.CancellationException) throw e
            emit(AudioDownloadState.Error(e.localizedMessage ?: "تعذّر التنزيل، تحقق من الاتصال بالإنترنت."))
        }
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
                it.isFile && it.extension.equals("mp3", ignoreCase = true) && it.length() >= MIN_VALID_MP3_BYTES
            }?.forEach { file ->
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
            .filter { it.isFile && it.extension.equals("mp3", ignoreCase = true) }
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
