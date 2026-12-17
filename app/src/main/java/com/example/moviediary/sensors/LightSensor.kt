package com.example.moviediary.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/** Below this many lux we treat the room as "dark" and cinema mode switches to dark theme. */
const val DARK_ROOM_LUX = 10f

/** sensorAvailable = false when the phone has no light sensor. lux = null until the first reading. */
data class LightReading(val sensorAvailable: Boolean, val lux: Float?)

/**
 * SENSOR 1 - Light sensor.
 * Returns the latest light level as Compose state, so the UI recomposes when it changes.
 */
@Composable
fun rememberLightReading(): LightReading {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val lightSensor: Sensor? = remember { sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT) }
    var lux by remember { mutableStateOf<Float?>(null) }

    SensorListenerEffect(sensorManager, lightSensor) { event ->
        lux = event.values[0] // light sensor gives one value: lux
    }

    return LightReading(sensorAvailable = lightSensor != null, lux = lux)
}
