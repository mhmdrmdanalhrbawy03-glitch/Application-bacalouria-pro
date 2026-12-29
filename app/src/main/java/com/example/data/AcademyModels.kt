package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

object AppRoles {
    const val OWNER_EMAIL = "mhmdrmdanalhrbawy03@gmail.com"
    const val ROLE_OWNER = "owner"
    const val ROLE_ADMIN = "admin"
    const val ROLE_STUDENT = "student"

    fun isOwnerEmail(email: String?): Boolean =
        !email.isNullOrBlank() && email.trim().equals(OWNER_EMAIL, ignoreCase = true)

    fun roleLabelAr(role: String): String = when (role) {
        ROLE_OWNER -> "مالك المنصة"
        ROLE_ADMIN -> "مشرف"
        else -> "دارس"
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class AppUser(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val role: String = AppRoles.ROLE_STUDENT,
    val disabled: Boolean = false,
    @ServerTimestamp val lastSeenAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AcademyProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "نور القرآن",
    val tagline: String = "المصحف الشريف، التلاوات الخاشعة، دروس التجويد، والأذكار",
    val about: String = "",
    val phone: String = "",
    val address: String = "",
    val studentsCount: Long = 0L,
    val heroImageKey: String = "hero",
    val heroImageUrl: String = "",
    val heroImageData: String = "",
    val announcementText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Teacher(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val specialty: String = "",
    val bio: String = "",
    val experienceYears: Long = 0L,
    val rating: Double = 5.0,
    val avatarColorHex: String = "#0F9D8A",
    val imageKey: String = "math",
    val imageUrl: String = "",
    val imageData: String = "",
    val availableNow: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Course(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val subject: String = "",
    val gradeLevel: String = "",
    val teacherId: String = "",
    val teacherName: String = "",
    val lessonsCount: Long = 0L,
    val durationHours: Long = 0L,
    val priceText: String = "",
    val priceAmount: Long = 0L,
    val featured: Boolean = false,
    val paid: Boolean = false,
    val requiresCode: Boolean = false,
    val imageKey: String = "science",
    val imageUrl: String = "",
    val imageData: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VideoLesson(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val videoUrl: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val teacherName: String = "",
    val durationText: String = "",
    val imageKey: String = "tech",
    val thumbnailUrl: String = "",
    val mediaKind: String = "video", // "video", "live", "audio"
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GalleryPhoto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = "مساجد",
    val caption: String = "",
    val imageKey: String = "hall",
    val imageUrl: String = "",
    val imageData: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamQuestion(
    val prompt: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val explanation: String = ""
)

@Keep
@IgnoreExtraProperties
data class InteractiveExam(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "",
    val durationMinutes: Long = 15L,
    val passingScore: Long = 60L,
    val questions: List<ExamQuestion> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamResult(
    @DocumentId val id: String = "",
    val userId: String = "",
    val examId: String = "",
    val examTitle: String = "",
    val studentName: String = "",
    val score: Long = 0L,
    val correctCount: Long = 0L,
    val totalQuestions: Long = 1L,
    val passed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AccessCode(
    @DocumentId val id: String = "",
    val userId: String = "",
    val code: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val maxUses: Long = 1L,
    val usedCount: Long = 0L,
    val active: Boolean = true,
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CourseEnrollment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val codeUsed: String = "",
    val studentName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyMaterial(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val subject: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val teacherName: String = "",
    val fileUrl: String = "",
    val fileType: String = "PDF",
    val sizeLabel: String = "",
    val pagesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppUpdateConfig(
    @DocumentId val id: String = "",
    val userId: String = "",
    val latestVersionCode: Long = 1L,
    val minRequiredVersionCode: Long = 1L,
    val latestVersionName: String = "1.0",
    val title: String = "تحديث جديد متاح الآن",
    val releaseNotes: String = "",
    val apkUrl: String = "",
    val fileSizeLabel: String = "",
    val githubRepo: String = "",
    val autoCheckGitHub: Boolean = true,
    val mandatory: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class ImagePreset(
    val key: String,
    val labelAr: String
)

object AcademyPresets {
    val imagePresets = listOf(
        ImagePreset("hero", "المصحف الشريف"),
        ImagePreset("hall", "رحاب المسجد"),
        ImagePreset("science", "التجويد والتلاوة"),
        ImagePreset("math", "التحفيظ والتفسير"),
        ImagePreset("tech", "مكتبة الاستماع")
    )

    val galleryCategories = listOf("مصحف", "مساجد", "حلقات", "مخطوطات")
    val teacherColors = listOf("#063B2E", "#128061", "#C89B3C", "#0D5B46", "#8B6914", "#1A6B52")
    val defaultSubjects = listOf("تجويد", "تحفيظ", "تفسير", "قراءات", "علوم القرآن", "أذكار")
    val fileTypes = listOf("PDF", "DOCX", "PPT", "IMAGE", "ZIP", "OTHER")

    fun generateVoucherCode(prefix: String = "NOR"): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val cleanPrefix = prefix.uppercase().filter { it.isLetterOrDigit() }.take(4).ifBlank { "NOR" }
        val p1 = (1..4).map { alphabet.random() }.joinToString("")
        val p2 = (1..4).map { alphabet.random() }.joinToString("")
        return "$cleanPrefix-$p1-$p2"
    }
}
