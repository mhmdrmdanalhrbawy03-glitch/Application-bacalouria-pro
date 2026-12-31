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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import com.example.ai.AcademyAiContext
import com.example.ai.AiAssistantViewModel
import com.example.data.GitHubAutoUpdateChecker
import com.example.data.GitHubUpdateCheckResult
import com.example.ui.screens.AdhkarAndTasbihScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.QuranMushafScreen
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsActive
import com.example.data.BuiltInQuranContent
import com.example.data.LiveQuranMediaService
import com.example.data.UpdateInstallTracker
import com.example.ui.components.AnimatedNavIcon
import com.example.ui.components.UpdateCenterSheet
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.IslamicLibraryScreen
import com.example.data.ForumRepository
import com.example.ui.screens.IslamicToolsScreen
import com.example.ui.screens.ReligiousForumScreen
import com.example.ui.screens.PrayerAndAdhanScreen
import com.example.ui.screens.QiblaCompassScreen
import com.example.ui.screens.SacredMonthsScreen
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.Sapphire900
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class NavDestination(
    val index: Int,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val studentDestinations = listOf(
    NavDestination(0, "الرئيسية", Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestination(6, "المصحف", Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    NavDestination(8, "الأذان", Icons.Rounded.NotificationsActive, Icons.Outlined.NotificationsActive),
    NavDestination(7, "الأذكار", Icons.Rounded.Spa, Icons.Outlined.Spa),
    NavDestination(12, "حسابي", Icons.Rounded.Person, Icons.Outlined.Person)
)

private val staffDestinations = listOf(
    NavDestination(0, "الرئيسية", Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestination(6, "المصحف", Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    NavDestination(8, "الأذان", Icons.Rounded.NotificationsActive, Icons.Outlined.NotificationsActive),
    NavDestination(7, "الأذكار", Icons.Rounded.Spa, Icons.Outlined.Spa),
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
    val rawTeachers: List<Teacher> = (teachersState as? UiState.Success)?.data ?: emptyList()
    val rawCourses: List<Course> = (coursesState as? UiState.Success)?.data ?: emptyList()
    val rawVideos: List<VideoLesson> = (videosState as? UiState.Success)?.data ?: emptyList()
    val materials: List<StudyMaterial> = (materialsState as? UiState.Success)?.data ?: emptyList()
    val rawGallery: List<GalleryPhoto> = (galleryState as? UiState.Success)?.data ?: emptyList()
    val rawExams: List<InteractiveExam> = (examsState as? UiState.Success)?.data ?: emptyList()

    // Live real videos fetched from official mp3quran.net API (no fake videos!)
    var liveApiVideos by remember { mutableStateOf<List<VideoLesson>>(emptyList()) }
    var isSyncingMedia by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val fetchedLive = LiveQuranMediaService.fetchLiveChannels()
        val fetchedVids = LiveQuranMediaService.fetchAllRealVideos()
        if (fetchedLive.isNotEmpty() || fetchedVids.isNotEmpty()) {
            liveApiVideos = (fetchedLive + fetchedVids).distinctBy { it.videoUrl }
        }
    }

    // Merge Firestore content with complete built-in Quran library + live MP3Quran videos
    val teachers: List<Teacher> = remember(rawTeachers) {
        (rawTeachers + BuiltInQuranContent.teachers).distinctBy { it.id }
    }
    val courses: List<Course> = remember(rawCourses) {
        (rawCourses + BuiltInQuranContent.courses).distinctBy { it.id }
    }
    val videos: List<VideoLesson> = remember(rawVideos, liveApiVideos) {
        (rawVideos + BuiltInQuranContent.videos + liveApiVideos)
            .distinctBy { it.id }
            .distinctBy { it.videoUrl.ifBlank { it.id } }
    }
    val gallery: List<GalleryPhoto> = remember(rawGallery) {
        (rawGallery + BuiltInQuranContent.gallery).distinctBy { it.id }
    }
    val exams: List<InteractiveExam> = remember(rawExams) {
        (rawExams + BuiltInQuranContent.exams).distinctBy { it.id }
    }
    val results: List<ExamResult> = (resultsState as? UiState.Success)?.data ?: emptyList()
    val accessCodes: List<AccessCode> = (accessCodesState as? UiState.Success)?.data ?: emptyList()
    val enrollments: List<CourseEnrollment> = (enrollmentsState as? UiState.Success)?.data ?: emptyList()
    val users: List<AppUser> = (allUsersState as? UiState.Success)?.data ?: emptyList()
    val appUpdateConfig: AppUpdateConfig? = (appUpdateState as? UiState.Success)?.data

    // Automatic GitHub Releases check (zero admin intervention required!)
    val lifecycleOwner = LocalLifecycleOwner.current
    var gitHubCheckState by remember { mutableStateOf<GitHubUpdateCheckResult>(GitHubUpdateCheckResult.Idle) }
    var recheckTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(appUpdateConfig?.githubRepo, appUpdateConfig?.apkUrl, appUpdateConfig?.autoCheckGitHub, recheckTrigger) {
        if (appUpdateConfig?.autoCheckGitHub == false) {
            gitHubCheckState = GitHubUpdateCheckResult.Idle
            return@LaunchedEffect
        }
        val hasRepo = GitHubAutoUpdateChecker.resolveRepository(appUpdateConfig) != null
        if (!hasRepo) {
            gitHubCheckState = GitHubUpdateCheckResult.NotConfigured
            return@LaunchedEffect
        }
        gitHubCheckState = GitHubUpdateCheckResult.Checking
        gitHubCheckState = GitHubAutoUpdateChecker.checkLatestRelease(
            firestoreConfig = appUpdateConfig,
            context = context
        )
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                UpdateInstallTracker.confirmPendingIfUpdated(context)
                recheckTrigger++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Continuous automatic polling every 90 seconds so ALL users see new updates immediately without tapping "Check"
    LaunchedEffect(appUpdateConfig?.githubRepo, appUpdateConfig?.apkUrl, appUpdateConfig?.autoCheckGitHub) {
        if (appUpdateConfig?.autoCheckGitHub == false) return@LaunchedEffect
        while (true) {
            delay(90_000L)
            recheckTrigger++
        }
    }

    val gitHubUpdateAvailable = gitHubCheckState as? GitHubUpdateCheckResult.UpdateAvailable
    val gitHubMandatoryUpdate = gitHubUpdateAvailable?.config
    val firestoreMandatoryUpdate = appUpdateConfig?.takeIf { cfg ->
        cfg.mandatory &&
            BuildConfig.VERSION_CODE.toLong() < cfg.minRequiredVersionCode &&
            !UpdateInstallTracker.isInstalledVersionMatches(context, cfg.apkUrl.trim(), cfg.latestVersionCode) &&
            (!isOwner || cfg.apkUrl.trim().startsWith("https://"))
    }
    // Prefer automatic release update — shows immediately for ALL users until installed, never looping on same release
    val mandatoryUpdate = gitHubMandatoryUpdate ?: firestoreMandatoryUpdate
    val isGitHubUpdate = gitHubMandatoryUpdate != null
    val activeReleaseKey = gitHubUpdateAvailable?.let {
        UpdateInstallTracker.buildReleaseKey(it.config, it.tagName)
    } ?: firestoreMandatoryUpdate?.let {
        UpdateInstallTracker.buildReleaseKey(it)
    }.orEmpty()

    val gitHubStatusLabel = when (val gh = gitHubCheckState) {
        GitHubUpdateCheckResult.Idle -> ""
        GitHubUpdateCheckResult.Checking -> "جاري التحقق من وجود تحديثات جديدة..."
        GitHubUpdateCheckResult.NotConfigured ->
            "التطبيق جاهز لاستقبال التحديثات التلقائية."
        is GitHubUpdateCheckResult.UpToDate ->
            "تطبيقك محدّث على آخر إصدار متاح."
        is GitHubUpdateCheckResult.UpdateAvailable ->
            "يتوفر إصدار أحدث وجاهز للتثبيت الآن."
        is GitHubUpdateCheckResult.Error -> gh.message
    }

    // AI Assistant ViewModel kept alive across tab switches
    val aiViewModel: AiAssistantViewModel = viewModel(key = "ai_$currentUserId")
    val aiMessages by aiViewModel.messages.collectAsStateWithLifecycle()
    val aiSelectedMode by aiViewModel.selectedMode.collectAsStateWithLifecycle()
    val aiIsGenerating by aiViewModel.isGenerating.collectAsStateWithLifecycle()
    val aiStatusMessage by aiViewModel.statusMessage.collectAsStateWithLifecycle()
    val aiConnectionState by aiViewModel.connectionState.collectAsStateWithLifecycle()
    val aiIsTestingConnection by aiViewModel.isTestingConnection.collectAsStateWithLifecycle()

    LaunchedEffect(profile, courses, teachers, videos, materials, exams, userRole, displayName) {
        aiViewModel.updateAcademyContext(
            AcademyAiContext(
                academyName = profile?.name?.takeIf { it.isNotBlank() } ?: "نور القرآن",
                userRole = userRole,
                userName = displayName,
                courses = courses,
                teachers = teachers,
                videos = videos,
                materials = materials,
                exams = exams
            )
        )
    }

    var previewMandatoryUpdate by remember { mutableStateOf(false) }

    val destinations = if (isStaff) staffDestinations else studentDestinations
    var currentTab by remember { mutableIntStateOf(0) }
    var previousTabBeforeAi by remember { mutableIntStateOf(0) }
    var previousTabBeforeQibla by remember { mutableIntStateOf(0) }
    var libraryInitialTab by remember { mutableIntStateOf(0) }
    var toolsInitialTab by remember { mutableIntStateOf(0) }
    var previousTabBeforeLibrary by remember { mutableIntStateOf(0) }
    var previousTabBeforeTools by remember { mutableIntStateOf(0) }
    var previousTabBeforeAccount by remember { mutableIntStateOf(0) }
    var previousTabBeforeSacred by remember { mutableIntStateOf(0) }
    var previousTabBeforeForum by remember { mutableIntStateOf(0) }
    var sacredInitialSeasonIndex by remember { mutableIntStateOf(0) }
    var coursesInitialSubTab by remember { mutableIntStateOf(0) }
    var initialQuranSurah by remember { mutableStateOf<Int?>(null) }
    val forumRepository = remember(context) {
        val dbId = context.getString(R.string.firestore_database_id)
        ForumRepository(FirebaseFirestore.getInstance(dbId))
    }

    // If a user is demoted from Admin to Student live, immediately exit the Control Panel
    LaunchedEffect(isStaff) {
        if (!isStaff && currentTab == 4) {
            currentTab = 0
        }
    }

    if (mandatoryUpdate != null) {
        MandatoryUpdateScreen(
            config = mandatoryUpdate,
            isPreview = false,
            isGitHubAutoUpdate = isGitHubUpdate,
            releaseKey = activeReleaseKey,
            onRecheck = { recheckTrigger++ },
            onInstalledConfirmed = {
                gitHubCheckState = GitHubUpdateCheckResult.UpToDate(
                    repo = mandatoryUpdate.githubRepo,
                    latestTag = mandatoryUpdate.latestVersionName
                )
            }
        )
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
                releaseNotes = "تحسينات شاملة في تلاوة المصحف والأذان والأذكار مع المساعد الذكي.",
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
        var showUpdateCenter by remember { mutableStateOf(false) }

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
                floatingActionButton = {
                    if (currentTab != 5 && currentTab != 6) {
                        FloatingActionButton(
                            onClick = {
                                previousTabBeforeAi = currentTab
                                currentTab = 5
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                            modifier = Modifier.testTag("ai_assistant_fab")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "فتح مساعد الذكاء الاصطناعي"
                            )
                        }
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        Column {
                            HorizontalDivider(
                                thickness = 0.75.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            )
                            NavigationBar(
                                windowInsets = WindowInsets.navigationBars,
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 1.dp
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
                                            AnimatedNavIcon(
                                                icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label,
                                                selected = selected,
                                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        },
                                        label = { Text(dest.label, maxLines = 1) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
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
                                        AnimatedNavIcon(
                                            icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label,
                                            selected = selected,
                                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
                                    label = { Text(dest.label, maxLines = 1) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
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
                                    onOpenAccount = {
                                        if (currentTab != 12) previousTabBeforeAccount = currentTab
                                        currentTab = 12
                                    },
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
                                    onRedeemCourse = { redeemingCourse = it },
                                    onOpenAiAssistant = {
                                        if (currentTab != 5) previousTabBeforeAi = currentTab
                                        currentTab = 5
                                    },
                                    onAskAiAboutAyah = { surahName, ayahNumber, ayahText ->
                                        if (currentTab != 5) previousTabBeforeAi = currentTab
                                        currentTab = 5
                                        aiViewModel.askAboutAyah(surahName, ayahNumber, ayahText)
                                    },
                                    onOpenQuran = { currentTab = 6 },
                                    onOpenQuranSurah = { surahNum ->
                                        initialQuranSurah = surahNum
                                        currentTab = 6
                                    },
                                    onOpenAdhkar = { currentTab = 7 },
                                    onOpenPrayerAndAdhan = { currentTab = 8 },
                                    onOpenQibla = {
                                        previousTabBeforeQibla = currentTab
                                        currentTab = 9
                                    },
                                    onOpenLessons = {
                                        coursesInitialSubTab = 3
                                        currentTab = 1
                                    },
                                    onOpenLibraryTab = { idx ->
                                        if (currentTab != 10) previousTabBeforeLibrary = currentTab
                                        libraryInitialTab = idx
                                        currentTab = 10
                                    },
                                    onOpenToolsTab = { idx ->
                                        if (currentTab != 11) previousTabBeforeTools = currentTab
                                        toolsInitialTab = idx
                                        currentTab = 11
                                    },
                                    onOpenSacredMonths = { idx ->
                                        if (currentTab != 13) previousTabBeforeSacred = currentTab
                                        sacredInitialSeasonIndex = idx
                                        currentTab = 13
                                    },
                                    onOpenForum = {
                                        if (currentTab != 14) previousTabBeforeForum = currentTab
                                        currentTab = 14
                                    }
                                )

                                1 -> CoursesAndVideosScreen(
                                    courses = courses,
                                    videos = videos,
                                    audioRecitations = BuiltInQuranContent.audioRecitations,
                                    materials = materials,
                                    enrollments = enrollments,
                                    initialSubTab = coursesInitialSubTab,
                                    isSyncingMedia = isSyncingMedia,
                                    onRefreshLiveMedia = {
                                        if (!isSyncingMedia) {
                                            scope.launch {
                                                isSyncingMedia = true
                                                val fetchedLive = LiveQuranMediaService.fetchLiveChannels()
                                                val fetchedVids = LiveQuranMediaService.fetchAllRealVideos()
                                                isSyncingMedia = false
                                                val combined = (fetchedLive + fetchedVids).distinctBy { it.videoUrl }
                                                if (combined.isNotEmpty()) {
                                                    liveApiVideos = combined
                                                    snackbarHostState.showSnackbar("تم تحديث ${combined.size} فيديو وقناة مباشرة حقيقية.")
                                                } else {
                                                    snackbarHostState.showSnackbar("تعذّر تحديث المكتبة الآن. تحقق من الاتصال بالإنترنت.")
                                                }
                                            }
                                        }
                                    },
                                    onConsumeInitialSubTab = { coursesInitialSubTab = 0 },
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
                                        gitHubStatusLabel = gitHubStatusLabel,
                                        onCheckGitHubNow = {
                                            recheckTrigger++
                                            scope.launch {
                                                snackbarHostState.showSnackbar("جاري التحقق من توفر تحديث جديد...")
                                            }
                                        },
                                        onCopyMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                        onSeedStarter = { viewModel.seedStarterAcademy() },
                                        onSignOut = { signOutUser(context, credentialManager, scope) }
                                    )
                                }

                                5 -> AiAssistantScreen(
                                    messages = aiMessages,
                                    selectedMode = aiSelectedMode,
                                    isGenerating = aiIsGenerating,
                                    statusMessage = aiStatusMessage,
                                    connectionState = aiConnectionState,
                                    isTestingConnection = aiIsTestingConnection,
                                    onTestConnection = {
                                        aiViewModel.runConnectionTest { res ->
                                            scope.launch {
                                                snackbarHostState.showSnackbar(
                                                    if (res.ok) res.messageAr
                                                    else "${res.messageAr}${if (res.technicalDetail.isNotBlank()) " (${res.technicalDetail.take(45)})" else ""}"
                                                )
                                            }
                                        }
                                    },
                                    onOpenForum = {
                                        currentTab = 14
                                    },
                                    isStaff = isStaff,
                                    academyName = profile?.name?.takeIf { it.isNotBlank() } ?: "نور القرآن",
                                    showBackButton = true,
                                    onBack = { currentTab = previousTabBeforeAi.takeIf { it != 5 } ?: 0 },
                                    onSelectMode = { aiViewModel.selectMode(it) },
                                    onSendMessage = { prompt, bmp -> aiViewModel.sendMessage(prompt, bmp) },
                                    onRetryMessage = { failed -> aiViewModel.retryMessage(failed) },
                                    onStopGeneration = { aiViewModel.stopGeneration() },
                                    onClearConversation = { aiViewModel.clearConversation() },
                                    onCopyFeedback = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    }
                                )

                                6 -> QuranMushafScreen(
                                    initialSurahNumber = initialQuranSurah,
                                    onConsumeInitialSurah = { initialQuranSurah = null },
                                    onAskAiAboutAyah = { surahName, ayahNumber, ayahText ->
                                        if (currentTab != 5) previousTabBeforeAi = currentTab
                                        currentTab = 5
                                        aiViewModel.askAboutAyah(surahName, ayahNumber, ayahText)
                                    },
                                    onFeedback = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    }
                                )

                                7 -> AdhkarAndTasbihScreen(
                                    onOpenPrayerAndAdhan = { currentTab = 8 }
                                )

                                8 -> PrayerAndAdhanScreen(
                                    onOpenQibla = {
                                        previousTabBeforeQibla = 8
                                        currentTab = 9
                                    },
                                    onFeedback = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    }
                                )

                                9 -> QiblaCompassScreen(
                                    onBack = { currentTab = previousTabBeforeQibla.takeIf { it != 9 } ?: 0 },
                                    onOpenCityPicker = { currentTab = 8 }
                                )

                                10 -> IslamicLibraryScreen(
                                    initialTab = libraryInitialTab,
                                    onBack = { currentTab = previousTabBeforeLibrary.takeIf { it != 10 } ?: 0 },
                                    onAskAi = { prompt ->
                                        if (currentTab != 5) previousTabBeforeAi = currentTab
                                        currentTab = 5
                                        aiViewModel.sendMessage(prompt, null)
                                    },
                                    onFeedback = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    }
                                )

                                11 -> IslamicToolsScreen(
                                    initialTab = toolsInitialTab,
                                    onBack = { currentTab = previousTabBeforeTools.takeIf { it != 11 } ?: 0 },
                                    onOpenSacredMonths = { idx ->
                                        if (currentTab != 13) previousTabBeforeSacred = currentTab
                                        sacredInitialSeasonIndex = idx
                                        currentTab = 13
                                    },
                                    onFeedback = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    }
                                )

                                12 -> AccountScreen(
                                    displayName = displayName,
                                    email = userEmail.orEmpty(),
                                    role = userRole,
                                    enrolledCount = enrollments.size,
                                    examsCount = results.size,
                                    updateStatusLabel = gitHubStatusLabel,
                                    onBack = { currentTab = previousTabBeforeAccount.takeIf { it != 12 } ?: 0 },
                                    onOpenQuran = { currentTab = 6 },
                                    onOpenSacredMonths = {
                                        previousTabBeforeSacred = 12
                                        sacredInitialSeasonIndex = 0
                                        currentTab = 13
                                    },
                                    onOpenPrayerSettings = { currentTab = 8 },
                                    onOpenLibraryFavorites = {
                                        previousTabBeforeLibrary = 12
                                        libraryInitialTab = 0
                                        currentTab = 10
                                    },
                                    onOpenUpdateCenter = { showUpdateCenter = true },
                                    onOpenAiAssistant = {
                                        previousTabBeforeAi = 12
                                        currentTab = 5
                                    },
                                    onOpenControlPanel = if (isStaff) ({ currentTab = 4 }) else null,
                                    onSignOut = { signOutUser(context, credentialManager, scope) }
                                )

                                13 -> SacredMonthsScreen(
                                    initialSeasonIndex = sacredInitialSeasonIndex,
                                    onBack = { currentTab = previousTabBeforeSacred.takeIf { it != 13 } ?: 0 },
                                    onAskAi = { prompt ->
                                        if (currentTab != 5) previousTabBeforeAi = currentTab
                                        currentTab = 5
                                        aiViewModel.sendMessage(prompt, null)
                                    },
                                    onFeedback = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    }
                                )

                                14 -> ReligiousForumScreen(
                                    repo = forumRepository,
                                    currentUserId = currentUserId,
                                    userDisplayName = displayName,
                                    isStaff = isStaff,
                                    onBack = { currentTab = previousTabBeforeForum.takeIf { it != 14 } ?: 0 },
                                    onAskAiFiqh = { title, details ->
                                        previousTabBeforeAi = 14
                                        currentTab = 5
                                        aiViewModel.askFiqhQuestion(title, details)
                                    },
                                    onFeedback = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    }
                                )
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
                onOpenUpdateCenter = { showUpdateCenter = true },
                onSignOut = { signOutUser(context, credentialManager, scope) },
                onDismiss = { showAccountSheet = false }
            )
        }

        if (showUpdateCenter) {
            UpdateCenterSheet(
                appUpdateConfig = appUpdateConfig,
                currentCheckState = gitHubCheckState,
                onRefreshCheck = { recheckTrigger++ },
                onDismiss = { showUpdateCenter = false }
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
                currentName = profile?.name ?: "نور القرآن",
                currentTagline = profile?.tagline ?: "المصحف الشريف، التلاوات الخاشعة، دروس التجويد، والأذكار",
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
