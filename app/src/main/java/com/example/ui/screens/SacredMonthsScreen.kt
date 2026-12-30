package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.SacredChecklistPrefs
import com.example.data.SacredMonthsCatalog
import com.example.ui.components.AnimatedCrescentGlow
import com.example.ui.components.FloatingGoldenStars
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600

@Composable
fun SacredMonthsScreen(
    initialSeasonIndex: Int = 0,
    onBack: () -> Unit,
    onAskAi: (String) -> Unit,
    onFeedback: (String) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val seasons = SacredMonthsCatalog.all
    var selectedIdx by remember(initialSeasonIndex) {
        mutableIntStateOf(initialSeasonIndex.coerceIn(0, seasons.lastIndex))
    }
    val season = seasons[selectedIdx]
    var completedSet by remember(season.id) {
        mutableStateOf(SacredChecklistPrefs.loadCompleted(context, season.id))
    }
    val progress = if (season.recommendedDeeds.isNotEmpty()) {
        completedSet.size.toFloat() / season.recommendedDeeds.size.toFloat()
    } else 0f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Illustrated Header Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            ) {
                val previewImg = if (LocalInspectionMode.current) painterResource(R.drawable.img_kaaba_banner) else null
                AsyncImage(
                    model = R.drawable.img_kaaba_banner,
                    contentDescription = null,
                    placeholder = previewImg,
                    error = previewImg,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Sapphire900.copy(alpha = 0.8f), Sapphire900.copy(alpha = 0.94f))
                            )
                        )
                )
                FloatingGoldenStars(modifier = Modifier.matchParentSize())

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 820.dp)
                        .align(Alignment.Center)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(48.dp).testTag("sacred_months_back_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                        }
                        Text(
                            text = "فضائل المواسم المباركة",
                            fontFamily = AmiriFontFamily,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = Amber500
                        )
                        AnimatedCrescentGlow(size = 24.dp, tint = Amber500)
                    }

                    Text(
                        text = season.hijriLabelAr,
                        style = MaterialTheme.typography.labelMedium,
                        color = Amber500,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = season.titleAr,
                        fontFamily = AmiriFontFamily,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = season.taglineAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.84f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        itemsIndexed(seasons) { idx, item ->
                            val selected = idx == selectedIdx
                            FilterChip(
                                selected = selected,
                                onClick = { selectedIdx = idx },
                                label = {
                                    Text(
                                        text = item.shortTitleAr,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color.White.copy(alpha = 0.12f),
                                    labelColor = Color.White,
                                    selectedContainerColor = Amber500,
                                    selectedLabelColor = Sapphire900
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = Color.White.copy(alpha = 0.25f),
                                    selectedBorderColor = Amber500
                                )
                            )
                        }
                    }
                }
            }
        }

        // Overview + Quran/Hadith Evidence Card
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 820.dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("نبذة عن ${season.titleAr}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(season.overviewAr, style = MaterialTheme.typography.bodyMedium, lineHeight = 24.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                // Evidence card with silk/gold banner feel
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Sapphire900,
                    border = BorderStroke(1.2.dp, Amber500.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = Amber500, modifier = Modifier.size(18.dp))
                            Text("الدليل من الكتاب والسنة", style = MaterialTheme.typography.labelLarge, color = Amber500, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = season.evidenceTextAr,
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp,
                            lineHeight = 34.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = season.evidenceSourceAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = Amber500.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Virtues List
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, Amber600.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("الفضائل والمزايا", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        season.virtues.forEach { virtue ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = Amber600, modifier = Modifier.padding(top = 3.dp).size(18.dp))
                                Text(virtue, style = MaterialTheme.typography.bodyMedium, lineHeight = 22.sp, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Interactive Recommended Deeds Checklist
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, SuccessGreen.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("خطة الطاعات والأعمال المستحبة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("أنجزت ${completedSet.size} من ${season.recommendedDeeds.size}", style = MaterialTheme.typography.labelSmall, color = Teal600, fontWeight = FontWeight.SemiBold)
                            }
                            Surface(shape = CircleShape, color = SuccessGreen.copy(alpha = 0.14f)) {
                                Text(
                                    text = "${(progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            color = SuccessGreen,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50))
                        )
                        season.recommendedDeeds.forEachIndexed { idx, deed ->
                            val done = idx in completedSet
                            Surface(
                                onClick = { completedSet = SacredChecklistPrefs.toggle(context, season.id, idx) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (done) SuccessGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, if (done) SuccessGreen.copy(alpha = 0.6f) else Color.Transparent),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (done) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(deed, style = MaterialTheme.typography.bodyMedium, fontWeight = if (done) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Important Sharia Notes
                if (season.importantNotes.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Amber500.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Amber600.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Info, contentDescription = null, tint = Amber600, modifier = Modifier.size(20.dp))
                                Text("تنبيهات وضوابط شرعية مهمة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Amber600)
                            }
                            season.importantNotes.forEach { note ->
                                Text("• $note", style = MaterialTheme.typography.bodySmall, lineHeight = 22.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }

                // Copyable Duas
                Text("أدعية مأثورة ومباركة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                season.duas.forEach { dua ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = dua,
                                fontFamily = AmiriFontFamily,
                                fontSize = 20.sp,
                                lineHeight = 32.sp,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                IconButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("دعاء", dua))
                                        onFeedback("تم نسخ الدعاء.")
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ الدعاء", tint = Teal600)
                                }
                                IconButton(
                                    onClick = {
                                        val send = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "$dua\n— تطبيق نور القرآن")
                                        }
                                        context.startActivity(Intent.createChooser(send, "مشاركة الدعاء"))
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = "مشاركة الدعاء", tint = Amber600)
                                }
                            }
                        }
                    }
                }

                // Ask AI about this season
                Button(
                    onClick = {
                        onAskAi("اشرح لي فضائل ${season.titleAr} بالتفصيل وما هي أفضل خطة عملية للعبادة والطاعة فيه؟")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Sapphire800, contentColor = Amber500),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("اسأل المساعد الذكي عن ${season.shortTitleAr}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
