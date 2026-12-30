package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.components.AnimatedAdhanBell
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.runtime.collectAsState
import com.example.prayer.AdhanAudioManager
import com.example.prayer.AdhanVoices
import com.example.ui.components.AdhanVoicePickerSheet
import com.example.prayer.AdhanAlarmScheduler
import com.example.prayer.AdhanNotifier
import com.example.prayer.CalculationMethod
import com.example.prayer.IslamicCities
import com.example.prayer.PrayerPrefs
import com.example.prayer.PrayerSettings
import com.example.prayer.PrayerTimesCalculator
import com.example.prayer.PrayerType
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600
import kotlinx.coroutines.delay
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
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showCitySheet by remember { mutableStateOf(false) }
    var showVoiceSheet by remember { mutableStateOf(false) }
    var openFajrVoiceTab by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasNotifPermission by remember { mutableStateOf(AdhanNotifier.hasNotificationPermission(context)) }
    var fullScreenReady by remember { mutableStateOf(AdhanAlarmScheduler.canUseFullScreenIntent(context)) }
    var exactAlarmReady by remember { mutableStateOf(AdhanAlarmScheduler.canScheduleExactAlarms(context)) }
    val playingVoiceId by AdhanAudioManager.playingVoiceId.collectAsState()

    DisposableEffect(lifecycleOwner, context) {
        val obs = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotifPermission = AdhanNotifier.hasNotificationPermission(context)
                fullScreenReady = AdhanAlarmScheduler.canUseFullScreenIntent(context)
                exactAlarmReady = AdhanAlarmScheduler.canScheduleExactAlarms(context)
                AdhanAlarmScheduler.rescheduleAll(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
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
            onFeedback("تم تفعيل إشعارات الأذان والأذكار التلقائية.")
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

    val todayTimes = remember(nowMillis / 60_000L, settings.effectiveLat, settings.effectiveLng, settings.method) {
        PrayerTimesCalculator.calculate(
            latitude = settings.effectiveLat,
            longitude = settings.effectiveLng,
            method = settings.method
        )
    }

    val nextPrayer = remember(nowMillis / 1_000L, settings.effectiveLat, settings.effectiveLng, settings.method) {
        PrayerTimesCalculator.nextObligatoryPrayer(
            nowMillis = nowMillis,
            latitude = settings.effectiveLat,
            longitude = settings.effectiveLng,
            method = settings.method
        )
    }

    val timeFmt = remember { SimpleDateFormat("hh:mm a", Locale.forLanguageTag("ar")) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Next Prayer Hero Countdown Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Sapphire900,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .background(Brush.linearGradient(listOf(Sapphire900, Sapphire800)))
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = Amber500,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = settings.locationLabelAr,
                                    color = Color.White.copy(alpha = 0.9f),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Surface(
                                color = Amber500.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, Amber500.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = settings.method.labelAr,
                                    color = Amber500,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "الصلاة القادمة",
                            color = Color.White.copy(alpha = 0.72f),
                            style = MaterialTheme.typography.labelMedium
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = nextPrayer.type.labelAr,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Amber500
                                )
                                Text(
                                    text = timeFmt.format(Date(nextPrayer.triggerMillis)),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "المتبقي",
                                    color = Color.White.copy(alpha = 0.7f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text(
                                    text = formatCountdown(nextPrayer.remainingMillis),
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { showCitySheet = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Amber500,
                                    contentColor = Sapphire900
                                ),
                                modifier = Modifier.weight(1f).testTag("choose_city_btn")
                            ) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تغيير المدينة", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    val hasFine = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.ACCESS_FINE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED
                                    val hasCoarse = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED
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
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                modifier = Modifier.testTag("gps_location_btn")
                            ) {
                                Icon(Icons.Rounded.MyLocation, contentDescription = "تحديد موقعي", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("GPS")
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onOpenQibla,
                            border = BorderStroke(1.dp, Amber500.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Amber500),
                            modifier = Modifier.fillMaxWidth().testTag("open_qibla_from_prayer_btn")
                        ) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("فتح بوصلة القبلة المباشرة", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Full-Screen Lock-Screen Adhan Readiness Card
            item {
                val allReady = hasNotifPermission && fullScreenReady && exactAlarmReady
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (allReady) SuccessGreen.copy(alpha = 0.1f) else Amber500.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, if (allReady) SuccessGreen.copy(alpha = 0.45f) else Amber600.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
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
                                    text = if (allReady) "شاشة الأذان الكاملة جاهزة وتعمل تلقائياً" else "تفعيل شاشة الأذان الكاملة فوق قفل الهاتف",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (allReady) "سيضيء الهاتف وتظهر شاشة الأذان الكاملة فور دخول وقت الصلاة." else "فعّل الأذونات التالية ليظهر الأذان على كامل الشاشة حتى عند قفل الهاتف.",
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
                                Text("السماح بإشعارات الأذان", fontWeight = FontWeight.Bold)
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
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Sapphire900),
                                modifier = Modifier.fillMaxWidth().testTag("grant_exact_alarm_btn")
                            ) {
                                Text("تفعيل دقة موعد المنبه (في الثانية تماماً)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Calculation Method Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

            // Daily Prayer Times & Per-Prayer Adhan Switches
            item {
                Text(
                    text = "مواقيت اليوم وتنبيه الأذان",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            items(PrayerType.entries) { type ->
                val timeMillis = todayTimes.timeFor(type)
                val isNext = type == nextPrayer.type
                val enabled = settings.isPrayerEnabled(type)

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isNext) Sapphire800.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        if (isNext) 1.5.dp else 1.dp,
                        if (isNext) Amber600 else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (isNext) Sapphire800 else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (type.isObligatory && enabled) Icons.Rounded.NotificationsActive else if (type.isObligatory) Icons.Rounded.NotificationsOff else Icons.Rounded.Schedule,
                                    contentDescription = type.labelAr,
                                    tint = if (isNext) Amber500 else Teal600,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = type.labelAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = timeFmt.format(Date(timeMillis)),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Teal600,
                                    fontWeight = FontWeight.SemiBold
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
                                    checkedThumbColor = Amber500,
                                    checkedTrackColor = Sapphire800
                                )
                            )
                        } else {
                            Text(
                                text = "للعلم",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Real Sheikh Adhan Voice Selector & Test Card
            item {
                val regularVoice = remember(settings.adhanVoiceId) { AdhanVoices.byId(settings.adhanVoiceId) }
                val fajrVoice = remember(settings.fajrAdhanVoiceId) { AdhanVoices.byId(settings.fajrAdhanVoiceId) }
                val regularCached = remember(regularVoice.id) { AdhanAudioManager.isDownloaded(context, regularVoice.id) }
                val fajrCached = remember(fajrVoice.id) { AdhanAudioManager.isDownloaded(context, fajrVoice.id) }
                val isTestPlaying = playingVoiceId != null

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, Amber600.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = Amber600)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("تشغيل الأذان بصوت المشايخ", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text(
                                        "أذان حقيقي مسجل من الحرمين وكبار القرّاء (${AdhanVoices.all.size} صوتاً)",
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

                        // Regular Prayer Muezzin Row
                        Surface(
                            onClick = {
                                openFajrVoiceTab = false
                                showVoiceSheet = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth().testTag("pick_regular_adhan_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("مؤذن الصلوات (الظهر • العصر • المغرب • العشاء)", style = MaterialTheme.typography.labelSmall, color = Teal600, fontWeight = FontWeight.Bold)
                                    Text(regularVoice.nameAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        text = if (regularCached) "${regularVoice.mosqueOrCountryAr} • محفوظ أوفلاين" else regularVoice.mosqueOrCountryAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (regularCached) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text("تغيير", style = MaterialTheme.typography.labelLarge, color = Amber600, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Fajr Prayer Muezzin Row
                        Surface(
                            onClick = {
                                openFajrVoiceTab = true
                                showVoiceSheet = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = Amber500.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, Amber600.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth().testTag("pick_fajr_adhan_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("مؤذن صلاة الفجر (الصلاة خير من النوم)", style = MaterialTheme.typography.labelSmall, color = Amber600, fontWeight = FontWeight.Bold)
                                    Text(fajrVoice.nameAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        text = if (fajrCached) "${fajrVoice.mosqueOrCountryAr} • محفوظ أوفلاين" else fajrVoice.mosqueOrCountryAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (fajrCached) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text("تغيير", style = MaterialTheme.typography.labelLarge, color = Amber600, fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    if (isTestPlaying) {
                                        AdhanAudioManager.stop()
                                        onFeedback("تم إيقاف الأذان.")
                                    } else {
                                        AdhanNotifier.triggerTestAdhan(context, nextPrayer.type)
                                        onFeedback("جاري عرض شاشة الأذان الكاملة...")
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isTestPlaying) Amber600 else Sapphire800,
                                    contentColor = if (isTestPlaying) Sapphire900 else Amber500
                                ),
                                modifier = Modifier.weight(1f).testTag("test_adhan_btn")
                            ) {
                                Icon(
                                    imageVector = if (isTestPlaying) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (isTestPlaying) "إيقاف الأذان" else "تجربة شاشة الأذان الكاملة",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Automatic Adhkar Reminders Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, Teal600.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Spa, contentDescription = null, tint = Teal600)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "الأذكار والتذكير التلقائي",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Switch(
                                checked = settings.autoAdhkarEnabled,
                                onCheckedChange = { updateSettings(settings.copy(autoAdhkarEnabled = it)) },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Teal600)
                            )
                        }

                        Text(
                            text = "تكرار التذكير بذكر الله تلقائياً:",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(PrayerPrefs.supportedIntervals) { min ->
                                val label = when (min) {
                                    60 -> "كل ساعة"
                                    120 -> "كل ساعتين"
                                    240 -> "كل 4 ساعات"
                                    else -> "كل $min د"
                                }
                                val sel = settings.adhkarIntervalMinutes == min
                                FilterChip(
                                    selected = sel,
                                    enabled = settings.autoAdhkarEnabled,
                                    onClick = { updateSettings(settings.copy(adhkarIntervalMinutes = min)) },
                                    label = { Text(label, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Teal600,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("أذكار الصباح (7:00 ص)", style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = settings.morningAdhkarEnabled,
                                onCheckedChange = { updateSettings(settings.copy(morningAdhkarEnabled = it)) }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("أذكار المساء (5:00 م)", style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = settings.eveningAdhkarEnabled,
                                onCheckedChange = { updateSettings(settings.copy(eveningAdhkarEnabled = it)) }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("نطق الذكر صوتياً عند التذكير", style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = settings.speakAdhkarVoice,
                                onCheckedChange = { updateSettings(settings.copy(speakAdhkarVoice = it)) }
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                AdhanNotifier.triggerTestDhikr(context)
                                onFeedback("تم تشغيل تذكير ذكر عشوائي.")
                            },
                            border = BorderStroke(1.dp, Teal600),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Teal600),
                            modifier = Modifier.fillMaxWidth().testTag("test_dhikr_btn")
                        ) {
                            Icon(Icons.Rounded.Alarm, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("سماع وتجربة ذكر تلقائي الآن", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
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
