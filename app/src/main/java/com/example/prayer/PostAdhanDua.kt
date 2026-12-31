package com.example.prayer

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Plays and caches the authentic post-Adhan supplication ("اللهم رب هذه الدعوة التامة...")
 * in the voice of Sheikh Muhammad Metwally Al-Shaarawy (resolved from verified Internet Archive
 * audio collections), with seamless offline caching and Arabic TTS fallback if uncached offline.
 */
object PostAdhanDuaManager {

    const val DUA_ID = "shaarawy_post_adhan_dua"
    const val DUA_TITLE_AR = "دعاء ما بعد الأذان"
    const val DUA_RECITER_AR = "الشيخ محمد متولي الشعراوي"
    const val DUA_TEXT_AR =
        "اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ، وَالصَّلَاةِ الْقَائِمَةِ، آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ، وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ."

    private const val DUA_SPEECH_TEXT =
        "اللهم رب هذه الدعوة التامة، والصلاة القائمة، آتِ محمداً الوسيلة والفضيلة، وابعثه مقاماً محموداً الذي وعدته."

    // Verified Internet Archive items containing Sheikh Muhammad Metwally Al-Shaarawy's supplications.
    private val archiveItemIds = listOf(
        "Islamic_Tape-258_uP_bY_mUSLEm",
        "by_hassan_cha3raoui",
        "mohammed_metwaly-elsharawy-mp3"
    )

    private val mainHandler: Handler by lazy { Handler(Looper.getMainLooper()) }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private var activePlayer: ExoPlayer? = null
    private var activeTts: TextToSpeech? = null
    private var activeOnFinished: (() -> Unit)? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isPreparing = MutableStateFlow(false)
    val isPreparing: StateFlow<Boolean> = _isPreparing.asStateFlow()

    private val _isDownloading = MutableStateFlow(false)
    val isDownloading: StateFlow<Boolean> = _isDownloading.asStateFlow()

    private val _usingTtsFallback = MutableStateFlow(false)
    val usingTtsFallback: StateFlow<Boolean> = _usingTtsFallback.asStateFlow()

    fun localFile(context: Context): File {
        val dir = File(context.filesDir, "adhans").apply { mkdirs() }
        return File(dir, "$DUA_ID.mp3")
    }

    fun isDownloaded(context: Context): Boolean = isValidMp3(localFile(context))

    private fun isValidMp3(file: File): Boolean {
        if (!file.exists() || file.length() < 12_288L) return false
        return runCatching {
            file.inputStream().use { s ->
                val b = ByteArray(16)
                if (s.read(b) < 4) return@runCatching false
                val headStr = String(b, Charsets.ISO_8859_1).lowercase()
                if (headStr.trimStart().startsWith("<!doc") || headStr.trimStart().startsWith("<html")) {
                    return@runCatching false
                }
                val isId3 = b[0] == 'I'.code.toByte() && b[1] == 'D'.code.toByte() && b[2] == '3'.code.toByte()
                val isFrameSync = (b[0].toInt() and 0xFF) == 0xFF && (b[1].toInt() and 0xE0) == 0xE0
                isId3 || isFrameSync
            }
        }.getOrDefault(false)
    }

    /** Scores an Archive.org file entry for how strongly it matches the post-Adhan dua recording. */
    internal fun scoreArchiveTrack(name: String, title: String): Int {
        val lowerName = name.lowercase(Locale.US)
        if (!lowerName.endsWith(".mp3")) return -1
        val combined = "$name $title".lowercase(Locale.US)
        var score = 0
        val strongMatches = listOf("الأذان", "الآذان", "اذان", "أذان", "آذان", "adhan", "adan", "azan", "athan")
        if (strongMatches.any { combined.contains(it) }) score += 100
        if (combined.contains("بعد")) score += 40
        if (combined.contains("دعاء") || combined.contains("dua") || combined.contains("doaa")) score += 25
        if (Regex("(^|[\\s_-])0?24([\\s._-]|$)").containsMatchIn(lowerName)) score += 35
        if (lowerName.endsWith("_64kb.mp3")) score -= 10
        return if (score >= 35) score else -1
    }

    private fun encodeArchivePath(fileName: String): String =
        fileName.split("/").joinToString("/") { segment ->
            URLEncoder.encode(segment, "UTF-8").replace("+", "%20")
        }

    /** Resolves direct HTTPS MP3 URLs from Archive.org's real JSON metadata API. */
    private suspend fun resolveDirectUrlsFromArchive(): List<String> = withContext(Dispatchers.IO) {
        val results = mutableListOf<Pair<Int, String>>()
        for (itemId in archiveItemIds) {
            runCatching {
                val req = Request.Builder()
                    .url("https://archive.org/metadata/$itemId")
                    .header("User-Agent", "NoorAlQuran-Android")
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use
                    val bodyStr = resp.body?.string().orEmpty()
                    if (bodyStr.isBlank()) return@use
                    val root = JSONObject(bodyStr)
                    val files = root.optJSONArray("files") ?: return@use
                    for (i in 0 until files.length()) {
                        val obj = files.optJSONObject(i) ?: continue
                        val name = obj.optString("name").orEmpty()
                        val title = obj.optString("title").orEmpty()
                        val score = scoreArchiveTrack(name, title)
                        if (score > 0) {
                            val url = "https://archive.org/download/$itemId/${encodeArchivePath(name)}"
                            results.add(score to url)
                        }
                    }
                }
            }
            if (results.any { it.first >= 100 }) break
        }
        results.sortedByDescending { it.first }.map { it.second }.distinct()
    }

    suspend fun download(context: Context): Result<File> = withContext(Dispatchers.IO) {
        val target = localFile(context)
        if (isValidMp3(target)) return@withContext Result.success(target)

        _isDownloading.value = true
        val part = File(target.parentFile, "${target.name}.part")
        var lastError: Exception? = null
        try {
            val urls = resolveDirectUrlsFromArchive()
            if (urls.isEmpty()) {
                return@withContext Result.failure(
                    IllegalStateException("تعذّر العثور على رابط دعاء الشيخ الشعراوي حالياً.")
                )
            }
            for (url in urls) {
                try {
                    if (part.exists()) part.delete()
                    val req = Request.Builder()
                        .url(url)
                        .header("User-Agent", "NoorAlQuran-Android")
                        .build()
                    httpClient.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) {
                            lastError = IllegalStateException("رمز الخادم ${resp.code}")
                            return@use
                        }
                        val body = resp.body ?: run {
                            lastError = IllegalStateException("ملف فارغ")
                            return@use
                        }
                        body.byteStream().use { input ->
                            FileOutputStream(part).use { out ->
                                input.copyTo(out)
                                out.flush()
                            }
                        }
                    }
                    if (isValidMp3(part)) {
                        if (target.exists()) target.delete()
                        if (!part.renameTo(target)) {
                            part.copyTo(target, overwrite = true)
                            part.delete()
                        }
                        return@withContext Result.success(target)
                    } else {
                        part.delete()
                        lastError = IllegalStateException("الملف الصوتي المحمّل غير صالح")
                    }
                } catch (e: Exception) {
                    if (part.exists()) part.delete()
                    lastError = e
                }
            }
            Result.failure(lastError ?: IllegalStateException("تعذّر تنزيل دعاء ما بعد الأذان."))
        } finally {
            _isDownloading.value = false
        }
    }

    /** Silently downloads and caches the Shaarawy dua MP3 in the background when enabled. */
    fun prefetchIfNeeded(context: Context) {
        val appCtx = context.applicationContext
        if (isDownloaded(appCtx) || _isDownloading.value) return
        scope.launch {
            download(appCtx)
        }
    }

    fun playDua(
        context: Context,
        asAlarm: Boolean = false,
        onFinished: () -> Unit = {},
        onInfo: (String) -> Unit = {}
    ) {
        val appCtx = context.applicationContext
        runOnMain {
            if (!asAlarm && (_isPlaying.value || _isPreparing.value)) {
                stop(notifyFinished = false)
                return@runOnMain
            }

            stop(notifyFinished = false)
            _isPreparing.value = true
            _usingTtsFallback.value = false
            activeOnFinished = onFinished

            val cached = localFile(appCtx)
            if (isValidMp3(cached)) {
                playExoSource(appCtx, Uri.fromFile(cached).toString(), asAlarm)
                return@runOnMain
            }

            // Not cached yet: try resolving & downloading the real Shaarawy MP3 first, fallback to Arabic TTS if offline.
            scope.launch {
                val res = download(appCtx)
                withContext(Dispatchers.Main) {
                    if (activeOnFinished == null) return@withContext
                    res.onSuccess { file ->
                        playExoSource(appCtx, Uri.fromFile(file).toString(), asAlarm)
                    }.onFailure {
                        onInfo("تعذّر الاتصال لتنزيل صوت الشيخ الشعراوي حالياً — يُقرأ الدعاء صوتياً باللغة العربية.")
                        playArabicTtsFallback(appCtx)
                    }
                }
            }
        }
    }

    private fun playExoSource(appCtx: Context, sourceUri: String, asAlarm: Boolean) {
        runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(if (asAlarm) C.USAGE_ALARM else C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
                .build()

            val player = ExoPlayer.Builder(appCtx).build().apply {
                setAudioAttributes(attrs, true)
                setMediaItem(MediaItem.fromUri(sourceUri))
                volume = 1f
                addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        when (playbackState) {
                            Player.STATE_READY -> {
                                _isPreparing.value = false
                                _isPlaying.value = true
                            }
                            Player.STATE_ENDED -> {
                                val cb = activeOnFinished
                                stop(notifyFinished = false)
                                cb?.invoke()
                            }
                            else -> Unit
                        }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        playArabicTtsFallback(appCtx)
                    }
                })
                prepare()
                play()
            }
            activePlayer = player
        }.onFailure {
            playArabicTtsFallback(appCtx)
        }
    }

    private fun playArabicTtsFallback(appCtx: Context) {
        runOnMain {
            releasePlayerOnly()
            _usingTtsFallback.value = true
            var ttsRef: TextToSpeech? = null
            ttsRef = TextToSpeech(appCtx) { status ->
                if (status != TextToSpeech.SUCCESS) {
                    val cb = activeOnFinished
                    stop(notifyFinished = false)
                    cb?.invoke()
                    return@TextToSpeech
                }
                val engine = ttsRef ?: return@TextToSpeech
                val locale = Locale.forLanguageTag("ar")
                engine.language = locale
                engine.setSpeechRate(0.84f)
                engine.setPitch(0.95f)
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        mainHandler.post {
                            _isPreparing.value = false
                            _isPlaying.value = true
                        }
                    }

                    override fun onDone(utteranceId: String?) {
                        mainHandler.post {
                            val cb = activeOnFinished
                            stop(notifyFinished = false)
                            cb?.invoke()
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        mainHandler.post {
                            val cb = activeOnFinished
                            stop(notifyFinished = false)
                            cb?.invoke()
                        }
                    }
                })
                val res = engine.speak(DUA_SPEECH_TEXT, TextToSpeech.QUEUE_FLUSH, null, DUA_ID)
                if (res != TextToSpeech.SUCCESS) {
                    val cb = activeOnFinished
                    stop(notifyFinished = false)
                    cb?.invoke()
                }
            }
            activeTts = ttsRef
        }
    }

    fun stop(notifyFinished: Boolean = false) {
        runOnMain {
            val cb = if (notifyFinished) activeOnFinished else null
            activeOnFinished = null
            releasePlayerOnly()
            runCatching { activeTts?.stop() }
            runCatching { activeTts?.shutdown() }
            activeTts = null
            _isPreparing.value = false
            _isPlaying.value = false
            _usingTtsFallback.value = false
            cb?.invoke()
        }
    }

    private fun releasePlayerOnly() {
        runCatching { activePlayer?.stop() }
        runCatching { activePlayer?.release() }
        activePlayer = null
    }

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) block() else mainHandler.post(block)
    }
}
