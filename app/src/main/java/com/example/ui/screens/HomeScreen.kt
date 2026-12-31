package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.ImportContacts
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AcademyProfile
import com.example.data.AppRoles
import com.example.data.BuiltInQuranContent
import com.example.data.Course
import com.example.data.CourseEnrollment
import com.example.data.DailyIbadahTrackerPrefs
import com.example.data.DailySunnahCatalog
import com.example.data.GalleryPhoto
import com.example.data.InteractiveExam
import com.example.data.MushafPreferences
import com.example.data.Teacher
import com.example.data.VideoLesson
import com.example.prayer.AdhanAudioManager
import com.example.prayer.AdhanNotifier
import com.example.prayer.AdhanVoices
import com.example.prayer.AdhkarAudioCatalog
import com.example.prayer.AdhkarAudioManager
import com.example.prayer.PrayerPrefs
import com.example.prayer.PrayerTimesCalculator
import com.example.prayer.PrayerType
import com.example.ui.components.AcademyMediaImage
import com.example.ui.components.AnimatedAdhanBell
import com.example.ui.components.AnimatedAudioBars
import com.example.ui.components.AnimatedCrescentGlow
import com.example.ui.components.AnimatedSparkleIcon
import com.example.ui.components.AnnouncementTicker
import com.example.ui.components.DailyAyahCatalog
import com.example.ui.components.FloatingGoldenStars
import com.example.ui.components.HijriDateHelper
import com.example.ui.components.IslamicGeometricOverlay
import com.example.ui.components.KhatmTrackerPrefs
import com.example.ui.components.PoweredByWhatsAppFooter
import com.example.ui.components.TopSectionHeader
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CrimsonLive
import com.example.ui.theme.ParchmentCard
import com.example.ui.theme.Sapphire600
import com.example.ui.theme.Sapphire700
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class HubTile(
    val title: String,
    val icon: ImageVector,
    val accent: Color,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    profile: AcademyProfile?,
    teachers: List<Teacher>,
    courses: List<Course>,
    videos: List<VideoLesson>,
    gallery: List<GalleryPhoto>,
    exams: List<InteractiveExam>,
    enrollments: List<CourseEnrollment>,
    userRole: String,
    userDisplayName: String,
    userEmail: String?,
    isBusy: Boolean,
    onOpenAccount: () -> Unit,
    onSeedStarter: () -> Unit,
    onQuickRename: () -> Unit,
    onEditProfile: () -> Unit,
    onNavigateCourses: () -> Unit,
    onNavigateTeachers: () -> Unit,
    onNavigateExams: () -> Unit,
    onNavigateDashboard: () -> Unit,
    onOpenVideo: (VideoLesson) -> Unit,
    onStartExam: (InteractiveExam) -> Unit,
    onRedeemCourse: (Course) -> Unit,
    onOpenAiAssistant: () -> Unit = {},
    onAskAiAboutAyah: (surahName: String, ayahNumber: Int, ayahText: String) -> Unit = { _, _, _ -> },
    onOpenQuran: () -> Unit = {},
    onOpenQuranSurah: (Int) -> Unit = { onOpenQuran() },
    onOpenAdhkar: () -> Unit = {},
    onOpenPrayerAndAdhan: () -> Unit = {},
    onOpenQibla: () -> Unit = {},
    onOpenLessons: () -> Unit = {},
    onOpenLibraryTab: (Int) -> Unit = {},
    onOpenToolsTab: (Int) -> Unit = {},
    onOpenSacredMonths: (Int) -> Unit = {},
    onOpenForum: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    var prayerSettings by remember(context) { mutableStateOf(PrayerPrefs.load(context)) }
    var khatmState by remember(context) { mutableStateOf(MushafPreferences.getKhatmah(context)) }
    var mushafBookmarks by remember(context) { mutableStateOf(MushafPreferences.getColoredBookmarks(context)) }
    var ibadahState by remember(context) { mutableStateOf(DailyIbadahTrackerPrefs.load(context)) }
    var resumeTick by remember { mutableLongStateOf(System.currentTimeMillis()) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                prayerSettings = PrayerPrefs.load(context)
                khatmState = MushafPreferences.getKhatmah(context)
                mushafBookmarks = MushafPreferences.getColoredBookmarks(context)
                ibadahState = DailyIbadahTrackerPrefs.load(context)
                resumeTick = System.currentTimeMillis()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val hijriDate = remember(resumeTick / 60_000L) { HijriDateHelper.formatTodayHijri(resumeTick) }
    val gregorianDate = remember(resumeTick / 60_000L) { HijriDateHelper.formatTodayGregorian(resumeTick) }
    val dailyAyah = remember(resumeTick / 60_000L) { DailyAyahCatalog.ayahOfDay(resumeTick) }
    val timeFmt = remember { SimpleDateFormat("hh:mm", Locale.US) }

    val nextPrayerInfo = remember(resumeTick / 60_000L, prayerSettings) {
        PrayerTimesCalculator.nextObligatoryPrayer(
            resumeTick,
            prayerSettings.effectiveLat,
            prayerSettings.effectiveLng,
            prayerSettings.method
        )
    }

    val isStaff = userRole == AppRoles.ROLE_OWNER || userRole == AppRoles.ROLE_ADMIN
    val academyName = profile?.name?.takeIf { it.isNotBlank() } ?: "نور القرآن"
    val userInitial = userDisplayName.trim().firstOrNull()?.uppercase()
        ?: userEmail?.trim()?.firstOrNull()?.uppercase()
        ?: "م"
    val liveChannels = remember(videos) {
        videos.filter { it.mediaKind == "live" }.ifEmpty { BuiltInQuranContent.liveChannels }
    }
    val unlockedCourseIds = remember(enrollments) { enrollments.map { it.courseId }.toSet() }
    val playingAdhanVoiceId by AdhanAudioManager.playingVoiceId.collectAsState()
    val playingRadioId by AdhkarAudioManager.playingTrackId.collectAsState()
    val isRadioBuffering by AdhkarAudioManager.isBuffering.collectAsState()

    val lapisIconAccent = if (isDark) Color(0xFFB5C7EC) else Sapphire700
    val bronzeIconAccent = if (isDark) Color(0xFFD9A679) else Teal600
    val goldIconAccent = if (isDark) Amber500 else Amber600

    val worshipTiles = remember(onOpenLibraryTab, onOpenToolsTab, lapisIconAccent, bronzeIconAccent, goldIconAccent) {
        listOf(
            HubTile("أسماء الله", Icons.Rounded.Favorite, goldIconAccent, "hub_names") { onOpenLibraryTab(0) },
            HubTile("الصلاة", Icons.Rounded.SelfImprovement, lapisIconAccent, "hub_prayer_guide") { onOpenLibraryTab(4) },
            HubTile("الرقية", Icons.Rounded.Shield, bronzeIconAccent, "hub_ruqyah") { onOpenLibraryTab(2) },
            HubTile("الدعاء", Icons.Rounded.VolunteerActivism, goldIconAccent, "hub_duas") { onOpenToolsTab(7) }
        )
    }

    val knowledgeTiles = remember(onOpenLibraryTab, onOpenToolsTab, lapisIconAccent, bronzeIconAccent, goldIconAccent) {
        listOf(
            HubTile("الأحاديث", Icons.Rounded.AutoStories, lapisIconAccent, "hub_hadith") { onOpenLibraryTab(1) },
            HubTile("القصص", Icons.Rounded.ImportContacts, bronzeIconAccent, "hub_stories") { onOpenLibraryTab(3) },
            HubTile("الفوائت", Icons.Rounded.HistoryEdu, goldIconAccent, "hub_missed") { onOpenToolsTab(5) },
            HubTile("الحج والعمرة", Icons.Rounded.FlightTakeoff, lapisIconAccent, "hub_hajj") { onOpenToolsTab(6) }
        )
    }

    val utilityTiles = remember(onOpenToolsTab, lapisIconAccent, bronzeIconAccent, goldIconAccent) {
        listOf(
            HubTile("الزكاة", Icons.Rounded.Calculate, bronzeIconAccent, "hub_zakat") { onOpenToolsTab(0) },
            HubTile("التقويم", Icons.Rounded.CalendarMonth, goldIconAccent, "hub_calendar") { onOpenToolsTab(1) },
            HubTile("المساجد", Icons.Rounded.Mosque, lapisIconAccent, "hub_mosques") { onOpenToolsTab(2) },
            HubTile("المواريث", Icons.Rounded.Balance, bronzeIconAccent, "hub_inheritance") { onOpenToolsTab(3) }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Live Now-Playing Adhan Alert Banner
        val activeAdhanId = playingAdhanVoiceId
        if (activeAdhanId != null) {
            item {
                val activeVoice = remember(activeAdhanId) { AdhanVoices.byId(activeAdhanId) }
                Surface(
                    onClick = { AdhanNotifier.openFullScreenAdhan(context, nextPrayerInfo.type) },
                    color = Amber500,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_live_adhan_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AnimatedAudioBars(color = Sapphire900, barWidth = 3.5.dp, maxHeight = 22.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "يُرفع الأذان الآن • اضغط للشاشة الكاملة",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Sapphire900
                            )
                            Text(
                                "${activeVoice.nameAr} — ${activeVoice.mosqueOrCountryAr}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Sapphire900.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            onClick = { AdhanAudioManager.stop() },
                            shape = RoundedCornerShape(50),
                            color = Sapphire900,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Stop,
                                    contentDescription = "إيقاف الأذان",
                                    tint = Amber500,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    "إيقاف",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 1. Full-Bleed Architectural Sanctuary Hero (Andalusian Midnight Lapis & Brass)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            ) {
                val previewHero = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_sanctuary_hero)
                } else null
                AsyncImage(
                    model = R.drawable.img_sanctuary_hero,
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
                                    Sapphire900.copy(alpha = 0.42f),
                                    Sapphire900.copy(alpha = 0.90f)
                                )
                            )
                        )
                )
                FloatingGoldenStars(modifier = Modifier.matchParentSize())

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp)
                        .align(Alignment.Center)
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Minimal Refined Top Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AnimatedCrescentGlow(size = 20.dp, tint = Amber500)
                                Text(
                                    text = academyName,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Amber500,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = if (isStaff) Modifier.clickable { onQuickRename() } else Modifier
                                )
                                if (isStaff) {
                                    Icon(
                                        Icons.Rounded.Edit,
                                        contentDescription = "تعديل الاسم",
                                        tint = Amber500.copy(alpha = 0.85f),
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { onQuickRename() }
                                    )
                                }
                            }
                            Text(
                                text = "$hijriDate • $gregorianDate",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.86f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            onClick = onOpenAccount,
                            shape = CircleShape,
                            color = Sapphire900.copy(alpha = 0.55f),
                            border = BorderStroke(1.2.dp, Amber500.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("home_account_avatar_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Amber500),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        userInitial,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Sapphire900
                                    )
                                }
                                Text(
                                    "حسابي",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Centered Frosted Next Prayer Sanctuary & Sleek 5-Prayer Ribbon
                    LiveNextPrayerAndTimelineSection(
                        prayerSettings = prayerSettings,
                        timeFmt = timeFmt,
                        onOpenPrayerAndAdhan = onOpenPrayerAndAdhan
                    )
                }
            }
        }

        // Optional Announcement Ticker
        profile?.announcementText?.takeIf { it.isNotBlank() }?.let { ann ->
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp)
                        .padding(horizontal = 16.dp)
                ) {
                    AnnouncementTicker(text = ann)
                }
            }
        }

        // 2. Asymmetric Bento Hero Duo — Centerpiece Mushaf & Khatm + Adhan & Qibla Pair
        item {
            Spacer(modifier = Modifier.height(18.dp))
            val pct = khatmState.progressFraction
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .padding(horizontal = 16.dp)
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Large Start Card — Midnight Lapis Mushaf & Khatm Sanctuary
                Surface(
                    onClick = onOpenQuran,
                    shape = RoundedCornerShape(26.dp),
                    color = Sapphire900,
                    border = BorderStroke(1.dp, Amber500.copy(alpha = 0.42f)),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .weight(1.32f)
                        .fillMaxHeight()
                        .testTag("home_khatm_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(Sapphire900, Sapphire800, Sapphire700)
                                )
                            )
                    ) {
                        IslamicGeometricOverlay(
                            color = Amber500,
                            alpha = 0.08f,
                            modifier = Modifier.matchParentSize()
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(15.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = onOpenQuran)
                                        .testTag("hub_quran"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Amber500.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.MenuBook,
                                            contentDescription = "المصحف المدني",
                                            tint = Amber500,
                                            modifier = Modifier.size(23.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.White.copy(alpha = 0.12f),
                                        border = BorderStroke(0.8.dp, Amber500.copy(alpha = 0.45f))
                                    ) {
                                        Text(
                                            "${khatmState.percentInt}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Amber500,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        "المصحف المدني",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 23.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "ص ${khatmState.currentPage} / 604 • الجزء ${khatmState.estimatedJuz}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Amber500.copy(alpha = 0.92f),
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "ورد اليوم: ${khatmState.pagesReadToday} / ${khatmState.dailyGoalPages} ص",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.72f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                LinearProgressIndicator(
                                    progress = { pct },
                                    color = Amber500,
                                    trackColor = Color.White.copy(alpha = 0.16f),
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    IconButton(
                                        onClick = {
                                            val next = (khatmState.currentPage - 1).coerceAtLeast(1)
                                            khatmState = MushafPreferences.recordKhatmahPageRead(context, next)
                                            KhatmTrackerPrefs.savePage(context, next)
                                            if (khatmState.currentPage != next) {
                                                khatmState = khatmState.copy(currentPage = next)
                                            }
                                        },
                                        modifier = Modifier.testTag("home_khatm_prev")
                                    ) {
                                        Icon(
                                            Icons.Rounded.Remove,
                                            contentDescription = "صفحة سابقة",
                                            tint = Color.White.copy(alpha = 0.9f),
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }

                                    Text(
                                        if (khatmState.completedCount > 0) "${khatmState.completedCount} ختمة" else "ختمة نشطة",
                                        fontSize = 10.5.sp,
                                        color = Color.White.copy(alpha = 0.74f),
                                        maxLines = 1
                                    )

                                    IconButton(
                                        onClick = {
                                            val next = (khatmState.currentPage + 1).coerceAtMost(604)
                                            khatmState = MushafPreferences.recordKhatmahPageRead(context, next)
                                            KhatmTrackerPrefs.savePage(context, next)
                                        },
                                        modifier = Modifier.testTag("home_khatm_next")
                                    ) {
                                        Icon(
                                            Icons.Rounded.Add,
                                            contentDescription = "صفحة تالية",
                                            tint = Amber500,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }

                                Button(
                                    onClick = onOpenQuran,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Amber500,
                                        contentColor = Sapphire900
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("home_continue_mushaf_btn")
                                ) {
                                    Text(
                                        "واصل القراءة",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // End Stacked Pair — Calm Alabaster Adhan & Qibla Cards
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BentoActionCard(
                        title = "الأذان والمواقيت",
                        subtitle = nextPrayerInfo.type.labelAr + " • " + timeFmt.format(Date(nextPrayerInfo.triggerMillis)),
                        icon = Icons.Rounded.NotificationsActive,
                        accent = bronzeIconAccent,
                        onClick = onOpenPrayerAndAdhan,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("hub_adhan")
                    )
                    BentoActionCard(
                        title = "اتجاه القبلة",
                        subtitle = "بوصلة الكعبة بدقة",
                        icon = Icons.Rounded.Explore,
                        accent = goldIconAccent,
                        onClick = onOpenQibla,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("hub_qibla")
                    )
                }
            }
        }

        // 3. Quick Signature Actions Trio (Adhkar • AI Assistant • Religious Forum)
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Adhkar (Burnished Bronze tint)
                Surface(
                    onClick = onOpenAdhkar,
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, bronzeIconAccent.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 78.dp)
                        .testTag("hub_adhkar")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Spa,
                            contentDescription = "الأذكار",
                            tint = bronzeIconAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            "الأذكار",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // AI Assistant (Midnight Lapis)
                Surface(
                    onClick = onOpenAiAssistant,
                    shape = RoundedCornerShape(18.dp),
                    color = Sapphire800,
                    border = BorderStroke(1.dp, Amber500.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1.1f)
                        .heightIn(min = 78.dp)
                        .testTag("home_ai_card")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AnimatedSparkleIcon(size = 22.dp, tint = Amber500)
                        Text(
                            "المساعد الذكي",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Amber500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Religious Forum & Ask the Sheikh (Warm Gold-Bordered Alabaster)
                Surface(
                    onClick = onOpenForum,
                    shape = RoundedCornerShape(18.dp),
                    color = if (isDark) MaterialTheme.colorScheme.surface else ParchmentCard,
                    border = BorderStroke(1.dp, Amber600.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 78.dp)
                        .testTag("home_forum_card")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Forum,
                            contentDescription = "المنتدى واسأل الشيخ",
                            tint = goldIconAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            "اسأل الشيخ",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 4. Compact «عبادتك اليوم» Daily Worship Tracker
        item {
            Spacer(modifier = Modifier.height(18.dp))
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                "عبادتك اليوم",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "أتممت ${ibadahState.completedCount} من ${ibadahState.totalCount} مهام يومية",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Amber500.copy(alpha = 0.16f),
                            border = BorderStroke(0.8.dp, Amber600.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = goldIconAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    "${ibadahState.streakDays} يوم",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = goldIconAccent
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { ibadahState.progress },
                        color = SuccessGreen,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DailyIbadahTrackerPrefs.obligatoryPrayers.forEach { p ->
                            val done = p.key in ibadahState.prayedSet
                            Surface(
                                onClick = {
                                    val next = ibadahState.prayedSet.toMutableSet().apply {
                                        if (!add(p.key)) remove(p.key)
                                    }
                                    ibadahState = DailyIbadahTrackerPrefs.save(context, ibadahState.copy(prayedSet = next))
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (done) SuccessGreen.copy(alpha = if (isDark) 0.24f else 0.12f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, if (done) SuccessGreen.copy(alpha = 0.75f) else Color.Transparent),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 50.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = p.labelAr,
                                        tint = if (done) {
                                            if (isDark) Color(0xFF8FB8EC) else SuccessGreen
                                        } else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f),
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Text(
                                        p.labelAr,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (done) {
                                            if (isDark) Color(0xFF8FB8EC) else SuccessGreen
                                        } else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IbadahHabitPill("أذكار الصباح", ibadahState.morningAdhkarDone, Modifier.weight(1f)) {
                            ibadahState = DailyIbadahTrackerPrefs.save(context, ibadahState.copy(morningAdhkarDone = !ibadahState.morningAdhkarDone))
                        }
                        IbadahHabitPill("أذكار المساء", ibadahState.eveningAdhkarDone, Modifier.weight(1f)) {
                            ibadahState = DailyIbadahTrackerPrefs.save(context, ibadahState.copy(eveningAdhkarDone = !ibadahState.eveningAdhkarDone))
                        }
                        IbadahHabitPill("ورد القرآن", ibadahState.quranWardDone, Modifier.weight(1f)) {
                            ibadahState = DailyIbadahTrackerPrefs.save(context, ibadahState.copy(quranWardDone = !ibadahState.quranWardDone))
                        }
                    }
                }
            }
        }

        // 5. Museum-Grade «آية اليوم» Double-Bordered Parchment Card
        item {
            Spacer(modifier = Modifier.height(18.dp))
            val parchmentBg = if (isDark) MaterialTheme.colorScheme.surface else ParchmentCard
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = parchmentBg,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .padding(horizontal = 16.dp)
            ) {
                // Inner delicate antique-brass manuscript hairline frame
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Transparent,
                    border = BorderStroke(0.9.dp, Amber600.copy(alpha = if (isDark) 0.36f else 0.30f)),
                    modifier = Modifier.padding(8.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        IslamicGeometricOverlay(
                            color = Amber600,
                            alpha = if (isDark) 0.05f else 0.04f,
                            modifier = Modifier.matchParentSize()
                        )
                        Column(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Top illuminated eyebrow
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HorizontalDivider(
                                    modifier = Modifier.width(24.dp),
                                    color = Amber600.copy(alpha = 0.45f)
                                )
                                Text(
                                    "آية اليوم • ${dailyAyah.surahNameAr} (${dailyAyah.ayahNumber})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = goldIconAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                HorizontalDivider(
                                    modifier = Modifier.width(24.dp),
                                    color = Amber600.copy(alpha = 0.45f)
                                )
                            }

                            Text(
                                text = "﴿ ${dailyAyah.textUthmani} ﴾",
                                fontFamily = AmiriQuranFontFamily,
                                fontSize = 25.sp,
                                lineHeight = 48.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                text = dailyAyah.tafsirShort,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp)
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = { onOpenQuranSurah(dailyAyah.surahNumber) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Sapphire900,
                                        contentColor = Amber500
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text("قراءة السورة", fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                                Surface(
                                    onClick = {
                                        onAskAiAboutAyah(
                                            dailyAyah.surahNameAr,
                                            dailyAyah.ayahNumber,
                                            dailyAyah.textUthmani
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.Transparent,
                                    border = BorderStroke(1.dp, Amber600.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = goldIconAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "تدبّر بالمساعد",
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Saved Mushaf Bookmarks quick ribbon (shown when present)
        if (mushafBookmarks.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(mushafBookmarks.take(5)) { _, bm ->
                        Surface(
                            onClick = { onOpenQuranSurah(bm.surahNumber) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, bm.ribbon.color.copy(alpha = 0.45f)),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Bookmark,
                                    contentDescription = bm.ribbon.labelAr,
                                    tint = bm.ribbon.color,
                                    modifier = Modifier.size(16.dp)
                                )
                                Column {
                                    Text(
                                        bm.surahNameAr.ifBlank { "سورة ${bm.surahNumber}" },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                    Text(
                                        "آية ${bm.ayahNumber} • ص ${bm.pageNumber}",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Categorized «المكتبة والأدوات الإسلامية» — 3 Serene Monochrome-Tinted Rows
        item {
            Spacer(modifier = Modifier.height(22.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "المكتبة والأدوات الإسلامية",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                CategorizedToolRow(label = "العبادة والروحانيات", tiles = worshipTiles)
                CategorizedToolRow(label = "العلم والقرآن", tiles = knowledgeTiles)
                CategorizedToolRow(label = "المراجع والخدمات", tiles = utilityTiles)
            }
        }

        // 7. Blessed Seasons Banner (Midnight Lapis + Brass Overlay)
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Surface(
                onClick = { onOpenSacredMonths(0) },
                shape = RoundedCornerShape(24.dp),
                color = Sapphire900,
                border = BorderStroke(1.dp, Amber500.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .padding(horizontal = 16.dp)
                    .testTag("home_sacred_months_banner")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Sapphire900, Sapphire800)))
                ) {
                    IslamicGeometricOverlay(color = Amber500, alpha = 0.08f, modifier = Modifier.matchParentSize())
                    FloatingGoldenStars(modifier = Modifier.matchParentSize())
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AnimatedCrescentGlow(size = 28.dp, tint = Amber500)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "المواسم المباركة والفضائل",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Amber500
                                )
                                Text(
                                    "رجب • شعبان • رمضان • ذو الحجة والأدعية المأثورة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.82f)
                                )
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(
                                listOf("رجب", "شعبان", "رمضان", "ذو الحجة", "عاشوراء", "السنن")
                            ) { idx, label ->
                                Surface(
                                    onClick = { onOpenSacredMonths(idx) },
                                    shape = RoundedCornerShape(50),
                                    color = if (idx == 2) Amber500 else Color.White.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, Amber500.copy(alpha = 0.45f)),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (idx == 2) Sapphire900 else Color.White,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7b. Live 24/7 Islamic Radios & Reflections (1-Tap Playback)
        item {
            Spacer(modifier = Modifier.height(22.dp))
            TopSectionHeader(
                title = "إذاعات القرآن والذكر 24/7",
                actionLabel = if (playingRadioId != null) "إيقاف" else "الأذكار",
                onActionClick = {
                    if (playingRadioId != null) {
                        AdhkarAudioManager.stop()
                    } else {
                        onOpenAdhkar()
                    }
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.testTag("home_live_radios_row")
            ) {
                itemsIndexed(AdhkarAudioCatalog.liveRadios) { _, radio ->
                    val isActive = playingRadioId == radio.id
                    Surface(
                        onClick = { AdhkarAudioManager.playOrToggle(context, radio) },
                        shape = RoundedCornerShape(18.dp),
                        color = if (isActive) Sapphire900 else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (isActive) Amber500 else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                        ),
                        shadowElevation = if (isActive) 3.dp else 0.dp,
                        modifier = Modifier
                            .width(218.dp)
                            .heightIn(min = 76.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(
                                        if (isActive) Amber500.copy(alpha = 0.18f)
                                        else bronzeIconAccent.copy(alpha = 0.13f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    isActive && isRadioBuffering -> CircularProgressIndicator(
                                        color = Amber500,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    isActive -> AnimatedAudioBars(color = Amber500, barWidth = 3.dp, maxHeight = 20.dp)
                                    else -> Icon(
                                        Icons.Rounded.Radio,
                                        contentDescription = radio.titleAr,
                                        tint = bronzeIconAccent,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = radio.titleAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) Amber500 else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isActive && isRadioBuffering) "جاري الاتصال..."
                                    else if (isActive) "يعمل الآن • اضغط للإيقاف"
                                    else radio.reciterAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isActive) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = if (isActive) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = if (isActive) "إيقاف" else "تشغيل",
                                tint = if (isActive) Amber500 else goldIconAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        // 8. Live Haramain Broadcast 24/7 Rail
        if (liveChannels.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(22.dp))
                TopSectionHeader(
                    title = "بث الحرمين المباشر 24/7",
                    actionLabel = "الدروس",
                    onActionClick = onOpenLessons,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(liveChannels) { _, channel ->
                        Box(
                            modifier = Modifier
                                .width(276.dp)
                                .height(132.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { onOpenVideo(channel) }
                        ) {
                            val previewKaaba = if (LocalInspectionMode.current) {
                                painterResource(R.drawable.img_kaaba_banner)
                            } else null
                            AsyncImage(
                                model = R.drawable.img_kaaba_banner,
                                contentDescription = channel.title,
                                placeholder = previewKaaba,
                                error = previewKaaba,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Sapphire900.copy(alpha = 0.25f),
                                                Sapphire900.copy(alpha = 0.90f)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(shape = RoundedCornerShape(50), color = CrimsonLive) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.LiveTv,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            "مباشر الآن",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        channel.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        Icons.Rounded.PlayCircle,
                                        contentDescription = "مشاهدة",
                                        tint = Amber500,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 9. Courses Carousel
        if (courses.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(22.dp))
                TopSectionHeader(
                    title = "الدورات وحلقات القرآن",
                    actionLabel = "عرض الكل",
                    onActionClick = onNavigateCourses,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(courses.take(8)) { _, course ->
                        val unlocked = (!course.paid && !course.requiresCode) || isStaff || course.id in unlockedCourseIds
                        Surface(
                            onClick = { if (unlocked) onNavigateCourses() else onRedeemCourse(course) },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                            modifier = Modifier.width(220.dp)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(106.dp)
                                ) {
                                    AcademyMediaImage(
                                        imageUrl = course.imageUrl,
                                        imageKey = course.imageKey,
                                        contentDescription = course.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (unlocked) SuccessGreen else Sapphire900,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                if (unlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                                contentDescription = null,
                                                tint = if (unlocked) Color.White else Amber500,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                if (unlocked) "متاح" else "بكود",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        course.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        course.teacherName.ifBlank { "حلقة قرآنية" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = bronzeIconAccent,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 10. Videos Rail
        val nonLiveVideos = videos.filter { it.mediaKind != "live" }
        if (nonLiveVideos.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(22.dp))
                TopSectionHeader(
                    title = "مقاطع وتدبّرات مرئية",
                    actionLabel = "المزيد",
                    onActionClick = onNavigateCourses,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(nonLiveVideos.take(10)) { _, video ->
                        Surface(
                            onClick = { onOpenVideo(video) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                            modifier = Modifier.width(244.dp)
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(66.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                ) {
                                    AcademyMediaImage(
                                        imageUrl = video.thumbnailUrl,
                                        imageKey = video.imageKey,
                                        contentDescription = video.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Sapphire900.copy(alpha = 0.35f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.PlayCircle,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        video.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${video.teacherName.ifBlank { "تلاوة" }} • ${video.durationText.ifBlank { "تلاوة مرئية" }}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = bronzeIconAccent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 11. Interactive Exams Rail
        if (exams.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(22.dp))
                TopSectionHeader(
                    title = "اختبارات القرآن والتجويد",
                    actionLabel = "الكل",
                    onActionClick = onNavigateExams,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(exams.take(6)) { _, exam ->
                        Surface(
                            onClick = { onStartExam(exam) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, Amber600.copy(alpha = 0.42f)),
                            modifier = Modifier.width(214.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Quiz,
                                    contentDescription = null,
                                    tint = goldIconAccent,
                                    modifier = Modifier.size(25.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        exam.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${exam.questions.size} سؤالاً",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = bronzeIconAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 12. Daily Sunnah Card
        item {
            val dailySunnah = remember(resumeTick / 60_000L) { DailySunnahCatalog.sunnahOfDay(resumeTick) }
            Spacer(modifier = Modifier.height(20.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, bronzeIconAccent.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .padding(horizontal = 16.dp)
                    .testTag("home_daily_sunnah_card")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(bronzeIconAccent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Spa,
                            contentDescription = null,
                            tint = bronzeIconAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "سُنة نبوية اليوم: ${dailySunnah.titleAr}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            dailySunnah.descriptionAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            dailySunnah.referenceAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = bronzeIconAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    IconButton(onClick = {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "سُنة اليوم: ${dailySunnah.titleAr}\n${dailySunnah.descriptionAr}\n(${dailySunnah.referenceAr})\n\n— تطبيق نور القرآن"
                            )
                        }
                        runCatching { context.startActivity(Intent.createChooser(send, "مشاركة سُنة اليوم")) }
                    }) {
                        Icon(
                            Icons.Rounded.Share,
                            contentDescription = "مشاركة سنة اليوم",
                            tint = goldIconAccent
                        )
                    }
                }
            }
        }

        // Staff Admin Shortcut
        if (isStaff) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    onClick = onNavigateDashboard,
                    shape = RoundedCornerShape(18.dp),
                    color = Sapphire600.copy(alpha = if (isDark) 0.22f else 0.10f),
                    border = BorderStroke(1.dp, Sapphire600.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp)
                        .padding(horizontal = 16.dp)
                        .heightIn(min = 52.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Key, contentDescription = null, tint = lapisIconAccent)
                        Text(
                            "إدارة المنصة والمحتوى",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Branded Developer Credit Footer (opens WhatsApp 01500492203)
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                PoweredByWhatsAppFooter()
            }
        }
    }
}

@Composable
private fun BentoActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.72f)),
        shadowElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CategorizedToolRow(
    label: String,
    tiles: List<HubTile>
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            tiles.forEach { tile ->
                Surface(
                    onClick = tile.onClick,
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.58f)),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 82.dp)
                        .testTag(tile.tag)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 11.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(tile.accent.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tile.icon,
                                contentDescription = tile.title,
                                tint = tile.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = tile.title,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveNextPrayerAndTimelineSection(
    prayerSettings: com.example.prayer.PrayerSettings,
    timeFmt: SimpleDateFormat,
    onOpenPrayerAndAdhan: () -> Unit
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val todayTimes = remember(nowMillis / 60_000L, prayerSettings) {
        PrayerTimesCalculator.calculate(
            prayerSettings.effectiveLat,
            prayerSettings.effectiveLng,
            prayerSettings.method
        )
    }
    val nextPrayerInfo = remember(nowMillis / 1000L, prayerSettings) {
        PrayerTimesCalculator.nextObligatoryPrayer(
            nowMillis,
            prayerSettings.effectiveLat,
            prayerSettings.effectiveLng,
            prayerSettings.method
        )
    }

    // Centered Frosted Sanctuary Card
    Surface(
        onClick = onOpenPrayerAndAdhan,
        shape = RoundedCornerShape(24.dp),
        color = Sapphire900.copy(alpha = 0.56f),
        border = BorderStroke(1.dp, Amber500.copy(alpha = 0.42f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AnimatedAdhanBell(
                        size = 15.dp,
                        tint = Amber500,
                        active = nextPrayerInfo.remainingMillis <= 30 * 60_000L
                    )
                    Text(
                        "الصلاة القادمة • ${prayerSettings.locationLabelAr}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.84f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        nextPrayerInfo.type.labelAr,
                        fontFamily = AmiriFontFamily,
                        fontSize = 31.sp,
                        fontWeight = FontWeight.Bold,
                        color = Amber500
                    )
                    Text(
                        timeFmt.format(Date(nextPrayerInfo.triggerMillis)),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "المتبقي للأذان",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f)
                )
                Text(
                    formatCountdown(nextPrayerInfo.remainingMillis),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }

    // Sleek 5-Prayer Ribbon
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val dailyFive = remember {
            listOf(PrayerType.FAJR, PrayerType.DHUHR, PrayerType.ASR, PrayerType.MAGHRIB, PrayerType.ISHA)
        }
        dailyFive.forEach { pType ->
            val isNext = pType == nextPrayerInfo.type
            val pTime = todayTimes.timeFor(pType).takeIf { it > 0L } ?: nowMillis
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isNext) Amber500 else Sapphire900.copy(alpha = 0.44f),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isNext) Amber500 else Color.White.copy(alpha = 0.16f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clickable { onOpenPrayerAndAdhan() }
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        pType.labelAr,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                        color = if (isNext) Sapphire900 else Color.White,
                        maxLines = 1
                    )
                    Text(
                        timeFmt.format(Date(pTime)),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isNext) Sapphire900 else Amber500,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun IbadahHabitPill(
    label: String,
    done: Boolean,
    modifier: Modifier = Modifier,
    onToggle: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(12.dp),
        color = if (done) {
            if (isDark) Sapphire700.copy(alpha = 0.55f) else MaterialTheme.colorScheme.primaryContainer
        } else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(
            1.dp,
            if (done) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else Color.Transparent
        ),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = if (done) {
                    if (isDark) Amber500 else MaterialTheme.colorScheme.primary
                } else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (done) {
                    if (isDark) Color.White else MaterialTheme.colorScheme.primary
                } else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
