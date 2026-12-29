package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DownloadedSurahAudio
import com.example.data.QuranOfflineManager
import com.example.data.QuranReciter
import com.example.data.QuranReciters
import com.example.data.QuranSurahSummary
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReciterPickerSheet(
    selectedReciter: QuranReciter,
    onSelect: (QuranReciter) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "اختر القارئ المفضّل (${QuranReciters.all.size} قارئاً)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Sapphire800
            )
            Text(
                text = "يمكنك تنزيل سور أي قارئ مرة واحدة والاستماع إليها بدون إنترنت.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 430.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(QuranReciters.all, key = { it.id }) { reciter ->
                    val chosen = reciter.id == selectedReciter.id
                    Surface(
                        onClick = { onSelect(reciter) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (chosen) Teal600.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, if (chosen) Teal600 else Color.Transparent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.RecordVoiceOver,
                                contentDescription = null,
                                tint = if (chosen) Teal600 else Amber600
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(reciter.nameAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                val meta = buildString {
                                    append("تلاوة ${reciter.styleAr}")
                                    if (reciter.countryAr.isNotBlank()) append(" • ${reciter.countryAr}")
                                }
                                Text(meta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (chosen) {
                                Surface(shape = CircleShape, color = Teal600) {
                                    Text(
                                        "مُفعّل",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineDownloadsSheet(
    reciter: QuranReciter,
    surahs: List<QuranSurahSummary>,
    downloadedItems: List<DownloadedSurahAudio>,
    totalBytes: Long,
    isBatchDownloading: Boolean,
    batchLabel: String,
    batchProgress: Float,
    onDownloadJuzAmma: () -> Unit,
    onDeleteItem: (DownloadedSurahAudio) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val surahNameMap = surahs.associate { it.number to it.nameAr }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "التلاوات بدون إنترنت",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Sapphire800
                    )
                    Text(
                        text = "${downloadedItems.size} سورة محفوظة • المساحة: ${QuranOfflineManager.formatBytes(totalBytes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Teal600
                    )
                }
                if (downloadedItems.isNotEmpty() && !isBatchDownloading) {
                    IconButton(onClick = onClearAll) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = "حذف كل التنزيلات", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            if (isBatchDownloading) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Sapphire800.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(batchLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Sapphire800)
                        LinearProgressIndicator(
                            progress = { batchProgress.coerceIn(0f, 1f) },
                            color = Teal600,
                            modifier = Modifier.fillMaxWidth().height(6.dp)
                        )
                    }
                }
            } else {
                Button(
                    onClick = onDownloadJuzAmma,
                    colors = ButtonDefaults.buttonColors(containerColor = Sapphire800, contentColor = Amber500),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تنزيل جزء عمّ كاملاً (${reciter.nameAr.split(" ").lastOrNull() ?: reciter.nameAr})", fontWeight = FontWeight.Bold)
                }
            }

            if (downloadedItems.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.OfflinePin, contentDescription = null, tint = Teal600, modifier = Modifier.size(34.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "لا توجد تلاوات منزلة بعد",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "اضغط على زر التنزيل بجانب أي سورة لتحفظها مرة واحدة وتستمع لها بدون إنترنت للأبد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(downloadedItems, key = { "${it.reciterId}_${it.surahNumber}" }) { item ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SuccessGreen.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.OfflinePin, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = surahNameMap[item.surahNumber] ?: "سورة ${item.surahNumber}",
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${item.reciterNameAr} • ${QuranOfflineManager.formatBytes(item.sizeBytes)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteItem(item) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "حذف التلاوة", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Sapphire900)
            ) {
                Text("إغلاق")
            }
        }
    }
}
