package com.example.ui.screens

import android.speech.tts.TextToSpeech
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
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

@Composable
fun AdhkarAndTasbihScreen(
    onOpenPrayerAndAdhan: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Adhkar, 1 = Tasbih
    var selectedCategory by remember { mutableStateOf(AdhkarData.categories.first()) }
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

    // Optional single-item Arabic TTS fallback (only for individual tap on a dhikr card)
    var ttsReady by remember { mutableStateOf(false) }
    var ttsInstance by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(context) {
        var holder: TextToSpeech? = null
        holder = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                holder?.language = Locale.forLanguageTag("ar")
                holder?.setSpeechRate(0.92f)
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

    val categoryItems = remember(selectedCategory) {
        AdhkarData.all.filter { it.category == selectedCategory }
    }
    val categoryTracks = remember(selectedCategory) {
        AdhkarAudioCatalog.tracksForCategory(selectedCategory)
    }
    var selectedTrackId by remember(selectedCategory) {
        mutableStateOf(AdhkarAudioCatalog.primaryTrackForCategory(selectedCategory).id)
    }
    val activeTrack = remember(selectedTrackId, categoryTracks) {
        categoryTracks.firstOrNull { it.id == selectedTrackId } ?: categoryTracks.first()
    }

    val isActiveTrackPlaying = playingTrackId == activeTrack.id
    val isActiveDownloaded = downloadedIds.contains(activeTrack.id)
    val isActiveDownloading = downloadingTrackId == activeTrack.id
    val currentlyPlayingRadio = remember(playingTrackId) {
        AdhkarAudioCatalog.liveRadios.firstOrNull { it.id == playingTrackId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Quick link to automatic Adhan & scheduled Adhkar reminders
        Surface(
            onClick = onOpenPrayerAndAdhan,
            shape = RoundedCornerShape(16.dp),
            color = Sapphire900,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 860.dp)
                .padding(horizontal = 16.dp)
                .testTag("adhkar_open_prayer_banner")
        ) {
            Row(
                modifier = Modifier
                    .background(Brush.horizontalGradient(listOf(Sapphire900, Sapphire800)))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = Amber500, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "الأذان والتذكير التلقائي بالأذكار",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "تشغيل صوتي تلقائي لأذكار الصباح والمساء والمؤذن المختار",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(shape = RoundedCornerShape(50), color = Amber500) {
                    Text(
                        "ضبط",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Sapphire900,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .padding(horizontal = 16.dp)
                .testTag("adhkar_segmented_row")
        ) {
            SegmentedButton(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                icon = { Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp)) }
            ) {
                Text("الأذكار والأدعية")
            }
            SegmentedButton(
                selected = selectedTab == 1,
                onClick = {
                    runCatching { ttsInstance?.stop() }
                    selectedTab = 1
                },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) }
            ) {
                Text("السبحة الإلكترونية")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (selectedTab == 0) {
            val haptics = LocalHapticFeedback.current
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 860.dp),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. Category Chips
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(AdhkarData.categories) { cat ->
                            val sel = selectedCategory == cat
                            FilterChip(
                                selected = sel,
                                onClick = {
                                    selectedCategory = cat
                                    runCatching { ttsInstance?.stop() }
                                },
                                label = { Text(cat, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Sapphire800,
                                    selectedLabelColor = Amber500
                                )
                            )
                        }
                    }
                }

                // 2. Real Sheikh Adhkar Audio Player Card (MP3 + Offline Cache + Seekbar)
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Sapphire900,
                        border = BorderStroke(1.dp, Amber500.copy(alpha = 0.45f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("adhkar_sheikh_audio_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF062C22), Sapphire900, Color(0xFF0D4434))
                                    )
                                )
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = {
                                        runCatching { ttsInstance?.stop() }
                                        AdhkarAudioManager.playOrToggle(context, activeTrack)
                                    },
                                    shape = CircleShape,
                                    color = Amber500,
                                    modifier = Modifier.size(48.dp).testTag("adhkar_audio_play_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        when {
                                            isActiveTrackPlaying && isBuffering -> CircularProgressIndicator(
                                                modifier = Modifier.size(22.dp),
                                                strokeWidth = 2.5.dp,
                                                color = Sapphire900
                                            )
                                            isActiveTrackPlaying -> Icon(
                                                Icons.Rounded.Pause,
                                                contentDescription = "إيقاف مؤقت",
                                                tint = Sapphire900,
                                                modifier = Modifier.size(26.dp)
                                            )
                                            else -> Icon(
                                                Icons.Rounded.PlayArrow,
                                                contentDescription = "تشغيل الأذكار بصوت حقيقي",
                                                tint = Sapphire900,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.GraphicEq,
                                            contentDescription = null,
                                            tint = Amber500,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isActiveDownloaded) "جاهز بدون إنترنت" else "صوت حقيقي — حصن المسلم",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isActiveDownloaded) Color(0xFF86EFAC) else Amber500,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = activeTrack.titleAr,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = activeTrack.reciterAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.72f),
                                        maxLines = 1
                                    )
                                }

                                // One-tap Offline Download button
                                IconButton(
                                    onClick = {
                                        if (!isActiveDownloading && !isActiveDownloaded) {
                                            scope.launch {
                                                AdhkarAudioManager.downloadTrack(context, activeTrack)
                                            }
                                        }
                                    },
                                    modifier = Modifier.testTag("adhkar_audio_download_button")
                                ) {
                                    when {
                                        isActiveDownloading -> CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp,
                                            color = Amber500
                                        )
                                        isActiveDownloaded -> Icon(
                                            Icons.Rounded.CloudDone,
                                            contentDescription = "تم التنزيل للاستماع بدون إنترنت",
                                            tint = Color(0xFF86EFAC)
                                        )
                                        else -> Icon(
                                            Icons.Rounded.CloudDownload,
                                            contentDescription = "تنزيل المقطع بدون إنترنت",
                                            tint = Amber500
                                        )
                                    }
                                }

                                if (playingTrackId != null) {
                                    IconButton(onClick = { AdhkarAudioManager.stop() }) {
                                        Icon(Icons.Rounded.Stop, contentDescription = "إيقاف الصوت", tint = Color(0xFFFCA5A5))
                                    }
                                }
                            }

                            // Multiple tracks in this category
                            if (categoryTracks.size > 1) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(categoryTracks, key = { it.id }) { tr ->
                                        val isSel = tr.id == activeTrack.id
                                        Surface(
                                            onClick = {
                                                selectedTrackId = tr.id
                                                AdhkarAudioManager.playTrack(context, tr)
                                            },
                                            shape = RoundedCornerShape(50),
                                            color = if (isSel) Amber500 else Color.White.copy(alpha = 0.12f),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                                Text(
                                                    text = tr.titleAr,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSel) Sapphire900 else Color.White,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Seekbar while playing this MP3 track
                            if (isActiveTrackPlaying && durationMs > 0) {
                                Column {
                                    Slider(
                                        value = positionMs.toFloat().coerceIn(0f, durationMs.toFloat()),
                                        onValueChange = { pos ->
                                            positionMs = pos.toInt()
                                            AdhkarAudioManager.seekTo(pos.toInt())
                                        },
                                        valueRange = 0f..durationMs.toFloat().coerceAtLeast(1f),
                                        colors = SliderDefaults.colors(
                                            thumbColor = Amber500,
                                            activeTrackColor = Amber500,
                                            inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                                        ),
                                        modifier = Modifier.height(26.dp)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(formatAudioMs(positionMs), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                                        Text(formatAudioMs(durationMs), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                                    }
                                }
                            }

                            if (!audioError.isNullOrBlank()) {
                                Text(
                                    text = audioError.orEmpty(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFCA5A5)
                                )
                            }
                        }
                    }
                }

                // 3. Live 24/7 Sheikh Radios Strip (أذكار الصباح/المساء، الرقية، التفسير، السيرة)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Radio, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                                Text("إذاعات الأذكار والرقية المباشرة 24/7", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Sapphire900)
                            }
                            if (currentlyPlayingRadio != null) {
                                Text("يعمل الآن", style = MaterialTheme.typography.labelSmall, color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                            }
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(AdhkarAudioCatalog.liveRadios, key = { it.id }) { radio ->
                                val isLivePlaying = playingTrackId == radio.id
                                LiveRadioChip(
                                    track = radio,
                                    isPlaying = isLivePlaying,
                                    isBuffering = isLivePlaying && isBuffering,
                                    onClick = { AdhkarAudioManager.playOrToggle(context, radio) }
                                )
                            }
                        }
                    }
                }

                // 4. Individual Adhkar Cards
                items(categoryItems, key = { it.id }) { item ->
                    val current = counts[item.id] ?: 0
                    val done = current >= item.targetCount
                    val progress = (current.toFloat() / item.targetCount.toFloat()).coerceIn(0f, 1f)

                    Surface(
                        onClick = {
                            if (!done) {
                                counts[item.id] = current + 1
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = if (done) SuccessGreen.copy(alpha = 0.09f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (done) SuccessGreen.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                        ),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = item.text,
                                fontSize = 18.sp,
                                lineHeight = 32.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (item.virtue.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = item.virtue,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Teal600
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                color = if (done) SuccessGreen else Amber600,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50))
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (done) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("تم بحمد الله", style = MaterialTheme.typography.labelLarge, color = SuccessGreen, fontWeight = FontWeight.Bold)
                                    } else {
                                        Text("اضغط للعد: $current / ${item.targetCount}", style = MaterialTheme.typography.labelLarge, color = Sapphire800, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            AdhkarAudioManager.stop()
                                            ttsInstance?.speak(item.text, TextToSpeech.QUEUE_FLUSH, null, "single_${item.id}")
                                        },
                                        enabled = ttsReady
                                    ) {
                                        Icon(Icons.Rounded.RecordVoiceOver, contentDescription = "نطق هذا الذكر فقط", tint = Teal600, modifier = Modifier.size(18.dp))
                                    }
                                    if (current > 0) {
                                        IconButton(onClick = { counts[item.id] = 0 }) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = "تصفير", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            TasbihCounterView()
        }
    }
}

@Composable
private fun LiveRadioChip(
    track: AdhkarAudioTrack,
    isPlaying: Boolean,
    isBuffering: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isPlaying) Sapphire900 else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isPlaying) Amber500 else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        ),
        modifier = Modifier.widthIn(min = 160.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (isPlaying) Color(0xFFDC2626) else Color(0xFFDC2626).copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isBuffering -> CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                    isPlaying -> Icon(Icons.Rounded.Pause, contentDescription = "إيقاف", tint = Color.White, modifier = Modifier.size(18.dp))
                    else -> Icon(Icons.Rounded.PlayArrow, contentDescription = "تشغيل البث", tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                }
            }
            Column {
                Text(
                    text = track.titleAr,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isPlaying) Color.White else Sapphire900,
                    maxLines = 1
                )
                Text(
                    text = if (isPlaying) "بث مباشر يعمل الآن" else "بث مباشر 24/7",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isPlaying) Amber500 else Teal600
                )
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
    val progress = (countInRound.toFloat() / phrase.target.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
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
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Sapphire800,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = phrase.reward,
                style = MaterialTheme.typography.bodySmall,
                color = Teal600,
                textAlign = TextAlign.Center
            )
        }

        Surface(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                totalCount++
                if (countInRound + 1 >= phrase.target) {
                    countInRound = 0
                    rounds++
                } else {
                    countInRound++
                }
            },
            shape = CircleShape,
            color = Sapphire900,
            shadowElevation = 10.dp,
            modifier = Modifier.size(230.dp).testTag("tasbih_tap_button")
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
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Bold,
                        color = Amber500
                    )
                    Text(
                        text = "من ${phrase.target}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Icon(Icons.Rounded.TouchApp, contentDescription = "اضغط للتسبيح", tint = Teal500, modifier = Modifier.size(20.dp))
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$rounds", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Teal600)
                    Text("الدورات المكتملة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$totalCount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Sapphire800)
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
