package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.app.TimePickerDialog
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.R
import com.example.prayer.AdhanAlarmScheduler
import com.example.prayer.AdhanAudioManager
import com.example.prayer.AdhanNotifier
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.rememberCoroutineScope
import com.example.data.BackupSyncPhase
import com.example.data.SettingsBackupManager
import com.example.prayer.AdhanVoices
import com.example.prayer.CalculationMethod
import com.example.prayer.IslamicCities
import com.example.prayer.PostAdhanDuaManager
import com.example.prayer.PrayerPrefs
import com.example.prayer.PrayerSettings
import com.example.prayer.PrayerTimesCalculator
import com.example.prayer.PrayerType
import com.example.ui.components.AdhanVoicePickerSheet
import com.example.ui.components.AnimatedAdhanBell
import com.example.ui.components.AnimatedAudioBars
import com.example.ui.components.AnimatedCrescentGlow
import com.example.ui.components.FloatingGoldenStars
import com.example.ui.components.HijriDateHelper
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerAndAdhanScreen(
    onOpenQibla: () -> Unit = {},
    onFeedback: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var settings by remember { mutableStateOf(PrayerPrefs.load(context)) }
    var resumeTick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showCitySheet by remember { mutableStateOf(false) }
    var showVoiceSheet by remember { mutableStateOf(false) }
    var openFajrVoiceTab by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasNotifPermission by remember { mutableStateOf(AdhanNotifier.hasNotificationPermission(context)) }
    var fullScreenReady by remember { mutableStateOf(AdhanAlarmScheduler.canUseFullScreenIntent(context)) }
    var exactAlarmReady by remember { mutableStateOf(AdhanAlarmScheduler.canScheduleExactAlarms(context)) }
    var batteryReady by remember { mutableStateOf(AdhanAlarmScheduler.isIgnoringBatteryOptimizations(context)) }
    val playingVoiceId by AdhanAudioManager.playingVoiceId.collectAsState()
    val adhanBuffering by AdhanAudioManager.isBuffering.collectAsState()
    val adhanLastError by AdhanAudioManager.lastError.collectAsState()
    val duaPlaying by PostAdhanDuaManager.isPlaying.collectAsState()
    val duaPreparing by PostAdhanDuaManager.isPreparing.collectAsState()
    val duaDownloading by PostAdhanDuaManager.isDownloading.collectAsState()
    val duaUsingTts by PostAdhanDuaManager.usingTtsFallback.collectAsState()
    var duaCached by remember { mutableStateOf(PostAdhanDuaManager.isDownloaded(context)) }
    val uiScope = rememberCoroutineScope()
    val backupStatus by SettingsBackupManager.status.collectAsState()

    DisposableEffect(lifecycleOwner, context) {
        val obs = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotifPermission = AdhanNotifier.hasNotificationPermission(context)
                fullScreenReady = AdhanAlarmScheduler.canUseFullScreenIntent(context)
                exactAlarmReady = AdhanAlarmScheduler.canScheduleExactAlarms(context)
                batteryReady = AdhanAlarmScheduler.isIgnoringBatteryOptimizations(context)
                resumeTick = System.currentTimeMillis()
                settings = PrayerPrefs.load(context)
                duaCached = PostAdhanDuaManager.isDownloaded(context)
                AdhanAlarmScheduler.rescheduleAll(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    fun updateSettings(updated: PrayerSettings) {
        settings = updated
        PrayerPrefs.save(context, updated)
        AdhanAlarmScheduler.rescheduleAll(context)
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            AdhanAlarmScheduler.ensureChannelsAndSchedule(context)
            onFeedback("تم تفعيل إشعارات الأذان والأذكار التلقائية بنجاح.")
        } else {
            onFeedback("يرجى السماح بالإشعارات لتصلك تنبيهات الأذان والأذكار.")
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            val coords = readLastKnownCoords(context)
            if (coords != null) {
                updateSettings(
                    settings.copy(
                        useCustomLocation = true,
                        customLat = coords.first,
                        customLng = coords.second,
                        customLabel = "موقعي الحالي (GPS)"
                    )
                )
                onFeedback("تم تحديث مواقيت الصلاة حسب موقعك الحالي.")
            } else {
                onFeedback("تعذّر قراءة الموقع حالياً، يمكنك اختيار مدينتك من القائمة.")
            }
        } else {
            onFeedback("يمكنك اختيار مدينتك يدوياً من القائمة بدون صلاحيات.")
        }
    }

    val todayTimes = remember(resumeTick / 60_000L, settings.effectiveLat, settings.effectiveLng, settings.method) {
        PrayerTimesCalculator.calculate(
            latitude = settings.effectiveLat,
            longitude = settings.effectiveLng,
            method = settings.method
        )
    }

    val nextPrayerStatic = remember(resumeTick / 60_000L, settings.effectiveLat, settings.effectiveLng, settings.method) {
        PrayerTimesCalculator.nextObligatoryPrayer(
            nowMillis = resumeTick,
            latitude = settings.effectiveLat,
            longitude = settings.effectiveLng,
            method = settings.method
        )
    }

    val timeFmt = remember { SimpleDateFormat("hh:mm a", Locale.forLanguageTag("ar")) }
    val hijriDate = remember(resumeTick / 60_000L) { HijriDateHelper.formatTodayHijri(resumeTick) }
    val gregorianDate = remember(resumeTick / 60_000L) { HijriDateHelper.formatTodayGregorian(resumeTick) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Flagship Twilight Mosque Hero with Live Circular Countdown Arc
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                ) {
                    val previewHero = if (LocalInspectionMode.current) painterResource(R.drawable.img_islamic_hero) else null
                    AsyncImage(
                        model = R.drawable.img_islamic_hero,
                        contentDescription = null,
                        placeholder = previewHero,
                        error = previewHero,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Sapphire900.copy(alpha = 0.78f),
                                        Sapphire900.copy(alpha = 0.65f),
                                        Sapphire900.copy(alpha = 0.94f)
                                    )
                                )
                            )
                    )
                    FloatingGoldenStars(modifier = Modifier.matchParentSize())

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Top bar: title, date, city & calculation method badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AnimatedCrescentGlow(size = 24.dp, tint = Amber500)
                                    Text(
                                        text = "الأذان ومواقيت الصلاة",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 25.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Amber500
                                    )
                                }
                                Text(
                                    text = "$hijriDate • $gregorianDate",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                            Surface(
                                onClick = { showCitySheet = true },
                                color = Amber500.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, Amber500.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Amber500, modifier = Modifier.size(15.dp))
                                    Text(
                                        text = settings.locationLabelAr.substringBefore("،"),
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        // Isolated Live Circular Countdown Arc (only this leaf recomposes every 1s!)
                        LiveAdhanHeroArc(
                            settings = settings,
                            timeFmt = timeFmt
                        )

                        // Quick Action Pills: Qibla | City | GPS
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onOpenQibla,
                                colors = ButtonDefaults.buttonColors(containerColor = Amber500, contentColor = Sapphire900),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1.25f).heightIn(min = 48.dp).testTag("open_qibla_from_prayer_btn")
                            ) {
                                Icon(Icons.Rounded.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("بوصلة القبلة", fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { showCitySheet = true },
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("choose_city_btn")
                            ) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("المدينة", fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                    val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                    if (hasFine || hasCoarse) {
                                        val coords = readLastKnownCoords(context)
                                        if (coords != null) {
                                            updateSettings(
                                                settings.copy(
                                                    useCustomLocation = true,
                                                    customLat = coords.first,
                                                    customLng = coords.second,
                                                    customLabel = "موقعي الحالي (GPS)"
                                                )
                                            )
                                            onFeedback("تم تحديث المواقيت حسب موقعك.")
                                        } else {
                                            onFeedback("فعّل خدمة الموقع GPS أو اختر مدينتك من القائمة.")
                                        }
                                    } else {
                                        locationPermissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                },
                                border = BorderStroke(1.dp, Amber500.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Amber500),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.heightIn(min = 48.dp).testTag("gps_location_btn")
                            ) {
                                Icon(Icons.Rounded.MyLocation, contentDescription = "تحديد موقعي", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // 2. Full-Screen Lock-Screen Adhan Readiness Card
            item {
                val allReady = hasNotifPermission && fullScreenReady && exactAlarmReady && batteryReady
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (allReady) SuccessGreen.copy(alpha = 0.1f) else Amber500.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, if (allReady) SuccessGreen.copy(alpha = 0.45f) else Amber600.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AnimatedAdhanBell(
                                size = 24.dp,
                                tint = if (allReady) SuccessGreen else Amber600,
                                active = !allReady
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (allReady) "الأذان بملء الشاشة وتنبيهات الأذكار مفعّلة ✓" else "تفعيل شاشة الأذان الكاملة وإشعارات الأذكار",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (allReady) "سيضيء الهاتف وتظهر شاشة الأذان وتصلك الأذكار في مواعيدها تلقائياً." else "فعّل الأذونات التالية ليصلك الأذان والأذكار بدون تأخير أو إيقاف من النظام.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Button(
                                onClick = { notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                colors = ButtonDefaults.buttonColors(containerColor = Sapphire800, contentColor = Amber500),
                                modifier = Modifier.fillMaxWidth().testTag("grant_notif_btn")
                            ) {
                                Text("السماح بإشعارات الأذان والأذكار", fontWeight = FontWeight.Bold)
                            }
                        }
                        if (!fullScreenReady && Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                            Button(
                                onClick = { AdhanAlarmScheduler.openFullScreenIntentSettings(context) },
                                colors = ButtonDefaults.buttonColors(containerColor = Sapphire800, contentColor = Amber500),
                                modifier = Modifier.fillMaxWidth().testTag("grant_fullscreen_adhan_btn")
                            ) {
                                Text("تفعيل ظهور الأذان بملء الشاشة فوق القفل", fontWeight = FontWeight.Bold)
                            }
                        }
                        if (!exactAlarmReady && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            OutlinedButton(
                                onClick = { AdhanAlarmScheduler.openExactAlarmSettings(context) },
                                border = BorderStroke(1.dp, Amber600),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth().testTag("grant_exact_alarm_btn")
                            ) {
                                Text("تفعيل دقة موعد المنبه (في الثانية تماماً)", fontWeight = FontWeight.Bold)
                            }
                        }
                        if (!batteryReady && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            OutlinedButton(
                                onClick = { AdhanAlarmScheduler.openBatteryOptimizationSettings(context) },
                                border = BorderStroke(1.dp, Teal600),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Teal600),
                                modifier = Modifier.fillMaxWidth().testTag("grant_battery_exempt_btn")
                            ) {
                                Text("استثناء التطبيق من تحسين البطارية (مهم للخلفية)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 3. Daily Prayer Times Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "مواقيت اليوم الكاملة",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = settings.method.labelAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = Teal600,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Prayer Time Rows with rich icons & active prayer highlight
            items(PrayerType.entries) { type ->
                val timeMillis = todayTimes.timeFor(type)
                val isNext = type == nextPrayerStatic.type
                val isPassed = timeMillis < resumeTick && !isNext
                val enabled = settings.isPrayerEnabled(type)

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = when {
                        isNext -> Sapphire900
                        else -> MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        if (isNext) 1.5.dp else 1.dp,
                        if (isNext) Amber500 else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    ),
                    shadowElevation = if (isNext) 4.dp else 0.dp,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isNext) Amber500.copy(alpha = 0.2f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = prayerPeriodIcon(type),
                                    contentDescription = type.labelAr,
                                    tint = when {
                                        isNext -> Amber500
                                        isPassed -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                        else -> Teal600
                                    },
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = type.labelAr,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isNext) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (isNext) {
                                        Surface(shape = RoundedCornerShape(50), color = Amber500) {
                                            Text(
                                                text = "القادمة",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Sapphire900,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = timeFmt.format(Date(timeMillis)),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isNext) Amber500 else if (isPassed) MaterialTheme.colorScheme.onSurfaceVariant else Teal600,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (type.isObligatory) {
                            Switch(
                                checked = enabled,
                                onCheckedChange = { checked ->
                                    val updatedMap = settings.enabledPrayers.toMutableMap().apply { put(type, checked) }
                                    updateSettings(settings.copy(enabledPrayers = updatedMap))
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = if (isNext) Sapphire900 else Amber500,
                                    checkedTrackColor = if (isNext) Amber500 else Sapphire800
                                )
                            )
                        } else {
                            Text(
                                text = "إشراق",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 4. Calculation Method Selector
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "طريقة الحساب الفلكي",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CalculationMethod.entries) { method ->
                            val selected = settings.method == method
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    updateSettings(settings.copy(method = method))
                                    onFeedback("تم اختيار طريقة: ${method.labelAr}")
                                },
                                label = { Text(method.labelAr, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Sapphire800,
                                    selectedLabelColor = Amber500
                                )
                            )
                        }
                    }
                }
            }

            // 5. Real Sheikh Adhan Voice Selector & Full-Screen Test Card
            item {
                val regularVoice = remember(settings.adhanVoiceId) { AdhanVoices.byId(settings.adhanVoiceId) }
                val fajrVoice = remember(settings.fajrAdhanVoiceId) { AdhanVoices.byId(settings.fajrAdhanVoiceId) }
                val regularCached = remember(regularVoice.id) { AdhanAudioManager.isDownloaded(context, regularVoice.id) }
                val fajrCached = remember(fajrVoice.id) { AdhanAudioManager.isDownloaded(context, fajrVoice.id) }
                val isTestPlaying = playingVoiceId != null

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, Amber600.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(Amber500.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isTestPlaying) {
                                        AnimatedAudioBars(color = Amber600, barWidth = 3.dp, maxHeight = 20.dp)
                                    } else {
                                        Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = Amber600)
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("أصوات المؤذنين والمشايخ", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text(
                                        "${AdhanVoices.all.size} أذاناً مسجلاً من الحرمين وكبار القرّاء",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = settings.speakAdhanVoice,
                                onCheckedChange = { updateSettings(settings.copy(speakAdhanVoice = it)) },
                                colors = SwitchDefaults.colors(checkedThumbColor = Amber500, checkedTrackColor = Sapphire800)
                            )
                        }

                        Surface(
                            onClick = {
                                openFajrVoiceTab = false
                                showVoiceSheet = true
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth().testTag("pick_regular_adhan_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val regPlaying = playingVoiceId == regularVoice.id
                                Surface(
                                    onClick = {
                                        AdhanAudioManager.playVoice(context, regularVoice, asAlarm = false, onError = onFeedback)
                                    },
                                    shape = CircleShape,
                                    color = if (regPlaying) Amber600 else Sapphire900,
                                    modifier = Modifier.size(48.dp).testTag("preview_regular_adhan_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (regPlaying) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                            contentDescription = if (regPlaying) "إيقاف المعاينة" else "استماع لصوت المؤذن",
                                            tint = if (regPlaying) Sapphire900 else Amber500,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("مؤذن الصلوات الأربع", style = MaterialTheme.typography.labelSmall, color = Teal600, fontWeight = FontWeight.Bold)
                                    Text(regularVoice.nameAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        text = when {
                                            regPlaying && adhanBuffering -> "جاري تشغيل صوت المؤذن..."
                                            regPlaying -> "يُسمع الآن..."
                                            regularCached -> "${regularVoice.mosqueOrCountryAr} • محفوظ بدون إنترنت"
                                            else -> regularVoice.mosqueOrCountryAr
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (regularCached || regPlaying) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text("تغيير", style = MaterialTheme.typography.labelLarge, color = Amber600, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                            }
                        }

                        Surface(
                            onClick = {
                                openFajrVoiceTab = true
                                showVoiceSheet = true
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = Amber500.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, Amber600.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth().testTag("pick_fajr_adhan_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val fajrPlaying = playingVoiceId == fajrVoice.id
                                Surface(
                                    onClick = {
                                        AdhanAudioManager.playVoice(context, fajrVoice, asAlarm = false, onError = onFeedback)
                                    },
                                    shape = CircleShape,
                                    color = if (fajrPlaying) Amber600 else Sapphire900,
                                    modifier = Modifier.size(48.dp).testTag("preview_fajr_adhan_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (fajrPlaying) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                            contentDescription = if (fajrPlaying) "إيقاف المعاينة" else "استماع لأذان الفجر",
                                            tint = if (fajrPlaying) Sapphire900 else Amber500,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("مؤذن صلاة الفجر (الصلاة خير من النوم)", style = MaterialTheme.typography.labelSmall, color = Amber600, fontWeight = FontWeight.Bold)
                                    Text(fajrVoice.nameAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        text = when {
                                            fajrPlaying && adhanBuffering -> "جاري تشغيل أذان الفجر..."
                                            fajrPlaying -> "يُسمع الآن..."
                                            fajrCached -> "${fajrVoice.mosqueOrCountryAr} • محفوظ بدون إنترنت"
                                            else -> fajrVoice.mosqueOrCountryAr
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (fajrCached || fajrPlaying) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text("تغيير", style = MaterialTheme.typography.labelLarge, color = Amber600, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                            }
                        }

                        // Sheikh Muhammad Metwally Al-Shaarawy Post-Adhan Dua Control Card
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Sapphire900.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, Amber600.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Surface(
                                        onClick = {
                                            if (duaPlaying || duaPreparing) {
                                                PostAdhanDuaManager.stop(notifyFinished = false)
                                            } else {
                                                PostAdhanDuaManager.playDua(
                                                    context = context,
                                                    asAlarm = false,
                                                    onInfo = onFeedback
                                                )
                                            }
                                        },
                                        shape = CircleShape,
                                        color = if (duaPlaying || duaPreparing) Amber600 else Sapphire900,
                                        modifier = Modifier.size(48.dp).testTag("preview_post_adhan_dua_btn")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            when {
                                                duaPreparing -> CircularProgressIndicator(
                                                    color = Sapphire900,
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                else -> Icon(
                                                    imageVector = if (duaPlaying) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                                    contentDescription = if (duaPlaying) "إيقاف دعاء ما بعد الأذان" else "استماع لدعاء ما بعد الأذان بصوت الشيخ الشعراوي",
                                                    tint = if (duaPlaying) Sapphire900 else Amber500,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "دعاء ما بعد الأذان تلقائياً",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = when {
                                                duaPreparing -> "جاري تجهيز صوت الشيخ الشعراوي..."
                                                duaPlaying && duaUsingTts -> "يُقرأ الآن بالصوت العربي"
                                                duaPlaying -> "يُتلى الآن بصوت الشيخ الشعراوي"
                                                duaDownloading -> "جاري حفظ الملف الصوتي بدون إنترنت..."
                                                duaCached -> "${PostAdhanDuaManager.DUA_RECITER_AR} • محفوظ بدون إنترنت ✓"
                                                else -> "${PostAdhanDuaManager.DUA_RECITER_AR} • يعمل بعد كل أذان"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (duaCached || duaPlaying) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = settings.playPostAdhanDua,
                                        onCheckedChange = { enabled ->
                                            updateSettings(settings.copy(playPostAdhanDua = enabled))
                                            if (enabled) {
                                                PostAdhanDuaManager.prefetchIfNeeded(context)
                                                onFeedback("تم تفعيل دعاء ما بعد الأذان بصوت الشيخ الشعراوي.")
                                            }
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Amber500,
                                            checkedTrackColor = Sapphire800
                                        ),
                                        modifier = Modifier.testTag("toggle_post_adhan_dua_switch")
                                    )
                                }
                                Text(
                                    text = PostAdhanDuaManager.DUA_TEXT_AR,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 16.sp,
                                    lineHeight = 25.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
                                )
                                if (!duaCached) {
                                    OutlinedButton(
                                        onClick = {
                                            uiScope.launch {
                                                val res = PostAdhanDuaManager.download(context)
                                                res.onSuccess {
                                                    duaCached = true
                                                    onFeedback("تم حفظ دعاء ما بعد الأذان بصوت الشيخ الشعراوي ليعمل بدون إنترنت.")
                                                }.onFailure { err ->
                                                    onFeedback(err.message ?: "تعذّر التنزيل حالياً — سيعمل عند توفر الإنترنت مع قراءة عربية بديلة.")
                                                }
                                            }
                                        },
                                        enabled = !duaDownloading,
                                        border = BorderStroke(1.dp, Amber600.copy(alpha = 0.55f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Amber600),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("download_post_adhan_dua_btn")
                                    ) {
                                        if (duaDownloading) {
                                            CircularProgressIndicator(
                                                color = Amber600,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("جاري حفظ صوت الشيخ الشعراوي...", fontWeight = FontWeight.Bold)
                                        } else {
                                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("تحميل الدعاء ليعمل بدون إنترنت", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        if (!adhanLastError.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFEF4444).copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = adhanLastError.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (isTestPlaying) {
                                    AdhanAudioManager.stop()
                                    onFeedback("تم إيقاف الأذان.")
                                } else {
                                    AdhanNotifier.triggerTestAdhan(context, nextPrayerStatic.type)
                                    onFeedback("جاري عرض شاشة الأذان الكاملة وتشغيل الصوت...")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isTestPlaying) Amber600 else Sapphire900,
                                contentColor = if (isTestPlaying) Sapphire900 else Amber500
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("test_adhan_btn")
                        ) {
                            Icon(
                                imageVector = if (isTestPlaying) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (isTestPlaying) "إيقاف الأذان الآن" else "تجربة شاشة الأذان الكاملة",
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                AdhanAlarmScheduler.scheduleTestAdhanInSeconds(context, nextPrayerStatic.type, delaySeconds = 5)
                                onFeedback("تم ضبط اختبار منبه الأذان بعد 5 ثوانٍ — أغلق الشاشة أو اخرج من التطبيق للتجربة!")
                            },
                            border = BorderStroke(1.dp, Teal600.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Teal600),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("test_delayed_adhan_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("اختبار الأذان في الخلفية بعد 5 ثوانٍ", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 6. Smart Comprehensive Notification Center (Pre-Adhan, Adhkar, Custom Times, Friday Kahf, Quiet Hours)
            item {
                fun formatHourMin(hour: Int, minute: Int): String {
                    val isPm = hour >= 12
                    val h12 = when {
                        hour == 0 -> 12
                        hour > 12 -> hour - 12
                        else -> hour
                    }
                    val suffix = if (isPm) "م" else "ص"
                    return String.format(Locale.US, "%d:%02d %s", h12, minute, suffix)
                }

                fun openTimePicker(initialHour: Int, initialMinute: Int, onPicked: (Int, Int) -> Unit) {
                    TimePickerDialog(
                        context,
                        { _, h, m -> onPicked(h, m) },
                        initialHour,
                        initialMinute,
                        false
                    ).show()
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, Amber600.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Sapphire900),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = Amber500)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "مركز الإشعارات والتنبيهات الذكية",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "تحكم كامل في الأذكار وسنن الجمعة والتنبيه قبل الصلاة وساعات الهدوء",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                        // Pre-Adhan Countdown Alert
                        AdhkarToggleRow(
                            icon = Icons.Rounded.Alarm,
                            title = "التنبيه قبل الأذان",
                            subtitle = if (settings.preAdhanEnabled) "قبل كل فريضة بـ ${settings.preAdhanMinutes} دقائق للاستعداد" else "متوقف حالياً",
                            checked = settings.preAdhanEnabled,
                            onCheckedChange = { updateSettings(settings.copy(preAdhanEnabled = it)) }
                        )
                        if (settings.preAdhanEnabled) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PrayerPrefs.supportedPreAdhanOffsets) { min ->
                                    val sel = settings.preAdhanMinutes == min
                                    FilterChip(
                                        selected = sel,
                                        onClick = { updateSettings(settings.copy(preAdhanMinutes = min)) },
                                        label = { Text("قبل $min د", fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Sapphire900,
                                            selectedLabelColor = Amber500
                                        ),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                        // Periodic Adhkar
                        AdhkarToggleRow(
                            icon = Icons.Rounded.Spa,
                            title = "إرسال الأذكار التلقائي",
                            subtitle = "تذكير دوري بأذكار متنوعة طوال اليوم",
                            checked = settings.autoAdhkarEnabled,
                            onCheckedChange = { updateSettings(settings.copy(autoAdhkarEnabled = it)) }
                        )
                        if (settings.autoAdhkarEnabled) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PrayerPrefs.supportedIntervals) { min ->
                                    val label = when (min) {
                                        60 -> "كل ساعة"
                                        120 -> "كل ساعتين"
                                        240 -> "كل ٤ ساعات"
                                        else -> "كل $min د"
                                    }
                                    val sel = settings.adhkarIntervalMinutes == min
                                    FilterChip(
                                        selected = sel,
                                        onClick = { updateSettings(settings.copy(adhkarIntervalMinutes = min)) },
                                        label = { Text(label, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Teal600,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                        // Customizable Morning, Evening & Sleep Times
                        AdhkarToggleRow(
                            icon = Icons.Rounded.WbSunny,
                            title = "أذكار الصباح اليومية",
                            subtitle = "اضغط على الوقت لتغييره",
                            timeBadge = formatHourMin(settings.morningHour, settings.morningMinute),
                            onPickTime = {
                                openTimePicker(settings.morningHour, settings.morningMinute) { h, m ->
                                    updateSettings(settings.copy(morningHour = h, morningMinute = m))
                                    onFeedback("تم ضبط موعد أذكار الصباح على ${formatHourMin(h, m)}")
                                }
                            },
                            checked = settings.morningAdhkarEnabled,
                            onCheckedChange = { updateSettings(settings.copy(morningAdhkarEnabled = it)) }
                        )
                        AdhkarToggleRow(
                            icon = Icons.Rounded.NightsStay,
                            title = "أذكار المساء اليومية",
                            subtitle = "اضغط على الوقت لتغييره",
                            timeBadge = formatHourMin(settings.eveningHour, settings.eveningMinute),
                            onPickTime = {
                                openTimePicker(settings.eveningHour, settings.eveningMinute) { h, m ->
                                    updateSettings(settings.copy(eveningHour = h, eveningMinute = m))
                                    onFeedback("تم ضبط موعد أذكار المساء على ${formatHourMin(h, m)}")
                                }
                            },
                            checked = settings.eveningAdhkarEnabled,
                            onCheckedChange = { updateSettings(settings.copy(eveningAdhkarEnabled = it)) }
                        )
                        AdhkarToggleRow(
                            icon = Icons.Rounded.Bedtime,
                            title = "أذكار النوم",
                            subtitle = "اضغط على الوقت لتغييره",
                            timeBadge = formatHourMin(settings.sleepHour, settings.sleepMinute),
                            onPickTime = {
                                openTimePicker(settings.sleepHour, settings.sleepMinute) { h, m ->
                                    updateSettings(settings.copy(sleepHour = h, sleepMinute = m))
                                    onFeedback("تم ضبط موعد أذكار النوم على ${formatHourMin(h, m)}")
                                }
                            },
                            checked = settings.sleepAdhkarEnabled,
                            onCheckedChange = { updateSettings(settings.copy(sleepAdhkarEnabled = it)) }
                        )
                        AdhkarToggleRow(
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            title = "تذكير سورة الكهف يوم الجمعة",
                            subtitle = "كل جمعة الساعة 10:00 ص • يفتح السورة مباشرة",
                            checked = settings.fridayKahfEnabled,
                            onCheckedChange = { updateSettings(settings.copy(fridayKahfEnabled = it)) }
                        )
                        AdhkarToggleRow(
                            icon = Icons.Rounded.Favorite,
                            title = "التذكير بالصلاة على النبي ﷺ",
                            subtitle = "كل 3 ساعات (منفصل عن الأذكار الدورية)",
                            checked = settings.salawatReminderEnabled,
                            onCheckedChange = { updateSettings(settings.copy(salawatReminderEnabled = it)) }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                        // Quiet Hours so night sleep is never disturbed
                        AdhkarToggleRow(
                            icon = Icons.Rounded.DoNotDisturbOn,
                            title = "ساعات الهدوء (عدم الإزعاج ليلاً)",
                            subtitle = if (settings.quietHoursEnabled) {
                                "كتم الأذكار الدورية من ${formatHourMin(settings.quietStartHour, 0)} إلى ${formatHourMin(settings.quietEndHour, 0)}"
                            } else "الأذكار الدورية تعمل طوال الـ 24 ساعة",
                            checked = settings.quietHoursEnabled,
                            onCheckedChange = { updateSettings(settings.copy(quietHoursEnabled = it)) }
                        )
                        if (settings.quietHoursEnabled) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = {
                                        openTimePicker(settings.quietStartHour, 0) { h, _ ->
                                            updateSettings(settings.copy(quietStartHour = h))
                                        }
                                    },
                                    border = BorderStroke(1.dp, Amber600.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Text("من: ${formatHourMin(settings.quietStartHour, 0)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        openTimePicker(settings.quietEndHour, 0) { h, _ ->
                                            updateSettings(settings.copy(quietEndHour = h))
                                        }
                                    },
                                    border = BorderStroke(1.dp, Amber600.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Text("إلى: ${formatHourMin(settings.quietEndHour, 0)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        AdhkarToggleRow(
                            icon = Icons.Rounded.VolumeUp,
                            title = "نطق الذكر صوتياً مع الإشعار",
                            subtitle = "تشغيل صوت الشيخ للصباح والمساء ونطق هادئ للدوري",
                            checked = settings.speakAdhkarVoice,
                            onCheckedChange = { updateSettings(settings.copy(speakAdhkarVoice = it)) }
                        )

                        // Test buttons row
                        Button(
                            onClick = {
                                if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    AdhanNotifier.triggerTestDhikr(context)
                                    onFeedback("تم إرسال إشعار ذكر تجريبي إلى شريط الإشعارات.")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Sapphire900, contentColor = Amber500),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("test_dhikr_btn")
                        ) {
                            Icon(Icons.Rounded.Alarm, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("إرسال وتجربة إشعار ذكر الآن", fontWeight = FontWeight.Bold)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        AdhanNotifier.postPreAdhanNotification(context, nextPrayerStatic.type, settings.preAdhanMinutes)
                                        onFeedback("تم إرسال تجربة تنبيه قبل الأذان.")
                                    }
                                },
                                border = BorderStroke(1.dp, Teal600.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Teal600),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Text("تجربة قبل الأذان", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        AdhanNotifier.postFridayKahfNotification(context)
                                        onFeedback("تم إرسال تجربة تذكير سورة الكهف.")
                                    }
                                },
                                border = BorderStroke(1.dp, Amber600.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Amber600),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Text("تجربة سورة الكهف", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 7. Automatic Settings Backup & Restore Card
            item {
                val isSyncing = backupStatus.phase == BackupSyncPhase.SYNCING
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, Amber600.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Sapphire900),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSyncing) {
                                    CircularProgressIndicator(
                                        color = Amber500,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = when (backupStatus.phase) {
                                            BackupSyncPhase.SYNCED, BackupSyncPhase.RESTORED -> Icons.Rounded.CloudDone
                                            else -> Icons.Rounded.CloudSync
                                        },
                                        contentDescription = "حالة حفظ الإعدادات",
                                        tint = Amber500,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "حفظ الإعدادات تلقائياً بعد التحديث",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${backupStatus.messageAr} • ${backupStatus.formattedLastSync}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    uiScope.launch {
                                        val res = SettingsBackupManager.backupNow(context)
                                        res.onSuccess {
                                            onFeedback("تم حفظ جميع إعداداتك سحابياً بنجاح.")
                                        }.onFailure { err ->
                                            onFeedback(err.message ?: "تعذّر الحفظ السحابي حالياً، لكن إعداداتك محفوظة على جهازك.")
                                        }
                                    }
                                },
                                enabled = !isSyncing,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Sapphire900,
                                    contentColor = Amber500
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("prayer_backup_now_btn")
                            ) {
                                Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("حفظ الآن", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    uiScope.launch {
                                        val res = SettingsBackupManager.restoreNow(context)
                                        res.onSuccess {
                                            settings = PrayerPrefs.load(context)
                                            onFeedback("تمت استعادة إعداداتك وتنبيهاتك بنجاح.")
                                        }.onFailure { err ->
                                            onFeedback(err.message ?: "لا توجد نسخة سحابية متاحة حالياً.")
                                        }
                                    }
                                },
                                enabled = !isSyncing,
                                border = BorderStroke(1.dp, Teal600.copy(alpha = 0.65f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Teal600),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("prayer_restore_now_btn")
                            ) {
                                Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("استعادة الإعدادات", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCitySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCitySheet = false },
            sheetState = sheetState
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                Text(
                    text = "اختر المدينة لحساب مواقيت الصلاة",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(IslamicCities.all, key = { it.id }) { city ->
                        val selected = !settings.useCustomLocation && settings.cityId == city.id
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) Sapphire800 else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    updateSettings(
                                        settings.copy(
                                            cityId = city.id,
                                            useCustomLocation = false,
                                            method = city.defaultMethod
                                        )
                                    )
                                    showCitySheet = false
                                    onFeedback("تم اختيار مدينة ${city.nameAr}.")
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = city.nameAr,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Amber500 else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = city.countryAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (selected) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Amber500)
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }

    if (showVoiceSheet) {
        AdhanVoicePickerSheet(
            selectedRegularId = settings.adhanVoiceId,
            selectedFajrId = settings.fajrAdhanVoiceId,
            initialFajrTab = openFajrVoiceTab,
            onSelectRegular = { voice -> updateSettings(settings.copy(adhanVoiceId = voice.id)) },
            onSelectFajr = { voice -> updateSettings(settings.copy(fajrAdhanVoiceId = voice.id)) },
            onFeedback = onFeedback,
            onDismiss = { showVoiceSheet = false }
        )
    }
}

@Composable
private fun LiveAdhanHeroArc(
    settings: PrayerSettings,
    timeFmt: SimpleDateFormat
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val nextPrayer = remember(nowMillis / 1000L, settings.effectiveLat, settings.effectiveLng, settings.method) {
        PrayerTimesCalculator.nextObligatoryPrayer(nowMillis, settings.effectiveLat, settings.effectiveLng, settings.method)
    }

    val todayTimes = remember(nowMillis / 60_000L, settings.effectiveLat, settings.effectiveLng, settings.method) {
        PrayerTimesCalculator.calculate(settings.effectiveLat, settings.effectiveLng, settings.method)
    }

    // Estimate progress arc between previous prayer and next prayer
    val progressRatio = remember(nowMillis / 5000L, nextPrayer.type, todayTimes) {
        val obligatory = listOf(PrayerType.FAJR, PrayerType.DHUHR, PrayerType.ASR, PrayerType.MAGHRIB, PrayerType.ISHA)
        val idx = obligatory.indexOf(nextPrayer.type)
        val prevTime = if (idx > 0) todayTimes.timeFor(obligatory[idx - 1]) else nextPrayer.triggerMillis - 6 * 3600_000L
        val span = (nextPrayer.triggerMillis - prevTime).coerceAtLeast(1L)
        val elapsed = (nowMillis - prevTime).coerceIn(0L, span)
        (elapsed.toFloat() / span.toFloat()).coerceIn(0.05f, 1f)
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Black.copy(alpha = 0.28f),
        border = BorderStroke(1.dp, Amber500.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Circular Progress Arc Ring
            Box(
                modifier = Modifier.size(96.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 9.dp.toPx()
                    drawArc(
                        color = Color.White.copy(alpha = 0.16f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Amber500,
                        startAngle = -90f,
                        sweepAngle = 360f * progressRatio,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "المتبقي",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 10.sp
                    )
                    Text(
                        text = formatCountdown(nextPrayer.remainingMillis),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Amber500
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AnimatedAdhanBell(size = 16.dp, tint = Amber500, active = nextPrayer.remainingMillis <= 30 * 60_000L)
                    Text("الصلاة القادمة", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                }
                Text(
                    text = nextPrayer.type.labelAr,
                    fontFamily = AmiriFontFamily,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Amber500,
                    maxLines = 1
                )
                Text(
                    text = "${timeFmt.format(Date(nextPrayer.triggerMillis))} • ${settings.locationLabelAr}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AdhkarToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    timeBadge: String? = null,
    onPickTime: (() -> Unit)? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(icon, contentDescription = null, tint = Teal600, modifier = Modifier.size(20.dp))
            Column {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (timeBadge != null && onPickTime != null) {
            Surface(
                onClick = onPickTime,
                shape = RoundedCornerShape(10.dp),
                color = Amber500.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, Amber600.copy(alpha = 0.5f)),
                modifier = Modifier.padding(end = 6.dp).heightIn(min = 48.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text(timeBadge, style = MaterialTheme.typography.labelSmall, color = Amber600, fontWeight = FontWeight.Bold)
                }
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Sapphire800)
        )
    }
}

private fun prayerPeriodIcon(type: PrayerType): ImageVector = when (type) {
    PrayerType.FAJR -> Icons.Rounded.WbTwilight
    PrayerType.SUNRISE -> Icons.Rounded.WbSunny
    PrayerType.DHUHR -> Icons.Rounded.WbSunny
    PrayerType.ASR -> Icons.Rounded.Schedule
    PrayerType.MAGHRIB -> Icons.Rounded.NightsStay
    PrayerType.ISHA -> Icons.Rounded.Bedtime
}

@SuppressLint("MissingPermission")
private fun readLastKnownCoords(context: Context): Pair<Double, Double>? = runCatching {
    val lm = context.getSystemService(LocationManager::class.java) ?: return null
    val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
    val best = providers
        .mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
        .maxByOrNull { it.time }
    best?.let { it.latitude to it.longitude }
}.getOrNull()

fun formatCountdown(millis: Long): String {
    val totalSec = (millis / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}
