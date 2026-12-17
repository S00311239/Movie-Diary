package com.example.moviediary.sensors

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Shared helper for both sensors.
 * - Registers the listener when the screen is RESUMED and unregisters it when PAUSED,
 *   so the sensor does not drain the battery while the app is in the background.
 * - Unregisters for good when the composable leaves the screen (onDispose).
 * - If the device has no such sensor (sensor == null) it does nothing.
 */
@Composable
fun SensorListenerEffect(
    sensorManager: SensorManager,
    sensor: Sensor?,
    onReading: (SensorEvent) -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    // Always call the newest onReading lambda, even after recomposition
    val currentOnReading by rememberUpdatedState(onReading)

    DisposableEffect(sensor, lifecycleOwner) {
        if (sensor == null) {
            onDispose { }
        } else {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    currentOnReading(event)
                }

                override fun onAccuracyChanged(changedSensor: Sensor?, accuracy: Int) {
                    // Not needed for this app
                }
            }

            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
                } else if (event == Lifecycle.Event.ON_PAUSE) {
                    sensorManager.unregisterListener(listener)
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)

            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                sensorManager.unregisterListener(listener)
            }
        }
    }
}
