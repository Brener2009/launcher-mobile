package net.millida.launcher.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.Surface
import android.view.WindowManager
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * Moves only the background layer. Content drawn by [content] remains still,
 * so buttons, text and the character's touch renderer are not affected.
 */
@Composable
fun GyroscopeParallaxBackground(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxOffset: Dp = 25.dp,
    backgroundScale: Float = 1.12f,
    background: @Composable (Modifier) -> Unit,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val density = LocalDensity.current
    val sensorManager = remember(context) {
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    }
    val sensor = remember(sensorManager) {
        sensorManager?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    var targetX by remember { mutableFloatStateOf(0f) }
    var targetY by remember { mutableFloatStateOf(0f) }

    DisposableEffect(enabled, lifecycle, sensorManager, sensor, maxOffset, context) {
        if (!enabled || sensorManager == null || sensor == null) {
            targetX = 0f
            targetY = 0f
            onDispose { }
        } else {
            var registered = false

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val tilt = when (event.sensor.type) {
                        Sensor.TYPE_GAME_ROTATION_VECTOR -> gameVectorTilt(context, event)
                        Sensor.TYPE_ACCELEROMETER -> accelerometerTilt(context, event)
                        else -> null
                    } ?: return
                    targetX = boundedOffset(-tilt.roll, maxOffset)
                    targetY = boundedOffset(tilt.pitch, maxOffset)
                }

                override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) = Unit
            }

            fun startListening() {
                if (registered || !lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) return
                registered = sensorManager.registerListener(
                    listener,
                    sensor,
                    SensorManager.SENSOR_DELAY_UI,
                )
            }

            fun stopListening() {
                if (!registered) return
                sensorManager.unregisterListener(listener)
                registered = false
            }

            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> startListening()
                    Lifecycle.Event.ON_PAUSE,
                    Lifecycle.Event.ON_STOP,
                    Lifecycle.Event.ON_DESTROY -> stopListening()
                    else -> Unit
                }
            }

            lifecycle.addObserver(observer)
            startListening()

            onDispose {
                stopListening()
                lifecycle.removeObserver(observer)
            }
        }
    }

    val animatedX by animateFloatAsState(
        targetValue = if (enabled) targetX else 0f,
        animationSpec = spring(
            dampingRatio = 0.82f,
            stiffness = Spring.StiffnessLow,
        ),
        label = "background-parallax-x",
    )
    val animatedY by animateFloatAsState(
        targetValue = if (enabled) targetY else 0f,
        animationSpec = spring(
            dampingRatio = 0.82f,
            stiffness = Spring.StiffnessLow,
        ),
        label = "background-parallax-y",
    )

    val scale = backgroundScale.coerceAtLeast(1f)
    Box(modifier.fillMaxSize().clipToBounds()) {
        background(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = with(density) { animatedX.dp.toPx() }
                    translationY = with(density) { animatedY.dp.toPx() }
                },
        )
        content()
    }
}

private data class DeviceTilt(val roll: Float, val pitch: Float)

private const val MAX_TILT_RADIANS = 0.55f
private const val GRAVITY = 9.80665f

private fun boundedOffset(angle: Float, maximum: Dp): Float {
    val limit = maximum.value
    return ((angle / MAX_TILT_RADIANS).coerceIn(-1f, 1f) * limit).coerceIn(-limit, limit)
}

private fun gameVectorTilt(context: Context, event: SensorEvent): DeviceTilt? {
    if (event.values.size < 3) return null
    val source = FloatArray(9)
    val remapped = FloatArray(9)
    return runCatching {
        SensorManager.getRotationMatrixFromVector(source, event.values)
        val axes = displayAxes(displayRotation(context))
        val matrix = if (SensorManager.remapCoordinateSystem(source, axes.first, axes.second, remapped)) {
            remapped
        } else {
            source
        }
        val orientation = FloatArray(3)
        SensorManager.getOrientation(matrix, orientation)
        DeviceTilt(roll = orientation[2], pitch = orientation[1])
    }.getOrNull()
}

private fun accelerometerTilt(context: Context, event: SensorEvent): DeviceTilt? {
    if (event.values.size < 3) return null
    val x = event.values[0] / GRAVITY
    val y = event.values[1] / GRAVITY
    val z = event.values[2] / GRAVITY
    val (screenX, screenY) = when (displayRotation(context)) {
        Surface.ROTATION_90 -> -y to x
        Surface.ROTATION_180 -> -x to -y
        Surface.ROTATION_270 -> y to -x
        else -> x to y
    }
    return DeviceTilt(
        roll = atan2(screenX, z),
        pitch = atan2(-screenY, sqrt(screenX * screenX + z * z)),
    )
}

private fun displayAxes(rotation: Int): Pair<Int, Int> = when (rotation) {
    Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
    Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
    Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
    else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
}

@Suppress("DEPRECATION")
private fun displayRotation(context: Context): Int {
    val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        context.display?.rotation ?: windowManager?.defaultDisplay?.rotation ?: Surface.ROTATION_0
    } else {
        windowManager?.defaultDisplay?.rotation ?: Surface.ROTATION_0
    }
}
