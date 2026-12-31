package com.example.ui.screens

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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ForumCategories
import com.example.data.ForumQuestion
import com.example.data.ForumReply
import com.example.data.ForumRepository
import com.example.ui.components.FloatingGoldenStars
import com.example.ui.components.IslamicGeometricOverlay
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.Sapphire700
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ForumFilter(val labelAr: String) {
    ALL("الكل"),
    ANSWERED("رد الشيخ"),
    PENDING("بانتظار الشيخ"),
    MINE("أسئلتي")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReligiousForumScreen(
    repo: ForumRepository,
    currentUserId: String,
    userDisplayName: String,
    isStaff: Boolean,
    onBack: () -> Unit,
    onAskAiFiqh: (title: String, details: String) -> Unit,
    onFeedback: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var questions by remember { mutableStateOf<List<ForumQuestion>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    var activeFilter by remember { mutableStateOf(ForumFilter.ALL) }
    var activeCategory by remember { mutableStateOf("الكل") }
    var searchQuery by remember { mutableStateOf("") }
    var showAskSheet by remember { mutableStateOf(false) }
    var selectedQuestion by remember { mutableStateOf<ForumQuestion?>(null) }
    var reloadKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(currentUserId, reloadKey) {
        if (currentUserId.isBlank()) return@LaunchedEffect
        isLoading = true
        errorMsg = null
        try {
            repo.observeQuestions(currentUserId).collect { list ->
                questions = list
                isLoading = false
                errorMsg = null
                selectedQuestion?.let { sel ->
                    selectedQuestion = list.firstOrNull { it.id == sel.id }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            isLoading = false
            errorMsg = "تعذّر تحميل أسئلة المنتدى حالياً. تحقق من الاتصال بالإنترنت."
        }
    }

    if (selectedQuestion != null) {
        ForumThreadScreen(
            question = selectedQuestion!!,
            repo = repo,
            currentUserId = currentUserId,
            userDisplayName = userDisplayName,
            isStaff = isStaff,
            onBack = { selectedQuestion = null },
            onAskAiFiqh = onAskAiFiqh,
            onFeedback = onFeedback
        )
        return
    }

    BackHandler { onBack() }

    val pendingCount = remember(questions) { questions.count { !it.sheikhAnswered } }
    val answeredCount = remember(questions) { questions.count { it.sheikhAnswered } }

    val filteredQuestions = remember(questions, activeFilter, activeCategory, searchQuery, currentUserId) {
        questions.filter { q ->
            val matchFilter = when (activeFilter) {
                ForumFilter.ALL -> true
                ForumFilter.ANSWERED -> q.sheikhAnswered
                ForumFilter.PENDING -> !q.sheikhAnswered
                ForumFilter.MINE -> q.userId == currentUserId
            }
            val matchCat = activeCategory == "الكل" || q.category == activeCategory
            val matchQuery = searchQuery.isBlank() ||
                q.title.contains(searchQuery, ignoreCase = true) ||
                q.body.contains(searchQuery, ignoreCase = true) ||
                q.category.contains(searchQuery, ignoreCase = true)
            matchFilter && matchCat && matchQuery
        }
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAskSheet = true },
                containerColor = Amber500,
                contentColor = Sapphire900,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("اسأل سؤالاً", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("forum_ask_fab")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // Flagship Emerald & Gold Forum Header
            Surface(color = Sapphire900, modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Sapphire900, Sapphire800, Sapphire700)))
                ) {
                    IslamicGeometricOverlay(color = Amber500, alpha = 0.08f, modifier = Modifier.matchParentSize())
                    FloatingGoldenStars(modifier = Modifier.matchParentSize())
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 880.dp)
                            .align(Alignment.Center)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onBack, modifier = Modifier.testTag("forum_back_btn")) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "المنتدى الديني والفتاوى",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Amber500
                                    )
                                    if (isStaff) {
                                        Surface(shape = RoundedCornerShape(50), color = SuccessGreen.copy(alpha = 0.25f)) {
                                            Text(
                                                "وضع الشيخ",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF86EFAC),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "اطرح سؤالك الشرعي ليجيب عليه الشيخ المعتمد • إجمالي ${questions.size} • مُجاب $answeredCount • قيد الانتظار $pendingCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 2
                                )
                            }
                        }

                        // Filter Chips
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ForumFilter.entries) { filter ->
                                val sel = activeFilter == filter
                                val badge = if (filter == ForumFilter.PENDING && pendingCount > 0) " ($pendingCount)" else ""
                                FilterChip(
                                    selected = sel,
                                    onClick = { activeFilter = filter },
                                    label = { Text("${filter.labelAr}$badge", fontWeight = FontWeight.Bold) },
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
                                    modifier = Modifier.testTag("forum_filter_${filter.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            // Search & Categories
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 880.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    placeholder = { Text("ابحث في الأسئلة والفتاوى...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ForumCategories.all) { cat ->
                        val sel = activeCategory == cat
                        FilterChip(
                            selected = sel,
                            onClick = { activeCategory = cat },
                            label = { Text(cat, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Sapphire900,
                                selectedLabelColor = Amber500
                            )
                        )
                    }
                }
            }

            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Teal600)
                    }
                }
                errorMsg != null -> {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(errorMsg.orEmpty(), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.error)
                            Button(onClick = { reloadKey++ }) { Text("إعادة المحاولة") }
                        }
                    }
                }
                filteredQuestions.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, Amber600.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth().widthIn(max = 500.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.Forum, contentDescription = null, tint = Teal600, modifier = Modifier.size(48.dp))
                                Text(
                                    text = if (questions.isEmpty()) "مرحباً بك في المنتدى الديني" else "لا توجد أسئلة مطابقة للتصفية",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "اطرح سؤالك الآن بخصوصية تامة أو باسمك ليجيب عليه الشيخ المعتمد ويستفيد منه الجميع.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = { showAskSheet = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = Sapphire900, contentColor = Amber500),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("اطرح أول سؤال الآن", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().widthIn(max = 880.dp).align(Alignment.CenterHorizontally),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredQuestions, key = { it.id }) { q ->
                            ForumQuestionCard(
                                question = q,
                                onClick = { selectedQuestion = q },
                                onHelpful = {
                                    scope.launch {
                                        repo.markQuestionHelpful(q.id)
                                            .onSuccess { onFeedback("جزاك الله خيراً! تم تسجيل الفائدة.") }
                                            .onFailure { onFeedback("تعذّر تسجيل الفائدة حالياً.") }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAskSheet) {
        AskQuestionSheet(
            onDismiss = { showAskSheet = false },
            onSubmit = { category, title, body, anonymous ->
                scope.launch {
                    val res = repo.createQuestion(
                        authorDisplayName = userDisplayName,
                        anonymousAsk = anonymous,
                        category = category,
                        title = title,
                        body = body
                    )
                    res.onSuccess {
                        showAskSheet = false
                        onFeedback("تم نشر سؤالك بنجاح! سيصل للشيخ للرد عليه بإذن الله.")
                    }.onFailure { err ->
                        onFeedback(err.message ?: "تعذّر نشر السؤال.")
                    }
                }
            }
        )
    }
}

@Composable
private fun ForumQuestionCard(
    question: ForumQuestion,
    onClick: () -> Unit,
    onHelpful: () -> Unit
) {
    val dateFmt = remember { SimpleDateFormat("d MMM", Locale.forLanguageTag("ar")) }
    val dateLabel = remember(question.createdAt) {
        question.createdAt?.toDate()?.let { dateFmt.format(it) } ?: "الآن"
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (question.pinned || question.sheikhAnswered) 1.3.dp else 1.dp,
            color = when {
                question.pinned -> Amber500
                question.sheikhAnswered -> SuccessGreen.copy(alpha = 0.55f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
            }
        ),
        modifier = Modifier.fillMaxWidth().testTag("forum_q_${question.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (question.pinned) {
                        Icon(Icons.Rounded.PushPin, contentDescription = "مثبت", tint = Amber600, modifier = Modifier.size(16.dp))
                    }
                    Surface(shape = RoundedCornerShape(50), color = Teal600.copy(alpha = 0.14f)) {
                        Text(
                            question.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = Teal600,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (question.sheikhAnswered) SuccessGreen.copy(alpha = 0.16f) else Amber500.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (question.sheikhAnswered) Icons.Rounded.Verified else Icons.Rounded.HourglassTop,
                            contentDescription = null,
                            tint = if (question.sheikhAnswered) SuccessGreen else Amber600,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (question.sheikhAnswered) "تم رد الشيخ" else "بانتظار الشيخ",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (question.sheikhAnswered) SuccessGreen else Amber600
                        )
                    }
                }
            }

            Text(
                text = question.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = question.body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${question.authorName.ifBlank { "عضو" }} • $dateLabel • ${question.answersCount} ردود",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    onClick = onHelpful,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.heightIn(min = 36.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.ThumbUp, contentDescription = "مفيد", tint = Amber600, modifier = Modifier.size(14.dp))
                        Text("${question.helpfulCount}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ForumThreadScreen(
    question: ForumQuestion,
    repo: ForumRepository,
    currentUserId: String,
    userDisplayName: String,
    isStaff: Boolean,
    onBack: () -> Unit,
    onAskAiFiqh: (title: String, details: String) -> Unit,
    onFeedback: (String) -> Unit
) {
    BackHandler { onBack() }

    val scope = rememberCoroutineScope()
    var replies by remember { mutableStateOf<List<ForumReply>>(emptyList()) }
    var replyText by remember { mutableStateOf("") }
    var citationText by remember { mutableStateOf("") }
    var replyAsSheikh by remember(isStaff) { mutableStateOf(isStaff) }
    var isSending by remember { mutableStateOf(false) }

    LaunchedEffect(question.id, currentUserId) {
        try {
            repo.observeReplies(question.id, currentUserId).collect { replies = it }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onFeedback("تعذّر تحميل الردود.")
        }
    }

    val dateFmt = remember { SimpleDateFormat("d MMM • hh:mm a", Locale.forLanguageTag("ar")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        // Header
        Surface(color = Sapphire900, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("تفاصيل السؤال والفتوى", fontFamily = AmiriFontFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Amber500)
                    Text(question.category, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                }
                if (isStaff) {
                    IconButton(onClick = {
                        scope.launch {
                            repo.togglePinQuestion(question.id, !question.pinned)
                                .onSuccess { onFeedback(if (!question.pinned) "تم تثبيت السؤال." else "تم إلغاء التثبيت.") }
                        }
                    }) {
                        Icon(Icons.Rounded.PushPin, contentDescription = "تثبيت", tint = if (question.pinned) Amber500 else Color.White)
                    }
                }
                if (isStaff || question.userId == currentUserId) {
                    IconButton(onClick = {
                        scope.launch {
                            repo.deleteQuestion(question.id)
                                .onSuccess {
                                    onFeedback("تم حذف السؤال.")
                                    onBack()
                                }
                                .onFailure { onFeedback("تعذّر حذف السؤال.") }
                        }
                    }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف السؤال", tint = Color(0xFFFFB4AB))
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().widthIn(max = 860.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Question Body Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, Amber600.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(question.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(question.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${question.authorName} • ${question.createdAt?.toDate()?.let { dateFmt.format(it) } ?: "الآن"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                onClick = {
                                    scope.launch { repo.markQuestionHelpful(question.id) }
                                },
                                shape = RoundedCornerShape(50),
                                color = Amber500.copy(alpha = 0.14f)
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.ThumbUp, contentDescription = "مفيد", tint = Amber600, modifier = Modifier.size(14.dp))
                                    Text("مفيد (${question.helpfulCount})", style = MaterialTheme.typography.labelSmall, color = Amber600, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Instant AI educational overview CTA
                        OutlinedButton(
                            onClick = { onAskAiFiqh(question.title, question.body) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Teal600.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Teal600, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("شرح مبدئي بالمساعد الذكي (تعليمي — ليس فتوى)", color = Teal600, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            item {
                Text(
                    "الإجابات والردود (${replies.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (replies.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "لا توجد إجابات بعد. إذا كنت شيخاً أو مشرفاً معتمداً يمكنك الرد الآن من الأسفل.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            }

            items(replies, key = { it.id }) { reply ->
                ForumReplyCard(
                    reply = reply,
                    canDelete = isStaff || reply.userId == currentUserId,
                    dateFmt = dateFmt,
                    onHelpful = {
                        scope.launch { repo.markReplyHelpful(question.id, reply.id) }
                    },
                    onDelete = {
                        scope.launch {
                            repo.deleteReply(question.id, reply.id)
                                .onSuccess { onFeedback("تم حذف الرد.") }
                        }
                    }
                )
            }
        }

        // Reply Composer Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 860.dp).align(Alignment.CenterHorizontally).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isStaff) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                            Text("نشر كـ «إجابة الشيخ المعتمد»", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = SuccessGreen)
                        }
                        Switch(checked = replyAsSheikh, onCheckedChange = { replyAsSheikh = it })
                    }
                    if (replyAsSheikh) {
                        OutlinedTextField(
                            value = citationText,
                            onValueChange = { citationText = it.take(300) },
                            placeholder = { Text("الدليل / المرجع الشرعي (اختياري، مثل: سورة البقرة: 185 أو صحيح مسلم)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it.take(3000) },
                        placeholder = {
                            Text(if (isStaff && replyAsSheikh) "اكتب فتوى / إجابة الشيخ..." else "اكتب تعليقاً أو متابعة...")
                        },
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).testTag("forum_reply_input")
                    )
                    Button(
                        onClick = {
                            val txt = replyText.trim()
                            if (txt.length < 2 || isSending) return@Button
                            isSending = true
                            scope.launch {
                                val res = repo.postReply(
                                    questionId = question.id,
                                    authorDisplayName = userDisplayName,
                                    asVerifiedSheikh = isStaff && replyAsSheikh,
                                    body = txt,
                                    citation = if (isStaff && replyAsSheikh) citationText else ""
                                )
                                isSending = false
                                res.onSuccess {
                                    replyText = ""
                                    citationText = ""
                                    onFeedback(if (isStaff && replyAsSheikh) "تم نشر إجابة الشيخ المعتمدة بنجاح." else "تم نشر تعليقك.")
                                }.onFailure { err ->
                                    onFeedback(err.message ?: "تعذّر إرسال الرد.")
                                }
                            }
                        },
                        enabled = replyText.trim().length >= 2 && !isSending,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isStaff && replyAsSheikh) SuccessGreen else Sapphire900,
                            contentColor = if (isStaff && replyAsSheikh) Color.White else Amber500
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(54.dp).testTag("forum_reply_send_btn"),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        if (isSending) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "إرسال الرد")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ForumReplyCard(
    reply: ForumReply,
    canDelete: Boolean,
    dateFmt: SimpleDateFormat,
    onHelpful: () -> Unit,
    onDelete: () -> Unit
) {
    val isSheikh = reply.verifiedSheikh
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isSheikh) Sapphire900 else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSheikh) 1.5.dp else 1.dp,
            color = if (isSheikh) Amber500 else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (isSheikh) Amber500 else Teal600.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSheikh) Icons.Rounded.Verified else Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = if (isSheikh) Sapphire900 else Teal600,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = reply.authorName.ifBlank { if (isSheikh) "الشيخ المعتمد" else "عضو" },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSheikh) Amber500 else MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${if (isSheikh) "إجابة الشيخ المعتمد" else "مشاركة مجتمعية"} • ${reply.createdAt?.toDate()?.let { dateFmt.format(it) } ?: "الآن"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSheikh) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (canDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", tint = if (isSheikh) Color(0xFFFFD6D1) else MaterialTheme.colorScheme.error)
                    }
                }
            }

            Text(
                text = reply.body,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 25.sp),
                color = if (isSheikh) Color.White else MaterialTheme.colorScheme.onSurface
            )

            if (reply.citation.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSheikh) Color.White.copy(alpha = 0.12f) else Teal600.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "الدليل / المرجع: ${reply.citation}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSheikh) Amber500 else Teal600,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Surface(
                    onClick = onHelpful,
                    shape = RoundedCornerShape(50),
                    color = if (isSheikh) Color.White.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.ThumbUp, contentDescription = "مفيد", tint = if (isSheikh) Amber500 else Amber600, modifier = Modifier.size(14.dp))
                        Text("مفيد (${reply.helpfulCount})", style = MaterialTheme.typography.labelSmall, color = if (isSheikh) Color.White else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AskQuestionSheet(
    onDismiss: () -> Unit,
    onSubmit: (category: String, title: String, body: String, anonymous: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var category by remember { mutableStateOf(ForumCategories.selectable.first()) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var anonymous by remember { mutableStateOf(false) }

    val canSubmit = title.trim().length >= 3 && body.trim().length >= 10

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp)
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "اطرح سؤالك على الشيخ",
                fontFamily = AmiriFontFamily,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text("اختر القسم المناسب:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ForumCategories.selectable) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Sapphire900, selectedLabelColor = Amber500)
                    )
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(140) },
                label = { Text("عنوان السؤال (3 أحرف فأكثر)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("forum_ask_title_input")
            )
            OutlinedTextField(
                value = body,
                onValueChange = { body = it.take(2000) },
                label = { Text("تفاصيل السؤال (10 أحرف فأكثر)") },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("forum_ask_body_input")
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("إخفاء اسمي عند النشر", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text("سيظهر السؤال باسم «سائل يخفي اسمه» للحفاظ على الخصوصية", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = anonymous, onCheckedChange = { anonymous = it })
            }
            Button(
                onClick = { onSubmit(category, title, body, anonymous) },
                enabled = canSubmit,
                colors = ButtonDefaults.buttonColors(containerColor = Sapphire900, contentColor = Amber500),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("forum_submit_question_btn")
            ) {
                Text("نشر السؤال في المنتدى", fontWeight = FontWeight.Bold)
            }
        }
    }
}
