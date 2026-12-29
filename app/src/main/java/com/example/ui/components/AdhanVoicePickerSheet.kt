package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.prayer.AdhanAudioManager
import com.example.prayer.AdhanVoice
import com.example.prayer.AdhanVoices
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdhanVoicePickerSheet(
    selectedRegularId: String,
    selectedFajrId: String,
    initialFajrTab: Boolean = false,
    onSelectRegular: (AdhanVoice) -> Unit,
    onSelectFajr: (AdhanVoice) -> Unit,
    onFeedback: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val playingId by AdhanAudioManager.playingVoiceId.collectAsState()
    val isBuffering by AdhanAudioManager.isBuffering.collectAsState()
    val downloadingId by AdhanAudioManager.downloadingVoiceId.collectAsState()
    var tab by remember { mutableIntStateOf(if (initialFajrTab) 1 else 0) } // 0=Regular, 1=Fajr
    var cacheVersion by remember { mutableIntStateOf(0) }

    DisposableEffect(Unit) {
        onDispose { AdhanAudioManager.stop() }
    }

    val voices = remember(tab) {
        if (tab == 1) {
            AdhanVoices.all.sortedByDescending { it.isFajr }
        } else {
            AdhanVoices.all.filter { !it.isFajr } + AdhanVoices.all.filter { it.isFajr }
        }
    }
    val activeSelectedId = if (tab == 1) selectedFajrId else selectedRegularId

    ModalBottomSheet(
        onDismissRequest = {
            AdhanAudioManager.stop()
            onDismiss()
        },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 20.dp)
        ) {
            Text(
                text = "اختر صوت المؤذن (أذان حقيقي)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Sapphire800
            )
            Text(
                text = "استمع لصوت الشيخ قبل الاختيار، وحمّله مرة واحدة ليعمل بدون إنترنت.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2)
                ) {
                    Text("باقي الصلوات", maxLines = 1)
                }
                SegmentedButton(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2)
                ) {
                    Text("أذان الفجر", maxLines = 1)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(voices, key = { it.id }) { voice ->
                    val selected = voice.id == activeSelectedId
                    val isPlaying = playingId == voice.id
                    val isDownloading = downloadingId == voice.id
                    val isCached = remember(voice.id, cacheVersion) {
                        AdhanAudioManager.isDownloaded(context, voice.id)
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) Sapphire800.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            if (selected) 1.6.dp else 1.dp,
                            if (selected) Amber600 else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (tab == 1) onSelectFajr(voice) else onSelectRegular(voice)
                                if (!isCached) {
                                    scope.launch {
                                        val res = AdhanAudioManager.downloadVoice(context, voice)
                                        cacheVersion++
                                        if (res.isSuccess) {
                                            onFeedback("تم اختيار وتنزيل أذان ${voice.nameAr} للعمل بدون إنترنت.")
                                        }
                                    }
                                } else {
                                    onFeedback("تم تعيين أذان: ${voice.nameAr}")
                                }
                            }
                            .testTag("adhan_voice_${voice.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Preview Play / Stop Button (minimum 48.dp touch target)
                            IconButton(
                                onClick = {
                                    AdhanAudioManager.playVoice(
                                        context = context,
                                        voice = voice,
                                        asAlarm = false,
                                        onError = onFeedback
                                    )
                                }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(if (isPlaying) Amber500 else Sapphire800),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isPlaying && isBuffering) {
                                        CircularProgressIndicator(
                                            color = Sapphire900,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                            contentDescription = if (isPlaying) "إيقاف" else "استماع",
                                            tint = if (isPlaying) Sapphire900 else Amber500,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = voice.nameAr,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Sapphire900 else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (voice.isFajr) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = Amber500.copy(alpha = 0.22f)) {
                                            Text(
                                                text = "فجر",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Amber600,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${voice.mosqueOrCountryAr} • ${voice.sizeLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isCached) {
                                    Text(
                                        text = "محفوظ ويعمل بدون إنترنت",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SuccessGreen,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            // Offline Cache Button
                            IconButton(
                                enabled = !isDownloading && !isCached,
                                onClick = {
                                    scope.launch {
                                        val res = AdhanAudioManager.downloadVoice(context, voice)
                                        cacheVersion++
                                        if (res.isSuccess) {
                                            onFeedback("تم تنزيل أذان ${voice.nameAr} للعمل بدون إنترنت.")
                                        } else {
                                            onFeedback(res.exceptionOrNull()?.localizedMessage ?: "تعذّر التنزيل")
                                        }
                                    }
                                }
                            ) {
                                when {
                                    isDownloading -> CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = Teal600
                                    )
                                    isCached -> Icon(
                                        imageVector = Icons.Rounded.CloudDone,
                                        contentDescription = "محفوظ أوفلاين",
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    else -> Icon(
                                        imageVector = Icons.Rounded.CloudDownload,
                                        contentDescription = "تنزيل أوفلاين",
                                        tint = Teal600,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "مُختار",
                                    tint = Amber600,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
