package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuranAyah
import com.example.data.QuranBookmark
import com.example.data.QuranPageAyah
import com.example.data.QuranPageContent
import com.example.data.QuranRepository
import com.example.data.QuranSurahSummary
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.Teal600
import kotlinx.coroutines.launch

private val MushafPaper = Color(0xFFFBF5E6)
private val MushafInk = Color(0xFF1A241E)
private val MushafBorderGold = Color(0xFFB5892E)
private val MushafBorderEmerald = Color(0xFF0D4A3A)
private val MushafHeaderTint = Color(0xFFEFE6CE)
private val MushafHighlightBg = Color(0xFFE7D39B)

/**
 * Authentic lightweight Madani Mushaf continuous flowing text view grouped by printed page.
 * Renders an entire Surah as clean parchment pages with inline golden ayah numbers (no heavy cards).
 */
@Composable
fun MadaniSurahContinuousView(
    summary: QuranSurahSummary,
    ayahs: List<QuranAyah>,
    fontSizeSp: Int,
    bookmark: QuranBookmark?,
    playingGlobalAyah: Int,
    isPlaying: Boolean,
    onAyahClick: (QuranAyah) -> Unit,
    modifier: Modifier = Modifier
) {
    val groupedPages = remember(ayahs) {
        ayahs.groupBy { it.page }.toSortedMap().entries.toList()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 820.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(groupedPages, key = { it.key }) { (pageNumber, pageAyahs) ->
            val juz = pageAyahs.firstOrNull()?.juz ?: 1
            val isFirstPageOfSurah = pageAyahs.firstOrNull()?.numberInSurah == 1

            MushafParchmentFrame(
                headerRight = summary.nameAr,
                headerLeft = "الجزء ${QuranRepository.toArabicDigits(juz)}",
                footerPageNumber = pageNumber
            ) {
                if (isFirstPageOfSurah) {
                    MushafSurahTitleBand(
                        title = summary.nameAr,
                        subtitle = "${summary.revelationLabelAr} • ${QuranRepository.toArabicDigits(summary.numberOfAyahs)} آية"
                    )
                    if (summary.number != 1 && summary.number != 9) {
                        Text(
                            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                            fontFamily = AmiriFontFamily,
                            fontSize = (fontSizeSp + 2).sp,
                            lineHeight = ((fontSizeSp + 2) * 1.9).sp,
                            fontWeight = FontWeight.Bold,
                            color = MushafBorderEmerald,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, bottom = 10.dp)
                        )
                    }
                }

                val annotated = remember(pageAyahs, bookmark, playingGlobalAyah, isPlaying, fontSizeSp) {
                    buildAnnotatedString {
                        pageAyahs.forEach { ayah ->
                            val isBookmarked = bookmark?.surahNumber == summary.number &&
                                bookmark.ayahNumber == ayah.numberInSurah
                            val isActiveAudio = isPlaying && playingGlobalAyah == ayah.globalNumber
                            val start = length
                            withStyle(
                                SpanStyle(
                                    color = MushafInk,
                                    background = when {
                                        isActiveAudio -> Color(0xFFBFE3D5)
                                        isBookmarked -> MushafHighlightBg
                                        else -> Color.Transparent
                                    }
                                )
                            ) {
                                append(ayah.textUthmani)
                                append(" ")
                            }
                            withStyle(
                                SpanStyle(
                                    color = if (isActiveAudio) MushafBorderEmerald else MushafBorderGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (fontSizeSp - 2).sp
                                )
                            ) {
                                append("﴿${QuranRepository.toArabicDigits(ayah.numberInSurah)}﴾")
                            }
                            append(" ")
                            addStringAnnotation(
                                tag = "AYAH",
                                annotation = ayah.globalNumber.toString(),
                                start = start,
                                end = length
                            )
                        }
                    }
                }

                var layoutResult by remember(pageNumber) { mutableStateOf<TextLayoutResult?>(null) }
                Text(
                    text = annotated,
                    fontFamily = AmiriFontFamily,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 2.05).sp,
                    textAlign = TextAlign.Justify,
                    onTextLayout = { layoutResult = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(pageAyahs) {
                            detectTapGestures { pos ->
                                val lr = layoutResult ?: return@detectTapGestures
                                val offset = lr.getOffsetForPosition(pos)
                                val hit = annotated
                                    .getStringAnnotations(tag = "AYAH", start = offset, end = offset)
                                    .firstOrNull()
                                    ?.item
                                    ?.toIntOrNull()
                                val found = pageAyahs.firstOrNull { it.globalNumber == hit }
                                    ?: pageAyahs.firstOrNull()
                                if (found != null) onAyahClick(found)
                            }
                        }
                )
            }
        }
    }
}

/**
 * Full 604-page Authentic Madani Mushaf Pager (Swipe right-to-left like a printed Quran).
 * Pages are cached permanently on disk after first view and neighbor pages prefetch silently.
 */
@Composable
fun MadaniFullPagesBrowser(
    initialPage: Int,
    fontSizeSp: Int,
    bookmark: QuranBookmark?,
    onPageChanged: (Int) -> Unit,
    onAyahTap: (QuranPageAyah) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val safeInitial = (initialPage.coerceIn(1, 604)) - 1
    val pagerState = rememberPagerState(initialPage = safeInitial, pageCount = { 604 })
    var showJumpSlider by remember { mutableStateOf(false) }
    var sliderPage by remember { mutableIntStateOf(initialPage.coerceIn(1, 604)) }

    LaunchedEffect(pagerState.currentPage) {
        val currentPageNum = pagerState.currentPage + 1
        sliderPage = currentPageNum
        QuranRepository.saveLastMushafPage(context, currentPageNum)
        onPageChanged(currentPageNum)
        // Silent prefetch of next and previous pages for instant flipping
        if (currentPageNum < 604) launch { QuranRepository.fetchMushafPage(context, currentPageNum + 1) }
        if (currentPageNum > 1) launch { QuranRepository.fetchMushafPage(context, currentPageNum - 1) }
    }

    Column(modifier = modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { pageIdx ->
            val pageNumber = pageIdx + 1
            var pageContent by remember(pageNumber) { mutableStateOf<QuranPageContent?>(null) }
            var pageError by remember(pageNumber) { mutableStateOf<String?>(null) }
            var retryTick by remember(pageNumber) { mutableIntStateOf(0) }

            LaunchedEffect(pageNumber, retryTick) {
                pageError = null
                QuranRepository.fetchMushafPage(context, pageNumber)
                    .onSuccess { pageContent = it }
                    .onFailure { pageError = "تعذّر تحميل صفحة $pageNumber. تحقق من الإنترنت." }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                val content = pageContent
                when {
                    content != null -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 820.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            MushafParchmentFrame(
                                headerRight = content.primarySurahNameAr.ifBlank { "المصحف المدني" },
                                headerLeft = "الجزء ${QuranRepository.toArabicDigits(content.juz)}",
                                footerPageNumber = pageNumber
                            ) {
                                // Group consecutive ayahs by surah so each surah starting on this page gets its header + Bismillah
                                val chunks = remember(content.ayahs) {
                                    val result = mutableListOf<Pair<Pair<Int, String>, List<QuranPageAyah>>>()
                                    content.ayahs.forEach { ayah ->
                                        val last = result.lastOrNull()
                                        if (last != null && last.first.first == ayah.surahNumber) {
                                            result[result.lastIndex] = last.first to (last.second + ayah)
                                        } else {
                                            result.add((ayah.surahNumber to ayah.surahNameAr) to listOf(ayah))
                                        }
                                    }
                                    result
                                }

                                chunks.forEach { (surahMeta, chunkAyahs) ->
                                    val (sNum, sName) = surahMeta
                                    val startsHere = chunkAyahs.firstOrNull()?.numberInSurah == 1
                                    if (startsHere) {
                                        MushafSurahTitleBand(title = sName, subtitle = "")
                                        if (sNum != 1 && sNum != 9) {
                                            Text(
                                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                                fontFamily = AmiriFontFamily,
                                                fontSize = (fontSizeSp + 1).sp,
                                                lineHeight = ((fontSizeSp + 1) * 1.85).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MushafBorderEmerald,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 6.dp)
                                            )
                                        }
                                    }

                                    val annotated = remember(chunkAyahs, bookmark, fontSizeSp) {
                                        buildAnnotatedString {
                                            chunkAyahs.forEach { ayah ->
                                                val isBookmarked = bookmark?.surahNumber == ayah.surahNumber &&
                                                    bookmark.ayahNumber == ayah.numberInSurah
                                                val start = length
                                                withStyle(
                                                    SpanStyle(
                                                        color = MushafInk,
                                                        background = if (isBookmarked) MushafHighlightBg else Color.Transparent
                                                    )
                                                ) {
                                                    append(ayah.textUthmani)
                                                    append(" ")
                                                }
                                                withStyle(
                                                    SpanStyle(
                                                        color = MushafBorderGold,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = (fontSizeSp - 2).sp
                                                    )
                                                ) {
                                                    append("﴿${QuranRepository.toArabicDigits(ayah.numberInSurah)}﴾")
                                                }
                                                append(" ")
                                                addStringAnnotation(
                                                    tag = "PAGE_AYAH",
                                                    annotation = ayah.globalNumber.toString(),
                                                    start = start,
                                                    end = length
                                                )
                                            }
                                        }
                                    }

                                    var layoutRes by remember(pageNumber, sNum) { mutableStateOf<TextLayoutResult?>(null) }
                                    Text(
                                        text = annotated,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = fontSizeSp.sp,
                                        lineHeight = (fontSizeSp * 2.02).sp,
                                        textAlign = TextAlign.Justify,
                                        onTextLayout = { layoutRes = it },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .pointerInput(chunkAyahs) {
                                                detectTapGestures { pos ->
                                                    val lr = layoutRes ?: return@detectTapGestures
                                                    val off = lr.getOffsetForPosition(pos)
                                                    val hit = annotated
                                                        .getStringAnnotations(tag = "PAGE_AYAH", start = off, end = off)
                                                        .firstOrNull()
                                                        ?.item
                                                        ?.toIntOrNull()
                                                    val found = chunkAyahs.firstOrNull { it.globalNumber == hit }
                                                        ?: chunkAyahs.firstOrNull()
                                                    if (found != null) onAyahTap(found)
                                                }
                                            }
                                    )
                                }
                            }
                        }
                    }

                    pageError != null -> {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(pageError.orEmpty(), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.error)
                            Button(
                                onClick = { retryTick++ },
                                colors = ButtonDefaults.buttonColors(containerColor = Teal600)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("إعادة المحاولة")
                            }
                        }
                    }

                    else -> {
                        Column(
                            modifier = Modifier.padding(top = 80.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(color = Teal600)
                            Text("جاري فتح صفحة ${QuranRepository.toArabicDigits(pageNumber)}...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        // Compact Bottom Page Scrubber Bar
        Surface(
            color = Sapphire900,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "صفحة ${QuranRepository.toArabicDigits(pagerState.currentPage + 1)} من ${QuranRepository.toArabicDigits(604)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Amber500,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        onClick = { showJumpSlider = !showJumpSlider },
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = if (showJumpSlider) "إخفاء الشريط" else "انتقال سريع لصفحة",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                if (showJumpSlider) {
                    Slider(
                        value = sliderPage.toFloat(),
                        onValueChange = { sliderPage = it.toInt().coerceIn(1, 604) },
                        onValueChangeFinished = {
                            scope.launch { pagerState.scrollToPage(sliderPage - 1) }
                        },
                        valueRange = 1f..604f,
                        colors = SliderDefaults.colors(
                            thumbColor = Amber500,
                            activeTrackColor = Amber500,
                            inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun MushafParchmentFrame(
    headerRight: String,
    headerLeft: String,
    footerPageNumber: Int,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MushafPaper,
        border = BorderStroke(2.dp, MushafBorderEmerald),
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            shape = RoundedCornerShape(11.dp),
            color = MushafPaper,
            border = BorderStroke(1.dp, MushafBorderGold.copy(alpha = 0.78f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Classic Madani Top Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = headerRight,
                        fontFamily = AmiriFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MushafBorderEmerald
                    )
                    Text(
                        text = headerLeft,
                        fontFamily = AmiriFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MushafBorderGold
                    )
                }
                HorizontalDivider(color = MushafBorderGold.copy(alpha = 0.45f), thickness = 1.dp)

                content()

                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = MushafBorderGold.copy(alpha = 0.4f), thickness = 1.dp)
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MushafHeaderTint,
                        border = BorderStroke(1.dp, MushafBorderGold.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = QuranRepository.toArabicDigits(footerPageNumber),
                            fontFamily = AmiriFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MushafBorderEmerald,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MushafSurahTitleBand(
    title: String,
    subtitle: String
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MushafHeaderTint,
        border = BorderStroke(1.2.dp, MushafBorderGold),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "۞",
                fontSize = 16.sp,
                color = MushafBorderGold
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    fontFamily = AmiriFontFamily,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = Sapphire900
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Sapphire800.copy(alpha = 0.85f)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "۞",
                fontSize = 16.sp,
                color = MushafBorderGold
            )
        }
    }
}
