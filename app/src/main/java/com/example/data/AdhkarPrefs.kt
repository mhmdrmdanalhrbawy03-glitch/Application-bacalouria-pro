package com.example.data

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class AdhkarStats(
    val streakDays: Int = 0,
    val lifetimeDhikrTaps: Int = 0,
    val tasbihTotal: Int = 0,
    val tasbihRounds: Int = 0,
    val tasbihTarget: Int = 33,
    val tasbihHapticsEnabled: Boolean = true,
    val readerFontSizeSp: Float = 22f,
    val favoriteIds: Set<String> = emptySet()
)

object AdhkarPrefs {
    private const val PREFS = "noor_adhkar_progress_prefs"
    private const val K_LAST_DATE = "last_date_key"
    private const val K_LAST_STREAK_DATE = "last_streak_date_key"
    private const val K_STREAK_DAYS = "streak_days"
    private const val K_LIFETIME_TAPS = "lifetime_taps"
    private const val K_TASBIH_TOTAL = "tasbih_total"
    private const val K_TASBIH_ROUNDS = "tasbih_rounds"
    private const val K_TASBIH_TARGET = "tasbih_target"
    private const val K_TASBIH_HAPTICS = "tasbih_haptics"
    private const val K_READER_FONT_SP = "reader_font_sp"
    private const val K_FAVORITES = "favorite_dhikr_ids"
    private const val PREFIX_COUNT = "cnt_"

    private fun todayKey(nowMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))

    private fun yesterdayKey(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_MONTH, -1)
        }
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    /** Clears per-day counts automatically when a new calendar day starts. */
    private fun ensureFreshDay(context: Context): android.content.SharedPreferences {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val today = todayKey()
        val stored = sp.getString(K_LAST_DATE, null)
        if (stored != today) {
            val ed = sp.edit()
            sp.all.keys.filter { it.startsWith(PREFIX_COUNT) }.forEach { ed.remove(it) }
            ed.putString(K_LAST_DATE, today)
            ed.apply()
        }
        return sp
    }

    fun loadTodayCounts(context: Context): Map<String, Int> {
        val sp = ensureFreshDay(context)
        val map = mutableMapOf<String, Int>()
        sp.all.forEach { (k, v) ->
            if (k.startsWith(PREFIX_COUNT) && v is Int && v > 0) {
                map[k.removePrefix(PREFIX_COUNT)] = v
            }
        }
        return map
    }

    fun saveCount(context: Context, dhikrId: String, newCount: Int, incremented: Boolean = true) {
        val sp = ensureFreshDay(context)
        val ed = sp.edit().putInt("$PREFIX_COUNT$dhikrId", newCount.coerceAtLeast(0))
        if (incremented) {
            val lifetime = sp.getInt(K_LIFETIME_TAPS, 0) + 1
            ed.putInt(K_LIFETIME_TAPS, lifetime)

            val today = todayKey()
            val lastStreakDate = sp.getString(K_LAST_STREAK_DATE, null)
            if (lastStreakDate != today) {
                val prevStreak = sp.getInt(K_STREAK_DAYS, 0)
                val nextStreak = if (lastStreakDate == yesterdayKey()) prevStreak + 1 else 1
                ed.putInt(K_STREAK_DAYS, nextStreak)
                ed.putString(K_LAST_STREAK_DATE, today)
            }
        }
        ed.apply()
    }

    fun resetCategoryCounts(context: Context, dhikrIds: List<String>) {
        val sp = ensureFreshDay(context)
        val ed = sp.edit()
        dhikrIds.forEach { ed.remove("$PREFIX_COUNT$it") }
        ed.apply()
    }

    fun loadStats(context: Context): AdhkarStats {
        val sp = ensureFreshDay(context)
        val lastStreakDate = sp.getString(K_LAST_STREAK_DATE, null)
        val rawStreak = sp.getInt(K_STREAK_DAYS, 0)
        val effectiveStreak = if (lastStreakDate == todayKey() || lastStreakDate == yesterdayKey()) rawStreak else 0
        return AdhkarStats(
            streakDays = effectiveStreak,
            lifetimeDhikrTaps = sp.getInt(K_LIFETIME_TAPS, 0),
            tasbihTotal = sp.getInt(K_TASBIH_TOTAL, 0),
            tasbihRounds = sp.getInt(K_TASBIH_ROUNDS, 0),
            tasbihTarget = sp.getInt(K_TASBIH_TARGET, 33).takeIf { it > 0 } ?: 33,
            tasbihHapticsEnabled = sp.getBoolean(K_TASBIH_HAPTICS, true),
            readerFontSizeSp = sp.getFloat(K_READER_FONT_SP, 22f).coerceIn(18f, 30f),
            favoriteIds = sp.getStringSet(K_FAVORITES, emptySet())?.toSet() ?: emptySet()
        )
    }

    fun toggleFavorite(context: Context, dhikrId: String): Set<String> {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val next = (sp.getStringSet(K_FAVORITES, emptySet()) ?: emptySet()).toMutableSet()
        if (!next.add(dhikrId)) next.remove(dhikrId)
        sp.edit().putStringSet(K_FAVORITES, next).apply()
        SettingsBackupManager.scheduleAutoBackup(context)
        return next
    }

    fun saveFontSize(context: Context, fontSizeSp: Float) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putFloat(K_READER_FONT_SP, fontSizeSp.coerceIn(18f, 30f))
            .apply()
        SettingsBackupManager.scheduleAutoBackup(context)
    }

    fun saveTasbih(context: Context, total: Int, rounds: Int, target: Int, haptics: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putInt(K_TASBIH_TOTAL, total.coerceAtLeast(0))
            .putInt(K_TASBIH_ROUNDS, rounds.coerceAtLeast(0))
            .putInt(K_TASBIH_TARGET, target.coerceAtLeast(1))
            .putBoolean(K_TASBIH_HAPTICS, haptics)
            .apply()
        SettingsBackupManager.scheduleAutoBackup(context)
    }
}
