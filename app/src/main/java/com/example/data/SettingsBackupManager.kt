package com.example.data

import android.content.Context
import com.example.BuildConfig
import com.example.prayer.AdhanAlarmScheduler
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class BackupSyncPhase {
    IDLE,
    SYNCING,
    SYNCED,
    RESTORED,
    ERROR
}

data class BackupSyncStatus(
    val phase: BackupSyncPhase = BackupSyncPhase.IDLE,
    val lastSyncMillis: Long = 0L,
    val messageAr: String = "محفوظة محلياً وسحابياً تلقائياً"
) {
    val formattedLastSync: String
        get() = if (lastSyncMillis <= 0L) {
            "تُحفظ تلقائياً عند التعديل"
        } else {
            val fmt = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.forLanguageTag("ar"))
            "آخر حفظ: ${fmt.format(Date(lastSyncMillis))}"
        }
}

/**
 * Preserves ALL user preferences, prayer/notification settings, Mushaf bookmarks & font choices,
 * Adhkar streaks/favorites/tasbih counts, Khatm progress, and Islamic Library favorites across
 * app updates, reinstalls, and device switches using both Android Auto Backup and Firestore.
 */
object SettingsBackupManager {

    private const val META_PREFS = "noor_settings_sync_meta"
    private const val K_LOCAL_UPDATED_AT = "local_updated_at"
    private const val K_LAST_SYNCED_AT = "last_synced_at"
    private const val K_SCHEMA_VERSION = 1

    /** Every user-facing SharedPreferences store in Noor Al-Quran. */
    val backedUpPrefNames: List<String> = listOf(
        "noor_prayer_adhan_prefs",
        "noor_adhkar_progress_prefs",
        "noor_quran_prefs",
        "noor_madani_mushaf_prefs",
        "noor_khatm_prefs",
        "noor_daily_ibadah",
        "noor_islamic_favs",
        "noor_sacred_checklist",
        "noor_missed_worship_prefs"
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var debounceJob: Job? = null

    @Volatile
    private var boundDb: FirebaseFirestore? = null

    @Volatile
    private var boundUid: String? = null

    private val _status = MutableStateFlow(BackupSyncStatus())
    val status: StateFlow<BackupSyncStatus> = _status.asStateFlow()

    fun bind(context: Context, db: FirebaseFirestore, uid: String) {
        boundDb = db
        boundUid = uid
        val meta = context.getSharedPreferences(META_PREFS, Context.MODE_PRIVATE)
        val last = meta.getLong(K_LAST_SYNCED_AT, 0L)
        if (last > 0L) {
            _status.value = BackupSyncStatus(
                phase = BackupSyncPhase.SYNCED,
                lastSyncMillis = last,
                messageAr = "إعداداتك محفوظة ومتزامنة تلقائياً"
            )
        }
    }

    /** Marks local settings changed and schedules a debounced cloud backup write. */
    fun scheduleAutoBackup(context: Context) {
        val appCtx = context.applicationContext
        val now = System.currentTimeMillis()
        appCtx.getSharedPreferences(META_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putLong(K_LOCAL_UPDATED_AT, now)
            .apply()

        val db = boundDb ?: return
        val uid = boundUid ?: return
        debounceJob?.cancel()
        debounceJob = scope.launch {
            delay(1800L)
            uploadBackupInternal(appCtx, db, uid, silent = true)
        }
    }

    /**
     * Decides whether a cloud snapshot should overwrite local preferences:
     * - Always restore when local has no recorded data (`localCount == 0`) and cloud has data.
     * - Otherwise restore only when `cloudClientUpdatedAt > localClientUpdatedAt`.
     */
    fun shouldRestoreFromCloud(
        localHasData: Boolean,
        localUpdatedAt: Long,
        cloudHasData: Boolean,
        cloudUpdatedAt: Long
    ): Boolean {
        if (!cloudHasData) return false
        if (!localHasData) return true
        return cloudUpdatedAt > localUpdatedAt
    }

    /** Serializes all backed-up SharedPreferences files into a typed JSON string. */
    fun serializeAll(context: Context): String {
        val root = JSONObject()
        root.put("v", K_SCHEMA_VERSION)
        val stores = JSONObject()
        for (name in backedUpPrefNames) {
            val sp = context.getSharedPreferences(name, Context.MODE_PRIVATE)
            val all = sp.all
            if (all.isEmpty()) continue
            val entries = JSONObject()
            for ((key, value) in all) {
                val entry = encodeTypedValue(value) ?: continue
                entries.put(key, entry)
            }
            if (entries.length() > 0) {
                stores.put(name, entries)
            }
        }
        root.put("stores", stores)
        return root.toString()
    }

    /**
     * Restores all backed-up SharedPreferences files from a typed JSON string.
     * Returns the number of preference files restored.
     */
    fun applySerialized(context: Context, payloadJson: String): Int {
        val root = JSONObject(payloadJson)
        val stores = root.optJSONObject("stores") ?: return 0
        var restoredStores = 0
        val keys = stores.keys()
        while (keys.hasNext()) {
            val storeName = keys.next()
            if (storeName !in backedUpPrefNames) continue
            val entries = stores.optJSONObject(storeName) ?: continue
            val ed = context.getSharedPreferences(storeName, Context.MODE_PRIVATE).edit()
            val entryKeys = entries.keys()
            var wroteAny = false
            while (entryKeys.hasNext()) {
                val k = entryKeys.next()
                val obj = entries.optJSONObject(k) ?: continue
                if (decodeAndPut(ed, k, obj)) wroteAny = true
            }
            if (wroteAny) {
                ed.commit()
                restoredStores++
            }
        }
        return restoredStores
    }

    private fun hasAnyLocalSettings(context: Context): Boolean =
        backedUpPrefNames.any { name ->
            context.getSharedPreferences(name, Context.MODE_PRIVATE).all.isNotEmpty()
        }

    /**
     * Called on app startup after sign-in:
     * - If cloud has newer settings (or local was wiped after reinstall/update), restores them & reschedules alarms.
     * - If local has newer/existing settings and cloud is missing or older, uploads local settings so future updates are protected.
     */
    suspend fun syncOnLaunch(context: Context, db: FirebaseFirestore, uid: String): Boolean {
        val appCtx = context.applicationContext
        bind(appCtx, db, uid)
        _status.value = _status.value.copy(
            phase = BackupSyncPhase.SYNCING,
            messageAr = "جاري التحقق من نسخة الإعدادات السحابية..."
        )
        return runCatching {
            val docRef = db.collection("users").document(uid)
                .collection("preferences").document("app_backup")
            val snap = docRef.get().await()
            val meta = appCtx.getSharedPreferences(META_PREFS, Context.MODE_PRIVATE)
            val localUpdatedAt = meta.getLong(K_LOCAL_UPDATED_AT, 0L)
            val localHasData = hasAnyLocalSettings(appCtx)

            val cloudPayload = snap.getString("payloadJson").orEmpty()
            val cloudUpdatedAt = snap.getLong("clientUpdatedAt") ?: 0L
            val cloudHasData = snap.exists() && cloudPayload.isNotBlank()

            if (shouldRestoreFromCloud(localHasData, localUpdatedAt, cloudHasData, cloudUpdatedAt)) {
                val restoredCount = applySerialized(appCtx, cloudPayload)
                if (restoredCount > 0) {
                    val mark = maxOf(cloudUpdatedAt, 1L)
                    meta.edit()
                        .putLong(K_LOCAL_UPDATED_AT, mark)
                        .putLong(K_LAST_SYNCED_AT, System.currentTimeMillis())
                        .apply()
                    AdhanAlarmScheduler.rescheduleAll(appCtx)
                    _status.value = BackupSyncStatus(
                        phase = BackupSyncPhase.RESTORED,
                        lastSyncMillis = System.currentTimeMillis(),
                        messageAr = "تمت استعادة إعداداتك المحفوظة تلقائياً بعد التحديث"
                    )
                    return@runCatching true
                }
            }

            if (localHasData && (!cloudHasData || localUpdatedAt > cloudUpdatedAt)) {
                uploadBackupInternal(appCtx, db, uid, silent = false)
            } else {
                val syncedTs = maxOf(meta.getLong(K_LAST_SYNCED_AT, 0L), cloudUpdatedAt)
                _status.value = BackupSyncStatus(
                    phase = BackupSyncPhase.SYNCED,
                    lastSyncMillis = syncedTs,
                    messageAr = "جميع إعداداتك وأذكارك محفوظة تلقائياً"
                )
            }
            false
        }.getOrElse {
            _status.value = _status.value.copy(
                phase = BackupSyncPhase.ERROR,
                messageAr = "إعداداتك محفوظة محلياً على جهازك بأمان"
            )
            false
        }
    }

    suspend fun backupNow(context: Context): Result<Unit> {
        val db = boundDb ?: return Result.failure(IllegalStateException("يرجى تسجيل الدخول أولاً"))
        val uid = boundUid ?: return Result.failure(IllegalStateException("يرجى تسجيل الدخول أولاً"))
        return uploadBackupInternal(context.applicationContext, db, uid, silent = false)
    }

    suspend fun restoreNow(context: Context): Result<Int> {
        val appCtx = context.applicationContext
        val db = boundDb ?: return Result.failure(IllegalStateException("يرجى تسجيل الدخول أولاً"))
        val uid = boundUid ?: return Result.failure(IllegalStateException("يرجى تسجيل الدخول أولاً"))
        _status.value = _status.value.copy(
            phase = BackupSyncPhase.SYNCING,
            messageAr = "جاري استعادة الإعدادات من السحابة..."
        )
        return runCatching {
            val snap = db.collection("users").document(uid)
                .collection("preferences").document("app_backup")
                .get()
                .await()
            val payload = snap.getString("payloadJson").orEmpty()
            if (!snap.exists() || payload.isBlank()) {
                throw IllegalStateException("لا توجد نسخة محفوظة في السحابة بعد.")
            }
            val count = applySerialized(appCtx, payload)
            val now = System.currentTimeMillis()
            val cloudUpdatedAt = snap.getLong("clientUpdatedAt") ?: now
            appCtx.getSharedPreferences(META_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putLong(K_LOCAL_UPDATED_AT, maxOf(cloudUpdatedAt, 1L))
                .putLong(K_LAST_SYNCED_AT, now)
                .apply()
            AdhanAlarmScheduler.rescheduleAll(appCtx)
            _status.value = BackupSyncStatus(
                phase = BackupSyncPhase.RESTORED,
                lastSyncMillis = now,
                messageAr = "تمت استعادة جميع إعداداتك وتنبيهاتك بنجاح"
            )
            count
        }.onFailure { err ->
            _status.value = _status.value.copy(
                phase = BackupSyncPhase.ERROR,
                messageAr = err.message ?: "تعذّر الاتصال بالسحابة حالياً"
            )
        }
    }

    private suspend fun uploadBackupInternal(
        appCtx: Context,
        db: FirebaseFirestore,
        uid: String,
        silent: Boolean
    ): Result<Unit> {
        if (!silent) {
            _status.value = _status.value.copy(
                phase = BackupSyncPhase.SYNCING,
                messageAr = "جاري حفظ جميع الإعدادات سحابياً..."
            )
        }
        return runCatching {
            val payload = serializeAll(appCtx)
            if (payload.length > 98_000) {
                throw IllegalStateException("حجم الإعدادات أكبر من الحد المسموح للحفظ السحابي.")
            }
            val meta = appCtx.getSharedPreferences(META_PREFS, Context.MODE_PRIVATE)
            val now = System.currentTimeMillis()
            val clientUpdatedAt = maxOf(meta.getLong(K_LOCAL_UPDATED_AT, now), now)
            val data = hashMapOf<String, Any>(
                "userId" to uid,
                "payloadJson" to payload,
                "clientUpdatedAt" to clientUpdatedAt,
                "appVersionName" to BuildConfig.VERSION_NAME.take(40),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid)
                .collection("preferences").document("app_backup")
                .set(data)
                .await()
            meta.edit()
                .putLong(K_LOCAL_UPDATED_AT, clientUpdatedAt)
                .putLong(K_LAST_SYNCED_AT, now)
                .apply()
            _status.value = BackupSyncStatus(
                phase = BackupSyncPhase.SYNCED,
                lastSyncMillis = now,
                messageAr = "تم حفظ جميع الإعدادات تلقائياً • ستبقى كما هي بعد أي تحديث"
            )
        }.onFailure {
            if (!silent) {
                _status.value = _status.value.copy(
                    phase = BackupSyncPhase.ERROR,
                    messageAr = "تعذّر الحفظ السحابي حالياً، لكن إعداداتك محفوظة محلياً بأمان"
                )
            }
        }
    }

    internal fun encodeTypedValue(value: Any?): JSONObject? {
        if (value == null) return null
        val obj = JSONObject()
        when (value) {
            is Boolean -> {
                obj.put("t", "b")
                obj.put("v", value)
            }
            is Int -> {
                obj.put("t", "i")
                obj.put("v", value)
            }
            is Long -> {
                obj.put("t", "l")
                obj.put("v", value)
            }
            is Float -> {
                if (value.isNaN() || value.isInfinite()) return null
                obj.put("t", "f")
                obj.put("v", value.toDouble())
            }
            is String -> {
                obj.put("t", "s")
                obj.put("v", value)
            }
            is Set<*> -> {
                val arr = JSONArray()
                value.filterIsInstance<String>().sorted().forEach { arr.put(it) }
                obj.put("t", "ss")
                obj.put("v", arr)
            }
            else -> return null
        }
        return obj
    }

    private fun decodeAndPut(
        editor: android.content.SharedPreferences.Editor,
        key: String,
        obj: JSONObject
    ): Boolean {
        return when (obj.optString("t")) {
            "b" -> {
                editor.putBoolean(key, obj.optBoolean("v"))
                true
            }
            "i" -> {
                editor.putInt(key, obj.optInt("v"))
                true
            }
            "l" -> {
                editor.putLong(key, obj.optLong("v"))
                true
            }
            "f" -> {
                editor.putFloat(key, obj.optDouble("v", 0.0).toFloat())
                true
            }
            "s" -> {
                editor.putString(key, obj.optString("v"))
                true
            }
            "ss" -> {
                val arr = obj.optJSONArray("v") ?: JSONArray()
                val set = mutableSetOf<String>()
                for (i in 0 until arr.length()) {
                    set.add(arr.optString(i))
                }
                editor.putStringSet(key, set)
                true
            }
            else -> false
        }
    }
}
