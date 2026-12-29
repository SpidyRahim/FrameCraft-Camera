package com.framecraft.app.smart.horizon

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Surface
import android.view.WindowManager
import com.framecraft.app.domain.model.HorizonState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * Smooth hardware-backed horizon tilt tracker.
 * Uses Rotation Vector when present and falls back gracefully to Accelerometer.
 */
class HorizonSensorManager(context: Context) : SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager

    private val rotationVectorSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelerometerSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val _horizonState = MutableStateFlow(
        HorizonState(isAvailable = rotationVectorSensor != null || accelerometerSensor != null)
    )
    val horizonState: StateFlow<HorizonState> = _horizonState.asStateFlow()

    private val rotationMatrix = FloatArray(9)
    private val adjustedMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)

    private var smoothedRoll = 0f
    private var smoothedPitch = 0f
    private var isRegistered = false

    fun start() {
        if (isRegistered) return
        val manager = sensorManager ?: return
        val activeSensor = rotationVectorSensor ?: accelerometerSensor ?: run {
            _horizonState.value = HorizonState(isAvailable = false)
            return
        }
        isRegistered = manager.registerListener(this, activeSensor, SensorManager.SENSOR_DELAY_GAME)
    }

    fun stop() {
        if (!isRegistered) return
        sensorManager?.unregisterListener(this)
        isRegistered = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        val rawRoll: Float
        val rawPitch: Float

        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                val (axisX, axisY) = when (currentDisplayRotation()) {
                    Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                    Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                    Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                    else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                }
                SensorManager.remapCoordinateSystem(rotationMatrix, axisX, axisY, adjustedMatrix)
                SensorManager.getOrientation(adjustedMatrix, orientationAngles)
                rawPitch = Math.toDegrees(orientationAngles[1].toDouble()).toFloat()
                rawRoll = Math.toDegrees(orientationAngles[2].toDouble()).toFloat()
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val ax = event.values[0]
                val ay = event.values[1]
                val az = event.values[2]
                // Compute roll relative to portrait upright phone orientation
                rawRoll = Math.toDegrees(atan2(ax.toDouble(), ay.toDouble())).toFloat()
                val horiz = sqrt((ax * ax + ay * ay).toDouble()).toFloat()
                rawPitch = Math.toDegrees(atan2(az.toDouble(), horiz.toDouble())).toFloat()
            }
            else -> return
        }

        val alpha = 0.14f
        smoothedRoll += alpha * (normalizeTilt(rawRoll) - smoothedRoll)
        smoothedPitch += alpha * (rawPitch - smoothedPitch)

        val level = abs(smoothedRoll) <= 1.2f
        _horizonState.value = HorizonState(
            rollDegrees = smoothedRoll,
            pitchDegrees = smoothedPitch,
            isAvailable = true,
            isLevel = level
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun normalizeTilt(angleDeg: Float): Float {
        var normalized = angleDeg
        while (normalized > 90f) normalized -= 180f
        while (normalized < -90f) normalized += 180f
        return normalized.coerceIn(-45f, 45f)
    }

    @Suppress("DEPRECATION")
    private fun currentDisplayRotation(): Int {
        return runCatching { windowManager?.defaultDisplay?.rotation ?: Surface.ROTATION_0 }
            .getOrDefault(Surface.ROTATION_0)
    }
}
