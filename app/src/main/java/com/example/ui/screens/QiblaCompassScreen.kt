package com.example.ui.screens

import android.content.Context
import android.hardware.GeomagneticField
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SensorsOff
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.prayer.PrayerPrefs
import com.example.ui.components.IslamicGeometricOverlay
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600
import kotlinx.coroutines.delay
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
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = LocalHapticFeedback.current

    var settings by remember(context) { mutableStateOf(PrayerPrefs.load(context)) }
    var restartSensorTick by remember { mutableIntStateOf(0) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                settings = PrayerPrefs.load(context)
                restartSensorTick++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val qiblaBearingDeg = remember(settings.effectiveLat, settings.effectiveLng) {
        calculateQiblaBearing(settings.effectiveLat, settings.effectiveLng)
    }
    val distanceKm = remember(settings.effectiveLat, settings.effectiveLng) {
        calculateDistanceKm(settings.effectiveLat, settings.effectiveLng, KAABA_LAT, KAABA_LNG)
    }
    // Magnetic declination converts magnetic North -> true North accurately for the user's location
    val magneticDeclination = remember(settings.effectiveLat, settings.effectiveLng) {
        runCatching {
            GeomagneticField(
                settings.effectiveLat.toFloat(),
                settings.effectiveLng.toFloat(),
                0f,
                System.currentTimeMillis()
            ).declination
        }.getOrDefault(0f)
    }

    var rawAzimuthDeg by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }
    var sensorActive by remember { mutableStateOf(false) }
    var usingFallbackMode by remember { mutableStateOf(false) }
    var manualAzimuthDeg by remember { mutableFloatStateOf(0f) }
    var sensorAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM) }
    var activeSensorName by remember { mutableStateOf("") }
    var wasAligned by remember { mutableStateOf(false) }
    var lastEventMs by remember { mutableStateOf(0L) }

    // Continuous unwrapped angles so crossing 359° -> 0° never spins backward
    var dialUnwrapped by remember { mutableFloatStateOf(0f) }
    var needleUnwrapped by remember { mutableFloatStateOf(qiblaBearingDeg) }

    // Detect stalled sensor (no events after 2.2s) and expose clean manual dial mode
    LaunchedEffect(restartSensorTick) {
        sensorActive = false
        usingFallbackMode = false
        lastEventMs = 0L
        delay(2200L)
        if (!sensorActive) {
            usingFallbackMode = true
        }
    }

    DisposableEffect(context, magneticDeclination, restartSensorTick) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)

        val rotSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val geoRotSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        val hasAccelMag = accelSensor != null && magSensor != null
        val primaryFusion = rotSensor ?: geoRotSensor

        if (sensorManager == null || (primaryFusion == null && !hasAccelMag)) {
            hasSensor = false
            usingFallbackMode = true
            return@DisposableEffect onDispose {}
        }

        hasSensor = true

        val rotMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        val rotVectorBuf = FloatArray(4)

        var hasGravity = false
        var hasMag = false
        var fusionEmitted = false
        var sinSmooth = 0.0
        var cosSmooth = 1.0
        var smoothedInit = false

        fun applyHeading(magneticHeadingDeg: Float, sourceLabel: String) {
            val trueHeading = ((magneticHeadingDeg + magneticDeclination) % 360f + 360f) % 360f
            val rad = Math.toRadians(trueHeading.toDouble())
            val alpha = 0.16
            if (!smoothedInit) {
                sinSmooth = sin(rad)
                cosSmooth = cos(rad)
                smoothedInit = true
            } else {
                sinSmooth = sinSmooth * (1.0 - alpha) + sin(rad) * alpha
                cosSmooth = cosSmooth * (1.0 - alpha) + cos(rad) * alpha
            }
            val smoothDeg = ((Math.toDegrees(atan2(sinSmooth, cosSmooth)).toFloat()) + 360f) % 360f
            rawAzimuthDeg = smoothDeg
            sensorActive = true
            usingFallbackMode = false
            activeSensorName = sourceLabel
            lastEventMs = System.currentTimeMillis()
        }

        fun readMatrixHeading(sourceLabel: String) {
            val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
            val (axisX, axisY) = when (rotation) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
            val ok = SensorManager.remapCoordinateSystem(rotMatrix, axisX, axisY, remappedMatrix)
            val target = if (ok) remappedMatrix else rotMatrix
            SensorManager.getOrientation(target, orientation)
            val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
            if (!deg.isNaN()) {
                applyHeading(deg, sourceLabel)
            }
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR,
                    Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> {
                        val values = if (event.values.size > 4) {
                            System.arraycopy(event.values, 0, rotVectorBuf, 0, 4)
                            rotVectorBuf
                        } else {
                            event.values
                        }
                        runCatching {
                            SensorManager.getRotationMatrixFromVector(rotMatrix, values)
                            fusionEmitted = true
                            val name = if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                                "مستشعر الدوران المدمج"
                            } else {
                                "مستشعر المجال الجيومغناطيسي"
                            }
                            readMatrixHeading(name)
                        }
                    }

                    Sensor.TYPE_ACCELEROMETER -> {
                        val gAlpha = 0.25f
                        for (i in 0..2) {
                            gravity[i] = if (hasGravity) gravity[i] * (1f - gAlpha) + event.values[i] * gAlpha else event.values[i]
                        }
                        hasGravity = true
                        if (!fusionEmitted && hasMag) {
                            if (SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)) {
                                readMatrixHeading("التسارع + البوصلة المغناطيسية")
                            }
                        }
                    }

                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        val mAlpha = 0.25f
                        for (i in 0..2) {
                            geomagnetic[i] = if (hasMag) geomagnetic[i] * (1f - mAlpha) + event.values[i] * mAlpha else event.values[i]
                        }
                        hasMag = true
                        if (!fusionEmitted && hasGravity) {
                            if (SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)) {
                                readMatrixHeading("التسارع + البوصلة المغناطيسية")
                            }
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD ||
                    sensor?.type == Sensor.TYPE_ROTATION_VECTOR ||
                    sensor?.type == Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR
                ) {
                    sensorAccuracy = accuracy
                }
            }
        }

        // Register ALL available sensors so devices with broken/stalled rotation vector still work via accel+mag
        primaryFusion?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME)
        }
        if (hasAccelMag) {
            accelSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME) }
            magSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME) }
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val effectiveAzimuth = if (sensorActive) rawAzimuthDeg else manualAzimuthDeg
    val diffRaw = shortestAngleDelta(fromDeg = effectiveAzimuth, toDeg = qiblaBearingDeg)
    val isAligned = abs(diffRaw) <= 5.0f

    LaunchedEffect(effectiveAzimuth, qiblaBearingDeg) {
        val targetDial = -effectiveAzimuth
        dialUnwrapped += shortestAngleDelta(dialUnwrapped, targetDial)
        val targetNeedle = qiblaBearingDeg - effectiveAzimuth
        needleUnwrapped += shortestAngleDelta(needleUnwrapped, targetNeedle)
    }

    LaunchedEffect(isAligned, sensorActive) {
        if (isAligned && !wasAligned && sensorActive) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasAligned = isAligned
    }

    val animatedDialAngle by animateFloatAsState(
        targetValue = dialUnwrapped,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "qibla_dial"
    )
    val animatedQiblaAngle by animateFloatAsState(
        targetValue = needleUnwrapped,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "qibla_needle"
    )

    val accuracyInfo = remember(sensorAccuracy, sensorActive, hasSensor) {
        when {
            !hasSensor -> Triple("غير متوفر", Amber600, Icons.Rounded.SensorsOff)
            !sensorActive -> Triple("قيد التهيئة", Amber500, Icons.Rounded.Tune)
            sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> Triple("دقة عالية", SuccessGreen, Icons.Rounded.CheckCircle)
            sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> Triple("دقة جيدة", Teal600, Icons.Rounded.Explore)
            else -> Triple("يحتاج معايرة", Amber600, Icons.Rounded.WarningAmber)
        }
    }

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
                            text = "بوصلة القبلة الدقيقة",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "اتجاه الكعبة المشرفة من ${settings.locationLabelAr}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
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
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Alignment Status & Accuracy Row
            Surface(
                shape = RoundedCornerShape(50),
                color = when {
                    isAligned -> SuccessGreen.copy(alpha = 0.16f)
                    !sensorActive && usingFallbackMode -> Amber500.copy(alpha = 0.14f)
                    else -> MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    1.2.dp,
                    if (isAligned) SuccessGreen else Amber600.copy(alpha = 0.55f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isAligned) Icons.Rounded.Mosque else accuracyInfo.third,
                        contentDescription = null,
                        tint = if (isAligned) SuccessGreen else accuracyInfo.second,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = when {
                            isAligned && sensorActive -> "أنت الآن باتجاه القبلة المشرفة تماماً"
                            sensorActive && diffRaw > 0 -> "أدر الهاتف لليمين بمقدار ${abs(diffRaw).roundToInt()}°"
                            sensorActive && diffRaw < 0 -> "أدر الهاتف لليسار بمقدار ${abs(diffRaw).roundToInt()}°"
                            usingFallbackMode -> "وجّه الشمال للأعلى أو حرّك القرص يدوياً لمعرفة القبلة"
                            else -> "جاري قراءة مستشعر البوصلة الحقيقي..."
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isAligned) SuccessGreen else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Accuracy chip + recalibrate button
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accuracyInfo.second.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, accuracyInfo.second.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = buildString {
                            append(accuracyInfo.first)
                            if (activeSensorName.isNotBlank() && sensorActive) append(" • $activeSensorName")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = accuracyInfo.second,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    onClick = { restartSensorTick++ },
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "إعادة معايرة", modifier = Modifier.size(14.dp), tint = Teal600)
                        Text("إعادة ضبط", style = MaterialTheme.typography.labelSmall, color = Teal600, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Main Ornate Compass Canvas with Arabic Cardinal Labels
            Box(
                modifier = Modifier.size(300.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val outerRadius = size.minDimension / 2f - 10f

                    // Alignment ambient glow ring
                    if (isAligned) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(SuccessGreen.copy(alpha = 0.28f), Color.Transparent),
                                center = Offset(cx, cy),
                                radius = outerRadius + 16f
                            ),
                            radius = outerRadius + 16f,
                            center = Offset(cx, cy)
                        )
                    }

                    // Deep emerald compass body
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
                        color = if (isAligned) SuccessGreen else Amber500.copy(alpha = 0.85f),
                        radius = outerRadius - 3f,
                        center = Offset(cx, cy),
                        style = Stroke(width = if (isAligned) 9f else 5f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.14f),
                        radius = outerRadius - 24f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2f)
                    )

                    // Rotating degree ticks + Arabic cardinal markers (ش، ق، ج، غ)
                    rotate(degrees = animatedDialAngle, pivot = Offset(cx, cy)) {
                        for (i in 0 until 72) {
                            val angle = Math.toRadians((i * 5) - 90.0)
                            val isMajor = i % 18 == 0
                            val isMid = i % 9 == 0
                            val len = when {
                                isMajor -> 22f
                                isMid -> 14f
                                else -> 7f
                            }
                            val startR = outerRadius - 24f
                            val endR = startR - len
                            val sx = cx + (startR * cos(angle)).toFloat()
                            val sy = cy + (startR * sin(angle)).toFloat()
                            val ex = cx + (endR * cos(angle)).toFloat()
                            val ey = cy + (endR * sin(angle)).toFloat()
                            drawLine(
                                color = when {
                                    i == 0 -> Color(0xFFFF6B6B)
                                    isMajor -> Amber500
                                    else -> Color.White.copy(alpha = if (isMid) 0.65f else 0.28f)
                                },
                                start = Offset(sx, sy),
                                end = Offset(ex, ey),
                                strokeWidth = if (isMajor) 4.5f else 2f,
                                cap = StrokeCap.Round
                            )
                        }

                        val cardinals = listOf(
                            0 to ("ش" to android.graphics.Color.parseColor("#FF7A7A")),
                            90 to ("ق" to android.graphics.Color.parseColor("#F5C451")),
                            180 to ("ج" to android.graphics.Color.WHITE),
                            270 to ("غ" to android.graphics.Color.WHITE)
                        )
                        val textRadius = outerRadius - 62f
                        val paint = android.graphics.Paint().apply {
                            isAntiAlias = true
                            textAlign = android.graphics.Paint.Align.CENTER
                            textSize = 42f
                            isFakeBoldText = true
                        }
                        cardinals.forEach { (deg, pair) ->
                            val (label, col) = pair
                            paint.color = col
                            val rad = Math.toRadians(deg - 90.0)
                            val tx = cx + (textRadius * cos(rad)).toFloat()
                            val ty = cy + (textRadius * sin(rad)).toFloat() + 14f
                            drawContext.canvas.nativeCanvas.drawText(label, tx, ty, paint)
                        }
                    }

                    // Gold Qibla Needle pointing strictly to the Kaaba
                    rotate(degrees = animatedQiblaAngle, pivot = Offset(cx, cy)) {
                        val tipY = cy - (outerRadius - 42f)
                        val needlePath = Path().apply {
                            moveTo(cx, tipY)
                            lineTo(cx - 19f, cy + 16f)
                            lineTo(cx, cy + 1f)
                            lineTo(cx + 19f, cy + 16f)
                            close()
                        }
                        drawPath(
                            path = needlePath,
                            color = if (isAligned) SuccessGreen else Amber500
                        )
                        // Small black-and-gold Kaaba square near tip
                        val ks = 24f
                        val ky = tipY + 26f
                        drawRect(
                            color = Color(0xFF111111),
                            topLeft = Offset(cx - ks / 2f, ky - ks / 2f),
                            size = androidx.compose.ui.geometry.Size(ks, ks)
                        )
                        drawLine(
                            color = Amber500,
                            start = Offset(cx - ks / 2f, ky - 3f),
                            end = Offset(cx + ks / 2f, ky - 3f),
                            strokeWidth = 4f
                        )
                        drawRect(
                            color = if (isAligned) SuccessGreen else Amber500,
                            topLeft = Offset(cx - ks / 2f, ky - ks / 2f),
                            size = androidx.compose.ui.geometry.Size(ks, ks),
                            style = Stroke(width = 2.5f)
                        )
                    }

                    // Center pivot cap
                    drawCircle(color = Amber500, radius = 15f, center = Offset(cx, cy))
                    drawCircle(color = Sapphire900, radius = 7f, center = Offset(cx, cy))
                }

                // Fixed top reference triangle (where top of phone points)
                Text(
                    text = "▼",
                    fontSize = 18.sp,
                    color = if (isAligned) SuccessGreen else Amber500,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }

            // Live manual compass adjuster shown when sensor is unavailable/stalled
            if (usingFallbackMode && !sensorActive) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Amber500.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, Amber600.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "وضع التوجيه اليدوي (عند عدم وجود مستشعر مغناطيسي)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "حرّك المؤشر ليطابق اتجاه شمال هاتفك الحالي (${manualAzimuthDeg.roundToInt()}°)، وسيشير السهم الذهبي إلى القبلة.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Slider(
                            value = manualAzimuthDeg,
                            onValueChange = { manualAzimuthDeg = it },
                            valueRange = 0f..360f,
                            colors = SliderDefaults.colors(
                                thumbColor = Amber600,
                                activeTrackColor = Sapphire800
                            )
                        )
                        Button(
                            onClick = { restartSensorTick++ },
                            colors = ButtonDefaults.buttonColors(containerColor = Sapphire800, contentColor = Amber500),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("إعادة محاولة تشغيل المستشعر", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Metrics Row: Current Heading, Qibla Bearing & Distance to Makkah
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QiblaStatCard(
                    title = "اتجاه الهاتف",
                    value = "${effectiveAzimuth.roundToInt()}°",
                    subtitle = cardinalNameAr(effectiveAzimuth),
                    valueColor = Teal600,
                    modifier = Modifier.weight(1f)
                )
                QiblaStatCard(
                    title = "زاوية القبلة",
                    value = "${qiblaBearingDeg.roundToInt()}°",
                    subtitle = "من الشمال الحقيقي",
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                QiblaStatCard(
                    title = "المسافة لمكة",
                    value = "${distanceKm.roundToInt()} كم",
                    subtitle = settings.locationLabelAr.substringBefore("،"),
                    valueColor = Amber600,
                    modifier = Modifier.weight(1f)
                )
            }

            // Helpful calibration note
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "لدقة مثالية: ضع الهاتف أفقياً بعيداً عن الأجسام المعدنية والأغطية المغناطيسية، وحرّكه على شكل رقم 8 في الهواء لمعايرة البوصلة. تم تصحيح الانحراف المغناطيسي تلقائياً (${String.format(java.util.Locale.US, "%+.1f", magneticDeclination)}°).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}

@Composable
private fun QiblaStatCard(
    title: String,
    value: String,
    subtitle: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 21.sp,
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                maxLines = 1
            )
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

private fun shortestAngleDelta(fromDeg: Float, toDeg: Float): Float =
    ((toDeg - fromDeg + 540f) % 360f + 360f) % 360f - 180f

private fun cardinalNameAr(deg: Float): String {
    val norm = ((deg % 360f) + 360f) % 360f
    return when {
        norm < 22.5f || norm >= 337.5f -> "شمال"
        norm < 67.5f -> "شمال شرق"
        norm < 112.5f -> "شرق"
        norm < 157.5f -> "جنوب شرق"
        norm < 202.5f -> "جنوب"
        norm < 247.5f -> "جنوب غرب"
        norm < 292.5f -> "غرب"
        else -> "شمال غرب"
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
