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
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.AcademyProfile
import com.example.data.AccessCode
import com.example.data.AppRoles
import com.example.data.AppUpdateConfig
import com.example.data.AppUser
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
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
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
    isOwner: Boolean,
    userRole: String,
    users: List<AppUser>,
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
    onToggleUserAdmin: (AppUser, Boolean) -> Unit,
    onToggleUserDisabled: (AppUser, Boolean) -> Unit,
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
    gitHubStatusLabel: String = "",
    onCheckGitHubNow: () -> Unit = {},
    onCopyMessage: (String) -> Unit,
    onSeedStarter: () -> Unit,
    onSignOut: () -> Unit
) {
    // Hard UI guard: only owner or owner-assigned admin can view Control Panel
    if (userRole != AppRoles.ROLE_OWNER && userRole != AppRoles.ROLE_ADMIN) {
        Box(modifier = Modifier.fillMaxSize().padding(28.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(56.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("لوحة الإدارة مقفلة", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "هذه الصفحة مخصصة لمالك المنصة والمشرفين المعتمدين فقط.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    // Section IDs: 8=Users(Owner), 0=Codes, 1=Courses, 2=Teachers, 3=Videos, 4=Materials, 5=Gallery, 6=Exams, 7=Updates(Owner)
    var section by remember(isOwner) { mutableIntStateOf(if (isOwner) 8 else 0) }
    var userSearch by remember { mutableStateOf("") }
    var userRoleFilter by remember { mutableStateOf("الكل") }
    var deleteTarget by remember { mutableStateOf<DeleteTarget?>(null) }
    val clipboard = LocalClipboardManager.current

    val filteredUsers = remember(users, userSearch, userRoleFilter) {
        val q = userSearch.trim().lowercase()
        users.filter { u ->
            val matchesRole = when (userRoleFilter) {
                "المشرفون" -> u.role == AppRoles.ROLE_ADMIN || AppRoles.isOwnerEmail(u.email)
                "الطلاب" -> u.role == AppRoles.ROLE_STUDENT && !AppRoles.isOwnerEmail(u.email)
                else -> true
            }
            val matchesSearch = q.isBlank() ||
                u.displayName.lowercase().contains(q) ||
                u.email.lowercase().contains(q)
            matchesRole && matchesSearch
        }
    }

    val adminsCount = remember(users) { users.count { it.role == AppRoles.ROLE_ADMIN } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Luxury Identity & Role Header
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(listOf(Sapphire900, Sapphire800, Color(0xFF0E334E)))
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(18.dp))
                            ) {
                                AcademyMediaImage(
                                    imageKey = profile?.heroImageKey ?: "hero",
                                    imageUrl = profile?.heroImageUrl.orEmpty(),
                                    imageData = profile?.heroImageData.orEmpty(),
                                    contentDescription = profile?.name ?: "نور القرآن",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isOwner) Amber500.copy(alpha = 0.2f) else Teal600.copy(alpha = 0.24f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (isOwner) Icons.Rounded.WorkspacePremium else Icons.Rounded.AdminPanelSettings,
                                            contentDescription = null,
                                            tint = if (isOwner) Amber500 else Color(0xFF5EEAD4),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isOwner) "مالك المنصة" else "مشرف معتمد",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isOwner) Amber500 else Color(0xFF5EEAD4),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = profile?.name?.takeIf { it.isNotBlank() } ?: "نور القرآن",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!userEmail.isNullOrBlank()) {
                                    Text(userEmail, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            IconButton(onClick = onQuickRename) {
                                Icon(Icons.Rounded.Edit, contentDescription = "تغيير الاسم", tint = Amber500)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HeaderMiniStat(if (isOwner) "${users.size}" else "${teachers.size}", if (isOwner) "مستخدم" else "قارئ", Modifier.weight(1f))
                            HeaderMiniStat(if (isOwner) "$adminsCount" else "${courses.size}", if (isOwner) "مشرف" else "دورة", Modifier.weight(1f))
                            HeaderMiniStat("${accessCodes.size}", "كود", Modifier.weight(1f))
                            HeaderMiniStat("${exams.size}", "اختبار", Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onEditProfile,
                                colors = ButtonDefaults.buttonColors(containerColor = Teal600, contentColor = Color.White),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("dashboard_edit_profile_button")
                            ) {
                                Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("الهوية والإعلانات", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onSignOut,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("sign_out_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "تسجيل الخروج", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        if (teachers.isEmpty() && courses.isEmpty() && exams.isEmpty()) {
            item {
                OutlinedButton(
                    onClick = onSeedStarter,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تعبئة المنصة بالمحتوى القرآني الجاهز + أكواد تفعيل")
                }
            }
        }

        // Section Chips
        item {
            val sections = buildList {
                if (isOwner) add(Triple(8, "المستخدمون (${users.size})", Icons.Rounded.ManageAccounts))
                add(Triple(0, "الأكواد (${accessCodes.size})", Icons.Rounded.Key))
                add(Triple(1, "الدورات (${courses.size})", Icons.Rounded.AutoStories))
                add(Triple(2, "القرّاء (${teachers.size})", Icons.Rounded.Groups))
                add(Triple(3, "التلاوات (${videos.size})", Icons.Rounded.VideoLibrary))
                add(Triple(4, "الكتب (${materials.size})", Icons.Rounded.Description))
                add(Triple(5, "الصور (${gallery.size})", Icons.Rounded.PhotoLibrary))
                add(Triple(6, "الاختبارات (${exams.size})", Icons.Rounded.Quiz))
                if (isOwner) add(Triple(7, "التحديثات", Icons.Rounded.SystemUpdate))
            }
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sections) { (idx, label, icon) ->
                    FilterChip(
                        selected = section == idx,
                        onClick = { section = idx },
                        label = { Text(label, maxLines = 1) },
                        leadingIcon = { Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }
        }

        // Search & Filter for Owner Users Panel
        if (section == 8 && isOwner) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = userSearch,
                        onValueChange = { userSearch = it },
                        placeholder = { Text("ابحث بالاسم أو البريد الإلكتروني...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("users_search_field")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("الكل", "المشرفون", "الطلاب").forEach { chip ->
                            FilterChip(
                                selected = userRoleFilter == chip,
                                onClick = { userRoleFilter = chip },
                                label = { Text(chip) }
                            )
                        }
                    }
                }
            }
        } else {
            // Primary Add Actions
            item {
                when (section) {
                    0 -> Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 860.dp),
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

                    7 -> if (isOwner) {
                        Button(
                            onClick = onEditAppUpdate,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Sapphire800),
                            modifier = Modifier.fillMaxWidth().widthIn(max = 860.dp).height(50.dp).testTag("dashboard_edit_update_button")
                        ) {
                            Icon(Icons.Rounded.SystemUpdate, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("إعداد ونشر تحديث إجباري داخل التطبيق")
                        }
                    }

                    else -> {
                        val (btnText, onAdd) = when (section) {
                            1 -> "إضافة دورة قرآنية" to { onAddOrEditCourse(null) }
                            2 -> "إضافة قارئ أو معلم" to { onAddOrEditTeacher(null) }
                            3 -> "إضافة تلاوة أو فيديو" to { onAddOrEditVideo(null) }
                            4 -> "إضافة كتاب أو ملف PDF" to { onAddOrEditMaterial(null) }
                            5 -> "إضافة صورة للمعرض" to { onAddOrEditPhoto(null) }
                            else -> "إنشاء اختبار قرآني تفاعلي" to { onAddOrEditExam(null) }
                        }
                        Button(
                            onClick = onAdd,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().widthIn(max = 860.dp).height(50.dp).testTag("dashboard_add_item_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(btnText, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Section Lists
        when (section) {
            8 -> {
                if (!isOwner) {
                    item {
                        Text("إدارة المستخدمين متاحة لمالك المنصة فقط.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else if (filteredUsers.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth().widthIn(max = 860.dp)
                        ) {
                            Text(
                                text = "لا يوجد مستخدمون مطابقون للبحث حالياً.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(24.dp)
                            )
                        }
                    }
                } else {
                    items(filteredUsers, key = { it.id.ifBlank { it.uid } }) { userItem ->
                        val isOwnerRow = AppRoles.isOwnerEmail(userItem.email) || userItem.role == AppRoles.ROLE_OWNER
                        val isAdminRow = userItem.role == AppRoles.ROLE_ADMIN
                        val accent = when {
                            isOwnerRow -> Amber600
                            isAdminRow -> Teal600
                            else -> Sapphire800
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, accent.copy(alpha = if (isOwnerRow || isAdminRow) 0.45f else 0.22f)),
                            modifier = Modifier.fillMaxWidth().widthIn(max = 860.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(accent.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = (userItem.displayName.ifBlank { userItem.email }).firstOrNull()?.uppercase() ?: "م",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = accent
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = userItem.displayName.ifBlank { "مستخدم جديد" },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = userItem.email,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = accent.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = when {
                                                isOwnerRow -> "مالك"
                                                isAdminRow -> "مشرف"
                                                else -> "دارس"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                if (!isOwnerRow) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = if (isAdminRow) "مشرف (يفتح لوحة الإدارة)" else "ترقية إلى مشرف",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isAdminRow) Teal600 else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = isAdminRow,
                                            onCheckedChange = { makeAdmin -> onToggleUserAdmin(userItem, makeAdmin) },
                                            modifier = Modifier.testTag("toggle_admin_${userItem.uid.ifBlank { userItem.id }}")
                                        )
                                    }
                                    if (isAdminRow || userItem.disabled) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (userItem.disabled) "الحساب معطّل عن الإدارة" else "تعطيل صلاحية الإشراف مؤقتاً",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (userItem.disabled) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Switch(
                                                checked = userItem.disabled,
                                                onCheckedChange = { disabled -> onToggleUserDisabled(userItem, disabled) }
                                            )
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "مالك المنصة الأساسي — صلاحيات كاملة ومحمية دائماً.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Amber600
                                    )
                                }
                            }
                        }
                    }
                }
            }

            0 -> items(accessCodes, key = { it.id.ifBlank { it.code } }) { code ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (code.active) Teal600.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 860.dp)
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
                            Switch(checked = code.active, onCheckedChange = { onToggleCodeActive(code.id, it) })
                            IconButton(onClick = { deleteTarget = DeleteTarget.CodeItem(code.id, code.code) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف الكود", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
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
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 860.dp)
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
                        Switch(checked = item.availableNow, onCheckedChange = { onToggleTeacherAvailable(item.id, it) })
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

            7 -> if (isOwner) item {
                val cfg = appUpdateConfig
                val isMandatoryActive = cfg != null && cfg.mandatory && BuildConfig.VERSION_CODE.toLong() < cfg.minRequiredVersionCode
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (isMandatoryActive) Color(0xFFEF4444).copy(alpha = 0.6f)
                        else Teal600.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 860.dp)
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
                                    text = "الأحدث: v${cfg?.latestVersionName ?: "1.0"} (Build ${cfg?.latestVersionCode ?: 1}) • الإجباري: ${cfg?.minRequiredVersionCode ?: 1}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (gitHubStatusLabel.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Teal600.copy(alpha = 0.09f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = gitHubStatusLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Teal600,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = onCheckGitHubNow,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).testTag("check_github_updates_button")
                            ) {
                                Text("فحص GitHub")
                            }
                            OutlinedButton(
                                onClick = onPreviewMandatoryUpdate,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).testTag("preview_mandatory_update_button")
                            ) {
                                Text("معاينة القفل")
                            }
                        }
                        Button(
                            onClick = onEditAppUpdate,
                            colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("تعديل الإعدادات ومستودع GitHub")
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
private fun HeaderMiniStat(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.09f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
        }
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
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth().widthIn(max = 860.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(10.dp).clip(CircleShape).background(Teal600)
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
