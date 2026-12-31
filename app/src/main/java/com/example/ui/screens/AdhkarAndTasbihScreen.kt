package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.data.AdhkarPrefs
import com.example.data.DhikrItem
import com.example.prayer.AdhkarAudioCatalog
import com.example.prayer.AdhkarAudioManager
import com.example.prayer.AdhkarAudioTrack
import com.example.ui.components.IslamicGeometricOverlay
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CrimsonLive
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal500
import com.example.ui.theme.Teal600
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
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
    cat.contains("جمعة") -> Icons.AutoMirrored.Rounded.MenuBook
    cat.contains("رزق") -> Icons.Rounded.VolunteerActivism
    cat.contains("شفاء") -> Icons.Rounded.Healing
    cat.contains("منزل") || cat.contains("سفر") -> Icons.Rounded.Home
    cat.contains("مسجد") || cat.contains("وضوء") -> Icons.Rounded.Mosque
    cat.contains("قرآن") -> Icons.AutoMirrored.Rounded.MenuBook
    else -> Icons.Rounded.Favorite
}

private fun smartSuggestedCategory(): Pair<String, String> {
    val cal = Calendar.getInstance()
    val dow = cal.get(Calendar.DAY_OF_WEEK)
    val hour = cal.get(Calendar.HOUR_OF_DAY)
    return when {
        dow == Calendar.FRIDAY && hour in 9..15 ->
            "أذكار الجمعة والكهف" to "جمعة مباركة — لا تنسَ نور سورة الكهف والصلاة على النبي ﷺ"
        hour in 4..11 ->
            "أذكار الصباح" to "وقتك المفضّل الآن: حصّن يومك بأذكار الصباح"
        hour in 15..20 ->
            "أذكار المساء" to "وقتك المفضّل الآن: طمئن قلبك بأذكار المساء"
        hour >= 21 || hour < 4 ->
            "أذكار النوم" to "اختم ليلتك بسكينة أذكار النوم وآية الكرسي"
        else ->
            "بعد الصلاة" to "اذكر الله في كل حين وداوم على تسبيحات ما بعد الصلاة"
    }
}

private fun copyDhikrText(context: Context, item: DhikrItem, onFeedback: (String) -> Unit) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText("ذكر", "${item.text}\n(${item.category} — نور القرآن)"))
    onFeedback("تم نسخ الذكر بنجاح.")
}

private fun shareDhikrText(context: Context, item: DhikrItem) {
    val text = buildString {
        append(item.text)
        if (item.virtue.isNotBlank()) append("\n\nالفضل: ${item.virtue}")
        append("\n— من تطبيق نور القرآن (${item.category})")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "مشاركة الذكر"))
}

@Composable
fun AdhkarAndTasbihScreen(
    initialCategory: String? = null,
    onConsumeInitialCategory: () -> Unit = {},
    onOpenPrayerAndAdhan: () -> Unit = {},
    onOpenQuranSurah: (Int) -> Unit = {},
    onFeedback: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 0 = Categories Grid, 1 = Live 24/7 Radios, 2 = Tasbih
    var selectedTab by remember { mutableIntStateOf(0) }
    var openedCategory by remember { mutableStateOf<String?>(null) }
    var showFavoritesOnly by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    // Persisted daily progress & stats
    val counts = remember {
        mutableStateMapOf<String, Int>().apply {
            putAll(AdhkarPrefs.loadTodayCounts(context))
        }
    }
    var stats by remember { mutableStateOf(AdhkarPrefs.loadStats(context)) }
    var readerFontSp by remember { mutableFloatStateOf(stats.readerFontSizeSp) }

    LaunchedEffect(initialCategory) {
        if (!initialCategory.isNullOrBlank()) {
            selectedTab = 0
            openedCategory = initialCategory
            onConsumeInitialCategory()
        }
    }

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

        val itemsForReader = remember(activeCategory, stats.favoriteIds) {
            if (activeCategory == "__FAVORITES__") {
                AdhkarData.all.filter { it.id in stats.favoriteIds }
            } else {
                AdhkarData.all.filter { it.category == activeCategory }
            }
        }

        val readerTitle = if (activeCategory == "__FAVORITES__") "الأذكار المفضّلة" else activeCategory
        val audioCategory = if (activeCategory == "__FAVORITES__") "أذكار الصباح" else activeCategory

        FocusedAdhkarReaderView(
            title = readerTitle,
            audioCategory = audioCategory,
            items = itemsForReader,
            counts = counts,
            favoriteIds = stats.favoriteIds,
            fontSizeSp = readerFontSp,
            onChangeFontSize = { next ->
                val clamped = next.coerceIn(18f, 30f)
                readerFontSp = clamped
                AdhkarPrefs.saveFontSize(context, clamped)
            },
            onIncrementItem = { item ->
                val next = (counts[item.id] ?: 0) + 1
                counts[item.id] = next
                AdhkarPrefs.saveCount(context, item.id, next, incremented = true)
                stats = AdhkarPrefs.loadStats(context)
            },
            onResetItem = { item ->
                counts[item.id] = 0
                AdhkarPrefs.saveCount(context, item.id, 0, incremented = false)
            },
            onResetCategory = {
                itemsForReader.forEach { counts[it.id] = 0 }
                AdhkarPrefs.resetCategoryCounts(context, itemsForReader.map { it.id })
            },
            onToggleFavorite = { id ->
                val updated = AdhkarPrefs.toggleFavorite(context, id)
                stats = stats.copy(favoriteIds = updated)
            },
            onCopyItem = { copyDhikrText(context, it, onFeedback) },
            onShareItem = { shareDhikrText(context, it) },
            onOpenSurahKahf = if (activeCategory == "أذكار الجمعة والكهف") ({ onOpenQuranSurah(18) }) else null,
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
            onNextCategory = {
                val idx = AdhkarData.categories.indexOf(activeCategory)
                if (idx >= 0) {
                    openedCategory = AdhkarData.categories[(idx + 1) % AdhkarData.categories.size]
                } else {
                    openedCategory = null
                }
            },
            onBack = {
                runCatching { ttsInstance?.stop() }
                openedCategory = null
            }
        )
        return
    }

    val totalItemsTodayDone = AdhkarData.all.count { (counts[it.id] ?: 0) >= it.targetCount }
    val todayTapsSum = counts.values.sum()
    val (suggestedCat, suggestedSubtitle) = remember { smartSuggestedCategory() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Luxury Midnight Lapis Header with Daily Streak & Progress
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
                                text = "${AdhkarData.categories.size} قسماً • ${AdhkarData.all.size} ذكراً موثقاً بالصوت والحفظ اليومي",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                        Surface(
                            onClick = onOpenPrayerAndAdhan,
                            shape = RoundedCornerShape(14.dp),
                            color = Amber500.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, Amber500.copy(alpha = 0.5f)),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("adhkar_open_prayer_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = "ضبط التذكير", tint = Amber500, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("التنبيهات", style = MaterialTheme.typography.labelMedium, color = Amber500, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Daily Streak & Taps Mini Ribbon
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdhkarMiniStatPill(
                            icon = Icons.Rounded.LocalFireDepartment,
                            value = "${stats.streakDays} يوم",
                            label = "الاستمرارية",
                            accent = Amber500,
                            modifier = Modifier.weight(1f)
                        )
                        AdhkarMiniStatPill(
                            icon = Icons.Rounded.CheckCircle,
                            value = "$totalItemsTodayDone / ${AdhkarData.all.size}",
                            label = "مكتمل اليوم",
                            accent = EmeraldGlow,
                            modifier = Modifier.weight(1f)
                        )
                        AdhkarMiniStatPill(
                            icon = Icons.Rounded.Spa,
                            value = "$todayTapsSum",
                            label = "تسبيحة اليوم",
                            accent = Amber500,
                            modifier = Modifier.weight(1f)
                        )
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
                                icon = Icons.Rounded.TouchApp,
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
                    val trimmed = searchQuery.trim()
                    val filteredResults = remember(trimmed) {
                        if (trimmed.isEmpty()) emptyList()
                        else AdhkarData.all.filter {
                            it.text.contains(trimmed, ignoreCase = true) ||
                                it.category.contains(trimmed, ignoreCase = true) ||
                                it.virtue.contains(trimmed, ignoreCase = true)
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 158.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 860.dp)
                    ) {
                        // Search & Favorites Filter Row
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    placeholder = { Text("ابحث في الأذكار والأدعية...", style = MaterialTheme.typography.bodySmall) },
                                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Teal600) },
                                    trailingIcon = if (searchQuery.isNotEmpty()) {
                                        {
                                            IconButton(onClick = { searchQuery = "" }) {
                                                Icon(Icons.Rounded.Close, contentDescription = "مسح البحث")
                                            }
                                        }
                                    } else null,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Amber600,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("adhkar_search_field")
                                )

                                // Smart Time-of-Day Hero Suggestion Banner
                                if (trimmed.isEmpty()) {
                                    Surface(
                                        onClick = { openedCategory = suggestedCat },
                                        shape = RoundedCornerShape(20.dp),
                                        color = Sapphire900,
                                        border = BorderStroke(1.2.dp, Amber500.copy(alpha = 0.55f)),
                                        modifier = Modifier.fillMaxWidth().testTag("adhkar_suggested_card")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(46.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(Amber500.copy(alpha = 0.18f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(categoryIcon(suggestedCat), contentDescription = null, tint = Amber500, modifier = Modifier.size(24.dp))
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "مقترح لهذا الوقت • $suggestedCat",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Amber500
                                                )
                                                Text(
                                                    text = suggestedSubtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White.copy(alpha = 0.82f),
                                                    maxLines = 2
                                                )
                                            }
                                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "فتح", tint = Amber500)
                                        }
                                    }

                                    // Favorites quick access pill when user has favorites
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(
                                            selected = !showFavoritesOnly,
                                            onClick = { showFavoritesOnly = false },
                                            label = { Text("جميع الأقسام (${AdhkarData.categories.size})", fontWeight = FontWeight.SemiBold) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = Sapphire900,
                                                selectedLabelColor = Amber500
                                            ),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                        FilterChip(
                                            selected = showFavoritesOnly,
                                            onClick = {
                                                if (stats.favoriteIds.isNotEmpty()) {
                                                    openedCategory = "__FAVORITES__"
                                                } else {
                                                    showFavoritesOnly = true
                                                    onFeedback("اضغط على رمز القلب داخل أي ذكر لإضافته للمفضلة.")
                                                }
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Rounded.Favorite,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                    tint = if (showFavoritesOnly) Amber500 else Teal600
                                                )
                                            },
                                            label = { Text("المفضلة (${stats.favoriteIds.size})", fontWeight = FontWeight.SemiBold) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = Sapphire900,
                                                selectedLabelColor = Amber500
                                            ),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (trimmed.isNotEmpty()) {
                            if (filteredResults.isEmpty()) {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "لا توجد نتائج مطابقة لـ «$trimmed».",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(24.dp)
                                        )
                                    }
                                }
                            } else {
                                items(filteredResults, key = { it.id }, span = { GridItemSpan(maxLineSpan) }) { item ->
                                    Surface(
                                        onClick = { openedCategory = item.category },
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(item.category, style = MaterialTheme.typography.labelSmall, color = Amber600, fontWeight = FontWeight.Bold)
                                            Text(
                                                item.text,
                                                fontFamily = AmiriFontFamily,
                                                fontSize = 19.sp,
                                                lineHeight = 32.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            items(AdhkarData.categories, key = { it }) { cat ->
                                val itemsInCat = remember(cat) { AdhkarData.all.filter { it.category == cat } }
                                val completedCount = itemsInCat.count { (counts[it.id] ?: 0) >= it.targetCount }
                                val progress = if (itemsInCat.isEmpty()) 0f else completedCount.toFloat() / itemsInCat.size.toFloat()
                                val isHighlight = cat.contains("صباح") || cat.contains("مساء") || cat.contains("جمعة")

                                Surface(
                                    onClick = { openedCategory = cat },
                                    shape = RoundedCornerShape(22.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        when {
                                            progress >= 1f -> SuccessGreen.copy(alpha = 0.65f)
                                            isHighlight -> Amber600.copy(alpha = 0.5f)
                                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                                        }
                                    ),
                                    shadowElevation = 2.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(15.dp),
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
                                                        if (isHighlight) Amber500.copy(alpha = 0.16f)
                                                        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = categoryIcon(cat),
                                                    contentDescription = null,
                                                    tint = if (isHighlight) Amber600 else MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }

                                            Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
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
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = if (progress >= 1f) "مكتمل بحمد الله ✓" else "${itemsInCat.size} ذكراً • محفوظ تلقائياً",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (progress >= 1f) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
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

                else -> TasbihCounterView(
                    initialTotal = stats.tasbihTotal,
                    initialRounds = stats.tasbihRounds,
                    initialTarget = stats.tasbihTarget,
                    initialHaptics = stats.tasbihHapticsEnabled,
                    onPersist = { total, rounds, target, haptics ->
                        AdhkarPrefs.saveTasbih(context, total, rounds, target, haptics)
                        stats = stats.copy(
                            tasbihTotal = total,
                            tasbihRounds = rounds,
                            tasbihTarget = target,
                            tasbihHapticsEnabled = haptics
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun AdhkarMiniStatPill(
    icon: ImageVector,
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.14f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Column {
                Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                Text(label, fontSize = 10.sp, color = Color.White.copy(alpha = 0.72f), maxLines = 1)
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
    title: String,
    audioCategory: String,
    items: List<DhikrItem>,
    counts: MutableMap<String, Int>,
    favoriteIds: Set<String>,
    fontSizeSp: Float,
    onChangeFontSize: (Float) -> Unit,
    onIncrementItem: (DhikrItem) -> Unit,
    onResetItem: (DhikrItem) -> Unit,
    onResetCategory: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCopyItem: (DhikrItem) -> Unit,
    onShareItem: (DhikrItem) -> Unit,
    onOpenSurahKahf: (() -> Unit)?,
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
    onNextCategory: () -> Unit,
    onBack: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val categoryTracks = remember(audioCategory) { AdhkarAudioCatalog.tracksForCategory(audioCategory) }
    var selectedTrackId by remember(audioCategory) {
        mutableStateOf(AdhkarAudioCatalog.primaryTrackForCategory(audioCategory).id)
    }
    val activeTrack = remember(selectedTrackId, categoryTracks) {
        categoryTracks.firstOrNull { it.id == selectedTrackId } ?: categoryTracks.first()
    }
    val isActivePlaying = playingTrackId == activeTrack.id
    val isActiveDownloaded = downloadedIds.contains(activeTrack.id)
    val isActiveDownloading = downloadingTrackId == activeTrack.id
    val doneCount = items.count { (counts[it.id] ?: 0) >= it.targetCount }
    val allDone = items.isNotEmpty() && doneCount == items.size
    val totalProgress by animateFloatAsState(
        targetValue = if (items.isEmpty()) 0f else doneCount.toFloat() / items.size.toFloat(),
        animationSpec = spring(),
        label = "cat_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Minimal Focused Header with A-/A+ Font Size Controls
        Surface(color = Sapphire900, shadowElevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .background(Brush.linearGradient(listOf(Sapphire900, Sapphire800)))
                    .padding(bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("adhkar_reader_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع للأقسام", tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Amber500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "تم إنجاز $doneCount من ${items.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                    IconButton(onClick = { onChangeFontSize(fontSizeSp - 2f) }) {
                        Icon(Icons.Rounded.TextDecrease, contentDescription = "تصغير الخط", tint = Color.White.copy(alpha = 0.9f))
                    }
                    IconButton(onClick = { onChangeFontSize(fontSizeSp + 2f) }) {
                        Icon(Icons.Rounded.TextIncrease, contentDescription = "تكبير الخط", tint = Amber500)
                    }
                    if (doneCount > 0 || items.any { (counts[it.id] ?: 0) > 0 }) {
                        IconButton(onClick = onResetCategory) {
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

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 820.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Direct Surah Al-Kahf shortcut on Friday Adhkar category
            if (onOpenSurahKahf != null) {
                item {
                    Button(
                        onClick = onOpenSurahKahf,
                        colors = ButtonDefaults.buttonColors(containerColor = Sapphire900, contentColor = Amber500),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("افتح سورة الكهف الآن في المصحف", fontWeight = FontWeight.Bold)
                    }
                }
            }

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
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            }

            if (allDone) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Sapphire900,
                        border = BorderStroke(1.5.dp, Amber500),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Amber500, modifier = Modifier.size(38.dp))
                            Text(
                                text = "تقبّل الله منك! أتممت جميع أذكار هذا القسم",
                                fontFamily = AmiriFontFamily,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = onNextCategory,
                                    colors = ButtonDefaults.buttonColors(containerColor = Amber500, contentColor = Sapphire900),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("القسم التالي", fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = onResetCategory,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.14f), contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("إعادة القراءة", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            if (items.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "لا توجد أذكار في هذه القائمة حالياً.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(28.dp)
                        )
                    }
                }
            }

            items(items, key = { it.id }) { item ->
                val current = counts[item.id] ?: 0
                val done = current >= item.targetCount
                val isFav = item.id in favoriteIds
                val itemProgress = (current.toFloat() / item.targetCount.toFloat()).coerceIn(0f, 1f)

                Surface(
                    onClick = {
                        if (!done) {
                            onIncrementItem(item)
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
                        color = if (done) SuccessGreen.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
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
                            fontSize = fontSizeSp.sp,
                            lineHeight = (fontSizeSp * 1.8f).sp,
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
                                            text = "• اضغط",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onToggleFavorite(item.id) }) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = if (isFav) "إزالة من المفضلة" else "إضافة للمفضلة",
                                        tint = if (isFav) Amber600 else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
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
                                IconButton(onClick = { onCopyItem(item) }) {
                                    Icon(
                                        Icons.Rounded.ContentCopy,
                                        contentDescription = "نسخ الذكر",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                IconButton(onClick = { onShareItem(item) }) {
                                    Icon(
                                        Icons.Rounded.Share,
                                        contentDescription = "مشاركة الذكر",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                if (current > 0) {
                                    IconButton(onClick = { onResetItem(item) }) {
                                        Icon(
                                            Icons.Rounded.Refresh,
                                            contentDescription = "تصفير",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(19.dp)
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
                            text = if (isActiveDownloaded) "${activeTrack.reciterAr} • محفوظ أوفلاين" else "${activeTrack.reciterAr} • صوت حقيقي",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isActiveDownloaded) EmeraldGlow else Amber500,
                            maxLines = 1
                        )
                    }
                    IconButton(
                        onClick = { if (!isActiveDownloading && !isActiveDownloaded) onDownloadTrack(activeTrack) },
                        modifier = Modifier.testTag("adhkar_audio_download_button")
                    ) {
                        when {
                            isActiveDownloading -> CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Amber500)
                            isActiveDownloaded -> Icon(Icons.Rounded.CloudDone, contentDescription = "محفوظ", tint = EmeraldGlow)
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
private fun TasbihCounterView(
    initialTotal: Int,
    initialRounds: Int,
    initialTarget: Int,
    initialHaptics: Boolean,
    onPersist: (total: Int, rounds: Int, target: Int, haptics: Boolean) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var selectedPhraseIndex by remember { mutableIntStateOf(0) }
    var targetCount by remember { mutableIntStateOf(initialTarget) }
    var countInRound by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(initialTotal) }
    var rounds by remember { mutableIntStateOf(initialRounds) }
    var hapticsEnabled by remember { mutableStateOf(initialHaptics) }

    val phrase = AdhkarData.tasbihPhrases[selectedPhraseIndex]
    val progress by animateFloatAsState(
        targetValue = (countInRound.toFloat() / targetCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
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
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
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
                            targetCount = p.target
                            onPersist(totalCount, rounds, targetCount, hapticsEnabled)
                        },
                        label = { Text(p.phrase.take(20), fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Sapphire800,
                            selectedLabelColor = Amber500
                        ),
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            // Target preset selector (33 / 99 / 100 / 1000) + vibration toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(33, 99, 100, 1000).forEach { preset ->
                    val sel = targetCount == preset
                    Surface(
                        onClick = {
                            targetCount = preset
                            countInRound = 0
                            onPersist(totalCount, rounds, targetCount, hapticsEnabled)
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (sel) Amber500 else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (sel) Amber600 else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "$preset",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (sel) Sapphire900 else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                IconButton(
                    onClick = {
                        hapticsEnabled = !hapticsEnabled
                        onPersist(totalCount, rounds, targetCount, hapticsEnabled)
                    }
                ) {
                    Icon(
                        Icons.Rounded.Vibration,
                        contentDescription = if (hapticsEnabled) "إيقاف الاهتزاز" else "تفعيل الاهتزاز",
                        tint = if (hapticsEnabled) Amber600 else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = phrase.phrase,
                fontFamily = AmiriFontFamily,
                fontSize = 26.sp,
                lineHeight = 40.sp,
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
                val finishing = countInRound + 1 >= targetCount
                if (hapticsEnabled) {
                    haptics.performHapticFeedback(
                        if (finishing) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                    )
                }
                totalCount++
                if (finishing) {
                    countInRound = 0
                    rounds++
                } else {
                    countInRound++
                }
                onPersist(totalCount, rounds, targetCount, hapticsEnabled)
            },
            shape = CircleShape,
            color = Sapphire900,
            shadowElevation = 12.dp,
            modifier = Modifier.size(228.dp).testTag("tasbih_tap_button")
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
                        fontSize = 54.sp,
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Amber500
                    )
                    Text(
                        text = "من $targetCount",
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
                    Text("الإجمالي المحفوظ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(
                    onClick = {
                        countInRound = 0
                        totalCount = 0
                        rounds = 0
                        onPersist(0, 0, targetCount, hapticsEnabled)
                    }
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "تصفير السبحة", tint = Amber600)
                }
            }
        }
    }
}
