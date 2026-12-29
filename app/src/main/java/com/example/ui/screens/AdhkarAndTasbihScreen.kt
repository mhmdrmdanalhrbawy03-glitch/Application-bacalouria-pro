package com.example.ui.screens

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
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
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.data.AdhkarData
import com.example.data.DhikrItem
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal500
import com.example.ui.theme.Teal600
import java.util.Locale

@Composable
fun AdhkarAndTasbihScreen(
    onOpenPrayerAndAdhan: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Adhkar, 1 = Tasbih
    var selectedCategory by remember { mutableStateOf(AdhkarData.categories.first()) }
    val counts = remember { mutableStateMapOf<String, Int>() }

    // Arabic TextToSpeech auto-reader for Adhkar
    var ttsReady by remember { mutableStateOf(false) }
    var isAutoReading by remember { mutableStateOf(false) }
    var readingIndex by remember { mutableIntStateOf(0) }

    val categoryItems = remember(selectedCategory) {
        AdhkarData.all.filter { it.category == selectedCategory }
    }

    var ttsInstance by remember { mutableStateOf<TextToSpeech?>(null) }

    fun speakItemAt(items: List<DhikrItem>, index: Int) {
        val tts = ttsInstance ?: return
        if (!ttsReady || items.isEmpty()) return
        val safeIdx = index.coerceIn(0, items.lastIndex)
        readingIndex = safeIdx
        val dhikr = items[safeIdx]
        val utteranceId = "dhikr_$safeIdx"
        tts.speak(dhikr.text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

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

    DisposableEffect(categoryItems, isAutoReading, ttsInstance, ttsReady) {
        val tts = ttsInstance
        if (tts != null) {
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    if (isAutoReading && categoryItems.isNotEmpty()) {
                        val finishedIdx = utteranceId?.removePrefix("dhikr_")?.toIntOrNull() ?: readingIndex
                        val nextIdx = finishedIdx + 1
                        if (nextIdx < categoryItems.size) {
                            readingIndex = nextIdx
                            tts.speak(categoryItems[nextIdx].text, TextToSpeech.QUEUE_FLUSH, null, "dhikr_$nextIdx")
                        } else {
                            isAutoReading = false
                            readingIndex = 0
                        }
                    }
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    isAutoReading = false
                }
            })
        }
        onDispose {}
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
                            text = "اضبط مواقيت الصلاة وتشغيل الأذكار تلقائياً",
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
                    isAutoReading = false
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
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 860.dp)
            ) {
                items(AdhkarData.categories) { cat ->
                    val sel = selectedCategory == cat
                    FilterChip(
                        selected = sel,
                        onClick = {
                            selectedCategory = cat
                            readingIndex = 0
                            isAutoReading = false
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

            Spacer(modifier = Modifier.height(6.dp))

            // Voice auto-reader control bar
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Teal600.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, Teal600.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = Teal600, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAutoReading) "جاري قراءة $selectedCategory..." else "قراءة الأذكار صوتياً تلقائياً",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Sapphire800
                        )
                        Text(
                            text = if (ttsReady) "الذكر ${readingIndex + 1} من ${categoryItems.size}" else "جاري تجهيز الصوت العربي...",
                            style = MaterialTheme.typography.labelSmall,
                            color = Teal600
                        )
                    }
                    IconButton(
                        onClick = {
                            if (isAutoReading) {
                                isAutoReading = false
                                runCatching { ttsInstance?.stop() }
                            } else {
                                isAutoReading = true
                                speakItemAt(categoryItems, readingIndex)
                            }
                        },
                        enabled = ttsReady && categoryItems.isNotEmpty()
                    ) {
                        Icon(
                            imageVector = if (isAutoReading) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isAutoReading) "إيقاف القراءة" else "تشغيل الأذكار صوتياً",
                            tint = Sapphire800
                        )
                    }
                    if (isAutoReading) {
                        IconButton(
                            onClick = {
                                val next = (readingIndex + 1) % categoryItems.size
                                speakItemAt(categoryItems, next)
                            }
                        ) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "الذكر التالي", tint = Teal600)
                        }
                        IconButton(
                            onClick = {
                                isAutoReading = false
                                readingIndex = 0
                                runCatching { ttsInstance?.stop() }
                            }
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = "إنهاء", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 860.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(categoryItems, key = { it.id }) { item ->
                    val idx = categoryItems.indexOf(item)
                    val isBeingRead = isAutoReading && idx == readingIndex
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
                        color = when {
                            isBeingRead -> Teal600.copy(alpha = 0.1f)
                            done -> SuccessGreen.copy(alpha = 0.09f)
                            else -> MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            if (isBeingRead) 1.5.dp else 1.dp,
                            when {
                                isBeingRead -> Teal600
                                done -> SuccessGreen.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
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
                                            isAutoReading = false
                                            speakItemAt(categoryItems, idx)
                                        },
                                        enabled = ttsReady
                                    ) {
                                        Icon(Icons.Rounded.RecordVoiceOver, contentDescription = "سماع الذكر", tint = Teal600, modifier = Modifier.size(18.dp))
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
                    label = { Text(p.phrase.take(18), fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal) },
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
