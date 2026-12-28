package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class AcademyProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "منار أكاديمي",
    val tagline: String = "نصنع التميز التعليمي بأحدث الأساليب التفاعلية",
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
    val avatarColorHex: String = "#0D9488",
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
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GalleryPhoto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = "قاعات",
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
        ImagePreset("hero", "المكتبة الرئيسية"),
        ImagePreset("hall", "القاعة الذكية"),
        ImagePreset("science", "معمل العلوم"),
        ImagePreset("math", "الرياضيات والهندسة"),
        ImagePreset("tech", "الحاسب والتقنية")
    )

    val galleryCategories = listOf("قاعات", "معامل", "فعاليات", "تكريم")
    val teacherColors = listOf("#0F2B46", "#0D9488", "#D97706", "#1E5280", "#0F766E", "#B45309")
    val defaultSubjects = listOf("الرياضيات", "الفيزياء", "الكيمياء", "البرمجة", "اللغة الإنجليزية", "اللغة العربية")
    val fileTypes = listOf("PDF", "DOCX", "PPT", "IMAGE", "ZIP", "OTHER")

    fun generateVoucherCode(prefix: String = "MNR"): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val cleanPrefix = prefix.uppercase().filter { it.isLetterOrDigit() }.take(4).ifBlank { "MNR" }
        val p1 = (1..4).map { alphabet.random() }.joinToString("")
        val p2 = (1..4).map { alphabet.random() }.joinToString("")
        return "$cleanPrefix-$p1-$p2"
    }
}

