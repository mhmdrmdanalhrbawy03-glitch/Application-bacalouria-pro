package com.example.ai

import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.TextPart
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit

private const val TAG = "NoorAiEngine"

private const val PRIMARY_MODEL = "gemini-3.5-flash-lite"
private const val FALLBACK_MODEL = "gemini-4-hydrogen"
private const val PRIMARY_THINKING = "MINIMAL"
private const val FALLBACK_THINKING = "LOW"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private const val API_ROOT = "https://generativelanguage.googleapis.com/v1beta/models"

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
 * محرك المساعد على Gemini REST مباشرة بمفتاح API، بدل Firebase AI Logic:
 * - نفس البرومبت ونفس معالجة الأخطاء، مع الموديل الرخيص أساسياً والموديل الأقوى بديلاً
 * - بث الردود (SSE) ليعمل نفس تأثير الكتابة التدريجية في الواجهة
 * - مهل منفصلة 25 ثانية للأساسي ثم 35 ثانية للبديل
 * - لا تحويل للبديل عند 401/403 حتى تظهر مشكلة المفتاح بوضوح
 * - محادثة + صور + توليد اختبار JSON منظم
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

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    private val http: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private fun apiKey(): String = BuildConfig.GEMINI_API_KEY.trim()

    /** الاسم قديم وبيتنادى عليه من الواجهة؛ معناه الآن: هل مفتاح الخدمة موجود في هذا البناء؟ */
    fun isFirebaseReady(): Boolean = apiKey().isNotEmpty()

    private fun quizSchema(): JSONObject = JSONObject()
        .put("type", "OBJECT")
        .put(
            "properties",
            JSONObject()
                .put(
                    "title",
                    JSONObject().put("type", "STRING").put("description", "Arabic title of the quiz"),
                )
                .put(
                    "questions",
                    JSONObject()
                        .put("type", "ARRAY")
                        .put("description", "4 multiple-choice questions")
                        .put(
                            "items",
                            JSONObject()
                                .put("type", "OBJECT")
                                .put(
                                    "properties",
                                    JSONObject()
                                        .put(
                                            "prompt",
                                            JSONObject().put("type", "STRING").put("description", "Clear Arabic question"),
                                        )
                                        .put(
                                            "options",
                                            JSONObject()
                                                .put("type", "ARRAY")
                                                .put("description", "4 concise Arabic answer options")
                                                .put("items", JSONObject().put("type", "STRING")),
                                        )
                                        .put(
                                            "correctIndex",
                                            JSONObject().put("type", "INTEGER").put("description", "0-based index of the right answer"),
                                        )
                                        .put(
                                            "explanation",
                                            JSONObject().put("type", "STRING").put("description", "Brief Arabic explanation"),
                                        ),
                                )
                                .put(
                                    "required",
                                    JSONArray().put("prompt").put("options").put("correctIndex").put("explanation"),
                                ),
                        ),
                )
                .put("required", JSONArray().put("title").put("questions")),
        )

    private fun encodeImage(bitmap: Bitmap): String {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, stream)
        return Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
    }

    private fun textOf(item: Content): String =
        item.parts.mapNotNull { part -> (part as? TextPart)?.text }.joinToString("\n").trim()

    private fun buildContents(prompt: String, history: List<Content>, attachedImage: Bitmap?): JSONArray {
        val contents = JSONArray()
        history.forEach { item ->
            val role = if (item.role == "model") "model" else "user"
            val text = textOf(item)
            if (text.isNotEmpty()) {
                contents.put(
                    JSONObject()
                        .put("role", role)
                        .put("parts", JSONArray().put(JSONObject().put("text", text))),
                )
            }
        }
        val parts = JSONArray()
        if (attachedImage != null) {
            parts.put(
                JSONObject().put(
                    "inlineData",
                    JSONObject()
                        .put("mimeType", "image/jpeg")
                        .put("data", encodeImage(attachedImage)),
                ),
            )
        }
        parts.put(JSONObject().put("text", prompt))
        contents.put(JSONObject().put("role", "user").put("parts", parts))
        return contents
    }

    private fun buildBody(
        prompt: String,
        history: List<Content>,
        attachedImage: Bitmap?,
        jsonMode: Boolean,
        thinking: String?
    ): JSONObject {
        val config = JSONObject().put("maxOutputTokens", if (jsonMode) 8192 else 4096)
        if (jsonMode) {
            config.put("responseMimeType", "application/json")
            config.put("responseSchema", quizSchema())
        }
        if (!thinking.isNullOrEmpty()) {
            config.put("thinkingConfig", JSONObject().put("thinkingLevel", thinking))
        }
        return JSONObject()
            .put(
                "systemInstruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt))),
            )
            .put("contents", buildContents(prompt, history, attachedImage))
            .put("generationConfig", config)
    }

    private fun textFromChunk(root: JSONObject?): String {
        if (root == null) return ""
        val candidates = root.optJSONArray("candidates") ?: return ""
        if (candidates.length() == 0) return ""
        val parts = candidates.optJSONObject(0)
            ?.optJSONObject("content")
            ?.optJSONArray("parts")
            ?: return ""
        val builder = StringBuilder()
        for (i in 0 until parts.length()) {
            val part = parts.optJSONObject(i) ?: continue
            if (part.optBoolean("thought", false)) continue
            val piece = part.optString("text")
            if (piece.isNotEmpty()) builder.append(piece)
        }
        return builder.toString()
    }

    private fun parseArrayResponse(raw: String): String {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("[")) return ""
        return runCatching {
            val array = JSONArray(trimmed)
            val builder = StringBuilder()
            for (i in 0 until array.length()) {
                builder.append(textFromChunk(array.optJSONObject(i)))
            }
            builder.toString()
        }.getOrDefault("")
    }

    private fun httpError(code: Int, body: String): Exception {
        val short = body.replace(Regex("\\s+"), " ").take(280)
        val message = when {
            code == 401 || code == 403 -> "مفتاح الخدمة مرفوض (403): $short"
            code == 429 -> "تم تجاوز حد الطلبات المؤقت (429 quota): $short"
            code == 400 -> "طلب غير صالح (400): $short"
            code in 500..599 -> "الخادم غير متاح مؤقتاً ($code): $short"
            else -> "فشل الطلب ($code): $short"
        }
        return IOException(message)
    }

    private fun openStream(url: String, key: String, body: JSONObject): Response =
        http.newCall(
            Request.Builder()
                .url(url)
                .addHeader("x-goog-api-key", key)
                .post(body.toString().toRequestBody(jsonMedia))
                .build(),
        ).execute()

    private suspend fun streamOnce(
        model: String,
        thinking: String,
        prompt: String,
        history: List<Content>,
        attachedImage: Bitmap?,
        jsonMode: Boolean,
        onChunk: (String) -> Unit
    ): String = withContext(Dispatchers.IO) {
        val key = apiKey()
        if (key.isEmpty()) {
            throw IllegalStateException(
                "لم يتم تسجيل مفتاح الخدمة في هذا البناء (GEMINI_API_KEY). أضفه ثم أعد بناء التطبيق.",
            )
        }
        val url = "$API_ROOT/$model:streamGenerateContent?alt=sse"
        var useThinking = thinking.isNotEmpty()
        var attempt = 0
        while (true) {
            attempt += 1
            val body = buildBody(
                prompt = prompt,
                history = history,
                attachedImage = attachedImage,
                jsonMode = jsonMode,
                thinking = if (useThinking) thinking else null
            )
            openStream(url, key, body).use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string().orEmpty()
                    val retryable = attempt == 1 && useThinking &&
                        response.code == 400 && errorBody.lowercase().contains("thinking")
                    if (retryable) {
                        Log.w(TAG, "Server rejected thinkingConfig; retrying without it")
                        useThinking = false
                    } else {
                        throw httpError(response.code, errorBody)
                    }
                } else {
                    val builder = StringBuilder()
                    val rawBody = StringBuilder()
                    var sawSse = false
                    val source = response.body?.source()
                    if (source != null) {
                        while (true) {
                            val line = source.readUtf8Line() ?: break
                            if (rawBody.length < 400_000) rawBody.append(line).append('\n')
                            if (!line.startsWith("data:")) continue
                            sawSse = true
                            val payload = line.removePrefix("data:").trim()
                            if (payload.isEmpty() || payload == "[DONE]") continue
                            val piece = textFromChunk(runCatching { JSONObject(payload) }.getOrNull())
                            if (piece.isNotEmpty()) {
                                builder.append(piece)
                                onChunk(builder.toString())
                            }
                        }
                    }
                    if (!sawSse) {
                        // بعض الشبكات تُرجع مصفوفة JSON بدل البث المباشر؛ نتعامل مع الحالتين.
                        val whole = parseArrayResponse(rawBody.toString())
                        if (whole.isNotEmpty()) {
                            builder.append(whole)
                            onChunk(builder.toString())
                        }
                    }
                    return@withContext builder.toString().trim()
                }
            }
        }
        throw IOException("فشل الطلب: لم يصل أي رد من الخادم")
    }

    suspend fun streamReply(
        prompt: String,
        history: List<Content>,
        attachedImage: Bitmap?,
        onStatus: (String) -> Unit,
        onPartial: (text: String, modelLabel: String) -> Unit
    ): AiStreamResult {
        val cleanHistory = sanitizeHistory(history)
        return runWithFailover(
            onSwitching = { onStatus("التبديل إلى محرك بديل...") }
        ) { model, label, thinking ->
            var streamed = ""
            val emit: (String) -> Unit = { text ->
                streamed = text
                onPartial(text, label)
            }
            val text = try {
                streamOnce(model, thinking, prompt, cleanHistory, attachedImage, jsonMode = false, onChunk = emit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val lower = e.message.orEmpty().lowercase()
                if (attachedImage == null && cleanHistory.isNotEmpty() && streamed.isEmpty() &&
                    ("role" in lower || "history" in lower || "alternat" in lower || "400" in lower)
                ) {
                    Log.w(TAG, "History rejected; retrying stateless turn", e)
                    streamOnce(model, thinking, prompt, emptyList(), null, jsonMode = false, onChunk = emit)
                } else {
                    throw e
                }
            }
            AiStreamResult(text = text, modelLabel = label)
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
            onSwitching = { onStatus("التبديل إلى محرك بديل...") }
        ) { model, label, thinking ->
            val text = streamOnce(
                model = model,
                thinking = thinking,
                prompt = quizPrompt,
                history = emptyList(),
                attachedImage = null,
                jsonMode = true,
                onChunk = {}
            )
            AiStreamResult(text = text, modelLabel = label)
        }
    }

    private suspend fun <T> runWithFailover(
        onSwitching: () -> Unit,
        block: suspend (model: String, label: String, thinking: String) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(PRIMARY_MODEL, "Flash-Lite", PRIMARY_THINKING) }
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
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(FALLBACK_MODEL, "Gemini 4", FALLBACK_THINKING) }
    }

    private fun isAppCheckOrAuthError(e: Exception): Boolean {
        val msg = e.message.orEmpty().lowercase()
        return "app check" in msg || "appcheck" in msg || "attestation" in msg ||
            AUTH_BLOCK_REGEX.containsMatchIn(msg)
    }

    private fun shouldFailover(e: Exception): Boolean {
        if (isAppCheckOrAuthError(e)) return false
        val msg = e.message.orEmpty().lowercase()
        if (TRANSIENT_STATUS_REGEX.containsMatchIn(msg)) return true
        if (TRANSIENT_PHRASES.any { it in msg }) return true
        return false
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
            "app check" in lower || "appcheck" in lower || "attestation" in lower ->
                "تعذّر التحقق من أمان الاتصال. تأكد من تحديث التطبيق ووجود اتصال إنترنت مستقر ثم حاول مجدداً."
            "401" in lower || "403" in lower ->
                "مفتاح الخدمة غير مقبول (403). تأكد من إضافته في إعدادات البناء وربطه بحزمة التطبيق، ثم أعد المحاولة."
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
