package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AllahNameEntry
import com.example.data.AsmaUlHusnaCatalog
import com.example.data.GuideStep
import com.example.data.HadithCatalog
import com.example.data.HadithEntry
import com.example.data.IslamicFavoritesPrefs
import com.example.data.IslamicStory
import com.example.data.PrayerGuideCatalog
import com.example.data.RuqyahCatalog
import com.example.data.StoriesCatalog
import com.example.ui.components.IslamicGeometricOverlay
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.Sapphire700
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600

/**
 * Unified Islamic Library ("الزاد الإسلامي") matching flagship Muslim apps:
 * 0 = أسماء الله الحسنى (99)
 * 1 = الأحاديث النبوية
 * 2 = الرقية الشرعية
 * 3 = قصص الأنبياء والسيرة
 * 4 = الوضوء وتعليم الصلاة
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IslamicLibraryScreen(
    initialTab: Int = 0,
    onBack: () -> Unit,
    onAskAi: (String) -> Unit = {},
    onFeedback: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 4)) }
    LaunchedEffect(initialTab) { activeTab = initialTab.coerceIn(0, 4) }

    var searchQuery by remember { mutableStateOf("") }
    var favoritesOnly by remember { mutableStateOf(false) }
    var favNames by remember(context) { mutableStateOf(IslamicFavoritesPrefs.loadFavNames(context)) }
    var favHadiths by remember(context) { mutableStateOf(IslamicFavoritesPrefs.loadFavHadith(context)) }
    var selectedName by remember { mutableStateOf<AllahNameEntry?>(null) }
    var selectedStory by remember { mutableStateOf<IslamicStory?>(null) }
    var guideMode by remember { mutableIntStateOf(0) } // 0=Wudu, 1=Prayer
    val ruqyahCounts = remember { mutableStateMapOf<String, Int>() }

    BackHandler {
        if (selectedStory != null) selectedStory = null else onBack()
    }

    if (selectedStory != null) {
        val story = selectedStory!!
        StoryReaderScreen(
            story = story,
            onBack = { selectedStory = null },
            onShare = {
                sharePlainText(context, "${story.titleAr}\n\n${story.contentAr}\n\n— تطبيق نور القرآن")
            }
        )
        return
    }

    val tabs = listOf(
        0 to "أسماء الله",
        1 to "الأحاديث",
        2 to "الرقية الشرعية",
        3 to "القصص والسيرة",
        4 to "الوضوء والصلاة"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Luxury Illustrated Header
        Surface(color = Sapphire900, modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxWidth()) {
                val previewBanner = if (LocalInspectionMode.current) painterResource(R.drawable.img_quran_banner) else null
                AsyncImage(
                    model = R.drawable.img_quran_banner,
                    contentDescription = null,
                    placeholder = previewBanner,
                    error = previewBanner,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Sapphire900.copy(alpha = 0.88f), Sapphire900.copy(alpha = 0.94f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 880.dp)
                        .align(Alignment.Center)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "الزاد الإسلامي الشامل",
                                fontFamily = AmiriFontFamily,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold,
                                color = Amber500
                            )
                            Text(
                                text = "أسماء الله الحسنى • الأحاديث • الرقية • القصص • تعليم الصلاة",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.82f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(tabs) { (idx, label) ->
                            val sel = activeTab == idx
                            FilterChip(
                                selected = sel,
                                onClick = {
                                    activeTab = idx
                                    searchQuery = ""
                                    favoritesOnly = false
                                },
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
                                modifier = Modifier.testTag("library_tab_$idx")
                            )
                        }
                    }

                    if (activeTab == 0 || activeTab == 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = {
                                    Text(
                                        if (activeTab == 0) "ابحث في أسماء الله..." else "ابحث في الأحاديث...",
                                        color = Color.White.copy(alpha = 0.65f)
                                    )
                                },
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
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                onClick = { favoritesOnly = !favoritesOnly },
                                shape = RoundedCornerShape(14.dp),
                                color = if (favoritesOnly) Amber500 else Color.White.copy(alpha = 0.12f),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (favoritesOnly) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "المفضلة",
                                        tint = if (favoritesOnly) Sapphire900 else Amber500
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Body Content
        when (activeTab) {
            0 -> {
                val list = remember(searchQuery, favoritesOnly, favNames) {
                    AsmaUlHusnaCatalog.all.filter { item ->
                        val q = searchQuery.trim()
                        val matchQ = q.isEmpty() || item.nameAr.contains(q) || item.meaningAr.contains(q)
                        val matchFav = !favoritesOnly || item.number in favNames
                        matchQ && matchFav
                    }
                }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 112.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(list, key = { it.number }) { entry ->
                        val isFav = entry.number in favNames
                        Surface(
                            onClick = { selectedName = entry },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isFav) Amber600.copy(alpha = 0.75f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            )
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                IslamicGeometricOverlay(color = Amber600, alpha = 0.05f, modifier = Modifier.matchParentSize())
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${entry.number}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Amber600,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = entry.nameAr,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2
                                    )
                                    if (isFav) {
                                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Amber600, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                val list = remember(searchQuery, favoritesOnly, favHadiths) {
                    HadithCatalog.all.filter { h ->
                        val q = searchQuery.trim()
                        val matchQ = q.isEmpty() || h.titleAr.contains(q) || h.textAr.contains(q) || h.categoryAr.contains(q)
                        val matchFav = !favoritesOnly || h.id in favHadiths
                        matchQ && matchFav
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize().widthIn(max = 860.dp).align(Alignment.CenterHorizontally),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(list, key = { it.id }) { hadith ->
                        val isFav = hadith.id in favHadiths
                        HadithCard(
                            hadith = hadith,
                            isFav = isFav,
                            onToggleFav = { favHadiths = IslamicFavoritesPrefs.toggleFavHadith(context, hadith.id) },
                            onShare = {
                                sharePlainText(context, "${hadith.textAr}\n— ${hadith.narratorAr} (${hadith.sourceAr})\n\n${hadith.benefitAr}")
                            },
                            onAskAi = {
                                onAskAi("اشرح لي حديث «${hadith.titleAr}» وفوائده العملية: ${hadith.textAr}")
                            }
                        )
                    }
                }
            }

            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().widthIn(max = 860.dp).align(Alignment.CenterHorizontally),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Sapphire900,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("الرقية الشرعية من الكتاب والسنة", fontFamily = AmiriFontFamily, fontSize = 22.sp, color = Amber500, fontWeight = FontWeight.Bold)
                                    Text("اضغط على كل بطاقة لحساب عدد التكرار أثناء القراءة", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                                }
                                IconButton(onClick = { ruqyahCounts.clear(); onFeedback("تم تصفير عدّاد الرقية.") }) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "إعادة العد", tint = Amber500)
                                }
                            }
                        }
                    }

                    items(RuqyahCatalog.all, key = { it.id }) { item ->
                        val count = ruqyahCounts[item.id] ?: 0
                        val done = count >= item.targetCount
                        Surface(
                            onClick = { if (!done) ruqyahCounts[item.id] = count + 1 },
                            shape = RoundedCornerShape(20.dp),
                            color = if (done) SuccessGreen.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.2.dp,
                                if (done) SuccessGreen.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Text(item.refAr, style = MaterialTheme.typography.labelSmall, color = Teal600)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (done) SuccessGreen else Sapphire900
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (done) {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            }
                                            Text(
                                                text = "$count / ${item.targetCount}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (done) Color.White else Amber500
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = item.textAr,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 21.sp,
                                    lineHeight = 38.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            3 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().widthIn(max = 860.dp).align(Alignment.CenterHorizontally),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(StoriesCatalog.all, key = { it.id }) { story ->
                        Surface(
                            onClick = { selectedStory = story },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(shape = RoundedCornerShape(50), color = Amber500.copy(alpha = 0.16f)) {
                                    Text(
                                        text = story.categoryAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Amber600,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = story.titleAr,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = story.summaryAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "اقرأ القصة والعبر المستفادة ←",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Teal600,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            4 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().widthIn(max = 860.dp).align(Alignment.CenterHorizontally),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            FilterChip(
                                selected = guideMode == 0,
                                onClick = { guideMode = 0 },
                                label = { Text("خطوات الوضوء الصحيح", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Sapphire900, selectedLabelColor = Amber500),
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = guideMode == 1,
                                onClick = { guideMode = 1 },
                                label = { Text("صفة الصلاة كاملة", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Sapphire900, selectedLabelColor = Amber500),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    val steps: List<GuideStep> = if (guideMode == 0) PrayerGuideCatalog.wuduSteps else PrayerGuideCatalog.prayerSteps
                    items(steps, key = { "${guideMode}_${it.stepNumber}" }) { step ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(42.dp).clip(CircleShape).background(Sapphire900),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${step.stepNumber}", color = Amber500, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(step.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text(step.detailAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedName?.let { entry ->
        val isFav = entry.number in favNames
        ModalBottomSheet(
            onDismissRequest = { selectedName = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(shape = CircleShape, color = Sapphire900, modifier = Modifier.size(96.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(entry.nameAr, fontFamily = AmiriFontFamily, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Amber500, textAlign = TextAlign.Center)
                    }
                }
                Text("الاسم رقم ${entry.number} من أسماء الله الحسنى", style = MaterialTheme.typography.labelMedium, color = Amber600, fontWeight = FontWeight.Bold)
                Text(entry.meaningAr, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurface)
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("أثر الإيمان بهذا الاسم", style = MaterialTheme.typography.labelSmall, color = Teal600, fontWeight = FontWeight.Bold)
                        Text(entry.reflectionAr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { favNames = IslamicFavoritesPrefs.toggleFavName(context, entry.number) },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isFav) Amber600 else Sapphire900, contentColor = if (isFav) Sapphire900 else Amber500),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isFav) "في المفضلة" else "حفظ")
                    }
                    Button(
                        onClick = {
                            sharePlainText(context, "${entry.nameAr}\n${entry.meaningAr}\n\n${entry.reflectionAr}\n— نور القرآن")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Teal600, contentColor = Color.White),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("مشاركة")
                    }
                }
            }
        }
    }
}

@Composable
private fun HadithCard(
    hadith: HadithEntry,
    isFav: Boolean,
    onToggleFav: () -> Unit,
    onShare: () -> Unit,
    onAskAi: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isFav) Amber600.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(50), color = Amber500.copy(alpha = 0.16f)) {
                    Text(
                        text = hadith.categoryAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = Amber600,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleFav) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "حفظ الحديث",
                            tint = if (isFav) Amber600 else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onAskAi) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = "شرح بالمساعد الذكي", tint = Teal600, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Rounded.Share, contentDescription = "مشاركة الحديث", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Text(
                text = hadith.titleAr,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = hadith.textAr,
                fontFamily = AmiriFontFamily,
                fontSize = 20.sp,
                lineHeight = 35.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "الراوي: ${hadith.narratorAr} • ${hadith.sourceAr}",
                style = MaterialTheme.typography.labelSmall,
                color = Teal600,
                fontWeight = FontWeight.SemiBold
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "الفائدة: ${hadith.benefitAr}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun StoryReaderScreen(
    story: IslamicStory,
    onBack: () -> Unit,
    onShare: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Surface(color = Sapphire900, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                }
                Text(
                    text = story.titleAr,
                    style = MaterialTheme.typography.titleMedium,
                    color = Amber500,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onShare) {
                    Icon(Icons.Rounded.Share, contentDescription = "مشاركة", tint = Color.White)
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = story.titleAr,
                fontFamily = AmiriFontFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, Amber600.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = story.contentAr,
                    fontFamily = AmiriFontFamily,
                    fontSize = 21.sp,
                    lineHeight = 38.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(18.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Sapphire800,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("العبر والدروس المستفادة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Amber500)
                    story.lessonsAr.forEach { lesson ->
                        Text("• $lesson", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.92f))
                    }
                }
            }
        }
    }
}

private fun sharePlainText(context: android.content.Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching { context.startActivity(Intent.createChooser(intent, "مشاركة")) }
}
