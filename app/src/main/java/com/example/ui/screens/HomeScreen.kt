package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AcademyProfile
import com.example.data.AppRoles
import com.example.data.BuiltInQuranContent
import com.example.data.Course
import com.example.data.CourseEnrollment
import com.example.data.GalleryPhoto
import com.example.data.InteractiveExam
import com.example.data.Teacher
import com.example.data.VideoLesson
import com.example.prayer.AdhanAudioManager
import com.example.prayer.AdhanNotifier
import com.example.prayer.AdhanVoices
import com.example.prayer.PrayerPrefs
import com.example.prayer.PrayerTimesCalculator
import com.example.prayer.PrayerType
import com.example.ui.components.AcademyMediaImage
import com.example.ui.components.AnimatedAvailableTeachersHeader
import com.example.ui.components.AnnouncementTicker
import com.example.ui.components.DailyAyahCatalog
import com.example.ui.components.HijriDateHelper
import com.example.ui.components.IslamicGeometricOverlay
import com.example.ui.components.KhatmTrackerPrefs
import com.example.ui.components.TeacherQuickSheet
import com.example.ui.components.TopSectionHeader
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CrimsonLive
import com.example.ui.theme.Sapphire700
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
    onOpenLessons: () -> Unit = {}
) {
    val context = LocalContext.current
    val prayerSettings = remember(context) { PrayerPrefs.load(context) }
    var khatmState by remember(context) { mutableStateOf(KhatmTrackerPrefs.load(context)) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val hijriDate = remember(nowMillis / 60_000L) { HijriDateHelper.formatTodayHijri(nowMillis) }
    val gregorianDate = remember(nowMillis / 60_000L) { HijriDateHelper.formatTodayGregorian(nowMillis) }
    val dailyAyah = remember(nowMillis / 60_000L) { DailyAyahCatalog.ayahOfDay(nowMillis) }
    val timeFmt = remember { SimpleDateFormat("hh:mm", Locale.US) }

    val todayTimes = remember(nowMillis / 60_000L, prayerSettings) {
        PrayerTimesCalculator.calculate(
            latitude = prayerSettings.effectiveLat,
            longitude = prayerSettings.effectiveLng,
            method = prayerSettings.method
        )
    }
    val nextPrayerInfo = remember(nowMillis / 1000L, prayerSettings) {
        PrayerTimesCalculator.nextObligatoryPrayer(
            nowMillis = nowMillis,
            latitude = prayerSettings.effectiveLat,
            longitude = prayerSettings.effectiveLng,
            method = prayerSettings.method
        )
    }

    val isStaff = userRole == AppRoles.ROLE_OWNER || userRole == AppRoles.ROLE_ADMIN
    val academyName = profile?.name?.takeIf { it.isNotBlank() } ?: "نور القرآن"
    val isCompletelyEmpty = profile == null && teachers.isEmpty() && courses.isEmpty() && exams.isEmpty()
    val unlockedCourseIds = remember(enrollments) { enrollments.map { it.courseId }.toSet() }
    var inspectedTeacher by remember { mutableStateOf<Teacher?>(null) }

    val userInitial = userDisplayName.trim().firstOrNull()?.uppercase()
        ?: userEmail?.trim()?.firstOrNull()?.uppercase()
        ?: "م"

    val liveChannels = remember(videos) {
        videos.filter { it.mediaKind == "live" }.ifEmpty { BuiltInQuranContent.liveChannels }
    }
    val playingAdhanVoiceId by AdhanAudioManager.playingVoiceId.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 88.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Live Now-Playing Adhan Banner on Home Screen
        val activeAdhanId = playingAdhanVoiceId
        if (activeAdhanId != null) {
            item {
                val activeVoice = remember(activeAdhanId) { AdhanVoices.byId(activeAdhanId) }
                Surface(
                    onClick = { AdhanNotifier.openFullScreenAdhan(context, nextPrayerInfo.type) },
                    color = Amber500,
                    modifier = Modifier.fillMaxWidth().testTag("home_live_adhan_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mosque,
                            contentDescription = "الأذان يعمل الآن",
                            tint = Sapphire900,
                            modifier = Modifier.size(26.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "يُرفع الأذان الآن • اضغط لفتح الشاشة الكاملة",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Sapphire900
                            )
                            Text(
                                text = "${activeVoice.nameAr} — ${activeVoice.mosqueOrCountryAr}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Sapphire900.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            onClick = { AdhanAudioManager.stop() },
                            shape = RoundedCornerShape(50),
                            color = Sapphire900
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Stop, contentDescription = "إيقاف الأذان", tint = Amber500, modifier = Modifier.size(16.dp))
                                Text("إيقاف", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 1. Flagship Royal Emerald Hero Header with Hijri Date, Next Prayer & 5-Prayer Strip
        item {
            Surface(
                color = Sapphire900,
                shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Sapphire900, Sapphire800, Sapphire700)
                            )
                        )
                ) {
                    IslamicGeometricOverlay(
                        color = Amber500,
                        alpha = 0.09f,
                        modifier = Modifier.matchParentSize()
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 860.dp)
                            .align(Alignment.Center)
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Top greeting bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = academyName,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Amber500,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = if (isStaff) Modifier.clickable { onQuickRename() } else Modifier
                                    )
                                    if (isStaff) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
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
                                    color = Color.White.copy(alpha = 0.82f)
                                )
                            }

                            Surface(
                                onClick = onOpenAccount,
                                shape = CircleShape,
                                color = Amber500.copy(alpha = 0.2f),
                                border = BorderStroke(1.5.dp, Amber500.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("home_account_avatar_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = userInitial,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Amber500
                                    )
                                }
                            }
                        }

                        // Live Next Prayer Countdown Box
                        Surface(
                            onClick = onOpenPrayerAndAdhan,
                            shape = RoundedCornerShape(22.dp),
                            color = Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, Amber500.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_next_prayer_banner")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Amber500, modifier = Modifier.size(14.dp))
                                            Text(
                                                text = prayerSettings.locationLabelAr,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.82f)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "صلاة ${nextPrayerInfo.type.labelAr}",
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 26.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Amber500
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = "المتبقي",
                                                fontSize = 10.sp,
                                                color = Sapphire900.copy(alpha = 0.8f),
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = formatCountdown(nextPrayerInfo.remainingMillis),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Sapphire900
                                            )
                                        }
                                    }
                                }

                                // 5 Obligatory Prayers Mini-Strip
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    PrayerType.entries.filter { it.isObligatory }.forEach { pt ->
                                        val isNext = pt == nextPrayerInfo.type
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isNext) Amber500.copy(alpha = 0.24f) else Color.Transparent,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 5.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = pt.labelAr,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isNext) Amber500 else Color.White.copy(alpha = 0.72f)
                                                )
                                                Text(
                                                    text = timeFmt.format(Date(todayTimes.timeFor(pt))),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (isNext) Color.White else Color.White.copy(alpha = 0.9f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Announcement ticker if set
        val announcement = profile?.announcementText?.takeIf { it.isNotBlank() }
        if (announcement != null) {
            item {
                Spacer(modifier = Modifier.height(10.dp))
                AnnouncementTicker(
                    text = announcement,
                    modifier = Modifier
                        .widthIn(max = 860.dp)
                        .padding(horizontal = 16.dp)
                )
            }
        }

        // 2. Luxury 2x3 Quick Services Grid
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlagshipServiceTile("المصحف", Icons.AutoMirrored.Rounded.MenuBook, Sapphire800, onOpenQuran, Modifier.weight(1f), "home_quran_tile")
                    FlagshipServiceTile("الأذكار", Icons.Rounded.Spa, Teal600, onOpenAdhkar, Modifier.weight(1f), "home_adhkar_tile")
                    FlagshipServiceTile("القبلة", Icons.Rounded.Explore, Amber600, onOpenQibla, Modifier.weight(1f), "home_qibla_tile")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlagshipServiceTile("الأذان", Icons.Rounded.NotificationsActive, Sapphire700, onOpenPrayerAndAdhan, Modifier.weight(1f), "home_adhan_tile")
                    FlagshipServiceTile("دروس وعبر", Icons.Rounded.Lightbulb, SuccessGreen, onOpenLessons, Modifier.weight(1f), "home_lessons_tile")
                    FlagshipServiceTile("المساعد الذكي", Icons.Rounded.AutoAwesome, Amber600, onOpenAiAssistant, Modifier.weight(1f), "home_ai_assistant_card")
                }
            }
        }

        // 3. Illuminated Daily Ayah Card
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, Amber600.copy(alpha = 0.55f)),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .padding(horizontal = 16.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    IslamicGeometricOverlay(color = Amber600, alpha = 0.05f, modifier = Modifier.matchParentSize())
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Amber500.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "آية وتدبّر اليوم",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Amber600,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "${dailyAyah.surahNameAr} : ${dailyAyah.ayahNumber}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Teal600,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "﴿ ${dailyAyah.textUthmani} ﴾",
                            fontFamily = AmiriFontFamily,
                            fontSize = 23.sp,
                            lineHeight = 42.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = dailyAyah.tafsirShort,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { onOpenQuranSurah(dailyAyah.surahNumber) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("اقرأ السورة", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { onAskAiAboutAyah(dailyAyah.surahNameAr, dailyAyah.ayahNumber, dailyAyah.textUthmani) },
                                colors = ButtonDefaults.buttonColors(containerColor = Sapphire900, contentColor = Amber500),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تدبّر أعمق", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 4. Daily Khatm / Wird Progress Tracker
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Teal600.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = Teal600, modifier = Modifier.size(20.dp))
                            }
                            Column {
                                Text("متابع الختمة والورد اليومي", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "صفحة ${khatmState.currentPage} من 604 • الجزء ${khatmState.currentJuz}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Teal600
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { khatmState = KhatmTrackerPrefs.savePage(context, khatmState.currentPage - 1) }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "صفحة سابقة", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { khatmState = KhatmTrackerPrefs.savePage(context, khatmState.currentPage + 1) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "إنجاز صفحة", tint = SuccessGreen)
                            }
                        }
                    }
                    LinearProgressIndicator(
                        progress = { khatmState.progressFraction },
                        color = SuccessGreen,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }
            }
        }

        // 5. Live 24/7 Makkah & Madinah TV Cards
        if (liveChannels.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    liveChannels.take(2).forEach { ch ->
                        val isMakkah = ch.title.contains("مكة") || ch.title.contains("القرآن")
                        Surface(
                            onClick = { onOpenVideo(ch) },
                            shape = RoundedCornerShape(18.dp),
                            color = Sapphire900,
                            border = BorderStroke(1.dp, CrimsonLive.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag(if (isMakkah) "live_makkah_card" else "live_madinah_card")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            if (isMakkah) listOf(Sapphire900, Sapphire700)
                                            else listOf(Color(0xFF0A2E24), Color(0xFF1E4226))
                                        )
                                    )
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(shape = RoundedCornerShape(50), color = CrimsonLive) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            ) {
                                                Icon(Icons.Rounded.LiveTv, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text("مباشر", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Text("24/7", style = MaterialTheme.typography.labelSmall, color = Amber500, fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        text = if (isMakkah) "المسجد الحرام — مكة" else "المسجد النبوي — المدينة",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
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

        // 6. Empty State (Role-Gated)
        if (isCompletelyEmpty) {
            item {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp)
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isStaff) "جهّز مكتبة نور القرآن بضغطة واحدة" else "الحلقات والدروس قيد الإعداد",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isStaff) {
                                "اضغط لتعبئة المنصة بالقرّاء، دورات التجويد والتحفيظ، تلاوات صوتية حقيقية، ملفات PDF، واختبارات قرآنية."
                            } else {
                                "يمكنك الآن قراءة المصحف الشريف كاملاً والأذكار والقبلة والأذان."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        if (isStaff) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = onSeedStarter,
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("seed_starter_academy_button")
                            ) {
                                if (isBusy) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text("تعبئة المنصة بالمحتوى القرآني الجاهز")
                            }
                        }
                    }
                }
            }
        }

        // 7. Featured Lessons Strip
        item {
            Spacer(modifier = Modifier.height(20.dp))
            TopSectionHeader(
                title = "دروس وعبر وقصص القرآن",
                actionLabel = "كل الدروس",
                onActionClick = onOpenLessons,
                modifier = Modifier
                    .widthIn(max = 860.dp)
                    .padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 860.dp)
            ) {
                itemsIndexed(BuiltInQuranContent.lessonsAndReflections.take(6), key = { _, l -> l.id }) { _, lesson ->
                    Surface(
                        onClick = onOpenLessons,
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                        modifier = Modifier.width(248.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(lesson.category, style = MaterialTheme.typography.labelSmall, color = Teal600, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(lesson.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(lesson.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // 8. Animated Available Teachers
        if (teachers.any { it.availableNow }) {
            item {
                Spacer(modifier = Modifier.height(18.dp))
                AnimatedAvailableTeachersHeader(
                    teachers = teachers,
                    onTeacherClick = { inspectedTeacher = it },
                    modifier = Modifier
                        .widthIn(max = 860.dp)
                        .padding(horizontal = 16.dp)
                )
            }
        }

        // 9. Featured Videos Carousel
        if (videos.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                TopSectionHeader(
                    title = "تلاوات وفيديوهات مختارة",
                    actionLabel = "المكتبة",
                    onActionClick = onNavigateCourses,
                    modifier = Modifier
                        .widthIn(max = 860.dp)
                        .padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                val featuredVideos = remember(videos) { videos.filter { it.mediaKind != "live" }.ifEmpty { videos } }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 860.dp)
                ) {
                    itemsIndexed(featuredVideos.take(10), key = { idx, v -> v.id.ifBlank { "vid_$idx" } }) { _, video ->
                        Surface(
                            onClick = { onOpenVideo(video) },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                            modifier = Modifier.width(248.dp)
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 78.dp, height = 62.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Sapphire900),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AcademyMediaImage(
                                        imageKey = video.imageKey,
                                        imageUrl = video.thumbnailUrl,
                                        contentDescription = video.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Sapphire900.copy(alpha = 0.35f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.PlayCircle, contentDescription = "تشغيل", tint = Color.White, modifier = Modifier.size(28.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(video.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = "${video.teacherName.ifBlank { "تلاوة" }} • ${video.durationText.ifBlank { "تلاوة مرئية" }}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Teal600,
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

        // 10. Courses Carousel
        if (courses.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                TopSectionHeader(
                    title = "الدورات وحلقات القرآن",
                    actionLabel = "عرض الكل",
                    onActionClick = onNavigateCourses,
                    modifier = Modifier
                        .widthIn(max = 860.dp)
                        .padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 860.dp)
                ) {
                    itemsIndexed(courses.take(8), key = { idx, c -> c.id.ifBlank { "course_$idx" } }) { _, course ->
                        val isUnlocked = !course.paid || course.id in unlockedCourseIds
                        Surface(
                            onClick = {
                                if (course.paid && !isUnlocked) onRedeemCourse(course) else onNavigateCourses()
                            },
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                            modifier = Modifier.width(244.dp)
                        ) {
                            Column {
                                Box(modifier = Modifier.fillMaxWidth().height(126.dp)) {
                                    AcademyMediaImage(
                                        imageKey = course.imageKey,
                                        imageUrl = course.imageUrl,
                                        imageData = course.imageData,
                                        contentDescription = course.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (!course.paid) SuccessGreen else if (isUnlocked) Teal600 else Sapphire900.copy(alpha = 0.9f),
                                        modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (!course.paid || isUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (!course.paid) "مجاني" else if (isUnlocked) "مفتوح" else course.priceText.ifBlank { "بكود" },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(course.subject.ifBlank { "دورة قرآنية" }, style = MaterialTheme.typography.labelSmall, color = Teal600, fontWeight = FontWeight.Bold)
                                    Text(course.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(course.teacherName.ifBlank { "فريق نور القرآن" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                    if (course.paid && !isUnlocked) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Rounded.Key, contentDescription = null, tint = Amber600, modifier = Modifier.size(14.dp))
                                            Text("افتح بكود", style = MaterialTheme.typography.labelSmall, color = Amber600, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 11. Interactive Exams
        if (exams.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                TopSectionHeader(
                    title = "اختبر حفظك وتجويدك",
                    actionLabel = "كل الاختبارات",
                    onActionClick = onNavigateExams,
                    modifier = Modifier.widthIn(max = 860.dp).padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 860.dp).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    exams.take(3).forEach { exam ->
                        Surface(
                            onClick = { onStartExam(exam) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Teal600.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Quiz, contentDescription = null, tint = Teal600, modifier = Modifier.size(22.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(exam.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${exam.subject} • ${exam.questions.size} سؤال • ${exam.durationMinutes} د", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Surface(shape = RoundedCornerShape(10.dp), color = Sapphire900) {
                                    Text("ابدأ", style = MaterialTheme.typography.labelSmall, color = Amber500, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    inspectedTeacher?.let { t ->
        TeacherQuickSheet(
            teacher = t,
            onDismiss = { inspectedTeacher = null },
            onViewCourses = {
                inspectedTeacher = null
                onNavigateCourses()
            }
        )
    }
}

@Composable
private fun FlagshipServiceTile(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String = ""
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        shadowElevation = 1.dp,
        modifier = modifier.then(if (tag.isNotBlank()) Modifier.testTag(tag) else Modifier)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = label, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
