package com.example.prayer

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AdhkarData
import java.util.Calendar
import java.util.Locale

class AdhanAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val pm = context.getSystemService(android.os.PowerManager::class.java)
        val wakeLock = runCatching {
            @Suppress("DEPRECATION")
            pm?.newWakeLock(
                android.os.PowerManager.PARTIAL_WAKE_LOCK or
                    android.os.PowerManager.ACQUIRE_CAUSES_WAKEUP or
                    android.os.PowerManager.ON_AFTER_RELEASE,
                "noor_alquran:adhan_wakeup"
            )?.apply {
                setReferenceCounted(false)
                acquire(15_000L)
            }
        }.getOrNull()

        try {
            AdhanAlarmScheduler.ensureChannels(context)
            val prayerKey = intent.getStringExtra(AdhanAlarmScheduler.EXTRA_PRAYER_KEY)
            val isTestAlarm = intent.getBooleanExtra(AdhanAlarmScheduler.EXTRA_IS_TEST_ALARM, false)
            val prayer = PrayerType.entries.firstOrNull { it.key == prayerKey } ?: PrayerType.FAJR
            val settings = PrayerPrefs.load(context)
            val voice = settings.voiceFor(prayer)

            val startedService = runCatching {
                ContextCompat.startForegroundService(
                    context,
                    AdhanPlaybackService.createStartIntent(
                        context = context,
                        prayer = prayer,
                        voiceId = voice.id,
                        playAudio = settings.speakAdhanVoice,
                        launchFullScreen = true
                    )
                )
                true
            }.getOrDefault(false)

            if (!startedService) {
                AdhanNotifier.postAdhanNotification(
                    context = context,
                    prayer = prayer,
                    playRealAdhan = settings.speakAdhanVoice,
                    settings = settings,
                    tryDirectFullScreenLaunch = true
                )
            }

            if (!isTestAlarm) {
                AdhanAlarmScheduler.scheduleNextAdhan(context, settings)
                AdhanAlarmScheduler.scheduleNextPreAdhan(context, settings)
            }
        } finally {
            runCatching { if (wakeLock?.isHeld == true) wakeLock.release() }
            runCatching { pendingResult.finish() }
        }
    }
}

class AdhanStopReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val notifId = intent.getIntExtra("extra_cancel_notif_id", -1)
        AdhanPlaybackService.stop(context)
        AdhanAudioManager.stopLocalOnly()
        PostAdhanDuaManager.stop(notifyFinished = false)
        AdhkarAudioManager.stop()
        val nm = context.getSystemService(NotificationManager::class.java)
        if (notifId > 0) {
            nm?.cancel(notifId)
        } else {
            nm?.cancel(AdhanNotifier.NOTIF_ADHAN_ID)
            nm?.cancel(AdhanNotifier.NOTIF_ADHKAR_ID)
        }
    }
}

class AdhkarReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AdhanAlarmScheduler.ensureChannels(context)
        val kind = intent.getStringExtra(AdhanAlarmScheduler.EXTRA_DHIKR_KIND) ?: "periodic"
        val settings = PrayerPrefs.load(context)
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        when (kind) {
            "pre_adhan" -> {
                val pKey = intent.getStringExtra(AdhanAlarmScheduler.EXTRA_PRAYER_KEY)
                val prayer = PrayerType.entries.firstOrNull { it.key == pKey } ?: PrayerType.DHUHR
                AdhanNotifier.postPreAdhanNotification(context, prayer, settings.preAdhanMinutes)
            }

            "friday_kahf" -> {
                AdhanNotifier.postFridayKahfNotification(context)
            }

            "morning" -> AdhanNotifier.postAdhkarNotification(
                context = context,
                title = "أذكار الصباح",
                body = "حان وقت أذكار الصباح — حصّن يومك بآية الكرسي والمعوذات وسيد الاستغفار.",
                speakVoice = settings.speakAdhkarVoice,
                kind = "morning",
                targetCategory = "أذكار الصباح"
            )

            "evening" -> AdhanNotifier.postAdhkarNotification(
                context = context,
                title = "أذكار المساء",
                body = "حان وقت أذكار المساء — طمئن قلبك بذكر الله قبل غروب الشمس.",
                speakVoice = settings.speakAdhkarVoice,
                kind = "evening",
                targetCategory = "أذكار المساء"
            )

            "sleep" -> AdhanNotifier.postAdhkarNotification(
                context = context,
                title = "أذكار النوم",
                body = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي وَبِكَ أَرْفَعُهُ — اختم يومك بآية الكرسي وآخر آيتين من البقرة.",
                speakVoice = settings.speakAdhkarVoice,
                kind = "sleep",
                targetCategory = "أذكار النوم"
            )

            "salawat" -> {
                if (!settings.isHourQuiet(currentHour)) {
                    AdhanNotifier.postAdhkarNotification(
                        context = context,
                        title = "صلِّ على الحبيب ﷺ",
                        body = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى نَبِيِّنَا مُحَمَّدٍ — من صلى عليّ واحدة صلى الله عليه عشراً.",
                        speakVoice = settings.speakAdhkarVoice,
                        kind = "salawat",
                        targetCategory = "أذكار الجمعة والكهف"
                    )
                }
            }

            else -> {
                if (!settings.isHourQuiet(currentHour)) {
                    val pool = AdhkarData.all
                    val idx = PrayerPrefs.nextDhikrIndex(context, pool.size)
                    val item = pool[idx]
                    AdhanNotifier.postAdhkarNotification(
                        context = context,
                        title = "تذكير بذكر الله • ${item.category}",
                        body = item.text,
                        speakVoice = settings.speakAdhkarVoice,
                        kind = "periodic",
                        targetCategory = item.category
                    )
                }
            }
        }

        // Only reschedule the exact kind that just fired so other alarms never drift!
        AdhanAlarmScheduler.rescheduleSingleKind(context, kind)
    }
}

class BootRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == "android.intent.action.QUICKBOOT_POWERON" ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"
        ) {
            runCatching { AdhanAlarmScheduler.ensureChannelsAndSchedule(context) }
        }
    }
}

object AdhanNotifier {
    const val NOTIF_ADHAN_ID = 5100
    const val NOTIF_PRE_ADHAN_ID = 5150
    const val NOTIF_ADHKAR_ID = 5200
    const val NOTIF_FRIDAY_ID = 5300

    private var activeTts: TextToSpeech? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    fun hasNotificationPermission(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

    fun postAdhanNotification(
        context: Context,
        prayer: PrayerType,
        playRealAdhan: Boolean,
        settings: PrayerSettings = PrayerPrefs.load(context),
        tryDirectFullScreenLaunch: Boolean = false
    ) {
        AdhanAlarmScheduler.ensureChannels(context)
        val voice = settings.voiceFor(prayer)

        val fullScreenIntent = AdhanFullScreenActivity.createIntent(context, prayer, voice.id)
        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            510,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getBroadcast(
            context,
            99,
            Intent(context, AdhanStopReceiver::class.java).apply {
                putExtra("extra_cancel_notif_id", NOTIF_ADHAN_ID)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "حان الآن موعد أذان ${prayer.labelAr}"
        val body = "بصوت: ${voice.nameAr} • ${voice.mosqueOrCountryAr}"
        val channelId = if (playRealAdhan) {
            AdhanAlarmScheduler.CHANNEL_ADHAN_LIVE
        } else {
            AdhanAlarmScheduler.CHANNEL_ADHAN_FALLBACK
        }

        if (hasNotificationPermission(context)) {
            val notif = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_notif_crescent)
                .setColor(0xFFDDB762.toInt())
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText("$body\nالله أكبر، الله أكبر • حيّ على الصلاة، حيّ على الفلاح."))
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setAutoCancel(true)
                .setOngoing(playRealAdhan)
                .setFullScreenIntent(fullScreenPendingIntent, true)
                .setDeleteIntent(stopIntent)
                .addAction(android.R.drawable.ic_media_pause, "إيقاف الأذان", stopIntent)
                .setContentIntent(fullScreenPendingIntent)
                .build()

            context.getSystemService(NotificationManager::class.java)?.notify(NOTIF_ADHAN_ID, notif)
        }

        if (tryDirectFullScreenLaunch) {
            runCatching { context.startActivity(fullScreenIntent) }
        }

        if (playRealAdhan) {
            AdhanAudioManager.playVoice(
                context = context.applicationContext,
                voice = voice,
                asAlarm = true,
                onFinished = {
                    if (PrayerPrefs.load(context.applicationContext).playPostAdhanDua) {
                        PostAdhanDuaManager.playDua(
                            context = context.applicationContext,
                            asAlarm = true
                        )
                    }
                },
                onError = {
                    runCatching {
                        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                        RingtoneManager.getRingtone(context.applicationContext, uri)?.play()
                    }
                }
            )
        }
    }

    fun postPreAdhanNotification(context: Context, prayer: PrayerType, minutesBefore: Int) {
        AdhanAlarmScheduler.ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val openIntent = PendingIntent.getActivity(
            context,
            515,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(AdhanAlarmScheduler.EXTRA_OPEN_TAB, 8)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, AdhanAlarmScheduler.CHANNEL_PRE_ADHAN)
            .setSmallIcon(R.drawable.ic_notif_crescent)
            .setColor(0xFFDDB762.toInt())
            .setContentTitle("اقتربت صلاة ${prayer.labelAr}")
            .setContentText("تبقّى $minutesBefore دقائق على الأذان — استعد للوضوء والصلاة.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .build()

        context.getSystemService(NotificationManager::class.java)?.notify(NOTIF_PRE_ADHAN_ID, notif)
    }

    fun postFridayKahfNotification(context: Context) {
        AdhanAlarmScheduler.ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val openKahf = PendingIntent.getActivity(
            context,
            530,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(AdhanAlarmScheduler.EXTRA_OPEN_TAB, 6)
                putExtra(AdhanAlarmScheduler.EXTRA_SURAH_NUMBER, 18) // Surah Al-Kahf
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, AdhanAlarmScheduler.CHANNEL_FRIDAY)
            .setSmallIcon(R.drawable.ic_notif_crescent)
            .setColor(0xFFDDB762.toInt())
            .setContentTitle("جمعة مباركة • نور سورة الكهف")
            .setContentText("لا تنسَ قراءة سورة الكهف والإكثار من الصلاة على النبي ﷺ اليوم.")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "من قرأ سورة الكهف في يوم الجمعة أضاء له من النور ما بين الجمعتين.\nاضغط لفتح سورة الكهف مباشرة داخل المصحف."
                )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .addAction(0, "فتح سورة الكهف", openKahf)
            .setContentIntent(openKahf)
            .build()

        context.getSystemService(NotificationManager::class.java)?.notify(NOTIF_FRIDAY_ID, notif)
    }

    fun postAdhkarNotification(
        context: Context,
        title: String,
        body: String,
        speakVoice: Boolean,
        kind: String = "periodic",
        targetCategory: String? = null
    ) {
        AdhanAlarmScheduler.ensureChannels(context)
        val notifId = when (kind) {
            "morning" -> NOTIF_ADHKAR_ID + 1
            "evening" -> NOTIF_ADHKAR_ID + 2
            "sleep" -> NOTIF_ADHKAR_ID + 3
            "salawat" -> NOTIF_ADHKAR_ID + 4
            else -> NOTIF_ADHKAR_ID
        }

        val openIntent = PendingIntent.getActivity(
            context,
            notifId,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(AdhanAlarmScheduler.EXTRA_OPEN_TAB, 7)
                if (!targetCategory.isNullOrBlank()) {
                    putExtra(AdhanAlarmScheduler.EXTRA_ADHKAR_CATEGORY, targetCategory)
                }
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getBroadcast(
            context,
            notifId + 50,
            Intent(context, AdhanStopReceiver::class.java).apply {
                putExtra("extra_cancel_notif_id", notifId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (hasNotificationPermission(context)) {
            val builder = NotificationCompat.Builder(context, AdhanAlarmScheduler.CHANNEL_ADHKAR)
                .setSmallIcon(R.drawable.ic_notif_crescent)
                .setColor(0xFFDDB762.toInt())
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setSilent(speakVoice && (kind == "morning" || kind == "evening"))
                .setAutoCancel(true)
                .setDeleteIntent(stopIntent)
                .addAction(0, "قراءة الآن", openIntent)
                .setContentIntent(openIntent)

            if (speakVoice) {
                builder.addAction(android.R.drawable.ic_media_pause, "إيقاف الصوت", stopIntent)
            }

            context.getSystemService(NotificationManager::class.java)?.notify(notifId, builder.build())
        }

        if (speakVoice) {
            if (kind == "morning" || kind == "evening") {
                val track = AdhkarAudioCatalog.primaryTrackForCategory(
                    if (kind == "morning") "أذكار الصباح" else "أذكار المساء"
                )
                AdhkarAudioManager.playTrack(
                    context = context.applicationContext,
                    track = track,
                    onError = { speakArabicOnce(context.applicationContext, body) }
                )
            } else {
                speakArabicOnce(context.applicationContext, body)
            }
        }
    }

    fun speakArabicOnce(context: Context, text: String) {
        mainHandler.post {
            runCatching {
                activeTts?.stop()
                activeTts?.shutdown()
                activeTts = null
                var ttsRef: TextToSpeech? = null
                ttsRef = TextToSpeech(context.applicationContext) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        val tts = ttsRef ?: return@TextToSpeech
                        val locale = Locale.forLanguageTag("ar")
                        tts.language = locale
                        tts.setSpeechRate(0.9f)
                        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "noor_alert_${System.currentTimeMillis()}")
                        mainHandler.postDelayed({
                            runCatching {
                                if (activeTts === tts) {
                                    tts.stop()
                                    tts.shutdown()
                                    activeTts = null
                                }
                            }
                        }, 18_000L)
                    }
                }
                activeTts = ttsRef
            }
        }
    }

    fun openFullScreenAdhan(context: Context, prayer: PrayerType) {
        val settings = PrayerPrefs.load(context)
        val voice = settings.voiceFor(prayer)
        runCatching {
            context.startActivity(AdhanFullScreenActivity.createIntent(context, prayer, voice.id))
        }
    }

    fun triggerTestAdhan(context: Context, nextPrayer: PrayerType) {
        val settings = PrayerPrefs.load(context)
        val voice = settings.voiceFor(nextPrayer)
        val startedService = runCatching {
            ContextCompat.startForegroundService(
                context,
                AdhanPlaybackService.createStartIntent(
                    context = context,
                    prayer = nextPrayer,
                    voiceId = voice.id,
                    playAudio = true,
                    launchFullScreen = true
                )
            )
            true
        }.getOrDefault(false)
        if (!startedService) {
            postAdhanNotification(context, nextPrayer, playRealAdhan = false, settings = settings)
            AdhanAudioManager.playVoice(
                context = context.applicationContext,
                voice = voice,
                asAlarm = true
            )
            openFullScreenAdhan(context, nextPrayer)
        }
    }

    fun triggerTestDhikr(context: Context) {
        val pool = AdhkarData.all
        val item = pool[PrayerPrefs.nextDhikrIndex(context, pool.size)]
        val settings = PrayerPrefs.load(context)
        postAdhkarNotification(
            context = context,
            title = "تذكير بذكر الله • ${item.category}",
            body = item.text,
            speakVoice = settings.speakAdhkarVoice,
            kind = "periodic",
            targetCategory = item.category
        )
    }
}
