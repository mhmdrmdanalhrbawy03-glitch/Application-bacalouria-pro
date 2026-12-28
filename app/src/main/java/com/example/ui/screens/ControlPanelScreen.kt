package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.AcademyProfile
import com.example.data.Course
import com.example.data.ExamResult
import com.example.data.GalleryPhoto
import com.example.data.InteractiveExam
import com.example.data.Teacher
import com.example.data.VideoLesson
import com.example.ui.components.AcademyMediaImage
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.StatMetricCard
import com.example.ui.theme.Amber500
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Teal600

private sealed interface DeleteTarget {
    val label: String
    data class TeacherItem(val id: String, override val label: String) : DeleteTarget
    data class CourseItem(val id: String, override val label: String) : DeleteTarget
    data class VideoItem(val id: String, override val label: String) : DeleteTarget
    data class PhotoItem(val id: String, override val label: String) : DeleteTarget
    data class ExamItem(val id: String, override val label: String) : DeleteTarget
}

@Composable
fun ControlPanelScreen(
    profile: AcademyProfile?,
    teachers: List<Teacher>,
    courses: List<Course>,
    videos: List<VideoLesson>,
    gallery: List<GalleryPhoto>,
    exams: List<InteractiveExam>,
    results: List<ExamResult>,
    userEmail: String?,
    onEditProfile: () -> Unit,
    onAddOrEditTeacher: (Teacher?) -> Unit,
    onDeleteTeacher: (String) -> Unit,
    onAddOrEditCourse: (Course?) -> Unit,
    onDeleteCourse: (String) -> Unit,
    onAddOrEditVideo: (VideoLesson?) -> Unit,
    onDeleteVideo: (String) -> Unit,
    onAddOrEditPhoto: (GalleryPhoto?) -> Unit,
    onDeletePhoto: (String) -> Unit,
    onAddOrEditExam: (InteractiveExam?) -> Unit,
    onDeleteExam: (String) -> Unit,
    onSeedStarter: () -> Unit,
    onSignOut: () -> Unit
) {
    var section by remember { mutableIntStateOf(0) } // 0=Courses, 1=Teachers, 2=Videos, 3=Gallery, 4=Exams
    var deleteTarget by remember { mutableStateOf<DeleteTarget?>(null) }

    val avgScore = remember(results) {
        if (results.isEmpty()) "—" else "${results.map { it.score }.average().toInt()}%"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Academy Identity Header Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Sapphire800,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 820.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                        ) {
                            AcademyMediaImage(
                                imageKey = profile?.heroImageKey ?: "hero",
                                imageUrl = profile?.heroImageUrl.orEmpty(),
                                imageData = profile?.heroImageData.orEmpty(),
                                contentDescription = profile?.name ?: "الأكاديمية",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "لوحة التحكم والإدارة",
                                style = MaterialTheme.typography.labelMedium,
                                color = Amber500
                            )
                            Text(
                                text = profile?.name?.takeIf { it.isNotBlank() } ?: "منار أكاديمي",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!userEmail.isNullOrBlank()) {
                                Text(
                                    text = userEmail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onEditProfile,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Teal600,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_edit_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تخصيص الاسم والهوية", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = "تسجيل الخروج",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Quick Analytics Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 820.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard("الطلاب", "${profile?.studentsCount ?: 0}", Icons.Rounded.Groups, Sapphire800, Modifier.weight(1f))
                StatMetricCard("المحاولات", "${results.size}", Icons.Rounded.Quiz, Teal600, Modifier.weight(1f))
                StatMetricCard("متوسط الدرجات", avgScore, Icons.Rounded.AutoAwesome, Amber500, Modifier.weight(1f))
            }
        }

        if (teachers.isEmpty() && courses.isEmpty() && exams.isEmpty()) {
            item {
                OutlinedButton(
                    onClick = onSeedStarter,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 820.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تعبئة الأكاديمية بنموذج تعليمي جاهز للتعديل")
                }
            }
        }

        // Management Section Selector Chips
        item {
            val sections = listOf(
                Triple(0, "الكورسات (${courses.size})", Icons.Rounded.AutoStories),
                Triple(1, "المدرسون (${teachers.size})", Icons.Rounded.Groups),
                Triple(2, "الفيديوهات (${videos.size})", Icons.Rounded.VideoLibrary),
                Triple(3, "الصور (${gallery.size})", Icons.Rounded.PhotoLibrary),
                Triple(4, "الامتحانات (${exams.size})", Icons.Rounded.Quiz)
            )
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 820.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sections) { (idx, label, icon) ->
                    FilterChip(
                        selected = section == idx,
                        onClick = { section = idx },
                        label = { Text(label) },
                        leadingIcon = {
                            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    )
                }
            }
        }

        // Add New Button for Selected Section
        item {
            val (btnText, onAdd) = when (section) {
                0 -> "إضافة كورس جديد" to { onAddOrEditCourse(null) }
                1 -> "إضافة مدرس جديد" to { onAddOrEditTeacher(null) }
                2 -> "إضافة فيديو تعليمي" to { onAddOrEditVideo(null) }
                3 -> "إضافة صورة للمعرض" to { onAddOrEditPhoto(null) }
                else -> "إنشاء امتحان تفاعلي" to { onAddOrEditExam(null) }
            }
            Button(
                onClick = onAdd,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 820.dp)
                    .height(50.dp)
                    .testTag("dashboard_add_item_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(btnText, style = MaterialTheme.typography.labelLarge)
            }
        }

        // Managed Items List
        when (section) {
            0 -> items(courses, key = { it.id }) { item ->
                ManagedItemRow(
                    title = item.title,
                    subtitle = "${item.subject} • ${item.teacherName.ifBlank { "بدون مدرس" }} • ${item.priceText.ifBlank { "—" }}",
                    onEdit = { onAddOrEditCourse(item) },
                    onDelete = { deleteTarget = DeleteTarget.CourseItem(item.id, item.title) }
                )
            }
            1 -> items(teachers, key = { it.id }) { item ->
                ManagedItemRow(
                    title = item.name,
                    subtitle = "${item.specialty} • خبرة ${item.experienceYears} سنوات",
                    onEdit = { onAddOrEditTeacher(item) },
                    onDelete = { deleteTarget = DeleteTarget.TeacherItem(item.id, item.name) }
                )
            }
            2 -> items(videos, key = { it.id }) { item ->
                ManagedItemRow(
                    title = item.title,
                    subtitle = "${item.courseTitle.ifBlank { "درس عام" }} • ${item.durationText.ifBlank { "فيديو" }}",
                    onEdit = { onAddOrEditVideo(item) },
                    onDelete = { deleteTarget = DeleteTarget.VideoItem(item.id, item.title) }
                )
            }
            3 -> items(gallery, key = { it.id }) { item ->
                ManagedItemRow(
                    title = item.title,
                    subtitle = "${item.category} • ${item.caption.ifBlank { "صورة بالمعرض" }}",
                    onEdit = { onAddOrEditPhoto(item) },
                    onDelete = { deleteTarget = DeleteTarget.PhotoItem(item.id, item.title) }
                )
            }
            else -> items(exams, key = { it.id }) { item ->
                ManagedItemRow(
                    title = item.title,
                    subtitle = "${item.subject} • ${item.questions.size} أسئلة • ${item.durationMinutes} د",
                    onEdit = { onAddOrEditExam(item) },
                    onDelete = { deleteTarget = DeleteTarget.ExamItem(item.id, item.title) }
                )
            }
        }
    }

    deleteTarget?.let { target ->
        ConfirmDeleteDialog(
            title = "تأكيد الحذف",
            message = "هل تريد بالتأكيد حذف «${target.label}»؟ لا يمكن التراجع عن هذا الإجراء.",
            onConfirm = {
                when (target) {
                    is DeleteTarget.CourseItem -> onDeleteCourse(target.id)
                    is DeleteTarget.TeacherItem -> onDeleteTeacher(target.id)
                    is DeleteTarget.VideoItem -> onDeleteVideo(target.id)
                    is DeleteTarget.PhotoItem -> onDeletePhoto(target.id)
                    is DeleteTarget.ExamItem -> onDeleteExam(target.id)
                }
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
private fun ManagedItemRow(
    title: String,
    subtitle: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 820.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "تعديل $title",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "حذف $title",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
