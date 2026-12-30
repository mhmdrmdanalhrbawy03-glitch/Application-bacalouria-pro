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
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Slideshow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.TextButton
import com.example.data.BuiltInBookGuide
import com.example.data.BuiltInQuranContent
import com.example.data.Course
import com.example.data.CourseEnrollment
import com.example.data.IslamicLesson
import com.example.data.StudyMaterial
import com.example.data.VideoLesson
import com.example.ui.components.AcademyMediaImage
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoursesAndVideosScreen(
    courses: List<Course>,
    videos: List<VideoLesson>,
    audioRecitations: List<VideoLesson> = BuiltInQuranContent.audioRecitations,
    materials: List<StudyMaterial>,
    enrollments: List<CourseEnrollment>,
    initialSubTab: Int = 0,
    isSyncingMedia: Boolean = false,
    onRefreshLiveMedia: (() -> Unit)? = null,
    onConsumeInitialSubTab: () -> Unit = {},
    onOpenVideo: (VideoLesson) -> Unit,
    onOpenMaterial: (StudyMaterial) -> Unit,
    onRedeemCourse: (Course) -> Unit,
    onAddFromDashboard: (() -> Unit)? = null
) {
    var selectedTab by remember { mutableIntStateOf(initialSubTab.coerceIn(0, 3)) } // 0=Courses, 1=Videos/Live/Audio, 2=Books, 3=Lessons
    var mediaMode by remember { mutableIntStateOf(0) } // 0=Real MP4 Videos, 1=Live Haramain TV, 2=MP3 Recitations
    var selectedFilter by remember { mutableStateOf("الكل") }
    var videoSearchQuery by remember { mutableStateOf("") }
    var selectedReciterFilter by remember { mutableStateOf("الكل") }
    var inspectedCourse by remember { mutableStateOf<Course?>(null) }
    var inspectedLesson by remember { mutableStateOf<IslamicLesson?>(null) }
    var inspectedBook by remember { mutableStateOf<BuiltInBookGuide?>(null) }

    LaunchedEffect(initialSubTab) {
        if (initialSubTab in 0..3 && initialSubTab != selectedTab) {
            selectedTab = initialSubTab
            onConsumeInitialSubTab()
        }
    }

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
                .widthIn(max = 640.dp)
                .testTag("courses_videos_segmented_row")
        ) {
            SegmentedButton(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 4),
                icon = {
                    Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            ) {
                Text("الدورات", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            SegmentedButton(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 4),
                icon = {
                    Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            ) {
                Text("فيديو", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            SegmentedButton(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                shape = SegmentedButtonDefaults.itemShape(index = 2, count = 4),
                icon = {
                    Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            ) {
                Text("الكتب", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            SegmentedButton(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3 },
                shape = SegmentedButtonDefaults.itemShape(index = 3, count = 4),
                icon = {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            ) {
                Text("عبر", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                    title = "لا توجد دورات قرآنية مطابقة",
                    description = if (onAddFromDashboard != null) {
                        "أضف دورات تجويد وتحفيظ وتفسير (مجانية أو بكود تفعيل) من لوحة التحكم."
                    } else {
                        "سيتم إضافة الدورات وحلقات القرآن قريبًا من قِبل الإدارة."
                    },
                    icon = Icons.Rounded.AutoStories,
                    actionLabel = if (onAddFromDashboard != null) "الانتقال للوحة التحكم" else null,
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
                                                text = course.teacherName.ifBlank { "نور القرآن" },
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
        } else if (selectedTab == 1) {
            val activePool = remember(videos, audioRecitations, mediaMode) {
                when (mediaMode) {
                    1 -> videos.filter { it.mediaKind == "live" || it.videoUrl.lowercase(Locale.US).contains(".m3u8") }
                    2 -> audioRecitations
                    else -> videos.filter {
                        it.mediaKind != "live" && it.mediaKind != "audio" &&
                            !it.videoUrl.lowercase(Locale.US).contains(".m3u8")
                    }
                }
            }
            val liveCount = remember(videos) {
                videos.count { it.mediaKind == "live" || it.videoUrl.lowercase(Locale.US).contains(".m3u8") }
            }
            val mp4Count = remember(videos) {
                videos.count {
                    it.mediaKind != "live" && it.mediaKind != "audio" &&
                        !it.videoUrl.lowercase(Locale.US).contains(".m3u8")
                }
            }

            // Real Video / Live TV / Audio Mode Chips
            LazyRow(
                modifier = Modifier.fillMaxWidth().widthIn(max = 820.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    FilterChip(
                        selected = mediaMode == 0,
                        onClick = {
                            mediaMode = 0
                            selectedReciterFilter = "الكل"
                        },
                        leadingIcon = { Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("مرئيات ودروس ($mp4Count)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Sapphire800,
                            selectedLabelColor = Amber500,
                            selectedLeadingIconColor = Amber500
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = mediaMode == 1,
                        onClick = {
                            mediaMode = 1
                            selectedReciterFilter = "الكل"
                        },
                        leadingIcon = { Icon(Icons.Rounded.LiveTv, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("بث مباشر ($liveCount)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFDC2626),
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = mediaMode == 2,
                        onClick = {
                            mediaMode = 2
                            selectedReciterFilter = "الكل"
                        },
                        leadingIcon = { Icon(Icons.Rounded.GraphicEq, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("تلاوات MP3 (${audioRecitations.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Teal600,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        )
                    )
                }
                if (onRefreshLiveMedia != null) {
                    item {
                        TextButton(
                            onClick = onRefreshLiveMedia,
                            enabled = !isSyncingMedia
                        ) {
                            if (isSyncingMedia) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = Teal600)
                            } else {
                                Icon(Icons.Rounded.Refresh, contentDescription = "تحديث الفيديوهات", modifier = Modifier.size(16.dp), tint = Teal600)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isSyncingMedia) "جاري الجلب..." else "جلب المزيد", color = Teal600, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))

            if (activePool.isEmpty()) {
                EmptyStateCard(
                    title = "لا توجد مقاطع في هذا القسم",
                    description = if (onRefreshLiveMedia != null) {
                        "اضغط «جلب المزيد» لتحديث القائمة من مكتبة MP3Quran الرسمية مباشرة."
                    } else {
                        "سيتم إضافة المحتوى قريبًا."
                    },
                    icon = Icons.Rounded.PlayCircle,
                    actionLabel = if (onRefreshLiveMedia != null) "تحديث القائمة" else null,
                    onAction = onRefreshLiveMedia,
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .padding(top = 24.dp)
                )
            } else {
                val reciterFilters = remember(activePool) {
                    listOf("الكل") + activePool.map { it.teacherName }.filter { it.isNotBlank() }.distinct()
                }
                val filteredVideos = remember(activePool, videoSearchQuery, selectedReciterFilter) {
                    activePool.filter { v ->
                        val q = videoSearchQuery.trim()
                        val matchesQuery = q.isEmpty() ||
                            v.title.contains(q, ignoreCase = true) ||
                            v.teacherName.contains(q, ignoreCase = true) ||
                            v.courseTitle.contains(q, ignoreCase = true)
                        val matchesReciter = selectedReciterFilter == "الكل" || v.teacherName == selectedReciterFilter
                        matchesQuery && matchesReciter
                    }
                }
                OutlinedTextField(
                    value = videoSearchQuery,
                    onValueChange = { videoSearchQuery = it },
                    placeholder = {
                        Text(
                            when (mediaMode) {
                                1 -> "ابحث في القنوات المباشرة..."
                                2 -> "ابحث عن سورة أو قارئ..."
                                else -> "ابحث في الفيديوهات أو المشايخ..."
                            }
                        )
                    },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (videoSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { videoSearchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "مسح")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 820.dp)
                )
                if (reciterFilters.size > 2) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        modifier = Modifier.fillMaxWidth().widthIn(max = 820.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(reciterFilters) { r ->
                            FilterChip(
                                selected = selectedReciterFilter == r,
                                onClick = { selectedReciterFilter = r },
                                label = { Text(r, maxLines = 1) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 820.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredVideos, key = { it.id }) { video ->
                        val linkedCourse = courseMap[video.courseId]
                        val videoLocked = linkedCourse != null &&
                            linkedCourse.paid &&
                            linkedCourse.requiresCode &&
                            linkedCourse.id !in unlockedCourseIds
                        val isLive = video.mediaKind == "live" || video.videoUrl.lowercase(Locale.US).contains(".m3u8")
                        val isAudio = video.mediaKind == "audio" || video.videoUrl.lowercase(Locale.US).endsWith(".mp3")

                        Surface(
                            onClick = {
                                if (videoLocked && linkedCourse != null) onRedeemCourse(linkedCourse)
                                else onOpenVideo(video)
                            },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            border = BorderStroke(
                                if (isLive) 1.4.dp else 1.dp,
                                when {
                                    isLive -> Color(0xFFDC2626).copy(alpha = 0.6f)
                                    videoLocked -> Amber500.copy(alpha = 0.45f)
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 128.dp, height = 88.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Sapphire900)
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
                                            .background(Color.Black.copy(alpha = 0.34f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = when {
                                                videoLocked -> Amber500
                                                isLive -> Color(0xFFDC2626)
                                                isAudio -> Amber500
                                                else -> Teal600
                                            },
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = when {
                                                        videoLocked -> Icons.Rounded.Lock
                                                        isLive -> Icons.Rounded.LiveTv
                                                        isAudio -> Icons.Rounded.GraphicEq
                                                        else -> Icons.Rounded.PlayArrow
                                                    },
                                                    contentDescription = if (videoLocked) "يتطلب كود" else "تشغيل",
                                                    tint = if (videoLocked || isAudio) Sapphire900 else Color.White,
                                                    modifier = Modifier.size(21.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (video.durationText.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (isLive) Color(0xFFDC2626) else Color.Black.copy(alpha = 0.78f),
                                            modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp)
                                        ) {
                                            Text(
                                                text = video.durationText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = if (isLive) FontWeight.Bold else FontWeight.Normal,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(video.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    if (video.courseTitle.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = if (videoLocked) "مقفول • ${video.courseTitle}" else video.courseTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = when {
                                                videoLocked -> Amber500
                                                isLive -> Color(0xFFDC2626)
                                                else -> MaterialTheme.colorScheme.secondary
                                            },
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = video.teacherName.ifBlank { "فيديو قرآني" },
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
        } else if (selectedTab == 2) {
            val builtInBooks = BuiltInQuranContent.builtInBooks
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "كتيبات وملخصات جاهزة بدون إنترنت",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Sapphire800
                    )
                }
                items(builtInBooks, key = { it.id }) { book ->
                    Surface(
                        onClick = { inspectedBook = book },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, Teal600.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Sapphire800.copy(alpha = 0.1f),
                                modifier = Modifier.size(54.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = Sapphire800, modifier = Modifier.size(26.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(book.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(book.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.height(5.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = Teal600.copy(alpha = 0.12f)) {
                                        Text(book.category, style = MaterialTheme.typography.labelSmall, color = Teal600, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                                    }
                                    Text("${book.pagesLabel} • بدون إنترنت", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                                }
                            }
                        }
                    }
                }
                if (materials.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "ملفات وكتب السحابة المرفوعة",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Sapphire800
                        )
                    }
                    items(materials, key = { it.id }) { mat ->
                        val linkedCourse = courseMap[mat.courseId]
                        val matLocked = linkedCourse != null &&
                            linkedCourse.paid &&
                            linkedCourse.requiresCode &&
                            linkedCourse.id !in unlockedCourseIds
                        val upperType = mat.fileType.uppercase(Locale.US)
                        val (typeColor, typeIcon) = when (upperType) {
                            "PDF" -> Color(0xFFDC2626) to Icons.Rounded.PictureAsPdf
                            "DOCX" -> Color(0xFF2563EB) to Icons.Rounded.Description
                            "PPT" -> Color(0xFFEA580C) to Icons.Rounded.Slideshow
                            "IMAGE" -> Teal600 to Icons.Rounded.Image
                            "ZIP" -> Color(0xFF7C3AED) to Icons.Rounded.FolderZip
                            else -> Sapphire900 to Icons.Rounded.Description
                        }

                        Surface(
                            onClick = {
                                if (matLocked && linkedCourse != null) onRedeemCourse(linkedCourse)
                                else onOpenMaterial(mat)
                            },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            border = BorderStroke(
                                1.dp,
                                if (matLocked) Amber500.copy(alpha = 0.5f)
                                else typeColor.copy(alpha = 0.28f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (matLocked) Amber500.copy(alpha = 0.16f) else typeColor.copy(alpha = 0.12f),
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (matLocked) Icons.Rounded.Lock else typeIcon,
                                            contentDescription = upperType,
                                            tint = if (matLocked) Amber500 else typeColor,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mat.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (mat.description.isNotBlank()) {
                                        Text(
                                            text = mat.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = typeColor.copy(alpha = 0.12f)
                                        ) {
                                            Text(
                                                text = upperType,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = typeColor,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (mat.sizeLabel.isNotBlank()) {
                                            Text(mat.sizeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        if (mat.pagesCount > 0L) {
                                            Text("${mat.pagesCount} صفحة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        if (matLocked) {
                                            Text("مقفول بكود", style = MaterialTheme.typography.labelSmall, color = Amber500, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val lessons = BuiltInQuranContent.lessonsAndReflections
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(lessons, key = { it.id }) { lesson ->
                    Surface(
                        onClick = { inspectedLesson = lesson },
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, Amber600.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Sapphire800.copy(alpha = 0.1f)
                                ) {
                                    Text(
                                        text = lesson.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Sapphire800,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = "${lesson.readMinutes} دقائق قراءة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Teal600
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Sapphire900
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = lesson.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Amber500.copy(alpha = 0.14f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "العبرة: ${lesson.keyLesson}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Amber600,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    inspectedLesson?.let { lesson ->
        ModalBottomSheet(
            onDismissRequest = { inspectedLesson = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(shape = RoundedCornerShape(50), color = Teal600.copy(alpha = 0.14f)) {
                    Text(
                        text = "${lesson.category} • ${lesson.readMinutes} دقائق",
                        style = MaterialTheme.typography.labelSmall,
                        color = Teal600,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Sapphire900
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Sapphire800.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Amber600.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = lesson.referenceAyah,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = Sapphire800,
                        modifier = Modifier.padding(14.dp)
                    )
                }
                Text(
                    text = lesson.body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Amber500.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Amber600.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("الدرس والعبرة العملية", style = MaterialTheme.typography.labelLarge, color = Amber600, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(lesson.keyLesson, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    }
                }
                Button(
                    onClick = { inspectedLesson = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Sapphire800, contentColor = Amber500),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("تمت القراءة", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    inspectedBook?.let { book ->
        ModalBottomSheet(
            onDismissRequest = { inspectedBook = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(shape = RoundedCornerShape(50), color = Teal600.copy(alpha = 0.14f)) {
                    Text(
                        text = "${book.category} • ${book.pagesLabel} • متاح بدون إنترنت",
                        style = MaterialTheme.typography.labelSmall,
                        color = Teal600,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(book.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Sapphire900)
                Text(book.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                book.chapters.forEach { (heading, content) ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, Sapphire800.copy(alpha = 0.12f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(heading, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Sapphire800)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(content, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                Button(
                    onClick = { inspectedBook = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Sapphire800, contentColor = Amber500),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("إغلاق الكتاب", fontWeight = FontWeight.Bold)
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
                    val relatedMaterials = materials.filter {
                        (it.courseId.isNotBlank() && it.courseId == course.id) ||
                            (it.courseTitle.isNotBlank() && it.courseTitle == course.title)
                    }
                    if (relatedMaterials.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text("الملفات والملازم المرفقة", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        relatedMaterials.forEach { mat ->
                            Surface(
                                onClick = {
                                    inspectedCourse = null
                                    onOpenMaterial(mat)
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = "فتح الملف", tint = Color(0xFFDC2626))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(mat.title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                    Text(mat.sizeLabel.ifBlank { mat.fileType }, style = MaterialTheme.typography.labelSmall)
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
