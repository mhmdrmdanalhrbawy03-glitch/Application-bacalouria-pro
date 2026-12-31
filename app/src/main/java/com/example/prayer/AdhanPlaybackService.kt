package com.example.prayer

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.R

/**
 * Dedicated mediaPlayback Foreground Service that keeps the process alive, holds a timed
 * WakeLock, shows the full-screen lock-screen Adhan notification, and plays the real Sheikh
 * Adhan MP3 via Media3 ExoPlayer even when the app is closed or the screen is off.
 */
class AdhanPlaybackService : Service() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var wakeLock: PowerManager.WakeLock? = null
    private val autoStopRunnable = Runnable { stopAdhanAndSelf() }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ACTION_START_ADHAN
        if (action == ACTION_STOP_ADHAN) {
            stopAdhanAndSelf()
            return START_NOT_STICKY
        }

        AdhanAlarmScheduler.ensureChannels(this)

        val settings = PrayerPrefs.load(this)
        val prayerKey = intent?.getStringExtra(EXTRA_PRAYER_KEY)
        val prayer = PrayerType.entries.firstOrNull { it.key == prayerKey } ?: PrayerType.FAJR
        val voice = intent?.getStringExtra(EXTRA_VOICE_ID)
            ?.takeIf { it.isNotBlank() }
            ?.let { AdhanVoices.byId(it) }
            ?: settings.voiceFor(prayer)
        val playAudio = intent?.getBooleanExtra(EXTRA_PLAY_AUDIO, true) ?: true
        val launchFullScreen = intent?.getBooleanExtra(EXTRA_LAUNCH_FULLSCREEN, true) ?: true

        isRunning = true
        acquireTimedWakeLock()

        val notification = buildForegroundNotification(prayer, voice, playAudio)
        val fgsStarted = runCatching {
            val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            } else {
                0
            }
            ServiceCompat.startForeground(this, AdhanNotifier.NOTIF_ADHAN_ID, notification, type)
            true
        }.getOrDefault(false)

        if (!fgsStarted) {
            // Even if FGS promotion fails on an unusual OEM restriction, still post notification + alarm fallback
            runCatching {
                getSystemService(NotificationManager::class.java)
                    ?.notify(AdhanNotifier.NOTIF_ADHAN_ID, notification)
            }
        }

        if (launchFullScreen) {
            runCatching {
                startActivity(
                    AdhanFullScreenActivity.createIntent(
                        context = this,
                        prayer = prayer,
                        voiceId = voice.id,
                        autoPlay = playAudio
                    )
                )
            }
        }

        // Safety cap: stop service automatically after 8 minutes (Adhan + post-Adhan dua)
        mainHandler.removeCallbacks(autoStopRunnable)
        mainHandler.postDelayed(autoStopRunnable, MAX_SERVICE_DURATION_MS)

        if (playAudio) {
            AdhanAudioManager.playVoice(
                context = applicationContext,
                voice = voice,
                asAlarm = true,
                onFinished = {
                    val freshSettings = PrayerPrefs.load(applicationContext)
                    if (freshSettings.playPostAdhanDua) {
                        updateNotificationForPostDua(prayer)
                        PostAdhanDuaManager.playDua(
                            context = applicationContext,
                            asAlarm = true,
                            onFinished = { stopAdhanAndSelf() }
                        )
                    } else {
                        stopAdhanAndSelf()
                    }
                },
                onError = {
                    // Fallback to system alarm ringtone if every MP3 source failed (e.g., offline without cache)
                    playSystemAlarmFallback()
                }
            )
        }

        return START_NOT_STICKY
    }

    private fun updateNotificationForPostDua(prayer: PrayerType) {
        runCatching {
            val stopIntent = PendingIntent.getBroadcast(
                this,
                99,
                Intent(this, AdhanStopReceiver::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val openIntent = PendingIntent.getActivity(
                this,
                510,
                AdhanFullScreenActivity.createIntent(this, prayer, PrayerPrefs.load(this).voiceFor(prayer).id, autoPlay = false),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notif = NotificationCompat.Builder(this, AdhanAlarmScheduler.CHANNEL_ADHAN_LIVE)
                .setSmallIcon(R.drawable.ic_notif_crescent)
                .setColor(0xFFDDB762.toInt())
                .setContentTitle("${PostAdhanDuaManager.DUA_TITLE_AR} • ${prayer.labelAr}")
                .setContentText("بصوت: ${PostAdhanDuaManager.DUA_RECITER_AR}")
                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText("${PostAdhanDuaManager.DUA_TEXT_AR}\nبصوت: ${PostAdhanDuaManager.DUA_RECITER_AR}")
                )
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOngoing(true)
                .setContentIntent(openIntent)
                .setDeleteIntent(stopIntent)
                .addAction(android.R.drawable.ic_media_pause, "إيقاف الدعاء", stopIntent)
                .build()
            getSystemService(NotificationManager::class.java)
                ?.notify(AdhanNotifier.NOTIF_ADHAN_ID, notif)
        }
    }

    private fun buildForegroundNotification(
        prayer: PrayerType,
        voice: AdhanVoice,
        playRealAdhan: Boolean
    ): Notification {
        val fullScreenIntent = AdhanFullScreenActivity.createIntent(
            context = this,
            prayer = prayer,
            voiceId = voice.id,
            autoPlay = playRealAdhan
        )
        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            510,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getBroadcast(
            this,
            99,
            Intent(this, AdhanStopReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "حان الآن موعد أذان ${prayer.labelAr}"
        val body = "بصوت: ${voice.nameAr} • ${voice.mosqueOrCountryAr}"
        val channelId = if (playRealAdhan) {
            AdhanAlarmScheduler.CHANNEL_ADHAN_LIVE
        } else {
            AdhanAlarmScheduler.CHANNEL_ADHAN_FALLBACK
        }

        return NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notif_crescent)
            .setColor(0xFFDDB762.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$body\nالله أكبر، الله أكبر • حيّ على الصلاة، حيّ على الفلاح.")
            )
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setContentIntent(fullScreenPendingIntent)
            .setDeleteIntent(stopIntent)
            .addAction(android.R.drawable.ic_media_pause, "إيقاف الأذان", stopIntent)
            .apply {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
                }
            }
            .build()
    }

    private fun playSystemAlarmFallback() {
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(applicationContext, uri)
            ringtone?.play()
        }
    }

    private fun acquireTimedWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) wakeLock?.release()
            val pm = getSystemService(PowerManager::class.java)
            @Suppress("DEPRECATION")
            wakeLock = pm?.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK or
                    PowerManager.ACQUIRE_CAUSES_WAKEUP or
                    PowerManager.ON_AFTER_RELEASE,
                "noor_alquran:adhan_service"
            )?.apply {
                setReferenceCounted(false)
                acquire(MAX_SERVICE_DURATION_MS)
            }
        }
    }

    private fun stopAdhanAndSelf() {
        mainHandler.removeCallbacks(autoStopRunnable)
        isRunning = false
        AdhanAudioManager.stopLocalOnly()
        PostAdhanDuaManager.stop(notifyFinished = false)
        runCatching {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        }
        wakeLock = null
        runCatching {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        }
        runCatching {
            getSystemService(NotificationManager::class.java)?.cancel(AdhanNotifier.NOTIF_ADHAN_ID)
        }
        stopSelf()
    }

    override fun onDestroy() {
        mainHandler.removeCallbacks(autoStopRunnable)
        isRunning = false
        runCatching {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        }
        wakeLock = null
        super.onDestroy()
    }

    companion object {
        const val ACTION_START_ADHAN = "com.example.prayer.action.START_ADHAN"
        const val ACTION_STOP_ADHAN = "com.example.prayer.action.STOP_ADHAN"
        const val EXTRA_PRAYER_KEY = "extra_service_prayer_key"
        const val EXTRA_VOICE_ID = "extra_service_voice_id"
        const val EXTRA_PLAY_AUDIO = "extra_service_play_audio"
        const val EXTRA_LAUNCH_FULLSCREEN = "extra_service_launch_fullscreen"
        private const val MAX_SERVICE_DURATION_MS = 8 * 60 * 1000L

        @Volatile
        var isRunning: Boolean = false
            private set

        fun createStartIntent(
            context: Context,
            prayer: PrayerType,
            voiceId: String,
            playAudio: Boolean = true,
            launchFullScreen: Boolean = true
        ): Intent = Intent(context, AdhanPlaybackService::class.java).apply {
            action = ACTION_START_ADHAN
            putExtra(EXTRA_PRAYER_KEY, prayer.key)
            putExtra(EXTRA_VOICE_ID, voiceId)
            putExtra(EXTRA_PLAY_AUDIO, playAudio)
            putExtra(EXTRA_LAUNCH_FULLSCREEN, launchFullScreen)
        }

        fun stop(context: Context) {
            if (!isRunning) return
            runCatching {
                context.stopService(Intent(context, AdhanPlaybackService::class.java))
            }
        }
    }
}
