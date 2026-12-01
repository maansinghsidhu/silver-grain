package io.appfactory.silvergrain.data

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class AmbientLightMonitor(
    context: Context,
) {
    private val sensorManager: SensorManager? =
        context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val lightSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_LIGHT)

    val hasHardwareSensor: Boolean
        get() = lightSensor != null

    fun observeLux(): Flow<Float?> =
        callbackFlow {
            val manager = sensorManager
            val sensor = lightSensor
            if (manager == null || sensor == null) {
                trySend(null)
                close()
                return@callbackFlow
            }
            val listener =
                object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent) {
                        event.values.firstOrNull()?.takeIf { it.isFinite() }?.let { lux ->
                            trySend(lux.coerceAtLeast(0f))
                        }
                    }

                    override fun onAccuracyChanged(
                        sensor: Sensor?,
                        accuracy: Int,
                    ) = Unit
                }
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            awaitClose {
                manager.unregisterListener(listener)
            }
        }
}
