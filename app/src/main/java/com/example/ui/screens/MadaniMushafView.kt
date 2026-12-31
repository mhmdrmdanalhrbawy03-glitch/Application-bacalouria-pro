package com.example.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.data.BookmarkRibbonColor
import com.example.data.ColoredBookmark
import com.example.data.MushafFontOption
import com.example.data.MushafPaperTheme
import com.example.data.MushafPreferences
import com.example.data.MushafRenderMode
import com.example.data.QuranAyah
import com.example.data.QuranBookmark
import com.example.data.QuranPageAyah
import com.example.data.QuranPageContent
import com.example.data.QuranRepository
import com.example.data.QuranSurahSummary
import com.example.data.QuranTafsirEdition
import com.example.ui.theme.Amber500
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.Teal600
import kotlinx.coroutines.launch

/**
 * Authentic continuous Madani Mushaf Surah view featuring ornate golden borders,
 * corner rosettes, Amiri Quran / Scheherazade calligraphy, paper themes, and Tajweed highlights.
 */
@Composable
fun MadaniSurahContinuousView(
    summary: QuranSurahSummary,
    ayahs: List<QuranAyah>,
    fontSizeSp: Int,
    bookmark: QuranBookmark?,
    playingGlobalAyah: Int,
    isPlaying: Boolean,
    paperTheme: MushafPaperTheme = MushafPaperTheme.MADANI_CREAM,
    fontOption: MushafFontOption = MushafFontOption.AMIRI_QURAN,
    tajweedColors: Boolean = true,
    onAyahClick: (QuranAyah) -> Unit,
    modifier: Modifier = Modifier
) {
    val fontFamily = fontOption.toFontFamily()
    val groupedPages = remember(ayahs) {
        ayahs.groupBy { it.page }.toSortedMap().entries.toList()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(paperTheme.paperColor.copy(alpha = if (paperTheme.isDark) 1f else 0.92f))
            .widthIn(max = 820.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(groupedPages, key = { it.key }) { (pageNumber, pageAyahs) ->
            val juz = pageAyahs.firstOrNull()?.juz ?: 1
            val isFirstPageOfSurah = pageAyahs.firstOrNull()?.numberInSurah == 1

            MushafOrnateFrame(
                theme = paperTheme,
                headerRight = summary.nameAr,
                headerLeft = "الجزء ${QuranRepository.toArabicDigits(juz)}",
                footerPageNumber = pageNumber,
                ribbonColor = bookmark?.takeIf {
                    it.surahNumber == summary.number && pageAyahs.any { a -> a.numberInSurah == it.ayahNumber }
                }?.let { BookmarkRibbonColor.RED.color }
            ) {
                if (isFirstPageOfSurah) {
                    MushafOrnateSurahBanner(
                        title = summary.nameAr,
                        subtitle = "${summary.revelationLabelAr} • ${QuranRepository.toArabicDigits(summary.numberOfAyahs)} آية",
                        theme = paperTheme,
                        fontFamily = fontFamily
                    )
                    if (summary.number != 1 && summary.number != 9) {
                        Text(
                            text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                            fontFamily = fontFamily,
                            fontSize = (fontSizeSp + 3).sp,
                            lineHeight = ((fontSizeSp + 3) * 1.9).sp,
                            color = paperTheme.frameOuterColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, bottom = 10.dp)
                        )
                    }
                }

                val annotated = remember(pageAyahs, bookmark, playingGlobalAyah, isPlaying, fontSizeSp, paperTheme, tajweedColors) {
                    buildAnnotatedString {
                        pageAyahs.forEach { ayah ->
                            val isBookmarked = bookmark?.surahNumber == summary.number &&
                                bookmark.ayahNumber == ayah.numberInSurah
                            val isActiveAudio = isPlaying && playingGlobalAyah == ayah.globalNumber
                            val start = length
                            val bg = when {
                                isActiveAudio -> if (paperTheme.isDark) Color(0xFF2A3E66) else Color(0xFFDCE6F7)
                                isBookmarked -> paperTheme.highlightColor
                                else -> Color.Transparent
                            }
                            appendQuranTextWithOptionalTajweed(
                                text = ayah.textUthmani,
                                theme = paperTheme,
                                tajweedEnabled = tajweedColors,
                                background = bg
                            )
                            append(" ")
                            withStyle(
                                SpanStyle(
                                    color = if (isActiveAudio) paperTheme.frameOuterColor else paperTheme.frameGoldColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (fontSizeSp - 2).sp
                                )
                            ) {
                                append("﴿${QuranRepository.toArabicDigits(ayah.numberInSurah)}﴾")
                            }
                            append(" ")
                            addStringAnnotation("AYAH", ayah.globalNumber.toString(), start, length)
                        }
                    }
                }

                var layoutResult by remember(pageNumber) { mutableStateOf<TextLayoutResult?>(null) }
                Text(
                    text = annotated,
                    fontFamily = fontFamily,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 2.1).sp,
                    textAlign = TextAlign.Justify,
                    onTextLayout = { layoutResult = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(pageAyahs) {
                            detectTapGestures { pos ->
                                val lr = layoutResult ?: return@detectTapGestures
                                val offset = lr.getOffsetForPosition(pos)
                                val hit = annotated.getStringAnnotations("AYAH", offset, offset)
                                    .firstOrNull()?.item?.toIntOrNull()
                                val found = pageAyahs.firstOrNull { it.globalNumber == hit } ?: pageAyahs.firstOrNull()
                                if (found != null) onAyahClick(found)
                            }
                        }
                )
            }
        }
    }
}

/**
 * Full 604-page Authentic Madani Mushaf Reader (like Ayah / Golden Quran / King Fahd Complex).
 * Supports both OFFICIAL PRINTED PNG PAGES (with pinch-to-zoom, disk cache, night invert filter)
 * AND interactive Uthmani text (with Tajweed colors, Amiri Quran / Scheherazade fonts, tap-for-tafsir).
 */
@Composable
fun MadaniFullPagesBrowser(
    initialPage: Int,
    fontSizeSp: Int,
    bookmark: QuranBookmark?,
    surahs: List<QuranSurahSummary>,
    onBack: () -> Unit,
    onPageChanged: (Int) -> Unit,
    onAyahTap: (QuranPageAyah) -> Unit,
    onFeedback: (String) -> Unit,
    onFontSizeChanged: (Int) -> Unit,
    onAskAiAboutAyah: (surahName: String, ayahNumber: Int, ayahText: String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val safeInitial = (initialPage.coerceIn(1, 604)) - 1
    val pagerState = rememberPagerState(initialPage = safeInitial, pageCount = { 604 })

    var paperTheme by remember { mutableStateOf(MushafPreferences.getPaperTheme(context)) }
    var fontOption by remember { mutableStateOf(MushafPreferences.getFontOption(context)) }
    var renderMode by remember { mutableStateOf(MushafPreferences.getRenderMode(context)) }
    var tajweedColors by remember { mutableStateOf(MushafPreferences.isTajweedColorsEnabled(context)) }
    var keepScreenOn by remember { mutableStateOf(MushafPreferences.isKeepScreenOn(context)) }
    var coloredBookmarks by remember { mutableStateOf(MushafPreferences.getColoredBookmarks(context)) }
    var khatmah by remember { mutableStateOf(MushafPreferences.getKhatmah(context)) }
    var tafsirEdition by remember { mutableStateOf(QuranRepository.getTafsirEdition(context)) }

    var chromeVisible by remember { mutableStateOf(true) }
    var showJumpSlider by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showQuickJumpSheet by remember { mutableStateOf(false) }
    var showPageTafsirSheet by remember { mutableStateOf(false) }
    var sliderPage by remember { mutableIntStateOf(initialPage.coerceIn(1, 604)) }
    var imageZoom by remember { mutableFloatStateOf(1f) }

    // Keep screen awake while reading the Mushaf
    DisposableEffect(context, keepScreenOn) {
        val window = (context as? Activity)?.window
        if (keepScreenOn) window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    LaunchedEffect(pagerState.currentPage) {
        val currentPageNum = pagerState.currentPage + 1
        sliderPage = currentPageNum
        imageZoom = 1f
        QuranRepository.saveLastMushafPage(context, currentPageNum)
        khatmah = MushafPreferences.recordKhatmahPageRead(context, currentPageNum)
        onPageChanged(currentPageNum)
        // Prefetch adjacent pages silently for instant flipping
        if (renderMode == MushafRenderMode.INTERACTIVE_TEXT) {
            if (currentPageNum < 604) launch { QuranRepository.fetchMushafPage(context, currentPageNum + 1) }
            if (currentPageNum > 1) launch { QuranRepository.fetchMushafPage(context, currentPageNum - 1) }
        }
    }

    val currentPageNum = pagerState.currentPage + 1
    val currentBookmark = coloredBookmarks.firstOrNull { it.pageNumber == currentPageNum }
    val estimatedJuz = (((currentPageNum - 1) / 20) + 1).coerceIn(1, 30)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(paperTheme.paperColor)
    ) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            userScrollEnabled = !(renderMode == MushafRenderMode.IMAGE_PAGES && imageZoom > 1.02f),
            modifier = Modifier.fillMaxSize()
        ) { pageIdx ->
            val pageNumber = pageIdx + 1
            val pageRibbon = coloredBookmarks.firstOrNull { it.pageNumber == pageNumber }?.ribbon?.color
                ?: bookmark?.takeIf { false }?.let { BookmarkRibbonColor.RED.color }

            if (renderMode == MushafRenderMode.IMAGE_PAGES) {
                PrintedMadaniPageView(
                    pageNumber = pageNumber,
                    theme = paperTheme,
                    ribbonColor = pageRibbon,
                    zoomScale = if (pageIdx == pagerState.currentPage) imageZoom else 1f,
                    onZoomScaleChange = { next ->
                        if (pageIdx == pagerState.currentPage) {
                            imageZoom = next.coerceIn(1f, 3.0f)
                        }
                    },
                    onSingleTap = { chromeVisible = !chromeVisible },
                    onSwitchToTextMode = {
                        renderMode = MushafRenderMode.INTERACTIVE_TEXT
                        MushafPreferences.saveRenderMode(context, MushafRenderMode.INTERACTIVE_TEXT)
                    }
                )
            } else {
                InteractiveMadaniPageView(
                    pageNumber = pageNumber,
                    fontSizeSp = fontSizeSp,
                    fontFamily = fontOption.toFontFamily(),
                    theme = paperTheme,
                    tajweedColors = tajweedColors,
                    bookmark = bookmark,
                    ribbonColor = pageRibbon,
                    onSingleTap = { chromeVisible = !chromeVisible },
                    onAyahTap = onAyahTap
                )
            }
        }

        // Top Floating Chrome Bar (auto-hides on single tap for real-book immersion)
        AnimatedVisibility(
            visible = chromeVisible,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Surface(
                color = Sapphire900.copy(alpha = 0.94f),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "العودة", tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "المصحف المدني • ص ${QuranRepository.toArabicDigits(currentPageNum)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Amber500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "الجزء ${QuranRepository.toArabicDigits(estimatedJuz)} • ${renderMode.labelAr} • ختمة ${QuranRepository.toArabicDigits(khatmah.percentInt)}٪",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.82f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = {
                            val next = if (renderMode == MushafRenderMode.IMAGE_PAGES) {
                                MushafRenderMode.INTERACTIVE_TEXT
                            } else {
                                MushafRenderMode.IMAGE_PAGES
                            }
                            renderMode = next
                            MushafPreferences.saveRenderMode(context, next)
                            onFeedback("تم التبديل إلى: ${next.labelAr}")
                        },
                        modifier = Modifier.testTag("mushaf_toggle_render_mode_btn")
                    ) {
                        Icon(
                            imageVector = if (renderMode == MushafRenderMode.IMAGE_PAGES) Icons.Rounded.TextFields else Icons.Rounded.Image,
                            contentDescription = "تبديل وضع العرض",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = {
                            val activeRibbon = currentBookmark?.ribbon ?: BookmarkRibbonColor.RED
                            val bm = ColoredBookmark(
                                colorId = activeRibbon.id,
                                surahNumber = 1,
                                surahNameAr = "صفحة ${QuranRepository.toArabicDigits(currentPageNum)}",
                                ayahNumber = 1,
                                pageNumber = currentPageNum
                            )
                            if (currentBookmark != null) {
                                MushafPreferences.removeColoredBookmark(context, currentBookmark.colorId)
                                onFeedback("تمت إزالة الفاصلة عن صفحة ${QuranRepository.toArabicDigits(currentPageNum)}")
                            } else {
                                MushafPreferences.saveColoredBookmark(context, bm)
                                onFeedback("تم حفظ ${activeRibbon.labelAr} عند صفحة ${QuranRepository.toArabicDigits(currentPageNum)}")
                            }
                            coloredBookmarks = MushafPreferences.getColoredBookmarks(context)
                        },
                        modifier = Modifier.testTag("mushaf_quick_bookmark_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = "حفظ فاصلة",
                            tint = currentBookmark?.ribbon?.color ?: Color.White
                        )
                    }
                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier.testTag("mushaf_settings_btn")
                    ) {
                        Icon(Icons.Rounded.Palette, contentDescription = "إعدادات المصحف", tint = Amber500)
                    }
                }
            }
        }

        // Bottom Floating Zoom, Tafsir & Quick Jump Bar
        AnimatedVisibility(
            visible = chromeVisible,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                color = Sapphire900.copy(alpha = 0.95f),
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Row 1: Direct Zoom In/Out Controls + Full Page Tafsir Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (renderMode == MushafRenderMode.IMAGE_PAGES) {
                                        imageZoom = (imageZoom - 0.25f).coerceAtLeast(1f)
                                    } else {
                                        onFontSizeChanged((fontSizeSp - 2).coerceAtLeast(18))
                                    }
                                },
                                modifier = Modifier.testTag("mushaf_zoom_out_btn")
                            ) {
                                Icon(
                                    imageVector = if (renderMode == MushafRenderMode.IMAGE_PAGES) Icons.Rounded.ZoomOut else Icons.Rounded.TextDecrease,
                                    contentDescription = "تصغير",
                                    tint = Color.White,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Surface(
                                onClick = {
                                    if (renderMode == MushafRenderMode.IMAGE_PAGES) {
                                        imageZoom = 1f
                                    } else {
                                        onFontSizeChanged(24)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.14f)
                            ) {
                                val label = if (renderMode == MushafRenderMode.IMAGE_PAGES) {
                                    "${QuranRepository.toArabicDigits((imageZoom * 100).toInt())}٪"
                                } else {
                                    QuranRepository.toArabicDigits(fontSizeSp)
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Amber500,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (renderMode == MushafRenderMode.IMAGE_PAGES) {
                                        imageZoom = (imageZoom + 0.25f).coerceAtMost(3.0f)
                                    } else {
                                        onFontSizeChanged((fontSizeSp + 2).coerceAtMost(40))
                                    }
                                },
                                modifier = Modifier.testTag("mushaf_zoom_in_btn")
                            ) {
                                Icon(
                                    imageVector = if (renderMode == MushafRenderMode.IMAGE_PAGES) Icons.Rounded.ZoomIn else Icons.Rounded.TextIncrease,
                                    contentDescription = "تكبير",
                                    tint = Amber500,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }

                        Surface(
                            onClick = { showPageTafsirSheet = true },
                            shape = RoundedCornerShape(50),
                            color = Teal600,
                            modifier = Modifier.testTag("mushaf_page_tafsir_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "تفسير الصفحة",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f), thickness = 0.75.dp)

                    // Row 2: Index, Page Counter & Slider Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            onClick = { showQuickJumpSheet = true },
                            shape = RoundedCornerShape(50),
                            color = Amber500,
                            modifier = Modifier.testTag("mushaf_index_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = Sapphire900, modifier = Modifier.size(16.dp))
                                Text("الفهرس والفواصل", style = MaterialTheme.typography.labelSmall, color = Sapphire900, fontWeight = FontWeight.Bold)
                            }
                        }

                        Text(
                            text = "${QuranRepository.toArabicDigits(currentPageNum)} / ٦٠٤",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )

                        Surface(
                            onClick = { showJumpSlider = !showJumpSlider },
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = if (showJumpSlider) "إخفاء" else "شريط الصفحات",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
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

    if (showSettingsSheet) {
        MushafSettingsSheet(
            renderMode = renderMode,
            paperTheme = paperTheme,
            fontOption = fontOption,
            fontSizeSp = fontSizeSp,
            tajweedColors = tajweedColors,
            keepScreenOn = keepScreenOn,
            khatmah = khatmah,
            onRenderModeChange = {
                renderMode = it
                MushafPreferences.saveRenderMode(context, it)
            },
            onThemeChange = {
                paperTheme = it
                MushafPreferences.savePaperTheme(context, it)
            },
            onFontChange = {
                fontOption = it
                MushafPreferences.saveFontOption(context, it)
            },
            onFontSizeChange = onFontSizeChanged,
            onTajweedColorsChange = {
                tajweedColors = it
                MushafPreferences.setTajweedColorsEnabled(context, it)
            },
            onKeepScreenOnChange = {
                keepScreenOn = it
                MushafPreferences.setKeepScreenOn(context, it)
            },
            onDailyGoalChange = { goal ->
                khatmah = MushafPreferences.saveKhatmahGoal(context, goal)
            },
            onResetKhatmah = {
                khatmah = MushafPreferences.resetKhatmah(context)
                scope.launch { pagerState.scrollToPage(0) }
                onFeedback("تم بدء ختمة جديدة من الصفحة الأولى.")
            },
            onDismiss = { showSettingsSheet = false }
        )
    }

    if (showQuickJumpSheet) {
        MushafQuickJumpSheet(
            currentPage = currentPageNum,
            surahs = surahs,
            bookmarks = coloredBookmarks,
            onJumpToPage = { page ->
                scope.launch { pagerState.scrollToPage((page - 1).coerceIn(0, 603)) }
            },
            onDeleteBookmark = { colorId ->
                MushafPreferences.removeColoredBookmark(context, colorId)
                coloredBookmarks = MushafPreferences.getColoredBookmarks(context)
            },
            onDismiss = { showQuickJumpSheet = false }
        )
    }

    if (showPageTafsirSheet) {
        MushafPageTafsirSheet(
            pageNumber = currentPageNum,
            tafsirEdition = tafsirEdition,
            onEditionChange = { ed ->
                tafsirEdition = ed
                QuranRepository.saveTafsirEdition(context, ed)
            },
            onAskAiAboutAyah = { sName, aNum, aText ->
                showPageTafsirSheet = false
                onAskAiAboutAyah(sName, aNum, aText)
            },
            onFeedback = onFeedback,
            onDismiss = { showPageTafsirSheet = false }
        )
    }
}

@Composable
private fun PrintedMadaniPageView(
    pageNumber: Int,
    theme: MushafPaperTheme,
    ribbonColor: Color?,
    zoomScale: Float,
    onZoomScaleChange: (Float) -> Unit,
    onSingleTap: () -> Unit,
    onSwitchToTextMode: () -> Unit
) {
    val context = LocalContext.current
    var useFallback by remember(pageNumber) { mutableStateOf(false) }
    var offsetX by remember(pageNumber) { mutableFloatStateOf(0f) }
    var offsetY by remember(pageNumber) { mutableFloatStateOf(0f) }

    LaunchedEffect(zoomScale) {
        if (zoomScale <= 1.02f) {
            offsetX = 0f
            offsetY = 0f
        }
    }

    val imageUrl = remember(pageNumber, useFallback) {
        if (useFallback) MushafPreferences.pageImageFallbackUrl(pageNumber)
        else MushafPreferences.pageImagePrimaryUrl(pageNumber)
    }

    // Real color matrix tint for eye-care Night / Sepia / Cream Madani printed pages
    val colorFilter = remember(theme) {
        when (theme) {
            MushafPaperTheme.NIGHT_EMERALD -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        -0.90f, 0f, 0f, 0f, 240f,
                        0f, -0.86f, 0f, 0f, 232f,
                        0f, 0f, -0.78f, 0f, 212f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            MushafPaperTheme.SEPIA_PARCHMENT -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        0.93f, 0f, 0f, 0f, 0f,
                        0f, 0.87f, 0f, 0f, 0f,
                        0f, 0f, 0.75f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            MushafPaperTheme.MADANI_CREAM -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        0.985f, 0f, 0f, 0f, 0f,
                        0f, 0.955f, 0f, 0f, 0f,
                        0f, 0f, 0.885f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            MushafPaperTheme.PURE_WHITE -> null
        }
    }

    val latestZoom by rememberUpdatedState(zoomScale)
    val latestOnZoomChange by rememberUpdatedState(onZoomScaleChange)
    val latestOnSingleTap by rememberUpdatedState(onSingleTap)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.paperColor)
            .pointerInput(pageNumber) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    var currentZoom = latestZoom
                    do {
                        val event = awaitPointerEvent()
                        val pointerCount = event.changes.count { it.pressed }
                        if (pointerCount >= 2) {
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val nextScale = (currentZoom * zoomChange).coerceIn(1f, 3.0f)
                            currentZoom = nextScale
                            latestOnZoomChange(nextScale)
                            if (nextScale > 1.02f) {
                                val maxX = (size.width * (nextScale - 1f)) / 2f
                                val maxY = (size.height * (nextScale - 1f)) / 2f
                                offsetX = (offsetX + panChange.x).coerceIn(-maxX, maxX)
                                offsetY = (offsetY + panChange.y).coerceIn(-maxY, maxY)
                            }
                            event.changes.forEach { it.consume() }
                        } else if (currentZoom > 1.02f && pointerCount == 1) {
                            val panChange = event.calculatePan()
                            val maxX = (size.width * (currentZoom - 1f)) / 2f
                            val maxY = (size.height * (currentZoom - 1f)) / 2f
                            offsetX = (offsetX + panChange.x).coerceIn(-maxX, maxX)
                            offsetY = (offsetY + panChange.y).coerceIn(-maxY, maxY)
                            if (panChange != Offset.Zero) {
                                event.changes.forEach { it.consume() }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
            .pointerInput(pageNumber) {
                detectTapGestures(
                    onTap = { latestOnSingleTap() },
                    onDoubleTap = {
                        if (latestZoom > 1.2f) {
                            latestOnZoomChange(1f)
                            offsetX = 0f
                            offsetY = 0f
                        } else {
                            latestOnZoomChange(2.0f)
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(imageUrl)
                .diskCachePolicy(CachePolicy.ENABLED)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .crossfade(true)
                .build(),
            contentDescription = "صفحة ${QuranRepository.toArabicDigits(pageNumber)} من المصحف المدني",
            colorFilter = colorFilter,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 14.dp)
                .graphicsLayer {
                    scaleX = zoomScale
                    scaleY = zoomScale
                    translationX = offsetX
                    translationY = offsetY
                }
        ) {
            when (painter.state) {
                is AsyncImagePainter.State.Loading -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(color = theme.frameGoldColor)
                        Text(
                            text = "جاري فتح صفحة ${QuranRepository.toArabicDigits(pageNumber)}...",
                            style = MaterialTheme.typography.bodySmall,
                            color = theme.inkColor.copy(alpha = 0.72f)
                        )
                    }
                }
                is AsyncImagePainter.State.Error -> {
                    if (!useFallback) {
                        LaunchedEffect(Unit) { useFallback = true }
                    } else {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "تعذّر تحميل صورة الصفحة حالياً.\nيمكنك التبديل فوراً إلى الوضع النصي العثماني.",
                                color = theme.inkColor,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(
                                onClick = onSwitchToTextMode,
                                colors = ButtonDefaults.buttonColors(containerColor = Teal600, contentColor = Color.White)
                            ) {
                                Text("عرض النص العثماني التفاعلي")
                            }
                        }
                    }
                }
                else -> SubcomposeAsyncImageContent()
            }
        }

        if (ribbonColor != null) {
            BookmarkRibbonMarker(
                color = ribbonColor,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 26.dp)
            )
        }
    }
}

@Composable
private fun InteractiveMadaniPageView(
    pageNumber: Int,
    fontSizeSp: Int,
    fontFamily: FontFamily,
    theme: MushafPaperTheme,
    tajweedColors: Boolean,
    bookmark: QuranBookmark?,
    ribbonColor: Color?,
    onSingleTap: () -> Unit,
    onAyahTap: (QuranPageAyah) -> Unit
) {
    val context = LocalContext.current
    var pageContent by remember(pageNumber) { mutableStateOf<QuranPageContent?>(null) }
    var pageError by remember(pageNumber) { mutableStateOf<String?>(null) }
    var retryTick by remember(pageNumber) { mutableIntStateOf(0) }

    LaunchedEffect(pageNumber, retryTick) {
        pageError = null
        QuranRepository.fetchMushafPage(context, pageNumber)
            .onSuccess { pageContent = it }
            .onFailure { pageError = "تعذّر تحميل صفحة ${QuranRepository.toArabicDigits(pageNumber)}. تحقق من الإنترنت." }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.paperColor)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        val content = pageContent
        when {
            content != null -> {
                val hizb = ((content.ayahs.firstOrNull()?.hizbQuarter ?: 1) - 1) / 4 + 1
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 820.dp)
                        .verticalScroll(rememberScrollState())
                        .pointerInput(pageNumber) { detectTapGestures { onSingleTap() } }
                        .padding(top = 48.dp, bottom = 58.dp)
                ) {
                    MushafOrnateFrame(
                        theme = theme,
                        headerRight = content.primarySurahNameAr.ifBlank { "المصحف المدني" },
                        headerLeft = "الجزء ${QuranRepository.toArabicDigits(content.juz)} • الحزب ${QuranRepository.toArabicDigits(hizb)}",
                        footerPageNumber = pageNumber,
                        ribbonColor = ribbonColor
                    ) {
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
                            if (chunkAyahs.firstOrNull()?.numberInSurah == 1) {
                                MushafOrnateSurahBanner(title = sName, subtitle = "", theme = theme, fontFamily = fontFamily)
                                if (sNum != 1 && sNum != 9) {
                                    Text(
                                        text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                        fontFamily = fontFamily,
                                        fontSize = (fontSizeSp + 2).sp,
                                        lineHeight = ((fontSizeSp + 2) * 1.85).sp,
                                        color = theme.frameOuterColor,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                                    )
                                }
                            }

                            val annotated = remember(chunkAyahs, bookmark, fontSizeSp, theme, tajweedColors) {
                                buildAnnotatedString {
                                    chunkAyahs.forEach { ayah ->
                                        val isBookmarked = bookmark?.surahNumber == ayah.surahNumber &&
                                            bookmark.ayahNumber == ayah.numberInSurah
                                        val start = length
                                        appendQuranTextWithOptionalTajweed(
                                            text = ayah.textUthmani,
                                            theme = theme,
                                            tajweedEnabled = tajweedColors,
                                            background = if (isBookmarked) theme.highlightColor else Color.Transparent
                                        )
                                        append(" ")
                                        withStyle(
                                            SpanStyle(
                                                color = theme.frameGoldColor,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = (fontSizeSp - 2).sp
                                            )
                                        ) {
                                            append("﴿${QuranRepository.toArabicDigits(ayah.numberInSurah)}﴾")
                                        }
                                        append(" ")
                                        addStringAnnotation("PAGE_AYAH", ayah.globalNumber.toString(), start, length)
                                    }
                                }
                            }

                            var layoutRes by remember(pageNumber, sNum) { mutableStateOf<TextLayoutResult?>(null) }
                            Text(
                                text = annotated,
                                fontFamily = fontFamily,
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp * 2.1).sp,
                                textAlign = TextAlign.Justify,
                                onTextLayout = { layoutRes = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .pointerInput(chunkAyahs) {
                                        detectTapGestures { pos ->
                                            val lr = layoutRes ?: return@detectTapGestures
                                            val off = lr.getOffsetForPosition(pos)
                                            val hit = annotated.getStringAnnotations("PAGE_AYAH", off, off)
                                                .firstOrNull()?.item?.toIntOrNull()
                                            val found = chunkAyahs.firstOrNull { it.globalNumber == hit }
                                            if (found != null) onAyahTap(found) else onSingleTap()
                                        }
                                    }
                            )
                        }
                    }
                }
            }

            pageError != null -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(pageError.orEmpty(), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.error)
                    Button(onClick = { retryTick++ }, colors = ButtonDefaults.buttonColors(containerColor = Teal600)) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إعادة المحاولة")
                    }
                }
            }

            else -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(color = theme.frameGoldColor)
                    Text("جاري فتح صفحة ${QuranRepository.toArabicDigits(pageNumber)}...", style = MaterialTheme.typography.bodySmall, color = theme.inkColor)
                }
            }
        }
    }
}

@Composable
private fun MushafOrnateFrame(
    theme: MushafPaperTheme,
    headerRight: String,
    headerLeft: String,
    footerPageNumber: Int,
    ribbonColor: Color? = null,
    content: @Composable () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = theme.paperColor,
            border = BorderStroke(2.2.dp, theme.frameOuterColor),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = theme.paperColor,
                    border = BorderStroke(1.dp, theme.frameGoldColor.copy(alpha = 0.85f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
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
                                color = theme.frameOuterColor
                            )
                            Text(
                                text = headerLeft,
                                fontFamily = AmiriFontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = theme.frameGoldColor
                            )
                        }
                        HorizontalDivider(color = theme.frameGoldColor.copy(alpha = 0.45f), thickness = 1.dp)

                        content()

                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = theme.frameGoldColor.copy(alpha = 0.4f), thickness = 1.dp)
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = theme.headerTintColor,
                                border = BorderStroke(1.dp, theme.frameGoldColor.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = QuranRepository.toArabicDigits(footerPageNumber),
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = theme.frameOuterColor,
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                // Ornate Golden Corner Rosettes
                Canvas(modifier = Modifier.matchParentSize()) {
                    val r = 6.dp.toPx()
                    val stroke = Stroke(width = 1.2.dp.toPx())
                    val corners = listOf(
                        Offset(0f, 0f),
                        Offset(size.width, 0f),
                        Offset(0f, size.height),
                        Offset(size.width, size.height)
                    )
                    corners.forEach { c ->
                        drawCircle(color = theme.paperColor, radius = r + 1.dp.toPx(), center = c)
                        drawCircle(color = theme.frameGoldColor, radius = r, center = c, style = stroke)
                        drawCircle(color = theme.frameOuterColor, radius = r * 0.4f, center = c)
                    }
                }
            }
        }

        if (ribbonColor != null) {
            BookmarkRibbonMarker(
                color = ribbonColor,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 18.dp)
            )
        }
    }
}

@Composable
private fun MushafOrnateSurahBanner(
    title: String,
    subtitle: String,
    theme: MushafPaperTheme,
    fontFamily: FontFamily
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = theme.headerTintColor,
        border = BorderStroke(1.4.dp, theme.frameGoldColor),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val h = size.height
                val w = size.width
                val s = Stroke(width = 1.dp.toPx())
                drawCircle(color = theme.frameGoldColor.copy(alpha = 0.55f), radius = h * 0.28f, center = Offset(22.dp.toPx(), h / 2f), style = s)
                drawCircle(color = theme.frameGoldColor.copy(alpha = 0.55f), radius = h * 0.28f, center = Offset(w - 22.dp.toPx(), h / 2f), style = s)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 42.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    fontFamily = fontFamily,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (theme.isDark) Amber500 else Sapphire900,
                    textAlign = TextAlign.Center
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = theme.inkColor.copy(alpha = 0.72f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BookmarkRibbonMarker(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 22.dp, height = 40.dp)) {
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height)
            lineTo(size.width / 2f, size.height - 10.dp.toPx())
            lineTo(0f, size.height)
            close()
        }
        drawPath(path = path, color = color.copy(alpha = 0.92f))
    }
}

/**
 * Lightweight inline Tajweed highlighter for interactive Uthmani text:
 * Ghunnah (Noon/Meem mushaddadah) in emerald, Qalqalah (sukun on ق ط ب ج د) in blue,
 * Madd (tilde / dagger alif) in crimson-amber, Tanween in warm ochre.
 */
private fun AnnotatedString.Builder.appendQuranTextWithOptionalTajweed(
    text: String,
    theme: MushafPaperTheme,
    tajweedEnabled: Boolean,
    background: Color
) {
    if (!tajweedEnabled) {
        withStyle(SpanStyle(color = theme.inkColor, background = background)) {
            append(text)
        }
        return
    }
    val ghunnahColor = if (theme.isDark) Color(0xFF52D1A0) else Color(0xFF0D7A57)
    val qalqalahColor = if (theme.isDark) Color(0xFF7CB4FF) else Color(0xFF1565C0)
    val maddColor = if (theme.isDark) Color(0xFFF28B82) else Color(0xFFB71C1C)
    val tanweenColor = if (theme.isDark) Color(0xFFF5C065) else Color(0xFFB26A00)

    val qalqalahChars = setOf('ق', 'ط', 'ب', 'ج', 'د')
    var i = 0
    while (i < text.length) {
        val ch = text[i]
        val next = text.getOrNull(i + 1)
        val next2 = text.getOrNull(i + 2)
        when {
            ch == '۩' -> {
                withStyle(SpanStyle(color = theme.frameGoldColor, fontWeight = FontWeight.Bold, background = background)) {
                    append(ch)
                }
                i++
            }
            (ch == 'ن' || ch == 'م') && next == 'ّ' -> {
                val endIdx = if (next2 != null && next2 in '\u064B'..'\u0652') i + 3 else i + 2
                withStyle(SpanStyle(color = ghunnahColor, background = background)) {
                    append(text.substring(i, endIdx.coerceAtMost(text.length)))
                }
                i = endIdx
            }
            ch in qalqalahChars && (next == 'ْ' || next == 'ۡ') -> {
                withStyle(SpanStyle(color = qalqalahColor, background = background)) {
                    append(text.substring(i, (i + 2).coerceAtMost(text.length)))
                }
                i += 2
            }
            next == 'ٓ' || next == 'ٰ' -> {
                withStyle(SpanStyle(color = maddColor, background = background)) {
                    append(text.substring(i, (i + 2).coerceAtMost(text.length)))
                }
                i += 2
            }
            ch == 'ً' || ch == 'ٍ' || ch == 'ٌ' -> {
                withStyle(SpanStyle(color = tanweenColor, background = background)) {
                    append(ch)
                }
                i++
            }
            else -> {
                withStyle(SpanStyle(color = theme.inkColor, background = background)) {
                    append(ch)
                }
                i++
            }
        }
    }
}
