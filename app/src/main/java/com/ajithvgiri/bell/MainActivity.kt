package com.ajithvgiri.bell

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.SoundPool
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.ajithvgiri.bell.compose.BellApp
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlin.math.sqrt

class MainActivity : ComponentActivity(), SensorEventListener {

    companion object {
        private const val SHAKE_THRESHOLD_M_S2 = 8.0f
        private const val SHAKE_REARM_M_S2 = 1.5f
        private const val SHAKE_REARM_STABLE_MS = 300L
        private const val GRAVITY_FILTER_ALPHA = 0.8f
    }

    private val ringEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null
    private var usesLinearAcceleration = false
    private lateinit var soundPool: SoundPool
    private var soundId = 0
    private var soundLoaded = false
    private var shakeArmed = true
    private var quietSince = 0L
    private var gravityX = 0f
    private var gravityY = 0f
    private var gravityZ = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        soundPool = SoundPool.Builder().setMaxStreams(10).build()
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (sampleId == soundId) soundLoaded = status == 0
        }
        soundId = soundPool.load(this, R.raw.sound, 1)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        usesLinearAcceleration = accelerometer?.type == Sensor.TYPE_LINEAR_ACCELERATION

        setContent {
            BellApp(ringEvents = ringEvents, onRing = ::ring)
        }
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.let { sensor ->
            sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        sensorManager?.unregisterListener(this)
        super.onPause()
    }

    override fun onDestroy() {
        sensorManager?.unregisterListener(this)
        if (::soundPool.isInitialized) soundPool.release()
        super.onDestroy()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onSensorChanged(event: SensorEvent?) {
        val sensorEvent = event ?: return
        if (sensorEvent.sensor.type != accelerometer?.type) return

        val acceleration = if (usesLinearAcceleration) {
            magnitude(sensorEvent.values[0], sensorEvent.values[1], sensorEvent.values[2])
        } else {
            // Remove gravity with a low-pass filter when linear acceleration
            // is unavailable. This detects ordinary hand shakes reliably.
            gravityX = GRAVITY_FILTER_ALPHA * gravityX +
                (1f - GRAVITY_FILTER_ALPHA) * sensorEvent.values[0]
            gravityY = GRAVITY_FILTER_ALPHA * gravityY +
                (1f - GRAVITY_FILTER_ALPHA) * sensorEvent.values[1]
            gravityZ = GRAVITY_FILTER_ALPHA * gravityZ +
                (1f - GRAVITY_FILTER_ALPHA) * sensorEvent.values[2]
            magnitude(
                sensorEvent.values[0] - gravityX,
                sensorEvent.values[1] - gravityY,
                sensorEvent.values[2] - gravityZ,
            )
        }
        val now = System.currentTimeMillis()
        if (acceleration > SHAKE_THRESHOLD_M_S2) {
            quietSince = 0L
            if (shakeArmed) {
                shakeArmed = false
                ring()
            }
            return
        }

        // Do not arm again until the device has been mostly still. This makes
        // one deliberate hand movement produce one bell strike.
        if (!shakeArmed && acceleration < SHAKE_REARM_M_S2) {
            if (quietSince == 0L) quietSince = now
            if (now - quietSince >= SHAKE_REARM_STABLE_MS) {
                shakeArmed = true
                quietSince = 0L
            }
        } else if (acceleration >= SHAKE_REARM_M_S2) {
            quietSince = 0L
        }
    }

    private fun ring() {
        ringEvents.tryEmit(Unit)
        if (soundLoaded) soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
    }

    private fun magnitude(x: Float, y: Float, z: Float): Float =
        sqrt(x * x + y * y + z * z)

}
