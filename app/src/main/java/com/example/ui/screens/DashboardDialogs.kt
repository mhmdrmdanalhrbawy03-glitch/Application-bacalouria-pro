package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.AcademyPresets
import com.example.data.AcademyProfile
import com.example.data.AccessCode
import com.example.data.AppUpdateConfig
import com.example.data.Course
import com.example.data.ExamQuestion
import com.example.data.GalleryPhoto
import com.example.data.ImageUtils
import com.example.data.InteractiveExam
import com.example.data.StudyMaterial
import com.example.data.Teacher
import com.example.data.VideoLesson
import com.example.ui.components.ImagePickerField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditorSheetScaffold(
    title: String,
    saveEnabled: Boolean,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            content()
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text("إلغاء")
                }
                Button(
                    onClick = onSave,
                    enabled = saveEnabled,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text("حفظ التغييرات")
                }
            }
        }
    }
}

@Composable
fun AcademyProfileSheet(
    existing: AcademyProfile?,
    onSave: (AcademyProfile, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "نور القرآن") }
    var tagline by remember { mutableStateOf(existing?.tagline ?: "المصحف الشريف، التلاوات الخاشعة، دروس التجويد، والأذكار") }
    var about by remember { mutableStateOf(existing?.about.orEmpty()) }
    var phone by remember { mutableStateOf(existing?.phone.orEmpty()) }
    var address by remember { mutableStateOf(existing?.address.orEmpty()) }
    var studentsCount by remember { mutableStateOf((existing?.studentsCount ?: 0L).toString()) }
    var heroImageKey by remember { mutableStateOf(existing?.heroImageKey ?: "hero") }
    var heroImageUrl by remember { mutableStateOf(existing?.heroImageUrl.orEmpty()) }
    var heroImageData by remember { mutableStateOf(existing?.heroImageData.orEmpty()) }
    var announcementText by remember { mutableStateOf(existing?.announcementText.orEmpty()) }

    EditorSheetScaffold(
        title = "هوية منصة نور القرآن",
        saveEnabled = name.trim().isNotEmpty(),
        onSave = {
            onSave(
                AcademyProfile(
                    id = "academy",
                    name = name.trim(),
                    tagline = tagline.trim(),
                    about = about.trim(),
                    phone = phone.trim(),
                    address = address.trim(),
                    studentsCount = studentsCount.toLongOrNull()?.coerceIn(0L, 1_000_000L) ?: 0L,
                    heroImageKey = heroImageKey,
                    heroImageUrl = heroImageUrl.trim(),
                    heroImageData = heroImageData,
                    announcementText = announcementText.trim()
                ),
                existing != null
            )
            onDismiss()
        },
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("اسم المنصة *") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = tagline,
            onValueChange = { tagline = it },
            label = { Text("الشعار النصي المختصر") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = announcementText,
            onValueChange = { announcementText = it },
            label = { Text("شريط الإعلانات المتحرك في الرئيسية") },
            maxLines = 2,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = about,
            onValueChange = { about = it },
            label = { Text("نبذة عن المنصة") },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = studentsCount,
                onValueChange = { studentsCount = it.filter(Char::isDigit) },
                label = { Text("عدد الطلاب") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("رقم التواصل") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("العنوان أو الفروع") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        ImagePickerField(
            imageKey = heroImageKey,
            imageUrl = heroImageUrl,
            imageData = heroImageData,
            onImageKeyChange = { heroImageKey = it },
            onImageUrlChange = { heroImageUrl = it },
            onImageDataChange = { heroImageData = it }
        )
    }
}

@Composable
fun TeacherEditorSheet(
    existing: Teacher?,
    onSave: (Teacher) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var specialty by remember { mutableStateOf(existing?.specialty.orEmpty()) }
    var bio by remember { mutableStateOf(existing?.bio.orEmpty()) }
    var experience by remember { mutableStateOf((existing?.experienceYears ?: 5L).toString()) }
    var rating by remember { mutableStateOf((existing?.rating ?: 4.9).toString()) }
    var colorHex by remember { mutableStateOf(existing?.avatarColorHex ?: "#0D9488") }
    var imageKey by remember { mutableStateOf(existing?.imageKey ?: "math") }
    var imageUrl by remember { mutableStateOf(existing?.imageUrl.orEmpty()) }
    var imageData by remember { mutableStateOf(existing?.imageData.orEmpty()) }
    var availableNow by remember { mutableStateOf(existing?.availableNow ?: true) }

    EditorSheetScaffold(
        title = if (existing == null) "إضافة قارئ أو معلم" else "تعديل بيانات القارئ / المعلم",
        saveEnabled = name.trim().isNotEmpty() && specialty.trim().isNotEmpty(),
        onSave = {
            onSave(
                Teacher(
                    id = existing?.id.orEmpty(),
                    name = name.trim(),
                    specialty = specialty.trim(),
                    bio = bio.trim(),
                    experienceYears = experience.toLongOrNull()?.coerceIn(0L, 60L) ?: 0L,
                    rating = rating.toDoubleOrNull()?.coerceIn(0.0, 5.0) ?: 5.0,
                    avatarColorHex = colorHex,
                    imageKey = imageKey,
                    imageUrl = imageUrl.trim(),
                    imageData = imageData,
                    availableNow = availableNow
                )
            )
            onDismiss()
        },
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("اسم القارئ أو المعلم *") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = specialty,
            onValueChange = { specialty = it },
            label = { Text("المادة / التخصص *") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = bio,
            onValueChange = { bio = it },
            label = { Text("نبذة عن الخبرة والأسلوب") },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = experience,
                onValueChange = { experience = it.filter(Char::isDigit) },
                label = { Text("سنوات الخبرة") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = rating,
                onValueChange = { rating = it },
                label = { Text("التقييم (0 - 5)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
        }
        Text("لون الشارة", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AcademyPresets.teacherColors.forEach { hex ->
                val c = ImageUtils.parseHexColor(hex)
                val selected = colorHex == hex
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(c)
                        .clickable { colorHex = hex },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(Icons.Rounded.Check, contentDescription = "مختار", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("متاح الآن في الهيدر المتحرك", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "يظهر المدرس مع شارة التواجد المباشر أعلى الرئيسية",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = availableNow, onCheckedChange = { availableNow = it })
        }
        ImagePickerField(
            imageKey = imageKey,
            imageUrl = imageUrl,
            imageData = imageData,
            onImageKeyChange = { imageKey = it },
            onImageUrlChange = { imageUrl = it },
            onImageDataChange = { imageData = it }
        )
    }
}

@Composable
fun CourseEditorSheet(
    existing: Course?,
    teachers: List<Teacher>,
    onSave: (Course) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var subject by remember { mutableStateOf(existing?.subject ?: "تجويد") }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var gradeLevel by remember { mutableStateOf(existing?.gradeLevel.orEmpty()) }
    var teacherId by remember { mutableStateOf(existing?.teacherId.orEmpty()) }
    var teacherName by remember { mutableStateOf(existing?.teacherName.orEmpty()) }
    var lessonsCount by remember { mutableStateOf((existing?.lessonsCount ?: 12L).toString()) }
    var durationHours by remember { mutableStateOf((existing?.durationHours ?: 10L).toString()) }
    var priceText by remember { mutableStateOf(existing?.priceText ?: "مجاني") }
    var paid by remember { mutableStateOf(existing?.paid ?: false) }
    var priceAmount by remember { mutableStateOf((existing?.priceAmount ?: 0L).toString()) }
    var requiresCode by remember { mutableStateOf(existing?.requiresCode ?: false) }
    var featured by remember { mutableStateOf(existing?.featured ?: true) }
    var imageKey by remember { mutableStateOf(existing?.imageKey ?: "science") }
    var imageUrl by remember { mutableStateOf(existing?.imageUrl.orEmpty()) }
    var imageData by remember { mutableStateOf(existing?.imageData.orEmpty()) }

    EditorSheetScaffold(
        title = if (existing == null) "إضافة دورة قرآنية جديدة" else "تعديل الدورة",
        saveEnabled = title.trim().isNotEmpty() && subject.trim().isNotEmpty(),
        onSave = {
            val numericPrice = if (paid) (priceAmount.toLongOrNull()?.coerceIn(0L, 1_000_000L) ?: 0L) else 0L
            val resolvedPriceText = when {
                !paid -> priceText.trim().ifBlank { "مجاني" }
                priceText.trim().isNotBlank() && priceText.trim() != "مجاني" -> priceText.trim()
                numericPrice > 0L -> "$numericPrice ج.م"
                else -> "مدفوع"
            }
            onSave(
                Course(
                    id = existing?.id.orEmpty(),
                    title = title.trim(),
                    description = description.trim(),
                    subject = subject.trim(),
                    gradeLevel = gradeLevel.trim(),
                    teacherId = teacherId,
                    teacherName = teacherName.trim(),
                    lessonsCount = lessonsCount.toLongOrNull()?.coerceIn(0L, 500L) ?: 0L,
                    durationHours = durationHours.toLongOrNull()?.coerceIn(0L, 500L) ?: 0L,
                    priceText = resolvedPriceText,
                    paid = paid,
                    priceAmount = numericPrice,
                    requiresCode = if (paid) requiresCode else false,
                    featured = featured,
                    imageKey = imageKey,
                    imageUrl = imageUrl.trim(),
                    imageData = imageData
                )
            )
            onDismiss()
        },
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("اسم الدورة *") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = subject,
            onValueChange = { subject = it },
            label = { Text("المادة *") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AcademyPresets.defaultSubjects) { s ->
                FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) })
            }
        }
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("وصف الكورس والمحتوى") },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = gradeLevel,
                onValueChange = { gradeLevel = it },
                label = { Text("المرحلة الدراسية") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it },
                label = { Text("السعر / مجاني") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
        }
        if (teachers.isNotEmpty()) {
            Text("اختر المدرس (اختياري)", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(teachers, key = { it.id }) { t ->
                    FilterChip(
                        selected = teacherId == t.id,
                        onClick = {
                            teacherId = t.id
                            teacherName = t.name
                        },
                        label = { Text(t.name) }
                    )
                }
            }
        }
        OutlinedTextField(
            value = teacherName,
            onValueChange = { teacherName = it },
            label = { Text("اسم المدرس المعروض") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = lessonsCount,
                onValueChange = { lessonsCount = it.filter(Char::isDigit) },
                label = { Text("عدد الدروس") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = durationHours,
                onValueChange = { durationHours = it.filter(Char::isDigit) },
                label = { Text("عدد الساعات") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("كورس مدفوع", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            "تفعيل نظام الاشتراك المدفوع لهذا الكورس",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = paid,
                        onCheckedChange = {
                            paid = it
                            if (it) {
                                requiresCode = true
                                if (priceText == "مجاني") priceText = ""
                            } else {
                                requiresCode = false
                                priceAmount = "0"
                                if (priceText.isBlank()) priceText = "مجاني"
                            }
                        }
                    )
                }
                if (paid) {
                    OutlinedTextField(
                        value = priceAmount,
                        onValueChange = {
                            val digits = it.filter(Char::isDigit)
                            priceAmount = digits
                        },
                        label = { Text("السعر الرقمي (مثال: 350)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("قفل الفيديوهات بكود تفعيل", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                "يحتاج الطالب لإدخال كود صحيح لفتح دروس الكورس",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = requiresCode, onCheckedChange = { requiresCode = it })
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("تمييز الكورس في الصفحة الرئيسية", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = featured, onCheckedChange = { featured = it })
        }
        ImagePickerField(
            imageKey = imageKey,
            imageUrl = imageUrl,
            imageData = imageData,
            onImageKeyChange = { imageKey = it },
            onImageUrlChange = { imageUrl = it },
            onImageDataChange = { imageData = it }
        )
    }
}

@Composable
fun VideoEditorSheet(
    existing: VideoLesson?,
    courses: List<Course>,
    onSave: (VideoLesson) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var videoUrl by remember { mutableStateOf(existing?.videoUrl.orEmpty()) }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var courseId by remember { mutableStateOf(existing?.courseId.orEmpty()) }
    var courseTitle by remember { mutableStateOf(existing?.courseTitle.orEmpty()) }
    var teacherName by remember { mutableStateOf(existing?.teacherName.orEmpty()) }
    var durationText by remember { mutableStateOf(existing?.durationText.orEmpty()) }
    var imageKey by remember { mutableStateOf(existing?.imageKey ?: "tech") }

    EditorSheetScaffold(
        title = if (existing == null) "إضافة فيديو تعليمي" else "تعديل الفيديو",
        saveEnabled = title.trim().isNotEmpty() && videoUrl.trim().isNotEmpty(),
        onSave = {
            onSave(
                VideoLesson(
                    id = existing?.id.orEmpty(),
                    title = title.trim(),
                    description = description.trim(),
                    videoUrl = videoUrl.trim(),
                    courseId = courseId,
                    courseTitle = courseTitle.trim(),
                    teacherName = teacherName.trim(),
                    durationText = durationText.trim(),
                    imageKey = imageKey
                )
            )
            onDismiss()
        },
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("عنوان الفيديو *") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = videoUrl,
            onValueChange = { videoUrl = it },
            label = { Text("رابط الفيديو (YouTube / Vimeo / MP4) *") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        if (courses.isNotEmpty()) {
            Text("ربط بكورس (اختياري)", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(courses, key = { it.id }) { c ->
                    FilterChip(
                        selected = courseId == c.id,
                        onClick = {
                            courseId = c.id
                            courseTitle = c.title
                            if (teacherName.isBlank()) teacherName = c.teacherName
                            imageKey = c.imageKey
                        },
                        label = { Text(c.title) }
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = teacherName,
                onValueChange = { teacherName = it },
                label = { Text("اسم المدرس") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = durationText,
                onValueChange = { durationText = it },
                label = { Text("المدة (مثال 24:10)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("ملخص الدرس") },
            minLines = 2,
            maxLines = 3,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Text("خلفية الغلاف", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AcademyPresets.imagePresets) { preset ->
                FilterChip(
                    selected = imageKey == preset.key,
                    onClick = { imageKey = preset.key },
                    label = { Text(preset.labelAr) }
                )
            }
        }
    }
}

@Composable
fun GalleryEditorSheet(
    existing: GalleryPhoto?,
    onSave: (GalleryPhoto) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var category by remember { mutableStateOf(existing?.category ?: "قاعات") }
    var caption by remember { mutableStateOf(existing?.caption.orEmpty()) }
    var imageKey by remember { mutableStateOf(existing?.imageKey ?: "hall") }
    var imageUrl by remember { mutableStateOf(existing?.imageUrl.orEmpty()) }
    var imageData by remember { mutableStateOf(existing?.imageData.orEmpty()) }

    EditorSheetScaffold(
        title = if (existing == null) "إضافة صورة للمعرض" else "تعديل الصورة",
        saveEnabled = title.trim().isNotEmpty(),
        onSave = {
            onSave(
                GalleryPhoto(
                    id = existing?.id.orEmpty(),
                    title = title.trim(),
                    category = category.trim().ifBlank { "قاعات" },
                    caption = caption.trim(),
                    imageKey = imageKey,
                    imageUrl = imageUrl.trim(),
                    imageData = imageData
                )
            )
            onDismiss()
        },
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("عنوان الصورة *") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Text("التصنيف", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AcademyPresets.galleryCategories) { c ->
                FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
            }
        }
        OutlinedTextField(
            value = caption,
            onValueChange = { caption = it },
            label = { Text("وصف مختصر للصورة") },
            minLines = 2,
            maxLines = 3,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        ImagePickerField(
            imageKey = imageKey,
            imageUrl = imageUrl,
            imageData = imageData,
            onImageKeyChange = { imageKey = it },
            onImageUrlChange = { imageUrl = it },
            onImageDataChange = { imageData = it }
        )
    }
}

@Composable
fun ExamEditorSheet(
    existing: InteractiveExam?,
    onSave: (InteractiveExam) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var subject by remember { mutableStateOf(existing?.subject ?: "تجويد") }
    var duration by remember { mutableStateOf((existing?.durationMinutes ?: 15L).toString()) }
    var passing by remember { mutableStateOf((existing?.passingScore ?: 60L).toString()) }
    val questions = remember {
        mutableStateListOf<ExamQuestion>().apply {
            if (existing != null && existing.questions.isNotEmpty()) addAll(existing.questions)
        }
    }

    // Inline question builder
    var qPrompt by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var qCorrect by remember { mutableIntStateOf(0) }
    var qExplanation by remember { mutableStateOf("") }

    EditorSheetScaffold(
        title = if (existing == null) "إنشاء اختبار قرآني تفاعلي" else "تعديل الاختبار",
        saveEnabled = title.trim().isNotEmpty() && subject.trim().isNotEmpty() && questions.isNotEmpty(),
        onSave = {
            onSave(
                InteractiveExam(
                    id = existing?.id.orEmpty(),
                    title = title.trim(),
                    subject = subject.trim(),
                    durationMinutes = duration.toLongOrNull()?.coerceIn(1L, 240L) ?: 15L,
                    passingScore = passing.toLongOrNull()?.coerceIn(0L, 100L) ?: 60L,
                    questions = questions.toList()
                )
            )
            onDismiss()
        },
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("عنوان الاختبار *") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("المادة *") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1.4f)
            )
            OutlinedTextField(
                value = duration,
                onValueChange = { duration = it.filter(Char::isDigit) },
                label = { Text("الدقائق") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(0.8f)
            )
            OutlinedTextField(
                value = passing,
                onValueChange = { passing = it.filter(Char::isDigit) },
                label = { Text("النجاح%") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(0.8f)
            )
        }

        // Added Questions List
        if (questions.isNotEmpty()) {
            Text(
                text = "الأسئلة المضافة (${questions.size})",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            questions.forEachIndexed { idx, q ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${idx + 1}. ${q.prompt}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                "الصحيح: ${q.options.getOrElse(q.correctIndex.toInt()) { "" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        IconButton(onClick = { questions.removeAt(idx) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف السؤال", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        // Inline New Question Builder Box
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("إضافة سؤال جديد", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = qPrompt,
                    onValueChange = { qPrompt = it },
                    label = { Text("نص السؤال") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                val optionValues = listOf(optA, optB, optC, optD)
                val optionSetters = listOf(
                    { v: String -> optA = v },
                    { v: String -> optB = v },
                    { v: String -> optC = v },
                    { v: String -> optD = v }
                )
                val optionLabels = listOf("الخيار الأول *", "الخيار الثاني *", "الخيار الثالث", "الخيار الرابع")
                optionLabels.forEachIndexed { idx, label ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = qCorrect == idx,
                            onClick = { qCorrect = idx }
                        )
                        OutlinedTextField(
                            value = optionValues[idx],
                            onValueChange = optionSetters[idx],
                            label = { Text(if (qCorrect == idx) "$label (الإجابة الصحيحة)" else label) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                OutlinedTextField(
                    value = qExplanation,
                    onValueChange = { qExplanation = it },
                    label = { Text("توضيح الإجابة (يظهر بعد الحل)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(
                    onClick = {
                        val opts = listOf(optA, optB, optC, optD).map { it.trim() }.filter { it.isNotEmpty() }
                        if (qPrompt.trim().isNotEmpty() && opts.size >= 2) {
                            questions.add(
                                ExamQuestion(
                                    prompt = qPrompt.trim(),
                                    options = opts,
                                    correctIndex = qCorrect.coerceIn(0, opts.lastIndex).toLong(),
                                    explanation = qExplanation.trim()
                                )
                            )
                            qPrompt = ""
                            optA = ""
                            optB = ""
                            optC = ""
                            optD = ""
                            qCorrect = 0
                            qExplanation = ""
                        }
                    },
                    enabled = qPrompt.trim().isNotEmpty() && optA.trim().isNotEmpty() && optB.trim().isNotEmpty(),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("إدراج السؤال في الامتحان")
                }
            }
        }
    }
}

@Composable
fun AccessCodeEditorSheet(
    courses: List<Course>,
    onSave: (AccessCode) -> Unit,
    onDismiss: () -> Unit
) {
    var codeText by remember { mutableStateOf(AcademyPresets.generateVoucherCode("MNR")) }
    var selectedCourseId by remember { mutableStateOf("") }
    var selectedCourseTitle by remember { mutableStateOf("جميع الكورسات المدفوعة (VIP)") }
    var maxUsesText by remember { mutableStateOf("1") }
    var note by remember { mutableStateOf("") }

    val paidCourses = remember(courses) { courses.filter { it.paid } }
    val normalizedCode = codeText.trim().uppercase().filter { it.isLetterOrDigit() || it == '-' || it == '_' }

    EditorSheetScaffold(
        title = "إنشاء كود تفعيل جديد",
        saveEnabled = normalizedCode.length >= 4,
        onSave = {
            onSave(
                AccessCode(
                    code = normalizedCode,
                    courseId = selectedCourseId,
                    courseTitle = selectedCourseTitle,
                    maxUses = maxUsesText.toLongOrNull()?.coerceIn(1L, 1000L) ?: 1L,
                    usedCount = 0L,
                    active = true,
                    note = note.trim()
                )
            )
            onDismiss()
        },
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = codeText,
            onValueChange = { input ->
                codeText = input.uppercase().filter { it.isLetterOrDigit() || it == '-' || it == '_' }.take(24)
            },
            label = { Text("كود التفعيل * (حروف إنجليزية وأرقام)") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedButton(
            onClick = { codeText = AcademyPresets.generateVoucherCode("VIP") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("توليد كود عشوائي تلقائي")
        }
        Text("نطاق التفعيل", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedCourseId.isBlank(),
                    onClick = {
                        selectedCourseId = ""
                        selectedCourseTitle = "جميع الكورسات المدفوعة (VIP)"
                    },
                    label = { Text("شامل كل الكورسات (VIP)") }
                )
            }
            items(paidCourses.ifEmpty { courses }, key = { it.id }) { course ->
                FilterChip(
                    selected = selectedCourseId == course.id,
                    onClick = {
                        selectedCourseId = course.id
                        selectedCourseTitle = course.title
                    },
                    label = { Text(course.title) }
                )
            }
        }
        OutlinedTextField(
            value = maxUsesText,
            onValueChange = { maxUsesText = it.filter(Char::isDigit) },
            label = { Text("الحد الأقصى للاستخدام (1 - 1000)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("ملاحظة داخلية (مثال: دفعة شهر يناير)") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun MaterialEditorSheet(
    existing: StudyMaterial?,
    courses: List<Course>,
    onSave: (StudyMaterial) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var subject by remember { mutableStateOf(existing?.subject ?: "تجويد") }
    var courseId by remember { mutableStateOf(existing?.courseId.orEmpty()) }
    var courseTitle by remember { mutableStateOf(existing?.courseTitle.orEmpty()) }
    var teacherName by remember { mutableStateOf(existing?.teacherName.orEmpty()) }
    var fileUrl by remember { mutableStateOf(existing?.fileUrl.orEmpty()) }
    var fileType by remember { mutableStateOf(existing?.fileType ?: "PDF") }
    var sizeLabel by remember { mutableStateOf(existing?.sizeLabel.orEmpty()) }
    var pagesCountText by remember { mutableStateOf((existing?.pagesCount ?: 0L).toString()) }

    EditorSheetScaffold(
        title = if (existing == null) "إضافة ملف / ملزمة جديدة" else "تعديل بيانات الملف",
        saveEnabled = title.trim().isNotEmpty() && fileUrl.trim().isNotEmpty(),
        onSave = {
            onSave(
                StudyMaterial(
                    id = existing?.id.orEmpty(),
                    title = title.trim(),
                    description = description.trim(),
                    subject = subject.trim(),
                    courseId = courseId,
                    courseTitle = courseTitle.trim(),
                    teacherName = teacherName.trim(),
                    fileUrl = fileUrl.trim(),
                    fileType = fileType,
                    sizeLabel = sizeLabel.trim(),
                    pagesCount = pagesCountText.toLongOrNull()?.coerceIn(0L, 5000L) ?: 0L
                )
            )
            onDismiss()
        },
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("اسم الملف / الملزمة *") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = fileUrl,
            onValueChange = { fileUrl = it },
            label = { Text("رابط الملف المباشر (HTTPS) *") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Text("نوع الملف", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AcademyPresets.fileTypes) { type ->
                FilterChip(
                    selected = fileType == type,
                    onClick = { fileType = type },
                    label = { Text(type) }
                )
            }
        }
        if (courses.isNotEmpty()) {
            Text("ربط بكورس (اختياري — يُقفل تلقائياً إذا كان الكورس بكود)", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = courseId.isBlank(),
                        onClick = {
                            courseId = ""
                            courseTitle = ""
                        },
                        label = { Text("ملف عام مجاني") }
                    )
                }
                items(courses, key = { it.id }) { c ->
                    FilterChip(
                        selected = courseId == c.id,
                        onClick = {
                            courseId = c.id
                            courseTitle = c.title
                            subject = c.subject
                            if (teacherName.isBlank()) teacherName = c.teacherName
                        },
                        label = { Text(c.title) }
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = sizeLabel,
                onValueChange = { sizeLabel = it },
                label = { Text("الحجم (مثال 2.4 MB)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = pagesCountText,
                onValueChange = { pagesCountText = it.filter(Char::isDigit) },
                label = { Text("عدد الصفحات") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("وصف مختصر للمحتوى") },
            minLines = 2,
            maxLines = 3,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun AppUpdateEditorSheet(
    existing: AppUpdateConfig?,
    onSave: (AppUpdateConfig, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var latestCodeText by remember { mutableStateOf((existing?.latestVersionCode ?: BuildConfig.VERSION_CODE.toLong()).toString()) }
    var minRequiredCodeText by remember { mutableStateOf((existing?.minRequiredVersionCode ?: BuildConfig.VERSION_CODE.toLong()).toString()) }
    var latestVersionName by remember { mutableStateOf(existing?.latestVersionName ?: BuildConfig.VERSION_NAME) }
    var title by remember { mutableStateOf(existing?.title ?: "تحديث إجباري جديد") }
    var releaseNotes by remember { mutableStateOf(existing?.releaseNotes.orEmpty()) }
    var apkUrl by remember { mutableStateOf(existing?.apkUrl.orEmpty()) }
    var fileSizeLabel by remember { mutableStateOf(existing?.fileSizeLabel.orEmpty()) }
    var githubRepo by remember { mutableStateOf(existing?.githubRepo.orEmpty().ifBlank { BuildConfig.GITHUB_REPOSITORY }) }
    var autoCheckGitHub by remember { mutableStateOf(existing?.autoCheckGitHub ?: true) }
    var mandatory by remember { mutableStateOf(existing?.mandatory ?: false) }

    val latestCode = latestCodeText.toLongOrNull()?.coerceAtLeast(1L) ?: 1L
    val minCode = minRequiredCodeText.toLongOrNull()?.coerceIn(1L, latestCode) ?: 1L

    EditorSheetScaffold(
        title = "إدارة التحديث التلقائي والإجباري",
        saveEnabled = latestVersionName.trim().isNotEmpty(),
        onSave = {
            onSave(
                AppUpdateConfig(
                    id = "config",
                    latestVersionCode = latestCode,
                    minRequiredVersionCode = minCode,
                    latestVersionName = latestVersionName.trim(),
                    title = title.trim(),
                    releaseNotes = releaseNotes.trim(),
                    apkUrl = apkUrl.trim(),
                    fileSizeLabel = fileSizeLabel.trim(),
                    githubRepo = githubRepo.trim(),
                    autoCheckGitHub = autoCheckGitHub,
                    mandatory = mandatory
                ),
                existing != null
            )
            onDismiss()
        },
        onDismiss = onDismiss
    ) {
        Text(
            text = "الإصدار الحالي لهذا البناء: v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = latestCodeText,
                onValueChange = { latestCodeText = it.filter(Char::isDigit) },
                label = { Text("أحدث رقم بناء") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = minRequiredCodeText,
                onValueChange = { minRequiredCodeText = it.filter(Char::isDigit) },
                label = { Text("الحد الأدنى الإجباري") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = latestVersionName,
                onValueChange = { latestVersionName = it },
                label = { Text("اسم الإصدار (2.0.0)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = fileSizeLabel,
                onValueChange = { fileSizeLabel = it },
                label = { Text("الحجم (22 MB)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = apkUrl,
            onValueChange = { apkUrl = it },
            label = { Text("رابط تنزيل APK المباشر (GitHub Release HTTPS)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("عنوان رسالة التحديث") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = releaseNotes,
            onValueChange = { releaseNotes = it },
            label = { Text("تفاصيل المميزات الجديدة") },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = githubRepo,
            onValueChange = { githubRepo = it },
            label = { Text("مستودع GitHub (مثال: username/repo) للتحديث التلقائي") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("فحص GitHub Releases تلقائياً", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Text(
                    "بمجرد نجاح بناء جديد على GitHub يظهر زر تنزيل التحديث الإجباري تلقائياً بدون تدخل",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = autoCheckGitHub, onCheckedChange = { autoCheckGitHub = it })
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("تفعيل التحديث الإجباري اليدوي", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Text(
                    "يمنع أي مستخدم أقل من «الحد الأدنى» من دخول التطبيق قبل التحديث",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = mandatory, onCheckedChange = { mandatory = it })
        }
    }
}


