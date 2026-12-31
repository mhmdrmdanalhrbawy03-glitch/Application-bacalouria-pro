package com.example.prayer

import android.content.Context
import java.util.Calendar

data class PrayerSettings(
    val cityId: String = "cairo",
    val useCustomLocation: Boolean = false,
    val customLat: Double = 30.0444,
    val customLng: Double = 31.2357,
    val customLabel: String = "",
    val method: CalculationMethod = CalculationMethod.EGYPT,
    val enabledPrayers: Map<PrayerType, Boolean> = PrayerType.entries
        .filter { it.isObligatory }
        .associateWith { true },
    val speakAdhanVoice: Boolean = true,
    val playPostAdhanDua: Boolean = true,
    val adhanVoiceId: String = "makkah_ali_mulla",
    val fajrAdhanVoiceId: String = "makkah_fajr",
    val preAdhanEnabled: Boolean = true,
    val preAdhanMinutes: Int = 10,
    val autoAdhkarEnabled: Boolean = true,
    val adhkarIntervalMinutes: Int = 60,
    val speakAdhkarVoice: Boolean = false,
    val morningAdhkarEnabled: Boolean = true,
    val morningHour: Int = 7,
    val morningMinute: Int = 0,
    val eveningAdhkarEnabled: Boolean = true,
    val eveningHour: Int = 17,
    val eveningMinute: Int = 0,
    val sleepAdhkarEnabled: Boolean = true,
    val sleepHour: Int = 22,
    val sleepMinute: Int = 0,
    val salawatReminderEnabled: Boolean = true,
    val fridayKahfEnabled: Boolean = true,
    val quietHoursEnabled: Boolean = true,
    val quietStartHour: Int = 23,
    val quietEndHour: Int = 5,
    val settingsUpdatedAt: Long = 0L
) {
    val activeCity: IslamicCity get() = IslamicCities.byId(cityId)

    val effectiveLat: Double get() = if (useCustomLocation) customLat else activeCity.latitude
    val effectiveLng: Double get() = if (useCustomLocation) customLng else activeCity.longitude
    val locationLabelAr: String
        get() = if (useCustomLocation && customLabel.isNotBlank()) customLabel
        else "${activeCity.nameAr}، ${activeCity.countryAr}"

    fun voiceFor(prayer: PrayerType): AdhanVoice =
        AdhanVoices.byId(if (prayer == PrayerType.FAJR) fajrAdhanVoiceId else adhanVoiceId)

    fun isPrayerEnabled(type: PrayerType): Boolean = enabledPrayers[type] ?: type.isObligatory

    /** Returns true if the given hour (0..23) falls inside configured quiet hours. */
    fun isHourQuiet(hourOfDay: Int): Boolean {
        if (!quietHoursEnabled) return false
        val h = ((hourOfDay % 24) + 24) % 24
        val start = ((quietStartHour % 24) + 24) % 24
        val end = ((quietEndHour % 24) + 24) % 24
        return if (start == end) {
            false
        } else if (start < end) {
            h in start until end
        } else {
            // Spans midnight (e.g. 23 -> 5)
            h >= start || h < end
        }
    }

    /** Computes the next timestamp >= candidateMillis that is outside quiet hours. */
    fun nextNonQuietMillis(candidateMillis: Long): Long {
        if (!quietHoursEnabled || quietStartHour == quietEndHour) return candidateMillis
        val cal = Calendar.getInstance().apply { timeInMillis = candidateMillis }
        if (!isHourQuiet(cal.get(Calendar.HOUR_OF_DAY))) return candidateMillis
        val end = ((quietEndHour % 24) + 24) % 24
        val currentHour = cal.get(Calendar.HOUR_OF_DAY)
        if (currentHour >= end) {
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        cal.set(Calendar.HOUR_OF_DAY, end)
        cal.set(Calendar.MINUTE, 5)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}

object PrayerPrefs {
    private const val PREFS = "noor_prayer_adhan_prefs"

    private const val K_CITY_ID = "city_id"
    private const val K_USE_CUSTOM = "use_custom_loc"
    private const val K_CUSTOM_LAT = "custom_lat"
    private const val K_CUSTOM_LNG = "custom_lng"
    private const val K_CUSTOM_LABEL = "custom_label"
    private const val K_METHOD = "calc_method"
    private const val K_SPEAK_ADHAN = "speak_adhan_voice"
    private const val K_PLAY_POST_DUA = "play_post_adhan_dua"
    private const val K_ADHAN_VOICE_ID = "adhan_voice_id"
    private const val K_FAJR_ADHAN_VOICE_ID = "fajr_adhan_voice_id"
    private const val K_PRE_ADHAN_ENABLED = "pre_adhan_enabled"
    private const val K_PRE_ADHAN_MINUTES = "pre_adhan_minutes"
    private const val K_AUTO_ADHKAR = "auto_adhkar_enabled"
    private const val K_ADHKAR_INTERVAL = "adhkar_interval_min"
    private const val K_SPEAK_ADHKAR = "speak_adhkar_voice"
    private const val K_MORNING_ADHKAR = "morning_adhkar_enabled"
    private const val K_MORNING_HOUR = "morning_hour"
    private const val K_MORNING_MINUTE = "morning_minute"
    private const val K_EVENING_ADHKAR = "evening_adhkar_enabled"
    private const val K_EVENING_HOUR = "evening_hour"
    private const val K_EVENING_MINUTE = "evening_minute"
    private const val K_SLEEP_ADHKAR = "sleep_adhkar_enabled"
    private const val K_SLEEP_HOUR = "sleep_hour"
    private const val K_SLEEP_MINUTE = "sleep_minute"
    private const val K_SALAWAT_REMINDER = "salawat_reminder_enabled"
    private const val K_FRIDAY_KAHF = "friday_kahf_enabled"
    private const val K_QUIET_ENABLED = "quiet_hours_enabled"
    private const val K_QUIET_START = "quiet_start_hour"
    private const val K_QUIET_END = "quiet_end_hour"
    private const val K_SETTINGS_UPDATED_AT = "settings_updated_at"
    private const val K_DHIKR_CURSOR = "dhikr_cursor"

    @Volatile
    var onSettingsSavedListener: ((Context) -> Unit)? = null

    val supportedIntervals = listOf(15, 30, 60, 120, 240)
    val supportedPreAdhanOffsets = listOf(5, 10, 15, 30)

    fun load(context: Context): PrayerSettings {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val enabled = PrayerType.entries
            .filter { it.isObligatory }
            .associateWith { sp.getBoolean("prayer_enabled_${it.key}", true) }

        return PrayerSettings(
            cityId = sp.getString(K_CITY_ID, "cairo") ?: "cairo",
            useCustomLocation = sp.getBoolean(K_USE_CUSTOM, false),
            customLat = sp.getString(K_CUSTOM_LAT, null)?.toDoubleOrNull() ?: 30.0444,
            customLng = sp.getString(K_CUSTOM_LNG, null)?.toDoubleOrNull() ?: 31.2357,
            customLabel = sp.getString(K_CUSTOM_LABEL, "").orEmpty(),
            method = CalculationMethod.fromKey(sp.getString(K_METHOD, CalculationMethod.EGYPT.key)),
            enabledPrayers = enabled,
            speakAdhanVoice = sp.getBoolean(K_SPEAK_ADHAN, true),
            playPostAdhanDua = sp.getBoolean(K_PLAY_POST_DUA, true),
            adhanVoiceId = sp.getString(K_ADHAN_VOICE_ID, "makkah_ali_mulla") ?: "makkah_ali_mulla",
            fajrAdhanVoiceId = sp.getString(K_FAJR_ADHAN_VOICE_ID, "makkah_fajr") ?: "makkah_fajr",
            preAdhanEnabled = sp.getBoolean(K_PRE_ADHAN_ENABLED, true),
            preAdhanMinutes = sp.getInt(K_PRE_ADHAN_MINUTES, 10).takeIf { it in supportedPreAdhanOffsets } ?: 10,
            autoAdhkarEnabled = sp.getBoolean(K_AUTO_ADHKAR, true),
            adhkarIntervalMinutes = sp.getInt(K_ADHKAR_INTERVAL, 60).takeIf { it in supportedIntervals } ?: 60,
            speakAdhkarVoice = sp.getBoolean(K_SPEAK_ADHKAR, false),
            morningAdhkarEnabled = sp.getBoolean(K_MORNING_ADHKAR, true),
            morningHour = sp.getInt(K_MORNING_HOUR, 7).coerceIn(0, 23),
            morningMinute = sp.getInt(K_MORNING_MINUTE, 0).coerceIn(0, 59),
            eveningAdhkarEnabled = sp.getBoolean(K_EVENING_ADHKAR, true),
            eveningHour = sp.getInt(K_EVENING_HOUR, 17).coerceIn(0, 23),
            eveningMinute = sp.getInt(K_EVENING_MINUTE, 0).coerceIn(0, 59),
            sleepAdhkarEnabled = sp.getBoolean(K_SLEEP_ADHKAR, true),
            sleepHour = sp.getInt(K_SLEEP_HOUR, 22).coerceIn(0, 23),
            sleepMinute = sp.getInt(K_SLEEP_MINUTE, 0).coerceIn(0, 59),
            salawatReminderEnabled = sp.getBoolean(K_SALAWAT_REMINDER, true),
            fridayKahfEnabled = sp.getBoolean(K_FRIDAY_KAHF, true),
            quietHoursEnabled = sp.getBoolean(K_QUIET_ENABLED, true),
            quietStartHour = sp.getInt(K_QUIET_START, 23).coerceIn(0, 23),
            quietEndHour = sp.getInt(K_QUIET_END, 5).coerceIn(0, 23),
            settingsUpdatedAt = sp.getLong(K_SETTINGS_UPDATED_AT, 0L)
        )
    }

    fun save(context: Context, settings: PrayerSettings) {
        val now = System.currentTimeMillis()
        val ed = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(K_CITY_ID, settings.cityId)
            .putBoolean(K_USE_CUSTOM, settings.useCustomLocation)
            .putString(K_CUSTOM_LAT, settings.customLat.toString())
            .putString(K_CUSTOM_LNG, settings.customLng.toString())
            .putString(K_CUSTOM_LABEL, settings.customLabel)
            .putString(K_METHOD, settings.method.key)
            .putBoolean(K_SPEAK_ADHAN, settings.speakAdhanVoice)
            .putBoolean(K_PLAY_POST_DUA, settings.playPostAdhanDua)
            .putString(K_ADHAN_VOICE_ID, settings.adhanVoiceId)
            .putString(K_FAJR_ADHAN_VOICE_ID, settings.fajrAdhanVoiceId)
            .putBoolean(K_PRE_ADHAN_ENABLED, settings.preAdhanEnabled)
            .putInt(K_PRE_ADHAN_MINUTES, settings.preAdhanMinutes)
            .putBoolean(K_AUTO_ADHKAR, settings.autoAdhkarEnabled)
            .putInt(K_ADHKAR_INTERVAL, settings.adhkarIntervalMinutes)
            .putBoolean(K_SPEAK_ADHKAR, settings.speakAdhkarVoice)
            .putBoolean(K_MORNING_ADHKAR, settings.morningAdhkarEnabled)
            .putInt(K_MORNING_HOUR, settings.morningHour.coerceIn(0, 23))
            .putInt(K_MORNING_MINUTE, settings.morningMinute.coerceIn(0, 59))
            .putBoolean(K_EVENING_ADHKAR, settings.eveningAdhkarEnabled)
            .putInt(K_EVENING_HOUR, settings.eveningHour.coerceIn(0, 23))
            .putInt(K_EVENING_MINUTE, settings.eveningMinute.coerceIn(0, 59))
            .putBoolean(K_SLEEP_ADHKAR, settings.sleepAdhkarEnabled)
            .putInt(K_SLEEP_HOUR, settings.sleepHour.coerceIn(0, 23))
            .putInt(K_SLEEP_MINUTE, settings.sleepMinute.coerceIn(0, 59))
            .putBoolean(K_SALAWAT_REMINDER, settings.salawatReminderEnabled)
            .putBoolean(K_FRIDAY_KAHF, settings.fridayKahfEnabled)
            .putBoolean(K_QUIET_ENABLED, settings.quietHoursEnabled)
            .putInt(K_QUIET_START, settings.quietStartHour.coerceIn(0, 23))
            .putInt(K_QUIET_END, settings.quietEndHour.coerceIn(0, 23))
            .putLong(K_SETTINGS_UPDATED_AT, now)

        settings.enabledPrayers.forEach { (type, on) ->
            ed.putBoolean("prayer_enabled_${type.key}", on)
        }
        ed.apply()
        onSettingsSavedListener?.invoke(context.applicationContext)
    }

    /** Returns true if user has previously configured/saved prayer prefs on this device. */
    fun hasSavedPrefs(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).all.isNotEmpty()

    fun nextDhikrIndex(context: Context, totalCount: Int): Int {
        if (totalCount <= 0) return 0
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val cur = sp.getInt(K_DHIKR_CURSOR, 0) % totalCount
        sp.edit().putInt(K_DHIKR_CURSOR, (cur + 1) % totalCount).apply()
        return cur
    }
}
