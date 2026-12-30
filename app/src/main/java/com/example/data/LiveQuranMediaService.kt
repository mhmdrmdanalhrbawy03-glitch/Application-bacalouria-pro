package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URI
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Fetches 100% real, live Quran video recitations, Tadabbur clips, and 24/7 Haramain live TV HLS
 * streams directly from the official mp3quran.net v3 API (no API key required).
 */
object LiveQuranMediaService {
    private const val LIVE_TV_URL = "https://www.mp3quran.net/api/v3/live-tv?language=ar"
    private const val VIDEOS_URL = "https://www.mp3quran.net/api/v3/videos?language=ar"
    private const val TADABOR_URL = "https://www.mp3quran.net/api/v3/tadabor?language=ar"

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    @Volatile
    private var cachedLive: List<VideoLesson>? = null

    @Volatile
    private var cachedVideos: List<VideoLesson>? = null

    suspend fun fetchLiveChannels(): List<VideoLesson> = withContext(Dispatchers.IO) {
        cachedLive?.let { if (it.isNotEmpty()) return@withContext it }
        runCatching {
            val body = getJson(LIVE_TV_URL) ?: return@runCatching emptyList()
            val arr = JSONObject(body).optJSONArray("livetv") ?: return@runCatching emptyList()
            val out = mutableListOf<VideoLesson>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optInt("id", i)
                val name = obj.optString("name").trim()
                val rawUrl = obj.optString("url").trim()
                if (name.isBlank() || !rawUrl.startsWith("https://")) continue
                val isQuranTv = name.contains("القرآن") || id == 3
                out += VideoLesson(
                    id = "live_tv_$id",
                    title = if (isQuranTv) "بث مباشر: $name — مكة المكرمة" else "بث مباشر: $name — المدينة المنورة",
                    description = if (isQuranTv) {
                        "بث تلفزيوني حي 24/7 من رحاب المسجد الحرام بمكة المكرمة مع تلاوات خاشعة على مدار الساعة."
                    } else {
                        "بث تلفزيوني حي 24/7 من المسجد النبوي الشريف بالمدينة المنورة."
                    },
                    videoUrl = rawUrl,
                    courseId = "live_haramain",
                    courseTitle = "بث مباشر 24/7",
                    teacherName = if (isQuranTv) "المسجد الحرام بمكة" else "المسجد النبوي بالمدينة",
                    durationText = "مباشر الآن",
                    imageKey = if (isQuranTv) "hall" else "hero",
                    mediaKind = "live"
                )
            }
            if (out.isNotEmpty()) cachedLive = out
            out
        }.getOrDefault(emptyList())
    }

    suspend fun fetchAllRealVideos(): List<VideoLesson> = withContext(Dispatchers.IO) {
        cachedVideos?.let { if (it.isNotEmpty()) return@withContext it }
        val result = mutableListOf<VideoLesson>()

        // 1. Official MP4 Videos (group1_pbuh / group2_nafhat / group3_ramadan)
        runCatching {
            val body = getJson(VIDEOS_URL) ?: return@runCatching
            val reciters = JSONObject(body).optJSONArray("videos") ?: return@runCatching
            for (i in 0 until reciters.length()) {
                val r = reciters.optJSONObject(i) ?: continue
                val reciterName = r.optString("reciter_name").trim()
                val vids = r.optJSONArray("videos") ?: continue
                for (j in 0 until vids.length()) {
                    val v = vids.optJSONObject(j) ?: continue
                    val vidId = v.optInt("id", i * 100 + j)
                    val vType = v.optInt("video_type", 2)
                    val videoUrl = encodeHttpsUrl(v.optString("video_url").trim()) ?: continue
                    val thumbUrl = encodeHttpsUrl(v.optString("video_thumb_url").trim()).orEmpty()
                    val (category, titleSuffix) = when (vType) {
                        3 -> "نفحات إيمانية" to "نفحات إيمانية وتلاوة مرئية"
                        4 -> "نفحات رمضانية" to "نفحات رمضانية خاشعة"
                        else -> "الصلاة على النبي وتلاوة مرئية" to "مقطع قرآني مرئي"
                    }
                    result += VideoLesson(
                        id = "mp3q_vid_$vidId",
                        title = "$titleSuffix — $reciterName",
                        description = "فيديو قرآني حقيقي بجودة عالية بصوت الشيخ $reciterName من مكتبة MP3Quran الرسمية.",
                        videoUrl = videoUrl,
                        courseId = "mp3q_type_$vType",
                        courseTitle = category,
                        teacherName = reciterName,
                        durationText = "فيديو مرئي",
                        imageKey = if (vType == 3) "hero" else if (vType == 4) "hall" else "science",
                        thumbnailUrl = thumbUrl,
                        mediaKind = "video"
                    )
                }
            }
        }

        // 2. Official Tadabbur MP4 Reflections
        runCatching {
            val body = getJson(TADABOR_URL) ?: return@runCatching
            val tadObj = JSONObject(body).optJSONObject("tadabor") ?: return@runCatching
            val keys = tadObj.keys()
            var added = 0
            while (keys.hasNext() && added < 40) {
                val surahKey = keys.next()
                val arr = tadObj.optJSONArray(surahKey) ?: continue
                for (j in 0 until minOf(arr.length(), 2)) {
                    val item = arr.optJSONObject(j) ?: continue
                    val rawUrl = item.optString("video_url").trim()
                    val videoUrl = encodeHttpsUrl(rawUrl) ?: continue
                    val thumbUrl = encodeHttpsUrl(item.optString("image_url").trim()).orEmpty()
                    val soraName = item.optString("sora_name").trim().ifBlank { "القرآن الكريم" }
                    val rawTitle = item.optString("title").replace('_', ' ').trim().ifBlank { "تأملات في سورة $soraName" }
                    val reciter = item.optString("reciter_name").takeIf { !item.isNull("reciter_name") && it.isNotBlank() }
                        ?: "تأملات قرآنية"
                    result += VideoLesson(
                        id = "mp3q_tad_${item.optInt("id", added)}",
                        title = "تدبر سورة $soraName — $rawTitle",
                        description = "وقفة تدبر مرئية من سورة $soraName ($reciter).",
                        videoUrl = videoUrl,
                        courseId = "mp3q_tadabor",
                        courseTitle = "تدبر القرآن",
                        teacherName = reciter,
                        durationText = "تأمل قرآني",
                        imageKey = "math",
                        thumbnailUrl = thumbUrl,
                        mediaKind = "video"
                    )
                    added++
                }
            }
        }

        if (result.isNotEmpty()) cachedVideos = result
        result
    }

    private fun getJson(url: String): String? = runCatching {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "NoorAlQuran-Android")
            .header("Accept", "application/json")
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) null else resp.body?.string()
        }
    }.getOrNull()

    fun encodeHttpsUrl(raw: String): String? {
        val cleaned = raw.trim()
        if (!cleaned.startsWith("https://")) return null
        return runCatching {
            val withoutScheme = cleaned.removePrefix("https://")
            val slashIdx = withoutScheme.indexOf('/')
            if (slashIdx == -1) return cleaned
            val authority = withoutScheme.substring(0, slashIdx)
            val rest = withoutScheme.substring(slashIdx + 1)
            val qIdx = rest.indexOf('?')
            val rawPath = if (qIdx >= 0) rest.substring(0, qIdx) else rest
            val rawQuery = if (qIdx >= 0) rest.substring(qIdx) else ""
            val safePath = rawPath.split('/').joinToString("/") { seg ->
                if (seg.isEmpty()) "" else {
                    val decoded = runCatching { java.net.URLDecoder.decode(seg, "UTF-8") }.getOrDefault(seg)
                    URLEncoder.encode(decoded, "UTF-8").replace("+", "%20")
                }
            }
            "https://$authority/$safePath$rawQuery"
        }.getOrNull()
    }
}
