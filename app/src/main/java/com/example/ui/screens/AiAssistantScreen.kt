package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Summarize
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AiAssistantViewModel
import com.example.ai.AiChatMessage
import com.example.ai.AiConnectionState
import com.example.ai.AiMode
import com.example.ai.AiQuizPayload
import com.example.ui.components.AnimatedSparkleIcon
import com.example.ui.components.FloatingGoldenStars
import com.example.ui.components.IslamicGeometricOverlay
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.ParchmentCard
import com.example.ui.theme.Sapphire700
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600
import kotlinx.coroutines.launch

@Composable
fun AiAssistantScreen(
    messages: List<AiChatMessage>,
    selectedMode: AiMode,
    isGenerating: Boolean,
    statusMessage: String?,
    isStaff: Boolean,
    academyName: String,
    showBackButton: Boolean = true,
    connectionState: AiConnectionState = AiConnectionState.Ready,
    isTestingConnection: Boolean = false,
    onTestConnection: () -> Unit = {},
    onOpenForum: () -> Unit = {},
    onBack: () -> Unit = {},
    onSelectMode: (AiMode) -> Unit,
    onSendMessage: (String, Bitmap?) -> Unit,
    onRetryMessage: (AiChatMessage) -> Unit = {},
    onStopGeneration: () -> Unit,
    onClearConversation: () -> Unit,
    onCopyFeedback: (String) -> Unit
) {
    if (showBackButton) {
        BackHandler { onBack() }
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val listState = rememberLazyListState()

    var inputText by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isDecodingImage by remember { mutableStateOf(false) }

    val availableModes = remember(isStaff) {
        AiMode.entries.filter { !it.staffOnly || isStaff }
    }

    LaunchedEffect(isStaff, selectedMode) {
        if (!isStaff && selectedMode.staffOnly) onSelectMode(AiMode.TUTOR)
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isDecodingImage = true
                val bmp = AiAssistantViewModel.decodeScaledBitmap(context, uri)
                isDecodingImage = false
                if (bmp != null) {
                    attachedBitmap = bmp
                } else {
                    onCopyFeedback("تعذّر قراءة الصورة المحددة.")
                }
            }
        }
    }

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val sendCurrent: () -> Unit = {
        val text = inputText
        val img = attachedBitmap
        if ((text.isNotBlank() || img != null) && !isGenerating) {
            onSendMessage(text, img)
            inputText = ""
            attachedBitmap = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        // Midnight Lapis & Antique Brass Gold Header
        Surface(color = Sapphire900, shadowElevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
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
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 860.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (showBackButton) {
                            IconButton(onClick = onBack, modifier = Modifier.testTag("ai_back_button")) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.linearGradient(listOf(Amber500, Amber600))),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedSparkleIcon(size = 22.dp, tint = Sapphire900)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "مساعد $academyName",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val (dotColor, statusText) = when (connectionState) {
                                    AiConnectionState.Ready -> Color(0xFF8FB8EC) to "جاهز"
                                    AiConnectionState.Busy -> Amber500 to "متصل..."
                                    is AiConnectionState.Issue -> Color(0xFFFF8A80) to connectionState.reason
                                }
                                Surface(shape = RoundedCornerShape(50), color = dotColor.copy(alpha = 0.22f)) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(dotColor))
                                        Text(statusText, fontSize = 10.sp, color = dotColor, fontWeight = FontWeight.Bold, maxLines = 1)
                                    }
                                }
                            }
                            Text(
                                text = statusMessage ?: selectedMode.subtitleAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isGenerating || isTestingConnection) Amber500 else Color.White.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Live Connection Self-Test Button
                        IconButton(
                            onClick = onTestConnection,
                            enabled = !isTestingConnection && !isGenerating,
                            modifier = Modifier.testTag("ai_test_connection_button")
                        ) {
                            if (isTestingConnection) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Amber500
                                )
                            } else {
                                Icon(
                                    Icons.Rounded.NetworkCheck,
                                    contentDescription = "فحص الاتصال",
                                    tint = Amber500
                                )
                            }
                        }

                        if (messages.isNotEmpty()) {
                            IconButton(onClick = onClearConversation, modifier = Modifier.testTag("ai_clear_button")) {
                                Icon(Icons.Rounded.DeleteSweep, contentDescription = "محادثة جديدة", tint = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 860.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(availableModes, key = { it.id }) { mode ->
                            val selected = mode == selectedMode
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectMode(mode) },
                                label = {
                                    Text(
                                        mode.labelAr,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                leadingIcon = {
                                    Icon(modeIcon(mode), contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color.White.copy(alpha = 0.1f),
                                    labelColor = Color.White,
                                    iconColor = Amber500.copy(alpha = 0.85f),
                                    selectedContainerColor = Amber500,
                                    selectedLabelColor = Sapphire900,
                                    selectedLeadingIconColor = Sapphire900
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = Color.White.copy(alpha = 0.2f),
                                    selectedBorderColor = Amber500
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ai_mode_${mode.id}")
                            )
                        }
                    }
                }
            }
        }

        // Chat Body / Welcome Screen
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (messages.isEmpty()) {
                AiWelcomeView(
                    academyName = academyName,
                    isStaff = isStaff,
                    isDark = isDark,
                    isTestingConnection = isTestingConnection,
                    onTestConnection = onTestConnection,
                    onOpenForum = onOpenForum,
                    onPickPrompt = { mode, prompt ->
                        onSelectMode(mode)
                        onSendMessage(prompt, null)
                    },
                    onPickImage = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 860.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(messages, key = { _, m -> m.id }) { index, msg ->
                        val isLastReply = index == messages.lastIndex && !msg.isUser && !msg.isStreaming && !msg.isError && msg.quiz == null
                        AiChatBubble(
                            message = msg,
                            isDark = isDark,
                            showFollowUps = isLastReply && !isGenerating,
                            onCopy = {
                                clipboard.setText(AnnotatedString(msg.text))
                                onCopyFeedback("تم نسخ الإجابة بنجاح.")
                            },
                            onShare = {
                                runCatching {
                                    context.startActivity(
                                        Intent.createChooser(
                                            Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, "${msg.text}\n\n— مساعد نور القرآن")
                                            },
                                            "مشاركة الإجابة"
                                        )
                                    )
                                }
                            },
                            onRetry = { onRetryMessage(msg) },
                            onFollowUp = { followMode, prompt ->
                                onSelectMode(followMode)
                                onSendMessage(prompt, null)
                            },
                            onOpenForum = onOpenForum
                        )
                    }
                }
            }
        }

        // Composer Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedVisibility(visible = attachedBitmap != null || isDecodingImage) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 860.dp)
                            .padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isDecodingImage) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = Amber600)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("جاري تجهيز الصورة...", style = MaterialTheme.typography.labelMedium)
                        } else {
                            attachedBitmap?.let { bmp ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, Amber600.copy(alpha = 0.5f)),
                                    color = Amber500.copy(alpha = 0.12f)
                                ) {
                                    Row(modifier = Modifier.padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = "صورة مرفقة",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            "صورة جاهزة للشرح",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isDark) Amber500 else Sapphire900,
                                            fontWeight = FontWeight.Bold
                                        )
                                        IconButton(onClick = { attachedBitmap = null }) {
                                            Icon(Icons.Rounded.Close, contentDescription = "إزالة الصورة", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDark) Sapphire700.copy(alpha = 0.5f) else Teal600.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, if (isDark) Amber500.copy(alpha = 0.25f) else Teal600.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .size(50.dp)
                            .testTag("ai_attach_image_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.AddPhotoAlternate,
                                contentDescription = "إرفاق صورة",
                                tint = if (isDark) Amber500 else Teal600,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = when (selectedMode) {
                                    AiMode.FIQH -> "اسأل مسألة فقهية في الصلاة أو الصيام أو الزكاة..."
                                    AiMode.ADAB_DUA -> "اطلب دعاءً مأثوراً أو نصيحة في التزكية..."
                                    AiMode.QUIZ -> "اكتب اسم السورة أو الحكم..."
                                    AiMode.SUMMARIZER -> "اسأل عن أي حكم تجويد..."
                                    AiMode.PLANNER -> "اكتب ما تريد حفظه وعدد الأيام..."
                                    AiMode.ADMIN -> "اكتب الإعلان أو الموضوع المطلوب..."
                                    AiMode.TUTOR -> "اسأل في تفسير آية أو معنى سورة..."
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        maxLines = 4,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (isDark) Amber500 else Sapphire700,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { sendCurrent() }),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_prompt_input")
                    )

                    if (isGenerating) {
                        Surface(
                            onClick = onStopGeneration,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .size(50.dp)
                                .testTag("ai_stop_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Stop, contentDescription = "إيقاف", tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                        }
                    } else {
                        val canSend = inputText.isNotBlank() || attachedBitmap != null
                        Surface(
                            onClick = { if (canSend) sendCurrent() },
                            shape = CircleShape,
                            color = if (canSend) Sapphire900 else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .size(50.dp)
                                .testTag("ai_send_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "إرسال",
                                    tint = if (canSend) Amber500 else MaterialTheme.colorScheme.onSurfaceVariant,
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

@Composable
private fun AiWelcomeView(
    academyName: String,
    isStaff: Boolean,
    isDark: Boolean,
    isTestingConnection: Boolean,
    onTestConnection: () -> Unit,
    onOpenForum: () -> Unit,
    onPickPrompt: (AiMode, String) -> Unit,
    onPickImage: () -> Unit
) {
    val starters = remember(isStaff) {
        buildList {
            add(Triple(AiMode.TUTOR, "تفسير آية الكرسي وتدبرها", "فسّر لي آية الكرسي مع لطائف تدبرية مبسطة"))
            add(Triple(AiMode.FIQH, "حكم الجمع بين الصلاتين في السفر", "وضّح لي شروط قصر وجمع الصلاة للمسافر بأدلة مبسطة"))
            add(Triple(AiMode.SUMMARIZER, "أحكام النون الساكنة والتنوين", "اشرح أحكام النون الساكنة والتنوين بأمثلة من المصحف"))
            add(Triple(AiMode.ADAB_DUA, "أدعية تفريج الهم والسكينة", "اذكر لي أدعية مأثورة من القرآن والسنة لتفريج الهم"))
            add(Triple(AiMode.QUIZ, "اختبار سريع في التجويد", "أحكام التجويد الأساسية والسور القصار"))
            add(Triple(AiMode.PLANNER, "خطة حفظ جزء عمّ", "ضع لي خطة عملية لحفظ جزء عمّ في أسبوعين مع المراجعة"))
            if (isStaff) {
                add(Triple(AiMode.ADMIN, "صياغة إعلان لحلقة قرآن", "اكتب إعلاناً جذاباً لفتح حلقة جديدة لتحفيظ جزء تبارك"))
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 780.dp),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Illuminated Welcome Card
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = if (isDark) MaterialTheme.colorScheme.surface else ParchmentCard,
                border = BorderStroke(1.dp, Amber600.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    IslamicGeometricOverlay(color = Amber600, alpha = 0.045f, modifier = Modifier.matchParentSize())
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Brush.linearGradient(listOf(Sapphire900, Sapphire700))),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedSparkleIcon(size = 34.dp, tint = Amber500)
                        }
                        Text(
                            text = "مساعد $academyName القرآني",
                            fontFamily = AmiriFontFamily,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Amber500.copy(alpha = 0.16f),
                            border = BorderStroke(0.8.dp, Amber600.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Rounded.Verified, contentDescription = null, tint = if (isDark) Amber500 else Amber600, modifier = Modifier.size(14.dp))
                                Text(
                                    "3 نماذج Gemini مجانية • بدون مفتاح API",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Amber500 else Sapphire900
                                )
                            }
                        }
                        Text(
                            text = "اسأل في التفسير والتجويد، أنشئ اختباراً تفاعلياً، ضع خطة حفظ، أو ارفع صورة صفحة مصحف لشرحها.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = onTestConnection,
                                enabled = !isTestingConnection,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Amber600.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                if (isTestingConnection) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Amber600)
                                } else {
                                    Icon(Icons.Rounded.NetworkCheck, contentDescription = null, tint = if (isDark) Amber500 else Amber600, modifier = Modifier.size(16.dp))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("فحص الاتصال", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            }
                            OutlinedButton(
                                onClick = onOpenForum,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.Forum, contentDescription = null, tint = if (isDark) Color(0xFFD9A679) else Teal600, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("اسأل الشيخ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
        }

        // Photo Analysis Card
        item {
            Surface(
                onClick = onPickImage,
                shape = RoundedCornerShape(20.dp),
                color = Sapphire900,
                border = BorderStroke(1.dp, Amber500.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Amber500),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = Sapphire900)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("تحليل صورة صفحة مصحف أو تجويد", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Amber500)
                        Text("اختر صورة من جهازك لشرح المعاني وأحكام التلاوة", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }
        }

        items(starters) { (mode, title, prompt) ->
            Surface(
                onClick = { onPickPrompt(mode, prompt) },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Amber500.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(modeIcon(mode), contentDescription = null, tint = if (isDark) Amber500 else Amber600, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text(prompt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun AiChatBubble(
    message: AiChatMessage,
    isDark: Boolean,
    showFollowUps: Boolean,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onRetry: () -> Unit,
    onFollowUp: (AiMode, String) -> Unit,
    onOpenForum: () -> Unit
) {
    val accentGold = if (isDark) Amber500 else Amber600
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (message.isUser) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        if (message.isUser) {
            Surface(
                shape = RoundedCornerShape(20.dp, 20.dp, 4.dp, 20.dp),
                color = Sapphire900,
                border = BorderStroke(0.8.dp, Amber500.copy(alpha = 0.25f)),
                modifier = Modifier.widthIn(max = 560.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    message.imagePreview?.let { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "صورة مرسلة",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Text(message.text, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp),
                    color = if (message.isError) MaterialTheme.colorScheme.errorContainer
                    else if (isDark) MaterialTheme.colorScheme.surface else ParchmentCard,
                    border = BorderStroke(
                        1.dp,
                        if (message.isError) MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                        else Amber600.copy(alpha = 0.28f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(
                                    imageVector = if (message.isError) Icons.Rounded.ErrorOutline else Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (message.isError) MaterialTheme.colorScheme.error else accentGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (message.isError) "تنبيه الاتصال" else "مساعد نور القرآن",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (message.isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface
                                )
                                if (message.modelLabel.isNotBlank() && !message.isError) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = Amber500.copy(alpha = 0.16f)) {
                                        Text(
                                            text = message.modelLabel,
                                            fontSize = 10.sp,
                                            color = accentGold,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            if (!message.isStreaming && !message.isError && message.text.isNotBlank()) {
                                Row {
                                    IconButton(onClick = onCopy) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = onShare) {
                                        Icon(Icons.Rounded.Share, contentDescription = "مشاركة", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }

                        if (message.isStreaming && message.text.isBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = accentGold)
                                Text("جاري التفكير وكتابة الإجابة...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else if (message.isError) {
                            Text(message.text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                            if (message.errorDetail.isNotBlank()) {
                                Text(
                                    text = "التفصيل: ${message.errorDetail}",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.72f)
                                )
                            }
                        } else {
                            FormattedIslamicText(text = message.text, isDark = isDark)
                        }

                        if (message.isStreaming && message.text.isNotBlank()) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = accentGold)
                        }

                        if (message.isError) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                if (message.retryPrompt != null) {
                                    Button(
                                        onClick = onRetry,
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = Color.White),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("ai_retry_button")
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("إعادة المحاولة", fontWeight = FontWeight.Bold, maxLines = 1)
                                    }
                                }
                                OutlinedButton(
                                    onClick = onOpenForum,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Rounded.Forum, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("اسأل الشيخ", fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        }

                        message.quiz?.let { quizPayload ->
                            Spacer(modifier = Modifier.height(6.dp))
                            AiQuizCard(quiz = quizPayload, isDark = isDark)
                        }
                    }
                }

                // Smart Follow-up Chips after latest completed answer
                if (showFollowUps) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FollowUpChip("هات الدليل") {
                                onFollowUp(message.mode, "اذكر لي الأدلة الموثقة من القرآن والسنة على الإجابة السابقة بإيجاز.")
                            }
                        }
                        item {
                            FollowUpChip("لخّص في 3 نقاط") {
                                onFollowUp(message.mode, "لخّص الإجابة السابقة في 3 نقاط عملية سريعة.")
                            }
                        }
                        item {
                            FollowUpChip("اختبرني فيها") {
                                onFollowUp(AiMode.QUIZ, "الموضوع السابق: ${message.text.take(120)}")
                            }
                        }
                        item {
                            FollowUpChip("اسأل الشيخ في المنتدى", onClick = onOpenForum)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FollowUpChip(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Amber600.copy(alpha = 0.35f)),
        modifier = Modifier.heightIn(min = 40.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        )
    }
}

/**
 * Formats markdown-style bold (**text**) and Quranic verses inside ﴿...﴾ with Amiri Quran script.
 */
@Composable
private fun FormattedIslamicText(text: String, isDark: Boolean) {
    val headingColor = if (isDark) Amber500 else Sapphire900
    val verseColor = if (isDark) Color(0xFFF3D48A) else Teal600
    val bodyColor = MaterialTheme.colorScheme.onSurface
    val styled = remember(text, headingColor, verseColor, bodyColor) {
        buildAnnotatedString {
            var i = 0
            while (i < text.length) {
                when {
                    text.startsWith("**", i) -> {
                        val end = text.indexOf("**", i + 2)
                        if (end != -1) {
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = headingColor)) {
                                append(text.substring(i + 2, end))
                            }
                            i = end + 2
                        } else {
                            append("**")
                            i += 2
                        }
                    }
                    text[i] == '﴿' -> {
                        val end = text.indexOf('﴾', i + 1)
                        if (end != -1) {
                            withStyle(
                                SpanStyle(
                                    fontFamily = AmiriQuranFontFamily,
                                    fontSize = 19.sp,
                                    color = verseColor
                                )
                            ) {
                                append(text.substring(i, end + 1))
                            }
                            i = end + 1
                        } else {
                            append('﴿')
                            i += 1
                        }
                    }
                    else -> {
                        append(text[i])
                        i += 1
                    }
                }
            }
        }
    }
    Text(
        text = styled,
        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 26.sp),
        color = bodyColor
    )
}

@Composable
private fun AiQuizCard(quiz: AiQuizPayload, isDark: Boolean) {
    val selected = remember(quiz.title) { mutableStateMapOf<Int, Int>() }
    val correctCount = quiz.questions.indices.count { selected[it] == quiz.questions[it].correctIndex }
    val accentGood = if (isDark) Color(0xFF8FB8EC) else SuccessGreen

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (selected.size == quiz.questions.size) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accentGood.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, accentGood.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = accentGood)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("نتيجتك: $correctCount / ${quiz.questions.size}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accentGood)
                }
            }
        }
        quiz.questions.forEachIndexed { qIdx, q ->
            val picked = selected[qIdx]
            val answered = picked != null
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${qIdx + 1}. ${q.prompt}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    q.options.forEachIndexed { optIdx, opt ->
                        val isCorrect = optIdx == q.correctIndex
                        val isPicked = picked == optIdx
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                !answered -> MaterialTheme.colorScheme.surface
                                isCorrect -> accentGood.copy(alpha = 0.16f)
                                isPicked -> MaterialTheme.colorScheme.errorContainer
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    !answered -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                    isCorrect -> accentGood
                                    isPicked -> MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable(enabled = !answered) { selected[qIdx] = optIdx }
                        ) {
                            Box(contentAlignment = Alignment.CenterStart) {
                                Text(
                                    text = opt,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (answered && isCorrect) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                    if (answered && q.explanation.isNotBlank()) {
                        Text(
                            text = q.explanation,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isDark) Amber500 else Teal600,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

private fun modeIcon(mode: AiMode): ImageVector = when (mode) {
    AiMode.TUTOR -> Icons.Rounded.School
    AiMode.FIQH -> Icons.Rounded.Balance
    AiMode.SUMMARIZER -> Icons.Rounded.Summarize
    AiMode.ADAB_DUA -> Icons.Rounded.VolunteerActivism
    AiMode.QUIZ -> Icons.Rounded.Quiz
    AiMode.PLANNER -> Icons.Rounded.CalendarMonth
    AiMode.ADMIN -> Icons.Rounded.EditNote
}
