package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.SensorsOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prayer.PrayerPrefs
import com.example.ui.components.IslamicGeometricOverlay
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

private const val KAABA_LAT = 21.422487
private const val KAABA_LNG = 39.826206

@Composable
fun QiblaCompassScreen(
    onBack: () -> Unit,
    onOpenCityPicker: () -> Unit = {}
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val settings = remember(context) { PrayerPrefs.load(context) }

    val qiblaBearingDeg = remember(settings.effectiveLat, settings.effectiveLng) {
        calculateQiblaBearing(settings.effectiveLat, settings.effectiveLng)
    }
    val distanceKm = remember(settings.effectiveLat, settings.effectiveLng) {
        calculateDistanceKm(settings.effectiveLat, settings.effectiveLng, KAABA_LAT, KAABA_LNG)
    }

    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }
    var sensorActive by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (sensorManager == null || (rotationSensor == null && (accelSensor == null || magSensor == null))) {
            hasSensor = false
            return@DisposableEffect onDispose {}
        }

        val rotMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMag = false

        fun updateFromRotationMatrix() {
            val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
            val (axisX, axisY) = when (rotation) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
            SensorManager.remapCoordinateSystem(rotMatrix, axisX, axisY, remappedMatrix)
            SensorManager.getOrientation(remappedMatrix, orientation)
            val rawDeg = Math.toDegrees(orientation[0].toDouble()).toFloat()
            val normalized = (rawDeg + 360f) % 360f
            azimuthDeg = normalized
            sensorActive = true
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                        updateFromRotationMatrix()
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                        if (hasMag && SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)) {
                            updateFromRotationMatrix()
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMag = true
                        if (hasGravity && SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)) {
                            updateFromRotationMatrix()
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            accelSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            magSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val diffRaw = ((qiblaBearingDeg - azimuthDeg + 540f) % 360f) - 180f
    val isAligned = sensorActive && abs(diffRaw) <= 6f
    val animatedDialAngle by animateFloatAsState(
        targetValue = -azimuthDeg,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "qibla_dial"
    )
    val animatedQiblaAngle by animateFloatAsState(
        targetValue = qiblaBearingDeg - azimuthDeg,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "qibla_needle"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Ornate Emerald Header
        Surface(color = Sapphire900, shadowElevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(Sapphire900, Sapphire800)))
            ) {
                IslamicGeometricOverlay(color = Amber500, alpha = 0.08f, modifier = Modifier.matchParentSize())
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("qibla_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "بوصلة القبلة",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "اتجاه الكعبة المشرفة من ${settings.locationLabelAr}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                    Surface(
                        onClick = onOpenCityPicker,
                        shape = RoundedCornerShape(12.dp),
                        color = Amber500.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, Amber500.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = "تغيير المدينة", tint = Amber500, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("الموقع", style = MaterialTheme.typography.labelSmall, color = Amber500, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Alignment Status Pill
            Surface(
                shape = RoundedCornerShape(50),
                color = when {
                    !hasSensor -> MaterialTheme.colorScheme.surfaceVariant
                    isAligned -> SuccessGreen.copy(alpha = 0.16f)
                    else -> MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    1.dp,
                    if (isAligned) SuccessGreen else MaterialTheme.colorScheme.outline
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = when {
                            !hasSensor -> Icons.Rounded.SensorsOff
                            isAligned -> Icons.Rounded.Mosque
                            else -> Icons.Rounded.Explore
                        },
                        contentDescription = null,
                        tint = if (isAligned) SuccessGreen else Amber600,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = when {
                            !hasSensor -> "المستشعر المغناطيسي غير متوفر — استخدم الزاوية بالأسفل"
                            isAligned -> "أنت الآن باتجاه القبلة المشرفة تماماً"
                            sensorActive -> "أدر الهاتف حتى يشير السهم الذهبي للأعلى"
                            else -> "جاري قراءة مستشعر البوصلة الحقيقي..."
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isAligned) SuccessGreen else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Main Ornate Compass Canvas
            Box(
                modifier = Modifier.size(286.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val outerRadius = size.minDimension / 2f - 10f

                    // Outer deep emerald ring
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Sapphire800, Sapphire900),
                            center = Offset(cx, cy),
                            radius = outerRadius
                        ),
                        radius = outerRadius,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = if (isAligned) SuccessGreen else Amber500.copy(alpha = 0.72f),
                        radius = outerRadius - 3f,
                        center = Offset(cx, cy),
                        style = Stroke(width = if (isAligned) 8f else 5f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.14f),
                        radius = outerRadius - 26f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2f)
                    )

                    // Compass ticks rotating with device azimuth
                    rotate(degrees = animatedDialAngle, pivot = Offset(cx, cy)) {
                        for (i in 0 until 72) {
                            val angle = Math.toRadians((i * 5) - 90.0)
                            val isMajor = i % 18 == 0
                            val isMid = i % 9 == 0
                            val len = when {
                                isMajor -> 22f
                                isMid -> 14f
                                else -> 8f
                            }
                            val startR = outerRadius - 26f
                            val endR = startR - len
                            val sx = cx + (startR * cos(angle)).toFloat()
                            val sy = cy + (startR * sin(angle)).toFloat()
                            val ex = cx + (endR * cos(angle)).toFloat()
                            val ey = cy + (endR * sin(angle)).toFloat()
                            drawLine(
                                color = if (i == 0) Color(0xFFF87171) else Color.White.copy(alpha = if (isMajor) 0.8f else 0.35f),
                                start = Offset(sx, sy),
                                end = Offset(ex, ey),
                                strokeWidth = if (isMajor) 4f else 2f,
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // Gold Qibla Needle pointing toward Kaaba
                    rotate(degrees = animatedQiblaAngle, pivot = Offset(cx, cy)) {
                        val tipY = cy - (outerRadius - 42f)
                        val needlePath = Path().apply {
                            moveTo(cx, tipY)
                            lineTo(cx - 18f, cy + 16f)
                            lineTo(cx, cy + 2f)
                            lineTo(cx + 18f, cy + 16f)
                            close()
                        }
                        drawPath(
                            path = needlePath,
                            color = if (isAligned) SuccessGreen else Amber500
                        )
                        // Small Kaaba diamond badge near tip
                        drawCircle(
                            color = Sapphire900,
                            radius = 12f,
                            center = Offset(cx, tipY + 26f)
                        )
                        drawCircle(
                            color = Amber500,
                            radius = 12f,
                            center = Offset(cx, tipY + 26f),
                            style = Stroke(width = 3f)
                        )
                    }

                    // Center pivot
                    drawCircle(color = Amber500, radius = 14f, center = Offset(cx, cy))
                    drawCircle(color = Sapphire900, radius = 7f, center = Offset(cx, cy))
                }

                // Cardinal marker 'ش' anchored at top when uncalibrated
                Text(
                    text = "▲",
                    fontSize = 18.sp,
                    color = if (isAligned) SuccessGreen else Amber500,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }

            // Metrics Row: Qibla Bearing & Distance to Makkah
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("زاوية القبلة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${qiblaBearingDeg.roundToInt()}°",
                            fontSize = 26.sp,
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("من الشمال الحقيقي", style = MaterialTheme.typography.labelSmall, color = Teal600)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("المسافة إلى الكعبة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${distanceKm.roundToInt()} كم",
                            fontSize = 26.sp,
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Amber600
                        )
                        Text(settings.locationLabelAr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                }
            }

            // Helpful calibration note
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "لدقة أعلى: أبعد الهاتف عن المعادن والمغناطيسات، وضع الجهاز أفقياً، وحرّكه على شكل الرقم 8 في الهواء لمعايرة البوصلة.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}

private fun calculateQiblaBearing(latDeg: Double, lngDeg: Double): Float {
    val lat1 = Math.toRadians(latDeg)
    val lng1 = Math.toRadians(lngDeg)
    val lat2 = Math.toRadians(KAABA_LAT)
    val lng2 = Math.toRadians(KAABA_LNG)
    val dLng = lng2 - lng1
    val y = sin(dLng) * cos(lat2)
    val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLng)
    val bearing = Math.toDegrees(atan2(y, x))
    return ((bearing + 360.0) % 360.0).toFloat()
}

private fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return r * c
}
