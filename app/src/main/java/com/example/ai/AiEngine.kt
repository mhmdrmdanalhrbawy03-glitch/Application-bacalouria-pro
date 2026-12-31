package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseStoppedException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "NoorAiEngine"

// Official Free-Tier Gemini models via Google AI backend (NO API key and NO billing required!).
private const val MODEL_FLASH_LITE = "gemini-3.5-flash-lite"
private const val MODEL_HYDROGEN = "gemini-4-hydrogen"
private const val MODEL_FLASH_38 = "gemini-3.8-flash"

private const val TIER_1_TIMEOUT_MS = 18_000L
private const val TIER_2_TIMEOUT_MS = 20_000L
private const val TIER_3_TIMEOUT_MS = 22_000L

private val TRANSIENT_STATUS_REGEX = Regex("\\b(?:404|429|500|502|503|504)\\b")
private val AUTH_BLOCK_REGEX = Regex("\\b(?:401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
    "internal error",
    "try again",
    "temporarily",
    "billing",
    "free tier",
    "paid",
    "not found",
    "deprecated",
    "unsupported",
    "model is not available"
)

data class AiStreamResult(
    val text: String,
    val modelLabel: String
)

data class AiHealthResult(
    val ok: Boolean,
    val modelLabel: String,
    val latencyMs: Long,
    val messageAr: String,
    val technicalDetail: String = ""
)

private data class ModelSlot(
    val model: GenerativeModel,
    val label: String,
    val timeoutMs: Long
)

/**
 * Rebuilt 3-Tier Free-Tier Firebase AI Logic Engine (Google AI Backend — Zero API Key Needed):
 * - Explicitly targets GenerativeBackend.googleAI() so no paid Vertex AI billing is triggered.
 * - Automatic 3-model failover chain:
 *     1) gemini-3.5-flash-lite (ThinkingLevel.MINIMAL, 18s)
 *     2) gemini-4-hydrogen     (ThinkingLevel.LOW, 20s)
 *     3) gemini-3.8-flash      (ThinkingLevel.LOW, 22s)
 * - Total worst-case window stays <= 60s.
 * - Strict transparent surfacing for HTTP 403 / App Check attestation failures.
 * - Includes live connection self-test (runHealthCheck).
 */
object AiEngine {

    private val systemPrompt = """
        أنت «مساعد نور القرآن الذكي» — معلم ومفسّر وباحث شرعي عربي أمين، لطيف، ومتقن داخل تطبيق «نور القرآن».
        التزم بهذه المنهجية بدقة في كل إجابة:
        1. الأمانة العلمية: لا تختلق أبداً أي آية قرآنية أو حديثاً نبوياً. ضع الآيات المتأكد منها بين ﴿ ... ﴾ واذكر اسم السورة ورقم الآية. وفي الأحاديث اذكر المصدر ودرجتها إن كنت متيقناً (متفق عليه / صحيح / حسن).
        2. تنظيم الإجابة: ابدأ دائماً بـ **الخلاصة المباشرة** في سطر أو سطرين، ثم قسّم الشرح بعناوين قصيرة واضحة ونقاط مريحة للقراءة:
           - **الأدلة من القرآن والسنة** (عند الحاجة)
           - **الشرح والتفصيل** بأسلوب عربي فصيح قريب للقلب
           - **فائدة عملية / خطوات تطبيقية**
        3. في التفسير والتدبر: استرشد بمنهج الميسر وابن كثير والسعدي مع إبراز رسائل الطمأنينة والعمل.
        4. في أحكام التجويد: عرّف الحكم باختصار، واذكر حروفه، وهات أمثلة صحيحة من المصحف مع توضيح موضع التطبيق.
        5. في الفقه والمسائل الشرعية: اعرض القول الراجح أو أقوال المذاهب المعتبرة بأدب وإنصاف، واختم بتذكير لطيف بأن الإجابة تعليمية وأن الفتوى الملزمة في النوازل الخاصة تُؤخذ من العلماء المعتمدين أو قسم «اسأل الشيخ» داخل التطبيق.
        6. في الأدعية والتزكية: استخدم الأدعية المأثورة من القرآن والسنة بنبرة إيمانية دافئة تشرح الصدر.
        7. عند تحليل صورة صفحة مصحف أو درس: اقرأ ما يظهر بوضوح، صحّح الفهم بلطف، واشرح المعنى وأبرز أحكام التلاوة.
    """.trimIndent()

    private fun aiClient() = Firebase.ai(backend = GenerativeBackend.googleAI())

    private fun buildQuizSchema(): Schema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Arabic title of the quiz"),
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "prompt" to Schema.string(description = "Clear Arabic question"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "4 concise Arabic answer options"
                        ),
                        "correctIndex" to Schema.integer(description = "0-based index of the right answer"),
                        "explanation" to Schema.string(description = "Brief Arabic explanation with Quran/Hadith note if relevant")
                    )
                ),
                description = "4 multiple-choice questions"
            )
        )
    )

    private fun buildChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        aiClient().generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(systemPrompt) }
        )

    private fun buildQuizModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        aiClient().generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = buildQuizSchema()
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(systemPrompt) }
        )

    // Strictly match ThinkingLevel to each model contract:
    // - gemini-3.5-flash-lite supports MINIMAL
    // - gemini-4-hydrogen & gemini-3.8-flash require LOW (MINIMAL throws HTTP 400)
    private val chatSlots by lazy {
        listOf(
            ModelSlot(buildChatModel(MODEL_FLASH_LITE, ThinkingLevel.MINIMAL), "Gemini 3.5 Lite • مجاني", TIER_1_TIMEOUT_MS),
            ModelSlot(buildChatModel(MODEL_HYDROGEN, ThinkingLevel.LOW), "Gemini 4 Hydrogen • مجاني", TIER_2_TIMEOUT_MS),
            ModelSlot(buildChatModel(MODEL_FLASH_38, ThinkingLevel.LOW), "Gemini 3.8 Flash • مجاني", TIER_3_TIMEOUT_MS)
        )
    }

    private val quizSlots by lazy {
        listOf(
            ModelSlot(buildQuizModel(MODEL_FLASH_LITE, ThinkingLevel.MINIMAL), "Gemini 3.5 Lite • مجاني", TIER_1_TIMEOUT_MS),
            ModelSlot(buildQuizModel(MODEL_HYDROGEN, ThinkingLevel.LOW), "Gemini 4 Hydrogen • مجاني", TIER_2_TIMEOUT_MS),
            ModelSlot(buildQuizModel(MODEL_FLASH_38, ThinkingLevel.LOW), "Gemini 3.8 Flash • مجاني", TIER_3_TIMEOUT_MS)
        )
    }

    private val healthSlots by lazy {
        listOf(
            ModelSlot(
                aiClient().generativeModel(
                    modelName = MODEL_FLASH_LITE,
                    generationConfig = generationConfig {
                        maxOutputTokens = 32
                        thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
                    }
                ),
                "Gemini 3.5 Lite",
                12_000L
            ),
            ModelSlot(
                aiClient().generativeModel(
                    modelName = MODEL_HYDROGEN,
                    generationConfig = generationConfig {
                        maxOutputTokens = 32
                        thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
                    }
                ),
                "Gemini 4 Hydrogen",
                15_000L
            ),
            ModelSlot(
                aiClient().generativeModel(
                    modelName = MODEL_FLASH_38,
                    generationConfig = generationConfig {
                        maxOutputTokens = 32
                        thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
                    }
                ),
                "Gemini 3.8 Flash",
                15_000L
            )
        )
    }

    fun isFirebaseReady(): Boolean = runCatching { FirebaseApp.getInstance() }.isSuccess

    suspend fun runHealthCheck(): AiHealthResult {
        if (!isFirebaseReady()) {
            return AiHealthResult(
                ok = false,
                modelLabel = "",
                latencyMs = 0L,
                messageAr = "Firebase غير مهيّأ في هذه النسخة.",
                technicalDetail = "FirebaseApp not initialized"
            )
        }
        val started = System.currentTimeMillis()
        return try {
            val result = runAcrossSlots(
                slots = healthSlots,
                onSwitching = {}
            ) { model, label ->
                val resp = model.generateContent("أجب بكلمة واحدة فقط: جاهز")
                AiStreamResult(resp.text.orEmpty().trim(), label)
            }
            val elapsed = (System.currentTimeMillis() - started).coerceAtLeast(1L)
            if (result.text.isNotBlank()) {
                AiHealthResult(
                    ok = true,
                    modelLabel = result.modelLabel,
                    latencyMs = elapsed,
                    messageAr = "المساعد متصل ويعمل بنجاح عبر ${result.modelLabel} (${elapsed}ms)"
                )
            } else {
                AiHealthResult(
                    ok = false,
                    modelLabel = result.modelLabel,
                    latencyMs = elapsed,
                    messageAr = "تم الاتصال لكن عاد الرد فارغاً."
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val elapsed = (System.currentTimeMillis() - started).coerceAtLeast(1L)
            val (msg, code) = formatFriendlyError(e)
            AiHealthResult(
                ok = false,
                modelLabel = "",
                latencyMs = elapsed,
                messageAr = msg,
                technicalDetail = code
            )
        }
    }

    suspend fun streamReply(
        prompt: String,
        history: List<Content>,
        attachedImage: Bitmap?,
        onStatus: (String) -> Unit,
        onPartial: (text: String, modelLabel: String) -> Unit
    ): AiStreamResult {
        val cleanHistory = sanitizeHistory(history)
        return runAcrossSlots(
            slots = chatSlots,
            onSwitching = { nextLabel -> onStatus("التبديل تلقائياً إلى $nextLabel...") }
        ) { model, label ->
            val buffer = StringBuilder()

            suspend fun collect(useHistory: Boolean) {
                val flow = when {
                    attachedImage != null -> {
                        val payload = content {
                            image(attachedImage)
                            text(prompt)
                        }
                        model.generateContentStream(payload)
                    }
                    useHistory && cleanHistory.isNotEmpty() -> {
                        model.startChat(history = cleanHistory).sendMessageStream(prompt)
                    }
                    else -> {
                        model.generateContentStream(prompt)
                    }
                }
                flow.collect { chunk ->
                    val piece = chunk.text
                    if (!piece.isNullOrEmpty()) {
                        buffer.append(piece)
                        onPartial(buffer.toString(), label)
                    }
                }
            }

            try {
                collect(useHistory = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val lower = e.message.orEmpty().lowercase()
                if (attachedImage == null && cleanHistory.isNotEmpty() && buffer.isEmpty() &&
                    ("role" in lower || "history" in lower || "alternat" in lower || "400" in lower)
                ) {
                    Log.w(TAG, "History rejected; retrying stateless turn on $label", e)
                    collect(useHistory = false)
                } else {
                    throw e
                }
            }
            AiStreamResult(text = buffer.toString().trim(), modelLabel = label)
        }
    }

    suspend fun streamQuizJson(
        topic: String,
        onStatus: (String) -> Unit
    ): AiStreamResult {
        val quizPrompt = """
            أنشئ اختباراً تفاعلياً دقيقاً (4 أسئلة اختيار من متعدد) باللغة العربية حول:
            $topic
            اجعل كل سؤال واضحاً بـ 4 اختيارات منطقية، وحدد رقم الإجابة الصحيحة (0 إلى 3) مع شرح مختصر مفيد يوضح الدليل أو القاعدة.
        """.trimIndent()

        return runAcrossSlots(
            slots = quizSlots,
            onSwitching = { nextLabel -> onStatus("التبديل تلقائياً إلى $nextLabel...") }
        ) { model, label ->
            val buffer = StringBuilder()
            model.generateContentStream(quizPrompt).collect { chunk ->
                val piece = chunk.text
                if (!piece.isNullOrEmpty()) buffer.append(piece)
            }
            AiStreamResult(text = buffer.toString().trim(), modelLabel = label)
        }
    }

    private suspend fun <T> runAcrossSlots(
        slots: List<ModelSlot>,
        onSwitching: (String) -> Unit,
        block: suspend (GenerativeModel, String) -> T
    ): T {
        var lastError: Exception? = null
        slots.forEachIndexed { index, slot ->
            try {
                return withTimeout(slot.timeoutMs) { block(slot.model, slot.label) }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                lastError = e
                Log.w(TAG, "Slot ${slot.label} timed out after ${slot.timeoutMs}ms", e)
                if (index < slots.lastIndex) onSwitching(slots[index + 1].label)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!shouldFailover(e) || index == slots.lastIndex) {
                    throw e
                }
                lastError = e
                Log.w(TAG, "Slot ${slot.label} failed (${e.javaClass.simpleName}); switching to next model", e)
                onSwitching(slots[index + 1].label)
            }
        }
        throw lastError ?: IllegalStateException("All free Gemini model tiers failed.")
    }

    private fun isAppCheckOrAuthError(e: Exception): Boolean {
        val msg = e.message.orEmpty().lowercase()
        return "app check" in msg || "appcheck" in msg || "attestation" in msg ||
            AUTH_BLOCK_REGEX.containsMatchIn(msg)
    }

    private fun shouldFailover(e: Exception): Boolean {
        if (isAppCheckOrAuthError(e)) return false
        if (e is RequestTimeoutException || e is QuotaExceededException || e is ResponseStoppedException) {
            return true
        }
        val msg = e.message.orEmpty().lowercase()
        if (TRANSIENT_STATUS_REGEX.containsMatchIn(msg)) return true
        if (TRANSIENT_PHRASES.any { it in msg }) return true
        return e is ServerException && !AUTH_BLOCK_REGEX.containsMatchIn(msg)
    }

    private fun sanitizeHistory(raw: List<Content>): List<Content> {
        val out = mutableListOf<Content>()
        for (item in raw.takeLast(10)) {
            val role = item.role?.lowercase().orEmpty()
            if (out.isEmpty() && role != "user") continue
            if (out.lastOrNull()?.role?.lowercase() == role) continue
            out.add(item)
        }
        if (out.lastOrNull()?.role?.lowercase() == "user") {
            out.removeAt(out.lastIndex)
        }
        return out
    }

    fun formatFriendlyError(e: Exception): Pair<String, String> {
        val raw = e.message.orEmpty().ifBlank { e.javaClass.simpleName }
        val lower = raw.lowercase()
        val message = when {
            "app check" in lower || "appcheck" in lower || "attestation" in lower || "403" in lower ->
                "تعذّر التحقق من أمان الاتصال (App Check). تأكد من تسجيل رمز App Check لهذه النسخة في Firebase أو افتح التطبيق من أحدث نسخة منشورة ثم أعد المحاولة."
            "billing" in lower || "paid" in lower || "free tier" in lower ->
                "تمت تجربة جميع نماذج Gemini المجانية الثلاثة بدون مفتاح API. الخدمة مقيّدة مؤقتاً في مشروع Firebase؛ جرّب لاحقاً أو اسأل الشيخ مباشرة في «المنتدى الديني»."
            "404" in lower || "not found" in lower ->
                "النموذج المطلوب غير متاح مؤقتاً على الخادم. اضغط «إعادة المحاولة» أو استخدم زر «فحص الاتصال»."
            "quota" in lower || "429" in lower || "rate limit" in lower ->
                "تم الوصول لحد الطلبات المجانية المؤقت لجميع النماذج. انتظر 10 ثوانٍ ثم اضغط «إعادة المحاولة»."
            "network" in lower || "unable to resolve host" in lower || "failed to connect" in lower || "timeout" in lower ->
                "انقطع الاتصال بالإنترنت أو تأخر رد الخادم. تحقق من الشبكة وأعد المحاولة."
            "safety" in lower || "blocked" in lower ->
                "تم حجب الإجابة لحماية جودة المحتوى. حاول صياغة السؤال بعبارة أوضح."
            else ->
                "تعذّر إتمام الرد الآن. اضغط «إعادة المحاولة» أو اضغط أيقونة الفحص بالأعلى."
        }
        val shortCode = raw.take(100)
        return message to shortCode
    }
}
