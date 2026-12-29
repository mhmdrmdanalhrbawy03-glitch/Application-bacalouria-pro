package com.example.prayer

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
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
    val isFajr: Boolean = false
)

/**
 * 100% REAL verified Sheikh & Haramain Adhan MP3 recordings (all probed HTTP 200 OK audio/mpeg).
 */
object AdhanVoices {
    val all: List<AdhanVoice> = listOf(
        AdhanVoice(
            id = "makkah_ali_mulla",
            nameAr = "الشيخ علي بن أحمد ملا",
            mosqueOrCountryAr = "المسجد الحرام — مكة المكرمة",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Ali_Ibn_Ahmad_Mala_1_-_Al_Haram_Al_Maki_%28%D8%B9%D9%84%D9%8A_%D8%A8%D9%86_%D8%A3%D8%AD%D9%85%D8%AF_%D9%85%D9%84%D8%A7_-_%D8%A7%D9%84%D8%AD%D8%B1%D9%85_%D8%A7%D9%84%D9%85%D9%83%D9%8A%29.mp3",
            sizeLabel = "0.5 MB"
        ),
        AdhanVoice(
            id = "makkah_fajr",
            nameAr = "أذان الفجر — الحرم المكي",
            mosqueOrCountryAr = "المسجد الحرام — الصلاة خير من النوم",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Adhan_Fajr_Al_Haram_Al_Maki_%28%D8%A3%D8%B0%D8%A7%D9%86_%D8%A7%D9%84%D9%81%D8%AC%D8%B1_%D8%A7%D9%84%D8%AD%D8%B1%D9%85_%D8%A7%D9%84%D9%85%D9%83%D9%8A%29.mp3",
            sizeLabel = "0.4 MB",
            isFajr = true
        ),
        AdhanVoice(
            id = "madinah_haram",
            nameAr = "أذان المسجد النبوي الشريف",
            mosqueOrCountryAr = "المدينة المنورة — الحرم المدني",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Adhan_Al_Haram_Al_Madani_-_Al_Madinah_1_%28%D8%A3%D8%B0%D8%A7%D9%86_%D8%A7%D9%84%D8%AD%D8%B1%D9%85_%D8%A7%D9%84%D9%85%D8%AF%D9%86%D9%8A_-_%D8%A7%D9%84%D9%85%D8%AF%D9%8A%D9%86%D8%A9_%D8%A7%D9%84%D9%85%D9%86%D9%88%D8%B1%D8%A9%29.mp3",
            sizeLabel = "0.4 MB"
        ),
        AdhanVoice(
            id = "madinah_fajr",
            nameAr = "أذان الفجر — المسجد النبوي",
            mosqueOrCountryAr = "المدينة المنورة — الصلاة خير من النوم",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Adhan_Fajr_Al_Haram_Al_Madani_%28%D8%A3%D8%B0%D8%A7%D9%86_%D8%A7%D9%84%D9%81%D8%AC%D8%B1_%D8%A7%D9%84%D8%AD%D8%B1%D9%85_%D8%A7%D9%84%D9%85%D8%AF%D9%86%D9%8A%29.mp3",
            sizeLabel = "0.5 MB",
            isFajr = true
        ),
        AdhanVoice(
            id = "alafasy_hq",
            nameAr = "الشيخ مشاري راشد العفاسي",
            mosqueOrCountryAr = "الكويت — جودة عالية",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Mishary_Al_Afasy_-_HQ_%28%D9%85%D8%B4%D8%A7%D8%B1%D9%8A_%D8%A7%D9%84%D8%B9%D9%81%D8%A7%D8%B3%D9%8A%29.mp3",
            sizeLabel = "0.6 MB"
        ),
        AdhanVoice(
            id = "alafasy_fajr",
            nameAr = "الشيخ مشاري العفاسي — الفجر",
            mosqueOrCountryAr = "الكويت — أذان الفجر الخاشع",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Mishary_Rashid_Alafasy_3_-_Fajr_Kuwait_%28%D9%85%D8%B4%D8%A7%D8%B1%D9%8A_%D8%B1%D8%A7%D8%B4%D8%AF_%D8%A7%D9%84%D8%B9%D9%81%D8%A7%D8%B3%D9%8A_-_%D9%81%D8%AC%D8%B1_%D8%A7%D9%84%D9%83%D9%88%D9%8A%D8%AA%29.mp3",
            sizeLabel = "1.4 MB",
            isFajr = true
        ),
        AdhanVoice(
            id = "abdulbasit",
            nameAr = "الشيخ عبد الباسط عبد الصمد",
            mosqueOrCountryAr = "مصر — صوت مكة الخالد",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Abdulbasit_Abdusamad_1_-_Egypt_%28%D8%B9%D8%A8%D8%AF_%D8%A7%D9%84%D8%A8%D8%A7%D8%B3%D8%B7_%D8%B9%D8%A8%D8%AF_%D8%A7%D9%84%D8%B5%D9%85%D8%AF_-_%D9%85%D8%B5%D8%B1%29.mp3",
            sizeLabel = "0.5 MB"
        ),
        AdhanVoice(
            id = "minshawi",
            nameAr = "الشيخ محمد صديق المنشاوي",
            mosqueOrCountryAr = "مصر — الأذان الخاشع النادر",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Mohamed_Siddiq_El-Minshawi_-_Egypt_1_%28%D9%85%D8%AD%D9%85%D8%AF_%D8%B5%D8%AF%D9%8A%D9%82_%D8%A7%D9%84%D9%85%D9%86%D8%B4%D8%A7%D9%88%D9%8A_-_%D9%85%D8%B5%D8%B1%29.mp3",
            sizeLabel = "0.5 MB"
        ),
        AdhanVoice(
            id = "yasser_dosari",
            nameAr = "الشيخ ياسر الدوسري",
            mosqueOrCountryAr = "المملكة العربية السعودية — إمام الحرم",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Yasser_Al-Dosari_-_Saudi_Arabia_%28%D9%8A%D8%A7%D8%B3%D8%B1_%D8%A7%D9%84%D8%AF%D9%88%D8%B3%D8%B1%D9%8A_-_%D8%A7%D9%84%D9%85%D9%85%D9%84%D9%83%D8%A9_%D8%A7%D9%84%D8%B9%D8%B1%D8%A8%D9%8A%D8%A9_%D8%A7%D9%84%D8%B3%D8%B9%D9%88%D8%AF%D9%8A%D8%A9%29.mp3",
            sizeLabel = "1.4 MB"
        ),
        AdhanVoice(
            id = "nasser_qatami",
            nameAr = "الشيخ ناصر القطامي",
            mosqueOrCountryAr = "السعودية — أداء خاشع مؤثر",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Nasser_Al_Qatami_-_HQ_%28%D9%86%D8%A7%D8%B5%D8%B1_%D8%A7%D9%84%D9%82%D8%B7%D8%A7%D9%85%D9%8A%29.mp3",
            sizeLabel = "0.5 MB"
        ),
        AdhanVoice(
            id = "naqshbandi",
            nameAr = "الشيخ سيد النقشبندي",
            mosqueOrCountryAr = "مصر — طابع مصري أصيل",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Sheikh_Al_Naqshbandi_%28%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D8%A7%D9%84%D9%86%D9%82%D8%B4%D8%A8%D9%86%D8%AF%D9%89%29.mp3",
            sizeLabel = "2.1 MB"
        ),
        AdhanVoice(
            id = "aqsa_najee",
            nameAr = "ناجي قزاز — المسجد الأقصى",
            mosqueOrCountryAr = "القدس الشريف — المسجد الأقصى المبارك",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Najee_Qazaz_-_Al_Aqsa_Jerusalem_%28%D9%86%D8%A7%D8%AC%D9%8A_%D9%82%D8%B2%D8%A7%D8%B2_-_%D8%A7%D9%84%D9%85%D8%B3%D8%AC%D8%AF_%D8%A7%D9%84%D8%A3%D9%82%D8%B5%D9%89_%D8%A7%D9%84%D9%82%D8%AF%D8%B3%29.mp3",
            sizeLabel = "0.4 MB"
        ),
        AdhanVoice(
            id = "shuaisha_cairo",
            nameAr = "الشيخ أبو العينين شعيشع",
            mosqueOrCountryAr = "القاهرة — مدرسة التلاوة المصرية",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Abul_Ainain_Shuaisha_-_Cairo_%28%D8%A3%D8%A8%D9%88_%D8%A7%D9%84%D8%B9%D9%8A%D9%86%D9%8A%D9%86_%D8%B4%D8%B9%D9%8A%D8%B4%D8%B9_-_%D8%A7%D9%84%D9%82%D8%A7%D9%87%D8%B1%D8%A9%29.mp3",
            sizeLabel = "0.5 MB"
        ),
        AdhanVoice(
            id = "mansour_zahrani",
            nameAr = "الشيخ منصور الزهراني",
            mosqueOrCountryAr = "AlAdhan CDN — جودة استوديو",
            url = "https://cdn.aladhan.com/audio/adhans/a11-mansour-al-zahrani.mp3",
            sizeLabel = "3.2 MB"
        ),
        AdhanVoice(
            id = "ahmad_nafees",
            nameAr = "الشيخ أحمد النفيس",
            mosqueOrCountryAr = "AlAdhan CDN — صوت عذب",
            url = "https://cdn.aladhan.com/audio/adhans/a1.mp3",
            sizeLabel = "3.3 MB"
        ),
        AdhanVoice(
            id = "cairo_fajr",
            nameAr = "أذان الفجر — القاهرة",
            mosqueOrCountryAr = "مصر — الصلاة خير من النوم",
            url = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Adhan_Fajr_Cairo_Egypt_%28%D8%A3%D8%B0%D8%A7%D9%86_%D8%A7%D9%84%D9%81%D8%AC%D8%B1_%D8%A7%D9%84%D9%82%D8%A7%D9%87%D8%B1%D8%A9_%D9%85%D8%B5%D8%B1%29.mp3",
            sizeLabel = "0.5 MB",
            isFajr = true
        )
    )

    fun byId(id: String): AdhanVoice = all.firstOrNull { it.id == id } ?: all.first()
}

object AdhanAudioManager {
    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    private var activePlayer: MediaPlayer? = null

    private val _playingVoiceId = MutableStateFlow<String?>(null)
    val playingVoiceId: StateFlow<String?> = _playingVoiceId.asStateFlow()

    private val _isBuffering = MutableStateFlow(false)
    val isBuffering: StateFlow<Boolean> = _isBuffering.asStateFlow()

    private val _downloadingVoiceId = MutableStateFlow<String?>(null)
    val downloadingVoiceId: StateFlow<String?> = _downloadingVoiceId.asStateFlow()

    fun localFile(context: Context, voiceId: String): File {
        val dir = File(context.filesDir, "adhans").apply { mkdirs() }
        return File(dir, "$voiceId.mp3")
    }

    fun isDownloaded(context: Context, voiceId: String): Boolean {
        val f = localFile(context, voiceId)
        return f.exists() && f.length() > 16_384L
    }

    suspend fun downloadVoice(context: Context, voice: AdhanVoice): Result<File> =
        withContext(Dispatchers.IO) {
            _downloadingVoiceId.value = voice.id
            val target = localFile(context, voice.id)
            val part = File(target.parentFile, "${target.name}.part")
            try {
                if (part.exists()) part.delete()
                val req = Request.Builder()
                    .url(voice.url)
                    .header("User-Agent", "NoorAlQuran-Android")
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        return@withContext Result.failure(IllegalStateException("تعذر تنزيل الأذان (${resp.code})"))
                    }
                    val body = resp.body ?: return@withContext Result.failure(IllegalStateException("ملف فارغ"))
                    body.byteStream().use { input ->
                        FileOutputStream(part).use { out ->
                            input.copyTo(out)
                            out.flush()
                        }
                    }
                }
                if (part.length() < 16_384L) {
                    part.delete()
                    return@withContext Result.failure(IllegalStateException("الملف المحمّل غير مكتمل"))
                }
                if (target.exists()) target.delete()
                if (!part.renameTo(target)) {
                    part.copyTo(target, overwrite = true)
                    part.delete()
                }
                Result.success(target)
            } catch (e: Exception) {
                if (part.exists()) part.delete()
                Result.failure(e)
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
        onError: (String) -> Unit = {}
    ) {
        if (!asAlarm && _playingVoiceId.value == voice.id) {
            stop()
            return
        }
        stop()
        _isBuffering.value = true
        _playingVoiceId.value = voice.id

        runCatching {
            val cached = localFile(context, voice.id)
            val source = if (cached.exists() && cached.length() > 16_384L) {
                cached.absolutePath
            } else {
                voice.url
            }

            val attrs = AudioAttributes.Builder()
                .setUsage(if (asAlarm) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()

            val mp = MediaPlayer().apply {
                setAudioAttributes(attrs)
                setDataSource(source)
                setOnPreparedListener {
                    _isBuffering.value = false
                    start()
                }
                setOnCompletionListener {
                    if (_playingVoiceId.value == voice.id) {
                        stop()
                    }
                }
                setOnErrorListener { _, _, _ ->
                    _isBuffering.value = false
                    _playingVoiceId.value = null
                    runCatching { release() }
                    activePlayer = null
                    onError("تعذّر تشغيل صوت الأذان. تحقق من اتصال الإنترنت أو نزّل الصوت للعمل بدون إنترنت.")
                    true
                }
                prepareAsync()
            }
            activePlayer = mp
        }.onFailure { e ->
            _isBuffering.value = false
            _playingVoiceId.value = null
            onError(e.localizedMessage ?: "تعذّر تشغيل الأذان")
        }
    }

    fun stop() {
        _isBuffering.value = false
        _playingVoiceId.value = null
        runCatching {
            activePlayer?.stop()
        }
        runCatching {
            activePlayer?.release()
        }
        activePlayer = null
    }
}
