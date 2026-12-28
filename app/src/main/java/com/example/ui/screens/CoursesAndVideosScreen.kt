package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Course
import com.example.data.CourseEnrollment
import com.example.data.VideoLesson
import com.example.ui.components.AcademyMediaImage
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.Amber500
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoursesAndVideosScreen(
    courses: List<Course>,
    videos: List<VideoLesson>,
    enrollments: List<CourseEnrollment>,
    onOpenVideo: (VideoLesson) -> Unit,
    onRedeemCourse: (Course) -> Unit,
    onAddFromDashboard: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Courses, 1 = Videos
    var selectedFilter by remember { mutableStateOf("الكل") }
    var inspectedCourse by remember { mutableStateOf<Course?>(null) }

    val unlockedCourseIds = remember(enrollments) { enrollments.map { it.courseId }.toSet() }
    val courseMap = remember(courses) { courses.associateBy { it.id } }

    val filters = remember(courses) {
        val subjects = courses.map { it.subject }.filter { it.isNotBlank() }.distinct()
        listOf("الكل", "مدفوعة", "مجانية", "مُفعّلة") + subjects
    }

    val filteredCourses = remember(courses, selectedFilter, unlockedCourseIds) {
        when (selectedFilter) {
            "الكل" -> courses
            "مدفوعة" -> courses.filter { it.paid }
            "مجانية" -> courses.filter { !it.paid }
            "مُفعّلة" -> courses.filter { !it.paid || it.id in unlockedCourseIds }
            else -> courses.filter { it.subject == selectedFilter }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .testTag("courses_videos_segmented_row")
        ) {
            SegmentedButton(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                icon = {
                    Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            ) {
                Text("الكورسات (${courses.size})")
            }
            SegmentedButton(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                icon = {
                    Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            ) {
                Text("الفيديوهات (${videos.size})")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedTab == 0) {
            if (courses.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 820.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filters) { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (filteredCourses.isEmpty()) {
                EmptyStateCard(
                    title = "لا توجد كورسات مطابقة",
                    description = "أضف كورسات مجانية أو مدفوعة بنظام الأكواد من لوحة التحكم لتظهر للطلاب هنا.",
                    icon = Icons.Rounded.AutoStories,
                    actionLabel = "الانتقال للوحة التحكم",
                    onAction = onAddFromDashboard,
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .padding(top = 24.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 820.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredCourses, key = { it.id }) { course ->
                        val isLocked = course.paid && course.requiresCode && course.id !in unlockedCourseIds
                        val isUnlocked = course.paid && course.id in unlockedCourseIds
                        Surface(
                            onClick = { inspectedCourse = course },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            border = BorderStroke(
                                1.dp,
                                if (isUnlocked) SuccessGreen.copy(alpha = 0.55f)
                                else if (isLocked) Amber500.copy(alpha = 0.45f)
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 8.5f)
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
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Surface(shape = RoundedCornerShape(50), color = Sapphire900.copy(alpha = 0.85f)) {
                                                Text(
                                                    text = course.subject,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                            if (course.featured) {
                                                Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.92f)) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = Amber500, modifier = Modifier.size(12.dp))
                                                        Spacer(modifier = Modifier.width(3.dp))
                                                        Text("مميز", style = MaterialTheme.typography.labelSmall, color = Sapphire900, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }

                                        if (isLocked) {
                                            Surface(shape = RoundedCornerShape(50), color = Amber500) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.Rounded.Lock, contentDescription = "يتطلب كود", tint = Sapphire900, modifier = Modifier.size(13.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("مدفوع بكود", style = MaterialTheme.typography.labelSmall, color = Sapphire900, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        } else if (isUnlocked) {
                                            Surface(shape = RoundedCornerShape(50), color = SuccessGreen) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.Rounded.LockOpen, contentDescription = "تم التفعيل", tint = Color.White, modifier = Modifier.size(13.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("مُفعّل لك", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(course.title, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    if (course.description.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = course.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = course.teacherName.ifBlank { "مدرس الأكاديمية" },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (isLocked) {
                                            Button(
                                                onClick = { onRedeemCourse(course) },
                                                colors = ButtonDefaults.buttonColors(containerColor = Amber500, contentColor = Sapphire900),
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "افتح (${course.priceText.ifBlank { "${course.priceAmount} ج.م" }})",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        } else {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.secondaryContainer
                                            ) {
                                                Text(
                                                    text = if (course.paid) "مُفعّل" else course.priceText.ifBlank { "مجاني" },
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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
        } else {
            if (videos.isEmpty()) {
                EmptyStateCard(
                    title = "مكتبة الفيديو فارغة",
                    description = "أضف روابط فيديوهات الشرح والمراجعات (YouTube أو Vimeo أو MP4) من لوحة التحكم.",
                    icon = Icons.Rounded.PlayCircle,
                    actionLabel = "إضافة فيديو من لوحة التحكم",
                    onAction = onAddFromDashboard,
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .padding(top = 24.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 820.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(videos, key = { it.id }) { video ->
                        val linkedCourse = courseMap[video.courseId]
                        val videoLocked = linkedCourse != null &&
                            linkedCourse.paid &&
                            linkedCourse.requiresCode &&
                            linkedCourse.id !in unlockedCourseIds

                        Surface(
                            onClick = {
                                if (videoLocked && linkedCourse != null) onRedeemCourse(linkedCourse)
                                else onOpenVideo(video)
                            },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            border = BorderStroke(
                                1.dp,
                                if (videoLocked) Amber500.copy(alpha = 0.45f)
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 122.dp, height = 88.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                ) {
                                    AcademyMediaImage(
                                        imageKey = video.imageKey,
                                        contentDescription = video.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.42f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (videoLocked) Amber500 else Teal600,
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (videoLocked) Icons.Rounded.Lock else Icons.Rounded.PlayArrow,
                                                    contentDescription = if (videoLocked) "يتطلب كود" else "تشغيل",
                                                    tint = if (videoLocked) Sapphire900 else Color.White,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (video.durationText.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color.Black.copy(alpha = 0.72f),
                                            modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp)
                                        ) {
                                            Text(
                                                text = video.durationText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(video.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    if (video.courseTitle.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = if (videoLocked) "مقفول • ${video.courseTitle}" else video.courseTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (videoLocked) Amber500 else MaterialTheme.colorScheme.secondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = video.teacherName.ifBlank { "درس مسجل" },
                                        style = MaterialTheme.typography.bodySmall,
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
    }

    inspectedCourse?.let { course ->
        val isLocked = course.paid && course.requiresCode && course.id !in unlockedCourseIds
        val relatedVideos = videos.filter {
            (it.courseId.isNotBlank() && it.courseId == course.id) ||
                (it.courseTitle.isNotBlank() && it.courseTitle == course.title)
        }
        ModalBottomSheet(
            onDismissRequest = { inspectedCourse = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(18.dp))
                ) {
                    AcademyMediaImage(
                        imageKey = course.imageKey,
                        imageUrl = course.imageUrl,
                        imageData = course.imageData,
                        contentDescription = course.title,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(course.title, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${course.subject} • ${course.gradeLevel.ifBlank { "جميع المستويات" }}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                if (course.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(course.description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CourseMetaChip(Icons.Rounded.Person, course.teacherName.ifBlank { "غير محدد" })
                    CourseMetaChip(Icons.Rounded.Schedule, "${course.lessonsCount} درساً / ${course.durationHours} س")
                }

                if (isLocked) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            inspectedCourse = null
                            onRedeemCourse(course)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Amber500, contentColor = Sapphire900),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Icon(Icons.Rounded.Key, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تفعيل الكورس بكود (${course.priceText.ifBlank { "${course.priceAmount} ج.م" }})", fontWeight = FontWeight.Bold)
                    }
                } else {
                    if (relatedVideos.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("دروس الفيديو المتاحة", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        relatedVideos.forEach { vid ->
                            Surface(
                                onClick = {
                                    inspectedCourse = null
                                    onOpenVideo(vid)
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.PlayCircle, contentDescription = "تشغيل", tint = MaterialTheme.colorScheme.secondary)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(vid.title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                    Text(vid.durationText, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { inspectedCourse = null }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Text("إغلاق")
                    }
                }
            }
        }
    }
}

@Composable
private fun CourseMetaChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}
