package com.example.ui.screens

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Summarize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.AiAssistantViewModel
import com.example.ai.AiChatMessage
import com.example.ai.AiMode
import com.example.ai.AiQuizPayload
import com.example.ui.theme.Amber500
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal500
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
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    val listState = rememberLazyListState()

    var inputText by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isDecodingImage by remember { mutableStateOf(false) }

    val availableModes = remember(isStaff) {
        AiMode.entries.filter { !it.staffOnly || isStaff }
    }

    LaunchedEffect(isStaff, selectedMode) {
        if (!isStaff && selectedMode.staffOnly) {
            onSelectMode(AiMode.TUTOR)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isDecodingImage = true
                val bitmap = AiAssistantViewModel.decodeScaledBitmap(context, uri)
                isDecodingImage = false
                if (bitmap != null) {
                    attachedBitmap = bitmap
                } else {
                    onCopyFeedback("تعذّر قراءة الصورة المحددة. اختر صورة أخرى.")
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
        // Luxury Royal Emerald AI Header with geometric star lattice
        Surface(
            color = Sapphire900,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Sapphire900, Sapphire800, Color(0xFF0A4736))
                        )
                    )
            ) {
                com.example.ui.components.IslamicGeometricOverlay(
                    color = Amber500,
                    alpha = 0.08f,
                    modifier = Modifier.matchParentSize()
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 860.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (showBackButton) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("ai_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "رجوع",
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(2.dp))
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(listOf(Amber500, Teal500))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "مساعد الذكاء الاصطناعي",
                                tint = Sapphire900,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "مساعد $academyName الذكي",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = statusMessage ?: selectedMode.subtitleAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isGenerating) Amber500 else Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (messages.isNotEmpty()) {
                            IconButton(
                                onClick = onClearConversation,
                                modifier = Modifier.testTag("ai_clear_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteSweep,
                                    contentDescription = "محادثة جديدة",
                                    tint = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Mode Selector Pills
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
                                        text = mode.labelAr,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = modeIcon(mode),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color.White.copy(alpha = 0.08f),
                                    labelColor = Color.White.copy(alpha = 0.86f),
                                    iconColor = Teal500,
                                    selectedContainerColor = Amber500,
                                    selectedLabelColor = Sapphire900,
                                    selectedLeadingIconColor = Sapphire900
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = Color.White.copy(alpha = 0.16f),
                                    selectedBorderColor = Amber500
                                ),
                                modifier = Modifier.testTag("ai_mode_${mode.id}")
                            )
                        }
                    }
                }
            }
        }

        // Messages Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (messages.isEmpty()) {
                AiWelcomeState(
                    academyName = academyName,
                    isStaff = isStaff,
                    onPickPrompt = { mode, prompt ->
                        onSelectMode(mode)
                        onSendMessage(prompt, null)
                    },
                    onPickImage = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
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
                    items(messages, key = { it.id }) { msg ->
                        AiMessageBubble(
                            message = msg,
                            onCopy = {
                                clipboardManager.setText(AnnotatedString(msg.text))
                                onCopyFeedback("تم نسخ الإجابة بنجاح.")
                            },
                            onRetry = { onRetryMessage(msg) }
                        )
                    }
                }
            }
        }

        // Attached Image Preview + Composer Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            shadowElevation = 6.dp,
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
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp,
                                color = Teal600
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("جاري تجهيز الصورة...", style = MaterialTheme.typography.labelMedium)
                        } else {
                            attachedBitmap?.let { bmp ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Teal600.copy(alpha = 0.5f)),
                                    color = Teal600.copy(alpha = 0.08f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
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
                                            text = "صورة جاهزة للتحليل والحل",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Teal600,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        IconButton(onClick = { attachedBitmap = null }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "إزالة الصورة",
                                                modifier = Modifier.size(18.dp)
                                            )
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
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = Teal600.copy(alpha = 0.12f),
                        modifier = Modifier
                            .size(50.dp)
                            .testTag("ai_attach_image_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = "إرفاق صورة سؤال أو واجب",
                                tint = Teal600,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = when (selectedMode) {
                                    AiMode.QUIZ -> "اكتب اسم السورة أو الحكم لإنشاء اختبار..."
                                    AiMode.SUMMARIZER -> "اسأل عن أي حكم تجويد أو أرسل مثالاً..."
                                    AiMode.PLANNER -> "اكتب ما تريد حفظه وعدد الأيام المتاحة..."
                                    AiMode.ADMIN -> "اكتب ما تريد صياغته للإعلان أو الدورة..."
                                    AiMode.TUTOR -> "اسأل عن تفسير آية أو معنى سورة..."
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        maxLines = 4,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Teal600,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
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
                                Icon(
                                    imageVector = Icons.Rounded.Stop,
                                    contentDescription = "إيقاف التوليد",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    } else {
                        val canSend = inputText.isNotBlank() || attachedBitmap != null
                        Surface(
                            onClick = { if (canSend) sendCurrent() },
                            shape = CircleShape,
                            color = if (canSend) Sapphire800 else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .size(50.dp)
                                .testTag("ai_send_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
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
private fun AiWelcomeState(
    academyName: String,
    isStaff: Boolean,
    onPickPrompt: (AiMode, String) -> Unit,
    onPickImage: () -> Unit
) {
    val starters = remember(isStaff) {
        buildList {
            add(
                Triple(
                    AiMode.TUTOR,
                    "تفسير وتدبر سورة",
                    "فسّر لي سورة الإخلاص وبيّن لطائفها التدبرية بأسلوب ميسّر"
                )
            )
            add(
                Triple(
                    AiMode.SUMMARIZER,
                    "شرح أحكام التجويد",
                    "اشرح أحكام النون الساكنة والتنوين مع أمثلة من المصحف الشريف"
                )
            )
            add(
                Triple(
                    AiMode.QUIZ,
                    "اختبار تجويد وقرآن تفاعلي",
                    "أحكام النون الساكنة والتنوين ومعلومات عامة عن السور"
                )
            )
            add(
                Triple(
                    AiMode.PLANNER,
                    "خطة حفظ ومراجعة",
                    "ضع لي خطة عملية لحفظ جزء عمّ خلال 14 يوماً مع المراجعة"
                )
            )
            if (isStaff) {
                add(
                    Triple(
                        AiMode.ADMIN,
                        "صياغة إعلان لحلقات القرآن",
                        "اكتب إعلاناً روحانياً جذاباً لفتح حلقة جديدة لتحفيظ جزء تبارك وتعلّم التجويد"
                    )
                )
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(Sapphire800, Teal600))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = Amber500,
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "أهلاً بك في مساعد $academyName الذكي",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = com.example.ui.theme.AmiriFontFamily
                ),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "اطلب تفسير أي آية أو سورة، تعلّم أحكام التجويد بالأمثلة، أنشئ اختباراً تفاعلياً، أو ضع خطة حفظ ومراجعة مناسبة لوقتك.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Photo Homework Shortcut Card
        item {
            Surface(
                onClick = onPickImage,
                shape = RoundedCornerShape(18.dp),
                color = Teal600.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, Teal600.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Teal600),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "شرح صفحة من المصحف أو درس تجويد بالصورة",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "اختر صورة آية أو صفحة مصحف لبيان معناها وأحكام تجويدها",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(starters) { (mode, title, prompt) ->
            Surface(
                onClick = { onPickPrompt(mode, prompt) },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Sapphire800.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = modeIcon(mode),
                            contentDescription = null,
                            tint = Teal600,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiMessageBubble(
    message: AiChatMessage,
    onCopy: () -> Unit,
    onRetry: () -> Unit = {}
) {
    val alignment = if (message.isUser) Alignment.CenterEnd else Alignment.CenterStart
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        if (message.isUser) {
            Surface(
                shape = RoundedCornerShape(20.dp, 20.dp, 4.dp, 20.dp),
                color = Sapphire800,
                modifier = Modifier.widthIn(max = 560.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    message.imagePreview?.let { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "الصورة المرسلة",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
            }
        } else {
            Surface(
                shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp),
                color = if (message.isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (message.isError) MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                ),
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .widthIn(max = 680.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (message.isError) Icons.Rounded.ErrorOutline else Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = if (message.isError) MaterialTheme.colorScheme.error else Teal600,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (message.isError) "تنبيه" else "مساعد نور القرآن",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (message.isError) MaterialTheme.colorScheme.onErrorContainer else Teal600
                            )
                            if (message.modelLabel.isNotBlank() && !message.isError) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Teal600.copy(alpha = 0.1f)
                                ) {
                                    Text(
                                        text = message.modelLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Teal600,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        if (!message.isStreaming && !message.isError && message.text.isNotBlank()) {
                            IconButton(onClick = onCopy) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "نسخ الإجابة",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    if (message.isStreaming && message.text.isBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = Teal600
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "جاري التفكير وكتابة الإجابة...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (message.isError) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }

                    if (message.isStreaming && message.text.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = Teal600
                        )
                    }

                    if (message.isError && message.retryPrompt != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("ai_retry_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("إعادة المحاولة الآن", fontWeight = FontWeight.Bold)
                        }
                    }

                    message.quiz?.let { quizPayload ->
                        Spacer(modifier = Modifier.height(12.dp))
                        AiInteractiveQuizCard(quiz = quizPayload)
                    }
                }
            }
        }
    }
}

@Composable
private fun AiInteractiveQuizCard(quiz: AiQuizPayload) {
    val selectedAnswers = remember(quiz.title) { mutableStateMapOf<Int, Int>() }
    val totalAnswered = selectedAnswers.size
    val totalCorrect = quiz.questions.indices.count { i ->
        selectedAnswers[i] == quiz.questions[i].correctIndex
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (totalAnswered == quiz.questions.size) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SuccessGreen.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "نتيجتك: $totalCorrect / ${quiz.questions.size}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen
                    )
                }
            }
        }

        quiz.questions.forEachIndexed { qIdx, q ->
            val picked = selectedAnswers[qIdx]
            val answered = picked != null
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${qIdx + 1}. ${q.prompt}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    q.options.forEachIndexed { optIdx, optText ->
                        val isCorrectOpt = optIdx == q.correctIndex
                        val isPicked = picked == optIdx
                        val bg = when {
                            !answered -> MaterialTheme.colorScheme.surface
                            isCorrectOpt -> SuccessGreen.copy(alpha = 0.16f)
                            isPicked -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surface
                        }
                        val borderCol = when {
                            !answered -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                            isCorrectOpt -> SuccessGreen
                            isPicked -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = bg,
                            border = BorderStroke(1.dp, borderCol),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !answered) {
                                    selectedAnswers[qIdx] = optIdx
                                }
                        ) {
                            Text(
                                text = optText,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                fontWeight = if (isCorrectOpt && answered) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                    if (answered && q.explanation.isNotBlank()) {
                        Text(
                            text = "💡 ${q.explanation}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Teal600,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun modeIcon(mode: AiMode): ImageVector = when (mode) {
    AiMode.TUTOR -> Icons.Rounded.School
    AiMode.SUMMARIZER -> Icons.Rounded.Summarize
    AiMode.QUIZ -> Icons.Rounded.Quiz
    AiMode.PLANNER -> Icons.Rounded.CalendarMonth
    AiMode.ADMIN -> Icons.Rounded.EditNote
}
