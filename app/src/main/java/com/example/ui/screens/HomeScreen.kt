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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AcademyProfile
import com.example.data.AppRoles
import com.example.data.Course
import com.example.data.CourseEnrollment
import com.example.data.GalleryPhoto
import com.example.data.InteractiveExam
import com.example.data.Teacher
import com.example.data.VideoLesson
import com.example.ui.components.AcademyMediaImage
import com.example.ui.components.AnimatedAvailableTeachersHeader
import com.example.ui.components.AnnouncementTicker
import com.example.ui.components.TeacherQuickSheet
import com.example.ui.components.TopSectionHeader
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.platform.LocalContext
import com.example.data.BuiltInQuranContent
import com.example.data.QuranReciters
import com.example.prayer.PrayerPrefs
import com.example.prayer.PrayerTimesCalculator
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600
import kotlinx.coroutines.delay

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
    onOpenQuran: () -> Unit = {},
    onOpenAdhkar: () -> Unit = {},
    onOpenPrayerAndAdhan: () -> Unit = {},
    onOpenLessons: () -> Unit = {}
) {
    val context = LocalContext.current
    val prayerSettings = remember(context) { PrayerPrefs.load(context) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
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
    val academyTagline = profile?.tagline?.takeIf { it.isNotBlank() }
        ?: "المصحف الشريف، التلاوات الخاشعة، دروس التجويد، والأذكار"
    val isCompletelyEmpty = profile == null && teachers.isEmpty() && courses.isEmpty() && exams.isEmpty()
    val unlockedCourseIds = remember(enrollments) { enrollments.map { it.courseId }.toSet() }
    var inspectedTeacher by remember { mutableStateOf<Teacher?>(null) }

    val roleColor = when (userRole) {
        AppRoles.ROLE_OWNER -> Amber600
        AppRoles.ROLE_ADMIN -> Teal600
        else -> MaterialTheme.colorScheme.primary
    }
    val userInitial = userDisplayName.trim().firstOrNull()?.uppercase()
        ?: userEmail?.trim()?.firstOrNull()?.uppercase()
        ?: "م"

    val liveChannels = remember(videos) {
        videos.filter { it.mediaKind == "live" }.ifEmpty { BuiltInQuranContent.liveChannels }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 0. Sleek Role-Aware Top Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(listOf(Sapphire800, Sapphire900))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = Amber500,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = academyName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = if (isStaff) {
                                Modifier.clickable { onQuickRename() }
                            } else Modifier
                        )
                        if (isStaff) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "تعديل اسم الأكاديمية",
                                tint = Teal600,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { onQuickRename() }
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(roleColor)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = AppRoles.roleLabelAr(userRole),
                            style = MaterialTheme.typography.labelSmall,
                            color = roleColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Surface(
                    onClick = onOpenAccount,
                    shape = CircleShape,
                    color = roleColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.5.dp, roleColor.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_account_avatar_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = userInitial,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = roleColor
                        )
                    }
                }
            }
        }

        // 1. Live Announcement Ticker
        val announcement = profile?.announcementText?.takeIf { it.isNotBlank() }
        if (announcement != null) {
            item {
                AnnouncementTicker(
                    text = announcement,
                    modifier = Modifier
                        .widthIn(max = 860.dp)
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }

        // 2. Editorial Hero Banner
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                shadowElevation = 6.dp,
                color = Sapphire900,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .aspectRatio(16f / 9.2f)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AcademyMediaImage(
                        imageKey = profile?.heroImageKey ?: "hero",
                        imageUrl = profile?.heroImageUrl.orEmpty(),
                        imageData = profile?.heroImageData.orEmpty(),
                        contentDescription = academyName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Sapphire900.copy(alpha = 0.20f),
                                        Sapphire900.copy(alpha = 0.62f),
                                        Sapphire900.copy(alpha = 0.96f)
                                    )
                                )
                            )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Teal600.copy(alpha = 0.92f)
                        ) {
                            Text(
                                text = "اقرأ وارتقِ • المصحف الكامل",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        if (isStaff) {
                            Surface(
                                onClick = onEditProfile,
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.20f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                modifier = Modifier.testTag("home_edit_academy_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "تعديل الهوية", tint = Color.White, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("تعديل", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                    ) {
                        Text(
                            text = academyName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = academyTagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HeroStatPill("114 سورة")
                            HeroStatPill("${QuranReciters.all.size} قارئاً")
                            HeroStatPill("أذان وأذكار")
                        }
                    }
                }
            }
        }

        // 2.5 Live Next Prayer & Adhan Banner
        item {
            Surface(
                onClick = onOpenPrayerAndAdhan,
                shape = RoundedCornerShape(18.dp),
                color = Sapphire800,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("home_next_prayer_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Amber500.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = Amber500, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "الأذان القادم: ${nextPrayerInfo.type.labelAr}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = prayerSettings.locationLabelAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = Amber500) {
                        Text(
                            text = formatCountdown(nextPrayerInfo.remainingMillis),
                            style = MaterialTheme.typography.labelLarge,
                            color = Sapphire900,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // 2.7 Live 24/7 Makkah & Madinah TV Cards
        if (liveChannels.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    liveChannels.take(2).forEach { ch ->
                        val isMakkah = ch.title.contains("مكة") || ch.title.contains("القرآن")
                        Surface(
                            onClick = { onOpenVideo(ch) },
                            shape = RoundedCornerShape(18.dp),
                            color = Sapphire900,
                            border = BorderStroke(1.dp, Color(0xFFDC2626).copy(alpha = 0.55f)),
                            modifier = Modifier.weight(1f).testTag(if (isMakkah) "live_makkah_card" else "live_madinah_card")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            if (isMakkah) listOf(Color(0xFF0A2E24), Color(0xFF173D30))
                                            else listOf(Color(0xFF0B3228), Color(0xFF28431F))
                                        )
                                    )
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color(0xFFDC2626)
                                        ) {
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
                                        text = if (isMakkah) "قناة القرآن — مكة" else "قناة السنة — المدينة",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isMakkah) "بث مباشر من المسجد الحرام" else "بث مباشر من المسجد النبوي",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.72f),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Quick 4-Tile Category Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile("المصحف", Icons.Rounded.MenuBook, Sapphire800, onOpenQuran, Modifier.weight(1f))
                QuickActionTile("الأذان", Icons.Rounded.NotificationsActive, Amber600, onOpenPrayerAndAdhan, Modifier.weight(1f))
                QuickActionTile("الأذكار", Icons.Rounded.Spa, Teal600, onOpenAdhkar, Modifier.weight(1f))
                QuickActionTile("دروس وعبر", Icons.Rounded.Lightbulb, SuccessGreen, onOpenLessons, Modifier.weight(1f))
            }
        }

        // 3.2 Lessons & Reflections Preview Strip
        item {
            TopSectionHeader(
                title = "دروس وعبر وقصص القرآن",
                actionLabel = "كل الدروس",
                onActionClick = onOpenLessons,
                modifier = Modifier
                    .widthIn(max = 860.dp)
                    .padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 860.dp)
            ) {
                itemsIndexed(BuiltInQuranContent.lessonsAndReflections.take(5), key = { _, l -> l.id }) { _, lesson ->
                    Surface(
                        onClick = onOpenLessons,
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, Amber600.copy(alpha = 0.42f)),
                        modifier = Modifier.width(240.dp)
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
            Spacer(modifier = Modifier.height(6.dp))
        }

        // 3.5 Spotlight AI Assistant Card
        item {
            Surface(
                onClick = onOpenAiAssistant,
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 4.dp,
                color = Sapphire900,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("home_ai_assistant_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Sapphire900, Sapphire800, Color(0xFF0B523F))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.linearGradient(listOf(Amber500, Teal600))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "مساعد الذكاء الاصطناعي",
                                tint = Sapphire900,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "مساعد $academyName الذكي",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "تفسير وتدبر • أحكام التجويد • خطط حفظ • اختبارات فورية",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Amber500
                        ) {
                            Text(
                                text = "اسأل الآن",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Sapphire900,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4. Empty State (Role-Gated)
        if (isCompletelyEmpty) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Amber500.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Amber600, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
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
                                "يمكنك الآن قراءة المصحف الشريف كاملاً والأذكار والسبحة، وجاري إضافة الدورات والدروس من قِبل الإدارة."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        if (isStaff) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onSeedStarter,
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("seed_starter_academy_button")
                            ) {
                                if (isBusy) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text("تعبئة المنصة بالمحتوى القرآني الجاهز", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // 5. Animated Available Teachers Strip
        if (teachers.any { it.availableNow }) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                AnimatedAvailableTeachersHeader(
                    teachers = teachers,
                    onTeacherClick = { inspectedTeacher = it },
                    modifier = Modifier
                        .widthIn(max = 860.dp)
                        .padding(horizontal = 16.dp)
                )
            }
        }

        // 6. Featured Courses Carousel
        if (courses.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(18.dp))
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp)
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
                            modifier = Modifier.width(248.dp)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(132.dp)
                                ) {
                                    AcademyMediaImage(
                                        imageKey = course.imageKey,
                                        imageUrl = course.imageUrl,
                                        imageData = course.imageData,
                                        contentDescription = course.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = when {
                                            !course.paid -> SuccessGreen
                                            isUnlocked -> Teal600
                                            else -> Sapphire900.copy(alpha = 0.9f)
                                        },
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = when {
                                                    !course.paid || isUnlocked -> Icons.Rounded.LockOpen
                                                    else -> Icons.Rounded.Lock
                                                },
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = when {
                                                    !course.paid -> "مجاني"
                                                    isUnlocked -> "مفتوح"
                                                    else -> course.priceText.ifBlank { "بكود" }
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = course.subject.ifBlank { "كورس تعليمي" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Teal600,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = course.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = course.teacherName.ifBlank { "فريق نور القرآن" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                    if (course.paid && !isUnlocked) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Amber500.copy(alpha = 0.16f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(vertical = 7.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Rounded.Key, contentDescription = null, tint = Amber600, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "افتح الكورس بكود",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Amber600,
                                                    fontWeight = FontWeight.Bold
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

        // 7. Latest Video Lessons
        if (videos.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                TopSectionHeader(
                    title = "تلاوات وفيديوهات مميزة",
                    actionLabel = "المكتبة",
                    onActionClick = onNavigateCourses,
                    modifier = Modifier
                        .widthIn(max = 860.dp)
                        .padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp)
                ) {
                    val featuredVideos = videos.filter { it.mediaKind != "live" }.ifEmpty { videos }
                    itemsIndexed(featuredVideos.take(10), key = { idx, v -> v.id.ifBlank { "vid_$idx" } }) { _, video ->
                        Surface(
                            onClick = { onOpenVideo(video) },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                            modifier = Modifier.width(248.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 80.dp, height = 64.dp)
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
                                            .background(Sapphire900.copy(alpha = 0.34f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.PlayCircle, contentDescription = "تشغيل", tint = Color.White, modifier = Modifier.size(28.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(video.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "${video.teacherName.ifBlank { "تلاوة" }} • ${video.durationText.ifBlank { "MP4" }}",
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

        // 8. Interactive Exams Teaser
        if (exams.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                TopSectionHeader(
                    title = "اختبر علمك في القرآن والتجويد",
                    actionLabel = "كل الاختبارات",
                    onActionClick = onNavigateExams,
                    modifier = Modifier
                        .widthIn(max = 860.dp)
                        .padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp)
                        .padding(horizontal = 16.dp),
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
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Teal600.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Quiz, contentDescription = null, tint = Teal600, modifier = Modifier.size(22.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(exam.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = "${exam.subject} • ${exam.questions.size} سؤال • ${exam.durationMinutes} دقيقة",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(shape = RoundedCornerShape(10.dp), color = Sapphire800) {
                                    Text("ابدأ", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 9. Academy About Card
        val aboutText = profile?.about?.takeIf { it.isNotBlank() }
        val addressText = profile?.address?.takeIf { it.isNotBlank() }
        val phoneText = profile?.phone?.takeIf { it.isNotBlank() }
        if (aboutText != null || addressText != null || phoneText != null) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp)
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("عن $academyName", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (aboutText != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(aboutText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (addressText != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Teal600, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(addressText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (phoneText != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Phone, contentDescription = null, tint = Teal600, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(phoneText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Gallery Preview
        if (gallery.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                TopSectionHeader(
                    title = "رحاب القرآن والمساجد",
                    actionLabel = "القرّاء والمعرض",
                    onActionClick = onNavigateTeachers,
                    modifier = Modifier
                        .widthIn(max = 860.dp)
                        .padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp)
                ) {
                    itemsIndexed(gallery.take(6), key = { idx, p -> p.id.ifBlank { "gal_$idx" } }) { _, photo ->
                        Surface(
                            onClick = onNavigateTeachers,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .width(180.dp)
                                .height(116.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                AcademyMediaImage(
                                    imageKey = photo.imageKey,
                                    imageUrl = photo.imageUrl,
                                    imageData = photo.imageData,
                                    contentDescription = photo.title,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(listOf(Color.Transparent, Sapphire900.copy(alpha = 0.78f)))
                                        )
                                )
                                Text(
                                    text = photo.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(10.dp)
                                )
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
private fun HeroStatPill(label: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = label, tint = accent, modifier = Modifier.size(21.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
