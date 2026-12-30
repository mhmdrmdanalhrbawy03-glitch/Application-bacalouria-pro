package com.example.prayer

import android.content.Context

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
    val adhanVoiceId: String = "makkah_ali_mulla",
    val fajrAdhanVoiceId: String = "makkah_fajr",
    val autoAdhkarEnabled: Boolean = true,
    val adhkarIntervalMinutes: Int = 60,
    val speakAdhkarVoice: Boolean = false,
    val morningAdhkarEnabled: Boolean = true,
    val eveningAdhkarEnabled: Boolean = true,
    val sleepAdhkarEnabled: Boolean = true,
    val salawatReminderEnabled: Boolean = true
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
    private const val K_ADHAN_VOICE_ID = "adhan_voice_id"
    private const val K_FAJR_ADHAN_VOICE_ID = "fajr_adhan_voice_id"
    private const val K_AUTO_ADHKAR = "auto_adhkar_enabled"
    private const val K_ADHKAR_INTERVAL = "adhkar_interval_min"
    private const val K_SPEAK_ADHKAR = "speak_adhkar_voice"
    private const val K_MORNING_ADHKAR = "morning_adhkar_enabled"
    private const val K_EVENING_ADHKAR = "evening_adhkar_enabled"
    private const val K_SLEEP_ADHKAR = "sleep_adhkar_enabled"
    private const val K_SALAWAT_REMINDER = "salawat_reminder_enabled"
    private const val K_DHIKR_CURSOR = "dhikr_cursor"

    val supportedIntervals = listOf(15, 30, 60, 120, 240)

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
            adhanVoiceId = sp.getString(K_ADHAN_VOICE_ID, "makkah_ali_mulla") ?: "makkah_ali_mulla",
            fajrAdhanVoiceId = sp.getString(K_FAJR_ADHAN_VOICE_ID, "makkah_fajr") ?: "makkah_fajr",
            autoAdhkarEnabled = sp.getBoolean(K_AUTO_ADHKAR, true),
            adhkarIntervalMinutes = sp.getInt(K_ADHKAR_INTERVAL, 60).takeIf { it in supportedIntervals } ?: 60,
            speakAdhkarVoice = sp.getBoolean(K_SPEAK_ADHKAR, false),
            morningAdhkarEnabled = sp.getBoolean(K_MORNING_ADHKAR, true),
            eveningAdhkarEnabled = sp.getBoolean(K_EVENING_ADHKAR, true),
            sleepAdhkarEnabled = sp.getBoolean(K_SLEEP_ADHKAR, true),
            salawatReminderEnabled = sp.getBoolean(K_SALAWAT_REMINDER, true)
        )
    }

    fun save(context: Context, settings: PrayerSettings) {
        val ed = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(K_CITY_ID, settings.cityId)
            .putBoolean(K_USE_CUSTOM, settings.useCustomLocation)
            .putString(K_CUSTOM_LAT, settings.customLat.toString())
            .putString(K_CUSTOM_LNG, settings.customLng.toString())
            .putString(K_CUSTOM_LABEL, settings.customLabel)
            .putString(K_METHOD, settings.method.key)
            .putBoolean(K_SPEAK_ADHAN, settings.speakAdhanVoice)
            .putString(K_ADHAN_VOICE_ID, settings.adhanVoiceId)
            .putString(K_FAJR_ADHAN_VOICE_ID, settings.fajrAdhanVoiceId)
            .putBoolean(K_AUTO_ADHKAR, settings.autoAdhkarEnabled)
            .putInt(K_ADHKAR_INTERVAL, settings.adhkarIntervalMinutes)
            .putBoolean(K_SPEAK_ADHKAR, settings.speakAdhkarVoice)
            .putBoolean(K_MORNING_ADHKAR, settings.morningAdhkarEnabled)
            .putBoolean(K_EVENING_ADHKAR, settings.eveningAdhkarEnabled)
            .putBoolean(K_SLEEP_ADHKAR, settings.sleepAdhkarEnabled)
            .putBoolean(K_SALAWAT_REMINDER, settings.salawatReminderEnabled)

        settings.enabledPrayers.forEach { (type, on) ->
            ed.putBoolean("prayer_enabled_${type.key}", on)
        }
        ed.apply()
    }

    fun nextDhikrIndex(context: Context, totalCount: Int): Int {
        if (totalCount <= 0) return 0
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val cur = sp.getInt(K_DHIKR_CURSOR, 0) % totalCount
        sp.edit().putInt(K_DHIKR_CURSOR, (cur + 1) % totalCount).apply()
        return cur
    }
}
