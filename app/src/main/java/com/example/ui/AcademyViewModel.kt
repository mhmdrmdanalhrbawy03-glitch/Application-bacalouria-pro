package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademyProfile
import com.example.data.AcademyRepository
import com.example.data.Course
import com.example.data.ExamResult
import com.example.data.GalleryPhoto
import com.example.data.InteractiveExam
import com.example.data.Teacher
import com.example.data.UiState
import com.example.data.VideoLesson
import com.example.data.friendlyFirestoreMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AcademyViewModel(
    private val repository: AcademyRepository,
    val currentUserId: String
) : ViewModel() {

    private fun <T> Flow<T>.toUiState(): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(UiState.Error(friendlyFirestoreMessage(firestoreError ?: error)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<AcademyProfile?>> =
        repository.observeAcademyProfile(currentUserId).toUiState()

    val teachersState: StateFlow<UiState<List<Teacher>>> =
        repository.observeTeachers(currentUserId).toUiState()

    val coursesState: StateFlow<UiState<List<Course>>> =
        repository.observeCourses(currentUserId).toUiState()

    val videosState: StateFlow<UiState<List<VideoLesson>>> =
        repository.observeVideos(currentUserId).toUiState()

    val galleryState: StateFlow<UiState<List<GalleryPhoto>>> =
        repository.observeGallery(currentUserId).toUiState()

    val examsState: StateFlow<UiState<List<InteractiveExam>>> =
        repository.observeExams(currentUserId).toUiState()

    val examResultsState: StateFlow<UiState<List<ExamResult>>> =
        repository.observeExamResults(currentUserId).toUiState()

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    private fun launchMutation(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _busy.value = true
            val result = block()
            _busy.value = false
            result.onSuccess {
                _messages.tryEmit(successMessage)
            }.onFailure { err ->
                _messages.tryEmit(friendlyFirestoreMessage(err))
            }
        }
    }

    fun seedStarterAcademy() = launchMutation("تم تفعيل النموذج التعليمي الجاهز بنجاح!") {
        repository.seedStarterAcademy()
    }

    fun saveAcademyProfile(profile: AcademyProfile, existsInCloud: Boolean) =
        launchMutation("تم حفظ بيانات الأكاديمية بنجاح.") {
            repository.saveAcademyProfile(profile, existsInCloud)
        }

    fun saveTeacher(teacher: Teacher) =
        launchMutation(if (teacher.id.isBlank()) "تمت إضافة المدرس." else "تم تحديث بيانات المدرس.") {
            repository.saveTeacher(teacher)
        }

    fun deleteTeacher(id: String) = launchMutation("تم حذف المدرس.") {
        repository.deleteTeacher(id)
    }

    fun saveCourse(course: Course) =
        launchMutation(if (course.id.isBlank()) "تمت إضافة الكورس." else "تم تحديث الكورس.") {
            repository.saveCourse(course)
        }

    fun deleteCourse(id: String) = launchMutation("تم حذف الكورس.") {
        repository.deleteCourse(id)
    }

    fun saveVideo(video: VideoLesson) =
        launchMutation(if (video.id.isBlank()) "تمت إضافة الفيديو التعليمي." else "تم تحديث الفيديو.") {
            repository.saveVideo(video)
        }

    fun deleteVideo(id: String) = launchMutation("تم حذف الفيديو.") {
        repository.deleteVideo(id)
    }

    fun saveGalleryPhoto(photo: GalleryPhoto) =
        launchMutation(if (photo.id.isBlank()) "تمت إضافة الصورة للمعرض." else "تم تحديث الصورة.") {
            repository.saveGalleryPhoto(photo)
        }

    fun deleteGalleryPhoto(id: String) = launchMutation("تم حذف الصورة.") {
        repository.deleteGalleryPhoto(id)
    }

    fun saveExam(exam: InteractiveExam) =
        launchMutation(if (exam.id.isBlank()) "تم إنشاء الامتحان التفاعلي." else "تم تحديث الامتحان.") {
            repository.saveExam(exam)
        }

    fun deleteExam(id: String) = launchMutation("تم حذف الامتحان.") {
        repository.deleteExam(id)
    }

    fun recordExamResult(result: ExamResult) =
        launchMutation("تم حفظ نتيجتك في سجل الامتحانات.") {
            repository.recordExamResult(result)
        }

    fun deleteExamResult(id: String) = launchMutation("تم حذف النتيجة من السجل.") {
        repository.deleteExamResult(id)
    }
}
