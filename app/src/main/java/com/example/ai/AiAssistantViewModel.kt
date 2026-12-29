package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppRoles
import com.example.data.Course
import com.example.data.InteractiveExam
import com.example.data.StudyMaterial
import com.example.data.Teacher
import com.example.data.VideoLesson
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val TAG = "AiAssistantVM"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

enum class AiMode(
    val id: String,
    val labelAr: String,
    val subtitleAr: String,
    val staffOnly: Boolean = false
) {
    TUTOR("tutor", "تفسير وتدبر", "معاني الآيات وتدبّرها بأسلوب ميسّر"),
    SUMMARIZER("summarizer", "أحكام التجويد", "شرح مبسط مع أمثلة من المصحف"),
    QUIZ("quiz", "صانع اختبار", "اختبارات تجويد وعلوم قرآن فورية"),
    PLANNER("planner", "خطة حفظ", "جدول عملي لحفظ ومراجعة السور"),
    ADMIN("admin", "مساعد الإدارة", "صياغة دورات وإعلانات وأسئلة قرآنية", staffOnly = true)
}

data class AiQuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class AiQuizPayload(
    val title: String,
    val questions: List<AiQuizQuestion>
)

data class AiChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val mode: AiMode = AiMode.TUTOR,
    val imagePreview: Bitmap? = null,
    val quiz: AiQuizPayload? = null,
    val isStreaming: Boolean = false,
    val isError: Boolean = false,
    val modelLabel: String = ""
)

data class AcademyAiContext(
    val academyName: String = "نور القرآن",
    val userRole: String = AppRoles.ROLE_STUDENT,
    val userName: String = "",
    val courses: List<Course> = emptyList(),
    val teachers: List<Teacher> = emptyList(),
    val videos: List<VideoLesson> = emptyList(),
    val materials: List<StudyMaterial> = emptyList(),
    val exams: List<InteractiveExam> = emptyList()
)

class AiAssistantViewModel : ViewModel() {

    private val _selectedMode = MutableStateFlow(AiMode.TUTOR)
    val selectedMode: StateFlow<AiMode> = _selectedMode.asStateFlow()

    private val _messages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val messages: StateFlow<List<AiChatMessage>> = _messages.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val conversationHistory = mutableListOf<Content>()
    private var activeJob: Job? = null

    private var cachedContextSummary: String = ""

    private fun buildSystemInstruction(): String = buildString {
        appendLine("أنت «مساعد نور القرآن الذكي»، مساعد قرآني وتعليمي عربي أمين، دقيق، وميسّر داخل تطبيق «نور القرآن».")
        appendLine("قواعد أساسية:")
        appendLine("1. تعامل مع القرآن الكريم بأقصى درجات التوقير والأمانة العلمية؛ لا تختلق أي آية قرآنية أو حديثاً أو تفسيراً أبداً، واذكر اسم السورة ورقم الآية بدقة متى أمكن.")
        appendLine("2. عند تفسير الآيات، اعتمد على أمهات كتب التفسير الموثوقة (كالتفسير الميسر وابن كثير والسعدي) بأسلوب عربي واضح ومنظم يعين على الفهم والتدبر والعمل.")
        appendLine("3. عند شرح أحكام التجويد، وضّح القاعدة ببساطة وقدّم أمثلة صحيحة من المصحف الشريف مع بيان موضع الغنة أو المد أو القلقلة.")
        appendLine("4. في المسائل الفقهية الخلافية والفتاوى الشرعية الخاصة، ذكّر المستخدم بلطف بمراجعة العلماء المختصين وجهات الإفتاء المعتمدة.")
        appendLine("5. إذا أرسل المستخدم صورة صفحة مصحف أو درس تجويد، حللها واشرح المعاني والأحكام الواردة فيها بوضوح.")
        appendLine("6. عندما يسأل المستخدم عن الدورات أو القرّاء أو التلاوات أو الملفات، اعتمد على بيانات المنصة المرفقة فقط دون اختلاق أسماء أو تفاصيل.")
        if (cachedContextSummary.isNotBlank()) {
            appendLine()
            appendLine("بيانات منصة نور القرآن الحالية (للمرجعية فقط):")
            appendLine(cachedContextSummary)
        }
    }

    private fun quizSchema(): Schema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Arabic title of the interactive quiz"),
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "prompt" to Schema.string(description = "Clear Arabic question prompt"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 concise Arabic answer choices"
                        ),
                        "correctIndex" to Schema.integer(description = "Zero-based index of the correct option (0..3)"),
                        "explanation" to Schema.string(description = "Short Arabic explanation of why the answer is right")
                    )
                ),
                description = "List of 4 multiple-choice questions"
            )
        )
    )

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                temperature = 0.7f
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(buildSystemInstruction()) }
        )

    private fun createQuizModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizSchema()
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(buildSystemInstruction()) }
        )

    private val primaryChatModel by lazy {
        createChatModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL)
    }

    private val primaryQuizModel by lazy {
        createQuizModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW)
    }

    private val fallbackQuizModel by lazy {
        createQuizModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL)
    }

    fun updateAcademyContext(ctx: AcademyAiContext) {
        val courseLines = ctx.courses.take(15).joinToString(" | ") { c ->
            val price = if (c.paid) c.priceText.ifBlank { "مدفوع" } else "مجاني"
            "${c.title} (${c.subject} - $price)"
        }
        val teacherLines = ctx.teachers.take(12).joinToString(" | ") { "${it.name} (${it.specialty})" }
        val videoLines = ctx.videos.take(10).joinToString(" | ") { it.title }
        val matLines = ctx.materials.take(10).joinToString(" | ") { "${it.title} [${it.fileType}]" }
        val examLines = ctx.exams.take(10).joinToString(" | ") { "${it.title} (${it.questions.size} سؤال)" }

        cachedContextSummary = buildString {
            appendLine("- اسم المنصة: ${ctx.academyName}")
            appendLine("- دور المستخدم الحالي: ${AppRoles.roleLabelAr(ctx.userRole)} ${if (ctx.userName.isNotBlank()) "(${ctx.userName})" else ""}")
            if (courseLines.isNotBlank()) appendLine("- الدورات القرآنية المتاحة: $courseLines")
            if (teacherLines.isNotBlank()) appendLine("- القرّاء والمعلمون: $teacherLines")
            if (videoLines.isNotBlank()) appendLine("- التلاوات والفيديوهات: $videoLines")
            if (matLines.isNotBlank()) appendLine("- الكتب والملفات: $matLines")
            if (examLines.isNotBlank()) appendLine("- الاختبارات: $examLines")
        }
    }

    fun selectMode(mode: AiMode) {
        _selectedMode.value = mode
    }

    fun clearConversation() {
        stopGeneration()
        conversationHistory.clear()
        _messages.value = emptyList()
        _statusMessage.value = null
    }

    fun stopGeneration() {
        activeJob?.cancel()
        activeJob = null
        _isGenerating.value = false
        _statusMessage.value = null
        _messages.value = _messages.value.map { msg ->
            if (msg.isStreaming) msg.copy(isStreaming = false) else msg
        }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        onUsingFallback: () -> Unit = {},
        block: suspend (GenerativeModel, String) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary, "Gemini 4") }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
            onUsingFallback()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
            onUsingFallback()
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback, "Gemini Flash-Lite") }
    }

    fun sendMessage(rawPrompt: String, attachedImage: Bitmap? = null) {
        val trimmed = rawPrompt.trim()
        if (trimmed.isEmpty() && attachedImage == null) return
        if (_isGenerating.value) return

        val mode = _selectedMode.value
        val userDisplayText = trimmed.ifBlank { "اشرح وحل ما في هذه الصورة بالتفصيل." }

        val userMsg = AiChatMessage(
            isUser = true,
            text = userDisplayText,
            mode = mode,
            imagePreview = attachedImage
        )
        val assistantMsgId = UUID.randomUUID().toString()
        val placeholderMsg = AiChatMessage(
            id = assistantMsgId,
            isUser = false,
            text = "",
            mode = mode,
            isStreaming = true
        )

        _messages.value = _messages.value + userMsg + placeholderMsg
        _isGenerating.value = true
        _statusMessage.value = if (mode == AiMode.QUIZ && attachedImage == null) {
            "جاري توليد اختبار تفاعلي مخصص..."
        } else {
            "جاري التفكير..."
        }

        activeJob = viewModelScope.launch {
            try {
                if (mode == AiMode.QUIZ && attachedImage == null) {
                    handleQuizGeneration(assistantMsgId, userDisplayText)
                } else {
                    handleChatGeneration(assistantMsgId, userDisplayText, mode, attachedImage)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI generation timed out after fallback", e)
                replaceMessage(
                    assistantMsgId,
                    text = "انتهت مهلة الاستجابة من الخادم. تحقق من اتصال الإنترنت وأعد المحاولة.",
                    isStreaming = false,
                    isError = true
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI generation failed", e)
                replaceMessage(
                    assistantMsgId,
                    text = friendlyAiError(e),
                    isStreaming = false,
                    isError = true
                )
            } finally {
                _isGenerating.value = false
                _statusMessage.value = null
                activeJob = null
            }
        }
    }

    private suspend fun handleQuizGeneration(assistantMsgId: String, topic: String) {
        val quizPrompt = """
            أنشئ اختباراً تفاعلياً قصيراً (4 أسئلة اختيار من متعدد) باللغة العربية حول:
            $topic
            اجعل كل سؤال واضحاً ودقيقاً مع 4 اختيارات منطقية، وحدد رقم الإجابة الصحيحة (0 إلى 3) مع شرح تربوي مختصر.
        """.trimIndent()

        var usedModel = "Gemini 4"
        val jsonString = runWithFallback(
            primary = primaryQuizModel,
            fallback = fallbackQuizModel,
            onUsingFallback = {
                _statusMessage.value = "التبديل تلقائياً إلى المحرك الأسرع..."
            }
        ) { model, label ->
            usedModel = label
            val buffer = StringBuilder()
            model.generateContentStream(quizPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            replaceMessage(
                assistantMsgId,
                text = "أعاد المساعد استجابة فارغة. جرّب إعادة صياغة الموضوع.",
                isStreaming = false,
                isError = true
            )
            return
        }

        val json = JSONObject(jsonString)
        val title = json.optString("title", "اختبار تفاعلي سريع")
        val qArr = json.optJSONArray("questions")
        val parsedQuestions = mutableListOf<AiQuizQuestion>()
        if (qArr != null) {
            for (i in 0 until qArr.length()) {
                val obj = qArr.optJSONObject(i) ?: continue
                val optsArr = obj.optJSONArray("options") ?: continue
                val opts = (0 until optsArr.length()).map { optsArr.optString(it) }.filter { it.isNotBlank() }
                if (opts.size < 2) continue
                val correct = obj.optInt("correctIndex", 0).coerceIn(0, opts.lastIndex)
                parsedQuestions.add(
                    AiQuizQuestion(
                        prompt = obj.optString("prompt").trim(),
                        options = opts,
                        correctIndex = correct,
                        explanation = obj.optString("explanation").trim()
                    )
                )
            }
        }

        if (parsedQuestions.isEmpty()) {
            replaceMessage(
                assistantMsgId,
                text = "تعذّر تنظيم أسئلة الاختبار. جرّب تحديد الدرس أو الموضوع بدقة أكبر.",
                isStreaming = false,
                isError = true
            )
            return
        }

        val summaryLine = "تم إعداد «$title» (${parsedQuestions.size} أسئلة). اختر الإجابة الصحيحة لكل سؤال لتظهر النتيجة والشرح فوراً:"
        _messages.value = _messages.value.map { msg ->
            if (msg.id == assistantMsgId) {
                msg.copy(
                    text = summaryLine,
                    quiz = AiQuizPayload(title = title, questions = parsedQuestions),
                    isStreaming = false,
                    isError = false,
                    modelLabel = usedModel
                )
            } else msg
        }

        conversationHistory.add(content("user") { text(topic) })
        conversationHistory.add(content("model") { text("تم إنشاء اختبار تفاعلي بعنوان: $title") })
    }

    private suspend fun handleChatGeneration(
        assistantMsgId: String,
        userDisplayText: String,
        mode: AiMode,
        attachedImage: Bitmap?
    ) {
        val modePrefix = when (mode) {
            AiMode.TUTOR -> "[وضع التفسير والتدبر — اشرح المعاني بدقة وأمانة بأسلوب ميسّر مع لطائف تدبّرية عملية]"
            AiMode.SUMMARIZER -> "[وضع أحكام التجويد — اشرح الحكم ببساطة في نقاط واضحة مع أمثلة دقيقة من القرآن الكريم]"
            AiMode.PLANNER -> "[وضع خطة الحفظ والمراجعة — قدّم جدولاً يومياً عملياً للحفظ الجديد والمراجعة والتثبيت]"
            AiMode.ADMIN -> "[وضع مساعد الإدارة — اكتب صياغة راقية وجاهزة للنشر داخل منصة نور القرآن]"
            AiMode.QUIZ -> "[أجب بشكل تفاعلي مع أسئلة مراجعة في القرآن والتجويد]"
        }
        val effectivePrompt = "$modePrefix\n$userDisplayText"

        val historySnapshot = conversationHistory.takeLast(12).toList()
        var usedModel = "Gemini 4"

        val replyText = runWithFallback(
            primary = primaryChatModel,
            fallback = fallbackChatModel,
            onUsingFallback = {
                _statusMessage.value = "التبديل تلقائياً إلى المحرك الأسرع..."
            }
        ) { model, label ->
            usedModel = label
            val buffer = StringBuilder()
            val stream = if (attachedImage != null) {
                val multimodalContent = content {
                    image(attachedImage)
                    text(effectivePrompt)
                }
                model.generateContentStream(multimodalContent)
            } else {
                val chat = model.startChat(history = historySnapshot)
                chat.sendMessageStream(effectivePrompt)
            }

            stream.collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    replaceMessage(
                        assistantMsgId,
                        text = buffer.toString(),
                        isStreaming = true,
                        isError = false,
                        modelLabel = usedModel
                    )
                }
            }
            buffer.toString()
        }

        if (replyText.isBlank()) {
            replaceMessage(
                assistantMsgId,
                text = "أعاد النموذج إجابة فارغة. جرّب إعادة طرح السؤال.",
                isStreaming = false,
                isError = true
            )
            return
        }

        replaceMessage(
            assistantMsgId,
            text = replyText,
            isStreaming = false,
            isError = false,
            modelLabel = usedModel
        )

        conversationHistory.add(content("user") { text(userDisplayText) })
        conversationHistory.add(content("model") { text(replyText) })
    }

    private fun replaceMessage(
        id: String,
        text: String,
        isStreaming: Boolean,
        isError: Boolean,
        modelLabel: String = ""
    ) {
        _messages.value = _messages.value.map { msg ->
            if (msg.id == id) {
                msg.copy(
                    text = text,
                    isStreaming = isStreaming,
                    isError = isError,
                    modelLabel = modelLabel.ifBlank { msg.modelLabel }
                )
            } else msg
        }
    }

    private fun friendlyAiError(e: Exception): String {
        val raw = e.localizedMessage.orEmpty()
        val lower = raw.lowercase()
        return when {
            "app check" in lower || "403" in lower ->
                "تعذّر التحقق الأمني من التطبيق (App Check). تأكد من اتصال الإنترنت وتشغيل النسخة المحدثة من المنصة."
            "quota" in lower || "429" in lower || "rate limit" in lower ->
                "تم الوصول لحد الاستخدام المؤقت للذكاء الاصطناعي. انتظر دقيقة وأعد المحاولة."
            "network" in lower || "unable to resolve host" in lower || "timeout" in lower ->
                "تعذّر الاتصال بخادم الذكاء الاصطناعي. تأكد من اتصال الإنترنت."
            else -> raw.ifBlank { "حدث خطأ غير متوقع أثناء توليد الإجابة. أعد المحاولة." }
        }
    }

    companion object {
        /**
         * Decodes and safely downscales a picked image URI on a background thread
         * so multimodal payloads stay lightweight (well below the 20MB limit).
         */
        suspend fun decodeScaledBitmap(context: Context, uri: Uri, maxDimPx: Int = 1280): Bitmap? =
            withContext(Dispatchers.IO) {
                try {
                    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, boundsOpts)
                    }
                    val srcW = boundsOpts.outWidth
                    val srcH = boundsOpts.outHeight
                    if (srcW <= 0 || srcH <= 0) return@withContext null

                    var sampleSize = 1
                    while (srcW / sampleSize > maxDimPx * 2 || srcH / sampleSize > maxDimPx * 2) {
                        sampleSize *= 2
                    }

                    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                    val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, decodeOpts)
                    } ?: return@withContext null

                    val maxSide = maxOf(decoded.width, decoded.height)
                    if (maxSide <= maxDimPx) {
                        decoded
                    } else {
                        val ratio = maxDimPx.toFloat() / maxSide.toFloat()
                        val targetW = (decoded.width * ratio).toInt().coerceAtLeast(1)
                        val targetH = (decoded.height * ratio).toInt().coerceAtLeast(1)
                        val scaled = Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
                        if (scaled !== decoded) decoded.recycle()
                        scaled
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to decode picked image", e)
                    null
                }
            }
    }
}
