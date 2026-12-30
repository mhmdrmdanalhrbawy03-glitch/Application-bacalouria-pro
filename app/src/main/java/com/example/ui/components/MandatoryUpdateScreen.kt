package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.BuildConfig
import com.example.data.ApkValidationResult
import com.example.data.AppUpdateConfig
import com.example.data.DownloadState
import com.example.data.InAppDownloadManager
import com.example.data.UpdateInstallTracker
import com.example.ui.theme.Amber500
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal500
import com.example.ui.theme.Teal600
import kotlinx.coroutines.launch
import java.io.File

/**
 * Full-screen mandatory update gate.
 * When [isPreview] is false, there is NO dismiss/skip/close button and back navigation is completely blocked
 * until the user downloads and installs the required APK update right inside the app.
 */
@Composable
fun MandatoryUpdateScreen(
    config: AppUpdateConfig,
    isPreview: Boolean = false,
    isGitHubAutoUpdate: Boolean = false,
    releaseKey: String = "",
    onRecheck: (() -> Unit)? = null,
    onInstalledConfirmed: (() -> Unit)? = null,
    onExitPreview: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val effectiveReleaseKey = remember(config, releaseKey) {
        releaseKey.ifBlank { UpdateInstallTracker.buildReleaseKey(config) }
    }

    var downloadState by remember { mutableStateOf<DownloadState>(DownloadState.Idle) }
    var waitingForInstallPermission by remember { mutableStateOf(false) }
    var downloadedApk by remember { mutableStateOf<File?>(null) }
    var installError by remember { mutableStateOf<String?>(null) }

    // Block Android Back button completely in real mandatory mode
    BackHandler(enabled = true) {
        if (isPreview) onExitPreview()
    }

    // Confirm installation on resume (breaks any re-update loop!) or resume pending installer after permission granted
    DisposableEffect(lifecycleOwner, waitingForInstallPermission, downloadedApk, effectiveReleaseKey) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (UpdateInstallTracker.confirmPendingIfUpdated(context)) {
                    onInstalledConfirmed?.invoke()
                    onRecheck?.invoke()
                    return@LifecycleEventObserver
                }
                if (waitingForInstallPermission) {
                    val apk = downloadedApk
                    if (apk != null && InAppDownloadManager.canInstallPackages(context)) {
                        waitingForInstallPermission = false
                        installError = null
                        UpdateInstallTracker.markInstallerLaunched(context, effectiveReleaseKey, config.latestVersionName)
                        InAppDownloadManager.launchApkInstaller(context, apk).onFailure { err ->
                            installError = err.localizedMessage ?: "تعذّر تشغيل المثبت."
                        }
                    }
                } else if (downloadedApk != null && downloadState is DownloadState.Completed) {
                    // User returned from installer without version changing -> give clear actionable hint
                    val apk = downloadedApk!!
                    when (val check = InAppDownloadManager.validateApkForInPlaceUpdate(context, apk)) {
                        is ApkValidationResult.Invalid -> {
                            if (check.reasonAr.contains("مثبّت لديك بالفعل") || check.reasonAr.contains("إصدار أحدث بالفعل")) {
                                UpdateInstallTracker.markReleaseAlreadyInstalled(context, effectiveReleaseKey)
                                onInstalledConfirmed?.invoke()
                                onRecheck?.invoke()
                            } else {
                                installError = check.reasonAr
                            }
                        }
                        is ApkValidationResult.Ready -> {
                            if (installError == null) {
                                installError = "لم يكتمل التثبيت بعد. اضغط «تثبيت التحديث الآن» وأكمل التثبيت، أو تأكد من توفّر مساحة كافية على الهاتف."
                            }
                        }
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val startDownloadAndInstall: () -> Unit = {
        installError = null
        val url = config.apkUrl.trim()
        if (url.isBlank() || !url.startsWith("https://")) {
            downloadState = DownloadState.Failed(
                "التحديث غير جاهز للتنزيل في هذه اللحظة. يُرجى المحاولة مرة أخرى بعد قليل."
            )
        } else {
            scope.launch {
                InAppDownloadManager.downloadUpdateApk(context, url).collect { state ->
                    downloadState = state
                    if (state is DownloadState.Completed) {
                        downloadedApk = state.file
                        when (val validation = InAppDownloadManager.validateApkForInPlaceUpdate(context, state.file)) {
                            is ApkValidationResult.Invalid -> {
                                if (validation.reasonAr.contains("مثبّت لديك بالفعل") || validation.reasonAr.contains("إصدار أحدث بالفعل")) {
                                    UpdateInstallTracker.markReleaseAlreadyInstalled(context, effectiveReleaseKey)
                                    onInstalledConfirmed?.invoke()
                                    onRecheck?.invoke()
                                } else {
                                    installError = validation.reasonAr
                                }
                                waitingForInstallPermission = false
                            }
                            is ApkValidationResult.Ready -> {
                                if (InAppDownloadManager.canInstallPackages(context)) {
                                    waitingForInstallPermission = false
                                    UpdateInstallTracker.markInstallerLaunched(context, effectiveReleaseKey, config.latestVersionName)
                                    InAppDownloadManager.launchApkInstaller(context, state.file).onFailure { err ->
                                        installError = err.localizedMessage ?: "تعذّر فتح مثبت التطبيق."
                                    }
                                } else {
                                    waitingForInstallPermission = true
                                    installError = "اسمح أولاً بخيار «تثبيت التطبيقات غير المعروفة» لنور القرآن ثم عد للتطبيق وسيبدأ التثبيت فوراً."
                                    InAppDownloadManager.openInstallPermissionSettings(context)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Sapphire900, Sapphire800, Color(0xFF0A1D30))
                )
            )
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Mandatory Shield Badge
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFFEF4444).copy(alpha = 0.2f),
                border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = Color(0xFFFCA5A5),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            isPreview -> "معاينة شاشة التحديث"
                            isGitHubAutoUpdate -> "يتوفر تحديث جديد للتطبيق"
                            else -> "تحديث مهم • يُرجى التحديث للمتابعة"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFECACA),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Pulsing Hero Icon
            val pulseTransition = rememberInfiniteTransition(label = "update_pulse")
            val pulseScale by pulseTransition.animateFloat(
                initialValue = 1f,
                targetValue = 1.09f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1100, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "pulse_scale"
            )
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                    }
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Amber500.copy(alpha = 0.35f), Teal500.copy(alpha = 0.16f), Color.Transparent)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = Teal600,
                    shadowElevation = 8.dp,
                    border = BorderStroke(2.dp, Amber500.copy(alpha = 0.7f)),
                    modifier = Modifier.size(76.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = "تحديث النظام",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }

            Text(
                text = config.title.ifBlank { "يتوفر إصدار جديد ومطلوب" },
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = "لضمان أمان بياناتك وتشغيل أحدث مميزات نور القرآن، تم إيقاف هذا الإصدار. قم بالتحديث والتثبيت مباشرة من داخل التطبيق للمتابعة.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )

            // Version comparison pills
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("إصدارك الحالي", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.65f))
                        Text(
                            text = BuildConfig.VERSION_NAME,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFFCA5A5),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = Amber500)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("الإصدار الجديد", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.65f))
                        Text(
                            text = config.latestVersionName,
                            style = MaterialTheme.typography.titleMedium,
                            color = SuccessGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Release Notes Card
            if (config.releaseNotes.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.07f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = Amber500, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ما الجديد في التحديث",
                                style = MaterialTheme.typography.titleSmall,
                                color = Amber500,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = config.releaseNotes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        if (config.fileSizeLabel.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "حجم الحزمة: ${config.fileSizeLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.65f)
                            )
                        }
                    }
                }
            }

            // Download & Install State UI
            when (val state = downloadState) {
                is DownloadState.Downloading -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.1f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("جاري تحميل التحديث داخل التطبيق...", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (state.totalBytes > 0) "${(state.progress * 100).toInt()}%" else "...",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Teal500,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (state.progress >= 0f) {
                                LinearProgressIndicator(
                                    progress = { state.progress },
                                    color = Teal500,
                                    trackColor = Color.White.copy(alpha = 0.2f),
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
                                )
                            } else {
                                LinearProgressIndicator(
                                    color = Teal500,
                                    trackColor = Color.White.copy(alpha = 0.2f),
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
                                )
                            }
                            Text(
                                text = if (state.totalBytes > 0) {
                                    "${InAppDownloadManager.formatBytes(state.downloadedBytes)} / ${InAppDownloadManager.formatBytes(state.totalBytes)}"
                                } else {
                                    "تم تحميل ${InAppDownloadManager.formatBytes(state.downloadedBytes)}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }
                    }
                }

                is DownloadState.Completed -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SuccessGreen.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(32.dp))
                            Text(
                                text = if (waitingForInstallPermission) {
                                    "اكتمل التحميل! اسمح للتطبيق بتثبيت التحديث للمتابعة."
                                } else {
                                    "اكتمل تحميل التحديث بنجاح وجاهز للتثبيت."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.SemiBold
                            )
                            Button(
                                onClick = {
                                    if (InAppDownloadManager.canInstallPackages(context)) {
                                        waitingForInstallPermission = false
                                        UpdateInstallTracker.markInstallerLaunched(context, effectiveReleaseKey, config.latestVersionName)
                                        InAppDownloadManager.launchApkInstaller(context, state.file).onFailure { err ->
                                            installError = err.localizedMessage ?: "تعذّر فتح المثبت."
                                        }
                                    } else {
                                        waitingForInstallPermission = true
                                        InAppDownloadManager.openInstallPermissionSettings(context)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(52.dp)
                            ) {
                                Text(
                                    text = if (waitingForInstallPermission) "منح إذن التثبيت داخل التطبيق" else "تثبيت التحديث الآن",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                is DownloadState.Failed -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFEF4444).copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تعذّر تنزيل التحديث", style = MaterialTheme.typography.labelLarge, color = Color(0xFFFECACA), fontWeight = FontWeight.Bold)
                            }
                            Text(state.message, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                        }
                    }
                    Button(
                        onClick = startDownloadAndInstall,
                        colors = ButtonDefaults.buttonColors(containerColor = Amber500, contentColor = Sapphire900),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("mandatory_update_retry_button")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("إعادة محاولة التحديث الآن", fontWeight = FontWeight.Bold)
                    }
                }

                DownloadState.Idle -> {
                    Button(
                        onClick = startDownloadAndInstall,
                        colors = ButtonDefaults.buttonColors(containerColor = Teal600, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(56.dp).testTag("mandatory_update_button")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تحميل وتثبيت التحديث داخل التطبيق", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }

            installError?.let { err ->
                Text(err, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFCA5A5), textAlign = TextAlign.Center)
            }

            // ONLY visible during Admin preview from Control Panel — never in real mandatory mode
            if (isPreview) {
                OutlinedButton(
                    onClick = onExitPreview,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("إنهاء المعاينة والعودة للوحة الإدارة")
                }
            } else {
                if (onRecheck != null) {
                    TextButton(onClick = onRecheck) {
                        Text(
                            text = "إعادة التحقق من التحديث",
                            style = MaterialTheme.typography.labelMedium,
                            color = Teal500
                        )
                    }
                }
                TextButton(enabled = false, onClick = {}) {
                    Text(
                        text = "تم تأمين التطبيق حتى إتمام التحديث",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.55f)
                    )
                }
            }
        }
    }
}
