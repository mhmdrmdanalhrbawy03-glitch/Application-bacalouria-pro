package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Amber500

/**
 * Smoothly animated crescent moon icon with a breathing golden halo.
 */
@Composable
fun AnimatedCrescentGlow(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    tint: Color = Amber500
) {
    val infinite = rememberInfiniteTransition(label = "crescent_glow")
    val sway by infinite.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crescent_sway"
    )
    val glowScale by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crescent_scale"
    )
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.16f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crescent_alpha"
    )

    Box(modifier = modifier.size(size * 1.45f), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size * 1.35f)
                .graphicsLayer {
                    scaleX = glowScale
                    scaleY = glowScale
                    alpha = glowAlpha
                }
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(tint, Color.Transparent)))
        )
        Icon(
            imageVector = Icons.Rounded.NightsStay,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .size(size)
                .graphicsLayer { rotationZ = sway }
        )
    }
}

/**
 * Pulsing notification bell icon for live Adhan & prayer countdown indicators.
 */
@Composable
fun AnimatedAdhanBell(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = Amber500,
    active: Boolean = true
) {
    if (!active) {
        Icon(
            imageVector = Icons.Rounded.NotificationsActive,
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(size)
        )
        return
    }
    val infinite = rememberInfiniteTransition(label = "adhan_bell")
    val swing by infinite.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bell_swing"
    )
    val scale by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bell_scale"
    )

    Icon(
        imageVector = Icons.Rounded.NotificationsActive,
        contentDescription = null,
        tint = tint,
        modifier = modifier
            .size(size)
            .graphicsLayer {
                rotationZ = swing
                scaleX = scale
                scaleY = scale
            }
    )
}

/**
 * Gently rotating golden sparkle icon for AI Assistant & blessed nights highlights.
 */
@Composable
fun AnimatedSparkleIcon(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = Amber500
) {
    val infinite = rememberInfiniteTransition(label = "sparkle_anim")
    val rot by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkle_rot"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparkle_pulse"
    )

    Icon(
        imageVector = Icons.Rounded.AutoAwesome,
        contentDescription = null,
        tint = tint,
        modifier = modifier
            .size(size)
            .graphicsLayer {
                rotationZ = rot
                scaleX = pulse
                scaleY = pulse
            }
    )
}

/**
 * Animated radial pulse aura around any hero icon (Adhan, Account, Sacred Months, Update).
 */
@Composable
fun AnimatedAuraIconBadge(
    icon: ImageVector,
    contentDescription: String?,
    iconTint: Color,
    containerColor: Color,
    auraColor: Color = iconTint,
    size: Dp = 64.dp,
    iconSize: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "aura_badge")
    val haloScale by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_scale"
    )
    val haloAlpha by infinite.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_alpha"
    )

    Box(modifier = modifier.size(size * 1.25f), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size * 1.18f)
                .graphicsLayer {
                    scaleX = haloScale
                    scaleY = haloScale
                    alpha = haloAlpha
                }
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(auraColor, Color.Transparent)))
        )
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(containerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/**
 * Animated floating icon for Home Hub tiles (gives gentle life without distracting clutter).
 */
@Composable
fun AnimatedNavIcon(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.16f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "nav_icon_scale"
    )
    Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    )
}

/**
 * Compact 4-bar live audio equalizer animation for live Adhan & Quran radio.
 */
@Composable
fun AnimatedAudioBars(
    color: Color = Amber500,
    barWidth: Dp = 3.5.dp,
    maxHeight: Dp = 20.dp,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "audio_bars")
    val h1 by infinite.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b1"
    )
    val h2 by infinite.animateFloat(
        initialValue = 0.85f, targetValue = 0.22f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b2"
    )
    val h3 by infinite.animateFloat(
        initialValue = 0.35f, targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(360, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b3"
    )
    val h4 by infinite.animateFloat(
        initialValue = 0.7f, targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(480, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b4"
    )

    Row(
        modifier = modifier.height(maxHeight),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        listOf(h1, h2, h3, h4).forEach { fraction ->
            Box(
                modifier = Modifier
                    .width(barWidth)
                    .height(maxHeight * fraction)
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}

/**
 * Decorative drifting golden stars for twilight hero banners and sacred nights cards.
 */
@Composable
fun FloatingGoldenStars(
    modifier: Modifier = Modifier,
    color: Color = Amber500
) {
    val infinite = rememberInfiniteTransition(label = "stars")
    val twinkle by infinite.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_twinkle"
    )

    Canvas(modifier = modifier) {
        val pts = listOf(
            Offset(size.width * 0.12f, size.height * 0.18f) to 2.6f,
            Offset(size.width * 0.28f, size.height * 0.08f) to 1.8f,
            Offset(size.width * 0.45f, size.height * 0.22f) to 2.2f,
            Offset(size.width * 0.68f, size.height * 0.14f) to 3.0f,
            Offset(size.width * 0.84f, size.height * 0.25f) to 2.0f,
            Offset(size.width * 0.92f, size.height * 0.10f) to 2.5f
        )
        pts.forEachIndexed { idx, (pos, radius) ->
            val factor = if (idx % 2 == 0) twinkle else (1.25f - twinkle).coerceIn(0.25f, 0.9f)
            drawCircle(
                color = color.copy(alpha = factor * 0.65f),
                radius = radius.dp.toPx(),
                center = pos
            )
        }
    }
}
