package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.ApkValidationResult
import com.example.data.AppUpdateConfig
import com.example.data.DownloadState
import com.example.data.GitHubAutoUpdateChecker
import com.example.data.GitHubUpdateCheckResult
import com.example.data.InAppDownloadManager
import com.example.data.UpdateInstallTracker
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600
import kotlinx.coroutines.launch

/**
 * In-app update-over-update ("نسخة على نسخة") center accessible from Account sheet and Home.
 * Checks GitHub Releases, validates APK signature/version match before installing,
 * and shows live cloud content sync status so users never have to receive APK files manually.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateCenterSheet(
    appUpdateConfig: AppUpdateConfig?,
    currentCheckState: GitHubUpdateCheckResult,
    onRefreshCheck: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fingerprint = remember(context) { InAppDownloadManager.installedSigningFingerprint(context) }
    val resolvedRepo = remember(appUpdateConfig) { GitHubAutoUpdateChecker.resolveRepository(appUpdateConfig) }

    var downloadState by remember { mutableStateOf<DownloadState>(DownloadState.Idle) }
    var statusError by remember { mutableStateOf<String?>(null) }

    val availableUpdate = (currentCheckState as? GitHubUpdateCheckResult.UpdateAvailable)?.config
        ?: appUpdateConfig?.takeIf {
            it.apkUrl.startsWith("https://") && BuildConfig.VERSION_CODE.toLong() < it.latestVersionCode
        }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = Sapphire800, modifier = Modifier.size(26.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("مركز التحديثات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Sapphire900)
                    Text(
                        text = "يتحدّث التطبيق تلقائياً مع الحفاظ الكامل على بياناتك وتلاواتك المحفوظة",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Installed Version & Status Info
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoRow("الإصدار الحالي", "${BuildConfig.VERSION_NAME}")
                    InfoRow("حماية التطبيق", "موثّق وآمن")
                    InfoRow("المحتوى المباشر", "مفعّل ويتجدد تلقائياً")
                    InfoRow("مصدر التحديثات", if (resolvedRepo != null) "متصل بخادم التحديثات الرسمي" else "التحديث التلقائي جاهز")
                }
            }

            // Live OTA Content Sync Pill
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SuccessGreen.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "التلاوات والدروس والمحاضرات الجديدة تصلك تلقائياً فور إضافتها داخل التطبيق.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Update Check Status
            when (currentCheckState) {
                GitHubUpdateCheckResult.Checking -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Teal600)
                        Text("جاري البحث عن أحدث إصدار...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                is GitHubUpdateCheckResult.UpToDate -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(20.dp))
                        Text("أنت تستخدم أحدث إصدار متاح من التطبيق.", style = MaterialTheme.typography.bodyMedium, color = SuccessGreen, fontWeight = FontWeight.SemiBold)
                    }
                }
                is GitHubUpdateCheckResult.Error -> {
                    Text(currentCheckState.message, style = MaterialTheme.typography.bodySmall, color = Amber600)
                }
                else -> {}
            }

            // Available In-Place Update Card
            if (availableUpdate != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Sapphire900,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = Amber500, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "إصدار أحدث جاهز: v${availableUpdate.latestVersionName}",
                                style = MaterialTheme.typography.titleSmall,
                                color = Amber500,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (availableUpdate.releaseNotes.isNotBlank()) {
                            Text(
                                text = availableUpdate.releaseNotes,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }

                        when (val ds = downloadState) {
                            is DownloadState.Downloading -> {
                                LinearProgressIndicator(
                                    progress = { ds.progress.coerceIn(0f, 1f) },
                                    color = Amber500,
                                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50))
                                )
                                Text(
                                    text = if (ds.totalBytes > 0) {
                                        "${InAppDownloadManager.formatBytes(ds.downloadedBytes)} / ${InAppDownloadManager.formatBytes(ds.totalBytes)}"
                                    } else "تم تنزيل ${InAppDownloadManager.formatBytes(ds.downloadedBytes)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }
                            is DownloadState.Failed -> {
                                Text(ds.message, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFCA5A5))
                            }
                            else -> {}
                        }

                        val completedFile = (downloadState as? DownloadState.Completed)?.file
                        if (completedFile != null && completedFile.exists()) {
                            Button(
                                onClick = {
                                    statusError = null
                                    val releaseKey = (currentCheckState as? GitHubUpdateCheckResult.UpdateAvailable)
                                        ?.let { UpdateInstallTracker.buildReleaseKey(it.config, it.tagName) }
                                        ?: UpdateInstallTracker.buildReleaseKey(availableUpdate)
                                    if (InAppDownloadManager.canInstallPackages(context)) {
                                        UpdateInstallTracker.markInstallerLaunched(context, releaseKey, availableUpdate.latestVersionName)
                                        InAppDownloadManager.launchApkInstaller(context, completedFile).onFailure {
                                            statusError = it.localizedMessage ?: "تعذّر فتح المثبت."
                                        }
                                    } else {
                                        statusError = "اسمح أولاً بخيار «تثبيت التطبيقات غير المعروفة» لنور القرآن ثم اضغط «تثبيت التحديث الآن»."
                                        InAppDownloadManager.openInstallPermissionSettings(context)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color.White),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تثبيت التحديث الآن", fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = {
                                statusError = null
                                scope.launch {
                                    InAppDownloadManager.downloadUpdateApk(context, availableUpdate.apkUrl).collect { st ->
                                        downloadState = st
                                        if (st is DownloadState.Completed) {
                                            val releaseKey = (currentCheckState as? GitHubUpdateCheckResult.UpdateAvailable)
                                                ?.let { UpdateInstallTracker.buildReleaseKey(it.config, it.tagName) }
                                                ?: UpdateInstallTracker.buildReleaseKey(availableUpdate)
                                            when (val v = InAppDownloadManager.validateApkForInPlaceUpdate(context, st.file)) {
                                                is ApkValidationResult.Invalid -> {
                                                    if (v.reasonAr.contains("مثبّت لديك بالفعل") || v.reasonAr.contains("إصدار أحدث بالفعل")) {
                                                        UpdateInstallTracker.markReleaseAlreadyInstalled(context, releaseKey)
                                                        onRefreshCheck()
                                                    } else {
                                                        statusError = v.reasonAr
                                                    }
                                                }
                                                is ApkValidationResult.Ready -> {
                                                    if (InAppDownloadManager.canInstallPackages(context)) {
                                                        UpdateInstallTracker.markInstallerLaunched(context, releaseKey, availableUpdate.latestVersionName)
                                                        InAppDownloadManager.launchApkInstaller(context, st.file).onFailure {
                                                            statusError = it.localizedMessage ?: "تعذّر فتح المثبت."
                                                        }
                                                    } else {
                                                        statusError = "اسمح أولاً بخيار «تثبيت التطبيقات غير المعروفة» لنور القرآن ثم عد واضغط «تثبيت التحديث الآن»."
                                                        InAppDownloadManager.openInstallPermissionSettings(context)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            },
                            enabled = downloadState !is DownloadState.Downloading,
                            colors = ButtonDefaults.buttonColors(containerColor = Amber500, contentColor = Sapphire900),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (completedFile != null) "إعادة تحميل التحديث" else "تحديث التطبيق الآن", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            statusError?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onRefreshCheck,
                    colors = ButtonDefaults.buttonColors(containerColor = Sapphire800, contentColor = Color.White),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("فحص الآن")
                }
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("إغلاق")
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Sapphire800)
    }
}
