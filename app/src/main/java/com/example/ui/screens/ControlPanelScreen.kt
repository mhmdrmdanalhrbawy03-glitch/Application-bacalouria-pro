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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.AcademyProfile
import com.example.data.AccessCode
import com.example.data.AppUpdateConfig
import com.example.data.Course
import com.example.data.CourseEnrollment
import com.example.data.ExamResult
import com.example.data.GalleryPhoto
import com.example.data.InteractiveExam
import com.example.data.StudyMaterial
import com.example.data.Teacher
import com.example.data.VideoLesson
import com.example.ui.components.AcademyMediaImage
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.StatMetricCard
import com.example.ui.theme.Amber500
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600

private sealed interface DeleteTarget {
    val label: String
    data class TeacherItem(val id: String, override val label: String) : DeleteTarget
    data class CourseItem(val id: String, override val label: String) : DeleteTarget
    data class VideoItem(val id: String, override val label: String) : DeleteTarget
    data class PhotoItem(val id: String, override val label: String) : DeleteTarget
    data class ExamItem(val id: String, override val label: String) : DeleteTarget
    data class CodeItem(val id: String, override val label: String) : DeleteTarget
    data class MaterialItem(val id: String, override val label: String) : DeleteTarget
}

@Composable
fun ControlPanelScreen(
    profile: AcademyProfile?,
    teachers: List<Teacher>,
    courses: List<Course>,
    videos: List<VideoLesson>,
    materials: List<StudyMaterial>,
    gallery: List<GalleryPhoto>,
    exams: List<InteractiveExam>,
    results: List<ExamResult>,
    accessCodes: List<AccessCode>,
    enrollments: List<CourseEnrollment>,
    appUpdateConfig: AppUpdateConfig?,
    userEmail: String?,
    onEditProfile: () -> Unit,
    onQuickRename: () -> Unit,
    onAddOrEditTeacher: (Teacher?) -> Unit,
    onToggleTeacherAvailable: (String, Boolean) -> Unit,
    onDeleteTeacher: (String) -> Unit,
    onAddOrEditCourse: (Course?) -> Unit,
    onDeleteCourse: (String) -> Unit,
    onAddOrEditVideo: (VideoLesson?) -> Unit,
    onDeleteVideo: (String) -> Unit,
    onAddOrEditMaterial: (StudyMaterial?) -> Unit,
    onDeleteMaterial: (String) -> Unit,
    onAddOrEditPhoto: (GalleryPhoto?) -> Unit,
    onDeletePhoto: (String) -> Unit,
    onAddOrEditExam: (InteractiveExam?) -> Unit,
    onDeleteExam: (String) -> Unit,
    onAddAccessCode: () -> Unit,
    onGenerateBatchCodes: () -> Unit,
    onToggleCodeActive: (String, Boolean) -> Unit,
    onDeleteAccessCode: (String) -> Unit,
    onEditAppUpdate: () -> Unit,
    onPreviewMandatoryUpdate: () -> Unit,
    onCopyMessage: (String) -> Unit,
    onSeedStarter: () -> Unit,
    onSignOut: () -> Unit
) {
    var section by remember { mutableIntStateOf(0) } // 0=Codes, 1=Courses, 2=Teachers, 3=Videos, 4=Materials, 5=Gallery, 6=Exams, 7=Updates
    var deleteTarget by remember { mutableStateOf<DeleteTarget?>(null) }
    val clipboard = LocalClipboardManager.current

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
                            Text("لوحة التحكم الاحترافية", style = MaterialTheme.typography.labelMedium, color = Amber500)
                            Text(
                                text = profile?.name?.takeIf { it.isNotBlank() } ?: "منار أكاديمي",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!userEmail.isNullOrBlank()) {
                                Text(userEmail, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.72f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        IconButton(onClick = onQuickRename) {
                            Icon(Icons.Rounded.Edit, contentDescription = "تغيير الاسم", tint = Amber500)
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onEditProfile,
                            colors = ButtonDefaults.buttonColors(containerColor = Teal600, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("dashboard_edit_profile_button")
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("الهوية والإعلانات", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "تسجيل الخروج", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Analytics Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 820.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard("الأكواد", "${accessCodes.size}", Icons.Rounded.Key, Amber500, Modifier.weight(1f))
                StatMetricCard("اشتراكات مفعلة", "${enrollments.size}", Icons.Rounded.AutoStories, Teal600, Modifier.weight(1f))
                StatMetricCard("متوسط الدرجات", avgScore, Icons.Rounded.AutoAwesome, Sapphire800, Modifier.weight(1f))
            }
        }

        if (teachers.isEmpty() && courses.isEmpty() && exams.isEmpty()) {
            item {
                OutlinedButton(
                    onClick = onSeedStarter,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 820.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تعبئة الأكاديمية بنموذج جاهز + أكواد تفعيل")
                }
            }
        }

        // Management Section Selector
        item {
            val sections = listOf(
                Triple(0, "الأكواد (${accessCodes.size})", Icons.Rounded.Key),
                Triple(1, "الكورسات (${courses.size})", Icons.Rounded.AutoStories),
                Triple(2, "المدرسون (${teachers.size})", Icons.Rounded.Groups),
                Triple(3, "الفيديو (${videos.size})", Icons.Rounded.VideoLibrary),
                Triple(4, "الملفات (${materials.size})", Icons.Rounded.Description),
                Triple(5, "الصور (${gallery.size})", Icons.Rounded.PhotoLibrary),
                Triple(6, "الامتحانات (${exams.size})", Icons.Rounded.Quiz),
                Triple(7, "التحديثات", Icons.Rounded.SystemUpdate)
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth().widthIn(max = 820.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sections) { (idx, label, icon) ->
                    FilterChip(
                        selected = section == idx,
                        onClick = { section = idx },
                        label = { Text(label) },
                        leadingIcon = { Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }
        }

        // Primary Add Action(s)
        item {
            if (section == 0) {
                Row(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 820.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onAddAccessCode,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Sapphire800),
                        modifier = Modifier.weight(1f).height(50.dp).testTag("dashboard_add_code_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إنشاء كود", maxLines = 1)
                    }
                    Button(
                        onClick = onGenerateBatchCodes,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                        modifier = Modifier.weight(1f).height(50.dp).testTag("dashboard_batch_codes_button")
                    ) {
                        Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("توليد 5 أكواد", maxLines = 1)
                    }
                }
            } else if (section == 7) {
                Button(
                    onClick = onEditAppUpdate,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Sapphire800),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 820.dp).height(50.dp).testTag("dashboard_edit_update_button")
                ) {
                    Icon(Icons.Rounded.SystemUpdate, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("إعداد ونشر تحديث إجباري داخل التطبيق", style = MaterialTheme.typography.labelLarge)
                }
            } else {
                val (btnText, onAdd) = when (section) {
                    1 -> "إضافة كورس (مجاني أو مدفوع)" to { onAddOrEditCourse(null) }
                    2 -> "إضافة مدرس جديد" to { onAddOrEditTeacher(null) }
                    3 -> "إضافة فيديو تعليمي" to { onAddOrEditVideo(null) }
                    4 -> "إضافة ملف / ملزمة PDF" to { onAddOrEditMaterial(null) }
                    5 -> "إضافة صورة للمعرض" to { onAddOrEditPhoto(null) }
                    else -> "إنشاء امتحان تفاعلي" to { onAddOrEditExam(null) }
                }
                Button(
                    onClick = onAdd,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 820.dp).height(50.dp).testTag("dashboard_add_item_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(btnText, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Managed Lists
        when (section) {
            0 -> items(accessCodes, key = { it.id }) { code ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    border = BorderStroke(1.dp, if (code.active) Teal600.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 820.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (code.active) Amber500.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = code.code,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (code.active) Sapphire800 else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            IconButton(onClick = {
                                clipboard.setText(AnnotatedString(code.code))
                                onCopyMessage("تم نسخ الكود: ${code.code}")
                            }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ الكود", tint = MaterialTheme.colorScheme.secondary)
                            }
                            Switch(
                                checked = code.active,
                                onCheckedChange = { onToggleCodeActive(code.id, it) }
                            )
                            IconButton(onClick = { deleteTarget = DeleteTarget.CodeItem(code.id, code.code) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف الكود", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = code.courseTitle.ifBlank { "جميع الكورسات المدفوعة (VIP)" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "الاستخدام: ${code.usedCount} / ${code.maxUses}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (code.usedCount >= code.maxUses) MaterialTheme.colorScheme.error else SuccessGreen
                            )
                        }
                        if (code.note.isNotBlank()) {
                            Text(code.note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            1 -> items(courses, key = { it.id }) { item ->
                ManagedItemRow(
                    title = item.title,
                    subtitle = "${if (item.paid) "مدفوع" else "مجاني"} • ${item.subject} • ${item.priceText.ifBlank { "—" }}",
                    onEdit = { onAddOrEditCourse(item) },
                    onDelete = { deleteTarget = DeleteTarget.CourseItem(item.id, item.title) }
                )
            }

            2 -> items(teachers, key = { it.id }) { item ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 820.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (item.availableNow) SuccessGreen else MaterialTheme.colorScheme.outline)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = "${item.specialty} • ${if (item.availableNow) "متاح الآن" else "غير متاح"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (item.availableNow) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        Switch(
                            checked = item.availableNow,
                            onCheckedChange = { onToggleTeacherAvailable(item.id, it) }
                        )
                        IconButton(onClick = { onAddOrEditTeacher(item) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "تعديل ${item.name}", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { deleteTarget = DeleteTarget.TeacherItem(item.id, item.name) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف ${item.name}", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            3 -> items(videos, key = { it.id }) { item ->
                ManagedItemRow(
                    title = item.title,
                    subtitle = "${item.courseTitle.ifBlank { "درس عام" }} • ${item.durationText.ifBlank { "فيديو" }}",
                    onEdit = { onAddOrEditVideo(item) },
                    onDelete = { deleteTarget = DeleteTarget.VideoItem(item.id, item.title) }
                )
            }

            4 -> items(materials, key = { it.id }) { item ->
                ManagedItemRow(
                    title = item.title,
                    subtitle = "${item.fileType} • ${item.courseTitle.ifBlank { item.subject.ifBlank { "ملف عام" } }} • ${item.sizeLabel.ifBlank { "—" }}",
                    onEdit = { onAddOrEditMaterial(item) },
                    onDelete = { deleteTarget = DeleteTarget.MaterialItem(item.id, item.title) }
                )
            }

            5 -> items(gallery, key = { it.id }) { item ->
                ManagedItemRow(
                    title = item.title,
                    subtitle = "${item.category} • ${item.caption.ifBlank { "صورة بالمعرض" }}",
                    onEdit = { onAddOrEditPhoto(item) },
                    onDelete = { deleteTarget = DeleteTarget.PhotoItem(item.id, item.title) }
                )
            }

            6 -> items(exams, key = { it.id }) { item ->
                ManagedItemRow(
                    title = item.title,
                    subtitle = "${item.subject} • ${item.questions.size} أسئلة • ${item.durationMinutes} د",
                    onEdit = { onAddOrEditExam(item) },
                    onDelete = { deleteTarget = DeleteTarget.ExamItem(item.id, item.title) }
                )
            }

            else -> item {
                val cfg = appUpdateConfig
                val isMandatoryActive = cfg != null && cfg.mandatory && BuildConfig.VERSION_CODE.toLong() < cfg.minRequiredVersionCode
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    border = BorderStroke(
                        1.dp,
                        if (isMandatoryActive) Color(0xFFEF4444).copy(alpha = 0.6f)
                        else Teal600.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 820.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (cfg?.mandatory == true) Icons.Rounded.Lock else Icons.Rounded.SystemUpdate,
                                contentDescription = null,
                                tint = if (cfg?.mandatory == true) Color(0xFFDC2626) else Teal600
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "إصدار التطبيق المثبت: v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "الأحدث بالسحابة: v${cfg?.latestVersionName ?: "1.0"} (Build ${cfg?.latestVersionCode ?: 1}) • الحد الإجباري: ${cfg?.minRequiredVersionCode ?: 1}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = "عند رفع «الحد الأدنى الإجباري» أعلى من رقم إصدار المستخدم وتفعيل وضع الإجبار، يُقفل التطبيق بالكامل وتظهر شاشة التنزيل والتثبيت الداخلي من رابط APK (مثل GitHub Releases) بدون إمكانية التخطي.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = onPreviewMandatoryUpdate,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).testTag("preview_mandatory_update_button")
                            ) {
                                Text("معاينة شاشة القفل")
                            }
                            Button(
                                onClick = onEditAppUpdate,
                                colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("تعديل الإعدادات")
                            }
                        }
                    }
                }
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
                    is DeleteTarget.MaterialItem -> onDeleteMaterial(target.id)
                    is DeleteTarget.PhotoItem -> onDeletePhoto(target.id)
                    is DeleteTarget.ExamItem -> onDeleteExam(target.id)
                    is DeleteTarget.CodeItem -> onDeleteAccessCode(target.id)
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
        modifier = Modifier.fillMaxWidth().widthIn(max = 820.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondary)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Rounded.Edit, contentDescription = "تعديل $title", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف $title", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
