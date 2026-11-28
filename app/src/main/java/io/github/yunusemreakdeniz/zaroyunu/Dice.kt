package io.github.yunusemreakdeniz.zaroyunu

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sqrt
import kotlin.random.Random

/** Pip positions on a 3x3 grid for each face. */
private val PIPS = mapOf(
    1 to listOf(4),
    2 to listOf(0, 8),
    3 to listOf(0, 4, 8),
    4 to listOf(0, 2, 6, 8),
    5 to listOf(0, 2, 4, 6, 8),
    6 to listOf(0, 2, 3, 5, 6, 8),
)

/**
 * One colourful die. When [rollKey] changes it tumbles: spins, bounces and flickers through
 * random faces for a moment before settling on [value].
 */
@Composable
fun Die(
    value: Int,
    color: Color,
    rollKey: Int,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    held: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val rotation = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }
    var shown by remember { mutableIntStateOf(value) }
    LaunchedEffect(rollKey) {
        if (rollKey == 0 || held) {
            shown = value
            return@LaunchedEffect
        }
        launch {
            rotation.snapTo(0f)
            rotation.animateTo(360f * (if (Random.nextBoolean()) 1 else -1), tween(520))
        }
        launch {
            scale.animateTo(1.18f, tween(160))
            scale.animateTo(1f, tween(360))
        }
        repeat(7) {
            shown = Random.nextInt(1, 7)
            delay(60)
        }
        shown = value
    }
    LaunchedEffect(value) { if (!rotation.isRunning) shown = value }

    val shape = RoundedCornerShape(size * 0.22f)
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                rotationZ = rotation.value
                scaleX = scale.value
                scaleY = scale.value
            }
            .shadow(if (held) 2.dp else 8.dp, shape)
            .clip(shape)
            .then(if (held) Modifier.border(4.dp, Color.White, shape) else Modifier)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .semantics { contentDescription = "$shown" },
    ) {
        Canvas(modifier = Modifier.size(size)) {
            // A soft top-left light so the die looks like an object, not a flat square.
            drawRoundRect(
                brush = Brush.linearGradient(listOf(color.copy(alpha = 1f).lighten(0.18f), color, color.darken(0.18f))),
                cornerRadius = CornerRadius(this.size.minDimension * 0.22f),
            )
            val cell = this.size.minDimension / 3f
            val radius = cell * 0.22f
            PIPS.getValue(shown).forEach { slot ->
                val center = Offset(cell * (slot % 3) + cell / 2f, cell * (slot / 3) + cell / 2f)
                drawCircle(Color.Black.copy(alpha = 0.18f), radius, center + Offset(radius * 0.18f, radius * 0.22f))
                drawCircle(Color.White, radius, center)
            }
        }
    }
}

private fun Color.lighten(f: Float) = Color(red + (1 - red) * f, green + (1 - green) * f, blue + (1 - blue) * f, alpha)
private fun Color.darken(f: Float) = Color(red * (1 - f), green * (1 - f), blue * (1 - f), alpha)

/** Calls [onShake] when the phone is shaken, at most once every 900 ms. */
@Composable
fun ShakeToRoll(enabled: Boolean, onShake: () -> Unit) {
    val context = LocalContext.current
    val latest by rememberUpdatedState(onShake)
    DisposableEffect(enabled) {
        if (!enabled) return@DisposableEffect onDispose { }
        val sensors = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        var last = 0L
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val (x, y, z) = event.values
                val g = sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH
                val now = System.currentTimeMillis()
                if (g > 2.3f && now - last > 900) {
                    last = now
                    latest()
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let {
            sensors.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME)
        }
        onDispose { sensors.unregisterListener(listener) }
    }
}
