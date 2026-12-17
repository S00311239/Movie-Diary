package com.example.moviediary.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlin.math.sqrt

/** How hard the phone must be shaken, in multiples of gravity. */
private const val SHAKE_THRESHOLD_G = 2.5f
/** Ignore extra shakes within 1 second so one shake = one pick. */
private const val SHAKE_COOLDOWN_MS = 1000L

/**
 * SENSOR 2 - Accelerometer.
 * Calls onShake() when the phone is shaken. Returns false if there is no accelerometer,
 * so the screen can tell the user to use the button instead.
 */
@Composable
fun ShakeDetector(onShake: () -> Unit): Boolean {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val accelerometer: Sensor? = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    var lastShakeTime by remember { mutableLongStateOf(0L) }

    SensorListenerEffect(sensorManager, accelerometer) { event ->
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        // Total acceleration divided by gravity: about 1.0 when the phone lies still
        val gForce = sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH
        val now = System.currentTimeMillis()
        if (gForce > SHAKE_THRESHOLD_G && now - lastShakeTime > SHAKE_COOLDOWN_MS) {
            lastShakeTime = now
            onShake()
        }
    }

    return accelerometer != null
}
