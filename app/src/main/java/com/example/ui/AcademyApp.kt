package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.BuildConfig
import com.example.R
import com.example.auth.safeCreateCredentialManager
import com.example.auth.safeGetFirebaseAuth
import com.example.auth.signOutUser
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
import com.example.ui.components.InAppFileViewerDialog
import com.example.ui.components.InAppVideoPlayerDialog
import com.example.ui.components.MandatoryUpdateScreen
import com.example.ui.components.QuickRenameAcademyDialog
import com.example.ui.components.RedeemCodeDialog
import com.example.ui.screens.AcademyProfileSheet
import com.example.ui.screens.AccessCodeEditorSheet
import com.example.ui.screens.AppUpdateEditorSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ControlPanelScreen
import com.example.ui.screens.CourseEditorSheet
import com.example.ui.screens.CoursesAndVideosScreen
import com.example.ui.screens.ExamEditorSheet
import com.example.ui.screens.ExamsScreen
import com.example.ui.screens.GalleryEditorSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MaterialEditorSheet
import com.example.ui.screens.TeacherEditorSheet
import com.example.ui.screens.TeachersAndGalleryScreen
import com.example.ui.screens.UserAccountSheet
import com.example.ui.screens.VideoEditorSheet
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private data class NavDestination(
    val index: Int,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val studentDestinations = listOf(
    NavDestination(0, "الرئيسية", Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestination(1, "الكورسات", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories),
    NavDestination(2, "المدرسون", Icons.Rounded.Groups, Icons.Outlined.Groups),
    NavDestination(3, "الامتحانات", Icons.Rounded.Quiz, Icons.Outlined.Quiz)
)

private val staffDestinations = studentDestinations + listOf(
    NavDestination(4, "الإدارة", Icons.Rounded.DashboardCustomize, Icons.Outlined.DashboardCustomize)
)

@Composable
fun AcademyApp() {
    val context = LocalContext.current
    val auth = remember(context) { safeGetFirebaseAuth(context) }

    if (auth == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.widthIn(max = 420.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudOff,
                    contentDescription = "خطأ في إعدادات Firebase",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text("إعدادات السحابة غير مكتملة", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "تعذّر تهيئة Firebase في هذه النسخة. تأكد من وجود ملف google-services.json الصحيح وإعادة بناء التطبيق.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        var currentUser by remember(auth) { mutableStateOf(auth.currentUser) }

        DisposableEffect(auth) {
            val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                currentUser = firebaseAuth.currentUser
            }
            auth.addAuthStateListener(listener)
            onDispose { auth.removeAuthStateListener(listener) }
        }

        val user = currentUser
        if (user == null) {
            AuthScreen(onAuthSuccess = { currentUser = auth.currentUser })
        } else {
            key(user.uid) {
                AcademyMainContent(firebaseUser = user)
            }
        }
    }
}

@Composable
private fun AcademyMainContent(
    firebaseUser: FirebaseUser
) {
    val currentUserId = firebaseUser.uid
    val userEmail = firebaseUser.email
    val displayName = firebaseUser.displayName.orEmpty()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { safeCreateCredentialManager(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val viewModel: AcademyViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                AcademyViewModel(AcademyRepository(db), currentUserId, userEmail, firebaseUser)
            }
        }
    )

    val userRole by viewModel.currentUserRole.collectAsStateWithLifecycle()
    val isStaff by viewModel.isStaff.collectAsStateWithLifecycle()
    val isOwner = viewModel.isPlatformOwner

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val teachersState by viewModel.teachersState.collectAsStateWithLifecycle()
    val coursesState by viewModel.coursesState.collectAsStateWithLifecycle()
    val videosState by viewModel.videosState.collectAsStateWithLifecycle()
    val galleryState by viewModel.galleryState.collectAsStateWithLifecycle()
    val examsState by viewModel.examsState.collectAsStateWithLifecycle()
    val resultsState by viewModel.examResultsState.collectAsStateWithLifecycle()
    val accessCodesState by viewModel.accessCodesState.collectAsStateWithLifecycle()
    val enrollmentsState by viewModel.enrollmentsState.collectAsStateWithLifecycle()
    val materialsState by viewModel.materialsState.collectAsStateWithLifecycle()
    val appUpdateState by viewModel.appUpdateState.collectAsStateWithLifecycle()
    val allUsersState by viewModel.allUsersState.collectAsStateWithLifecycle()
    val isBusy by viewModel.busy.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val firstError = listOf(
        profileState,
        teachersState,
        coursesState,
        videosState,
        galleryState,
        examsState,
        materialsState
    )
        .filterIsInstance<UiState.Error>()
        .firstOrNull()
    LaunchedEffect(firstError?.message) {
        if (firstError != null) {
            snackbarHostState.showSnackbar(firstError.message)
        }
    }

    val profile: AcademyProfile? = (profileState as? UiState.Success)?.data
    val teachers: List<Teacher> = (teachersState as? UiState.Success)?.data ?: emptyList()
    val courses: List<Course> = (coursesState as? UiState.Success)?.data ?: emptyList()
    val videos: List<VideoLesson> = (videosState as? UiState.Success)?.data ?: emptyList()
    val materials: List<StudyMaterial> = (materialsState as? UiState.Success)?.data ?: emptyList()
    val gallery: List<GalleryPhoto> = (galleryState as? UiState.Success)?.data ?: emptyList()
    val exams: List<InteractiveExam> = (examsState as? UiState.Success)?.data ?: emptyList()
    val results: List<ExamResult> = (resultsState as? UiState.Success)?.data ?: emptyList()
    val accessCodes: List<AccessCode> = (accessCodesState as? UiState.Success)?.data ?: emptyList()
    val enrollments: List<CourseEnrollment> = (enrollmentsState as? UiState.Success)?.data ?: emptyList()
    val users: List<AppUser> = (allUsersState as? UiState.Success)?.data ?: emptyList()
    val appUpdateConfig: AppUpdateConfig? = (appUpdateState as? UiState.Success)?.data

    // Hard mandatory update gate (Owner bypasses only via preview; real lock hits older builds)
    val mandatoryUpdate = appUpdateConfig?.takeIf {
        !isOwner && it.mandatory && BuildConfig.VERSION_CODE.toLong() < it.minRequiredVersionCode
    }
    var previewMandatoryUpdate by remember { mutableStateOf(false) }

    val destinations = if (isStaff) staffDestinations else studentDestinations
    var currentTab by remember { mutableIntStateOf(0) }

    // If a user is demoted from Admin to Student live, immediately exit the Control Panel
    LaunchedEffect(isStaff) {
        if (!isStaff && currentTab == 4) {
            currentTab = 0
        }
    }

    if (mandatoryUpdate != null) {
        MandatoryUpdateScreen(config = mandatoryUpdate, isPreview = false)
    } else if (previewMandatoryUpdate) {
        MandatoryUpdateScreen(
            config = appUpdateConfig?.copy(
                latestVersionCode = maxOf(appUpdateConfig.latestVersionCode, BuildConfig.VERSION_CODE.toLong() + 1L),
                minRequiredVersionCode = maxOf(appUpdateConfig.minRequiredVersionCode, BuildConfig.VERSION_CODE.toLong() + 1L),
                latestVersionName = appUpdateConfig.latestVersionName.takeIf { it != BuildConfig.VERSION_NAME } ?: "2.0.0",
                mandatory = true
            ) ?: AppUpdateConfig(
                latestVersionCode = BuildConfig.VERSION_CODE.toLong() + 1L,
                minRequiredVersionCode = BuildConfig.VERSION_CODE.toLong() + 1L,
                latestVersionName = "2.0.0",
                title = "تحديث إجباري جديد",
                releaseNotes = "مشغل فيديو مدمج داخل التطبيق + مكتبة ملفات وملازم PDF + نظام صلاحيات المالك والمشرفين.",
                mandatory = true
            ),
            isPreview = true,
            onExitPreview = { previewMandatoryUpdate = false }
        )
    } else {
        val isInitialLoading = profileState is UiState.Loading && coursesState is UiState.Loading

        var activeExam by remember { mutableStateOf<InteractiveExam?>(null) }
        var playingVideo by remember { mutableStateOf<VideoLesson?>(null) }
        var viewingMaterial by remember { mutableStateOf<StudyMaterial?>(null) }
        var showAccountSheet by remember { mutableStateOf(false) }

        // Staff Editor Sheets & Dialogs
        var showProfileSheet by remember { mutableStateOf(false) }
        var showQuickRenameDialog by remember { mutableStateOf(false) }
        var redeemingCourse by remember { mutableStateOf<Course?>(null) }
        var showAccessCodeSheet by remember { mutableStateOf(false) }
        var showAppUpdateSheet by remember { mutableStateOf(false) }
        var editingTeacher by remember { mutableStateOf<Teacher?>(null) }
        var showTeacherSheet by remember { mutableStateOf(false) }
        var editingCourse by remember { mutableStateOf<Course?>(null) }
        var showCourseSheet by remember { mutableStateOf(false) }
        var editingVideo by remember { mutableStateOf<VideoLesson?>(null) }
        var showVideoSheet by remember { mutableStateOf(false) }
        var editingMaterial by remember { mutableStateOf<StudyMaterial?>(null) }
        var showMaterialSheet by remember { mutableStateOf(false) }
        var editingPhoto by remember { mutableStateOf<GalleryPhoto?>(null) }
        var showPhotoSheet by remember { mutableStateOf(false) }
        var editingExam by remember { mutableStateOf<InteractiveExam?>(null) }
        var showExamSheet by remember { mutableStateOf(false) }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            destinations.forEach { dest ->
                                val selected = currentTab == dest.index
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        if (dest.index != 3) activeExam = null
                                        currentTab = dest.index
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label, maxLines = 1) }
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            destinations.forEach { dest ->
                                val selected = currentTab == dest.index
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        if (dest.index != 3) activeExam = null
                                        currentTab = dest.index
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label, maxLines = 1) }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        if (isInitialLoading) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
                            }
                        } else {
                            when (currentTab) {
                                0 -> HomeScreen(
                                    profile = profile,
                                    teachers = teachers,
                                    courses = courses,
                                    videos = videos,
                                    gallery = gallery,
                                    exams = exams,
                                    enrollments = enrollments,
                                    userRole = userRole,
                                    userDisplayName = displayName,
                                    userEmail = userEmail,
                                    isBusy = isBusy,
                                    onOpenAccount = { showAccountSheet = true },
                                    onSeedStarter = { if (isStaff) viewModel.seedStarterAcademy() },
                                    onQuickRename = { if (isStaff) showQuickRenameDialog = true },
                                    onEditProfile = { if (isStaff) showProfileSheet = true },
                                    onNavigateCourses = { currentTab = 1 },
                                    onNavigateTeachers = { currentTab = 2 },
                                    onNavigateExams = { currentTab = 3 },
                                    onNavigateDashboard = { if (isStaff) currentTab = 4 },
                                    onOpenVideo = { playingVideo = it },
                                    onStartExam = { exam ->
                                        activeExam = exam
                                        currentTab = 3
                                    },
                                    onRedeemCourse = { redeemingCourse = it }
                                )

                                1 -> CoursesAndVideosScreen(
                                    courses = courses,
                                    videos = videos,
                                    materials = materials,
                                    enrollments = enrollments,
                                    onOpenVideo = { playingVideo = it },
                                    onOpenMaterial = { viewingMaterial = it },
                                    onRedeemCourse = { redeemingCourse = it },
                                    onAddFromDashboard = if (isStaff) ({ currentTab = 4 }) else null
                                )

                                2 -> TeachersAndGalleryScreen(
                                    teachers = teachers,
                                    gallery = gallery,
                                    onAddFromDashboard = if (isStaff) ({ currentTab = 4 }) else null
                                )

                                3 -> ExamsScreen(
                                    exams = exams,
                                    results = results,
                                    activeExam = activeExam,
                                    onSelectExam = { activeExam = it },
                                    onSubmitResult = { viewModel.recordExamResult(it) },
                                    onAddFromDashboard = if (isStaff) {
                                        {
                                            activeExam = null
                                            currentTab = 4
                                        }
                                    } else null
                                )

                                4 -> if (isStaff) {
                                    ControlPanelScreen(
                                        isOwner = isOwner,
                                        userRole = userRole,
                                        users = users,
                                        profile = profile,
                                        teachers = teachers,
                                        courses = courses,
                                        videos = videos,
                                        materials = materials,
                                        gallery = gallery,
                                        exams = exams,
                                        results = results,
                                        accessCodes = accessCodes,
                                        enrollments = enrollments,
                                        appUpdateConfig = appUpdateConfig,
                                        userEmail = userEmail,
                                        onToggleUserAdmin = { u, makeAdmin -> viewModel.setUserRole(u, makeAdmin) },
                                        onToggleUserDisabled = { u, disabled -> viewModel.setUserDisabled(u, disabled) },
                                        onEditProfile = { showProfileSheet = true },
                                        onQuickRename = { showQuickRenameDialog = true },
                                        onAddOrEditTeacher = {
                                            editingTeacher = it
                                            showTeacherSheet = true
                                        },
                                        onToggleTeacherAvailable = { id, av -> viewModel.toggleTeacherAvailability(id, av) },
                                        onDeleteTeacher = { viewModel.deleteTeacher(it) },
                                        onAddOrEditCourse = {
                                            editingCourse = it
                                            showCourseSheet = true
                                        },
                                        onDeleteCourse = { viewModel.deleteCourse(it) },
                                        onAddOrEditVideo = {
                                            editingVideo = it
                                            showVideoSheet = true
                                        },
                                        onDeleteVideo = { viewModel.deleteVideo(it) },
                                        onAddOrEditMaterial = {
                                            editingMaterial = it
                                            showMaterialSheet = true
                                        },
                                        onDeleteMaterial = { viewModel.deleteStudyMaterial(it) },
                                        onAddOrEditPhoto = {
                                            editingPhoto = it
                                            showPhotoSheet = true
                                        },
                                        onDeletePhoto = { viewModel.deleteGalleryPhoto(it) },
                                        onAddOrEditExam = {
                                            editingExam = it
                                            showExamSheet = true
                                        },
                                        onDeleteExam = { viewModel.deleteExam(it) },
                                        onAddAccessCode = { showAccessCodeSheet = true },
                                        onGenerateBatchCodes = {
                                            viewModel.generateAccessCodeBatch(
                                                count = 5,
                                                courseId = "",
                                                courseTitle = "جميع الكورسات المدفوعة (VIP)",
                                                maxUses = 1L,
                                                note = "دفعة سريعة تلقائية"
                                            )
                                        },
                                        onToggleCodeActive = { id, active -> viewModel.toggleAccessCodeActive(id, active) },
                                        onDeleteAccessCode = { viewModel.deleteAccessCode(it) },
                                        onEditAppUpdate = { if (isOwner) showAppUpdateSheet = true },
                                        onPreviewMandatoryUpdate = { if (isOwner) previewMandatoryUpdate = true },
                                        onCopyMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                        onSeedStarter = { viewModel.seedStarterAcademy() },
                                        onSignOut = { signOutUser(context, credentialManager, scope) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showAccountSheet) {
            UserAccountSheet(
                displayName = displayName,
                email = userEmail.orEmpty(),
                role = userRole,
                enrolledCount = enrollments.size,
                examsCount = results.size,
                onOpenControlPanel = if (isStaff) ({ currentTab = 4 }) else null,
                onSignOut = { signOutUser(context, credentialManager, scope) },
                onDismiss = { showAccountSheet = false }
            )
        }

        // Staff-only Editor Sheets
        if (isStaff && showProfileSheet) {
            AcademyProfileSheet(
                existing = profile,
                onSave = { updated, exists -> viewModel.saveAcademyProfile(updated, exists) },
                onDismiss = { showProfileSheet = false }
            )
        }
        if (isStaff && showTeacherSheet) {
            TeacherEditorSheet(
                existing = editingTeacher,
                onSave = { viewModel.saveTeacher(it) },
                onDismiss = { showTeacherSheet = false }
            )
        }
        if (isStaff && showCourseSheet) {
            CourseEditorSheet(
                existing = editingCourse,
                teachers = teachers,
                onSave = { viewModel.saveCourse(it) },
                onDismiss = { showCourseSheet = false }
            )
        }
        if (isStaff && showVideoSheet) {
            VideoEditorSheet(
                existing = editingVideo,
                courses = courses,
                onSave = { viewModel.saveVideo(it) },
                onDismiss = { showVideoSheet = false }
            )
        }
        if (isStaff && showPhotoSheet) {
            GalleryEditorSheet(
                existing = editingPhoto,
                onSave = { viewModel.saveGalleryPhoto(it) },
                onDismiss = { showPhotoSheet = false }
            )
        }
        if (isStaff && showExamSheet) {
            ExamEditorSheet(
                existing = editingExam,
                onSave = { viewModel.saveExam(it) },
                onDismiss = { showExamSheet = false }
            )
        }
        if (isStaff && showQuickRenameDialog) {
            QuickRenameAcademyDialog(
                currentName = profile?.name ?: "منار أكاديمي",
                currentTagline = profile?.tagline ?: "نصنع التميز التعليمي بأحدث الأساليب",
                currentAnnouncement = profile?.announcementText.orEmpty(),
                onSave = { newName, newTagline, newAnnouncement ->
                    viewModel.quickRenameAcademy(newName, newTagline, newAnnouncement, profile != null)
                },
                onDismiss = { showQuickRenameDialog = false }
            )
        }
        if (isStaff && showAccessCodeSheet) {
            AccessCodeEditorSheet(
                courses = courses,
                onSave = { viewModel.createAccessCode(it) },
                onDismiss = { showAccessCodeSheet = false }
            )
        }
        if (isStaff && showMaterialSheet) {
            MaterialEditorSheet(
                existing = editingMaterial,
                courses = courses,
                onSave = { viewModel.saveStudyMaterial(it) },
                onDismiss = { showMaterialSheet = false }
            )
        }
        if (isOwner && showAppUpdateSheet) {
            AppUpdateEditorSheet(
                existing = appUpdateConfig,
                onSave = { cfg, exists -> viewModel.saveAppUpdateConfig(cfg, exists) },
                onDismiss = { showAppUpdateSheet = false }
            )
        }

        // Student & Staff Shared Dialogs
        redeemingCourse?.let { course ->
            RedeemCodeDialog(
                course = course,
                isBusy = isBusy,
                onRedeem = { code, studentName, onDone ->
                    viewModel.redeemAccessCode(course, code, studentName, onDone)
                },
                onDismiss = { redeemingCourse = null }
            )
        }
        playingVideo?.let { video ->
            InAppVideoPlayerDialog(
                video = video,
                playlist = videos,
                onSelectVideo = { playingVideo = it },
                onDismiss = { playingVideo = null }
            )
        }
        viewingMaterial?.let { mat ->
            InAppFileViewerDialog(
                material = mat,
                onMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                onDismiss = { viewingMaterial = null }
            )
        }
    }
}
