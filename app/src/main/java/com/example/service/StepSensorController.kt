package com.example.service

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Real-time Android step detector using hardware TYPE_STEP_DETECTOR when available,
 * with automatic TYPE_ACCELEROMETER peak-detection fallback for universal device support.
 */
class StepSensorController(
    context: Context,
    private val onStepDetected: () -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val stepDetectorSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
    private val accelerometerSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var isListening = false
    private var usingStepDetector = false
    private var lastStepTimestampMs = 0L
    private var smoothedGravity = SensorManager.GRAVITY_EARTH

    val isAnySensorAvailable: Boolean
        get() = stepDetectorSensor != null || accelerometerSensor != null

    fun start(allowHardwareStepSensor: Boolean): Boolean {
        if (isListening) return true
        val targetSensor = if (allowHardwareStepSensor && stepDetectorSensor != null) {
            usingStepDetector = true
            stepDetectorSensor
        } else if (accelerometerSensor != null) {
            usingStepDetector = false
            accelerometerSensor
        } else {
            return false
        }

        val registered = sensorManager.registerListener(
            this,
            targetSensor,
            SensorManager.SENSOR_DELAY_GAME
        )
        isListening = registered
        return registered
    }

    fun stop() {
        if (isListening) {
            sensorManager.unregisterListener(this)
            isListening = false
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        val now = System.currentTimeMillis()

        if (usingStepDetector && event.sensor.type == Sensor.TYPE_STEP_DETECTOR) {
            onStepDetected()
            return
        }

        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]
            val magnitude = sqrt(x * x + y * y + z * z)
            // Low-pass filter gravity baseline, then detect crisp walking stride peaks
            smoothedGravity = 0.85f * smoothedGravity + 0.15f * magnitude
            val linearDelta = abs(magnitude - smoothedGravity)
            if (linearDelta > 2.25f && (now - lastStepTimestampMs) > 340L) {
                lastStepTimestampMs = now
                onStepDetected()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
