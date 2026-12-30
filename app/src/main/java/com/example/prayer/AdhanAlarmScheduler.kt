package com.example.prayer

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import java.util.Calendar

object AdhanAlarmScheduler {
    const val CHANNEL_ADHAN = "adhan_alerts_channel"
    const val CHANNEL_ADHKAR = "adhkar_reminder_channel"

    const val EXTRA_PRAYER_KEY = "extra_prayer_key"
    const val EXTRA_DHIKR_KIND = "extra_dhikr_kind" // "periodic", "morning", "evening", "sleep", "salawat"

    private const val REQ_NEXT_ADHAN = 4100
    private const val REQ_PERIODIC_ADHKAR = 4200
    private const val REQ_MORNING_ADHKAR = 4201
    private const val REQ_EVENING_ADHKAR = 4202
    private const val REQ_SLEEP_ADHKAR = 4203
    private const val REQ_SALAWAT_REMINDER = 4204

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return

        val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val alarmAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val adhanChannel = NotificationChannel(
            CHANNEL_ADHAN,
            "تنبيهات الأذان ومواقيت الصلاة",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "إشعارات وتنبيهات الأذان التلقائية عند دخول وقت كل صلاة"
            enableVibration(true)
            setSound(alarmUri, alarmAttrs)
        }

        val adhkarChannel = NotificationChannel(
            CHANNEL_ADHKAR,
            "الأذكار والتذكير التلقائي",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "إشعارات أذكار الصباح والمساء والنوم والصلاة على النبي ﷺ والتسبيح الدوري"
            enableVibration(true)
            setShowBadge(true)
        }

        nm.createNotificationChannel(adhanChannel)
        nm.createNotificationChannel(adhkarChannel)
    }

    fun ensureChannelsAndSchedule(context: Context) {
        ensureChannels(context)
        rescheduleAll(context)
    }

    fun rescheduleAll(context: Context) {
        val settings = PrayerPrefs.load(context)
        scheduleNextAdhan(context, settings)
        schedulePeriodicAdhkar(context, settings)
        scheduleSalawatReminder(context, settings)
        scheduleDailyAdhkar(context, settings.morningAdhkarEnabled, REQ_MORNING_ADHKAR, 7, 0, "morning")
        scheduleDailyAdhkar(context, settings.eveningAdhkarEnabled, REQ_EVENING_ADHKAR, 17, 0, "evening")
        scheduleDailyAdhkar(context, settings.sleepAdhkarEnabled, REQ_SLEEP_ADHKAR, 22, 0, "sleep")
    }

    fun scheduleNextAdhan(context: Context, settings: PrayerSettings = PrayerPrefs.load(context)) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val anyEnabled = PrayerType.entries.any { it.isObligatory && settings.isPrayerEnabled(it) }
        val existingPi = buildAdhanPendingIntent(context, PrayerType.FAJR.key, PendingIntent.FLAG_NO_CREATE)
        if (!anyEnabled) {
            if (existingPi != null) alarmManager.cancel(existingPi)
            return
        }

        val now = System.currentTimeMillis()
        val candidate = findNextEnabledPrayer(now, settings) ?: return
        val pi = buildAdhanPendingIntent(context, candidate.type.key, PendingIntent.FLAG_UPDATE_CURRENT)
            ?: return
        scheduleAdhanAlarmClock(context, alarmManager, candidate.type, candidate.triggerMillis, pi)
    }

    private fun findNextEnabledPrayer(nowMillis: Long, settings: PrayerSettings): NextPrayerInfo? {
        for (dayOffset in 0..1) {
            val cal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_MONTH, dayOffset)
            }
            val times = PrayerTimesCalculator.calculate(
                latitude = settings.effectiveLat,
                longitude = settings.effectiveLng,
                method = settings.method,
                dayCalendar = cal
            )
            for (type in PrayerType.entries.filter { it.isObligatory }) {
                if (!settings.isPrayerEnabled(type)) continue
                val t = times.timeFor(type)
                if (t > nowMillis + 2_000L) {
                    return NextPrayerInfo(type, t, t - nowMillis)
                }
            }
        }
        return null
    }

    fun schedulePeriodicAdhkar(context: Context, settings: PrayerSettings = PrayerPrefs.load(context)) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val pi = buildAdhkarPendingIntent(context, REQ_PERIODIC_ADHKAR, "periodic", PendingIntent.FLAG_UPDATE_CURRENT)
            ?: return
        alarmManager.cancel(pi)
        if (!settings.autoAdhkarEnabled) return

        val triggerAt = System.currentTimeMillis() + settings.adhkarIntervalMinutes * 60_000L
        scheduleAlarmSafely(alarmManager, triggerAt, pi)
    }

    fun scheduleSalawatReminder(context: Context, settings: PrayerSettings = PrayerPrefs.load(context)) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val pi = buildAdhkarPendingIntent(context, REQ_SALAWAT_REMINDER, "salawat", PendingIntent.FLAG_UPDATE_CURRENT)
            ?: return
        alarmManager.cancel(pi)
        if (!settings.salawatReminderEnabled) return

        val triggerAt = System.currentTimeMillis() + 180 * 60_000L // Every 3 hours
        scheduleAlarmSafely(alarmManager, triggerAt, pi)
    }

    private fun scheduleDailyAdhkar(
        context: Context,
        enabled: Boolean,
        requestCode: Int,
        hourOfDay: Int,
        minute: Int,
        kind: String
    ) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val pi = buildAdhkarPendingIntent(context, requestCode, kind, PendingIntent.FLAG_UPDATE_CURRENT)
            ?: return
        alarmManager.cancel(pi)
        if (!enabled) return

        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hourOfDay)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now + 5_000L) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }
        scheduleAlarmSafely(alarmManager, cal.timeInMillis, pi)
    }

    fun canUseFullScreenIntent(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            context.getSystemService(NotificationManager::class.java)?.canUseFullScreenIntent() ?: true
        } else {
            true
        }

    fun canScheduleExactAlarms(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(AlarmManager::class.java)?.canScheduleExactAlarms() ?: true
        } else {
            true
        }

    fun openFullScreenIntentSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            runCatching {
                val intent = Intent(
                    android.provider.Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                    android.net.Uri.parse("package:${context.packageName}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            }.onFailure {
                openAppDetailsSettings(context)
            }
        }
    }

    fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching {
                val intent = Intent(
                    android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    android.net.Uri.parse("package:${context.packageName}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            }.onFailure {
                openAppDetailsSettings(context)
            }
        }
    }

    fun openAppDetailsSettings(context: Context) {
        runCatching {
            val intent = Intent(
                android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                android.net.Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    private fun scheduleAlarmSafely(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
        runCatching {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        }.onFailure {
            runCatching {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        }
    }

    private fun scheduleAdhanAlarmClock(
        context: Context,
        alarmManager: AlarmManager,
        prayer: PrayerType,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        if (canScheduleExactAlarms(context)) {
            val showIntent = PendingIntent.getActivity(
                context,
                REQ_NEXT_ADHAN + 50,
                AdhanFullScreenActivity.createIntent(
                    context = context,
                    prayer = prayer,
                    voiceId = PrayerPrefs.load(context).voiceFor(prayer).id
                ),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            runCatching {
                val info = AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent)
                alarmManager.setAlarmClock(info, pendingIntent)
            }.onFailure {
                scheduleAlarmSafely(alarmManager, triggerAtMillis, pendingIntent)
            }
        } else {
            scheduleAlarmSafely(alarmManager, triggerAtMillis, pendingIntent)
        }
    }

    private fun buildAdhanPendingIntent(
        context: Context,
        prayerKey: String,
        flags: Int
    ): PendingIntent? {
        val intent = Intent(context, AdhanAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_KEY, prayerKey)
        }
        return PendingIntent.getBroadcast(
            context,
            REQ_NEXT_ADHAN,
            intent,
            flags or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildAdhkarPendingIntent(
        context: Context,
        requestCode: Int,
        kind: String,
        flags: Int
    ): PendingIntent? {
        val intent = Intent(context, AdhkarReminderReceiver::class.java).apply {
            putExtra(EXTRA_DHIKR_KIND, kind)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            flags or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
