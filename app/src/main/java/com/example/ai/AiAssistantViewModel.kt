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
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.UUID

private const val TAG = "AiAssistantVM"

enum class AiMode(
    val id: String,
    val labelAr: String,
    val subtitleAr: String,
    val staffOnly: Boolean = false
) {
    TUTOR("tutor", "تفسير وتدبر", "معاني الآيات وتدبّرها بأسلوب ميسّر"),
    FIQH("fiqh", "فقه وفتاوى", "شرح الأحكام والأدلة (تعليمي — ليس فتوى رسمية)"),
    SUMMARIZER("summarizer", "أحكام التجويد", "شرح مبسط مع أمثلة من المصحف"),
    ADAB_DUA("dua", "دعاء وتزكية", "أدعية مأثورة ونصائح إيمانية للطمأنينة"),
    QUIZ("quiz", "صانع اختبار", "اختبارات تجويد وفقه وعلوم قرآن فورية"),
    PLANNER("planner", "خطة حفظ", "جدول عملي لحفظ ومراجعة السور"),
    ADMIN("admin", "مساعد الإدارة", "صياغة دورات وإعلانات وردود إرشادية", staffOnly = true)
}

sealed interface AiConnectionState {
    data object Ready : AiConnectionState
    data object Busy : AiConnectionState
    data class Issue(val reason: String) : AiConnectionState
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
    val errorDetail: String = "",
    val retryPrompt: String? = null,
    val retryImage: Bitmap? = null,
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

    private val _connectionState = MutableStateFlow<AiConnectionState>(
        if (AiEngine.isFirebaseReady()) AiConnectionState.Ready else AiConnectionState.Issue("الخدمة قيد التهيئة")
    )
    val connectionState: StateFlow<AiConnectionState> = _connectionState.asStateFlow()

    private val _isTestingConnection = MutableStateFlow(false)
    val isTestingConnection: StateFlow<Boolean> = _isTestingConnection.asStateFlow()

    private val history = mutableListOf<Content>()
    private var activeJob: Job? = null

    @Volatile
    private var cachedContext: String = ""

    fun updateAcademyContext(ctx: AcademyAiContext) {
        val cList = ctx.courses.take(10).joinToString(" | ") { "${it.title} (${it.subject})" }
        val tList = ctx.teachers.take(8).joinToString(" | ") { "${it.name} (${it.specialty})" }
        val vList = ctx.videos.take(8).joinToString(" | ") { it.title }
        val mList = ctx.materials.take(8).joinToString(" | ") { it.title }
        val eList = ctx.exams.take(8).joinToString(" | ") { it.title }

        cachedContext = buildString {
            appendLine("المنصة: ${ctx.academyName} | الدور: ${AppRoles.roleLabelAr(ctx.userRole)}")
            if (cList.isNotBlank()) appendLine("الدورات: $cList")
            if (tList.isNotBlank()) appendLine("القرّاء والمعلمون: $tList")
            if (vList.isNotBlank()) appendLine("الفيديوهات: $vList")
            if (mList.isNotBlank()) appendLine("الكتب: $mList")
            if (eList.isNotBlank()) appendLine("الاختبارات: $eList")
        }
    }

    fun selectMode(mode: AiMode) {
        _selectedMode.value = mode
    }

    fun clearConversation() {
        stopGeneration()
        history.clear()
        _messages.value = emptyList()
        _statusMessage.value = null
        _connectionState.value = if (AiEngine.isFirebaseReady()) {
            AiConnectionState.Ready
        } else {
            AiConnectionState.Issue("الخدمة قيد التهيئة")
        }
    }

    fun stopGeneration() {
        activeJob?.cancel()
        activeJob = null
        _isGenerating.value = false
        _statusMessage.value = null
        _connectionState.value = AiConnectionState.Ready
        _messages.value = _messages.value.map { msg ->
            if (msg.isStreaming) msg.copy(isStreaming = false) else msg
        }
    }

    fun runConnectionTest(onResult: (AiHealthResult) -> Unit) {
        if (_isTestingConnection.value) return
        _isTestingConnection.value = true
        _connectionState.value = AiConnectionState.Busy
        viewModelScope.launch {
            try {
                val res = AiEngine.runHealthCheck()
                _connectionState.value = if (res.ok) {
                    AiConnectionState.Ready
                } else {
                    AiConnectionState.Issue("تعذّر الاتصال")
                }
                onResult(res)
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isTestingConnection.value = false
            }
        }
    }

    fun retryMessage(failedMessage: AiChatMessage) {
        val prompt = failedMessage.retryPrompt ?: return
        if (_isGenerating.value) return
        _selectedMode.value = failedMessage.mode
        val list = _messages.value
        val idx = list.indexOfFirst { it.id == failedMessage.id }
        _messages.value = if (idx > 0 && list[idx - 1].isUser && list[idx - 1].text == prompt) {
            list.filterIndexed { i, _ -> i != idx && i != idx - 1 }
        } else {
            list.filterNot { it.id == failedMessage.id }
        }
        sendMessage(prompt, failedMessage.retryImage)
    }

    fun askAboutAyah(surahName: String, ayahNumber: Int, ayahText: String) {
        _selectedMode.value = AiMode.TUTOR
        val prompt = "فسّر لي قوله تعالى من $surahName (آية $ayahNumber): ﴿$ayahText﴾ مع المعنى الميسّر وأبرز اللطائف التدبرية وحكم تجويدي واحد فيها."
        if (_isGenerating.value) stopGeneration()
        sendMessage(prompt, null)
    }

    fun askFiqhQuestion(title: String, details: String) {
        _selectedMode.value = AiMode.FIQH
        val prompt = buildString {
            appendLine("أجبني بإيجاز تعليمي منظم مع الأدلة المعتبرة حول هذا السؤال الفقهي:")
            appendLine("العنوان: $title")
            if (details.isNotBlank()) appendLine("التفاصيل: $details")
            append("مع ذكر تنبيه لطيف بأن الفتوى الخاصة تُؤخذ من الشيخ المعتمد في المنتدى الديني.")
        }
        if (_isGenerating.value) stopGeneration()
        sendMessage(prompt, null)
    }

    fun sendMessage(rawPrompt: String, attachedImage: Bitmap? = null) {
        val trimmed = rawPrompt.trim()
        if (trimmed.isEmpty() && attachedImage == null) return
        if (_isGenerating.value) return

        val mode = _selectedMode.value
        val userDisplay = trimmed.ifBlank { "اشرح ما في هذه الصورة من معانٍ أو أحكام تجويد بالتفصيل." }

        val userMsg = AiChatMessage(
            isUser = true,
            text = userDisplay,
            mode = mode,
            imagePreview = attachedImage
        )
        val replyId = UUID.randomUUID().toString()
        val placeholder = AiChatMessage(
            id = replyId,
            isUser = false,
            text = "",
            mode = mode,
            isStreaming = true
        )

        _messages.value = _messages.value + userMsg + placeholder
        _isGenerating.value = true
        _connectionState.value = AiConnectionState.Busy
        _statusMessage.value = if (mode == AiMode.QUIZ && attachedImage == null) {
            "جاري إعداد اختبار تفاعلي..."
        } else {
            "جاري التفكير وكتابة الإجابة..."
        }

        activeJob = viewModelScope.launch {
            try {
                if (!AiEngine.isFirebaseReady()) {
                    _connectionState.value = AiConnectionState.Issue("تعذّر التهيئة")
                    updateMessage(
                        id = replyId,
                        text = "تعذّر تهيئة خدمة المساعد الذكي داخل التطبيق. أعد فتح التطبيق وتأكد من اتصال الإنترنت.",
                        isStreaming = false,
                        isError = true,
                        errorDetail = "FirebaseApp not initialized",
                        retryPrompt = userDisplay,
                        retryImage = attachedImage
                    )
                    return@launch
                }

                if (mode == AiMode.QUIZ && attachedImage == null) {
                    runQuizFlow(replyId, userDisplay)
                } else {
                    runChatFlow(replyId, userDisplay, mode, attachedImage)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI timed out after fallback", e)
                _connectionState.value = AiConnectionState.Issue("انتهت المهلة")
                updateMessage(
                    id = replyId,
                    text = "انتهت مهلة الاستجابة من الخادم. تأكد من قوة الإنترنت ثم اضغط «إعادة المحاولة».",
                    isStreaming = false,
                    isError = true,
                    errorDetail = "Timeout",
                    retryPrompt = userDisplay,
                    retryImage = attachedImage
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI error: ${e.javaClass.simpleName} - ${e.message}", e)
                val (friendly, code) = AiEngine.formatFriendlyError(e)
                _connectionState.value = AiConnectionState.Issue("خطأ في الاتصال")
                updateMessage(
                    id = replyId,
                    text = friendly,
                    isStreaming = false,
                    isError = true,
                    errorDetail = code,
                    retryPrompt = userDisplay,
                    retryImage = attachedImage
                )
            } finally {
                _isGenerating.value = false
                _statusMessage.value = null
                activeJob = null
            }
        }
    }

    private suspend fun runQuizFlow(replyId: String, topic: String) {
        val result = AiEngine.streamQuizJson(
            topic = topic,
            onStatus = { _statusMessage.value = it }
        )
        if (result.text.isBlank()) {
            _connectionState.value = AiConnectionState.Issue("استجابة فارغة")
            updateMessage(
                id = replyId,
                text = "لم يصل رد للاختبار هذه المرة. جرّب إعادة المحاولة أو تحديد اسم السورة بوضوح.",
                isStreaming = false,
                isError = true,
                retryPrompt = topic
            )
            return
        }
        val parsed = parseQuizJson(result.text)
        if (parsed == null || parsed.questions.isEmpty()) {
            _connectionState.value = AiConnectionState.Issue("تعذّر تنظيم الأسئلة")
            updateMessage(
                id = replyId,
                text = "تعذّر تنظيم أسئلة الاختبار. اضغط «إعادة المحاولة» للمتابعة.",
                isStreaming = false,
                isError = true,
                retryPrompt = topic
            )
            return
        }

        _connectionState.value = AiConnectionState.Ready
        _messages.value = _messages.value.map { msg ->
            if (msg.id == replyId) {
                msg.copy(
                    text = "تم إعداد «${parsed.title}» (${parsed.questions.size} أسئلة). اختر الإجابة الصحيحة لكل سؤال:",
                    quiz = parsed,
                    isStreaming = false,
                    isError = false,
                    modelLabel = result.modelLabel
                )
            } else msg
        }
        history.add(content("user") { text(topic) })
        history.add(content("model") { text("تم إعداد اختبار بعنوان: ${parsed.title}") })
    }

    private suspend fun runChatFlow(
        replyId: String,
        userDisplay: String,
        mode: AiMode,
        attachedImage: Bitmap?
    ) {
        val modeDirective = when (mode) {
            AiMode.TUTOR -> "[وضع التفسير والتدبر: ابدأ بالخلاصة ثم المعنى الميسّر ثم اللطائف التدبرية ثم فائدة عملية]"
            AiMode.FIQH -> "[وضع الفقه والشرح التعليمي: ابدأ بالحكم العام، ثم الأدلة الموثقة، ثم الخلاف المعتبر إن وجد، ثم خطوة عملية وتذكير بمراجعة الشيخ]"
            AiMode.SUMMARIZER -> "[وضع أحكام التجويد: عرّف القاعدة واذكر حروفها مع أمثلة قرآنية دقيقة وطريقة النطق]"
            AiMode.ADAB_DUA -> "[وضع الدعاء والتزكية: اذكر أدعية مأثورة من القرآن والسنة وكلمات إيمانية دافئة للطمأنينة]"
            AiMode.PLANNER -> "[وضع خطة الحفظ والمراجعة: ضع جدولاً يومياً واضحاً بالأجزاء أو الصفحات مع نصيحة للتثبيت]"
            AiMode.ADMIN -> "[وضع صياغة محتوى إسلامي راقٍ ومنظم جاهز للنشر أو الرد الإرشادي]"
            AiMode.QUIZ -> "[وضع المراجعة التفاعلية]"
        }
        val needsContext = listOf("دور", "كورس", "قارئ", "شيخ", "مشايخ", "منص", "كتاب", "ملف", "اختبار", "فيديو", "معلم")
            .any { userDisplay.contains(it) }
        val contextSnippet = if (needsContext && cachedContext.isNotBlank()) "\n[بيانات التطبيق:]\n$cachedContext\n" else ""
        val effectivePrompt = "$modeDirective$contextSnippet\n$userDisplay"

        val result = AiEngine.streamReply(
            prompt = effectivePrompt,
            history = history.toList(),
            attachedImage = attachedImage,
            onStatus = { _statusMessage.value = it },
            onPartial = { partialText, modelLabel ->
                updateMessage(
                    id = replyId,
                    text = partialText,
                    isStreaming = true,
                    isError = false,
                    modelLabel = modelLabel
                )
            }
        )

        if (result.text.isBlank()) {
            _connectionState.value = AiConnectionState.Issue("إجابة فارغة")
            updateMessage(
                id = replyId,
                text = "أعاد المساعد استجابة فارغة. اضغط «إعادة المحاولة» أو أعد صياغة السؤال.",
                isStreaming = false,
                isError = true,
                retryPrompt = userDisplay,
                retryImage = attachedImage
            )
            return
        }

        _connectionState.value = AiConnectionState.Ready
        updateMessage(
            id = replyId,
            text = result.text,
            isStreaming = false,
            isError = false,
            modelLabel = result.modelLabel
        )
        history.add(content("user") { text(userDisplay) })
        history.add(content("model") { text(result.text) })
    }

    private fun parseQuizJson(raw: String): AiQuizPayload? = runCatching {
        val json = JSONObject(raw)
        val title = json.optString("title", "اختبار قرآني تفاعلي")
        val arr = json.optJSONArray("questions") ?: return null
        val questions = mutableListOf<AiQuizQuestion>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val optsArr = obj.optJSONArray("options") ?: continue
            val opts = (0 until optsArr.length()).map { optsArr.optString(it) }.filter { it.isNotBlank() }
            if (opts.size < 2) continue
            questions.add(
                AiQuizQuestion(
                    prompt = obj.optString("prompt").trim(),
                    options = opts,
                    correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, opts.lastIndex),
                    explanation = obj.optString("explanation").trim()
                )
            )
        }
        if (questions.isEmpty()) null else AiQuizPayload(title = title, questions = questions)
    }.getOrNull()

    private fun updateMessage(
        id: String,
        text: String,
        isStreaming: Boolean,
        isError: Boolean,
        modelLabel: String = "",
        errorDetail: String = "",
        retryPrompt: String? = null,
        retryImage: Bitmap? = null
    ) {
        _messages.value = _messages.value.map { msg ->
            if (msg.id == id) {
                msg.copy(
                    text = text,
                    isStreaming = isStreaming,
                    isError = isError,
                    modelLabel = modelLabel.ifBlank { msg.modelLabel },
                    errorDetail = errorDetail.ifBlank { msg.errorDetail },
                    retryPrompt = retryPrompt ?: msg.retryPrompt,
                    retryImage = retryImage ?: msg.retryImage
                )
            } else msg
        }
    }

    companion object {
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
