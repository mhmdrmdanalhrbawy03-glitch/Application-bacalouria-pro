package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.R
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.example.data.AppRoles
import com.example.data.BackupSyncPhase
import com.example.data.DailyIbadahTrackerPrefs
import com.example.data.IslamicFavoritesPrefs
import com.example.data.SettingsBackupManager
import com.example.prayer.AdhanAlarmScheduler
import com.example.prayer.PrayerPrefs
import kotlinx.coroutines.launch
import com.example.ui.components.AnimatedAuraIconBadge
import com.example.ui.components.AnimatedCrescentGlow
import com.example.ui.components.FloatingGoldenStars
import com.example.ui.components.KhatmTrackerPrefs
import com.example.ui.components.PoweredByWhatsAppFooter
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.Sapphire700
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600

@Composable
fun AccountScreen(
    displayName: String,
    email: String,
    role: String,
    enrolledCount: Int,
    examsCount: Int,
    updateStatusLabel: String,
    onBack: () -> Unit,
    onOpenQuran: () -> Unit,
    onOpenSacredMonths: () -> Unit,
    onOpenPrayerSettings: () -> Unit,
    onOpenLibraryFavorites: () -> Unit,
    onOpenUpdateCenter: () -> Unit,
    onOpenForum: () -> Unit,
    onOpenControlPanel: (() -> Unit)?,
    onSignOut: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val khatmState = remember(context) { KhatmTrackerPrefs.load(context) }
    val ibadahState = remember(context) { DailyIbadahTrackerPrefs.load(context) }
    val favNamesCount = remember(context) { IslamicFavoritesPrefs.loadFavNames(context).size }
    val favHadithsCount = remember(context) { IslamicFavoritesPrefs.loadFavHadith(context).size }
    val prayerSettings = remember(context) { PrayerPrefs.load(context) }
    val fullScreenReady = remember(context) { AdhanAlarmScheduler.canUseFullScreenIntent(context) }
    val exactAlarmReady = remember(context) { AdhanAlarmScheduler.canScheduleExactAlarms(context) }

    val isStaff = role == AppRoles.ROLE_OWNER || role == AppRoles.ROLE_ADMIN
    val roleLabel = when (role) {
        AppRoles.ROLE_OWNER -> "مالك المنصة"
        AppRoles.ROLE_ADMIN -> "مشرف معتمد"
        else -> "عضو في نور القرآن"
    }
    val initial = displayName.trim().firstOrNull()?.uppercase()
        ?: email.trim().firstOrNull()?.uppercase()
        ?: "م"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Luxury Twilight Profile Hero
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            ) {
                val previewBg = if (LocalInspectionMode.current) painterResource(R.drawable.img_islamic_hero) else null
                AsyncImage(
                    model = R.drawable.img_islamic_hero,
                    contentDescription = null,
                    placeholder = previewBg,
                    error = previewBg,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Sapphire900.copy(alpha = 0.84f),
                                    Sapphire900.copy(alpha = 0.94f)
                                )
                            )
                        )
                )
                FloatingGoldenStars(modifier = Modifier.matchParentSize())

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 820.dp)
                        .align(Alignment.Center)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(48.dp).testTag("account_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "رجوع",
                                tint = Color.White
                            )
                        }
                        Text(
                            text = "حسابي",
                            fontFamily = AmiriFontFamily,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Amber500
                        )
                        AnimatedCrescentGlow(size = 24.dp, tint = Amber500)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(contentAlignment = Alignment.Center) {
                        AnimatedAuraIconBadge(
                            icon = Icons.Rounded.Person,
                            contentDescription = "صورة الحساب",
                            iconTint = Color.Transparent,
                            containerColor = Sapphire800,
                            auraColor = Amber500,
                            size = 82.dp,
                            iconSize = 1.dp
                        )
                        Surface(
                            shape = CircleShape,
                            color = Amber500.copy(alpha = 0.22f),
                            border = BorderStroke(2.dp, Amber500),
                            modifier = Modifier.size(76.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = initial,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Amber500
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = displayName.ifBlank { "مستخدم نور القرآن" },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    if (email.isNotBlank()) {
                        Text(
                            text = email,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Amber500.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Amber500.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = Amber500,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = roleLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Amber500
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }

        // Spiritual Stats Grid
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 820.dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "إنجازاتي الإيمانية",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    AccountStatCard(
                        title = "سلسلة العبادة",
                        value = "${ibadahState.streakDays} يوم",
                        subtitle = "اليوم ${ibadahState.completedCount}/${ibadahState.totalCount}",
                        icon = Icons.Rounded.LocalFireDepartment,
                        accent = Amber600,
                        modifier = Modifier.weight(1f)
                    )
                    AccountStatCard(
                        title = "الختمة المباركة",
                        value = "${(khatmState.progressFraction * 100).toInt()}%",
                        subtitle = "صفحة ${khatmState.currentPage} • جزء ${khatmState.currentJuz}",
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        accent = SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    AccountStatCard(
                        title = "المحفوظات",
                        value = "${favNamesCount + favHadithsCount}",
                        subtitle = "$favNamesCount أسماء • $favHadithsCount أحاديث",
                        icon = Icons.Rounded.Favorite,
                        accent = Color(0xFF9D3D4E),
                        modifier = Modifier.weight(1f)
                    )
                    AccountStatCard(
                        title = "الدورات والاختبارات",
                        value = "$enrolledCount / $examsCount",
                        subtitle = "مسجّل / اختبار",
                        icon = Icons.Rounded.School,
                        accent = Teal600,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Khatm quick bar
                Surface(
                    onClick = onOpenQuran,
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("متابعة القراءة من صفحة ${khatmState.currentPage}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("افتح المصحف", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Amber600)
                        }
                        LinearProgressIndicator(
                            progress = { khatmState.progressFraction },
                            color = SuccessGreen,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50))
                        )
                    }
                }
            }
        }

        // Quick Settings & Shortcuts
        item {
            Spacer(modifier = Modifier.height(18.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 820.dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "إعدادات الحساب والخدمات",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                AccountActionRow(
                    title = "إعدادات الأذان وشاشة القفل",
                    subtitle = "${prayerSettings.locationLabelAr} • ${if (fullScreenReady && exactAlarmReady) "الشاشة الكاملة جاهزة" else "تحتاج تفعيل إذن الشاشة الكاملة"}",
                    icon = Icons.Rounded.NotificationsActive,
                    accent = if (fullScreenReady && exactAlarmReady) SuccessGreen else Amber600,
                    onClick = onOpenPrayerSettings
                )
                AccountActionRow(
                    title = "فضائل رجب وشعبان ورمضان والمواسم",
                    subtitle = "الأعمال المستحبة والأدعية وخطة الطاعات",
                    icon = Icons.Rounded.CalendarMonth,
                    accent = Amber600,
                    onClick = onOpenSacredMonths
                )
                AccountActionRow(
                    title = "المفضلة في المكتبة الإسلامية",
                    subtitle = "أسماء الله الحسنى والأحاديث المحفوظة ($favNamesCount / $favHadithsCount)",
                    icon = Icons.Rounded.Favorite,
                    accent = Color(0xFF9D3D4E),
                    onClick = onOpenLibraryFavorites
                )
                AccountActionRow(
                    title = "منتدى اسأل الشيخ والفتاوى",
                    subtitle = "اطرح سؤالك الشرعي ليجيب عليه المشايخ والعلماء",
                    icon = Icons.Rounded.Forum,
                    accent = Sapphire800,
                    onClick = onOpenForum
                )
                AccountActionRow(
                    title = "مركز التحديثات والإصدار",
                    subtitle = updateStatusLabel.ifBlank { "الإصدار الحالي ${BuildConfig.VERSION_NAME}" },
                    icon = Icons.Rounded.SystemUpdate,
                    accent = Teal600,
                    onClick = onOpenUpdateCenter
                )
                if (isStaff && onOpenControlPanel != null) {
                    AccountActionRow(
                        title = "لوحة إدارة المنصة والمحتوى",
                        subtitle = "إدارة الدورات، الفيديوهات، الأكواد، والتحديثات",
                        icon = Icons.Rounded.AdminPanelSettings,
                        accent = Sapphire700,
                        onClick = onOpenControlPanel
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                val backupStatus by SettingsBackupManager.status.collectAsState()
                val backupScope = rememberCoroutineScope()
                val isSyncing = backupStatus.phase == BackupSyncPhase.SYNCING

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Sapphire900.copy(alpha = 0.06f),
                    border = BorderStroke(1.dp, Amber600.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Sapphire900),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSyncing) {
                                    CircularProgressIndicator(
                                        color = Amber500,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = when (backupStatus.phase) {
                                            BackupSyncPhase.SYNCED, BackupSyncPhase.RESTORED -> Icons.Rounded.CloudDone
                                            else -> Icons.Rounded.CloudSync
                                        },
                                        contentDescription = "حالة حفظ الإعدادات",
                                        tint = Amber500,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "حفظ الإعدادات تلقائياً مع التحديثات",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${backupStatus.messageAr}\n${backupStatus.formattedLastSync}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    backupScope.launch {
                                        SettingsBackupManager.backupNow(context)
                                    }
                                },
                                enabled = !isSyncing,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Sapphire900,
                                    contentColor = Amber500
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("account_backup_now_btn")
                            ) {
                                Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("حفظ الآن", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    backupScope.launch {
                                        SettingsBackupManager.restoreNow(context)
                                    }
                                },
                                enabled = !isSyncing,
                                border = BorderStroke(1.dp, Teal600.copy(alpha = 0.65f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Teal600),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("account_restore_now_btn")
                            ) {
                                Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("استعادة", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedButton(
                    onClick = onSignOut,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("account_sign_out_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تسجيل الخروج", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "نور القرآن • الإصدار ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                PoweredByWhatsAppFooter()
            }
        }
    }
}

@Composable
private fun AccountStatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AccountActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
