package com.example.service

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Pro-Grade Step Sensor Controller:
 * - Primary: Hardware low-power Sensor.TYPE_STEP_COUNTER (counts in dedicated sensor hub
 *   even when phone is locked in a pocket or app is closed; uses dailyBaselineSteps diff).
 * - Fallback: Sensor.TYPE_ACCELEROMETER stride peak detector that automatically pauses
 *   whenever Play Services detects IN_VEHICLE (motorbike/scooter vibration filter).
 */
class StepSensorController(
    private val context: Context,
    private val onTodayStepsUpdated: (Int) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val stepCounterSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    private val accelerometerSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var isListening = false
    var usingHardwareHub: Boolean = false
        private set

    private var lastAccelStepMs = 0L
    private var smoothedGravity = SensorManager.GRAVITY_EARTH

    val isAnySensorAvailable: Boolean
        get() = stepCounterSensor != null || accelerometerSensor != null

    fun start(allowHardwareStepSensor: Boolean): Boolean {
        if (isListening) return true

        val targetSensor = if (allowHardwareStepSensor && stepCounterSensor != null) {
            usingHardwareHub = true
            stepCounterSensor
        } else if (accelerometerSensor != null) {
            usingHardwareHub = false
            accelerometerSensor
        } else {
            return false
        }

        val samplingDelay = if (usingHardwareHub) {
            SensorManager.SENSOR_DELAY_NORMAL
        } else {
            SensorManager.SENSOR_DELAY_GAME
        }

        val registered = sensorManager.registerListener(this, targetSensor, samplingDelay)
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

        if (usingHardwareHub && event.sensor.type == Sensor.TYPE_STEP_COUNTER) {
            val cumulative = event.values.firstOrNull()?.toLong() ?: return
            val today = StepStorageBridge.onHardwareStepCounterReading(context, cumulative)
            onTodayStepsUpdated(today)
            return
        }

        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            // Motorbike / Scooter & Bicycle vibration guard
            if (StepStorageBridge.isInVehicle() || StepStorageBridge.isOnBicycle()) return

            val now = System.currentTimeMillis()
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]
            val magnitude = sqrt(x * x + y * y + z * z)
            smoothedGravity = 0.85f * smoothedGravity + 0.15f * magnitude
            val linearDelta = abs(magnitude - smoothedGravity)
            if (linearDelta > 2.35f && (now - lastAccelStepMs) > 360L) {
                lastAccelStepMs = now
                val today = StepStorageBridge.addManualOrAccelerometerSteps(
                    context = context,
                    delta = 1,
                    isAccelerometer = true
                )
                onTodayStepsUpdated(today)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
