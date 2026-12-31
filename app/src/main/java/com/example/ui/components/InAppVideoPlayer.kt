package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import com.example.data.VideoLesson
import com.example.data.VideoSourceType
import com.example.data.VideoUrlHelper
import com.example.prayer.AdhanAudioManager
import com.example.prayer.AdhkarAudioManager
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.CrimsonLive
import com.example.ui.theme.Sapphire700
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun InAppVideoPlayerDialog(
    video: VideoLesson,
    playlist: List<VideoLesson>,
    onSelectVideo: (VideoLesson) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val resolved = remember(video.videoUrl) { VideoUrlHelper.resolve(video.videoUrl) }
    val isLive = video.mediaKind == "live" || resolved.playableUrl.lowercase(Locale.US).contains(".m3u8")
    var playbackSpeed by remember { mutableFloatStateOf(1f) }
    var isMuted by remember { mutableStateOf(false) }
    var autoPlayNext by remember { mutableStateOf(true) }
    var sleepTimerMinutes by remember { mutableIntStateOf(0) } // 0=Off, 15, 30, 60
    var sleepRemainingSec by remember { mutableIntStateOf(0) }
    var reloadKey by remember { mutableIntStateOf(0) }

    val nextVideos = remember(playlist, video.id) { playlist.filter { it.id != video.id } }

    // Ensure no conflicting background audio (Adhan/Adhkar) plays over the video/recitation
    LaunchedEffect(video.id) {
        runCatching { AdhkarAudioManager.stop() }
        runCatching { AdhanAudioManager.stop() }
    }

    // Countdown Sleep Timer
    LaunchedEffect(sleepTimerMinutes) {
        if (sleepTimerMinutes <= 0) {
            sleepRemainingSec = 0
        } else {
            sleepRemainingSec = sleepTimerMinutes * 60
            while (sleepRemainingSec > 0) {
                delay(1000L)
                sleepRemainingSec--
            }
            onDismiss()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(onBack = onDismiss)

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF080F1E))
                .safeDrawingPadding(),
            color = Color(0xFF080F1E)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Cinema Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_video_player_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "إغلاق المشغل",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = video.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = listOf(
                                video.teacherName.ifBlank { "نور القرآن" },
                                video.courseTitle
                            ).filter { it.isNotBlank() }.joinToString(" • "),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Status Badge
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = when {
                            isLive -> CrimsonLive.copy(alpha = 0.92f)
                            resolved.isAudioOnlyStream -> Amber500.copy(alpha = 0.2f)
                            else -> Sapphire700.copy(alpha = 0.65f)
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                isLive -> Color(0xFFFCA5A5).copy(alpha = 0.7f)
                                resolved.isAudioOnlyStream -> Amber500.copy(alpha = 0.65f)
                                else -> Amber500.copy(alpha = 0.35f)
                            }
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            if (isLive) {
                                Icon(Icons.Rounded.LiveTv, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = when {
                                    isLive -> "مباشر الآن"
                                    resolved.isAudioOnlyStream -> "صوت نقي"
                                    resolved.type == VideoSourceType.DIRECT_STREAM -> "فيديو HD"
                                    else -> "مدمج"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isLive) Color.White else Amber500,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "${video.title}\n${video.teacherName}\n${video.videoUrl}\n\n— تطبيق نور القرآن"
                                )
                            }
                            runCatching { context.startActivity(Intent.createChooser(send, "مشاركة المقطع")) }
                        },
                        modifier = Modifier.testTag("share_video_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "مشاركة",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Media Stage (Cinema Video or Luxury Audio Stage)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.runtime.key("${resolved.playableUrl}_$reloadKey") {
                        when {
                            resolved.type == VideoSourceType.DIRECT_STREAM && resolved.isAudioOnlyStream -> {
                                LuxuryAudioStreamPlayer(
                                    key = "${resolved.playableUrl}_$reloadKey",
                                    title = video.title,
                                    subtitle = video.teacherName.ifBlank { "تلاوة قرآنية مباركة" },
                                    url = resolved.playableUrl,
                                    isLive = isLive,
                                    playbackSpeed = playbackSpeed,
                                    isMuted = isMuted,
                                    onToggleMute = { isMuted = !isMuted },
                                    onEnded = {
                                        if (autoPlayNext && nextVideos.isNotEmpty() && !isLive) {
                                            onSelectVideo(nextVideos.first())
                                        }
                                    },
                                    onRetry = { reloadKey++ }
                                )
                            }
                            resolved.type == VideoSourceType.DIRECT_STREAM -> {
                                NativeExoVideoPlayer(
                                    key = "${resolved.playableUrl}_$reloadKey",
                                    url = resolved.playableUrl,
                                    isLive = isLive,
                                    playbackSpeed = playbackSpeed,
                                    isMuted = isMuted,
                                    onEnded = {
                                        if (autoPlayNext && nextVideos.isNotEmpty() && !isLive) {
                                            onSelectVideo(nextVideos.first())
                                        }
                                    },
                                    onRetry = { reloadKey++ }
                                )
                            }
                            else -> {
                                EmbeddedWebVideoPlayer(
                                    key = "${resolved.playableUrl}_$reloadKey",
                                    url = resolved.playableUrl,
                                    onRetry = { reloadKey++ }
                                )
                            }
                        }
                    }
                }

                // Controls, Sleep Timer & Playlist
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Quick Action Ribbon: Mute • Auto-Next • Reload • Sleep Timer
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (resolved.type == VideoSourceType.DIRECT_STREAM) {
                                item {
                                    FilterChip(
                                        selected = isMuted,
                                        onClick = { isMuted = !isMuted },
                                        leadingIcon = {
                                            Icon(
                                                if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = { Text(if (isMuted) "مكتوم" else "الصوت") },
                                        colors = playerChipColors(),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                            if (!isLive && nextVideos.isNotEmpty()) {
                                item {
                                    FilterChip(
                                        selected = autoPlayNext,
                                        onClick = { autoPlayNext = !autoPlayNext },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp))
                                        },
                                        label = { Text("تشغيل التالي تلقائياً") },
                                        colors = playerChipColors(),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                            item {
                                val nextTimer = when (sleepTimerMinutes) {
                                    0 -> 15
                                    15 -> 30
                                    30 -> 60
                                    else -> 0
                                }
                                FilterChip(
                                    selected = sleepTimerMinutes > 0,
                                    onClick = { sleepTimerMinutes = nextTimer },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Bedtime, contentDescription = null, modifier = Modifier.size(16.dp))
                                    },
                                    label = {
                                        Text(
                                            if (sleepRemainingSec > 0) {
                                                "مؤقت النوم: ${formatTimeMs(sleepRemainingSec * 1000L)}"
                                            } else "مؤقت النوم"
                                        )
                                    },
                                    colors = playerChipColors(),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                            item {
                                FilterChip(
                                    selected = false,
                                    onClick = { reloadKey++ },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    },
                                    label = { Text("إعادة تحميل") },
                                    colors = playerChipColors(),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }

                    // Playback Speed Selector
                    if (resolved.type == VideoSourceType.DIRECT_STREAM && !isLive) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Speed,
                                        contentDescription = null,
                                        tint = Amber500,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "سرعة التشغيل",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
                                    items(speeds) { speed ->
                                        val selected = playbackSpeed == speed
                                        FilterChip(
                                            selected = selected,
                                            onClick = { playbackSpeed = speed },
                                            label = { Text("${speed}x") },
                                            colors = playerChipColors(),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (video.description.isNotBlank()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White.copy(alpha = 0.06f),
                                border = BorderStroke(1.dp, Amber500.copy(alpha = 0.16f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "نبذة عن المقطع",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Amber500,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = video.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                }
                            }
                        }
                    }

                    if (nextVideos.isNotEmpty()) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VideoLibrary,
                                    contentDescription = null,
                                    tint = Amber500,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "المقاطع التالية (${nextVideos.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        items(nextVideos, key = { it.id }) { item ->
                            Surface(
                                onClick = { onSelectVideo(item) },
                                shape = RoundedCornerShape(16.dp),
                                color = Sapphire800.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.09f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 80.dp, height = 52.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Sapphire900),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AcademyMediaImage(
                                            imageKey = item.imageKey,
                                            imageUrl = item.thumbnailUrl,
                                            contentDescription = item.title,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = 0.36f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (item.mediaKind == "live") Icons.Rounded.LiveTv else Icons.Rounded.PlayArrow,
                                                contentDescription = "تشغيل",
                                                tint = if (item.mediaKind == "live") Color(0xFFFCA5A5) else Amber500,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = listOf(item.teacherName, item.durationText)
                                                .filter { it.isNotBlank() }
                                                .joinToString(" • "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (item.mediaKind == "live") Color(0xFFFCA5A5) else Color.White.copy(alpha = 0.68f),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun playerChipColors() = FilterChipDefaults.filterChipColors(
    containerColor = Sapphire900,
    labelColor = Color.White.copy(alpha = 0.88f),
    iconColor = Amber500.copy(alpha = 0.85f),
    selectedContainerColor = Amber500,
    selectedLabelColor = Sapphire900,
    selectedLeadingIconColor = Sapphire900
)

@OptIn(UnstableApi::class)
@Composable
private fun LuxuryAudioStreamPlayer(
    key: String,
    title: String,
    subtitle: String,
    url: String,
    isLive: Boolean,
    playbackSpeed: Float,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onEnded: () -> Unit,
    onRetry: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isPlaying by remember(key) { mutableStateOf(false) }
    var isBuffering by remember(key) { mutableStateOf(true) }
    var errorText by remember(key) { mutableStateOf<String?>(null) }
    var posMs by remember(key) { mutableLongStateOf(0L) }
    var durMs by remember(key) { mutableLongStateOf(0L) }

    val exoPlayer = remember(key) {
        val attrs = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .build()
        val dataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("Mozilla/5.0 (Linux; Android) NoorAlQuran")
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(25_000)
            .setAllowCrossProtocolRedirects(true)
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .build()
            .apply {
                setAudioAttributes(attrs, true)
                setMediaItem(MediaItem.fromUri(url))
                playWhenReady = true
                prepare()
            }
    }

    DisposableEffect(exoPlayer, playbackSpeed, isMuted) {
        exoPlayer.playbackParameters = PlaybackParameters(playbackSpeed)
        exoPlayer.volume = if (isMuted) 0f else 1f
        onDispose {}
    }

    DisposableEffect(exoPlayer, lifecycleOwner) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    errorText = null
                    val d = exoPlayer.duration
                    durMs = if (d == C.TIME_UNSET || d < 0L) 0L else d
                }
                if (playbackState == Player.STATE_ENDED) {
                    onEnded()
                }
            }
            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                isPlaying = false
                errorText = "تعذّر تشغيل الصوت حالياً. تحقق من الإنترنت واضغط إعادة المحاولة."
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                exoPlayer.pause()
            }
        }
        exoPlayer.addListener(listener)
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(exoPlayer, isPlaying, isLive) {
        while (isPlaying && !isLive) {
            posMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            val d = exoPlayer.duration
            if (d != C.TIME_UNSET && d > 0L) durMs = d
            delay(400L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Sapphire900, Sapphire800, Color(0xFF080F1E))))
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        IslamicGeometricOverlay(color = Amber500, alpha = 0.06f, modifier = Modifier.matchParentSize())

        if (errorText != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = Amber500, modifier = Modifier.size(34.dp))
                Text(errorText.orEmpty(), style = MaterialTheme.typography.bodySmall, color = Color.White)
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = Amber500, contentColor = Sapphire900)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("إعادة المحاولة", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header visual + waves
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Amber500.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Amber500.copy(alpha = 0.5f)),
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isPlaying) {
                                AnimatedAudioBars(color = Amber500, barWidth = 3.5.dp, maxHeight = 24.dp)
                            } else {
                                Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Amber500, modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Amber500, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = onToggleMute) {
                        Icon(
                            if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "كتم أو تشغيل الصوت",
                            tint = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                // Seek bar (hidden for live radios)
                if (!isLive && durMs > 0L) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Slider(
                            value = posMs.toFloat().coerceIn(0f, durMs.toFloat()),
                            onValueChange = {
                                posMs = it.toLong()
                                exoPlayer.seekTo(posMs)
                            },
                            valueRange = 0f..durMs.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = Amber500,
                                activeTrackColor = Amber500,
                                inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(formatTimeMs(posMs), fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                            Text(formatTimeMs(durMs), fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                        }
                    }
                }

                // Transport buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isLive) {
                        IconButton(
                            onClick = {
                                val next = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                                exoPlayer.seekTo(next)
                                posMs = next
                            }
                        ) {
                            Icon(Icons.Rounded.Replay10, contentDescription = "رجوع 10 ثوانٍ", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }

                    Surface(
                        onClick = {
                            if (exoPlayer.playbackState == Player.STATE_ENDED) {
                                exoPlayer.seekTo(0L)
                                exoPlayer.play()
                            } else if (exoPlayer.isPlaying) {
                                exoPlayer.pause()
                            } else {
                                exoPlayer.play()
                            }
                        },
                        shape = CircleShape,
                        color = Amber500,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isBuffering) {
                                CircularProgressIndicator(color = Sapphire900, strokeWidth = 2.5.dp, modifier = Modifier.size(24.dp))
                            } else {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) "إيقاف مؤقت" else "تشغيل",
                                    tint = Sapphire900,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }

                    if (!isLive) {
                        IconButton(
                            onClick = {
                                val cap = if (durMs > 0L) durMs else Long.MAX_VALUE
                                val next = (exoPlayer.currentPosition + 10_000L).coerceAtMost(cap)
                                exoPlayer.seekTo(next)
                                posMs = next
                            }
                        ) {
                            Icon(Icons.Rounded.Forward10, contentDescription = "تقديم 10 ثوانٍ", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun NativeExoVideoPlayer(
    key: String,
    url: String,
    isLive: Boolean,
    playbackSpeed: Float,
    isMuted: Boolean,
    onEnded: () -> Unit,
    onRetry: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isBuffering by remember(key) { mutableStateOf(true) }
    var errorText by remember(key) { mutableStateOf<String?>(null) }

    val exoPlayer = remember(key) {
        val attrs = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()
        val dataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("Mozilla/5.0 (Linux; Android) NoorAlQuran")
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(25_000)
            .setAllowCrossProtocolRedirects(true)
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .build()
            .apply {
                setAudioAttributes(attrs, true)
                val isHls = url.lowercase(Locale.US).contains(".m3u8")
                val mediaItem = MediaItem.Builder()
                    .setUri(url)
                    .apply {
                        if (isHls) setMimeType(MimeTypes.APPLICATION_M3U8)
                    }
                    .build()
                setMediaItem(mediaItem)
                playWhenReady = true
                prepare()
            }
    }

    DisposableEffect(exoPlayer, playbackSpeed, isMuted) {
        exoPlayer.playbackParameters = PlaybackParameters(playbackSpeed)
        exoPlayer.volume = if (isMuted) 0f else 1f
        onDispose {}
    }

    DisposableEffect(exoPlayer, lifecycleOwner) {
        val playerListener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) errorText = null
                if (playbackState == Player.STATE_ENDED) onEnded()
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                errorText = if (isLive) {
                    "انقطع البث المباشر مؤقتاً. تحقق من الاتصال بالإنترنت واضغط إعادة المحاولة."
                } else {
                    "تعذّر تشغيل هذا المقطع حالياً. تحقق من اتصال الإنترنت واضغط إعادة المحاولة."
                }
            }
        }
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                exoPlayer.pause()
            }
        }
        exoPlayer.addListener(playerListener)
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            exoPlayer.removeListener(playerListener)
            exoPlayer.release()
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = true
                    keepScreenOn = true
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            update = { view ->
                view.player = exoPlayer
                view.keepScreenOn = true
            },
            modifier = Modifier.fillMaxSize()
        )

        if (isBuffering && errorText == null) {
            CircularProgressIndicator(color = Amber500)
        }

        errorText?.let { msg ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.86f))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = Amber500, modifier = Modifier.size(36.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text(msg, style = MaterialTheme.typography.bodySmall, color = Color.White)
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = Amber500, contentColor = Sapphire900)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("إعادة المحاولة", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun EmbeddedWebVideoPlayer(
    key: String,
    url: String,
    onRetry: () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var loading by remember(key) { mutableStateOf(true) }
    var hasError by remember(key) { mutableStateOf(false) }
    var webViewRef by remember(key) { mutableStateOf<WebView?>(null) }

    DisposableEffect(lifecycleOwner, webViewRef) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> webViewRef?.onPause()
                Lifecycle.Event.ON_RESUME -> webViewRef?.onResume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    setBackgroundColor(android.graphics.Color.BLACK)
                    keepScreenOn = true
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        mediaPlaybackRequiresUserGesture = false
                        loadWithOverviewMode = true
                        useWideViewPort = true
                        cacheMode = WebSettings.LOAD_DEFAULT
                        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                    }
                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, pageUrl: String?) {
                            loading = false
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?
                        ) {
                            if (request?.isForMainFrame == true) {
                                loading = false
                                hasError = true
                            }
                        }
                    }
                    if (url.contains("youtube-nocookie.com/embed/") || url.contains("youtube.com/embed/")) {
                        loadUrl(url, mapOf("Referer" to "https://www.youtube.com/"))
                    } else {
                        loadUrl(url)
                    }
                    webViewRef = this
                }
            },
            onRelease = { webView ->
                webView.onPause()
                webView.stopLoading()
                webView.destroy()
            },
            modifier = Modifier.fillMaxSize()
        )

        if (loading && !hasError) {
            CircularProgressIndicator(color = Amber500)
        }

        if (hasError) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.88f))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = Amber500, modifier = Modifier.size(36.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("تعذّر تحميل صفحة الفيديو داخل التطبيق.", style = MaterialTheme.typography.bodySmall, color = Color.White)
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = Amber500, contentColor = Sapphire900)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("إعادة المحاولة", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun formatTimeMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
