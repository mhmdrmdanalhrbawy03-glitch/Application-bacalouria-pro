package com.example.ui.components

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

/**
 * Subtle Islamic 8-point star lattice drawn procedurally on Canvas.
 * Lightweight and adaptive across screen sizes and orientations.
 */
@Composable
fun IslamicGeometricOverlay(
    color: Color = Color(0xFFE6C16E),
    alpha: Float = 0.08f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val tile = 78.dp.toPx().coerceAtLeast(60f)
        val stroke = Stroke(width = 1.1.dp.toPx())
        val drawColor = color.copy(alpha = alpha)

        val cols = (w / tile).toInt() + 2
        val rows = (h / tile).toInt() + 2
        for (r in 0..rows) {
            for (c in 0..cols) {
                val cx = c * tile + if (r % 2 == 1) tile / 2f else 0f
                val cy = r * tile * 0.86f
                val radius = tile * 0.34f
                val innerRadius = radius * 0.52f
                val path = Path()
                for (i in 0 until 16) {
                    val angle = Math.toRadians((i * 22.5) - 90.0)
                    val rad = if (i % 2 == 0) radius else innerRadius
                    val x = cx + (rad * cos(angle)).toFloat()
                    val y = cy + (rad * sin(angle)).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(path = path, color = drawColor, style = stroke)
                drawCircle(
                    color = drawColor.copy(alpha = alpha * 0.65f),
                    radius = innerRadius * 0.38f,
                    center = Offset(cx, cy),
                    style = stroke
                )
            }
        }
    }
}

/**
 * API-24+ Hijri date formatter using the standard Kuwaiti / astronomical tabular algorithm.
 */
object HijriDateHelper {
    private val monthNamesAr = arrayOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val dayNamesAr = arrayOf(
        "الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"
    )

    fun formatTodayHijri(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance(TimeZone.getDefault()).apply { timeInMillis = nowMillis }
        val dayName = dayNamesAr[(cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)]
        val gYear = cal.get(Calendar.YEAR)
        val gMonth = cal.get(Calendar.MONTH) + 1
        val gDay = cal.get(Calendar.DAY_OF_MONTH)

        val jd = gregorianToJulianDay(gYear, gMonth, gDay)
        val (hYear, hMonth, hDay) = julianDayToHijri(jd)
        val monthAr = monthNamesAr[(hMonth - 1).coerceIn(0, 11)]
        return "$dayName، $hDay $monthAr $hYear هـ"
    }

    fun formatTodayGregorian(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance(TimeZone.getDefault()).apply { timeInMillis = nowMillis }
        val months = arrayOf(
            "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
        )
        val d = cal.get(Calendar.DAY_OF_MONTH)
        val m = months[cal.get(Calendar.MONTH).coerceIn(0, 11)]
        val y = cal.get(Calendar.YEAR)
        return "$d $m $y م"
    }

    private fun gregorianToJulianDay(y: Int, m: Int, d: Int): Int {
        var year = y
        var month = m
        if (month <= 2) {
            year -= 1
            month += 12
        }
        val a = floor(year / 100.0).toInt()
        val b = 2 - a + floor(a / 4.0).toInt()
        return floor(365.25 * (year + 4716)).toInt() +
            floor(30.6001 * (month + 1)).toInt() + d + b - 1524
    }

    private fun julianDayToHijri(jd: Int): Triple<Int, Int, Int> {
        val l = jd - 1948440 + 10632
        val n = floor((l - 1) / 10631.0).toInt()
        val l1 = l - 10631 * n + 354
        val j = (floor((10985 - l1) / 5316.0).toInt()) * (floor((50 * l1) / 17719.0).toInt()) +
            (floor(l1 / 5670.0).toInt()) * (floor((43 * l1) / 15238.0).toInt())
        val l2 = l1 - (floor((30 - j) / 15.0).toInt()) * (floor((17719 * j) / 50.0).toInt()) -
            (floor(j / 16.0).toInt()) * (floor((15238 * j) / 43.0).toInt()) + 29
        val month = floor((24 * l2) / 709.0).toInt().coerceIn(1, 12)
        val day = l2 - floor((709 * month) / 24.0).toInt()
        val year = 30 * n + j - 30
        return Triple(year, month, day.coerceIn(1, 30))
    }
}

data class DailyAyah(
    val surahNumber: Int,
    val surahNameAr: String,
    val ayahNumber: Int,
    val globalAyahNumber: Int,
    val textUthmani: String,
    val tafsirShort: String
)

object DailyAyahCatalog {
    val ayahs: List<DailyAyah> = listOf(
        DailyAyah(
            surahNumber = 94,
            surahNameAr = "سورة الشرح",
            ayahNumber = 5,
            globalAyahNumber = 6095,
            textUthmani = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            tafsirShort = "بشارة ربانية عظيمة: لا يغلب عُسر واحد يسرين، ومع كل ضيق فرج قريب."
        ),
        DailyAyah(
            surahNumber = 13,
            surahNameAr = "سورة الرعد",
            ayahNumber = 28,
            globalAyahNumber = 1735,
            textUthmani = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            tafsirShort = "السكينة الحقيقية لا تُشترى ولا تُستعار، بل تسكن القلب حين يلهج بذكر الله."
        ),
        DailyAyah(
            surahNumber = 2,
            surahNameAr = "سورة البقرة",
            ayahNumber = 152,
            globalAyahNumber = 159,
            textUthmani = "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ",
            tafsirShort = "من أعظم الشرف للعبد أن يذكره الله تعالى في الملأ الأعلى كلما ذكره."
        ),
        DailyAyah(
            surahNumber = 39,
            surahNameAr = "سورة الزمر",
            ayahNumber = 53,
            globalAyahNumber = 4111,
            textUthmani = "قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا",
            tafsirShort = "باب التوبة مفتوح دائماً؛ لا تيأس من رحمة ربك مهما عظُمت الذنوب."
        ),
        DailyAyah(
            surahNumber = 65,
            surahNameAr = "سورة الطلاق",
            ayahNumber = 3,
            globalAyahNumber = 5220,
            textUthmani = "وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ ۚ إِنَّ اللَّهَ بَالِغُ أَمْرِهِ",
            tafsirShort = "من اعتمد بقلبه على الله كفاه ما أهمّه وأصلح له شأنه كله."
        ),
        DailyAyah(
            surahNumber = 2,
            surahNameAr = "سورة البقرة",
            ayahNumber = 286,
            globalAyahNumber = 293,
            textUthmani = "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            tafsirShort = "ما جعلك الله في أمر إلا وقد جعل فيك القدرة والصبر واللطف لتجاوزه."
        ),
        DailyAyah(
            surahNumber = 93,
            surahNameAr = "سورة الضحى",
            ayahNumber = 5,
            globalAyahNumber = 6084,
            textUthmani = "وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ",
            tafsirShort = "وعدٌ من الكريم بالعطاء الذي يرضي القلب ويمسح كل تعب ومشقّة."
        )
    )

    fun ayahOfDay(nowMillis: Long = System.currentTimeMillis()): DailyAyah {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val dayIndex = cal.get(Calendar.DAY_OF_YEAR)
        return ayahs[dayIndex % ayahs.size]
    }
}

/**
 * Lightweight persistent daily Quran Khatm & Wird progress tracker (604 Mushaf pages).
 */
data class KhatmState(
    val currentPage: Int = 1,
    val dailyGoalPages: Int = 4
) {
    val totalPages: Int = 604
    val progressFraction: Float get() = (currentPage.toFloat() / totalPages.toFloat()).coerceIn(0f, 1f)
    val currentJuz: Int get() = ((currentPage - 1) / 20 + 1).coerceIn(1, 30)
}

object KhatmTrackerPrefs {
    private const val PREFS_NAME = "noor_khatm_prefs"
    private const val KEY_PAGE = "khatm_page"
    private const val KEY_GOAL = "khatm_daily_goal"

    fun load(context: Context): KhatmState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return KhatmState(
            currentPage = prefs.getInt(KEY_PAGE, 1).coerceIn(1, 604),
            dailyGoalPages = prefs.getInt(KEY_GOAL, 4).coerceIn(1, 40)
        )
    }

    fun savePage(context: Context, page: Int): KhatmState {
        val safe = page.coerceIn(1, 604)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_PAGE, safe)
            .apply()
        return load(context)
    }

    fun saveGoal(context: Context, goal: Int): KhatmState {
        val safe = goal.coerceIn(1, 40)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_GOAL, safe)
            .apply()
        return load(context)
    }
}
