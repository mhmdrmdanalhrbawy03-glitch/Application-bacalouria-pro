package com.example.prayer

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

enum class PrayerType(
    val key: String,
    val labelAr: String,
    val isObligatory: Boolean
) {
    FAJR("fajr", "الفجر", true),
    SUNRISE("sunrise", "الشروق", false),
    DHUHR("dhuhr", "الظهر", true),
    ASR("asr", "العصر", true),
    MAGHRIB("maghrib", "المغرب", true),
    ISHA("isha", "العشاء", true)
}

enum class CalculationMethod(
    val key: String,
    val labelAr: String,
    val fajrAngle: Double,
    val ishaAngle: Double?,
    val ishaMinutesAfterMaghrib: Int?
) {
    EGYPT("egypt", "الهيئة المصرية", 19.5, 17.5, null),
    UMM_AL_QURA("umm_al_qura", "أم القرى (مكة)", 18.5, null, 90),
    MWL("mwl", "رابطة العالم الإسلامي", 18.0, 17.0, null),
    ISNA("isna", "أمريكا الشمالية (ISNA)", 15.0, 15.0, null);

    companion object {
        fun fromKey(key: String?): CalculationMethod =
            entries.firstOrNull { it.key == key } ?: EGYPT
    }
}

data class IslamicCity(
    val id: String,
    val nameAr: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double,
    val defaultMethod: CalculationMethod = CalculationMethod.EGYPT
)

data class DailyPrayerTimes(
    val timesMillis: Map<PrayerType, Long>
) {
    fun timeFor(type: PrayerType): Long = timesMillis[type] ?: 0L
}

data class NextPrayerInfo(
    val type: PrayerType,
    val triggerMillis: Long,
    val remainingMillis: Long
)

object IslamicCities {
    val all: List<IslamicCity> = listOf(
        IslamicCity("cairo", "القاهرة", "مصر", 30.0444, 31.2357, CalculationMethod.EGYPT),
        IslamicCity("alex", "الإسكندرية", "مصر", 31.2001, 29.9187, CalculationMethod.EGYPT),
        IslamicCity("giza", "الجيزة", "مصر", 30.0131, 31.2089, CalculationMethod.EGYPT),
        IslamicCity("mansoura", "المنصورة", "مصر", 31.0409, 31.3785, CalculationMethod.EGYPT),
        IslamicCity("aswan", "أسوان", "مصر", 24.0889, 32.8998, CalculationMethod.EGYPT),
        IslamicCity("makkah", "مكة المكرمة", "السعودية", 21.4225, 39.8262, CalculationMethod.UMM_AL_QURA),
        IslamicCity("madinah", "المدينة المنورة", "السعودية", 24.4672, 39.6111, CalculationMethod.UMM_AL_QURA),
        IslamicCity("riyadh", "الرياض", "السعودية", 24.7136, 46.6753, CalculationMethod.UMM_AL_QURA),
        IslamicCity("jeddah", "جدة", "السعودية", 21.4858, 39.1925, CalculationMethod.UMM_AL_QURA),
        IslamicCity("dubai", "دبي", "الإمارات", 25.2048, 55.2708, CalculationMethod.UMM_AL_QURA),
        IslamicCity("abudhabi", "أبوظبي", "الإمارات", 24.4539, 54.3773, CalculationMethod.UMM_AL_QURA),
        IslamicCity("kuwait", "مدينة الكويت", "الكويت", 29.3759, 47.9774, CalculationMethod.UMM_AL_QURA),
        IslamicCity("doha", "الدوحة", "قطر", 25.2854, 51.5310, CalculationMethod.UMM_AL_QURA),
        IslamicCity("amman", "عمّان", "الأردن", 31.9454, 35.9284, CalculationMethod.MWL),
        IslamicCity("jerusalem", "القدس", "فلسطين", 31.7683, 35.2137, CalculationMethod.MWL),
        IslamicCity("baghdad", "بغداد", "العراق", 33.3152, 44.3661, CalculationMethod.MWL),
        IslamicCity("khartoum", "الخرطوم", "السودان", 15.5007, 32.5599, CalculationMethod.EGYPT),
        IslamicCity("tunis", "تونس", "تونس", 36.8065, 10.1815, CalculationMethod.MWL),
        IslamicCity("algiers", "الجزائر", "الجزائر", 36.7538, 3.0588, CalculationMethod.MWL),
        IslamicCity("casablanca", "الدار البيضاء", "المغرب", 33.5731, -7.5898, CalculationMethod.MWL),
        IslamicCity("istanbul", "إسطنبول", "تركيا", 41.0082, 28.9784, CalculationMethod.MWL),
        IslamicCity("london", "لندن", "بريطانيا", 51.5074, -0.1278, CalculationMethod.ISNA)
    )

    fun byId(id: String?): IslamicCity = all.firstOrNull { it.id == id } ?: all.first()
}

/**
 * Pure on-device astronomical Prayer Times calculator (standard PrayTimes / Jean Meeus equations).
 * Works 100% offline with zero external API calls.
 */
object PrayerTimesCalculator {

    fun calculate(
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        dayCalendar: Calendar = Calendar.getInstance(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): DailyPrayerTimes {
        val year = dayCalendar.get(Calendar.YEAR)
        val month = dayCalendar.get(Calendar.MONTH) + 1
        val day = dayCalendar.get(Calendar.DAY_OF_MONTH)

        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)
        val tzOffsetHours = timeZone.getOffset(dayCalendar.timeInMillis) / 3_600_000.0

        val (declination, eqt) = sunPosition(jd)
        val dhuhrHour = fixHour(12.0 + tzOffsetHours - longitude / 15.0 - eqt)

        val sunriseDiff = hourAngleForAltitude(latitude, declination, -0.833)
        val sunriseHour = dhuhrHour - sunriseDiff
        val sunsetHour = dhuhrHour + sunriseDiff

        val fajrDiff = hourAngleForAltitude(latitude, declination, -method.fajrAngle)
        val fajrHour = dhuhrHour - fajrDiff

        // Shafi'i Asr (shadow factor = 1)
        val asrAlt = -Math.toDegrees(atan(1.0 / (1.0 + tan(Math.toRadians(abs(latitude - declination))))))
        val asrDiff = hourAngleForAltitude(latitude, declination, -asrAlt)
        val asrHour = dhuhrHour + asrDiff

        val maghribHour = sunsetHour

        val ishaHour = when {
            method.ishaMinutesAfterMaghrib != null ->
                maghribHour + method.ishaMinutesAfterMaghrib / 60.0
            method.ishaAngle != null -> {
                val ishaDiff = hourAngleForAltitude(latitude, declination, -method.ishaAngle)
                dhuhrHour + ishaDiff
            }
            else -> maghribHour + 1.5
        }

        val map = linkedMapOf(
            PrayerType.FAJR to hourToEpochMillis(year, month, day, fajrHour, timeZone),
            PrayerType.SUNRISE to hourToEpochMillis(year, month, day, sunriseHour, timeZone),
            PrayerType.DHUHR to hourToEpochMillis(year, month, day, dhuhrHour, timeZone),
            PrayerType.ASR to hourToEpochMillis(year, month, day, asrHour, timeZone),
            PrayerType.MAGHRIB to hourToEpochMillis(year, month, day, maghribHour, timeZone),
            PrayerType.ISHA to hourToEpochMillis(year, month, day, ishaHour, timeZone)
        )
        return DailyPrayerTimes(map)
    }

    fun nextObligatoryPrayer(
        nowMillis: Long,
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        timeZone: TimeZone = TimeZone.getDefault()
    ): NextPrayerInfo {
        val todayCal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val todayTimes = calculate(latitude, longitude, method, todayCal, timeZone)

        for (type in PrayerType.entries.filter { it.isObligatory }) {
            val t = todayTimes.timeFor(type)
            if (t > nowMillis + 1000L) {
                return NextPrayerInfo(type, t, t - nowMillis)
            }
        }

        val tomorrowCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_MONTH, 1)
        }
        val tomorrowTimes = calculate(latitude, longitude, method, tomorrowCal, timeZone)
        val fajrTomorrow = tomorrowTimes.timeFor(PrayerType.FAJR)
        return NextPrayerInfo(PrayerType.FAJR, fajrTomorrow, (fajrTomorrow - nowMillis).coerceAtLeast(0L))
    }

    private fun hourToEpochMillis(
        year: Int,
        month: Int,
        day: Int,
        hourFloat: Double,
        timeZone: TimeZone
    ): Long {
        val normalized = fixHour(hourFloat)
        val hour = floor(normalized).toInt()
        val minute = floor((normalized - hour) * 60.0 + 0.5).toInt()
        return Calendar.getInstance(timeZone).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MINUTE, hour * 60 + minute)
        }.timeInMillis
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(Math.toRadians(g)) + 0.020 * sin(Math.toRadians(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(atan2(cos(Math.toRadians(e)) * sin(Math.toRadians(l)), cos(Math.toRadians(l)))) / 15.0
        val decl = Math.toDegrees(asin(sin(Math.toRadians(e)) * sin(Math.toRadians(l))))
        val eqt = q / 15.0 - fixHour(ra)
        return decl to eqt
    }

    private fun hourAngleForAltitude(latitude: Double, declination: Double, altitudeDeg: Double): Double {
        val latRad = Math.toRadians(latitude)
        val decRad = Math.toRadians(declination)
        val cosVal = (sin(Math.toRadians(altitudeDeg)) - sin(latRad) * sin(decRad)) /
            (cos(latRad) * cos(decRad))
        val clamped = cosVal.coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(clamped)) / 15.0
    }

    private fun fixAngle(a: Double): Double {
        val r = a - 360.0 * floor(a / 360.0)
        return if (r < 0) r + 360.0 else r
    }

    private fun fixHour(a: Double): Double {
        val r = a - 24.0 * floor(a / 24.0)
        return if (r < 0) r + 24.0 else r
    }
}
