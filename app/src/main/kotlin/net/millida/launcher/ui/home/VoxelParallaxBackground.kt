package net.millida.launcher.ui.home

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Surface
import android.view.WindowManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import net.millida.launcher.ui.LocalReducedMotion
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.roundToInt

/** Personal voxel scene. Replace the Canvas art with a drawable if desired. */
@Composable
internal fun VoxelParallaxBackground(motionOn: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val enabled = motionOn && !LocalReducedMotion.current && lifecycle.isAtLeast(Lifecycle.State.RESUMED)
    var tilt by remember { mutableStateOf(Offset.Zero) }
    var drag by remember { mutableStateOf(Offset.Zero) }
    DisposableEffect(context, enabled) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = manager.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val window = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        var baseline: Offset? = null
        val listener = object : SensorEventListener {
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0] / SensorManager.GRAVITY_EARTH
                val y = event.values[1] / SensorManager.GRAVITY_EARTH
                val p = when (window.defaultDisplay.rotation) {
                    Surface.ROTATION_90 -> Offset(y, x)
                    Surface.ROTATION_270 -> Offset(-y, -x)
                    Surface.ROTATION_180 -> Offset(-x, y)
                    else -> Offset(x, -y)
                }
                val origin = baseline ?: p.also { baseline = it }
                val target = (p - origin)
                val clamped = Offset(target.x.coerceIn(-0.7f, 0.7f), target.y.coerceIn(-0.7f, 0.7f))
                tilt += (clamped - tilt) * 0.12f
            }
        }
        if (enabled && sensor != null) manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        if (!enabled) { tilt = Offset.Zero; drag = Offset.Zero }
        onDispose { manager.unregisterListener(listener) }
    }
    val input = if (enabled) Modifier.pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            var previous = down.position
            do {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                val delta = change.position - previous
                previous = change.position
                drag = Offset((drag.x + delta.x / size.width.coerceAtLeast(1)).coerceIn(-0.5f, 0.5f),
                    (drag.y + delta.y / size.height.coerceAtLeast(1)).coerceIn(-0.5f, 0.5f))
            } while (change.pressed)
        }
    } else Modifier
    Canvas(modifier.then(input)) {
        val w = size.width
        val h = size.height
        val movement = if (enabled) tilt + drag else Offset.Zero
        fun rect(c: Long, x: Float, y: Float, a: Float, b: Float) {
            drawRect(Color(c), Offset(x, y), Size(a.coerceAtLeast(0f), b.coerceAtLeast(0f)))
        }
        // Extend the sky beyond the edges; all coordinates are relative to the viewport.
        rect(0xff25204a, 0f, 0f, w, h)
        for (i in 0 until 28) {
            val t = i / 28f
            val c = androidx.compose.ui.graphics.lerp(Color(0xff29254f), Color(0xfff5a66f), t)
            drawRect(c, Offset(0f, h * i / 40f), Size(w, h / 40f + 1f))
        }
        val sx = movement.x * w * 0.035f
        val sy = movement.y * h * 0.035f
        rect(0xffffdf9a, w * .68f + sx, h * .28f + sy, h * .12f, h * .12f)
        for (i in 0..8) {
            val x = w * (i * .15f - .12f) + sx
            val y = h * (.10f + (i % 3) * .055f) + sy
            rect(0xffbb879c, x, y, w * .12f, h * .018f)
            rect(0xffd29aaa, x + w * .025f, y - h * .012f, w * .065f, h * .012f)
        }
        for (layer in 0..2) {
            val step = w / 26f
            val dx = movement.x * w * (.06f + layer * .035f)
            val dy = movement.y * h * (.035f + layer * .025f)
            for (i in -3..29) {
                val wave = (sin(i * .39 + layer * 1.7) * .5 + .5).toFloat()
                val top = h * (.48f + layer * .105f - wave * (.15f - layer * .025f)) + dy
                val x = i * step + dx
                val base = listOf(0xff66577fL, 0xff435575L, 0xff284e51L)[layer]
                rect(base, x, top, step + 1, h - top + h * .2f)
                rect(if (layer == 0) 0xffb3a0ba else if (layer == 1) 0xff647991 else 0xff477858,
                    x, top, step + 1, h * .016f)
                if (layer == 2 && i % 3 == 0) {
                    rect(0xff553e38, x + step * .3f, top - h * .07f, step * .22f, h * .08f)
                    rect(0xff285f48, x - step * .2f, top - h * .15f, step * 1.5f, h * .085f)
                    rect(0xff41835a, x + step * .1f, top - h * .18f, step, h * .04f)
                }
            }
        }
        val fx = movement.x * w * .15f
        val fy = movement.y * h * .09f
        for (i in -5..35) {
            val x = i * w / 30f + fx
            val y = h * (.83f + (abs(i * 17 % 7)) * .012f) + fy
            rect(0xff654635, x, y, w / 30f + 1, h * .3f)
            rect(0xff699b50, x, y, w / 30f + 1, h * .035f)
            rect(0xff865c40, x + w / 100f, y + h * .07f, w / 100f, h * .018f)
        }
    }
}
