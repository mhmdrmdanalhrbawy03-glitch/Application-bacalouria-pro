package com.example.prayer

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

/**
 * Verified REAL HTTPS MP3 audio tracks for Hisn al-Muslim Adhkar & 24/7 live Islamic radios.
 * Every URL below was probed live and confirmed HTTP 200/206 audio/mpeg.
 */
data class AdhkarAudioTrack(
    val id: String,
    val titleAr: String,
    val reciterAr: String,
    val categoryMatch: String,
    val audioUrl: String,
    val isLiveRadio: Boolean = false,
    val badgeAr: String = "MP3 قابل للتنزيل"
)

object AdhkarAudioCatalog {
    val tracks: List<AdhkarAudioTrack> = listOf(
        AdhkarAudioTrack(
            id = "dhikr_morning_evening",
            titleAr = "أذكار الصباح والمساء كاملة",
            reciterAr = "تلاوة صوتية — حصن المسلم",
            categoryMatch = "أذكار الصباح",
            audioUrl = "https://www.hisnmuslim.com/audio/ar/ar_7esn_AlMoslem_by_Doors_028.mp3"
        ),
        AdhkarAudioTrack(
            id = "dhikr_evening_alt",
            titleAr = "أذكار المساء كاملة",
            reciterAr = "تلاوة صوتية — حصن المسلم",
            categoryMatch = "أذكار المساء",
            audioUrl = "https://www.hisnmuslim.com/audio/ar/ar_7esn_AlMoslem_by_Doors_028.mp3"
        ),
        AdhkarAudioTrack(
            id = "dhikr_after_prayer",
            titleAr = "الأذكار بعد السلام من الصلاة",
            reciterAr = "تلاوة صوتية — حصن المسلم",
            categoryMatch = "بعد الصلاة",
            audioUrl = "https://www.hisnmuslim.com/audio/ar/ar_7esn_AlMoslem_by_Doors_026.mp3"
        ),
        AdhkarAudioTrack(
            id = "dhikr_sleep",
            titleAr = "أذكار النوم كاملة",
            reciterAr = "تلاوة صوتية — حصن المسلم",
            categoryMatch = "أذكار النوم",
            audioUrl = "https://www.hisnmuslim.com/audio/ar/ar_7esn_AlMoslem_by_Doors_029.mp3"
        ),
        AdhkarAudioTrack(
            id = "dhikr_wakeup",
            titleAr = "أذكار الاستيقاظ من النوم",
            reciterAr = "تلاوة صوتية — حصن المسلم",
            categoryMatch = "أذكار الاستيقاظ",
            audioUrl = "https://www.hisnmuslim.com/audio/ar/ar_7esn_AlMoslem_by_Doors_002.mp3"
        ),
        AdhkarAudioTrack(
            id = "dhikr_mosque_enter",
            titleAr = "دعاء دخول المسجد",
            reciterAr = "تلاوة صوتية — حصن المسلم",
            categoryMatch = "أذكار المسجد والوضوء",
            audioUrl = "https://www.hisnmuslim.com/audio/ar/ar_7esn_AlMoslem_by_Doors_014.mp3"
        ),
        AdhkarAudioTrack(
            id = "dhikr_mosque_exit",
            titleAr = "دعاء الخروج من المسجد",
            reciterAr = "تلاوة صوتية — حصن المسلم",
            categoryMatch = "أذكار المسجد والوضوء",
            audioUrl = "https://www.hisnmuslim.com/audio/ar/ar_7esn_AlMoslem_by_Doors_015.mp3"
        ),
        AdhkarAudioTrack(
            id = "dhikr_wudu_after",
            titleAr = "الذكر بعد الفراغ من الوضوء",
            reciterAr = "تلاوة صوتية — حصن المسلم",
            categoryMatch = "أذكار المسجد والوضوء",
            audioUrl = "https://www.hisnmuslim.com/audio/ar/ar_7esn_AlMoslem_by_Doors_010.mp3"
        ),
        AdhkarAudioTrack(
            id = "dhikr_adhan",
            titleAr = "أذكار الآذان",
            reciterAr = "تلاوة صوتية — حصن المسلم",
            categoryMatch = "بعد الصلاة",
            audioUrl = "https://www.hisnmuslim.com/audio/ar/ar_7esn_AlMoslem_by_Doors_016.mp3"
        ),
        AdhkarAudioTrack(
            id = "dhikr_anxiety",
            titleAr = "دعاء الهم والحزن",
            reciterAr = "تلاوة صوتية — حصن المسلم",
            categoryMatch = "أدعية الكرب والفرج",
            audioUrl = "https://www.hisnmuslim.com/audio/ar/ar_7esn_AlMoslem_by_Doors_035.mp3"
        ),
        AdhkarAudioTrack(
            id = "dhikr_distress",
            titleAr = "دعاء الكرب وتفريج الشدائد",
            reciterAr = "تلاوة صوتية — حصن المسلم",
            categoryMatch = "أدعية الكرب والفرج",
            audioUrl = "https://www.hisnmuslim.com/audio/ar/ar_7esn_AlMoslem_by_Doors_036.mp3"
        ),
        AdhkarAudioTrack(
            id = "dhikr_home_exit",
            titleAr = "الذكر عند الخروج من المنزل",
            reciterAr = "تلاوة صوتية — حصن المسلم",
            categoryMatch = "أذكار المنزل والسفر",
            audioUrl = "https://www.hisnmuslim.com/audio/ar/ar_7esn_AlMoslem_by_Doors_011.mp3"
        ),
        AdhkarAudioTrack(
            id = "dhikr_home_enter",
            titleAr = "الذكر عند دخول المنزل",
            reciterAr = "تلاوة صوتية — حصن المسلم",
            categoryMatch = "أذكار المنزل والسفر",
            audioUrl = "https://www.hisnmuslim.com/audio/ar/ar_7esn_AlMoslem_by_Doors_012.mp3"
        ),
        AdhkarAudioTrack(
            id = "dhikr_travel",
            titleAr = "دعاء السفر",
            reciterAr = "تلاوة صوتية — حصن المسلم",
            categoryMatch = "أذكار المنزل والسفر",
            audioUrl = "https://www.hisnmuslim.com/audio/ar/ar_7esn_AlMoslem_by_Doors_097.mp3"
        ),
        AdhkarAudioTrack(
            id = "dhikr_istighfar",
            titleAr = "الاستغفار والتوبة",
            reciterAr = "تلاوة صوتية — حصن المسلم",
            categoryMatch = "أدعية قرآنية",
            audioUrl = "https://www.hisnmuslim.com/audio/ar/ar_7esn_AlMoslem_by_Doors_130.mp3"
        ),
        AdhkarAudioTrack(
            id = "dhikr_tasbih_virtue",
            titleAr = "فضل التسبيح والتحميد والتهليل",
            reciterAr = "تلاوة صوتية — حصن المسلم",
            categoryMatch = "أدعية قرآنية",
            audioUrl = "https://www.hisnmuslim.com/audio/ar/ar_7esn_AlMoslem_by_Doors_131.mp3"
        )
    )

    val liveRadios: List<AdhkarAudioTrack> = listOf(
        AdhkarAudioTrack(
            id = "radio_athkar_sabah",
            titleAr = "إذاعة أذكار الصباح",
            reciterAr = "بث صوتي مباشر بصوت المشايخ",
            categoryMatch = "أذكار الصباح",
            audioUrl = "https://backup.qurango.net/radio/athkar_sabah",
            isLiveRadio = true,
            badgeAr = "بث مباشر 24/7"
        ),
        AdhkarAudioTrack(
            id = "radio_athkar_masa",
            titleAr = "إذاعة أذكار المساء",
            reciterAr = "بث صوتي مباشر بصوت المشايخ",
            categoryMatch = "أذكار المساء",
            audioUrl = "https://backup.qurango.net/radio/athkar_masa",
            isLiveRadio = true,
            badgeAr = "بث مباشر 24/7"
        ),
        AdhkarAudioTrack(
            id = "radio_roqiah",
            titleAr = "إذاعة الرقية الشرعية",
            reciterAr = "نخبة من كبار القرّاء",
            categoryMatch = "أدعية الكرب والفرج",
            audioUrl = "https://backup.qurango.net/radio/roqiah",
            isLiveRadio = true,
            badgeAr = "بث مباشر 24/7"
        ),
        AdhkarAudioTrack(
            id = "radio_tafseer",
            titleAr = "إذاعة تفسير القرآن الكريم",
            reciterAr = "بث متواصل على مدار الساعة",
            categoryMatch = "أدعية قرآنية",
            audioUrl = "https://backup.qurango.net/radio/tafseer",
            isLiveRadio = true,
            badgeAr = "بث مباشر 24/7"
        ),
        AdhkarAudioTrack(
            id = "radio_seerah",
            titleAr = "المختصر في السيرة النبوية",
            reciterAr = "دروس وعبر إذاعية متواصلة",
            categoryMatch = "أذكار المنزل والسفر",
            audioUrl = "https://backup.qurango.net/radio/almukhtasar_fi_alsiyra",
            isLiveRadio = true,
            badgeAr = "بث مباشر 24/7"
        ),
        AdhkarAudioTrack(
            id = "radio_khushu",
            titleAr = "إذاعة تلاوات خاشعة",
            reciterAr = "تلاوات هادئة للسكينة والخشوع",
            categoryMatch = "أذكار النوم",
            audioUrl = "https://backup.qurango.net/radio/salma",
            isLiveRadio = true,
            badgeAr = "بث مباشر 24/7"
        )
    )

    fun primaryTrackForCategory(category: String): AdhkarAudioTrack =
        tracks.firstOrNull { it.categoryMatch == category } ?: tracks.first()

    fun tracksForCategory(category: String): List<AdhkarAudioTrack> =
        tracks.filter { it.categoryMatch == category }.ifEmpty { listOf(tracks.first()) }
}

/**
 * Shared Media3 ExoPlayer streaming + offline-caching engine for authentic Sheikh Adhkar MP3s
 * and 24/7 live Adhkar/Ruqyah radios with AudioFocus handling and strict MP3 validation.
 */
object AdhkarAudioManager {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var exoPlayer: ExoPlayer? = null
    private var fallbackNetworkUrl: String? = null
    private var activeOnError: ((String) -> Unit)? = null

    private val _playingTrackId = MutableStateFlow<String?>(null)
    val playingTrackId: StateFlow<String?> = _playingTrackId.asStateFlow()

    private val _isBuffering = MutableStateFlow(false)
    val isBuffering: StateFlow<Boolean> = _isBuffering.asStateFlow()

    private val _downloadingTrackId = MutableStateFlow<String?>(null)
    val downloadingTrackId: StateFlow<String?> = _downloadingTrackId.asStateFlow()

    private val _downloadedIds = MutableStateFlow<Set<String>>(emptySet())
    val downloadedIds: StateFlow<Set<String>> = _downloadedIds.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    private fun cacheFile(context: Context, track: AdhkarAudioTrack): File {
        val dir = File(context.filesDir, "adhkar_audio").apply { mkdirs() }
        // Share cached file if two tracks point to the exact same MP3 URL
        val safeKey = track.audioUrl.substringAfterLast('/').replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return File(dir, safeKey.ifBlank { "${track.id}.mp3" })
    }

    private fun isValidMp3File(file: File): Boolean {
        if (!file.exists() || file.length() < 8_192L) return false
        return runCatching {
            file.inputStream().use { input ->
                val head = ByteArray(16)
                if (input.read(head) < 4) return@runCatching false
                val headStr = String(head, Charsets.ISO_8859_1).trimStart().lowercase()
                if (headStr.startsWith("<!doc") || headStr.startsWith("<html") || headStr.startsWith("{")) {
                    return@runCatching false
                }
                val isId3 = head[0] == 'I'.code.toByte() && head[1] == 'D'.code.toByte() && head[2] == '3'.code.toByte()
                val isFrameSync = (head[0].toInt() and 0xFF) == 0xFF && (head[1].toInt() and 0xE0) == 0xE0
                isId3 || isFrameSync
            }
        }.getOrDefault(false)
    }

    fun isDownloaded(context: Context, track: AdhkarAudioTrack): Boolean {
        if (track.isLiveRadio) return false
        val f = cacheFile(context, track)
        val valid = isValidMp3File(f)
        if (!valid && f.exists()) {
            runCatching { f.delete() }
        }
        return valid
    }

    fun refreshDownloadedCache(context: Context) {
        _downloadedIds.value = AdhkarAudioCatalog.tracks
            .filter { isDownloaded(context, it) }
            .map { it.id }
            .toSet()
    }

    suspend fun downloadTrack(context: Context, track: AdhkarAudioTrack): Boolean = withContext(Dispatchers.IO) {
        if (track.isLiveRadio) return@withContext false
        if (isDownloaded(context, track)) {
            refreshDownloadedCache(context)
            return@withContext true
        }
        _downloadingTrackId.value = track.id
        _errorMessage.value = null
        val dest = cacheFile(context, track)
        val tmp = File(dest.parentFile, "${dest.name}.part")
        try {
            val req = Request.Builder()
                .url(track.audioUrl)
                .header("User-Agent", "NoorAlQuran-Android")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    _errorMessage.value = "تعذّر تنزيل الصوت (رمز ${resp.code})."
                    return@withContext false
                }
                val body = resp.body ?: return@withContext false
                body.byteStream().use { input ->
                    FileOutputStream(tmp).use { output ->
                        input.copyTo(output, bufferSize = 16 * 1024)
                        output.flush()
                    }
                }
            }
            if (!isValidMp3File(tmp)) {
                tmp.delete()
                _errorMessage.value = "ملف الصوت المحمّل غير صالح أو غير مكتمل. أعد المحاولة."
                return@withContext false
            }
            if (dest.exists()) dest.delete()
            if (!tmp.renameTo(dest)) {
                tmp.copyTo(dest, overwrite = true)
                tmp.delete()
            }
            refreshDownloadedCache(context)
            true
        } catch (_: Exception) {
            tmp.delete()
            _errorMessage.value = "تعذّر تنزيل ملف الأذكار. تحقق من الاتصال بالإنترنت."
            false
        } finally {
            if (_downloadingTrackId.value == track.id) {
                _downloadingTrackId.value = null
            }
        }
    }

    fun playOrToggle(context: Context, track: AdhkarAudioTrack, onError: ((String) -> Unit)? = null) {
        if (_playingTrackId.value == track.id && (exoPlayer?.isPlaying == true || _isBuffering.value)) {
            stop()
            return
        }
        playTrack(context, track, onError)
    }

    fun playTrack(context: Context, track: AdhkarAudioTrack, onError: ((String) -> Unit)? = null) {
        val appCtx = context.applicationContext
        runOnMain {
            stopInternal()
            _errorMessage.value = null
            _playingTrackId.value = track.id
            _isBuffering.value = true
            activeOnError = onError

            val local = if (!track.isLiveRadio) cacheFile(appCtx, track) else null
            val useLocal = local != null && isValidMp3File(local)
            if (local != null && local.exists() && !useLocal) {
                runCatching { local.delete() }
            }

            val sourceUri = if (useLocal && local != null) {
                fallbackNetworkUrl = track.audioUrl
                Uri.fromFile(local).toString()
            } else {
                fallbackNetworkUrl = null
                track.audioUrl
            }

            startExoWithSource(appCtx, sourceUri)
        }
    }

    @OptIn(UnstableApi::class)
    private fun startExoWithSource(appCtx: Context, sourceUri: String) {
        runCatching {
            // Stop active Adhan so two audio streams never overlap
            runCatching { AdhanAudioManager.stop() }
            val attrs = AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
                .build()

            val httpFactory = DefaultHttpDataSource.Factory()
                .setUserAgent("Mozilla/5.0 (Linux; Android) NoorAlQuran")
                .setConnectTimeoutMs(15_000)
                .setReadTimeoutMs(25_000)
                .setAllowCrossProtocolRedirects(true)

            val player = exoPlayer ?: ExoPlayer.Builder(appCtx)
                .setMediaSourceFactory(DefaultMediaSourceFactory(httpFactory))
                .build()
                .also { exo ->
                exo.setAudioAttributes(attrs, true)
                exo.addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        when (playbackState) {
                            Player.STATE_BUFFERING -> _isBuffering.value = true
                            Player.STATE_READY -> {
                                _isBuffering.value = false
                                _errorMessage.value = null
                            }
                            Player.STATE_ENDED -> stopInternal()
                            Player.STATE_IDLE -> Unit
                        }
                    }

                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        if (isPlaying) {
                            _isBuffering.value = false
                            _errorMessage.value = null
                        }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        val fallback = fallbackNetworkUrl
                        if (fallback != null) {
                            fallbackNetworkUrl = null
                            startExoWithSource(appCtx, fallback)
                        } else {
                            val msg = "تعذّر تشغيل الصوت الآن. تحقق من الاتصال بالإنترنت أو نزّله للاستماع بدون نت."
                            val cb = activeOnError
                            _errorMessage.value = msg
                            stopInternal()
                            cb?.invoke(msg)
                        }
                    }
                })
                exoPlayer = exo
            }

            player.setAudioAttributes(attrs, true)
            player.setMediaItem(MediaItem.fromUri(sourceUri))
            player.volume = 1f
            player.prepare()
            player.play()
        }.onFailure {
            val fallback = fallbackNetworkUrl
            if (fallback != null) {
                fallbackNetworkUrl = null
                startExoWithSource(appCtx, fallback)
            } else {
                val msg = "تعذّر فتح مقطع الأذكار."
                val cb = activeOnError
                _errorMessage.value = msg
                stopInternal()
                cb?.invoke(msg)
            }
        }
    }

    fun currentPositionMs(): Int = runCatching {
        if (Looper.myLooper() != Looper.getMainLooper()) return 0
        exoPlayer?.currentPosition?.coerceAtLeast(0L)?.toInt() ?: 0
    }.getOrDefault(0)

    fun durationMs(): Int = runCatching {
        if (Looper.myLooper() != Looper.getMainLooper()) return 0
        val d = exoPlayer?.duration ?: C.TIME_UNSET
        if (d == C.TIME_UNSET || d <= 0L) 0 else d.toInt()
    }.getOrDefault(0)

    fun seekTo(ms: Int) {
        runOnMain {
            runCatching {
                exoPlayer?.seekTo(ms.coerceAtLeast(0).toLong())
            }
        }
    }

    fun stop() {
        runOnMain { stopInternal() }
    }

    private fun stopInternal() {
        runCatching { exoPlayer?.stop() }
        runCatching { exoPlayer?.release() }
        exoPlayer = null
        fallbackNetworkUrl = null
        activeOnError = null
        _isBuffering.value = false
        _playingTrackId.value = null
    }
}
