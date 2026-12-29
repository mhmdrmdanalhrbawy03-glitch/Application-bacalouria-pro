package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.data.QuranAyah
import com.example.data.QuranBookmark
import com.example.data.QuranReciter
import com.example.data.QuranReciters
import com.example.data.QuranRepository
import com.example.data.QuranSurahContent
import com.example.data.QuranSurahSummary
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.Sapphire700
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.Teal500
import com.example.ui.theme.Teal600
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranMushafScreen(
    initialSurahNumber: Int? = null,
    onConsumeInitialSurah: () -> Unit = {},
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var surahs by remember { mutableStateOf<List<QuranSurahSummary>>(emptyList()) }
    var isLoadingList by remember { mutableStateOf(true) }
    var listError by remember { mutableStateOf<String?>(null) }

    var searchQuery by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf("الكل") }
    var bookmark by remember { mutableStateOf<QuranBookmark?>(QuranRepository.getBookmark(context)) }
    var fontSizeSp by remember { mutableIntStateOf(QuranRepository.getFontSize(context)) }
    var selectedReciter by remember { mutableStateOf(QuranRepository.getReciter(context)) }
    var showReciterSheet by remember { mutableStateOf(false) }
    var showTafsirInline by remember { mutableStateOf(false) }

    var selectedSurah by remember { mutableStateOf<QuranSurahSummary?>(null) }
    var surahContent by remember { mutableStateOf<QuranSurahContent?>(null) }
    var isLoadingSurah by remember { mutableStateOf(false) }
    var surahError by remember { mutableStateOf<String?>(null) }
    var inspectedAyah by remember { mutableStateOf<QuranAyah?>(null) }

    // Audio player (Media3 ExoPlayer) for full-surah continuous recitations
    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build()
    }
    var isPlaying by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(false) }
    var playingSurahNumber by remember { mutableIntStateOf(0) }
    var currentPosMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            currentPosMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            durationMs = exoPlayer.duration.coerceAtLeast(0L)
            delay(400L)
        }
    }

    val loadSurahList: () -> Unit = {
        scope.launch {
            isLoadingList = true
            listError = null
            QuranRepository.fetchSurahList(context)
                .onSuccess { list ->
                    surahs = list
                    isLoadingList = false
                }
                .onFailure { err ->
                    listError = err.localizedMessage ?: "تعذّر تحميل فهرس السور."
                    isLoadingList = false
                }
        }
    }

    val openSurah: (QuranSurahSummary) -> Unit = { summary ->
        selectedSurah = summary
        surahContent = null
        surahError = null
        isLoadingSurah = true
        scope.launch {
            QuranRepository.fetchSurahContent(context, summary)
                .onSuccess { content ->
                    surahContent = content
                    isLoadingSurah = false
                }
                .onFailure { err ->
                    surahError = err.localizedMessage ?: "تعذّر تحميل آيات السورة."
                    isLoadingSurah = false
                }
        }
    }

    val playFullSurah: (QuranSurahSummary, QuranReciter) -> Unit = { summary, reciter ->
        val url = QuranReciters.fullSurahAudioUrl(reciter, summary.number)
        if (playingSurahNumber == summary.number && exoPlayer.mediaItemCount > 0 && selectedReciter.id == reciter.id) {
            if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
        } else {
            selectedReciter = reciter
            QuranRepository.saveReciterId(context, reciter.id)
            playingSurahNumber = summary.number
            exoPlayer.setMediaItem(MediaItem.fromUri(url))
            exoPlayer.prepare()
            exoPlayer.play()
        }
    }

    LaunchedEffect(Unit) {
        loadSurahList()
    }

    LaunchedEffect(initialSurahNumber, surahs) {
        if (initialSurahNumber != null && surahs.isNotEmpty()) {
            surahs.firstOrNull { it.number == initialSurahNumber }?.let { openSurah(it) }
            onConsumeInitialSurah()
        }
    }

    val activeSurah = selectedSurah
    if (activeSurah != null) {
        BackHandler { selectedSurah = null }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Reader Top Header
            Surface(color = Sapphire800, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedSurah = null }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "العودة لفهرس السور",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeSurah.nameAr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Amber500
                        )
                        Text(
                            text = "${activeSurah.revelationLabelAr} • ${activeSurah.numberOfAyahs} آية • ${selectedReciter.nameAr}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = {
                            fontSizeSp = (fontSizeSp - 2).coerceAtLeast(18)
                            QuranRepository.saveFontSize(context, fontSizeSp)
                        }
                    ) {
                        Icon(Icons.Rounded.TextDecrease, contentDescription = "تصغير الخط", tint = Color.White)
                    }
                    IconButton(
                        onClick = {
                            fontSizeSp = (fontSizeSp + 2).coerceAtMost(36)
                            QuranRepository.saveFontSize(context, fontSizeSp)
                        }
                    ) {
                        Icon(Icons.Rounded.TextIncrease, contentDescription = "تكبير الخط", tint = Color.White)
                    }
                    IconButton(onClick = { showReciterSheet = true }) {
                        Icon(Icons.Rounded.RecordVoiceOver, contentDescription = "اختيار القارئ", tint = Amber500)
                    }
                }
            }

            // Inline Tafsir Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FilterChip(
                    selected = showTafsirInline,
                    onClick = { showTafsirInline = !showTafsirInline },
                    label = { Text(if (showTafsirInline) "التفسير الميسر: ظاهر" else "إظهار التفسير الميسر") },
                    leadingIcon = {
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Teal600,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    )
                )
                TextButton(
                    onClick = {
                        QuranRepository.saveBookmark(context, activeSurah.number, activeSurah.nameAr, 1)
                        bookmark = QuranBookmark(activeSurah.number, activeSurah.nameAr, 1)
                        onFeedback("تم حفظ علامة التلاوة عند ${activeSurah.nameAr}")
                    }
                ) {
                    Icon(
                        imageVector = if (bookmark?.surahNumber == activeSurah.number) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = null,
                        tint = Amber600,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("حفظ العلامة", color = Amber600)
                }
            }

            // Ayahs Body
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    isLoadingSurah -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = Teal600)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("جاري تحميل ${activeSurah.nameAr}...", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    surahError != null -> {
                        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(surahError.orEmpty(), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.error)
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(onClick = { openSurah(activeSurah) }) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("إعادة المحاولة")
                                }
                            }
                        }
                    }

                    else -> {
                        val content = surahContent ?: return@Box
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 860.dp)
                                .align(Alignment.TopCenter),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Bismillah ornament (skip Surah At-Tawbah #9 and Al-Fatihah #1 which already contains it)
                            if (activeSurah.number != 9 && activeSurah.number != 1) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = Sapphire800.copy(alpha = 0.06f),
                                        border = BorderStroke(1.dp, Amber600.copy(alpha = 0.45f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                            fontSize = (fontSizeSp + 2).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Sapphire800,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 16.dp, horizontal = 12.dp)
                                        )
                                    }
                                }
                            }

                            items(content.ayahs, key = { it.globalNumber }) { ayah ->
                                val isBookmarked = bookmark?.surahNumber == activeSurah.number &&
                                    bookmark?.ayahNumber == ayah.numberInSurah
                                Surface(
                                    onClick = { inspectedAyah = ayah },
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (isBookmarked) Amber500.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isBookmarked) Amber600.copy(alpha = 0.7f)
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = Sapphire800.copy(alpha = 0.1f)
                                            ) {
                                                Text(
                                                    text = "${ayah.numberInSurah}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Sapphire800,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                            Text(
                                                text = "جزء ${ayah.juz} • صفحة ${ayah.page}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = ayah.textUthmani,
                                            fontSize = fontSizeSp.sp,
                                            lineHeight = (fontSizeSp * 1.75).sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Start,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        AnimatedVisibility(visible = showTafsirInline && ayah.tafsirMuyassar.isNotBlank()) {
                                            Column {
                                                Spacer(modifier = Modifier.height(10.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = Teal600.copy(alpha = 0.08f),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = "التفسير: ${ayah.tafsirMuyassar}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = Teal600,
                                                        modifier = Modifier.padding(10.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Integrated Full-Surah Audio Player Bar
            Surface(
                color = Sapphire900,
                shadowElevation = 10.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    if (playingSurahNumber == activeSurah.number && durationMs > 0L) {
                        Slider(
                            value = (currentPosMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f),
                            onValueChange = { ratio ->
                                val target = (ratio * durationMs).toLong()
                                exoPlayer.seekTo(target)
                                currentPosMs = target
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = Amber500,
                                activeTrackColor = Amber500,
                                inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier.height(24.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Amber500, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تلاوة ${activeSurah.nameAr}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = selectedReciter.nameAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.7f),
                                maxLines = 1
                            )
                        }
                        IconButton(
                            onClick = {
                                surahs.firstOrNull { it.number == activeSurah.number - 1 }?.let { prev ->
                                    openSurah(prev)
                                    playFullSurah(prev, selectedReciter)
                                }
                            },
                            enabled = activeSurah.number > 1
                        ) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "السورة السابقة", tint = Color.White)
                        }
                        Surface(
                            onClick = { playFullSurah(activeSurah, selectedReciter) },
                            shape = CircleShape,
                            color = Amber500,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isBuffering && playingSurahNumber == activeSurah.number) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = Sapphire900)
                                } else {
                                    Icon(
                                        imageVector = if (isPlaying && playingSurahNumber == activeSurah.number) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "تشغيل أو إيقاف التلاوة",
                                        tint = Sapphire900,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = {
                                surahs.firstOrNull { it.number == activeSurah.number + 1 }?.let { next ->
                                    openSurah(next)
                                    playFullSurah(next, selectedReciter)
                                }
                            },
                            enabled = activeSurah.number < 114
                        ) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "السورة التالية", tint = Color.White)
                        }
                    }
                }
            }
        }

        // Ayah Tafsir & Actions Bottom Sheet
        inspectedAyah?.let { ayah ->
            ModalBottomSheet(
                onDismissRequest = { inspectedAyah = null },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "${activeSurah.nameAr} — الآية ${ayah.numberInSurah}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Sapphire800
                    )
                    Text(
                        text = ayah.textUthmani,
                        fontSize = 22.sp,
                        lineHeight = 38.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (ayah.tafsirMuyassar.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Teal600.copy(alpha = 0.08f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("التفسير الميسر", style = MaterialTheme.typography.labelLarge, color = Teal600, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(ayah.tafsirMuyassar, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                QuranRepository.saveBookmark(context, activeSurah.number, activeSurah.nameAr, ayah.numberInSurah)
                                bookmark = QuranBookmark(activeSurah.number, activeSurah.nameAr, ayah.numberInSurah)
                                inspectedAyah = null
                                onFeedback("تم حفظ العلامة عند ${activeSurah.nameAr} آية ${ayah.numberInSurah}")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Sapphire800),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Bookmark, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("حفظ العلامة")
                        }
                        Button(
                            onClick = {
                                clipboard.setText(AnnotatedString("${ayah.textUthmani} [${activeSurah.nameAr}: ${ayah.numberInSurah}]"))
                                inspectedAyah = null
                                onFeedback("تم نسخ الآية الكريمة.")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("نسخ الآية")
                        }
                    }
                }
            }
        }
    } else {
        // 114-Surah Directory Screen
        val filteredSurahs = remember(surahs, searchQuery, filterType) {
            surahs.filter { s ->
                val matchesType = when (filterType) {
                    "مكية" -> s.revelationType.equals("Meccan", ignoreCase = true)
                    "مدنية" -> s.revelationType.equals("Medinan", ignoreCase = true)
                    else -> true
                }
                val q = searchQuery.trim()
                val matchesQuery = q.isEmpty() ||
                    s.nameAr.contains(q, ignoreCase = true) ||
                    s.englishName.contains(q, ignoreCase = true) ||
                    s.number.toString() == q
                matchesType && matchesQuery
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Luxury Emerald Header
            Surface(color = Sapphire900, modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Sapphire900, Sapphire800, Sapphire700)))
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().widthIn(max = 860.dp).align(Alignment.Center),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "المصحف الشريف",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "114 سورة كاملة • الرسم العثماني • التفسير الميسر",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }
                            Surface(
                                onClick = { showReciterSheet = true },
                                shape = RoundedCornerShape(14.dp),
                                color = Amber500.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, Amber500.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.RecordVoiceOver, contentDescription = "القارئ", tint = Amber500, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = selectedReciter.nameAr.split(" ").firstOrNull() ?: "القارئ",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Amber500,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("ابحث عن اسم السورة أو رقمها...", color = Color.White.copy(alpha = 0.65f)) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Amber500) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "مسح", tint = Color.White)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Amber500,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                cursorColor = Amber500
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("quran_search_input")
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf("الكل", "مكية", "مدنية")) { type ->
                                val sel = filterType == type
                                FilterChip(
                                    selected = sel,
                                    onClick = { filterType = type },
                                    label = { Text(type, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = Color.White.copy(alpha = 0.08f),
                                        labelColor = Color.White,
                                        selectedContainerColor = Amber500,
                                        selectedLabelColor = Sapphire900
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = sel,
                                        borderColor = Color.White.copy(alpha = 0.2f),
                                        selectedBorderColor = Amber500
                                    )
                                )
                            }
                        }
                    }
                }
            }

            when {
                isLoadingList -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Teal600)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("جاري تحميل سور القرآن الكريم...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                listError != null -> {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(listError.orEmpty(), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = loadSurahList) {
                                Text("إعادة التحميل")
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 860.dp)
                            .align(Alignment.CenterHorizontally),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        bookmark?.let { bm ->
                            if (searchQuery.isBlank() && filterType == "الكل") {
                                item {
                                    Surface(
                                        onClick = {
                                            surahs.firstOrNull { it.number == bm.surahNumber }?.let { openSurah(it) }
                                        },
                                        shape = RoundedCornerShape(18.dp),
                                        color = Amber500.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, Amber600.copy(alpha = 0.6f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = Amber600, modifier = Modifier.size(28.dp))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("متابعة القراءة", style = MaterialTheme.typography.labelSmall, color = Amber600, fontWeight = FontWeight.Bold)
                                                Text("${bm.surahNameAr} • الآية ${bm.ayahNumber}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            }
                                            Text("فتح", style = MaterialTheme.typography.labelLarge, color = Sapphire800, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                }
                            }
                        }

                        items(filteredSurahs, key = { it.number }) { surah ->
                            Surface(
                                onClick = { openSurah(surah) },
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Sapphire800.copy(alpha = 0.08f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${surah.number}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Sapphire800
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = surah.nameAr,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${surah.revelationLabelAr} • ${surah.numberOfAyahs} آية • ${surah.englishName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = { playFullSurah(surah, selectedReciter) }
                                    ) {
                                        val thisPlaying = isPlaying && playingSurahNumber == surah.number
                                        Icon(
                                            imageVector = if (thisPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "استماع لتلاوة ${surah.nameAr}",
                                            tint = if (thisPlaying) Amber600 else Teal600
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReciterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showReciterSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "اختر القارئ المفضّل",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                QuranReciters.all.forEach { reciter ->
                    val chosen = reciter.id == selectedReciter.id
                    Surface(
                        onClick = {
                            selectedReciter = reciter
                            QuranRepository.saveReciterId(context, reciter.id)
                            showReciterSheet = false
                            val current = selectedSurah
                            if (current != null && isPlaying) {
                                playFullSurah(current, reciter)
                            }
                            onFeedback("تم اختيار القارئ: ${reciter.nameAr}")
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (chosen) Teal600.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, if (chosen) Teal600 else Color.Transparent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = if (chosen) Teal600 else Amber600)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(reciter.nameAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("تلاوة ${reciter.styleAr}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (chosen) {
                                Surface(shape = CircleShape, color = Teal600) {
                                    Text("مُفعّل", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
