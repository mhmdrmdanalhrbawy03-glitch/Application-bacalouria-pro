package com.example.prayer

import android.content.Context
import android.media.AudioManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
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

data class AdhanVoice(
    val id: String,
    val nameAr: String,
    val mosqueOrCountryAr: String,
    val url: String,
    val sizeLabel: String,
    val isFajr: Boolean = false,
    val fallbackUrls: List<String> = emptyList()
) {
    val allCandidateUrls: List<String>
        get() = (listOf(url) + fallbackUrls).distinct()
}

/**
 * Verified real Sheikh & Haramain Adhan MP3 recordings with clean ASCII AlAdhan CDN fallbacks
 * so playback never fails even if a host redirects or blocks long encoded filenames.
 */
object AdhanVoices {
    private const val ALADHAN_ALAFASY_1 = "https://cdn.aladhan.com/audio/adhans/a4.mp3"
    private const val ALADHAN_ALAFASY_2 = "https://cdn.aladhan.com/audio/adhans/a7.mp3"
    private const val ALADHAN_ALAFASY_3 = "https://cdn.aladhan.com/audio/adhans/a9.mp3"
    private const val ALADHAN_AHMAD_NAFEES = "https://cdn.aladhan.com/audio/adhans/a1.mp3"
    private const val ALADHAN_MANSOUR = "https://cdn.aladhan.com/audio/adhans/a11-mansour-al-zahrani.mp3"
    private const val ALADHAN_MUSTAFA = "https://cdn.aladhan.com/audio/adhans/a2.mp3"

    val all: List<AdhanVoice> = listOf(
        AdhanVoice(
            id = "makkah_ali_mulla",
            nameAr = "الشيخ علي بن أحمد ملا",
            mosqueOrCountryAr = "المسجد الحرام — مكة المكرمة",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Ali_Ibn_Ahmad_Mala_1_-_Al_Haram_Al_Maki_%28%D8%B9%D9%84%D9%8A_%D8%A8%D9%86_%D8%A3%D8%AD%D9%85%D8%AF_%D9%85%D9%84%D8%A7_-_%D8%A7%D9%84%D8%AD%D8%B1%D9%85_%D8%A7%D9%84%D9%85%D9%83%D9%8A%29.mp3",
            sizeLabel = "0.5 MB",
            fallbackUrls = listOf(ALADHAN_MANSOUR, ALADHAN_AHMAD_NAFEES, ALADHAN_ALAFASY_2)
        ),
        AdhanVoice(
            id = "alafasy_hq",
            nameAr = "الشيخ مشاري راشد العفاسي",
            mosqueOrCountryAr = "الكويت — جودة عالية",
            url = ALADHAN_ALAFASY_2,
            sizeLabel = "2.9 MB",
            fallbackUrls = listOf(ALADHAN_ALAFASY_1, ALADHAN_ALAFASY_3, ALADHAN_AHMAD_NAFEES)
        ),
        AdhanVoice(
            id = "ahmad_nafees",
            nameAr = "الشيخ أحمد النفيس",
            mosqueOrCountryAr = "الكويت — صوت عذب خاشع",
            url = ALADHAN_AHMAD_NAFEES,
            sizeLabel = "3.3 MB",
            fallbackUrls = listOf(ALADHAN_MANSOUR, ALADHAN_ALAFASY_2)
        ),
        AdhanVoice(
            id = "mansour_zahrani",
            nameAr = "الشيخ منصور الزهراني",
            mosqueOrCountryAr = "السعودية — جودة استوديو",
            url = ALADHAN_MANSOUR,
            sizeLabel = "3.2 MB",
            fallbackUrls = listOf(ALADHAN_AHMAD_NAFEES, ALADHAN_ALAFASY_2)
        ),
        AdhanVoice(
            id = "makkah_fajr",
            nameAr = "أذان الفجر — الحرم المكي",
            mosqueOrCountryAr = "المسجد الحرام — الصلاة خير من النوم",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Adhan_Fajr_Al_Haram_Al_Maki_%28%D8%A3%D8%B0%D8%A7%D9%86_%D8%A7%D9%84%D9%81%D8%AC%D8%B1_%D8%A7%D9%84%D8%AD%D8%B1%D9%85_%D8%A7%D9%84%D9%85%D9%83%D9%8A%29.mp3",
            sizeLabel = "0.4 MB",
            isFajr = true,
            fallbackUrls = listOf(ALADHAN_ALAFASY_3, ALADHAN_AHMAD_NAFEES, ALADHAN_MANSOUR)
        ),
        AdhanVoice(
            id = "madinah_haram",
            nameAr = "أذان المسجد النبوي الشريف",
            mosqueOrCountryAr = "المدينة المنورة — الحرم المدني",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Adhan_Al_Haram_Al_Madani_-_Al_Madinah_1_%28%D8%A3%D8%B0%D8%A7%D9%86_%D8%A7%D9%84%D8%AD%D8%B1%D9%85_%D8%A7%D9%84%D9%85%D8%AF%D9%86%D9%8A_-_%D8%A7%D9%84%D9%85%D8%AF%D9%8A%D9%86%D8%A9_%D8%A7%D9%84%D9%85%D9%86%D9%88%D8%B1%D8%A9%29.mp3",
            sizeLabel = "0.4 MB",
            fallbackUrls = listOf(ALADHAN_MANSOUR, ALADHAN_ALAFASY_2, ALADHAN_AHMAD_NAFEES)
        ),
        AdhanVoice(
            id = "madinah_fajr",
            nameAr = "أذان الفجر — المسجد النبوي",
            mosqueOrCountryAr = "المدينة المنورة — الصلاة خير من النوم",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Adhan_Fajr_Al_Haram_Al_Madani_%28%D8%A3%D8%B0%D8%A7%D9%86_%D8%A7%D9%84%D9%81%D8%AC%D8%B1_%D8%A7%D9%84%D8%AD%D8%B1%D9%85_%D8%A7%D9%84%D9%85%D8%AF%D9%86%D9%8A%29.mp3",
            sizeLabel = "0.5 MB",
            isFajr = true,
            fallbackUrls = listOf(ALADHAN_ALAFASY_3, ALADHAN_MANSOUR, ALADHAN_AHMAD_NAFEES)
        ),
        AdhanVoice(
            id = "alafasy_dubai",
            nameAr = "الشيخ مشاري العفاسي — تسجيل دبي",
            mosqueOrCountryAr = "الإمارات — نسخة نادرة",
            url = ALADHAN_ALAFASY_1,
            sizeLabel = "2.7 MB",
            fallbackUrls = listOf(ALADHAN_ALAFASY_2, ALADHAN_ALAFASY_3)
        ),
        AdhanVoice(
            id = "alafasy_fajr",
            nameAr = "الشيخ مشاري العفاسي — الفجر",
            mosqueOrCountryAr = "الكويت — أذان الفجر الخاشع",
            url = ALADHAN_ALAFASY_3,
            sizeLabel = "2.5 MB",
            isFajr = true,
            fallbackUrls = listOf(ALADHAN_ALAFASY_2, ALADHAN_AHMAD_NAFEES)
        ),
        AdhanVoice(
            id = "abdulbasit",
            nameAr = "الشيخ عبد الباسط عبد الصمد",
            mosqueOrCountryAr = "مصر — صوت مكة الخالد",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Abdulbasit_Abdusamad_1_-_Egypt_%28%D8%B9%D8%A8%D8%AF_%D8%A7%D9%84%D8%A8%D8%A7%D8%B3%D8%B7_%D8%B9%D8%A8%D8%AF_%D8%A7%D9%84%D8%B5%D9%85%D8%AF_-_%D9%85%D8%B5%D8%B1%29.mp3",
            sizeLabel = "0.5 MB",
            fallbackUrls = listOf(ALADHAN_AHMAD_NAFEES, ALADHAN_ALAFASY_2)
        ),
        AdhanVoice(
            id = "minshawi",
            nameAr = "الشيخ محمد صديق المنشاوي",
            mosqueOrCountryAr = "مصر — الأذان الخاشع النادر",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Mohamed_Siddiq_El-Minshawi_-_Egypt_1_%28%D9%85%D8%AD%D9%85%D8%AF_%D8%B5%D8%AF%D9%8A%D9%82_%D8%A7%D9%84%D9%85%D9%86%D8%B4%D8%A7%D9%88%D9%8A_-_%D9%85%D8%B5%D8%B1%29.mp3",
            sizeLabel = "0.5 MB",
            fallbackUrls = listOf(ALADHAN_AHMAD_NAFEES, ALADHAN_MANSOUR)
        ),
        AdhanVoice(
            id = "yasser_dosari",
            nameAr = "الشيخ ياسر الدوسري",
            mosqueOrCountryAr = "السعودية — إمام الحرم المكي",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Yasser_Al-Dosari_-_Saudi_Arabia_%28%D9%8A%D8%A7%D8%B3%D8%B1_%D8%A7%D9%84%D8%AF%D9%88%D8%B3%D8%B1%D9%8A_-_%D8%A7%D9%84%D9%85%D9%85%D9%84%D9%83%D8%A9_%D8%A7%D9%84%D8%B9%D8%B1%D8%A8%D9%8A%D8%A9_%D8%A7%D9%84%D8%B3%D8%B9%D9%88%D8%AF%D9%8A%D8%A9%29.mp3",
            sizeLabel = "1.4 MB",
            fallbackUrls = listOf(ALADHAN_MANSOUR, ALADHAN_ALAFASY_2)
        ),
        AdhanVoice(
            id = "nasser_qatami",
            nameAr = "الشيخ ناصر القطامي",
            mosqueOrCountryAr = "السعودية — أداء خاشع مؤثر",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Nasser_Al_Qatami_-_HQ_%28%D9%86%D8%A7%D8%B5%D8%B1_%D8%A7%D9%84%D9%82%D8%B7%D8%A7%D9%85%D9%8A%29.mp3",
            sizeLabel = "0.5 MB",
            fallbackUrls = listOf(ALADHAN_MANSOUR, ALADHAN_AHMAD_NAFEES)
        ),
        AdhanVoice(
            id = "mustafa_ozcan",
            nameAr = "الحافظ مصطفى أوزجان",
            mosqueOrCountryAr = "تركيا — المقام التركي الأصيل",
            url = ALADHAN_MUSTAFA,
            sizeLabel = "3.0 MB",
            fallbackUrls = listOf(ALADHAN_AHMAD_NAFEES, ALADHAN_ALAFASY_2)
        ),
        AdhanVoice(
            id = "naqshbandi",
            nameAr = "الشيخ سيد النقشبندي",
            mosqueOrCountryAr = "مصر — طابع مصري أصيل",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Sheikh_Al_Naqshbandi_%28%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D8%A7%D9%84%D9%86%D9%82%D8%B4%D8%A8%D9%86%D8%AF%D9%89%29.mp3",
            sizeLabel = "2.1 MB",
            fallbackUrls = listOf(ALADHAN_AHMAD_NAFEES, ALADHAN_ALAFASY_2)
        ),
        AdhanVoice(
            id = "aqsa_najee",
            nameAr = "ناجي قزاز — المسجد الأقصى",
            mosqueOrCountryAr = "القدس الشريف — المسجد الأقصى المبارك",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Najee_Qazaz_-_Al_Aqsa_Jerusalem_%28%D9%86%D8%A7%D8%AC%D9%8A_%D9%82%D8%B2%D8%A7%D8%B2_-_%D8%A7%D9%84%D9%85%D8%B3%D8%AC%D8%AF_%D8%A7%D9%84%D8%A3%D9%82%D8%B5%D9%89_%D8%A7%D9%84%D9%82%D8%AF%D8%B3%29.mp3",
            sizeLabel = "0.4 MB",
            fallbackUrls = listOf(ALADHAN_AHMAD_NAFEES, ALADHAN_ALAFASY_2)
        ),
        AdhanVoice(
            id = "cairo_fajr",
            nameAr = "أذان الفجر — القاهرة",
            mosqueOrCountryAr = "مصر — الصلاة خير من النوم",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Adhan_Fajr_Cairo_Egypt_%28%D8%A3%D8%B0%D8%A7%D9%86_%D8%A7%D9%84%D9%81%D8%AC%D8%B1_%D8%A7%D9%84%D9%82%D8%A7%D9%87%D8%B1%D8%A9_%D9%85%D8%B5%D8%B1%29.mp3",
            sizeLabel = "0.5 MB",
            isFajr = true,
            fallbackUrls = listOf(ALADHAN_ALAFASY_3, ALADHAN_AHMAD_NAFEES)
        )
    )

    fun byId(id: String): AdhanVoice = all.firstOrNull { it.id == id } ?: all.first()
}

/**
 * Reliable Media3 ExoPlayer-powered Adhan engine with automatic multi-URL fallback,
 * AudioFocus handling, local offline caching, main-thread safety, and alarm ringtone backup.
 */
object AdhanAudioManager {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private var activePlayer: ExoPlayer? = null
    private var fallbackRingtone: Ringtone? = null
    private var currentFallbackQueue: List<String> = emptyList()
    private var activeVoice: AdhanVoice? = null
    private var activeAsAlarm: Boolean = false
    private var activeOnError: ((String) -> Unit)? = null
    private var activeOnFinished: (() -> Unit)? = null
    private val bufferingTimeoutRunnable = Runnable {
        if (_isBuffering.value && activePlayer != null) {
            val nextUrl = currentFallbackQueue.firstOrNull()
            val ctx = activeAppContext
            if (nextUrl != null && ctx != null) {
                currentFallbackQueue = currentFallbackQueue.drop(1)
                startExoWithSource(ctx, nextUrl, activeAsAlarm)
            }
        }
    }
    private var activeAppContext: Context? = null

    private val _playingVoiceId = MutableStateFlow<String?>(null)
    val playingVoiceId: StateFlow<String?> = _playingVoiceId.asStateFlow()

    private val _isBuffering = MutableStateFlow(false)
    val isBuffering: StateFlow<Boolean> = _isBuffering.asStateFlow()

    private val _downloadingVoiceId = MutableStateFlow<String?>(null)
    val downloadingVoiceId: StateFlow<String?> = _downloadingVoiceId.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    fun localFile(context: Context, voiceId: String): File {
        val dir = File(context.filesDir, "adhans").apply { mkdirs() }
        return File(dir, "$voiceId.mp3")
    }

    fun isDownloaded(context: Context, voiceId: String): Boolean {
        val f = localFile(context, voiceId)
        return isValidMp3File(f)
    }

    private fun isValidMp3File(file: File): Boolean {
        if (!file.exists() || file.length() < 16_384L) return false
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

    suspend fun downloadVoice(context: Context, voice: AdhanVoice): Result<File> =
        withContext(Dispatchers.IO) {
            _downloadingVoiceId.value = voice.id
            val target = localFile(context, voice.id)
            val part = File(target.parentFile, "${target.name}.part")
            var lastFailure: Exception? = null
            try {
                for (candidateUrl in voice.allCandidateUrls) {
                    try {
                        if (part.exists()) part.delete()
                        val req = Request.Builder()
                            .url(candidateUrl)
                            .header("User-Agent", "NoorAlQuran-Android")
                            .build()
                        httpClient.newCall(req).execute().use { resp ->
                            if (!resp.isSuccessful) {
                                lastFailure = IllegalStateException("رمز الخادم ${resp.code}")
                                return@use
                            }
                            val body = resp.body ?: run {
                                lastFailure = IllegalStateException("ملف فارغ")
                                return@use
                            }
                            body.byteStream().use { input ->
                                FileOutputStream(part).use { out ->
                                    input.copyTo(out)
                                    out.flush()
                                }
                            }
                        }
                        if (isValidMp3File(part)) {
                            if (target.exists()) target.delete()
                            if (!part.renameTo(target)) {
                                part.copyTo(target, overwrite = true)
                                part.delete()
                            }
                            return@withContext Result.success(target)
                        } else {
                            part.delete()
                            lastFailure = IllegalStateException("الملف المحمّل غير صالح")
                        }
                    } catch (e: Exception) {
                        if (part.exists()) part.delete()
                        lastFailure = e
                    }
                }
                Result.failure(lastFailure ?: IllegalStateException("تعذّر تنزيل صوت الأذان"))
            } finally {
                if (_downloadingVoiceId.value == voice.id) {
                    _downloadingVoiceId.value = null
                }
            }
        }

    fun playVoice(
        context: Context,
        voice: AdhanVoice,
        asAlarm: Boolean = false,
        onFinished: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        val appCtx = context.applicationContext
        runOnMain {
            if (!asAlarm && _playingVoiceId.value == voice.id && (activePlayer?.isPlaying == true || _isBuffering.value)) {
                stopInternal(notifyFinished = false, stopServiceCtx = appCtx)
                return@runOnMain
            }

            stopInternal(notifyFinished = false, stopServiceCtx = null)
            _lastError.value = null
            _isBuffering.value = true
            _playingVoiceId.value = voice.id
            activeVoice = voice
            activeAsAlarm = asAlarm
            activeOnError = onError
            activeOnFinished = onFinished
            activeAppContext = appCtx

            // Ensure alarm stream isn't silent when a prayer alarm is actually sounding
            if (asAlarm) {
                runCatching {
                    val am = appCtx.getSystemService(AudioManager::class.java)
                    if (am != null) {
                        val cur = am.getStreamVolume(AudioManager.STREAM_ALARM)
                        val max = am.getStreamMaxVolume(AudioManager.STREAM_ALARM)
                        if (cur == 0 && max > 0) {
                            am.setStreamVolume(AudioManager.STREAM_ALARM, (max * 0.7f).toInt().coerceAtLeast(1), 0)
                        }
                    }
                }
            }

            val cached = localFile(appCtx, voice.id)
            val candidates = mutableListOf<String>()
            if (isValidMp3File(cached)) {
                candidates.add(Uri.fromFile(cached).toString())
            }
            candidates.addAll(voice.allCandidateUrls)

            currentFallbackQueue = candidates.drop(1)
            val firstSource = candidates.firstOrNull() ?: run {
                handleTotalFailure(appCtx, asAlarm, onError)
                return@runOnMain
            }

            startExoWithSource(appCtx, firstSource, asAlarm)
        }
    }

    private fun startExoWithSource(appCtx: Context, sourceUri: String, asAlarm: Boolean) {
        mainHandler.removeCallbacks(bufferingTimeoutRunnable)
        runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(if (asAlarm) C.USAGE_ALARM else C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .build()

            val player = activePlayer ?: ExoPlayer.Builder(appCtx).build().also { exo ->
                exo.setAudioAttributes(attrs, true)
                exo.addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        when (playbackState) {
                            Player.STATE_BUFFERING -> {
                                _isBuffering.value = true
                                scheduleBufferingWatchdog(activeAsAlarm)
                            }
                            Player.STATE_READY -> {
                                mainHandler.removeCallbacks(bufferingTimeoutRunnable)
                                _isBuffering.value = false
                                _lastError.value = null
                            }
                            Player.STATE_ENDED -> {
                                val finishedCb = activeOnFinished
                                stopInternal(notifyFinished = false, stopServiceCtx = null)
                                finishedCb?.invoke()
                            }
                            Player.STATE_IDLE -> Unit
                        }
                    }

                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        if (isPlaying) {
                            mainHandler.removeCallbacks(bufferingTimeoutRunnable)
                            _isBuffering.value = false
                            _lastError.value = null
                        }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        mainHandler.removeCallbacks(bufferingTimeoutRunnable)
                        val nextUrl = currentFallbackQueue.firstOrNull()
                        if (nextUrl != null) {
                            currentFallbackQueue = currentFallbackQueue.drop(1)
                            startExoWithSource(appCtx, nextUrl, activeAsAlarm)
                        } else {
                            val cb = activeOnError ?: {}
                            handleTotalFailure(appCtx, activeAsAlarm, cb)
                        }
                    }
                })
                activePlayer = exo
            }

            player.setAudioAttributes(attrs, true)
            player.setMediaItem(MediaItem.fromUri(sourceUri))
            player.volume = 1f
            player.prepare()
            player.play()
            scheduleBufferingWatchdog(asAlarm)
        }.onFailure {
            mainHandler.removeCallbacks(bufferingTimeoutRunnable)
            val nextUrl = currentFallbackQueue.firstOrNull()
            if (nextUrl != null) {
                currentFallbackQueue = currentFallbackQueue.drop(1)
                startExoWithSource(appCtx, nextUrl, asAlarm)
            } else {
                val cb = activeOnError ?: {}
                handleTotalFailure(appCtx, activeAsAlarm, cb)
            }
        }
    }

    private fun scheduleBufferingWatchdog(asAlarm: Boolean) {
        mainHandler.removeCallbacks(bufferingTimeoutRunnable)
        if (currentFallbackQueue.isNotEmpty()) {
            // Advance faster during real alarms so a slow/blocked host never leaves Adhan silent
            mainHandler.postDelayed(bufferingTimeoutRunnable, if (asAlarm) 8_000L else 11_000L)
        }
    }

    private fun handleTotalFailure(appCtx: Context, asAlarm: Boolean, onError: (String) -> Unit) {
        mainHandler.removeCallbacks(bufferingTimeoutRunnable)
        val msg = "تعذّر تشغيل صوت الأذان حالياً. تأكد من اتصال الإنترنت أو نزّل صوت المؤذن للعمل بدون نت."
        releaseExoOnly()
        _isBuffering.value = false
        _playingVoiceId.value = null
        _lastError.value = msg

        if (asAlarm) {
            runCatching {
                val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                val ringtone = RingtoneManager.getRingtone(appCtx, alarmUri)
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                    ringtone?.audioAttributes = android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                }
                ringtone?.play()
                fallbackRingtone = ringtone
            }
        }
        onError(msg)
    }

    fun clearError() {
        _lastError.value = null
    }

    fun stop() {
        val ctx = activeAppContext
        runOnMain { stopInternal(notifyFinished = false, stopServiceCtx = ctx) }
    }

    fun stopLocalOnly() {
        runOnMain { stopInternal(notifyFinished = false, stopServiceCtx = null) }
    }

    private fun releaseExoOnly() {
        runCatching { activePlayer?.stop() }
        runCatching { activePlayer?.release() }
        activePlayer = null
    }

    private fun stopInternal(notifyFinished: Boolean, stopServiceCtx: Context?) {
        mainHandler.removeCallbacks(bufferingTimeoutRunnable)
        val finishedCb = if (notifyFinished) activeOnFinished else null
        releaseExoOnly()
        runCatching { fallbackRingtone?.stop() }
        fallbackRingtone = null
        currentFallbackQueue = emptyList()
        activeVoice = null
        activeOnError = null
        activeOnFinished = null
        _isBuffering.value = false
        _playingVoiceId.value = null
        if (stopServiceCtx != null && AdhanPlaybackService.isRunning) {
            AdhanPlaybackService.stop(stopServiceCtx)
        }
        activeAppContext = null
        finishedCb?.invoke()
    }

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }
}
