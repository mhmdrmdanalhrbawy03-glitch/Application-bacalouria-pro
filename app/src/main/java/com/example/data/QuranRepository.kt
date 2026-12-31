package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.concurrent.TimeUnit

data class QuranReciter(
    val id: String,
    val nameAr: String,
    val styleAr: String,
    val cdnFolder: String,
    val countryAr: String = "",
    val mp3QuranBaseUrl: String = ""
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

data class QuranPageAyah(
    val surahNumber: Int,
    val surahNameAr: String,
    val numberInSurah: Int,
    val globalNumber: Int,
    val textUthmani: String,
    val juz: Int,
    val hizbQuarter: Int,
    val page: Int
)

data class QuranPageContent(
    val pageNumber: Int,
    val juz: Int,
    val primarySurahNameAr: String,
    val ayahs: List<QuranPageAyah>
)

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
     * Verified MP3Quran full-Surah HTTPS servers (primary) + AlQuran Cloud CDN (fallback).
     * Every server URL uses 3-digit zero-padded surah numbers (001.mp3 .. 114.mp3).
     */
    val all: List<QuranReciter> = listOf(
        QuranReciter("ar.alafasy", "مشاري راشد العفاسي", "مرتل", "ar.alafasy", "الكويت", "https://server8.mp3quran.net/afs/"),
        QuranReciter("ar.abdulbasitmurattal", "عبد الباسط عبد الصمد", "مرتل", "ar.abdulbasitmurattal", "مصر", "https://server7.mp3quran.net/basit/"),
        QuranReciter("ar.husary", "محمود خليل الحصري", "مرتل", "ar.husary", "مصر", "https://server13.mp3quran.net/husr/"),
        QuranReciter("ar.minshawi", "محمد صديق المنشاوي", "مرتل", "ar.minshawi", "مصر", "https://server10.mp3quran.net/minsh/"),
        QuranReciter("ar.mahermuaiqly", "ماهر المعيقلي", "مرتل", "ar.mahermuaiqly", "السعودية", "https://server12.mp3quran.net/maher/"),
        QuranReciter("ar.abdurrahmaansudais", "عبد الرحمن السديس", "مرتل", "ar.abdurrahmaansudais", "السعودية", "https://server11.mp3quran.net/sds/"),
        QuranReciter("ar.saoodshuraym", "سعود الشريم", "مرتل", "ar.saoodshuraym", "السعودية", "https://server7.mp3quran.net/shur/"),
        QuranReciter("ar.shaatree", "أبو بكر الشاطري", "مرتل", "ar.shaatree", "السعودية", "https://server11.mp3quran.net/shatri/"),
        QuranReciter("ar.ahmedajamy", "أحمد بن علي العجمي", "مرتل", "ar.ahmedajamy", "السعودية", "https://server10.mp3quran.net/ajm/"),
        QuranReciter("ar.hanirifai", "هاني الرفاعي", "مرتل", "ar.hanirifai", "السعودية", "https://server8.mp3quran.net/hani/"),
        QuranReciter("ar.hudhaify", "علي بن عبد الرحمن الحذيفي", "مرتل", "ar.hudhaify", "السعودية", "https://server9.mp3quran.net/hthfi/")
    )

    fun byId(id: String): QuranReciter? = all.firstOrNull { it.id == id }

    fun fullSurahCandidateUrls(reciter: QuranReciter, surahNumber: Int): List<String> {
        val padded = String.format(Locale.US, "%03d", surahNumber.coerceIn(1, 114))
        val urls = mutableListOf<String>()
        if (reciter.mp3QuranBaseUrl.isNotBlank()) {
            urls.add("${reciter.mp3QuranBaseUrl.trimEnd('/')}/$padded.mp3")
        }
        urls.add("https://cdn.islamic.network/quran/audio-surah/128/${reciter.cdnFolder}/$surahNumber.mp3")
        return urls.distinct()
    }

    fun fullSurahAudioUrl(reciter: QuranReciter, surahNumber: Int): String =
        fullSurahCandidateUrls(reciter, surahNumber).first()

    fun singleAyahAudioUrl(reciter: QuranReciter, globalAyahNumber: Int): String =
        "https://cdn.islamic.network/quran/audio/128/${reciter.cdnFolder}/$globalAyahNumber.mp3"

    fun singleAyahCandidateUrls(reciter: QuranReciter, globalAyahNumber: Int): List<String> = listOf(
        "https://cdn.islamic.network/quran/audio/128/${reciter.cdnFolder}/$globalAyahNumber.mp3",
        "https://cdn.islamic.network/quran/audio/64/${reciter.cdnFolder}/$globalAyahNumber.mp3"
    ).distinct()
}

/**
 * Fetches Uthmani Quran text, 604-page Madani Mushaf pages, Tafsir Al-Muyassar & Al-Jalalayn,
 * and verified Surah audio URLs with fast persistent local caching.
 */
object QuranRepository {
    private const val PREFS_NAME = "noor_quran_prefs"
    private const val KEY_BOOKMARK_SURAH = "bookmark_surah"
    private const val KEY_BOOKMARK_NAME = "bookmark_name"
    private const val KEY_BOOKMARK_AYAH = "bookmark_ayah"
    private const val KEY_FONT_SP = "mushaf_font_sp"
    private const val KEY_RECITER_ID = "selected_reciter_id"
    private const val KEY_TAFSIR_EDITION = "selected_tafsir_edition"
    private const val KEY_LAST_PAGE = "last_mushaf_page"
    private const val KEY_READER_VIEW_MODE = "reader_view_mode" // 0=continuous, 1=pages_604, 2=cards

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

    /**
     * Loads a single authentic Madani Mushaf page (1..604) with persistent local disk cache.
     */
    suspend fun fetchMushafPage(
        context: Context,
        pageNumber: Int
    ): Result<QuranPageContent> = withContext(Dispatchers.IO) {
        val safePage = pageNumber.coerceIn(1, 604)
        val dir = File(context.filesDir, "quran_cache/pages").apply { mkdirs() }
        val cacheFile = File(dir, "page_$safePage.json")
        try {
            val rawJson = if (cacheFile.exists() && cacheFile.length() > 120L) {
                cacheFile.readText()
            } else {
                val raw = fetchString("https://api.alquran.cloud/v1/page/$safePage/quran-uthmani")
                cacheFile.writeText(raw)
                raw
            }
            val data = JSONObject(rawJson).optJSONObject("data")
                ?: return@withContext Result.failure(IllegalStateException("تعذّر قراءة الصفحة."))
            val arr = data.optJSONArray("ayahs")
                ?: return@withContext Result.failure(IllegalStateException("بيانات الصفحة غير مكتملة."))

            val ayahs = mutableListOf<QuranPageAyah>()
            var firstJuz = 1
            var primarySurah = ""
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val surahObj = obj.optJSONObject("surah")
                val sNum = surahObj?.optInt("number", 1) ?: 1
                val sName = surahObj?.optString("name").orEmpty().trim()
                val numInSurah = obj.optInt("numberInSurah", 1)
                val rawText = obj.optString("text").trim()
                val clean = if (numInSurah == 1 && sNum != 1 && sNum != 9) {
                    stripLeadingBismillah(rawText)
                } else rawText
                val juz = obj.optInt("juz", 1)
                if (i == 0) {
                    firstJuz = juz
                    primarySurah = sName
                }
                ayahs.add(
                    QuranPageAyah(
                        surahNumber = sNum,
                        surahNameAr = sName,
                        numberInSurah = numInSurah,
                        globalNumber = obj.optInt("number", numInSurah),
                        textUthmani = clean.ifBlank { rawText },
                        juz = juz,
                        hizbQuarter = obj.optInt("hizbQuarter", 1),
                        page = safePage
                    )
                )
            }
            Result.success(
                QuranPageContent(
                    pageNumber = safePage,
                    juz = firstJuz,
                    primarySurahNameAr = primarySurah,
                    ayahs = ayahs
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchSingleAyahTafsir(
        context: Context,
        globalAyahNumber: Int,
        edition: QuranTafsirEdition
    ): String = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "quran_cache/ayah_tafsir").apply { mkdirs() }
        val cache = File(dir, "${edition.filePrefix}_$globalAyahNumber.txt")
        if (cache.exists() && cache.length() > 2L) return@withContext cache.readText()
        runCatching {
            val body = fetchString("https://api.alquran.cloud/v1/ayah/$globalAyahNumber/${edition.apiSlug}")
            val text = JSONObject(body).optJSONObject("data")?.optString("text").orEmpty().trim()
            if (text.isNotBlank()) cache.writeText(text)
            text
        }.getOrDefault("")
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
        return text.exists() && text.length() > 200L
    }

    private fun fetchString(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("User-Agent", "NoorAlQuran-Android")
            .build()
        client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) {
                throw IllegalStateException("تعذّر تحميل بيانات المصحف، تحقق من الاتصال بالإنترنت.")
            }
            return resp.body?.string()?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("لم تصل بيانات من خادم المصحف.")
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
            .putInt(KEY_FONT_SP, fontSp.coerceIn(18, 40))
            .apply()
    }

    fun getFontSize(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_FONT_SP, 24)
            .coerceIn(18, 40)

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
            .getBoolean("show_tafsir_inline", false)

    fun saveLastMushafPage(context: Context, page: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putInt(KEY_LAST_PAGE, page.coerceIn(1, 604))
            .apply()
    }

    fun getLastMushafPage(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_LAST_PAGE, 1)
            .coerceIn(1, 604)

    fun saveReaderViewMode(context: Context, mode: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putInt(KEY_READER_VIEW_MODE, mode.coerceIn(0, 2))
            .apply()
    }

    fun getReaderViewMode(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_READER_VIEW_MODE, 0)
            .coerceIn(0, 2)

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

    fun toArabicDigits(value: Int): String {
        val map = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return value.toString().map { ch ->
            if (ch in '0'..'9') map[ch - '0'] else ch
        }.joinToString("")
    }
}
