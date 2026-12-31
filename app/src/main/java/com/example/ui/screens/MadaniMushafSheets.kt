package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ColoredBookmark
import com.example.data.KhatmahState
import com.example.data.MushafFontOption
import com.example.data.MushafPaperTheme
import com.example.data.MushafRenderMode
import com.example.data.QuranPageContent
import com.example.data.QuranReferenceData
import com.example.data.QuranRepository
import com.example.data.QuranSurahSummary
import com.example.data.QuranTafsirEdition
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.ScheherazadeFontFamily
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600

fun MushafFontOption.toFontFamily(): FontFamily = when (this) {
    MushafFontOption.AMIRI_QURAN -> AmiriQuranFontFamily
    MushafFontOption.SCHEHERAZADE -> ScheherazadeFontFamily
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MushafSettingsSheet(
    renderMode: MushafRenderMode,
    paperTheme: MushafPaperTheme,
    fontOption: MushafFontOption,
    fontSizeSp: Int,
    tajweedColors: Boolean,
    keepScreenOn: Boolean,
    khatmah: KhatmahState,
    onRenderModeChange: (MushafRenderMode) -> Unit,
    onThemeChange: (MushafPaperTheme) -> Unit,
    onFontChange: (MushafFontOption) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onTajweedColorsChange: (Boolean) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onDailyGoalChange: (Int) -> Unit,
    onResetKhatmah: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = Teal600)
                    Text("إعدادات المصحف المدني", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Sapphire900)
                }
            }

            // Render Mode (Official printed PNG pages vs interactive Uthmani text)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("طريقة عرض الصفحات", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Sapphire800)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        MushafRenderMode.entries.forEachIndexed { idx, mode ->
                            SegmentedButton(
                                selected = renderMode == mode,
                                onClick = { onRenderModeChange(mode) },
                                shape = SegmentedButtonDefaults.itemShape(idx, MushafRenderMode.entries.size),
                                icon = {
                                    Icon(
                                        imageVector = if (mode == MushafRenderMode.IMAGE_PAGES) Icons.Rounded.Image else Icons.Rounded.TextFields,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            ) {
                                Text(mode.labelAr, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Paper Themes (4 authentic swatches)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("لون ورق المصحف", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Sapphire800)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MushafPaperTheme.entries.forEach { t ->
                            val sel = paperTheme == t
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onThemeChange(t) }
                                    .padding(vertical = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(t.paperColor)
                                        .border(
                                            width = if (sel) 2.5.dp else 1.dp,
                                            color = if (sel) Amber600 else t.frameOuterColor.copy(alpha = 0.55f),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (sel) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, tint = if (t.isDark) Amber500 else Sapphire900, modifier = Modifier.size(20.dp))
                                    } else {
                                        Text("ق", fontFamily = AmiriQuranFontFamily, color = t.inkColor, fontSize = 18.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = t.labelAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (sel) Teal600 else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Font Picker & Size (applies to interactive Uthmani text mode)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("الخط القرآني والحجم (للوضع التفاعلي)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Sapphire800)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        MushafFontOption.entries.forEach { opt ->
                            val sel = fontOption == opt
                            Surface(
                                onClick = { onFontChange(opt) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (sel) Sapphire900 else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, if (sel) Amber500 else Color.Transparent),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "بِسْمِ اللَّهِ",
                                        fontFamily = opt.toFontFamily(),
                                        fontSize = 20.sp,
                                        color = if (sel) Amber500 else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = opt.labelAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (sel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = { onFontSizeChange((fontSizeSp - 2).coerceIn(18, 40)) }) {
                            Icon(Icons.Rounded.TextDecrease, contentDescription = "تصغير الخط", tint = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = fontSizeSp.toFloat(),
                            onValueChange = { onFontSizeChange(it.toInt().coerceIn(18, 40)) },
                            valueRange = 18f..40f,
                            colors = SliderDefaults.colors(thumbColor = Amber600, activeTrackColor = Teal600),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onFontSizeChange((fontSizeSp + 2).coerceIn(18, 40)) }) {
                            Icon(Icons.Rounded.TextIncrease, contentDescription = "تكبير الخط", tint = MaterialTheme.colorScheme.primary)
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = QuranRepository.toArabicDigits(fontSizeSp),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Toggles: Tajweed Colors & Keep Screen On
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("تلوين أحكام التجويد (النص التفاعلي)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("غنّة • قلقلة • مدّ • تنوين", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = tajweedColors,
                            onCheckedChange = onTajweedColorsChange,
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Teal600)
                        )
                    }
                    if (tajweedColors) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            TajweedLegendDot(Color(0xFF0D7A57), "غنّة")
                            TajweedLegendDot(Color(0xFF1565C0), "قلقلة")
                            TajweedLegendDot(Color(0xFFB71C1C), "مدّ")
                            TajweedLegendDot(Color(0xFFB26A00), "تنوين")
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.LightMode, contentDescription = null, tint = Amber600)
                            Column {
                                Text("إبقاء الشاشة مضاءة أثناء القراءة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("يمنع انطفاء الشاشة أثناء الورد اليومي", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = keepScreenOn,
                            onCheckedChange = onKeepScreenOnChange,
                            colors = SwitchDefaults.colors(checkedThumbColor = Amber500, checkedTrackColor = Sapphire800)
                        )
                    }
                }
            }

            // Khatmah Daily Goal Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Sapphire900,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("تقدّم ختمتي الحالية", style = MaterialTheme.typography.titleSmall, color = Amber500, fontWeight = FontWeight.Bold)
                            Text("${QuranRepository.toArabicDigits(khatmah.percentInt)}٪", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                            progress = { khatmah.progressFraction },
                            color = Amber500,
                            trackColor = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50))
                        )
                        Text(
                            text = "صفحة ${QuranRepository.toArabicDigits(khatmah.currentPage)} من ٦٠٤ • اليوم: ${QuranRepository.toArabicDigits(khatmah.pagesReadToday)} / ${QuranRepository.toArabicDigits(khatmah.dailyGoalPages)} ص",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(10 to "١٠ ص", 20 to "جزء (٢٠)", 40 to "جزأين").forEach { (goal, lbl) ->
                                FilterChip(
                                    selected = khatmah.dailyGoalPages == goal,
                                    onClick = { onDailyGoalChange(goal) },
                                    label = { Text(lbl, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = Color.White.copy(alpha = 0.1f),
                                        labelColor = Color.White,
                                        selectedContainerColor = Amber500,
                                        selectedLabelColor = Sapphire900
                                    )
                                )
                            }
                        }
                        if (khatmah.currentPage > 1) {
                            OutlinedButton(
                                onClick = onResetKhatmah,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("بدء ختمة جديدة من الصفحة ١")
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun TajweedLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MushafQuickJumpSheet(
    currentPage: Int,
    surahs: List<QuranSurahSummary>,
    bookmarks: List<ColoredBookmark>,
    onJumpToPage: (Int) -> Unit,
    onDeleteBookmark: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) } // 0=Pages/Juz, 1=Bookmarks, 2=Surahs
    val juzStartPages = remember {
        listOf(
            1, 22, 42, 62, 82, 102, 121, 142, 162, 182,
            201, 222, 242, 262, 282, 302, 322, 342, 362, 382,
            402, 422, 442, 462, 482, 502, 522, 542, 562, 582
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("الفهرس والانتقال السريع", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Sapphire900)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("الأجزاء (٣٠)", "الفواصل (${bookmarks.size})", "السور").forEachIndexed { i, title ->
                    SegmentedButton(
                        selected = tab == i,
                        onClick = { tab = i },
                        shape = SegmentedButtonDefaults.itemShape(i, 3)
                    ) {
                        Text(title, maxLines = 1, fontSize = 12.sp)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (tab) {
                    0 -> {
                        items(QuranReferenceData.juzIndex, key = { it.number }) { juz ->
                            val startPage = juzStartPages.getOrElse(juz.number - 1) { 1 }
                            Surface(
                                onClick = {
                                    onJumpToPage(startPage)
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (currentPage in startPage..(startPage + 20)) Amber500.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(juz.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("${juz.startSurahNameAr} • ${juz.firstWordsAr}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text("ص ${QuranRepository.toArabicDigits(startPage)}", style = MaterialTheme.typography.labelLarge, color = Teal600, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    1 -> {
                        if (bookmarks.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "لا توجد فواصل ملوّنة محفوظة بعد.\nاضغط زر «فاصلة» أثناء القراءة لحفظ مكان القراءة أو الحفظ أو المراجعة.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(18.dp)
                                    )
                                }
                            }
                        } else {
                            items(bookmarks, key = { it.colorId }) { bm ->
                                Surface(
                                    onClick = {
                                        onJumpToPage(bm.pageNumber)
                                        onDismiss()
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = bm.ribbon.color.copy(alpha = 0.08f),
                                    border = BorderStroke(1.dp, bm.ribbon.color.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = bm.ribbon.color, modifier = Modifier.size(26.dp))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(bm.ribbon.labelAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bm.ribbon.color)
                                            Text("${bm.surahNameAr.ifBlank { "صفحة ${bm.pageNumber}" }} • صفحة ${QuranRepository.toArabicDigits(bm.pageNumber)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        IconButton(onClick = { onDeleteBookmark(bm.colorId) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "حذف الفاصلة", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        val surahStartPages = QuranReferenceData.surahStartPages
                        items(surahs, key = { it.number }) { s ->
                            val startPage = surahStartPages.getOrElse(s.number - 1) { 1 }
                            Surface(
                                onClick = {
                                    onJumpToPage(startPage)
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                        Text(QuranRepository.toArabicDigits(s.number), style = MaterialTheme.typography.titleSmall, color = Amber600, fontWeight = FontWeight.Bold)
                                        Column {
                                            Text(s.nameAr, fontFamily = AmiriQuranFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                            Text("${s.revelationLabelAr} • ${QuranRepository.toArabicDigits(s.numberOfAyahs)} آية", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Text("ص ${QuranRepository.toArabicDigits(startPage)}", style = MaterialTheme.typography.labelLarge, color = SuccessGreen, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Sapphire900, contentColor = Amber500),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("إغلاق", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MushafPageTafsirSheet(
    pageNumber: Int,
    tafsirEdition: QuranTafsirEdition,
    onEditionChange: (QuranTafsirEdition) -> Unit,
    onAskAiAboutAyah: (surahName: String, ayahNumber: Int, ayahText: String) -> Unit,
    onFeedback: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var pageContent by remember(pageNumber) { mutableStateOf<QuranPageContent?>(null) }
    var isLoading by remember(pageNumber) { mutableStateOf(true) }
    var errorMsg by remember(pageNumber) { mutableStateOf<String?>(null) }
    var tafsirFontSize by remember { mutableIntStateOf(16) }
    val tafsirMap = remember(pageNumber) { mutableStateMapOf<String, String>() }
    val failedSet = remember(pageNumber) { mutableStateMapOf<String, Boolean>() }

    LaunchedEffect(pageNumber) {
        isLoading = true
        errorMsg = null
        QuranRepository.fetchMushafPage(context, pageNumber)
            .onSuccess {
                pageContent = it
                isLoading = false
            }
            .onFailure {
                errorMsg = "تعذّر تحميل آيات هذه الصفحة للتفسير. تحقق من اتصال الإنترنت."
                isLoading = false
            }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text(
                            text = "تفسير صفحة ${QuranRepository.toArabicDigits(pageNumber)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        pageContent?.primarySurahNameAr?.takeIf { it.isNotBlank() }?.let { surahName ->
                            Text(
                                text = "$surahName • الجزء ${QuranRepository.toArabicDigits(pageContent?.juz ?: 1)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { tafsirFontSize = (tafsirFontSize - 2).coerceAtLeast(13) },
                        modifier = Modifier.testTag("page_tafsir_zoom_out")
                    ) {
                        Icon(Icons.Rounded.TextDecrease, contentDescription = "تصغير خط التفسير", tint = MaterialTheme.colorScheme.primary)
                    }
                    Text(
                        text = QuranRepository.toArabicDigits(tafsirFontSize),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(
                        onClick = { tafsirFontSize = (tafsirFontSize + 2).coerceAtMost(26) },
                        modifier = Modifier.testTag("page_tafsir_zoom_in")
                    ) {
                        Icon(Icons.Rounded.TextIncrease, contentDescription = "تكبير خط التفسير", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                QuranTafsirEdition.entries.forEach { ed ->
                    val selected = tafsirEdition == ed
                    FilterChip(
                        selected = selected,
                        onClick = { onEditionChange(ed) },
                        label = { Text(ed.labelAr, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Text("جاري تحميل تفسير الصفحة...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                errorMsg != null -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMsg.orEmpty(),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                else -> {
                    val ayahs = pageContent?.ayahs.orEmpty()
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 460.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(ayahs, key = { it.globalNumber }) { ayah ->
                            val cacheKey = "${tafsirEdition.filePrefix}_${ayah.globalNumber}"
                            val tafsirText = tafsirMap[cacheKey]
                            val loadFailed = failedSet[cacheKey] == true

                            LaunchedEffect(cacheKey) {
                                if (tafsirText == null) {
                                    val fetched = QuranRepository.fetchSingleAyahTafsir(
                                        context = context,
                                        globalAyahNumber = ayah.globalNumber,
                                        edition = tafsirEdition
                                    )
                                    if (fetched.isNotBlank()) {
                                        tafsirMap[cacheKey] = fetched
                                        failedSet.remove(cacheKey)
                                    } else {
                                        failedSet[cacheKey] = true
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = "${ayah.surahNameAr} • آية ${QuranRepository.toArabicDigits(ayah.numberInSurah)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = {
                                                    val copied = buildString {
                                                        appendLine("﴿ ${ayah.textUthmani} ﴾ [${ayah.surahNameAr}: ${ayah.numberInSurah}]")
                                                        if (!tafsirText.isNullOrBlank()) {
                                                            appendLine("${tafsirEdition.labelAr}: $tafsirText")
                                                        }
                                                    }
                                                    clipboard.setText(AnnotatedString(copied))
                                                    onFeedback("تم نسخ الآية والتفسير.")
                                                }
                                            ) {
                                                Icon(
                                                    Icons.Rounded.ContentCopy,
                                                    contentDescription = "نسخ الآية والتفسير",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    val shared = buildString {
                                                        appendLine("﴿ ${ayah.textUthmani} ﴾")
                                                        appendLine("[${ayah.surahNameAr} : ${ayah.numberInSurah}]")
                                                        if (!tafsirText.isNullOrBlank()) {
                                                            appendLine()
                                                            appendLine("${tafsirEdition.labelAr}: $tafsirText")
                                                        }
                                                        append("\n— تطبيق نور القرآن")
                                                    }
                                                    runCatching {
                                                        context.startActivity(
                                                            Intent.createChooser(
                                                                Intent(Intent.ACTION_SEND).apply {
                                                                    type = "text/plain"
                                                                    putExtra(Intent.EXTRA_TEXT, shared)
                                                                },
                                                                "مشاركة التفسير"
                                                            )
                                                        )
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Share,
                                                    contentDescription = "مشاركة التفسير",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = "﴿ ${ayah.textUthmani} ﴾",
                                        fontFamily = AmiriQuranFontFamily,
                                        fontSize = (tafsirFontSize + 5).sp,
                                        lineHeight = ((tafsirFontSize + 5) * 1.95).sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                                    Text(
                                        text = when {
                                            !tafsirText.isNullOrBlank() -> tafsirText
                                            loadFailed -> "تعذّر تحميل التفسير لهذه الآية حالياً."
                                            else -> "جاري جلب التفسير..."
                                        },
                                        fontSize = tafsirFontSize.sp,
                                        lineHeight = (tafsirFontSize * 1.65).sp,
                                        color = if (!tafsirText.isNullOrBlank()) {
                                            MaterialTheme.colorScheme.onSurface
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )

                                    Surface(
                                        onClick = {
                                            onDismiss()
                                            onAskAiAboutAyah(ayah.surahNameAr, ayah.numberInSurah, ayah.textUthmani)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                        modifier = Modifier.heightIn(min = 42.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "تدبّر أعمق بالمساعد الذكي",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("إغلاق", fontWeight = FontWeight.Bold)
            }
        }
    }
}
