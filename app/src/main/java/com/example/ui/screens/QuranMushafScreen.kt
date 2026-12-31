package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.prayer.AdhanAudioManager
import com.example.prayer.AdhkarAudioManager
import com.example.data.AudioDownloadState
import com.example.data.BookmarkRibbonColor
import com.example.data.ColoredBookmark
import com.example.data.DownloadedSurahAudio
import com.example.data.MushafPreferences
import com.example.data.QuranAyah
import com.example.data.QuranBookmark
import com.example.data.QuranJuzEntry
import com.example.data.QuranOfflineManager
import com.example.data.QuranPageAyah
import com.example.data.QuranReciter
import com.example.data.QuranReciters
import com.example.data.QuranReferenceData
import com.example.data.QuranRepository
import com.example.data.QuranSurahContent
import com.example.data.QuranSurahSummary
import com.example.data.QuranTafsirEdition
import com.example.data.TajweedTopic
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.components.IslamicGeometricOverlay
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.Sapphire700
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranMushafScreen(
    initialSurahNumber: Int? = null,
    onConsumeInitialSurah: () -> Unit = {},
    onAskAiAboutAyah: (surahName: String, ayahNumber: Int, ayahText: String) -> Unit = { _, _, _ -> },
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
    var tafsirFontSize by remember { mutableIntStateOf(15) }
    var selectedReciter by remember { mutableStateOf(QuranRepository.getReciter(context)) }
    var tafsirEdition by remember { mutableStateOf(QuranRepository.getTafsirEdition(context)) }
    var showReciterSheet by remember { mutableStateOf(false) }
    var showDownloadsSheet by remember { mutableStateOf(false) }
    var showTafsirInline by remember { mutableStateOf(QuranRepository.getShowTafsirInline(context)) }
    var readerViewMode by remember { mutableIntStateOf(QuranRepository.getReaderViewMode(context)) } // 0=continuous, 1=pages_604, 2=cards
    var showFullMushafPages by remember { mutableStateOf(false) }
    var fullMushafPage by remember { mutableIntStateOf(QuranRepository.getLastMushafPage(context)) }
    var paperTheme by remember { mutableStateOf(MushafPreferences.getPaperTheme(context)) }
    var fontOption by remember { mutableStateOf(MushafPreferences.getFontOption(context)) }
    var tajweedColors by remember { mutableStateOf(MushafPreferences.isTajweedColorsEnabled(context)) }
    var khatmahState by remember { mutableStateOf(MushafPreferences.getKhatmah(context)) }
    var inspectedPageAyah by remember { mutableStateOf<QuranPageAyah?>(null) }
    var playingGlobalAyah by remember { mutableIntStateOf(0) }
    var directoryMode by remember { mutableIntStateOf(0) } // 0=Surahs, 1=30-Juz Index, 2=Tajweed Rules
    var silentMushafMode by remember { mutableStateOf(false) }
    var hifzMaskMode by remember { mutableStateOf(false) }
    val revealedAyahs = remember { mutableStateMapOf<Int, Boolean>() }
    var activeJuzHint by remember { mutableStateOf<QuranJuzEntry?>(null) }
    var expandedTajweedId by remember { mutableStateOf<String?>("noon_sakinah") }

    // Offline download state tracking
    val activeDownloadPercents = remember { mutableStateMapOf<String, Int>() }
    var downloadVersion by remember { mutableIntStateOf(0) }
    var isBatchDownloading by remember { mutableStateOf(false) }
    var batchLabel by remember { mutableStateOf("") }
    var batchProgress by remember { mutableFloatStateOf(0f) }

    val downloadedList: List<DownloadedSurahAudio> = remember(downloadVersion) {
        QuranOfflineManager.listDownloaded(context)
    }
    val totalOfflineBytes: Long = remember(downloadVersion) {
        QuranOfflineManager.totalStorageBytes(context)
    }

    var selectedSurah by remember { mutableStateOf<QuranSurahSummary?>(null) }
    var surahContent by remember { mutableStateOf<QuranSurahContent?>(null) }
    var isLoadingSurah by remember { mutableStateOf(false) }
    var surahError by remember { mutableStateOf<String?>(null) }
    var inspectedAyah by remember { mutableStateOf<QuranAyah?>(null) }

    val exoPlayer = remember(context) {
        val attrs = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .build()
        ExoPlayer.Builder(context).build().apply {
            setAudioAttributes(attrs, true)
        }
    }
    var isPlaying by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(false) }
    var playingSurahNumber by remember { mutableIntStateOf(0) }
    var playingFromOffline by remember { mutableStateOf(false) }
    var pendingFallbackUrls by remember { mutableStateOf<List<String>>(emptyList()) }
    var currentPosMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                }
            }
            override fun onPlayerError(error: PlaybackException) {
                val nextUrl = pendingFallbackUrls.firstOrNull()
                if (nextUrl != null) {
                    pendingFallbackUrls = pendingFallbackUrls.drop(1)
                    exoPlayer.setMediaItem(MediaItem.fromUri(nextUrl))
                    exoPlayer.prepare()
                    exoPlayer.play()
                } else {
                    isPlaying = false
                    isBuffering = false
                    onFeedback("تعذّر تشغيل التلاوة حالياً، جرّب قارئاً آخر أو تحقق من الإنترنت.")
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
        revealedAyahs.clear()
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
        val isLocal = QuranOfflineManager.isAudioDownloaded(context, reciter, summary.number)
        val playableUri = QuranOfflineManager.playableAudioUri(context, reciter, summary.number)
        if (playingGlobalAyah == 0 && playingSurahNumber == summary.number && exoPlayer.mediaItemCount > 0 && selectedReciter.id == reciter.id) {
            if (exoPlayer.isPlaying) exoPlayer.pause() else {
                runCatching { AdhkarAudioManager.stop() }
                runCatching { AdhanAudioManager.stop() }
                exoPlayer.play()
            }
        } else {
            runCatching { AdhkarAudioManager.stop() }
            runCatching { AdhanAudioManager.stop() }
            selectedReciter = reciter
            QuranRepository.saveReciterId(context, reciter.id)
            playingGlobalAyah = 0
            playingSurahNumber = summary.number
            playingFromOffline = isLocal
            pendingFallbackUrls = if (isLocal) {
                emptyList()
            } else {
                QuranReciters.fullSurahCandidateUrls(reciter, summary.number).drop(1)
            }
            exoPlayer.setMediaItem(MediaItem.fromUri(playableUri))
            exoPlayer.prepare()
            exoPlayer.play()
        }
    }

    val playSingleAyah: (QuranAyah, QuranReciter) -> Unit = { ayah, reciter ->
        if (playingGlobalAyah == ayah.globalNumber && exoPlayer.isPlaying) {
            exoPlayer.pause()
        } else {
            runCatching { AdhkarAudioManager.stop() }
            runCatching { AdhanAudioManager.stop() }
            val candidates = QuranReciters.singleAyahCandidateUrls(reciter, ayah.globalNumber)
            playingGlobalAyah = ayah.globalNumber
            playingFromOffline = false
            pendingFallbackUrls = candidates.drop(1)
            exoPlayer.setMediaItem(MediaItem.fromUri(candidates.first()))
            exoPlayer.prepare()
            exoPlayer.play()
        }
    }

    val playGlobalAyahById: (Int, QuranReciter) -> Unit = { globalNumber, reciter ->
        if (playingGlobalAyah == globalNumber && exoPlayer.isPlaying) {
            exoPlayer.pause()
        } else {
            runCatching { AdhkarAudioManager.stop() }
            runCatching { AdhanAudioManager.stop() }
            val candidates = QuranReciters.singleAyahCandidateUrls(reciter, globalNumber)
            playingGlobalAyah = globalNumber
            playingFromOffline = false
            pendingFallbackUrls = candidates.drop(1)
            exoPlayer.setMediaItem(MediaItem.fromUri(candidates.first()))
            exoPlayer.prepare()
            exoPlayer.play()
        }
    }

    val shareAyah: (QuranSurahSummary, QuranAyah) -> Unit = { summary, ayah ->
        val shownTafsir = ayah.tafsirFor(tafsirEdition)
        val shareText = buildString {
            appendLine("﴿ ${ayah.textUthmani} ﴾")
            appendLine("[${summary.nameAr} : ${ayah.numberInSurah}]")
            if (shownTafsir.isNotBlank()) {
                appendLine()
                appendLine("${tafsirEdition.labelAr}: $shownTafsir")
            }
            append("\n— تطبيق نور القرآن")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "مشاركة الآية الكريمة"))
        }
    }

    val startSurahDownload: (QuranSurahSummary, QuranReciter) -> Unit = { summary, reciter ->
        val key = "${reciter.id}_${summary.number}"
        if (key !in activeDownloadPercents) {
            activeDownloadPercents[key] = 0
            scope.launch {
                // Also cache text + both tafsirs for offline reading in parallel
                launch { QuranOfflineManager.downloadSurahForOfflineReading(context, summary) }
                QuranOfflineManager.downloadSurahAudio(context, reciter, summary.number).collect { state ->
                    when (state) {
                        is AudioDownloadState.Progress -> activeDownloadPercents[key] = state.percent
                        is AudioDownloadState.Completed -> {
                            activeDownloadPercents.remove(key)
                            downloadVersion++
                            onFeedback("تم تنزيل ${summary.nameAr} (${reciter.nameAr.split(" ").firstOrNull().orEmpty()}) للعمل بدون إنترنت ✓")
                        }
                        is AudioDownloadState.Error -> {
                            activeDownloadPercents.remove(key)
                            onFeedback(state.message)
                        }
                    }
                }
            }
        }
    }

    val downloadJuzAmma: () -> Unit = {
        if (!isBatchDownloading) {
            isBatchDownloading = true
            scope.launch {
                val range = (78..114).toList()
                val reciter = selectedReciter
                var okCount = 0
                range.forEachIndexed { idx, num ->
                    val name = surahs.firstOrNull { it.number == num }?.nameAr ?: "سورة $num"
                    batchLabel = "جاري تنزيل $name (${idx + 1}/${range.size})..."
                    batchProgress = idx.toFloat() / range.size.toFloat()
                    var success = false
                    QuranOfflineManager.downloadSurahAudio(context, reciter, num).collect { state ->
                        if (state is AudioDownloadState.Completed) success = true
                    }
                    if (success) okCount++
                    downloadVersion++
                }
                isBatchDownloading = false
                batchProgress = 1f
                onFeedback("تم تنزيل $okCount سورة من جزء عمّ بدون إنترنت ✓")
            }
        }
    }

    LaunchedEffect(Unit) { loadSurahList() }
    LaunchedEffect(initialSurahNumber, surahs) {
        if (initialSurahNumber != null && surahs.isNotEmpty()) {
            surahs.firstOrNull { it.number == initialSurahNumber }?.let { openSurah(it) }
            onConsumeInitialSurah()
        }
    }

    val activeSurah = selectedSurah
    if (showFullMushafPages) {
        BackHandler {
            showFullMushafPages = false
            inspectedPageAyah = null
            paperTheme = MushafPreferences.getPaperTheme(context)
            fontOption = MushafPreferences.getFontOption(context)
            tajweedColors = MushafPreferences.isTajweedColorsEnabled(context)
            khatmahState = MushafPreferences.getKhatmah(context)
        }
        MadaniFullPagesBrowser(
            initialPage = fullMushafPage,
            fontSizeSp = fontSizeSp,
            bookmark = bookmark,
            surahs = surahs,
            onBack = {
                showFullMushafPages = false
                inspectedPageAyah = null
                paperTheme = MushafPreferences.getPaperTheme(context)
                fontOption = MushafPreferences.getFontOption(context)
                tajweedColors = MushafPreferences.isTajweedColorsEnabled(context)
                khatmahState = MushafPreferences.getKhatmah(context)
            },
            onPageChanged = { page -> fullMushafPage = page },
            onAyahTap = { pageAyah -> inspectedPageAyah = pageAyah },
            onFeedback = onFeedback,
            onFontSizeChanged = { sz ->
                fontSizeSp = sz
                QuranRepository.saveFontSize(context, sz)
            },
            onAskAiAboutAyah = { sName, aNum, aText ->
                inspectedPageAyah = null
                showFullMushafPages = false
                onAskAiAboutAyah(sName, aNum, aText)
            },
            modifier = Modifier.fillMaxSize()
        )

        inspectedPageAyah?.let { pAyah ->
            var loadedTafsir by remember(pAyah.globalNumber, tafsirEdition) { mutableStateOf("") }
            var loadingTafsir by remember(pAyah.globalNumber, tafsirEdition) { mutableStateOf(true) }
            LaunchedEffect(pAyah.globalNumber, tafsirEdition) {
                loadingTafsir = true
                loadedTafsir = QuranRepository.fetchSingleAyahTafsir(context, pAyah.globalNumber, tafsirEdition)
                loadingTafsir = false
            }
            val isPlayingPageAyah = isPlaying && playingGlobalAyah == pAyah.globalNumber
            ModalBottomSheet(
                onDismissRequest = { inspectedPageAyah = null },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${pAyah.surahNameAr} — الآية ${QuranRepository.toArabicDigits(pAyah.numberInSurah)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            onClick = { playGlobalAyahById(pAyah.globalNumber, selectedReciter) },
                            shape = RoundedCornerShape(50),
                            color = if (isPlayingPageAyah) Amber600 else Sapphire900
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isPlayingPageAyah) Icons.Rounded.Pause else Icons.Rounded.VolumeUp,
                                    contentDescription = "تشغيل الآية",
                                    tint = if (isPlayingPageAyah) Sapphire900 else Amber500,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPlayingPageAyah) "إيقاف" else "سماع الآية",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isPlayingPageAyah) Sapphire900 else Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Text(
                        text = pAyah.textUthmani,
                        fontFamily = AmiriFontFamily,
                        fontSize = (tafsirFontSize + 8).sp,
                        lineHeight = ((tafsirFontSize + 8) * 1.9).sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            QuranTafsirEdition.entries.forEach { ed ->
                                FilterChip(
                                    selected = tafsirEdition == ed,
                                    onClick = {
                                        tafsirEdition = ed
                                        QuranRepository.saveTafsirEdition(context, ed)
                                    },
                                    label = { Text(ed.labelAr) }
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { tafsirFontSize = (tafsirFontSize - 2).coerceAtLeast(13) }) {
                                Icon(Icons.Rounded.TextDecrease, contentDescription = "تصغير خط التفسير", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { tafsirFontSize = (tafsirFontSize + 2).coerceAtMost(24) }) {
                                Icon(Icons.Rounded.TextIncrease, contentDescription = "تكبير خط التفسير", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(tafsirEdition.labelAr, style = MaterialTheme.typography.labelLarge, color = Teal600, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            when {
                                loadingTafsir -> Text("جاري تحميل التفسير...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                loadedTafsir.isNotBlank() -> Text(
                                    text = loadedTafsir,
                                    fontSize = tafsirFontSize.sp,
                                    lineHeight = (tafsirFontSize * 1.65).sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                else -> Text("تعذّر تحميل التفسير حالياً، تحقق من الإنترنت.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    Button(
                        onClick = {
                            inspectedPageAyah = null
                            showFullMushafPages = false
                            onAskAiAboutAyah(pAyah.surahNameAr, pAyah.numberInSurah, pAyah.textUthmani)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Sapphire900, contentColor = Amber500),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تدبّر وتفسير أعمق بالمساعد الذكي", fontWeight = FontWeight.Bold)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                QuranRepository.saveBookmark(context, pAyah.surahNumber, pAyah.surahNameAr, pAyah.numberInSurah)
                                bookmark = QuranBookmark(pAyah.surahNumber, pAyah.surahNameAr, pAyah.numberInSurah)
                                inspectedPageAyah = null
                                onFeedback("تم حفظ العلامة عند ${pAyah.surahNameAr} آية ${pAyah.numberInSurah}")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("علامة")
                        }
                        Button(
                            onClick = {
                                clipboard.setText(AnnotatedString("${pAyah.textUthmani} [${pAyah.surahNameAr}: ${pAyah.numberInSurah}]"))
                                inspectedPageAyah = null
                                onFeedback("تم نسخ الآية الكريمة.")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Sapphire700),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("نسخ")
                        }
                        Button(
                            onClick = {
                                val textToShare = buildString {
                                    appendLine("﴿ ${pAyah.textUthmani} ﴾")
                                    appendLine("[${pAyah.surahNameAr} : ${pAyah.numberInSurah}]")
                                    if (loadedTafsir.isNotBlank()) {
                                        appendLine()
                                        appendLine("${tafsirEdition.labelAr}: $loadedTafsir")
                                    }
                                    append("\n— تطبيق نور القرآن")
                                }
                                runCatching {
                                    context.startActivity(
                                        Intent.createChooser(
                                            Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, textToShare)
                                            },
                                            "مشاركة الآية الكريمة"
                                        )
                                    )
                                }
                                inspectedPageAyah = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Amber600, contentColor = Sapphire900),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("مشاركة")
                        }
                    }
                }
            }
        }
    } else if (activeSurah != null) {
        BackHandler {
            selectedSurah = null
            activeJuzHint = null
        }
        val activeKey = "${selectedReciter.id}_${activeSurah.number}"
        val activeIsOffline = remember(downloadVersion, activeKey) {
            QuranOfflineManager.isAudioDownloaded(context, selectedReciter, activeSurah.number)
        }
        val activeDownloadPct = activeDownloadPercents[activeKey]

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Reader Header
            Surface(color = Sapphire800, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedSurah = null }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "العودة لفهرس السور", tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activeSurah.nameAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Amber500)
                        Text(
                            text = "${activeSurah.revelationLabelAr} • ${activeSurah.numberOfAyahs} آية • ${selectedReciter.nameAr}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = {
                        fontSizeSp = (fontSizeSp - 2).coerceAtLeast(18)
                        QuranRepository.saveFontSize(context, fontSizeSp)
                    }) {
                        Icon(Icons.Rounded.TextDecrease, contentDescription = "تصغير الخط", tint = Color.White)
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = QuranRepository.toArabicDigits(fontSizeSp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Amber500,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                    IconButton(onClick = {
                        fontSizeSp = (fontSizeSp + 2).coerceAtMost(40)
                        QuranRepository.saveFontSize(context, fontSizeSp)
                    }) {
                        Icon(Icons.Rounded.TextIncrease, contentDescription = "تكبير الخط", tint = Color.White)
                    }
                    IconButton(onClick = { showReciterSheet = true }) {
                        Icon(Icons.Rounded.RecordVoiceOver, contentDescription = "اختيار القارئ", tint = Amber500)
                    }
                }
            }

            // Reader Mode, Tafsir, Silent Mushaf (Hifz) & Bookmark Toolbar
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    FilterChip(
                        selected = readerViewMode == 0 && !hifzMaskMode,
                        onClick = {
                            readerViewMode = 0
                            hifzMaskMode = false
                            showTafsirInline = false
                            QuranRepository.saveReaderViewMode(context, 0)
                            QuranRepository.saveShowTafsirInline(context, false)
                        },
                        label = { Text("مصحف متصل") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Sapphire900,
                            selectedLabelColor = Amber500
                        ),
                        modifier = Modifier.testTag("reader_mode_continuous_chip")
                    )
                }
                item {
                    FilterChip(
                        selected = false,
                        onClick = {
                            val firstPage = surahContent?.ayahs?.firstOrNull()?.page
                                ?: QuranRepository.getLastMushafPage(context)
                            fullMushafPage = firstPage
                            showFullMushafPages = true
                        },
                        label = { Text("صفحات ٦٠٤") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Amber500.copy(alpha = 0.14f),
                            labelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("reader_mode_pages_chip")
                    )
                }
                item {
                    FilterChip(
                        selected = readerViewMode == 2 || showTafsirInline || hifzMaskMode,
                        onClick = {
                            readerViewMode = 2
                            QuranRepository.saveReaderViewMode(context, 2)
                        },
                        label = { Text("آية بآية") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Teal600,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("reader_mode_cards_chip")
                    )
                }
                item {
                    FilterChip(
                        selected = silentMushafMode,
                        onClick = {
                            silentMushafMode = !silentMushafMode
                            if (silentMushafMode && exoPlayer.isPlaying) {
                                exoPlayer.pause()
                            }
                            onFeedback(
                                if (silentMushafMode) "تم تفعيل وضع المصحف الصامت للقراءة والحفظ."
                                else "تم إظهار مشغّل التلاوة الصوتية."
                            )
                        },
                        label = { Text(if (silentMushafMode) "مصحف صامت ✓" else "مصحف صامت") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (silentMushafMode) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Sapphire900,
                            selectedLabelColor = Amber500,
                            selectedLeadingIconColor = Amber500
                        ),
                        modifier = Modifier.testTag("toggle_silent_mushaf_chip")
                    )
                }
                item {
                    FilterChip(
                        selected = hifzMaskMode,
                        onClick = {
                            hifzMaskMode = !hifzMaskMode
                            revealedAyahs.clear()
                            if (hifzMaskMode) {
                                silentMushafMode = true
                                if (exoPlayer.isPlaying) exoPlayer.pause()
                                showTafsirInline = false
                            }
                            onFeedback(
                                if (hifzMaskMode) "وضع اختبار الحفظ مفعّل — اضغط على كل آية لإظهارها."
                                else "تم إظهار جميع الآيات."
                            )
                        },
                        label = { Text(if (hifzMaskMode) "اختبار الحفظ ✓" else "اختبار الحفظ") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (hifzMaskMode) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Amber600,
                            selectedLabelColor = Sapphire900,
                            selectedLeadingIconColor = Sapphire900
                        ),
                        modifier = Modifier.testTag("toggle_hifz_mask_chip")
                    )
                }
                item {
                    FilterChip(
                        selected = showTafsirInline && tafsirEdition == QuranTafsirEdition.MUYASSAR,
                        onClick = {
                            if (showTafsirInline && tafsirEdition == QuranTafsirEdition.MUYASSAR) {
                                showTafsirInline = false
                            } else {
                                tafsirEdition = QuranTafsirEdition.MUYASSAR
                                QuranRepository.saveTafsirEdition(context, tafsirEdition)
                                showTafsirInline = true
                            }
                            QuranRepository.saveShowTafsirInline(context, showTafsirInline)
                        },
                        label = { Text("التفسير الميسر") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Teal600,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = showTafsirInline && tafsirEdition == QuranTafsirEdition.JALALAYN,
                        onClick = {
                            if (showTafsirInline && tafsirEdition == QuranTafsirEdition.JALALAYN) {
                                showTafsirInline = false
                            } else {
                                tafsirEdition = QuranTafsirEdition.JALALAYN
                                QuranRepository.saveTafsirEdition(context, tafsirEdition)
                                showTafsirInline = true
                            }
                            QuranRepository.saveShowTafsirInline(context, showTafsirInline)
                        },
                        label = { Text("تفسير الجلالين") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Sapphire800,
                            selectedLabelColor = Amber500,
                            selectedLeadingIconColor = Amber500
                        )
                    )
                }
                item {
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
                        Text("علامة", color = Amber600)
                    }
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
                        val useContinuousMadani = readerViewMode == 0 && !hifzMaskMode && !showTafsirInline
                        if (useContinuousMadani) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                                MadaniSurahContinuousView(
                                    summary = activeSurah,
                                    ayahs = content.ayahs,
                                    fontSizeSp = fontSizeSp,
                                    bookmark = bookmark,
                                    playingGlobalAyah = playingGlobalAyah,
                                    isPlaying = isPlaying,
                                    paperTheme = paperTheme,
                                    fontOption = fontOption,
                                    tajweedColors = tajweedColors,
                                    onAyahClick = { ayah -> inspectedAyah = ayah }
                                )
                            }
                        } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 860.dp)
                                .align(Alignment.TopCenter),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            activeJuzHint?.takeIf { it.startSurahNumber == activeSurah.number }?.let { juz ->
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Amber500.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, Amber600.copy(alpha = 0.45f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "بداية ${juz.titleAr} — من الآية ${juz.startAyahNumber} (${juz.firstWordsAr})",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }

                            if (activeSurah.number != 9 && activeSurah.number != 1) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, Amber600.copy(alpha = 0.55f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            IslamicGeometricOverlay(color = Amber600, alpha = 0.06f, modifier = Modifier.matchParentSize())
                                            Text(
                                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                                fontFamily = AmiriFontFamily,
                                                fontSize = (fontSizeSp + 4).sp,
                                                lineHeight = ((fontSizeSp + 4) * 1.9).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 18.dp, horizontal = 14.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            items(content.ayahs, key = { it.globalNumber }) { ayah ->
                                val isBookmarked = bookmark?.surahNumber == activeSurah.number &&
                                    bookmark?.ayahNumber == ayah.numberInSurah
                                val isPlayingThisAyah = isPlaying && playingGlobalAyah == ayah.globalNumber
                                val isMasked = hifzMaskMode && revealedAyahs[ayah.globalNumber] != true
                                val shownTafsir = ayah.tafsirFor(tafsirEdition)
                                Surface(
                                    onClick = {
                                        if (hifzMaskMode) {
                                            revealedAyahs[ayah.globalNumber] = isMasked
                                        } else {
                                            inspectedAyah = ayah
                                        }
                                    },
                                    shape = RoundedCornerShape(20.dp),
                                    color = when {
                                        isPlayingThisAyah -> Teal600.copy(alpha = 0.1f)
                                        isBookmarked -> Amber500.copy(alpha = 0.14f)
                                        isMasked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                        else -> MaterialTheme.colorScheme.surface
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        when {
                                            isPlayingThisAyah -> Teal600
                                            isBookmarked -> Amber600.copy(alpha = 0.75f)
                                            isMasked -> Amber600.copy(alpha = 0.4f)
                                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                                        }
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                                                    Text(
                                                        text = "${ayah.numberInSurah}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                    )
                                                }
                                                Text(
                                                    text = "جزء ${ayah.juz} • ص ${ayah.page}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                if (!silentMushafMode) {
                                                    IconButton(onClick = { playSingleAyah(ayah, selectedReciter) }) {
                                                        Icon(
                                                            imageVector = if (isPlayingThisAyah) Icons.Rounded.Pause else Icons.Rounded.VolumeUp,
                                                            contentDescription = "استماع للآية",
                                                            tint = if (isPlayingThisAyah) Amber600 else Teal600,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                }
                                                if (hifzMaskMode) {
                                                    IconButton(onClick = { revealedAyahs[ayah.globalNumber] = isMasked }) {
                                                        Icon(
                                                            imageVector = if (isMasked) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                                            contentDescription = if (isMasked) "إظهار الآية" else "إخفاء الآية",
                                                            tint = Amber600,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                }
                                                IconButton(onClick = { shareAyah(activeSurah, ayah) }) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Share,
                                                        contentDescription = "مشاركة الآية",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        if (isMasked) {
                                            Text(
                                                text = "اضغط هنا لإظهار الآية ${ayah.numberInSurah} ومراجعة حفظك",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Amber600,
                                                fontWeight = FontWeight.SemiBold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 14.dp)
                                            )
                                        } else {
                                            Text(
                                                text = ayah.textUthmani,
                                                fontFamily = AmiriFontFamily,
                                                fontSize = fontSizeSp.sp,
                                                lineHeight = (fontSizeSp * 2.0).sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                        AnimatedVisibility(visible = !isMasked && showTafsirInline && shownTafsir.isNotBlank()) {
                                            Column {
                                                Spacer(modifier = Modifier.height(10.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(modifier = Modifier.padding(12.dp)) {
                                                        Text(
                                                            text = tafsirEdition.labelAr,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Teal600
                                                        )
                                                        Spacer(modifier = Modifier.height(2.dp))
                                                        Text(
                                                            text = shownTafsir,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurface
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
                }
            }

            // Bottom Full-Surah Audio Player Bar (hidden cleanly in Silent Mushaf / Hifz mode)
            AnimatedVisibility(visible = !silentMushafMode) {
            Surface(color = Sapphire900, shadowElevation = 10.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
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
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (activeIsOffline || (playingSurahNumber == activeSurah.number && playingFromOffline))
                                Icons.Rounded.OfflinePin else Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = if (activeIsOffline) SuccessGreen else Amber500,
                            modifier = Modifier.size(20.dp)
                        )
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
                                text = buildString {
                                    append(selectedReciter.nameAr)
                                    if (activeIsOffline) append(" • بدون إنترنت")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (activeIsOffline) Amber500 else Color.White.copy(alpha = 0.72f),
                                maxLines = 1
                            )
                        }

                        // Download / Progress / Offline indicator button
                        if (activeDownloadPct != null) {
                            Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp, color = Amber500)
                                Text("$activeDownloadPct%", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        } else if (!activeIsOffline) {
                            IconButton(onClick = { startSurahDownload(activeSurah, selectedReciter) }) {
                                Icon(Icons.Rounded.Download, contentDescription = "تنزيل بدون إنترنت", tint = Amber500)
                            }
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
        }

        // Ayah Dual-Tafsir, Audio, Share & Ask-AI Bottom Sheet
        inspectedAyah?.let { ayah ->
            val isPlayingSheetAyah = isPlaying && playingGlobalAyah == ayah.globalNumber
            ModalBottomSheet(
                onDismissRequest = { inspectedAyah = null },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${activeSurah.nameAr} — الآية ${ayah.numberInSurah}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            onClick = { playSingleAyah(ayah, selectedReciter) },
                            shape = RoundedCornerShape(50),
                            color = if (isPlayingSheetAyah) Amber600 else Sapphire900
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isPlayingSheetAyah) Icons.Rounded.Pause else Icons.Rounded.VolumeUp,
                                    contentDescription = "تشغيل الآية",
                                    tint = if (isPlayingSheetAyah) Sapphire900 else Amber500,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPlayingSheetAyah) "إيقاف" else "سماع الآية",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isPlayingSheetAyah) Sapphire900 else Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Text(
                        text = ayah.textUthmani,
                        fontFamily = AmiriFontFamily,
                        fontSize = (tafsirFontSize + 8).sp,
                        lineHeight = ((tafsirFontSize + 8) * 1.9).sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            QuranTafsirEdition.entries.forEach { ed ->
                                FilterChip(
                                    selected = tafsirEdition == ed,
                                    onClick = {
                                        tafsirEdition = ed
                                        QuranRepository.saveTafsirEdition(context, ed)
                                    },
                                    label = { Text(ed.labelAr) }
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { tafsirFontSize = (tafsirFontSize - 2).coerceAtLeast(13) }) {
                                Icon(Icons.Rounded.TextDecrease, contentDescription = "تصغير خط التفسير", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { tafsirFontSize = (tafsirFontSize + 2).coerceAtMost(24) }) {
                                Icon(Icons.Rounded.TextIncrease, contentDescription = "تكبير خط التفسير", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    val shownTafsir = ayah.tafsirFor(tafsirEdition)
                    if (shownTafsir.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(tafsirEdition.labelAr, style = MaterialTheme.typography.labelLarge, color = Teal600, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = shownTafsir,
                                    fontSize = tafsirFontSize.sp,
                                    lineHeight = (tafsirFontSize * 1.65).sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            inspectedAyah = null
                            onAskAiAboutAyah(activeSurah.nameAr, ayah.numberInSurah, ayah.textUthmani)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Sapphire900, contentColor = Amber500),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("ask_ai_about_ayah_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تدبّر وتفسير أعمق بالمساعد الذكي", fontWeight = FontWeight.Bold)
                    }

                    // 4 Colored Bookmark Ribbons
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        BookmarkRibbonColor.entries.forEach { ribbon ->
                            Surface(
                                onClick = {
                                    MushafPreferences.saveColoredBookmark(
                                        context,
                                        ColoredBookmark(
                                            colorId = ribbon.id,
                                            surahNumber = activeSurah.number,
                                            surahNameAr = activeSurah.nameAr,
                                            ayahNumber = ayah.numberInSurah,
                                            pageNumber = ayah.page
                                        )
                                    )
                                    QuranRepository.saveBookmark(context, activeSurah.number, activeSurah.nameAr, ayah.numberInSurah)
                                    bookmark = QuranBookmark(activeSurah.number, activeSurah.nameAr, ayah.numberInSurah)
                                    onFeedback("تم حفظ ${ribbon.labelAr} عند ${activeSurah.nameAr} آية ${ayah.numberInSurah}")
                                },
                                shape = RoundedCornerShape(50),
                                color = ribbon.color.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, ribbon.color.copy(alpha = 0.55f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = ribbon.color, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = ribbon.labelAr.removePrefix("فاصلة "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ribbon.color,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }

                    // Personal Tadabbur / Reflection Note
                    var ayahNote by remember(ayah.globalNumber) {
                        mutableStateOf(MushafPreferences.getNoteForAyah(context, ayah.globalNumber))
                    }
                    OutlinedTextField(
                        value = ayahNote,
                        onValueChange = {
                            ayahNote = it
                            MushafPreferences.saveNoteForAyah(context, ayah.globalNumber, it)
                        },
                        label = { Text("خاطرة أو تدبّر شخصي لهذه الآية") },
                        maxLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                QuranRepository.saveBookmark(context, activeSurah.number, activeSurah.nameAr, ayah.numberInSurah)
                                bookmark = QuranBookmark(activeSurah.number, activeSurah.nameAr, ayah.numberInSurah)
                                inspectedAyah = null
                                onFeedback("تم حفظ العلامة عند ${activeSurah.nameAr} آية ${ayah.numberInSurah}")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("علامة")
                        }
                        Button(
                            onClick = {
                                clipboard.setText(AnnotatedString("${ayah.textUthmani} [${activeSurah.nameAr}: ${ayah.numberInSurah}]"))
                                inspectedAyah = null
                                onFeedback("تم نسخ الآية الكريمة.")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Sapphire700),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("نسخ")
                        }
                        Button(
                            onClick = {
                                shareAyah(activeSurah, ayah)
                                inspectedAyah = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Amber600, contentColor = Sapphire900),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("مشاركة")
                        }
                    }
                }
            }
        }
    } else {
        // 114-Surah Directory Screen
        val filteredSurahs = remember(surahs, searchQuery, filterType, downloadVersion, selectedReciter) {
            surahs.filter { s ->
                val matchesType = when (filterType) {
                    "مكية" -> s.revelationType.equals("Meccan", ignoreCase = true)
                    "مدنية" -> s.revelationType.equals("Medinan", ignoreCase = true)
                    "بدون إنترنت" -> QuranOfflineManager.isAudioDownloaded(context, selectedReciter, s.number)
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

        Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text("المصحف الشريف", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(
                                    text = "114 سورة • ${QuranReciters.all.size} قارئاً • الميسر والجلالين",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    onClick = { showDownloadsSheet = true },
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White.copy(alpha = 0.14f),
                                    modifier = Modifier.testTag("manage_offline_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.OfflinePin, contentDescription = "إدارة التنزيلات", tint = Amber500, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("${downloadedList.size}", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Surface(
                                    onClick = { showReciterSheet = true },
                                    shape = RoundedCornerShape(12.dp),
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
                        }

                        Surface(
                            onClick = {
                                fullMushafPage = QuranRepository.getLastMushafPage(context)
                                showFullMushafPages = true
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = Amber500,
                            modifier = Modifier.fillMaxWidth().testTag("open_full_madani_mushaf_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                    Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = Sapphire900, modifier = Modifier.size(22.dp))
                                    Column {
                                        Text(
                                            text = "المصحف المدني الكامل (٦٠٤ صفحة)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Sapphire900
                                        )
                                        Text(
                                            text = "نسخة مصورة • خط عثماني وتجويد • ختمة ${QuranRepository.toArabicDigits(khatmahState.percentInt)}٪ • ص ${QuranRepository.toArabicDigits(fullMushafPage)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Sapphire900.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Text(
                                    text = "افتح",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Sapphire900
                                )
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(
                                listOf(
                                    0 to "السور (114)",
                                    1 to "الأجزاء (30)",
                                    2 to "الأحكام والتجويد"
                                )
                            ) { (mode, label) ->
                                val sel = directoryMode == mode
                                FilterChip(
                                    selected = sel,
                                    onClick = { directoryMode = mode },
                                    label = { Text(label, fontWeight = FontWeight.Bold) },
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
                                    modifier = Modifier.testTag("quran_mode_chip_$mode")
                                )
                            }
                        }

                        if (directoryMode == 0) {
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
                                items(listOf("الكل", "مكية", "مدنية", "بدون إنترنت")) { type ->
                                    val sel = filterType == type
                                    FilterChip(
                                        selected = sel,
                                        onClick = { filterType = type },
                                        label = { Text(type, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = Color.White.copy(alpha = 0.08f),
                                            labelColor = Color.White,
                                            selectedContainerColor = Teal600,
                                            selectedLabelColor = Color.White
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = sel,
                                            borderColor = Color.White.copy(alpha = 0.2f),
                                            selectedBorderColor = Teal600
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            when {
                directoryMode == 1 -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 860.dp)
                            .align(Alignment.CenterHorizontally),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Amber500.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, Amber600.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "فهرس الأجزاء الثلاثين الكامل",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "اضغط على أي جزء للانتقال مباشرة إلى بدايته في المصحف الشريف",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        onClick = {
                                            silentMushafMode = true
                                            onFeedback("سيُفتح المصحف في الوضع الصامت للحفظ والتلاوة.")
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = if (silentMushafMode) Sapphire900 else MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.VolumeOff,
                                                contentDescription = null,
                                                tint = if (silentMushafMode) Amber500 else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = if (silentMushafMode) "صامت ✓" else "مصحف صامت",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (silentMushafMode) Amber500 else MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        items(QuranReferenceData.juzIndex, key = { it.number }) { juz ->
                            Surface(
                                onClick = {
                                    val target = surahs.firstOrNull { it.number == juz.startSurahNumber }
                                    if (target != null) {
                                        activeJuzHint = juz
                                        openSurah(target)
                                    } else {
                                        onFeedback("جاري تحميل فهرس السور...")
                                    }
                                },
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
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Sapphire900),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${juz.number}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Amber500,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = juz.titleAr,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${juz.startSurahNameAr} • الآية ${juz.startAyahNumber}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Teal600,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = juz.firstWordsAr,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 16.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                directoryMode == 2 -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 860.dp)
                            .align(Alignment.CenterHorizontally),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Sapphire900,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    IslamicGeometricOverlay(color = Amber500, alpha = 0.08f, modifier = Modifier.matchParentSize())
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "دليل أحكام التجويد وعلامات المصحف",
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 23.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Amber500
                                        )
                                        Text(
                                            text = "مرجع مبسّط وشامل لأحكام التلاوة، والوقوف، والمدود، وآداب الحفظ المتقن مع أمثلة قرآنية.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }
                        }

                        items(QuranReferenceData.tajweedTopics, key = { it.id }) { topic ->
                            val isExpanded = expandedTajweedId == topic.id
                            TajweedTopicCard(
                                topic = topic,
                                isExpanded = isExpanded,
                                onToggle = {
                                    expandedTajweedId = if (isExpanded) null else topic.id
                                }
                            )
                        }
                    }
                }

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
                            Button(onClick = loadSurahList) { Text("إعادة التحميل") }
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
                                        onClick = { surahs.firstOrNull { it.number == bm.surahNumber }?.let { openSurah(it) } },
                                        shape = RoundedCornerShape(18.dp),
                                        color = Amber500.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, Amber600.copy(alpha = 0.6f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = Amber600, modifier = Modifier.size(28.dp))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("متابعة القراءة", style = MaterialTheme.typography.labelSmall, color = Amber600, fontWeight = FontWeight.Bold)
                                                Text("${bm.surahNameAr} • الآية ${bm.ayahNumber}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            }
                                            Text("فتح", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                }
                            }
                        }

                        items(filteredSurahs, key = { it.number }) { surah ->
                            val dlKey = "${selectedReciter.id}_${surah.number}"
                            val isDownloaded = remember(downloadVersion, dlKey) {
                                QuranOfflineManager.isAudioDownloaded(context, selectedReciter, surah.number)
                            }
                            val dlPercent = activeDownloadPercents[dlKey]
                            val thisPlaying = isPlaying && playingSurahNumber == surah.number && playingGlobalAyah == 0

                            Surface(
                                onClick = { openSurah(surah) },
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isDownloaded) SuccessGreen.copy(alpha = 0.45f)
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("${surah.number}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = surah.nameAr,
                                                fontFamily = AmiriFontFamily,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (isDownloaded) {
                                                Surface(shape = RoundedCornerShape(50), color = SuccessGreen.copy(alpha = 0.14f)) {
                                                    Text(
                                                        "أوفلاين",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = SuccessGreen,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "${surah.revelationLabelAr} • ${surah.numberOfAyahs} آية • ${surah.englishName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    // Offline download button / progress indicator
                                    if (dlPercent != null) {
                                        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp, color = Teal600)
                                            Text("$dlPercent%", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        }
                                    } else {
                                        IconButton(
                                            onClick = {
                                                if (isDownloaded) {
                                                    showDownloadsSheet = true
                                                } else {
                                                    startSurahDownload(surah, selectedReciter)
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (isDownloaded) Icons.Rounded.OfflinePin else Icons.Rounded.Download,
                                                contentDescription = if (isDownloaded) "متاحة بدون إنترنت" else "تنزيل ${surah.nameAr} بدون إنترنت",
                                                tint = if (isDownloaded) SuccessGreen else MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }

                                    IconButton(onClick = { playFullSurah(surah, selectedReciter) }) {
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
        ReciterPickerSheet(
            selectedReciter = selectedReciter,
            onSelect = { reciter ->
                selectedReciter = reciter
                QuranRepository.saveReciterId(context, reciter.id)
                showReciterSheet = false
                val current = selectedSurah
                if (current != null && isPlaying) {
                    playFullSurah(current, reciter)
                }
                onFeedback("تم اختيار القارئ: ${reciter.nameAr}")
            },
            onDismiss = { showReciterSheet = false }
        )
    }

    if (showDownloadsSheet) {
        OfflineDownloadsSheet(
            reciter = selectedReciter,
            surahs = surahs,
            downloadedItems = downloadedList,
            totalBytes = totalOfflineBytes,
            isBatchDownloading = isBatchDownloading,
            batchLabel = batchLabel,
            batchProgress = batchProgress,
            onDownloadJuzAmma = downloadJuzAmma,
            onDeleteItem = { item ->
                QuranOfflineManager.deleteSurahAudio(context, item.reciterId, item.surahNumber)
                downloadVersion++
                onFeedback("تم حذف التلاوة لتوفير المساحة.")
            },
            onClearAll = {
                QuranOfflineManager.clearAllAudio(context)
                downloadVersion++
                onFeedback("تم مسح جميع التلاوات المنزلة.")
            },
            onDismiss = { showDownloadsSheet = false }
        )
    }
}

@Composable
private fun TajweedTopicCard(
    topic: TajweedTopic,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isExpanded) Amber600.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = topic.titleAr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Amber500.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = topic.badgeAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = Amber600,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = topic.subtitleAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "طي القسم" else "عرض الأحكام",
                    tint = Amber600
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    topic.rules.forEach { rule ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = rule.nameAr,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Teal600
                                    )
                                    if (rule.lettersAr.isNotBlank()) {
                                        Text(
                                            text = rule.lettersAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Amber600,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    text = rule.explanationAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, Amber600.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                        Text(
                                            text = rule.exampleAr,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 18.sp,
                                            lineHeight = 30.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (rule.exampleRefAr.isNotBlank()) {
                                            Text(
                                                text = rule.exampleRefAr,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
}
