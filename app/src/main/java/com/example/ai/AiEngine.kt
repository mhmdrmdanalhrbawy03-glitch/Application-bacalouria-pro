package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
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

private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_STATUS_REGEX = Regex("\\b(?:429|500|502|503|504)\\b")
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
    "temporarily"
)

data class AiStreamResult(
    val text: String,
    val modelLabel: String
)

/**
 * Fresh, modular Firebase AI Logic engine built with:
 * - Lazy model initialization (prevents startup crashes)
 * - Explicit ThinkingLevel matching each Gemini model contract
 * - Split timeout failover (25s primary -> 35s fallback)
 * - Zero fallback on 403/App Check blocks so real configuration issues surface cleanly
 * - Streaming chat & multimodal vision + structured JSON quiz generation
 */
object AiEngine {

    private val systemPrompt = """
        أنت «مساعد نور القرآن الذكي» — معلم ومفسر قرآني عربي أمين، لطيف، ودقيق داخل تطبيق «نور القرآن».
        التزم بهذه المبادئ بدقة:
        1. لا تختلق أبداً أي آية قرآنية أو حديثاً نبوياً؛ ضع الآيات المتأكد منها بين القوسين ﴿ ... ﴾ واذكر اسم السورة ورقم الآية.
        2. اعتمد في التفسير على أمهات كتب التفسير المعتمدة (الميسر، ابن كثير، السعدي) بأسلوب واضح ومؤثر يعين على الفهم والتدبر.
        3. في أحكام التجويد: اذكر القاعدة باختصار مع أمثلة صحيحة من المصحف وبيّن موضع الحكم.
        4. في المسائل الفقهية الخاصة والفتاوى: ذكّر المستخدم بلطف بمراجعة العلماء المختصين أو دار الإفتاء.
        5. نظّم إجاباتك بعناوين واضحة قصيرة ونقاط مريحة للعين بدون حشو.
        6. عند تحليل صورة صفحة مصحف أو درس تجويد: اقرأ النص بوضوح واشرح معناه وأهم أحكامه.
    """.trimIndent()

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
                        "explanation" to Schema.string(description = "Brief Arabic explanation")
                    )
                ),
                description = "4 multiple-choice questions"
            )
        )
    )

    private fun buildChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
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
        Firebase.ai.generativeModel(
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

    private val primaryChat by lazy { buildChatModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackChat by lazy { buildChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }
    private val primaryQuiz by lazy { buildQuizModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackQuiz by lazy { buildQuizModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    fun isFirebaseReady(): Boolean = runCatching { FirebaseApp.getInstance() }.isSuccess

    suspend fun streamReply(
        prompt: String,
        history: List<Content>,
        attachedImage: Bitmap?,
        onStatus: (String) -> Unit,
        onPartial: (text: String, modelLabel: String) -> Unit
    ): AiStreamResult {
        val cleanHistory = sanitizeHistory(history)
        return runWithFailover(
            primary = primaryChat,
            fallback = fallbackChat,
            onSwitching = { onStatus("التبديل إلى المحرك السريع...") }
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
                    Log.w(TAG, "History rejected; retrying stateless turn", e)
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
            أنشئ اختباراً تفاعلياً قصيراً (4 أسئلة اختيار من متعدد) باللغة العربية حول:
            $topic
            اجعل كل سؤال دقيقاً بـ 4 اختيارات، وحدد رقم الإجابة الصحيحة (0 إلى 3) مع شرح مختصر مفيد.
        """.trimIndent()

        return runWithFailover(
            primary = primaryQuiz,
            fallback = fallbackQuiz,
            onSwitching = { onStatus("التبديل إلى المحرك السريع...") }
        ) { model, label ->
            val buffer = StringBuilder()
            model.generateContentStream(quizPrompt).collect { chunk ->
                val piece = chunk.text
                if (!piece.isNullOrEmpty()) buffer.append(piece)
            }
            AiStreamResult(text = buffer.toString().trim(), modelLabel = label)
        }
    }

    private suspend fun <T> runWithFailover(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        onSwitching: () -> Unit,
        block: suspend (GenerativeModel, String) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary, "Gemini 4") }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary timed out after ${PRIMARY_TIMEOUT_MS}ms; switching to fallback", e)
            onSwitching()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!shouldFailover(e)) {
                throw e
            }
            Log.w(TAG, "Primary transient failure (${e.javaClass.simpleName}); switching to fallback", e)
            onSwitching()
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback, "Flash-Lite") }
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
        for (item in raw.takeLast(8)) {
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
                "تعذّر التحقق من أمان الاتصال (App Check). تأكد من تحديث التطبيق ووجود اتصال إنترنت مستقر ثم حاول مجدداً."
            "404" in lower || "not found" in lower ->
                "النموذج المطلوب غير متاح مؤقتاً على الخادم. اضغط «إعادة المحاولة»."
            "quota" in lower || "429" in lower || "rate limit" in lower ->
                "تم تجاوز حد الطلبات المؤقت. انتظر بضع ثوانٍ ثم اضغط «إعادة المحاولة»."
            "network" in lower || "unable to resolve host" in lower || "failed to connect" in lower || "timeout" in lower ->
                "انقطع الاتصال بالإنترنت أو تأخر رد الخادم. تحقق من الشبكة وأعد المحاولة."
            "safety" in lower || "blocked" in lower ->
                "تم حجب الإجابة لحماية جودة المحتوى. حاول صياغة السؤال بعبارة أوضح."
            else ->
                "تعذّر إتمام الرد الآن. اضغط «إعادة المحاولة» للمتابعة."
        }
        val shortCode = raw.take(90)
        return message to shortCode
    }
}
