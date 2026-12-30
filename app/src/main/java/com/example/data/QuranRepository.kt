package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

data class QuranReciter(
    val id: String,
    val nameAr: String,
    val styleAr: String,
    val cdnFolder: String,
    val countryAr: String = ""
)

enum class QuranTafsirEdition(val apiSlug: String, val labelAr: String, val filePrefix: String) {
    MUYASSAR("ar.muyassar", "التفسير الميسر", "muyassar"),
    JALALAYN("ar.jalalayn", "تفسير الجلالين", "jalalayn")
}

data class QuranSurahSummary(
    val number: Int,
    val nameAr: String,
    val englishName: String,
    val revelationType: String,
    val numberOfAyahs: Int
) {
    val revelationLabelAr: String
        get() = if (revelationType.equals("Meccan", ignoreCase = true)) "مكية" else "مدنية"
}

data class QuranAyah(
    val numberInSurah: Int,
    val globalNumber: Int,
    val textUthmani: String,
    val tafsirMuyassar: String,
    val tafsirJalalayn: String = "",
    val juz: Int,
    val page: Int
) {
    fun tafsirFor(edition: QuranTafsirEdition): String = when (edition) {
        QuranTafsirEdition.MUYASSAR -> tafsirMuyassar.ifBlank { tafsirJalalayn }
        QuranTafsirEdition.JALALAYN -> tafsirJalalayn.ifBlank { tafsirMuyassar }
    }
}

data class QuranSurahContent(
    val summary: QuranSurahSummary,
    val ayahs: List<QuranAyah>
)

data class QuranBookmark(
    val surahNumber: Int,
    val surahNameAr: String,
    val ayahNumber: Int
)

object QuranReciters {
    /**
     * Verified public AlQuran Cloud / cdn.islamic.network 128kbps MP3 reciter slugs.
     */
    val all: List<QuranReciter> = listOf(
        QuranReciter("ar.alafasy", "مشاري راشد العفاسي", "مرتل", "ar.alafasy", "الكويت"),
        QuranReciter("ar.abdulbasitmurattal", "عبد الباسط عبد الصمد", "مرتل", "ar.abdulbasitmurattal", "مصر"),
        QuranReciter("ar.husary", "محمود خليل الحصري", "مرتل", "ar.husary", "مصر"),
        QuranReciter("ar.minshawi", "محمد صديق المنشاوي", "مرتل", "ar.minshawi", "مصر"),
        QuranReciter("ar.mahermuaiqly", "ماهر المعيقلي", "مرتل", "ar.mahermuaiqly", "السعودية"),
        QuranReciter("ar.abdurrahmaansudais", "عبد الرحمن السديس", "مرتل", "ar.abdurrahmaansudais", "السعودية"),
        QuranReciter("ar.saoodshuraym", "سعود الشريم", "مرتل", "ar.saoodshuraym", "السعودية"),
        QuranReciter("ar.shaatree", "أبو بكر الشاطري", "مرتل", "ar.shaatree", "السعودية"),
        QuranReciter("ar.ahmedajamy", "أحمد بن علي العجمي", "مرتل", "ar.ahmedajamy", "السعودية"),
        QuranReciter("ar.hanirifai", "هاني الرفاعي", "مرتل", "ar.hanirifai", "السعودية"),
        QuranReciter("ar.hudhaify", "علي بن عبد الرحمن الحذيفي", "مرتل", "ar.hudhaify", "السعودية")
    )

    fun byId(id: String): QuranReciter? = all.firstOrNull { it.id == id }

    fun fullSurahAudioUrl(reciter: QuranReciter, surahNumber: Int): String =
        "https://cdn.islamic.network/quran/audio-surah/128/${reciter.cdnFolder}/$surahNumber.mp3"

    fun singleAyahAudioUrl(reciter: QuranReciter, globalAyahNumber: Int): String =
        "https://cdn.islamic.network/quran/audio/128/${reciter.cdnFolder}/$globalAyahNumber.mp3"
}

/**
 * Fetches real Uthmani Quran text, Tafsir Al-Muyassar & Tafsir Al-Jalalayn, and full Surah audio URLs
 * from AlQuran Cloud API with local file caching for fast offline re-reading.
 */
object QuranRepository {
    private const val PREFS_NAME = "noor_quran_prefs"
    private const val KEY_BOOKMARK_SURAH = "bookmark_surah"
    private const val KEY_BOOKMARK_NAME = "bookmark_name"
    private const val KEY_BOOKMARK_AYAH = "bookmark_ayah"
    private const val KEY_FONT_SP = "mushaf_font_sp"
    private const val KEY_RECITER_ID = "selected_reciter_id"
    private const val KEY_TAFSIR_EDITION = "selected_tafsir_edition"

    internal val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    suspend fun fetchSurahList(context: Context): Result<List<QuranSurahSummary>> =
        withContext(Dispatchers.IO) {
            val cacheFile = File(context.filesDir, "quran_cache/surahs.json")
            try {
                if (cacheFile.exists() && cacheFile.length() > 1000L) {
                    val cached = parseSurahList(cacheFile.readText())
                    if (cached.size >= 114) return@withContext Result.success(cached)
                }

                val body = fetchString("https://api.alquran.cloud/v1/surah")
                val parsed = parseSurahList(body)
                if (parsed.isNotEmpty()) {
                    cacheFile.parentFile?.mkdirs()
                    cacheFile.writeText(body)
                }
                Result.success(parsed)
            } catch (e: Exception) {
                if (cacheFile.exists() && cacheFile.length() > 100L) {
                    runCatching { parseSurahList(cacheFile.readText()) }
                        .takeIf { it.isSuccess && it.getOrNull()?.isNotEmpty() == true }
                        ?.let { return@withContext it }
                }
                Result.failure(e)
            }
        }

    suspend fun fetchSurahContent(
        context: Context,
        summary: QuranSurahSummary
    ): Result<QuranSurahContent> = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "quran_cache/surah").apply { mkdirs() }
        val textCache = File(dir, "uthmani_${summary.number}.json")
        try {
            val uthmaniJson = if (textCache.exists() && textCache.length() > 200L) {
                textCache.readText()
            } else {
                val raw = fetchString("https://api.alquran.cloud/v1/surah/${summary.number}/quran-uthmani")
                textCache.writeText(raw)
                raw
            }

            val muyassarMap = fetchTafsirMap(dir, summary.number, QuranTafsirEdition.MUYASSAR)
            val jalalaynMap = fetchTafsirMap(dir, summary.number, QuranTafsirEdition.JALALAYN)

            val uArr = JSONObject(uthmaniJson).optJSONObject("data")?.optJSONArray("ayahs")
                ?: return@withContext Result.failure(IllegalStateException("تعذّر قراءة آيات السورة."))

            val ayahs = mutableListOf<QuranAyah>()
            for (i in 0 until uArr.length()) {
                val obj = uArr.optJSONObject(i) ?: continue
                val numInSurah = obj.optInt("numberInSurah", i + 1)
                val rawText = obj.optString("text").trim()
                val cleanedText = if (numInSurah == 1 && summary.number != 1 && summary.number != 9) {
                    stripLeadingBismillah(rawText)
                } else {
                    rawText
                }
                ayahs.add(
                    QuranAyah(
                        numberInSurah = numInSurah,
                        globalNumber = obj.optInt("number", numInSurah),
                        textUthmani = cleanedText.ifBlank { rawText },
                        tafsirMuyassar = muyassarMap[numInSurah].orEmpty(),
                        tafsirJalalayn = jalalaynMap[numInSurah].orEmpty(),
                        juz = obj.optInt("juz", 1),
                        page = obj.optInt("page", 1)
                    )
                )
            }
            Result.success(QuranSurahContent(summary = summary, ayahs = ayahs))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun fetchTafsirMap(
        dir: File,
        surahNumber: Int,
        edition: QuranTafsirEdition
    ): Map<Int, String> {
        val cache = File(dir, "${edition.filePrefix}_$surahNumber.json")
        val json = runCatching {
            if (cache.exists() && cache.length() > 200L) {
                cache.readText()
            } else {
                val raw = fetchString("https://api.alquran.cloud/v1/surah/$surahNumber/${edition.apiSlug}")
                cache.writeText(raw)
                raw
            }
        }.getOrNull() ?: return emptyMap()

        val map = mutableMapOf<Int, String>()
        runCatching {
            val tArr = JSONObject(json).optJSONObject("data")?.optJSONArray("ayahs") ?: return@runCatching
            for (i in 0 until tArr.length()) {
                val obj = tArr.optJSONObject(i) ?: continue
                map[obj.optInt("numberInSurah")] = obj.optString("text").trim()
            }
        }
        return map
    }

    fun isSurahTextCached(context: Context, surahNumber: Int): Boolean {
        val dir = File(context.filesDir, "quran_cache/surah")
        val text = File(dir, "uthmani_$surahNumber.json")
        val muyassar = File(dir, "muyassar_$surahNumber.json")
        return text.exists() && text.length() > 200L && muyassar.exists() && muyassar.length() > 200L
    }

    private fun fetchString(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("User-Agent", "NoorAlQuran-Android")
            .build()
        client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) {
                throw IllegalStateException("تعذّر تحميل بيانات المصحف (رمز ${resp.code})")
            }
            return resp.body?.string()?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("استجابة فارغة من خادم المصحف.")
        }
    }

    private fun parseSurahList(rawJson: String): List<QuranSurahSummary> {
        val arr = JSONObject(rawJson).optJSONArray("data") ?: return emptyList()
        val list = mutableListOf<QuranSurahSummary>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            list.add(
                QuranSurahSummary(
                    number = obj.optInt("number", i + 1),
                    nameAr = obj.optString("name").trim(),
                    englishName = obj.optString("englishName").trim(),
                    revelationType = obj.optString("revelationType").trim(),
                    numberOfAyahs = obj.optInt("numberOfAyahs", 0)
                )
            )
        }
        return list
    }

    fun saveBookmark(context: Context, surahNumber: Int, surahNameAr: String, ayahNumber: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putInt(KEY_BOOKMARK_SURAH, surahNumber)
            .putString(KEY_BOOKMARK_NAME, surahNameAr)
            .putInt(KEY_BOOKMARK_AYAH, ayahNumber)
            .apply()
    }

    fun getBookmark(context: Context): QuranBookmark? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val num = prefs.getInt(KEY_BOOKMARK_SURAH, 0)
        if (num <= 0) return null
        val name = prefs.getString(KEY_BOOKMARK_NAME, "").orEmpty()
        val ayah = prefs.getInt(KEY_BOOKMARK_AYAH, 1).coerceAtLeast(1)
        return QuranBookmark(num, name.ifBlank { "سورة $num" }, ayah)
    }

    fun saveFontSize(context: Context, fontSp: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putInt(KEY_FONT_SP, fontSp.coerceIn(18, 36))
            .apply()
    }

    fun getFontSize(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_FONT_SP, 24)
            .coerceIn(18, 36)

    fun saveReciterId(context: Context, reciterId: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_RECITER_ID, reciterId)
            .apply()
    }

    fun getReciter(context: Context): QuranReciter {
        val saved = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_RECITER_ID, null)
        return QuranReciters.all.firstOrNull { it.id == saved } ?: QuranReciters.all.first()
    }

    fun saveTafsirEdition(context: Context, edition: QuranTafsirEdition) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_TAFSIR_EDITION, edition.apiSlug)
            .apply()
    }

    fun getTafsirEdition(context: Context): QuranTafsirEdition {
        val saved = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_TAFSIR_EDITION, null)
        return QuranTafsirEdition.entries.firstOrNull { it.apiSlug == saved } ?: QuranTafsirEdition.MUYASSAR
    }

    fun saveShowTafsirInline(context: Context, show: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean("show_tafsir_inline", show)
            .apply()
    }

    fun getShowTafsirInline(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean("show_tafsir_inline", true)

    private val bismillahPrefixes = listOf(
        "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
        "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
        "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَـٰنِ ٱلرَّحِیمِ",
        "بسم الله الرحمن الرحيم"
    )

    private fun stripLeadingBismillah(raw: String): String {
        val trimmed = raw.trim().removePrefix("\uFEFF")
        for (prefix in bismillahPrefixes) {
            if (trimmed.startsWith(prefix)) {
                return trimmed.removePrefix(prefix).trim()
            }
        }
        return trimmed
    }
}
