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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AcademyProfile
import com.example.data.Course
import com.example.data.CourseEnrollment
import com.example.data.GalleryPhoto
import com.example.data.InteractiveExam
import com.example.data.Teacher
import com.example.data.VideoLesson
import com.example.ui.components.AcademyMediaImage
import com.example.ui.components.AnimatedAvailableTeachersHeader
import com.example.ui.components.AnnouncementTicker
import com.example.ui.components.StatMetricCard
import com.example.ui.components.TeacherQuickSheet
import com.example.ui.components.TopSectionHeader
import com.example.ui.theme.Amber500
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600

@Composable
fun HomeScreen(
    profile: AcademyProfile?,
    teachers: List<Teacher>,
    courses: List<Course>,
    videos: List<VideoLesson>,
    gallery: List<GalleryPhoto>,
    exams: List<InteractiveExam>,
    enrollments: List<CourseEnrollment>,
    isBusy: Boolean,
    onSeedStarter: () -> Unit,
    onQuickRename: () -> Unit,
    onEditProfile: () -> Unit,
    onNavigateCourses: () -> Unit,
    onNavigateTeachers: () -> Unit,
    onNavigateDashboard: () -> Unit,
    onOpenVideo: (VideoLesson) -> Unit,
    onStartExam: (InteractiveExam) -> Unit,
    onRedeemCourse: (Course) -> Unit
) {
    val academyName = profile?.name?.takeIf { it.isNotBlank() } ?: "منار أكاديمي"
    val academyTagline = profile?.tagline?.takeIf { it.isNotBlank() }
        ?: "خصص اسم أكاديميتك وأضف المدرسين والكورسات المدفوعة والأكواد والامتحانات"
    val isCompletelyEmpty = profile == null && teachers.isEmpty() && courses.isEmpty() && exams.isEmpty()
    val unlockedCourseIds = remember(enrollments) { enrollments.map { it.courseId }.toSet() }
    var inspectedTeacher by remember { mutableStateOf<Teacher?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 0. Quick Editable Academy Brand Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 820.dp)
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    onClick = onQuickRename,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_top_rename_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Sapphire800),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                tint = Amber500,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = academyName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "تغيير اسم الأكاديمية",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = onNavigateDashboard,
                    shape = RoundedCornerShape(14.dp),
                    color = Sapphire800,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.DashboardCustomize,
                            contentDescription = "لوحة التحكم",
                            tint = Color.White,
                            modifier = Modifier.size(21.dp)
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
                        .widthIn(max = 820.dp)
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }

        // 2. Hero Branding Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 820.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(26.dp))
            ) {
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
                                    Sapphire900.copy(alpha = 0.22f),
                                    Sapphire900.copy(alpha = 0.65f),
                                    Sapphire900.copy(alpha = 0.94f)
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
                        color = Teal600.copy(alpha = 0.9f)
                    ) {
                        Text(
                            text = "منصة تعليمية متكاملة",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Surface(
                        onClick = onEditProfile,
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.22f),
                        modifier = Modifier.testTag("home_edit_academy_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "تعديل الهوية",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "الهوية",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Text(
                        text = academyName,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = academyTagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 3. ANIMATED LIVE AVAILABLE TEACHERS HEADER
        if (teachers.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                AnimatedAvailableTeachersHeader(
                    teachers = teachers,
                    onTeacherClick = { inspectedTeacher = it },
                    modifier = Modifier
                        .widthIn(max = 820.dp)
                        .padding(horizontal = 16.dp)
                )
            }
        }

        // 4. First-Launch Onboarding Card
        if (isCompletelyEmpty) {
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 820.dp)
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ابدأ تجهيز أكاديميتك الاحترافية",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "فعّل النموذج الجاهز لتجربة الهيدر المتحرك للمدرسين، الكورسات المدفوعة بنظام الأكواد (VIP-2026-PASS)، الفيديوهات، والامتحانات التفاعلية فوراً.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onSeedStarter,
                                enabled = !isBusy,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("seed_starter_academy_button")
                            ) {
                                if (isBusy) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Text("تفعيل نموذج جاهز")
                                }
                            }
                            OutlinedButton(
                                onClick = onQuickRename,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("ابدأ من الصفر")
                            }
                        }
                    }
                }
            }
        }

        // 5. Live KPI Strip
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 820.dp)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard("الكورسات", courses.size.toString(), Icons.Rounded.AutoStories, Sapphire800, Modifier.weight(1f))
                StatMetricCard("المدرسون", teachers.size.toString(), Icons.Rounded.Groups, Teal600, Modifier.weight(1f))
                StatMetricCard("الفيديوهات", videos.size.toString(), Icons.Rounded.VideoLibrary, Amber500, Modifier.weight(1f))
                StatMetricCard("الامتحانات", exams.size.toString(), Icons.Rounded.Quiz, Color(0xFF0284C7), Modifier.weight(1f))
            }
        }

        // 6. Featured Courses Carousel with Paid / Unlocked Badges
        if (courses.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(22.dp))
                TopSectionHeader(
                    title = "الكورسات المميزة والمدفوعة",
                    subtitle = "افتح الكورسات المدفوعة بأكواد التفعيل",
                    actionLabel = "عرض الكل",
                    onActionClick = onNavigateCourses,
                    modifier = Modifier
                        .widthIn(max = 820.dp)
                        .padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 820.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(courses.take(6), key = { it.id }) { course ->
                        val isLocked = course.paid && course.requiresCode && course.id !in unlockedCourseIds
                        val isUnlocked = course.paid && course.id in unlockedCourseIds
                        Surface(
                            onClick = {
                                if (isLocked) onRedeemCourse(course) else onNavigateCourses()
                            },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            border = BorderStroke(
                                1.dp,
                                if (isUnlocked) SuccessGreen.copy(alpha = 0.5f)
                                else if (isLocked) Amber500.copy(alpha = 0.45f)
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.width(248.dp)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(128.dp)
                                ) {
                                    AcademyMediaImage(
                                        imageKey = course.imageKey,
                                        imageUrl = course.imageUrl,
                                        imageData = course.imageData,
                                        contentDescription = course.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Sapphire900.copy(alpha = 0.85f)
                                        ) {
                                            Text(
                                                text = course.subject,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        if (isLocked) {
                                            Surface(shape = RoundedCornerShape(50), color = Amber500) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.Rounded.Lock, contentDescription = "مدفوع", tint = Sapphire900, modifier = Modifier.size(12.dp))
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Text("بكود", style = MaterialTheme.typography.labelSmall, color = Sapphire900, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        } else if (isUnlocked) {
                                            Surface(shape = RoundedCornerShape(50), color = SuccessGreen) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.Rounded.LockOpen, contentDescription = "مفتوح", tint = Color.White, modifier = Modifier.size(12.dp))
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Text("مُفعّل", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = course.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = course.teacherName.ifBlank { "نخبة المدرسين" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${course.lessonsCount} درساً • ${course.durationHours} س",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = course.priceText.ifBlank { if (course.paid) "${course.priceAmount} ج.م" else "مجاني" },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (course.paid) Amber500 else Teal600
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7. Quick Code Redemption Callout Banner
        val firstLockedCourse = courses.firstOrNull { it.paid && it.requiresCode && it.id !in unlockedCourseIds }
        if (firstLockedCourse != null) {
            item {
                Spacer(modifier = Modifier.height(18.dp))
                Surface(
                    onClick = { onRedeemCourse(firstLockedCourse) },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, Amber500.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 820.dp)
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Amber500),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Key, contentDescription = null, tint = Sapphire900, modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("هل لديك كود تفعيل؟", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "افتح كورس «${firstLockedCourse.title}» أو أي كورس مدفوع فوراً.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text("تفعيل", style = MaterialTheme.typography.labelLarge, color = Amber500, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 8. Latest Video Spotlight
        if (videos.isNotEmpty()) {
            val latestVideo = videos.first()
            item {
                Spacer(modifier = Modifier.height(20.dp))
                TopSectionHeader(
                    title = "أحدث فيديو تعليمي",
                    actionLabel = "المكتبة",
                    onActionClick = onNavigateCourses,
                    modifier = Modifier
                        .widthIn(max = 820.dp)
                        .padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    onClick = { onOpenVideo(latestVideo) },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 820.dp)
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 112.dp, height = 80.dp)
                                .clip(RoundedCornerShape(14.dp))
                        ) {
                            AcademyMediaImage(
                                imageKey = latestVideo.imageKey,
                                contentDescription = latestVideo.title,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PlayCircle, contentDescription = "تشغيل", tint = Color.White, modifier = Modifier.size(34.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(latestVideo.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = "${latestVideo.teacherName} • ${latestVideo.durationText.ifBlank { "فيديو" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            if (latestVideo.courseTitle.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(latestVideo.courseTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // 9. Interactive Exam Banner
        if (exams.isNotEmpty()) {
            val latestExam = exams.first()
            item {
                Spacer(modifier = Modifier.height(18.dp))
                Surface(
                    onClick = { onStartExam(latestExam) },
                    shape = RoundedCornerShape(22.dp),
                    color = Sapphire800,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 820.dp)
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("امتحان تفاعلي جاهز", style = MaterialTheme.typography.labelMedium, color = Amber500)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(latestExam.title, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${latestExam.questions.size} أسئلة • ${latestExam.durationMinutes} دقيقة", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = { onStartExam(latestExam) },
                            colors = ButtonDefaults.buttonColors(containerColor = Amber500, contentColor = Sapphire900),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("ابدأ الآن", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 10. Academy Contact & Gallery Preview
        item {
            Spacer(modifier = Modifier.height(18.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 820.dp)
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("عن $academyName", style = MaterialTheme.typography.titleMedium)
                        Text("${profile?.studentsCount ?: 0} طالب", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    }
                    val aboutText = profile?.about?.takeIf { it.isNotBlank() }
                    if (aboutText != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(aboutText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    val addressText = profile?.address?.takeIf { it.isNotBlank() }
                    if (addressText != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(addressText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    val phoneText = profile?.phone?.takeIf { it.isNotBlank() }
                    if (phoneText != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Phone, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(phoneText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(onClick = onNavigateDashboard, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.DashboardCustomize, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("لوحة التحكم والأكواد والمدرسين")
                    }
                }
            }
        }

        if (gallery.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(18.dp))
                TopSectionHeader(
                    title = "من معرض الصور",
                    actionLabel = "المعرض",
                    onActionClick = onNavigateTeachers,
                    modifier = Modifier
                        .widthIn(max = 820.dp)
                        .padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 820.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(gallery.take(6), key = { it.id }) { photo ->
                        Box(
                            modifier = Modifier
                                .size(width = 148.dp, height = 104.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(onClick = onNavigateTeachers)
                        ) {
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
                                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))))
                            )
                            Text(
                                text = photo.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                            )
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
            onViewCourses = onNavigateCourses
        )
    }
}
