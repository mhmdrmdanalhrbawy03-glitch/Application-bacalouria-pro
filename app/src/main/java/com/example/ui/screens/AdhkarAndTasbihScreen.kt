package com.example.ui.screens

import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AdhkarData
import com.example.prayer.AdhkarAudioCatalog
import com.example.prayer.AdhkarAudioManager
import com.example.prayer.AdhkarAudioTrack
import com.example.ui.components.IslamicGeometricOverlay
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CrimsonLive
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal500
import com.example.ui.theme.Teal600
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private fun formatAudioMs(ms: Int): String {
    if (ms <= 0) return "00:00"
    val totalSec = ms / 1000
    val m = totalSec / 60
    val s = totalSec % 60
    return String.format(Locale.US, "%02d:%02d", m, s)
}

private fun categoryIcon(cat: String): ImageVector = when {
    cat.contains("صباح") -> Icons.Rounded.WbSunny
    cat.contains("مساء") -> Icons.Rounded.NightsStay
    cat.contains("صلاة") -> Icons.Rounded.Mosque
    cat.contains("نوم") || cat.contains("استيقاظ") -> Icons.Rounded.Bedtime
    cat.contains("منزل") || cat.contains("سفر") -> Icons.Rounded.Home
    cat.contains("مسجد") || cat.contains("وضوء") -> Icons.Rounded.Mosque
    cat.contains("قرآن") -> Icons.AutoMirrored.Rounded.MenuBook
    else -> Icons.Rounded.Favorite
}

@Composable
fun AdhkarAndTasbihScreen(
    onOpenPrayerAndAdhan: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 0 = Categories Grid, 1 = Live 24/7 Radios, 2 = Tasbih
    var selectedTab by remember { mutableIntStateOf(0) }
    // When non-null, user is inside the serene focused reader for that category
    var openedCategory by remember { mutableStateOf<String?>(null) }
    val counts = remember { mutableStateMapOf<String, Int>() }

    // Real Sheikh MP3 & 24/7 Live Radio State
    val playingTrackId by AdhkarAudioManager.playingTrackId.collectAsStateWithLifecycle()
    val isBuffering by AdhkarAudioManager.isBuffering.collectAsStateWithLifecycle()
    val downloadingTrackId by AdhkarAudioManager.downloadingTrackId.collectAsStateWithLifecycle()
    val downloadedIds by AdhkarAudioManager.downloadedIds.collectAsStateWithLifecycle()
    val audioError by AdhkarAudioManager.errorMessage.collectAsStateWithLifecycle()

    var positionMs by remember { mutableIntStateOf(0) }
    var durationMs by remember { mutableIntStateOf(0) }

    LaunchedEffect(context) {
        AdhkarAudioManager.refreshDownloadedCache(context)
    }

    LaunchedEffect(playingTrackId, isBuffering) {
        while (playingTrackId != null && !isBuffering) {
            positionMs = AdhkarAudioManager.currentPositionMs()
            durationMs = AdhkarAudioManager.durationMs()
            delay(500L)
        }
        if (playingTrackId == null) {
            positionMs = 0
            durationMs = 0
        }
    }

    var ttsReady by remember { mutableStateOf(false) }
    var ttsInstance by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(context) {
        var holder: TextToSpeech? = null
        holder = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                holder?.language = Locale.forLanguageTag("ar")
                holder?.setSpeechRate(0.9f)
                ttsReady = true
            }
        }
        ttsInstance = holder
        onDispose {
            runCatching {
                holder.stop()
                holder.shutdown()
            }
            ttsInstance = null
        }
    }

    val activeCategory = openedCategory
    if (activeCategory != null) {
        BackHandler {
            runCatching { ttsInstance?.stop() }
            openedCategory = null
        }

        FocusedAdhkarReaderView(
            category = activeCategory,
            counts = counts,
            playingTrackId = playingTrackId,
            isBuffering = isBuffering,
            downloadingTrackId = downloadingTrackId,
            downloadedIds = downloadedIds,
            audioError = audioError,
            positionMs = positionMs,
            durationMs = durationMs,
            ttsReady = ttsReady,
            onSpeakSingle = { id, text ->
                AdhkarAudioManager.stop()
                ttsInstance?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "single_$id")
            },
            onPlayToggleTrack = { tr ->
                runCatching { ttsInstance?.stop() }
                AdhkarAudioManager.playOrToggle(context, tr)
            },
            onDownloadTrack = { tr ->
                scope.launch { AdhkarAudioManager.downloadTrack(context, tr) }
            },
            onSeekTrack = { pos ->
                positionMs = pos
                AdhkarAudioManager.seekTo(pos)
            },
            onStopAudio = { AdhkarAudioManager.stop() },
            onBack = {
                runCatching { ttsInstance?.stop() }
                openedCategory = null
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Serene Luxury Emerald Header
        Surface(color = Sapphire900, shadowElevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(Sapphire900, Sapphire800)))
            ) {
                IslamicGeometricOverlay(color = Amber500, alpha = 0.08f, modifier = Modifier.matchParentSize())
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp)
                        .align(Alignment.Center)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "حصن المسلم والأذكار",
                                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = AmiriFontFamily),
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "أذكار مأثورة بالصوت الحقيقي • إذاعات مباشرة • سبحة",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                        Surface(
                            onClick = onOpenPrayerAndAdhan,
                            shape = RoundedCornerShape(12.dp),
                            color = Amber500.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, Amber500.copy(alpha = 0.5f)),
                            modifier = Modifier.testTag("adhkar_open_prayer_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = "ضبط التذكير", tint = Amber500, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("التذكير", style = MaterialTheme.typography.labelSmall, color = Amber500, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Clean 3-tab Pill Bar
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth().testTag("adhkar_segmented_row")
                    ) {
                        Row(
                            modifier = Modifier.padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AdhkarTabPill(
                                label = "الأذكار",
                                icon = Icons.Rounded.Spa,
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                modifier = Modifier.weight(1f)
                            )
                            AdhkarTabPill(
                                label = "الإذاعات",
                                icon = Icons.Rounded.Radio,
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                modifier = Modifier.weight(1f)
                            )
                            AdhkarTabPill(
                                label = "السبحة",
                                icon = Icons.Rounded.AutoAwesome,
                                selected = selectedTab == 2,
                                onClick = {
                                    runCatching { ttsInstance?.stop() }
                                    selectedTab = 2
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        AnimatedContent(targetState = selectedTab, label = "adhkar_tab", modifier = Modifier.weight(1f)) { tab ->
            when (tab) {
                0 -> {
                    // Clean 2-Column Hisn al-Muslim Category Grid with Completion Rings
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 156.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 860.dp)
                    ) {
                        items(AdhkarData.categories, key = { it }) { cat ->
                            val itemsInCat = remember(cat) { AdhkarData.all.filter { it.category == cat } }
                            val completedCount = itemsInCat.count { (counts[it.id] ?: 0) >= it.targetCount }
                            val progress = if (itemsInCat.isEmpty()) 0f else completedCount.toFloat() / itemsInCat.size.toFloat()
                            val isMorningOrEvening = cat.contains("صباح") || cat.contains("مساء")

                            Surface(
                                onClick = { openedCategory = cat },
                                shape = RoundedCornerShape(22.dp),
                                color = if (isMorningOrEvening) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        progress >= 1f -> SuccessGreen.copy(alpha = 0.6f)
                                        isMorningOrEvening -> Amber600.copy(alpha = 0.55f)
                                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                                    }
                                ),
                                shadowElevation = 2.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(
                                                    if (isMorningOrEvening) Amber500.copy(alpha = 0.18f)
                                                    else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = categoryIcon(cat),
                                                contentDescription = null,
                                                tint = if (isMorningOrEvening) Amber600 else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }

                                        // Subtle completion ring
                                        Box(modifier = Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                drawArc(
                                                    color = Color.Gray.copy(alpha = 0.2f),
                                                    startAngle = -90f,
                                                    sweepAngle = 360f,
                                                    useCenter = false,
                                                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                                                )
                                                if (progress > 0f) {
                                                    drawArc(
                                                        color = if (progress >= 1f) SuccessGreen else Amber600,
                                                        startAngle = -90f,
                                                        sweepAngle = 360f * progress,
                                                        useCenter = false,
                                                        style = Stroke(width = 5f, cap = StrokeCap.Round)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "$completedCount/${itemsInCat.size}",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (progress >= 1f) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Text(
                                        text = cat,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (progress >= 1f) "مكتمل بحمد الله" else "${itemsInCat.size} ذكراً • صوت حقيقي",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (progress >= 1f) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Dedicated Calm Live 24/7 Islamic Radios Tab
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize().widthIn(max = 820.dp)
                    ) {
                        item {
                            Text(
                                text = "إذاعات إسلامية مباشرة 24 ساعة",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "بث صوتي متواصل للأذكار والرقية الشرعية والتفسير والسيرة النبوية.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(AdhkarAudioCatalog.liveRadios, key = { it.id }) { radio ->
                            val isPlayingThis = playingTrackId == radio.id
                            LiveRadioCard(
                                track = radio,
                                isPlaying = isPlayingThis,
                                isBuffering = isPlayingThis && isBuffering,
                                onClick = { AdhkarAudioManager.playOrToggle(context, radio) }
                            )
                        }
                    }
                }

                else -> TasbihCounterView()
            }
        }
    }
}

@Composable
private fun AdhkarTabPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Amber500 else Color.Transparent,
        modifier = modifier.height(48.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Sapphire900 else Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Sapphire900 else Color.White,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FocusedAdhkarReaderView(
    category: String,
    counts: MutableMap<String, Int>,
    playingTrackId: String?,
    isBuffering: Boolean,
    downloadingTrackId: String?,
    downloadedIds: Set<String>,
    audioError: String?,
    positionMs: Int,
    durationMs: Int,
    ttsReady: Boolean,
    onSpeakSingle: (String, String) -> Unit,
    onPlayToggleTrack: (AdhkarAudioTrack) -> Unit,
    onDownloadTrack: (AdhkarAudioTrack) -> Unit,
    onSeekTrack: (Int) -> Unit,
    onStopAudio: () -> Unit,
    onBack: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val categoryItems = remember(category) { AdhkarData.all.filter { it.category == category } }
    val categoryTracks = remember(category) { AdhkarAudioCatalog.tracksForCategory(category) }
    var selectedTrackId by remember(category) {
        mutableStateOf(AdhkarAudioCatalog.primaryTrackForCategory(category).id)
    }
    val activeTrack = remember(selectedTrackId, categoryTracks) {
        categoryTracks.firstOrNull { it.id == selectedTrackId } ?: categoryTracks.first()
    }
    val isActivePlaying = playingTrackId == activeTrack.id
    val isActiveDownloaded = downloadedIds.contains(activeTrack.id)
    val isActiveDownloading = downloadingTrackId == activeTrack.id
    val doneCount = categoryItems.count { (counts[it.id] ?: 0) >= it.targetCount }
    val totalProgress by animateFloatAsState(
        targetValue = if (categoryItems.isEmpty()) 0f else doneCount.toFloat() / categoryItems.size.toFloat(),
        animationSpec = spring(),
        label = "cat_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Minimal Focused Header
        Surface(color = Sapphire900, shadowElevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .background(Brush.linearGradient(listOf(Sapphire900, Sapphire800)))
                    .padding(bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("adhkar_reader_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع للأقسام", tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Amber500
                        )
                        Text(
                            text = "تم إنجاز $doneCount من ${categoryItems.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                    if (doneCount > 0 || categoryItems.any { (counts[it.id] ?: 0) > 0 }) {
                        IconButton(onClick = { categoryItems.forEach { counts[it.id] = 0 } }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "إعادة العد", tint = Color.White.copy(alpha = 0.85f))
                        }
                    }
                }
                LinearProgressIndicator(
                    progress = { totalProgress.coerceIn(0f, 1f) },
                    color = Amber500,
                    trackColor = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                )
            }
        }

        // Calm Reader List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 820.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (categoryTracks.size > 1) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categoryTracks, key = { it.id }) { tr ->
                            val isSel = tr.id == activeTrack.id
                            FilterChip(
                                selected = isSel,
                                onClick = {
                                    selectedTrackId = tr.id
                                    onPlayToggleTrack(tr)
                                },
                                label = { Text(tr.titleAr, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }
            }

            items(categoryItems, key = { it.id }) { item ->
                val current = counts[item.id] ?: 0
                val done = current >= item.targetCount
                val itemProgress = (current.toFloat() / item.targetCount.toFloat()).coerceIn(0f, 1f)

                Surface(
                    onClick = {
                        if (!done) {
                            counts[item.id] = current + 1
                            haptics.performHapticFeedback(
                                if (current + 1 >= item.targetCount) HapticFeedbackType.LongPress
                                else HapticFeedbackType.TextHandleMove
                            )
                        }
                    },
                    shape = RoundedCornerShape(22.dp),
                    color = if (done) SuccessGreen.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (done) 1.5.dp else 1.dp,
                        color = if (done) SuccessGreen.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                    ),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = item.text,
                            fontFamily = AmiriFontFamily,
                            fontSize = 22.sp,
                            lineHeight = 40.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (item.virtue.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = item.virtue,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Tactile progress badge
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (done) SuccessGreen.copy(alpha = 0.16f) else Sapphire900,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (done) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                        Text("تم بحمد الله", style = MaterialTheme.typography.labelLarge, color = SuccessGreen, fontWeight = FontWeight.Bold)
                                    } else {
                                        Text(
                                            text = "$current / ${item.targetCount}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Amber500,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "• اضغط للعد",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onSpeakSingle(item.id, item.text) },
                                    enabled = ttsReady
                                ) {
                                    Icon(
                                        Icons.Rounded.RecordVoiceOver,
                                        contentDescription = "نطق الذكر",
                                        tint = Teal600,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                if (current > 0) {
                                    IconButton(onClick = { counts[item.id] = 0 }) {
                                        Icon(
                                            Icons.Rounded.Refresh,
                                            contentDescription = "تصفير",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = { itemProgress },
                            color = if (done) SuccessGreen else Amber600,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
            }
        }

        // Sleek Docked Sheikh MP3 Mini-Player Bar
        Surface(
            color = Sapphire900,
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth().testTag("adhkar_sheikh_audio_card")
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                AnimatedVisibility(visible = isActivePlaying && durationMs > 0) {
                    Column {
                        Slider(
                            value = positionMs.toFloat().coerceIn(0f, durationMs.toFloat()),
                            onValueChange = { onSeekTrack(it.toInt()) },
                            valueRange = 0f..durationMs.toFloat().coerceAtLeast(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = Amber500,
                                activeTrackColor = Amber500,
                                inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                            ),
                            modifier = Modifier.height(22.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(formatAudioMs(positionMs), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                            Text(formatAudioMs(durationMs), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { onPlayToggleTrack(activeTrack) },
                        shape = CircleShape,
                        color = Amber500,
                        modifier = Modifier.size(48.dp).testTag("adhkar_audio_play_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            when {
                                isActivePlaying && isBuffering -> CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = Sapphire900
                                )
                                isActivePlaying -> Icon(Icons.Rounded.Pause, contentDescription = "إيقاف مؤقت", tint = Sapphire900, modifier = Modifier.size(26.dp))
                                else -> Icon(Icons.Rounded.PlayArrow, contentDescription = "تشغيل بصوت الشيخ", tint = Sapphire900, modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeTrack.titleAr,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isActiveDownloaded) "${activeTrack.reciterAr} • أوفلاين" else "${activeTrack.reciterAr} • صوت حقيقي",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isActiveDownloaded) Color(0xFF86EFAC) else Amber500,
                            maxLines = 1
                        )
                    }
                    IconButton(
                        onClick = { if (!isActiveDownloading && !isActiveDownloaded) onDownloadTrack(activeTrack) },
                        modifier = Modifier.testTag("adhkar_audio_download_button")
                    ) {
                        when {
                            isActiveDownloading -> CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Amber500)
                            isActiveDownloaded -> Icon(Icons.Rounded.CloudDone, contentDescription = "محفوظ", tint = Color(0xFF86EFAC))
                            else -> Icon(Icons.Rounded.CloudDownload, contentDescription = "تنزيل", tint = Amber500)
                        }
                    }
                    if (playingTrackId != null) {
                        IconButton(onClick = onStopAudio) {
                            Icon(Icons.Rounded.Stop, contentDescription = "إيقاف", tint = Color(0xFFFCA5A5))
                        }
                    }
                }
                if (!audioError.isNullOrBlank()) {
                    Text(audioError, style = MaterialTheme.typography.labelSmall, color = Color(0xFFFCA5A5))
                }
            }
        }
    }
}

@Composable
private fun LiveRadioCard(
    track: AdhkarAudioTrack,
    isPlaying: Boolean,
    isBuffering: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (isPlaying) Sapphire900 else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isPlaying) Amber500 else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
        ),
        shadowElevation = if (isPlaying) 4.dp else 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isPlaying) CrimsonLive else CrimsonLive.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isBuffering -> CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = Color.White)
                    isPlaying -> Icon(Icons.Rounded.Pause, contentDescription = "إيقاف البث", tint = Color.White)
                    else -> Icon(Icons.Rounded.PlayArrow, contentDescription = "تشغيل البث", tint = CrimsonLive, modifier = Modifier.size(26.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.titleAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isPlaying) Color.White else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isPlaying) "بث مباشر يعمل الآن • 24/7" else track.reciterAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isPlaying) Amber500 else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isPlaying) {
                Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Amber500)
            }
        }
    }
}

@Composable
private fun TasbihCounterView() {
    val haptics = LocalHapticFeedback.current
    var selectedPhraseIndex by remember { mutableIntStateOf(0) }
    var countInRound by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    var rounds by remember { mutableIntStateOf(0) }

    val phrase = AdhkarData.tasbihPhrases[selectedPhraseIndex]
    val progress by animateFloatAsState(
        targetValue = (countInRound.toFloat() / phrase.target.toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "tasbih_ring"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(AdhkarData.tasbihPhrases.indices.toList()) { idx ->
                val p = AdhkarData.tasbihPhrases[idx]
                val sel = idx == selectedPhraseIndex
                FilterChip(
                    selected = sel,
                    onClick = {
                        selectedPhraseIndex = idx
                        countInRound = 0
                    },
                    label = { Text(p.phrase.take(20), fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Sapphire800,
                        selectedLabelColor = Amber500
                    )
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = phrase.phrase,
                fontFamily = AmiriFontFamily,
                fontSize = 28.sp,
                lineHeight = 42.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = phrase.reward,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        Surface(
            onClick = {
                val finishing = countInRound + 1 >= phrase.target
                haptics.performHapticFeedback(
                    if (finishing) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                )
                totalCount++
                if (finishing) {
                    countInRound = 0
                    rounds++
                } else {
                    countInRound++
                }
            },
            shape = CircleShape,
            color = Sapphire900,
            shadowElevation = 12.dp,
            modifier = Modifier.size(238.dp).testTag("tasbih_tap_button")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.radialGradient(listOf(Sapphire800, Sapphire900))),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                    drawArc(
                        color = Color.White.copy(alpha = 0.14f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 16f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Amber500,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(width = 16f, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$countInRound",
                        fontSize = 56.sp,
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Amber500
                    )
                    Text(
                        text = "من ${phrase.target}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Icon(Icons.Rounded.TouchApp, contentDescription = "اضغط للتسبيح", tint = Teal500, modifier = Modifier.size(20.dp))
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$rounds", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Teal600)
                    Text("الدورات المكتملة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$totalCount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("إجمالي التسبيحات", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(
                    onClick = {
                        countInRound = 0
                        totalCount = 0
                        rounds = 0
                    }
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "تصفير السبحة", tint = Amber600)
                }
            }
        }
    }
}
