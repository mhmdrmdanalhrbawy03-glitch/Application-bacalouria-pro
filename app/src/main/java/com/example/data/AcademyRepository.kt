package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AcademyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google أولاً.")

    private fun userRoot(uid: String) = db.collection("users").document(uid)

    private fun <T> Flow<T>.logStreamErrors(uid: String, path: String): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
    }

    // --- Real-time Streams ---
    fun observeAcademyProfile(userId: String): Flow<AcademyProfile?> = flow {
        val path = "users/$userId/settings/academy"
        emitAll(
            userRoot(userId).collection("settings").document("academy")
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        AcademyProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logStreamErrors(userId, path)
        )
    }

    fun observeTeachers(userId: String): Flow<List<Teacher>> = flow {
        val path = "users/$userId/teachers"
        emitAll(
            userRoot(userId).collection("teachers")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Teacher::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareByDescending<Teacher> { it.availableNow }.thenByDescending { it.rating })
                }
                .logStreamErrors(userId, path)
        )
    }

    fun observeCourses(userId: String): Flow<List<Course>> = flow {
        val path = "users/$userId/courses"
        emitAll(
            userRoot(userId).collection("courses")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Course::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareByDescending<Course> { it.featured }.thenByDescending { it.createdAt?.seconds ?: 0L })
                }
                .logStreamErrors(userId, path)
        )
    }

    fun observeVideos(userId: String): Flow<List<VideoLesson>> = flow {
        val path = "users/$userId/videos"
        emitAll(
            userRoot(userId).collection("videos")
                .snapshots()
                .map { snap ->
                    snap.toObjects(VideoLesson::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logStreamErrors(userId, path)
        )
    }

    fun observeGallery(userId: String): Flow<List<GalleryPhoto>> = flow {
        val path = "users/$userId/gallery"
        emitAll(
            userRoot(userId).collection("gallery")
                .snapshots()
                .map { snap ->
                    snap.toObjects(GalleryPhoto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logStreamErrors(userId, path)
        )
    }

    fun observeExams(userId: String): Flow<List<InteractiveExam>> = flow {
        val path = "users/$userId/exams"
        emitAll(
            userRoot(userId).collection("exams")
                .snapshots()
                .map { snap ->
                    snap.toObjects(InteractiveExam::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logStreamErrors(userId, path)
        )
    }

    fun observeExamResults(userId: String): Flow<List<ExamResult>> = flow {
        val path = "users/$userId/examResults"
        emitAll(
            userRoot(userId).collection("examResults")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ExamResult::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logStreamErrors(userId, path)
        )
    }

    fun observeAccessCodes(userId: String): Flow<List<AccessCode>> = flow {
        val path = "users/$userId/accessCodes"
        emitAll(
            userRoot(userId).collection("accessCodes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AccessCode::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareByDescending<AccessCode> { it.active }.thenByDescending { it.createdAt?.seconds ?: 0L })
                }
                .logStreamErrors(userId, path)
        )
    }

    fun observeEnrollments(userId: String): Flow<List<CourseEnrollment>> = flow {
        val path = "users/$userId/enrollments"
        emitAll(
            userRoot(userId).collection("enrollments")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CourseEnrollment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logStreamErrors(userId, path)
        )
    }

    fun observeStudyMaterials(userId: String): Flow<List<StudyMaterial>> = flow {
        val path = "users/$userId/materials"
        emitAll(
            userRoot(userId).collection("materials")
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudyMaterial::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logStreamErrors(userId, path)
        )
    }

    fun observeAppUpdateConfig(userId: String): Flow<AppUpdateConfig?> = flow {
        val path = "users/$userId/appUpdates/config"
        emitAll(
            userRoot(userId).collection("appUpdates").document("config")
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(AppUpdateConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logStreamErrors(userId, path)
        )
    }

    // --- Academy Profile CRUD ---
    suspend fun saveAcademyProfile(
        profile: AcademyProfile,
        existsInCloud: Boolean
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/settings/academy"
        return try {
            val uid = requireUserId()
            val name = profile.name.trim()
            require(name.isNotEmpty() && name.length <= 80) { "اسم الأكاديمية يجب أن يكون بين 1 و80 حرفاً." }
            val ref = userRoot(uid).collection("settings").document("academy")
            docPath = ref.path
            val baseFields = mapOf<String, Any>(
                "name" to name,
                "tagline" to profile.tagline.trim().take(140),
                "about" to profile.about.trim().take(600),
                "phone" to profile.phone.trim().take(30),
                "address" to profile.address.trim().take(140),
                "studentsCount" to profile.studentsCount.coerceIn(0L, 1_000_000L),
                "heroImageKey" to profile.heroImageKey.ifBlank { "hero" }.take(30),
                "heroImageUrl" to profile.heroImageUrl.trim().take(500),
                "heroImageData" to profile.heroImageData.take(120_000),
                "announcementText" to profile.announcementText.trim().take(200),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existsInCloud) {
                ref.update(baseFields).await()
            } else {
                ref.set(baseFields + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (existsInCloud) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun quickRenameAcademy(
        newName: String,
        newTagline: String,
        newAnnouncement: String,
        existsInCloud: Boolean
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/settings/academy"
        return try {
            val uid = requireUserId()
            val cleanName = newName.trim()
            require(cleanName.isNotEmpty() && cleanName.length <= 80) { "يرجى إدخال اسم صالح للأكاديمية." }
            val ref = userRoot(uid).collection("settings").document("academy")
            docPath = ref.path
            val fields = mapOf<String, Any>(
                "name" to cleanName,
                "tagline" to newTagline.trim().take(140),
                "announcementText" to newAnnouncement.trim().take(200),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existsInCloud) {
                ref.update(fields).await()
            } else {
                ref.set(fields + mapOf("userId" to uid, "heroImageKey" to "hero", "createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (existsInCloud) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // --- Teacher CRUD ---
    suspend fun saveTeacher(teacher: Teacher): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/teachers"
        return try {
            val uid = requireUserId()
            val name = teacher.name.trim()
            val specialty = teacher.specialty.trim()
            require(name.isNotEmpty() && name.length <= 80) { "يرجى إدخال اسم المدرس." }
            require(specialty.isNotEmpty() && specialty.length <= 80) { "يرجى إدخال التخصص." }
            val col = userRoot(uid).collection("teachers")
            val isUpdate = teacher.id.isNotBlank()
            val ref = if (isUpdate) col.document(teacher.id) else col.document()
            docPath = ref.path
            val baseFields = mapOf<String, Any>(
                "name" to name,
                "specialty" to specialty,
                "bio" to teacher.bio.trim().take(500),
                "experienceYears" to teacher.experienceYears.coerceIn(0L, 60L),
                "rating" to teacher.rating.coerceIn(0.0, 5.0),
                "avatarColorHex" to teacher.avatarColorHex.ifBlank { "#0D9488" }.take(12),
                "imageKey" to teacher.imageKey.ifBlank { "math" }.take(30),
                "imageUrl" to teacher.imageUrl.trim().take(500),
                "imageData" to teacher.imageData.take(120_000),
                "availableNow" to teacher.availableNow,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isUpdate) {
                ref.update(baseFields).await()
            } else {
                ref.set(baseFields + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (teacher.id.isNotBlank()) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleTeacherAvailability(teacherId: String, availableNow: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/teachers/$teacherId"
        return try {
            val uid = requireUserId()
            val ref = userRoot(uid).collection("teachers").document(teacherId)
            docPath = ref.path
            ref.update(mapOf("availableNow" to availableNow, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTeacher(teacherId: String): Result<Unit> = deleteDocument("teachers", teacherId)

    // --- Course CRUD ---
    suspend fun saveCourse(course: Course): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/courses"
        return try {
            val uid = requireUserId()
            val title = course.title.trim()
            val subject = course.subject.trim()
            require(title.isNotEmpty() && title.length <= 100) { "يرجى إدخال عنوان الكورس." }
            require(subject.isNotEmpty() && subject.length <= 60) { "يرجى تحديد المادة." }
            val col = userRoot(uid).collection("courses")
            val isUpdate = course.id.isNotBlank()
            val ref = if (isUpdate) col.document(course.id) else col.document()
            docPath = ref.path
            val baseFields = mapOf<String, Any>(
                "title" to title,
                "description" to course.description.trim().take(600),
                "subject" to subject,
                "gradeLevel" to course.gradeLevel.trim().take(60),
                "teacherId" to course.teacherId.take(128),
                "teacherName" to course.teacherName.trim().take(80),
                "lessonsCount" to course.lessonsCount.coerceIn(0L, 500L),
                "durationHours" to course.durationHours.coerceIn(0L, 500L),
                "priceText" to course.priceText.trim().take(40),
                "priceAmount" to course.priceAmount.coerceIn(0L, 100_000L),
                "featured" to course.featured,
                "paid" to course.paid,
                "requiresCode" to course.requiresCode,
                "imageKey" to course.imageKey.ifBlank { "science" }.take(30),
                "imageUrl" to course.imageUrl.trim().take(500),
                "imageData" to course.imageData.take(120_000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isUpdate) {
                ref.update(baseFields).await()
            } else {
                ref.set(baseFields + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (course.id.isNotBlank()) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCourse(courseId: String): Result<Unit> = deleteDocument("courses", courseId)

    // --- Video Lesson CRUD ---
    suspend fun saveVideo(video: VideoLesson): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/videos"
        return try {
            val uid = requireUserId()
            val title = video.title.trim()
            val url = video.videoUrl.trim()
            require(title.isNotEmpty() && title.length <= 120) { "يرجى إدخال عنوان الفيديو." }
            require(url.isNotEmpty() && url.length <= 500) { "يرجى إدخال رابط الفيديو." }
            val col = userRoot(uid).collection("videos")
            val isUpdate = video.id.isNotBlank()
            val ref = if (isUpdate) col.document(video.id) else col.document()
            docPath = ref.path
            val baseFields = mapOf<String, Any>(
                "title" to title,
                "description" to video.description.trim().take(400),
                "videoUrl" to url,
                "courseId" to video.courseId.take(128),
                "courseTitle" to video.courseTitle.trim().take(100),
                "teacherName" to video.teacherName.trim().take(80),
                "durationText" to video.durationText.trim().take(30),
                "imageKey" to video.imageKey.ifBlank { "tech" }.take(30),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isUpdate) {
                ref.update(baseFields).await()
            } else {
                ref.set(baseFields + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (video.id.isNotBlank()) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteVideo(videoId: String): Result<Unit> = deleteDocument("videos", videoId)

    // --- Gallery Photo CRUD ---
    suspend fun saveGalleryPhoto(photo: GalleryPhoto): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/gallery"
        return try {
            val uid = requireUserId()
            val title = photo.title.trim()
            val category = photo.category.trim().ifBlank { "قاعات" }
            require(title.isNotEmpty() && title.length <= 100) { "يرجى إدخال عنوان الصورة." }
            val col = userRoot(uid).collection("gallery")
            val isUpdate = photo.id.isNotBlank()
            val ref = if (isUpdate) col.document(photo.id) else col.document()
            docPath = ref.path
            val baseFields = mapOf<String, Any>(
                "title" to title,
                "category" to category.take(40),
                "caption" to photo.caption.trim().take(300),
                "imageKey" to photo.imageKey.ifBlank { "hall" }.take(30),
                "imageUrl" to photo.imageUrl.trim().take(500),
                "imageData" to photo.imageData.take(120_000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isUpdate) {
                ref.update(baseFields).await()
            } else {
                ref.set(baseFields + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (photo.id.isNotBlank()) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteGalleryPhoto(photoId: String): Result<Unit> = deleteDocument("gallery", photoId)

    // --- Interactive Exam CRUD ---
    suspend fun saveExam(exam: InteractiveExam): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/exams"
        return try {
            val uid = requireUserId()
            val title = exam.title.trim()
            val subject = exam.subject.trim()
            require(title.isNotEmpty() && title.length <= 120) { "يرجى إدخال عنوان الامتحان." }
            require(subject.isNotEmpty() && subject.length <= 60) { "يرجى تحديد المادة." }
            require(exam.questions.isNotEmpty() && exam.questions.size <= 40) { "أضف سؤالاً واحداً على الأقل (الحد الأقصى 40)." }

            val serializedQuestions = exam.questions.map { q ->
                val cleanOptions = q.options.map { it.trim() }.filter { it.isNotEmpty() }.take(6)
                require(cleanOptions.size >= 2) { "كل سؤال يجب أن يحتوي على خيارين على الأقل." }
                val safeCorrect = q.correctIndex.toInt().coerceIn(0, cleanOptions.lastIndex)
                mapOf(
                    "prompt" to q.prompt.trim().take(300),
                    "options" to cleanOptions,
                    "correctIndex" to safeCorrect.toLong(),
                    "explanation" to q.explanation.trim().take(300)
                )
            }

            val col = userRoot(uid).collection("exams")
            val isUpdate = exam.id.isNotBlank()
            val ref = if (isUpdate) col.document(exam.id) else col.document()
            docPath = ref.path
            val baseFields = mapOf<String, Any>(
                "title" to title,
                "subject" to subject,
                "durationMinutes" to exam.durationMinutes.coerceIn(1L, 240L),
                "passingScore" to exam.passingScore.coerceIn(0L, 100L),
                "questions" to serializedQuestions,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isUpdate) {
                ref.update(baseFields).await()
            } else {
                ref.set(baseFields + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (exam.id.isNotBlank()) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteExam(examId: String): Result<Unit> = deleteDocument("exams", examId)

    // --- Exam Results ---
    suspend fun recordExamResult(result: ExamResult): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/examResults"
        return try {
            val uid = requireUserId()
            val studentName = result.studentName.trim().ifBlank { "طالب" }.take(80)
            val ref = userRoot(uid).collection("examResults").document()
            docPath = ref.path
            val payload = mapOf<String, Any>(
                "userId" to uid,
                "examId" to result.examId.take(128),
                "examTitle" to result.examTitle.trim().take(120),
                "studentName" to studentName,
                "score" to result.score.coerceIn(0L, 100L),
                "correctCount" to result.correctCount.coerceIn(0L, 100L),
                "totalQuestions" to result.totalQuestions.coerceIn(1L, 100L),
                "passed" to result.passed,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // --- Access Codes & Paid Course Redemption ---
    suspend fun createAccessCode(accessCode: AccessCode): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/accessCodes"
        return try {
            val uid = requireUserId()
            val normalizedCode = accessCode.code.trim().uppercase()
            require(normalizedCode.matches(Regex("^[A-Z0-9_\\-]{4,32}$"))) {
                "يجب أن يتكون الكود من 4 إلى 32 حرفاً إنجليزياً كبيراً أو رقماً أو شرطة."
            }
            val ref = userRoot(uid).collection("accessCodes").document()
            docPath = ref.path
            val payload = mapOf<String, Any>(
                "userId" to uid,
                "code" to normalizedCode,
                "courseId" to accessCode.courseId.take(128),
                "courseTitle" to accessCode.courseTitle.trim().take(100),
                "maxUses" to accessCode.maxUses.coerceIn(1L, 1000L),
                "usedCount" to 0L,
                "active" to true,
                "note" to accessCode.note.trim().take(140),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun generateAccessCodeBatch(
        count: Int,
        courseId: String,
        courseTitle: String,
        maxUses: Long,
        note: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val safeCount = count.coerceIn(1, 20)
            val batch = db.batch()
            val ts = FieldValue.serverTimestamp()
            val col = userRoot(uid).collection("accessCodes")
            repeat(safeCount) {
                val ref = col.document()
                batch.set(
                    ref,
                    mapOf(
                        "userId" to uid,
                        "code" to AcademyPresets.generateVoucherCode(),
                        "courseId" to courseId.take(128),
                        "courseTitle" to courseTitle.trim().take(100),
                        "maxUses" to maxUses.coerceIn(1L, 1000L),
                        "usedCount" to 0L,
                        "active" to true,
                        "note" to note.trim().take(140),
                        "createdAt" to ts,
                        "updatedAt" to ts
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/accessCodes")
            Result.failure(e)
        }
    }

    suspend fun toggleAccessCodeActive(codeId: String, active: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/accessCodes/$codeId"
        return try {
            val uid = requireUserId()
            val ref = userRoot(uid).collection("accessCodes").document(codeId)
            docPath = ref.path
            ref.update(mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAccessCode(codeId: String): Result<Unit> = deleteDocument("accessCodes", codeId)

    /**
     * Atomically verifies an access code, increments its usage count, and unlocks the target paid course.
     */
    suspend fun redeemAccessCode(
        course: Course,
        rawCode: String,
        studentName: String
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/enrollments/${course.id}"
        return try {
            val uid = requireUserId()
            val normalizedCode = rawCode.trim().uppercase()
            require(normalizedCode.matches(Regex("^[A-Z0-9_\\-]{4,32}$"))) {
                "صيغة الكود غير صحيحة. تأكد من إدخال الكود بدقة."
            }
            val cleanStudent = studentName.trim().ifBlank { "طالب" }.take(80)

            val querySnap = userRoot(uid).collection("accessCodes")
                .whereEqualTo("code", normalizedCode)
                .get()
                .await()

            val matchedDoc = querySnap.documents.firstOrNull()
                ?: return Result.failure(IllegalArgumentException("الكود غير موجود. تحقق من الكود وحاول مرة أخرى."))

            val codeRef = matchedDoc.reference
            val enrollmentRef = userRoot(uid).collection("enrollments").document(course.id)
            docPath = enrollmentRef.path

            db.runTransaction { tx ->
                val freshCode = tx.get(codeRef)
                val isActive = freshCode.getBoolean("active") ?: false
                val maxUses = freshCode.getLong("maxUses") ?: 1L
                val usedCount = freshCode.getLong("usedCount") ?: 0L
                val boundCourseId = freshCode.getString("courseId").orEmpty()

                if (!isActive) {
                    throw IllegalStateException("هذا الكود موقوف حالياً من لوحة التحكم.")
                }
                if (usedCount >= maxUses) {
                    throw IllegalStateException("تم استهلاك الحد الأقصى لاستخدام هذا الكود.")
                }
                if (boundCourseId.isNotBlank() && boundCourseId != course.id) {
                    val boundTitle = freshCode.getString("courseTitle").orEmpty().ifBlank { "كورس آخر" }
                    throw IllegalStateException("هذا الكود مخصص لكورس «$boundTitle» فقط.")
                }

                tx.update(
                    codeRef,
                    mapOf(
                        "usedCount" to usedCount + 1L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    enrollmentRef,
                    mapOf(
                        "userId" to uid,
                        "courseId" to course.id,
                        "courseTitle" to course.title.take(100),
                        "codeUsed" to normalizedCode,
                        "studentName" to cleanStudent,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            Result.success("تم فتح كورس «${course.title}» بنجاح! بالتوفيق.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- Study Materials (Files / PDFs) CRUD ---
    suspend fun saveStudyMaterial(material: StudyMaterial): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/materials"
        return try {
            val uid = requireUserId()
            val title = material.title.trim()
            val url = material.fileUrl.trim()
            require(title.isNotEmpty() && title.length <= 120) { "يرجى إدخال عنوان الملف." }
            require(url.isNotEmpty() && url.length <= 500) { "يرجى إدخال رابط الملف." }
            val safeUrl = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
            val col = userRoot(uid).collection("materials")
            val isUpdate = material.id.isNotBlank()
            val ref = if (isUpdate) col.document(material.id) else col.document()
            docPath = ref.path
            val baseFields = mapOf<String, Any>(
                "title" to title,
                "description" to material.description.trim().take(400),
                "subject" to material.subject.trim().take(60),
                "courseId" to material.courseId.take(128),
                "courseTitle" to material.courseTitle.trim().take(100),
                "teacherName" to material.teacherName.trim().take(80),
                "fileUrl" to safeUrl.take(500),
                "fileType" to material.fileType.trim().uppercase().ifBlank { "PDF" }.take(16),
                "sizeLabel" to material.sizeLabel.trim().take(30),
                "pagesCount" to material.pagesCount.coerceIn(0L, 5000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isUpdate) {
                ref.update(baseFields).await()
            } else {
                ref.set(baseFields + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (material.id.isNotBlank()) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyMaterial(materialId: String): Result<Unit> = deleteDocument("materials", materialId)

    // --- Mandatory In-App Update Configuration ---
    suspend fun saveAppUpdateConfig(
        config: AppUpdateConfig,
        existsInCloud: Boolean
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/appUpdates/config"
        return try {
            val uid = requireUserId()
            val latest = config.latestVersionCode.coerceIn(1L, 1_000_000L)
            val minReq = config.minRequiredVersionCode.coerceIn(1L, latest)
            val versionName = config.latestVersionName.trim().ifBlank { "$latest.0" }.take(40)
            val ref = userRoot(uid).collection("appUpdates").document("config")
            docPath = ref.path
            val baseFields = mapOf<String, Any>(
                "latestVersionCode" to latest,
                "minRequiredVersionCode" to minReq,
                "latestVersionName" to versionName,
                "title" to config.title.trim().ifBlank { "تحديث جديد متاح" }.take(120),
                "releaseNotes" to config.releaseNotes.trim().take(1000),
                "apkUrl" to config.apkUrl.trim().take(500),
                "fileSizeLabel" to config.fileSizeLabel.trim().take(30),
                "mandatory" to config.mandatory,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existsInCloud) {
                ref.update(baseFields).await()
            } else {
                ref.set(baseFields + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (existsInCloud) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun deleteDocument(collection: String, docId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/$collection/$docId"
        return try {
            val uid = requireUserId()
            require(docId.isNotBlank()) { "معرّف العنصر غير صالح." }
            val ref = userRoot(uid).collection(collection).document(docId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedStarterAcademy(): Result<Unit> {
        return try {
            val uid = requireUserId()
            val root = userRoot(uid)
            val batch = db.batch()
            val ts = FieldValue.serverTimestamp()

            batch.set(
                root.collection("settings").document("academy"),
                mapOf(
                    "userId" to uid,
                    "name" to "منار أكاديمي",
                    "tagline" to "نور المعرفة يصنع قادة المستقبل",
                    "about" to "أكاديمية وسنتر تعليمي متكامل يجمع بين نخبة المدرسين، الكورسات المدفوعة والمجانية بنظام الأكواد، الشرح التفاعلي، والامتحانات الذكية.",
                    "phone" to "01012345678",
                    "address" to "المبنى الرئيسي — شارع الجامعة، قاعات ذكية مجهزة",
                    "studentsCount" to 1240L,
                    "heroImageKey" to "hero",
                    "heroImageUrl" to "",
                    "heroImageData" to "",
                    "announcementText" to "فتح باب الحجز للترم الجديد • استخدم كود الخصم VIP-2026-PASS لتجربة فتح الكورسات المدفوعة!",
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )

            val t1 = root.collection("teachers").document("teacher_math")
            val t2 = root.collection("teachers").document("teacher_science")
            val t3 = root.collection("teachers").document("teacher_tech")
            val t4 = root.collection("teachers").document("teacher_english")
            batch.set(
                t1,
                mapOf(
                    "userId" to uid,
                    "name" to "أ. كريم عبد الرحمن",
                    "specialty" to "الرياضيات والهندسة",
                    "bio" to "خبرة أكثر من 14 عاماً في تبسيط التفاضل والتكامل وبناء مهارات الحل السريع.",
                    "experienceYears" to 14L,
                    "rating" to 4.9,
                    "avatarColorHex" to "#0F2B46",
                    "imageKey" to "math",
                    "imageUrl" to "",
                    "imageData" to "",
                    "availableNow" to true,
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )
            batch.set(
                t2,
                mapOf(
                    "userId" to uid,
                    "name" to "د. سلمى المنصور",
                    "specialty" to "الكيمياء والعلوم",
                    "bio" to "متخصصة في التعليم التفاعلي والتجارب المعملية المبسّطة لطلاب المرحلة الثانوية.",
                    "experienceYears" to 11L,
                    "rating" to 4.8,
                    "avatarColorHex" to "#0D9488",
                    "imageKey" to "science",
                    "imageUrl" to "",
                    "imageData" to "",
                    "availableNow" to true,
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )
            batch.set(
                t3,
                mapOf(
                    "userId" to uid,
                    "name" to "م. عمر طارق",
                    "specialty" to "البرمجة وتطوير التطبيقات",
                    "bio" to "مهندس برمجيات ومدرب تقني يركز على المشاريع العملية والتفكير الخوارزمي.",
                    "experienceYears" to 8L,
                    "rating" to 4.9,
                    "avatarColorHex" to "#D97706",
                    "imageKey" to "tech",
                    "imageUrl" to "",
                    "imageData" to "",
                    "availableNow" to true,
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )
            batch.set(
                t4,
                mapOf(
                    "userId" to uid,
                    "name" to "أ. ندى الشريف",
                    "specialty" to "اللغة الإنجليزية والترجمة",
                    "bio" to "مدربة محادثة وإعداد لاختبارات اللغة الدولية بأسلوب تفاعلي شيّق.",
                    "experienceYears" to 9L,
                    "rating" to 5.0,
                    "avatarColorHex" to "#1E5280",
                    "imageKey" to "hall",
                    "imageUrl" to "",
                    "imageData" to "",
                    "availableNow" to true,
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )

            val c1 = root.collection("courses").document("course_calc")
            val c2 = root.collection("courses").document("course_chem")
            val c3 = root.collection("courses").document("course_code")
            batch.set(
                c1,
                mapOf(
                    "userId" to uid,
                    "title" to "إتقان التفاضل والتكامل",
                    "description" to "منهج شامل يغطي النهايات، الاشتقاق، وتطبيقات التكامل مع بنوك أسئلة محلولة.",
                    "subject" to "الرياضيات",
                    "gradeLevel" to "الثانوية العامة",
                    "teacherId" to t1.id,
                    "teacherName" to "أ. كريم عبد الرحمن",
                    "lessonsCount" to 28L,
                    "durationHours" to 22L,
                    "priceText" to "450 ج.م",
                    "priceAmount" to 450L,
                    "featured" to true,
                    "paid" to true,
                    "requiresCode" to true,
                    "imageKey" to "math",
                    "imageUrl" to "",
                    "imageData" to "",
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )
            batch.set(
                c2,
                mapOf(
                    "userId" to uid,
                    "title" to "أسرار الكيمياء العضوية",
                    "description" to "فهم المعادلات والتحويلات العضوية بطريقة بصرية ممتعة دون حفظ عشوائي.",
                    "subject" to "الكيمياء",
                    "gradeLevel" to "الصف الثالث الثانوي",
                    "teacherId" to t2.id,
                    "teacherName" to "د. سلمى المنصور",
                    "lessonsCount" to 20L,
                    "durationHours" to 16L,
                    "priceText" to "390 ج.م",
                    "priceAmount" to 390L,
                    "featured" to true,
                    "paid" to true,
                    "requiresCode" to true,
                    "imageKey" to "science",
                    "imageUrl" to "",
                    "imageData" to "",
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )
            batch.set(
                c3,
                mapOf(
                    "userId" to uid,
                    "title" to "أساسيات البرمجة الحديثة",
                    "description" to "مدخل عملي لتطوير التطبيقات وحل المشكلات وبناء أول مشروع لك خطوة بخطوة.",
                    "subject" to "البرمجة",
                    "gradeLevel" to "جميع المراحل",
                    "teacherId" to t3.id,
                    "teacherName" to "م. عمر طارق",
                    "lessonsCount" to 18L,
                    "durationHours" to 14L,
                    "priceText" to "مجاني",
                    "priceAmount" to 0L,
                    "featured" to true,
                    "paid" to false,
                    "requiresCode" to false,
                    "imageKey" to "tech",
                    "imageUrl" to "",
                    "imageData" to "",
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )

            // Starter demo access codes
            batch.set(
                root.collection("accessCodes").document("code_vip_demo"),
                mapOf(
                    "userId" to uid,
                    "code" to "VIP-2026-PASS",
                    "courseId" to "",
                    "courseTitle" to "جميع الكورسات المدفوعة",
                    "maxUses" to 20L,
                    "usedCount" to 0L,
                    "active" to true,
                    "note" to "كود شامل تجريبي لفتح أي كورس مدفوع",
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )
            batch.set(
                root.collection("accessCodes").document("code_calc_demo"),
                mapOf(
                    "userId" to uid,
                    "code" to "CALC-900-KEY",
                    "courseId" to c1.id,
                    "courseTitle" to "إتقان التفاضل والتكامل",
                    "maxUses" to 5L,
                    "usedCount" to 0L,
                    "active" to true,
                    "note" to "دفعة التفاضل المميزة",
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )

            batch.set(
                root.collection("videos").document("vid_limits"),
                mapOf(
                    "userId" to uid,
                    "title" to "مراجعة شاملة على النهايات",
                    "description" to "حل أهم 15 فكرة امتحانية في درس النهايات والاتصال.",
                    "videoUrl" to "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                    "courseId" to c1.id,
                    "courseTitle" to "إتقان التفاضل والتكامل",
                    "teacherName" to "أ. كريم عبد الرحمن",
                    "durationText" to "28:40",
                    "imageKey" to "math",
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )
            batch.set(
                root.collection("videos").document("vid_chem"),
                mapOf(
                    "userId" to uid,
                    "title" to "مخطط الهيدروكربونات التفاعلي",
                    "description" to "شرح سريع وواضح للألكانات والألكينات والألكاينات.",
                    "videoUrl" to "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                    "courseId" to c2.id,
                    "courseTitle" to "أسرار الكيمياء العضوية",
                    "teacherName" to "د. سلمى المنصور",
                    "durationText" to "21:15",
                    "imageKey" to "science",
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )
            batch.set(
                root.collection("videos").document("vid_code"),
                mapOf(
                    "userId" to uid,
                    "title" to "مقدمة إلى الخوارزميات",
                    "description" to "كيف تفكر كمبرمج وتحل أي مسألة برمجية بسلاسة.",
                    "videoUrl" to "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4",
                    "courseId" to c3.id,
                    "courseTitle" to "أساسيات البرمجة الحديثة",
                    "teacherName" to "م. عمر طارق",
                    "durationText" to "19:05",
                    "imageKey" to "tech",
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )

            // Starter study materials (PDFs & sheets)
            batch.set(
                root.collection("materials").document("mat_calc_pdf"),
                mapOf(
                    "userId" to uid,
                    "title" to "ملزمة قوانين التفاضل والتكامل PDF",
                    "description" to "ملخص شامل لجميع القواعد والأمثلة المحلولة قبل الامتحان.",
                    "subject" to "الرياضيات",
                    "courseId" to c1.id,
                    "courseTitle" to "إتقان التفاضل والتكامل",
                    "teacherName" to "أ. كريم عبد الرحمن",
                    "fileUrl" to "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf",
                    "fileType" to "PDF",
                    "sizeLabel" to "1.2 MB",
                    "pagesCount" to 24L,
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )
            batch.set(
                root.collection("materials").document("mat_chem_pdf"),
                mapOf(
                    "userId" to uid,
                    "title" to "خريطة تفاعلات الكيمياء العضوية",
                    "description" to "ملف مصور يربط جميع المعادلات والتحويلات العضوية بسهولة.",
                    "subject" to "الكيمياء",
                    "courseId" to c2.id,
                    "courseTitle" to "أسرار الكيمياء العضوية",
                    "teacherName" to "د. سلمى المنصور",
                    "fileUrl" to "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf",
                    "fileType" to "PDF",
                    "sizeLabel" to "2.1 MB",
                    "pagesCount" to 16L,
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )
            batch.set(
                root.collection("materials").document("mat_code_pdf"),
                mapOf(
                    "userId" to uid,
                    "title" to "دليل الخوارزميات وبداية البرمجة",
                    "description" to "مذكرة مجانية للمبتدئين بها تمارين عملية وحلول نموذجية.",
                    "subject" to "البرمجة",
                    "courseId" to c3.id,
                    "courseTitle" to "أساسيات البرمجة الحديثة",
                    "teacherName" to "م. عمر طارق",
                    "fileUrl" to "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf",
                    "fileType" to "PDF",
                    "sizeLabel" to "1.8 MB",
                    "pagesCount" to 32L,
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )

            // Default in-app update configuration (not locked initially)
            batch.set(
                root.collection("appUpdates").document("config"),
                mapOf(
                    "userId" to uid,
                    "latestVersionCode" to 1L,
                    "minRequiredVersionCode" to 1L,
                    "latestVersionName" to "1.0",
                    "title" to "أحدث إصدار من التطبيق",
                    "releaseNotes" to "يمكنك رفع رقم الإصدار الأدنى وإضافة رابط ملف APK من GitHub Releases لإجبار جميع المستخدمين على التحديث داخل التطبيق.",
                    "apkUrl" to "",
                    "fileSizeLabel" to "",
                    "mandatory" to false,
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )

            batch.set(
                root.collection("gallery").document("gal_hall"),
                mapOf(
                    "userId" to uid,
                    "title" to "القاعة الرئيسية الذكية",
                    "category" to "قاعات",
                    "caption" to "مقاعد مريحة وإضاءة طبيعية وشاشات عرض تفاعلية.",
                    "imageKey" to "hall",
                    "imageUrl" to "",
                    "imageData" to "",
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )
            batch.set(
                root.collection("gallery").document("gal_library"),
                mapOf(
                    "userId" to uid,
                    "title" to "مكتبة ومساحة المذاكرة",
                    "category" to "فعاليات",
                    "caption" to "بيئة هادئة مخصصة للمجموعات البحثية والمراجعة.",
                    "imageKey" to "hero",
                    "imageUrl" to "",
                    "imageData" to "",
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )
            batch.set(
                root.collection("gallery").document("gal_lab"),
                mapOf(
                    "userId" to uid,
                    "title" to "معمل التجارب العلمية",
                    "category" to "معامل",
                    "caption" to "تجهيزات عملية متكاملة لتطبيق دروس الكيمياء والعلوم.",
                    "imageKey" to "science",
                    "imageUrl" to "",
                    "imageData" to "",
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )

            batch.set(
                root.collection("exams").document("exam_math_1"),
                mapOf(
                    "userId" to uid,
                    "title" to "اختبار سريع: أساسيات التفاضل",
                    "subject" to "الرياضيات",
                    "durationMinutes" to 10L,
                    "passingScore" to 60L,
                    "questions" to listOf(
                        mapOf(
                            "prompt" to "ما مشتقة الدالة f(x) = x² ؟",
                            "options" to listOf("x", "2x", "x²", "2"),
                            "correctIndex" to 1L,
                            "explanation" to "حسب قاعدة القوى: مشتقة xⁿ هي n·xⁿ⁻¹ أي 2x."
                        ),
                        mapOf(
                            "prompt" to "ما قيمة مشتقة أي عدد ثابت؟",
                            "options" to listOf("1", "الثابت نفسه", "صفر", "-1"),
                            "correctIndex" to 2L,
                            "explanation" to "معدل تغيّر الثابت يساوي صفراً دائماً."
                        ),
                        mapOf(
                            "prompt" to "ما ناتج نهاية (x + 3) عندما تؤول x إلى 4؟",
                            "options" to listOf("4", "7", "12", "1"),
                            "correctIndex" to 1L,
                            "explanation" to "بالتعويض المباشر: 4 + 3 = 7."
                        )
                    ),
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )
            batch.set(
                root.collection("exams").document("exam_chem_1"),
                mapOf(
                    "userId" to uid,
                    "title" to "مراجعة تفاعلية: الكيمياء العامة",
                    "subject" to "الكيمياء",
                    "durationMinutes" to 8L,
                    "passingScore" to 50L,
                    "questions" to listOf(
                        mapOf(
                            "prompt" to "ما الرمز الكيميائي لعنصر الأكسجين؟",
                            "options" to listOf("O", "Ox", "Au", "Os"),
                            "correctIndex" to 0L,
                            "explanation" to "الرمز العالمي لعنصر الأكسجين هو O."
                        ),
                        mapOf(
                            "prompt" to "كم عدد ذرات الهيدروجين في جزيء الماء H₂O؟",
                            "options" to listOf("ذرة واحدة", "ذرتان", "ثلاث ذرات", "أربع ذرات"),
                            "correctIndex" to 1L,
                            "explanation" to "يحتوي جزيء الماء على ذرتي هيدروجين وذرة أكسجين واحدة."
                        )
                    ),
                    "createdAt" to ts,
                    "updatedAt" to ts
                )
            )

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/starter_seed")
            Result.failure(e)
        }
    }
}
