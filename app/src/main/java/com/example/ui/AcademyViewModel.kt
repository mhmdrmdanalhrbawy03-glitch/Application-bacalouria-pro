package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademyProfile
import com.example.data.AcademyRepository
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
import com.example.data.UiState
import com.example.data.VideoLesson
import com.example.data.friendlyFirestoreMessage
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AcademyViewModel(
    private val repository: AcademyRepository,
    val currentUserId: String,
    val currentUserEmail: String?,
    firebaseUser: FirebaseUser?
) : ViewModel() {

    val isPlatformOwner: Boolean =
        AppRoles.isOwnerEmail(currentUserEmail) && (firebaseUser?.isEmailVerified != false)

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

    private val _userRecordSynced = MutableStateFlow(false)
    val userRecordSynced: StateFlow<Boolean> = _userRecordSynced.asStateFlow()

    val currentUserProfileState: StateFlow<UiState<AppUser?>> =
        repository.observeCurrentUserProfile(currentUserId).toUiState()

    val currentUserRole: StateFlow<String> =
        combine(currentUserProfileState, flowOf(isPlatformOwner)) { profileState, owner ->
            when {
                owner -> AppRoles.ROLE_OWNER
                profileState is UiState.Success -> {
                    val userDoc = profileState.data
                    if (userDoc != null && !userDoc.disabled && userDoc.role == AppRoles.ROLE_ADMIN) {
                        AppRoles.ROLE_ADMIN
                    } else {
                        AppRoles.ROLE_STUDENT
                    }
                }
                else -> AppRoles.ROLE_STUDENT
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = if (isPlatformOwner) AppRoles.ROLE_OWNER else AppRoles.ROLE_STUDENT
        )

    val isStaff: StateFlow<Boolean> = currentUserRole
        .map { it == AppRoles.ROLE_OWNER || it == AppRoles.ROLE_ADMIN }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = isPlatformOwner
        )

    // Public shared academy content streams (read-only for students, read/write for staff)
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

    val materialsState: StateFlow<UiState<List<StudyMaterial>>> =
        repository.observeStudyMaterials(currentUserId).toUiState()

    val appUpdateState: StateFlow<UiState<AppUpdateConfig?>> =
        repository.observeAppUpdateConfig(currentUserId).toUiState()

    // Private per-user streams
    val examResultsState: StateFlow<UiState<List<ExamResult>>> =
        repository.observeExamResults(currentUserId).toUiState()

    val enrollmentsState: StateFlow<UiState<List<CourseEnrollment>>> =
        repository.observeEnrollments(currentUserId).toUiState()

    // Staff-only access codes stream (never opened for students -> faster startup & zero permission errors)
    val accessCodesState: StateFlow<UiState<List<AccessCode>>> =
        isStaff.flatMapLatest { staff ->
            if (!staff) flowOf<UiState<List<AccessCode>>>(UiState.Success(emptyList()))
            else repository.observeAccessCodes(currentUserId)
                .map<List<AccessCode>, UiState<List<AccessCode>>> { UiState.Success(it) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    emit(UiState.Error(friendlyFirestoreMessage(fsErr ?: error)))
                }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UiState.Success(emptyList())
        )

    // Owner-only users directory stream
    val allUsersState: StateFlow<UiState<List<AppUser>>> =
        if (isPlatformOwner) {
            repository.observeAllUsers(currentUserId).toUiState()
        } else {
            MutableStateFlow<UiState<List<AppUser>>>(UiState.Success(emptyList())).asStateFlow()
        }

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    init {
        if (firebaseUser != null) {
            viewModelScope.launch {
                val res = repository.ensureCurrentUserRecord(firebaseUser)
                res.onFailure { err ->
                    _messages.tryEmit(friendlyFirestoreMessage(err))
                }
                _userRecordSynced.value = true
            }
        } else {
            _userRecordSynced.value = true
        }
    }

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

    // --- Owner User Management ---
    fun setUserRole(user: AppUser, makeAdmin: Boolean) = launchMutation(
        if (makeAdmin) "تمت ترقية ${user.displayName.ifBlank { user.email }} إلى مشرف."
        else "تم تحويل ${user.displayName.ifBlank { user.email }} إلى دارس."
    ) {
        repository.setUserRole(user.uid.ifBlank { user.id }, user.email, makeAdmin)
    }

    fun setUserDisabled(user: AppUser, disabled: Boolean) = launchMutation(
        if (disabled) "تم تعطيل صلاحيات ${user.displayName.ifBlank { user.email }}."
        else "تم إعادة تفعيل حساب ${user.displayName.ifBlank { user.email }}."
    ) {
        repository.setUserDisabled(user.uid.ifBlank { user.id }, user.email, disabled)
    }

    // --- Academy Management ---
    fun seedStarterAcademy() = launchMutation("تم تفعيل مكتبة نور القرآن الجاهزة!") {
        repository.seedStarterAcademy()
    }

    fun saveAcademyProfile(profile: AcademyProfile, existsInCloud: Boolean) =
        launchMutation("تم حفظ بيانات المنصة بنجاح.") {
            repository.saveAcademyProfile(profile, existsInCloud)
        }

    fun quickRenameAcademy(newName: String, newTagline: String, newAnnouncement: String, existsInCloud: Boolean) =
        launchMutation("تم تحديث اسم المنصة والشريط الإخباري!") {
            repository.quickRenameAcademy(newName, newTagline, newAnnouncement, existsInCloud)
        }

    fun saveTeacher(teacher: Teacher) =
        launchMutation(if (teacher.id.isBlank()) "تمت إضافة القارئ / المعلم." else "تم تحديث البيانات.") {
            repository.saveTeacher(teacher)
        }

    fun toggleTeacherAvailability(teacherId: String, availableNow: Boolean) =
        launchMutation(if (availableNow) "ظاهر الآن في شريط القرّاء والمعلمين." else "تم الإخفاء من شريط المتاحين.") {
            repository.toggleTeacherAvailability(teacherId, availableNow)
        }

    fun deleteTeacher(id: String) = launchMutation("تم حذف القارئ / المعلم.") {
        repository.deleteTeacher(id)
    }

    fun saveCourse(course: Course) =
        launchMutation(if (course.id.isBlank()) "تمت إضافة الدورة القرآنية." else "تم تحديث الدورة.") {
            repository.saveCourse(course)
        }

    fun deleteCourse(id: String) = launchMutation("تم حذف الدورة.") {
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
        launchMutation(if (exam.id.isBlank()) "تم إنشاء الاختبار التفاعلي." else "تم تحديث الاختبار.") {
            repository.saveExam(exam)
        }

    fun deleteExam(id: String) = launchMutation("تم حذف الاختبار.") {
        repository.deleteExam(id)
    }

    fun recordExamResult(result: ExamResult) =
        launchMutation("تم حفظ نتيجتك في سجل الاختبارات.") {
            repository.recordExamResult(result)
        }

    fun createAccessCode(code: AccessCode) =
        launchMutation("تم إنشاء كود التفعيل بنجاح.") {
            repository.createAccessCode(code)
        }

    fun generateAccessCodeBatch(
        count: Int,
        courseId: String,
        courseTitle: String,
        maxUses: Long,
        note: String
    ) = launchMutation("تم توليد دفعة الأكواد وحفظها بنجاح!") {
        repository.generateAccessCodeBatch(count, courseId, courseTitle, maxUses, note)
    }

    fun toggleAccessCodeActive(codeId: String, active: Boolean) =
        launchMutation(if (active) "تم تفعيل الكود." else "تم إيقاف الكود مؤقتاً.") {
            repository.toggleAccessCodeActive(codeId, active)
        }

    fun deleteAccessCode(id: String) = launchMutation("تم حذف الكود.") {
        repository.deleteAccessCode(id)
    }

    fun redeemAccessCode(
        course: Course,
        rawCode: String,
        studentName: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.redeemAccessCode(course, rawCode, studentName)
            _busy.value = false
            result.onSuccess { msg ->
                _messages.tryEmit(msg)
                onResult(true, msg)
            }.onFailure { err ->
                val msg = friendlyFirestoreMessage(err)
                _messages.tryEmit(msg)
                onResult(false, msg)
            }
        }
    }

    fun saveStudyMaterial(material: StudyMaterial) =
        launchMutation(if (material.id.isBlank()) "تمت إضافة الملف بنجاح." else "تم تحديث بيانات الملف.") {
            repository.saveStudyMaterial(material)
        }

    fun deleteStudyMaterial(id: String) = launchMutation("تم حذف الملف.") {
        repository.deleteStudyMaterial(id)
    }

    fun saveAppUpdateConfig(config: AppUpdateConfig, existsInCloud: Boolean) =
        launchMutation(
            if (config.mandatory && config.minRequiredVersionCode > 1L) {
                "تم نشر التحديث الإجباري لجميع المستخدمين!"
            } else {
                "تم حفظ إعدادات التحديث."
            }
        ) {
            repository.saveAppUpdateConfig(config, existsInCloud)
        }
}
