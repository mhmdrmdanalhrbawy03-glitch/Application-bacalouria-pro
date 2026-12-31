package com.example.prayer

import android.app.KeyguardManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.MainActivity
import com.example.ui.components.AnimatedAdhanBell
import com.example.ui.components.AnimatedAudioBars
import com.example.ui.components.FloatingGoldenStars
import com.example.ui.components.HijriDateHelper
import com.example.ui.components.IslamicGeometricOverlay
import com.example.ui.theme.Amber500
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ManarAcademyTheme
import com.example.ui.theme.Sapphire700
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Full-screen Adhan alert that appears over the lock screen and wakes the display
 * whenever a prayer time arrives (or when previewed from the app).
 */
class AdhanFullScreenActivity : ComponentActivity() {

    private val currentPrayerState = androidx.compose.runtime.mutableStateOf(PrayerType.FAJR)
    private val currentVoiceState = androidx.compose.runtime.mutableStateOf(AdhanVoices.all.first())
    private val currentCityLabelState = androidx.compose.runtime.mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableWakeOverLockScreen()
        enableEdgeToEdge()
        applyAdhanIntent(intent)

        setContent {
            ManarAcademyTheme(darkTheme = true) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    AdhanFullScreenContent(
                        prayer = currentPrayerState.value,
                        voice = currentVoiceState.value,
                        cityLabel = currentCityLabelState.value,
                        onStop = {
                            AdhanPlaybackService.stop(this)
                            AdhanAudioManager.stop()
                            PostAdhanDuaManager.stop(notifyFinished = false)
                            cancelAdhanNotification()
                            finish()
                        },
                        onOpenApp = {
                            val homeIntent = Intent(this, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            }
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                getSystemService(KeyguardManager::class.java)
                                    ?.requestDismissKeyguard(this, null)
                            }
                            startActivity(homeIntent)
                            finish()
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        applyAdhanIntent(intent)
    }

    private fun applyAdhanIntent(targetIntent: Intent?) {
        val prayerKey = targetIntent?.getStringExtra(EXTRA_PRAYER_KEY)
        val prayer = PrayerType.entries.firstOrNull { it.key == prayerKey } ?: PrayerType.FAJR
        val autoPlay = targetIntent?.getBooleanExtra(EXTRA_AUTO_PLAY, true) ?: true
        val settings = PrayerPrefs.load(this)
        val voice = targetIntent?.getStringExtra(EXTRA_VOICE_ID)
            ?.takeIf { it.isNotBlank() }
            ?.let { AdhanVoices.byId(it) }
            ?: settings.voiceFor(prayer)

        currentPrayerState.value = prayer
        currentVoiceState.value = voice
        currentCityLabelState.value = settings.locationLabelAr

        val alreadyManagedByService = AdhanPlaybackService.isRunning
        val alreadyPlayingSame = AdhanAudioManager.playingVoiceId.value == voice.id ||
            PostAdhanDuaManager.isPlaying.value || PostAdhanDuaManager.isPreparing.value
        if (autoPlay && !alreadyManagedByService && !alreadyPlayingSame) {
            AdhanAudioManager.playVoice(
                context = applicationContext,
                voice = voice,
                asAlarm = true,
                onFinished = {
                    if (PrayerPrefs.load(applicationContext).playPostAdhanDua) {
                        PostAdhanDuaManager.playDua(
                            context = applicationContext,
                            asAlarm = true
                        )
                    }
                }
            )
        }
    }

    private fun enableWakeOverLockScreen() {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
    }

    private fun cancelAdhanNotification() {
        getSystemService(NotificationManager::class.java)?.cancel(5100)
    }

    companion object {
        const val EXTRA_PRAYER_KEY = "extra_adhan_prayer_key"
        const val EXTRA_VOICE_ID = "extra_adhan_voice_id"
        const val EXTRA_AUTO_PLAY = "extra_adhan_auto_play"

        fun createIntent(
            context: Context,
            prayer: PrayerType,
            voiceId: String,
            autoPlay: Boolean = true
        ): Intent =
            Intent(context, AdhanFullScreenActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_PRAYER_KEY, prayer.key)
                putExtra(EXTRA_VOICE_ID, voiceId)
                putExtra(EXTRA_AUTO_PLAY, autoPlay)
            }
    }
}

@Composable
private fun AdhanFullScreenContent(
    prayer: PrayerType,
    voice: AdhanVoice,
    cityLabel: String,
    onStop: () -> Unit,
    onOpenApp: () -> Unit
) {
    val context = LocalContext.current
    val playingVoiceId by AdhanAudioManager.playingVoiceId.collectAsState()
    val isBuffering by AdhanAudioManager.isBuffering.collectAsState()
    val lastError by AdhanAudioManager.lastError.collectAsState()
    val isDuaPlaying by PostAdhanDuaManager.isPlaying.collectAsState()
    val isDuaPreparing by PostAdhanDuaManager.isPreparing.collectAsState()
    val duaUsingTts by PostAdhanDuaManager.usingTtsFallback.collectAsState()
    val isPlaying = playingVoiceId != null || isDuaPlaying

    val nowMillis = System.currentTimeMillis()
    val timeText = SimpleDateFormat("hh:mm a", Locale.forLanguageTag("ar")).format(Date(nowMillis))
    val hijriDate = HijriDateHelper.formatTodayHijri(nowMillis)

    val pulse = rememberInfiniteTransition(label = "adhan_halo")
    val haloScale by pulse.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_scale"
    )
    val haloAlpha by pulse.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF080F1E), Sapphire900, Sapphire800, Sapphire700)
                )
            )
    ) {
        IslamicGeometricOverlay(
            color = Amber500,
            alpha = 0.11f,
            modifier = Modifier.fillMaxSize()
        )
        FloatingGoldenStars(
            color = Amber500,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Date & Location Pill
            Surface(
                shape = RoundedCornerShape(50),
                color = Amber500.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, Amber500.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimatedAdhanBell(
                        size = 18.dp,
                        tint = Amber500,
                        active = true
                    )
                    Text(
                        text = "$hijriDate • $cityLabel",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Pulsing Mosque Aura + Prayer Title
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(170.dp)) {
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .graphicsLayer {
                                scaleX = haloScale
                                scaleY = haloScale
                                alpha = haloAlpha
                            }
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(Amber500.copy(alpha = 0.65f), Color.Transparent)
                                )
                            )
                    )
                    Surface(
                        shape = CircleShape,
                        color = Amber500.copy(alpha = 0.2f),
                        border = BorderStroke(2.dp, Amber500.copy(alpha = 0.85f)),
                        modifier = Modifier.size(112.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Mosque,
                                contentDescription = "موعد الأذان",
                                tint = Amber500,
                                modifier = Modifier.size(56.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "حان الآن موعد",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.82f)
                )
                Text(
                    text = "أذان ${prayer.labelAr}",
                    fontFamily = AmiriFontFamily,
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Bold,
                    color = Amber500,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Muezzin Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.09f),
                    border = BorderStroke(1.dp, Amber500.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isPlaying) {
                            AnimatedAudioBars(color = Amber500, barWidth = 3.5.dp, maxHeight = 20.dp)
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = Amber500,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = if (isDuaPlaying || isDuaPreparing) {
                                    PostAdhanDuaManager.DUA_RECITER_AR
                                } else {
                                    voice.nameAr
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when {
                                    isDuaPreparing -> "جاري تجهيز دعاء ما بعد الأذان..."
                                    isDuaPlaying && duaUsingTts -> "دعاء ما بعد الأذان • قراءة صوتية عربية"
                                    isDuaPlaying -> "دعاء ما بعد الأذان • يُتلى الآن"
                                    isBuffering -> "جاري تجهيز صوت الأذان..."
                                    isPlaying -> "${voice.mosqueOrCountryAr} • يُتلى الآن"
                                    lastError != null -> lastError.orEmpty()
                                    else -> voice.mosqueOrCountryAr
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (lastError != null && !isPlaying) Color(0xFFFCA5A5) else Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }
                }
                if (!isPlaying && !isBuffering && !isDuaPreparing) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            AdhanAudioManager.playVoice(
                                context = context,
                                voice = voice,
                                asAlarm = true,
                                onFinished = {
                                    if (PrayerPrefs.load(context).playPostAdhanDua) {
                                        PostAdhanDuaManager.playDua(context, asAlarm = true)
                                    }
                                }
                            )
                        },
                        border = BorderStroke(1.dp, Amber500.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Amber500),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(if (lastError != null) "إعادة تشغيل صوت الأذان" else "تشغيل صوت الأذان الآن", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Adhan Takbeer & Dua After Adhan Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.Black.copy(alpha = 0.24f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ\nحَيَّ عَلَى الصَّلَاةِ، حَيَّ عَلَى الْفَلَاحِ",
                        fontFamily = AmiriFontFamily,
                        fontSize = 23.sp,
                        lineHeight = 36.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                    if (prayer == PrayerType.FAJR) {
                        Text(
                            text = "«الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ»",
                            fontFamily = AmiriFontFamily,
                            fontSize = 19.sp,
                            color = Amber500,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "دعاء بعد الأذان • بصوت الشيخ محمد متولي الشعراوي",
                        style = MaterialTheme.typography.labelSmall,
                        color = Amber500,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = PostAdhanDuaManager.DUA_TEXT_AR,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDuaPlaying) Amber500 else Color.White.copy(alpha = 0.88f),
                        fontWeight = if (isDuaPlaying) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Primary Stop & Open App Controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onStop,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Amber500,
                        contentColor = Sapphire900
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("adhan_fullscreen_stop_btn")
                ) {
                    Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isDuaPlaying || isDuaPreparing) "إيقاف الدعاء" else "إيقاف الأذان",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onOpenApp,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("adhan_fullscreen_open_app_btn")
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("فتح تطبيق نور القرآن", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
