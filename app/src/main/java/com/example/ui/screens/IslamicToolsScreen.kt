package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.HijriCalendarCatalog
import com.example.prayer.PrayerPrefs
import com.example.ui.components.HijriDateHelper
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600
import java.text.NumberFormat
import java.util.Locale

/**
 * Real-world Islamic Utilities:
 * 0 = حاسبة الزكاة (Live Nisab & 2.5% calculation)
 * 1 = التقويم الهجري والمناسبات
 * 2 = أقرب المساجد (Real Maps intent from GPS/city)
 * 3 = حاسبة المواريث الشرعية
 * 4 = زكاة الفطر والفدية والكفارة
 * 5 = متتبع قضاء الصلوات والصيام
 * 6 = دليل ومناسك الحج والعمرة
 * 7 = جوامع الدعاء
 */
@Composable
fun IslamicToolsScreen(
    initialTab: Int = 0,
    onBack: () -> Unit,
    onOpenSacredMonths: (Int) -> Unit = {},
    onFeedback: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 7)) }
    LaunchedEffect(initialTab) { activeTab = initialTab.coerceIn(0, 7) }

    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = Sapphire900, modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxWidth()) {
                val previewImg = if (LocalInspectionMode.current) painterResource(R.drawable.img_kaaba_banner) else null
                AsyncImage(
                    model = R.drawable.img_kaaba_banner,
                    contentDescription = null,
                    placeholder = previewImg,
                    error = previewImg,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Sapphire900.copy(alpha = 0.86f), Sapphire900.copy(alpha = 0.95f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 880.dp)
                        .align(Alignment.Center)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "أدوات المسلم اليومية",
                                fontFamily = AmiriFontFamily,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold,
                                color = Amber500
                            )
                            Text(
                                text = "الزكاة • المواريث • الفوائت • الحج والعمرة • جوامع الدعاء • المساجد",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.82f)
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        items(
                            listOf(
                                0 to "حاسبة الزكاة",
                                1 to "التقويم الهجري",
                                2 to "أقرب المساجد",
                                3 to "المواريث",
                                4 to "الفطر والفدية",
                                5 to "قضاء الفوائت",
                                6 to "الحج والعمرة",
                                7 to "جوامع الدعاء"
                            )
                        ) { (idx, label) ->
                            val sel = activeTab == idx
                            FilterChip(
                                selected = sel,
                                onClick = { activeTab = idx },
                                label = { Text(label, fontWeight = FontWeight.Bold, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color.White.copy(alpha = 0.1f),
                                    labelColor = Color.White,
                                    selectedContainerColor = Amber500,
                                    selectedLabelColor = Sapphire900
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = sel,
                                    borderColor = Color.White.copy(alpha = 0.25f),
                                    selectedBorderColor = Amber500
                                ),
                                modifier = Modifier.testTag("tools_tab_$idx")
                            )
                        }
                    }
                }
            }
        }

        when (activeTab) {
            0 -> ZakatCalculatorContent()
            1 -> HijriCalendarContent(onOpenSacredMonths = onOpenSacredMonths)
            2 -> NearbyMosquesContent(
                onOpenMaps = {
                    val settings = PrayerPrefs.load(context)
                    val geoUri = if (settings.useCustomLocation) {
                        Uri.parse("geo:${settings.effectiveLat},${settings.effectiveLng}?q=مسجد")
                    } else {
                        Uri.parse("geo:${settings.effectiveLat},${settings.effectiveLng}?q=${Uri.encode("مساجد في ${settings.activeCity.nameAr}")}")
                    }
                    val intent = Intent(Intent.ACTION_VIEW, geoUri)
                    runCatching {
                        context.startActivity(intent)
                    }.onFailure {
                        val fallback = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode("مساجد قريبة ${settings.activeCity.nameAr}")}")
                        )
                        runCatching { context.startActivity(fallback) }
                            .onFailure { onFeedback("لا يوجد تطبيق خرائط متاح على جهازك.") }
                    }
                }
            )
            3 -> InheritanceCalculatorTab()
            4 -> FidyahKaffarahTab()
            5 -> MissedWorshipTrackerTab(onFeedback = onFeedback)
            6 -> HajjAndUmrahTab(onFeedback = onFeedback)
            7 -> QuranicDuasTab(onFeedback = onFeedback)
        }
    }
}

@Composable
private fun ZakatCalculatorContent() {
    var cashText by remember { mutableStateOf("") }
    var goldGramsText by remember { mutableStateOf("") }
    var goldPriceText by remember { mutableStateOf("3500") }
    var silverGramsText by remember { mutableStateOf("") }
    var silverPriceText by remember { mutableStateOf("45") }
    var investmentsText by remember { mutableStateOf("") }
    var debtsText by remember { mutableStateOf("") }

    val cash = cashText.toDoubleOrNull() ?: 0.0
    val goldGrams = goldGramsText.toDoubleOrNull() ?: 0.0
    val goldPrice = goldPriceText.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 3500.0
    val silverGrams = silverGramsText.toDoubleOrNull() ?: 0.0
    val silverPrice = silverPriceText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 45.0
    val investments = investmentsText.toDoubleOrNull() ?: 0.0
    val debts = debtsText.toDoubleOrNull() ?: 0.0

    val totalAssets = cash + (goldGrams * goldPrice) + (silverGrams * silverPrice) + investments
    val netWealth = (totalAssets - debts).coerceAtLeast(0.0)
    val nisabGold85 = 85.0 * goldPrice
    val isDue = netWealth >= nisabGold85 && netWealth > 0.0
    val zakatDue = if (isDue) netWealth * 0.025 else 0.0
    val fmt = remember { NumberFormat.getNumberInstance(Locale.US).apply { maximumFractionDigits = 2 } }

    LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (isDue) Sapphire900 else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, if (isDue) Amber500 else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isDue) Icons.Rounded.CheckCircle else Icons.Rounded.Calculate,
                        contentDescription = null,
                        tint = if (isDue) Amber500 else Teal600,
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = if (isDue) "تجب عليك الزكاة (حال الحول)" else "حاسبة زكاة المال والذهب",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDue) Amber500 else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (isDue) "${fmt.format(zakatDue)}" else "0",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDue) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "صافي المال الخاضع للزكاة: ${fmt.format(netWealth)} • النصاب (85 جم ذهب): ${fmt.format(nisabGold85)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDue) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        item {
            ZakatField("النقود والمدخرات البنكية", cashText) { cashText = it }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    ZakatField("وزن الذهب (جرام)", goldGramsText) { goldGramsText = it }
                }
                Box(modifier = Modifier.weight(1f)) {
                    ZakatField("سعر الجرام الحالي", goldPriceText) { goldPriceText = it }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    ZakatField("وزن الفضة (جرام)", silverGramsText) { silverGramsText = it }
                }
                Box(modifier = Modifier.weight(1f)) {
                    ZakatField("سعر جرام الفضة", silverPriceText) { silverPriceText = it }
                }
            }
        }
        item { ZakatField("الأسهم والبضائع التجارية", investmentsText) { investmentsText = it } }
        item { ZakatField("الديون المستحقة عليك (تُخصم)", debtsText) { debtsText = it } }
        item {
            Text(
                text = "تنبيه: النصاب محسوب على 85 جراماً من الذهب الخالص، ونسبة الزكاة 2.5% عند مرور عام هجري كامل. يُستحب مراجعة أهل العلم في المسائل الخاصة.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun ZakatField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw -> onValueChange(raw.filter { it.isDigit() || it == '.' }) },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun HijriCalendarContent(onOpenSacredMonths: (Int) -> Unit = {}) {
    val now = System.currentTimeMillis()
    val hijriToday = remember { HijriDateHelper.formatTodayHijri(now) }
    val gregToday = remember { HijriDateHelper.formatTodayGregorian(now) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 820.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = Sapphire900, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = Amber500, modifier = Modifier.size(32.dp))
                    Text("التاريخ اليوم", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                    Text(hijriToday, fontFamily = AmiriFontFamily, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Amber500, textAlign = TextAlign.Center)
                    Text(gregToday, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
            }
        }
        item {
            Button(
                onClick = { onOpenSacredMonths(0) },
                colors = ButtonDefaults.buttonColors(containerColor = Amber500, contentColor = Sapphire900),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("استعرض فضائل رجب وشعبان ورمضان والمواسم", fontWeight = FontWeight.Bold)
            }
        }
        item {
            Text("الأشهر الهجرية الاثنا عشر", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(HijriCalendarCatalog.months) { m ->
                    Surface(shape = RoundedCornerShape(14.dp), color = Sapphire800.copy(alpha = 0.1f), border = BorderStroke(1.dp, Teal600.copy(alpha = 0.35f))) {
                        Text(m, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                    }
                }
            }
        }
        item {
            Text("أبرز المناسبات الإسلامية ومواسم الطاعات", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        items(HijriCalendarCatalog.occasions) { occ ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(shape = RoundedCornerShape(12.dp), color = Amber500.copy(alpha = 0.16f)) {
                        Text(
                            text = occ.dayLabelAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = Amber600,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(occ.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(occ.virtueAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun NearbyMosquesContent(onOpenMaps: () -> Unit) {
    val context = LocalContext.current
    val settings = remember(context) { PrayerPrefs.load(context) }

    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, Amber600.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(shape = RoundedCornerShape(22.dp), color = Sapphire900, modifier = Modifier.size(84.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Mosque, contentDescription = null, tint = Amber500, modifier = Modifier.size(44.dp))
                    }
                }
                Text(
                    text = "البحث عن أقرب المساجد إليك",
                    fontFamily = AmiriFontFamily,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "يتم البحث مباشرة على خريطة جهازك حول موقعك المحدد (${settings.locationLabelAr}) لعرض أقرب المساجد مع الاتجاهات الدقيقة.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onOpenMaps,
                    colors = ButtonDefaults.buttonColors(containerColor = Sapphire900, contentColor = Amber500),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("open_nearby_mosques_btn")
                ) {
                    Icon(Icons.Rounded.Navigation, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("فتح أقرب المساجد على الخريطة", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
