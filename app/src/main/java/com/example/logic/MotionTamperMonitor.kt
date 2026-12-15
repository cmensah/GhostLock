package com.example.logic

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.example.data.model.MotionSensitivity
import kotlin.math.sqrt

/**
 * Monitors real device hardware linear acceleration / accelerometer sensors while locked
 * to detect unauthorized physical pickup or movement.
 */
class MotionTamperMonitor(
  context: Context,
  private val onMotionDetected: (peakMs2: Float) -> Unit
) : SensorEventListener {

  private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
  private val linearSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)
  private val rawAccelSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

  private var isListening = false
  private var sensitivity: MotionSensitivity = MotionSensitivity.MEDIUM
  private var startedAtMs: Long = 0L
  private var lastTriggerMs: Long = 0L

  // Gravity isolation vector for fallback TYPE_ACCELEROMETER
  private val gravity = FloatArray(3)
  private var gravityInitialized = false

  fun start(sensitivity: MotionSensitivity) {
    this.sensitivity = sensitivity
    if (isListening) return
    val sensor = linearSensor ?: rawAccelSensor ?: return
    gravityInitialized = false
    startedAtMs = System.currentTimeMillis()
    lastTriggerMs = 0L
    sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
    isListening = true
  }

  fun updateSensitivity(sensitivity: MotionSensitivity) {
    this.sensitivity = sensitivity
  }

  fun stop() {
    if (!isListening) return
    sensorManager?.unregisterListener(this)
    isListening = false
  }

  override fun onSensorChanged(event: SensorEvent?) {
    if (event == null || !isListening) return
    val now = System.currentTimeMillis()

    // 3-second settle grace period after arming so putting the phone down won't false-trigger
    if (now - startedAtMs < SETTLE_GRACE_MS) {
      if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
        updateGravityFilter(event.values)
      }
      return
    }

    val magnitude = if (event.sensor.type == Sensor.TYPE_LINEAR_ACCELERATION) {
      computeMagnitude(event.values[0], event.values[1], event.values[2])
    } else {
      val linear = extractLinearFromRaw(event.values)
      computeMagnitude(linear[0], linear[1], linear[2])
    }

    if (exceedsThreshold(magnitude, sensitivity) && (now - lastTriggerMs >= TRIGGER_COOLDOWN_MS)) {
      lastTriggerMs = now
      onMotionDetected(magnitude)
    }
  }

  override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    // No action required
  }

  private fun updateGravityFilter(values: FloatArray) {
    if (!gravityInitialized) {
      gravity[0] = values[0]
      gravity[1] = values[1]
      gravity[2] = values[2]
      gravityInitialized = true
    } else {
      gravity[0] = ALPHA * gravity[0] + (1f - ALPHA) * values[0]
      gravity[1] = ALPHA * gravity[1] + (1f - ALPHA) * values[1]
      gravity[2] = ALPHA * gravity[2] + (1f - ALPHA) * values[2]
    }
  }

  private fun extractLinearFromRaw(values: FloatArray): FloatArray {
    updateGravityFilter(values)
    return floatArrayOf(
      values[0] - gravity[0],
      values[1] - gravity[1],
      values[2] - gravity[2]
    )
  }

  companion object {
    private const val ALPHA = 0.8f
    private const val SETTLE_GRACE_MS = 3_000L
    private const val TRIGGER_COOLDOWN_MS = 3_500L

    fun computeMagnitude(x: Float, y: Float, z: Float): Float {
      return sqrt(x * x + y * y + z * z)
    }

    fun exceedsThreshold(magnitudeMs2: Float, sensitivity: MotionSensitivity): Boolean {
      return magnitudeMs2 >= sensitivity.thresholdMs2
    }
  }
}
