package com.example.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class MushafPaperTheme(
    val id: String,
    val labelAr: String,
    val paperColor: Color,
    val frameOuterColor: Color,
    val frameGoldColor: Color,
    val headerTintColor: Color,
    val inkColor: Color,
    val highlightColor: Color,
    val isDark: Boolean
) {
    MADANI_CREAM(
        id = "madani_cream",
        labelAr = "مصحف المدينة",
        paperColor = Color(0xFFFBF4E2),
        frameOuterColor = Color(0xFF0B4D3C),
        frameGoldColor = Color(0xFFB5892E),
        headerTintColor = Color(0xFFEEE2C4),
        inkColor = Color(0xFF17201B),
        highlightColor = Color(0xFFE7D094),
        isDark = false
    ),
    PURE_WHITE(
        id = "pure_white",
        labelAr = "أبيض نقي",
        paperColor = Color(0xFFFFFFFF),
        frameOuterColor = Color(0xFF115E49),
        frameGoldColor = Color(0xFFC29636),
        headerTintColor = Color(0xFFF3F6F4),
        inkColor = Color(0xFF101815),
        highlightColor = Color(0xFFD9EDE4),
        isDark = false
    ),
    SEPIA_PARCHMENT(
        id = "sepia",
        labelAr = "ورق معتّق",
        paperColor = Color(0xFFEDE0C8),
        frameOuterColor = Color(0xFF4F381E),
        frameGoldColor = Color(0xFF9F7429),
        headerTintColor = Color(0xFFE2D0AF),
        inkColor = Color(0xFF2B1D0E),
        highlightColor = Color(0xFFD8BE8F),
        isDark = false
    ),
    NIGHT_EMERALD(
        id = "night",
        labelAr = "قراءة ليلية",
        paperColor = Color(0xFF0C1C18),
        frameOuterColor = Color(0xFF2E6B58),
        frameGoldColor = Color(0xFFD4AC4E),
        headerTintColor = Color(0xFF142B25),
        inkColor = Color(0xFFF0E6D2),
        highlightColor = Color(0xFF214A3E),
        isDark = true
    );

    companion object {
        fun byId(id: String?): MushafPaperTheme = entries.firstOrNull { it.id == id } ?: MADANI_CREAM
    }
}

enum class MushafFontOption(val id: String, val labelAr: String) {
    AMIRI_QURAN("amiri_quran", "خط المصحف الأميري"),
    SCHEHERAZADE("scheherazade", "خط شهرزاد المدني");

    companion object {
        fun byId(id: String?): MushafFontOption = entries.firstOrNull { it.id == id } ?: AMIRI_QURAN
    }
}

enum class MushafRenderMode(val id: String, val labelAr: String) {
    IMAGE_PAGES("image_pages", "صفحة مصحف المدينة"),
    INTERACTIVE_TEXT("interactive_text", "نص عثماني تفاعلي");

    companion object {
        fun byId(id: String?): MushafRenderMode = entries.firstOrNull { it.id == id } ?: IMAGE_PAGES
    }
}

enum class BookmarkRibbonColor(val id: String, val labelAr: String, val color: Color) {
    RED("red", "فاصلة القراءة", Color(0xFFC62828)),
    GREEN("green", "فاصلة الحفظ", Color(0xFF0E7C5A)),
    GOLD("gold", "فاصلة المراجعة", Color(0xFFC99322)),
    BLUE("blue", "فاصلة التدبّر", Color(0xFF1565C0));

    companion object {
        fun byId(id: String?): BookmarkRibbonColor = entries.firstOrNull { it.id == id } ?: RED
    }
}

data class ColoredBookmark(
    val colorId: String,
    val surahNumber: Int,
    val surahNameAr: String,
    val ayahNumber: Int,
    val pageNumber: Int,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val ribbon: BookmarkRibbonColor get() = BookmarkRibbonColor.byId(colorId)
}

data class KhatmahState(
    val currentPage: Int = 1,
    val dailyGoalPages: Int = 20,
    val pagesReadToday: Int = 0,
    val lastReadDateKey: String = "",
    val completedCount: Int = 0
) {
    val progressFraction: Float get() = (currentPage.coerceIn(0, 604) / 604f)
    val percentInt: Int get() = (progressFraction * 100f).toInt().coerceIn(0, 100)
    val estimatedJuz: Int get() = (((currentPage - 1).coerceAtLeast(0)) / 20 + 1).coerceIn(1, 30)
}

/**
 * Persistent preferences for the flagship Madani Mushaf experience:
 * reading theme, font family, render mode (official printed PNG pages vs interactive Uthmani text),
 * Tajweed color highlights, 4 colored bookmark ribbons, Khatmah progress tracker, and ayah reflections.
 */
object MushafPreferences {
    private const val PREFS = "noor_madani_mushaf_prefs"
    private const val KEY_THEME = "paper_theme"
    private const val KEY_FONT = "font_option"
    private const val KEY_RENDER_MODE = "render_mode"
    private const val KEY_TAJWEED_COLORS = "tajweed_colors_enabled"
    private const val KEY_KEEP_SCREEN_ON = "keep_screen_on"
    private const val KEY_BOOKMARKS = "colored_bookmarks_json"
    private const val KEY_NOTES = "ayah_notes_json"
    private const val KEY_KHATMAH_PAGE = "khatmah_page"
    private const val KEY_KHATMAH_GOAL = "khatmah_daily_goal"
    private const val KEY_KHATMAH_TODAY = "khatmah_pages_today"
    private const val KEY_KHATMAH_DATE = "khatmah_last_date"
    private const val KEY_KHATMAH_DONE = "khatmah_completed_count"

    /** Verified King Fahd Complex Madani Mushaf 604-page PNG CDN URLs. */
    fun pageImagePrimaryUrl(pageNumber: Int): String {
        val padded = String.format(Locale.US, "%03d", pageNumber.coerceIn(1, 604))
        return "https://raw.githubusercontent.com/GovarJabbar/Quran-PNG/master/$padded.png"
    }

    fun pageImageFallbackUrl(pageNumber: Int): String {
        val padded = String.format(Locale.US, "%03d", pageNumber.coerceIn(1, 604))
        return "https://cdn.jsdelivr.net/gh/GovarJabbar/Quran-PNG@master/$padded.png"
    }

    fun getPaperTheme(context: Context): MushafPaperTheme =
        MushafPaperTheme.byId(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_THEME, null))

    fun savePaperTheme(context: Context, theme: MushafPaperTheme) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_THEME, theme.id).apply()
    }

    fun getFontOption(context: Context): MushafFontOption =
        MushafFontOption.byId(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_FONT, null))

    fun saveFontOption(context: Context, option: MushafFontOption) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_FONT, option.id).apply()
    }

    fun getRenderMode(context: Context): MushafRenderMode =
        MushafRenderMode.byId(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_RENDER_MODE, null))

    fun saveRenderMode(context: Context, mode: MushafRenderMode) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_RENDER_MODE, mode.id).apply()
    }

    fun isTajweedColorsEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_TAJWEED_COLORS, true)

    fun setTajweedColorsEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_TAJWEED_COLORS, enabled).apply()
    }

    fun isKeepScreenOn(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_KEEP_SCREEN_ON, true)

    fun setKeepScreenOn(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_KEEP_SCREEN_ON, enabled).apply()
    }

    fun getColoredBookmarks(context: Context): List<ColoredBookmark> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_BOOKMARKS, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                ColoredBookmark(
                    colorId = obj.optString("colorId", "red"),
                    surahNumber = obj.optInt("surahNumber", 1),
                    surahNameAr = obj.optString("surahNameAr", ""),
                    ayahNumber = obj.optInt("ayahNumber", 1),
                    pageNumber = obj.optInt("pageNumber", 1).coerceIn(1, 604),
                    updatedAt = obj.optLong("updatedAt", 0L)
                )
            }.sortedByDescending { it.updatedAt }
        }.getOrDefault(emptyList())
    }

    fun saveColoredBookmark(context: Context, bookmark: ColoredBookmark) {
        val existing = getColoredBookmarks(context).filterNot { it.colorId == bookmark.colorId }
        val updated = listOf(bookmark) + existing
        val arr = JSONArray()
        updated.forEach { b ->
            arr.put(
                JSONObject()
                    .put("colorId", b.colorId)
                    .put("surahNumber", b.surahNumber)
                    .put("surahNameAr", b.surahNameAr)
                    .put("ayahNumber", b.ayahNumber)
                    .put("pageNumber", b.pageNumber)
                    .put("updatedAt", b.updatedAt)
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_BOOKMARKS, arr.toString()).apply()
    }

    fun removeColoredBookmark(context: Context, colorId: String) {
        val updated = getColoredBookmarks(context).filterNot { it.colorId == colorId }
        val arr = JSONArray()
        updated.forEach { b ->
            arr.put(
                JSONObject()
                    .put("colorId", b.colorId)
                    .put("surahNumber", b.surahNumber)
                    .put("surahNameAr", b.surahNameAr)
                    .put("ayahNumber", b.ayahNumber)
                    .put("pageNumber", b.pageNumber)
                    .put("updatedAt", b.updatedAt)
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_BOOKMARKS, arr.toString()).apply()
    }

    fun getNoteForAyah(context: Context, globalAyahNumber: Int): String {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_NOTES, null).orEmpty()
        if (raw.isBlank()) return ""
        return runCatching { JSONObject(raw).optString(globalAyahNumber.toString(), "") }.getOrDefault("")
    }

    fun saveNoteForAyah(context: Context, globalAyahNumber: Int, note: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_NOTES, null).orEmpty()
        val obj = runCatching { if (raw.isBlank()) JSONObject() else JSONObject(raw) }.getOrDefault(JSONObject())
        val trimmed = note.trim()
        if (trimmed.isBlank()) {
            obj.remove(globalAyahNumber.toString())
        } else {
            obj.put(globalAyahNumber.toString(), trimmed)
        }
        prefs.edit().putString(KEY_NOTES, obj.toString()).apply()
    }

    fun getKhatmah(context: Context): KhatmahState {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val todayKey = todayDateKey()
        val storedDate = prefs.getString(KEY_KHATMAH_DATE, "").orEmpty()
        val todayPages = if (storedDate == todayKey) prefs.getInt(KEY_KHATMAH_TODAY, 0) else 0
        return KhatmahState(
            currentPage = prefs.getInt(KEY_KHATMAH_PAGE, QuranRepository.getLastMushafPage(context)).coerceIn(1, 604),
            dailyGoalPages = prefs.getInt(KEY_KHATMAH_GOAL, 20).coerceIn(1, 100),
            pagesReadToday = todayPages,
            lastReadDateKey = todayKey,
            completedCount = prefs.getInt(KEY_KHATMAH_DONE, 0)
        )
    }

    fun recordKhatmahPageRead(context: Context, page: Int): KhatmahState {
        val safePage = page.coerceIn(1, 604)
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val prev = getKhatmah(context)
        val todayKey = todayDateKey()
        val incremented = if (safePage > prev.currentPage) (safePage - prev.currentPage).coerceAtMost(5) else 0
        val newToday = if (prev.lastReadDateKey == todayKey) prev.pagesReadToday + incremented else incremented
        val editor = prefs.edit()
            .putInt(KEY_KHATMAH_PAGE, safePage)
            .putInt(KEY_KHATMAH_TODAY, newToday)
            .putString(KEY_KHATMAH_DATE, todayKey)
        if (safePage == 604 && prev.currentPage < 604) {
            editor.putInt(KEY_KHATMAH_DONE, prev.completedCount + 1)
        }
        editor.apply()
        return getKhatmah(context)
    }

    fun saveKhatmahGoal(context: Context, dailyGoal: Int): KhatmahState {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt(KEY_KHATMAH_GOAL, dailyGoal.coerceIn(2, 60)).apply()
        return getKhatmah(context)
    }

    fun resetKhatmah(context: Context): KhatmahState {
        val todayKey = todayDateKey()
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt(KEY_KHATMAH_PAGE, 1)
            .putInt(KEY_KHATMAH_TODAY, 0)
            .putString(KEY_KHATMAH_DATE, todayKey)
            .apply()
        return getKhatmah(context)
    }

    private fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
